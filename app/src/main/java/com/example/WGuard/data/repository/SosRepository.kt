package com.example.WGuard.data.repository

import com.example.WGuard.data.model.SosAlert
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
data class SosEmergencyResult(
    val alertId: String,
    val userName: String,
    val latitude: Double,
    val longitude: Double,
    val primaryContactPhone: String?,
    val contactPhones: List<String>
)
class SosRepository {
    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val sosCollection = firestore.collection("sos_alerts")
    private val usersCollection = firestore.collection("users")
    private val connectionsCollection = firestore.collection("connections")
    private val notificationRepository = NotificationRepository()
    private val connectionRepository = ConnectionRepository()

    suspend fun createSosAlert(
        latitude: Double,
        longitude: Double,
        message: String =
            "Emergency assistance needed"
    ): SosEmergencyResult {

        val currentUser =
            auth.currentUser
                ?: throw Exception(
                    "User is not logged in"
                )

        val userId =
            currentUser.uid

        val userSnapshot =
            usersCollection
                .document(userId)
                .get()
                .await()

        val userName =
            userSnapshot
                .getString("fullName")
                ?: "User"

        val alertId =
            sosCollection
                .document()
                .id

        val sosAlert =
            SosAlert(
                id = alertId,
                userId = userId,
                userName = userName,
                latitude = latitude,
                longitude = longitude,
                message = message,
                status = "active",
                createdAt = System.currentTimeMillis()
            )

        sosCollection
            .document(alertId)
            .set(sosAlert)
            .await()

        val sosContacts =
            connectionRepository
                .getSOSContacts()

        for (contact in sosContacts) {

            notificationRepository
                .createNotification(
                    userId = contact.connection.toUserId,
                    sourceUserId = userId,
                    sourceUserName = userName,
                    title = "🚨 SOS Alert",
                    message = "$userName has sent an SOS alert and may need help.",
                    type = "sos",
                    relatedId = alertId
                )
        }

        val contactPhones =
            sosContacts
                .map {
                    it.phone.trim()
                }
                .filter {
                    it.isNotBlank()
                }
                .distinct()

        val primaryContact =
            connectionRepository
                .getPrimaryEmergencyContact()

        val primaryContactPhone =
            primaryContact
                ?.phone
                ?.trim()
                ?.takeIf {
                    it.isNotBlank()
                }

        return SosEmergencyResult(

            alertId = alertId,
            userName = userName,
            latitude = latitude,
            longitude = longitude,
            primaryContactPhone = primaryContactPhone,
            contactPhones = contactPhones
        )
    }
    suspend fun getMyActiveSosAlerts():
            List<SosAlert> {

        val currentUserId =
            auth.currentUser?.uid
                ?: return emptyList()

        val snapshot =
            sosCollection
                .whereEqualTo(
                    "userId",
                    currentUserId
                )
                .whereEqualTo(
                    "status",
                    "active"
                )
                .get()
                .await()

        return snapshot.documents
            .mapNotNull { document ->

                document.toObject(
                    SosAlert::class.java
                )
            }
    }

    suspend fun getSosAlertById(
        alertId: String
    ): SosAlert? {

        if (alertId.isBlank()) {
            return null
        }

        val currentUserId =
            auth.currentUser?.uid
                ?: throw Exception(
                    "User is not logged in"
                )

        val document =
            sosCollection
                .document(alertId)
                .get()
                .await()

        if (!document.exists()) {

            return null
        }

        val alert =
            document.toObject(
                SosAlert::class.java
            )
                ?: return null

        val alertUserId =
            document.getString(
                "userId"
            )
                ?: alert.userId

        if (
            alertUserId ==
            currentUserId
        ) {

            return alert
        }

        val connectionSnapshot =
            connectionsCollection

                .whereEqualTo(
                    "fromUserId",
                    alertUserId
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
                    "receiveSOS",
                    true
                )

                .limit(1)
                .get()
                .await()

        if (
            connectionSnapshot.isEmpty
        ) {

            throw Exception(
                "You do not have permission to view this SOS alert"
            )
        }
        return alert
    }
    suspend fun resolveSosAlert(
        alertId: String
    ) {

        val currentUserId =
            auth.currentUser?.uid
                ?: throw Exception(
                    "User is not logged in"
                )

        if (alertId.isBlank()) {

            throw Exception(
                "Invalid SOS alert"
            )
        }

        val alertDocument =
            sosCollection
                .document(alertId)
                .get()
                .await()

        if (!alertDocument.exists()) {

            throw Exception(
                "SOS alert not found"
            )
        }

        val alertUserId =
            alertDocument.getString(
                "userId"
            )

        if (
            alertUserId !=
            currentUserId
        ) {

            throw Exception(
                "You cannot resolve this SOS alert"
            )
        }

        val currentStatus =
            alertDocument.getString(
                "status"
            )
                ?: "active"

        if (
            currentStatus ==
            "resolved"
        ) {

            return
        }

        sosCollection
            .document(alertId)
            .update(
                "status",
                "resolved"
            )
            .await()
    }
    suspend fun getReceivedSosAlerts():
            List<SosAlert> {

        val currentUserId =
            auth.currentUser?.uid
                ?: return emptyList()

        val connectionSnapshot =
            connectionsCollection

                .whereEqualTo(
                    "toUserId",
                    currentUserId
                )

                .whereEqualTo(
                    "status",
                    "accepted"
                )

                .whereEqualTo(
                    "receiveSOS",
                    true
                )

                .get()
                .await()

        val connectedUserIds =
            connectionSnapshot
                .documents
                .mapNotNull {
                    it.getString(
                        "fromUserId"
                    )
                }
                .distinct()

        if (
            connectedUserIds.isEmpty()
        ) {

            return emptyList()
        }

        val alerts =
            mutableListOf<SosAlert>()

        connectedUserIds
            .chunked(30)
            .forEach { userIdChunk ->

                val snapshot =
                    sosCollection

                        .whereIn(
                            "userId",
                            userIdChunk
                        )

                        .whereEqualTo(
                            "status",
                            "active"
                        )

                        .get()
                        .await()

                alerts.addAll(

                    snapshot.documents
                        .mapNotNull { document ->

                            document.toObject(
                                SosAlert::class.java
                            )
                        }
                )
            }

        return alerts
            .sortedByDescending {
                it.createdAt
            }
    }

    suspend fun getMySosHistory():
            List<SosAlert> {

        val currentUserId =
            auth.currentUser?.uid
                ?: return emptyList()

        val snapshot =
            sosCollection

                .whereEqualTo(
                    "userId",
                    currentUserId
                )

                .whereEqualTo(
                    "status",
                    "resolved"
                )

                .get()
                .await()

        return snapshot.documents

            .mapNotNull { document ->

                document.toObject(
                    SosAlert::class.java
                )
            }

            .sortedByDescending {
                it.createdAt
            }
    }
}