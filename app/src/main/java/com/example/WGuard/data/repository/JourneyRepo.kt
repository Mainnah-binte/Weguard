package com.example.WGuard.data.repository

import com.example.WGuard.data.model.Journey
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
class JourneyRepository {
    private val firestore =
        FirebaseFirestore.getInstance()
    private val auth =
        FirebaseAuth.getInstance()
    private val journeyCollection =
        firestore.collection("journeys")
    private val usersCollection =
        firestore.collection("users")
    private val connectionsCollection =
        firestore.collection("connections")
    private val notificationRepository =
        NotificationRepository()
    suspend fun startJourney(
        fromLocation: String,
        fromLatitude: Double?,
        fromLongitude: Double?,
        destination: String,
        startTime: Long,
        expectedArrivalTime: Long
    ): String {
        val userId =
            auth.currentUser?.uid
                ?: throw Exception(
                    "User is not logged in"
                )

        val document =
            journeyCollection.document()

        val connectionSnapshot =
            connectionsCollection
                .whereEqualTo(
                    "fromUserId",
                    userId
                )
                .whereEqualTo(
                    "status",
                    "accepted"
                )
                .whereEqualTo(
                    "canViewJourney",
                    true
                )
                .get()
                .await()

        val allowedViewerIds =
            connectionSnapshot.documents
                .mapNotNull { document ->
                    document.getString("toUserId")
                }
                .distinct()

        val journey =
            Journey(
                id = document.id,
                userId = userId,
                fromLocation = fromLocation,
                fromLatitude = fromLatitude ?: 0.0,
                fromLongitude = fromLongitude ?: 0.0,
                destination = destination,
                startTime = startTime,
                expectedArrivalTime = expectedArrivalTime,
                status = "active",
                gracePeriodEndTime = 0L,
                allowedViewerIds = allowedViewerIds
            )

        document
            .set(journey)
            .await()

        return document.id
    }
    suspend fun getActiveJourney(): Journey? {

        val userId =
            auth.currentUser?.uid
                ?: return null

        val snapshot =
            journeyCollection
                .whereEqualTo(
                    "userId",
                    userId
                )
                .get()
                .await()

        return snapshot.documents
            .mapNotNull { document ->

                document.toObject(
                    Journey::class.java
                )

            }
            .firstOrNull { journey ->

                journey.status ==
                        "active" ||

                        journey.status ==
                        "overdue"
            }
    }
    suspend fun getJourneyById(
        journeyId: String
    ): Journey? {

        val document =
            journeyCollection
                .document(journeyId)
                .get()
                .await()

        if (!document.exists()) {
            return null
        }

        return document.toObject(
            Journey::class.java
        )
    }

    suspend fun updateStatus(
        journeyId: String,
        status: String
    ) {
        val currentUserId =
            auth.currentUser?.uid
                ?: throw Exception(
                    "User is not logged in"
                )

        val journeyDocument =
            journeyCollection
                .document(journeyId)
                .get()
                .await()

        if (!journeyDocument.exists()) {

            throw Exception(
                "Journey not found"
            )
        }

        val journeyUserId =
            journeyDocument.getString(
                "userId"
            )

        if (
            journeyUserId !=
            currentUserId
        ) {

            throw Exception(
                "You cannot update this journey"
            )
        }

        journeyCollection
            .document(journeyId)
            .update(
                "status",
                status
            )
            .await()
    }

