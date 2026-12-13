package com.zorro.launcher

import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val bg = Color.rgb(8, 10, 12)
    private val panel = Color.rgb(22, 26, 29)
    private val ink = Color.rgb(244, 246, 247)
    private val muted = Color.rgb(145, 154, 160)
    private val accent = Color.rgb(190, 255, 80)
    private lateinit var root: LinearLayout
    private var mood = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showHome()
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    private fun text(value: String, size: Float, color: Int, bold: Boolean = false): TextView {
        return TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) typeface = Typeface.create("sans-serif", Typeface.BOLD)
            gravity = Gravity.CENTER_VERTICAL
        }
    }

    private fun card(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(18), dp(16), dp(18), dp(16))
        setBackgroundColor(panel)
        val p = LinearLayout.LayoutParams(-1, -2)
        p.setMargins(0, 0, 0, dp(12))
        layoutParams = p
    }

    private fun showHome() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(26), dp(22), dp(18))
            setBackgroundColor(bg)
        }
        val scroll = android.widget.ScrollView(this).apply { addView(root) }

        root.addView(text("Z O R R O", 13f, accent, true))
        root.addView(text("Your space. Your rules.", 27f, ink, true).apply {
            setPadding(0, dp(8), 0, dp(18))
        })

        val time = java.text.SimpleDateFormat("EEEE, d MMMM", java.util.Locale.getDefault())
            .format(java.util.Date())
        root.addView(text(time.uppercase(), 11f, muted, true))

        val hero = card()
        hero.addView(text("GOOD TO SEE YOU", 10f, muted, true))
        hero.addView(text("Make today yours.", 22f, ink, true).apply {
            setPadding(0, dp(8), 0, dp(4))
        })
        hero.addView(text("A calmer home for everything you do.", 13f, muted))
        root.addView(hero)

        val moodCard = card()
        moodCard.addView(text("MOOD LIGHT", 11f, muted, true))
        moodCard.addView(text(listOf("Focus mode", "Night mode", "Energy mode")[mood], 19f, ink, true))
        moodCard.addView(text("Tap to change your interface mood", 12f, muted).apply {
            setPadding(0, dp(4), 0, 0)
        })
        moodCard.setOnClickListener {
            mood = (mood + 1) % 3
            moodCard.getChildAt(1).let {
                (it as TextView).text = listOf("Focus mode", "Night mode", "Energy mode")[mood]
            }
            Toast.makeText(this, "Mood updated", Toast.LENGTH_SHORT).show()
        }
        root.addView(moodCard)

        val apps = card()
        apps.addView(text("YOUR APPS", 11f, muted, true))
        apps.addView(text("Open app drawer  →", 18f, ink, true).apply {
            setPadding(0, dp(8), 0, 0)
        })
        apps.setOnClickListener { showApps() }
        root.addView(apps)

        val footer = text("ZORRO  •  Minimal by design", 11f, muted)
        footer.gravity = Gravity.CENTER
        footer.setPadding(0, dp(14), 0, dp(8))
        root.addView(footer)
        setContentView(scroll)
    }

    private fun showApps() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(24), dp(20), dp(20))
            setBackgroundColor(bg)
        }
        val scroll = android.widget.ScrollView(this).apply { addView(root) }
        root.addView(text("APPLICATIONS", 12f, accent, true))
        root.addView(text("Your app library", 26f, ink, true).apply {
            setPadding(0, dp(8), 0, dp(16))
        })
        val back = text("←  Back to home", 14f, muted, true)
        back.setPadding(0, 0, 0, dp(18))
        back.setOnClickListener { showHome() }
        root.addView(back)

        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val pm = packageManager
        val resolved = if (android.os.Build.VERSION.SDK_INT >= 33) {
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(intent, 0)
        }
        resolved.sortedBy { it.loadLabel(pm).toString().lowercase() }.forEach { info ->
            val name = info.loadLabel(pm).toString()
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(14), dp(12), dp(14), dp(12))
                setBackgroundColor(panel)
            }
            val label = text("●   $name", 15f, ink, true)
            row.addView(label, LinearLayout.LayoutParams(0, -2, 1f))
            row.setOnClickListener {
                val launch = pm.getLaunchIntentForPackage(info.activityInfo.packageName)
                if (launch != null) startActivity(launch)
            }
            val lp = LinearLayout.LayoutParams(-1, -2)
            lp.setMargins(0, 0, 0, dp(7))
            root.addView(row, lp)
        }
    }

    override fun onBackPressed() {
        showHome()
    }
}
