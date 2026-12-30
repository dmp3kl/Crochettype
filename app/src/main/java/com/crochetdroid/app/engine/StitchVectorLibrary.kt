package com.crochetdroid.app.engine

import android.graphics.Canvas as AndroidCanvas
import android.graphics.Paint
import android.graphics.Path as AndroidPath
import android.graphics.RectF
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import com.crochetdroid.app.model.StitchType
import java.util.Locale

/**
 * Pure vector geometry representation of every standard crochet symbol (CYC).
 * Coordinates live in normalized unit space centered at (0, 0):
 * - X in [-0.5 .. 0.5] * widthUnits
 * - Y in [-0.5 .. 0.5] * heightUnits (negative Y is UP, positive Y is DOWN)
 *
 * A single source of truth renders identically on:
 * 1. Jetpack Compose Canvas (live editor & previews)
 * 2. Android Canvas (high-res PNG & A4 PDF exports)
 * 3. SVG path output (standalone scalable vector export)
 */
sealed class VectorPrimitive {
    data class Line(
        val x1: Float,
        val y1: Float,
        val x2: Float,
        val y2: Float,
        val strokeFactor: Float = 1f
    ) : VectorPrimitive()

    data class Oval(
        val cx: Float,
        val cy: Float,
        val rx: Float,
        val ry: Float,
        val filled: Boolean = false,
        val strokeFactor: Float = 1f
    ) : VectorPrimitive()

    data class QuadCurve(
        val x1: Float,
        val y1: Float,
        val cx: Float,
        val cy: Float,
        val x2: Float,
        val y2: Float,
        val strokeFactor: Float = 1f
    ) : VectorPrimitive()

    data class RoundedRect(
        val left: Float,
        val top: Float,
        val right: Float,
        val bottom: Float,
        val radius: Float,
        val filled: Boolean = true,
        val alphaFactor: Float = 0.85f,
        val strokeFactor: Float = 0.7f
    ) : VectorPrimitive()
}

object StitchVectorLibrary {

