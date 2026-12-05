package com.kidslearn.ui.tracing

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kidslearn.audio.Sfx
import com.kidslearn.audio.SoundPlayer
import com.kidslearn.audio.Speaker
import com.kidslearn.domain.l10n.Texts
import com.kidslearn.domain.model.Category
import com.kidslearn.domain.model.LearningItem
import com.kidslearn.domain.repository.ContentRepository
import com.kidslearn.domain.repository.ProgressRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TracingUiState(
    val index: Int = 0,
    val total: Int = 26,
    val item: LearningItem,
    val resetKey: Int = 0,
    val completed: Boolean = false,
    val confettiKey: Int = 0
) {
    val letter: Char get() = item.id.first()
}

@HiltViewModel
class TracingViewModel @Inject constructor(
    content: ContentRepository,
    private val progress: ProgressRepository,
    private val texts: Texts,
    private val speaker: Speaker,
    private val sound: SoundPlayer
) : ViewModel() {

    private val letters = content.items(Category.ALPHABET)
    private val _state = MutableStateFlow(TracingUiState(item = letters.first(), total = letters.size))
    val state: StateFlow<TracingUiState> = _state.asStateFlow()

    init {
        announce()
    }

    fun announce() {
        val l = _state.value.letter.toString()
        speaker.say { texts.ui(it, "trace_say", "letter" to l) }
    }

    fun onComplete() {
        if (_state.value.completed) return
        val l = _state.value.letter.toString()
        sound.play(Sfx.CORRECT)
        speaker.say { texts.ui(it, "trace_done", "letter" to l) }
        _state.update { it.copy(completed = true, confettiKey = it.confettiKey + 1) }
        viewModelScope.launch { progress.addStars(1) }
    }

    fun clear() {
        sound.play(Sfx.POP)
        _state.update { it.copy(resetKey = it.resetKey + 1, completed = false) }
    }

    fun next() = goTo(_state.value.index + 1)

    fun previous() = goTo(_state.value.index - 1)

    private fun goTo(index: Int) {
        val i = index.coerceIn(0, letters.lastIndex)
        if (i == _state.value.index) return
        sound.play(Sfx.POP)
        _state.update { it.copy(index = i, item = letters[i], resetKey = it.resetKey + 1, completed = false) }
        announce()
    }

}
