package com.kidslearn.ui.home

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.remember
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shadow
import com.kidslearn.ui.components.KidsBackground
import com.kidslearn.ui.components.SkyThemes
import com.kidslearn.ui.components.bouncyClickable
import com.kidslearn.ui.components.darken
import com.kidslearn.ui.components.lighten
import kotlinx.coroutines.delay
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kidslearn.domain.model.Category
import com.kidslearn.ui.components.EmojiButton
import com.kidslearn.ui.components.ParentGateDialog
import com.kidslearn.ui.components.StarBar
import com.kidslearn.ui.theme.Ink
import com.kidslearn.ui.theme.KidsLearnTheme
import com.kidslearn.ui.theme.LocalTexts
import com.kidslearn.ui.theme.UiTexts

sealed interface HomeDestination {
    data class Learn(val category: Category) : HomeDestination
    data object Quiz : HomeDestination
    data object Tracing : HomeDestination
}

data class HomeTile(
    val emoji: String,
    /** UI key in the language packs, e.g. "cat_alphabet", "tile_quiz". */
    val titleKey: String,
    val color: Long,
    val destination: HomeDestination
)

val homeTiles: List<HomeTile> =
    Category.entries.map { HomeTile(it.emoji, "cat_${it.key}", it.color, HomeDestination.Learn(it)) } +
        listOf(
            HomeTile("🧩", "tile_quiz", 0xFFFFAB91, HomeDestination.Quiz),
            HomeTile("✍️", "tile_trace", 0xFF80DEEA, HomeDestination.Tracing)
        )

private enum class GateReason { PARENT_ZONE, EXIT }

@Composable
fun HomeScreen(
    onNavigate: (HomeDestination) -> Unit,
    onParentZone: () -> Unit,
    onExitApp: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val stars by viewModel.stars.collectAsStateWithLifecycle()
    var gate by rememberSaveable { mutableStateOf<GateReason?>(null) }

    LaunchedEffect(Unit) { viewModel.greet() }
    // Kids shouldn't leave by accident: exiting needs the parent gate.
    BackHandler { gate = GateReason.EXIT }

    HomeContent(
        stars = stars,
        texts = LocalTexts.current,
        onTile = { tile ->
            viewModel.onTileTap(tile)
            onNavigate(tile.destination)
        },
        onParentTap = { gate = GateReason.PARENT_ZONE }
    )

    gate?.let { reason ->
        ParentGateDialog(
            onDismiss = { gate = null },
            onSuccess = {
                gate = null
                if (reason == GateReason.EXIT) onExitApp() else onParentZone()
            }
        )
    }
}

@Composable
fun HomeContent(
    stars: Int,
    texts: UiTexts,
    onTile: (HomeTile) -> Unit,
    onParentTap: () -> Unit
) {
    val bob = rememberInfiniteTransition(label = "bob")
    val lift by bob.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "lift"
    )

    KidsBackground(colors = SkyThemes.Day) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StarBar(stars = stars)
                EmojiButton(emoji = "🔒", contentDescription = "Parent zone", onClick = onParentTap, size = 64.dp)
            }
            Row(
                modifier = Modifier.padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "🌞",
                    fontSize = 58.sp,
                    modifier = Modifier.graphicsLayer {
                        translationY = -lift * 10.dp.toPx()
                        rotationZ = (lift - 0.5f) * 14f
                    }
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = texts.ui("home_title"),
                    style = MaterialTheme.typography.headlineLarge.copy(
                        shadow = Shadow(Color.White, Offset(0f, 5f), 0f)
                    ),
                    color = Ink
                )
            }
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
                contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp)
            ) {
                itemsIndexed(homeTiles, key = { _, tile -> tile.titleKey }) { index, tile ->
                    HomeTileView(tile, texts.ui(tile.titleKey), index, lift) { onTile(tile) }
                }
            }
        }
    }
}

@Composable
private fun HomeTileView(tile: HomeTile, title: String, index: Int, lift: Float, onClick: () -> Unit) {
    val base = Color(tile.color)
    val shape = RoundedCornerShape(36.dp)
    val appear = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(index * 80L)
        appear.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
    }
    val direction = if (index % 2 == 0) 1f else -1f

    Box(
        modifier = Modifier
            .aspectRatio(0.95f)
            .graphicsLayer {
                scaleX = appear.value
                scaleY = appear.value
                alpha = appear.value.coerceIn(0f, 1f)
            }
            .bouncyClickable(onClick = onClick)
            .shadow(12.dp, shape, ambientColor = base.darken(0.3f), spotColor = base.darken(0.3f))
            .clip(shape)
            .background(Brush.verticalGradient(listOf(base.lighten(0.45f), base, base.darken(0.08f))))
            .border(4.dp, Color.White.copy(alpha = 0.85f), shape)
            .drawBehind {
                // glossy shine in the top-left corner
                drawCircle(Color.White.copy(alpha = 0.22f), size.width * 0.55f, Offset(size.width * 0.1f, 0f))
            },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(92.dp)
                    .graphicsLayer {
                        translationY = (lift - 0.5f) * 8.dp.toPx() * direction
                        rotationZ = (lift - 0.5f) * 8f * direction
                    }
                    .shadow(6.dp, CircleShape)
                    .clip(CircleShape)
                    .background(Brush.radialGradient(listOf(Color.White, Color.White.copy(alpha = 0.8f)))),
                contentAlignment = Alignment.Center
            ) {
                Text(tile.emoji, fontSize = 52.sp)
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium.copy(
                    shadow = Shadow(base.darken(0.45f), Offset(0f, 3f), 4f)
                ),
                color = Color.White,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 860)
@Composable
private fun HomePreview() {
    KidsLearnTheme {
        HomeContent(stars = 23, texts = LocalTexts.current, onTile = {}, onParentTap = {})
    }
}
