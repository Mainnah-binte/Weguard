package com.example.WGuard

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.WGuard.data.repository.JourneyRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class JourneyAlarmReceiver : BroadcastReceiver() {

    companion object {

        const val ACTION_JOURNEY_OVERDUE =
            "com.example.WGuard.ACTION_JOURNEY_OVERDUE"

        const val ACTION_JOURNEY_GRACE_EXPIRED =
            "com.example.WGuard.ACTION_JOURNEY_GRACE_EXPIRED"

        const val EXTRA_JOURNEY_ID =
            "journey_id"

        const val EXTRA_GRACE_END_TIME =
            "grace_end_time"
    }

    override fun onReceive(
        context: Context,
        intent: Intent
    ) {

        val journeyId =
            intent.getStringExtra(
                EXTRA_JOURNEY_ID
            )

        if (journeyId.isNullOrBlank()) {
            return
        }

        val action =
            intent.action

        val pendingResult =
            goAsync()

        CoroutineScope(
            Dispatchers.IO
        ).launch {

            try {

                val repository =
                    JourneyRepository()

                when (action) {

                    ACTION_JOURNEY_OVERDUE -> {

                        handleJourneyOverdue(
                            context = context,
                            repository = repository,
                            journeyId = journeyId
                        )
                    }

                    ACTION_JOURNEY_GRACE_EXPIRED -> {

                        handleGracePeriodExpired(
                            context = context,
                            repository = repository,
                            journeyId = journeyId
                        )
                    }
                }

            } catch (e: Exception) {

                e.printStackTrace()

            } finally {

                pendingResult.finish()
            }
        }
    }

    private suspend fun handleJourneyOverdue(
        context: Context,
        repository: JourneyRepository,
        journeyId: String
    ) {

        val journey =
            repository.getJourneyById(
                journeyId
            )
                ?: return
        if (
            journey.status != "active"
        ) {
            return
        }

        val now =
            System.currentTimeMillis()

        if (
            now < journey.expectedArrivalTime
        ) {

            JourneyAlarmScheduler.scheduleOverdueAlarm(
                context = context,
                journeyId = journeyId,
                expectedArrivalTime =
                    journey.expectedArrivalTime
            )

            return
        }

        val gracePeriodEndTime =
            now + (
                    5 * 60 * 1000L
                    )

        val updated =
            repository.updateGracePeriod(
                journeyId =
                    journeyId,

                gracePeriodEndTime =
                    gracePeriodEndTime
            )

        if (updated) {

            JourneyAlarmScheduler
                .scheduleGracePeriodAlarm(
                    context = context,
                    journeyId = journeyId,
                    gracePeriodEndTime =
                        gracePeriodEndTime
                )
        }
    }

    private suspend fun handleGracePeriodExpired(
        context: Context,
        repository: JourneyRepository,
        journeyId: String
    ) {

        val journey =
            repository.getJourneyById(
                journeyId
            )
                ?: return

        if (
            journey.status != "overdue"
        ) {
            return
        }

        val now =
            System.currentTimeMillis()

        if (
            journey.gracePeriodEndTime <= 0L ||
            now < journey.gracePeriodEndTime
        ) {

            if (
                journey.gracePeriodEndTime > now
            ) {
                JourneyAlarmScheduler
                    .scheduleGracePeriodAlarm(
                        context = context,
                        journeyId = journeyId,
                        gracePeriodEndTime =
                            journey.gracePeriodEndTime
                    )
            }

            return
        }

        JourneyNotificationHelper
            .showGracePeriodExpiredNotification(
                context = context
            )
    }
}