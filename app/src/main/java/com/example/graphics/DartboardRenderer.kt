package com.example.graphics

import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.GLUtils
import android.opengl.Matrix
import com.example.physics.DartFlightResult
import com.example.physics.DartPhysicsEngine
import com.example.physics.ThrowParameters
import com.example.physics.Vector3
import com.example.scoring.DartHit
import com.example.settings.GraphicsQuality
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

data class EmbeddedDartVisual(
    val hit: DartHit,
    val pitchDeg: Float,
    val yawDeg: Float,
    val playerIndex: Int,
    val impactTimeNanos: Long
)

private data class Particle3D(
    var x: Float,
    var y: Float,
    var z: Float,
    var vx: Float,
    var vy: Float,
    var vz: Float,
    var life: Float,
    val maxLife: Float,
    val r: Float,
    val g: Float,
    val b: Float
)

class DartboardRenderer(
    private val onFlightImpact: (DartHit) -> Unit
) : GLSurfaceView.Renderer {

    private var litColorShader: LitColorShader? = null
    private var litTexturedShader: LitTexturedShader? = null
    private var overlayShader: UnlitOverlayShader? = null

    private var boardDiscMesh: TexturedMesh? = null
    private var backdropMesh: TexturedMesh? = null
    private var boardRimMesh: ColoredMesh? = null
    private var p1DartMesh: ColoredMesh? = null
    private var p2DartMesh: ColoredMesh? = null

    private var boardTextureId = 0
    private var backdropTextureId = 0
    private var shadowTextureId = 0
    private var shadowMesh: TexturedMesh? = null

    private var currentQuality = GraphicsQuality.HIGH
    private var pendingQuality: GraphicsQuality? = null

    private val projectionMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val modelMatrix = FloatArray(16)
    private val vpMatrix = FloatArray(16)
    private val mvpMatrix = FloatArray(16)

    private var viewportWidth = 1
    private var viewportHeight = 1

    // Volatile / synchronized scene state updated from Compose/UI/ViewModel
    private val stateLock = Any()
    private var embeddedDarts: List<EmbeddedDartVisual> = emptyList()
    private var activePlayerIndex: Int = 0
    private var aimingThrowParams: ThrowParameters? = null
    private var showTrajectoryGuide: Boolean = true
    private var zoomEnabled: Boolean = false

    // Active flight animation state
    private var activeFlight: DartFlightResult? = null
    private var activeFlightPlayerIndex: Int = 0
    private var activeFlightStartNanos: Long = 0L
    private var flightCallbackFired: Boolean = false

    // Particles & camera smoothing
    private val particles = mutableListOf<Particle3D>()
    private var lastFrameNanos = System.nanoTime()
    private var currentCamZ = 1.90f
    private var currentCamX = 0f
    private var currentCamY = 0f

    fun setGraphicsQuality(quality: GraphicsQuality) {
        synchronized(stateLock) {
            if (quality != currentQuality) {
                pendingQuality = quality
            }
        }
    }

    fun setShowTrajectoryGuide(show: Boolean) {
        synchronized(stateLock) {
            showTrajectoryGuide = show
        }
    }

    fun setZoomEnabled(zoom: Boolean) {
        synchronized(stateLock) {
            zoomEnabled = zoom
        }
    }

    fun updateBoardState(
        darts: List<EmbeddedDartVisual>,
        currentPlayerIndex: Int
    ) {
        synchronized(stateLock) {
            embeddedDarts = darts
            activePlayerIndex = currentPlayerIndex
        }
    }

    fun setAimingParams(params: ThrowParameters?) {
        synchronized(stateLock) {
            aimingThrowParams = params
        }
    }

    fun startFlightAnimation(
        flight: DartFlightResult,
        playerIndex: Int
    ) {
        synchronized(stateLock) {
            activeFlight = flight
            activeFlightPlayerIndex = playerIndex
            activeFlightStartNanos = System.nanoTime()
            flightCallbackFired = false
            aimingThrowParams = null
        }
    }

    fun spawnImpactParticles(x: Float, y: Float, isHighScore: Boolean) {
        synchronized(stateLock) {
            val count = currentQuality.particleCount
            if (count <= 0) return
            val rng = Random(System.nanoTime())
            val (r, g, b) = if (isHighScore) Triple(1f, 0.84f, 0.25f) else Triple(0.92f, 0.88f, 0.78f)
            repeat(count) {
                val angle = rng.nextFloat() * 2f * PI.toFloat()
                val speed = 0.20f + rng.nextFloat() * 0.45f
                particles.add(
                    Particle3D(
                        x = x,
                        y = y,
                        z = 0.006f,
                        vx = cos(angle) * speed,
                        vy = sin(angle) * speed,
                        vz = 0.15f + rng.nextFloat() * 0.35f,
                        life = 0f,
                        maxLife = 0.32f + rng.nextFloat() * 0.22f,
                        r = r,
                        g = g,
                        b = b
                    )
                )
            }
        }
    }

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(0.05f, 0.06f, 0.09f, 1f)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)

        litColorShader = LitColorShader()
        litTexturedShader = LitTexturedShader()
        overlayShader = UnlitOverlayShader()

        boardDiscMesh = MeshFactory3D.createDartboardFrontDisc()
        backdropMesh = MeshFactory3D.createArenaBackdropQuad()
        boardRimMesh = MeshFactory3D.createBoardRimCylinder()
        p1DartMesh = MeshFactory3D.createDartMesh(
            barrelColor = Triple(0.86f, 0.68f, 0.26f), // Championship Gold/Tungsten
            flightColor = Triple(0.84f, 0.18f, 0.22f)  // Tournament Crimson
        )
        p2DartMesh = MeshFactory3D.createDartMesh(
            barrelColor = Triple(0.75f, 0.80f, 0.86f), // Brushed Titanium
            flightColor = Triple(0.14f, 0.62f, 0.92f)  // Electric Sapphire
        )
        shadowMesh = createShadowDiscMesh()

        uploadBoardTexture(currentQuality.textureSize)
        backdropTextureId = uploadBitmapTexture(DartboardTextureGenerator.createArenaBackdropBitmap(512))
        shadowTextureId = uploadBitmapTexture(DartboardTextureGenerator.createSoftShadowBitmap(128))
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        viewportWidth = width.coerceAtLeast(1)
        viewportHeight = height.coerceAtLeast(1)
        GLES20.glViewport(0, 0, viewportWidth, viewportHeight)
        updateProjectionMatrix()
    }

    private fun updateProjectionMatrix() {
        val aspect = viewportWidth.toFloat() / viewportHeight.toFloat()
        // Keep board framing comfortable in both Portrait and Landscape while camZ = 1.90 > LAUNCH_Z = 1.45
        val fovY = if (aspect < 1f) {
            (29.5f / aspect.coerceIn(0.45f, 1.0f)).coerceIn(28f, 44f)
        } else {
            21.5f
        }
        Matrix.perspectiveM(projectionMatrix, 0, fovY, aspect, 0.1f, 12f)
    }

    override fun onDrawFrame(gl: GL10?) {
        val now = System.nanoTime()
        val dt = ((now - lastFrameNanos) / 1_000_000_000.0f).coerceIn(0.001f, 0.05f)
        lastFrameNanos = now

        val qualityToBuild: GraphicsQuality?
        val snapEmbedded: List<EmbeddedDartVisual>
        val snapPlayerIdx: Int
        val snapAim: ThrowParameters?
        val snapGuide: Boolean
        val snapZoom: Boolean
        val snapFlight: DartFlightResult?
        val snapFlightPlayer: Int
        val snapFlightStart: Long
        var impactHitToReport: com.example.scoring.DartHit? = null

        synchronized(stateLock) {
            qualityToBuild = pendingQuality
            pendingQuality = null
            snapEmbedded = embeddedDarts
            snapPlayerIdx = activePlayerIndex
            snapAim = aimingThrowParams
            snapGuide = showTrajectoryGuide
            snapZoom = zoomEnabled
            snapFlight = activeFlight
            snapFlightPlayer = activeFlightPlayerIndex
            snapFlightStart = activeFlightStartNanos
        }

        if (qualityToBuild != null) {
            currentQuality = qualityToBuild
            uploadBoardTexture(qualityToBuild.textureSize)
        }

        // Camera target interpolation (zoom mode inspects last dart or bullseye)
        val targetCamZ = if (snapZoom) 0.92f else 1.90f
        val focusDart = snapEmbedded.lastOrNull()?.hit
        val targetCamX = if (snapZoom && focusDart != null) focusDart.xMeters * 0.55f else 0f
        val targetCamY = if (snapZoom && focusDart != null) focusDart.yMeters * 0.55f else 0f
        val lerp = (dt * 7f).coerceAtMost(1f)
        currentCamZ += (targetCamZ - currentCamZ) * lerp
        currentCamX += (targetCamX - currentCamX) * lerp
        currentCamY += (targetCamY - currentCamY) * lerp

        Matrix.setLookAtM(
            viewMatrix, 0,
            currentCamX, currentCamY, currentCamZ,
            currentCamX * 0.65f, currentCamY * 0.65f, 0f,
            0f, 1f, 0f
        )
        Matrix.multiplyMM(vpMatrix, 0, projectionMatrix, 0, viewMatrix, 0)

        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)

        val lightX = 0.25f
        val lightY = 0.65f
        val lightZ = 1.25f

        // 1. Arena backdrop & 3D dartboard disc
        litTexturedShader?.let { texShader ->
            GLES20.glUseProgram(texShader.program)
            GLES20.glUniform3f(texShader.uLightPos, lightX, lightY, lightZ)
            GLES20.glUniform3f(texShader.uCameraPos, currentCamX, currentCamY, currentCamZ)

            // Arena background
            Matrix.setIdentityM(modelMatrix, 0)
            Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)
            GLES20.glUniformMatrix4fv(texShader.uMVPMatrix, 1, false, mvpMatrix, 0)
            GLES20.glUniformMatrix4fv(texShader.uModelMatrix, 1, false, modelMatrix, 0)
            GLES20.glUniform1f(texShader.uSpotlightStrength, 0.15f)
            GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, backdropTextureId)
            GLES20.glUniform1i(texShader.uTexture, 0)
            backdropMesh?.draw(texShader)

            // Dartboard face
            GLES20.glUniform1f(texShader.uSpotlightStrength, 0.35f)
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, boardTextureId)
            boardDiscMesh?.draw(texShader)
        }

        // 2. 3D Board Rim & Darts (Phong lit color shader)
        litColorShader?.let { colShader ->
            GLES20.glUseProgram(colShader.program)
            GLES20.glUniform3f(colShader.uLightPos, lightX, lightY, lightZ)
            GLES20.glUniform3f(colShader.uCameraPos, currentCamX, currentCamY, currentCamZ)

            // Board outer beveled rim
            Matrix.setIdentityM(modelMatrix, 0)
            Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)
            GLES20.glUniformMatrix4fv(colShader.uMVPMatrix, 1, false, mvpMatrix, 0)
            GLES20.glUniformMatrix4fv(colShader.uModelMatrix, 1, false, modelMatrix, 0)
            GLES20.glUniform1f(colShader.uShininess, 22f)
            GLES20.glUniform1f(colShader.uSpecularStrength, 0.25f)
            boardRimMesh?.draw(colShader)

            // Embedded darts with realistic impact wobble
            GLES20.glUniform1f(colShader.uShininess, 48f)
            GLES20.glUniform1f(colShader.uSpecularStrength, 0.72f)
            for (d in snapEmbedded) {
                val ageSec = ((now - d.impactTimeNanos) / 1_000_000_000.0f).coerceAtLeast(0f)
                val wobble = if (ageSec < 0.45f) {
                    (exp((-11f * ageSec).toDouble()) * sin((42f * ageSec).toDouble()) * 5.5).toFloat()
                } else {
                    0f
                }

                if (currentQuality.enableShadows) {
                    drawDartShadow(d.hit.xMeters - 0.014f, d.hit.yMeters - 0.022f, 0.022f)
                    // Re-bind litColorShader after shadow
                    GLES20.glUseProgram(colShader.program)
                }

                Matrix.setIdentityM(modelMatrix, 0)
                Matrix.translateM(modelMatrix, 0, d.hit.xMeters, d.hit.yMeters, 0.001f)
                Matrix.rotateM(modelMatrix, 0, -d.yawDeg + wobble * 0.5f, 0f, 1f, 0f)
                Matrix.rotateM(modelMatrix, 0, d.pitchDeg + wobble, 1f, 0f, 0f)
                Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)
                GLES20.glUniformMatrix4fv(colShader.uMVPMatrix, 1, false, mvpMatrix, 0)
                GLES20.glUniformMatrix4fv(colShader.uModelMatrix, 1, false, modelMatrix, 0)
                val mesh = if (d.playerIndex == 0) p1DartMesh else p2DartMesh
                mesh?.draw(colShader)
            }

            // Active in-flight dart
            if (snapFlight != null) {
                val elapsed = ((now - snapFlightStart) / 1_000_000_000.0f).coerceAtLeast(0f)
                val total = snapFlight.flightDurationSec.coerceAtLeast(0.08f)
                if (elapsed >= total) {
                    synchronized(stateLock) {
                        if (!flightCallbackFired) {
                            flightCallbackFired = true
                            activeFlight = null
                            impactHitToReport = com.example.scoring.DartboardGeometry.evaluateHit(
                                snapFlight.impactX,
                                snapFlight.impactY
                            )
                        }
                    }
                } else {
                    val traj = snapFlight.trajectory
                    val frac = (elapsed / total).coerceIn(0f, 1f)
                    val ptIdx = (frac * (traj.size - 1)).toInt().coerceIn(0, traj.size - 1)
                    val pt = traj[ptIdx]

                    if (currentQuality.enableShadows) {
                        val proximity = (1f - (pt.position.z / DartPhysicsEngine.LAUNCH_Z)).coerceIn(0f, 1f)
                        if (proximity > 0.35f) {
                            drawDartShadow(
                                pt.position.x - 0.015f,
                                pt.position.y - 0.025f,
                                0.032f - proximity * 0.010f
                            )
                            GLES20.glUseProgram(colShader.program)
                        }
                    }

                    Matrix.setIdentityM(modelMatrix, 0)
                    Matrix.translateM(modelMatrix, 0, pt.position.x, pt.position.y, pt.position.z)
                    Matrix.rotateM(modelMatrix, 0, -pt.yawDeg, 0f, 1f, 0f)
                    Matrix.rotateM(modelMatrix, 0, pt.pitchDeg, 1f, 0f, 0f)
                    Matrix.rotateM(modelMatrix, 0, elapsed * 540f, 0f, 0f, 1f) // Spin in flight
                    Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)
                    GLES20.glUniformMatrix4fv(colShader.uMVPMatrix, 1, false, mvpMatrix, 0)
                    GLES20.glUniformMatrix4fv(colShader.uModelMatrix, 1, false, modelMatrix, 0)
                    val mesh = if (snapFlightPlayer == 0) p1DartMesh else p2DartMesh
                    mesh?.draw(colShader)
                }
            } else if (!snapZoom) {
                // Foreground held dart ready to throw
                val pos = snapAim?.startPosition ?: Vector3(0f, -0.095f, DartPhysicsEngine.LAUNCH_Z)
                val (pitch, yaw) = if (snapAim != null) {
                    DartPhysicsEngine.orientationFromVelocity(snapAim.initialVelocity)
                } else {
                    6f to 0f
                }
                Matrix.setIdentityM(modelMatrix, 0)
                Matrix.translateM(modelMatrix, 0, pos.x, pos.y, pos.z)
                Matrix.rotateM(modelMatrix, 0, -yaw, 0f, 1f, 0f)
                Matrix.rotateM(modelMatrix, 0, pitch, 1f, 0f, 0f)
                Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)
                GLES20.glUniformMatrix4fv(colShader.uMVPMatrix, 1, false, mvpMatrix, 0)
                GLES20.glUniformMatrix4fv(colShader.uModelMatrix, 1, false, modelMatrix, 0)
                val mesh = if (snapPlayerIdx == 0) p1DartMesh else p2DartMesh
                mesh?.draw(colShader)
            }
        }

        // 3. Trajectory Guide + Aim Reticle + Impact Particles
        overlayShader?.let { ovShader ->
            GLES20.glUseProgram(ovShader.program)
            GLES20.glUniformMatrix4fv(ovShader.uMVPMatrix, 1, false, vpMatrix, 0)

            if (snapAim != null && snapFlight == null && snapGuide) {
                drawTrajectoryGuide(ovShader, snapAim)
            }

            updateAndDrawParticles(ovShader, dt)
        }

        impactHitToReport?.let { hit ->
            onFlightImpact(hit)
        }
    }

    private fun drawDartShadow(x: Float, y: Float, radius: Float) {
        val texShader = litTexturedShader ?: return
        val mesh = shadowMesh ?: return
        GLES20.glDepthMask(false)
        GLES20.glUseProgram(texShader.program)
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, x, y, 0.0012f)
        Matrix.scaleM(modelMatrix, 0, radius, radius * 1.4f, 1f)
        Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)
        GLES20.glUniformMatrix4fv(texShader.uMVPMatrix, 1, false, mvpMatrix, 0)
        GLES20.glUniformMatrix4fv(texShader.uModelMatrix, 1, false, modelMatrix, 0)
        GLES20.glUniform1f(texShader.uSpotlightStrength, 0f)
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, shadowTextureId)
        GLES20.glUniform1i(texShader.uTexture, 0)
        mesh.draw(texShader)
        GLES20.glDepthMask(true)
    }

    private fun drawTrajectoryGuide(shader: UnlitOverlayShader, params: ThrowParameters) {
        val pts = DartPhysicsEngine.previewTrajectoryPoints(params, fractionOfFlight = 0.88f, pointCount = 16)
        val sim = DartPhysicsEngine.simulateFlight(params)

        // Trajectory dots
        val dotVerts = FloatArray(pts.size * 7)
        for (i in pts.indices) {
            val p = pts[i]
            val alpha = (1f - i / pts.size.toFloat()) * 0.82f + 0.12f
            val base = i * 7
            dotVerts[base] = p.x
            dotVerts[base + 1] = p.y
            dotVerts[base + 2] = p.z
            dotVerts[base + 3] = 1.0f
            dotVerts[base + 4] = 0.86f
            dotVerts[base + 5] = 0.30f
            dotVerts[base + 6] = alpha
        }

        val dotBuf = floatBufferOf(dotVerts)
        GLES20.glUniform1f(shader.uIsPoint, 1f)
        GLES20.glUniform1f(shader.uPointSize, 13f)
        drawOverlayBuffer(shader, dotBuf, pts.size, GLES20.GL_POINTS)

        // Subtle projected landing ring on the board
        val ringSegs = 28
        val ringR = 0.011f
        val ringVerts = FloatArray(ringSegs * 7)
        for (i in 0 until ringSegs) {
            val a = (2.0 * PI * i) / ringSegs
            val base = i * 7
            ringVerts[base] = sim.impactX + (ringR * cos(a)).toFloat()
            ringVerts[base + 1] = sim.impactY + (ringR * sin(a)).toFloat()
            ringVerts[base + 2] = 0.0025f
            ringVerts[base + 3] = 1.0f
            ringVerts[base + 4] = 0.88f
            ringVerts[base + 5] = 0.32f
            ringVerts[base + 6] = 0.85f
        }
        val ringBuf = floatBufferOf(ringVerts)
        GLES20.glUniform1f(shader.uIsPoint, 0f)
        GLES20.glLineWidth(3.0f)
        drawOverlayBuffer(shader, ringBuf, ringSegs, GLES20.GL_LINE_LOOP)
    }

    private fun updateAndDrawParticles(shader: UnlitOverlayShader, dt: Float) {
        val snapshot: List<Particle3D>
        synchronized(stateLock) {
            val iter = particles.iterator()
            while (iter.hasNext()) {
                val p = iter.next()
                p.life += dt
                if (p.life >= p.maxLife) {
                    iter.remove()
                } else {
                    p.x += p.vx * dt
                    p.y += p.vy * dt
                    p.z += p.vz * dt
                    p.vy -= 1.2f * dt
                }
            }
            if (particles.isEmpty()) return
            snapshot = particles.toList()
        }

        val verts = FloatArray(snapshot.size * 7)
        for (i in snapshot.indices) {
            val p = snapshot[i]
            val alpha = (1f - (p.life / p.maxLife)).coerceIn(0f, 1f)
            val base = i * 7
            verts[base] = p.x
            verts[base + 1] = p.y
            verts[base + 2] = p.z
            verts[base + 3] = p.r
            verts[base + 4] = p.g
            verts[base + 5] = p.b
            verts[base + 6] = alpha
        }
        val buf = floatBufferOf(verts)
        GLES20.glUniform1f(shader.uIsPoint, 1f)
        GLES20.glUniform1f(shader.uPointSize, 10f)
        drawOverlayBuffer(shader, buf, snapshot.size, GLES20.GL_POINTS)
    }

    private fun drawOverlayBuffer(shader: UnlitOverlayShader, buf: FloatBuffer, count: Int, mode: Int) {
        val stride = 7 * 4
        buf.position(0)
        GLES20.glEnableVertexAttribArray(shader.aPosition)
        GLES20.glVertexAttribPointer(shader.aPosition, 3, GLES20.GL_FLOAT, false, stride, buf)

        buf.position(3)
        GLES20.glEnableVertexAttribArray(shader.aColor)
        GLES20.glVertexAttribPointer(shader.aColor, 4, GLES20.GL_FLOAT, false, stride, buf)

        GLES20.glDrawArrays(mode, 0, count)

        GLES20.glDisableVertexAttribArray(shader.aPosition)
        GLES20.glDisableVertexAttribArray(shader.aColor)
    }

    private fun floatBufferOf(arr: FloatArray): FloatBuffer =
        ByteBuffer.allocateDirect(arr.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .apply {
                put(arr)
                position(0)
            }

    private fun createShadowDiscMesh(): TexturedMesh {
        val v = floatArrayOf(
            -1f, -1f, 0f, 0f, 0f, 1f, 0f, 1f,
             1f, -1f, 0f, 0f, 0f, 1f, 1f, 1f,
             1f,  1f, 0f, 0f, 0f, 1f, 1f, 0f,
            -1f, -1f, 0f, 0f, 0f, 1f, 0f, 1f,
             1f,  1f, 0f, 0f, 0f, 1f, 1f, 0f,
            -1f,  1f, 0f, 0f, 0f, 1f, 0f, 0f
        )
        return TexturedMesh(v, 6)
    }

    private fun uploadBoardTexture(size: Int) {
        if (boardTextureId != 0) {
            GLES20.glDeleteTextures(1, intArrayOf(boardTextureId), 0)
        }
        boardTextureId = uploadBitmapTexture(DartboardTextureGenerator.createDartboardBitmap(size))
    }

    private fun uploadBitmapTexture(bitmap: android.graphics.Bitmap): Int {
        val ids = IntArray(1)
        GLES20.glGenTextures(1, ids, 0)
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, ids[0])
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR_MIPMAP_LINEAR)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE)
        GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bitmap, 0)
        GLES20.glGenerateMipmap(GLES20.GL_TEXTURE_2D)
        bitmap.recycle()
        return ids[0]
    }
}
