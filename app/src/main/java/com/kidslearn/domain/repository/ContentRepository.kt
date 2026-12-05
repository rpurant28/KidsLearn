package com.kidslearn.domain.repository

import com.kidslearn.domain.model.Category
import com.kidslearn.domain.model.LearningItem

interface ContentRepository {
    fun items(category: Category): List<LearningItem>
}
