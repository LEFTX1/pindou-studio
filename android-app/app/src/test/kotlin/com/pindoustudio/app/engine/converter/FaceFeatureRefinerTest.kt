package com.pindoustudio.app.engine.converter

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 人脸关键点引导的五官精修纯逻辑单测（不依赖 Android Bitmap / ML Kit）。
 */
class FaceFeatureRefinerTest {

    private val browColor = 0xFF161618.toInt()
    private val lipColor = 0xFFB44641.toInt()

    private fun makeFace(): FaceLandmarkDetector.DetectedFace = FaceLandmarkDetector.DetectedFace(
        bbox = FaceLandmarkDetector.FaceBox(156f, 156f, 200f, 240f),
        leftEye = FaceLandmarkDetector.FacePt(206f, 220f),
        rightEye = FaceLandmarkDetector.FacePt(306f, 220f),
        nose = FaceLandmarkDetector.FacePt(256f, 280f),
        leftMouth = FaceLandmarkDetector.FacePt(226f, 330f),
        rightMouth = FaceLandmarkDetector.FacePt(286f, 330f),
        browLeft = FaceLandmarkDetector.FacePt(211f, 190f),
        browRight = FaceLandmarkDetector.FacePt(301f, 190f),
        chin = FaceLandmarkDetector.FacePt(256f, 396f),
        headEulerY = 0f,
        headEulerZ = 0f
    )

    @Test
    fun `toGrid maps pixel coordinates to grid cells`() {
        // 512×512 → 52×52：中心点应落在 (26, 26)
        val (gr, gc) = FaceFeatureRefiner.toGrid(256.0, 256.0, 512f, 512f, 52, 52)
        assertEquals(26, gr)
        assertEquals(26, gc)

        // 左上角应落在 (0, 0)
        val (gr0, gc0) = FaceFeatureRefiner.toGrid(0.0, 0.0, 512f, 512f, 52, 52)
        assertEquals(0, gr0)
        assertEquals(0, gc0)

        // 越界坐标应被 clamp 到网格内
        val (grMax, gcMax) = FaceFeatureRefiner.toGrid(99999.0, 99999.0, 512f, 512f, 52, 52)
        assertEquals(51, grMax)
        assertEquals(51, gcMax)
    }

    @Test
    fun `computeLockCells locks two brows and two lips with correct colors`() {
        val locks = FaceFeatureRefiner.computeLockCells(
            face = makeFace(),
            browColor = browColor,
            lipColor = lipColor,
            bw = 512f,
            bh = 512f,
            tw = 52,
            th = 52
        )
        assertEquals(4, locks.size)

        // 前 2 个是眉弓（深色），后 2 个是唇（红润色）
        assertEquals(browColor, locks[0].color)
        assertEquals(browColor, locks[1].color)
        assertEquals(lipColor, locks[2].color)
        assertEquals(lipColor, locks[3].color)

        // 眉弓应在眼睛上方（眉弓行 < 眼睛行）
        val eyeRow = FaceFeatureRefiner.toGrid(220.0, 220.0, 512f, 512f, 52, 52).first
        assertTrue("眉弓应在眼睛上方", locks[0].gr < eyeRow && locks[1].gr < eyeRow)

        // 唇应落在嘴所在行
        val mouthRow = FaceFeatureRefiner.toGrid(330.0, 330.0, 512f, 512f, 52, 52).first
        assertEquals(mouthRow, locks[2].gr)
        assertEquals(mouthRow, locks[3].gr)

        // 两只眉弓应左右分开（x 不同）
        assertTrue(locks[0].gc < locks[1].gc)
    }

    @Test
    fun `computeLockCells is stable and does not exceed grid bounds`() {
        val locks = FaceFeatureRefiner.computeLockCells(
            face = makeFace(),
            browColor = browColor,
            lipColor = lipColor,
            bw = 512f,
            bh = 512f,
            tw = 20,
            th = 20
        )
        for (lock in locks) {
            assertTrue("gr 越界", lock.gr in 0 until 20)
            assertTrue("gc 越界", lock.gc in 0 until 20)
        }
    }
}
