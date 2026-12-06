# SQLforEveryone ProGuard / R8 Hardening Rules
# Protects bytecode structure, removes verbose debug logs in release builds,
# and preserves only essential Room and Kotlin runtime metadata.

-repackageclasses 'o'
-allowaccessmodification
-optimizationpasses 5
-renamesourcefileattribute SourceFile

# Strip verbose / debug / info logging in release builds to avoid leaking query metadata
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
    public static int i(...);
}

# Preserve Room generated database and DAO implementations
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# Preserve the metadata DB schema/DAO surface used through generated Room code
-keepclassmembers class com.aegissoft.sqlforeveryone.data.local.** { *; }

# Preserve Kotlin coroutines metadata required by dispatcher loaders
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
