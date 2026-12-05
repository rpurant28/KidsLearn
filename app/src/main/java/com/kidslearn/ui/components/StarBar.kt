package com.kidslearn.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kidslearn.ui.theme.KidsLearnTheme

private val Stickers = listOf("🏅", "🎖️", "🏆", "👑", "🦄", "🚀", "🌈", "🎉", "💎", "🐉")

/** One sticker for every 10 stars, cycling through [Stickers]. */
fun badgesFor(stars: Int): List<String> = List(stars / 10) { Stickers[it % Stickers.size] }

/** Golden pill with a spinning, pulsing star. Pops when the count changes. */
@Composable
fun StarBar(stars: Int, modifier: Modifier = Modifier) {
    val badges = badgesFor(stars)
    val shape = RoundedCornerShape(50)
    val spin = rememberInfiniteTransition(label = "star")
    val wobble by spin.animateFloat(
        initialValue = -12f,
        targetValue = 12f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "wobble"
    )
    val pop = remember { Animatable(1f) }
    LaunchedEffect(stars) {
        pop.snapTo(1.35f)
        pop.animateTo(1f, spring(dampingRatio = Spring.DampingRatioHighBouncy))
    }

    Row(
        modifier = modifier
            .shadow(8.dp, shape, ambientColor = Color(0xFFFFA000), spotColor = Color(0xFFFFA000))
            .clip(shape)
            .background(Brush.verticalGradient(listOf(Color(0xFFFFF59D), Color(0xFFFFCA28))))
            .border(3.dp, Color.White, shape)
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            "⭐",
            fontSize = 30.sp,
            modifier = Modifier.graphicsLayer {
                rotationZ = wobble
                scaleX = pop.value
                scaleY = pop.value
            }
        )
        Spacer(Modifier.width(6.dp))
        Text(
            "$stars",
            style = MaterialTheme.typography.headlineMedium.copy(
                shadow = Shadow(Color.White, Offset(0f, 3f), 0f)
            ),
            color = Color(0xFF8D4F00),
            modifier = Modifier.graphicsLayer {
                scaleX = pop.value
                scaleY = pop.value
            }
        )
        if (badges.isNotEmpty()) {
            Spacer(Modifier.width(10.dp))
            Text(badges.takeLast(MAX_SHOWN).joinToString(""), fontSize = 24.sp)
            if (badges.size > MAX_SHOWN) {
                Text(" +${badges.size - MAX_SHOWN}", style = MaterialTheme.typography.titleMedium, color = Color(0xFF8D4F00))
            }
        }
    }
}

private const val MAX_SHOWN = 3

@Preview
@Composable
private fun StarBarPreview() {
    KidsLearnTheme { StarBar(stars = 57) }
}
