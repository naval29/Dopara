# ================================================================
# ProGuard Rules for Dopara
# ================================================================

# ---- Keep the application entry point ----
-keep class com.dopara.DoparaApplication { *; }

# ================================================================
# ML Kit Face Detection
# ================================================================
-keep class com.google.mlkit.** { *; }
-keep class com.google.android.gms.internal.mlkit_vision_face.** { *; }
-dontwarn com.google.mlkit.**
-dontwarn com.google.android.gms.internal.mlkit_vision_face.**

# ================================================================
# Room Database
# ================================================================
-keep class com.dopara.data.local.database.entities.** { *; }
-keep class com.dopara.data.local.database.DoparaDatabase { *; }
-dontwarn androidx.room.**

# ================================================================
# Hilt / Dagger
# ================================================================
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }
-keep class * extends dagger.hilt.android.internal.managers.ViewComponentManager$FragmentContextWrapper { *; }

# ================================================================
# Coroutines
# ================================================================
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembernames class kotlinx.coroutines.** {
    volatile <fields>;
}

# ================================================================
# Gson
# ================================================================
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.google.gson.** { *; }
-keep class com.dopara.data.model.** { *; }
-keepclassmembers class com.dopara.data.model.** { *; }

# ================================================================
# Timber
# ================================================================
-dontwarn org.jetbrains.annotations.**

# ================================================================
# General Android
# ================================================================
-keepattributes InnerClasses
-keepattributes EnclosingMethod
-keepattributes Exceptions

# Keep data classes used in serialization
-keepclassmembers class * implements android.os.Parcelable {
    public static final android.os.Parcelable$Creator CREATOR;
}

# Keep custom views
-keep class com.dopara.ui.home.widgets.** { *; }

# ================================================================
# Remove logging in release builds
# ================================================================
-assumenosideeffects class timber.log.Timber {
    public static void v(...);
    public static void d(...);
}