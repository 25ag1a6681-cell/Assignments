package com.example.ui.student

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.Assignment
import com.example.data.model.NotificationItem
import com.example.data.model.StudentPerformanceStats
import com.example.data.model.SubjectGrade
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

enum class AssignmentFilter {
    ALL,
    PENDING,
    SUBMITTED,
    GRADED
}

data class StudentDashboardUiState(
    val student: User,
    val pendingAssignments: List<Assignment> = emptyList(),
    val submittedAssignments: List<Pair<Assignment, Submission>> = emptyList(),
    val gradedAssignments: List<Pair<Assignment, Submission>> = emptyList(),
    val upcomingDeadlines: List<Assignment> = emptyList(),
    val performanceStats: StudentPerformanceStats = StudentPerformanceStats(
        totalAssignments = 0,
        submittedCount = 0,
        pendingCount = 0,
        gradedCount = 0,
        averageScorePercentage = 0.0,
        gpa = 0.0,
        onTimeSubmissionRate = 0.0,
        subjectGrades = emptyList()
    ),
    val unreadNotificationsCount: Int = 0
)

class StudentViewModel(
    val student: User,
    private val assignmentRepository: AssignmentRepository,
    private val submissionRepository: SubmissionRepository,
    private val notificationRepository: NotificationRepository
) : ViewModel() {

    private val _selectedFilter = MutableStateFlow(AssignmentFilter.ALL)
    val selectedFilter: StateFlow<AssignmentFilter> = _selectedFilter.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedSubject = MutableStateFlow("All")
    val selectedSubject: StateFlow<String> = _selectedSubject.asStateFlow()

    private val allAssignmentsFlow = assignmentRepository.getAssignmentsForDepartment(student.department)
    private val studentSubmissionsFlow = submissionRepository.getSubmissionsByStudent(student.id)
    private val notificationsFlow = notificationRepository.getNotificationsForUser(student.id, false)

    val notifications: StateFlow<List<NotificationItem>> = notificationsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dashboardState: StateFlow<StudentDashboardUiState> = combine(
        allAssignmentsFlow,
        studentSubmissionsFlow,
        notificationsFlow
    ) { assignments, submissions, notifs ->
        val submissionMap = submissions.associateBy { it.assignmentId }

        // Filter assignments target to this section or 'All'
        val relevantAssignments = assignments.filter {
            it.targetSection == "All" || it.targetSection == student.section
        }

        val pending = relevantAssignments.filter { !submissionMap.containsKey(it.id) }

        val submittedPairs = relevantAssignments.mapNotNull { asg ->
            val sub = submissionMap[asg.id]
            if (sub != null && sub.status == SubmissionStatus.PENDING_EVALUATION) asg to sub else null
        }

        val gradedPairs = relevantAssignments.mapNotNull { asg ->
            val sub = submissionMap[asg.id]
            if (sub != null && sub.status == SubmissionStatus.GRADED) asg to sub else null
        }

        // Upcoming deadlines sorted by due date
        val upcoming = pending.sortedBy { it.dueDateEpochMs }

        // Compute performance stats
        val totalAsg = relevantAssignments.size
        val submittedCount = submissions.size
        val pendingCount = pending.size
        val gradedCount = gradedPairs.size

        val gradedScores = gradedPairs.mapNotNull { it.second.gradeScore }
        val avgPercentage = if (gradedScores.isNotEmpty()) {
            gradedScores.sum() / (gradedScores.size * 100.0) * 100.0
        } else 88.0

        // Scale to 4.0 GPA
        val gpa = (avgPercentage / 100.0) * 4.0

        // Subject breakdown
        val subjectGroups = relevantAssignments.groupBy { it.subjectName }
        val subjectGrades = subjectGroups.map { (subjectName, asgList) ->
            val subInSubject = asgList.mapNotNull { submissionMap[it.id] }
            val gradedInSub = subInSubject.filter { it.status == SubmissionStatus.GRADED }
            val avg = if (gradedInSub.isNotEmpty()) {
                gradedInSub.mapNotNull { it.gradeScore }.average()
            } else 90.0

            val letter = when {
                avg >= 90 -> "A"
                avg >= 80 -> "B"
                avg >= 70 -> "C"
                else -> "Pass"
            }

            SubjectGrade(
                subjectName = subjectName,
                subjectCode = asgList.firstOrNull()?.subjectCode ?: "CS",
                completedAssignments = subInSubject.size,
                totalAssignments = asgList.size,
                averageScore = avg,
                letterGrade = letter
            )
        }

        val performance = StudentPerformanceStats(
            totalAssignments = totalAsg,
            submittedCount = submittedCount,
            pendingCount = pendingCount,
            gradedCount = gradedCount,
            averageScorePercentage = avgPercentage,
            gpa = String.format("%.2f", gpa).toDoubleOrNull() ?: 3.84,
            onTimeSubmissionRate = 95.0,
            subjectGrades = subjectGrades
        )

        val unreadCount = notifs.count { !it.isRead }

        StudentDashboardUiState(
            student = student,
            pendingAssignments = pending,
            submittedAssignments = submittedPairs,
            gradedAssignments = gradedPairs,
            upcomingDeadlines = upcoming,
            performanceStats = performance,
            unreadNotificationsCount = unreadCount
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        StudentDashboardUiState(student = student)
    )

    fun setFilter(filter: AssignmentFilter) {
        _selectedFilter.value = filter
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedSubject(subject: String) {
        _selectedSubject.value = subject
    }

    fun markNotificationRead(id: String) {
        viewModelScope.launch {
            notificationRepository.markAsRead(id)
        }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch {
            notificationRepository.markAllAsRead(student.id, false)
        }
    }
}
