package com.crochetdroid.app.export

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.crochetdroid.app.model.CrochetProject
import java.io.File
import java.io.FileOutputStream

enum class ExportFormat(
    val label: String,
    val extension: String,
    val mimeType: String,
    val descriptionEs: String
) {
    PNG("PNG (Imagen HD)", "png", "image/png", "Ideal para compartir por WhatsApp o redes"),
    SVG("SVG (Vectorial)", "svg", "image/svg+xml", "Escalable sin pérdida para Illustrator/Inkscape"),
    PDF("PDF (Imprimible A4)", "pdf", "application/pdf", "Diagrama + leyenda + resumen fila por fila")
}

object ShareExportHelper {

    fun exportToCacheFile(
        context: Context,
        project: CrochetProject,
        format: ExportFormat,
        options: ExportOptions = ExportOptions()
    ): File {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val safeName = project.name
            .lowercase()
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
            .ifEmpty { "patron_crochet" }
        val file = File(dir, "${safeName}.${format.extension}")

        when (format) {
            ExportFormat.PNG -> {
                FileOutputStream(file).use { out ->
                    PngExporter.exportToStream(project, out, options)
                }
            }

            ExportFormat.SVG -> {
                val svg = SvgExporter.exportToString(project, options)
                file.writeText(svg, Charsets.UTF_8)
            }

            ExportFormat.PDF -> {
                FileOutputStream(file).use { out ->
                    PdfExporter.exportToStream(project, out, options)
                }
            }
        }
        return file
    }

    fun buildShareIntent(context: Context, file: File, format: ExportFormat): Intent {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = format.mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return Intent.createChooser(shareIntent, "Compartir patrón (${format.label})")
    }
}
