package com.saad.dhund

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.graphics.PixelFormat
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.os.SystemClock
import android.view.Gravity
import android.view.View
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.widget.LinearLayout

/** Har second check karta hai: kaunsi app khuli hai aur kitna time bacha hai. */
class FreezeService : AccessibilityService() {

    private enum class Screen { NONE, PICKER, WARNING, END }

    private val handler = Handler(Looper.getMainLooper())
    private var screen = Screen.NONE
    private var overlay: View? = null
    private var ice: IceView? = null
    private var water: WaterView? = null
    private var inTargetApp = false
    private var lastTick = 0L

    private val windows by lazy { getSystemService(Context.WINDOW_SERVICE) as WindowManager }
    private val power by lazy { getSystemService(Context.POWER_SERVICE) as PowerManager }

    private val tick = object : Runnable {
        override fun run() {
            countTime()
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

    /** Aaj ka scrolling time: sirf jab app khuli ho, screen on ho aur session chal raha ho. */
    private fun countTime() {
        val now = SystemClock.elapsedRealtime()
        val passed = if (lastTick == 0L) 0L else (now - lastTick).coerceAtMost(2000L)
        lastTick = now
        val active = System.currentTimeMillis() < prefs().getLong("deadline", 0L)
        if (!inTargetApp || !active || !power.isInteractive) return
        resetIfNewDay()
        prefs().edit().putLong("todayMillis", prefs().getLong("todayMillis", 0L) + passed).apply()
    }

    private fun resetIfNewDay() {
        if (prefs().getString("day", "") != today()) {
            prefs().edit().putString("day", today()).putLong("todayMillis", 0L).putInt("sessions", 0).apply()
        }
    }

    private fun update() {
        // Sirf app ka package name padhte hain, screen ka content nahi
        val current = rootInActiveWindow?.packageName?.toString()
        // Apni overlay ko "doosri app" na samjhein, lekin UnLoop khud khula ho to hat jayein
        if (current != null && (current != packageName || MainActivity.visible)) {
            inTargetApp = current in Config.apps
        }
        if (!inTargetApp) {
            show(Screen.NONE)
            return
        }

        val now = System.currentTimeMillis()
        val deadline = prefs().getLong("deadline", 0L)
        val left = deadline - now
        val style = prefs().getString("style", Config.FROST)
        when {
            deadline == 0L || now >= deadline + Config.COOLDOWN_MINUTES * 60_000L -> show(Screen.PICKER)
            left <= 0 -> show(Screen.END)
            style == Config.FROST && left <= Config.FROST_WARNING -> {
                show(Screen.WARNING)
                ice?.progress = 0.7f * (1f - left.toFloat() / Config.FROST_WARNING)
            }
            style == Config.WATER && left <= Config.WATER_WARNING -> {
                show(Screen.WARNING)
                water?.level = 0.04f + 0.14f * (1f - left.toFloat() / Config.WATER_WARNING)
            }
            else -> show(Screen.NONE)
        }
    }

    private fun show(next: Screen) {
        if (next == screen) return
        val waterStart = water?.level ?: 0f
        overlay?.let { windows.removeView(it) }
        overlay = null
        ice = null
        water = null
        screen = next
        val style = prefs().getString("style", Config.FROST) ?: Config.FROST
        val view = when (next) {
            Screen.NONE -> return
            Screen.PICKER -> picker()
            Screen.WARNING ->
                if (style == Config.WATER) WaterView(this, false).also { water = it }
                else IceView(this).also { ice = it }
            Screen.END -> EndScreen.create(
                this, style, waterStart,
                prefs().getLong("deadline", 0L) + Config.COOLDOWN_MINUTES * 60_000L
            ) { performGlobalAction(GLOBAL_ACTION_HOME) }
        }
        var flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
            WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED
        // Warning ke dauran scroll chalta rahe
        if (next == Screen.WARNING) flags = flags or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
        val params = WindowManager.LayoutParams(
            MATCH_PARENT,
            MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            flags,
            PixelFormat.TRANSLUCENT
        )
        windows.addView(view, params)
        overlay = view
    }

    private fun picker(): View {
        val sheet = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(32), dp(24), dp(32))
            background = rounded(Config.CARD, 28)
        }
        fun add(view: View, height: Int, top: Int = 12) {
            sheet.addView(view, LinearLayout.LayoutParams(MATCH_PARENT, height).apply { topMargin = dp(top) })
        }
        sheet.addView(text("How long will you scroll?", 24f, Config.TEXT, true))
        sheet.addView(text("The screen locks when your time ends.", 14f, Config.MUTED))
        for (minutes in Config.times) {
            add(button("$minutes minutes", Config.BUTTON, Config.TEXT) {
                resetIfNewDay()
                prefs().edit()
                    .putLong("deadline", System.currentTimeMillis() + minutes * 60_000L)
                    .putInt("sessions", prefs().getInt("sessions", 0) + 1)
                    .apply()
                update()
            }, dp(64))
        }
        add(button("Not now", 0, Config.ACCENT) { performGlobalAction(GLOBAL_ACTION_HOME) }, dp(48))
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setGravity(Gravity.BOTTOM)
            isClickable = true
            setBackgroundColor(0xF205090E.toInt())
            addView(sheet)
        }
    }
}
