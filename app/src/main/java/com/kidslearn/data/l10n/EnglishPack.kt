package com.kidslearn.data.l10n

import com.kidslearn.domain.model.AppLanguage
import com.kidslearn.domain.model.LanguagePack
import com.kidslearn.domain.repository.LocalizationRepository

/** English is built in (source of truth for keys); other languages live in assets/lang/<code>.json. */
val EnglishPack = LanguagePack(
    language = AppLanguage.ENGLISH,
    ui = mapOf(
        "home_title" to "Let's Learn! 🌈",
        "greet" to "Let's learn and play!",
        "cat_alphabet" to "ABC",
        "say_cat_alphabet" to "A B C",
        "cat_numbers" to "123",
        "say_cat_numbers" to "Numbers",
        "cat_colors" to "Colors",
        "cat_shapes" to "Shapes",
        "cat_animals" to "Animals",
        "tile_quiz" to "Quiz",
        "tile_trace" to "Trace",
        "try_again" to "Try again!",
        "well_done" to "Well done!",
        "result" to "You got {n} stars! Well done!",
        "trace_title" to "Trace {letter}",
        "trace_say" to "Trace the letter {letter}",
        "trace_done" to "Well done! You wrote {letter}",
        "time_up_title" to "Time to rest!",
        "time_up_sub" to "Let's play again tomorrow",
        "t_alphabet" to "{letter} for {word}",
        "t_numbers" to "{word}",
        "t_colors" to "{word}",
        "t_shapes" to "This is a {lower}",
        "t_animals" to "{word}. The {lower} says {sound}!",
        "q_alphabet" to "Find the letter {letter}",
        "q_numbers" to "Tap number {n}",
        "q_colors" to "Which one is {lower}?",
        "q_shapes" to "Find the {lower}",
        "q_animals" to "Where is the {lower}?"
    ),
    praise = listOf("Great job!", "Well done!", "Super!", "You are a star!"),
    words = emptyMap(), // English words come from LearningItem.wordEn
    sounds = mapOf(
        "cat" to "meow meow", "dog" to "woof woof", "cow" to "moo", "lion" to "roar",
        "elephant" to "pawoo", "monkey" to "ooh ooh aah aah", "duck" to "quack quack",
        "horse" to "neigh", "pig" to "oink oink", "sheep" to "baa baa",
        "frog" to "ribbit", "chicken" to "cluck cluck"
    )
)

/** Used for Compose previews and as a safe default when no repository is available. */
object EnglishOnlyLocalization : LocalizationRepository {
    override fun pack(language: AppLanguage): LanguagePack = EnglishPack
}
