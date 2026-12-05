package com.kidslearn.ui.parent

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kidslearn.audio.Speaker
import com.kidslearn.domain.model.AppLanguage
import com.kidslearn.domain.model.AppSettings
import com.kidslearn.domain.repository.ProgressRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ParentZoneViewModel @Inject constructor(
    private val progress: ProgressRepository,
    speaker: Speaker
) : ViewModel() {

    /** Selected language has no TTS voice installed → English voice is used. */
    val voiceMissing: StateFlow<Boolean> = speaker.voiceMissing

    val settings: StateFlow<AppSettings> = progress.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppSettings())

    val stars: StateFlow<Int> = progress.stars
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    fun setLanguage(language: AppLanguage) = persist { progress.setLanguage(language) }
    fun setSoundOn(on: Boolean) = persist { progress.setSoundOn(on) }
    fun setSpeechRate(rate: Float) = persist { progress.setSpeechRate(rate) }
    fun setDailyLimit(minutes: Int) = persist { progress.setDailyLimit(minutes) }
    fun resetProgress() = persist { progress.resetProgress() }

    private fun persist(block: suspend () -> Unit) {
        viewModelScope.launch { block() }
    }
}
