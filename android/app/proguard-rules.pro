# Add project specific ProGuard rules here.
# Preserve line numbers and source file info for readable crash stack traces.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Preserve WebView JavaScript interfaces (if used)
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}
-keepattributes JavascriptInterface
-keepattributes *Annotation*

# Preserve WebView & AndroidX WebKit classes
-keep class androidx.webkit.** { *; }
-keep class android.webkit.** { *; }

# Preserve AppCompat & Material components referenced from XML layouts
-keep class androidx.appcompat.** { *; }
-keep class com.google.android.material.** { *; }
-keep class androidx.swiperefreshlayout.** { *; }

# Preserve app Activity & entry classes
-keep class com.sarkarinaukri.app.** { *; }

# Avoid build failures from harmless missing-class warnings in AndroidX
-dontwarn kotlin.**
-dontwarn androidx.**
-dontwarn com.google.android.material.**
