package com.abusemenu

import android.app.Activity
import android.os.Bundle
import android.content.pm.ActivityInfo
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.view.MotionEvent
import android.view.View
import kotlin.math.*

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        window.statusBarColor = Color.rgb(16, 10, 25)
        window.navigationBarColor = Color.rgb(16, 10, 25)
        setContentView(TrainerView())
    }
}

private data class Target(var x: Float, var z: Float, var hp: Int = 100, var alive: Boolean = true)

private class TrainerView : View {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val targets = mutableListOf(
        Target(-3f, 12f), Target(2f, 16f), Target(5f, 23f),
        Target(-6f, 26f), Target(0f, 32f), Target(8f, 36f)
    )
    private var playerX = 0f
    private var yaw = 0f
    private var pitch = 0f
    private var firing = false
    private var menu = false
    private var selected = "Combat"
    private var lastShot = 0L
    private var score = 0
    private var recoil = 0f
    private var movePointer = -1
    private var lookPointer = -1
    private var moveX = 0f
    private var moveY = 0f
    private var lookX = 0f
    private var lookY = 0f
    private val enabled = mutableMapOf(
        "Aim Assist" to true, "ESP" to true, "Box ESP" to true,
        "Health ESP" to true, "Name ESP" to true, "Distance ESP" to true,
        "Recoil Control" to true, "No Spread" to true, "Rapid Fire" to false,
        "Auto Shoot" to false, "Bunny Hop" to true, "Speed Boost" to false,
        "No Clip" to false
    )
    private var aimFov = 90f
    private var aimSmooth = 5f
    private val tabs = listOf("Combat", "Visuals", "Player", "Movement", "Misc", "Settings")
    private val purple = Color.rgb(184, 130, 255)
    private val bg = Color.rgb(22, 15, 35)
    private val card = Color.rgb(43, 30, 63)
    private val white = Color.rgb(248, 243, 255)

    constructor(context: android.content.Context) : super(context) {
        isFocusable = true
    }

    private fun color(c: Int) { p.color = c; p.style = Paint.Style.FILL; p.strokeWidth = 2f }
    private fun text(c: Canvas, s: String, x: Float, y: Float, size: Float, col: Int = white) {
        color(col); p.textSize = size; c.drawText(s, x, y, p)
    }
    private fun box(c: Canvas, l: Float, t: Float, r: Float, b: Float, col: Int, radius: Float = 8f) {
        color(col); c.drawRoundRect(RectF(l,t,r,b), radius, radius, p)
    }

