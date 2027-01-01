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
import android.widget.SeekBar
import android.widget.TextView

class OverlayService : Service() {
    private lateinit var wm: WindowManager
    private var panel: View? = null
    private val bg = Color.rgb(17, 19, 27)
    private val card = Color.rgb(29, 33, 45)
    private val accent = Color.rgb(255, 75, 95)
    private val active = Color.rgb(93, 220, 160)
    private var compact = false

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        showPanel()
    }

    private fun showPanel() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(14, 12, 14, 12)
            setBackgroundColor(bg)
        }
        val header = TextView(this).apply {
            text = "  ABUSE  /  MENU                              ×"
            textSize = 17f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            setPadding(6, 8, 6, 12)
            setOnClickListener { stopSelf() }
        }
        root.addView(header)
        root.addView(TextView(this).apply {
            text = "ANDROID TRAINING PANEL  •  UI DEMO"
            textSize = 9f
            setTextColor(Color.LTGRAY)
            setPadding(8, 0, 8, 10)
        })

        val tabs = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val body = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val scroll = ScrollView(this).apply { addView(body) }

        fun label(parent: LinearLayout, value: String, size: Float = 12f, color: Int = Color.WHITE) {
            parent.addView(TextView(this).apply {
                text = value
                textSize = size
                setTextColor(color)
                setPadding(8, 9, 8, 5)
            })
        }

        fun toggle(parent: LinearLayout, name: String) {
            var on = false
            parent.addView(TextView(this).apply {
                text = "○    $name"
                textSize = 13f
                setTextColor(Color.WHITE)
                setPadding(12, 12, 10, 12)
                setBackgroundColor(card)
                setOnClickListener {
                    on = !on
                    text = (if (on) "●    " else "○    ") + name
                    setTextColor(if (on) active else Color.WHITE)
                }
            })
            parent.addView(View(this).apply {
                setBackgroundColor(bg)
                layoutParams = LinearLayout.LayoutParams(-1, 3)
            })
        }

        fun slider(parent: LinearLayout, name: String, max: Int, initial: Int) {
            label(parent, "$name: $initial")
            val title = parent.getChildAt(parent.childCount - 1) as TextView
            parent.addView(SeekBar(this).apply {
                this.max = max
                progress = initial
                setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                    override fun onProgressChanged(seekBar: SeekBar?, value: Int, fromUser: Boolean) {
                        title.text = "$name: $value"
                    }
                    override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                    override fun onStopTrackingTouch(seekBar: SeekBar?) {}
                })
            })
        }

        fun render(category: String) {
            body.removeAllViews()
            when (category) {
                "Combat" -> {
                    label(body, "COMBAT  /  TRAINING DUMMY", 11f, accent)
                    toggle(body, "Aimbot (dummy target preview)")
                    slider(body, "Aim FOV", 180, 90)
                    slider(body, "Aim Smooth", 100, 35)
                }
                "Visuals" -> {
                    label(body, "VISUALS  /  PRACTICE SCENE", 11f, accent)
                    listOf("ESP", "Box ESP", "Health ESP", "Name ESP", "Skeleton ESP", "Distance ESP").forEach { toggle(body, it) }
                }
                "Additional" -> {
                    label(body, "ADDITIONAL  /  SIMULATION ONLY", 11f, accent)
                    listOf("Triggerbot (dummy targets)", "Recoil Control (camera demo)", "No Spread (projectile preview)", "No Recoil (camera preview)").forEach { toggle(body, it) }
                }
                "Movement" -> {
                    label(body, "MOVEMENT  /  SANDBOX ONLY", 11f, accent)
                    listOf("Bunny Hop (auto-jump demo)", "Speed Hack (sandbox speed)", "No Clip (collision demo)").forEach { toggle(body, it) }
                }
                else -> {
                    label(body, "SETTINGS", 11f, accent)
                    toggle(body, "Compact menu")
                    toggle(body, "Show status labels")
                    toggle(body, "Dark red theme")
                    label(body, "Menu layout: draggable by the top bar", 12f, Color.LTGRAY)
                    label(body, "These controls change this panel only.", 11f, Color.LTGRAY)
                }
            }
        }

        val categories = listOf("Combat", "Visuals", "Additional", "Movement", "Settings")
        categories.forEach { category ->
            tabs.addView(TextView(this).apply {
                text = category
                textSize = 10f
                setTextColor(Color.WHITE)
                setPadding(7, 10, 7, 10)
                setBackgroundColor(card)
                setOnClickListener { render(category) }
            }, LinearLayout.LayoutParams(0, -2, 1f))
        }
        root.addView(tabs)
        root.addView(scroll, LinearLayout.LayoutParams(320, 420))
        render("Combat")

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 20
            y = 100
        }

        var downX = 0f
        var downY = 0f
        var startX = 0
        var startY = 0
        header.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    downX = event.rawX; downY = event.rawY
                    startX = params.x; startY = params.y
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    params.x = startX + (event.rawX - downX).toInt()
                    params.y = startY + (event.rawY - downY).toInt()
                    wm.updateViewLayout(root, params)
                    true
                }
                else -> false
            }
        }
        panel = root
        wm.addView(root, params)
    }

    override fun onDestroy() {
        panel?.let { wm.removeView(it) }
        panel = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
