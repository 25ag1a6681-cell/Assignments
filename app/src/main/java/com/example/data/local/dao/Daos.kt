package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.AssignmentEntity
import com.example.data.local.entity.NotificationEntity
import com.example.data.local.entity.SubmissionEntity
import com.example.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: String): UserEntity?

    @Query("SELECT * FROM users WHERE role = :role")
    fun getUsersByRole(role: String): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE role = 'FACULTY'")
    fun getAllFaculty(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE role = 'STUDENT' AND department = :department")
    fun getStudentsByDepartment(department: String): Flow<List<UserEntity>>

    @Query("SELECT COUNT(*) FROM users WHERE role = 'STUDENT'")
    fun getStudentCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM users WHERE role = 'FACULTY'")
    fun getFacultyCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsers(users: List<UserEntity>)
}

@Dao
interface AssignmentDao {
    @Query("SELECT * FROM assignments ORDER BY dueDateEpochMs ASC")
    fun getAllAssignments(): Flow<List<AssignmentEntity>>

    @Query("SELECT * FROM assignments WHERE department = :department ORDER BY dueDateEpochMs ASC")
    fun getAssignmentsForDepartment(department: String): Flow<List<AssignmentEntity>>

    @Query("SELECT * FROM assignments WHERE facultyId = :facultyId ORDER BY createdDateEpochMs DESC")
    fun getAssignmentsByFaculty(facultyId: String): Flow<List<AssignmentEntity>>

    @Query("SELECT * FROM assignments WHERE id = :id LIMIT 1")
    suspend fun getAssignmentById(id: String): AssignmentEntity?

    @Query("SELECT * FROM assignments WHERE id = :id")
    fun getAssignmentByIdFlow(id: String): Flow<AssignmentEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssignment(assignment: AssignmentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssignments(assignments: List<AssignmentEntity>)

    @Query("DELETE FROM assignments WHERE id = :id")
    suspend fun deleteAssignmentById(id: String)
}

@Dao
interface SubmissionDao {
    @Query("SELECT * FROM submissions WHERE studentId = :studentId ORDER BY submittedAtEpochMs DESC")
    fun getSubmissionsByStudent(studentId: String): Flow<List<SubmissionEntity>>

    @Query("SELECT * FROM submissions WHERE assignmentId = :assignmentId ORDER BY submittedAtEpochMs DESC")
    fun getSubmissionsByAssignment(assignmentId: String): Flow<List<SubmissionEntity>>

    @Query("SELECT * FROM submissions WHERE assignmentId = :assignmentId AND studentId = :studentId LIMIT 1")
    suspend fun getSubmissionForStudent(assignmentId: String, studentId: String): SubmissionEntity?

    @Query("SELECT * FROM submissions WHERE assignmentId = :assignmentId AND studentId = :studentId")
    fun getSubmissionForStudentFlow(assignmentId: String, studentId: String): Flow<SubmissionEntity?>

    @Query("SELECT * FROM submissions ORDER BY submittedAtEpochMs DESC")
    fun getAllSubmissions(): Flow<List<SubmissionEntity>>

    @Query("SELECT * FROM submissions WHERE status = 'PENDING_EVALUATION' ORDER BY submittedAtEpochMs ASC")
    fun getPendingEvaluations(): Flow<List<SubmissionEntity>>

    @Query("SELECT COUNT(*) FROM submissions WHERE status = 'PENDING_EVALUATION'")
    fun getPendingEvaluationsCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM submissions")
    fun getTotalSubmissionsCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubmission(submission: SubmissionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubmissions(submissions: List<SubmissionEntity>)

    @Update
    suspend fun updateSubmission(submission: SubmissionEntity)
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications WHERE userId = :userId OR userId = 'ALL' OR userId = :roleGroup ORDER BY timestampEpochMs DESC")
    fun getNotificationsForUser(userId: String, roleGroup: String): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotifications(notifications: List<NotificationEntity>)

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    suspend fun markAsRead(id: String)

    @Query("UPDATE notifications SET isRead = 1 WHERE userId = :userId OR userId = 'ALL' OR userId = :roleGroup")
    suspend fun markAllAsRead(userId: String, roleGroup: String)
}
