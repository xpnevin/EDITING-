# Add project specific ProGuard rules here.
# The app currently keeps minification disabled in the release build type,
# so these rules are only applied if you enable isMinifyEnabled in build.gradle.kts.

# Keep Gson model classes used for the Gemini API payloads
-keep class com.editing.ai.data.gemini.** { *; }

# Keep Room entities
-keep class com.editing.ai.data.db.** { *; }
