package com.crochetdroid.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import com.crochetdroid.app.engine.StitchVectorLibrary
import com.crochetdroid.app.export.ChartBoundsCalculator
import com.crochetdroid.app.model.CanvasMode
import com.crochetdroid.app.model.CrochetProject
import com.crochetdroid.app.model.StitchType
import kotlin.math.min

@Composable
fun StitchSymbolPreview(
    type: StitchType,
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val maxDim = min(size.width, size.height)
        val unitPx = (maxDim * 0.78f) / maxOf(type.heightUnits, type.widthUnits, 1.0f)
        StitchVectorLibrary.drawCompose(
            scope = this,
            type = type,
            center = Offset(size.width / 2f, size.height / 2f),
            unitSizePx = unitPx,
            rotationDeg = 0f,
            color = color
        )
    }
}

@Composable
fun ProjectThumbnailCanvas(
    project: CrochetProject,
    modifier: Modifier = Modifier
) {
    val bgColor = MaterialTheme.colorScheme.surfaceContainerLowest
    val guideColor = MaterialTheme.colorScheme.outlineVariant

    Box(modifier = modifier.background(bgColor)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val bounds = ChartBoundsCalculator.calculate(project)
            val pad = 12f
            val availW = (size.width - pad * 2f).coerceAtLeast(10f)
            val availH = (size.height - pad * 2f).coerceAtLeast(10f)
            val unitPx = min(availW / bounds.width, availH / bounds.height)
            val drawW = bounds.width * unitPx
            val drawH = bounds.height * unitPx
            val ox = (size.width - drawW) / 2f
            val oy = (size.height - drawH) / 2f

            fun wx(x: Float) = ox + (x - bounds.minX) * unitPx
            fun wy(y: Float) = oy + (y - bounds.minY) * unitPx

            if (project.canvasMode == CanvasMode.RADIAL_ROUNDS) {
                val center = Offset(wx(0f), wy(0f))
                val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
                for (r in 1..project.radialRounds) {
                    drawCircle(
                        color = guideColor,
                        radius = r * project.ringSpacing * unitPx,
                        center = center,
                        style = Stroke(width = 1f, pathEffect = dash)
                    )
                }
            }

            for (layer in project.layers.filter { it.visible }) {
                for (stitch in layer.stitches) {
                    val yarn = project.colorFor(stitch.colorId)
                    StitchVectorLibrary.drawCompose(
                        scope = this,
                        type = stitch.type,
                        center = Offset(wx(stitch.x), wy(stitch.y)),
                        unitSizePx = unitPx * stitch.scale,
                        rotationDeg = stitch.rotationDeg,
                        color = Color(yarn.argb),
                        alpha = layer.opacity
                    )
                }
            }
        }
    }
}
