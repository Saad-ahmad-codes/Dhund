package com.saad.dhund

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.os.SystemClock
import android.view.View
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

/**
 * Paani draw karta hai. level 0 = khali, 1 = poori screen bhari.
 * scene = true ho to screen bharne ke baad samundar ka scene aata hai.
 */
class WaterView(context: Context, private val scene: Boolean) : View(context) {
    var level = 0f
        set(value) {
            field = value.coerceIn(0f, 1f)
            invalidate()
        }

    private var fillStart = 0L
    private var fillFrom = 0f
    // 0 = do fish ki baatein, 1 = shark, 2 = dolphin, 3 = orca
    private val creature = Random.nextInt(4)
    private val chat = listOf(
        "Look how busy he is \uD83D\uDE02" to "Yes, busy doing nothing \uD83E\uDD23",
        "Is he still scrolling?" to "His thumb needs a holiday.",
        "One more reel, he said." to "That was 40 reels ago."
    ).random()

    // Akele janwar ki apni line
    private val soloLine = when (creature) {
        1 -> listOf("Even I stop swimming to rest.", "Your feed has no bottom.", "I smell a doom scroll.")
        2 -> listOf("Come up for air, friend!", "Less scrolling, more splashing.", "You were gone a while!")
        else -> listOf("The real world misses you.", "Big day. Small screen?", "Surface. Breathe. Go.")
    }.random()

    private val born = SystemClock.uptimeMillis()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val path = Path()

    fun fill(millis: Long = 3000L) {
        fillFrom = level
        fillStart = SystemClock.uptimeMillis()
        duration = millis
        invalidate()
    }

    private var duration = 3000L

    override fun onDraw(canvas: Canvas) {
        val now = SystemClock.uptimeMillis()
        if (fillStart != 0L) {
            val t = min(1f, (now - fillStart) / duration.toFloat())
            level = fillFrom + (1f - fillFrom) * t
            if (t >= 1f) fillStart = 0L
        }
        if (level <= 0f || width == 0) return

        val w = width.toFloat()
        val h = height.toFloat()
        val u = w / 390f // design 390 wide hai
        val wave = 18f * u
        val time = (now - born).toFloat()
        val surface = h - level * (h + wave * 2) + wave

        path.reset()
        path.moveTo(0f, h)
        var x = 0f
        while (x <= w + 12f) {
            path.lineTo(x, surface + sin(x / (45f * u) + time / 300f) * wave)
            x += 12f
        }
        path.lineTo(w, h)
        path.close()
        paint.style = Paint.Style.FILL
        paint.color = if (scene) Color.rgb(11, 92, 138) else Color.argb(150, 11, 92, 138)
        canvas.drawPath(path, paint)

        if (scene && level >= 1f) drawScene(canvas, w, h, u, time)
        postInvalidateOnAnimation() // screen ke har frame par
    }

    private fun drawScene(canvas: Canvas, w: Float, h: Float, u: Float, time: Float) {
        drawBubbles(canvas, w, h, u, time)
        val bob = sin(time / 500f) * 8f * u
        if (creature == 0) {
            drawFish(canvas, 40f * u, h * 0.28f + bob, u, Color.rgb(255, 181, 71), false)
            drawSpeech(canvas, chat.first, 40f * u, h * 0.20f, u, false)
            drawFish(canvas, w - 40f * u, h * 0.52f - bob, u, Color.rgb(255, 143, 171), true)
            drawSpeech(canvas, chat.second, w - 40f * u, h * 0.45f, u, true)
        } else {
            // Akela janwar dheere dheere screen par tairta hai
            val span = w + 320f * u
            val x = (time * 0.07f * u + 300f * u) % span - 160f * u
            val y = h * 0.36f + bob
            drawBig(canvas, x, y, u)
            // Line janwar ke saath chalti hai, lekin screen ke andar rehti hai
            paint.textSize = 16f * u
            val bubble = paint.measureText(soloLine) + 28f * u
            val left = (x - bubble / 2).coerceIn(16f * u, maxOf(16f * u, w - bubble - 16f * u))
            drawSpeech(canvas, soloLine, left, y - 70f * u, u, false)
        }
    }

    private fun drawBubbles(canvas: Canvas, w: Float, h: Float, u: Float, time: Float) {
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2f * u
        paint.color = Color.rgb(191, 231, 249)
        val random = Random(3)
        repeat(14) {
            val x = random.nextFloat() * w
            val speed = 25f + random.nextFloat() * 45f
            val y = h - ((time / 1000f * speed * u + random.nextFloat() * h) % h)
            canvas.drawCircle(x, y, (4f + random.nextFloat() * 8f) * u, paint)
        }
        paint.style = Paint.Style.FILL
    }

