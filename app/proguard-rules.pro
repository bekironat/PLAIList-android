# Add project specific ProGuard rules here.
-keepattributes *Annotation*,InnerClasses,Signature
-keep class com.onat.plailist.model.** { *; }
-keep class com.onat.plailist.data.** { *; }

# YouTube Player Core
-keep class com.pierfrancescosoffritti.androidyoutubeplayer.** { *; }
-keepclassmembers class com.pierfrancescosoffritti.androidyoutubeplayer.** { *; }
-keepclassmembers class * extends android.webkit.WebView {
    public *;
}
