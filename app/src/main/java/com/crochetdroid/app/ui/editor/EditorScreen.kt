package com.crochetdroid.app.ui.editor

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Redo
import androidx.compose.material.icons.automirrored.outlined.RotateLeft
import androidx.compose.material.icons.automirrored.outlined.RotateRight
import androidx.compose.material.icons.automirrored.outlined.Undo
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.CenterFocusStrong
import androidx.compose.material.icons.outlined.Colorize
import androidx.compose.material.icons.outlined.Create
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DonutLarge
import androidx.compose.material.icons.outlined.Flip
import androidx.compose.material.icons.outlined.GridOff
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.IosShare
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.OpenWith
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.crochetdroid.app.model.CanvasMode
import com.crochetdroid.app.model.StitchCategory
import com.crochetdroid.app.model.StitchType
import com.crochetdroid.app.model.SymmetryMode
import com.crochetdroid.app.ui.CrochetAppViewModel
import com.crochetdroid.app.ui.EditorTool
import com.crochetdroid.app.ui.EditorUiState
import com.crochetdroid.app.ui.components.StitchSymbolPreview

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    state: EditorUiState,
    viewModel: CrochetAppViewModel,
    onBack: () -> Unit,
    onOpenCrochetMode: (String) -> Unit
) {
    val project = state.project ?: return
    val viewport = remember(project.id) { CanvasViewportState() }
    val snackbarHostState = remember { SnackbarHostState() }

    var selectedCategory by remember { mutableStateOf(StitchCategory.BASIC) }
    var showLayersSheet by remember { mutableStateOf(false) }
    var showSymmetrySheet by remember { mutableStateOf(false) }
    var showPaletteSheet by remember { mutableStateOf(false) }
    var showPhotoSheet by remember { mutableStateOf(false) }
    var showExportSheet by remember { mutableStateOf(false) }
    var showFillRoundDialog by remember { mutableStateOf(false) }

    LaunchedEffect(state.statusMessage) {
        val msg = state.statusMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearStatusMessage()
    }

    val activeColor = remember(project.palette, state.selectedColorId) {
        Color(project.colorFor(state.selectedColorId).argb)
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Volver")
                    }
                },
                title = {
                    Column {
                        Text(
                            text = project.name,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${project.activeLayer().name} · ${project.layers.sumOf { it.stitches.size }} pts",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.undo() }, enabled = state.canUndo) {
                        Icon(Icons.AutoMirrored.Outlined.Undo, contentDescription = "Deshacer")
                    }
                    IconButton(onClick = { viewModel.redo() }, enabled = state.canRedo) {
                        Icon(Icons.AutoMirrored.Outlined.Redo, contentDescription = "Rehacer")
                    }
                    IconButton(onClick = { onOpenCrochetMode(project.id) }) {
                        Icon(
                            Icons.Outlined.PlayArrow,
                            contentDescription = "Modo tejido",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = { showExportSheet = true }) {
                        Icon(Icons.Outlined.IosShare, contentDescription = "Exportar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Interactive Canvas Container
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                ChartCanvasView(
                    project = project,
                    tool = state.selectedTool,
                    selectedPlacedStitchId = state.selectedPlacedStitchId,
                    showGuides = state.showGuides,
                    showSymmetryAxes = state.showSymmetryAxes,
                    viewport = viewport,
                    modifier = Modifier.fillMaxSize(),
                    onWorldTap = { wx, wy -> viewModel.handleCanvasTap(wx, wy) },
                    onWorldDragPaint = { wx, wy ->
                        when (state.selectedTool) {
                            EditorTool.DRAW -> viewModel.placeStitchAt(wx, wy)
                            EditorTool.ERASE -> viewModel.eraseAt(wx, wy)
                            else -> Unit
                        }
                    }
                )

                // Top floating status chips over canvas
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.clickable { showSymmetrySheet = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Outlined.Flip,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = if (project.symmetryMode != SymmetryMode.NONE) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                            Text(
                                text = if (project.symmetryMode == SymmetryMode.RADIAL) {
                                    "Radial ${project.radialSymmetryOrder}x"
                                } else {
                                    project.symmetryMode.labelEs
                                },
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }

                    if (project.canvasMode == CanvasMode.RADIAL_ROUNDS) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.92f),
                            modifier = Modifier.clickable { showFillRoundDialog = true }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Outlined.DonutLarge,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "Llenar vuelta",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                // Right floating quick-view buttons
                Column(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilledTonalIconButton(
                        onClick = { viewModel.toggleGuides() },
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            if (state.showGuides) Icons.Outlined.GridOn else Icons.Outlined.GridOff,
                            contentDescription = "Guías",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    FilledTonalIconButton(
                        onClick = { viewport.reset() },
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            Icons.Outlined.CenterFocusStrong,
                            contentDescription = "Centrar lienzo",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Selected stitch quick transform bar
                if (state.selectedPlacedStitchId != null) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 10.dp),
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                        shadowElevation = 4.dp,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { viewModel.rotateSelectedStitch(-15f) }) {
                                Icon(Icons.AutoMirrored.Outlined.RotateLeft, contentDescription = "Rotar izquierda")
                            }
                            IconButton(onClick = { viewModel.rotateSelectedStitch(+15f) }) {
                                Icon(Icons.AutoMirrored.Outlined.RotateRight, contentDescription = "Rotar derecha")
                            }
                            IconButton(onClick = { viewModel.deleteSelectedStitch() }) {
                                Icon(
                                    Icons.Outlined.DeleteOutline,
                                    contentDescription = "Eliminar punto",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }

            // Bottom Studio Dock
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surfaceContainer,
                tonalElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Row 1: Tools + Panels
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        item {
                            ToolPill(
                                label = "Dibujar",
                                icon = Icons.Outlined.Create,
                                selected = state.selectedTool == EditorTool.DRAW,
                                onClick = { viewModel.setTool(EditorTool.DRAW) }
                            )
                        }
                        item {
                            ToolPill(
                                label = "Borrar",
                                icon = Icons.Outlined.AutoFixHigh,
                                selected = state.selectedTool == EditorTool.ERASE,
                                onClick = { viewModel.setTool(EditorTool.ERASE) }
                            )
                        }
                        item {
                            ToolPill(
                                label = "Seleccionar",
                                icon = Icons.Outlined.TouchApp,
                                selected = state.selectedTool == EditorTool.SELECT,
                                onClick = { viewModel.setTool(EditorTool.SELECT) }
                            )
                        }
                        item {
                            ToolPill(
                                label = "Gotero",
                                icon = Icons.Outlined.Colorize,
                                selected = state.selectedTool == EditorTool.EYEDROPPER,
                                onClick = { viewModel.setTool(EditorTool.EYEDROPPER) }
                            )
                        }
                        item {
                            ToolPill(
                                label = "Mover",
                                icon = Icons.Outlined.OpenWith,
                                selected = state.selectedTool == EditorTool.PAN,
                                onClick = { viewModel.setTool(EditorTool.PAN) }
                            )
                        }
                        item {
                            AssistChip(
                                onClick = { showLayersSheet = true },
                                label = { Text("Capas (${project.layers.size})") },
                                leadingIcon = { Icon(Icons.Outlined.Layers, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            )
                        }
                        item {
                            AssistChip(
                                onClick = { showPhotoSheet = true },
                                label = { Text("Foto→Gráfico") },
                                leadingIcon = { Icon(Icons.Outlined.Image, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            )
                        }
                    }

                    // Row 2: Yarn Color Swatches Strip
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        items(project.palette, key = { it.id }) { yarn ->
                            val selected = yarn.id == state.selectedColorId
                            Box(
                                modifier = Modifier
                                    .size(if (selected) 32.dp else 28.dp)
                                    .clip(CircleShape)
                                    .background(Color(yarn.argb))
                                    .border(
                                        width = if (selected) 3.dp else 1.dp,
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                        shape = CircleShape
                                    )
                                    .clickable { viewModel.setSelectedColor(yarn.id) }
                            )
                        }
                        item {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                    .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                                    .clickable { showPaletteSheet = true },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Outlined.Add, contentDescription = "Paleta de hilos", modifier = Modifier.size(16.dp))
                            }
                        }
                    }

                    // Row 3: Stitch Category Tabs + Symbol Picker
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(StitchCategory.entries) { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat.labelEs, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }

                    val categoryStitches = remember(selectedCategory) {
                        StitchType.entries.filter { it.category == selectedCategory }
                    }
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(categoryStitches, key = { it.name }) { stitchType ->
                            val isSelected = state.selectedStitchType == stitchType
                            Surface(
                                modifier = Modifier
                                    .width(68.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { viewModel.setStitchType(stitchType) },
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerLowest
                                },
                                border = BorderStroke(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    StitchSymbolPreview(
                                        type = stitchType,
                                        color = activeColor,
                                        modifier = Modifier.size(34.dp)
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = stitchType.abbrEs,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showLayersSheet) {
        LayersSheet(
            project = project,
            onDismiss = { showLayersSheet = false },
            onAddLayer = { viewModel.addLayer(it) },
            onSelectLayer = { viewModel.selectLayer(it) },
            onToggleVisibility = { viewModel.toggleLayerVisibility(it) },
            onToggleLock = { viewModel.toggleLayerLock(it) },
            onOpacityChange = { id, op -> viewModel.setLayerOpacity(id, op) },
            onMoveLayer = { id, delta -> viewModel.moveLayer(id, delta) },
            onDeleteLayer = { viewModel.deleteLayer(it) }
        )
    }

    if (showSymmetrySheet) {
        SymmetrySheet(
            project = project,
            showAxes = state.showSymmetryAxes,
            onToggleAxes = { viewModel.toggleSymmetryAxes() },
            onSelectSymmetry = { mode, order -> viewModel.setSymmetry(mode, order) },
            onDismiss = { showSymmetrySheet = false }
        )
    }

    if (showPaletteSheet) {
        YarnPaletteSheet(
            project = project,
            selectedColorId = state.selectedColorId,
            onSelectColor = { viewModel.setSelectedColor(it) },
            onApplyCuratedPalette = { viewModel.applyCuratedPalette(it) },
            onAddCustomColor = { name, argb -> viewModel.addCustomColor(name, argb) },
            onDismiss = { showPaletteSheet = false }
        )
    }

    if (showPhotoSheet) {
        PhotoToChartSheet(
            onApply = { result, replace ->
                viewModel.applyConvertedImage(result, replace)
                showPhotoSheet = false
            },
            onDismiss = { showPhotoSheet = false }
        )
    }

    if (showExportSheet) {
        ExportSheet(
            project = project,
            onDismiss = { showExportSheet = false },
            onStatus = { viewModel.showStatusMessage(it) }
        )
    }

    if (showFillRoundDialog) {
        FillRadialRoundDialog(
            maxRound = project.radialRounds,
            stitchLabel = state.selectedStitchType.labelEs,
            onDismiss = { showFillRoundDialog = false },
            onConfirm = { round, count ->
                viewModel.fillRadialRound(round, count)
                showFillRoundDialog = false
            }
        )
    }
}

@Composable
private fun ToolPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
        leadingIcon = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
        }
    )
}
