package com.example.data.repository

import com.example.data.local.dao.NotificationDao
import com.example.data.local.entity.NotificationEntity
import com.example.data.model.NotificationItem
import com.example.data.model.NotificationType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class NotificationRepository(private val notificationDao: NotificationDao) {

    fun getNotificationsForUser(userId: String, isFaculty: Boolean): Flow<List<NotificationItem>> {
        val roleGroup = if (isFaculty) "ROLE_FACULTY" else "ROLE_STUDENT"
        return notificationDao.getNotificationsForUser(userId, roleGroup).map { list ->
            list.map { it.toDomain() }
        }
    }

    suspend fun markAsRead(id: String) {
        notificationDao.markAsRead(id)
    }

    suspend fun markAllAsRead(userId: String, isFaculty: Boolean) {
        val roleGroup = if (isFaculty) "ROLE_FACULTY" else "ROLE_STUDENT"
        notificationDao.markAllAsRead(userId, roleGroup)
    }

    suspend fun createNotification(notification: NotificationItem) {
        notificationDao.insertNotification(notification.toEntity())
    }
}

fun NotificationEntity.toDomain(): NotificationItem {
    return NotificationItem(
        id = id,
        userId = userId,
        title = title,
        message = message,
        type = when (type) {
            "DEADLINE_REMINDER" -> NotificationType.DEADLINE_REMINDER
            "GRADE_PUBLISHED" -> NotificationType.GRADE_PUBLISHED
            "ANNOUNCEMENT" -> NotificationType.ANNOUNCEMENT
            else -> NotificationType.NEW_ASSIGNMENT
        },
        timestampEpochMs = timestampEpochMs,
        isRead = isRead,
        relatedAssignmentId = relatedAssignmentId
    )
}

fun NotificationItem.toEntity(): NotificationEntity {
    return NotificationEntity(
        id = id,
        userId = userId,
        title = title,
        message = message,
        type = type.name,
        timestampEpochMs = timestampEpochMs,
        isRead = isRead,
        relatedAssignmentId = relatedAssignmentId
    )
}
