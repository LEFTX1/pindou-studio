package com.pindoustudio.app.engine.converter

import android.content.Context
import android.graphics.Bitmap
import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * 二次元人物脸 + 二次元动物脸检测（ONNX Runtime 运行自训/开源 YOLOv8 ONNX）。
 *
 * 与 Web 端 [web-studio/pindou_core/face_landmarks.py] 的 `_detect_yolo` 对齐：
 *  - letterbox 预处理（保持纵横比 + 114 灰度填充，BGR NCHW，/255）；
 *  - YOLOv8 输出 [5, anchors] = cx, cy, w, h, score（单类）；
 *  - 坐标映射回原图 + NMS（IoU 0.45）；
 *  - bbox 按类别比例估计五官关键点（与 Web 端 `_face_from_bbox` 一致）。
 *
 * 模型未加载（未调用 [ensureLoaded]）或推理失败时返回空列表，调用方优雅降级。
 */
internal object AnimeFaceDetector {

    private const val ANIME_FACE_MODEL = "models/anime_face_yolo_int8.onnx"      // 二次元人物脸，输入 640
    private const val ANIME_ANIMAL_MODEL = "models/anime_animal_yolo_int8.onnx"  // 二次元动物脸，输入 320
    private const val ANIME_FACE_INPUT = 640
    private const val ANIME_ANIMAL_INPUT = 320
    private const val MIN_SCORE_ANIME = 0.50f
    private const val MIN_SCORE_ANIMAL = 0.45f
    private const val NMS_IOU = 0.45f

    private var env: OrtEnvironment? = null
    private var animeSession: OrtSession? = null
    private var animalSession: OrtSession? = null

    /** 从 assets 预加载两个 YOLO 模型（在后台线程调用一次即可，session 缓存复用）。 */
    @Synchronized
    fun ensureLoaded(context: Context) {
        if (animeSession != null && animalSession != null) return
        try {
            if (env == null) env = OrtEnvironment.getEnvironment()
            val e = env!!
            if (animeSession == null) {
                val bytes = context.assets.open(ANIME_FACE_MODEL).use { it.readBytes() }
                animeSession = e.createSession(bytes)
            }
            if (animalSession == null) {
                val bytes = context.assets.open(ANIME_ANIMAL_MODEL).use { it.readBytes() }
                animalSession = e.createSession(bytes)
            }
        } catch (_: Exception) {
            // 加载失败保持 null，detect 时优雅降级
        }
    }

    /** 检测二次元人物脸。 */
    fun detectAnimeFace(bitmap: Bitmap, maxFaces: Int = 3): List<FaceLandmarkDetector.DetectedFace> {
        val sess = animeSession ?: return emptyList()
        return detectYolo(bitmap, sess, ANIME_FACE_INPUT, MIN_SCORE_ANIME, FaceLandmarkDetector.FaceCategory.ANIME, maxFaces)
    }

    /** 检测二次元动物脸。 */
    fun detectAnimeAnimal(bitmap: Bitmap, maxFaces: Int = 3): List<FaceLandmarkDetector.DetectedFace> {
        val sess = animalSession ?: return emptyList()
        return detectYolo(bitmap, sess, ANIME_ANIMAL_INPUT, MIN_SCORE_ANIMAL, FaceLandmarkDetector.FaceCategory.ANIMAL, maxFaces)
    }

