# Add project specific ProGuard rules here.
# Keep Moshi & Retrofit API models and interfaces for release APK/AAB builds
-keep class com.example.data.remote.** { *; }
-keepinterface com.example.data.remote.** { *; }
-keepattributes Signature,InnerClasses,EnclosingMethod
-keepattributes RuntimeVisibleAnnotations,RuntimeVisibleParameterAnnotations
