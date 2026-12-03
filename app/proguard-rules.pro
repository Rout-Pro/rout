# Rout ProGuard rules (v1.0.0).
# Minification is off for the debug build; these rules apply to release builds.
-keep class com.gyan.rout.** { *; }
# kotlinx-serialization: keep generated serializers.
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.**
-keepclassmembers class kotlinx.serialization.json.** { *; }
