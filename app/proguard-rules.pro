# Kotlinx Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-if @kotlinx.serialization.Serializable class **
-keepclassmembers class <1> {
    static <1>$Companion Companion;
}

# Protobuf Lite
-keep class * extends com.google.protobuf.GeneratedMessageLite { *; }

# Plugin API stability
-keep public interface dev.aether.launcher.plugins.** { *; }

# Room
-keep class * extends androidx.room.RoomDatabase { *; }
-dontwarn androidx.room.paging.**

# Launcher domain & theme models
-keep class dev.aether.launcher.core.model.** { *; }
-keep class dev.aether.launcher.core.theme.** { *; }

# Keep crash report line numbers readable
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Hilt / WorkManager optional warnings
-dontwarn javax.annotation.**
-dontwarn kotlin.Metadata