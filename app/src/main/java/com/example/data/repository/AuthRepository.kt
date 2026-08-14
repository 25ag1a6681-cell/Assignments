package com.example.data.repository

import com.example.data.local.dao.UserDao
import com.example.data.local.entity.UserEntity
import com.example.data.model.User
import com.example.data.model.UserRole
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map

class AuthRepository(private val userDao: UserDao) {

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: Flow<User?> = _currentUser.asStateFlow()

    suspend fun loginAs(userId: String): User? {
        val entity = userDao.getUserById(userId) ?: return null
        val user = entity.toDomain()
        _currentUser.value = user
        return user
    }

    suspend fun loginWithGoogle(
        email: String,
        displayName: String,
        photoUrl: String,
        selectedRole: UserRole,
        department: String,
        sectionOrDesignation: String
    ): User {
        // Check if user already exists
        val existing = userDao.getUserByEmail(email)
        if (existing != null) {
            val user = existing.toDomain()
            _currentUser.value = user
            return user
        }

        val newId = if (selectedRole == UserRole.FACULTY) "fac_${System.currentTimeMillis()}" else "std_${System.currentTimeMillis()}"
        val userEntity = UserEntity(
            id = newId,
            email = email,
            name = displayName,
            avatarUrl = photoUrl.ifBlank { "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150" },
            role = selectedRole.name,
            department = department,
            section = if (selectedRole == UserRole.STUDENT) sectionOrDesignation else "All",
            studentRollNumber = if (selectedRole == UserRole.STUDENT) "CS-2026-${(100..999).random()}" else null,
            facultyDesignation = if (selectedRole == UserRole.FACULTY) sectionOrDesignation else null,
            facultyEmployeeId = if (selectedRole == UserRole.FACULTY) "FAC-${department.take(2).uppercase()}-${(100..999).random()}" else null,
            semester = if (selectedRole == UserRole.STUDENT) "Semester 5" else null,
            subjectsJson = if (selectedRole == UserRole.STUDENT) "Advanced Algorithms,Database Systems,Distributed Systems" else "Distributed Cloud Systems,Compiler Design"
        )
        userDao.insertUser(userEntity)
        val user = userEntity.toDomain()
        _currentUser.value = user
        return user
    }

    fun logout() {
        _currentUser.value = null
    }

    fun getAllFaculty(): Flow<List<User>> {
        return userDao.getAllFaculty().map { list -> list.map { it.toDomain() } }
    }

    fun getFacultyCount(): Flow<Int> = userDao.getFacultyCount()
    fun getStudentCount(): Flow<Int> = userDao.getStudentCount()
}

fun UserEntity.toDomain(): User {
    return User(
        id = id,
        email = email,
        name = name,
        avatarUrl = avatarUrl,
        role = if (role == "FACULTY") UserRole.FACULTY else UserRole.STUDENT,
        department = department,
        section = section,
        studentRollNumber = studentRollNumber,
        facultyDesignation = facultyDesignation,
        facultyEmployeeId = facultyEmployeeId,
        semester = semester,
        subjects = if (subjectsJson.isNotBlank()) subjectsJson.split(",") else emptyList()
    )
}
