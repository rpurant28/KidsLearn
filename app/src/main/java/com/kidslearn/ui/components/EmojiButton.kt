package com.kidslearn.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kidslearn.ui.theme.KidsLearnTheme

/** Glossy round emoji button with a squishy press. Minimum 64dp touch target. */
@Composable
fun EmojiButton(
    emoji: String,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 72.dp,
    background: Color = Color.White
) {
    val s = size.coerceAtLeast(64.dp)
    Box(
        modifier = modifier
            .size(s)
            .bouncyClickable(onClick = onClick)
            .shadow(8.dp, CircleShape, ambientColor = background.darken(0.3f), spotColor = background.darken(0.3f))
            .clip(CircleShape)
            .background(Brush.verticalGradient(listOf(background.lighten(0.6f), background, background.darken(0.06f))))
            .border(3.dp, Color.White, CircleShape)
            .semantics {
                this.contentDescription = contentDescription
                role = Role.Button
            },
        contentAlignment = Alignment.Center
    ) {
        Text(text = emoji, fontSize = (s.value * 0.45f).sp)
    }
}

@Preview
@Composable
private fun EmojiButtonPreview() {
    KidsLearnTheme { EmojiButton(emoji = "🏠", contentDescription = "Home", onClick = {}) }
}
