package com.example.WGuard.data.model
data class SosAlert(
    val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val message: String = "Emergency assistance needed",
    val status: String = "active",
    val createdAt: Long = System.currentTimeMillis()
)