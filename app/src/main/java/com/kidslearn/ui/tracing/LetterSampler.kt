package com.kidslearn.ui.tracing

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize
import kotlin.math.min

/**
 * Renders [letter] off-screen and returns grid points that fall inside the glyph.
 * These points are both the dotted guide and the targets the child must cover.
 */
fun sampleLetterPoints(letter: Char, size: IntSize, stepPx: Float): List<Offset> {
    if (size.width <= 0 || size.height <= 0 || stepPx <= 0f) return emptyList()
    val w = size.width
    val h = size.height
    val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    try {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            color = android.graphics.Color.BLACK
            textSize = h * 0.8f
        }
        val text = letter.toString()
        val bounds = Rect()
        paint.getTextBounds(text, 0, text.length, bounds)
        if (bounds.width() > 0 && bounds.height() > 0) {
            val fit = min((w * 0.8f) / bounds.width(), (h * 0.8f) / bounds.height())
            paint.textSize *= fit
            paint.getTextBounds(text, 0, text.length, bounds)
        }
        val x = w / 2f - bounds.exactCenterX()
        val y = h / 2f - bounds.exactCenterY()
        Canvas(bitmap).drawText(text, x, y, paint)

        val points = ArrayList<Offset>()
        var py = stepPx / 2f
        while (py < h) {
            var px = stepPx / 2f
            while (px < w) {
                val alpha = bitmap.getPixel(px.toInt(), py.toInt()) ushr 24
                if (alpha > ALPHA_THRESHOLD) points += Offset(px, py)
                px += stepPx
            }
            py += stepPx
        }
        return points
    } finally {
        bitmap.recycle()
    }
}

private const val ALPHA_THRESHOLD = 128
