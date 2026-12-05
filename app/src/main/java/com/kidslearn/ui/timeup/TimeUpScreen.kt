package com.kidslearn.ui.timeup

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.graphicsLayer
import com.kidslearn.ui.components.KidsBackground
import com.kidslearn.ui.components.SkyThemes
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kidslearn.ui.components.EmojiButton
import com.kidslearn.ui.components.ParentGateDialog
import com.kidslearn.ui.theme.KidsLearnTheme
import com.kidslearn.ui.theme.LocalTexts
import com.kidslearn.ui.theme.UiTexts

/** Full-screen overlay shown when the daily limit is reached. Blocks all touches below it. */
@Composable
fun TimeUpScreen(onParentUnlocked: () -> Unit) {
    var showGate by rememberSaveable { mutableStateOf(false) }
    BackHandler { /* swallow: kids can't skip the rest screen */ }
    TimeUpContent(texts = LocalTexts.current, onParentTap = { showGate = true })
    if (showGate) {
        ParentGateDialog(
            onDismiss = { showGate = false },
            onSuccess = {
                showGate = false
                onParentUnlocked()
            }
        )
    }
}

@Composable
fun TimeUpContent(texts: UiTexts, onParentTap: () -> Unit) {
    val breathe = rememberInfiniteTransition(label = "sleep")
    val s by breathe.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(tween(1600), RepeatMode.Reverse),
        label = "breathe"
    )
    KidsBackground(
        colors = SkyThemes.Night,
        night = true,
        modifier = Modifier.pointerInput(Unit) {
            awaitPointerEventScope {
                while (true) awaitPointerEvent().changes.forEach { it.consume() }
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("🌙", fontSize = 90.sp)
            Text(
                "😴",
                fontSize = 110.sp,
                modifier = Modifier.graphicsLayer {
                    scaleX = s
                    scaleY = s
                }
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = texts.ui("time_up_title"),
                style = MaterialTheme.typography.displaySmall,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Text(
                text = texts.ui("time_up_sub"),
                style = MaterialTheme.typography.titleLarge,
                color = Color.White.copy(alpha = 0.85f),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(48.dp))
            EmojiButton(emoji = "🔒", contentDescription = "Parent zone", onClick = onParentTap, background = Color(0xFFC5CAE9))
        }
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 860)
@Composable
private fun TimeUpPreview() {
    KidsLearnTheme { TimeUpContent(texts = LocalTexts.current, onParentTap = {}) }
}

