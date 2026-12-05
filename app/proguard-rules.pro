# Default rules are enough: Hilt, Lottie and Compose ship their own consumer rules.
# Keep line numbers for readable crash traces in Play Console
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# If you add @Serializable / Gson models later, keep them:
# -keep class com.kidslearn.data.model.** { *; }