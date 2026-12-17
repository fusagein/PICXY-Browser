-keepattributes *Annotation*
-dontwarn kotlin.annotations.**

# GeckoView bundles snakeyaml, which references java.beans (absent on Android)
-dontwarn java.beans.**
-dontwarn org.yaml.snakeyaml.**
