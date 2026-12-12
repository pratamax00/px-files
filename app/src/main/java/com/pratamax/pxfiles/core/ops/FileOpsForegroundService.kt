package com.pratamax.pxfiles.core.ops

import android.app.Notification
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.pratamax.pxfiles.PxFilesApplication
import com.pratamax.pxfiles.R

class FileOpsForegroundService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_UPDATE -> {
                val title = intent.getStringExtra(EXTRA_TITLE) ?: "PX-Files"
                val subtitle = intent.getStringExtra(EXTRA_SUBTITLE) ?: ""
                val progress = intent.getIntExtra(EXTRA_PROGRESS, 0)
                val max = intent.getIntExtra(EXTRA_MAX, 100)
                val notification = buildNotification(title, subtitle, progress, max)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    startForeground(
                        NOTIFICATION_ID,
                        notification,
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
                    )
                } else {
                    startForeground(NOTIFICATION_ID, notification)
                }
            }
        }
        return START_NOT_STICKY
    }

    private fun buildNotification(
        title: String,
        subtitle: String,
        progress: Int,
        max: Int
    ): Notification {
        return NotificationCompat.Builder(this, PxFilesApplication.CHANNEL_FILE_OPS)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(subtitle)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setProgress(max, progress, max <= 0)
            .build()
    }

    companion object {
        private const val NOTIFICATION_ID = 4210
        private const val ACTION_UPDATE = "com.pratamax.pxfiles.action.OPS_UPDATE"
        private const val ACTION_STOP = "com.pratamax.pxfiles.action.OPS_STOP"
        private const val EXTRA_TITLE = "title"
        private const val EXTRA_SUBTITLE = "subtitle"
        private const val EXTRA_PROGRESS = "progress"
        private const val EXTRA_MAX = "max"

        fun notifyProgress(
            context: Context,
            title: String,
            subtitle: String,
            progress: Int,
            max: Int
        ) {
            runCatching {
                val intent = Intent(context, FileOpsForegroundService::class.java).apply {
                    action = ACTION_UPDATE
                    putExtra(EXTRA_TITLE, title)
                    putExtra(EXTRA_SUBTITLE, subtitle)
                    putExtra(EXTRA_PROGRESS, progress)
                    putExtra(EXTRA_MAX, max)
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(intent)
                } else {
                    context.startService(intent)
                }
            }
        }

        fun stop(context: Context) {
            runCatching {
                val intent = Intent(context, FileOpsForegroundService::class.java).apply {
                    action = ACTION_STOP
                }
                context.startService(intent)
            }
        }
    }
}
