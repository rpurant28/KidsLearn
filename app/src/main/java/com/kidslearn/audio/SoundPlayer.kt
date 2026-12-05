package com.kidslearn.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import androidx.annotation.RawRes
import com.kidslearn.R
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

enum class Sfx(@RawRes val res: Int) {
    CORRECT(R.raw.sfx_correct),
    WRONG(R.raw.sfx_wrong),
    POP(R.raw.sfx_pop),
    STAR(R.raw.sfx_star)
}

/** Short sound effects via SoundPool (low latency, preloaded). */
@Singleton
class SoundPlayer @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private var pool: SoundPool? = null
    private val soundIds = mutableMapOf<Sfx, Int>()
    private val loaded = mutableSetOf<Int>()

    var enabled: Boolean = true

    fun preload() {
        obtain()
    }

    fun play(sfx: Sfx) {
        if (!enabled) return
        val sp = obtain()
        val id = soundIds[sfx] ?: return
        if (id in loaded) sp.play(id, VOLUME, VOLUME, 1, 0, 1f)
    }

    fun release() {
        pool?.release()
        pool = null
        soundIds.clear()
        loaded.clear()
    }

    private fun obtain(): SoundPool {
        pool?.let { return it }
        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        val sp = SoundPool.Builder()
            .setMaxStreams(MAX_STREAMS)
            .setAudioAttributes(attributes)
            .build()
        sp.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0) loaded += sampleId
        }
        Sfx.entries.forEach { soundIds[it] = sp.load(context, it.res, 1) }
        pool = sp
        return sp
    }

    private companion object {
        const val MAX_STREAMS = 4
        const val VOLUME = 0.9f
    }
}
