# Add project specific ProGuard rules here.
-keepattributes *Annotation*
-keepattributes Signature
-keepattributes Exceptions

# Hilt
-keep class dagger.hilt.** { *; }
-keep class * extends dagger.hilt.android.lifecycle.HiltViewModel { *; }

# Room
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# Retrofit / Gson (kept in stack)
-keepattributes Signature, InnerClasses, EnclosingMethod
-keep class com.google.gson.** { *; }
-keep class retrofit2.** { *; }
-keepclassmembers class * {
    @retrofit2.http.* <methods>;
}

# App domain models (Gson reflection)
-keep class com.nicolas.microinternships.core.domain.model.** { *; }
-keep class com.nicolas.microinternships.core.data.local.database.entity.** { *; }
