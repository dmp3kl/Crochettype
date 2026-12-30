package com.crochetdroid.app.ui.editor

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import com.crochetdroid.app.engine.StitchVectorLibrary
import com.crochetdroid.app.model.CanvasMode
import com.crochetdroid.app.model.CrochetProject
import com.crochetdroid.app.model.SymmetryMode
import com.crochetdroid.app.ui.EditorTool
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

class CanvasViewportState(
    initialZoom: Float = 1f,
    initialPan: Offset = Offset.Zero
) {
    var zoom by mutableFloatStateOf(initialZoom)
    var pan by mutableStateOf(initialPan)

    fun reset() {
        zoom = 1f
        pan = Offset.Zero
    }
}

@Composable
fun ChartCanvasView(
    project: CrochetProject,
    tool: EditorTool,
    selectedPlacedStitchId: String?,
    showGuides: Boolean,
    showSymmetryAxes: Boolean,
    viewport: CanvasViewportState,
    modifier: Modifier = Modifier,
    highlightRowOrRound: Int? = null,
    readOnlyPanZoom: Boolean = false,
    onWorldTap: (Float, Float) -> Unit = { _, _ -> },
    onWorldDragPaint: (Float, Float) -> Unit = { _, _ -> }
) {
    val bgColor = MaterialTheme.colorScheme.surfaceContainerLowest
    val guideColor = MaterialTheme.colorScheme.outlineVariant
    val strongGuideColor = MaterialTheme.colorScheme.outline
    val symmetryColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.42f)
    val highlightAccent = MaterialTheme.colorScheme.primary
    val labelTextArgb = MaterialTheme.colorScheme.onSurfaceVariant.toArgb()

    val currentTool by rememberUpdatedState(tool)
    val currentReadOnly by rememberUpdatedState(readOnlyPanZoom)
    val currentTap by rememberUpdatedState(onWorldTap)
    val currentDragPaint by rememberUpdatedState(onWorldDragPaint)

    val baseUnitPx = 56f

    Box(
        modifier = modifier
            .background(bgColor)
            .pointerInput(project.id) {
                awaitEachGesture {
                    val firstDown = awaitFirstDown(requireUnconsumed = false)
                    val downPos = firstDown.position
                    var movedTotal = 0f
                    var isMultiTouch = false
                    var lastPaintedWorld: Pair<Float, Float>? = null

                    fun screenToWorld(pos: Offset): Pair<Float, Float> {
                        val unit = baseUnitPx * viewport.zoom
                        val cx = size.width / 2f + viewport.pan.x
                        val cy = size.height / 2f + viewport.pan.y
                        return ((pos.x - cx) / unit) to ((pos.y - cy) / unit)
                    }

                    val canStrokePaint = !currentReadOnly &&
                        (currentTool == EditorTool.DRAW || currentTool == EditorTool.ERASE)

                    while (true) {
                        val event = awaitPointerEvent()
                        val pressedCount = event.changes.count { it.pressed }
                        if (pressedCount == 0) break

                        if (pressedCount >= 2) {
                            isMultiTouch = true
                            val zoomChange = event.calculateZoom()
                            val panChange = event.calculatePan()
                            viewport.zoom = (viewport.zoom * zoomChange).coerceIn(0.30f, 4.5f)
                            viewport.pan += panChange
                            event.changes.forEach { if (it.positionChanged()) it.consume() }
                        } else {
                            val change = event.changes.first()
                            val delta = change.position - change.previousPosition
                            movedTotal += hypot(delta.x, delta.y)

                            if (currentReadOnly || currentTool == EditorTool.PAN) {
                                viewport.pan += delta
                                if (change.positionChanged()) change.consume()
                            } else if (canStrokePaint && movedTotal > 14f && !isMultiTouch) {
                                val (wx, wy) = screenToWorld(change.position)
                                val prev = lastPaintedWorld
                                if (prev == null || hypot(wx - prev.first, wy - prev.second) > 0.65f) {
                                    currentDragPaint(wx, wy)
                                    lastPaintedWorld = wx to wy
                                }
                                if (change.positionChanged()) change.consume()
                            }
                        }
                    }

                    // Handle clean single tap
                    if (!isMultiTouch && !currentReadOnly && movedTotal <= 16f) {
                        val (wx, wy) = screenToWorld(downPos)
                        currentTap(wx, wy)
                    }
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val unitPx = baseUnitPx * viewport.zoom
            val originX = size.width / 2f + viewport.pan.x
            val originY = size.height / 2f + viewport.pan.y

            fun wx(x: Float) = originX + x * unitPx
            fun wy(y: Float) = originY + y * unitPx

            val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = labelTextArgb
                textSize = (unitPx * 0.34f).coerceIn(18f, 34f)
            }

            // 1. Guides (Grid or Radial Rings)
            if (showGuides) {
                when (project.canvasMode) {
                    CanvasMode.GRID_ROWS -> {
                        val yTop = wy(((project.gridRows - 1) / 2f - (project.gridRows - 1) - 0.5f) * project.stitchAspectRatio)
                        val yBot = wy(((project.gridRows - 1) / 2f + 0.5f) * project.stitchAspectRatio)
                        val xLeft = wx(-project.gridCols / 2f)
                        val xRight = wx(project.gridCols / 2f)

                        // Active row highlight band in Modo Tejido
                        if (highlightRowOrRound != null && highlightRowOrRound in 1..project.gridRows) {
                            val (_, rowCenterY) = project.gridToWorld(0, highlightRowOrRound)
                            val halfBand = 0.5f * project.stitchAspectRatio * unitPx
                            drawRect(
                                color = highlightAccent.copy(alpha = 0.14f),
                                topLeft = Offset(xLeft, wy(rowCenterY) - halfBand),
                                size = androidx.compose.ui.geometry.Size(xRight - xLeft, halfBand * 2f)
                            )
                        }

                        for (c in 0..project.gridCols) {
                            val x = wx(c - project.gridCols / 2f)
                            val isMajor = c % 5 == 0
                            drawLine(
                                color = if (isMajor) strongGuideColor else guideColor,
                                start = Offset(x, yTop),
                                end = Offset(x, yBot),
                                strokeWidth = if (isMajor) 1.8f else 1f
                            )
                        }
                        for (r in 0..project.gridRows) {
                            val y = wy(((project.gridRows - 1) / 2f - r + 0.5f) * project.stitchAspectRatio)
                            val isMajor = r % 5 == 0
                            drawLine(
                                color = if (isMajor) strongGuideColor else guideColor,
                                start = Offset(xLeft, y),
                                end = Offset(xRight, y),
                                strokeWidth = if (isMajor) 1.8f else 1f
                            )
                        }

                        // Crochet row numbering: odd on right, even on left
                        if (unitPx > 22f) {
                            for (r in 1..project.gridRows) {
                                val (_, rowY) = project.gridToWorld(0, r)
                                val lx = if (r % 2 == 1) xRight + 10f else xLeft - labelPaint.measureText(r.toString()) - 10f
                                drawContext.canvas.nativeCanvas.drawText(
                                    r.toString(),
                                    lx,
                                    wy(rowY) + labelPaint.textSize * 0.35f,
                                    labelPaint
                                )
                            }
                        }
                    }

                    CanvasMode.RADIAL_ROUNDS -> {
                        val center = Offset(originX, originY)
                        val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
                        for (round in 1..project.radialRounds) {
                            val radius = round * project.ringSpacing * unitPx
                            val isHighlighted = highlightRowOrRound == round
                            drawCircle(
                                color = if (isHighlighted) highlightAccent.copy(alpha = 0.75f) else guideColor,
                                radius = radius,
                                center = center,
                                style = Stroke(
                                    width = if (isHighlighted) 3.5f else 1.4f,
                                    pathEffect = if (isHighlighted) null else dash
                                )
                            )
                            if (unitPx > 20f) {
                                drawContext.canvas.nativeCanvas.drawText(
                                    "V$round",
                                    originX + 8f,
                                    originY - radius - 6f,
                                    labelPaint
                                )
                            }
                        }
                        // Center dot
                        drawCircle(color = strongGuideColor, radius = 4f, center = center)
                    }

                    CanvasMode.FREEFORM -> {
                        // Subtle dot grid every 1 unit
                        val range = 14
                        for (gx in -range..range) {
                            for (gy in -range..range) {
                                drawCircle(
                                    color = guideColor.copy(alpha = 0.65f),
                                    radius = 2f,
                                    center = Offset(wx(gx.toFloat()), wy(gy.toFloat()))
                                )
                            }
                        }
                    }
                }
            }

            // 2. Symmetry Axes Overlay
            if (showSymmetryAxes && !readOnlyPanZoom && project.symmetryMode != SymmetryMode.NONE) {
                val axisDash = PathEffect.dashPathEffect(floatArrayOf(14f, 10f))
                val span = maxOf(size.width, size.height) * 1.2f
                when (project.symmetryMode) {
                    SymmetryMode.HORIZONTAL -> {
                        drawLine(
                            color = symmetryColor,
                            start = Offset(originX, originY - span),
                            end = Offset(originX, originY + span),
                            strokeWidth = 2f,
                            pathEffect = axisDash
                        )
                    }

                    SymmetryMode.VERTICAL -> {
                        drawLine(
                            color = symmetryColor,
                            start = Offset(originX - span, originY),
                            end = Offset(originX + span, originY),
                            strokeWidth = 2f,
                            pathEffect = axisDash
                        )
                    }

                    SymmetryMode.QUAD -> {
                        drawLine(
                            color = symmetryColor,
                            start = Offset(originX, originY - span),
                            end = Offset(originX, originY + span),
                            strokeWidth = 2f,
                            pathEffect = axisDash
                        )
                        drawLine(
                            color = symmetryColor,
                            start = Offset(originX - span, originY),
                            end = Offset(originX + span, originY),
                            strokeWidth = 2f,
                            pathEffect = axisDash
                        )
                    }

                    SymmetryMode.RADIAL -> {
                        val n = project.radialSymmetryOrder.coerceIn(2, 16)
                        val rMax = (project.radialRounds + 1) * project.ringSpacing * unitPx
                        for (k in 0 until n) {
                            val rad = Math.toRadians((360.0 / n) * k - 90.0)
                            val ex = originX + (cos(rad) * rMax).toFloat()
                            val ey = originY + (sin(rad) * rMax).toFloat()
                            drawLine(
                                color = symmetryColor,
                                start = Offset(originX, originY),
                                end = Offset(ex, ey),
                                strokeWidth = 1.6f,
                                pathEffect = axisDash
                            )
                        }
                    }

                    SymmetryMode.NONE -> Unit
                }
            }

            // 3. Stitches layer by layer
            for (layer in project.layers) {
                if (!layer.visible) continue
                for (stitch in layer.stitches) {
                    val yarn = project.colorFor(stitch.colorId)
                    val dimFactor = if (highlightRowOrRound != null && stitch.rowOrRound != highlightRowOrRound) {
                        0.18f
                    } else {
                        1f
                    }
                    StitchVectorLibrary.drawCompose(
                        scope = this,
                        type = stitch.type,
                        center = Offset(wx(stitch.x), wy(stitch.y)),
                        unitSizePx = unitPx * stitch.scale,
                        rotationDeg = stitch.rotationDeg,
                        color = Color(yarn.argb),
                        alpha = (layer.opacity * dimFactor).coerceIn(0.08f, 1f),
                        selected = !readOnlyPanZoom && stitch.id == selectedPlacedStitchId
                    )
                }
            }
        }
    }
}
