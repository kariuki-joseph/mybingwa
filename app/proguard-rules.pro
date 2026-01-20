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

# Preserve Jackson TypeReference generics
-keepattributes Signature,*Annotation*,EnclosingMethod

# Keep selected API models only
-keep @com.example.bingwahybrid.core.proguard.KeepApiModel class * { *; }

# Preserve Gson Annotations
-keepclassmembernames class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

# Keep constructors for classes Gson instantiates
-keepclasseswithmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

# Preserve Retrofit Interfaces
-keep interface * {
    @retrofit2.http.* <methods>;
}

# Preserve Auth0 JWT library classes that use Jackson TypeReference
-keep class com.auth0.jwt.** { *; }
# Preserve Jackson TypeReference and all its subclasses (including anonymous inner classes)
-keep class com.fasterxml.jackson.core.type.TypeReference { *; }
-keep class * extends com.fasterxml.jackson.core.type.TypeReference { *; }