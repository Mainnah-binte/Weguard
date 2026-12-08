package com.example.WGuard.data.model
data class UnsafePlaceReport(
    val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val placeName: String = "",
    val description: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val status: String = "pending",
    val createdAt: Long = 0L
)