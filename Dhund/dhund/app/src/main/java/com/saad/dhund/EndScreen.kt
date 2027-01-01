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
        "What you think about, you grow into." to "the Buddha",
        "You suffer more in imagination than in fact." to "Seneca",
        "Begin at once. Each day is a life." to "Seneca",
        "First decide who you want to be. Then act." to "Epictetus",
        "No one is free who cannot rule themselves." to "Epictetus",
        "You have power over your mind, not outside events." to "Marcus Aurelius",
        "Your thoughts colour your whole life." to "Marcus Aurelius",
        "Know yourself." to "Socrates",
        "Beware the emptiness of a busy life." to "Socrates",
        "The first victory is over yourself." to "Plato",
        "Well begun is half done." to "Aristotle",
        "Mastering yourself is true strength." to "Lao Tzu",
        "Nature does not hurry, yet all gets done." to "Lao Tzu",
        "Real knowledge is knowing what you don't know." to "Confucius",
        "Learning without thinking is wasted effort." to "Confucius",
        "Become who you are." to "Nietzsche",
        "Life is understood backwards, but lived forwards." to "Kierkegaard",
        "Dare to use your own mind." to "Kant",
        "The price of a thing is the life you trade for it." to "Thoreau",
        "Being busy is not enough. Busy with what?" to "Thoreau",
        "Your experience is what you choose to attend to." to "William James"
    )

    /** Har quote ek dafa aata hai, phir list dobara shuffle hoti hai. */
    private fun nextQuote(context: Context): Pair<String, String> {
        val prefs = context.prefs()
        var queue = prefs.getString("quoteQueue", "").orEmpty().split(',')
            .mapNotNull { it.toIntOrNull() }.filter { it in quotes.indices }
        if (queue.isEmpty()) queue = quotes.indices.shuffled()
        prefs.edit().putString("quoteQueue", queue.drop(1).joinToString(",")).apply()
        return quotes[queue.first()]
    }

    fun create(context: Context, style: String, waterStart: Float, unlockAt: Long, onHome: () -> Unit): View {
        val root = FrameLayout(context).apply { isClickable = true } // neeche wali app tak touch na jaye
        val column = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(context.dp(32), context.dp(48), context.dp(32), context.dp(48))
        }

        fun add(view: View, top: Int = 16, width: Int = WRAP_CONTENT, height: Int = WRAP_CONTENT) {
            column.addView(view, LinearLayout.LayoutParams(width, height).apply { topMargin = context.dp(top) })
        }

        fun center(value: String, size: Float, color: Int, bold: Boolean = false) =
            context.text(value, size, color, bold).apply { gravity = Gravity.CENTER }

        // Teeno screens par yahi line: kitni der baad khulegi (khud update hoti hai)
        fun countdown(size: Float, color: Int) = context.text("", size, color, true).apply {
            gravity = Gravity.CENTER
            val refresh = object : Runnable {
                override fun run() {
                    val left = (unlockAt - System.currentTimeMillis()).coerceAtLeast(0L)
                    val minutes = (left + 59_999L) / 60_000L
                    text = "Opens again in $minutes min"
                    postDelayed(this, 1000)
                }
            }
            addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
                override fun onViewAttachedToWindow(v: View) { refresh.run() }
                override fun onViewDetachedFromWindow(v: View) { removeCallbacks(refresh) }
            })
        }

        when (style) {
            Config.WATER -> {
                val water = WaterView(context, true).apply { level = waterStart }
                water.fill()
                root.addView(water, MATCH_PARENT, MATCH_PARENT)
                column.setGravity(Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL)
                add(center("Time's up!", 32f, Config.WHITE, true))
                add(countdown(18f, Config.WHITE), 8, MATCH_PARENT)
                add(context.button("Go home", Config.WHITE, Config.NAVY, action = onHome), 16, MATCH_PARENT, context.dp(56))
                // Text paani bharne ke baad dikhe
                column.alpha = 0f
                column.animate().alpha(1f).setStartDelay(2500).setDuration(500).start()
            }
            Config.QUOTE -> {
                root.setBackgroundColor(Config.BG)
                val (quote, who) = nextQuote(context)
                add(context.text("Time's up", 22f, Config.TEXT, true))
                column.addView(View(context), LinearLayout.LayoutParams(1, 0, 1f))
                add(context.text(quote, 34f, Config.TEXT, true))
                add(context.text("Inspired by $who", 15f, Config.ACCENT), 24)
                column.addView(View(context), LinearLayout.LayoutParams(1, 0, 1f))
                add(countdown(18f, Config.ACCENT), 16, MATCH_PARENT)
                add(context.button("Go home", Config.ACCENT, Config.BG, action = onHome), 16, MATCH_PARENT, context.dp(56))
            }
            else -> {
                root.addView(IceView(context).apply { progress = 1f }, MATCH_PARENT, MATCH_PARENT)
                column.setGravity(Gravity.CENTER)
                add(center("Time's up", 44f, Config.NAVY, true))
                add(countdown(18f, Config.NAVY), 16, MATCH_PARENT)
                add(context.button("Go home", Config.NAVY, Config.WHITE, action = onHome), 40, context.dp(180), context.dp(56))
            }
        }
        root.addView(column, MATCH_PARENT, MATCH_PARENT)
        return root
    }
}
