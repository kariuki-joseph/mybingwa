# R8 full mode (AGP 8+ default) strips unused constructors, fields, and generic
# signatures that Gson, Retrofit, and Room resolve via reflection.

# --- Attributes (TypeToken generics, Retrofit annotations, Kotlin metadata) ---
-keepattributes Signature, InnerClasses, EnclosingMethod
-keepattributes AnnotationDefault, RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations
-keepattributes *Annotation*
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# --- Kotlin ---
-keep class kotlin.Metadata { *; }
-keep class kotlin.coroutines.Continuation
-keep class kotlin.jvm.internal.DefaultConstructorMarker { *; }

# --- Gson ---
-keep class com.google.gson.reflect.TypeToken
-keep class * extends com.google.gson.reflect.TypeToken
-keep class * implements com.google.gson.TypeAdapterFactory
-keep class * implements com.google.gson.JsonSerializer
-keep class * implements com.google.gson.JsonDeserializer

-keepclassmembers,allowobfuscation class * {
    @com.google.gson.annotations.SerializedName <fields>;
}
-keepclasseswithmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

# --- API DTO layers (Gson + Retrofit) ---
-keep class com.onebingwa.app.core.proguard.KeepApiModel
-keep @com.onebingwa.app.core.proguard.KeepApiModel class * { *; }

-keep class com.onebingwa.app.**.dto.** { *; }
-keep class com.onebingwa.app.**.request.** { *; }
-keep class com.onebingwa.app.**.requests.** { *; }
-keep class com.onebingwa.app.**.response.** { *; }

# Domain / cache models Gson instantiates (no @SerializedName / not under dto packages)
-keep class com.onebingwa.app.domain.auth.models.** { *; }
-keep class com.onebingwa.app.domain.messaging.model.DeviceMessage { *; }
-keep class com.onebingwa.app.domain.messaging.model.DeviceMessage$* { *; }
-keep class com.onebingwa.app.domain.features.model.** { *; }
-keep class com.onebingwa.app.domain.subscriptions.model.** { *; }
-keep class com.onebingwa.app.domain.devices.model.LinkedDevice { *; }
-keep class com.onebingwa.app.offers.domain.model.OfferVerificationInfo { *; }
-keep class com.onebingwa.app.offers.domain.model.OfferStep { *; }

# --- Retrofit ---
-keep,allowobfuscation interface retrofit2.Call
-keep,allowobfuscation class retrofit2.Response
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation

-keep interface com.onebingwa.app.data.remote.api.ApiService { *; }
-keepclasseswithmembers interface * {
    @retrofit2.http.* <methods>;
}

# --- Room ---
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keep @androidx.room.Dao interface *
-keep class * extends androidx.room.SharedSQLiteStatement
-keep class **.*_Impl { *; }

-keep class com.onebingwa.app.data.local.entity.** { *; }
-keep class com.onebingwa.app.data.local.dao.** { *; }
-keep class com.onebingwa.app.data.local.database.** { *; }
-keep class com.onebingwa.app.data.local.converter.** { *; }
-keep class com.onebingwa.app.offers.infrastructure.entity.** { *; }
-keep class com.onebingwa.app.offers.infrastructure.dao.** { *; }
-keep class com.onebingwa.app.data.engagebot.entities.** { *; }
-keep class com.onebingwa.app.data.engagebot.dao.** { *; }
-keep class com.onebingwa.app.data.statistics.entity.** { *; }
-keep class com.onebingwa.app.data.statistics.dao.** { *; }

# Enums used in JSON and Room (name() / valueOf)
-keepclassmembers enum com.onebingwa.app.** {
    <fields>;
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# --- WorkManager / Hilt workers ---
-keep class * extends androidx.work.ListenableWorker {
    public <init>(android.content.Context,androidx.work.WorkerParameters);
}
-keep @androidx.hilt.work.HiltWorker class * { *; }

# --- Auth0 JWT (Jackson TypeReference) ---
-keep class com.auth0.jwt.** { *; }
-keep class com.fasterxml.jackson.core.type.TypeReference { *; }
-keep class * extends com.fasterxml.jackson.core.type.TypeReference { *; }
