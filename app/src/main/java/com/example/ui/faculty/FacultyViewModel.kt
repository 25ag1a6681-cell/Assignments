package com.example.ui.faculty

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.Assignment
import com.example.data.model.FacultyDashboardStats
import com.example.data.model.NotificationItem
import com.example.data.model.NotificationType
import com.example.data.model.Priority
import com.example.data.model.Submission
import com.example.data.model.SubmissionStatus
import com.example.data.model.User
import com.example.data.repository.AssignmentRepository
import com.example.data.repository.NotificationRepository
import com.example.data.repository.SubmissionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

enum class FacultySubmissionFilter {
    ALL,
    PENDING,
    GRADED
}

data class FacultyDashboardUiState(
    val faculty: User,
    val facultyAssignments: List<Assignment> = emptyList(),
    val departmentAssignments: List<Assignment> = emptyList(),
    val allSubmissions: List<Submission> = emptyList(),
    val pendingSubmissions: List<Submission> = emptyList(),
    val gradedSubmissions: List<Submission> = emptyList(),
    val stats: FacultyDashboardStats = FacultyDashboardStats(0, 0, 0, 0, 200),
    val unreadNotificationsCount: Int = 0
)

class FacultyViewModel(
    val faculty: User,
    private val assignmentRepository: AssignmentRepository,
    private val submissionRepository: SubmissionRepository,
    private val notificationRepository: NotificationRepository
) : ViewModel() {

    private val _submissionFilter = MutableStateFlow(FacultySubmissionFilter.ALL)
    val submissionFilter: StateFlow<FacultySubmissionFilter> = _submissionFilter.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Form creation state
    var createSuccessMessage = MutableStateFlow<String?>(null)
        private set

    private val deptAssignmentsFlow = assignmentRepository.getAssignmentsForDepartment(faculty.department)
    private val facultyAssignmentsFlow = assignmentRepository.getAssignmentsByFaculty(faculty.id)
    private val allSubmissionsFlow = submissionRepository.getAllSubmissions()
    private val notificationsFlow = notificationRepository.getNotificationsForUser(faculty.id, true)

    val notifications: StateFlow<List<NotificationItem>> = notificationsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dashboardState: StateFlow<FacultyDashboardUiState> = combine(
        deptAssignmentsFlow,
        facultyAssignmentsFlow,
        allSubmissionsFlow,
        notificationsFlow
    ) { deptAsgs, facAsgs, submissions, notifs ->
        val pending = submissions.filter { it.status == SubmissionStatus.PENDING_EVALUATION }
        val graded = submissions.filter { it.status == SubmissionStatus.GRADED }

        val stats = FacultyDashboardStats(
            activeAssignmentsCount = facAsgs.size.coerceAtLeast(deptAsgs.size),
            totalSubmissionsCount = submissions.size,
            pendingEvaluationsCount = pending.size,
            gradedSubmissionsCount = graded.size,
            totalEnrolledStudents = 200
        )

        val unreadNotifs = notifs.count { !it.isRead }

        FacultyDashboardUiState(
            faculty = faculty,
            facultyAssignments = if (facAsgs.isNotEmpty()) facAsgs else deptAsgs,
            departmentAssignments = deptAsgs,
            allSubmissions = submissions,
            pendingSubmissions = pending,
            gradedSubmissions = graded,
            stats = stats,
            unreadNotificationsCount = unreadNotifs
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        FacultyDashboardUiState(faculty = faculty)
    )

    fun setSubmissionFilter(filter: FacultySubmissionFilter) {
        _submissionFilter.value = filter
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun createAssignment(
        title: String,
        description: String,
        subjectName: String,
        subjectCode: String,
        targetSection: String,
        totalPoints: Int,
        dueDateEpochMs: Long,
        allowedFormats: String,
        instructions: String,
        priority: Priority
    ) {
        viewModelScope.launch {
            val newAssignment = Assignment(
                id = "asg_${UUID.randomUUID()}",
                title = title,
                description = description,
                subjectName = subjectName,
                subjectCode = subjectCode,
                department = faculty.department,
                targetSection = targetSection,
                facultyId = faculty.id,
                facultyName = faculty.name,
                facultyAvatarUrl = faculty.avatarUrl,
                totalPoints = totalPoints,
                dueDateEpochMs = dueDateEpochMs,
                createdDateEpochMs = System.currentTimeMillis(),
                allowedFormats = allowedFormats,
                instructions = instructions,
                priority = priority
            )
            assignmentRepository.createAssignment(newAssignment)

            // Notify all students in department
            notificationRepository.createNotification(
                NotificationItem(
                    id = "notif_${UUID.randomUUID()}",
                    userId = "ROLE_STUDENT",
                    title = "New Assignment: $subjectCode",
                    message = "${faculty.name} published '$title' for Section $targetSection. Due date: ${SimpleDateFormatDate(dueDateEpochMs)}.",
                    type = NotificationType.NEW_ASSIGNMENT,
                    timestampEpochMs = System.currentTimeMillis(),
                    relatedAssignmentId = newAssignment.id
                )
            )

            createSuccessMessage.value = "Assignment '$title' created and published to students!"
        }
    }

    fun clearSuccessMessage() {
        createSuccessMessage.value = null
    }

    private fun SimpleDateFormatDate(epochMs: Long): String {
        return java.text.SimpleDateFormat("MMM d", java.util.Locale.getDefault()).format(java.util.Date(epochMs))
    }
}
