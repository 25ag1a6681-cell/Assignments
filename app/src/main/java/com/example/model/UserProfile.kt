package com.example.model

enum class UserRole {
    STUDENT,
    FACULTY
}

data class UserProfile(
    val id: String,
    val name: String,
    val email: String,
    val photoUrl: String? = null,
    val role: UserRole,
    val department: String,
    val year: String = "3rd Year",
    val section: String = "Section A",
    val studentId: String = "",
    val rollNumber: String = studentId,
    val facultyId: String = "",
    val designation: String = "",
    val semester: String = "6th Semester",
    val collegeName: String = "St. Lawrence Institute of Technology"
)
