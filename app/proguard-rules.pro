-keepattributes *Annotation*
-keepattributes Signature
-keepattributes Exceptions

-keep class com.evcharger.kiosk.data.dto.** { *; }
-keep class com.evcharger.kiosk.domain.model.** { *; }

-keepclassmembers class * {
    @kotlinx.serialization.Serializable *;
}
