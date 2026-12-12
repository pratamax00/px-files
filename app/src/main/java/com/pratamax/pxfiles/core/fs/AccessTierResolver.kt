package com.pratamax.pxfiles.core.fs

data class AccessCapabilities(
    val hasAllFilesAccess: Boolean,
    val isAndroid11OrHigher: Boolean,
    val shizukuReady: Boolean,
    val hasSafGrantForPath: Boolean = false,
    val rootModeEnabled: Boolean = false,
    val rootAvailable: Boolean = false
)

sealed class TierResolution {
    data class Granted(val tier: AccessTier) : TierResolution()
    data class RequiresAllFilesPermission(val path: String) : TierResolution()
    data class RequiresShizukuOrSaf(val path: String) : TierResolution()
    data class RequiresRootMode(val path: String) : TierResolution()
}

object AccessTierResolver {

    fun resolve(rawPath: String, caps: AccessCapabilities): TierResolution {
        val norm = PathSafety.normalizePath(rawPath)

        if (PathSafety.isSystemRootPath(norm)) {
            return if (caps.rootModeEnabled && caps.rootAvailable) {
                TierResolution.Granted(AccessTier.ROOT)
            } else {
                TierResolution.RequiresRootMode(norm)
            }
        }

        if (caps.isAndroid11OrHigher && PathSafety.isRestrictedAndroidPath(norm)) {
            return when {
                caps.shizukuReady -> TierResolution.Granted(AccessTier.SHIZUKU)
                caps.rootModeEnabled && caps.rootAvailable -> TierResolution.Granted(AccessTier.ROOT)
                caps.hasSafGrantForPath -> TierResolution.Granted(AccessTier.SAF)
                else -> TierResolution.RequiresShizukuOrSaf(norm)
            }
        }

        if (caps.hasAllFilesAccess) {
            return TierResolution.Granted(AccessTier.LOCAL)
        }

        if (caps.hasSafGrantForPath) {
            return TierResolution.Granted(AccessTier.SAF)
        }

        return TierResolution.RequiresAllFilesPermission(norm)
    }
}
