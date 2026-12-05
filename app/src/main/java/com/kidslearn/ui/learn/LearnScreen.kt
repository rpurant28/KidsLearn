package com.kidslearn.ui.learn

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.getValue
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import com.kidslearn.ui.components.KidsBackground
import com.kidslearn.ui.components.SkyThemes
import com.kidslearn.ui.components.darken
import com.kidslearn.ui.components.lighten
import kotlin.math.absoluteValue
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.kidslearn.data.content.ContentRepositoryImpl
import com.kidslearn.domain.model.Category
import com.kidslearn.domain.model.LearningItem
import com.kidslearn.ui.components.EmojiButton
import com.kidslearn.ui.components.LearningCard
import com.kidslearn.ui.theme.Ink
import com.kidslearn.ui.theme.KidsLearnTheme
import com.kidslearn.ui.theme.LocalTexts
import com.kidslearn.ui.theme.UiTexts
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

@Composable
fun LearnScreen(
    onHome: () -> Unit,
    viewModel: LearnViewModel = hiltViewModel()
) {
    val pager = rememberPagerState { viewModel.items.size }

    // Speak once the swipe settles (not while dragging).
    LaunchedEffect(pager) {
        snapshotFlow { pager.settledPage }
            .distinctUntilChanged()
            .collect { viewModel.onPageShown(it) }
    }

    LearnContent(
        category = viewModel.category,
        items = viewModel.items,
        texts = LocalTexts.current,
        pager = pager,
        onCardTap = viewModel::onCardTap,
        onHome = onHome
    )
}

@Composable
fun LearnContent(
    category: Category,
    items: List<LearningItem>,
    texts: UiTexts,
    pager: PagerState,
    onCardTap: (Int) -> Unit,
    onHome: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val accent = Color(category.color)
    val progress by animateFloatAsState((pager.currentPage + 1) / items.size.toFloat(), label = "progress")

    KidsBackground(colors = SkyThemes.Meadow) {
        Column(Modifier.fillMaxSize().systemBarsPadding()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                EmojiButton(emoji = "🏠", contentDescription = "Home", onClick = onHome)
                Spacer(Modifier.width(14.dp))
                Text(
                    text = "${category.emoji} ${texts.category(category)}",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    maxLines = 1,
                    modifier = Modifier
                        .shadow(6.dp, RoundedCornerShape(50))
                        .clip(RoundedCornerShape(50))
                        .background(Brush.horizontalGradient(listOf(accent.darken(0.1f), accent.lighten(0.2f))))
                        .border(3.dp, Color.White, RoundedCornerShape(50))
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                )
            }

            HorizontalPager(
                state = pager,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                beyondViewportPageCount = 1
            ) { page ->
                val item = items[page]
                // Neighbouring cards shrink and fade while swiping.
                val offset = ((pager.currentPage - page) + pager.currentPageOffsetFraction).absoluteValue
                LearningCard(
                    item = item,
                    word = texts.word(item),
                    onTap = { onCardTap(page) },
                    modifier = Modifier.graphicsLayer {
                        val s = 1f - 0.12f * offset.coerceIn(0f, 1f)
                        scaleX = s
                        scaleY = s
                        alpha = 1f - 0.4f * offset.coerceIn(0f, 1f)
                        rotationZ = (pager.currentPage - page + pager.currentPageOffsetFraction) * -6f
                    }
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                EmojiButton(
                    emoji = "⬅️",
                    contentDescription = "Previous",
                    onClick = { scope.launch { pager.animateScrollToPage((pager.currentPage - 1).coerceAtLeast(0)) } }
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 14.dp)
                        .height(28.dp)
                        .shadow(4.dp, RoundedCornerShape(50))
                        .clip(RoundedCornerShape(50))
                        .background(Color.White),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Box(
                        Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progress)
                            .clip(RoundedCornerShape(50))
                            .background(Brush.horizontalGradient(listOf(accent.lighten(0.3f), accent.darken(0.1f))))
                    )
                    Text(
                        text = "${pager.currentPage + 1} / ${items.size}",
                        style = MaterialTheme.typography.titleMedium,
                        color = Ink,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                EmojiButton(
                    emoji = "➡️",
                    contentDescription = "Next",
                    onClick = {
                        scope.launch { pager.animateScrollToPage((pager.currentPage + 1).coerceAtMost(items.size - 1)) }
                    }
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 860)
@Composable
private fun LearnPreview() {
    KidsLearnTheme {
        val items = ContentRepositoryImpl().items(Category.ALPHABET)
        LearnContent(
            category = Category.ALPHABET,
            items = items,
            texts = LocalTexts.current,
            pager = rememberPagerState { items.size },
            onCardTap = {},
            onHome = {}
        )
    }
}
