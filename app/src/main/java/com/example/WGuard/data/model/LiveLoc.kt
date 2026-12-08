package com.example.WGuard.data.model
data class LiveLocation(
    val userId: String = "",
    val userName: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val accuracy: Float = 0f,
    val isSharing: Boolean = false,
    val updatedAt: Long = 0L
)