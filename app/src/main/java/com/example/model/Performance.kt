package com.example.model

data class SubjectPerformance(
    val code: String,
    val name: String,
    val scorePercent: Int,
    val completedCount: Int,
    val totalCount: Int,
    val gradeLetter: String,
    val marksObtained: Int = 0,
    val maxMarks: Int = 0,
    val pendingCount: Int = 0
)

data class StudentPerformance(
    val gpa: Double,
    val totalAssignments: Int,
    val submittedAssignments: Int,
    val pendingAssignments: Int,
    val lateSubmissions: Int,
    val gradedAssignments: Int,
    val totalMarksObtained: Int,
    val totalMaxMarks: Int,
    val overallPercentage: Double,
    val averageScorePercent: Double,
    val onTimeSubmissionRate: Double,
    val subjectBreakdown: List<SubjectPerformance>
) {
    // Backward compatibility alias for completedAssignments
    val completedAssignments: Int get() = submittedAssignments
}
