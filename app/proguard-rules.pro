# kotlinx.serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.revapps.awady.data.model.**$$serializer { *; }
-keepclassmembers class com.revapps.awady.data.model.** {
    *** Companion;
}
-keepclasseswithmembers class com.revapps.awady.data.model.** {
    kotlinx.serialization.KSerializer serializer(...);
}
