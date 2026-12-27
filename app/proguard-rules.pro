# R8 / ProGuard optimization rules for Chian Homes

# Preserve line numbers and obfuscated source file attribute for Play Console crash symbolication
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Keep Android WebView JavaScript interfaces (if added) and safe reflection attributes
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# Keep enum values & valueOf used by Navigation / state serialization
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Keep Kotlin data/model classes minimally safe for reflection
-keep @androidx.annotation.Keep class * { *; }
-keepclassmembers class * {
    @androidx.annotation.Keep *;
}

# Suppress harmless warnings from unused optional SDK stubs
-dontwarn android.webkit.**
-dontwarn org.jetbrains.annotations.**
