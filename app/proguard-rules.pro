# Keep Kotlinx Serialization generated serializers
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}

-keep,includedescriptorclasses class com.dossierdz.app.**$$serializer { *; }
-keepclassmembers class com.dossierdz.app.** {
    *** Companion;
}
-keepclasseswithmembers class com.dossierdz.app.** {
    kotlinx.serialization.KSerializer serializer(...);
}
