package com.kidslearn.ui.quiz

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import com.kidslearn.ui.components.KidsBackground
import com.kidslearn.ui.components.SkyThemes
import com.kidslearn.ui.components.StarBar
import kotlinx.coroutines.delay
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kidslearn.data.content.ContentRepositoryImpl
import com.kidslearn.domain.model.LearningItem
import com.kidslearn.domain.usecase.GenerateQuizUseCase
import com.kidslearn.ui.components.ConfettiOverlay
import com.kidslearn.ui.components.EmojiButton
import com.kidslearn.ui.components.OptionState
import com.kidslearn.ui.components.OptionTile
import com.kidslearn.ui.theme.Grass
import com.kidslearn.ui.theme.Ink
import com.kidslearn.ui.theme.KidsLearnTheme
import com.kidslearn.ui.theme.LocalTexts
import com.kidslearn.ui.theme.UiTexts
import kotlin.random.Random

@Composable
fun QuizScreen(
    onHome: () -> Unit,
    viewModel: QuizViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val texts = LocalTexts.current
    Box(Modifier.fillMaxSize()) {
        if (state.finished) {
            QuizResultContent(
                stars = state.starsEarned,
                total = state.total,
                texts = texts,
                onPlayAgain = viewModel::playAgain,
                onHome = onHome
            )
        } else {
            QuizContent(
                state = state,
                texts = texts,
                onPick = viewModel::onPick,
                onRepeat = viewModel::repeatPrompt,
                onHome = onHome
            )
        }
        ConfettiOverlay(playKey = state.confettiKey)
    }
}

@Composable
fun QuizContent(
    state: QuizUiState,
    texts: UiTexts,
    onPick: (LearningItem) -> Unit,
    onRepeat: () -> Unit,
    onHome: () -> Unit
) {
    KidsBackground(colors = SkyThemes.Candy) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                EmojiButton(emoji = "🏠", contentDescription = "Home", onClick = onHome)
                StarBar(stars = state.starsEarned)
                EmojiButton(emoji = "🔊", contentDescription = "Repeat question", onClick = onRepeat, background = Color(0xFFFFF59D))
            }
            Spacer(Modifier.height(14.dp))
            StarSlots(current = state.index, total = state.total)
            Spacer(Modifier.height(16.dp))

            // Speech bubble with the question; pops in for every new question.
            val pop = remember { Animatable(0f) }
            LaunchedEffect(state.index) {
                pop.snapTo(0.6f)
                pop.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
            }
            Text(
                text = "🦉 " + texts.prompt(state.question.target),
                style = MaterialTheme.typography.headlineMedium,
                color = Ink,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = pop.value
                        scaleY = pop.value
                    }
                    .fillMaxWidth()
                    .shadow(8.dp, RoundedCornerShape(28.dp))
                    .clip(RoundedCornerShape(28.dp))
                    .background(Color.White)
                    .border(4.dp, Color(0xFFF48FB1), RoundedCornerShape(28.dp))
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            )
            Spacer(Modifier.height(18.dp))

            val options = state.question.options
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
            ) {
                options.chunked(2).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        row.forEach { item ->
                            val optionState = when {
                                item.id == state.correctId -> OptionState.CORRECT
                                item.id in state.wrongIds -> OptionState.WRONG
                                else -> OptionState.IDLE
                            }
                            OptionTile(
                                item = item,
                                state = optionState,
                                shakeKey = if (item.id == state.lastWrongId) state.shakeTick else 0,
                                onClick = { onPick(item) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Row of circles: done = ⭐, current = pulsing, upcoming = white dot. */
@Composable
private fun StarSlots(current: Int, total: Int) {
    val pulse = rememberInfiniteTransition(label = "slot")
    val scale by pulse.animateFloat(
        initialValue = 1f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(tween(500), RepeatMode.Reverse),
        label = "pulse"
    )
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        repeat(total) { i ->
            val isCurrent = i == current
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .graphicsLayer {
                        val s = if (isCurrent) scale else 1f
                        scaleX = s
                        scaleY = s
                    }
                    .clip(CircleShape)
                    .background(
                        when {
                            i < current -> Color(0xFFFFE082)
                            isCurrent -> Color(0xFFF06292)
                            else -> Color.White.copy(alpha = 0.8f)
                        }
                    )
                    .border(2.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (i < current) Text("⭐", fontSize = 13.sp)
            }
        }
    }
}

@Composable
fun QuizResultContent(
    stars: Int,
    total: Int,
    texts: UiTexts,
    onPlayAgain: () -> Unit,
    onHome: () -> Unit
) {
    val bob = rememberInfiniteTransition(label = "trophy")
    val lift by bob.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "lift"
    )
    KidsBackground(colors = SkyThemes.Sunset) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                "🏆",
                fontSize = 130.sp,
                modifier = Modifier.graphicsLayer {
                    translationY = -lift * 16.dp.toPx()
                    rotationZ = (lift - 0.5f) * 10f
                }
            )
            Text(
                text = texts.ui("well_done"),
                style = MaterialTheme.typography.displaySmall.copy(shadow = Shadow(Color.White, Offset(0f, 5f), 0f)),
                color = Ink,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(20.dp))
            // Stars pop in one by one.
            Column(verticalArrangement = Arrangement.spacedBy(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                (0 until total).chunked(5).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        row.forEach { i -> PopStar(earned = i < stars, delayMs = i * 140L) }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Text("$stars / $total", style = MaterialTheme.typography.headlineMedium, color = Ink)
            Spacer(Modifier.height(36.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(40.dp)) {
                EmojiButton(emoji = "🏠", contentDescription = "Home", onClick = onHome, size = 96.dp)
                EmojiButton(emoji = "🔄", contentDescription = "Play again", onClick = onPlayAgain, size = 96.dp, background = Color(0xFFC8E6C9))
            }
        }
    }
}

@Composable
private fun PopStar(earned: Boolean, delayMs: Long) {
    val scale = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(delayMs)
        scale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioHighBouncy, stiffness = Spring.StiffnessLow))
    }
    Text(
        text = if (earned) "⭐" else "☆",
        fontSize = 38.sp,
        color = if (earned) Color.Unspecified else Color.White,
        modifier = Modifier.graphicsLayer {
            scaleX = scale.value
            scaleY = scale.value
            rotationZ = (1f - scale.value) * 180f
        }
    )
}

@Preview(showBackground = true, widthDp = 400, heightDp = 860)
@Composable
private fun QuizPreview() {
    KidsLearnTheme {
        val question = GenerateQuizUseCase(ContentRepositoryImpl())(1, Random(3)).first()
        QuizContent(
            state = QuizUiState(question = question, index = 3, wrongIds = setOf(question.options.first { it.id != question.target.id }.id)),
            texts = LocalTexts.current,
            onPick = {},
            onRepeat = {},
            onHome = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 860)
@Composable
private fun QuizResultPreview() {
    KidsLearnTheme {
        QuizResultContent(stars = 7, total = 10, texts = LocalTexts.current, onPlayAgain = {}, onHome = {})
    }
}
