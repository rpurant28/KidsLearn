package com.kidslearn.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kidslearn.audio.Sfx
import com.kidslearn.audio.SoundPlayer
import com.kidslearn.audio.Speaker
import com.kidslearn.domain.l10n.Texts
import com.kidslearn.domain.repository.ProgressRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    progress: ProgressRepository,
    private val texts: Texts,
    private val speaker: Speaker,
    private val sound: SoundPlayer
) : ViewModel() {

    val stars: StateFlow<Int> = progress.stars
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    fun greet() = speaker.say { texts.ui(it, "greet") }

    fun onTileTap(tile: HomeTile) {
        sound.play(Sfx.POP)
        speaker.say { texts.spoken(it, tile.titleKey) }
    }
}
