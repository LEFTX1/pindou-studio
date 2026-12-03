package com.pindoustudio.app.engine.converter

import android.graphics.Bitmap
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * 人脸关键点引导的五官精修（补强 Android 端原有 EyeDetector 只检测眼睛的短板）。
 *
 * 与 Web 端 [web-studio/pindou_core/pipeline.py] 的 `_refine_face_features_grid` 对齐：
 *  - 眉弓锁定深色（眉弓是深色细带，最容易被均值/平滑抹掉）；
 *  - 唇锁定红润唇色（红润唇色容易被肤色均值吞掉）；
 *  - 眼睛仍交给 Android 端更成熟的 EyeDetector + EyeAnatomyRenderer，避免双重冲突。
 *
 * 核心锁定逻辑 [computeLockCells] / [toGrid] 为纯 Kotlin（不依赖 Bitmap/ML Kit），可 JVM 单测。
 */
internal object FaceFeatureRefiner {

    private const val DEFAULT_BROW = 0xFF161618.toInt()   // 眉弓深色
    private const val DEFAULT_LIP = 0xFFB44641.toInt()    // 红润唇色
    private const val DEFAULT_NOSE = 0xFF46342E.toInt()   // 深色鼻头（动物）

    /** 一个待锁定的网格 cell。 */
    internal data class FeatureLock(val gr: Int, val gc: Int, val color: Int)

    /**
     * 在采样后的网格上锁定眉弓 / 唇，并把对应 cell 标记进 eyeBoost 防止被 ICM 平滑抹掉。
     *
     * @param bitmap 原始输入图（用于按关键点采样真实颜色）
     * @param sampledRgb tw×th 采样结果（会被原地修改）
     * @param mask 前景掩码
     * @param eyeBoost 保护标记（会被原地修改）
     */
    fun applyFaceFeatures(
        bitmap: Bitmap,
        sampledRgb: IntArray,
        mask: BooleanArray,
        eyeBoost: BooleanArray,
        tw: Int,
        th: Int
    ) {
        val faces = FaceLandmarkDetector.detectAllFaces(bitmap, maxFaces = 2)
        if (faces.isEmpty()) return

        val bw = bitmap.width.toFloat()
        val bh = bitmap.height.toFloat()

        for (face in faces) {
            val eyeSep = max(1f, face.eyeSeparationPx)
            val eyeSepCells = eyeSep / (bw / tw)
            // 分辨率门限：眼睛 >= 6 格时原图采样已足够还原，不强行锁色（避免高格数帮倒忙）
            if (eyeSepCells >= 6f) continue

            // 眉弓深色：从眉弓位置 patch 取最暗，太亮则用默认深色
            val browColor = samplePatch(bitmap, face.browRight.x, face.browRight.y, eyeSep * 0.20f, "dark")
                ?.let { if (luminance(it) < 150f) it else DEFAULT_BROW }
                ?: DEFAULT_BROW

            val locks: List<FeatureLock>
            if (face.isAnimal) {
                // 动物：眉弓 + 深色鼻头（口鼻是猫脸/动物脸最重要的标识，跳过红唇）
                val noseColor = samplePatch(bitmap, face.nose.x, face.nose.y, eyeSep * 0.20f, "dark")
                    ?.let { if (luminance(it) < 120f) it else DEFAULT_NOSE }
                    ?: DEFAULT_NOSE
                locks = computeAnimalLocks(face, browColor, noseColor, bw, bh, tw, th)
            } else {
                // 人/动漫：眉弓 + 红润唇
                val mouthMidX = (face.leftMouth.x + face.rightMouth.x) / 2f
                val mouthMidY = (face.leftMouth.y + face.rightMouth.y) / 2f
                val lipColor = samplePatch(bitmap, mouthMidX, mouthMidY, eyeSep * 0.22f, "median")
                    ?.let { if (luminance(it) in 40f..220f) it else DEFAULT_LIP }
                    ?: DEFAULT_LIP
                locks = computeLockCells(face, browColor, lipColor, bw, bh, tw, th)
            }

            for (lock in locks) {
                val idx = lock.gr * tw + lock.gc
                if (idx !in sampledRgb.indices || !mask[idx]) continue
                // 被动保：只在原图该格已接近目标色系时才锁（不强行涂，避免浅色眼/嘴被画成诡异色块）
                if (isSourceMatch(sampledRgb[idx], lock.color)) {
                    sampledRgb[idx] = lock.color
                    eyeBoost[idx] = true
                }
            }
        }
    }

