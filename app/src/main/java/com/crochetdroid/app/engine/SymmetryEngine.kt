package com.crochetdroid.app.engine

import com.crochetdroid.app.model.PlacedStitch
import com.crochetdroid.app.model.SymmetryMode
import java.util.UUID
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

object SymmetryEngine {

    private const val DEDUP_EPSILON = 0.08f

    /**
     * Expands a base stitch into 1..N stitches according to the active [SymmetryMode].
     * Coordinates are centered around (0, 0). Duplicate points (e.g., on an axis) are deduplicated.
     */
    fun expand(
        base: PlacedStitch,
        mode: SymmetryMode,
        radialOrder: Int = 6
    ): List<PlacedStitch> {
        val candidates = when (mode) {
            SymmetryMode.NONE -> listOf(base)

            SymmetryMode.HORIZONTAL -> listOf(
                base,
                base.copy(
                    id = UUID.randomUUID().toString(),
                    x = -base.x,
                    rotationDeg = normalizeAngle(-base.rotationDeg)
                )
            )

            SymmetryMode.VERTICAL -> listOf(
                base,
                base.copy(
                    id = UUID.randomUUID().toString(),
                    y = -base.y,
                    rotationDeg = normalizeAngle(180f - base.rotationDeg)
                )
            )

            SymmetryMode.QUAD -> listOf(
                base,
                base.copy(
                    id = UUID.randomUUID().toString(),
                    x = -base.x,
                    rotationDeg = normalizeAngle(-base.rotationDeg)
                ),
                base.copy(
                    id = UUID.randomUUID().toString(),
                    y = -base.y,
                    rotationDeg = normalizeAngle(180f - base.rotationDeg)
                ),
                base.copy(
                    id = UUID.randomUUID().toString(),
                    x = -base.x,
                    y = -base.y,
                    rotationDeg = normalizeAngle(base.rotationDeg + 180f)
                )
            )

            SymmetryMode.RADIAL -> {
                val n = radialOrder.coerceIn(2, 24)
                val stepDeg = 360f / n
                (0 until n).map { k ->
                    if (k == 0) {
                        base
                    } else {
                        val deg = stepDeg * k
                        val rad = Math.toRadians(deg.toDouble())
                        val cosA = cos(rad).toFloat()
                        val sinA = sin(rad).toFloat()
                        val rx = base.x * cosA - base.y * sinA
                        val ry = base.x * sinA + base.y * cosA
                        base.copy(
                            id = UUID.randomUUID().toString(),
                            x = rx,
                            y = ry,
                            rotationDeg = normalizeAngle(base.rotationDeg + deg)
                        )
                    }
                }
            }
        }

        val unique = mutableListOf<PlacedStitch>()
        for (c in candidates) {
            val exists = unique.any { hypot(it.x - c.x, it.y - c.y) < DEDUP_EPSILON }
            if (!exists) {
                unique.add(c)
            }
        }
        return unique
    }

    /**
     * Returns all symmetric positions for an erase or hit-test point.
     */
    fun expandPoint(
        x: Float,
        y: Float,
        mode: SymmetryMode,
        radialOrder: Int = 6
    ): List<Pair<Float, Float>> {
        val dummy = PlacedStitch(
            type = com.crochetdroid.app.model.StitchType.SINGLE_CROCHET,
            x = x,
            y = y,
            colorId = ""
        )
        return expand(dummy, mode, radialOrder).map { it.x to it.y }
    }

    fun normalizeAngle(deg: Float): Float {
        var r = deg % 360f
        if (r < 0f) r += 360f
        return if (abs(r - 360f) < 0.001f) 0f else r
    }
}