    fun primitivesFor(type: StitchType): List<VectorPrimitive> {
        val h = type.heightUnits
        val top = -h * 0.44f
        val bottom = h * 0.44f
        val midY = 0f

        return when (type) {
            StitchType.CHAIN -> listOf(
                VectorPrimitive.Oval(0f, 0f, 0.36f, 0.19f, filled = false, strokeFactor = 1.05f)
            )

            StitchType.SLIP_STITCH -> listOf(
                VectorPrimitive.Oval(0f, 0f, 0.17f, 0.17f, filled = true)
            )

            StitchType.SINGLE_CROCHET -> listOf(
                VectorPrimitive.Line(-0.30f, -0.30f, 0.30f, 0.30f, 1.15f),
                VectorPrimitive.Line(0.30f, -0.30f, -0.30f, 0.30f, 1.15f)
            )

            StitchType.HALF_DOUBLE_CROCHET -> listOf(
                VectorPrimitive.Line(0f, top, 0f, bottom, 1.1f),
                VectorPrimitive.Line(-0.28f, top, 0.28f, top, 1.15f)
            )

            StitchType.DOUBLE_CROCHET -> listOf(
                VectorPrimitive.Line(0f, top, 0f, bottom, 1.1f),
                VectorPrimitive.Line(-0.28f, top, 0.28f, top, 1.15f),
                VectorPrimitive.Line(-0.22f, 0.10f, 0.22f, -0.10f, 1.0f)
            )

            StitchType.TREBLE_CROCHET -> listOf(
                VectorPrimitive.Line(0f, top, 0f, bottom, 1.1f),
                VectorPrimitive.Line(-0.28f, top, 0.28f, top, 1.15f),
                VectorPrimitive.Line(-0.22f, -0.06f, 0.22f, -0.26f, 1.0f),
                VectorPrimitive.Line(-0.22f, 0.24f, 0.22f, 0.04f, 1.0f)
            )

            StitchType.DOUBLE_TREBLE_CROCHET -> listOf(
                VectorPrimitive.Line(0f, top, 0f, bottom, 1.1f),
                VectorPrimitive.Line(-0.28f, top, 0.28f, top, 1.15f),
                VectorPrimitive.Line(-0.22f, -0.22f, 0.22f, -0.40f, 1.0f),
                VectorPrimitive.Line(-0.22f, 0.06f, 0.22f, -0.12f, 1.0f),
                VectorPrimitive.Line(-0.22f, 0.34f, 0.22f, 0.16f, 1.0f)
            )

            StitchType.MAGIC_RING -> listOf(
                VectorPrimitive.Oval(0f, 0f, 0.44f, 0.44f, filled = false, strokeFactor = 1.0f),
                VectorPrimitive.Oval(0f, 0f, 0.24f, 0.24f, filled = false, strokeFactor = 0.85f),
                VectorPrimitive.Oval(0f, 0f, 0.08f, 0.08f, filled = true)
            )

            StitchType.SC_INCREASE -> listOf(
                // V shape with two cross ticks (2 sc in 1 st)
                VectorPrimitive.Line(0f, bottom, -0.32f, top, 1.1f),
                VectorPrimitive.Line(0f, bottom, 0.32f, top, 1.1f),
                VectorPrimitive.Line(-0.34f, -0.02f, -0.04f, -0.16f, 0.95f),
                VectorPrimitive.Line(0.34f, -0.02f, 0.04f, -0.16f, 0.95f)
            )

            StitchType.SC_DECREASE -> listOf(
                // Inverted V meeting at top with cross ticks (sc2tog)
                VectorPrimitive.Line(-0.32f, bottom, 0f, top, 1.1f),
                VectorPrimitive.Line(0.32f, bottom, 0f, top, 1.1f),
                VectorPrimitive.Line(-0.30f, 0.04f, 0.0f, 0.18f, 0.95f),
                VectorPrimitive.Line(0.30f, 0.04f, 0.0f, 0.18f, 0.95f)
            )

            StitchType.DC_INCREASE -> listOf(
                // 2 dc from same base
                VectorPrimitive.Line(0f, bottom, -0.28f, top, 1.05f),
                VectorPrimitive.Line(0f, bottom, 0.28f, top, 1.05f),
                VectorPrimitive.Line(-0.44f, top, -0.12f, top, 1.1f),
                VectorPrimitive.Line(0.12f, top, 0.44f, top, 1.1f),
                VectorPrimitive.Line(-0.30f, 0.08f, -0.02f, -0.08f, 0.95f),
                VectorPrimitive.Line(0.02f, 0.08f, 0.30f, -0.08f, 0.95f)
            )

            StitchType.DC_DECREASE -> listOf(
                // 2 dc joined at top
                VectorPrimitive.Line(-0.28f, bottom, 0f, top, 1.05f),
                VectorPrimitive.Line(0.28f, bottom, 0f, top, 1.05f),
                VectorPrimitive.Line(-0.24f, top, 0.24f, top, 1.15f),
                VectorPrimitive.Line(-0.30f, 0.14f, -0.02f, 0.0f, 0.95f),
                VectorPrimitive.Line(0.02f, 0.14f, 0.30f, 0.0f, 0.95f)
            )

            StitchType.SHELL_3DC -> listOf(
                VectorPrimitive.Line(0f, bottom, -0.44f, top, 1.0f),
                VectorPrimitive.Line(0f, bottom, 0f, top, 1.0f),
                VectorPrimitive.Line(0f, bottom, 0.44f, top, 1.0f),
                VectorPrimitive.Line(-0.56f, top, -0.32f, top, 1.05f),
                VectorPrimitive.Line(-0.14f, top, 0.14f, top, 1.05f),
                VectorPrimitive.Line(0.32f, top, 0.56f, top, 1.05f),
                VectorPrimitive.Line(-0.36f, 0.06f, -0.14f, -0.08f, 0.85f),
                VectorPrimitive.Line(-0.12f, 0.06f, 0.12f, -0.08f, 0.85f),
                VectorPrimitive.Line(0.14f, 0.06f, 0.36f, -0.08f, 0.85f)
            )

            StitchType.CLUSTER_3DC -> listOf(
                VectorPrimitive.QuadCurve(0f, bottom, -0.42f, midY, 0f, top, 1.0f),
                VectorPrimitive.Line(0f, bottom, 0f, top, 1.0f),
                VectorPrimitive.QuadCurve(0f, bottom, 0.42f, midY, 0f, top, 1.0f),
                VectorPrimitive.Line(-0.24f, top, 0.24f, top, 1.15f),
                VectorPrimitive.Line(-0.32f, 0.10f, 0.32f, -0.10f, 0.95f)
            )

            StitchType.PUFF_STITCH -> listOf(
                VectorPrimitive.QuadCurve(0f, bottom, -0.48f, midY, 0f, top, 1.0f),
                VectorPrimitive.QuadCurve(0f, bottom, -0.20f, midY, 0f, top, 0.9f),
                VectorPrimitive.QuadCurve(0f, bottom, 0.20f, midY, 0f, top, 0.9f),
                VectorPrimitive.QuadCurve(0f, bottom, 0.48f, midY, 0f, top, 1.0f),
                VectorPrimitive.Line(-0.22f, top, 0.22f, top, 1.1f)
            )

            StitchType.POPCORN_STITCH -> listOf(
                VectorPrimitive.Line(0f, bottom, -0.38f, top + 0.14f, 0.95f),
                VectorPrimitive.Line(0f, bottom, -0.13f, top + 0.08f, 0.95f),
                VectorPrimitive.Line(0f, bottom, 0.13f, top + 0.08f, 0.95f),
                VectorPrimitive.Line(0f, bottom, 0.38f, top + 0.14f, 0.95f),
                VectorPrimitive.QuadCurve(-0.42f, top + 0.14f, 0f, top - 0.24f, 0.42f, top + 0.14f, 1.15f),
                VectorPrimitive.Line(-0.28f, 0.14f, 0.28f, -0.04f, 0.9f)
            )

            StitchType.FRONT_POST_DC -> listOf(
                VectorPrimitive.Line(0f, top, 0f, bottom - 0.24f, 1.1f),
                VectorPrimitive.Line(-0.28f, top, 0.28f, top, 1.15f),
                VectorPrimitive.Line(-0.22f, 0.04f, 0.22f, -0.14f, 1.0f),
                // Right-facing bottom hook for front post
                VectorPrimitive.QuadCurve(0f, bottom - 0.24f, 0.30f, bottom - 0.10f, 0f, bottom + 0.08f, 1.1f)
            )

            StitchType.BACK_POST_DC -> listOf(
                VectorPrimitive.Line(0f, top, 0f, bottom - 0.24f, 1.1f),
                VectorPrimitive.Line(-0.28f, top, 0.28f, top, 1.15f),
                VectorPrimitive.Line(-0.22f, 0.04f, 0.22f, -0.14f, 1.0f),
                // Left-facing bottom hook for back post
                VectorPrimitive.QuadCurve(0f, bottom - 0.24f, -0.30f, bottom - 0.10f, 0f, bottom + 0.08f, 1.1f)
            )

            StitchType.PICOT -> listOf(
                VectorPrimitive.Oval(0f, bottom - 0.12f, 0.11f, 0.11f, filled = true),
                VectorPrimitive.Oval(-0.20f, 0.06f, 0.13f, 0.08f, filled = false, strokeFactor = 0.9f),
                VectorPrimitive.Oval(0f, top + 0.14f, 0.13f, 0.09f, filled = false, strokeFactor = 0.9f),
                VectorPrimitive.Oval(0.20f, 0.06f, 0.13f, 0.08f, filled = false, strokeFactor = 0.9f)
            )

            StitchType.COLOR_BLOCK -> listOf(
                VectorPrimitive.RoundedRect(
                    left = -0.44f,
                    top = -0.44f,
                    right = 0.44f,
                    bottom = 0.44f,
                    radius = 0.14f,
                    filled = true,
                    alphaFactor = 0.88f,
                    strokeFactor = 0.7f
                ),
                VectorPrimitive.Line(-0.20f, -0.16f, 0.20f, 0.16f, 0.55f),
                VectorPrimitive.Line(0.20f, -0.16f, -0.20f, 0.16f, 0.55f)
            )
        }
    }

