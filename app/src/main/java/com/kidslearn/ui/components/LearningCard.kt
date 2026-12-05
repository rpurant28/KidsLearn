package com.kidslearn.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kidslearn.data.content.ContentRepositoryImpl
import com.kidslearn.domain.model.Category
import com.kidslearn.domain.model.LearningItem
import com.kidslearn.ui.theme.Ink
import com.kidslearn.ui.theme.KidsLearnTheme
import kotlinx.coroutines.launch
import kotlin.math.min

/** Full-size glossy card: big symbol + word pill. Bounces and wiggles on tap. */
@Composable
fun LearningCard(
    item: LearningItem,
    word: String,
    onTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scale = remember { Animatable(1f) }
    val tilt = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val shape = RoundedCornerShape(44.dp)
    val base = Color(item.background)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .shadow(14.dp, shape, ambientColor = base.darken(0.4f), spotColor = base.darken(0.4f))
            .clip(shape)
            .background(Brush.radialGradient(listOf(base.lighten(0.65f), base, base.darken(0.08f))))
            .border(5.dp, Color.White, shape)
            .drawBehind {
                // soft decorative dots
                val c = Color.White.copy(alpha = 0.35f)
                drawCircle(c, size.width * 0.18f, Offset(size.width * 0.05f, size.height * 0.08f))
                drawCircle(c, size.width * 0.10f, Offset(size.width * 0.95f, size.height * 0.18f))
                drawCircle(c, size.width * 0.14f, Offset(size.width * 0.9f, size.height * 0.95f))
                drawCircle(c, size.width * 0.06f, Offset(size.width * 0.12f, size.height * 0.85f))
            }
            .clickable(interactionSource = null, indication = null) {
                onTap()
                scope.launch {
                    scale.snapTo(1f)
                    scale.animateTo(1.22f, tween(durationMillis = 110))
                    scale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioHighBouncy, stiffness = Spring.StiffnessMedium))
                }
                scope.launch {
                    tilt.animateTo(-8f, tween(80))
                    tilt.animateTo(8f, tween(120))
                    tilt.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                }
            },
        contentAlignment = Alignment.Center
    ) {
        val glyphSize = min(maxWidth.value * 0.82f, maxHeight.value * 0.62f).dp
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            ItemGlyph(
                item = item,
                size = glyphSize,
                compact = false,
                modifier = Modifier.graphicsLayer {
                    scaleX = scale.value
                    scaleY = scale.value
                    rotationZ = tilt.value
                }
            )
            Spacer(Modifier.height(14.dp))
            Text(
                text = word,
                style = MaterialTheme.typography.displaySmall,
                color = Ink,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .shadow(4.dp, RoundedCornerShape(50))
                    .clip(RoundedCornerShape(50))
                    .background(Color.White)
                    .padding(horizontal = 28.dp, vertical = 6.dp)
            )
        }
    }
}

@Preview(showBackground = true, heightDp = 640)
@Composable
private fun LearningCardPreview() {
    KidsLearnTheme {
        val item = ContentRepositoryImpl().items(Category.ALPHABET)[0]
        LearningCard(item = item, word = item.wordEn, onTap = {})
    }
}
