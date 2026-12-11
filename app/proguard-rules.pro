# ProGuard rules for TirePressure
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

# Android 15 / 16 Edge-to-Edge compliance:
# Strip legacy deprecated Window bar color setters and API 28 SHORT_EDGES cutout mode
# invoked by AndroidX backward-compatibility shims so Play Console does not flag them.
-assumenosideeffects class android.view.Window {
    public void setStatusBarColor(int);
    public void setNavigationBarColor(int);
}
-assumenosideeffects class * {
    void adjustLayoutInDisplayCutoutMode(android.view.Window);
}

# Preserve persisted enum constant names used with Enum.valueOf() / .name
# in DataStore preferences, Room columns, widget prefs, and JSON backups.
-keepclassmembers,allowoptimization enum com.tirepressure.app.core.model.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
    <fields>;
}
-keepclassmembers,allowoptimization enum com.tirepressure.app.domain.model.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
    <fields>;
}
-keepclassmembers,allowoptimization enum com.tirepressure.app.widget.WidgetTheme {
    public static **[] values();
    public static ** valueOf(java.lang.String);
    <fields>;
}

# Room optional paging dependency
-dontwarn androidx.room.paging.**
