package com.example.WGuard

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build

object JourneyAlarmScheduler {

    private const val REQUEST_CODE_OVERDUE = 5001
    private const val REQUEST_CODE_GRACE = 5002

    fun scheduleOverdueAlarm(
        context: Context,
        journeyId: String,
        expectedArrivalTime: Long
    ) {
        val alarmManager =
            context.getSystemService(
                Context.ALARM_SERVICE
            ) as AlarmManager

        val intent =
            Intent(
                context,
                JourneyAlarmReceiver::class.java
            ).apply {
                action =
                    JourneyAlarmReceiver.ACTION_JOURNEY_OVERDUE

                putExtra(
                    JourneyAlarmReceiver.EXTRA_JOURNEY_ID,
                    journeyId
                )
            }

        val pendingIntent =
            PendingIntent.getBroadcast(
                context,
                getOverdueRequestCode(journeyId),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or
                        PendingIntent.FLAG_IMMUTABLE
            )

        scheduleAlarm(
            alarmManager,
            expectedArrivalTime,
            pendingIntent
        )
    }


    fun scheduleGracePeriodAlarm(
        context: Context,
        journeyId: String,
        gracePeriodEndTime: Long
    ) {
        val alarmManager =
            context.getSystemService(
                Context.ALARM_SERVICE
            ) as AlarmManager

        val intent =
            Intent(
                context,
                JourneyAlarmReceiver::class.java
            ).apply {
                action =
                    JourneyAlarmReceiver.ACTION_JOURNEY_GRACE_EXPIRED

                putExtra(
                    JourneyAlarmReceiver.EXTRA_JOURNEY_ID,
                    journeyId
                )

                putExtra(
                    JourneyAlarmReceiver.EXTRA_GRACE_END_TIME,
                    gracePeriodEndTime
                )
            }

        val pendingIntent =
            PendingIntent.getBroadcast(
                context,
                getGraceRequestCode(journeyId),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or
                        PendingIntent.FLAG_IMMUTABLE
            )

        scheduleAlarm(
            alarmManager,
            gracePeriodEndTime,
            pendingIntent
        )
    }


    private fun scheduleAlarm(
        alarmManager: AlarmManager,
        triggerAtMillis: Long,
        pendingIntent: PendingIntent
    ) {

        if (triggerAtMillis <= 0L) {
            return
        }

        if (
            Build.VERSION.SDK_INT >=
            Build.VERSION_CODES.M
        ) {

            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )

        } else {

            alarmManager.set(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        }
    }


    fun cancelOverdueAlarm(
        context: Context,
        journeyId: String
    ) {
        val alarmManager =
            context.getSystemService(
                Context.ALARM_SERVICE
            ) as AlarmManager

        val intent =
            Intent(
                context,
                JourneyAlarmReceiver::class.java
            ).apply {
                action =
                    JourneyAlarmReceiver.ACTION_JOURNEY_OVERDUE
            }

        val pendingIntent =
            PendingIntent.getBroadcast(
                context,
                getOverdueRequestCode(journeyId),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or
                        PendingIntent.FLAG_IMMUTABLE
            )

        alarmManager.cancel(
            pendingIntent
        )

        pendingIntent.cancel()
    }


    fun cancelGracePeriodAlarm(
        context: Context,
        journeyId: String
    ) {
        val alarmManager =
            context.getSystemService(
                Context.ALARM_SERVICE
            ) as AlarmManager

        val intent =
            Intent(
                context,
                JourneyAlarmReceiver::class.java
            ).apply {
                action =
                    JourneyAlarmReceiver.ACTION_JOURNEY_GRACE_EXPIRED
            }

        val pendingIntent =
            PendingIntent.getBroadcast(
                context,
                getGraceRequestCode(journeyId),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or
                        PendingIntent.FLAG_IMMUTABLE
            )

        alarmManager.cancel(
            pendingIntent
        )

        pendingIntent.cancel()
    }


    fun cancelAllJourneyAlarms(
        context: Context,
        journeyId: String
    ) {
        cancelOverdueAlarm(
            context,
            journeyId
        )

        cancelGracePeriodAlarm(
            context,
            journeyId
        )
    }


    private fun getOverdueRequestCode(
        journeyId: String
    ): Int {
        return REQUEST_CODE_OVERDUE +
                journeyId.hashCode()
    }


    private fun getGraceRequestCode(
        journeyId: String
    ): Int {
        return REQUEST_CODE_GRACE +
                journeyId.hashCode()
    }
}