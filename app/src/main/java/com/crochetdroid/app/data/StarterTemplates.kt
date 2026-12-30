package com.crochetdroid.app.data

import com.crochetdroid.app.model.CanvasMode
import com.crochetdroid.app.model.ChartLayer
import com.crochetdroid.app.model.CrochetProject
import com.crochetdroid.app.model.PlacedStitch
import com.crochetdroid.app.model.StitchType
import com.crochetdroid.app.model.SymmetryMode
import com.crochetdroid.app.model.YarnPalettes
import kotlin.math.cos
import kotlin.math.sin

object StarterTemplates {

    fun all(): List<CrochetProject> = listOf(
        radialMandalaSample(),
        laceRowSample(),
        tapestryHeartSample()
    )

    fun radialMandalaSample(): CrochetProject {
        val palette = YarnPalettes.terracotta.colors
        val cInk = palette[0].id
        val cTerra = palette[1].id
        val cOchre = palette[2].id
        val cSage = palette[3].id
        val spacing = 1.45f

        val baseStitches = mutableListOf<PlacedStitch>()
        // Magic ring at center
        baseStitches.add(
            PlacedStitch(
                type = StitchType.MAGIC_RING,
                x = 0f,
                y = 0f,
                rotationDeg = 0f,
                colorId = cInk,
                rowOrRound = 1
            )
        )

        // Round 1: 12 single crochets
        val r1 = spacing * 1f
        for (i in 0 until 12) {
            val angleDeg = i * 30f - 90f
            val rad = Math.toRadians(angleDeg.toDouble())
            baseStitches.add(
                PlacedStitch(
                    type = StitchType.SINGLE_CROCHET,
                    x = (cos(rad) * r1).toFloat(),
                    y = (sin(rad) * r1).toFloat(),
                    rotationDeg = angleDeg + 90f,
                    colorId = cTerra,
                    rowOrRound = 1
                )
            )
        }

        // Round 2: 12 double crochets alternating with 12 chains
        val r2 = spacing * 2.15f
        for (i in 0 until 24) {
            val angleDeg = i * 15f - 90f
            val rad = Math.toRadians(angleDeg.toDouble())
            val isDc = i % 2 == 0
            baseStitches.add(
                PlacedStitch(
                    type = if (isDc) StitchType.DOUBLE_CROCHET else StitchType.CHAIN,
                    x = (cos(rad) * r2).toFloat(),
                    y = (sin(rad) * r2).toFloat(),
                    rotationDeg = angleDeg + 90f,
                    colorId = if (isDc) cOchre else cInk,
                    rowOrRound = 2
                )
            )
        }

        // Round 3: 12 3-dc shells + 12 chains
        val borderStitches = mutableListOf<PlacedStitch>()
        val r3 = spacing * 3.55f
        for (i in 0 until 12) {
            val angleDeg = i * 30f - 90f
            val rad = Math.toRadians(angleDeg.toDouble())
            borderStitches.add(
                PlacedStitch(
                    type = StitchType.SHELL_3DC,
                    x = (cos(rad) * r3).toFloat(),
                    y = (sin(rad) * r3).toFloat(),
                    rotationDeg = angleDeg + 90f,
                    colorId = cTerra,
                    rowOrRound = 3
                )
            )
        }

        // Round 4: Picot finish
        val r4 = spacing * 4.75f
        for (i in 0 until 12) {
            val angleDeg = i * 30f - 90f
            val rad = Math.toRadians(angleDeg.toDouble())
            borderStitches.add(
                PlacedStitch(
                    type = StitchType.PICOT,
                    x = (cos(rad) * r4).toFloat(),
                    y = (sin(rad) * r4).toFloat(),
                    rotationDeg = angleDeg + 90f,
                    colorId = cSage,
                    rowOrRound = 4
                )
            )
        }

        return CrochetProject(
            id = "starter_mandala_sol",
            name = "Mandala Sol (Ejemplo)",
            description = "Posavasos radial de 4 vueltas con abanicos y borde picot.",
            canvasMode = CanvasMode.RADIAL_ROUNDS,
            radialRounds = 5,
            ringSpacing = spacing,
            symmetryMode = SymmetryMode.RADIAL,
            radialSymmetryOrder = 6,
            hookSizeMm = "3.5 mm",
            yarnWeight = "Algodón 8/6",
            palette = palette,
            layers = listOf(
                ChartLayer(id = "l_center", name = "Centro (V1-V2)", stitches = baseStitches),
                ChartLayer(id = "l_petals", name = "Pétalos y borde (V3-V4)", stitches = borderStitches)
            ),
            activeLayerId = "l_petals"
        )
    }

