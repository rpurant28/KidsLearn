package com.kidslearn.data.l10n

import android.content.Context
import com.kidslearn.domain.model.AppLanguage
import com.kidslearn.domain.model.LanguagePack
import com.kidslearn.domain.repository.LocalizationRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import org.json.JSONObject
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

/** Loads assets/lang/<code>.json lazily and caches it. Broken/missing files fall back to English. */
@Singleton
class LocalizationRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : LocalizationRepository {

    private val cache = ConcurrentHashMap<AppLanguage, LanguagePack>()

    override fun pack(language: AppLanguage): LanguagePack =
        if (language == AppLanguage.ENGLISH) EnglishPack
        else cache.getOrPut(language) { load(language) }

    private fun load(language: AppLanguage): LanguagePack = runCatching {
        val text = context.assets.open("lang/${language.code}.json")
            .bufferedReader(Charsets.UTF_8)
            .use { it.readText() }
        val json = JSONObject(text)
        LanguagePack(
            language = language,
            ui = json.optJSONObject("ui").toStringMap(),
            praise = json.optJSONArray("praise")?.let { arr -> List(arr.length()) { arr.getString(it) } }.orEmpty(),
            words = json.optJSONObject("words").toStringMap(),
            sounds = json.optJSONObject("sounds").toStringMap()
        )
    }.getOrElse { EnglishPack.copy(language = language) }

    private fun JSONObject?.toStringMap(): Map<String, String> {
        if (this == null) return emptyMap()
        val map = HashMap<String, String>(length())
        keys().forEach { k -> map[k] = getString(k) }
        return map
    }
}
