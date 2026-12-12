package com.example.scoring

import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

enum class HitRing {
    INNER_BULL,
    OUTER_BULL,
    INNER_SINGLE,
    TRIPLE,
    OUTER_SINGLE,
    DOUBLE,
    MISS
}

data class DartHit(
    val xMeters: Float,
    val yMeters: Float,
    val sector: Int,
    val ring: HitRing,
    val points: Int,
    val multiplier: Int,
    val nearWire: Boolean
) {
    val isDoubleOutEligible: Boolean
        get() = ring == HitRing.DOUBLE || ring == HitRing.INNER_BULL

    val isBullseye: Boolean
        get() = ring == HitRing.INNER_BULL || ring == HitRing.OUTER_BULL

    val label: String
        get() = when (ring) {
            HitRing.INNER_BULL -> "BULL"
            HitRing.OUTER_BULL -> "25"
            HitRing.TRIPLE -> "T$sector"
            HitRing.DOUBLE -> "D$sector"
            HitRing.INNER_SINGLE, HitRing.OUTER_SINGLE -> "$sector"
            HitRing.MISS -> "MISS"
        }
}

object DartboardGeometry {
    // Regulation WDF / PDC dartboard dimensions in meters
    const val INNER_BULL_RADIUS_M = 0.00635f
    const val OUTER_BULL_RADIUS_M = 0.01590f
    const val TRIPLE_INNER_RADIUS_M = 0.09900f
    const val TRIPLE_OUTER_RADIUS_M = 0.10700f
    const val DOUBLE_INNER_RADIUS_M = 0.16200f
    const val DOUBLE_OUTER_RADIUS_M = 0.17000f
    const val SURROUND_RADIUS_M = 0.22500f

    // Clockwise starting at 12 o'clock (+Y axis)
    val SECTORS = intArrayOf(
        20, 1, 18, 4, 13, 6, 10, 15, 2, 17,
        3, 19, 7, 16, 8, 11, 14, 9, 12, 5
    )

    private val RING_WIRE_RADII = floatArrayOf(
        INNER_BULL_RADIUS_M,
        OUTER_BULL_RADIUS_M,
        TRIPLE_INNER_RADIUS_M,
        TRIPLE_OUTER_RADIUS_M,
        DOUBLE_INNER_RADIUS_M,
        DOUBLE_OUTER_RADIUS_M
    )

    fun evaluateHit(xMeters: Float, yMeters: Float): DartHit {
        val r = hypot(xMeters.toDouble(), yMeters.toDouble()).toFloat()

        // Angle clockwise from +Y (12 o'clock)
        val angleRad = atan2(xMeters.toDouble(), yMeters.toDouble())
        val angleDeg = ((Math.toDegrees(angleRad) % 360.0) + 360.0) % 360.0
        val shifted = (angleDeg + 9.0) % 360.0
        val sectorIndex = (shifted / 18.0).toInt().coerceIn(0, 19)
        val sector = SECTORS[sectorIndex]

        val ring = when {
            r <= INNER_BULL_RADIUS_M -> HitRing.INNER_BULL
            r <= OUTER_BULL_RADIUS_M -> HitRing.OUTER_BULL
            r <= TRIPLE_INNER_RADIUS_M -> HitRing.INNER_SINGLE
            r <= TRIPLE_OUTER_RADIUS_M -> HitRing.TRIPLE
            r <= DOUBLE_INNER_RADIUS_M -> HitRing.OUTER_SINGLE
            r <= DOUBLE_OUTER_RADIUS_M -> HitRing.DOUBLE
            else -> HitRing.MISS
        }

        val (points, multiplier) = when (ring) {
            HitRing.INNER_BULL -> 50 to 2
            HitRing.OUTER_BULL -> 25 to 1
            HitRing.INNER_SINGLE, HitRing.OUTER_SINGLE -> sector to 1
            HitRing.TRIPLE -> (sector * 3) to 3
            HitRing.DOUBLE -> (sector * 2) to 2
            HitRing.MISS -> 0 to 0
        }

        val nearRingWire = RING_WIRE_RADII.any { kotlin.math.abs(r - it) < 0.0012f }
        val sectorCenterDeg = sectorIndex * 18.0
        val deltaFromEdgeDeg = kotlin.math.abs(
            ((angleDeg - (sectorCenterDeg - 9.0) + 540.0) % 18.0).let {
                if (it > 9.0) 18.0 - it else it
            }
        )
        val radialWireDistM = if (r > OUTER_BULL_RADIUS_M && r <= DOUBLE_OUTER_RADIUS_M) {
            r * sin(Math.toRadians(deltaFromEdgeDeg)).toFloat()
        } else {
            1f
        }
        val nearWire = nearRingWire || radialWireDistM < 0.0011f

        return DartHit(
            xMeters = xMeters,
            yMeters = yMeters,
            sector = if (ring == HitRing.INNER_BULL || ring == HitRing.OUTER_BULL || ring == HitRing.MISS) 0 else sector,
            ring = ring,
            points = points,
            multiplier = multiplier,
            nearWire = nearWire
        )
    }

    fun targetCenterFor(sector: Int, ring: HitRing): Pair<Float, Float> {
        if (ring == HitRing.INNER_BULL || ring == HitRing.OUTER_BULL) {
            return 0f to 0f
        }
        val idx = SECTORS.indexOf(sector).coerceAtLeast(0)
        val angleRad = idx * 18.0 * PI / 180.0
        val radius = when (ring) {
            HitRing.TRIPLE -> (TRIPLE_INNER_RADIUS_M + TRIPLE_OUTER_RADIUS_M) * 0.5f
            HitRing.DOUBLE -> (DOUBLE_INNER_RADIUS_M + DOUBLE_OUTER_RADIUS_M) * 0.5f
            HitRing.INNER_SINGLE -> (OUTER_BULL_RADIUS_M + TRIPLE_INNER_RADIUS_M) * 0.52f
            HitRing.OUTER_SINGLE -> (TRIPLE_OUTER_RADIUS_M + DOUBLE_INNER_RADIUS_M) * 0.5f
            HitRing.MISS -> SURROUND_RADIUS_M * 0.9f
        }
        val x = (radius * sin(angleRad)).toFloat()
        val y = (radius * cos(angleRad)).toFloat()
        return x to y
    }
}
