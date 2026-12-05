# Kids Learn 🌈

Offline Android learning app for ages 3–6: ABC, 123, Colors, Shapes, Animals, Quiz and letter tracing.
12 languages: English, हिंदी, मराठी, বাংলা, ગુજરાતી, ਪੰਜਾਬੀ, ଓଡ଼ିଆ, اردو, தமிழ், తెలుగు, ಕನ್ನಡ, മലയാളം.
No ads, no internet, no data collection.

## Run
1. Android Studio Ladybug (2024.2) or newer → **File › Open** → select this `KidsLearn` folder.
2. Let Gradle sync (downloads Gradle 8.9 + dependencies the first time).
3. Pick a device/emulator (API 24+) → **Run ▶**.
4. Voices: on the device, Settings › Text-to-speech › Google › Install voice data › pick the language.
   (Parent Zone has a shortcut and warns when the selected language has no voice; the app then speaks English
   but keeps the on-screen text in the chosen language.)

Parent gate = simple multiplication. Back on Home also asks the gate (no accidental exits).

## Architecture
```
domain/   models, repository interfaces, GenerateQuizUseCase   (pure Kotlin)
data/     ContentRepositoryImpl (static lists), ProgressRepositoryImpl (DataStore)
di/       Hilt modules
audio/    Speaker (TextToSpeech singleton), SoundPlayer (SoundPool)
ui/       home, learn, quiz, tracing, parent, timeup, components, navigation, theme
AppViewModel  applies settings to audio, counts play time, keeps splash until settings load
```

## Languages
- English strings: `data/l10n/EnglishPack.kt` (source of truth for keys).
- Other languages: `app/src/main/assets/lang/<code>.json` with `ui`, `praise`, `words`, optional `sounds`.
  Word keys = `<category>.<slug>`, e.g. `animals.cat`, `numbers.7`. Missing keys fall back to English.
- Speech templates per category: `t_<category>` (learn) and `q_<category>` (quiz).
  Placeholders: `{letter} {n} {word} {lower} {en} {sound}`.
- Add a language: add an entry to `AppLanguage` (code, native name, TTS tag) and drop `<code>.json` in assets.
- ⚠️ Translations were machine-authored. Have a native speaker review each JSON before release.

## Add a new category (e.g. Fruits)
1. `domain/model/Models.kt` → add `FRUITS("🍓", 0xFFFFCC80)` to `Category`.
2. `data/content/ContentRepositoryImpl.kt` → write `fruits()` returning `LearningItem`s
   (use `ItemVisual.Picture(emoji)`), and add `Category.FRUITS -> fruits()` in `items()`.
3. `EnglishPack.kt` → add `cat_fruits`, `t_fruits`, `q_fruits`. In each `lang/*.json` add the same
   ui keys plus `fruits.<slug>` words.
4. Done: the Home tile, Learn screen and quiz pick it up automatically (they iterate `Category.entries`).

## Customising
- Rounded font: drop `baloo2.ttf` in `res/font/`, then in `ui/theme/Type.kt` set
  `KidsFontFamily = FontFamily(Font(R.font.baloo2))`.
- Sounds: replace the WAVs in `res/raw/` (same names).
- Confetti: replace `res/raw/confetti.json` with any LottieFiles animation.
- Tracing difficulty: `coverageGoal` / `precisionGoal` in `ui/tracing/TracingBoard.kt`.
