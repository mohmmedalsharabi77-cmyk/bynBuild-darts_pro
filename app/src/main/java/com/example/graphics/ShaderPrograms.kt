package com.example.graphics

import android.opengl.GLES20

object ShaderCompiler {
    fun compileProgram(vertexSource: String, fragmentSource: String): Int {
        val vs = compileShader(GLES20.GL_VERTEX_SHADER, vertexSource)
        val fs = compileShader(GLES20.GL_FRAGMENT_SHADER, fragmentSource)
        val program = GLES20.glCreateProgram()
        GLES20.glAttachShader(program, vs)
        GLES20.glAttachShader(program, fs)
        GLES20.glLinkProgram(program)
        GLES20.glDeleteShader(vs)
        GLES20.glDeleteShader(fs)
        return program
    }

    private fun compileShader(type: Int, src: String): Int {
        val shader = GLES20.glCreateShader(type)
        GLES20.glShaderSource(shader, src)
        GLES20.glCompileShader(shader)
        return shader
    }
}

class LitColorShader {
    private val vertexShader = """
        uniform mat4 uMVPMatrix;
        uniform mat4 uModelMatrix;
        attribute vec3 aPosition;
        attribute vec3 aNormal;
        attribute vec4 aColor;
        varying vec3 vWorldPos;
        varying vec3 vWorldNormal;
        varying vec4 vColor;
        void main() {
            vec4 wp = uModelMatrix * vec4(aPosition, 1.0);
            vWorldPos = wp.xyz;
            vWorldNormal = normalize(mat3(uModelMatrix) * aNormal);
            vColor = aColor;
            gl_Position = uMVPMatrix * vec4(aPosition, 1.0);
        }
    """.trimIndent()

    private val fragmentShader = """
        precision mediump float;
        uniform vec3 uLightPos;
        uniform vec3 uCameraPos;
        uniform float uShininess;
        uniform float uSpecularStrength;
        varying vec3 vWorldPos;
        varying vec3 vWorldNormal;
        varying vec4 vColor;
        void main() {
            vec3 n = normalize(vWorldNormal);
            vec3 l = normalize(uLightPos - vWorldPos);
            vec3 v = normalize(uCameraPos - vWorldPos);
            vec3 h = normalize(l + v);
            float diff = max(dot(n, l), 0.0);
            float fill = max(dot(n, normalize(vec3(-0.5, -0.2, 0.7))), 0.0) * 0.25;
            float spec = pow(max(dot(n, h), 0.0), uShininess) * uSpecularStrength;
            vec3 lit = vColor.rgb * (0.28 + diff * 0.78 + fill) + vec3(1.0, 0.96, 0.88) * spec;
            gl_FragColor = vec4(lit, vColor.a);
        }
    """.trimIndent()

    val program = ShaderCompiler.compileProgram(vertexShader, fragmentShader)
    val uMVPMatrix = GLES20.glGetUniformLocation(program, "uMVPMatrix")
    val uModelMatrix = GLES20.glGetUniformLocation(program, "uModelMatrix")
    val uLightPos = GLES20.glGetUniformLocation(program, "uLightPos")
    val uCameraPos = GLES20.glGetUniformLocation(program, "uCameraPos")
    val uShininess = GLES20.glGetUniformLocation(program, "uShininess")
    val uSpecularStrength = GLES20.glGetUniformLocation(program, "uSpecularStrength")
    val aPosition = GLES20.glGetAttribLocation(program, "aPosition")
    val aNormal = GLES20.glGetAttribLocation(program, "aNormal")
    val aColor = GLES20.glGetAttribLocation(program, "aColor")
}

