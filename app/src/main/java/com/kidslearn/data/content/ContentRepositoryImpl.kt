package com.kidslearn.data.content

import com.kidslearn.domain.model.Category
import com.kidslearn.domain.model.ItemVisual
import com.kidslearn.domain.model.LearningItem
import com.kidslearn.domain.model.ShapeType
import com.kidslearn.domain.repository.ContentRepository
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Language-neutral content (visuals + English word). Translations live in assets/lang/<code>.json
 * keyed by LearningItem.key, e.g. "animals.cat".
 */
@Singleton
class ContentRepositoryImpl @Inject constructor() : ContentRepository {

    private val cache = mutableMapOf<Category, List<LearningItem>>()

    override fun items(category: Category): List<LearningItem> =
        cache.getOrPut(category) {
            when (category) {
                Category.ALPHABET -> alphabet()
                Category.NUMBERS -> numbers()
                Category.COLORS -> colors()
                Category.SHAPES -> shapes()
                Category.ANIMALS -> animals()
            }
        }

    private fun bg(index: Int) = PASTELS[index % PASTELS.size]

    private fun alphabet(): List<LearningItem> = listOf(
        Triple("apple", "Apple", "🍎"), Triple("ball", "Ball", "⚽"), Triple("cat", "Cat", "🐱"),
        Triple("dog", "Dog", "🐶"), Triple("elephant", "Elephant", "🐘"), Triple("fish", "Fish", "🐟"),
        Triple("grapes", "Grapes", "🍇"), Triple("hat", "Hat", "🎩"), Triple("icecream", "Ice cream", "🍦"),
        Triple("juice", "Juice", "🧃"), Triple("key", "Key", "🔑"), Triple("lion", "Lion", "🦁"),
        Triple("monkey", "Monkey", "🐒"), Triple("nose", "Nose", "👃"), Triple("orange", "Orange", "🍊"),
        Triple("pencil", "Pencil", "✏️"), Triple("queen", "Queen", "👸"), Triple("rabbit", "Rabbit", "🐰"),
        Triple("sun", "Sun", "☀️"), Triple("tiger", "Tiger", "🐯"), Triple("umbrella", "Umbrella", "☂️"),
        Triple("violin", "Violin", "🎻"), Triple("watch", "Watch", "⌚"), Triple("xmastree", "X-mas tree", "🎄"),
        Triple("yellow", "Yellow", "💛"), Triple("zebra", "Zebra", "🦓")
    ).mapIndexed { i, (slug, word, emoji) ->
        val letter = 'A' + i
        LearningItem(letter.toString(), slug, Category.ALPHABET, ItemVisual.Letter(letter, emoji), word, bg(i))
    }

    private fun numbers(): List<LearningItem> {
        val en = listOf(
            "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine", "Ten",
            "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen", "Seventeen",
            "Eighteen", "Nineteen", "Twenty"
        )
        val objects = listOf("🍎", "⭐", "🎈", "🐥", "🌸")
        return (1..20).map { n ->
            LearningItem(
                n.toString(), n.toString(), Category.NUMBERS,
                ItemVisual.Count(n, objects[(n - 1) % objects.size]), en[n - 1], bg(n)
            )
        }
    }

    private fun colors(): List<LearningItem> = listOf(
        "Red" to 0xFFF44336, "Blue" to 0xFF2196F3, "Green" to 0xFF4CAF50, "Yellow" to 0xFFFFEB3B,
        "Orange" to 0xFFFF9800, "Purple" to 0xFF9C27B0, "Pink" to 0xFFF06292, "Brown" to 0xFF795548,
        "Black" to 0xFF212121, "White" to 0xFFFFFFFF
    ).mapIndexed { i, (en, argb) ->
        val slug = en.lowercase()
        LearningItem(slug, slug, Category.COLORS, ItemVisual.Swatch(argb), en, bg(i))
    }

    private fun shapes(): List<LearningItem> = listOf(
        ShapeType.CIRCLE to "Circle", ShapeType.SQUARE to "Square", ShapeType.TRIANGLE to "Triangle",
        ShapeType.RECTANGLE to "Rectangle", ShapeType.STAR to "Star", ShapeType.HEART to "Heart",
        ShapeType.OVAL to "Oval", ShapeType.DIAMOND to "Diamond"
    ).mapIndexed { i, (type, en) ->
        val slug = type.name.lowercase()
        LearningItem(slug, slug, Category.SHAPES, ItemVisual.Shape(type, SHAPE_COLORS[i % SHAPE_COLORS.size]), en, bg(i + 2))
    }

    private fun animals(): List<LearningItem> = listOf(
        "Cat" to "🐱", "Dog" to "🐶", "Cow" to "🐮", "Lion" to "🦁", "Elephant" to "🐘", "Monkey" to "🐒",
        "Duck" to "🦆", "Horse" to "🐴", "Pig" to "🐷", "Sheep" to "🐑", "Frog" to "🐸", "Chicken" to "🐔"
    ).mapIndexed { i, (en, emoji) ->
        val slug = en.lowercase()
        LearningItem(slug, slug, Category.ANIMALS, ItemVisual.Picture(emoji), en, bg(i + 1))
    }

    private companion object {
        val PASTELS = listOf(
            0xFFFFCDD2, 0xFFC8E6C9, 0xFFBBDEFB, 0xFFFFF9C4,
            0xFFE1BEE7, 0xFFFFE0B2, 0xFFB2EBF2, 0xFFF8BBD0
        )
        val SHAPE_COLORS = listOf(
            0xFFF44336, 0xFF2196F3, 0xFF4CAF50, 0xFFFF9800,
            0xFFFFC107, 0xFFE91E63, 0xFF9C27B0, 0xFF00BCD4
        )
    }
}
