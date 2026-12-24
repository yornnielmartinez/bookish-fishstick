# Keep JNI entry points and MojoLauncher reflection targets intact
# (mirrors MojoLauncher's requirement to avoid obfuscating java.awt / callbacks)
-keep class git.artdeell.mojo.** { *; }
-keep class git.artdeell.mojoexec.** { *; }
-keep class org.lwjgl.** { *; }
-keep class org.libsdl.** { *; }
-keep class java.awt.** { *; }
-keepclasseswithmembernames class * {
    native <methods>;
}
