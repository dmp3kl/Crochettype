package com.crochetdroid.app.engine

import android.graphics.Bitmap
import com.crochetdroid.app.model.ChartLayer
import com.crochetdroid.app.model.PlacedStitch
import com.crochetdroid.app.model.StitchType
import com.crochetdroid.app.model.YarnColor
import java.util.UUID
import kotlin.math.max
import kotlin.math.roundToInt

data class ImageConversionConfig(
    val targetCols: Int = 28,
    val maxColors: Int = 6,
    val stitchType: StitchType = StitchType.COLOR_BLOCK,
    val stitchAspectRatio: Float = 1.0f,
    val skipNearWhiteBackground: Boolean = false
)

data class ImageConversionResult(
    val cols: Int,
    val rows: Int,
    val palette: List<YarnColor>,
    val layer: ChartLayer
)

/**
 * Pure Kotlin K-Means color quantizer and pixel-to-stitch grid converter.
 * Operates both on raw ARGB int arrays (easy to unit test on JVM) and Android [Bitmap]s.
 */
object ImageToChartConverter {

    fun convertBitmap(
        bitmap: Bitmap,
        config: ImageConversionConfig,
        layerName: String = "Imagen convertida"
    ): ImageConversionResult {
        val cols = config.targetCols.coerceIn(6, 100)
        val rawAspect = bitmap.height.toFloat() / max(1, bitmap.width).toFloat()
        val rows = (cols * rawAspect / config.stitchAspectRatio.coerceIn(0.5f, 2.0f))
            .roundToInt()
            .coerceIn(6, 100)

        val scaled = Bitmap.createScaledBitmap(bitmap, cols, rows, true)
        val pixels = IntArray(cols * rows)
        scaled.getPixels(pixels, 0, cols, 0, 0, cols, rows)
        if (scaled !== bitmap) {
            scaled.recycle()
        }

        return convertArgbGrid(
            pixels = pixels,
            cols = cols,
            rows = rows,
            config = config,
            layerName = layerName
        )
    }

    /**
     * Converts a row-major (top-to-bottom) ARGB pixel array into a quantized palette and editable [ChartLayer].
     */
    fun convertArgbGrid(
        pixels: IntArray,
        cols: Int,
        rows: Int,
        config: ImageConversionConfig,
        layerName: String = "Imagen convertida"
    ): ImageConversionResult {
        require(pixels.size == cols * rows) { "Pixel count must equal cols * rows" }
        val k = config.maxColors.coerceIn(2, 16)

        // Collect opaque samples for K-Means
        val samples = mutableListOf<IntArray>()
        for (px in pixels) {
            val a = (px ushr 24) and 0xFF
            if (a < 64) continue
            val r = (px ushr 16) and 0xFF
            val g = (px ushr 8) and 0xFF
            val b = px and 0xFF
            if (config.skipNearWhiteBackground && r > 242 && g > 242 && b > 242) continue
            samples.add(intArrayOf(r, g, b))
        }

        val centroids = if (samples.isEmpty()) {
            listOf(intArrayOf(43, 38, 35))
        } else {
            runKMeans(samples, minOf(k, samples.size))
        }

        val yarnColors = centroids.mapIndexed { idx, rgb ->
            val argb = (0xFFL shl 24) or
                ((rgb[0].toLong() and 0xFF) shl 16) or
                ((rgb[1].toLong() and 0xFF) shl 8) or
                (rgb[2].toLong() and 0xFF)
            YarnColor(
                id = "img_c_${idx + 1}_${UUID.randomUUID().toString().take(4)}",
                name = "Hilo ${idx + 1}",
                argb = argb
            )
        }

        val stitches = mutableListOf<PlacedStitch>()
        for (imgY in 0 until rows) {
            // Row 1 is at the bottom of the crochet chart
            val crochetRow = rows - imgY
            val worldY = ((rows - 1) / 2f - (crochetRow - 1)) * config.stitchAspectRatio
            for (imgX in 0 until cols) {
                val px = pixels[imgY * cols + imgX]
                val a = (px ushr 24) and 0xFF
                if (a < 64) continue
                val r = (px ushr 16) and 0xFF
                val g = (px ushr 8) and 0xFF
                val b = px and 0xFF
                if (config.skipNearWhiteBackground && r > 242 && g > 242 && b > 242) continue

                val nearestIdx = nearestCentroidIndex(r, g, b, centroids)
                val worldX = imgX - (cols - 1) / 2f

                stitches.add(
                    PlacedStitch(
                        type = config.stitchType,
                        x = worldX,
                        y = worldY,
                        rotationDeg = 0f,
                        colorId = yarnColors[nearestIdx].id,
                        rowOrRound = crochetRow
                    )
                )
            }
        }

        return ImageConversionResult(
            cols = cols,
            rows = rows,
            palette = yarnColors,
            layer = ChartLayer(
                name = layerName,
                stitches = stitches
            )
        )
    }

    private fun runKMeans(samples: List<IntArray>, k: Int, iterations: Int = 10): List<IntArray> {
        // Deterministic K-Means++ style farthest-first initialization
        val centroids = mutableListOf<IntArray>()
        centroids.add(samples[0].copyOf())

        while (centroids.size < k) {
            var bestSample = samples[0]
            var bestDist = -1L
            for (s in samples) {
                var minDist = Long.MAX_VALUE
                for (c in centroids) {
                    val d = sqDist(s[0], s[1], s[2], c[0], c[1], c[2])
                    if (d < minDist) minDist = d
                }
                if (minDist > bestDist) {
                    bestDist = minDist
                    bestSample = s
                }
            }
            if (bestDist <= 0L) break
            centroids.add(bestSample.copyOf())
        }

        val actualK = centroids.size
        val sumsR = LongArray(actualK)
        val sumsG = LongArray(actualK)
        val sumsB = LongArray(actualK)
        val counts = IntArray(actualK)

        repeat(iterations) {
            sumsR.fill(0L)
            sumsG.fill(0L)
            sumsB.fill(0L)
            counts.fill(0)

            for (s in samples) {
                val idx = nearestCentroidIndex(s[0], s[1], s[2], centroids)
                sumsR[idx] += s[0]
                sumsG[idx] += s[1]
                sumsB[idx] += s[2]
                counts[idx]++
            }

            for (i in 0 until actualK) {
                if (counts[i] > 0) {
                    centroids[i][0] = (sumsR[i] / counts[i]).toInt().coerceIn(0, 255)
                    centroids[i][1] = (sumsG[i] / counts[i]).toInt().coerceIn(0, 255)
                    centroids[i][2] = (sumsB[i] / counts[i]).toInt().coerceIn(0, 255)
                }
            }
        }

        return centroids
    }

    private fun nearestCentroidIndex(r: Int, g: Int, b: Int, centroids: List<IntArray>): Int {
        var bestIdx = 0
        var bestDist = Long.MAX_VALUE
        for (i in centroids.indices) {
            val c = centroids[i]
            val d = sqDist(r, g, b, c[0], c[1], c[2])
            if (d < bestDist) {
                bestDist = d
                bestIdx = i
            }
        }
        return bestIdx
    }

    private fun sqDist(r1: Int, g1: Int, b1: Int, r2: Int, g2: Int, b2: Int): Long {
        val dr = (r1 - r2).toLong()
        val dg = (g1 - g2).toLong()
        val db = (b1 - b2).toLong()
        // Perceptual weighting
        return 2L * dr * dr + 4L * dg * dg + 3L * db * db
    }
}
