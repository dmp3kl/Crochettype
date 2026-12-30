package com.crochetdroid.app

import com.crochetdroid.app.engine.ImageConversionConfig
import com.crochetdroid.app.engine.ImageToChartConverter
import com.crochetdroid.app.model.StitchType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ImageToChartConverterTest {

    @Test
    fun quantizesTwoColorGridAndNumbersRowsBottomToTop() {
        val red = 0xFFC4623F.toInt()
        val cream = 0xFFFBF7F0.toInt()
        // 4x2 grid: top row is red, bottom row is cream
        val pixels = intArrayOf(
            red, red, red, red,
            cream, cream, cream, cream
        )

        val result = ImageToChartConverter.convertArgbGrid(
            pixels = pixels,
            cols = 4,
            rows = 2,
            config = ImageConversionConfig(
                targetCols = 4,
                maxColors = 2,
                stitchType = StitchType.SINGLE_CROCHET,
                skipNearWhiteBackground = false
            )
        )

        assertEquals(4, result.cols)
        assertEquals(2, result.rows)
        assertEquals(2, result.palette.size)
        assertEquals(8, result.layer.stitches.size)

        val row1Stitches = result.layer.stitches.filter { it.rowOrRound == 1 }
        val row2Stitches = result.layer.stitches.filter { it.rowOrRound == 2 }
        assertEquals(4, row1Stitches.size)
        assertEquals(4, row2Stitches.size)
        // Bottom row (row 1) should have larger Y (lower on canvas) than top row (row 2)
        assertTrue(row1Stitches.first().y > row2Stitches.first().y)
    }

    @Test
    fun skipNearWhiteBackgroundExcludesWhitePixels() {
        val white = 0xFFFFFFFF.toInt()
        val dark = 0xFF222222.toInt()
        val pixels = intArrayOf(
            white, dark,
            dark, white
        )

        val result = ImageToChartConverter.convertArgbGrid(
            pixels = pixels,
            cols = 2,
            rows = 2,
            config = ImageConversionConfig(
                targetCols = 2,
                maxColors = 3,
                stitchType = StitchType.COLOR_BLOCK,
                skipNearWhiteBackground = true
            )
        )

        assertEquals(2, result.layer.stitches.size)
        assertEquals(1, result.palette.size)
    }
}
