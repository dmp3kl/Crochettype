package com.crochetdroid.app.engine

import com.crochetdroid.app.model.CanvasMode
import com.crochetdroid.app.model.CrochetProject
import com.crochetdroid.app.model.PlacedStitch
import com.crochetdroid.app.model.StitchType
import com.crochetdroid.app.model.YarnColor

data class RowSummary(
    val rowOrRound: Int,
    val totalStitches: Int,
    val stitchBreakdown: Map<StitchType, Int>,
    val colorBreakdown: Map<String, Int>,
    val readableInstructionEs: String
)

data class PatternSummary(
    val totalStitches: Int,
    val byStitchType: Map<StitchType, Int>,
    val byColor: Map<YarnColor, Int>,
    val rows: List<RowSummary>
)

object PatternSummaryEngine {

    fun summarize(project: CrochetProject): PatternSummary {
        val stitches = project.allVisibleStitches().map { it.second }
        val byType = linkedMapOf<StitchType, Int>()
        val byColorId = linkedMapOf<String, Int>()

        for (s in stitches) {
            byType[s.type] = (byType[s.type] ?: 0) + 1
            byColorId[s.colorId] = (byColorId[s.colorId] ?: 0) + 1
        }

        val byColor = linkedMapOf<YarnColor, Int>()
        for ((cid, count) in byColorId) {
            val yarn = project.colorFor(cid)
            byColor[yarn] = (byColor[yarn] ?: 0) + count
        }

        val grouped = stitches.groupBy { it.rowOrRound }.toSortedMap()
        val rowPrefix = if (project.canvasMode == CanvasMode.RADIAL_ROUNDS) "Vuelta" else "Fila"

        val rowSummaries = grouped.map { (rowNum, rowStitches) ->
            val ordered = orderStitchesForReading(project, rowNum, rowStitches)
            val rTypes = linkedMapOf<StitchType, Int>()
            val rColors = linkedMapOf<String, Int>()
            for (s in ordered) {
                rTypes[s.type] = (rTypes[s.type] ?: 0) + 1
                rColors[s.colorId] = (rColors[s.colorId] ?: 0) + 1
            }

            // Run-length encode consecutive identical stitches for a compact readable instruction
            val rle = buildRleInstruction(ordered, project)

            RowSummary(
                rowOrRound = rowNum,
                totalStitches = ordered.size,
                stitchBreakdown = rTypes,
                colorBreakdown = rColors,
                readableInstructionEs = "$rowPrefix $rowNum (${ordered.size} pts): $rle"
            )
        }

        return PatternSummary(
            totalStitches = stitches.size,
            byStitchType = byType,
            byColor = byColor,
            rows = rowSummaries
        )
    }

    private fun orderStitchesForReading(
        project: CrochetProject,
        rowNum: Int,
        stitches: List<PlacedStitch>
    ): List<PlacedStitch> {
        return when (project.canvasMode) {
            CanvasMode.RADIAL_ROUNDS -> {
                // Counter-clockwise starting from 12 o'clock (top) or standard crochet order
                stitches.sortedBy { s ->
                    val angle = Math.toDegrees(kotlin.math.atan2(s.y.toDouble(), s.x.toDouble()))
                    (angle + 450.0) % 360.0
                }
            }

            CanvasMode.GRID_ROWS -> {
                // Standard crochet rows alternate right-to-left (odd) and left-to-right (even)
                if (rowNum % 2 == 1) {
                    stitches.sortedByDescending { it.x }
                } else {
                    stitches.sortedBy { it.x }
                }
            }

            CanvasMode.FREEFORM -> stitches.sortedBy { it.x }
        }
    }

    private fun buildRleInstruction(
        ordered: List<PlacedStitch>,
        project: CrochetProject
    ): String {
        if (ordered.isEmpty()) return "Sin puntos"
        val distinctColors = ordered.map { it.colorId }.distinct().size
        val includeColorName = distinctColors > 1

        val tokens = mutableListOf<String>()
        var idx = 0
        while (idx < ordered.size) {
            val current = ordered[idx]
            var count = 1
            while (idx + count < ordered.size &&
                ordered[idx + count].type == current.type &&
                (!includeColorName || ordered[idx + count].colorId == current.colorId)
            ) {
                count++
            }
            val colorSuffix = if (includeColorName) {
                " [${project.colorFor(current.colorId).name}]"
            } else {
                ""
            }
            tokens.add("$count ${current.type.abbrEs}$colorSuffix")
            idx += count
        }
        return tokens.joinToString(", ")
    }
}
