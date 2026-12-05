package com.kidslearn

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.kidslearn.audio.SoundPlayer
import com.kidslearn.audio.Speaker
import com.kidslearn.ui.navigation.KidsApp
import com.kidslearn.ui.theme.KidsLearnTheme
import com.kidslearn.domain.l10n.Texts
import com.kidslearn.ui.theme.LocalTexts
import com.kidslearn.ui.theme.UiTexts
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var speaker: Speaker
    @Inject lateinit var soundPlayer: SoundPlayer
    @Inject lateinit var texts: Texts

    private val appViewModel: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        super.onCreate(savedInstanceState)
        splash.setKeepOnScreenCondition { !appViewModel.isReady.value }
        enableEdgeToEdge()

        // Count play time only while the app is actually in front of the child.
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                while (true) {
                    delay(TICK_SECONDS * 1_000L)
                    appViewModel.addPlayTime(TICK_SECONDS)
                }
            }
        }

        setContent {
            val settings by appViewModel.settings.collectAsStateWithLifecycle()
            KidsLearnTheme {
                val uiTexts = remember(settings.language) { UiTexts(texts, settings.language) }
                CompositionLocalProvider(LocalTexts provides uiTexts) {
                    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                        KidsApp(
                            timeUp = settings.isTimeUp,
                            onTimeUp = appViewModel::announceTimeUp,
                            onExitApp = { finish() }
                        )
                    }
                }
            }
        }
    }

    override fun onPause() {
        super.onPause()
        speaker.stop()
    }

    override fun onDestroy() {
        if (isFinishing) {
            speaker.shutdown()
            soundPlayer.release()
        }
        super.onDestroy()
    }

    private companion object {
        const val TICK_SECONDS = 15
    }
}
