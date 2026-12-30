package com.crochetdroid.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.crochetdroid.app.data.ProjectRepository
import com.crochetdroid.app.engine.HistoryManager
import com.crochetdroid.app.engine.ImageConversionResult
import com.crochetdroid.app.engine.SymmetryEngine
import com.crochetdroid.app.model.CanvasMode
import com.crochetdroid.app.model.ChartLayer
import com.crochetdroid.app.model.CrochetProject
import com.crochetdroid.app.model.PlacedStitch
import com.crochetdroid.app.model.StitchType
import com.crochetdroid.app.model.SymmetryMode
import com.crochetdroid.app.model.YarnColor
import com.crochetdroid.app.model.YarnPalettes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

enum class EditorTool(val labelEs: String) {
    DRAW("Dibujar"),
    ERASE("Borrar"),
    SELECT("Seleccionar"),
    EYEDROPPER("Cuentagotas"),
    PAN("Mover")
}

data class EditorUiState(
    val project: CrochetProject? = null,
    val selectedTool: EditorTool = EditorTool.DRAW,
    val selectedStitchType: StitchType = StitchType.DOUBLE_CROCHET,
    val selectedColorId: String = "",
    val selectedPlacedStitchId: String? = null,
    val manualRowOrRound: Int = 1,
    val showGuides: Boolean = true,
    val showSymmetryAxes: Boolean = true,
    val canUndo: Boolean = false,
    val canRedo: Boolean = false,
    val statusMessage: String? = null
)

class CrochetAppViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ProjectRepository(application.applicationContext)

    private val _projects = MutableStateFlow<List<CrochetProject>>(emptyList())
    val projects: StateFlow<List<CrochetProject>> = _projects.asStateFlow()

    private val _editorState = MutableStateFlow(EditorUiState())
    val editorState: StateFlow<EditorUiState> = _editorState.asStateFlow()

    private var history: HistoryManager<CrochetProject>? = null

    init {
        refreshProjects()
    }

    fun refreshProjects() {
        viewModelScope.launch(Dispatchers.IO) {
            _projects.value = repository.loadAll()
        }
    }

    fun openProject(projectId: String) {
        val loaded = repository.loadById(projectId) ?: return
        history = HistoryManager(loaded)
        _editorState.value = EditorUiState(
            project = loaded,
            selectedStitchType = if (loaded.canvasMode == CanvasMode.RADIAL_ROUNDS) {
                StitchType.DOUBLE_CROCHET
            } else {
                StitchType.SINGLE_CROCHET
            },
            selectedColorId = loaded.palette.firstOrNull()?.id.orEmpty(),
            canUndo = false,
            canRedo = false
        )
    }

    fun createNewProject(
        name: String,
        canvasMode: CanvasMode,
        gridCols: Int,
        gridRows: Int,
        radialRounds: Int,
        symmetryMode: SymmetryMode,
        radialOrder: Int,
        hookSizeMm: String,
        paletteId: String
    ): CrochetProject {
        val chosenPalette = YarnPalettes.all.firstOrNull { it.id == paletteId }?.colors
            ?: YarnPalettes.defaultColors()
        val initialStitches = if (canvasMode == CanvasMode.RADIAL_ROUNDS) {
            listOf(
                PlacedStitch(
                    type = StitchType.MAGIC_RING,
                    x = 0f,
                    y = 0f,
                    colorId = chosenPalette.first().id,
                    rowOrRound = 1
                )
            )
        } else {
            emptyList()
        }

        val project = CrochetProject(
            name = name.trim().ifEmpty { "Nuevo patrón" },
            canvasMode = canvasMode,
            gridCols = gridCols.coerceIn(5, 100),
            gridRows = gridRows.coerceIn(5, 100),
            radialRounds = radialRounds.coerceIn(2, 24),
            symmetryMode = symmetryMode,
            radialSymmetryOrder = radialOrder.coerceIn(2, 16),
            hookSizeMm = hookSizeMm.ifBlank { "3.5 mm" },
            palette = chosenPalette,
            layers = listOf(ChartLayer(id = "layer_base", name = "Capa base", stitches = initialStitches)),
            activeLayerId = "layer_base"
        )
        val saved = repository.save(project)
        refreshProjects()
        openProject(saved.id)
        return saved
    }

    fun duplicateProject(project: CrochetProject) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.duplicate(project)
            _projects.value = repository.loadAll()
        }
    }

    fun deleteProject(projectId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.delete(projectId)
            _projects.value = repository.loadAll()
        }
    }

    fun showStatusMessage(message: String) {
        _editorState.update { it.copy(statusMessage = message) }
    }

    fun clearStatusMessage() {
        _editorState.update { it.copy(statusMessage = null) }
    }

    fun setTool(tool: EditorTool) {
        _editorState.update {
            it.copy(
                selectedTool = tool,
                selectedPlacedStitchId = if (tool == EditorTool.SELECT) it.selectedPlacedStitchId else null
            )
        }
    }

    fun setStitchType(type: StitchType) {
        _editorState.update {
            it.copy(
                selectedStitchType = type,
                selectedTool = if (it.selectedTool == EditorTool.ERASE || it.selectedTool == EditorTool.EYEDROPPER) {
                    EditorTool.DRAW
                } else {
                    it.selectedTool
                }
            )
        }
    }

    fun setSelectedColor(colorId: String) {
        _editorState.update { it.copy(selectedColorId = colorId) }
    }

    fun toggleGuides() {
        _editorState.update { it.copy(showGuides = !it.showGuides) }
    }

    fun toggleSymmetryAxes() {
        _editorState.update { it.copy(showSymmetryAxes = !it.showSymmetryAxes) }
    }

    fun setManualRowOrRound(row: Int) {
        _editorState.update { it.copy(manualRowOrRound = row.coerceIn(1, 200)) }
    }

    fun undo() {
        val h = history ?: return
        val prev = h.undo() ?: return
        persistAndSync(prev, pushToHistory = false)
    }

    fun redo() {
        val h = history ?: return
        val next = h.redo() ?: return
        persistAndSync(next, pushToHistory = false)
    }

    fun handleCanvasTap(worldX: Float, worldY: Float) {
        val state = _editorState.value
        val project = state.project ?: return
        when (state.selectedTool) {
            EditorTool.DRAW -> placeStitchAt(worldX, worldY)
            EditorTool.ERASE -> eraseAt(worldX, worldY)
            EditorTool.SELECT -> selectStitchAt(worldX, worldY)
            EditorTool.EYEDROPPER -> pickColorAndStitchAt(worldX, worldY)
            EditorTool.PAN -> Unit
        }
    }

    fun placeStitchAt(rawWorldX: Float, rawWorldY: Float) {
        val state = _editorState.value
        val project = state.project ?: return
        val activeLayer = project.activeLayer()
        if (activeLayer.locked || !activeLayer.visible) {
            _editorState.update { it.copy(statusMessage = "La capa activa está bloqueada u oculta") }
            return
        }

        val snapped = snapPlacement(project, rawWorldX, rawWorldY, state.manualRowOrRound)
        val colorId = state.selectedColorId.ifEmpty { project.palette.firstOrNull()?.id.orEmpty() }
        val baseStitch = PlacedStitch(
            type = state.selectedStitchType,
            x = snapped.x,
            y = snapped.y,
            rotationDeg = snapped.rotationDeg,
            colorId = colorId,
            rowOrRound = snapped.rowOrRound
        )

        val expanded = SymmetryEngine.expand(
            base = baseStitch,
            mode = project.symmetryMode,
            radialOrder = project.radialSymmetryOrder
        )

        val replaceRadius = 0.42f
        val remaining = activeLayer.stitches.filterNot { existing ->
            expanded.any { target -> hypot(existing.x - target.x, existing.y - target.y) < replaceRadius }
        }

        val updatedLayers = project.layers.map { layer ->
            if (layer.id == activeLayer.id) {
                layer.copy(stitches = remaining + expanded)
            } else {
                layer
            }
        }
        persistAndSync(project.copy(layers = updatedLayers))
    }

    fun eraseAt(rawWorldX: Float, rawWorldY: Float) {
        val state = _editorState.value
        val project = state.project ?: return
        val activeLayer = project.activeLayer()
        if (activeLayer.locked || !activeLayer.visible) return

        val points = SymmetryEngine.expandPoint(
            x = rawWorldX,
            y = rawWorldY,
            mode = project.symmetryMode,
            radialOrder = project.radialSymmetryOrder
        )
        val hitRadius = 0.62f
        val filtered = activeLayer.stitches.filterNot { stitch ->
            points.any { (px, py) -> hypot(stitch.x - px, stitch.y - py) < hitRadius }
        }
        if (filtered.size == activeLayer.stitches.size) return

        val updatedLayers = project.layers.map { layer ->
            if (layer.id == activeLayer.id) layer.copy(stitches = filtered) else layer
        }
        persistAndSync(project.copy(layers = updatedLayers))
    }

    private fun selectStitchAt(worldX: Float, worldY: Float) {
        val project = _editorState.value.project ?: return
        val activeLayer = project.activeLayer()
        val hit = activeLayer.stitches.minByOrNull { hypot(it.x - worldX, it.y - worldY) }
        val chosen = if (hit != null && hypot(hit.x - worldX, hit.y - worldY) < 0.75f) hit.id else null
        _editorState.update { it.copy(selectedPlacedStitchId = chosen) }
    }

    private fun pickColorAndStitchAt(worldX: Float, worldY: Float) {
        val project = _editorState.value.project ?: return
        val hit = project.allVisibleStitches()
            .map { it.second }
            .minByOrNull { hypot(it.x - worldX, it.y - worldY) }
        if (hit != null && hypot(hit.x - worldX, hit.y - worldY) < 0.8f) {
            _editorState.update {
                it.copy(
                    selectedStitchType = hit.type,
                    selectedColorId = hit.colorId,
                    selectedTool = EditorTool.DRAW,
                    statusMessage = "Tomado: ${hit.type.labelEs} · ${project.colorFor(hit.colorId).name}"
                )
            }
        }
    }

    fun rotateSelectedStitch(deltaDeg: Float) {
        val state = _editorState.value
        val project = state.project ?: return
        val selectedId = state.selectedPlacedStitchId ?: return
        val activeLayer = project.activeLayer()
        if (activeLayer.locked) return

        val updatedLayers = project.layers.map { layer ->
            if (layer.id == activeLayer.id) {
                layer.copy(
                    stitches = layer.stitches.map { s ->
                        if (s.id == selectedId) {
                            s.copy(rotationDeg = SymmetryEngine.normalizeAngle(s.rotationDeg + deltaDeg))
                        } else {
                            s
                        }
                    }
                )
            } else {
                layer
            }
        }
        persistAndSync(project.copy(layers = updatedLayers))
    }

    fun deleteSelectedStitch() {
        val state = _editorState.value
        val project = state.project ?: return
        val selectedId = state.selectedPlacedStitchId ?: return
        val activeLayer = project.activeLayer()
        if (activeLayer.locked) return

        val updatedLayers = project.layers.map { layer ->
            if (layer.id == activeLayer.id) {
                layer.copy(stitches = layer.stitches.filterNot { it.id == selectedId })
            } else {
                layer
            }
        }
        _editorState.update { it.copy(selectedPlacedStitchId = null) }
        persistAndSync(project.copy(layers = updatedLayers))
    }

    /**
     * Fills an entire radial round with [count] evenly-spaced stitches oriented radially outward.
     */
    fun fillRadialRound(round: Int, count: Int) {
        val state = _editorState.value
        val project = state.project ?: return
        val activeLayer = project.activeLayer()
        if (activeLayer.locked) return

        val safeRound = round.coerceIn(1, 24)
        val safeCount = count.coerceIn(3, 72)
        val radius = safeRound * project.ringSpacing
        val colorId = state.selectedColorId.ifEmpty { project.palette.firstOrNull()?.id.orEmpty() }

        val newStitches = (0 until safeCount).map { i ->
            val angleDeg = (360f / safeCount) * i - 90f
            val rad = Math.toRadians(angleDeg.toDouble())
            PlacedStitch(
                type = state.selectedStitchType,
                x = (cos(rad) * radius).toFloat(),
                y = (sin(rad) * radius).toFloat(),
                rotationDeg = SymmetryEngine.normalizeAngle(angleDeg + 90f),
                colorId = colorId,
                rowOrRound = safeRound
            )
        }

        val updatedLayers = project.layers.map { layer ->
            if (layer.id == activeLayer.id) {
                val withoutRound = layer.stitches.filterNot { it.rowOrRound == safeRound && hypot(it.x, it.y) > 0.2f }
                layer.copy(stitches = withoutRound + newStitches)
            } else {
                layer
            }
        }
        val updatedProject = project.copy(
            radialRounds = maxOf(project.radialRounds, safeRound),
            layers = updatedLayers
        )
        persistAndSync(updatedProject)
        _editorState.update { it.copy(statusMessage = "Vuelta $safeRound completada con $safeCount ${state.selectedStitchType.abbrEs}") }
    }

    // --- Symmetry ---
    fun setSymmetry(mode: SymmetryMode, radialOrder: Int? = null) {
        val project = _editorState.value.project ?: return
        persistAndSync(
            project.copy(
                symmetryMode = mode,
                radialSymmetryOrder = radialOrder?.coerceIn(2, 16) ?: project.radialSymmetryOrder
            )
        )
    }

    // --- Layers ---
    fun addLayer(name: String) {
        val project = _editorState.value.project ?: return
        val newLayer = ChartLayer(
            id = "layer_${UUID.randomUUID().toString().take(8)}",
            name = name.trim().ifEmpty { "Capa ${project.layers.size + 1}" }
        )
        persistAndSync(
            project.copy(
                layers = project.layers + newLayer,
                activeLayerId = newLayer.id
            )
        )
    }

    fun selectLayer(layerId: String) {
        val project = _editorState.value.project ?: return
        if (project.layers.none { it.id == layerId }) return
        persistAndSync(project.copy(activeLayerId = layerId), pushToHistory = false)
    }

    fun toggleLayerVisibility(layerId: String) {
        val project = _editorState.value.project ?: return
        val layers = project.layers.map {
            if (it.id == layerId) it.copy(visible = !it.visible) else it
        }
        persistAndSync(project.copy(layers = layers))
    }

    fun toggleLayerLock(layerId: String) {
        val project = _editorState.value.project ?: return
        val layers = project.layers.map {
            if (it.id == layerId) it.copy(locked = !it.locked) else it
        }
        persistAndSync(project.copy(layers = layers))
    }

    fun setLayerOpacity(layerId: String, opacity: Float) {
        val project = _editorState.value.project ?: return
        val layers = project.layers.map {
            if (it.id == layerId) it.copy(opacity = opacity.coerceIn(0.1f, 1f)) else it
        }
        persistAndSync(project.copy(layers = layers))
    }

    fun moveLayer(layerId: String, delta: Int) {
        val project = _editorState.value.project ?: return
        val idx = project.layers.indexOfFirst { it.id == layerId }
        val target = (idx + delta).coerceIn(0, project.layers.lastIndex)
        if (idx < 0 || idx == target) return
        val mutable = project.layers.toMutableList()
        val item = mutable.removeAt(idx)
        mutable.add(target, item)
        persistAndSync(project.copy(layers = mutable))
    }

    fun deleteLayer(layerId: String) {
        val project = _editorState.value.project ?: return
        if (project.layers.size <= 1) return
        val remaining = project.layers.filterNot { it.id == layerId }
        val newActive = if (project.activeLayerId == layerId) remaining.last().id else project.activeLayerId
        persistAndSync(project.copy(layers = remaining, activeLayerId = newActive))
    }

    // --- Yarn Palette ---
    fun applyCuratedPalette(paletteId: String) {
        val project = _editorState.value.project ?: return
        val curated = YarnPalettes.all.firstOrNull { it.id == paletteId } ?: return
        val existingIds = project.palette.map { it.id }.toSet()
        val merged = project.palette + curated.colors.filterNot { it.id in existingIds }
        persistAndSync(project.copy(palette = merged))
        _editorState.update { it.copy(selectedColorId = curated.colors.first().id) }
    }

    fun addCustomColor(name: String, argb: Long, weight: String = "Algodón 4/6") {
        val project = _editorState.value.project ?: return
        val newColor = YarnColor(
            id = "custom_${UUID.randomUUID().toString().take(6)}",
            name = name.trim().ifEmpty { "Hilo personalizado" },
            argb = argb,
            weight = weight
        )
        persistAndSync(project.copy(palette = project.palette + newColor))
        _editorState.update { it.copy(selectedColorId = newColor.id) }
    }

    // --- Image to Chart ---
    fun applyConvertedImage(result: ImageConversionResult, replaceExistingLayers: Boolean) {
        val project = _editorState.value.project ?: return
        val newPalette = (project.palette + result.palette).distinctBy { it.id }
        val newLayers = if (replaceExistingLayers) {
            listOf(result.layer)
        } else {
            project.layers + result.layer
        }
        val updated = project.copy(
            canvasMode = CanvasMode.GRID_ROWS,
            gridCols = maxOf(if (replaceExistingLayers) result.cols else project.gridCols, result.cols),
            gridRows = maxOf(if (replaceExistingLayers) result.rows else project.gridRows, result.rows),
            palette = newPalette,
            layers = newLayers,
            activeLayerId = result.layer.id
        )
        persistAndSync(updated)
        _editorState.update {
            it.copy(
                selectedColorId = result.palette.firstOrNull()?.id ?: it.selectedColorId,
                statusMessage = "Imagen convertida: ${result.cols}x${result.rows} puntos (${result.palette.size} colores)"
            )
        }
    }

    // --- Project Metadata ---
    fun updateProjectMeta(name: String, hookSizeMm: String, yarnWeight: String, canvasMode: CanvasMode) {
        val project = _editorState.value.project ?: return
        persistAndSync(
            project.copy(
                name = name.trim().ifEmpty { project.name },
                hookSizeMm = hookSizeMm.ifBlank { project.hookSizeMm },
                yarnWeight = yarnWeight.ifBlank { project.yarnWeight },
                canvasMode = canvasMode
            )
        )
    }

    // --- Modo Tejido (Crochet Mode) ---
    fun setProgressRow(row: Int) {
        val project = _editorState.value.project ?: return
        val clamped = row.coerceIn(1, project.maxRowOrRound())
        val updated = project.copy(
            progress = project.progress.copy(
                currentRowOrRound = clamped,
                currentStitchIndex = 0
            )
        )
        persistAndSync(updated, pushToHistory = false)
    }

    fun stepStitchCounter(delta: Int) {
        val project = _editorState.value.project ?: return
        val next = (project.progress.currentStitchIndex + delta).coerceAtLeast(0)
        persistAndSync(
            project.copy(progress = project.progress.copy(currentStitchIndex = next)),
            pushToHistory = false
        )
    }

    fun resetStitchCounter() {
        val project = _editorState.value.project ?: return
        persistAndSync(
            project.copy(progress = project.progress.copy(currentStitchIndex = 0)),
            pushToHistory = false
        )
    }

    fun toggleCurrentRowCompleted() {
        val project = _editorState.value.project ?: return
        val row = project.progress.currentRowOrRound
        val set = project.progress.completedRows.toMutableSet()
        if (!set.add(row)) set.remove(row)
        persistAndSync(
            project.copy(progress = project.progress.copy(completedRows = set)),
            pushToHistory = false
        )
    }

    fun updateRowNote(row: Int, note: String) {
        val project = _editorState.value.project ?: return
        val notes = project.progress.rowNotes.toMutableMap()
        if (note.isBlank()) notes.remove(row) else notes[row] = note
        persistAndSync(
            project.copy(progress = project.progress.copy(rowNotes = notes)),
            pushToHistory = false
        )
    }

    private data class SnappedTarget(
        val x: Float,
        val y: Float,
        val rotationDeg: Float,
        val rowOrRound: Int
    )

    private fun snapPlacement(
        project: CrochetProject,
        worldX: Float,
        worldY: Float,
        manualRow: Int
    ): SnappedTarget {
        return when (project.canvasMode) {
            CanvasMode.GRID_ROWS -> {
                val (col, row) = project.worldToGrid(worldX, worldY)
                val clampedCol = col.coerceIn(0, project.gridCols - 1)
                val clampedRow = row.coerceIn(1, project.gridRows)
                val (sx, sy) = project.gridToWorld(clampedCol, clampedRow)
                SnappedTarget(sx, sy, 0f, clampedRow)
            }

            CanvasMode.RADIAL_ROUNDS -> {
                val dist = hypot(worldX, worldY)
                val ring = (dist / project.ringSpacing).roundToInt().coerceIn(0, project.radialRounds)
                if (ring == 0) {
                    SnappedTarget(0f, 0f, 0f, 1)
                } else {
                    val radius = ring * project.ringSpacing
                    val angleDeg = Math.toDegrees(atan2(worldY.toDouble(), worldX.toDouble())).toFloat()
                    // Snap angle nicely to increments compatible with radial symmetry (or 15 deg)
                    val snapStep = if (project.symmetryMode == SymmetryMode.RADIAL) {
                        (360f / (project.radialSymmetryOrder * 2)).coerceIn(5f, 30f)
                    } else {
                        15f
                    }
                    val snappedAngle = (angleDeg / snapStep).roundToInt() * snapStep
                    val rad = Math.toRadians(snappedAngle.toDouble())
                    SnappedTarget(
                        x = (cos(rad) * radius).toFloat(),
                        y = (sin(rad) * radius).toFloat(),
                        rotationDeg = SymmetryEngine.normalizeAngle(snappedAngle + 90f),
                        rowOrRound = ring
                    )
                }
            }

            CanvasMode.FREEFORM -> {
                val sx = (worldX * 2f).roundToInt() / 2f
                val sy = (worldY * 2f).roundToInt() / 2f
                SnappedTarget(sx, sy, 0f, manualRow)
            }
        }
    }

    private fun persistAndSync(project: CrochetProject, pushToHistory: Boolean = true) {
        if (pushToHistory) {
            history?.push(project)
        }
        val h = history
        _editorState.update {
            it.copy(
                project = project,
                canUndo = h?.canUndo == true,
                canRedo = h?.canRedo == true
            )
        }
        viewModelScope.launch(Dispatchers.IO) {
            repository.save(project)
            _projects.value = repository.loadAll()
        }
    }
}
