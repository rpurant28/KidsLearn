package com.kidslearn.ui.quiz

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kidslearn.audio.Sfx
import com.kidslearn.audio.SoundPlayer
import com.kidslearn.audio.Speaker
import com.kidslearn.domain.l10n.Texts
import com.kidslearn.domain.model.LearningItem
import com.kidslearn.domain.model.QuizQuestion
import com.kidslearn.domain.repository.ProgressRepository
import com.kidslearn.domain.usecase.GenerateQuizUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class QuizUiState(
    val question: QuizQuestion,
    val index: Int = 0,
    val total: Int = 10,
    val wrongIds: Set<String> = emptySet(),
    val lastWrongId: String? = null,
    val shakeTick: Int = 0,
    val correctId: String? = null,
    val starsEarned: Int = 0,
    val confettiKey: Int = 0,
    val finished: Boolean = false
)

@HiltViewModel
class QuizViewModel @Inject constructor(
    private val generateQuiz: GenerateQuizUseCase,
    private val progress: ProgressRepository,
    private val texts: Texts,
    private val speaker: Speaker,
    private val sound: SoundPlayer
) : ViewModel() {

    private var questions: List<QuizQuestion> = generateQuiz(QUESTIONS)
    private val _state = MutableStateFlow(QuizUiState(question = questions.first(), total = questions.size))
    val state: StateFlow<QuizUiState> = _state.asStateFlow()

    private var advanceJob: Job? = null

    init {
        askCurrent()
    }

    fun repeatPrompt() = askCurrent()

    fun onPick(item: LearningItem) {
        val s = _state.value
        if (s.finished || s.correctId != null || item.id in s.wrongIds) return

        if (item.id == s.question.target.id) {
            val firstTry = s.wrongIds.isEmpty()
            sound.play(Sfx.CORRECT)
            speaker.say { texts.praise(it) }
            _state.update {
                it.copy(
                    correctId = item.id,
                    starsEarned = it.starsEarned + if (firstTry) 1 else 0,
                    confettiKey = it.confettiKey + 1
                )
            }
            if (firstTry) viewModelScope.launch { progress.addStars(1) }
            advanceJob = viewModelScope.launch {
                delay(NEXT_DELAY_MS)
                next()
            }
        } else {
            sound.play(Sfx.WRONG)
            speaker.say { texts.ui(it, "try_again") }
            _state.update {
                it.copy(wrongIds = it.wrongIds + item.id, lastWrongId = item.id, shakeTick = it.shakeTick + 1)
            }
        }
    }

    fun playAgain() {
        advanceJob?.cancel()
        questions = generateQuiz(QUESTIONS)
        _state.value = QuizUiState(question = questions.first(), total = questions.size)
        askCurrent()
    }

    private fun next() {
        val nextIndex = _state.value.index + 1
        if (nextIndex >= questions.size) {
            _state.update { it.copy(finished = true) }
            val stars = _state.value.starsEarned
            sound.play(Sfx.STAR)
            speaker.say { texts.ui(it, "result", "n" to stars.toString()) }
        } else {
            _state.update {
                it.copy(
                    question = questions[nextIndex],
                    index = nextIndex,
                    wrongIds = emptySet(),
                    lastWrongId = null,
                    correctId = null
                )
            }
            askCurrent()
        }
    }

    private fun askCurrent() {
        val q = _state.value.question
        speaker.say { texts.prompt(it, q.target) }
    }


    private companion object {
        const val QUESTIONS = 10
        const val NEXT_DELAY_MS = 1_800L
    }
}
