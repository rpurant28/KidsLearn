package com.kidslearn.ui.tracing

import androidx.compose.foundation.border
import androidx.compose.ui.graphics.Brush
import com.kidslearn.ui.components.KidsBackground
import com.kidslearn.ui.components.SkyThemes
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kidslearn.data.content.ContentRepositoryImpl
import com.kidslearn.domain.model.Category
import com.kidslearn.domain.model.ItemVisual
import com.kidslearn.ui.components.ConfettiOverlay
import com.kidslearn.ui.components.EmojiButton
import com.kidslearn.ui.theme.Ink
import com.kidslearn.ui.theme.KidsLearnTheme
import com.kidslearn.ui.theme.LocalTexts
import com.kidslearn.ui.theme.UiTexts

@Composable
fun TracingScreen(
    onHome: () -> Unit,
    viewModel: TracingViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    Box(Modifier.fillMaxSize()) {
        TracingContent(
            state = state,
            texts = LocalTexts.current,
            onComplete = viewModel::onComplete,
            onClear = viewModel::clear,
            onSpeak = viewModel::announce,
            onPrevious = viewModel::previous,
            onNext = viewModel::next,
            onHome = onHome
        )
        ConfettiOverlay(playKey = state.confettiKey)
    }
}

@Composable
fun TracingContent(
    state: TracingUiState,
    texts: UiTexts,
    onComplete: () -> Unit,
    onClear: () -> Unit,
    onSpeak: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onHome: () -> Unit
) {
    KidsBackground(colors = SkyThemes.Sunset) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                EmojiButton(emoji = "🏠", contentDescription = "Home", onClick = onHome)
                Spacer(Modifier.width(14.dp))
                Text(
                    text = "✍️ " + texts.ui("trace_title", "letter" to state.letter.toString()),
                    style = MaterialTheme.typography.headlineMedium,
                    color = Ink,
                    maxLines = 1,
                    modifier = Modifier
                        .weight(1f)
                        .shadow(6.dp, RoundedCornerShape(50))
                        .clip(RoundedCornerShape(50))
                        .background(Color.White)
                        .padding(horizontal = 18.dp, vertical = 8.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (state.completed) "⭐" else (state.item.visual as? ItemVisual.Letter)?.emoji.orEmpty(),
                    fontSize = 44.sp
                )
            }
            Spacer(Modifier.height(16.dp))

            val boardShape = RoundedCornerShape(40.dp)
            TracingBoard(
                letter = state.letter,
                resetKey = state.resetKey,
                onComplete = onComplete,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .shadow(12.dp, boardShape)
                    .clip(boardShape)
                    .background(Brush.verticalGradient(listOf(Color.White, Color(0xFFFFFDE7))))
                    .border(6.dp, Brush.linearGradient(Rainbow), boardShape)
            )

            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                EmojiButton(emoji = "⬅️", contentDescription = "Previous letter", onClick = onPrevious)
                EmojiButton(emoji = "🧽", contentDescription = "Clear", onClick = onClear, background = Color(0xFFB3E5FC))
                EmojiButton(emoji = "🔊", contentDescription = "Say letter", onClick = onSpeak, background = Color(0xFFFFF59D))
                EmojiButton(
                    emoji = "➡️",
                    contentDescription = "Next letter",
                    onClick = onNext,
                    background = if (state.completed) Color(0xFFA5D6A7) else Color.White
                )
            }
        }
    }
}

private val Rainbow = listOf(
    Color(0xFFFF8A80), Color(0xFFFFD180), Color(0xFFFFFF8D),
    Color(0xFFB9F6CA), Color(0xFF80D8FF), Color(0xFFEA80FC)
)

@Preview(showBackground = true, widthDp = 400, heightDp = 860)
@Composable
private fun TracingPreview() {
    KidsLearnTheme {
        TracingContent(
            state = TracingUiState(item = ContentRepositoryImpl().items(Category.ALPHABET)[1]),
            texts = LocalTexts.current,
            onComplete = {},
            onClear = {},
            onSpeak = {},
            onPrevious = {},
            onNext = {},
            onHome = {}
        )
    }
}
