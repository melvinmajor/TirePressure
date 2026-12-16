# ProGuard rules for TirePressure Wear OS
-keepattributes *Annotation*,InnerClasses,Signature

# Strip all Android Logging in Release builds
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
    public static int i(...);
    public static int w(...);
    public static int e(...);
    public static int wtf(...);
}

# Preserve Wear OS snapshot & state model names if needed
-keepnames class com.tirepressure.wear.data.** { *; }
