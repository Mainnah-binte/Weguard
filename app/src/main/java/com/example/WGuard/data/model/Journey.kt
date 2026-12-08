package com.example.WGuard.data.model
data class Journey(
    val id: String = "",
    val userId: String = "",
    val fromLocation: String = "",
    val fromLatitude: Double = 0.0,
    val fromLongitude: Double = 0.0,
    val destination: String = "",
    val startTime: Long = 0L,
    val expectedArrivalTime: Long = 0L,
    val status: String = "active",
    val gracePeriodEndTime: Long = 0L,
    val allowedViewerIds: List<String> = emptyList()
)