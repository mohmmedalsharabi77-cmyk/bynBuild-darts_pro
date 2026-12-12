package com.example.graphics

import android.opengl.GLES20
import com.example.scoring.DartboardGeometry
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import kotlin.math.cos
import kotlin.math.sin

class TexturedMesh(
    vertices: FloatArray, // x,y,z, nx,ny,nz, u,v (stride 8)
    private val vertexCount: Int,
    private val drawMode: Int = GLES20.GL_TRIANGLES
) {
    private val buffer: FloatBuffer = ByteBuffer.allocateDirect(vertices.size * 4)
        .order(ByteOrder.nativeOrder())
        .asFloatBuffer()
        .apply {
            put(vertices)
            position(0)
        }

    fun draw(shader: LitTexturedShader) {
        val stride = 8 * 4
        buffer.position(0)
        GLES20.glEnableVertexAttribArray(shader.aPosition)
        GLES20.glVertexAttribPointer(shader.aPosition, 3, GLES20.GL_FLOAT, false, stride, buffer)

        buffer.position(3)
        GLES20.glEnableVertexAttribArray(shader.aNormal)
        GLES20.glVertexAttribPointer(shader.aNormal, 3, GLES20.GL_FLOAT, false, stride, buffer)

        buffer.position(6)
        GLES20.glEnableVertexAttribArray(shader.aTexCoord)
        GLES20.glVertexAttribPointer(shader.aTexCoord, 2, GLES20.GL_FLOAT, false, stride, buffer)

        GLES20.glDrawArrays(drawMode, 0, vertexCount)

        GLES20.glDisableVertexAttribArray(shader.aPosition)
        GLES20.glDisableVertexAttribArray(shader.aNormal)
        GLES20.glDisableVertexAttribArray(shader.aTexCoord)
    }
}

class ColoredMesh(
    vertices: FloatArray, // x,y,z, nx,ny,nz, r,g,b,a (stride 10)
    private val vertexCount: Int,
    private val drawMode: Int = GLES20.GL_TRIANGLES
) {
    private val buffer: FloatBuffer = ByteBuffer.allocateDirect(vertices.size * 4)
        .order(ByteOrder.nativeOrder())
        .asFloatBuffer()
        .apply {
            put(vertices)
            position(0)
        }

    fun draw(shader: LitColorShader) {
        val stride = 10 * 4
        buffer.position(0)
        GLES20.glEnableVertexAttribArray(shader.aPosition)
        GLES20.glVertexAttribPointer(shader.aPosition, 3, GLES20.GL_FLOAT, false, stride, buffer)

        buffer.position(3)
        GLES20.glEnableVertexAttribArray(shader.aNormal)
        GLES20.glVertexAttribPointer(shader.aNormal, 3, GLES20.GL_FLOAT, false, stride, buffer)

        buffer.position(6)
        GLES20.glEnableVertexAttribArray(shader.aColor)
        GLES20.glVertexAttribPointer(shader.aColor, 4, GLES20.GL_FLOAT, false, stride, buffer)

        GLES20.glDrawArrays(drawMode, 0, vertexCount)

        GLES20.glDisableVertexAttribArray(shader.aPosition)
        GLES20.glDisableVertexAttribArray(shader.aNormal)
        GLES20.glDisableVertexAttribArray(shader.aColor)
    }
}

object MeshFactory3D {

    fun createDartboardFrontDisc(segments: Int = 72): TexturedMesh {
        val r = DartboardGeometry.SURROUND_RADIUS_M
        val data = FloatArray(segments * 3 * 8)
        var idx = 0
        for (i in 0 until segments) {
            val a0 = (2.0 * Math.PI * i) / segments
            val a1 = (2.0 * Math.PI * (i + 1)) / segments
            val x0 = (r * cos(a0)).toFloat()
            val y0 = (r * sin(a0)).toFloat()
            val x1 = (r * cos(a1)).toFloat()
            val y1 = (r * sin(a1)).toFloat()

            // Center
            data[idx++] = 0f; data[idx++] = 0f; data[idx++] = 0f
            data[idx++] = 0f; data[idx++] = 0f; data[idx++] = 1f
            data[idx++] = 0.5f; data[idx++] = 0.5f

            // V0
            data[idx++] = x0; data[idx++] = y0; data[idx++] = 0f
            data[idx++] = 0f; data[idx++] = 0f; data[idx++] = 1f
            data[idx++] = 0.5f + x0 / (2f * r); data[idx++] = 0.5f - y0 / (2f * r)

            // V1
            data[idx++] = x1; data[idx++] = y1; data[idx++] = 0f
            data[idx++] = 0f; data[idx++] = 0f; data[idx++] = 1f
            data[idx++] = 0.5f + x1 / (2f * r); data[idx++] = 0.5f - y1 / (2f * r)
        }
        return TexturedMesh(data, segments * 3)
    }

