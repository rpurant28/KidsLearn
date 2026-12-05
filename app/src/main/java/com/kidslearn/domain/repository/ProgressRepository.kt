package com.kidslearn.domain.repository

import com.kidslearn.domain.model.AppLanguage
import com.kidslearn.domain.model.AppSettings
import kotlinx.coroutines.flow.Flow

interface ProgressRepository {
    val stars: Flow<Int>
    val settings: Flow<AppSettings>

    suspend fun addStars(count: Int)
    suspend fun addPlayTime(seconds: Int)
    suspend fun setLanguage(language: AppLanguage)
    suspend fun setSoundOn(enabled: Boolean)
    suspend fun setSpeechRate(rate: Float)
    suspend fun setDailyLimit(minutes: Int)
    suspend fun resetProgress()
}
