package com.siuuunotifier.app

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.SystemClock
import android.view.View
import kotlin.math.abs
import kotlin.math.sin

class PixelRonaldoView(
    context: Context,
    private val kitKey: String = "portugal",
    private val showLabel: Boolean = true
) : View(context) {

    private data class KitColors(
        val shirt: Int,
        val shirtDark: Int,
        val accent: Int,
        val shorts: Int,
        val socks: Int,
        val boots: Int,
        val number: Int
    )

    private val kits = mapOf(
        "portugal" to KitColors(
            shirt = Color.parseColor("#DC2626"),
            shirtDark = Color.parseColor("#991B1B"),
            accent = Color.parseColor("#166534"),
            shorts = Color.parseColor("#15803D"),
            socks = Color.parseColor("#DC2626"),
            boots = Color.parseColor("#FACC15"),
            number = Color.parseColor("#FDE047")
        ),
        "madrid" to KitColors(
            shirt = Color.parseColor("#F8FAFC"),
            shirtDark = Color.parseColor("#CBD5E1"),
            accent = Color.parseColor("#EAB308"),
            shorts = Color.parseColor("#F1F5F9"),
            socks = Color.parseColor("#F8FAFC"),
            boots = Color.parseColor("#38BDF8"),
            number = Color.parseColor("#1E293B")
        ),
        "alnassr" to KitColors(
            shirt = Color.parseColor("#FACC15"),
            shirtDark = Color.parseColor("#CA8A04"),
            accent = Color.parseColor("#1D4ED8"),
            shorts = Color.parseColor("#1D4ED8"),
            socks = Color.parseColor("#FACC15"),
            boots = Color.parseColor("#EF4444"),
            number = Color.parseColor("#1E3A8A")
        )
    )

    private val paint = Paint().apply { isAntiAlias = false }
    private val textPaint = Paint().apply {
        isAntiAlias = true
        color = Color.parseColor("#FDE047")
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }

    private var startTime = SystemClock.uptimeMillis()
    private val durationMs = 2300L

    fun restart() {
        startTime = SystemClock.uptimeMillis()
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val elapsed = SystemClock.uptimeMillis() - startTime
        val t = (elapsed.toFloat() / durationMs).coerceIn(0f, 1f)

        val pose = when {
            t < 0.20f -> "run"
            t < 0.30f -> "crouch"
            t < 0.44f -> "jump"
            t < 0.58f -> "spin"
            else -> "siuuu"
        }

        val scale = (height / 44f).coerceAtLeast(2f)
        val jumpY = when (pose) {
            "run" -> -abs(sin(t * 26f)) * 2f * scale
            "crouch" -> 1.5f * scale
            "jump" -> -sin(((t - 0.30f) / 0.14f) * Math.PI.toFloat() * 0.5f) * 8f * scale
            "spin" -> -(1f - (t - 0.44f) / 0.14f) * 8f * scale
            else -> 0f
        }

        val ox = (width - 24f * scale) / 2f
        val oy = height - 35f * scale + jumpY
        drawSprite(canvas, ox, oy, scale, pose)

        if (showLabel && pose == "siuuu") {
            textPaint.textSize = (scale * 3.4f).coerceAtLeast(18f)
            canvas.drawText("SIUUUUU!", width / 2f, (oy - 2f * scale).coerceAtLeast(textPaint.textSize), textPaint)
        }

        if (elapsed < durationMs) {
            postInvalidateOnAnimation()
        }
    }

    private fun px(canvas: Canvas, ox: Float, oy: Float, s: Float, x: Float, y: Float, w: Float, h: Float, color: Int) {
        paint.color = color
        canvas.drawRect(ox + x * s, oy + y * s, ox + (x + w) * s, oy + (y + h) * s, paint)
    }

    private fun drawSprite(canvas: Canvas, ox: Float, oy: Float, s: Float, pose: String) {
        val k = kits[kitKey] ?: kits["portugal"]!!
        val outline = Color.parseColor("#0D101C")
        val skin = Color.parseColor("#F1BF96")
        val skinShade = Color.parseColor("#CF9166")
        val hair = Color.parseColor("#201815")

        val headY = if (pose == "crouch") 7f else 2f
        val shouting = pose == "siuuu" || pose == "jump"
        // Head
        px(canvas, ox, oy, s, 8f, headY - 1f, 8f, 9f, outline)
        px(canvas, ox, oy, s, 9f, headY - 1f, 6f, 3f, hair)
        if (pose == "spin") {
            px(canvas, ox, oy, s, 9f, headY + 1f, 6f, 4f, hair)
            px(canvas, ox, oy, s, 9f, headY + 5f, 6f, 2f, skinShade)
        } else {
            px(canvas, ox, oy, s, 9f, headY + 2f, 6f, 5f, skin)
            px(canvas, ox, oy, s, 10f, headY + 3f, 1f, 1f, Color.BLACK)
            px(canvas, ox, oy, s, 13f, headY + 3f, 1f, 1f, Color.BLACK)
            if (shouting) {
                px(canvas, ox, oy, s, 10.5f, headY + 5f, 3f, 2f, Color.parseColor("#581C1C"))
            }
        }

        // Torso
        val bodyY = if (pose == "crouch") 15f else 10.5f
        px(canvas, ox, oy, s, 5.5f, bodyY, 13f, 11f, outline)
        px(canvas, ox, oy, s, 6.5f, bodyY + 1f, 11f, 9f, k.shirt)
        px(canvas, ox, oy, s, 14.5f, bodyY + 1f, 3f, 9f, k.shirtDark)
        px(canvas, ox, oy, s, 6.5f, bodyY + 8.5f, 11f, 1.5f, k.accent)
        // #7
        px(canvas, ox, oy, s, 10.5f, bodyY + 3f, 3f, 1f, k.number)
        px(canvas, ox, oy, s, 12.5f, bodyY + 4f, 1f, 1.2f, k.number)
        px(canvas, ox, oy, s, 11.7f, bodyY + 5.2f, 1f, 1.5f, k.number)

        // Arms & Shorts & Legs by pose
        if (pose == "siuuu") {
            // Iconic wide arms slammed down & back
            px(canvas, ox, oy, s, 1f, 13f, 5f, 3f, k.shirt)
            px(canvas, ox, oy, s, 0.5f, 16f, 3f, 6.5f, skin)
            px(canvas, ox, oy, s, 18f, 13f, 5f, 3f, k.shirtDark)
            px(canvas, ox, oy, s, 20.5f, 16f, 3f, 6.5f, skinShade)
            // Shorts
            px(canvas, ox, oy, s, 6f, 20.5f, 12f, 5f, k.shorts)
            // Wide stance legs
            px(canvas, ox, oy, s, 3.5f, 25f, 4f, 4f, skin)
            px(canvas, ox, oy, s, 2.5f, 28.5f, 4f, 4.5f, k.socks)
            px(canvas, ox, oy, s, 1f, 32f, 5.5f, 2.5f, k.boots)
            px(canvas, ox, oy, s, 16.5f, 25f, 4f, 4f, skinShade)
            px(canvas, ox, oy, s, 17.5f, 28.5f, 4f, 4.5f, k.socks)
            px(canvas, ox, oy, s, 17.5f, 32f, 5.5f, 2.5f, k.boots)
        } else {
            px(canvas, ox, oy, s, 2.5f, bodyY, 3.5f, 5f, skin)
            px(canvas, ox, oy, s, 18f, bodyY, 3.5f, 5f, skinShade)
            px(canvas, ox, oy, s, 7f, bodyY + 10f, 10f, 5f, k.shorts)
            px(canvas, ox, oy, s, 7f, bodyY + 14.5f, 3.5f, 4f, skin)
            px(canvas, ox, oy, s, 7f, bodyY + 18f, 3.5f, 4f, k.socks)
            px(canvas, ox, oy, s, 6f, bodyY + 21.5f, 4.5f, 2.2f, k.boots)
            px(canvas, ox, oy, s, 13.5f, bodyY + 14.5f, 3.5f, 4f, skinShade)
            px(canvas, ox, oy, s, 13.5f, bodyY + 18f, 3.5f, 4f, k.socks)
            px(canvas, ox, oy, s, 13.5f, bodyY + 21.5f, 4.5f, 2.2f, k.boots)
        }
    }
}
