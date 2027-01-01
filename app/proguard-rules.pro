# Keep libsu Shell classes intact under R8
-keep class com.topjohnwu.superuser.** { *; }

# Keep Modern Xposed API 102 entry class and libxposed service intact
-keep class com.winui3ify.launcher.xposed.WinUI3ifyXposedModule { *; }
-keep class io.github.libxposed.** { *; }
