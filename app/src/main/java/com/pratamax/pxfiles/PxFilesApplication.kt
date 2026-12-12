package com.pratamax.pxfiles

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build

class PxFilesApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java) ?: return
            val opsChannel = NotificationChannel(
                CHANNEL_FILE_OPS,
                "Operasi Berkas",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Progres salin, pindah, hapus, dan ekstrak berkas di latar belakang"
                setShowBadge(false)
            }
            manager.createNotificationChannel(opsChannel)
        }
    }

    companion object {
        const val CHANNEL_FILE_OPS = "pxfiles_ops_channel"
    }
}
