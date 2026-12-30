package com.crochetdroid.app.export

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Typeface
import com.crochetdroid.app.engine.PatternSummaryEngine
import com.crochetdroid.app.engine.StitchVectorLibrary
import com.crochetdroid.app.model.CanvasMode
import com.crochetdroid.app.model.CrochetProject
import java.io.OutputStream
import kotlin.math.min
import kotlin.math.roundToInt

object PngExporter {

    fun renderBitmap(
        project: CrochetProject,
        options: ExportOptions = ExportOptions(),
        targetWidthPx: Int = 1800
    ): Bitmap {
        val bounds = ChartBoundsCalculator.calculate(project)
        val summary = PatternSummaryEngine.summarize(project)

        val margin = 72f
        val headerHeight = 110f
        val usableW = (targetWidthPx - margin * 2f).coerceAtLeast(600f)
        val unitPx = (usableW / bounds.width).coerceIn(22f, 96f)
        val chartW = bounds.width * unitPx
        val chartH = bounds.height * unitPx

        val legendItems = summary.byStitchType.size + summary.byColor.size
        val legendCols = 3
        val legendRows = if (options.includeLegend && legendItems > 0) {
            (legendItems + legendCols - 1) / legendCols
        } else {
            0
        }
        val legendHeight = if (legendRows > 0) 90f + legendRows * 52f else 0f

        val totalW = targetWidthPx
        val totalH = (margin * 2f + headerHeight + chartH + legendHeight).roundToInt().coerceAtLeast(600)

        val bitmap = Bitmap.createBitmap(totalW, totalH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(options.backgroundArgb)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF2B2623.toInt()
            textSize = 44f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF6D625A.toInt()
            textSize = 24f
        }
        val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFE4D9CB.toInt()
            strokeWidth = 2f
        }

        // Header
        canvas.drawText(project.name, margin, margin + 40f, titlePaint)
        val meta = "Ganchillo: ${project.hookSizeMm} · Hilo: ${project.yarnWeight} · ${summary.totalStitches} puntos"
        canvas.drawText(meta, margin, margin + 78f, metaPaint)
        canvas.drawLine(margin, margin + 98f, totalW - margin, margin + 98f, dividerPaint)

        val chartOffsetX = (totalW - chartW) / 2f
        val chartOffsetY = margin + headerHeight

        fun wx(x: Float) = chartOffsetX + (x - bounds.minX) * unitPx
        fun wy(y: Float) = chartOffsetY + (y - bounds.minY) * unitPx

        // Guides
        if (options.includeGuides) {
            drawGuides(canvas, project, unitPx, ::wx, ::wy)
        }

        // Stitches
        for (layer in project.layers.filter { it.visible }) {
            for (s in layer.stitches) {
                val color = project.colorFor(s.colorId)
                StitchVectorLibrary.drawAndroidCanvas(
                    canvas = canvas,
                    type = s.type,
                    cx = wx(s.x),
                    cy = wy(s.y),
                    unitSizePx = unitPx * s.scale,
                    rotationDeg = s.rotationDeg,
                    argb = color.argb.toInt(),
                    alpha = layer.opacity
                )
            }
        }

        // Legend
        if (legendRows > 0) {
            val lyStart = chartOffsetY + chartH + 30f
            canvas.drawLine(margin, lyStart, totalW - margin, lyStart, dividerPaint)
            val legendTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF2B2623.toInt()
                textSize = 28f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val itemPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF3B342F.toInt()
                textSize = 22f
            }
            val swatchPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
            val swatchBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                color = 0xFF2B2623.toInt()
                strokeWidth = 2f
            }

            canvas.drawText("Leyenda de puntos y colores", margin, lyStart + 42f, legendTitlePaint)

            val colWidth = usableW / legendCols
            var idx = 0
            for ((type, count) in summary.byStitchType) {
                val col = idx % legendCols
                val row = idx / legendCols
                val lx = margin + col * colWidth
                val ly = lyStart + 92f + row * 52f
                StitchVectorLibrary.drawAndroidCanvas(
                    canvas = canvas,
                    type = type,
                    cx = lx + 18f,
                    cy = ly - 7f,
                    unitSizePx = min(26f, 34f / type.heightUnits.coerceAtLeast(1f)),
                    rotationDeg = 0f,
                    argb = 0xFF2B2623.toInt()
                )
                canvas.drawText("${type.abbrEs} · ${type.labelEs} ($count)", lx + 46f, ly, itemPaint)
                idx++
            }
            for ((yarn, count) in summary.byColor) {
                val col = idx % legendCols
                val row = idx / legendCols
                val lx = margin + col * colWidth
                val ly = lyStart + 92f + row * 52f
                swatchPaint.color = yarn.argb.toInt()
                canvas.drawCircle(lx + 18f, ly - 7f, 12f, swatchPaint)
                canvas.drawCircle(lx + 18f, ly - 7f, 12f, swatchBorder)
                canvas.drawText("${yarn.name} ($count pts)", lx + 46f, ly, itemPaint)
                idx++
            }
        }

        return bitmap
    }

    fun exportToStream(
        project: CrochetProject,
        outputStream: OutputStream,
        options: ExportOptions = ExportOptions()
    ) {
        val bmp = renderBitmap(project, options)
        try {
            bmp.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
            outputStream.flush()
        } finally {
            bmp.recycle()
        }
    }

    internal fun drawGuides(
        canvas: Canvas,
        project: CrochetProject,
        unitPx: Float,
        wx: (Float) -> Float,
        wy: (Float) -> Float
    ) {
        val guidePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFDDD1C2.toInt()
            style = Paint.Style.STROKE
            strokeWidth = 1.6f
        }
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF9C8D80.toInt()
            textSize = (unitPx * 0.34f).coerceIn(10f, 22f)
        }

        when (project.canvasMode) {
            CanvasMode.GRID_ROWS -> {
                val yTop = wy(((project.gridRows - 1) / 2f - (project.gridRows - 1) - 0.5f) * project.stitchAspectRatio)
                val yBot = wy(((project.gridRows - 1) / 2f + 0.5f) * project.stitchAspectRatio)
                val xLeft = wx(-project.gridCols / 2f)
                val xRight = wx(project.gridCols / 2f)

                for (c in 0..project.gridCols) {
                    val x = wx(c - project.gridCols / 2f)
                    canvas.drawLine(x, yTop, x, yBot, guidePaint)
                }
                for (r in 0..project.gridRows) {
                    val y = wy(((project.gridRows - 1) / 2f - r + 0.5f) * project.stitchAspectRatio)
                    canvas.drawLine(xLeft, y, xRight, y, guidePaint)
                }
                for (r in 1..project.gridRows) {
                    val (_, worldY) = project.gridToWorld(0, r)
                    val labelX = if (r % 2 == 1) xRight + 8f else xLeft - 24f
                    canvas.drawText(r.toString(), labelX, wy(worldY) + labelPaint.textSize * 0.35f, labelPaint)
                }
            }

            CanvasMode.RADIAL_ROUNDS -> {
                guidePaint.pathEffect = DashPathEffect(floatArrayOf(8f, 6f), 0f)
                val cx = wx(0f)
                val cy = wy(0f)
                for (round in 1..project.radialRounds) {
                    val radius = round * project.ringSpacing * unitPx
                    canvas.drawCircle(cx, cy, radius, guidePaint)
                    canvas.drawText("V$round", cx + 6f, cy - radius - 4f, labelPaint)
                }
            }

            CanvasMode.FREEFORM -> Unit
        }
    }
}
