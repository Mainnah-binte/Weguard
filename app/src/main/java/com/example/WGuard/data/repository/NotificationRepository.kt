package com.example.WGuard.data.repository

import com.example.WGuard.data.model.Notification
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
class NotificationRepository {
    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val notificationsCollection = firestore.collection("notifications")
    suspend fun createNotification(
        userId: String,
        sourceUserId: String,
        sourceUserName: String,
        title: String,
        message: String,
        type: String,
        relatedId: String
    ): Result<Unit> {

        return try {

            val document =
                notificationsCollection.document()

            val notification =
                hashMapOf(

                    "id" to document.id,
                    "userId" to userId,
                    "sourceUserId" to sourceUserId,
                    "sourceUserName" to sourceUserName,
                    "title" to title.trim(),
                    "message" to message.trim(),
                    "type" to type.trim(),
                    "relatedId" to relatedId.trim(),
                    "isRead" to false,
                    "createdAt" to System.currentTimeMillis()
                )
            document
                .set(notification)
                .await()

            Result.success(Unit)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    suspend fun getMyNotifications():
            Result<List<Notification>> {

        return try {

            val currentUserId =
                auth.currentUser?.uid
                    ?: return Result.success(
                        emptyList()
                    )

            val snapshot =
                notificationsCollection
                    .whereEqualTo(
                        "userId",
                        currentUserId
                    )
                    .get()
                    .await()

            val notifications =
                snapshot.documents
                    .map { document ->

                        Notification(

                            id = document.id,
                            userId = document.getString("userId") ?: "",
                            sourceUserId = document.getString("sourceUserId") ?: "",
                            sourceUserName = document.getString("sourceUserName") ?: "",
                            title = document.getString("title") ?: "",
                            message = document.getString("message") ?: "",
                            type = document.getString("type") ?: "",
                            relatedId = document.getString("relatedId") ?: "",
                            isRead = document.getBoolean("isRead") ?: false,
                            createdAt = document.getLong("createdAt") ?: 0L
                        )
                    }
                    .sortedByDescending {
                        it.createdAt
                    }

            Result.success(
                notifications
            )

        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    suspend fun markAsRead(
        notificationId: String
    ): Result<Unit> {

        return try {

            val currentUserId =
                auth.currentUser?.uid
                    ?: throw Exception(
                        "User is not logged in"
                    )

            val notificationReference =
                notificationsCollection
                    .document(notificationId)

            val document =
                notificationReference
                    .get()
                    .await()

            if (!document.exists()) {

                throw Exception(
                    "Notification not found"
                )
            }

            val ownerId =
                document.getString(
                    "userId"
                )

            if (ownerId != currentUserId) {

                throw Exception(
                    "You cannot update this notification"
                )
            }

            notificationReference
                .update(
                    "isRead",
                    true
                )
                .await()

            Result.success(Unit)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    suspend fun markAllAsRead():
            Result<Unit> {

        return try {

            val currentUserId =
                auth.currentUser?.uid
                    ?: throw Exception(
                        "User is not logged in"
                    )

            val snapshot =
                notificationsCollection
                    .whereEqualTo(
                        "userId",
                        currentUserId
                    )
                    .whereEqualTo(
                        "isRead",
                        false
                    )
                    .get()
                    .await()

            if (snapshot.isEmpty) {

                return Result.success(
                    Unit
                )
            }

            val batch = firestore.batch()

            snapshot.documents.forEach { document ->

                batch.update(
                    document.reference,
                    "isRead",
                    true
                )
            }

            batch.commit()
                .await()

            Result.success(Unit)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    suspend fun deleteNotification(
        notificationId: String
    ): Result<Unit> {

        return try {

            val currentUserId =
                auth.currentUser?.uid
                    ?: throw Exception(
                        "User is not logged in"
                    )

            val notificationReference =
                notificationsCollection
                    .document(notificationId)

            val document =
                notificationReference
                    .get()
                    .await()

            if (!document.exists()) {

                throw Exception(
                    "Notification not found"
                )
            }

            val ownerId =
                document.getString(
                    "userId"
                )

            if (ownerId != currentUserId) {

                throw Exception(
                    "You cannot delete this notification"
                )
            }

            notificationReference
                .delete()
                .await()

            Result.success(Unit)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}