package com.pindoustudio.app.engine.converter

import android.graphics.Bitmap
import com.google.android.gms.tasks.Tasks
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetector
import com.google.mlkit.vision.face.FaceDetectorOptions
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceLandmark
import kotlin.math.max
import kotlin.math.min

/**
 * 人脸与五官关键点检测（ML Kit，bundled 离线模型，无需 Google Play Services）。
 *
 * 与 Web 端 [web-studio/pindou_core/face_landmarks.py] 对齐：
 *  - 输出统一的人脸框 + 双眼 / 鼻底 / 双嘴角关键点；
 *  - 按相同的人体测量学比例估计眉弓与下颌；
 *  - ML Kit 的 LEFT_EYE / RIGHT_EYE 是「被摄者视角」，图像坐标下与 YuNet 相反，
 *    此处统一映射为图像坐标语义（leftEye = 图像左侧眼，rightEye = 图像右侧眼）。
 *
 * 检测失败或人脸过小/过大侧脸时返回空列表，调用方回退原有 EyeDetector 启发式。
 */
internal object FaceLandmarkDetector {

    /** 图像像素坐标下的归一化人脸框。 */
    internal data class FaceBox(val x: Float, val y: Float, val w: Float, val h: Float)

    /** 纯 Kotlin 坐标点（不依赖 android.graphics，保证核心逻辑可 JVM 单测）。 */
    internal data class FacePt(val x: Float, val y: Float)

    /** 脸的类别（与 Web 端 Face.category 对齐）。 */
    internal enum class FaceCategory { HUMAN, ANIME, ANIMAL }

    /** 一张人脸的关键点（图像像素坐标），语义对齐 Web 端 Face 类。 */
    internal data class DetectedFace(
        val bbox: FaceBox,
        val leftEye: FacePt,
        val rightEye: FacePt,
        val nose: FacePt,
        val leftMouth: FacePt,
        val rightMouth: FacePt,
        val browLeft: FacePt,
        val browRight: FacePt,
        val chin: FacePt,
        val headEulerY: Float,
        val headEulerZ: Float,
        val category: FaceCategory = FaceCategory.HUMAN
    ) {
        val eyeSeparationPx: Float get() = kotlin.math.abs(rightEye.x - leftEye.x)
        val isFrontal: Boolean get() = kotlin.math.abs(headEulerY) <= 32f
        val isAnimal: Boolean get() = category == FaceCategory.ANIMAL
    }

    private var detector: FaceDetector? = null

