package com.kidslearn.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kidslearn.data.content.ContentRepositoryImpl
import com.kidslearn.domain.model.Category
import com.kidslearn.domain.model.LearningItem
import com.kidslearn.ui.theme.CorrectGreen
import com.kidslearn.ui.theme.KidsLearnTheme
import com.kidslearn.ui.theme.WrongRed

enum class OptionState { IDLE, CORRECT, WRONG }

/**
 * Large square quiz answer. [shakeKey] > 0 and changing triggers a shake.
 */
@Composable
fun OptionTile(
    item: LearningItem,
    state: OptionState,
    shakeKey: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val offset = remember { Animatable(0f) }
    LaunchedEffect(shakeKey) {
        if (shakeKey > 0) {
            repeat(3) {
                offset.animateTo(14f, tween(45))
                offset.animateTo(-14f, tween(45))
            }
            offset.animateTo(0f, tween(45))
        }
    }

    val shape = RoundedCornerShape(32.dp)
    val base = Color(item.background)
    val borderColor = when (state) {
        OptionState.CORRECT -> CorrectGreen
        OptionState.WRONG -> WrongRed.copy(alpha = 0.5f)
        OptionState.IDLE -> Color.Transparent
    }

    BoxWithConstraints(
        modifier = modifier
            .aspectRatio(1f)
            .graphicsLayer {
                translationX = offset.value.dp.toPx()
                alpha = if (state == OptionState.WRONG) 0.45f else 1f
                val s = if (state == OptionState.CORRECT) 1.06f else 1f
                scaleX = s
                scaleY = s
            }
            .bouncyClickable(enabled = state != OptionState.WRONG, onClick = onClick)
            .shadow(10.dp, shape, ambientColor = base.darken(0.4f), spotColor = base.darken(0.4f))
            .clip(shape)
            .background(Brush.verticalGradient(listOf(base.lighten(0.55f), base)))
            .border(4.dp, Color.White, shape)
            .border(6.dp, borderColor, shape)
            .semantics { contentDescription = item.wordEn },
        contentAlignment = Alignment.Center
    ) {
        ItemGlyph(item = item, size = maxWidth * 0.75f, compact = true)
    }
}

@Preview(showBackground = true)
@Composable
private fun OptionTilePreview() {
    KidsLearnTheme {
        OptionTile(
            item = ContentRepositoryImpl().items(Category.SHAPES)[4],
            state = OptionState.CORRECT,
            shakeKey = 0,
            onClick = {},
            modifier = Modifier.width(160.dp)
        )
    }
}
