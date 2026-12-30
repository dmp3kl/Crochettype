package com.crochetdroid.app.model

import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
enum class CanvasMode(val labelEs: String, val subtitleEs: String) {
    GRID_ROWS("Filas (Cuadrícula)", "Ideal para paños, bufandas, filet y tapestry"),
    RADIAL_ROUNDS("En redondo (Radial)", "Ideal para mandalas, grannies, posavasos y amigurumis"),
    FREEFORM("Lienzo libre", "Colocá símbolos en cualquier posición y ángulo")
}

@Serializable
enum class SymmetryMode(val labelEs: String) {
    NONE("Sin simetría"),
    HORIZONTAL("Espejo Horizontal"),
    VERTICAL("Espejo Vertical"),
    QUAD("Cuádruple (4x)"),
    RADIAL("Radial (N ejes)")
}

@Serializable
data class PlacedStitch(
    val id: String = UUID.randomUUID().toString(),
    val type: StitchType,
    val x: Float,
    val y: Float,
    val rotationDeg: Float = 0f,
    val scale: Float = 1f,
    val colorId: String,
    val rowOrRound: Int = 1
)

@Serializable
data class ChartLayer(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val visible: Boolean = true,
    val locked: Boolean = false,
    val opacity: Float = 1f,
    val stitches: List<PlacedStitch> = emptyList()
)

@Serializable
data class CrochetProgress(
    val currentRowOrRound: Int = 1,
    val currentStitchIndex: Int = 0,
    val completedRows: Set<Int> = emptySet(),
    val rowNotes: Map<Int, String> = emptyMap()
)

@Serializable
data class CrochetProject(
    val id: String = UUID.randomUUID().toString(),
    val schemaVersion: Int = 1,
    val name: String,
    val description: String = "",
    val canvasMode: CanvasMode = CanvasMode.GRID_ROWS,
    val gridCols: Int = 20,
    val gridRows: Int = 20,
    val stitchAspectRatio: Float = 1.0f,
    val radialRounds: Int = 8,
    val ringSpacing: Float = 1.35f,
    val symmetryMode: SymmetryMode = SymmetryMode.NONE,
    val radialSymmetryOrder: Int = 6,
    val hookSizeMm: String = "3.5 mm",
    val yarnWeight: String = "Algodón 4/6",
    val palette: List<YarnColor> = YarnPalettes.defaultColors(),
    val layers: List<ChartLayer> = listOf(ChartLayer(id = "layer_base", name = "Capa base")),
    val activeLayerId: String = "layer_base",
    val progress: CrochetProgress = CrochetProgress(),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun activeLayer(): ChartLayer =
        layers.firstOrNull { it.id == activeLayerId } ?: layers.first()

    fun colorFor(colorId: String): YarnColor =
        palette.firstOrNull { it.id == colorId } ?: palette.firstOrNull()
            ?: YarnColor("fallback", "Grafito", 0xFF2B2623)

    fun allVisibleStitches(): List<Pair<ChartLayer, PlacedStitch>> =
        layers.filter { it.visible }.flatMap { layer ->
            layer.stitches.map { stitch -> layer to stitch }
        }

    fun maxRowOrRound(): Int {
        val fromStitches = layers.flatMap { it.stitches }.maxOfOrNull { it.rowOrRound } ?: 1
        return maxOf(
            fromStitches,
            when (canvasMode) {
                CanvasMode.GRID_ROWS -> gridRows
                CanvasMode.RADIAL_ROUNDS -> radialRounds
                CanvasMode.FREEFORM -> fromStitches
            }
        ).coerceAtLeast(1)
    }

    /**
     * Converts 0-based grid column and 1-based bottom-to-top row to centered world coordinates.
     */
    fun gridToWorld(col: Int, row: Int): Pair<Float, Float> {
        val x = col - (gridCols - 1) / 2f
        val y = ((gridRows - 1) / 2f - (row - 1)) * stitchAspectRatio
        return x to y
    }

    /**
     * Converts centered world coordinates to nearest 0-based column and 1-based bottom-to-top row.
     */
    fun worldToGrid(x: Float, y: Float): Pair<Int, Int> {
        val col = kotlin.math.round(x + (gridCols - 1) / 2f).toInt()
        val row = kotlin.math.round((gridRows - 1) / 2f - (y / stitchAspectRatio)).toInt() + 1
        return col to row
    }
}
