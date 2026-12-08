package com.example.WGuard.data.repository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
class AdminRepository {
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()
    suspend fun checkAdminRole(): Result<Boolean> {
        return try {
            val currentUser = auth.currentUser
                ?: return Result.failure(
                    Exception("User is not logged in")
                )

            val uid = currentUser.uid

            val document = firestore
                .collection("users")
                .document(uid)
                .get()
                .await()

            if (!document.exists()) {
                return Result.failure(
                    Exception("User data not found")
                )
            }

            val role = document.getString("role")

            if (role == "admin") {
                Result.success(true)
            } else {
                Result.success(false)
            }

        } catch (e: Exception) {

            Result.failure(
                Exception(
                    e.message ?: "Failed to verify admin role"
                )
            )
        }
    }
}