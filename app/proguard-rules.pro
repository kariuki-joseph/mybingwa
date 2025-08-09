# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

# Retrofit
-keep class retrofit2.** { *; }
-keep interface retrofit2.** { *; }

# OkHttp
-keep class okhttp3.** { *; }
-keep interface okhttp3.** { *; }
-keepclassmembers,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}

# Keep annotations used by Retrofit
-keepattributes RuntimeVisibleAnnotations, RuntimeInvisibleAnnotations

# If using Gson
-keep class com.google.gson.** { *; }
-keepattributes Signature

# For Kotlin data classes
-keepclassmembers class * {
    <init>(...);
}

# --- BouncyCastle (used by OkHttp) ---
-dontwarn org.bouncycastle.**
-keep class org.bouncycastle.** { *; }

# --- Conscrypt (used by OkHttp) ---
-dontwarn org.conscrypt.**
-keep class org.conscrypt.** { *; }

# --- OpenJSSE (used by OkHttp) ---
-dontwarn org.openjsse.**
-keep class org.openjsse.** { *; }

