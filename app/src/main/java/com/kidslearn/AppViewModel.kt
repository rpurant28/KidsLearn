package com.kidslearn

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kidslearn.audio.SoundPlayer
import com.kidslearn.audio.Speaker
import com.kidslearn.domain.l10n.Texts
import com.kidslearn.domain.model.AppSettings
import com.kidslearn.domain.repository.ProgressRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Activity-scoped: applies settings to audio, tracks play time, drives the splash. */
@HiltViewModel
class AppViewModel @Inject constructor(
    private val progress: ProgressRepository,
    private val texts: Texts,
    private val speaker: Speaker,
    private val sound: SoundPlayer
) : ViewModel() {

    private val _isReady = MutableStateFlow(false)
    val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    val settings: StateFlow<AppSettings> = progress.settings
        .onEach { s ->
            speaker.configure(s.language, s.speechRate, s.soundOn)
            sound.enabled = s.soundOn
            _isReady.value = true
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())

    init {
        sound.preload()
    }

    fun addPlayTime(seconds: Int) {
        viewModelScope.launch { progress.addPlayTime(seconds) }
    }

    fun announceTimeUp() {
        speaker.say { texts.ui(it, "time_up_title") + " " + texts.ui(it, "time_up_sub") }
    }
}
