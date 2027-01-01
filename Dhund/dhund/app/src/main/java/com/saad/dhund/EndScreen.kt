package com.saad.dhund

import android.content.Context
import android.view.Gravity
import android.view.View
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.FrameLayout
import android.widget.LinearLayout

/** Time khatam hone wali screen. Service aur Preview dono yahi use karte hain. */
object EndScreen {
    // Mashhoor khayalat ke mukhtasar alfaz; asal quotes nahi, is liye "Inspired by"
    private val quotes = listOf(
        "Stop talking about being good. Be good." to "Marcus Aurelius",
        "We waste much of the time we have." to "Seneca",
        "Some things are in your control. This one is." to "Epictetus",
        "An unexamined scroll is not worth scrolling." to "Socrates",
        "We become what we repeatedly do." to "Aristotle",
        "A long journey starts with one step." to "Lao Tzu",
        "Going slowly is fine. Just keep going." to "Confucius",
        "Quiet is hard. Sit with it anyway." to "Pascal",
        "With a strong why, you can manage any how." to "Nietzsche",
        "What you think about, you grow into." to "the Buddha"
    )

    fun create(context: Context, style: String, waterStart: Float, onHome: () -> Unit): View {
        val root = FrameLayout(context).apply { isClickable = true } // neeche wali app tak touch na jaye
        val column = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(context.dp(32), context.dp(48), context.dp(32), context.dp(48))
        }
        val locked = "Your feed is frozen for ${Config.COOLDOWN_MINUTES} minutes."

        fun add(view: View, top: Int = 16, width: Int = WRAP_CONTENT, height: Int = WRAP_CONTENT) {
            column.addView(view, LinearLayout.LayoutParams(width, height).apply { topMargin = context.dp(top) })
        }

        fun center(value: String, size: Float, color: Int, bold: Boolean = false) =
            context.text(value, size, color, bold).apply { gravity = Gravity.CENTER }

        when (style) {
            Config.WATER -> {
                val water = WaterView(context, true).apply { level = waterStart }
                water.fill()
                root.addView(water, MATCH_PARENT, MATCH_PARENT)
                column.setGravity(Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL)
                add(center("Time's up!", 32f, Config.WHITE, true))
                add(context.button("Go home", Config.WHITE, Config.NAVY, action = onHome), 16, MATCH_PARENT, context.dp(56))
                // Text paani bharne ke baad dikhe
                column.alpha = 0f
                column.animate().alpha(1f).setStartDelay(2500).setDuration(500).start()
            }
            Config.QUOTE -> {
                root.setBackgroundColor(Config.BG)
                val (quote, who) = quotes.random()
                add(context.text("Time's up. $locked", 14f, Config.MUTED))
                column.addView(View(context), LinearLayout.LayoutParams(1, 0, 1f))
                add(context.text(quote, 34f, Config.TEXT, true))
                add(context.text("Inspired by $who", 15f, Config.ACCENT), 24)
                column.addView(View(context), LinearLayout.LayoutParams(1, 0, 1f))
                add(context.button("Go home", Config.ACCENT, Config.BG, action = onHome), 16, MATCH_PARENT, context.dp(56))
            }
            else -> {
                root.addView(IceView(context).apply { progress = 1f }, MATCH_PARENT, MATCH_PARENT)
                column.setGravity(Gravity.CENTER)
                add(center("Time's up", 44f, Config.NAVY, true))
                add(center(locked, 17f, Config.NAVY))
                add(context.button("Go home", Config.NAVY, Config.WHITE, action = onHome), 40, context.dp(180), context.dp(56))
            }
        }
        root.addView(column, MATCH_PARENT, MATCH_PARENT)
        return root
    }
}
