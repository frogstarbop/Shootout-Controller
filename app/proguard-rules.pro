# Prevent R8 from breaking package-private inheritance in Kotlin collections
-keep class kotlin.collections.** { *; }
-dontwarn kotlin.collections.**

# Ensure AndroidX Startup and Lifecycle initializers remain intact
-keep class * extends androidx.startup.Initializer { *; }
-keep class androidx.lifecycle.ProcessLifecycleInitializer { *; }