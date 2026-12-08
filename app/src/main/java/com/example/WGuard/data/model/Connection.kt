package com.example.WGuard.data.model
data class Connection(
    val id: String = "",
    val fromUserId: String = "",
    val toUserId: String = "",
    val relationship: String = "",
    val status: String = "pending",
    val canViewLocation: Boolean = true,
    val canViewJourney: Boolean = true,
    val receiveSOS: Boolean = true,
    val receiveSafetyAlert: Boolean = true,
    val isPrimaryEmergencyContact: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)