    /**
     * Draws a stitch symbol onto a Jetpack Compose [DrawScope].
     */
    fun drawCompose(
        scope: DrawScope,
        type: StitchType,
        center: Offset,
        unitSizePx: Float,
        rotationDeg: Float,
        color: Color,
        alpha: Float = 1f,
        selected: Boolean = false
    ) {
        val baseStroke = (unitSizePx * 0.095f).coerceIn(1.5f, 12f)
        val primitives = primitivesFor(type)

        scope.withTransform({
            translate(center.x, center.y)
            if (rotationDeg != 0f) {
                rotate(rotationDeg, pivot = Offset.Zero)
            }
        }) {
            if (selected) {
                val pad = unitSizePx * 0.56f
                val hPad = unitSizePx * type.heightUnits * 0.52f
                drawRoundRect(
                    color = Color(0x33C4623F),
                    topLeft = Offset(-pad, -hPad),
                    size = Size(pad * 2f, hPad * 2f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(unitSizePx * 0.16f)
                )
            }

            for (p in primitives) {
                when (p) {
                    is VectorPrimitive.Line -> {
                        val lineColor = if (type == StitchType.COLOR_BLOCK) {
                            Color.White.copy(alpha = 0.35f * alpha)
                        } else {
                            color.copy(alpha = alpha)
                        }
                        drawLine(
                            color = lineColor,
                            start = Offset(p.x1 * unitSizePx, p.y1 * unitSizePx),
                            end = Offset(p.x2 * unitSizePx, p.y2 * unitSizePx),
                            strokeWidth = baseStroke * p.strokeFactor,
                            cap = StrokeCap.Round
                        )
                    }

                    is VectorPrimitive.Oval -> {
                        val tl = Offset((p.cx - p.rx) * unitSizePx, (p.cy - p.ry) * unitSizePx)
                        val sz = Size(p.rx * 2f * unitSizePx, p.ry * 2f * unitSizePx)
                        if (p.filled) {
                            drawOval(
                                color = color.copy(alpha = alpha),
                                topLeft = tl,
                                size = sz
                            )
                        } else {
                            drawOval(
                                color = color.copy(alpha = alpha),
                                topLeft = tl,
                                size = sz,
                                style = Stroke(
                                    width = baseStroke * p.strokeFactor,
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                )
                            )
                        }
                    }

                    is VectorPrimitive.QuadCurve -> {
                        val path = Path().apply {
                            moveTo(p.x1 * unitSizePx, p.y1 * unitSizePx)
                            quadraticTo(
                                p.cx * unitSizePx,
                                p.cy * unitSizePx,
                                p.x2 * unitSizePx,
                                p.y2 * unitSizePx
                            )
                        }
                        drawPath(
                            path = path,
                            color = color.copy(alpha = alpha),
                            style = Stroke(
                                width = baseStroke * p.strokeFactor,
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                    }

                    is VectorPrimitive.RoundedRect -> {
                        val tl = Offset(p.left * unitSizePx, p.top * unitSizePx)
                        val sz = Size((p.right - p.left) * unitSizePx, (p.bottom - p.top) * unitSizePx)
                        val cr = androidx.compose.ui.geometry.CornerRadius(p.radius * unitSizePx)
                        if (p.filled) {
                            drawRoundRect(
                                color = color.copy(alpha = p.alphaFactor * alpha),
                                topLeft = tl,
                                size = sz,
                                cornerRadius = cr
                            )
                        }
                        drawRoundRect(
                            color = color.copy(alpha = alpha),
                            topLeft = tl,
                            size = sz,
                            cornerRadius = cr,
                            style = Stroke(width = baseStroke * p.strokeFactor)
                        )
                    }
                }
            }
        }
    }

    /**
     * Draws a stitch symbol onto an [android.graphics.Canvas] (used for PNG and PDF export).
     */
    fun drawAndroidCanvas(
        canvas: AndroidCanvas,
        type: StitchType,
        cx: Float,
        cy: Float,
        unitSizePx: Float,
        rotationDeg: Float,
        argb: Int,
        alpha: Float = 1f
    ) {
        val baseStroke = (unitSizePx * 0.095f).coerceIn(1.2f, 14f)
        val primitives = primitivesFor(type)

        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = argb
            this.alpha = (255 * alpha).toInt().coerceIn(0, 255)
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = argb
            this.alpha = (255 * alpha).toInt().coerceIn(0, 255)
        }

        canvas.save()
        canvas.translate(cx, cy)
        if (rotationDeg != 0f) {
            canvas.rotate(rotationDeg)
        }

        for (p in primitives) {
            when (p) {
                is VectorPrimitive.Line -> {
                    if (type == StitchType.COLOR_BLOCK) {
                        strokePaint.color = android.graphics.Color.WHITE
                        strokePaint.alpha = (255 * 0.35f * alpha).toInt().coerceIn(0, 255)
                    } else {
                        strokePaint.color = argb
                        strokePaint.alpha = (255 * alpha).toInt().coerceIn(0, 255)
                    }
                    strokePaint.strokeWidth = baseStroke * p.strokeFactor
                    canvas.drawLine(
                        p.x1 * unitSizePx,
                        p.y1 * unitSizePx,
                        p.x2 * unitSizePx,
                        p.y2 * unitSizePx,
                        strokePaint
                    )
                }

                is VectorPrimitive.Oval -> {
                    val rect = RectF(
                        (p.cx - p.rx) * unitSizePx,
                        (p.cy - p.ry) * unitSizePx,
                        (p.cx + p.rx) * unitSizePx,
                        (p.cy + p.ry) * unitSizePx
                    )
                    if (p.filled) {
                        fillPaint.color = argb
                        fillPaint.alpha = (255 * alpha).toInt().coerceIn(0, 255)
                        canvas.drawOval(rect, fillPaint)
                    } else {
                        strokePaint.color = argb
                        strokePaint.alpha = (255 * alpha).toInt().coerceIn(0, 255)
                        strokePaint.strokeWidth = baseStroke * p.strokeFactor
                        canvas.drawOval(rect, strokePaint)
                    }
                }

                is VectorPrimitive.QuadCurve -> {
                    strokePaint.color = argb
                    strokePaint.alpha = (255 * alpha).toInt().coerceIn(0, 255)
                    strokePaint.strokeWidth = baseStroke * p.strokeFactor
                    val path = AndroidPath().apply {
                        moveTo(p.x1 * unitSizePx, p.y1 * unitSizePx)
                        quadTo(
                            p.cx * unitSizePx,
                            p.cy * unitSizePx,
                            p.x2 * unitSizePx,
                            p.y2 * unitSizePx
                        )
                    }
                    canvas.drawPath(path, strokePaint)
                }

                is VectorPrimitive.RoundedRect -> {
                    val rect = RectF(
                        p.left * unitSizePx,
                        p.top * unitSizePx,
                        p.right * unitSizePx,
                        p.bottom * unitSizePx
                    )
                    val r = p.radius * unitSizePx
                    if (p.filled) {
                        fillPaint.color = argb
                        fillPaint.alpha = (255 * p.alphaFactor * alpha).toInt().coerceIn(0, 255)
                        canvas.drawRoundRect(rect, r, r, fillPaint)
                    }
                    strokePaint.color = argb
                    strokePaint.alpha = (255 * alpha).toInt().coerceIn(0, 255)
                    strokePaint.strokeWidth = baseStroke * p.strokeFactor
                    canvas.drawRoundRect(rect, r, r, strokePaint)
                }
            }
        }
        canvas.restore()
    }

    /**
     * Generates clean SVG markup for a single stitch symbol.
     */
    fun toSvgGroup(
        type: StitchType,
        cx: Float,
        cy: Float,
        unitSizePx: Float,
        rotationDeg: Float,
        hexColor: String,
        alpha: Float = 1f
    ): String {
        val baseStroke = (unitSizePx * 0.095f).coerceIn(1.2f, 12f)
        val primitives = primitivesFor(type)
        val sb = StringBuilder()
        val rotPart = if (rotationDeg != 0f) " rotate(${fmt(rotationDeg)})" else ""
        val opacityAttr = if (alpha < 0.99f) """ opacity="${fmt(alpha)}"""" else ""
        sb.append("""<g transform="translate(${fmt(cx)},${fmt(cy)})$rotPart"$opacityAttr>""")

        for (p in primitives) {
            when (p) {
                is VectorPrimitive.Line -> {
                    val strokeColor = if (type == StitchType.COLOR_BLOCK) "#FFFFFF" else hexColor
                    val strokeOpacity = if (type == StitchType.COLOR_BLOCK) """ stroke-opacity="0.35"""" else ""
                    sb.append(
                        """<line x1="${fmt(p.x1 * unitSizePx)}" y1="${fmt(p.y1 * unitSizePx)}" """ +
                            """x2="${fmt(p.x2 * unitSizePx)}" y2="${fmt(p.y2 * unitSizePx)}" """ +
                            """stroke="$strokeColor" stroke-width="${fmt(baseStroke * p.strokeFactor)}" """ +
                            """stroke-linecap="round"$strokeOpacity/>"""
                    )
                }

                is VectorPrimitive.Oval -> {
                    if (p.filled) {
                        sb.append(
                            """<ellipse cx="${fmt(p.cx * unitSizePx)}" cy="${fmt(p.cy * unitSizePx)}" """ +
                                """rx="${fmt(p.rx * unitSizePx)}" ry="${fmt(p.ry * unitSizePx)}" fill="$hexColor"/>"""
                        )
                    } else {
                        sb.append(
                            """<ellipse cx="${fmt(p.cx * unitSizePx)}" cy="${fmt(p.cy * unitSizePx)}" """ +
                                """rx="${fmt(p.rx * unitSizePx)}" ry="${fmt(p.ry * unitSizePx)}" """ +
                                """fill="none" stroke="$hexColor" stroke-width="${fmt(baseStroke * p.strokeFactor)}"/>"""
                        )
                    }
                }

                is VectorPrimitive.QuadCurve -> {
                    sb.append(
                        """<path d="M ${fmt(p.x1 * unitSizePx)} ${fmt(p.y1 * unitSizePx)} """ +
                            """Q ${fmt(p.cx * unitSizePx)} ${fmt(p.cy * unitSizePx)} """ +
                            """${fmt(p.x2 * unitSizePx)} ${fmt(p.y2 * unitSizePx)}" """ +
                            """fill="none" stroke="$hexColor" stroke-width="${fmt(baseStroke * p.strokeFactor)}" """ +
                            """stroke-linecap="round" stroke-linejoin="round"/>"""
                    )
                }

                is VectorPrimitive.RoundedRect -> {
                    val x = p.left * unitSizePx
                    val y = p.top * unitSizePx
                    val w = (p.right - p.left) * unitSizePx
                    val h = (p.bottom - p.top) * unitSizePx
                    val rx = p.radius * unitSizePx
                    val fillAttr = if (p.filled) """fill="$hexColor" fill-opacity="${fmt(p.alphaFactor)}"""" else """fill="none""""
                    sb.append(
                        """<rect x="${fmt(x)}" y="${fmt(y)}" width="${fmt(w)}" height="${fmt(h)}" """ +
                            """rx="${fmt(rx)}" $fillAttr stroke="$hexColor" stroke-width="${fmt(baseStroke * p.strokeFactor)}"/>"""
                    )
                }
            }
        }
        sb.append("</g>")
        return sb.toString()
    }

    private fun fmt(v: Float): String = String.format(Locale.US, "%.2f", v)
}
