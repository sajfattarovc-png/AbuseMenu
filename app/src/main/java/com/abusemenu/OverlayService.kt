package com.abusemenu

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class OverlayService : Service() {
    private lateinit var windowManager: WindowManager
    private var panel: View? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        showPanel()
    }

    private fun showPanel() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 14, 18, 14)
            setBackgroundColor(Color.rgb(25, 25, 32))
        }
        val header = TextView(this).apply {
            text = "ABUSE MENU   [×]"
            setTextColor(Color.WHITE)
            textSize = 17f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(4, 4, 4, 10)
            setOnClickListener { stopSelf() }
        }
        root.addView(header)

        val subtitle = TextView(this).apply {
            text = "TRAINING / UI DEMO — не влияет на другие игры"
            setTextColor(Color.rgb(180, 180, 190))
            textSize = 10f
            setPadding(4, 0, 4, 12)
        }
        root.addView(subtitle)

        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        scroll.addView(content)

        fun section(name: String, options: List<String>) {
            content.addView(TextView(this).apply {
                text = name.uppercase()
                textSize = 12f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(Color.rgb(255, 85, 95))
                setPadding(4, 12, 4, 5)
            })
            options.forEach { option ->
                var enabled = false
                val item = TextView(this).apply {
                    text = "○  $option"
                    textSize = 14f
                    setTextColor(Color.WHITE)
                    setPadding(10, 10, 10, 10)
                    setBackgroundColor(Color.rgb(38, 38, 47))
                    setOnClickListener {
                        enabled = !enabled
                        text = (if (enabled) "●  " else "○  ") + option
                        setTextColor(if (enabled) Color.rgb(110, 230, 160) else Color.WHITE)
                    }
                }
                val spacer = View(this).apply {
                    setBackgroundColor(Color.rgb(55, 55, 65))
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, 1
                    )
                }
                content.addView(item)
                content.addView(spacer)
            }
        }

        section("Combat (demo)", listOf("Aimbot — target dummy", "No Recoil — camera preview"))
        section("Render (demo)", listOf("ESP — show practice targets", "Box ESP", "Name Tags"))
        section("Movement (demo)", listOf("Speed — movement sandbox", "BunnyHop — auto-jump demo"))
        section("Player", listOf("Show status panel", "Practice mode"))
        section("Misc", listOf("Enable demo notifications", "Compact menu"))

        root.addView(scroll, LinearLayout.LayoutParams(300, 520))

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 24
            y = 120
        }

        var downX = 0f
        var downY = 0f
        var startX = 0
        var startY = 0
        header.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    downX = event.rawX
                    downY = event.rawY
                    startX = params.x
                    startY = params.y
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    params.x = startX + (event.rawX - downX).toInt()
                    params.y = startY + (event.rawY - downY).toInt()
                    windowManager.updateViewLayout(root, params)
                    true
                }
                else -> false
            }
        }

        panel = root
        windowManager.addView(root, params)
    }

    override fun onDestroy() {
        panel?.let { windowManager.removeView(it) }
        panel = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
