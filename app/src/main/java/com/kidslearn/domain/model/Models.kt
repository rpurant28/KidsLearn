package com.kidslearn.domain.model

/** Supported languages. [ttsTag] is the BCP-47 tag used for the TextToSpeech voice. */
enum class AppLanguage(val code: String, val nativeName: String, val ttsTag: String) {
    ENGLISH("en", "English", "en-IN"),
    HINDI("hi", "हिंदी", "hi-IN"),
    MARATHI("mr", "मराठी", "mr-IN"),
    BENGALI("bn", "বাংলা", "bn-IN"),
    GUJARATI("gu", "ગુજરાતી", "gu-IN"),
    PUNJABI("pa", "ਪੰਜਾਬੀ", "pa-IN"),
    ODIA("or", "ଓଡ଼ିଆ", "or-IN"),
    URDU("ur", "اردو", "ur-IN"),
    TAMIL("ta", "தமிழ்", "ta-IN"),
    TELUGU("te", "తెలుగు", "te-IN"),
    KANNADA("kn", "ಕನ್ನಡ", "kn-IN"),
    MALAYALAM("ml", "മലയാളം", "ml-IN")
}

enum class Category(val emoji: String, val color: Long) {
    ALPHABET("🔤", 0xFFFF8A80),
    NUMBERS("🔢", 0xFF82B1FF),
    COLORS("🎨", 0xFFFFD180),
    SHAPES("🔷", 0xFFB9F6CA),
    ANIMALS("🦁", 0xFFEA80FC);

    /** Prefix for item keys and UI keys, e.g. "alphabet" → "alphabet.apple", "cat_alphabet". */
    val key: String get() = name.lowercase()
}

enum class ShapeType { CIRCLE, SQUARE, TRIANGLE, RECTANGLE, STAR, HEART, OVAL, DIAMOND }

/** How an item is drawn. Colors are ARGB longs so the domain layer stays UI-free. */
sealed interface ItemVisual {
    data class Letter(val upper: Char, val emoji: String) : ItemVisual
    data class Count(val number: Int, val emoji: String) : ItemVisual
    data class Swatch(val argb: Long) : ItemVisual
    data class Shape(val type: ShapeType, val argb: Long) : ItemVisual
    data class Picture(val emoji: String) : ItemVisual
}

/**
 * Language-neutral learning item. Words in other languages come from language packs via [key].
 * @param id what the child sees/hears as the symbol: "A", "5", "red", "circle", "cat"
 * @param slug stable identifier inside the category, e.g. "apple"
 */
data class LearningItem(
    val id: String,
    val slug: String,
    val category: Category,
    val visual: ItemVisual,
    val wordEn: String,
    val background: Long
) {
    val key: String get() = "${category.key}.$slug"
}

data class QuizQuestion(
    val target: LearningItem,
    val options: List<LearningItem>
)

/** All text for one language. Missing entries fall back to English. */
data class LanguagePack(
    val language: AppLanguage,
    val ui: Map<String, String>,
    val praise: List<String>,
    val words: Map<String, String>,
    val sounds: Map<String, String>
)

data class AppSettings(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val soundOn: Boolean = true,
    val speechRate: Float = 0.8f,
    val dailyLimitMinutes: Int = 0,
    val playedSecondsToday: Int = 0
) {
    val isTimeUp: Boolean
        get() = dailyLimitMinutes > 0 && playedSecondsToday >= dailyLimitMinutes * 60
}
