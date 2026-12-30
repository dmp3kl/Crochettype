package com.crochetdroid.app.export

import com.crochetdroid.app.engine.PatternSummaryEngine
import com.crochetdroid.app.engine.StitchVectorLibrary
import com.crochetdroid.app.model.CanvasMode
import com.crochetdroid.app.model.CrochetProject
import java.util.Locale

object SvgExporter {

    fun exportToString(
        project: CrochetProject,
        options: ExportOptions = ExportOptions()
    ): String {
        val bounds = ChartBoundsCalculator.calculate(project)
        val summary = PatternSummaryEngine.summarize(project)

        val unitPx = 44f
        val margin = 48f
        val headerHeight = 76f
        val chartW = (bounds.width * unitPx).coerceIn(420f, 3600f)
        val chartH = (bounds.height * unitPx).coerceIn(360f, 3600f)
        val legendItems = summary.byStitchType.size + summary.byColor.size
        val legendHeight = if (options.includeLegend && legendItems > 0) {
            88f + ((legendItems + 2) / 3) * 34f
        } else {
            0f
        }

        val totalW = chartW + margin * 2f
        val totalH = headerHeight + chartH + legendHeight + margin * 2f

        fun wx(x: Float) = margin + (x - bounds.minX) * unitPx
        fun wy(y: Float) = margin + headerHeight + (y - bounds.minY) * unitPx

        val bgHex = String.format("#%06X", options.backgroundArgb and 0x00FFFFFF)
        val sb = StringBuilder()

        sb.appendLine("""<?xml version="1.0" encoding="UTF-8"?>""")
        sb.appendLine(
            """<svg xmlns="http://www.w3.org/2000/svg" width="${fmt(totalW)}" height="${fmt(totalH)}" """ +
                """viewBox="0 0 ${fmt(totalW)} ${fmt(totalH)}">"""
        )
        sb.appendLine("""  <rect width="100%" height="100%" fill="$bgHex"/>""")

        // Title & metadata header
        sb.appendLine(
            """  <text x="${fmt(margin)}" y="${fmt(margin + 24f)}" """ +
                """font-family="sans-serif" font-size="24" font-weight="700" fill="#2B2623">${escapeXml(project.name)}</text>"""
        )
        val meta = "Ganchillo: ${project.hookSizeMm} · Hilo: ${project.yarnWeight} · ${summary.totalStitches} puntos · CrochetDroid"
        sb.appendLine(
            """  <text x="${fmt(margin)}" y="${fmt(margin + 48f)}" """ +
                """font-family="sans-serif" font-size="13" fill="#6D625A">${escapeXml(meta)}</text>"""
        )
        sb.appendLine(
            """  <line x1="${fmt(margin)}" y1="${fmt(margin + 62f)}" x2="${fmt(totalW - margin)}" y2="${fmt(margin + 62f)}" stroke="#E4D9CB" stroke-width="1.5"/>"""
        )

        // Optional guides
        if (options.includeGuides) {
            sb.appendLine("""  <g id="guides" stroke="#DDD1C2" stroke-width="1" fill="none">""")
            when (project.canvasMode) {
                CanvasMode.GRID_ROWS -> {
                    for (c in 0..project.gridCols) {
                        val x = wx(c - project.gridCols / 2f)
                        val yTop = wy(((project.gridRows - 1) / 2f - (project.gridRows - 1) - 0.5f) * project.stitchAspectRatio)
                        val yBot = wy(((project.gridRows - 1) / 2f + 0.5f) * project.stitchAspectRatio)
                        sb.appendLine("""    <line x1="${fmt(x)}" y1="${fmt(yTop)}" x2="${fmt(x)}" y2="${fmt(yBot)}"/>""")
                    }
                    for (r in 0..project.gridRows) {
                        val y = wy(((project.gridRows - 1) / 2f - r + 0.5f) * project.stitchAspectRatio)
                        val xLeft = wx(-project.gridCols / 2f)
                        val xRight = wx(project.gridCols / 2f)
                        sb.appendLine("""    <line x1="${fmt(xLeft)}" y1="${fmt(y)}" x2="${fmt(xRight)}" y2="${fmt(y)}"/>""")
                    }
                }

                CanvasMode.RADIAL_ROUNDS -> {
                    val cx = wx(0f)
                    val cy = wy(0f)
                    for (round in 1..project.radialRounds) {
                        val rPx = round * project.ringSpacing * unitPx
                        sb.appendLine("""    <circle cx="${fmt(cx)}" cy="${fmt(cy)}" r="${fmt(rPx)}" stroke-dasharray="4 4"/>""")
                    }
                }

                CanvasMode.FREEFORM -> Unit
            }
            sb.appendLine("""  </g>""")
        }

        // Stitches layer by layer
        for (layer in project.layers.filter { it.visible }) {
            sb.appendLine("""  <g id="${escapeXml(layer.id)}" data-name="${escapeXml(layer.name)}">""")
            for (s in layer.stitches) {
                val color = project.colorFor(s.colorId)
                sb.append("    ")
                sb.appendLine(
                    StitchVectorLibrary.toSvgGroup(
                        type = s.type,
                        cx = wx(s.x),
                        cy = wy(s.y),
                        unitSizePx = unitPx * s.scale,
                        rotationDeg = s.rotationDeg,
                        hexColor = color.toHexRgb(),
                        alpha = layer.opacity
                    )
                )
            }
            sb.appendLine("""  </g>""")
        }

        // Legend
        if (options.includeLegend && legendItems > 0) {
            val lyStart = margin + headerHeight + chartH + 24f
            sb.appendLine(
                """  <line x1="${fmt(margin)}" y1="${fmt(lyStart - 12f)}" x2="${fmt(totalW - margin)}" y2="${fmt(lyStart - 12f)}" stroke="#E4D9CB" stroke-width="1.5"/>"""
            )
            sb.appendLine(
                """  <text x="${fmt(margin)}" y="${fmt(lyStart + 10f)}" font-family="sans-serif" font-size="14" font-weight="700" fill="#2B2623">Leyenda de puntos y colores</text>"""
            )

            val colWidth = (chartW / 3f).coerceAtLeast(180f)
            var idx = 0
            for ((type, count) in summary.byStitchType) {
                val col = idx % 3
                val row = idx / 3
                val lx = margin + col * colWidth
                val ly = lyStart + 36f + row * 34f
                sb.append("  ")
                sb.appendLine(
                    StitchVectorLibrary.toSvgGroup(
                        type = type,
                        cx = lx + 12f,
                        cy = ly - 4f,
                        unitSizePx = 18f,
                        rotationDeg = 0f,
                        hexColor = "#2B2623"
                    )
                )
                sb.appendLine(
                    """  <text x="${fmt(lx + 30f)}" y="${fmt(ly)}" font-family="sans-serif" font-size="12" fill="#3B342F">${escapeXml("${type.abbrEs} · ${type.labelEs} ($count)")}</text>"""
                )
                idx++
            }
            for ((yarn, count) in summary.byColor) {
                val col = idx % 3
                val row = idx / 3
                val lx = margin + col * colWidth
                val ly = lyStart + 36f + row * 34f
                sb.appendLine(
                    """  <circle cx="${fmt(lx + 12f)}" cy="${fmt(ly - 4f)}" r="8" fill="${yarn.toHexRgb()}" stroke="#2B2623" stroke-width="1"/>"""
                )
                sb.appendLine(
                    """  <text x="${fmt(lx + 30f)}" y="${fmt(ly)}" font-family="sans-serif" font-size="12" fill="#3B342F">${escapeXml("${yarn.name} ($count pts)")}</text>"""
                )
                idx++
            }
        }

        sb.appendLine("</svg>")
        return sb.toString()
    }

    private fun fmt(v: Float): String = String.format(Locale.US, "%.2f", v)

    private fun escapeXml(input: String): String =
        input
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&apos;")
}
