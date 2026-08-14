package com.example.model

data class AssignmentSubmission(
    val id: String,
    val assignmentId: String,
    val assignmentTitle: String,
    val courseCode: String,
    val studentId: String,
    val studentName: String,
    val studentRoll: String,
    val studentEmail: String = "",
    val studentAvatarUrl: String? = null,
    val submittedAt: String,
    val status: String = "Submitted", // "Submitted", "Late", "Evaluated", "Not Submitted"
    val isEvaluated: Boolean = false,
    val marksObtained: Int? = null,
    val totalMarks: Int = 100,
    val feedback: String? = null,
    val evaluatedAt: String? = null,
    val fileName: String = "solution_report.pdf",
    val fileSize: String = "2.4 MB",
    val fileType: String = "PDF",
    val fileUri: String? = null
)
