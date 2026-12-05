package com.kidslearn.data.prefs

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.kidslearn.domain.model.AppLanguage
import com.kidslearn.domain.model.AppSettings
import com.kidslearn.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.io.IOException
import java.util.TimeZone
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProgressRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : ProgressRepository {

    private object Keys {
        val STARS = intPreferencesKey("stars")
        val LANGUAGE = stringPreferencesKey("language")
        val SOUND_ON = booleanPreferencesKey("sound_on")
        val SPEECH_RATE = floatPreferencesKey("speech_rate")
        val DAILY_LIMIT = intPreferencesKey("daily_limit_minutes")
        val PLAYED_SECONDS = intPreferencesKey("played_seconds")
        val PLAY_DAY = longPreferencesKey("play_day")
    }

    private val prefs: Flow<Preferences> = dataStore.data.catch { e ->
        if (e is IOException) emit(emptyPreferences()) else throw e
    }

    override val stars: Flow<Int> = prefs.map { it[Keys.STARS] ?: 0 }.distinctUntilChanged()

    override val settings: Flow<AppSettings> = prefs.map { p ->
        AppSettings(
            language = p[Keys.LANGUAGE]
                ?.let { runCatching { AppLanguage.valueOf(it) }.getOrNull() }
                ?: AppLanguage.ENGLISH,
            soundOn = p[Keys.SOUND_ON] ?: true,
            speechRate = p[Keys.SPEECH_RATE] ?: DEFAULT_RATE,
            dailyLimitMinutes = p[Keys.DAILY_LIMIT] ?: 0,
            playedSecondsToday = if (p[Keys.PLAY_DAY] == today()) p[Keys.PLAYED_SECONDS] ?: 0 else 0
        )
    }.distinctUntilChanged()

    override suspend fun addStars(count: Int) {
        dataStore.edit { it[Keys.STARS] = (it[Keys.STARS] ?: 0) + count }
    }

    override suspend fun addPlayTime(seconds: Int) {
        dataStore.edit {
            val today = today()
            if (it[Keys.PLAY_DAY] != today) {
                it[Keys.PLAY_DAY] = today
                it[Keys.PLAYED_SECONDS] = seconds
            } else {
                it[Keys.PLAYED_SECONDS] = (it[Keys.PLAYED_SECONDS] ?: 0) + seconds
            }
        }
    }

    override suspend fun setLanguage(language: AppLanguage) {
        dataStore.edit { it[Keys.LANGUAGE] = language.name }
    }

    override suspend fun setSoundOn(enabled: Boolean) {
        dataStore.edit { it[Keys.SOUND_ON] = enabled }
    }

    override suspend fun setSpeechRate(rate: Float) {
        dataStore.edit { it[Keys.SPEECH_RATE] = rate.coerceIn(0.5f, 1.2f) }
    }

    override suspend fun setDailyLimit(minutes: Int) {
        dataStore.edit { it[Keys.DAILY_LIMIT] = minutes.coerceAtLeast(0) }
    }

    override suspend fun resetProgress() {
        dataStore.edit {
            it.remove(Keys.STARS)
            it.remove(Keys.PLAYED_SECONDS)
            it.remove(Keys.PLAY_DAY)
        }
    }

    /** Local calendar day number; avoids java.time so it works on API 24 without desugaring. */
    private fun today(): Long {
        val now = System.currentTimeMillis()
        return (now + TimeZone.getDefault().getOffset(now)) / DAY_MS
    }

    private companion object {
        const val DEFAULT_RATE = 0.8f
        const val DAY_MS = 86_400_000L
    }
}
