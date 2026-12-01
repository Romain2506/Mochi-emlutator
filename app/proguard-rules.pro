# Mochi Emulator ProGuard Rules

# Keep native methods
-keepclasseswithmembernames class * {
    native <methods>;
}

# Keep JNI classes
-keep class com.mochi.emulator.emulation.** { *; }

# Keep Room entities and DAOs
-keep class com.mochi.emulator.database.entity.** { *; }
-keep class com.mochi.emulator.database.dao.** { *; }
-keep class com.mochi.emulator.database.converter.** { *; }

# Keep Hilt generated classes
-keep class dagger.hilt.** { *; }
-keep class com.mochi.emulator.Hilt_* { *; }

# Keep Kotlin serialization
-keep class kotlinx.serialization.** { *; }
-keepclassmembers class * {
    @kotlinx.serialization.Serializable *;
}

# Keep Coroutines
-keepclassmembers class * {
    @kotlinx.coroutines.* *;
}

# Keep Compose
-keep class androidx.compose.** { *; }
-keep class org.jetbrains.compose.** { *; }

# Keep Coil
-keep class coil3.** { *; }
-keep class io.coil.** { *; }

# Keep OkHttp/Okio
-keep class okhttp3.** { *; }
-keep class okio.** { *; }

# Keep Room
-keep class androidx.room.** { *; }

# Keep DataStore
-keep class androidx.datastore.** { *; }

# Keep Navigation
-keep class androidx.navigation.** { *; }

# Keep Paging
-keep class androidx.paging.** { *; }

# Keep Lifecycle/ViewModel
-keep class androidx.lifecycle.** { *; }

# Keep Material3
-keep class androidx.compose.material3.** { *; }

# Keep Accompanist
-keep class com.google.accompanist.** { *; }

# Keep RxJava (if used)
-keep class io.reactivex.** { *; }

# Keep Gson (if used)
-keep class com.google.gson.** { *; }

# Keep Kotlin stdlib
-keep class kotlin.** { *; }

# Keep Kotlinx libraries
-keep class kotlinx.** { *; }

# Keep AndroidX
-keep class androidx.** { *; }

# Keep Google libraries
-keep class com.google.** { *; }

# Don't warn about missing classes for optional dependencies
-dontwarn kotlinx.coroutines.**
-dontwarn kotlinx.serialization.**
-dontwarn coil3.**
-dontwarn io.coil.**
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn androidx.room.**
-dontwarn androidx.datastore.**
-dontwarn androidx.navigation.**
-dontwarn androidx.paging.**
-dontwarn androidx.lifecycle.**
-dontwarn androidx.compose.**
-dontwarn org.jetbrains.compose.**
-dontwarn com.google.accompanist.**
-dontwarn io.reactivex.**
-dontwarn com.google.gson.**

# Keep names for reflection
-keepattributes Signature,InnerClasses,EnclosingMethod,SourceFile,LineNumberTable,AnnotationDefault,*Annotation*,Exceptions

# Keep generic signatures for Room
-keepattributes Signature

# Keep Parcelable for Android
-keep class * implements android.os.Parcelable {
    public static final android.os.Parcelable$Creator *;
}

# Keep ServiceLoader services
-keepnames class * implements java.lang.annotation.Annotation
-keepnames class * implements java.lang.Comparable

# Keep enums
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Optimization
-optimizations !code/simplification/arithmetic,!code/simplification/cast,!field/*,!class/merging/*
-optimizationpasses 5
-allowaccessmodification

# Keep line numbers for debugging
-keepattributes SourceFile,LineNumberTable

# Rename obfuscation
-repackageclasses ''
-flattenpackagehierarchy ''

# Don't optimize certain classes
-keep class com.mochi.emulator.BuildConfig { *; }
-keep class com.mochi.emulator.R { *; }
-keep class com.mochi.emulator.R$* { *; }

# Keep JNI native library loading
-keep class java.lang.System {
    public static void loadLibrary(java.lang.String);
    public static void load(java.lang.String);
}

# Keep native library names
-keep class com.mochi.emulator.emulation.gambatte.GambatteCore { *; }
-keep class com.mochi.emulator.emulation.mgba.MgbaCore { *; }
-keep class com.mochi.emulator.emulation.melonds.MelonDSCore { *; }

# Keep WebView if used
-keep class android.webkit.** { *; }

# Keep MediaPlayer/MediaCodec if used
-keep class android.media.** { *; }

# Keep Bluetooth if used
-keep class android.bluetooth.** { *; }

# Keep USB if used
-keep class android.hardware.usb.** { *; }

# Keep InputDevice if used
-keep class android.view.InputDevice { *; }
-keep class android.hardware.input.InputManager { *; }

# Keep RenderScript if used
-keep class android.renderscript.** { *; }

# Keep NDK related
-keep class android.os.Build { *; }
-keep class android.os.Environment { *; }

# Keep for crash reporting
-keepattributes SourceFile,LineNumberTable

# Keep for Kotlin reflection
-keep class kotlin.reflect.** { *; }

# Keep for Coroutines debugging
-keepclassmembers class * {
    @kotlinx.coroutines.DebugProbesProbe *;
}