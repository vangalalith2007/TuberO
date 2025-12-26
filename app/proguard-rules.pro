# ProGuard/R8 rules for TuberO

# Firebase
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.google.firebase.** { *; }
-dontwarn com.google.firebase.**

# Google Maps & Play Services
-keep class com.google.android.gms.maps.** { *; }
-keep interface com.google.android.gms.maps.** { *; }
-keep class com.google.android.gms.location.** { *; }
-dontwarn com.google.android.gms.**

# Gson
-keep class com.google.gson.** { *; }
-keep class com.vjr.tubero.data.** { *; }
-keepattributes EnclosingMethod
-keepattributes InnerClasses

# Android Security Crypto
-keep class androidx.security.crypto.** { *; }
-dontwarn androidx.security.crypto.**

# Kotlin
-keep class kotlin.Metadata { *; }
-dontwarn kotlin.**

# App specific
-keep class com.vjr.tubero.ui.** { *; }
