package com.kidslearn.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import kotlin.math.sin

/** Mix this color with white. 0f = unchanged, 1f = white. */
fun Color.lighten(fraction: Float): Color = lerp(this, Color.White, fraction)

/** Mix this color with black. */
fun Color.darken(fraction: Float): Color = lerp(this, Color.Black, fraction)

/** Squishy press: shrinks while pressed, springs back on release. No ripple. */
fun Modifier.bouncyClickable(
    enabled: Boolean = true,
    pressedScale: Float = 0.88f,
    onClick: () -> Unit
): Modifier = composed {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "press"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(interactionSource = interaction, indication = null, enabled = enabled, onClick = onClick)
}

object SkyThemes {
    val Day = listOf(Color(0xFF81D4FA), Color(0xFFB3E5FC), Color(0xFFFFF8E1))
    val Sunset = listOf(Color(0xFFFFCCBC), Color(0xFFFFE0B2), Color(0xFFFFF8E1))
    val Meadow = listOf(Color(0xFFB2EBF2), Color(0xFFDCEDC8), Color(0xFFFFF9C4))
    val Candy = listOf(Color(0xFFF8BBD0), Color(0xFFE1BEE7), Color(0xFFFFF3E0))
    val Night = listOf(Color(0xFF1A237E), Color(0xFF283593), Color(0xFF4A148C))
}

private data class Bubble(val x: Float, val radius: Float, val speed: Float, val offset: Float, val color: Color)

private val bubbles = listOf(
    Bubble(0.08f, 18f, 1.0f, 0.10f, Color(0xFFFFFFFF)),
    Bubble(0.22f, 10f, 1.6f, 0.55f, Color(0xFFFFF59D)),
    Bubble(0.35f, 24f, 0.7f, 0.30f, Color(0xFFFFFFFF)),
    Bubble(0.50f, 12f, 1.3f, 0.80f, Color(0xFFF8BBD0)),
    Bubble(0.63f, 20f, 0.9f, 0.05f, Color(0xFFFFFFFF)),
    Bubble(0.77f, 9f, 1.8f, 0.42f, Color(0xFFB2EBF2)),
    Bubble(0.90f, 16f, 1.1f, 0.68f, Color(0xFFFFFFFF)),
    Bubble(0.15f, 8f, 2.0f, 0.90f, Color(0xFFC5E1A5)),
    Bubble(0.70f, 14f, 1.4f, 0.20f, Color(0xFFFFE082))
)

/**
 * Animated gradient sky with drifting clouds and rising bubbles (or twinkling stars at night).
 * Animation runs in the draw phase only, so it never recomposes the content.
 */
@Composable
fun KidsBackground(
    modifier: Modifier = Modifier,
    colors: List<Color> = SkyThemes.Day,
    night: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val transition = rememberInfiniteTransition(label = "sky")
    val phase = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 16_000, easing = LinearEasing)),
        label = "phase"
    )
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(colors))
            .drawBehind {
                val p = phase.value
                if (night) drawStars(p) else {
                    drawCloud(Offset(((p + 0.1f) % 1f) * (size.width + 400f) - 200f, size.height * 0.12f), 1f)
                    drawCloud(Offset(((p * 0.6f + 0.6f) % 1f) * (size.width + 400f) - 200f, size.height * 0.30f), 0.7f)
                    drawBubbles(p)
                }
            },
        content = content
    )
}

private fun DrawScope.drawCloud(center: Offset, scale: Float) {
    val c = Color.White.copy(alpha = 0.65f)
    val r = 46.dp.toPx() * scale
    drawCircle(c, r, center)
    drawCircle(c, r * 0.8f, center + Offset(-r * 0.95f, r * 0.25f))
    drawCircle(c, r * 0.85f, center + Offset(r * 0.95f, r * 0.2f))
    drawCircle(c, r * 0.65f, center + Offset(r * 0.3f, -r * 0.55f))
}

private fun DrawScope.drawBubbles(p: Float) {
    bubbles.forEach { b ->
        val r = b.radius.dp.toPx()
        val travel = (p * b.speed + b.offset) % 1f
        val y = size.height + r - travel * (size.height + 2 * r)
        val x = b.x * size.width + sin((travel * 6.28f) * 2f) * 12.dp.toPx()
        drawCircle(b.color.copy(alpha = 0.35f), r, Offset(x, y))
        drawCircle(Color.White.copy(alpha = 0.5f), r * 0.3f, Offset(x - r * 0.35f, y - r * 0.35f))
    }
}

private fun DrawScope.drawStars(p: Float) {
    bubbles.forEachIndexed { i, b ->
        listOf(0.18f, 0.48f, 0.78f).forEachIndexed { row, yFrac ->
            val twinkle = 0.35f + 0.65f * ((sin((p * 6.28f * 3f) + i + row * 2f) + 1f) / 2f)
            val x = ((b.x + row * 0.13f) % 1f) * size.width
            drawCircle(Color(0xFFFFF59D).copy(alpha = twinkle), (2.5f + (i % 3)).dp.toPx(), Offset(x, yFrac * size.height + i * 9f))
        }
    }
}
