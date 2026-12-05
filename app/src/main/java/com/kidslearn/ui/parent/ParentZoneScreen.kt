package com.kidslearn.ui.parent

import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import com.kidslearn.ui.components.SkyThemes
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kidslearn.domain.model.AppLanguage
import com.kidslearn.domain.model.AppSettings
import com.kidslearn.ui.components.EmojiButton
import com.kidslearn.ui.theme.Ink
import com.kidslearn.ui.theme.KidsLearnTheme
import com.kidslearn.ui.theme.WrongRed

@Composable
fun ParentZoneScreen(
    onBack: () -> Unit,
    viewModel: ParentZoneViewModel = hiltViewModel()
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val stars by viewModel.stars.collectAsStateWithLifecycle()
    val voiceMissing by viewModel.voiceMissing.collectAsStateWithLifecycle()
    val context = LocalContext.current

    ParentZoneContent(
        settings = settings,
        stars = stars,
        voiceMissing = voiceMissing,
        onBack = onBack,
        onLanguage = viewModel::setLanguage,
        onSound = viewModel::setSoundOn,
        onSpeechRate = viewModel::setSpeechRate,
        onDailyLimit = viewModel::setDailyLimit,
        onReset = viewModel::resetProgress,
        onOpenTtsSettings = {
            val intent = Intent("com.android.settings.TTS_SETTINGS").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            try {
                context.startActivity(intent)
            } catch (e: ActivityNotFoundException) {
                context.startActivity(
                    Intent(android.provider.Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            }
        }
    )
}

private val LIMIT_OPTIONS = listOf(0, 15, 30, 45, 60)
private const val LANGUAGES_PER_ROW = 3

@Composable
fun ParentZoneContent(
    settings: AppSettings,
    stars: Int,
    voiceMissing: Boolean,
    onBack: () -> Unit,
    onLanguage: (AppLanguage) -> Unit,
    onSound: (Boolean) -> Unit,
    onSpeechRate: (Float) -> Unit,
    onDailyLimit: (Int) -> Unit,
    onReset: () -> Unit,
    onOpenTtsSettings: () -> Unit
) {
    var confirmReset by rememberSaveable { mutableStateOf(false) }
    // Local slider value so dragging is smooth; persisted on release.
    var rate by remember(settings.speechRate) { mutableFloatStateOf(settings.speechRate) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(SkyThemes.Meadow))
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            EmojiButton(emoji = "🏠", contentDescription = "Back to app", onClick = onBack)
            Spacer(Modifier.width(16.dp))
            Text("Parent Zone", style = MaterialTheme.typography.headlineLarge, color = Ink)
        }

        Section("Language") {
            AppLanguage.entries.chunked(LANGUAGES_PER_ROW).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { language ->
                        ChoiceButton(language.nativeName, settings.language == language, Modifier.weight(1f)) {
                            onLanguage(language)
                        }
                    }
                    repeat(LANGUAGES_PER_ROW - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
            if (voiceMissing) {
                Text(
                    "⚠️ This phone has no ${settings.language.nativeName} voice yet, so the app speaks English. " +
                        "Text on screen still uses ${settings.language.nativeName}.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = WrongRed
                )
            }
            TextButton(onClick = onOpenTtsSettings) {
                Text("Install voices: Text-to-speech settings › Google › Install voice data")
            }
        }

        Section("Sound") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Voice & sound effects", style = MaterialTheme.typography.bodyLarge)
                Switch(checked = settings.soundOn, onCheckedChange = onSound)
            }
            Text("Speech speed: ${"%.1f".format(rate)}x", style = MaterialTheme.typography.bodyLarge)
            Slider(
                value = rate,
                onValueChange = { rate = it },
                onValueChangeFinished = { onSpeechRate(rate) },
                valueRange = 0.5f..1.2f,
                steps = 6
            )
        }

        Section("Daily play time") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LIMIT_OPTIONS.forEach { minutes ->
                    ChoiceButton(
                        label = if (minutes == 0) "Off" else "$minutes",
                        selected = settings.dailyLimitMinutes == minutes,
                        modifier = Modifier.weight(1f)
                    ) { onDailyLimit(minutes) }
                }
            }
            Text(
                "Played today: ${settings.playedSecondsToday / 60} min" +
                    if (settings.dailyLimitMinutes > 0) " of ${settings.dailyLimitMinutes} min" else "",
                style = MaterialTheme.typography.bodyLarge
            )
        }

        Section("Progress") {
            Text("Stars earned: ⭐ $stars", style = MaterialTheme.typography.bodyLarge)
            Button(
                onClick = { confirmReset = true },
                colors = ButtonDefaults.buttonColors(containerColor = WrongRed),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
            ) { Text("Reset progress") }
        }

        Text(
            "No ads · No internet · No personal data collected",
            style = MaterialTheme.typography.bodyMedium,
            color = Ink.copy(alpha = 0.6f)
        )
        Spacer(Modifier.height(24.dp))
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("Reset progress?") },
            text = { Text("All stars, badges and today's play time will be cleared.") },
            confirmButton = {
                Button(onClick = {
                    confirmReset = false
                    onReset()
                }) { Text("Reset") }
            },
            dismissButton = { TextButton(onClick = { confirmReset = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge, color = Ink)
            content()
        }
    }
}

@Composable
private fun ChoiceButton(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val m = modifier.heightIn(min = 56.dp)
    if (selected) {
        Button(onClick = onClick, modifier = m, contentPadding = ButtonDefaults.TextButtonContentPadding) {
            Text(label, maxLines = 1)
        }
    } else {
        OutlinedButton(onClick = onClick, modifier = m, contentPadding = ButtonDefaults.TextButtonContentPadding) {
            Text(label, maxLines = 1)
        }
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 1000)
@Composable
private fun ParentZonePreview() {
    KidsLearnTheme {
        ParentZoneContent(
            settings = AppSettings(language = AppLanguage.TAMIL, dailyLimitMinutes = 30, playedSecondsToday = 720),
            stars = 42,
            voiceMissing = true,
            onBack = {},
            onLanguage = {},
            onSound = {},
            onSpeechRate = {},
            onDailyLimit = {},
            onReset = {},
            onOpenTtsSettings = {}
        )
    }
}
