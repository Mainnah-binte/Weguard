package com.example.WGuard.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
class AuthRepository {
    private val auth =
        FirebaseAuth.getInstance()
    private val firestore =
        FirebaseFirestore.getInstance()
    suspend fun register(
        fullName: String,
        email: String,
        phone: String,
        password: String
    ): Result<String> {
        return try {
            val result =
                auth.createUserWithEmailAndPassword(
                    email.trim(),
                    password
                ).await()

            val uid =
                result.user?.uid
                    ?: return Result.failure(
                        Exception(
                            "User ID not found"
                        )
                    )

            val userData =
                hashMapOf(
                    "uid" to uid,
                    "fullName" to fullName.trim(),
                    "email" to email.trim().lowercase(),
                    "phone" to phone.trim(),
                    "role" to "user"
                )
            firestore
                .collection("users")
                .document(uid)
                .set(userData)
                .await()

            Result.success(uid)

        } catch (e: Exception) {
            Result.failure(
                Exception(
                    e.message
                        ?: "Registration failed"
                )
            )
        }
    }

    suspend fun login(
        email: String,
        password: String
    ): Result<String> {

        return try {
            val result =
                auth.signInWithEmailAndPassword(
                    email.trim(),
                    password
                ).await()

            val uid =
                result.user?.uid
                    ?: return Result.failure(
                        Exception(
                            "User ID not found"
                        )
                    )

            Result.success(uid)

        } catch (e: Exception) {
            Result.failure(
                Exception(
                    e.message
                        ?: "Login failed"
                )
            )
        }
    }

    suspend fun resetPassword(
        email: String
    ): Result<Unit> {

        return try {

            auth
                .sendPasswordResetEmail(
                    email.trim()
                )
                .await()

            Result.success(Unit)

        } catch (e: Exception) {

            Result.failure(
                Exception(
                    e.message
                        ?: "Unable to send reset email"
                )
            )
        }
    }
    fun logout() {

        auth.signOut()
    }

    fun getCurrentUser() =
        auth.currentUser
}