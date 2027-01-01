package com.abusemenu

import android.app.Service
import android.content.Intent
import android.content.res.ColorStateList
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
import java.util.Locale

/**
 * AbuseMenu v1.1 — standalone UI demo.
 * Controls are visual/simulation-only and do not interact with Standoff 2.
 */
class OverlayService : Service() {
    private lateinit var wm: WindowManager
    private var panel: View? = null

    private val background = Color.rgb(19, 13, 31)
    private val surface = Color.rgb(34, 24, 53)
    private val surfaceSelected = Color.rgb(61, 39, 91)
    private val purple = Color.rgb(177, 123, 255)
    private val purpleBright = Color.rgb(205, 173, 255)
    private val muted = Color.rgb(166, 151, 185)
    private val white = Color.rgb(245, 240, 252)

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        showPanel()
    }

    private fun showPanel() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 13, 16, 14)
            setBackgroundColor(background)
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val titleBlock = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        titleBlock.addView(TextView(this).apply {
            text = "♛  AbuseMenu"
            textSize = 21f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(white)
        })
        titleBlock.addView(TextView(this).apply {
            text = "Standoff 2  |  v1.1"
            textSize = 10f
            setTextColor(muted)
            setPadding(3, 1, 0, 0)
        })
        header.addView(titleBlock, LinearLayout.LayoutParams(0, -2, 1f))
        val close = TextView(this).apply {
            text = "×"
            textSize = 26f
            gravity = Gravity.CENTER
            setTextColor(white)
            setPadding(14, 0, 5, 3)
            setOnClickListener { stopSelf() }
        }
        header.addView(close, LinearLayout.LayoutParams(-2, -2))
        root.addView(header)
        root.addView(TextView(this).apply {
            text = "TRAINING UI DEMO  •  SIMULATION ONLY"
            textSize = 9f
            letterSpacing = 0.12f
            setTextColor(purple)
            setPadding(3, 5, 3, 13)
        })

        val main = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val navigation = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 0, 10, 0)
        }
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(10, 0, 0, 0)
        }

        fun label(parent: LinearLayout, value: String, size: Float = 12f, color: Int = white) {
            parent.addView(TextView(this).apply {
                text = value
                textSize = size
                setTextColor(color)
                setPadding(7, 9, 7, 5)
            })
        }

        fun divider(parent: LinearLayout) {
            parent.addView(View(this).apply {
                setBackgroundColor(Color.rgb(54, 40, 72))
                layoutParams = LinearLayout.LayoutParams(-1, 1)
            })
        }

        fun toggle(parent: LinearLayout, name: String, initiallyOn: Boolean) {
            var enabled = initiallyOn
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(10, 9, 10, 9)
                setBackgroundColor(surface)
            }
            row.addView(TextView(this).apply {
                text = name
                textSize = 11f
                setTextColor(white)
            }, LinearLayout.LayoutParams(0, -2, 1f))
            val state = TextView(this).apply {
                text = if (enabled) "ON" else "OFF"
                textSize = 9f
                typeface = Typeface.DEFAULT_BOLD
                gravity = Gravity.CENTER
                setTextColor(if (enabled) purpleBright else muted)
                setPadding(8, 4, 8, 4)
                setBackgroundColor(surfaceSelected)
            }
            row.addView(state)
            row.setOnClickListener {
                enabled = !enabled
                state.text = if (enabled) "ON" else "OFF"
                state.setTextColor(if (enabled) purpleBright else muted)
            }
            parent.addView(row)
            parent.addView(View(this).apply {
                setBackgroundColor(background)
                layoutParams = LinearLayout.LayoutParams(-1, 4)
            })
        }

        fun section(parent: LinearLayout, name: String) {
            label(parent, name.toUpperCase(Locale.ROOT), 10f, purple)
        }

        fun slider(parent: LinearLayout, name: String, max: Int, initial: Int, divisor: Float = 1f) {
            val value = TextView(this).apply {
                text = "$name   " + String.format(Locale.US, "%.1f", initial / divisor)
                textSize = 11f
                setTextColor(white)
                setPadding(7, 8, 7, 0)
            }
            parent.addView(value)
            parent.addView(SeekBar(this).apply {
                this.max = max
                progress = initial
                progressTintList = ColorStateList.valueOf(purple)
                thumbTintList = ColorStateList.valueOf(purpleBright)
                setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                    override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                        value.text = "$name   " + String.format(Locale.US, "%.1f", progress / divisor)
                    }
                    override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                    override fun onStopTrackingTouch(seekBar: SeekBar?) {}
                })
            })
        }

        fun infoRow(parent: LinearLayout, key: String, value: String) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(8, 10, 8, 10)
                setBackgroundColor(surface)
            }
            row.addView(TextView(this).apply {
                text = key
                textSize = 11f
                setTextColor(white)
            }, LinearLayout.LayoutParams(0, -2, 1f))
            row.addView(TextView(this).apply {
                text = value
                textSize = 11f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(purpleBright)
            })
            parent.addView(row)
        }

        fun render(category: String) {
            content.removeAllViews()
            when (category) {
                "Combat" -> {
                    val columns = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
                    val left = LinearLayout(this).apply {
                        orientation = LinearLayout.VERTICAL
                        setPadding(0, 0, 7, 0)
                    }
                    val right = LinearLayout(this).apply {
                        orientation = LinearLayout.VERTICAL
                        setPadding(7, 0, 0, 0)
                    }
                    section(left, "Combat")
                    toggle(left, "Aimbot", true)
                    slider(left, "Aim FOV", 180, 90)
                    slider(left, "Aim Smooth", 100, 50, 10f)
                    infoRow(left, "Aim Key", "RMB")
                    section(left, "ESP")
                    listOf("ESP", "Box ESP", "Health ESP", "Name ESP", "Weapon ESP", "Skeleton ESP", "Distance ESP")
                        .forEach { toggle(left, it, true) }

                    section(right, "Additional")
                    toggle(right, "Triggerbot", false)
                    toggle(right, "Recoil Control", true)
                    toggle(right, "No Spread", true)
                    toggle(right, "No Recoil", true)
                    toggle(right, "Rapid Fire", false)
                    toggle(right, "Auto Shoot", false)
                    section(right, "Other")
                    toggle(right, "Bunny Hop", true)
                    toggle(right, "Speed Hack", false)
                    toggle(right, "No Clip", false)

                    columns.addView(left, LinearLayout.LayoutParams(0, -2, 1f))
                    columns.addView(right, LinearLayout.LayoutParams(0, -2, 1f))
                    content.addView(columns)
                }
                "Visuals" -> {
                    section(content, "Visual options")
                    listOf("ESP overlay preview", "Box ESP preview", "Health bar preview", "Name labels", "Weapon labels", "Skeleton overlay", "Distance labels")
                        .forEach { toggle(content, it, true) }
                }
                "Player" -> {
                    section(content, "Player — sandbox demo")
                    toggle(content, "Third-person preview", false)
                    toggle(content, "Show player status", true)
                    toggle(content, "Movement indicator", true)
                    infoRow(content, "Aim Key", "RMB")
                }
                "Movement" -> {
                    section(content, "Movement — visual simulation")
                    toggle(content, "Bunny Hop", true)
                    toggle(content, "Speed Hack", false)
                    toggle(content, "No Clip", false)
                    slider(content, "Demo speed", 20, 10, 2f)
                }
                "Misc" -> {
                    section(content, "Miscellaneous")
                    toggle(content, "Show notifications", true)
                    toggle(content, "Sound feedback", false)
                    toggle(content, "Remember panel position", true)
                }
                else -> {
                    section(content, "Settings")
                    toggle(content, "Show status labels", true)
                    toggle(content, "Purple theme", true)
                    toggle(content, "Compact spacing", false)
                    label(content, "Right Shift: menu hotkey is not configured in this demo.", 10f, muted)
                    label(content, "This panel is a standalone UI mockup and does not modify another game.", 10f, muted)
                }
            }
        }

        val selectedTab = mutableListOf<TextView>()
        val categories = listOf("Combat", "Visuals", "Player", "Movement", "Misc", "Settings")
        categories.forEach { category ->
            val tab = TextView(this).apply {
                text = category
                textSize = 11f
                setTextColor(if (category == "Combat") purpleBright else muted)
                setPadding(10, 12, 8, 12)
                setBackgroundColor(if (category == "Combat") surfaceSelected else surface)
                setOnClickListener {
                    selectedTab.forEach {
                        it.setTextColor(muted)
                        it.setBackgroundColor(surface)
                    }
                    selectedTab.clear()
                    setTextColor(purpleBright)
                    setBackgroundColor(surfaceSelected)
                    selectedTab.add(this)
                    render(category)
                }
            }
            navigation.addView(tab, LinearLayout.LayoutParams(-1, -2).apply {
                bottomMargin = 5
            })
            if (category == "Combat") selectedTab.add(tab)
        }

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            addView(content)
        }
        main.addView(navigation, LinearLayout.LayoutParams(112, -1))
        main.addView(scroll, LinearLayout.LayoutParams(0, 430, 1f))
        root.addView(main)
        render("Combat")

        val params = WindowManager.LayoutParams(
            690,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.CENTER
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
        panel?.let {
            if (it.isAttachedToWindow) wm.removeView(it)
        }
        panel = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
