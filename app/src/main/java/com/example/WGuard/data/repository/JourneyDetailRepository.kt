package com.example.WGuard.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
data class JourneyDetailData(
    val journeyId: String = "",
    val userId: String = "",
    val userName: String = "",
    val fromLocation: String = "",
    val destination: String = "",
    val fromLatitude: Double = 0.0,
    val fromLongitude: Double = 0.0,
    val destinationLatitude: Double = 0.0,
    val destinationLongitude: Double = 0.0,
    val startTime: Long = 0L,
    val expectedArrivalTime: Long = 0L,
    val gracePeriodEndTime: Long = 0L,
    val status: String = "",
    val lastLatitude: Double? = null,
    val lastLongitude: Double? = null,
    val lastAccuracy: Float? = null,
    val lastLocationUpdatedAt: Long = 0L,
    val isLocationSharing: Boolean = false
)
class JourneyDetailRepository {
    private val firestore =
        FirebaseFirestore.getInstance()
    private val auth =
        FirebaseAuth.getInstance()
    private val journeysCollection =
        firestore.collection("journeys")
    private val usersCollection =
        firestore.collection("users")
    private val connectionsCollection =
        firestore.collection("connections")
    private val liveLocationCollection =
        firestore.collection("live_locations")
    suspend fun getJourneyById(
        journeyId: String
    ): Result<JourneyDetailData> {
        return try {
            val currentUserId =
                auth.currentUser?.uid
                    ?: throw Exception(
                        "User is not logged in"
                    )

            if (journeyId.isBlank()) {
                throw Exception(
                    "Invalid journey ID"
                )
            }

            val journeyDocument =
                journeysCollection
                    .document(journeyId)
                    .get()
                    .await()

            if (!journeyDocument.exists()) {

                throw Exception(
                    "Journey not found"
                )
            }

            val journeyUserId =
                journeyDocument.getString("userId")
                    ?: journeyDocument.getString("fromUserId")
                    ?: throw Exception(
                        "Journey owner not found"
                    )

            if (journeyUserId != currentUserId) {

                val connectionSnapshot =
                    connectionsCollection
                        .whereEqualTo(
                            "fromUserId",
                            journeyUserId
                        )
                        .whereEqualTo(
                            "toUserId",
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
                        .limit(1)
                        .get()
                        .await()

                if (connectionSnapshot.isEmpty) {

                    throw Exception(
                        "You do not have permission to view this journey"
                    )
                }
            }

            val userSnapshot =
                usersCollection
                    .document(journeyUserId)
                    .get()
                    .await()

            val userName =
                userSnapshot.getString("fullName")
                    ?: "Connected Person"

            val fromLatitude =
                journeyDocument.getDouble(
                    "fromLatitude"
                ) ?: 0.0

            val fromLongitude =
                journeyDocument.getDouble(
                    "fromLongitude"
                ) ?: 0.0

            val destinationLatitude =
                journeyDocument.getDouble(
                    "destinationLatitude"
                )
                    ?: journeyDocument.getDouble(
                        "toLatitude"
                    )
                    ?: 0.0

            val destinationLongitude =
                journeyDocument.getDouble(
                    "destinationLongitude"
                )
                    ?: journeyDocument.getDouble(
                        "toLongitude"
                    )
                    ?: 0.0

            var lastLatitude: Double? = null
            var lastLongitude: Double? = null
            var lastAccuracy: Float? = null
            var lastLocationUpdatedAt = 0L
            var isLocationSharing = false

            try {
                val locationDocument =
                    liveLocationCollection
                        .document(journeyUserId)
                        .get()
                        .await()

                if (locationDocument.exists()) {

                    lastLatitude =
                        locationDocument.getDouble(
                            "latitude"
                        )

                    lastLongitude =
                        locationDocument.getDouble(
                            "longitude"
                        )

                    lastAccuracy =
                        locationDocument
                            .getDouble("accuracy")
                            ?.toFloat()

                    lastLocationUpdatedAt =
                        locationDocument.getLong(
                            "updatedAt"
                        ) ?: 0L

                    isLocationSharing =
                        locationDocument.getBoolean(
                            "isSharing"
                        ) ?: false
                }

            } catch (_: Exception) {
            }

            val journey =
                JourneyDetailData(

                    journeyId =
                        journeyDocument.id,

                    userId =
                        journeyUserId,

                    userName =
                        userName,

                    fromLocation =
                        journeyDocument.getString(
                            "fromLocation"
                        ) ?: "",

                    destination =
                        journeyDocument.getString(
                            "destination"
                        ) ?: "",

                    fromLatitude =
                        fromLatitude,

                    fromLongitude =
                        fromLongitude,

                    destinationLatitude =
                        destinationLatitude,

                    destinationLongitude =
                        destinationLongitude,

                    startTime =
                        journeyDocument.getLong(
                            "startTime"
                        ) ?: 0L,

                    expectedArrivalTime =
                        journeyDocument.getLong(
                            "expectedArrivalTime"
                        ) ?: 0L,

                    gracePeriodEndTime =
                        journeyDocument.getLong(
                            "gracePeriodEndTime"
                        ) ?: 0L,

                    status =
                        journeyDocument.getString(
                            "status"
                        ) ?: "",

                    lastLatitude =
                        lastLatitude,

                    lastLongitude =
                        lastLongitude,

                    lastAccuracy =
                        lastAccuracy,

                    lastLocationUpdatedAt =
                        lastLocationUpdatedAt,

                    isLocationSharing =
                        isLocationSharing
                )
            Result.success(
                journey
            )
        } catch (e: Exception) {
            Result.failure(
                e
            )
        }
    }
}