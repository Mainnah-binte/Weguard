package com.example.WGuard.data.repository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
data class AdminConnection(
    val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val userEmail: String = "",
    val connectedUserId: String = "",
    val connectedUserName: String = "",
    val connectedUserEmail: String = "",
    val relationship: String = "",
    val status: String = "",
    val createdAt: Long = 0L
)
class AdminConnectionsRepository {
    private val firestore = FirebaseFirestore.getInstance()
    private val connectionsCollection = firestore.collection("connections")
    private val usersCollection = firestore.collection("users")
    suspend fun getAllConnections(): Result<List<AdminConnection>> {
        return try {
            val result =
                connectionsCollection
                    .get()
                    .await()
            val connections = mutableListOf<AdminConnection>()
            for (document in result.documents) {
                val fromUserId =
                    document.getString("fromUserId")
                        ?: continue

                val toUserId =
                    document.getString("toUserId")
                        ?: continue

                val relationship =
                    document.getString("relationship")
                        ?: ""

                val status =
                    document.getString("status")
                        ?: "unknown"

                val createdAt =
                    document.getLong("createdAt")
                        ?: 0L

                val fromUserDocument =
                    usersCollection
                        .document(fromUserId)
                        .get()
                        .await()

                val fromUserName =
                    fromUserDocument
                        .getString("fullName")
                        ?: "Unknown"

                val fromUserEmail =
                    fromUserDocument
                        .getString("email")
                        ?: ""

                val toUserDocument =
                    usersCollection
                        .document(toUserId)
                        .get()
                        .await()

                val toUserName =
                    toUserDocument
                        .getString("fullName")
                        ?: "Unknown"

                val toUserEmail =
                    toUserDocument
                        .getString("email")
                        ?: ""

                connections.add(
                    AdminConnection(
                        id = document.id,
                        userId = fromUserId,
                        userName = fromUserName,
                        userEmail = fromUserEmail,
                        connectedUserId = toUserId,
                        connectedUserName = toUserName,
                        connectedUserEmail = toUserEmail,
                        relationship = relationship,
                        status = status,
                        createdAt = createdAt
                    )
                )
            }
            Result.success(connections)
        } catch (e: Exception) {
            Result.failure(
                Exception(
                    e.message
                        ?: "Failed to load connections"
                )
            )
        }
    }
    suspend fun removeConnection(
        connectionId: String
    ): Result<Unit> {
        return try {
            if (connectionId.isBlank()) {
                return Result.failure(
                    Exception("Invalid connection")
                )
            }
            connectionsCollection
                .document(connectionId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(
                Exception(
                    e.message
                        ?: "Failed to remove connection"
                )
            )
        }
    }
}