package com.kidslearn.ui.learn

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.kidslearn.audio.Sfx
import com.kidslearn.audio.SoundPlayer
import com.kidslearn.audio.Speaker
import com.kidslearn.domain.l10n.Texts
import com.kidslearn.domain.model.Category
import com.kidslearn.domain.model.LearningItem
import com.kidslearn.domain.repository.ContentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class LearnViewModel @Inject constructor(
    savedState: SavedStateHandle,
    content: ContentRepository,
    private val texts: Texts,
    private val speaker: Speaker,
    private val sound: SoundPlayer
) : ViewModel() {

    val category: Category = savedState.get<String>(ARG_CATEGORY)
        ?.let { runCatching { Category.valueOf(it) }.getOrNull() }
        ?: Category.ALPHABET

    val items: List<LearningItem> = content.items(category)

    fun onPageShown(index: Int) {
        val item = items.getOrNull(index) ?: return
        speaker.say { texts.speech(it, item) }
    }

    fun onCardTap(index: Int) {
        sound.play(Sfx.POP)
        onPageShown(index)
    }

    companion object {
        const val ARG_CATEGORY = "category"
    }
}
