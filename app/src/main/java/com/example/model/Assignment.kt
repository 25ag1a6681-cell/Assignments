package com.example.model

enum class AssignmentStatus {
    PENDING,
    SUBMITTED,
    GRADED,
    OVERDUE,
    ACTIVE,
    DRAFT,
    CLOSED
}

data class Assignment(
    val id: String,
    val title: String,
    val courseCode: String,
    val courseName: String,
    val subject: String = courseName,
    val department: String,
    val year: String = "3rd Year",
    val section: String,
    val facultyId: String,
    val facultyName: String,
    val description: String,
    val dueDate: String,
    val dueTime: String,
    val totalMarks: Int,
    val maximumMarks: Int = totalMarks,
    val studentStatus: AssignmentStatus = AssignmentStatus.PENDING,
    val totalSubmissions: Int = 0,
    val totalStudents: Int = 45,
    val pendingGrading: Int = 0,
    val createdAt: String = "",
    val gradeScore: Int? = null,
    val gradeFeedback: String? = null,
    val evaluatedAt: String? = null,
    val referenceFileName: String? = null,
    val referenceFileSize: String? = null,
    val referenceFileUrl: String? = null,
    val submissionFileName: String? = null,
    val submissionFileSize: String? = null,
    val submissionFileType: String? = null,
    val submissionDate: String? = null,
    val allowResubmission: Boolean = true
)
