package com.example.viewmodel

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CampusRepository
import com.example.model.AppNotification
import com.example.model.Assignment
import com.example.model.AssignmentSubmission
import com.example.model.StudentPerformance
import com.example.model.UserProfile
import com.example.model.UserRole
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class StudentTab {
    HOME,
    ASSIGNMENTS,
    PERFORMANCE,
    NOTIFICATIONS,
    PROFILE
}

enum class FacultyTab {
    DASHBOARD,
    ASSIGNMENTS,
    CREATE_ASSIGNMENT,
    SUBMISSIONS,
    PROFILE
}

data class MainUiState(
    val currentUser: UserProfile? = null,
    val isLoading: Boolean = false,
    val selectedRoleForLogin: UserRole = UserRole.STUDENT,
    val studentTab: StudentTab = StudentTab.HOME,
    val facultyTab: FacultyTab = FacultyTab.DASHBOARD,
    val studentAssignments: List<Assignment> = emptyList(),
    val facultyAssignments: List<Assignment> = emptyList(),
    val submissions: List<AssignmentSubmission> = emptyList(),
    val notifications: List<AppNotification> = emptyList(),
    val performance: StudentPerformance? = null,
    val assignmentFilter: String = "ALL",
    val facultyAssignmentFilter: String = "ALL",
    val submissionFilter: String = "ALL",
    val selectedAssignmentIdForGrading: String? = null,
    val assignmentCreationSuccessMessage: String? = null,
    val errorMessage: String? = null
)

class MainViewModel : ViewModel() {

    private val _selectedRoleForLogin = MutableStateFlow(UserRole.STUDENT)
    private val _studentTab = MutableStateFlow(StudentTab.HOME)
    private val _facultyTab = MutableStateFlow(FacultyTab.DASHBOARD)
    private val _isLoading = MutableStateFlow(false)
    private val _assignmentFilter = MutableStateFlow("ALL")
    private val _facultyAssignmentFilter = MutableStateFlow("ALL")
    private val _submissionFilter = MutableStateFlow("ALL")
    private val _selectedAssignmentIdForGrading = MutableStateFlow<String?>(null)
    private val _successMessage = MutableStateFlow<String?>(null)
    private val _errorMessage = MutableStateFlow<String?>(null)

    private data class AuthAndCourseState(
        val user: UserProfile?,
        val studentAssignments: List<Assignment>,
        val facultyAssignments: List<Assignment>
    )

    private data class SubmissionsAndNotifsState(
        val submissions: List<AssignmentSubmission>,
        val notifications: List<AppNotification>,
        val performance: StudentPerformance?
    )

    private data class TabAndLoadingState(
        val isLoading: Boolean,
        val selectedRole: UserRole,
        val studentTab: StudentTab,
        val facultyTab: FacultyTab
    )

    private data class FilterState(
        val assignmentFilter: String,
        val facultyAssignmentFilter: String,
        val submissionFilter: String
    )

    private data class MessageAndSelectionState(
        val selectedAssignmentId: String?,
        val successMessage: String?,
        val errorMessage: String?
    )