    suspend fun updateGracePeriod(
        journeyId: String,
        gracePeriodEndTime: Long
    ): Boolean {

        val currentUserId =
            auth.currentUser?.uid
                ?: throw Exception(
                    "User is not logged in"
                )

        val changedToOverdue =
            firestore.runTransaction { transaction ->

                val journeyReference =
                    journeyCollection
                        .document(journeyId)

                val journeyDocument =
                    transaction.get(
                        journeyReference
                    )

                if (!journeyDocument.exists()) {

                    throw Exception(
                        "Journey not found"
                    )
                }

                val journeyUserId =
                    journeyDocument.getString(
                        "userId"
                    )

                if (
                    journeyUserId !=
                    currentUserId
                ) {

                    throw Exception(
                        "You cannot update this journey"
                    )
                }

                val currentStatus =
                    journeyDocument.getString(
                        "status"
                    ) ?: "active"

                if (
                    currentStatus !=
                    "active"
                ) {

                    false

                } else {

                    transaction.update(

                        journeyReference,

                        mapOf(

                            "status" to
                                    "overdue",

                            "gracePeriodEndTime" to
                                    gracePeriodEndTime
                        )
                    )
                    true
                }

            }.await()

        if (!changedToOverdue) {
            return false
        }

        val userSnapshot =
            usersCollection
                .document(currentUserId)
                .get()
                .await()

        val userName =
            userSnapshot.getString(
                "fullName"
            ) ?: "User"

        val connectionSnapshot =
            connectionsCollection

                .whereEqualTo(
                    "fromUserId",
                    currentUserId
                )

                .whereEqualTo(
                    "status",
                    "accepted"
                )

                .whereEqualTo(
                    "receiveSafetyAlert",
                    true
                )

                .get()
                .await()

        val connectedUserIds =
            connectionSnapshot
                .documents
                .mapNotNull { document ->

                    document.getString(
                        "toUserId"
                    )
                }
                .distinct()

        for (
        connectedUserId
        in connectedUserIds
        ) {
            notificationRepository
                .createNotification(

                    userId = connectedUserId,
                    sourceUserId = currentUserId,
                    sourceUserName = userName,
                    title = "⚠️ Safety Alert",
                    message = "$userName's journey is overdue. They may need assistance.",
                    type = "journey_overdue",
                    relatedId = journeyId
                )
        }
        return true
    }
    suspend fun extendJourney(
        journeyId: String,
        newExpectedArrivalTime: Long
    ) {

        val currentUserId =
            auth.currentUser?.uid
                ?: throw Exception(
                    "User is not logged in"
                )

        val journeyDocument =
            journeyCollection
                .document(journeyId)
                .get()
                .await()

        if (!journeyDocument.exists()) {

            throw Exception(
                "Journey not found"
            )
        }

        val journeyUserId =
            journeyDocument.getString(
                "userId"
            )

        if (
            journeyUserId !=
            currentUserId
        ) {

            throw Exception(
                "You cannot update this journey"
            )
        }

        journeyCollection
            .document(journeyId)
            .update(

                mapOf(

                    "expectedArrivalTime" to newExpectedArrivalTime,
                    "status" to "active",
                    "gracePeriodEndTime" to 0L
                )
            )
            .await()
    }
    suspend fun completeJourney(
        journeyId: String
    ) {

        val currentUserId =
            auth.currentUser?.uid
                ?: throw Exception(
                    "User is not logged in"
                )

        val journeyDocument =
            journeyCollection
                .document(journeyId)
                .get()
                .await()

        if (!journeyDocument.exists()) {

            throw Exception(
                "Journey not found"
            )
        }

        val journeyUserId =
            journeyDocument.getString(
                "userId"
            )

        if (
            journeyUserId !=
            currentUserId
        ) {

            throw Exception(
                "You cannot update this journey"
            )
        }

        journeyCollection
            .document(journeyId)
            .update(

                mapOf(

                    "status" to "completed",
                    "gracePeriodEndTime" to 0L
                )

            )
            .await()
    }
    suspend fun sendNeedHelpNotification(
        journeyId: String
    ) {

        val currentUserId =
            auth.currentUser?.uid
                ?: throw Exception(
                    "User is not logged in"
                )

        val journeyDocument =
            journeyCollection
                .document(journeyId)
                .get()
                .await()

        if (!journeyDocument.exists()) {

            throw Exception(
                "Journey not found"
            )
        }

        val journeyUserId =
            journeyDocument.getString(
                "userId"
            )

        if (
            journeyUserId !=
            currentUserId
        ) {

            throw Exception(
                "You cannot update this journey"
            )
        }

        val userSnapshot =
            usersCollection
                .document(currentUserId)
                .get()
                .await()

        val userName =
            userSnapshot
                .getString(
                    "fullName"
                )
                ?: "User"

        val connectionSnapshot =
            connectionsCollection

                .whereEqualTo(
                    "fromUserId",
                    currentUserId
                )

                .whereEqualTo(
                    "status",
                    "accepted"
                )

                .whereEqualTo(
                    "receiveSafetyAlert",
                    true
                )
                .get()
                .await()

        val connectedUserIds =
            connectionSnapshot
                .documents
                .mapNotNull {

                    it.getString(
                        "toUserId"
                    )
                }
                .distinct()

        for (
        connectedUserId
        in connectedUserIds
        ) {
            notificationRepository
                .createNotification(

                    userId = connectedUserId,
                    sourceUserId = currentUserId,
                    sourceUserName = userName,
                    title = "🚨 Need Help",
                    message = "$userName needs help during their journey.",
                    type = "journey_need_help",
                    relatedId = journeyId
                )
        }
    }
}