    private fun shape(canvas: Canvas, color: Int, vararg points: Float) {
        path.reset()
        path.moveTo(points[0], points[1])
        var i = 2
        while (i < points.size) {
            path.quadTo(points[i], points[i + 1], points[i + 2], points[i + 3])
            i += 4
        }
        path.close()
        paint.color = color
        canvas.drawPath(path, paint)
    }

    private fun eye(canvas: Canvas, x: Float, y: Float) {
        paint.color = Color.WHITE
        canvas.drawCircle(x, y, 11f, paint)
        paint.color = Color.rgb(14, 22, 32)
        canvas.drawCircle(x + 3f, y, 6f, paint)
    }

    private fun drawFish(canvas: Canvas, x: Float, y: Float, u: Float, color: Int, flip: Boolean) {
        canvas.save()
        canvas.translate(x, y)
        canvas.scale(if (flip) -u else u, u)
        shape(canvas, color, 30f, 55f, 12f, 30f, 0f, 18f, 15f, 55f, 0f, 92f, 12f, 80f, 30f, 55f)
        shape(canvas, color, 65f, 20f, 95f, -12f, 125f, 18f, 95f, 30f, 65f, 20f)
        shape(canvas, color, 22f, 55f, 90f, -10f, 170f, 55f, 90f, 120f, 22f, 55f)
        eye(canvas, 133f, 43f)
        canvas.restore()
    }

    private fun drawBig(canvas: Canvas, x: Float, y: Float, u: Float) {
        val body = when (creature) {
            1 -> Color.rgb(143, 163, 178) // shark
            2 -> Color.rgb(127, 208, 242) // dolphin
            else -> Color.rgb(14, 22, 32) // orca
        }
        canvas.save()
        canvas.translate(x - 120f * u, y)
        canvas.scale(u, u)
        // poonch
        if (creature == 2) {
            shape(canvas, body, 30f, 60f, 10f, 40f, -5f, 30f, 15f, 60f, -5f, 90f, 10f, 80f, 30f, 60f)
        } else {
            shape(canvas, body, 35f, 60f, 15f, 30f, -10f, 5f, 8f, 60f, -5f, 105f, 20f, 85f, 35f, 60f)
        }
        // upar wala fin
        val tip = if (creature == 3) -50f else -15f
        shape(canvas, body, 100f, 30f, 120f, 0f, 125f, tip, 145f, 10f, 160f, 30f, 130f, 35f, 100f, 30f)
        shape(canvas, body, 20f, 60f, 110f, -5f, 220f, 40f, 250f, 58f, 230f, 66f, 120f, 125f, 20f, 60f)
        if (creature == 2) shape(canvas, body, 225f, 50f, 265f, 50f, 280f, 62f, 255f, 68f, 225f, 66f)
        // pet (belly)
        shape(canvas, Color.rgb(234, 244, 251), 80f, 78f, 150f, 80f, 238f, 64f, 150f, 112f, 80f, 78f)
        if (creature == 3) {
            paint.color = Color.WHITE
            canvas.drawOval(RectF(178f, 34f, 210f, 50f), paint)
        }
        if (creature == 1) {
            paint.color = Color.rgb(14, 22, 32)
            paint.strokeWidth = 3f
            for (i in 0..2) canvas.drawLine(160f + i * 10f, 45f, 155f + i * 10f, 70f, paint)
        }
        // bada fin neeche
        shape(canvas, body, 130f, 80f, 120f, 120f, 90f, 130f, 130f, 110f, 165f, 82f, 150f, 80f, 130f, 80f)
        eye(canvas, 212f, 53f)
        canvas.restore()
    }

    private fun drawSpeech(canvas: Canvas, value: String, x: Float, y: Float, u: Float, right: Boolean) {
        paint.textSize = 16f * u
        val width = paint.measureText(value) + 28f * u
        val left = if (right) x - width else x
        paint.color = Color.WHITE
        canvas.drawRoundRect(RectF(left, y - 28f * u, left + width, y + 14f * u), 18f * u, 18f * u, paint)
        paint.color = Color.rgb(11, 68, 104)
        canvas.drawText(value, left + 14f * u, y, paint)
    }
}
