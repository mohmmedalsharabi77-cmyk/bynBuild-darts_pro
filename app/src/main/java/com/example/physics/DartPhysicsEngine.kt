package com.example.physics

import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.sqrt

data class Vector3(
    val x: Float = 0f,
    val y: Float = 0f,
    val z: Float = 0f
) {
    operator fun plus(other: Vector3) = Vector3(x + other.x, y + other.y, z + other.z)
    operator fun minus(other: Vector3) = Vector3(x - other.x, y - other.y, z - other.z)
    operator fun times(scalar: Float) = Vector3(x * scalar, y * scalar, z * scalar)

    fun length(): Float = sqrt(x * x + y * y + z * z)
}

data class ThrowParameters(
    val startPosition: Vector3,
    val initialVelocity: Vector3
)

data class TrajectoryPoint(
    val position: Vector3,
    val pitchDeg: Float,
    val yawDeg: Float,
    val timeSec: Float
)

data class DartFlightResult(
    val trajectory: List<TrajectoryPoint>,
    val impactX: Float,
    val impactY: Float,
    val impactPitchDeg: Float,
    val impactYawDeg: Float,
    val flightDurationSec: Float
)

object DartPhysicsEngine {
    const val LAUNCH_Z = 1.45f
    const val BOARD_Z = 0.0f
    const val GRAVITY = 3.60f // Tuned realistic visual gravity for 1.45m 3D camera-space throw

    const val MIN_SPEED_Z = 3.5f
    const val MAX_SPEED_Z = 7.4f

    /**
     * Converts normalized touch drag vector into deterministic, skill-based 3D throw parameters.
     * dragXNorm, dragYNorm are drag deltas normalized by min(viewportWidth, viewportHeight).
     * Positive dragYNorm = user pulled finger downward (slingshot pull-back).
     */
    fun computeThrowFromDrag(
        dragXNorm: Float,
        dragYNorm: Float,
        aimSensitivity: Float = 1.0f
    ): ThrowParameters? {
        // Require deliberate downward pull-back to launch
        if (dragYNorm < 0.045f) return null

        val powerRatio = ((dragYNorm - 0.045f) / 0.34f).coerceIn(0.05f, 1.0f)
        val forwardSpeed = MIN_SPEED_Z + powerRatio * (MAX_SPEED_Z - MIN_SPEED_Z)

        // Start point slightly below center so the dart sits comfortably in the hand zone
        val startX = (dragXNorm * 0.14f).coerceIn(-0.08f, 0.08f)
        val startY = (-0.09f - powerRatio * 0.05f).coerceIn(-0.15f, -0.07f)
        val startPos = Vector3(startX, startY, LAUNCH_Z)

        // Nominal flight time to board
        val tFlight = LAUNCH_Z / forwardSpeed

        // Slingshot horizontal mapping: pulling left aims right, pulling right aims left
        val targetX = (-dragXNorm * 0.85f * aimSensitivity).coerceIn(-0.26f, 0.26f)
        // Sweet spot at ~58% power hits center (y=0); softer drops low, harder rises high
        val sweetSpotPower = 0.56f
        val targetY = ((powerRatio - sweetSpotPower) * 0.36f * aimSensitivity).coerceIn(-0.26f, 0.26f)

        // Gravity compensation centered around sweet-spot speed so player feels true arc & drop
        val sweetSpeed = MIN_SPEED_Z + sweetSpotPower * (MAX_SPEED_Z - MIN_SPEED_Z)
        val sweetFlight = LAUNCH_Z / sweetSpeed
        val nominalDrop = 0.5f * GRAVITY * sweetFlight * sweetFlight

        val vx = (targetX - startPos.x) / tFlight
        val vy = (targetY - startPos.y + nominalDrop) / tFlight
        val vz = -forwardSpeed

        return ThrowParameters(
            startPosition = startPos,
            initialVelocity = Vector3(vx, vy, vz)
        )
    }

    /**
     * Inverse solver used by the AI so AI darts follow the exact same 3D parabolic physics!
     */
    fun solveThrowForTarget(
        targetX: Float,
        targetY: Float,
        forwardSpeed: Float = 5.6f
    ): ThrowParameters {
        val startPos = Vector3(0f, -0.11f, LAUNCH_Z)
        val tFlight = LAUNCH_Z / forwardSpeed
        val vx = (targetX - startPos.x) / tFlight
        val vy = (targetY - startPos.y + 0.5f * GRAVITY * tFlight * tFlight) / tFlight
        return ThrowParameters(
            startPosition = startPos,
            initialVelocity = Vector3(vx, vy, -forwardSpeed)
        )
    }

    /**
     * Simulates exact parabolic trajectory under gravity until the dart tip reaches z = BOARD_Z.
     */
    fun simulateFlight(params: ThrowParameters, stepSec: Float = 1f / 120f): DartFlightResult {
        val points = mutableListOf<TrajectoryPoint>()
        var t = 0f
        val v0 = params.initialVelocity
        val p0 = params.startPosition

        val totalTime = (LAUNCH_Z / (-v0.z).coerceAtLeast(0.5f))

        while (t < totalTime) {
            val pos = positionAt(p0, v0, t)
            val vel = velocityAt(v0, t)
            val (pitch, yaw) = orientationFromVelocity(vel)
            points.add(TrajectoryPoint(pos, pitch, yaw, t))
            t += stepSec
        }

        val impactPos = positionAt(p0, v0, totalTime)
        val impactVel = velocityAt(v0, totalTime)
        val (impactPitch, impactYaw) = orientationFromVelocity(impactVel)
        points.add(
            TrajectoryPoint(
                position = Vector3(impactPos.x, impactPos.y, BOARD_Z),
                pitchDeg = impactPitch,
                yawDeg = impactYaw,
                timeSec = totalTime
            )
        )

        return DartFlightResult(
            trajectory = points,
            impactX = impactPos.x,
            impactY = impactPos.y,
            impactPitchDeg = impactPitch,
            impactYawDeg = impactYaw,
            flightDurationSec = totalTime
        )
    }

    fun previewTrajectoryPoints(
        params: ThrowParameters,
        fractionOfFlight: Float = 0.85f,
        pointCount: Int = 18
    ): List<Vector3> {
        val totalTime = LAUNCH_Z / (-params.initialVelocity.z).coerceAtLeast(0.5f)
        val maxTime = totalTime * fractionOfFlight.coerceIn(0.2f, 1.0f)
        return List(pointCount) { idx ->
            val t = maxTime * (idx + 1) / pointCount.toFloat()
            positionAt(params.startPosition, params.initialVelocity, t)
        }
    }

    fun positionAt(p0: Vector3, v0: Vector3, t: Float): Vector3 {
        return Vector3(
            x = p0.x + v0.x * t,
            y = p0.y + v0.y * t - 0.5f * GRAVITY * t * t,
            z = p0.z + v0.z * t
        )
    }

    fun velocityAt(v0: Vector3, t: Float): Vector3 {
        return Vector3(
            x = v0.x,
            y = v0.y - GRAVITY * t,
            z = v0.z
        )
    }

    fun orientationFromVelocity(vel: Vector3): Pair<Float, Float> {
        val horizSpeed = hypot(vel.x.toDouble(), (-vel.z).toDouble()).toFloat().coerceAtLeast(0.001f)
        val pitchDeg = Math.toDegrees(atan2(vel.y.toDouble(), horizSpeed.toDouble())).toFloat()
        val yawDeg = Math.toDegrees(atan2(vel.x.toDouble(), (-vel.z).toDouble())).toFloat()
        return pitchDeg to yawDeg
    }
}
