package com.example.WGuard.data.model
data class Notification(
    val id: String = "",
    val userId: String = "",
    val sourceUserId: String = "",
    val sourceUserName: String = "",
    val title: String = "",
    val message: String = "",
    val type: String = "",
    val relatedId: String = "",
    val isRead: Boolean = false,
    val createdAt: Long = 0L
)