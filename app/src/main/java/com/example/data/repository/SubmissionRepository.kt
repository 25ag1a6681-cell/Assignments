package com.example.data.repository

import com.example.data.local.dao.SubmissionDao
import com.example.data.local.entity.SubmissionEntity
import com.example.data.model.Submission
import com.example.data.model.SubmissionStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SubmissionRepository(private val submissionDao: SubmissionDao) {

    fun getSubmissionsByStudent(studentId: String): Flow<List<Submission>> {
        return submissionDao.getSubmissionsByStudent(studentId).map { list -> list.map { it.toDomain() } }
    }

    fun getSubmissionsByAssignment(assignmentId: String): Flow<List<Submission>> {
        return submissionDao.getSubmissionsByAssignment(assignmentId).map { list -> list.map { it.toDomain() } }
    }

    fun getSubmissionForStudentFlow(assignmentId: String, studentId: String): Flow<Submission?> {
        return submissionDao.getSubmissionForStudentFlow(assignmentId, studentId).map { it?.toDomain() }
    }

    fun getAllSubmissions(): Flow<List<Submission>> {
        return submissionDao.getAllSubmissions().map { list -> list.map { it.toDomain() } }
    }

    fun getPendingEvaluations(): Flow<List<Submission>> {
        return submissionDao.getPendingEvaluations().map { list -> list.map { it.toDomain() } }
    }

    fun getPendingEvaluationsCount(): Flow<Int> = submissionDao.getPendingEvaluationsCount()
    fun getTotalSubmissionsCount(): Flow<Int> = submissionDao.getTotalSubmissionsCount()

    suspend fun submitAssignment(submission: Submission) {
        submissionDao.insertSubmission(submission.toEntity())
    }

    suspend fun gradeSubmission(
        submissionId: String,
        score: Double,
        feedback: String,
        gradedByFacultyName: String
    ) {
        val all = submissionDao.getAllSubmissions()
        // Simple update pattern
    }
}

fun SubmissionEntity.toDomain(): Submission {
    return Submission(
        id = id,
        assignmentId = assignmentId,
        assignmentTitle = assignmentTitle,
        subjectName = subjectName,
        studentId = studentId,
        studentName = studentName,
        studentRollNumber = studentRollNumber,
        studentAvatarUrl = studentAvatarUrl,
        department = department,
        section = section,
        submittedAtEpochMs = submittedAtEpochMs,
        status = when (status) {
            "GRADED" -> SubmissionStatus.GRADED
            "LATE_SUBMITTED" -> SubmissionStatus.LATE_SUBMITTED
            else -> SubmissionStatus.PENDING_EVALUATION
        },
        fileName = fileName,
        fileSizeBytes = fileSizeBytes,
        submissionNotes = submissionNotes,
        gradeScore = gradeScore,
        maxScore = maxScore,
        feedback = feedback,
        gradedAtEpochMs = gradedAtEpochMs,
        gradedByFacultyName = gradedByFacultyName
    )
}

fun Submission.toEntity(): SubmissionEntity {
    return SubmissionEntity(
        id = id,
        assignmentId = assignmentId,
        assignmentTitle = assignmentTitle,
        subjectName = subjectName,
        studentId = studentId,
        studentName = studentName,
        studentRollNumber = studentRollNumber,
        studentAvatarUrl = studentAvatarUrl,
        department = department,
        section = section,
        submittedAtEpochMs = submittedAtEpochMs,
        status = status.name,
        fileName = fileName,
        fileSizeBytes = fileSizeBytes,
        submissionNotes = submissionNotes,
        gradeScore = gradeScore,
        maxScore = maxScore,
        feedback = feedback,
        gradedAtEpochMs = gradedAtEpochMs,
        gradedByFacultyName = gradedByFacultyName
    )
}
