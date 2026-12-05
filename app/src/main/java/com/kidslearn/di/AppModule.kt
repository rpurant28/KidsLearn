package com.kidslearn.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import com.kidslearn.data.content.ContentRepositoryImpl
import com.kidslearn.data.l10n.LocalizationRepositoryImpl
import com.kidslearn.data.prefs.ProgressRepositoryImpl
import com.kidslearn.domain.repository.ContentRepository
import com.kidslearn.domain.repository.LocalizationRepository
import com.kidslearn.domain.repository.ProgressRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

private val Context.kidsDataStore: DataStore<Preferences> by preferencesDataStore(name = "kids_progress")

@Module
@InstallIn(SingletonComponent::class)
object DataModule {
    @Provides
    @Singleton
    fun provideDataStore(@ApplicationContext context: Context): DataStore<Preferences> =
        context.kidsDataStore
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindContentRepository(impl: ContentRepositoryImpl): ContentRepository

    @Binds
    @Singleton
    abstract fun bindProgressRepository(impl: ProgressRepositoryImpl): ProgressRepository

    @Binds
    @Singleton
    abstract fun bindLocalizationRepository(impl: LocalizationRepositoryImpl): LocalizationRepository
}
