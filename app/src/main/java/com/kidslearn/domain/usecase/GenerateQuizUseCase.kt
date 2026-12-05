package com.kidslearn.domain.usecase

import com.kidslearn.domain.model.Category
import com.kidslearn.domain.model.LearningItem
import com.kidslearn.domain.model.QuizQuestion
import com.kidslearn.domain.repository.ContentRepository
import javax.inject.Inject
import kotlin.random.Random

class GenerateQuizUseCase @Inject constructor(
    private val content: ContentRepository
) {
    operator fun invoke(count: Int = 10, random: Random = Random.Default): List<QuizQuestion> {
        val categories = Category.entries
        val order = List(count) { categories[it % categories.size] }.shuffled(random)
        var lastTargetId: String? = null
        return order.map { category ->
            val pool = content.items(category)
            var options: List<LearningItem>
            var target: LearningItem
            do {
                options = pool.shuffled(random).take(OPTIONS)
                target = options.random(random)
            } while (target.key == lastTargetId && pool.size > 1)
            lastTargetId = target.key
            QuizQuestion(target, options)
        }
    }

    private companion object {
        const val OPTIONS = 4
    }
}
