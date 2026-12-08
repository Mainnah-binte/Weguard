package com.example.WGuard.data.repository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
data class AdminUser(
    val uid: String = "",
    val fullName: String = "",
    val email: String = "",
    val role: String = "user"
)
class AdminUsersRepository {
    private val firestore = FirebaseFirestore.getInstance()
    suspend fun getAllUsers(): Result<List<AdminUser>> {
        return try {
            val snapshot = firestore
                .collection("users")
                .get()
                .await()

            val users = snapshot.documents.mapNotNull { document ->

                val uid = document.getString("uid")
                    ?: document.id

                val fullName = document.getString("fullName")
                    ?: ""

                val email = document.getString("email")
                    ?: ""

                val role = document.getString("role")
                    ?: "user"

                if (role.lowercase() == "admin") {
                    return@mapNotNull null
                }
                AdminUser(
                    uid = uid,
                    fullName = fullName,
                    email = email,
                    role = role
                )
            }
            Result.success(users)
        } catch (e: Exception) {

            Result.failure(
                Exception(
                    e.message ?: "Unable to load users"
                )
            )
        }
    }
    suspend fun deleteUserData(uid: String): Result<Unit> {
        return try {
            firestore
                .collection("users")
                .document(uid)
                .delete()
                .await()

            Result.success(Unit)

        } catch (e: Exception) {

            Result.failure(
                Exception(
                    e.message ?: "Unable to delete user"
                )
            )
        }
    }
}