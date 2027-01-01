package com.saad.dhund

import android.content.Context
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.Button
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Settings, colors aur chhote UI helpers, sab ek jagah. */
object Config {
    val apps = setOf(
        "com.instagram.android",
        "com.instagram.lite",
        "com.google.android.youtube",
        "com.facebook.katana",
        "com.facebook.lite",
        "com.zhiliaoapp.musically",
        "com.zhiliaoapp.musically.go",
        "com.ss.android.ugc.trill",
        "com.snapchat.android"
    )
    val times = listOf(5, 15, 30)
    const val COOLDOWN_MINUTES = 15
    const val FROST_WARNING = 60_000L
    const val WATER_WARNING = 30_000L

    const val FROST = "frost"
    const val WATER = "water"
    const val QUOTE = "quote"

    const val BG = 0xFF0E1620.toInt()
    const val CARD = 0xFF172432.toInt()
    const val BUTTON = 0xFF223547.toInt()
    const val LINE = 0xFF2C4A60.toInt()
    const val TEXT = 0xFFEAF4FB.toInt()
    const val MUTED = 0xFFA5BACB.toInt()
    const val ACCENT = 0xFF9ED8F5.toInt()
    const val WHITE = 0xFFFFFFFF.toInt()
    const val NAVY = 0xFF0A2D50.toInt()
}

fun Context.prefs() = getSharedPreferences("unloop", Context.MODE_PRIVATE)

fun today(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

fun Context.dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

fun Context.rounded(fill: Int, radius: Int, stroke: Int = 0) = GradientDrawable().apply {
    setColor(fill)
    setCornerRadius(dp(radius).toFloat())
    if (stroke != 0) setStroke(dp(1), stroke)
}

fun Context.text(value: String, size: Float, color: Int, bold: Boolean = false) = TextView(this).apply {
    text = value
    textSize = size
    setTextColor(color)
    if (bold) typeface = Typeface.DEFAULT_BOLD
}

fun Context.button(value: String, fill: Int, color: Int, stroke: Int = 0, action: () -> Unit) =
    Button(this).apply {
        text = value
        textSize = 16f
        setAllCaps(false)
        typeface = Typeface.DEFAULT_BOLD
        setTextColor(color)
        gravity = Gravity.CENTER
        background = rounded(fill, 16, stroke)
        stateListAnimator = null
        setOnClickListener { action() }
    }
