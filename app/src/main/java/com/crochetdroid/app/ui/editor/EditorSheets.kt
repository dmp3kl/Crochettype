package com.crochetdroid.app.ui.editor

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.crochetdroid.app.engine.ImageConversionConfig
import com.crochetdroid.app.engine.ImageConversionResult
import com.crochetdroid.app.engine.ImageToChartConverter
import com.crochetdroid.app.engine.PatternSummaryEngine
import com.crochetdroid.app.engine.StitchVectorLibrary
import com.crochetdroid.app.export.ExportFormat
import com.crochetdroid.app.export.ExportOptions
import com.crochetdroid.app.export.PdfExporter
import com.crochetdroid.app.export.PngExporter
import com.crochetdroid.app.export.ShareExportHelper
import com.crochetdroid.app.export.SvgExporter
import com.crochetdroid.app.model.CrochetProject
import com.crochetdroid.app.model.StitchType
import com.crochetdroid.app.model.SymmetryMode
import com.crochetdroid.app.model.YarnPalettes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.min

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LayersSheet(
    project: CrochetProject,
    onDismiss: () -> Unit,
    onAddLayer: (String) -> Unit,
    onSelectLayer: (String) -> Unit,
    onToggleVisibility: (String) -> Unit,
    onToggleLock: (String) -> Unit,
    onOpacityChange: (String, Float) -> Unit,
    onMoveLayer: (String, Int) -> Unit,
    onDeleteLayer: (String) -> Unit
) {
    var newLayerName by remember { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Capas del diagrama", style = MaterialTheme.typography.titleLarge)

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = newLayerName,
                    onValueChange = { newLayerName = it },
                    placeholder = { Text("Ej. Bordes, Calado, Notas") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        onAddLayer(newLayerName)
                        newLayerName = ""
                    }
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("Nueva")
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(project.layers.reversed(), key = { it.id }) { layer ->
                    val isActive = layer.id == project.activeLayerId
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onSelectLayer(layer.id) },
                        shape = RoundedCornerShape(16.dp),
                        color = if (isActive) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainer
                        },
                        border = BorderStroke(
                            width = if (isActive) 1.5.dp else 1.dp,
                            color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = layer.name,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = "${layer.stitches.size} puntos · ${(layer.opacity * 100).toInt()}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { onToggleVisibility(layer.id) }) {
                                    Icon(
                                        imageVector = if (layer.visible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                                        contentDescription = "Visibilidad"
                                    )
                                }
                                IconButton(onClick = { onToggleLock(layer.id) }) {
                                    Icon(
                                        imageVector = if (layer.locked) Icons.Outlined.Lock else Icons.Outlined.LockOpen,
                                        contentDescription = "Bloquear"
                                    )
                                }
                                IconButton(onClick = { onMoveLayer(layer.id, +1) }) {
                                    Icon(Icons.Outlined.ArrowUpward, contentDescription = "Subir")
                                }
                                IconButton(onClick = { onMoveLayer(layer.id, -1) }) {
                                    Icon(Icons.Outlined.ArrowDownward, contentDescription = "Bajar")
                                }
                                if (project.layers.size > 1) {
                                    IconButton(onClick = { onDeleteLayer(layer.id) }) {
                                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Eliminar")
                                    }
                                }
                            }
                            Slider(
                                value = layer.opacity,
                                onValueChange = { onOpacityChange(layer.id, it) },
                                valueRange = 0.15f..1f
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SymmetrySheet(
    project: CrochetProject,
    showAxes: Boolean,
    onToggleAxes: () -> Unit,
    onSelectSymmetry: (SymmetryMode, Int?) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Simetría de dibujo", style = MaterialTheme.typography.titleLarge)
            Text(
                text = "Cada punto que coloques o borres se refleja automáticamente.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(SymmetryMode.entries) { mode ->
                    FilterChip(
                        selected = project.symmetryMode == mode,
                        onClick = { onSelectSymmetry(mode, null) },
                        label = { Text(mode.labelEs) }
                    )
                }
            }

            if (project.symmetryMode == SymmetryMode.RADIAL) {
                Text(
                    text = "Cantidad de ejes radiales: ${project.radialSymmetryOrder}",
                    style = MaterialTheme.typography.titleMedium
                )
                Slider(
                    value = project.radialSymmetryOrder.toFloat(),
                    onValueChange = { onSelectSymmetry(SymmetryMode.RADIAL, it.toInt()) },
                    valueRange = 3f..12f,
                    steps = 8
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Mostrar líneas guía de simetría", style = MaterialTheme.typography.bodyMedium)
                Switch(checked = showAxes, onCheckedChange = { onToggleAxes() })
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YarnPaletteSheet(
    project: CrochetProject,
    selectedColorId: String,
    onSelectColor: (String) -> Unit,
    onApplyCuratedPalette: (String) -> Unit,
    onAddCustomColor: (name: String, argb: Long) -> Unit,
    onDismiss: () -> Unit
) {
    var customName by remember { mutableStateOf("") }
    var red by remember { mutableFloatStateOf(196f) }
    var green by remember { mutableFloatStateOf(98f) }
    var blue by remember { mutableFloatStateOf(63f) }

    val previewArgb = (0xFFL shl 24) or
        (red.toLong() shl 16) or
        (green.toLong() shl 8) or
        blue.toLong()

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Paleta de hilos", style = MaterialTheme.typography.titleLarge)

            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(project.palette, key = { it.id }) { yarn ->
                    val active = yarn.id == selectedColorId
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable { onSelectColor(yarn.id) }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color(yarn.argb))
                                .border(
                                    width = if (active) 3.dp else 1.dp,
                                    color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                    shape = CircleShape
                                )
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(yarn.name, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            HorizontalDivider()

            Text("Agregar paleta predefinida", style = MaterialTheme.typography.titleMedium)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(YarnPalettes.all) { curated ->
                    OutlinedButton(onClick = { onApplyCuratedPalette(curated.id) }) {
                        Text(curated.name)
                    }
                }
            }

            HorizontalDivider()

            Text("Crear hilo personalizado", style = MaterialTheme.typography.titleMedium)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color(previewArgb))
                        .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                )
                OutlinedTextField(
                    value = customName,
                    onValueChange = { customName = it },
                    placeholder = { Text("Ej. Borgoña suave") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        onAddCustomColor(customName.ifBlank { "Hilo nuevo" }, previewArgb)
                        customName = ""
                    }
                ) {
                    Text("Sumar")
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("R", modifier = Modifier.width(20.dp), fontWeight = FontWeight.Bold)
                Slider(value = red, onValueChange = { red = it }, valueRange = 0f..255f, modifier = Modifier.weight(1f))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("G", modifier = Modifier.width(20.dp), fontWeight = FontWeight.Bold)
                Slider(value = green, onValueChange = { green = it }, valueRange = 0f..255f, modifier = Modifier.weight(1f))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("B", modifier = Modifier.width(20.dp), fontWeight = FontWeight.Bold)
                Slider(value = blue, onValueChange = { blue = it }, valueRange = 0f..255f, modifier = Modifier.weight(1f))
            }
            Spacer(Modifier.height(14.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhotoToChartSheet(
    onApply: (ImageConversionResult, Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var pickedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var targetCols by remember { mutableFloatStateOf(26f) }
    var maxColors by remember { mutableFloatStateOf(6f) }
    var stitchType by remember { mutableStateOf(StitchType.COLOR_BLOCK) }
    var skipWhite by remember { mutableStateOf(false) }
    var replaceLayers by remember { mutableStateOf(true) }
    var previewResult by remember { mutableStateOf<ImageConversionResult?>(null) }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream)
                }
            }.getOrNull()?.let { bmp ->
                pickedBitmap = bmp
            }
        }
    }

    LaunchedEffect(pickedBitmap, targetCols, maxColors, stitchType, skipWhite) {
        val bmp = pickedBitmap ?: return@LaunchedEffect
        previewResult = withContext(Dispatchers.Default) {
            ImageToChartConverter.convertBitmap(
                bitmap = bmp,
                config = ImageConversionConfig(
                    targetCols = targetCols.toInt(),
                    maxColors = maxColors.toInt(),
                    stitchType = stitchType,
                    skipNearWhiteBackground = skipWhite
                )
            )
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Foto a gráfico de puntos", style = MaterialTheme.typography.titleLarge)

            OutlinedButton(
                onClick = {
                    picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Outlined.Image, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (pickedBitmap == null) "Elegir imagen de la galería" else "Cambiar imagen")
            }

            previewResult?.let { res ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Canvas(modifier = Modifier.fillMaxWidth().height(170.dp)) {
                        val pad = 10f
                        val unit = min(
                            (size.width - pad * 2f) / res.cols.coerceAtLeast(1),
                            (size.height - pad * 2f) / res.rows.coerceAtLeast(1)
                        )
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val colorMap = res.palette.associateBy { it.id }
                        for (st in res.layer.stitches) {
                            val argb = colorMap[st.colorId]?.argb ?: 0xFF2B2623
                            StitchVectorLibrary.drawCompose(
                                scope = this,
                                type = st.type,
                                center = Offset(cx + st.x * unit, cy + st.y * unit),
                                unitSizePx = unit,
                                rotationDeg = 0f,
                                color = Color(argb)
                            )
                        }
                    }
                }
                Text(
                    text = "Resultado: ${res.cols} × ${res.rows} puntos · ${res.palette.size} colores",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text("Ancho en puntos: ${targetCols.toInt()}", style = MaterialTheme.typography.labelMedium)
            Slider(value = targetCols, onValueChange = { targetCols = it }, valueRange = 12f..60f)

            Text("Cantidad de colores: ${maxColors.toInt()}", style = MaterialTheme.typography.labelMedium)
            Slider(value = maxColors, onValueChange = { maxColors = it }, valueRange = 2f..12f, steps = 9)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    StitchType.COLOR_BLOCK,
                    StitchType.SINGLE_CROCHET,
                    StitchType.DOUBLE_CROCHET
                ).forEach { st ->
                    FilterChip(
                        selected = stitchType == st,
                        onClick = { stitchType = st },
                        label = { Text(st.labelEs) }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Omitir fondo blanco", style = MaterialTheme.typography.bodyMedium)
                Switch(checked = skipWhite, onCheckedChange = { skipWhite = it })
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Reemplazar capas actuales", style = MaterialTheme.typography.bodyMedium)
                Switch(checked = replaceLayers, onCheckedChange = { replaceLayers = it })
            }

            Button(
                onClick = {
                    previewResult?.let { onApply(it, replaceLayers) }
                },
                enabled = previewResult != null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Aplicar al lienzo editable")
            }
            Spacer(Modifier.height(14.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportSheet(
    project: CrochetProject,
    onDismiss: () -> Unit,
    onStatus: (String) -> Unit
) {
    val context = LocalContext.current
    var selectedFormat by remember { mutableStateOf(ExportFormat.PDF) }
    var includeGuides by remember { mutableStateOf(true) }
    var includeLegend by remember { mutableStateOf(true) }
    var includeRowSummary by remember { mutableStateOf(true) }

    val summary = remember(project) { PatternSummaryEngine.summarize(project) }
    val options = ExportOptions(
        includeGuides = includeGuides,
        includeLegend = includeLegend,
        includeRowSummary = includeRowSummary
    )

    val saveLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("*/*")
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    when (selectedFormat) {
                        ExportFormat.PNG -> PngExporter.exportToStream(project, out, options)
                        ExportFormat.SVG -> out.write(SvgExporter.exportToString(project, options).toByteArray(Charsets.UTF_8))
                        ExportFormat.PDF -> PdfExporter.exportToStream(project, out, options)
                    }
                }
            }.onSuccess {
                onStatus("Patrón guardado como ${selectedFormat.extension.uppercase()}")
                onDismiss()
            }.onFailure {
                onStatus("No se pudo guardar: ${it.message}")
            }
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Exportar patrón", style = MaterialTheme.typography.titleLarge)
            Text(
                text = "${summary.totalStitches} puntos · ${summary.byStitchType.size} tipos · ${summary.byColor.size} colores",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ExportFormat.entries.forEach { fmt ->
                    FilterChip(
                        selected = selectedFormat == fmt,
                        onClick = { selectedFormat = fmt },
                        label = { Text(fmt.extension.uppercase()) }
                    )
                }
            }
            Text(
                text = selectedFormat.descriptionEs,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Incluir guías / anillos")
                Switch(checked = includeGuides, onCheckedChange = { includeGuides = it })
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Incluir leyenda de símbolos y colores")
                Switch(checked = includeLegend, onCheckedChange = { includeLegend = it })
            }
            if (selectedFormat == ExportFormat.PDF) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Incluir resumen escrito por fila/vuelta")
                    Switch(checked = includeRowSummary, onCheckedChange = { includeRowSummary = it })
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        val safe = project.name.lowercase().replace(Regex("[^a-z0-9]+"), "_").ifEmpty { "patron" }
                        saveLauncher.launch("$safe.${selectedFormat.extension}")
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Outlined.Download, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Guardar")
                }
                Button(
                    onClick = {
                        runCatching {
                            val file = ShareExportHelper.exportToCacheFile(context, project, selectedFormat, options)
                            val intent = ShareExportHelper.buildShareIntent(context, file, selectedFormat)
                            context.startActivity(intent)
                        }.onFailure {
                            onStatus("Error al compartir: ${it.message}")
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Outlined.Share, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Compartir")
                }
            }
            Spacer(Modifier.height(14.dp))
        }
    }
}

@Composable
fun FillRadialRoundDialog(
    maxRound: Int,
    stitchLabel: String,
    onDismiss: () -> Unit,
    onConfirm: (round: Int, count: Int) -> Unit
) {
    var round by remember { mutableIntStateOf(1) }
    var count by remember { mutableIntStateOf(12) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Llenar vuelta completa") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Coloca $stitchLabel distribuidos uniformemente alrededor de una vuelta.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text("Vuelta Nº $round", style = MaterialTheme.typography.titleMedium)
                Slider(
                    value = round.toFloat(),
                    onValueChange = { round = it.toInt() },
                    valueRange = 1f..maxOf(maxRound + 1, 8).toFloat()
                )
                Text("Cantidad de puntos: $count", style = MaterialTheme.typography.titleMedium)
                Slider(
                    value = count.toFloat(),
                    onValueChange = { count = it.toInt() },
                    valueRange = 4f..48f
                )
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(round, count) }) {
                Text("Completar vuelta")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
