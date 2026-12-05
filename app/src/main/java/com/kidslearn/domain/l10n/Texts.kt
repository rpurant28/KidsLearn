package com.kidslearn.domain.l10n

import com.kidslearn.domain.model.AppLanguage
import com.kidslearn.domain.model.Category
import com.kidslearn.domain.model.LanguagePack
import com.kidslearn.domain.model.LearningItem
import com.kidslearn.domain.repository.LocalizationRepository
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Builds every display/speech string from language packs.
 * Placeholders: {letter} {n} {word} {lower} {en} {sound}.
 */
@Singleton
class Texts @Inject constructor(
    private val repository: LocalizationRepository
) {
    private fun pack(language: AppLanguage): LanguagePack = repository.pack(language)
    private val english: LanguagePack get() = repository.pack(AppLanguage.ENGLISH)

    fun ui(language: AppLanguage, key: String, vararg args: Pair<String, String>): String =
        fill(raw(language, key) ?: key, args.toMap())

    /** Optional "say_<key>" override for speech, e.g. "123" is spoken as "Numbers". */
    fun spoken(language: AppLanguage, key: String): String =
        pack(language).ui["say_$key"] ?: pack(language).ui[key]
            ?: english.ui["say_$key"] ?: english.ui[key] ?: key

    fun category(language: AppLanguage, category: Category): String = ui(language, "cat_${category.key}")

    fun praise(language: AppLanguage): String =
        pack(language).praise.ifEmpty { english.praise }.random()

    fun word(language: AppLanguage, item: LearningItem): String =
        pack(language).words[item.key] ?: item.wordEn

    fun speech(language: AppLanguage, item: LearningItem): String =
        fill(raw(language, "t_${item.category.key}") ?: "{word}", itemArgs(language, item))

    fun prompt(language: AppLanguage, item: LearningItem): String =
        fill(raw(language, "q_${item.category.key}") ?: "{word}", itemArgs(language, item))

    private fun raw(language: AppLanguage, key: String): String? =
        pack(language).ui[key] ?: english.ui[key]

    private fun itemArgs(language: AppLanguage, item: LearningItem): Map<String, String> {
        val word = word(language, item)
        return mapOf(
            "letter" to item.id,
            "n" to item.id,
            "word" to word,
            "lower" to word.lowercase(),
            "en" to item.wordEn,
            "sound" to (pack(language).sounds[item.slug] ?: english.sounds[item.slug].orEmpty())
        )
    }

    private fun fill(template: String, args: Map<String, String>): String =
        args.entries.fold(template) { acc, (k, v) -> acc.replace("{$k}", v) }
}
