package com.pratamax.pxfiles.core.fs

import java.io.File

object PathSafety {

    fun normalizePath(rawPath: String): String {
        val trimmed = rawPath.trim()
        if (trimmed.isEmpty()) return "/"
        val replaced = trimmed.replace('\\', '/')
        val parts = ArrayDeque<String>()
        for (segment in replaced.split('/')) {
            when (segment) {
                "", "." -> Unit
                ".." -> if (parts.isNotEmpty()) parts.removeLast()
                else -> parts.addLast(segment)
            }
        }
        return if (parts.isEmpty()) "/" else "/" + parts.joinToString("/")
    }

    fun parentPath(rawPath: String): String {
        val normalized = normalizePath(rawPath)
        if (normalized == "/") return "/"
        val idx = normalized.lastIndexOf('/')
        return if (idx <= 0) "/" else normalized.substring(0, idx)
    }

    fun childPath(parent: String, name: String): String {
        val cleanParent = normalizePath(parent).trimEnd('/')
        val cleanName = name.trim().trim('/')
        return if (cleanParent.isEmpty()) "/$cleanName" else "$cleanParent/$cleanName"
    }

    fun isRestrictedAndroidPath(rawPath: String): Boolean {
        val norm = normalizePath(rawPath)
        val prefixes = listOf(
            "/storage/emulated/0/Android/data",
            "/storage/emulated/0/Android/obb",
            "/sdcard/Android/data",
            "/sdcard/Android/obb"
        )
        return prefixes.any { prefix ->
            norm.equals(prefix, ignoreCase = true) ||
                norm.startsWith("$prefix/", ignoreCase = true)
        }
    }

    fun isSystemRootPath(rawPath: String): Boolean {
        val norm = normalizePath(rawPath)
        val userPrefixes = listOf("/storage", "/sdcard")
        return userPrefixes.none { prefix ->
            norm == prefix || norm.startsWith("$prefix/")
        }
    }

    fun isSensitiveRootPath(rawPath: String): Boolean {
        val norm = normalizePath(rawPath)
        val sensitive = listOf("/system", "/vendor", "/product", "/data", "/boot", "/proc", "/dev")
        return norm == "/" || sensitive.any { norm == it || norm.startsWith("$it/") }
    }

    fun isSafeExtractionTarget(destinationDir: File, entryName: String): Boolean {
        if (entryName.isBlank()) return false
        val destCanonical = destinationDir.canonicalPath
        val targetFile = File(destinationDir, entryName)
        val targetCanonical = targetFile.canonicalPath
        return targetCanonical == destCanonical ||
            targetCanonical.startsWith(destCanonical + File.separator)
    }

    fun shellQuote(value: String): String {
        return "'" + value.replace("'", "'\\''") + "'"
    }

    fun resolveKeepBothName(originalName: String, existingNames: Set<String>): String {
        if (originalName !in existingNames) return originalName
        val dotIndex = originalName.lastIndexOf('.')
        val hasExt = dotIndex > 0 && dotIndex < originalName.length - 1
        val base = if (hasExt) originalName.substring(0, dotIndex) else originalName
        val ext = if (hasExt) originalName.substring(dotIndex) else ""

        var counter = 1
        while (true) {
            val candidate = "$base ($counter)$ext"
            if (candidate !in existingNames) return candidate
            counter++
        }
    }
}
