package com.aquosr9.homeindicator.overlay

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.view.View

/**
 * 純視覺 iOS Home Indicator 橫向圓角長條：
 * - 背景完全透明
 * - 無底板、無陰影、無任何額外圖示
 * - 圓角半徑永遠等於高度的一半（完美膠囊形狀）
 * - onDraw 零物件配置，極低記憶體與繪圖開銷
 */
class HomeIndicatorView(context: Context) : View(context) {

    private val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.WHITE
        isDither = true
    }

    private val pillRect = RectF()

    init {
        setBackgroundColor(Color.TRANSPARENT)
        isClickable = false
        isFocusable = false
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    fun setIndicatorColor(color: Int) {
        if (pillPaint.color != color) {
            pillPaint.color = color
            invalidate()
        }
    }

    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        val radius = h * 0.5f
        pillRect.set(0f, 0f, w, h)
        canvas.drawRoundRect(pillRect, radius, radius, pillPaint)
    }
}
