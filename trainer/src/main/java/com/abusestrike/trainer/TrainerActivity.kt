package com.abusestrike.trainer

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.view.MotionEvent
import android.view.View
import kotlin.math.hypot

class TrainerActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        setContentView(TrainerView(this))
    }
}

private class TrainerView(context: Context) : View(context) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private var score = 0
    private var shots = 0
    private var menu = true
    private var aimAssist = true
    private var esp = true
    private var recoil = false
    private var targetX = 0.68f
    private var targetY = 0.48f
    private var lastMove = System.currentTimeMillis()
    private val purple = Color.rgb(133, 74, 220)

    override fun onDraw(c: Canvas) {
        super.onDraw(c)
        val w = width.toFloat()
        val h = height.toFloat()
        c.drawColor(Color.rgb(17, 13, 27))
        p.color = Color.rgb(35, 29, 49)
        c.drawRect(0f, h * .72f, w, h, p)
        p.color = Color.rgb(51, 42, 67)
        for (i in 0..7) c.drawLine(0f, h * (.72f + i * .04f), w, h * (.72f + i * .04f), p)
        val now = System.currentTimeMillis()
        if (now - lastMove > 950) {
            targetX = .18f + (Math.random().toFloat() * .64f)
            targetY = .20f + (Math.random().toFloat() * .42f)
            lastMove = now
        }
        val tx = targetX * w
        val ty = targetY * h
        p.color = Color.rgb(255, 91, 112)
        c.drawCircle(tx, ty, 25f, p)
        p.color = Color.WHITE
        c.drawCircle(tx, ty, 13f, p)
        p.color = Color.rgb(255, 91, 112)
        c.drawCircle(tx, ty, 5f, p)
        if (esp) {
            p.style = Paint.Style.STROKE
            p.strokeWidth = 3f
            p.color = Color.rgb(100, 235, 160)
            c.drawRect(tx - 34, ty - 42, tx + 34, ty + 44, p)
            p.style = Paint.Style.FILL
            p.textSize = 17f
            c.drawText("BOT  100 HP", tx - 42, ty - 52, p)
        }
        p.color = Color.WHITE
        p.textSize = 25f
        c.drawText("ABUSESTRIKE TRAINER", 28f, 42f, p)
        p.textSize = 20f
        c.drawText("SCORE  $score     SHOTS  $shots", 30f, 76f, p)
        val cx = w * .5f
        val cy = h * .5f
        p.color = Color.WHITE
        p.strokeWidth = 2f
        c.drawLine(cx - 16, cy, cx - 5, cy, p)
        c.drawLine(cx + 5, cy, cx + 16, cy, p)
        c.drawLine(cx, cy - 16, cx, cy - 5, p)
        c.drawLine(cx, cy + 5, cx, cy + 16, p)
        button(c, RectF(w - 150, 22f, w - 24, 70f), "MENU")
        button(c, RectF(w - 180, h - 88, w - 28, h - 24), "FIRE")
        if (menu) {
            p.color = Color.argb(238, 29, 21, 43)
            c.drawRoundRect(RectF(24f, 105f, 365f, h - 20f), 18f, 18f, p)
            p.color = purple
            c.drawRoundRect(RectF(24f, 105f, 365f, 155f), 18f, 18f, p)
            p.color = Color.WHITE
            p.textSize = 22f
            c.drawText("♛ AbuseMenu  |  v1.0", 42f, 138f, p)
            p.textSize = 18f
            val rows = listOf(
                "Aim Assist: " + if (aimAssist) "ON" else "OFF",
                "ESP: " + if (esp) "ON" else "OFF",
                "Recoil Practice: " + if (recoil) "ON" else "OFF",
                "Reset score",
                "Close menu"
            )
            rows.forEachIndexed { i, s ->
                p.color = if (i == 4) Color.rgb(190, 160, 240) else Color.WHITE
                c.drawText(s, 48f, 198f + i * 48f, p)
                p.color = Color.rgb(82, 68, 105)
                c.drawLine(42f, 211f + i * 48f, 345f, 211f + i * 48f, p)
            }
        }
        postInvalidateDelayed(40)
    }

    private fun button(c: Canvas, r: RectF, label: String) {
        p.color = purple
        c.drawRoundRect(r, 14f, 14f, p)
        p.color = Color.WHITE
        p.textSize = 20f
        c.drawText(label, r.left + 20f, r.centerY() + 7f, p)
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        if (e.action != MotionEvent.ACTION_DOWN) return true
        val x = e.x
        val y = e.y
        val w = width.toFloat()
        val h = height.toFloat()
        if (x > w - 170 && y < 90f) {
            menu = !menu
            invalidate()
            return true
        }
        if (menu && x in 24f..365f && y in 155f..430f) {
            when (((y - 160f) / 48f).toInt()) {
                0 -> aimAssist = !aimAssist
                1 -> esp = !esp
                2 -> recoil = !recoil
                3 -> { score = 0; shots = 0 }
                else -> menu = false
            }
            invalidate()
            return true
        }
        if (x > w - 200 && y > h - 105f) {
            shots++
            val dx = x - targetX * w
            val dy = y - targetY * h
            if (hypot(dx.toDouble(), dy.toDouble()) < 55.0) score++
            targetX = .15f + Math.random().toFloat() * .7f
            targetY = .18f + Math.random().toFloat() * .45f
            invalidate()
            return true
        }
        return true
    }
}
