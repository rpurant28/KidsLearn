package com.kidslearn.ui.theme

import com.kidslearn.domain.l10n.Texts
import com.kidslearn.domain.model.AppLanguage
import com.kidslearn.domain.model.Category
import com.kidslearn.domain.model.LearningItem

/** [Texts] bound to one language, for use inside composables via [LocalTexts]. */
class UiTexts(private val texts: Texts, val language: AppLanguage) {
    fun ui(key: String, vararg args: Pair<String, String>): String = texts.ui(language, key, *args)
    fun category(category: Category): String = texts.category(language, category)
    fun word(item: LearningItem): String = texts.word(language, item)
    fun prompt(item: LearningItem): String = texts.prompt(language, item)
}
