package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    indices = [
        Index(value = ["email"], unique = true),
        Index(value = ["role"]),
        Index(value = ["department", "section"])
    ]
)
data class UserEntity(
    @PrimaryKey val id: String,
    val email: String,
    val name: String,
    val avatarUrl: String,
    val role: String, // "STUDENT" or "FACULTY"
    val department: String,
    val section: String,
    val studentRollNumber: String?,
    val facultyDesignation: String?,
    val facultyEmployeeId: String?,
    val semester: String?,
    val subjectsJson: String // comma separated or serialized list
)

@Entity(
    tableName = "assignments",
    indices = [
        Index(value = ["department", "targetSection"]),
        Index(value = ["facultyId"]),
        Index(value = ["dueDateEpochMs"]),
        Index(value = ["subjectCode"])
    ]
)
data class AssignmentEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val subjectName: String,
    val subjectCode: String,
    val department: String,
    val targetSection: String,
    val facultyId: String,
    val facultyName: String,
    val facultyAvatarUrl: String,
    val totalPoints: Int,
    val dueDateEpochMs: Long,
    val createdDateEpochMs: Long,
    val allowedFormats: String,
    val instructions: String,
    val priority: String // "HIGH", "MEDIUM", "LOW"
)

@Entity(
    tableName = "submissions",
    indices = [
        Index(value = ["assignmentId", "studentId"], unique = true),
        Index(value = ["studentId"]),
        Index(value = ["department", "section"]),
        Index(value = ["status"]),
        Index(value = ["submittedAtEpochMs"])
    ]
)
data class SubmissionEntity(
    @PrimaryKey val id: String,
    val assignmentId: String,
    val assignmentTitle: String,
    val subjectName: String,
    val studentId: String,
    val studentName: String,
    val studentRollNumber: String,
    val studentAvatarUrl: String,
    val department: String,
    val section: String,
    val submittedAtEpochMs: Long,
    val status: String, // "PENDING_EVALUATION", "GRADED", "LATE_SUBMITTED"
    val fileName: String,
    val fileSizeBytes: Long,
    val submissionNotes: String,
    val gradeScore: Double?,
    val maxScore: Double,
    val feedback: String?,
    val gradedAtEpochMs: Long?,
    val gradedByFacultyName: String?
)

@Entity(
    tableName = "notifications",
    indices = [
        Index(value = ["userId"]),
        Index(value = ["timestampEpochMs"])
    ]
)
data class NotificationEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val title: String,
    val message: String,
    val type: String,
    val timestampEpochMs: Long,
    val isRead: Boolean,
    val relatedAssignmentId: String?
)