    private fun detectYolo(
        bitmap: Bitmap,
        session: OrtSession,
        inpSize: Int,
        minScore: Float,
        category: FaceLandmarkDetector.FaceCategory,
        maxFaces: Int
    ): List<FaceLandmarkDetector.DetectedFace> {
        val w = bitmap.width
        val h = bitmap.height
        if (w < 32 || h < 32) return emptyList()

        try {
            val blob = letterboxToBlob(bitmap, inpSize)
            val inputName = session.inputNames.iterator().next()
            val shape = longArrayOf(1L, 3L, inpSize.toLong(), inpSize.toLong())
            val tensor = OnnxTensor.createTensor(env!!, java.nio.FloatBuffer.wrap(blob), shape)
            val flat = session.run(mapOf(inputName to tensor)).use { result ->
                val outTensor = result.get(0) as OnnxTensor
                val buf = outTensor.floatBuffer
                val n = buf.capacity()
                val f = FloatArray(n)
                buf.rewind()
                buf.get(f)
                f
            }
            val anchors = flat.size / 5

            // 解析 cx, cy, w, h, score
            val cx = FloatArray(anchors)
            val cy = FloatArray(anchors)
            val bw = FloatArray(anchors)
            val bh = FloatArray(anchors)
            val scores = FloatArray(anchors)
            for (i in 0 until anchors) {
                cx[i] = flat[i]
                cy[i] = flat[anchors + i]
                bw[i] = flat[2 * anchors + i]
                bh[i] = flat[3 * anchors + i]
                scores[i] = flat[4 * anchors + i]
            }

            val r = inpSize.toFloat() / max(w, h)
            val newW = (w * r).roundToInt()
            val newH = (h * r).roundToInt()
            val dw = (inpSize - newW) / 2
            val dh = (inpSize - newH) / 2

            val (boxes, sc) = decodeYolo(cx, cy, bw, bh, scores, dw, dh, r, w, h, minScore)
            if (boxes.isEmpty()) return emptyList()

            val keep = nms(boxes, sc, NMS_IOU)
            val out = ArrayList<FaceLandmarkDetector.DetectedFace>(min(maxFaces, keep.size))
            for (i in keep) {
                val x1 = boxes[i * 4]
                val y1 = boxes[i * 4 + 1]
                val x2 = boxes[i * 4 + 2]
                val y2 = boxes[i * 4 + 3]
                val bx1 = x1.coerceIn(0f, w.toFloat())
                val by1 = y1.coerceIn(0f, h.toFloat())
                val bx2 = x2.coerceIn(0f, w.toFloat())
                val by2 = y2.coerceIn(0f, h.toFloat())
                if (bx2 - bx1 < 8f || by2 - by1 < 8f) continue
                val box = FaceLandmarkDetector.FaceBox(bx1, by1, bx2 - bx1, by2 - by1)
                out.add(estimateFaceFromBox(category, box, sc[i]))
                if (out.size >= maxFaces) break
            }
            return out
        } catch (_: Exception) {
            return emptyList()
        }
    }

    /** 纯函数：YOLO 输出 → 原图坐标 boxes (x1,y1,x2,y2) + scores，过滤低于阈值。 */
    internal fun decodeYolo(
        cx: FloatArray,
        cy: FloatArray,
        bw: FloatArray,
        bh: FloatArray,
        scores: FloatArray,
        dw: Int,
        dh: Int,
        r: Float,
        imgW: Int,
        imgH: Int,
        minScore: Float
    ): Pair<FloatArray, FloatArray> {
        val n = scores.size
        var count = 0
        val boxes = FloatArray(n * 4)
        val sc = FloatArray(n)
        for (i in 0 until n) {
            if (scores[i] < minScore) continue
            val x1 = (cx[i] - bw[i] / 2f - dw) / r
            val y1 = (cy[i] - bh[i] / 2f - dh) / r
            val x2 = (cx[i] + bw[i] / 2f - dw) / r
            val y2 = (cy[i] + bh[i] / 2f - dh) / r
            boxes[count * 4] = x1
            boxes[count * 4 + 1] = y1
            boxes[count * 4 + 2] = x2
            boxes[count * 4 + 3] = y2
            sc[count] = scores[i]
            count++
        }
        return boxes.copyOf(count * 4) to sc.copyOf(count)
    }

    /** 纯函数：NMS（IoU 阈值过滤重叠框），返回保留下标（按分数降序）。 */
    internal fun nms(boxes: FloatArray, scores: FloatArray, iouThr: Float): IntArray {
        val n = scores.size
        if (n == 0) return IntArray(0)
        val order = (0 until n).sortedByDescending { scores[it] }.toMutableList()
        val keep = ArrayList<Int>()
        while (order.isNotEmpty()) {
            val i = order.removeAt(0)
            keep.add(i)
            val bx1 = boxes[i * 4]
            val by1 = boxes[i * 4 + 1]
            val bx2 = boxes[i * 4 + 2]
            val by2 = boxes[i * 4 + 3]
            val areaI = (bx2 - bx1) * (by2 - by1)
            val rest = ArrayList<Int>(order.size)
            for (j in order) {
                val ox1 = boxes[j * 4]
                val oy1 = boxes[j * 4 + 1]
                val ox2 = boxes[j * 4 + 2]
                val oy2 = boxes[j * 4 + 3]
                val ix = max(0f, min(bx2, ox2) - max(bx1, ox1))
                val iy = max(0f, min(by2, oy2) - max(by1, oy1))
                val inter = ix * iy
                val areaJ = (ox2 - ox1) * (oy2 - oy1)
                val iou = inter / (areaI + areaJ - inter + 1e-6f)
                if (iou <= iouThr) rest.add(j)
            }
            order.clear()
            order.addAll(rest)
        }
        return keep.toIntArray()
    }

