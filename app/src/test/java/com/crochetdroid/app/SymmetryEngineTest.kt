package com.crochetdroid.app

import com.crochetdroid.app.engine.SymmetryEngine
import com.crochetdroid.app.model.PlacedStitch
import com.crochetdroid.app.model.StitchType
import com.crochetdroid.app.model.SymmetryMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.math.hypot

class SymmetryEngineTest {

    @Test
    fun horizontalMirrorCreatesTwoPointsAndDeduplicatesCenter() {
        val offAxis = PlacedStitch(type = StitchType.DOUBLE_CROCHET, x = 2f, y = 1f, rotationDeg = 15f, colorId = "c1")
        val mirrored = SymmetryEngine.expand(offAxis, SymmetryMode.HORIZONTAL)
        assertEquals(2, mirrored.size)
        assertTrue(mirrored.any { abs(it.x + 2f) < 0.01f && abs(it.y - 1f) < 0.01f })

        val onAxis = PlacedStitch(type = StitchType.DOUBLE_CROCHET, x = 0f, y = 1f, colorId = "c1")
        val deduped = SymmetryEngine.expand(onAxis, SymmetryMode.HORIZONTAL)
        assertEquals(1, deduped.size)
    }

    @Test
    fun quadSymmetryProducesFourQuadrants() {
        val base = PlacedStitch(type = StitchType.SINGLE_CROCHET, x = 3f, y = -2f, colorId = "c1")
        val expanded = SymmetryEngine.expand(base, SymmetryMode.QUAD)
        assertEquals(4, expanded.size)
        assertTrue(expanded.any { abs(it.x - 3f) < 0.01f && abs(it.y + 2f) < 0.01f })
        assertTrue(expanded.any { abs(it.x + 3f) < 0.01f && abs(it.y + 2f) < 0.01f })
        assertTrue(expanded.any { abs(it.x - 3f) < 0.01f && abs(it.y - 2f) < 0.01f })
        assertTrue(expanded.any { abs(it.x + 3f) < 0.01f && abs(it.y - 2f) < 0.01f })
    }

    @Test
    fun radialSymmetryPreservesRadiusAndRotatesAngles() {
        val base = PlacedStitch(type = StitchType.SHELL_3DC, x = 0f, y = -4f, rotationDeg = 0f, colorId = "c1")
        val expanded = SymmetryEngine.expand(base, SymmetryMode.RADIAL, radialOrder = 6)
        assertEquals(6, expanded.size)
        expanded.forEach { s ->
            assertEquals(4f, hypot(s.x, s.y), 0.02f)
        }
        val angles = expanded.map { it.rotationDeg }.sorted()
        assertEquals(listOf(0f, 60f, 120f, 180f, 240f, 300f), angles)
    }

    @Test
    fun radialSymmetryDeduplicatesOrigin() {
        val center = PlacedStitch(type = StitchType.MAGIC_RING, x = 0f, y = 0f, colorId = "c1")
        val expanded = SymmetryEngine.expand(center, SymmetryMode.RADIAL, radialOrder = 8)
        assertEquals(1, expanded.size)
    }
}
