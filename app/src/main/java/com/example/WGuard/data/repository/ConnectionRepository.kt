package com.example.WGuard.data.repository

import com.example.WGuard.data.model.Connection
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
data class TrustedContact(
    val connection: Connection,
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val profileImageUrl: String? = null
)
class ConnectionRepository {
    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val connectionsCollection = firestore.collection("connections")
    private val usersCollection = firestore.collection("users")
    suspend fun findUserByEmail(email: String): String? {
        val snapshot = usersCollection
            .whereEqualTo("email", email.trim().lowercase())
            .limit(1)
            .get()
            .await()
        return snapshot.documents.firstOrNull()?.id
    }
    suspend fun addTrustedContact(
        contactUserId: String,
        relationship: String
    ) {
        val currentUserId = auth.currentUser?.uid
            ?: throw Exception("User is not logged in")

        if (currentUserId == contactUserId) {
            throw Exception("You cannot add yourself")
        }

        val existingConnection = connectionsCollection
            .whereEqualTo("fromUserId", currentUserId)
            .whereEqualTo("toUserId", contactUserId)
            .get()
            .await()

        if (!existingConnection.isEmpty) {
            throw Exception("This person is already added")
        }

        val connectionId = connectionsCollection.document().id
        val connection = Connection(
            id = connectionId,
            fromUserId = currentUserId,
            toUserId = contactUserId,
            relationship = relationship,
            status = "pending",
            isPrimaryEmergencyContact = false
        )
        connectionsCollection
            .document(connectionId)
            .set(connection)
            .await()
    }
    suspend fun getTrustedContacts(): List<TrustedContact> {
        val currentUserId = auth.currentUser?.uid
            ?: return emptyList()

        val snapshot = connectionsCollection
            .whereEqualTo("fromUserId", currentUserId)
            .whereEqualTo("status", "accepted")
            .get()
            .await()

        return snapshot.documents.mapNotNull { document ->

            val connection =
                document.toObject(Connection::class.java)
                    ?: return@mapNotNull null

            val userSnapshot =
                usersCollection
                    .document(connection.toUserId)
                    .get()
                    .await()

            val name =
                userSnapshot.getString("fullName") ?: ""

            val email =
                userSnapshot.getString("email") ?: ""

            val phone =
                userSnapshot.getString("phone") ?: ""

            val profileImageUrl =
                userSnapshot.getString("profileImageUrl")

            TrustedContact(
                connection = connection,
                name = name,
                email = email,
                phone = phone,
                profileImageUrl = profileImageUrl
            )
        }
    }
    suspend fun getConnectedPeople(): List<TrustedContact> {
        val currentUserId = auth.currentUser?.uid
            ?: return emptyList()

        val snapshot = connectionsCollection
            .whereEqualTo("toUserId", currentUserId)
            .whereEqualTo("status", "accepted")
            .get()
            .await()

        return snapshot.documents.mapNotNull { document ->

            val connection =
                document.toObject(Connection::class.java)
                    ?: return@mapNotNull null

            val userSnapshot =
                usersCollection
                    .document(connection.fromUserId)
                    .get()
                    .await()

            val name =
                userSnapshot.getString("fullName") ?: ""

            val email =
                userSnapshot.getString("email") ?: ""

            val phone =
                userSnapshot.getString("phone") ?: ""

            val profileImageUrl =
                userSnapshot.getString("profileImageUrl")

            TrustedContact(
                connection = connection,
                name = name,
                email = email,
                phone = phone,
                profileImageUrl = profileImageUrl
            )
        }
    }
    suspend fun acceptConnection(connectionId: String) {
        connectionsCollection
            .document(connectionId)
            .update("status", "accepted")
            .await()
    }
    suspend fun rejectConnection(connectionId: String) {
        connectionsCollection
            .document(connectionId)
            .delete()
            .await()
    }
    suspend fun removeConnection(connectionId: String) {

        val currentUserId =
            auth.currentUser?.uid
                ?: throw Exception("User is not logged in")

        val document =
            connectionsCollection
                .document(connectionId)
                .get()
                .await()

        if (!document.exists()) {
            throw Exception("Connection not found")
        }

        val connection =
            document.toObject(Connection::class.java)

        if (connection?.fromUserId != currentUserId) {
            throw Exception("You cannot remove this connection")
        }

        connectionsCollection
            .document(connectionId)
            .delete()
            .await()
    }
    suspend fun getPendingRequests(): List<TrustedContact> {

        val currentUserId =
            auth.currentUser?.uid
                ?: return emptyList()

        val snapshot = connectionsCollection
            .whereEqualTo("toUserId", currentUserId)
            .whereEqualTo("status", "pending")
            .get()
            .await()

        return snapshot.documents.mapNotNull { document ->

            val connection =
                document.toObject(Connection::class.java)
                    ?: return@mapNotNull null

            val userSnapshot =
                usersCollection
                    .document(connection.fromUserId)
                    .get()
                    .await()

            val name =
                userSnapshot.getString("fullName") ?: ""

            val email =
                userSnapshot.getString("email") ?: ""

            val phone =
                userSnapshot.getString("phone") ?: ""

            val profileImageUrl =
                userSnapshot.getString("profileImageUrl")

            TrustedContact(
                connection = connection,
                name = name,
                email = email,
                phone = phone,
                profileImageUrl = profileImageUrl
            )
        }
    }
    suspend fun updatePermissions(
        connectionId: String,
        canViewLocation: Boolean,
        canViewJourney: Boolean,
        receiveSOS: Boolean,
        receiveSafetyAlert: Boolean
    ) {
        connectionsCollection
            .document(connectionId)
            .update(
                mapOf(
                    "canViewLocation" to canViewLocation,
                    "canViewJourney" to canViewJourney,
                    "receiveSOS" to receiveSOS,
                    "receiveSafetyAlert" to receiveSafetyAlert
                )
            )
            .await()
    }
    suspend fun getSOSContacts(): List<TrustedContact> {

        val currentUserId =
            auth.currentUser?.uid
                ?: return emptyList()

        val snapshot = connectionsCollection
            .whereEqualTo("fromUserId", currentUserId)
            .whereEqualTo("status", "accepted")
            .whereEqualTo("receiveSOS", true)
            .get()
            .await()

        return snapshot.documents.mapNotNull { document ->

            val connection =
                document.toObject(Connection::class.java)
                    ?: return@mapNotNull null

            val userSnapshot =
                usersCollection
                    .document(connection.toUserId)
                    .get()
                    .await()

            val name =
                userSnapshot.getString("fullName") ?: ""

            val email =
                userSnapshot.getString("email") ?: ""

            val phone =
                userSnapshot.getString("phone") ?: ""

            val profileImageUrl =
                userSnapshot.getString("profileImageUrl")

            TrustedContact(
                connection = connection,
                name = name,
                email = email,
                phone = phone,
                profileImageUrl = profileImageUrl
            )
        }
    }
    suspend fun getLocationSharingContacts(): List<TrustedContact> {

        val currentUserId =
            auth.currentUser?.uid
                ?: return emptyList()

        val snapshot = connectionsCollection
            .whereEqualTo("fromUserId", currentUserId)
            .whereEqualTo("status", "accepted")
            .whereEqualTo("canViewLocation", true)
            .get()
            .await()

        return snapshot.documents.mapNotNull { document ->

            val connection =
                document.toObject(Connection::class.java)
                    ?: return@mapNotNull null

            val userSnapshot =
                usersCollection
                    .document(connection.toUserId)
                    .get()
                    .await()

            val name =
                userSnapshot.getString("fullName") ?: "Unknown"

            val email =
                userSnapshot.getString("email") ?: ""

            val phone =
                userSnapshot.getString("phone") ?: ""

            val profileImageUrl =
                userSnapshot.getString("profileImageUrl")

            TrustedContact(
                connection = connection,
                name = name,
                email = email,
                phone = phone,
                profileImageUrl = profileImageUrl
            )
        }
    }
    suspend fun setPrimaryEmergencyContact(
        connectionId: String
    ) {

        val currentUserId =
            auth.currentUser?.uid
                ?: throw Exception("User is not logged in")

        val selectedDocument =
            connectionsCollection
                .document(connectionId)
                .get()
                .await()

        if (!selectedDocument.exists()) {
            throw Exception("Connection not found")
        }

        val selectedConnection =
            selectedDocument.toObject(Connection::class.java)
                ?: throw Exception("Invalid connection")

        if (selectedConnection.fromUserId != currentUserId) {
            throw Exception("You cannot select this contact")
        }

        if (selectedConnection.status != "accepted") {
            throw Exception("Only accepted contacts can be primary")
        }

        val existingConnections =
            connectionsCollection
                .whereEqualTo("fromUserId", currentUserId)
                .whereEqualTo("status", "accepted")
                .get()
                .await()

        for (document in existingConnections.documents) {

            if (document.id != connectionId) {

                document.reference
                    .update("isPrimaryEmergencyContact", false)
                    .await()
            }
        }

        connectionsCollection
            .document(connectionId)
            .update(
                mapOf(
                    "isPrimaryEmergencyContact" to true,
                    "receiveSOS" to true
                )
            )
            .await()
    }
    suspend fun removePrimaryEmergencyContact(
        connectionId: String
    ) {

        val currentUserId =
            auth.currentUser?.uid
                ?: throw Exception("User is not logged in")

        val document =
            connectionsCollection
                .document(connectionId)
                .get()
                .await()

        if (!document.exists()) {
            throw Exception("Connection not found")
        }

        val connection =
            document.toObject(Connection::class.java)
                ?: throw Exception("Invalid connection")

        if (connection.fromUserId != currentUserId) {
            throw Exception("You cannot update this contact")
        }

        connectionsCollection
            .document(connectionId)
            .update(
                "isPrimaryEmergencyContact",
                false
            )
            .await()
    }
    suspend fun getPrimaryEmergencyContact(): TrustedContact? {

        val currentUserId =
            auth.currentUser?.uid
                ?: return null

        val snapshot = connectionsCollection
            .whereEqualTo("fromUserId", currentUserId)
            .whereEqualTo("status", "accepted")
            .whereEqualTo("isPrimaryEmergencyContact", true)
            .limit(1)
            .get()
            .await()

        val document =
            snapshot.documents.firstOrNull()
                ?: return null

        val connection =
            document.toObject(Connection::class.java)
                ?: return null

        val userSnapshot =
            usersCollection
                .document(connection.toUserId)
                .get()
                .await()

        val name =
            userSnapshot.getString("fullName") ?: ""

        val email =
            userSnapshot.getString("email") ?: ""

        val phone =
            userSnapshot.getString("phone") ?: ""

        val profileImageUrl =
            userSnapshot.getString("profileImageUrl")

        return TrustedContact(
            connection = connection,
            name = name,
            email = email,
            phone = phone,
            profileImageUrl = profileImageUrl
        )
    }
}