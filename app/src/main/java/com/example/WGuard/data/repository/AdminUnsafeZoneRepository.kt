package com.example.WGuard.data.repository
import com.example.WGuard.data.model.UnsafePlaceReport
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
data class AdminUnsafeZone(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val createdAt: Long = 0L
)
class AdminUnsafeZoneRepository {
    private val firestore =
        FirebaseFirestore.getInstance()
    private val collection =
        firestore.collection("unsafe_zones")
    private val reportsCollection =
        firestore.collection("unsafe_place_reports")
    suspend fun getAllUnsafeZones():
            Result<List<AdminUnsafeZone>> {
        return try {
            val result =
                collection
                    .get()
                    .await()

            val zones =
                result.documents.mapNotNull { document ->

                    val latitude =
                        document.getDouble("latitude")
                            ?: return@mapNotNull null

                    val longitude =
                        document.getDouble("longitude")
                            ?: return@mapNotNull null

                    AdminUnsafeZone(
                        id = document.id,
                        name = document.getString("name")
                            ?: "Unnamed Zone",
                        description = document.getString("description")
                            ?: "",
                        latitude = latitude,
                        longitude = longitude,
                        createdAt = document.getLong("createdAt")
                            ?: 0L
                    )
                }
            Result.success(zones)
        } catch (e: Exception) {
            Result.failure(
                Exception(
                    e.message
                        ?: "Failed to load unsafe zones"
                )
            )
        }
    }
    suspend fun getPendingReports():
            Result<List<UnsafePlaceReport>> {
        return try {
            val result =
                reportsCollection
                    .whereEqualTo("status", "pending")
                    .get()
                    .await()

            val reports =
                result.documents.mapNotNull { document ->

                    val latitude =
                        document.getDouble("latitude")
                            ?: return@mapNotNull null

                    val longitude =
                        document.getDouble("longitude")
                            ?: return@mapNotNull null

                    UnsafePlaceReport(
                        id = document.id,

                        userId =
                            document.getString("userId")
                                ?: "",

                        userName =
                            document.getString("userName")
                                ?: "Unknown User",

                        placeName =
                            document.getString("placeName")
                                ?: "Unknown Place",

                        description =
                            document.getString("description")
                                ?: "",

                        latitude = latitude,

                        longitude = longitude,

                        status =
                            document.getString("status")
                                ?: "pending",

                        createdAt =
                            document.getLong("createdAt")
                                ?: 0L
                    )
                }
                    .sortedByDescending {
                        it.createdAt
                    }
            Result.success(reports)
        } catch (e: Exception) {
            Result.failure(
                Exception(
                    e.message
                        ?: "Failed to load pending reports"
                )
            )
        }
    }
    suspend fun addUnsafeZone(
        name: String,
        description: String,
        latitude: Double,
        longitude: Double
    ): Result<Unit> {
        return try {
            if (name.trim().isEmpty()) {
                return Result.failure(
                    Exception("Please enter zone name")
                )
            }

            if (latitude !in -90.0..90.0) {
                return Result.failure(
                    Exception("Invalid latitude")
                )
            }

            if (longitude !in -180.0..180.0) {
                return Result.failure(
                    Exception("Invalid longitude")
                )
            }

            val zoneData =
                hashMapOf(
                    "name" to name.trim(),
                    "description" to description.trim(),
                    "latitude" to latitude,
                    "longitude" to longitude,
                    "createdAt" to System.currentTimeMillis()
                )
            collection
                .add(zoneData)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(
                Exception(
                    e.message
                        ?: "Failed to add unsafe zone"
                )
            )
        }
    }
    suspend fun updateUnsafeZone(
        zoneId: String,
        name: String,
        description: String,
        latitude: Double,
        longitude: Double
    ): Result<Unit> {
        return try {
            if (zoneId.isBlank()) {
                return Result.failure(
                    Exception("Invalid unsafe zone")
                )
            }

            if (name.trim().isEmpty()) {
                return Result.failure(
                    Exception("Please enter zone name")
                )
            }

            if (latitude !in -90.0..90.0) {

                return Result.failure(
                    Exception("Invalid latitude")
                )
            }

            if (longitude !in -180.0..180.0) {
                return Result.failure(
                    Exception("Invalid longitude")
                )
            }

            val updatedData:
                    MutableMap<String, Any> =
                hashMapOf(
                    "name" to name.trim(),
                    "description" to description.trim(),
                    "latitude" to latitude,
                    "longitude" to longitude
                )

            collection
                .document(zoneId)
                .update(updatedData)
                .await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(
                Exception(
                    e.message
                        ?: "Failed to update unsafe zone"
                )
            )
        }
    }
    suspend fun deleteUnsafeZone(
        zoneId: String
    ): Result<Unit> {
        return try {
            if (zoneId.isBlank()) {
                return Result.failure(
                    Exception("Invalid unsafe zone")
                )
            }

            collection
                .document(zoneId)
                .delete()
                .await()

            Result.success(Unit)

        } catch (e: Exception) {
            Result.failure(
                Exception(
                    e.message
                        ?: "Failed to delete unsafe zone"
                )
            )
        }
    }
    suspend fun approveReport(
        reportId: String
    ): Result<Unit> {
        return try {
            if (reportId.isBlank()) {

                return Result.failure(
                    Exception("Invalid report")
                )
            }
            val reportSnapshot =
                reportsCollection
                    .document(reportId)
                    .get()
                    .await()

            if (!reportSnapshot.exists()) {

                return Result.failure(
                    Exception("Report not found")
                )
            }

            val currentStatus =
                reportSnapshot.getString("status")
                    ?: "pending"

            if (currentStatus != "pending") {

                return Result.failure(
                    Exception("This report has already been reviewed")
                )
            }

            val placeName =
                reportSnapshot
                    .getString("placeName")
                    ?.trim()
                    ?: ""

            val description =
                reportSnapshot
                    .getString("description")
                    ?.trim()
                    ?: ""

            val latitude =
                reportSnapshot
                    .getDouble("latitude")

            val longitude =
                reportSnapshot
                    .getDouble("longitude")

            if (placeName.isEmpty()) {

                return Result.failure(
                    Exception("Invalid place name")
                )
            }

            if (latitude == null ||
                latitude !in -90.0..90.0
            ) {

                return Result.failure(
                    Exception("Invalid latitude")
                )
            }

            if (longitude == null ||
                longitude !in -180.0..180.0
            ) {

                return Result.failure(
                    Exception("Invalid longitude")
                )
            }
            val newZoneReference =
                collection.document()

            val zoneData =
                hashMapOf(
                    "name" to placeName,
                    "description" to description,
                    "latitude" to latitude,
                    "longitude" to longitude,
                    "createdAt" to System.currentTimeMillis()
                )

            val reportUpdate =
                hashMapOf<String, Any>(
                    "status" to "approved"
                )
            val batch =
                firestore.batch()

            batch.set(
                newZoneReference,
                zoneData
            )

            batch.update(
                reportsCollection.document(reportId),
                reportUpdate
            )

            batch.commit().await()

            Result.success(Unit)

        } catch (e: Exception) {
            Result.failure(
                Exception(
                    e.message
                        ?: "Failed to approve report"
                )
            )
        }
    }
    suspend fun rejectReport(
        reportId: String
    ): Result<Unit> {
        return try {

            if (reportId.isBlank()) {
                return Result.failure(
                    Exception("Invalid report")
                )
            }

            val reportReference =
                reportsCollection
                    .document(reportId)

            val reportSnapshot =
                reportReference
                    .get()
                    .await()

            if (!reportSnapshot.exists()) {
                return Result.failure(
                    Exception("Report not found")
                )
            }

            val currentStatus =
                reportSnapshot.getString("status")
                    ?: "pending"

            if (currentStatus != "pending") {
                return Result.failure(
                    Exception("This report has already been reviewed")
                )
            }

            reportReference
                .update(
                    "status",
                    "rejected"
                )
                .await()

            Result.success(Unit)

        } catch (e: Exception) {
            Result.failure(
                Exception(
                    e.message
                        ?: "Failed to reject report"
                )
            )
        }
    }
}