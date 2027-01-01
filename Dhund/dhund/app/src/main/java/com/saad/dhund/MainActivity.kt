package com.saad.dhund

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

/** App ki pehli screen: sirf permission on karne ka raasta. */
class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val info = TextView(this).apply {
            text = "Dhund\n\nNeeche button dabayein aur Dhund ki Accessibility service ON karein. " +
                "Phir Instagram ya YouTube kholein."
            textSize = 18f
            gravity = Gravity.CENTER
        }
        val button = Button(this).apply {
            text = "Accessibility settings kholein"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        }
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setGravity(Gravity.CENTER)
            setPadding(48, 48, 48, 48)
            addView(info)
            addView(button)
        })
    }
}
