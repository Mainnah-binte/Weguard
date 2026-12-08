package com.example.WGuard.data.repository

import com.example.WGuard.data.model.UnsafePlaceReport
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
class UnsafePlaceReportRepository {
    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val reportsCollection = firestore.collection("unsafe_place_reports")
    private val usersCollection = firestore.collection("users")
    suspend fun submitReport(
        placeName: String,
        description: String,
        latitude: Double,
        longitude: Double
    ): Result<Unit> {

        return try {

            val currentUser = auth.currentUser
                ?: return Result.failure(
                    Exception("User is not logged in")
                )

            if (placeName.trim().isEmpty()) {
                return Result.failure(
                    Exception("Please select a location")
                )
            }

            if (description.trim().isEmpty()) {
                return Result.failure(
                    Exception("Please describe why this place is unsafe")
                )
            }

            if (latitude !in -90.0..90.0) {
                return Result.failure(
                    Exception("Invalid location")
                )
            }

            if (longitude !in -180.0..180.0) {
                return Result.failure(
                    Exception("Invalid location")
                )
            }

            val userDocument = usersCollection
                .document(currentUser.uid)
                .get()
                .await()

            val userName =
                userDocument.getString("fullName")
                    ?: "User"

            val report = hashMapOf(
                "userId" to currentUser.uid,
                "userName" to userName,
                "placeName" to placeName.trim(),
                "description" to description.trim(),
                "latitude" to latitude,
                "longitude" to longitude,
                "status" to "pending",
                "createdAt" to System.currentTimeMillis()
            )

            reportsCollection
                .add(report)
                .await()

            Result.success(Unit)

        } catch (e: Exception) {
            Result.failure(
                Exception(
                    e.message
                        ?: "Failed to submit unsafe place report"
                )
            )
        }
    }
    suspend fun getMyReports(): Result<List<UnsafePlaceReport>> {

        return try {

            val currentUser = auth.currentUser
                ?: return Result.failure(
                    Exception("User is not logged in")
                )

            val result = reportsCollection
                .whereEqualTo("userId", currentUser.uid)
                .get()
                .await()

            val reports =
                result.documents.map { document ->

                    UnsafePlaceReport(
                        id = document.id,
                        userId = document.getString("userId") ?: "",
                        userName = document.getString("userName") ?: "User",
                        placeName = document.getString("placeName") ?: "",
                        description = document.getString("description") ?: "",
                        latitude = document.getDouble("latitude") ?: 0.0,
                        longitude = document.getDouble("longitude") ?: 0.0,
                        status = document.getString("status") ?: "pending",
                        createdAt = document.getLong("createdAt") ?: 0L
                    )
                }
                    .sortedByDescending { it.createdAt }

            Result.success(reports)

        } catch (e: Exception) {

            Result.failure(
                Exception(
                    e.message
                        ?: "Failed to load reports"
                )
            )
        }
    }
}