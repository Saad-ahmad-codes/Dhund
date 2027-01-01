package com.saad.dhund

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.view.View
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

/** Barf draw karta hai. progress 0 = saaf screen, 1 = poori jami hui. */
class IceView(context: Context) : View(context) {
    var progress = 0f
        set(value) {
            field = value.coerceIn(0f, 1f)
            invalidate()
        }

    private val fog = Paint()
    private val crystal = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        strokeWidth = 3f
    }

    override fun onDraw(canvas: Canvas) {
        if (progress <= 0f || width == 0 || height == 0) return
        val w = width.toFloat()
        val h = height.toFloat()

        // Kinaron se andar aati hui dhund
        val clear = (1f - progress) * 0.85f
        fog.shader = RadialGradient(
            w / 2, h / 2, hypot(w / 2, h / 2),
            intArrayOf(
                Color.argb((progress * progress * 235).toInt(), 190, 225, 245),
                Color.argb((progress * progress * 235).toInt(), 190, 225, 245),
                Color.argb((progress * 250).toInt(), 225, 244, 255)
            ),
            floatArrayOf(0f, clear, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, h, fog)

        // Kinaron par barf ke crystals (same seed, taake hilein nahi)
        val random = Random(7)
        crystal.alpha = (progress * 180).toInt()
        repeat(90) { i ->
            val along = random.nextFloat()
            val (x, y) = when (i % 4) {
                0 -> along * w to 0f
                1 -> along * w to h
                2 -> 0f to along * h
                else -> w to along * h
            }
            val size = (40f + random.nextFloat() * 160f) * progress
            drawCrystal(canvas, x, y, size, random.nextFloat() * 6.28f)
        }
    }

    private fun drawCrystal(canvas: Canvas, x: Float, y: Float, size: Float, turn: Float) {
        for (arm in 0 until 6) {
            val angle = turn + arm * 1.047f
            val endX = x + cos(angle) * size
            val endY = y + sin(angle) * size
            canvas.drawLine(x, y, endX, endY, crystal)
            val midX = (x + endX) / 2
            val midY = (y + endY) / 2
            for (side in listOf(-0.7f, 0.7f)) {
                canvas.drawLine(
                    midX, midY,
                    midX + cos(angle + side) * size * 0.3f,
                    midY + sin(angle + side) * size * 0.3f,
                    crystal
                )
            }
        }
    }
}
