package com.example.ai

import com.example.physics.DartPhysicsEngine
import com.example.physics.ThrowParameters
import com.example.scoring.CheckoutCalculator
import com.example.scoring.DartboardGeometry
import com.example.scoring.HitRing
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

enum class AiDifficulty(val sigmaMeters: Float, val speedBase: Float) {
    EASY(sigmaMeters = 0.032f, speedBase = 5.1f),
    MEDIUM(sigmaMeters = 0.0155f, speedBase = 5.6f),
    PRO(sigmaMeters = 0.0068f, speedBase = 6.1f)
}

data class AiPlannedShot(
    val intendedTargetLabel: String,
    val intendedX: Float,
    val intendedY: Float,
    val actualTargetX: Float,
    val actualTargetY: Float,
    val throwParameters: ThrowParameters
)

class DartAiEngine(private val random: Random = Random.Default) {

    fun planShot(
        difficulty: AiDifficulty,
        currentScore: Int,
        dartsLeftInTurn: Int,
        isCountdownMode: Boolean
    ): AiPlannedShot {
        val (label, targetX, targetY) = chooseTarget(
            difficulty = difficulty,
            currentScore = currentScore,
            dartsLeftInTurn = dartsLeftInTurn,
            isCountdownMode = isCountdownMode
        )

        // Realistic 2D Gaussian aiming dispersion around the chosen target
        val (dx, dy) = sampleGaussian2D(difficulty.sigmaMeters)
        val maxOffset = DartboardGeometry.SURROUND_RADIUS_M * 0.96f
        val actualX = (targetX + dx).coerceIn(-maxOffset, maxOffset)
        val actualY = (targetY + dy).coerceIn(-maxOffset, maxOffset)

        val speedJitter = (random.nextFloat() - 0.5f) * 0.3f
        val throwParams = DartPhysicsEngine.solveThrowForTarget(
            targetX = actualX,
            targetY = actualY,
            forwardSpeed = difficulty.speedBase + speedJitter
        )

        return AiPlannedShot(
            intendedTargetLabel = label,
            intendedX = targetX,
            intendedY = targetY,
            actualTargetX = actualX,
            actualTargetY = actualY,
            throwParameters = throwParams
        )
    }

    private fun chooseTarget(
        difficulty: AiDifficulty,
        currentScore: Int,
        dartsLeftInTurn: Int,
        isCountdownMode: Boolean
    ): Triple<String, Float, Float> {
        if (!isCountdownMode) {
            return when (difficulty) {
                AiDifficulty.EASY -> {
                    val (x, y) = DartboardGeometry.targetCenterFor(20, HitRing.OUTER_SINGLE)
                    Triple("20", x, y)
                }
                AiDifficulty.MEDIUM, AiDifficulty.PRO -> {
                    val (x, y) = DartboardGeometry.targetCenterFor(20, HitRing.TRIPLE)
                    Triple("T20", x, y)
                }
            }
        }

        // Countdown mode (301 / 501 Double Out)
        if (currentScore <= 170) {
            val checkout = CheckoutCalculator.suggestCheckout(currentScore, dartsLeftInTurn)
            if (checkout.isNotEmpty() && (difficulty != AiDifficulty.EASY || currentScore <= 40)) {
                val first = checkout.first()
                val (x, y) = DartboardGeometry.targetCenterFor(first.sector, first.ring)
                return Triple(first.label, x, y)
            }
        }

        // Setup odd scores below 40 for an easy double (e.g., 35 -> S3 leaves D16)
        if (currentScore in 3..39 && currentScore % 2 == 1) {
            val setupSector = if (currentScore > 20) 19 else 1
            val (x, y) = DartboardGeometry.targetCenterFor(setupSector, HitRing.INNER_SINGLE)
            return Triple("$setupSector", x, y)
        }

        // High-score phase
        return when (difficulty) {
            AiDifficulty.EASY -> {
                val sector = if (random.nextFloat() < 0.7f) 20 else 19
                val (x, y) = DartboardGeometry.targetCenterFor(sector, HitRing.OUTER_SINGLE)
                Triple("$sector", x, y)
            }
            AiDifficulty.MEDIUM -> {
                val (x, y) = DartboardGeometry.targetCenterFor(20, HitRing.TRIPLE)
                Triple("T20", x, y)
            }
            AiDifficulty.PRO -> {
                // Switch to T19 occasionally like pro players for cover/setup
                val sector = if (currentScore in 171..230 && currentScore % 3 == 0) 19 else 20
                val (x, y) = DartboardGeometry.targetCenterFor(sector, HitRing.TRIPLE)
                Triple("T$sector", x, y)
            }
        }
    }

    private fun sampleGaussian2D(sigma: Float): Pair<Float, Float> {
        val u1 = random.nextDouble().coerceIn(1e-7, 1.0)
        val u2 = random.nextDouble()
        val mag = sigma * sqrt(-2.0 * ln(u1))
        val angle = 2.0 * Math.PI * u2
        return (mag * cos(angle)).toFloat() to (mag * sin(angle)).toFloat()
    }
}
