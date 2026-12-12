# PX-Files ProGuard / R8 Rules
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# Keep Manifest components & Application
-keep class com.pratamax.pxfiles.MainActivity { *; }
-keep class com.pratamax.pxfiles.PxFilesApplication { *; }
-keep class com.pratamax.pxfiles.core.fs.ShizukuFileService { *; }
-keep class com.pratamax.pxfiles.core.ops.FileOpsForegroundService { *; }

# Keep Shizuku IPC Binder interfaces & Provider
-keep class rikka.shizuku.** { *; }
-keep interface rikka.shizuku.** { *; }
-keep class moe.shizuku.server.** { *; }
-keep interface moe.shizuku.server.** { *; }
