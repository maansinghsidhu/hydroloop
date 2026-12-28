# R8 Full Mode Keep Rules for HydroLoop
-keepattributes SourceFile,LineNumberTable
-keepattributes *Annotation*

# Kotlinx Serialization
-keepattributes RuntimeVisibleAnnotations,AnnotationDefault
-keepclassmembers class * {
    @kotlinx.serialization.Serializable <fields>;
}
-keep,includedescriptorclasses class com.northfield.hydroloop.**$$serializer { *; }
-keepclassmembers class com.northfield.hydroloop.** {
    *** Companion;
}
-keepclasseswithmembers class com.northfield.hydroloop.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Room Database & Entities
-keep class * extends androidx.room.RoomDatabase { <init>(); }
-keep @androidx.room.Entity class com.northfield.hydroloop.** { *; }
-keepclassmembers class com.northfield.hydroloop.** {
    @androidx.room.* <methods>;
}

# AndroidViewModel reflection constructors
-keepclassmembers class * extends androidx.lifecycle.AndroidViewModel {
    <init>(android.app.Application, ...);
}

# Glance AppWidget
-keep class com.northfield.hydroloop.widget.** { *; }

# Google Play Billing Library v8
-keep class com.android.billingclient.api.** { *; }

# Firebase AI Logic & Firestore & Auth
-keep class com.google.firebase.** { *; }
-dontwarn com.google.errorprone.annotations.**
-dontwarn javax.annotation.**
