package com.example.jobportal

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.View

/**
 * Demonstrates: Drawing custom shapes on Canvas (Cycle-1)
 * Draws a briefcase icon using circles, rectangles and arcs.
 */
class CustomCanvasView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private val paintBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.FILL
    }
    private val paintStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#6200EE")
        style = Paint.Style.STROKE
        strokeWidth = 8f
    }
    private val paintFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#03DAC5")
        style = Paint.Style.FILL
    }
    private val paintText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#6200EE")
        textSize = 36f
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        val cx = w / 2f
        val cy = h / 2f

        // Outer circle background
        canvas.drawCircle(cx, cy, minOf(w, h) / 2f - 8f, paintBg)
        canvas.drawCircle(cx, cy, minOf(w, h) / 2f - 8f, paintStroke)

        // Briefcase body (rounded rect)
        val bLeft = cx - 50f
        val bTop = cy - 25f
        val bRight = cx + 50f
        val bBottom = cy + 45f
        canvas.drawRoundRect(bLeft, bTop, bRight, bBottom, 10f, 10f, paintFill)
        canvas.drawRoundRect(bLeft, bTop, bRight, bBottom, 10f, 10f, paintStroke)

        // Briefcase handle (arc path)
        val path = Path()
        path.moveTo(cx - 22f, bTop)
        path.cubicTo(cx - 22f, bTop - 28f, cx + 22f, bTop - 28f, cx + 22f, bTop)
        canvas.drawPath(path, paintStroke)

        // Briefcase centre latch
        canvas.drawRect(cx - 8f, cy + 2f, cx + 8f, cy + 16f, paintBg)
        canvas.drawRect(cx - 8f, cy + 2f, cx + 8f, cy + 16f, paintStroke)

        // "JP" text in centre
        canvas.drawText("JP", cx, cy - 35f, paintText)
    }
}
