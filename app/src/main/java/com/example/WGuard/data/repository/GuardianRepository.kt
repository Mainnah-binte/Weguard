package com.example.WGuard.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
class GuardianRepository {
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()
    suspend fun addGuardian(
        name: String,
        email: String
    ): Result<Unit> {
        return try {
            val currentUser = auth.currentUser
                ?: return Result.failure(
                    Exception("User is not logged in")
                )

            val guardianName = name.trim()
            val guardianEmail = email.trim().lowercase()

            if (guardianName.isEmpty()) {
                return Result.failure(
                    Exception("Please enter guardian name")
                )
            }

            if (guardianEmail.isEmpty()) {
                return Result.failure(
                    Exception("Please enter guardian email")
                )
            }
            val result = firestore
                .collection("users")
                .whereEqualTo("email", guardianEmail)
                .get()
                .await()

            if (result.isEmpty) {
                return Result.failure(
                    Exception("No registered user found with this email")
                )
            }

            val guardianDocument = result.documents.first()

            val guardianId = guardianDocument.id
            if (guardianId == currentUser.uid) {
                return Result.failure(
                    Exception("You cannot add yourself as guardian")
                )
            }
            val existingLinks = firestore
                .collection("guardian_links")
                .whereEqualTo("userId", currentUser.uid)
                .whereEqualTo("guardianId", guardianId)
                .get()
                .await()

            val activeLink = existingLinks.documents.any {
                it.getString("status") == "active"
            }

            if (activeLink) {
                return Result.failure(
                    Exception("This guardian is already added")
                )
            }
            val guardianData = hashMapOf(
                "userId" to currentUser.uid,
                "guardianId" to guardianId,
                "guardianName" to guardianName,
                "guardianEmail" to guardianEmail,
                "status" to "active",
                "createdAt" to System.currentTimeMillis()
            )

            firestore
                .collection("guardian_links")
                .add(guardianData)
                .await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(
                Exception(
                    e.message ?: "Failed to add guardian"
                )
            )
        }
    }
    suspend fun getGuardians(): Result<List<Map<String, String>>> {
        return try {
            val currentUser = auth.currentUser
                ?: return Result.failure(
                    Exception("User is not logged in")
                )

            val result = firestore
                .collection("guardian_links")
                .whereEqualTo("userId", currentUser.uid)
                .whereEqualTo("status", "active")
                .get()
                .await()

            val guardians = result.documents.map { document ->

                mapOf(
                    "id" to document.id,
                    "name" to (
                            document.getString("guardianName")
                                ?: "Unknown"
                            ),
                    "email" to (
                            document.getString("guardianEmail")
                                ?: ""
                            )
                )
            }
            Result.success(guardians)
        } catch (e: Exception) {
            Result.failure(
                Exception(
                    e.message ?: "Failed to load guardians"
                )
            )
        }
    }
    suspend fun removeGuardian(
        email: String
    ): Result<Unit> {
        return try {
            val currentUser = auth.currentUser
                ?: return Result.failure(
                    Exception("User is not logged in")
                )

            val result = firestore
                .collection("guardian_links")
                .whereEqualTo("userId", currentUser.uid)
                .whereEqualTo("guardianEmail", email.trim().lowercase())
                .whereEqualTo("status", "active")
                .get()
                .await()

            if (result.isEmpty) {
                return Result.failure(
                    Exception("Guardian not found")
                )
            }

            for (document in result.documents) {

                firestore
                    .collection("guardian_links")
                    .document(document.id)
                    .update("status", "removed")
                    .await()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(
                Exception(
                    e.message ?: "Failed to remove guardian"
                )
            )
        }
    }
    suspend fun getPeopleIAmGuardianFor():
            Result<List<Map<String, String>>> {
        return try {

            val currentUser = auth.currentUser
                ?: return Result.failure(
                    Exception("User is not logged in")
                )

            val links = firestore
                .collection("guardian_links")
                .whereEqualTo(
                    "guardianId",
                    currentUser.uid
                )
                .whereEqualTo(
                    "status",
                    "active"
                )
                .get()
                .await()

            val people = mutableListOf<Map<String, String>>()

            for (link in links.documents) {

                val userId =
                    link.getString("userId") ?: continue

                val userDocument = firestore
                    .collection("users")
                    .document(userId)
                    .get()
                    .await()

                if (userDocument.exists()) {

                    people.add(
                        mapOf(
                            "userId" to userId,
                            "name" to (
                                    userDocument.getString("fullName")
                                        ?: "Unknown"
                                    ),
                            "email" to (
                                    userDocument.getString("email")
                                        ?: ""
                                    )
                        )
                    )
                }
            }
            Result.success(people)
        } catch (e: Exception) {
            Result.failure(
                Exception(
                    e.message
                        ?: "Failed to load connected users"
                )
            )
        }
    }
}