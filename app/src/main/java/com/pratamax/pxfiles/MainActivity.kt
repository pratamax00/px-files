package com.pratamax.pxfiles

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.mutableIntStateOf
import androidx.core.content.ContextCompat
import com.pratamax.pxfiles.core.fs.ShizukuBridge
import com.pratamax.pxfiles.core.storage.PxFilesStore
import com.pratamax.pxfiles.core.updater.GitHubUpdater
import com.pratamax.pxfiles.ui.PxFilesApp
import rikka.shizuku.Shizuku

class MainActivity : ComponentActivity() {

    private val accessRefreshTick = mutableIntStateOf(0)
    private lateinit var store: PxFilesStore

    private val allFilesLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        accessRefreshTick.intValue++
    }

    private val legacyStorageLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        accessRefreshTick.intValue++
    }

    private val safTreeLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or
                    Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                contentResolver.takePersistableUriPermission(uri, flags)
                store.addSafTreeUri(uri.toString())
            }
            accessRefreshTick.intValue++
        }
    }

    private val shizukuPermissionListener = Shizuku.OnRequestPermissionResultListener { _, _ ->
        accessRefreshTick.intValue++
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        enableHighestRefreshRate()

        val appCtx = applicationContext
        store = PxFilesStore(appCtx)
        val updater = GitHubUpdater(appCtx)
        Thread { updater.cleanupCachedUpdates() }.start()

        runCatching {
            Shizuku.addRequestPermissionResultListener(shizukuPermissionListener)
        }

        setContent {
            PxFilesApp(
                store = store,
                updater = updater,
                accessRefreshTick = accessRefreshTick.intValue,
                onRequestAllFilesAccess = { requestAllFilesPermission() },
                onRequestShizukuAccess = { requestShizukuPermission() },
                onRequestSafTree = { safTreeLauncher.launch(null) },
                onRefreshAccess = { accessRefreshTick.intValue++ }
            )
        }
    }

    override fun onResume() {
        super.onResume()
        accessRefreshTick.intValue++
    }

    override fun onDestroy() {
        runCatching {
            Shizuku.removeRequestPermissionResultListener(shizukuPermissionListener)
        }
        super.onDestroy()
    }

    private fun requestAllFilesPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (!Environment.isExternalStorageManager()) {
                val intent = runCatching {
                    Intent(
                        Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                        Uri.parse("package:$packageName")
                    )
                }.getOrElse {
                    Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)
                }
                allFilesLauncher.launch(intent)
            }
        } else {
            val perms = arrayOf(
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            )
            legacyStorageLauncher.launch(perms)
        }
    }

    private fun requestShizukuPermission() {
        if (ShizukuBridge.isBinderAlive() && !ShizukuBridge.hasPermission()) {
            ShizukuBridge.requestPermission(SHIZUKU_REQ_CODE)
        } else {
            accessRefreshTick.intValue++
        }
    }

    private fun enableHighestRefreshRate() {
        runCatching {
            val display = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                display
            } else {
                @Suppress("DEPRECATION")
                windowManager.defaultDisplay
            }
            val bestMode = display?.supportedModes?.maxByOrNull { it.refreshRate }
            if (bestMode != null) {
                val attrs = window.attributes
                attrs.preferredDisplayModeId = bestMode.modeId
                window.attributes = attrs
            }
        }
    }

    companion object {
        private const val SHIZUKU_REQ_CODE = 4201

        fun hasAllFilesAccess(context: android.content.Context): Boolean {
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                Environment.isExternalStorageManager()
            } else {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE
                ) == PackageManager.PERMISSION_GRANTED
            }
        }
    }
}
