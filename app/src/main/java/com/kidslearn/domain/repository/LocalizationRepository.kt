package com.kidslearn.domain.repository

import com.kidslearn.domain.model.AppLanguage
import com.kidslearn.domain.model.LanguagePack

interface LocalizationRepository {
    fun pack(language: AppLanguage): LanguagePack
}