    val uiState: StateFlow<MainUiState> = combine(
        combine(
            CampusRepository.currentUser,
            CampusRepository.studentAssignments,
            CampusRepository.facultyAssignments
        ) { user, studentAsgs, facultyAsgs ->
            AuthAndCourseState(user, studentAsgs, facultyAsgs)
        },
        combine(
            CampusRepository.submissions,
            CampusRepository.notifications,
            CampusRepository.studentPerformance
        ) { subs, notifs, perf ->
            SubmissionsAndNotifsState(subs, notifs, perf)
        },
        combine(
            _isLoading,
            _selectedRoleForLogin,
            _studentTab,
            _facultyTab
        ) { loading, role, sTab, fTab ->
            TabAndLoadingState(loading, role, sTab, fTab)
        },
        combine(
            _assignmentFilter,
            _facultyAssignmentFilter,
            _submissionFilter
        ) { aF, faF, subF ->
            FilterState(aF, faF, subF)
        },
        combine(
            _selectedAssignmentIdForGrading,
            _successMessage,
            _errorMessage
        ) { asgId, succ, err ->
            MessageAndSelectionState(asgId, succ, err)
        }
    ) { authState, subState, tabState, filterState, msgState ->
        MainUiState(
            currentUser = authState.user,
            isLoading = tabState.isLoading,
            selectedRoleForLogin = tabState.selectedRole,
            studentTab = tabState.studentTab,
            facultyTab = tabState.facultyTab,
            studentAssignments = authState.studentAssignments,
            facultyAssignments = authState.facultyAssignments,
            submissions = subState.submissions,
            notifications = subState.notifications,
            performance = subState.performance,
            assignmentFilter = filterState.assignmentFilter,
            facultyAssignmentFilter = filterState.facultyAssignmentFilter,
            submissionFilter = filterState.submissionFilter,
            selectedAssignmentIdForGrading = msgState.selectedAssignmentId,
            assignmentCreationSuccessMessage = msgState.successMessage,
            errorMessage = msgState.errorMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MainUiState()
    )

    fun setSelectedRoleForLogin(role: UserRole) {
        _selectedRoleForLogin.value = role
    }

    fun setStudentTab(tab: StudentTab) {
        _studentTab.value = tab
    }

    fun setFacultyTab(tab: FacultyTab) {
        _facultyTab.value = tab
    }

    fun setAssignmentFilter(filter: String) {
        _assignmentFilter.value = filter
    }

    fun setFacultyAssignmentFilter(filter: String) {
        _facultyAssignmentFilter.value = filter
    }

    fun setSubmissionFilter(filter: String) {
        _submissionFilter.value = filter
    }

    fun setSelectedAssignmentIdForGrading(assignmentId: String?) {
        _selectedAssignmentIdForGrading.value = assignmentId
    }

    fun selectAssignmentForGrading(assignmentId: String) {
        _selectedAssignmentIdForGrading.value = assignmentId
        _facultyTab.value = FacultyTab.SUBMISSIONS
    }

    fun clearMessages() {
        _successMessage.value = null
        _errorMessage.value = null
    }

    fun signInAsStudentDemo() {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                CampusRepository.signInAsStudent()
                _studentTab.value = StudentTab.HOME
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun signInAsFacultyDemo() {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                CampusRepository.signInAsFaculty()
                _facultyTab.value = FacultyTab.DASHBOARD
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun signInWithGoogle(context: Context, targetRole: UserRole) {
        _isLoading.value = true
        _errorMessage.value = null

        viewModelScope.launch {
            try {
                val credentialManager = CredentialManager.create(context)
                val googleIdOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId("dummy_client_id.apps.googleusercontent.com")
                    .setAutoSelectEnabled(false)
                    .build()

                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
                    .build()

                val result = credentialManager.getCredential(
                    request = request,
                    context = context as? Activity ?: context
                )

                val credential = result.credential
                if (credential is androidx.credentials.CustomCredential &&
                    credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                ) {
                    val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                    val displayName = googleIdTokenCredential.displayName ?: googleIdTokenCredential.id
                    val email = googleIdTokenCredential.id
                    val profilePicture = googleIdTokenCredential.profilePictureUri?.toString()

                    CampusRepository.signInWithGoogleCredentials(
                        name = displayName,
                        email = email,
                        photoUrl = profilePicture,
                        selectedRole = targetRole
                    )
                    if (targetRole == UserRole.STUDENT) {
                        _studentTab.value = StudentTab.HOME
                    } else {
                        _facultyTab.value = FacultyTab.DASHBOARD
                    }
                } else {
                    performInstitutionalLogin(targetRole)
                }
            } catch (e: GetCredentialException) {
                Log.w("CampusSubmitAuth", "CredentialManager fallback: ${e.message}")
                performInstitutionalLogin(targetRole)
            } catch (e: Exception) {
                Log.w("CampusSubmitAuth", "General auth fallback: ${e.message}")
                performInstitutionalLogin(targetRole)
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun performInstitutionalLogin(role: UserRole) {
        if (role == UserRole.STUDENT) {
            CampusRepository.signInAsStudent()
            _studentTab.value = StudentTab.HOME
        } else {
            CampusRepository.signInAsFaculty()
            _facultyTab.value = FacultyTab.DASHBOARD
        }
    }

    fun switchRole(newRole: UserRole) {
        CampusRepository.switchRole(newRole)
        if (newRole == UserRole.STUDENT) {
            _studentTab.value = StudentTab.HOME
        } else {
            _facultyTab.value = FacultyTab.DASHBOARD
        }
    }

    fun signOut() {
        CampusRepository.signOut()
        _studentTab.value = StudentTab.HOME
        _facultyTab.value = FacultyTab.DASHBOARD
    }

    // =========================================================================
    // Assignment Submission
    // =========================================================================
    fun submitAssignment(
        assignmentId: String,
        fileName: String,
        fileType: String,
        fileSize: String,
        fileUri: String? = null
    ): Boolean {
        val success = CampusRepository.submitAssignment(
            assignmentId = assignmentId,
            fileName = fileName,
            fileType = fileType,
            fileSize = fileSize,
            fileUri = fileUri
        )
        if (success) {
            _successMessage.value = "Assignment submitted successfully!"
        } else {
            _errorMessage.value = "Failed to submit assignment. Please try again."
        }
        return success
    }

    // =========================================================================
    // Faculty Grading
    // =========================================================================
    fun evaluateSubmission(
        submissionId: String,
        marksObtained: Int,
        feedback: String
    ): Boolean {
        if (marksObtained < 0) {
            _errorMessage.value = "Marks obtained cannot be negative."
            return false
        }
        val success = CampusRepository.evaluateSubmission(
            submissionId = submissionId,
            marksObtained = marksObtained,
            feedback = feedback
        )
        if (success) {
            _successMessage.value = "Marks & feedback saved successfully!"
        }
        return success
    }

    // =========================================================================
    // Faculty Assignment CRUD
    // =========================================================================
    fun createAssignment(
        title: String,
        courseCode: String,
        courseName: String,
        department: String,
        year: String,
        section: String,
        dueDate: String,
        dueTime: String,
        totalMarks: Int,
        description: String,
        referenceFileName: String? = null,
        referenceFileSize: String? = null
    ): Boolean {
        if (title.isBlank() || courseCode.isBlank() || dueDate.isBlank()) {
            _errorMessage.value = "Please complete all required fields."
            return false
        }

        CampusRepository.createAssignment(
            title = title.trim(),
            courseCode = courseCode.trim(),
            courseName = courseName.trim(),
            department = department,
            year = year,
            section = section,
            dueDate = dueDate.trim(),
            dueTime = dueTime.trim(),
            totalMarks = totalMarks,
            description = description.trim(),
            referenceFileName = referenceFileName,
            referenceFileSize = referenceFileSize
        )

        _successMessage.value = "Assignment '$title' published successfully to $section!"
        _facultyTab.value = FacultyTab.ASSIGNMENTS
        return true
    }

    fun updateAssignment(
        assignmentId: String,
        title: String,
        courseCode: String,
        courseName: String,
        department: String,
        year: String,
        section: String,
        dueDate: String,
        dueTime: String,
        totalMarks: Int,
        description: String
    ): Boolean {
        if (title.isBlank() || courseCode.isBlank() || dueDate.isBlank()) {
            _errorMessage.value = "Please complete all required fields."
            return false
        }

        CampusRepository.updateAssignment(
            assignmentId = assignmentId,
            title = title.trim(),
            courseCode = courseCode.trim(),
            courseName = courseName.trim(),
            department = department,
            year = year,
            section = section,
            dueDate = dueDate.trim(),
            dueTime = dueTime.trim(),
            totalMarks = totalMarks,
            description = description.trim()
        )

        _successMessage.value = "Assignment updated successfully!"
        return true
    }

    fun deleteAssignment(assignmentId: String): Boolean {
        val success = CampusRepository.deleteAssignment(assignmentId)
        if (success) {
            _successMessage.value = "Assignment deleted."
        }
        return success
    }

    fun markNotificationRead(id: String) {
        CampusRepository.markNotificationRead(id)
    }

    fun markAllNotificationsRead() {
        CampusRepository.markAllNotificationsRead()
    }
}
