# Add project specific ProGuard rules here.
-keep class com.saltech.urdocs.** { *; }
-dontwarn android.media.LoudnessCodecController
-dontwarn com.google.android.gms.internal.ads.**
-keepattributes Signature,*Annotation*,InnerClasses,EnclosingMethod