    private fun ensureDetector() {
        if (detector == null) {
            val options = FaceDetectorOptions.Builder()
                .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE)
                .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_ALL)
                .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
                .setMinFaceSize(0.12f)
                .build()
            detector = FaceDetection.getClient(options)
        }
    }

    /**
     * 同步检测人脸上的关键点。失败返回空列表（调用方回退启发式）。
     * 注意：须在后台线程调用（内部阻塞等待 ML Kit 结果）。
     */
    fun detect(bitmap: Bitmap, maxFaces: Int = 3): List<DetectedFace> {
        if (bitmap.width < 24 || bitmap.height < 24) return emptyList()
        try {
            ensureDetector()
            val image = InputImage.fromBitmap(bitmap, 0)
            val faces = Tasks.await(detector!!.process(image))
            val out = ArrayList<DetectedFace>(min(maxFaces, faces.size))
            for (face in faces) {
                val lm = mapFace(face) ?: continue
                out.add(lm)
                if (out.size >= maxFaces) break
            }
            return out
        } catch (_: Exception) {
            return emptyList()
        }
    }

    /**
     * 多类别脸检测：ML Kit 真人 + YOLO 二次元人物 + YOLO 二次元动物，按类别优先级去重
     * （human > anime > animal，重叠时保留更具体的类别，与 Web 端 detect_all_faces 一致）。
     */
    fun detectAllFaces(bitmap: Bitmap, maxFaces: Int = 6): List<DetectedFace> {
        val results = ArrayList<DetectedFace>()
        results.addAll(detect(bitmap, maxFaces))
        results.addAll(AnimeFaceDetector.detectAnimeFace(bitmap, maxFaces))
        results.addAll(AnimeFaceDetector.detectAnimeAnimal(bitmap, maxFaces))

        results.sortBy { when (it.category) {
            FaceCategory.HUMAN -> 0
            FaceCategory.ANIME -> 1
            FaceCategory.ANIMAL -> 2
        } }
        val deduped = ArrayList<DetectedFace>(maxFaces)
        for (f in results) {
            if (deduped.any { iou(f.bbox, it.bbox) > 0.55f }) continue
            deduped.add(f)
            if (deduped.size >= maxFaces) break
        }
        return deduped
    }

    private fun iou(a: FaceBox, b: FaceBox): Float {
        val ix = max(0f, min(a.x + a.w, b.x + b.w) - max(a.x, b.x))
        val iy = max(0f, min(a.y + a.h, b.y + b.h) - max(a.y, b.y))
        val inter = ix * iy
        val areaA = a.w * a.h
        val areaB = b.w * b.h
        return inter / (areaA + areaB - inter + 1e-6f)
    }

    /**
     * 聚焦脸部：检测人脸框并按边距裁切放大（对应 Web 端 focus_face）。
     * 未检出人脸或裁切区过小返回 null，调用方回退原图。
     */
    fun cropToFace(bitmap: Bitmap, marginXRatio: Float = 0.35f, marginYRatio: Float = 0.40f): Bitmap? {
        val faces = detectAllFaces(bitmap, maxFaces = 1)
        if (faces.isEmpty()) return null
        val f = faces[0]
        val bw = bitmap.width
        val bh = bitmap.height
        val x0 = (f.bbox.x - f.bbox.w * marginXRatio).toInt().coerceIn(0, bw - 1)
        val y0 = (f.bbox.y - f.bbox.h * marginYRatio).toInt().coerceIn(0, bh - 1)
        val x1 = (f.bbox.x + f.bbox.w * (1f + marginXRatio)).toInt().coerceIn(x0 + 1, bw)
        val y1 = (f.bbox.y + f.bbox.h * (1f + marginYRatio)).toInt().coerceIn(y0 + 1, bh)
        if (x1 - x0 < 12 || y1 - y0 < 12) return null
        return Bitmap.createBitmap(bitmap, x0, y0, x1 - x0, y1 - y0)
    }

    private fun mapFace(face: com.google.mlkit.vision.face.Face): DetectedFace? {
        val box = face.boundingBox
        if (box.width() < 12 || box.height() < 12) return null

        // ML Kit LEFT_EYE = 被摄者左眼 = 图像右侧眼；RIGHT_EYE = 图像左侧眼。
        val rightEyeP = face.getLandmark(FaceLandmark.LEFT_EYE)?.position ?: return null
        val leftEyeP = face.getLandmark(FaceLandmark.RIGHT_EYE)?.position ?: return null
        val noseP = face.getLandmark(FaceLandmark.NOSE_BASE)?.position ?: return null
        val rightMouthP = face.getLandmark(FaceLandmark.MOUTH_LEFT)?.position ?: return null
        val leftMouthP = face.getLandmark(FaceLandmark.MOUTH_RIGHT)?.position ?: return null
        val rightEye = FacePt(rightEyeP.x, rightEyeP.y)
        val leftEye = FacePt(leftEyeP.x, leftEyeP.y)
        val nose = FacePt(noseP.x, noseP.y)
        val rightMouth = FacePt(rightMouthP.x, rightMouthP.y)
        val leftMouth = FacePt(leftMouthP.x, leftMouthP.y)

        val bbox = FaceBox(
            x = box.left.toFloat(),
            y = box.top.toFloat(),
            w = box.width().toFloat(),
            h = box.height().toFloat()
        )

        // 人体测量学估计眉弓 / 下颌（与 Web 端 _estimate_derived 一致）。
        val eyeMidY = (rightEye.y + leftEye.y) / 2f
        val browDy = max(2f, (nose.y - eyeMidY) * 0.62f)
        val browRight = FacePt(rightEye.x + (nose.x - rightEye.x) * 0.12f, rightEye.y - browDy)
        val browLeft = FacePt(leftEye.x + (nose.x - leftEye.x) * 0.12f, leftEye.y - browDy)
        val mouthMidX = (rightMouth.x + leftMouth.x) / 2f
        val chin = FacePt(
            (bbox.x + bbox.w / 2f + mouthMidX) / 2f,
            bbox.y + bbox.h * 0.98f
        )

        return DetectedFace(
            bbox = bbox,
            leftEye = leftEye,
            rightEye = rightEye,
            nose = nose,
            leftMouth = leftMouth,
            rightMouth = rightMouth,
            browLeft = browLeft,
            browRight = browRight,
            chin = chin,
            headEulerY = face.headEulerAngleY,
            headEulerZ = face.headEulerAngleZ
        )
    }
}