    override fun onDraw(c: Canvas) {
        super.onDraw(c)
        val w = width.toFloat(); val h = height.toFloat()
        color(Color.rgb(54, 64, 83)); c.drawRect(0f,0f,w,h*0.48f,p)
        color(Color.rgb(42, 44, 53)); c.drawRect(0f,h*0.48f,w,h,p)
        // Perspective floor grid
        color(Color.rgb(83, 75, 96)); p.strokeWidth = 1f
        for (i in 1..9) {
            val y = h*0.48f + (i*i/81f)*h*0.52f
            c.drawLine(0f,y,w,y,p)
        }
        for (i in -8..8) c.drawLine(w/2f,h*0.48f,w/2f+i*w*0.09f,h,p)

        val centerX = w/2f
        val centerY = h*0.48f + pitch
        // Render targets back to front
        val visible = targets.filter { it.alive }.sortedByDescending { it.z }
        for (target in visible) {
            var dx = target.x - playerX
            var angle = atan2(dx, target.z) - yaw
            while (angle > Math.PI) angle -= (2*Math.PI).toFloat()
            while (angle < -Math.PI) angle += (2*Math.PI).toFloat()
            if (abs(angle) > 1.1f) continue
            val distance = max(3f, target.z)
            val scale = h / distance * 0.62f
            val x = centerX + tan(angle) * w * 0.48f
            val bodyH = scale * 0.75f
            val bodyW = bodyH * 0.43f
            val y = centerY + h*0.08f - bodyH
            box(c,x-bodyW/2,y,x+bodyW/2,y+bodyH,Color.rgb(190,145,220),5f)
            color(Color.rgb(225,205,245)); c.drawCircle(x,y-bodyW*0.28f,bodyW*0.25f,p)
            if (enabled["ESP"] == true) {
                color(purple); p.style = Paint.Style.STROKE; p.strokeWidth = 2f
                if (enabled["Box ESP"] == true) c.drawRect(x-bodyW*0.72f,y-bodyW*0.55f,x+bodyW*0.72f,y+bodyH+4f,p)
                p.style = Paint.Style.FILL
                if (enabled["Health ESP"] == true) {
                    box(c,x-bodyW/2,y-9,x+bodyW/2,y-4,Color.DKGRAY,2f)
                    box(c,x-bodyW/2,y-9,x-bodyW/2+bodyW*target.hp/100f,y-4,Color.GREEN,2f)
                }
                if (enabled["Name ESP"] == true) text(c,"BOT",x-14,y-15,11f,purple)
                if (enabled["Distance ESP"] == true) text(c,"${distance.toInt()}m",x-12,y+bodyH+17,10f,white)
            }
        }
        // Crosshair and weapon
        val aimTarget = nearestTarget(w,h)
        var crossX = centerX
        var crossY = centerY
        if (enabled["Aim Assist"] == true && aimTarget != null) {
            val tx = aimTarget.first
            val ty = aimTarget.second
            val blend = (0.18f / max(1f, aimSmooth/5f)).coerceIn(0.03f,0.2f)
            crossX += (tx-centerX)*blend
            crossY += (ty-centerY)*blend
            if (enabled["Auto Shoot"] == true) fire()
        }
        color(Color.WHITE); p.strokeWidth = 2f
        c.drawLine(crossX-12,crossY,crossX-4,crossY,p); c.drawLine(crossX+4,crossY,crossX+12,crossY,p)
        c.drawLine(crossX,crossY-12,crossX,crossY-4,p); c.drawLine(crossX,crossY+4,crossX,crossY+12,p)
        box(c,w*0.43f,h*0.82f,w*0.57f,h*1.03f,Color.rgb(31,28,39),18f)
        text(c,"SCORE  $score",22f,34f,17f,white)
        text(c,"HP  100",22f,58f,13f,Color.rgb(120,235,165))
        text(c,"FPS TRAINING  •  v1.1",w-205f,30f,11f,purple)
        // Touch controls
        box(c,24f,h-118f,145f,h-20f,Color.argb(105,20,14,30),48f)
        color(Color.argb(170,190,165,220)); c.drawCircle(84f+moveX*28f,h-69f+moveY*24f,23f,p)
        box(c,w-150f,h-100f,w-28f,h-22f,Color.argb(180,92,42,130),18f)
        text(c,"FIRE",w-116f,h-55f,19f,white)
        box(c,w-270f,18f,w-165f,58f,card,12f)
        text(c,"MENU",w-244f,43f,14f,white)
        box(c,w-150f,18f,w-28f,58f,card,12f)
        text(c,"JUMP",w-120f,43f,14f,white)
        if (menu) drawMenu(c,w,h)
        postInvalidateDelayed(32)
    }

    private fun nearestTarget(w: Float, h: Float): Pair<Float,Float>? {
        var best: Pair<Float,Float>? = null
        var bestD = Float.MAX_VALUE
        for (t in targets) if (t.alive) {
            val angle = atan2(t.x-playerX,t.z)-yaw
            if (abs(angle) < Math.toRadians((aimFov/2).toDouble())) {
                val x = w/2f + tan(angle)*w*0.48f
                val y = h*0.48f - h*0.12f/max(1f,t.z/12f)
                val d = abs(x-w/2f)
                if (d < bestD) { bestD=d; best=Pair(x,y) }
            }
        }
        return best
    }

    private fun fire() {
        val now = System.currentTimeMillis()
        val interval = if (enabled["Rapid Fire"] == true) 110L else 380L
        if (now-lastShot < interval) return
        lastShot = now
        val w=width.toFloat(); val h=height.toFloat()
        val aim = nearestTarget(w,h)
        if (aim != null) {
            val target = targets.filter { it.alive }.minByOrNull { abs(atan2(it.x-playerX,it.z)-yaw) }
            if (target != null && abs(atan2(target.x-playerX,target.z)-yaw) < 0.13f) {
                target.hp -= 34
                if (target.hp <= 0) { target.alive=false; score += 100 }
            }
        }
        if (enabled["Recoil Control"] != true) pitch += 8f
    }