    fun laceRowSample(): CrochetProject {
        val palette = YarnPalettes.nordic.colors
        val cNavy = palette[0].id
        val cPine = palette[1].id
        val cMustard = palette[3].id
        val cols = 13
        val rows = 6

        val base = CrochetProject(
            id = "starter_calado_filas",
            name = "Muestra Punto Calado",
            description = "Diagrama en filas combinando cadenetas, varetas y abanicos.",
            canvasMode = CanvasMode.GRID_ROWS,
            gridCols = cols,
            gridRows = rows,
            stitchAspectRatio = 1.6f,
            symmetryMode = SymmetryMode.HORIZONTAL,
            hookSizeMm = "4.0 mm",
            yarnWeight = "Algodón peinado",
            palette = palette
        )

        val stitches = mutableListOf<PlacedStitch>()
        // Row 1: foundation chains
        for (c in 0 until cols) {
            val (wx, wy) = base.gridToWorld(c, 1)
            stitches.add(PlacedStitch(type = StitchType.CHAIN, x = wx, y = wy, colorId = cNavy, rowOrRound = 1))
        }
        // Row 2: single crochet
        for (c in 0 until cols) {
            val (wx, wy) = base.gridToWorld(c, 2)
            stitches.add(PlacedStitch(type = StitchType.SINGLE_CROCHET, x = wx, y = wy, colorId = cNavy, rowOrRound = 2))
        }
        // Row 3: dc + ch mesh
        for (c in 0 until cols) {
            val (wx, wy) = base.gridToWorld(c, 3)
            val type = if (c % 2 == 0) StitchType.DOUBLE_CROCHET else StitchType.CHAIN
            stitches.add(PlacedStitch(type = type, x = wx, y = wy, colorId = cPine, rowOrRound = 3))
        }
        // Row 4: shells spaced every 4 stitches
        for (c in 0 until cols) {
            val (wx, wy) = base.gridToWorld(c, 4)
            val type = when {
                c == 0 || c == cols - 1 -> StitchType.DOUBLE_CROCHET
                c % 4 == 2 -> StitchType.SHELL_3DC
                c % 4 == 0 -> StitchType.SINGLE_CROCHET
                else -> null
            }
            if (type != null) {
                stitches.add(PlacedStitch(type = type, x = wx, y = wy, colorId = cMustard, rowOrRound = 4))
            }
        }
        // Row 5: clusters
        for (c in 0 until cols) {
            val (wx, wy) = base.gridToWorld(c, 5)
            val type = when {
                c == 0 || c == cols - 1 -> StitchType.DOUBLE_CROCHET
                c % 4 == 0 -> StitchType.CLUSTER_3DC
                c % 2 == 1 -> StitchType.CHAIN
                else -> null
            }
            if (type != null) {
                stitches.add(PlacedStitch(type = type, x = wx, y = wy, colorId = cPine, rowOrRound = 5))
            }
        }

        return base.copy(
            layers = listOf(ChartLayer(id = "l_rows", name = "Trama principal", stitches = stitches)),
            activeLayerId = "l_rows"
        )
    }

    fun tapestryHeartSample(): CrochetProject {
        val palette = YarnPalettes.terracotta.colors
        val cCream = palette[4].id
        val cTerra = palette[1].id
        val cInk = palette[0].id

        val heartMask = listOf(
            ".............",
            "..xxx...xxx..",
            ".xxxxx.xxxxx.",
            ".xxxxxxxxxxx.",
            ".xxxxxxxxxxx.",
            "..xxxxxxxxx..",
            "...xxxxxxx...",
            "....xxxxx....",
            ".....xxx.....",
            "......x......",
            "............."
        )
        val rows = heartMask.size
        val cols = heartMask.first().length

        val base = CrochetProject(
            id = "starter_tapestry_corazon",
            name = "Tapestry Corazón",
            description = "Cuadrícula de colorwork lista para probar el Modo Tejido.",
            canvasMode = CanvasMode.GRID_ROWS,
            gridCols = cols,
            gridRows = rows,
            stitchAspectRatio = 1.0f,
            symmetryMode = SymmetryMode.HORIZONTAL,
            hookSizeMm = "3.0 mm",
            yarnWeight = "Algodón 8/3",
            palette = palette
        )

        val stitches = mutableListOf<PlacedStitch>()
        for (imgY in 0 until rows) {
            val crochetRow = rows - imgY
            for (c in 0 until cols) {
                val (wx, wy) = base.gridToWorld(c, crochetRow)
                val ch = heartMask[imgY][c]
                val isBorder = imgY == 0 || imgY == rows - 1 || c == 0 || c == cols - 1
                val color = when {
                    ch == 'x' -> cTerra
                    isBorder -> cInk
                    else -> cCream
                }
                stitches.add(
                    PlacedStitch(
                        type = StitchType.COLOR_BLOCK,
                        x = wx,
                        y = wy,
                        colorId = color,
                        rowOrRound = crochetRow
                    )
                )
            }
        }

        return base.copy(
            layers = listOf(ChartLayer(id = "l_tapestry", name = "Tapestry", stitches = stitches)),
            activeLayerId = "l_tapestry"
        )
    }
}
