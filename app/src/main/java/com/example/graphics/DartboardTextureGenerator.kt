package com.example.graphics

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.example.scoring.DartboardGeometry
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

object DartboardTextureGenerator {

    fun createDartboardBitmap(size: Int): Bitmap {
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val cx = size * 0.5f
        val cy = size * 0.5f
        val surroundR = size * 0.495f
        val scale = surroundR / DartboardGeometry.SURROUND_RADIUS_M

        val rInnerBull = DartboardGeometry.INNER_BULL_RADIUS_M * scale
        val rOuterBull = DartboardGeometry.OUTER_BULL_RADIUS_M * scale
        val rTripleInner = DartboardGeometry.TRIPLE_INNER_RADIUS_M * scale
        val rTripleOuter = DartboardGeometry.TRIPLE_OUTER_RADIUS_M * scale
        val rDoubleInner = DartboardGeometry.DOUBLE_INNER_RADIUS_M * scale
        val rDoubleOuter = DartboardGeometry.DOUBLE_OUTER_RADIUS_M * scale

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        // Outer surround cushion
        paint.shader = RadialGradient(
            cx, cy, surroundR,
            intArrayOf(Color.rgb(26, 29, 34), Color.rgb(15, 17, 21), Color.rgb(10, 12, 15)),
            floatArrayOf(0.75f, 0.92f, 1.0f),
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(cx, cy, surroundR, paint)
        paint.shader = null

        // Subtle outer surround bevel ring
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = size * 0.005f
        paint.color = Color.rgb(55, 60, 70)
        canvas.drawCircle(cx, cy, surroundR * 0.985f, paint)
        paint.style = Paint.Style.FILL

        val colorBlack = Color.rgb(18, 20, 23)
        val colorCream = Color.rgb(239, 227, 198)
        val colorRed = Color.rgb(206, 34, 43)
        val colorGreen = Color.rgb(22, 128, 62)

        val rectOuter = RectF(cx - rDoubleOuter, cy - rDoubleOuter, cx + rDoubleOuter, cy + rDoubleOuter)
        val rectDoubleInner = RectF(cx - rDoubleInner, cy - rDoubleInner, cx + rDoubleInner, cy + rDoubleInner)
        val rectTripleOuter = RectF(cx - rTripleOuter, cy - rTripleOuter, cx + rTripleOuter, cy + rTripleOuter)
        val rectTripleInner = RectF(cx - rTripleInner, cy - rTripleInner, cx + rTripleInner, cy + rTripleInner)

        // Draw 20 sectors (Canvas 0 deg is +X; our 20 is at -90 deg top)
        for (i in 0 until 20) {
            val isEven = i % 2 == 0
            val singleCol = if (isEven) colorBlack else colorCream
            val ringCol = if (isEven) colorRed else colorGreen
            val startDeg = -99f + i * 18f

            // Double ring
            paint.color = ringCol
            canvas.drawArc(rectOuter, startDeg, 18f, true, paint)

            // Outer single
            paint.color = singleCol
            canvas.drawArc(rectDoubleInner, startDeg, 18f, true, paint)

            // Triple ring
            paint.color = ringCol
            canvas.drawArc(rectTripleOuter, startDeg, 18f, true, paint)

            // Inner single
            paint.color = singleCol
            canvas.drawArc(rectTripleInner, startDeg, 18f, true, paint)
        }

        // Sisal bristle fine grain overlay inside playing area
        val grainPaint = Paint().apply {
            strokeWidth = 1f
            alpha = 18
        }
        val rng = Random(12345)
        val speckCount = (size * 4).coerceAtMost(7000)
        for (k in 0 until speckCount) {
            val ang = rng.nextDouble() * Math.PI * 2.0
            val rad = kotlin.math.sqrt(rng.nextDouble()) * rDoubleOuter
            val px = (cx + rad * cos(ang)).toFloat()
            val py = (cy + rad * sin(ang)).toFloat()
            grainPaint.color = if (k % 2 == 0) Color.WHITE else Color.BLACK
            canvas.drawPoint(px, py, grainPaint)
        }

        // Outer Bull (25) & Inner Bull (50)
        paint.color = colorGreen
        canvas.drawCircle(cx, cy, rOuterBull, paint)
        paint.color = colorRed
        canvas.drawCircle(cx, cy, rInnerBull, paint)

        // Metallic Spider Wires
        val wirePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = Color.rgb(208, 214, 224)
            strokeWidth = (size * 0.0024f).coerceAtLeast(1.2f)
        }
        for (i in 0 until 20) {
            val rad = Math.toRadians((-99.0 + i * 18.0))
            val x1 = (cx + rOuterBull * cos(rad)).toFloat()
            val y1 = (cy + rOuterBull * sin(rad)).toFloat()
            val x2 = (cx + rDoubleOuter * cos(rad)).toFloat()
            val y2 = (cy + rDoubleOuter * sin(rad)).toFloat()
            canvas.drawLine(x1, y1, x2, y2, wirePaint)
        }
        canvas.drawCircle(cx, cy, rInnerBull, wirePaint)
        canvas.drawCircle(cx, cy, rOuterBull, wirePaint)
        canvas.drawCircle(cx, cy, rTripleInner, wirePaint)
        canvas.drawCircle(cx, cy, rTripleOuter, wirePaint)
        canvas.drawCircle(cx, cy, rDoubleInner, wirePaint)
        canvas.drawCircle(cx, cy, rDoubleOuter, wirePaint)

        // Number Ring Wire
        val numberRingRadius = (rDoubleOuter + surroundR) * 0.50f
        wirePaint.strokeWidth = (size * 0.0022f).coerceAtLeast(1f)
        wirePaint.color = Color.rgb(145, 152, 165)
        canvas.drawCircle(cx, cy, numberRingRadius * 1.07f, wirePaint)

        // Crisp Sector Numbers
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(244, 246, 250)
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = size * 0.043f
            setShadowLayer(size * 0.004f, 0f, size * 0.002f, Color.BLACK)
        }
        val fm = textPaint.fontMetrics
        val textYOffset = -(fm.ascent + fm.descent) * 0.5f