    private fun drawMenu(c: Canvas,w:Float,h:Float) {
        box(c,w*0.17f,h*0.09f,w*0.83f,h*0.91f,Color.argb(245,17,12,28),18f)
        text(c,"♛  AbuseMenu",w*0.20f,h*0.15f,23f,white)
        text(c,"FPS TRAINER  |  v1.1",w*0.20f,h*0.18f,11f,purple)
        var tabY=h*0.24f
        tabs.forEach { tab ->
            box(c,w*0.20f,tabY,w*0.34f,tabY+34f,if(selected==tab) Color.rgb(72,48,103) else card,7f)
            text(c,tab,w*0.22f,tabY+22f,13f,if(selected==tab) purple else white)
            tabY += 41f
        }
        val items = when(selected) {
            "Combat" -> listOf("Aim Assist","Aim FOV: ${aimFov.toInt()}","Aim Smooth: ${aimSmooth.toInt()}","Recoil Control","No Spread","Rapid Fire","Auto Shoot")
            "Visuals" -> listOf("ESP","Box ESP","Health ESP","Name ESP","Distance ESP")
            "Movement" -> listOf("Bunny Hop","Speed Boost","No Clip")
            "Player" -> listOf("Show HP","Show Score")
            "Misc" -> listOf("Target Respawn","Sound Feedback")
            else -> listOf("Purple Theme","Show FPS","Reset Settings")
        }
        text(c,selected.uppercase(),w*0.39f,h*0.25f,13f,purple)
        var y=h*0.31f
        items.forEach { item ->
            box(c,w*0.39f,y,w*0.79f,y+39f,card,7f)
            text(c,item,w*0.41f,y+25f,12f,white)
            if (!item.startsWith("Aim FOV") && !item.startsWith("Aim Smooth")) {
                val key=item.substringBefore(":")
                text(c,if(enabled[key]==true) "ON" else "OFF",w*0.74f,y+25f,11f,purple)
            }
            y+=46f
        }
        text(c,"Tap a row to toggle • Tap MENU to close",w*0.39f,h*0.85f,10f,Color.LTGRAY)
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        val w=width.toFloat(); val h=height.toFloat()
        when(e.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                val i=e.actionIndex; val x=e.getX(i); val y=e.getY(i); val id=e.getPointerId(i)
                if (menu) {
                    if (x>w*0.39f && y in h*0.31f..h*0.80f) {
                        val index=((y-h*0.31f)/46f).toInt()
                        val items=when(selected) {
                            "Combat" -> listOf("Aim Assist","Aim FOV","Aim Smooth","Recoil Control","No Spread","Rapid Fire","Auto Shoot")
                            "Visuals" -> listOf("ESP","Box ESP","Health ESP","Name ESP","Distance ESP")
                            "Movement" -> listOf("Bunny Hop","Speed Boost","No Clip")
                            "Player" -> listOf("Show HP","Show Score")
                            "Misc" -> listOf("Target Respawn","Sound Feedback")
                            else -> listOf("Purple Theme","Show FPS","Reset Settings")
                        }
                        if(index in items.indices) {
                            val key=items[index]
                            if(key=="Aim FOV") aimFov=if(aimFov>=170f) 30f else aimFov+30f
                            else if(key=="Aim Smooth") aimSmooth=if(aimSmooth>=10f) 1f else aimSmooth+1f
                            else enabled[key]=!(enabled[key]?:false)
                        }
                    } else if (x in w*0.20f..w*0.35f && y in h*0.24f..h*0.24f+tabs.size*41f) {
                        val idx=((y-h*0.24f)/41f).toInt()
                        if(idx in tabs.indices) selected=tabs[idx]
                    }
                    invalidate(); return true
                }
                if (x>w-280f && y<75f) { menu=true; invalidate(); return true }
                if (x>w-165f && y>h-115f) { firing=true; fire(); invalidate(); return true }
                if (x>w-165f && y<75f) { pitch=0f; invalidate(); return true }
                if (x<w*0.45f && y>h*0.55f) { movePointer=id; moveX=0f; moveY=0f }
                else { lookPointer=id; lookX=x; lookY=y }
            }
            MotionEvent.ACTION_MOVE -> {
                for(i in 0 until e.pointerCount) {
                    val id=e.getPointerId(i); val x=e.getX(i); val y=e.getY(i)
                    if(id==movePointer) {
                        moveX=((x-84f)/55f).coerceIn(-1f,1f)
                        moveY=((y-(h-69f))/48f).coerceIn(-1f,1f)
                        val speed=if(enabled["Speed Boost"]==true) 0.16f else 0.08f
                        playerX += moveX*speed
                        if(enabled["Bunny Hop"]==true && abs(moveY)>0.3f) pitch=sin(System.currentTimeMillis()/75.0).toFloat()*4f
                    }
                    if(id==lookPointer) {
                        yaw += (x-lookX)*0.004f
                        pitch=(pitch+(y-lookY)*0.04f).coerceIn(-30f,30f)
                        lookX=x; lookY=y
                    }
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP, MotionEvent.ACTION_CANCEL -> {
                val id=e.getPointerId(e.actionIndex)
                if(id==movePointer) { movePointer=-1; moveX=0f; moveY=0f }
                if(id==lookPointer) lookPointer=-1
                if(e.actionMasked==MotionEvent.ACTION_UP) firing=false
            }
        }
        invalidate()
        return true
    }
}