    fun createArenaBackdropQuad(width: Float = 1.6f, height: Float = 1.6f, z: Float = -0.048f): TexturedMesh {
        val hw = width * 0.5f
        val hh = height * 0.5f
        val v = floatArrayOf(
            -hw, -hh, z, 0f, 0f, 1f, 0f, 1f,
             hw, -hh, z, 0f, 0f, 1f, 1f, 1f,
             hw,  hh, z, 0f, 0f, 1f, 1f, 0f,
            -hw, -hh, z, 0f, 0f, 1f, 0f, 1f,
             hw,  hh, z, 0f, 0f, 1f, 1f, 0f,
            -hw,  hh, z, 0f, 0f, 1f, 0f, 0f
        )
        return TexturedMesh(v, 6)
    }

    fun createBoardRimCylinder(segments: Int = 72): ColoredMesh {
        val rInner = DartboardGeometry.SURROUND_RADIUS_M * 0.992f
        val rOuter = DartboardGeometry.SURROUND_RADIUS_M * 1.035f
        val depth = -0.045f
        val verts = mutableListOf<Float>()

        fun push(x: Float, y: Float, z: Float, nx: Float, ny: Float, nz: Float, r: Float, g: Float, b: Float) {
            verts.add(x); verts.add(y); verts.add(z)
            verts.add(nx); verts.add(ny); verts.add(nz)
            verts.add(r); verts.add(g); verts.add(b); verts.add(1f)
        }

        for (i in 0 until segments) {
            val a0 = (2.0 * Math.PI * i) / segments
            val a1 = (2.0 * Math.PI * (i + 1)) / segments
            val c0 = cos(a0).toFloat(); val s0 = sin(a0).toFloat()
            val c1 = cos(a1).toFloat(); val s1 = sin(a1).toFloat()

            // Beveled brass/obsidian rim front
            push(rInner * c0, rInner * s0, 0.002f, c0 * 0.4f, s0 * 0.4f, 0.9f, 0.25f, 0.21f, 0.16f)
            push(rOuter * c0, rOuter * s0, -0.006f, c0 * 0.6f, s0 * 0.6f, 0.8f, 0.16f, 0.14f, 0.12f)
            push(rOuter * c1, rOuter * s1, -0.006f, c1 * 0.6f, s1 * 0.6f, 0.8f, 0.16f, 0.14f, 0.12f)

            push(rInner * c0, rInner * s0, 0.002f, c0 * 0.4f, s0 * 0.4f, 0.9f, 0.25f, 0.21f, 0.16f)
            push(rOuter * c1, rOuter * s1, -0.006f, c1 * 0.6f, s1 * 0.6f, 0.8f, 0.16f, 0.14f, 0.12f)
            push(rInner * c1, rInner * s1, 0.002f, c1 * 0.4f, s1 * 0.4f, 0.9f, 0.25f, 0.21f, 0.16f)

            // Side depth barrel
            push(rOuter * c0, rOuter * s0, -0.006f, c0, s0, 0f, 0.11f, 0.09f, 0.08f)
            push(rOuter * c0, rOuter * s0, depth, c0, s0, 0f, 0.06f, 0.05f, 0.05f)
            push(rOuter * c1, rOuter * s1, depth, c1, s1, 0f, 0.06f, 0.05f, 0.05f)

            push(rOuter * c0, rOuter * s0, -0.006f, c0, s0, 0f, 0.11f, 0.09f, 0.08f)
            push(rOuter * c1, rOuter * s1, depth, c1, s1, 0f, 0.06f, 0.05f, 0.05f)
            push(rOuter * c1, rOuter * s1, -0.006f, c1, s1, 0f, 0.11f, 0.09f, 0.08f)
        }
        return ColoredMesh(verts.toFloatArray(), verts.size / 10)
    }