    /** 纯函数：bbox → 五官关键点估计（比例对齐 Web 端 _face_from_bbox）。 */
    internal fun estimateFaceFromBox(
        category: FaceLandmarkDetector.FaceCategory,
        box: FaceLandmarkDetector.FaceBox,
        score: Float
    ): FaceLandmarkDetector.DetectedFace {
        val x = box.x
        val y = box.y
        val w = box.w
        val h = box.h
        val cx = x + w / 2f

        val eyeY: Float
        val leX: Float
        val reX: Float
        val noseY: Float
        val mouthY: Float
        val mouthDx: Float
        val browY: Float
        val browLeX: Float
        val browReX: Float

        when (category) {
            FaceLandmarkDetector.FaceCategory.ANIMAL -> {
                eyeY = y + h * 0.38f
                leX = x + w * 0.32f
                reX = x + w * 0.68f
                noseY = y + h * 0.52f
                mouthY = y + h * 0.64f
                mouthDx = w * 0.14f
                browY = y + h * 0.30f
                browLeX = x + w * 0.33f
                browReX = x + w * 0.67f
            }
            FaceLandmarkDetector.FaceCategory.ANIME -> {
                eyeY = y + h * 0.42f
                leX = x + w * 0.30f
                reX = x + w * 0.70f
                noseY = y + h * 0.56f
                mouthY = y + h * 0.70f
                mouthDx = w * 0.16f
                browY = y + h * 0.33f
                browLeX = x + w * 0.30f
                browReX = x + w * 0.70f
            }
            else -> {
                eyeY = y + h * 0.46f
                leX = x + w * 0.35f
                reX = x + w * 0.65f
                noseY = y + h * 0.55f
                mouthY = y + h * 0.68f
                mouthDx = w * 0.16f
                browY = y + h * 0.39f
                browLeX = x + w * 0.35f
                browReX = x + w * 0.65f
            }
        }

        return FaceLandmarkDetector.DetectedFace(
            bbox = box,
            leftEye = FaceLandmarkDetector.FacePt(leX, eyeY),
            rightEye = FaceLandmarkDetector.FacePt(reX, eyeY),
            nose = FaceLandmarkDetector.FacePt(cx, noseY),
            leftMouth = FaceLandmarkDetector.FacePt(cx - mouthDx, mouthY),
            rightMouth = FaceLandmarkDetector.FacePt(cx + mouthDx, mouthY),
            browLeft = FaceLandmarkDetector.FacePt(browLeX, browY),
            browRight = FaceLandmarkDetector.FacePt(browReX, browY),
            chin = FaceLandmarkDetector.FacePt(cx, y + h * 0.97f),
            headEulerY = 0f,
            headEulerZ = 0f,
            category = category
        )
    }

    private fun letterboxToBlob(bitmap: Bitmap, inpSize: Int): FloatArray {
        val w = bitmap.width
        val h = bitmap.height
        val r = inpSize.toFloat() / max(w, h)
        val newW = (w * r).roundToInt()
        val newH = (h * r).roundToInt()
        val dw = (inpSize - newW) / 2
        val dh = (inpSize - newH) / 2

        val scaled = if (newW != w || newH != h) {
            Bitmap.createScaledBitmap(bitmap, newW, newH, true)
        } else bitmap
        val px = IntArray(inpSize * inpSize) { 0xFF727272.toInt() }  // 114 灰度填充（BGR 同值）
        // 把缩放图写入 canvas 中间
        val canvas = Bitmap.createBitmap(inpSize, inpSize, Bitmap.Config.ARGB_8888)
        val can = android.graphics.Canvas(canvas)
        can.drawColor(0xFF727272.toInt())
        can.drawBitmap(scaled, dw.toFloat(), dh.toFloat(), null)
        if (scaled !== bitmap) scaled.recycle()
        canvas.getPixels(px, 0, inpSize, 0, 0, inpSize, inpSize)

        // 转 NCHW BGR float
        val blob = FloatArray(3 * inpSize * inpSize)
        val plane = inpSize * inpSize
        for (i in 0 until inpSize * inpSize) {
            val c = px[i]
            val red = (c shr 16) and 0xFF
            val green = (c shr 8) and 0xFF
            val blue = c and 0xFF
            blob[i] = blue / 255f                 // B 通道
            blob[plane + i] = green / 255f        // G 通道
            blob[2 * plane + i] = red / 255f      // R 通道
        }
        canvas.recycle()
        return blob
    }
}
