package com.crochetdroid.app.ui.home

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DonutLarge
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.crochetdroid.app.model.CanvasMode
import com.crochetdroid.app.model.CrochetProject
import com.crochetdroid.app.model.SymmetryMode
import com.crochetdroid.app.model.YarnPalettes
import com.crochetdroid.app.ui.components.ProjectThumbnailCanvas

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    projects: List<CrochetProject>,
    onOpenEditor: (String) -> Unit,
    onOpenCrochetMode: (String) -> Unit,
    onCreateProject: (
        name: String,
        mode: CanvasMode,
        cols: Int,
        rows: Int,
        radialRounds: Int,
        symmetry: SymmetryMode,
        radialOrder: Int,
        hook: String,
        paletteId: String
    ) -> Unit,
    onDuplicateProject: (CrochetProject) -> Unit,
    onDeleteProject: (String) -> Unit
) {
    var filterMode by remember { mutableStateOf<CanvasMode?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var presetMode by remember { mutableStateOf(CanvasMode.RADIAL_ROUNDS) }
    var projectToDelete by remember { mutableStateOf<CrochetProject?>(null) }

    val visibleProjects = remember(projects, filterMode) {
        if (filterMode == null) projects else projects.filter { it.canvasMode == filterMode }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "CrochetDroid",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Taller de diagramas y patrones",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    presetMode = CanvasMode.RADIAL_ROUNDS
                    showCreateDialog = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Outlined.Add, contentDescription = "Nuevo patrón")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Quick creation cards
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        title = "En redondo",
                        subtitle = "Mandalas y grannies",
                        icon = Icons.Outlined.DonutLarge,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            presetMode = CanvasMode.RADIAL_ROUNDS
                            showCreateDialog = true
                        }
                    )
                    QuickActionTile(
                        title = "En filas",
                        subtitle = "Calados y tapestry",
                        icon = Icons.Outlined.GridOn,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            presetMode = CanvasMode.GRID_ROWS
                            showCreateDialog = true
                        }
                    )
                    QuickActionTile(
                        title = "Libre",
                        subtitle = "Diseño sin grilla",
                        icon = Icons.Outlined.Image,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            presetMode = CanvasMode.FREEFORM
                            showCreateDialog = true
                        }
                    )
                }
            }

            // Filter row
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = filterMode == null,
                            onClick = { filterMode = null },
                            label = { Text("Todos (${projects.size})") }
                        )
                    }
                    items(CanvasMode.entries) { mode ->
                        FilterChip(
                            selected = filterMode == mode,
                            onClick = { filterMode = if (filterMode == mode) null else mode },
                            label = { Text(mode.labelEs.substringBefore(" (")) }
                        )
                    }
                }
            }

            if (visibleProjects.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Todavía no hay patrones en esta vista",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Tocá + para empezar un diagrama en redondo, en filas o desde una foto.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(visibleProjects, key = { it.id }) { project ->
                    ProjectCard(
                        project = project,
                        onOpen = { onOpenEditor(project.id) },
                        onPlay = { onOpenCrochetMode(project.id) },
                        onDuplicate = { onDuplicateProject(project) },
                        onDelete = { projectToDelete = project }
                    )
                }
            }

            item { Spacer(Modifier.height(72.dp)) }
        }
    }

    if (showCreateDialog) {
        NewProjectDialog(
            initialMode = presetMode,
            onDismiss = { showCreateDialog = false },
            onConfirm = { name, mode, cols, rows, rounds, symmetry, radialOrder, hook, paletteId ->
                showCreateDialog = false
                onCreateProject(name, mode, cols, rows, rounds, symmetry, radialOrder, hook, paletteId)
            }
        )
    }

    projectToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { projectToDelete = null },
            title = { Text("Eliminar patrón") },
            text = { Text("¿Querés eliminar \"${target.name}\"? Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteProject(target.id)
                        projectToDelete = null
                    }
                ) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { projectToDelete = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ProjectCard(
    project: CrochetProject,
    onOpen: () -> Unit,
    onPlay: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit
) {
    val totalStitches = remember(project) { project.layers.sumOf { it.stitches.size } }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ProjectThumbnailCanvas(
                project = project,
                modifier = Modifier
                    .size(96.dp)
                    .clip(RoundedCornerShape(16.dp))
            )
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = project.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (project.description.isNotBlank()) {
                    Text(
                        text = project.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AssistChip(
                        onClick = onOpen,
                        label = {
                            Text(
                                text = project.canvasMode.labelEs.substringBefore(" ("),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    )
                    Text(
                        text = "$totalStitches pts · ${project.hookSizeMm}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onDuplicate, modifier = Modifier.size(34.dp)) {
                        Icon(
                            Icons.Outlined.ContentCopy,
                            contentDescription = "Duplicar",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
                        Icon(
                            Icons.Outlined.DeleteOutline,
                            contentDescription = "Eliminar",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    FilledTonalIconButton(onClick = onPlay, modifier = Modifier.size(36.dp)) {
                        Icon(
                            Icons.Outlined.PlayArrow,
                            contentDescription = "Modo tejido",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NewProjectDialog(
    initialMode: CanvasMode,
    onDismiss: () -> Unit,
    onConfirm: (
        name: String,
        mode: CanvasMode,
        cols: Int,
        rows: Int,
        radialRounds: Int,
        symmetry: SymmetryMode,
        radialOrder: Int,
        hook: String,
        paletteId: String
    ) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var mode by remember { mutableStateOf(initialMode) }
    var cols by remember { mutableFloatStateOf(20f) }
    var rows by remember { mutableFloatStateOf(16f) }
    var rounds by remember { mutableFloatStateOf(6f) }
    var symmetry by remember {
        mutableStateOf(
            if (initialMode == CanvasMode.RADIAL_ROUNDS) SymmetryMode.RADIAL else SymmetryMode.NONE
        )
    }
    var radialOrder by remember { mutableFloatStateOf(6f) }
    var hook by remember { mutableStateOf("3.5 mm") }
    var paletteId by remember { mutableStateOf(YarnPalettes.terracotta.id) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nuevo patrón de crochet") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre del patrón") },
                    placeholder = { Text("Ej. Granny Primavera") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Modo de lienzo", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(CanvasMode.entries) { m ->
                        FilterChip(
                            selected = mode == m,
                            onClick = {
                                mode = m
                                if (m == CanvasMode.RADIAL_ROUNDS) symmetry = SymmetryMode.RADIAL
                            },
                            label = { Text(m.labelEs.substringBefore(" (")) }
                        )
                    }
                }

                if (mode == CanvasMode.GRID_ROWS) {
                    Text("Columnas: ${cols.toInt()} · Filas: ${rows.toInt()}", style = MaterialTheme.typography.labelMedium)
                    Slider(value = cols, onValueChange = { cols = it }, valueRange = 8f..48f)
                    Slider(value = rows, onValueChange = { rows = it }, valueRange = 6f..48f)
                } else if (mode == CanvasMode.RADIAL_ROUNDS) {
                    Text("Vueltas guía: ${rounds.toInt()}", style = MaterialTheme.typography.labelMedium)
                    Slider(value = rounds, onValueChange = { rounds = it }, valueRange = 3f..14f)
                    Text("Simetría radial: ${radialOrder.toInt()} ejes", style = MaterialTheme.typography.labelMedium)
                    Slider(value = radialOrder, onValueChange = { radialOrder = it }, valueRange = 3f..12f)
                }

                OutlinedTextField(
                    value = hook,
                    onValueChange = { hook = it },
                    label = { Text("Ganchillo") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Paleta de hilos", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(YarnPalettes.all) { pal ->
                        FilterChip(
                            selected = paletteId == pal.id,
                            onClick = { paletteId = pal.id },
                            label = { Text(pal.name) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(
                        name.ifBlank {
                            when (mode) {
                                CanvasMode.RADIAL_ROUNDS -> "Mandala nuevo"
                                CanvasMode.GRID_ROWS -> "Gráfico en filas"
                                CanvasMode.FREEFORM -> "Diagrama libre"
                            }
                        },
                        mode,
                        cols.toInt(),
                        rows.toInt(),
                        rounds.toInt(),
                        symmetry,
                        radialOrder.toInt(),
                        hook,
                        paletteId
                    )
                }
            ) {
                Text("Crear")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
