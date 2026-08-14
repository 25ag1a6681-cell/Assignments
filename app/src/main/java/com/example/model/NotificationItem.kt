package com.example.model

enum class NotificationType {
    ASSIGNMENT_NEW,
    DEADLINE_SOON,
    GRADED,
    FACULTY_FEEDBACK,
    SUBMISSION_SUCCESS,
    NEW_SUBMISSION,
    LATE_SUBMISSION,
    ANNOUNCEMENT
}

data class AppNotification(
    val id: String,
    val title: String,
    val message: String,
    val timeAgo: String,
    val isRead: Boolean = false,
    val type: NotificationType
)
