package com.sensitivitychanger.app

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.MotionEvent
import android.view.View
import kotlin.math.roundToInt

class SensitivityPreviewView(
    context: Context,
    private val sensitivityScale: () -> Float
) : View(context) {
    private val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF10131B.toInt() }
    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF303544.toInt()
        strokeWidth = dp(1)
    }
    private val horizonPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFB9A2FF.toInt()
        strokeWidth = dp(2)
    }
    private val reticlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        strokeWidth = dp(2)
        style = Paint.Style.STROKE
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFE3E5EC.toInt()
        textSize = dp(12)
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    private var dragX = 0f
    private var dragY = 0f
    private var previousX = 0f
    private var previousY = 0f

    init {
        background = GradientDrawable().apply {
            setColor(0xFF10131B.toInt())
            cornerRadius = dp(14)
        }
        setLayerType(LAYER_TYPE_SOFTWARE, null)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val width = width.toFloat()
        val height = height.toFloat()
        val centerX = width / 2
        val centerY = height / 2
        canvas.drawRoundRect(0f, 0f, width, height, dp(14), dp(14), backgroundPaint)

        canvas.save()
        canvas.clipRect(0f, 0f, width, height)
        val spacing = dp(36)
        val offsetX = dragX % spacing
        val offsetY = dragY % spacing
        var x = offsetX - spacing
        while (x <= width + spacing) {
            canvas.drawLine(x, 0f, x, height, gridPaint)
            x += spacing
        }
        var y = offsetY - spacing
        while (y <= height + spacing) {
            canvas.drawLine(0f, y, width, y, gridPaint)
            y += spacing
        }

        canvas.save()
        canvas.rotate((dragX / width.coerceAtLeast(1f)) * 18f, centerX, centerY)
        canvas.drawLine(0f, centerY, width, centerY, horizonPaint)
        canvas.restore()

        canvas.drawCircle(centerX, centerY, dp(10), reticlePaint)
        canvas.drawLine(centerX - dp(18), centerY, centerX - dp(6), centerY, reticlePaint)
        canvas.drawLine(centerX + dp(6), centerY, centerX + dp(18), centerY, reticlePaint)
        canvas.drawLine(centerX, centerY - dp(18), centerX, centerY - dp(6), reticlePaint)
        canvas.drawLine(centerX, centerY + dp(6), centerX, centerY + dp(18), reticlePaint)
        canvas.restore()

        val scale = sensitivityScale()
        canvas.drawText("Arraste para mover · ${scale.toString().take(5)}×", dp(12), dp(22), textPaint)
        canvas.drawText(
            "X ${dragX.roundToInt()}   Y ${dragY.roundToInt()}",
            dp(12),
            height - dp(12),
            textPaint
        )
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                previousX = event.x
                previousY = event.y
                parent?.requestDisallowInterceptTouchEvent(true)
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                val scale = sensitivityScale()
                dragX = (dragX + (event.x - previousX) * scale).coerceIn(-width * 20f, width * 20f)
                dragY = (dragY + (event.y - previousY) * scale).coerceIn(-height * 20f, height * 20f)
                previousX = event.x
                previousY = event.y
                invalidate()
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                parent?.requestDisallowInterceptTouchEvent(false)
                performClick()
                return true
            }
        }
        return true
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    private fun dp(value: Int) = value * resources.displayMetrics.density
}
