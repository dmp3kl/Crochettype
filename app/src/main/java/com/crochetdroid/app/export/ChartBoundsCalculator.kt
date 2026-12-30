package com.crochetdroid.app.export

import com.crochetdroid.app.model.CanvasMode
import com.crochetdroid.app.model.CrochetProject
import kotlin.math.max
import kotlin.math.min

data class WorldBounds(
    val minX: Float,
    val maxX: Float,
    val minY: Float,
    val maxY: Float
) {
    val width: Float get() = (maxX - minX).coerceAtLeast(2f)
    val height: Float get() = (maxY - minY).coerceAtLeast(2f)
}

data class ExportOptions(
    val includeGuides: Boolean = true,
    val includeLegend: Boolean = true,
    val includeRowSummary: Boolean = true,
    val backgroundArgb: Int = 0xFFFBF7F0.toInt()
)

object ChartBoundsCalculator {

    fun calculate(project: CrochetProject): WorldBounds {
        var minX = Float.POSITIVE_INFINITY
        var maxX = Float.NEGATIVE_INFINITY
        var minY = Float.POSITIVE_INFINITY
        var maxY = Float.NEGATIVE_INFINITY

        val stitches = project.allVisibleStitches().map { it.second }
        for (s in stitches) {
            val halfW = s.type.widthUnits * s.scale * 0.7f
            val halfH = s.type.heightUnits * s.scale * 0.7f
            minX = min(minX, s.x - halfW)
            maxX = max(maxX, s.x + halfW)
            minY = min(minY, s.y - halfH)
            maxY = max(maxY, s.y + halfH)
        }

        when (project.canvasMode) {
            CanvasMode.GRID_ROWS -> {
                val (gx0, gyTop) = project.gridToWorld(0, project.gridRows)
                val (gx1, gyBot) = project.gridToWorld(project.gridCols - 1, 1)
                minX = min(minX, gx0 - 0.8f)
                maxX = max(maxX, gx1 + 0.8f)
                minY = min(minY, gyTop - 0.8f)
                maxY = max(maxY, gyBot + 0.8f)
            }

            CanvasMode.RADIAL_ROUNDS -> {
                val maxR = project.radialRounds * project.ringSpacing + 1.1f
                minX = min(minX, -maxR)
                maxX = max(maxX, maxR)
                minY = min(minY, -maxR)
                maxY = max(maxY, maxR)
            }

            CanvasMode.FREEFORM -> {
                if (stitches.isEmpty()) {
                    minX = -5f; maxX = 5f; minY = -5f; maxY = 5f
                }
            }
        }

        val pad = 0.9f
        return WorldBounds(
            minX = minX - pad,
            maxX = maxX + pad,
            minY = minY - pad,
            maxY = maxY + pad
        )
    }
}
