package com.example.data.repository

import com.example.data.local.dao.AssignmentDao
import com.example.data.local.entity.AssignmentEntity
import com.example.data.model.Assignment
import com.example.data.model.Priority
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AssignmentRepository(private val assignmentDao: AssignmentDao) {

    fun getAllAssignments(): Flow<List<Assignment>> {
        return assignmentDao.getAllAssignments().map { list -> list.map { it.toDomain() } }
    }

    fun getAssignmentsForDepartment(department: String): Flow<List<Assignment>> {
        return assignmentDao.getAssignmentsForDepartment(department).map { list -> list.map { it.toDomain() } }
    }

    fun getAssignmentsByFaculty(facultyId: String): Flow<List<Assignment>> {
        return assignmentDao.getAssignmentsByFaculty(facultyId).map { list -> list.map { it.toDomain() } }
    }

    suspend fun getAssignmentById(id: String): Assignment? {
        return assignmentDao.getAssignmentById(id)?.toDomain()
    }

    fun getAssignmentByIdFlow(id: String): Flow<Assignment?> {
        return assignmentDao.getAssignmentByIdFlow(id).map { it?.toDomain() }
    }

    suspend fun createAssignment(assignment: Assignment) {
        assignmentDao.insertAssignment(assignment.toEntity())
    }

    suspend fun deleteAssignment(id: String) {
        assignmentDao.deleteAssignmentById(id)
    }
}

fun AssignmentEntity.toDomain(): Assignment {
    return Assignment(
        id = id,
        title = title,
        description = description,
        subjectName = subjectName,
        subjectCode = subjectCode,
        department = department,
        targetSection = targetSection,
        facultyId = facultyId,
        facultyName = facultyName,
        facultyAvatarUrl = facultyAvatarUrl,
        totalPoints = totalPoints,
        dueDateEpochMs = dueDateEpochMs,
        createdDateEpochMs = createdDateEpochMs,
        allowedFormats = allowedFormats,
        instructions = instructions,
        priority = when (priority) {
            "HIGH" -> Priority.HIGH
            "LOW" -> Priority.LOW
            else -> Priority.MEDIUM
        }
    )
}

fun Assignment.toEntity(): AssignmentEntity {
    return AssignmentEntity(
        id = id,
        title = title,
        description = description,
        subjectName = subjectName,
        subjectCode = subjectCode,
        department = department,
        targetSection = targetSection,
        facultyId = facultyId,
        facultyName = facultyName,
        facultyAvatarUrl = facultyAvatarUrl,
        totalPoints = totalPoints,
        dueDateEpochMs = dueDateEpochMs,
        createdDateEpochMs = createdDateEpochMs,
        allowedFormats = allowedFormats,
        instructions = instructions,
        priority = priority.name
    )
}
