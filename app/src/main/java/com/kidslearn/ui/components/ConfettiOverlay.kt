package com.kidslearn.ui.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.kidslearn.R

/** Plays the confetti Lottie once each time [playKey] changes (0 = nothing). */
@Composable
fun ConfettiOverlay(playKey: Int, modifier: Modifier = Modifier) {
    if (playKey <= 0) return
    key(playKey) {
        val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.confetti))
        val progress by animateLottieCompositionAsState(composition = composition, iterations = 1)
        LottieAnimation(
            composition = composition,
            progress = { progress },
            contentScale = ContentScale.Crop,
            modifier = modifier.fillMaxSize()
        )
    }
}
