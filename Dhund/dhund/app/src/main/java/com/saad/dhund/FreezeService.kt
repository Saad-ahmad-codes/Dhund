package com.saad.dhund

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView

/** Har second check karta hai: kaunsi app khuli hai aur kitna time bacha hai. */
class FreezeService : AccessibilityService() {

    private enum class Screen { NONE, PICKER, WARNING, FROZEN }

    private val apps = setOf(
        "com.instagram.android",
        "com.google.android.youtube",
        "com.zhiliaoapp.musically",
        "com.ss.android.ugc.trill",
        "com.facebook.katana",
        "com.snapchat.android"
    )
    private val cooldownMillis = 15 * 60_000L
    private val warningMillis = 60_000L

    private val handler = Handler(Looper.getMainLooper())
    private var screen = Screen.NONE
    private var overlay: View? = null
    private var ice: IceView? = null
    private var inTargetApp = false

    private val windows by lazy { getSystemService(Context.WINDOW_SERVICE) as WindowManager }
    private val prefs by lazy { getSharedPreferences("dhund", Context.MODE_PRIVATE) }

    private val tick = object : Runnable {
        override fun run() {
            update()
            handler.postDelayed(this, 1000)
        }
    }

    override fun onServiceConnected() {
        handler.removeCallbacks(tick)
        handler.post(tick)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        update()
    }

    override fun onInterrupt() {}

    override fun onDestroy() {
        handler.removeCallbacks(tick)
        show(Screen.NONE)
        super.onDestroy()
    }

    private fun update() {
        // Sirf app ka package name padhte hain, screen ka content nahi
        val current = rootInActiveWindow?.packageName?.toString()
        // Apni overlay ko "doosri app" na samjhein
        if (current != null && current != packageName) inTargetApp = current in apps
        if (!inTargetApp) {
            show(Screen.NONE)
            return
        }

        val now = System.currentTimeMillis()
        val deadline = prefs.getLong("deadline", 0L)
        when {
            deadline == 0L || now >= deadline + cooldownMillis -> show(Screen.PICKER)
            now >= deadline -> {
                show(Screen.FROZEN)
                ice?.progress = 1f
            }
            deadline - now <= warningMillis -> {
                show(Screen.WARNING)
                ice?.progress = 0.7f * (1f - (deadline - now).toFloat() / warningMillis)
            }
            else -> show(Screen.NONE)
        }
    }

    private fun show(next: Screen) {
        if (next == screen) return
        overlay?.let { windows.removeView(it) }
        overlay = null
        ice = null
        screen = next
        val view = when (next) {
            Screen.NONE -> return
            Screen.PICKER -> picker()
            Screen.WARNING -> IceView(this).also { ice = it }
            Screen.FROZEN -> frozen()
        }
        var flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
        // Warning ke dauran scroll chalta rahe
        if (next == Screen.WARNING) flags = flags or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            flags,
            PixelFormat.TRANSLUCENT
        )
        windows.addView(view, params)
        overlay = view
    }

    private fun picker(): View {
        val column = column()
        column.addView(label("Kitni der scroll karna hai?"))
        for (minutes in listOf(5, 10, 15)) {
            column.addView(button("$minutes minute") {
                prefs.edit()
                    .putLong("deadline", System.currentTimeMillis() + minutes * 60_000L)
                    .apply()
                update()
            })
        }
        column.addView(button("Rehne do") { performGlobalAction(GLOBAL_ACTION_HOME) })
        column.setBackgroundColor(Color.argb(240, 20, 35, 55))
        return column
    }

    private fun frozen(): View {
        val view = IceView(this).also { ice = it }
        val column = column()
        column.addView(label("Time khatam. Screen jam gayi!\n15 minute baad khulegi.").apply {
            setTextColor(Color.rgb(10, 45, 80))
        })
        column.addView(button("Bahar jao") { performGlobalAction(GLOBAL_ACTION_HOME) })
        return FrameLayout(this).apply {
            isClickable = true // neeche wali app tak touch na jaye
            addView(view)
            addView(column)
        }
    }

    private fun column() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setGravity(Gravity.CENTER)
        isClickable = true
        setPadding(64, 64, 64, 64)
    }

    private fun label(value: String) = TextView(this).apply {
        text = value
        textSize = 22f
        gravity = Gravity.CENTER
        setTextColor(Color.WHITE)
        setPadding(0, 0, 0, 32)
    }

    private fun button(value: String, action: () -> Unit) = Button(this).apply {
        text = value
        setOnClickListener { action() }
    }
}
