package com.example.data.model

enum class UserRole {
    STUDENT,
    FACULTY
}

data class User(
    val id: String,
    val email: String,
    val name: String,
    val avatarUrl: String,
    val role: UserRole,
    val department: String,
    val section: String = "Sec A",
    val studentRollNumber: String? = null,
    val facultyDesignation: String? = null,
    val facultyEmployeeId: String? = null,
    val semester: String? = null,
    val subjects: List<String> = emptyList()
)

data class Assignment(
    val id: String,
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
    val allowedFormats: String = "PDF, DOCX, ZIP",
    val instructions: String = "",
    val priority: Priority = Priority.MEDIUM
)

enum class Priority {
    HIGH,
    MEDIUM,
    LOW
}

enum class SubmissionStatus {
    PENDING_EVALUATION,
    GRADED,
    LATE_SUBMITTED
}

data class Submission(
    val id: String,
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
    val status: SubmissionStatus,
    val fileName: String,
    val fileSizeBytes: Long,
    val submissionNotes: String,
    val gradeScore: Double? = null,
    val maxScore: Double = 100.0,
    val feedback: String? = null,
    val gradedAtEpochMs: Long? = null,
    val gradedByFacultyName: String? = null
)

data class NotificationItem(
    val id: String,
    val userId: String,
    val title: String,
    val message: String,
    val type: NotificationType,
    val timestampEpochMs: Long,
    val isRead: Boolean = false,
    val relatedAssignmentId: String? = null
)

enum class NotificationType {
    NEW_ASSIGNMENT,
    DEADLINE_REMINDER,
    GRADE_PUBLISHED,
    ANNOUNCEMENT
}

data class StudentPerformanceStats(
    val totalAssignments: Int,
    val submittedCount: Int,
    val pendingCount: Int,
    val gradedCount: Int,
    val averageScorePercentage: Double,
    val gpa: Double,
    val onTimeSubmissionRate: Double,
    val subjectGrades: List<SubjectGrade>
)

data class SubjectGrade(
    val subjectName: String,
    val subjectCode: String,
    val completedAssignments: Int,
    val totalAssignments: Int,
    val averageScore: Double,
    val letterGrade: String
)

data class FacultyDashboardStats(
    val activeAssignmentsCount: Int,
    val totalSubmissionsCount: Int,
    val pendingEvaluationsCount: Int,
    val gradedSubmissionsCount: Int,
    val totalEnrolledStudents: Int
)