class LitTexturedShader {
    private val vertexShader = """
        uniform mat4 uMVPMatrix;
        uniform mat4 uModelMatrix;
        attribute vec3 aPosition;
        attribute vec3 aNormal;
        attribute vec2 aTexCoord;
        varying vec3 vWorldPos;
        varying vec3 vWorldNormal;
        varying vec2 vTexCoord;
        void main() {
            vec4 wp = uModelMatrix * vec4(aPosition, 1.0);
            vWorldPos = wp.xyz;
            vWorldNormal = normalize(mat3(uModelMatrix) * aNormal);
            vTexCoord = aTexCoord;
            gl_Position = uMVPMatrix * vec4(aPosition, 1.0);
        }
    """.trimIndent()

    private val fragmentShader = """
        precision mediump float;
        uniform sampler2D uTexture;
        uniform vec3 uLightPos;
        uniform vec3 uCameraPos;
        uniform float uSpotlightStrength;
        varying vec3 vWorldPos;
        varying vec3 vWorldNormal;
        varying vec2 vTexCoord;
        void main() {
            vec4 tex = texture2D(uTexture, vTexCoord);
            vec3 n = normalize(vWorldNormal);
            vec3 l = normalize(uLightPos - vWorldPos);
            vec3 v = normalize(uCameraPos - vWorldPos);
            vec3 h = normalize(l + v);
            float diff = max(dot(n, l), 0.0);
            float radial = length(vWorldPos.xy);
            float spot = 1.0 - smoothstep(0.14, 0.48, radial) * uSpotlightStrength;
            float spec = pow(max(dot(n, h), 0.0), 24.0) * 0.10;
            vec3 lit = tex.rgb * (0.36 + diff * 0.72) * spot + vec3(1.0, 0.95, 0.85) * spec;
            gl_FragColor = vec4(lit, tex.a);
        }
    """.trimIndent()

    val program = ShaderCompiler.compileProgram(vertexShader, fragmentShader)
    val uMVPMatrix = GLES20.glGetUniformLocation(program, "uMVPMatrix")
    val uModelMatrix = GLES20.glGetUniformLocation(program, "uModelMatrix")
    val uTexture = GLES20.glGetUniformLocation(program, "uTexture")
    val uLightPos = GLES20.glGetUniformLocation(program, "uLightPos")
    val uCameraPos = GLES20.glGetUniformLocation(program, "uCameraPos")
    val uSpotlightStrength = GLES20.glGetUniformLocation(program, "uSpotlightStrength")
    val aPosition = GLES20.glGetAttribLocation(program, "aPosition")
    val aNormal = GLES20.glGetAttribLocation(program, "aNormal")
    val aTexCoord = GLES20.glGetAttribLocation(program, "aTexCoord")
}

class UnlitOverlayShader {
    private val vertexShader = """
        uniform mat4 uMVPMatrix;
        uniform float uPointSize;
        attribute vec3 aPosition;
        attribute vec4 aColor;
        varying vec4 vColor;
        void main() {
            vColor = aColor;
            gl_PointSize = uPointSize;
            gl_Position = uMVPMatrix * vec4(aPosition, 1.0);
        }
    """.trimIndent()

    private val fragmentShader = """
        precision mediump float;
        uniform float uIsPoint;
        varying vec4 vColor;
        void main() {
            if (uIsPoint > 0.5) {
                vec2 c = gl_PointCoord - vec2(0.5);
                float d = dot(c, c);
                if (d > 0.25) discard;
                float alpha = (1.0 - smoothstep(0.10, 0.25, d)) * vColor.a;
                gl_FragColor = vec4(vColor.rgb, alpha);
            } else {
                gl_FragColor = vColor;
            }
        }
    """.trimIndent()

    val program = ShaderCompiler.compileProgram(vertexShader, fragmentShader)
    val uMVPMatrix = GLES20.glGetUniformLocation(program, "uMVPMatrix")
    val uPointSize = GLES20.glGetUniformLocation(program, "uPointSize")
    val uIsPoint = GLES20.glGetUniformLocation(program, "uIsPoint")
    val aPosition = GLES20.glGetAttribLocation(program, "aPosition")
    val aColor = GLES20.glGetAttribLocation(program, "aColor")
}