    /** 被动保判断：原采样色与目标色在 RGB 空间足够接近（避免把无关色块涂成目标色）。 */
    private fun isSourceMatch(src: Int, target: Int, maxDist: Int = 90): Boolean {
        val dr = argbRed(src) - argbRed(target)
        val dg = argbGreen(src) - argbGreen(target)
        val db = argbBlue(src) - argbBlue(target)
        return dr * dr + dg * dg + db * db <= maxDist * maxDist
    }

    /** 纯函数：动物脸锁定眉弓（2 格深色）+ 深色鼻头（1 格）。 */
    internal fun computeAnimalLocks(
        face: FaceLandmarkDetector.DetectedFace,
        browColor: Int,
        noseColor: Int,
        bw: Float,
        bh: Float,
        tw: Int,
        th: Int
    ): List<FeatureLock> {
        val locks = ArrayList<FeatureLock>(3)
        for (bx in doubleArrayOf(face.browLeft.x.toDouble(), face.browRight.x.toDouble())) {
            val (gr, gc) = toGrid(bx, face.browLeft.y.toDouble(), bw, bh, tw, th)
            locks.add(FeatureLock(gr, gc, browColor))
        }
        val (gr, gc) = toGrid(face.nose.x.toDouble(), face.nose.y.toDouble(), bw, bh, tw, th)
        locks.add(FeatureLock(gr, gc, noseColor))
        return locks
    }

    /** 纯函数：计算眉弓（2 格深色）+ 唇（2 格红润色）的锁定 cell。 */
    internal fun computeLockCells(
        face: FaceLandmarkDetector.DetectedFace,
        browColor: Int,
        lipColor: Int,
        bw: Float,
        bh: Float,
        tw: Int,
        th: Int
    ): List<FeatureLock> {
        val locks = ArrayList<FeatureLock>(4)

        // 眉弓：左右各 1 格
        for (bx in doubleArrayOf(face.browLeft.x.toDouble(), face.browRight.x.toDouble())) {
            val (gr, gc) = toGrid(bx, face.browLeft.y.toDouble(), bw, bh, tw, th)
            locks.add(FeatureLock(gr, gc, browColor))
        }

        // 唇：嘴中点左右各 1 格
        val mouthMidX = (face.leftMouth.x + face.rightMouth.x) / 2f
        val mouthMidY = (face.leftMouth.y + face.rightMouth.y) / 2f
        val span = abs(face.rightMouth.x - face.leftMouth.x)
        for (dx in doubleArrayOf(-span * 0.18, span * 0.18)) {
            val (gr, gc) = toGrid(mouthMidX.toDouble() + dx, mouthMidY.toDouble(), bw, bh, tw, th)
            locks.add(FeatureLock(gr, gc, lipColor))
        }
        return locks
    }

    /** 纯函数：图像像素坐标 → 网格坐标 (gr, gc)。 */
    internal fun toGrid(x: Double, y: Double, bw: Float, bh: Float, tw: Int, th: Int): Pair<Int, Int> {
        val gc = (x / bw * tw).roundToInt().coerceIn(0, tw - 1)
        val gr = (y / bh * th).roundToInt().coerceIn(0, th - 1)
        return gr to gc
    }

    private fun luminance(argb: Int): Float {
        val r = argbRed(argb)
        val g = argbGreen(argb)
        val b = argbBlue(argb)
        return 0.299f * r + 0.587f * g + 0.114f * b
    }

    /**
     * 在 (cx, cy) 附近 r 半径 patch 内采样颜色。
     * @param take "dark" 取最暗 / "bright" 取最亮 / "median" 取中位数
     */
    private fun samplePatch(bitmap: Bitmap, cx: Float, cy: Float, r: Float, take: String): Int? {
        val x0 = (cx - r).roundToInt().coerceIn(0, bitmap.width - 1)
        val x1 = (cx + r).roundToInt().coerceIn(x0, bitmap.width - 1)
        val y0 = (cy - r).roundToInt().coerceIn(0, bitmap.height - 1)
        val y1 = (cy + r).roundToInt().coerceIn(y0, bitmap.height - 1)
        if (x1 <= x0 || y1 <= y0) return null

        val count = (x1 - x0 + 1) * (y1 - y0 + 1)
        if (count <= 0) return null
        val lums = IntArray(count)
        var idx = 0
        var best = 0
        var bestLum = if (take == "bright") -1f else Float.MAX_VALUE
        for (y in y0..y1) {
            for (x in x0..x1) {
                val px = bitmap.getPixel(x, y)
                val l = luminance(px)
                lums[idx++] = px
                when (take) {
                    "dark" -> if (l < bestLum) { bestLum = l; best = px }
                    "bright" -> if (l > bestLum) { bestLum = l; best = px }
                }
            }
        }
        return when (take) {
            "dark", "bright" -> best
            else -> {
                val sorted = lums.sortedBy { luminance(it) }
                sorted[sorted.size / 2]
            }
        }
    }
}
