# Quotes Pakpak - R8 / ProGuard Rules

# Preserve source file & line numbers for crash diagnostics
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Preserve Kotlin annotations and reflection metadata
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
-keep @androidx.annotation.Keep class * { *; }

# Keep Room database & entities
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class * { *; }
-dontwarn androidx.room.paging.**

# Keep Moshi KotlinJsonAdapterFactory & DesignProject DTO classes under R8
-keep class kotlin.Metadata { *; }
-keep class com.example.creator.DesignProjectRecord { *; }
-keep class com.example.creator.CanvasBackgroundRecord { *; }
-keep class com.example.creator.DesignLayerRecord { *; }
-keep class com.example.creator.ProjectStatus { *; }
-keep class com.example.creator.CanvasRatio { *; }
-keep class com.example.creator.BackgroundMode { *; }
-keep class com.example.creator.CreatorPhotoFilter { *; }
-keep class com.example.creator.CreatorBlendMode { *; }
-keep class com.example.creator.CropAspectPreset { *; }
-keep class com.example.creator.CreatorTexture { *; }
-keep class com.example.creator.CreatorFont { *; }
-keep class com.example.creator.CreatorTextAlign { *; }
-keep class com.example.creator.PakpakOrnamentElement { *; }
-keep class com.example.creator.OrnamentCategory { *; }
-keep class com.example.creator.ExportFormat { *; }
-keep class com.example.creator.ExportResolution { *; }
-keep class com.example.data.local.dao.FolderWithCount { *; }
-keep class com.example.data.local.dao.SubCategoryCount { *; }
-keep class com.example.data.local.dao.QuoteSnippet { *; }
-keepclassmembers class com.squareup.moshi.** { *; }

# Strip debug/verbose Log calls in release DEX builds
-assumenosideeffects class android.util.Log {
  public static int d(...);
  public static int v(...);
}