        for (i in 0 until 20) {
            val sectorNum = DartboardGeometry.SECTORS[i]
            val angleRad = Math.toRadians(-90.0 + i * 18.0)
            val tx = (cx + numberRingRadius * cos(angleRad)).toFloat()
            val ty = (cy + numberRingRadius * sin(angleRad)).toFloat() + textYOffset
            canvas.drawText(sectorNum.toString(), tx, ty, textPaint)
        }

        return bitmap
    }

    fun createArenaBackdropBitmap(size: Int = 512): Bitmap {
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        // Rich dark mahogany / slate arena gradient
        paint.shader = LinearGradient(
            0f, 0f, 0f, size.toFloat(),
            intArrayOf(Color.rgb(14, 17, 25), Color.rgb(24, 18, 16), Color.rgb(10, 12, 17)),
            floatArrayOf(0f, 0.45f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, size.toFloat(), size.toFloat(), paint)
        paint.shader = null

        // Vertical wooden panel slats in background
        val slatPaint = Paint().apply {
            color = Color.argb(35, 0, 0, 0)
            strokeWidth = (size / 64f)
        }
        val step = size / 12f
        for (i in 1 until 12) {
            val x = i * step
            canvas.drawLine(x, 0f, x, size.toFloat(), slatPaint)
        }

        // Warm overhead spotlight bloom
        paint.shader = RadialGradient(
            size * 0.5f, size * 0.38f, size * 0.52f,
            intArrayOf(Color.argb(95, 255, 198, 120), Color.argb(35, 180, 95, 45), Color.TRANSPARENT),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, size.toFloat(), size.toFloat(), paint)
        return bitmap
    }

    fun createSoftShadowBitmap(size: Int = 128): Bitmap {
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.shader = RadialGradient(
            size * 0.5f, size * 0.5f, size * 0.48f,
            intArrayOf(Color.argb(170, 0, 0, 0), Color.argb(80, 0, 0, 0), Color.TRANSPARENT),
            floatArrayOf(0f, 0.5f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(size * 0.5f, size * 0.5f, size * 0.48f, paint)
        return bitmap
    }
}
