package com.pindoustudio.app.engine.converter

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 动漫/动物脸检测纯逻辑单测（letterbox 坐标映射 + NMS + bbox 五官估计）。
 */
class AnimeFaceDetectorTest {

    @Test
    fun `estimateFaceFromBox uses anime proportions`() {
        val box = FaceLandmarkDetector.FaceBox(100f, 100f, 200f, 200f)
        val face = AnimeFaceDetector.estimateFaceFromBox(
            FaceLandmarkDetector.FaceCategory.ANIME, box, 0.86f
        )
        assertEquals(FaceLandmarkDetector.FaceCategory.ANIME, face.category)
        // anime: eye_y = y + h*0.42
        assertEquals(100f + 200f * 0.42f, face.leftEye.y, 0.01f)
        // 左眼 x = x + w*0.30, 右眼 x = x + w*0.70
        assertEquals(100f + 200f * 0.30f, face.leftEye.x, 0.01f)
        assertEquals(100f + 200f * 0.70f, face.rightEye.x, 0.01f)
        // 鼻 = (cx, y + h*0.56)
        assertEquals(200f, face.nose.x, 0.01f)
        assertEquals(100f + 200f * 0.56f, face.nose.y, 0.01f)
    }

    @Test
    fun `estimateFaceFromBox uses animal proportions`() {
        val box = FaceLandmarkDetector.FaceBox(100f, 100f, 200f, 200f)
        val face = AnimeFaceDetector.estimateFaceFromBox(
            FaceLandmarkDetector.FaceCategory.ANIMAL, box, 0.89f
        )
        assertTrue(face.isAnimal)
        // animal: eye_y = y + h*0.38
        assertEquals(100f + 200f * 0.38f, face.leftEye.y, 0.01f)
        assertEquals(100f + 200f * 0.32f, face.leftEye.x, 0.01f)
        assertEquals(100f + 200f * 0.68f, face.rightEye.x, 0.01f)
        // 鼻 = (cx, y + h*0.52)
        assertEquals(100f + 200f * 0.52f, face.nose.y, 0.01f)
    }

    @Test
    fun `nms removes overlapping boxes and keeps distinct ones`() {
        // 两个高度重叠框 + 一个独立框
        val boxes = floatArrayOf(
            10f, 10f, 50f, 50f,   // 框 A（高分）
            15f, 15f, 55f, 55f,   // 框 B（与 A 的 IoU ≈ 0.62，应被抑制）
            200f, 200f, 240f, 240f // 框 C（独立）
        )
        val scores = floatArrayOf(0.9f, 0.7f, 0.5f)
        val keep = AnimeFaceDetector.nms(boxes, scores, 0.45f)
        assertEquals(2, keep.size)
        // 保留 A（高分）和 C（独立），B 被抑制
        assertTrue(keep.contains(0))
        assertTrue(keep.contains(2))
    }

    @Test
    fun `decodeYolo maps centered box back to original coordinates`() {
        // 模拟：原图 320x320，letterbox 无填充（r=1, dw=dh=0）
        val cx = floatArrayOf(160f)
        val cy = floatArrayOf(160f)
        val bw = floatArrayOf(100f)
        val bh = floatArrayOf(100f)
        val scores = floatArrayOf(0.8f)
        val (boxes, sc) = AnimeFaceDetector.decodeYolo(
            cx, cy, bw, bh, scores, dw = 0, dh = 0, r = 1f, imgW = 320, imgH = 320, minScore = 0.5f
        )
        assertEquals(1, sc.size)
        assertEquals(110f, boxes[0], 0.01f)  // x1 = 160 - 50
        assertEquals(110f, boxes[1], 0.01f)  // y1 = 160 - 50
        assertEquals(210f, boxes[2], 0.01f)  // x2 = 160 + 50
        assertEquals(210f, boxes[3], 0.01f)  // y2 = 160 + 50
    }

    @Test
    fun `decodeYolo filters below threshold and applies letterbox offset`() {
        // letterbox: 原图 200x200 -> inp 320, r=1.6, new=320, dw=dh=0
        val cx = floatArrayOf(160f, 320f)
        val cy = floatArrayOf(160f, 320f)
        val bw = floatArrayOf(80f, 80f)
        val bh = floatArrayOf(80f, 80f)
        val scores = floatArrayOf(0.9f, 0.3f)  // 第二个低于阈值
        val (boxes, sc) = AnimeFaceDetector.decodeYolo(
            cx, cy, bw, bh, scores, dw = 0, dh = 0, r = 1.6f, imgW = 200, imgH = 200, minScore = 0.5f
        )
        assertEquals(1, sc.size)
        // x1 = (160 - 40)/1.6 = 75
        assertEquals(75f, boxes[0], 0.01f)
    }
}
