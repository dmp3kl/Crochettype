package com.crochetdroid.app.ui.crochetmode

import android.app.Activity
import android.view.WindowManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.crochetdroid.app.engine.PatternSummaryEngine
import com.crochetdroid.app.model.CanvasMode
import com.crochetdroid.app.model.CrochetProject
import com.crochetdroid.app.ui.CrochetAppViewModel
import com.crochetdroid.app.ui.EditorTool
import com.crochetdroid.app.ui.editor.CanvasViewportState
import com.crochetdroid.app.ui.editor.ChartCanvasView

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CrochetModeScreen(
    project: CrochetProject,
    viewModel: CrochetAppViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val viewport = remember(project.id) { CanvasViewportState() }
    var keepScreenOn by remember { mutableStateOf(true) }

    DisposableEffect(keepScreenOn) {
        val window = (context as? Activity)?.window
        if (keepScreenOn) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    val summary = remember(project) { PatternSummaryEngine.summarize(project) }
    val currentRow = project.progress.currentRowOrRound
    val maxRow = project.maxRowOrRound()
    val currentRowSummary = remember(summary, currentRow) {
        summary.rows.firstOrNull { it.rowOrRound == currentRow }
    }
    val rowPrefix = if (project.canvasMode == CanvasMode.RADIAL_ROUNDS) "Vuelta" else "Fila"
    val isCompleted = currentRow in project.progress.completedRows
    val completedFraction = (project.progress.completedRows.size.toFloat() / maxRow.coerceAtLeast(1)).coerceIn(0f, 1f)

    Scaffold(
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
                            text = "Modo Tejido",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = project.name,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { keepScreenOn = !keepScreenOn }) {
                        Icon(
                            imageVector = Icons.Outlined.LightMode,
                            contentDescription = "Mantener pantalla encendida",
                            tint = if (keepScreenOn) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Overall progress bar
            LinearProgressIndicator(
                progress = { completedFraction },
                modifier = Modifier.fillMaxWidth()
            )

            // Highlighted diagram canvas (pan + zoom only)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                ChartCanvasView(
                    project = project,
                    tool = EditorTool.PAN,
                    selectedPlacedStitchId = null,
                    showGuides = true,
                    showSymmetryAxes = false,
                    viewport = viewport,
                    modifier = Modifier.fillMaxSize(),
                    highlightRowOrRound = currentRow,
                    readOnlyPanZoom = true
                )

                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Text(
                        text = "${project.progress.completedRows.size}/$maxRow completadas · Ganchillo ${project.hookSizeMm}",
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            // Bottom Crochet Tracking Deck
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surfaceContainer,
                tonalElevation = 4.dp,
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Row / Round navigation + completion mark
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        FilledTonalIconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                viewModel.setProgressRow(currentRow - 1)
                            },
                            enabled = currentRow > 1
                        ) {
                            Icon(Icons.Outlined.ChevronLeft, contentDescription = "Anterior")
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "$rowPrefix $currentRow / $maxRow",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            IconButton(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    viewModel.toggleCurrentRowCompleted()
                                }
                            ) {
                                Icon(
                                    imageVector = if (isCompleted) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                                    contentDescription = "Marcar completada",
                                    tint = if (isCompleted) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        FilledTonalIconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                viewModel.setProgressRow(currentRow + 1)
                            },
                            enabled = currentRow < maxRow
                        ) {
                            Icon(Icons.Outlined.ChevronRight, contentDescription = "Siguiente")
                        }
                    }

                    // Auto-generated instruction for the active row/round
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Text(
                            text = currentRowSummary?.readableInstructionEs ?: "$rowPrefix $currentRow: sin puntos registrados",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(12.dp)
                        )
                    }

                    // Big Stitch Counter
                    val targetStitches = currentRowSummary?.totalStitches ?: 0
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FilledTonalButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                viewModel.stepStitchCounter(-1)
                            },
                            modifier = Modifier.height(54.dp)
                        ) {
                            Icon(Icons.Outlined.Remove, contentDescription = "Restar punto")
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = if (targetStitches > 0) {
                                    "${project.progress.currentStitchIndex} / $targetStitches"
                                } else {
                                    "${project.progress.currentStitchIndex}"
                                },
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Contador de puntos",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        IconButton(onClick = { viewModel.resetStitchCounter() }) {
                            Icon(Icons.Outlined.Refresh, contentDescription = "Reiniciar contador")
                        }

                        Button(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                viewModel.stepStitchCounter(+1)
                            },
                            modifier = Modifier
                                .height(54.dp)
                                .width(84.dp)
                        ) {
                            Icon(Icons.Outlined.Add, contentDescription = "Sumar punto", modifier = Modifier.size(26.dp))
                        }
                    }

                    // Quick note for this row/round
                    val noteText = project.progress.rowNotes[currentRow].orEmpty()
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { viewModel.updateRowNote(currentRow, it) },
                        placeholder = { Text("Nota rápida para $rowPrefix $currentRow...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
