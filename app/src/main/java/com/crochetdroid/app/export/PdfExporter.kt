package com.crochetdroid.app.export

import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.crochetdroid.app.engine.PatternSummaryEngine
import com.crochetdroid.app.engine.StitchVectorLibrary
import com.crochetdroid.app.model.CrochetProject
import java.io.OutputStream
import kotlin.math.min

/**
 * Generates a clean printable A4 PDF document (595 x 842 pt):
 * - Page 1: Title, metadata, full vector diagram and symbol/color legend
 * - Page 2+: Row-by-row / round-by-round written pattern instructions
 */
object PdfExporter {

    private const val PAGE_W = 595
    private const val PAGE_H = 842
    private const val MARGIN = 36f

    fun exportToStream(
        project: CrochetProject,
        outputStream: OutputStream,
        options: ExportOptions = ExportOptions()
    ) {
        val pdf = PdfDocument()
        val bounds = ChartBoundsCalculator.calculate(project)
        val summary = PatternSummaryEngine.summarize(project)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF2B2623.toInt()
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF6D625A.toInt()
            textSize = 10.5f
        }
        val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF2B2623.toInt()
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF3B342F.toInt()
            textSize = 10f
        }
        val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFE4D9CB.toInt()
            strokeWidth = 1f
        }

        // Page 1: Diagram + Legend
        val page1Info = PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, 1).create()
        val page1 = pdf.startPage(page1Info)
        val c1 = page1.canvas
        c1.drawColor(options.backgroundArgb)

        c1.drawText(project.name, MARGIN, MARGIN + 18f, titlePaint)
        val meta = "${project.canvasMode.labelEs} · Ganchillo ${project.hookSizeMm} · ${project.yarnWeight} · ${summary.totalStitches} puntos"
        c1.drawText(meta, MARGIN, MARGIN + 35f, subtitlePaint)
        c1.drawLine(MARGIN, MARGIN + 45f, PAGE_W - MARGIN, MARGIN + 45f, dividerPaint)

        val legendReserve = if (options.includeLegend) 180f else 24f
        val chartBoxTop = MARGIN + 58f
        val chartBoxW = PAGE_W - MARGIN * 2f
        val chartBoxH = (PAGE_H - chartBoxTop - legendReserve - MARGIN).coerceAtLeast(240f)

        val unitPx = min(chartBoxW / bounds.width, chartBoxH / bounds.height).coerceIn(6f, 44f)
        val drawW = bounds.width * unitPx
        val drawH = bounds.height * unitPx
        val offsetX = MARGIN + (chartBoxW - drawW) / 2f
        val offsetY = chartBoxTop + (chartBoxH - drawH) / 2f

        fun wx(x: Float) = offsetX + (x - bounds.minX) * unitPx
        fun wy(y: Float) = offsetY + (y - bounds.minY) * unitPx

        if (options.includeGuides) {
            PngExporter.drawGuides(c1, project, unitPx, ::wx, ::wy)
        }

        for (layer in project.layers.filter { it.visible }) {
            for (s in layer.stitches) {
                val color = project.colorFor(s.colorId)
                StitchVectorLibrary.drawAndroidCanvas(
                    canvas = c1,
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

        if (options.includeLegend) {
            val legendTop = PAGE_H - legendReserve - MARGIN + 8f
            c1.drawLine(MARGIN, legendTop, PAGE_W - MARGIN, legendTop, dividerPaint)
            c1.drawText("Leyenda de símbolos y colores", MARGIN, legendTop + 18f, sectionPaint)

            val swatchPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
            val swatchBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                color = 0xFF2B2623.toInt()
                strokeWidth = 0.8f
            }

            val cols = 3
            val colW = chartBoxW / cols
            var idx = 0
            for ((type, count) in summary.byStitchType) {
                val col = idx % cols
                val row = idx / cols
                val lx = MARGIN + col * colW
                val ly = legendTop + 40f + row * 22f
                if (ly < PAGE_H - MARGIN) {
                    StitchVectorLibrary.drawAndroidCanvas(
                        canvas = c1,
                        type = type,
                        cx = lx + 9f,
                        cy = ly - 3f,
                        unitSizePx = min(13f, 16f / type.heightUnits.coerceAtLeast(1f)),
                        rotationDeg = 0f,
                        argb = 0xFF2B2623.toInt()
                    )
                    c1.drawText("${type.abbrEs} · ${type.labelEs} ($count)", lx + 24f, ly, bodyPaint)
                }
                idx++
            }
            for ((yarn, count) in summary.byColor) {
                val col = idx % cols
                val row = idx / cols
                val lx = MARGIN + col * colW
                val ly = legendTop + 40f + row * 22f
                if (ly < PAGE_H - MARGIN) {
                    swatchPaint.color = yarn.argb.toInt()
                    c1.drawCircle(lx + 9f, ly - 3f, 5.5f, swatchPaint)
                    c1.drawCircle(lx + 9f, ly - 3f, 5.5f, swatchBorder)
                    c1.drawText("${yarn.name} ($count pts)", lx + 24f, ly, bodyPaint)
                }
                idx++
            }
        }

        pdf.finishPage(page1)

        // Page 2+: Row-by-row summary
        if (options.includeRowSummary && summary.rows.isNotEmpty()) {
            var pageNumber = 2
            var currentPage = pdf.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, pageNumber).create())
            var canvas = currentPage.canvas
            canvas.drawColor(options.backgroundArgb)
            canvas.drawText("${project.name} — Resumen por fila / vuelta", MARGIN, MARGIN + 18f, sectionPaint)
            canvas.drawLine(MARGIN, MARGIN + 28f, PAGE_W - MARGIN, MARGIN + 28f, dividerPaint)
            var y = MARGIN + 48f

            val maxLineWidth = PAGE_W - MARGIN * 2f
            for (rowSummary in summary.rows) {
                val wrapped = wrapText(rowSummary.readableInstructionEs, bodyPaint, maxLineWidth)
                for (line in wrapped) {
                    if (y > PAGE_H - MARGIN - 16f) {
                        pdf.finishPage(currentPage)
                        pageNumber++
                        currentPage = pdf.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, pageNumber).create())
                        canvas = currentPage.canvas
                        canvas.drawColor(options.backgroundArgb)
                        y = MARGIN + 20f
                    }
                    canvas.drawText(line, MARGIN, y, bodyPaint)
                    y += 16f
                }
                y += 4f
            }

            pdf.finishPage(currentPage)
        }

        try {
            pdf.writeTo(outputStream)
            outputStream.flush()
        } finally {
            pdf.close()
        }
    }

    private fun wrapText(text: String, paint: Paint, maxWidth: Float): List<String> {
        val words = text.split(" ")
        val lines = mutableListOf<String>()
        var current = StringBuilder()
        for (word in words) {
            val candidate = if (current.isEmpty()) word else "$current $word"
            if (paint.measureText(candidate) <= maxWidth) {
                current = StringBuilder(candidate)
            } else {
                if (current.isNotEmpty()) lines.add(current.toString())
                current = StringBuilder(word)
            }
        }
        if (current.isNotEmpty()) lines.add(current.toString())
        return lines
    }
}
