package com.example.WGuard.data.repository

import com.example.WGuard.data.model.LiveLocation
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.tasks.await
class LiveLocationRepository {
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()
    private val liveLocationCollection =
        firestore.collection("live_locations")
    private val connectionsCollection =
        firestore.collection("connections")
    private val usersCollection =
        firestore.collection("users")
    suspend fun startSharing(
        latitude: Double,
        longitude: Double,
        accuracy: Float,
        receiverIds: Set<String>
    ): Result<Unit> {

        return try {

            val currentUser =
                auth.currentUser
                    ?: return Result.failure(
                        Exception("User is not logged in")
                    )

            if (receiverIds.isEmpty()) {

                return Result.failure(
                    Exception("Please select at least one contact")
                )
            }

            val userDocument =
                usersCollection
                    .document(currentUser.uid)
                    .get()
                    .await()

            val userName =
                userDocument.getString("fullName")
                    ?: "User"

            val allowedViewerIds =
                mutableSetOf<String>()

            for (receiverId in receiverIds) {

                if (receiverId.isBlank()) {
                    continue
                }

                if (receiverId == currentUser.uid) {
                    continue
                }

                val connectionSnapshot =
                    connectionsCollection
                        .whereEqualTo(
                            "fromUserId",
                            currentUser.uid
                        )
                        .whereEqualTo(
                            "toUserId",
                            receiverId
                        )
                        .whereEqualTo(
                            "status",
                            "accepted"
                        )
                        .limit(1)
                        .get()
                        .await()

                if (connectionSnapshot.isEmpty) {
                    return Result.failure(
                        Exception(
                            "Selected person is not an accepted connection"
                        )
                    )
                }

                val connection =
                    connectionSnapshot.documents.first()

                val canViewLocation =
                    connection.getBoolean(
                        "canViewLocation"
                    ) ?: false

                if (!canViewLocation) {

                    return Result.failure(
                        Exception(
                            "Location viewing permission is disabled for one of the selected contacts"
                        )
                    )
                }
                allowedViewerIds.add(receiverId)
            }

            if (allowedViewerIds.isEmpty()) {

                return Result.failure(
                    Exception(
                        "No valid contact was selected"
                    )
                )
            }

            val liveLocation =
                LiveLocation(
                    userId = currentUser.uid,
                    userName = userName,
                    latitude = latitude,
                    longitude = longitude,
                    accuracy = accuracy,
                    isSharing = true,
                    updatedAt = System.currentTimeMillis()
                )

            val liveLocationData =
                hashMapOf<String, Any>(
                    "userId" to liveLocation.userId,
                    "userName" to liveLocation.userName,
                    "latitude" to liveLocation.latitude,
                    "longitude" to liveLocation.longitude,
                    "accuracy" to liveLocation.accuracy,
                    "isSharing" to liveLocation.isSharing,
                    "updatedAt" to liveLocation.updatedAt,
                    "allowedViewerIds" to allowedViewerIds.toList()
                )

            liveLocationCollection
                .document(currentUser.uid)
                .set(liveLocationData)
                .await()

            Result.success(Unit)

        } catch (e: Exception) {
            Result.failure(
                Exception(
                    e.message
                        ?: "Failed to start live location sharing"
                )
            )
        }
    }

    suspend fun updateLocation(
        latitude: Double,
        longitude: Double,
        accuracy: Float
    ): Result<Unit> {

        return try {

            val currentUser =
                auth.currentUser
                    ?: return Result.failure(
                        Exception("User is not logged in")
                    )

            val document =
                liveLocationCollection
                    .document(currentUser.uid)
                    .get()
                    .await()

            if (!document.exists()) {

                return Result.failure(
                    Exception(
                        "Live location sharing has not been started"
                    )
                )
            }

            val isSharing =
                document.getBoolean("isSharing")
                    ?: false

            if (!isSharing) {

                return Result.failure(
                    Exception(
                        "Live location sharing is not active"
                    )
                )
            }

            liveLocationCollection
                .document(currentUser.uid)
                .update(
                    mapOf(
                        "latitude" to latitude,
                        "longitude" to longitude,
                        "accuracy" to accuracy,
                        "updatedAt" to System.currentTimeMillis(),
                        "isSharing" to true
                    )
                )
                .await()

            Result.success(Unit)

        } catch (e: Exception) {

            Result.failure(
                Exception(
                    e.message
                        ?: "Failed to update location"
                )
            )
        }
    }

    suspend fun stopSharing(): Result<Unit> {

        return try {

            val currentUser =
                auth.currentUser
                    ?: return Result.failure(
                        Exception("User is not logged in")
                    )

            val document =
                liveLocationCollection
                    .document(currentUser.uid)
                    .get()
                    .await()

            if (!document.exists()) {
                return Result.success(Unit)
            }

            liveLocationCollection
                .document(currentUser.uid)
                .update(
                    mapOf(
                        "isSharing" to false,
                        "updatedAt" to System.currentTimeMillis()
                    )
                )
                .await()

            Result.success(Unit)

        } catch (e: Exception) {

            Result.failure(
                Exception(
                    e.message
                        ?: "Failed to stop live location sharing"
                )
            )
        }
    }
    suspend fun getLiveLocation(
        userId: String
    ): Result<LiveLocation?> {

        return try {

            val currentUser =
                auth.currentUser
                    ?: return Result.failure(
                        Exception("User is not logged in")
                    )

            if (currentUser.uid == userId) {

                val document =
                    liveLocationCollection
                        .document(userId)
                        .get()
                        .await()

                if (!document.exists()) {
                    return Result.success(null)
                }

                val location =
                    document.toObject(
                        LiveLocation::class.java
                    )

                return Result.success(location)
            }

            val document =
                liveLocationCollection
                    .document(userId)
                    .get()
                    .await()

            if (!document.exists()) {
                return Result.success(null)
            }

            val isSharing =
                document.getBoolean("isSharing")
                    ?: false

            if (!isSharing) {
                return Result.success(null)
            }

            val allowedViewerIds =
                document.get("allowedViewerIds")
                        as? List<*>
                    ?: emptyList<Any>()

            val hasAccess =
                allowedViewerIds.contains(
                    currentUser.uid
                )

            if (!hasAccess) {

                return Result.failure(
                    Exception(
                        "You do not have permission to view this location"
                    )
                )
            }

            val location =
                document.toObject(
                    LiveLocation::class.java
                )

            Result.success(location)

        } catch (e: Exception) {

            Result.failure(
                Exception(
                    e.message
                        ?: "Failed to load live location"
                )
            )
        }
    }
    fun observeLiveLocation(
        userId: String,
        onLocationChanged: (LiveLocation?) -> Unit,
        onError: (Exception) -> Unit
    ): ListenerRegistration {

        return liveLocationCollection
            .document(userId)
            .addSnapshotListener { snapshot, error ->

                if (error != null) {

                    onError(error)

                    return@addSnapshotListener
                }

                if (
                    snapshot == null ||
                    !snapshot.exists()
                ) {

                    onLocationChanged(null)

                    return@addSnapshotListener
                }

                val isSharing =
                    snapshot.getBoolean("isSharing")
                        ?: false

                if (!isSharing) {

                    onLocationChanged(null)

                    return@addSnapshotListener
                }

                val location =
                    snapshot.toObject(
                        LiveLocation::class.java
                    )

                onLocationChanged(location)
            }
    }
}