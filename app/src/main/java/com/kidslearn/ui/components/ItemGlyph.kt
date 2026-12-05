package com.kidslearn.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.kidslearn.domain.model.ItemVisual
import com.kidslearn.domain.model.LearningItem
import com.kidslearn.ui.theme.Ink
import kotlin.math.ceil
import kotlin.math.min

/** Draws any learning item. [compact] is used for quiz tiles (symbol only). */
@Composable
fun ItemGlyph(
    item: LearningItem,
    size: Dp,
    compact: Boolean,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    fun sp(fraction: Float): TextUnit = with(density) { (size * fraction).toSp() }

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        when (val v = item.visual) {
            is ItemVisual.Letter ->
                if (compact) {
                    Text(v.upper.toString(), fontSize = sp(0.7f), fontWeight = FontWeight.Black, color = Ink)
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "${v.upper}${v.upper.lowercaseChar()}",
                            fontSize = sp(0.42f),
                            fontWeight = FontWeight.Black,
                            color = Ink
                        )
                        Text(v.emoji, fontSize = sp(0.3f))
                    }
                }

            is ItemVisual.Count ->
                if (compact) {
                    Text(v.number.toString(), fontSize = sp(0.6f), fontWeight = FontWeight.Black, color = Ink)
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(v.number.toString(), fontSize = sp(0.4f), fontWeight = FontWeight.Black, color = Ink)
                        CountingGrid(count = v.number, emoji = v.emoji, width = size)
                    }
                }

            is ItemVisual.Swatch -> {
                val color = Color(v.argb)
                Box(
                    Modifier
                        .size(size * 0.8f)
                        .clip(CircleShape)
                        .background(color)
                        .border(4.dp, Ink.copy(alpha = 0.15f), CircleShape)
                )
            }

            is ItemVisual.Shape -> {
                val color = Color(v.argb)
                Canvas(Modifier.size(size * 0.85f)) {
                    val path = shapePath(v.type, this.size)
                    drawPath(path, color)
                    drawPath(path, Ink.copy(alpha = 0.2f), style = Stroke(width = 3.dp.toPx()))
                }
            }

            is ItemVisual.Picture -> Text(v.emoji, fontSize = sp(if (compact) 0.6f else 0.55f))
        }
    }
}

/** Shows [count] objects in rows of five so children can count them. */
@Composable
private fun CountingGrid(count: Int, emoji: String, width: Dp) {
    val perRow = 5
    val rows = ceil(count / perRow.toFloat()).toInt()
    val cell = min(width.value / (perRow + 1), width.value * 0.5f / rows.coerceAtLeast(1)).dp
    val density = LocalDensity.current
    val fontSize = with(density) { (cell * 0.8f).toSp() }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        (0 until rows).forEach { r ->
            Row(horizontalArrangement = Arrangement.Center) {
                val inRow = min(perRow, count - r * perRow)
                repeat(inRow) {
                    Box(Modifier.size(cell), contentAlignment = Alignment.Center) {
                        Text(emoji, fontSize = fontSize)
                    }
                }
            }
        }
    }
}
