package com.kidslearn.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import com.kidslearn.domain.model.ShapeType
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/** Builds a path for [type] centred inside [size], using a square of the smaller side. */
fun shapePath(type: ShapeType, size: Size): Path {
    val s = min(size.width, size.height)
    val path = Path()
    when (type) {
        ShapeType.CIRCLE -> path.addOval(Rect(0.04f * s, 0.04f * s, 0.96f * s, 0.96f * s))
        ShapeType.SQUARE -> path.addRect(Rect(0.08f * s, 0.08f * s, 0.92f * s, 0.92f * s))
        ShapeType.RECTANGLE -> path.addRect(Rect(0.02f * s, 0.24f * s, 0.98f * s, 0.76f * s))
        ShapeType.OVAL -> path.addOval(Rect(0.02f * s, 0.2f * s, 0.98f * s, 0.8f * s))
        ShapeType.TRIANGLE -> {
            path.moveTo(0.5f * s, 0.06f * s)
            path.lineTo(0.96f * s, 0.9f * s)
            path.lineTo(0.04f * s, 0.9f * s)
            path.close()
        }
        ShapeType.DIAMOND -> {
            path.moveTo(0.5f * s, 0.02f * s)
            path.lineTo(0.86f * s, 0.5f * s)
            path.lineTo(0.5f * s, 0.98f * s)
            path.lineTo(0.14f * s, 0.5f * s)
            path.close()
        }
        ShapeType.STAR -> {
            val cx = 0.5f * s
            val cy = 0.53f * s
            for (i in 0 until 10) {
                val r = if (i % 2 == 0) 0.48f * s else 0.2f * s
                val angle = Math.toRadians(-90.0 + i * 36.0)
                val x = cx + r * cos(angle).toFloat()
                val y = cy + r * sin(angle).toFloat()
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
        }
        ShapeType.HEART -> {
            path.moveTo(0.5f * s, 0.9f * s)
            path.cubicTo(0.0f * s, 0.6f * s, 0.05f * s, 0.08f * s, 0.5f * s, 0.28f * s)
            path.cubicTo(0.95f * s, 0.08f * s, 1.0f * s, 0.6f * s, 0.5f * s, 0.9f * s)
            path.close()
        }
    }
    path.translate(Offset((size.width - s) / 2f, (size.height - s) / 2f))
    return path
}
