package com.saad.dhund

import android.app.Activity
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView

/** Home screen: aaj ka time, end screen ka chunao aur Preview. */
class MainActivity : Activity() {
    companion object {
        var visible = false
    }

    private var preview: View? = null

    override fun onResume() {
        super.onResume()
        visible = true
        if (preview == null) draw()
    }

    override fun onPause() {
        visible = false
        super.onPause()
    }

    @Deprecated("Preview band karne ke liye")
    override fun onBackPressed() {
        if (preview != null) closePreview() else super.onBackPressed()
    }

    private fun serviceOn(): Boolean {
        val enabled = Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
        val mine = ComponentName(this, FreezeService::class.java)
        return enabled.orEmpty().split(':').any { ComponentName.unflattenFromString(it) == mine }
    }

    private fun draw() {
        val column = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(48), dp(24), dp(32))
        }
        fun add(view: View, top: Int, height: Int = WRAP_CONTENT) {
            column.addView(view, LinearLayout.LayoutParams(MATCH_PARENT, height).apply { topMargin = dp(top) })
        }
        fun openSettings() = startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))

        add(text("UnLoop", 30f, Config.TEXT, true), 0)

        if (serviceOn()) {
            add(text("\u25CF Service on", 14f, Config.ACCENT, true), 8)
        } else {
            add(button("Turn on service", Config.ACCENT, Config.BG) { openSettings() }, 16, dp(56))
            add(text("Open Accessibility settings and switch UnLoop on.", 13f, Config.MUTED), 8)
        }

        val isToday = prefs().getString("day", "") == today()
        val minutes = if (isToday) prefs().getLong("todayMillis", 0L) / 60_000 else 0
        val sessions = if (isToday) prefs().getInt("sessions", 0) else 0
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(24), dp(24), dp(24))
            background = rounded(Config.CARD, 20)
            addView(text("Scrolling today", 14f, Config.MUTED))
            addView(text("$minutes min", 52f, Config.TEXT, true))
            addView(text("$sessions sessions", 14f, Config.MUTED))
        }
        add(card, 24)

        add(text("When time is up", 16f, Config.TEXT, true), 28)
        val selected = prefs().getString("style", Config.FROST)
        for ((key, name) in listOf(
            Config.FROST to "Frost screen",
            Config.WATER to "Water splash",
            Config.QUOTE to "Philosopher quote"
        )) {
            val on = key == selected
            val choice = button(name, if (on) Config.ACCENT else 0, if (on) Config.BG else Config.TEXT, if (on) 0 else Config.LINE) {
                prefs().edit().putString("style", key).apply()
                draw()
            }
            choice.gravity = Gravity.CENTER_VERTICAL or Gravity.START
            choice.setPadding(dp(20), 0, dp(20), 0)
            add(choice, 12, dp(64))
        }
        add(button("Preview selected screen", 0, Config.ACCENT) { openPreview() }, 8, dp(48))
        add(text("Works with Instagram, YouTube, Facebook, TikTok, Snapchat and Lite versions.", 13f, Config.MUTED), 24)

        setContentView(ScrollView(this).apply {
            setBackgroundColor(Config.BG)
            fitsSystemWindows = true
            addView(column)
        })
    }

    private fun openPreview() {
        val style = prefs().getString("style", Config.FROST) ?: Config.FROST
        val unlockAt = System.currentTimeMillis() + Config.COOLDOWN_MINUTES * 60_000L
        val view = EndScreen.create(this, style, 0f, unlockAt) { closePreview() }
        preview = view
        addContentView(view, FrameLayout.LayoutParams(MATCH_PARENT, MATCH_PARENT))
    }

    private fun closePreview() {
        preview = null
        draw()
    }
}
