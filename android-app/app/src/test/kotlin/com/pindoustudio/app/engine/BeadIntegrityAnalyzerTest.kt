package com.pindoustudio.app.engine

import com.pindoustudio.app.model.BeadPattern
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BeadIntegrityAnalyzerTest {

    @Test
    fun `detects diagonal dangling bead and 1-cell bridge and reinforces cleanly`() {
        // 7x5 grid:
        // Two 2x2 blocks connected by a single 1-cell bridge at (2, 3), plus a dangling diagonal bead at (0, 6)
        val w = 7
        val h = 5
        val cells = MutableList<String?>(w * h) { null }
        // Left 2x2 block: cols 1..2, rows 1..2
        for (r in 1..2) for (c in 1..2) cells[r * w + c] = "H1"
        // Bridge bead: (2, 3)
        cells[2 * w + 3] = "H1"
        // Right 2x2 block: cols 4..5, rows 1..2
        for (r in 1..2) for (c in 4..5) cells[r * w + c] = "H1"
        // Dangling diagonal bead at (0, 6) touching (1, 5) diagonally only
        cells[0 * w + 6] = "H5"

        val pat = BeadPattern("test_bridge", w, h, cells)
        val report = BeadIntegrityAnalyzer.analyze(pat)
        assertTrue("Expected dangling cell (0,6)", (0 * w + 6) in report.danglingDiagonalCells)
        assertTrue("Expected bridge cell (2,3)", (2 * w + 3) in report.fragileBridgeCells)

        val (fixed, added) = BeadIntegrityAnalyzer.reinforce(pat, "H2")
        assertTrue("Expected >= 2 reinforcing beads added, got $added", added >= 2)
        val after = BeadIntegrityAnalyzer.analyze(fixed)
        assertEquals("Expected zero dangling beads after reinforcement", 0, after.danglingDiagonalCells.size)
        assertEquals("Expected zero fragile bridges after reinforcement", 0, after.fragileBridgeCells.size)
    }

    @Test
    fun `solid rectangle has zero structural risks`() {
        val cells = List(4 * 4) { "H1" }
        val report = BeadIntegrityAnalyzer.analyze(BeadPattern("solid", 4, 4, cells))
        assertEquals(0, report.riskCount)
        assertEquals(1, report.componentCount)
    }
}
