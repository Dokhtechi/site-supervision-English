# ==============================================================================
# SiteEng — Production R8 / ProGuard Rules
# ==============================================================================

# Preserve stack trace metadata for crash diagnostics
-keepattributes SourceFile,LineNumberTable
-keepattributes Signature,InnerClasses,EnclosingMethod,*Annotation*
-renamesourcefileattribute SourceFile

# Keep all SiteEng domain models, enums, and offline JSON data structures intact
-keep class com.example.model.** { *; }

# Keep Room Database, Entities, DAOs, and generated *_Impl classes
-keep class com.example.data.local.** { *; }
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keep @androidx.room.Dao interface * { *; }
-dontwarn androidx.room.paging.**

# Keep AndroidViewModel / ViewModel subclasses instantiated via reflection
-keep class * extends androidx.lifecycle.ViewModel {
    public <init>(...);
}
-keep class * extends androidx.lifecycle.AndroidViewModel {
    public <init>(android.app.Application);
}

# Keep Preferences DataStore & Protobuf wire fields
-keep class androidx.datastore.preferences.** { *; }
-keepclassmembers class * extends androidx.datastore.preferences.protobuf.GeneratedMessageLite {
    <fields>;
}

# Keep Kotlin Coroutines & Metadata
-keepclassmembers class kotlinx.coroutines.** {
    volatile <fields>;
}
-keep class kotlinx.coroutines.android.AndroidDispatcherFactory { *; }
-dontwarn kotlinx.coroutines.debug.**

# Keep Firebase AI Logic, App Check, and Core components
-keep class com.google.firebase.ai.** { *; }
-keep class com.google.firebase.appcheck.** { *; }
-keep class com.google.android.recaptcha.** { *; }
-dontwarn com.google.firebase.**
-dontwarn com.google.android.recaptcha.**
-dontwarn io.ktor.**
-dontwarn org.slf4j.**
-dontwarn org.bouncycastle.**

# Keep org.json (Android framework) & TTS / Speech reflection hooks
-keep class org.json.** { *; }
-keep class com.example.util.OfflineSpeechPlayer { *; }
-keep class com.example.util.MaleVoiceAccent { *; }
