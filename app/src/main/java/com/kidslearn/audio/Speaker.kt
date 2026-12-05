package com.kidslearn.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import com.kidslearn.domain.model.AppLanguage
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Offline voice using the device TextToSpeech engine.
 *
 * Callers pass a lambda `(AppLanguage) -> String` instead of a fixed string: if the phone has no
 * voice for the chosen language, the Speaker asks for the English text instead of reading
 * Tamil/Bengali/etc. script with an English voice.
 */
@Singleton
class Speaker @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private var tts: TextToSpeech? = null
    private var ready = false
    private var pending: ((AppLanguage) -> String)? = null

    private var language = AppLanguage.ENGLISH
    private var rate = DEFAULT_RATE
    private var enabled = true

    /** Language the engine actually speaks right now (falls back to English). */
    private var voiceLanguage = AppLanguage.ENGLISH

    private val _voiceMissing = MutableStateFlow(false)
    /** True when the selected language has no installed voice on this device. */
    val voiceMissing: StateFlow<Boolean> = _voiceMissing.asStateFlow()

    fun configure(language: AppLanguage, rate: Float, enabled: Boolean) {
        this.language = language
        this.rate = rate
        this.enabled = enabled
        if (!enabled) stop()
        if (ready) applyConfig() else obtain()
    }

    fun say(text: (AppLanguage) -> String) {
        if (!enabled) return
        val engine = obtain()
        if (ready) {
            val phrase = text(voiceLanguage)
            if (phrase.isNotBlank()) engine.speak(phrase, TextToSpeech.QUEUE_FLUSH, null, UTTERANCE_ID)
        } else {
            pending = text
        }
    }

    fun stop() {
        tts?.stop()
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        ready = false
        pending = null
    }

    private fun obtain(): TextToSpeech {
        tts?.let { return it }
        val engine = TextToSpeech(context.applicationContext) { status -> onInit(status) }
        tts = engine
        return engine
    }

    private fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS) return
        ready = true
        applyConfig()
        val queued = pending
        pending = null
        if (queued != null) say(queued)
    }

    private fun applyConfig() {
        val engine = tts ?: return
        val wanted = Locale.forLanguageTag(language.ttsTag)
        voiceLanguage = if (engine.setLanguage(wanted) >= TextToSpeech.LANG_AVAILABLE) {
            language
        } else {
            if (engine.setLanguage(Locale.forLanguageTag(AppLanguage.ENGLISH.ttsTag)) < TextToSpeech.LANG_AVAILABLE) {
                engine.setLanguage(Locale.US)
            }
            AppLanguage.ENGLISH
        }
        _voiceMissing.value = voiceLanguage != language
        engine.setSpeechRate(rate)
        engine.setPitch(PITCH)
    }

    private companion object {
        const val UTTERANCE_ID = "kids_learn"
        const val DEFAULT_RATE = 0.8f
        const val PITCH = 1.2f
    }
}
