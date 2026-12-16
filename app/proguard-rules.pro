# Keep kotlinx.serialization generated serializers for the card models.
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.**
-keepclassmembers class com.vedant.nullapp.core.model.** {
    *** Companion;
    kotlinx.serialization.KSerializer serializer(...);
}