    /**
     * Full 3D Dart mesh oriented with needle tip at z = 0 (pointing -Z) and flight tail at z = +0.155m.
     */
    fun createDartMesh(
        barrelColor: Triple<Float, Float, Float>,
        flightColor: Triple<Float, Float, Float>
    ): ColoredMesh {
        val verts = mutableListOf<Float>()

        fun addTri(
            x0: Float, y0: Float, z0: Float, nx0: Float, ny0: Float, nz0: Float,
            x1: Float, y1: Float, z1: Float, nx1: Float, ny1: Float, nz1: Float,
            x2: Float, y2: Float, z2: Float, nx2: Float, ny2: Float, nz2: Float,
            r: Float, g: Float, b: Float
        ) {
            verts.add(x0); verts.add(y0); verts.add(z0); verts.add(nx0); verts.add(ny0); verts.add(nz0)
            verts.add(r); verts.add(g); verts.add(b); verts.add(1f)
            verts.add(x1); verts.add(y1); verts.add(z1); verts.add(nx1); verts.add(ny1); verts.add(nz1)
            verts.add(r); verts.add(g); verts.add(b); verts.add(1f)
            verts.add(x2); verts.add(y2); verts.add(z2); verts.add(nx2); verts.add(ny2); verts.add(nz2)
            verts.add(r); verts.add(g); verts.add(b); verts.add(1f)
        }

        fun addConeFrustum(
            zFront: Float, rFront: Float,
            zBack: Float, rBack: Float,
            rgb: Triple<Float, Float, Float>,
            segs: Int = 14
        ) {
            val (cr, cg, cb) = rgb
            for (i in 0 until segs) {
                val a0 = (2.0 * Math.PI * i) / segs
                val a1 = (2.0 * Math.PI * (i + 1)) / segs
                val c0 = cos(a0).toFloat(); val s0 = sin(a0).toFloat()
                val c1 = cos(a1).toFloat(); val s1 = sin(a1).toFloat()

                val p0x = rFront * c0; val p0y = rFront * s0
                val p1x = rBack * c0;  val p1y = rBack * s0
                val p2x = rBack * c1;  val p2y = rBack * s1
                val p3x = rFront * c1; val p3y = rFront * s1

                addTri(p0x, p0y, zFront, c0, s0, 0f, p1x, p1y, zBack, c0, s0, 0f, p2x, p2y, zBack, c1, s1, 0f, cr, cg, cb)
                addTri(p0x, p0y, zFront, c0, s0, 0f, p2x, p2y, zBack, c1, s1, 0f, p3x, p3y, zFront, c1, s1, 0f, cr, cg, cb)
            }
        }

        val chrome = Triple(0.84f, 0.87f, 0.92f)
        val darkGrip = Triple(0.14f, 0.15f, 0.18f)
        val shaftCol = Triple(0.20f, 0.22f, 0.26f)

        // Steel tip (-0.012 to +0.022)
        addConeFrustum(-0.012f, 0.0002f, 0.022f, 0.0014f, chrome)
        // Tapered nose (+0.022 to +0.034)
        addConeFrustum(0.022f, 0.0014f, 0.034f, 0.0040f, barrelColor)
        // Ribbed Tungsten barrel (+0.034 to +0.078)
        addConeFrustum(0.034f, 0.0040f, 0.044f, 0.0042f, barrelColor)
        addConeFrustum(0.044f, 0.0036f, 0.048f, 0.0036f, darkGrip)
        addConeFrustum(0.048f, 0.0042f, 0.056f, 0.0042f, barrelColor)
        addConeFrustum(0.056f, 0.0036f, 0.060f, 0.0036f, darkGrip)
        addConeFrustum(0.060f, 0.0041f, 0.072f, 0.0037f, barrelColor)
        addConeFrustum(0.072f, 0.0037f, 0.078f, 0.0026f, chrome)
        // Shaft (+0.078 to +0.122)
        addConeFrustum(0.078f, 0.0025f, 0.122f, 0.0022f, shaftCol)

        // 4-Fin 3D Flights (X-cross blades, +0.114 to +0.156)
        val (fr, fg, fb) = flightColor
        val (fr2, fg2, fb2) = Triple(
            (fr * 0.85f).coerceIn(0f, 1f),
            (fg * 0.85f).coerceIn(0f, 1f),
            (fb * 0.85f).coerceIn(0f, 1f)
        )
        val angles = floatArrayOf(45f, 135f, 225f, 315f)
        for ((idx, deg) in angles.withIndex()) {
            val rad = Math.toRadians(deg.toDouble())
            val dx = cos(rad).toFloat()
            val dy = sin(rad).toFloat()
            val nx = -dy
            val ny = dx
            val w = 0.021f
            val rCol = if (idx % 2 == 0) fr else fr2
            val gCol = if (idx % 2 == 0) fg else fg2
            val bCol = if (idx % 2 == 0) fb else fb2

            // Double-sided fin triangles for both lighting orientations
            fun finQuad(sign: Float) {
                val snx = nx * sign; val sny = ny * sign
                addTri(
                    0f, 0f, 0.114f, snx, sny, 0.1f,
                    dx * w, dy * w, 0.126f, snx, sny, 0.1f,
                    dx * w * 0.92f, dy * w * 0.92f, 0.152f, snx, sny, 0.1f,
                    rCol, gCol, bCol
                )
                addTri(
                    0f, 0f, 0.114f, snx, sny, 0.1f,
                    dx * w * 0.92f, dy * w * 0.92f, 0.152f, snx, sny, 0.1f,
                    0f, 0f, 0.156f, snx, sny, 0.1f,
                    rCol, gCol, bCol
                )
            }
            finQuad(1f)
            finQuad(-1f)
        }

        return ColoredMesh(verts.toFloatArray(), verts.size / 10)
    }
}
