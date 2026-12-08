package com.example.WGuard

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

object JourneyNotificationHelper {

    private const val CHANNEL_ID =
        "journey_safety_channel"

    private const val CHANNEL_NAME =
        "Journey Safety"

    private const val NOTIFICATION_ID =
        7001

    fun showGracePeriodExpiredNotification(
        context: Context
    ) {

        createNotificationChannel(context)

        if (
            android.os.Build.VERSION.SDK_INT >=
            android.os.Build.VERSION_CODES.TIRAMISU
        ) {
            val permissionGranted =
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED

            if (!permissionGranted) {
                return
            }
        }

        val notification =
            NotificationCompat.Builder(
                context,
                CHANNEL_ID
            )
                .setSmallIcon(
                    android.R.drawable.ic_dialog_alert
                )
                .setContentTitle(
                    "⚠️ Journey Safety Alert"
                )
                .setContentText(
                    "Your journey time has expired. Please confirm that you are safe."
                )
                .setStyle(
                    NotificationCompat.BigTextStyle()
                        .bigText(
                            "Your journey and grace period have expired. " +
                                    "Please open WeGuard and confirm that you are safe."
                        )
                )
                .setPriority(
                    NotificationCompat.PRIORITY_HIGH
                )
                .setAutoCancel(true)
                .build()

        NotificationManagerCompat
            .from(context)
            .notify(
                NOTIFICATION_ID,
                notification
            )
    }

    private fun createNotificationChannel(
        context: Context
    ) {

        if (
            android.os.Build.VERSION.SDK_INT <
            android.os.Build.VERSION_CODES.O
        ) {
            return
        }

        val channel =
            NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {

                description =
                    "Notifications for expired Journey safety timers"

                enableVibration(true)
            }

        val notificationManager =
            context.getSystemService(
                Context.NOTIFICATION_SERVICE
            ) as NotificationManager

        notificationManager.createNotificationChannel(
            channel
        )
    }
}