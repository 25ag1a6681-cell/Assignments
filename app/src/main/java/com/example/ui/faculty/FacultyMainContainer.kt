package com.example.ui.faculty

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.AddCircle
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.FacultyTab
import com.example.viewmodel.MainUiState
import com.example.viewmodel.MainViewModel

@Composable
fun FacultyMainContainer(
    state: MainUiState,
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val user = state.currentUser ?: return
    val pendingEvaluationsCount = state.facultyAssignments.sumOf { it.pendingGrading }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.assignmentCreationSuccessMessage) {
        state.assignmentCreationSuccessMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessages()
        }
    }

    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let { err ->
            snackbarHostState.showSnackbar(err)
            viewModel.clearMessages()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 3.dp
            ) {
                // Dashboard
                NavigationBarItem(
                    selected = state.facultyTab == FacultyTab.DASHBOARD,
                    onClick = { viewModel.setFacultyTab(FacultyTab.DASHBOARD) },
                    icon = {
                        Icon(
                            imageVector = if (state.facultyTab == FacultyTab.DASHBOARD) Icons.Filled.Dashboard else Icons.Outlined.Dashboard,
                            contentDescription = "Dashboard"
                        )
                    },
                    label = { Text("Dashboard", fontSize = 11.sp, fontWeight = FontWeight.Medium) },
                    modifier = Modifier.testTag("nav_faculty_dashboard")
                )

                // Assignments
                NavigationBarItem(
                    selected = state.facultyTab == FacultyTab.ASSIGNMENTS,
                    onClick = { viewModel.setFacultyTab(FacultyTab.ASSIGNMENTS) },
                    icon = {
                        Icon(
                            imageVector = if (state.facultyTab == FacultyTab.ASSIGNMENTS) Icons.AutoMirrored.Filled.Assignment else Icons.AutoMirrored.Outlined.Assignment,
                            contentDescription = "Assignments"
                        )
                    },
                    label = { Text("Courses", fontSize = 11.sp, fontWeight = FontWeight.Medium) },
                    modifier = Modifier.testTag("nav_faculty_assignments")
                )

                // Create Assignment
                NavigationBarItem(
                    selected = state.facultyTab == FacultyTab.CREATE_ASSIGNMENT,
                    onClick = { viewModel.setFacultyTab(FacultyTab.CREATE_ASSIGNMENT) },
                    icon = {
                        Icon(
                            imageVector = if (state.facultyTab == FacultyTab.CREATE_ASSIGNMENT) Icons.Filled.AddCircle else Icons.Outlined.AddCircle,
                            contentDescription = "Create",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    label = { Text("Create", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) },
                    modifier = Modifier.testTag("nav_faculty_create")
                )

                // Submissions
                NavigationBarItem(
                    selected = state.facultyTab == FacultyTab.SUBMISSIONS,
                    onClick = { viewModel.setFacultyTab(FacultyTab.SUBMISSIONS) },
                    icon = {
                        if (pendingEvaluationsCount > 0) {
                            BadgedBox(badge = {
                                Badge(containerColor = MaterialTheme.colorScheme.tertiary) {
                                    Text("$pendingEvaluationsCount")
                                }
                            }) {
                                Icon(
                                    imageVector = if (state.facultyTab == FacultyTab.SUBMISSIONS) Icons.Filled.People else Icons.Outlined.People,
                                    contentDescription = "Submissions"
                                )
                            }
                        } else {
                            Icon(
                                imageVector = if (state.facultyTab == FacultyTab.SUBMISSIONS) Icons.Filled.People else Icons.Outlined.People,
                                contentDescription = "Submissions"
                            )
                        }
                    },
                    label = { Text("Submissions", fontSize = 11.sp, fontWeight = FontWeight.Medium) },
                    modifier = Modifier.testTag("nav_faculty_submissions")
                )

                // Profile
                NavigationBarItem(
                    selected = state.facultyTab == FacultyTab.PROFILE,
                    onClick = { viewModel.setFacultyTab(FacultyTab.PROFILE) },
                    icon = {
                        Icon(
                            imageVector = if (state.facultyTab == FacultyTab.PROFILE) Icons.Filled.Person else Icons.Outlined.Person,
                            contentDescription = "Profile"
                        )
                    },
                    label = { Text("Profile", fontSize = 11.sp, fontWeight = FontWeight.Medium) },
                    modifier = Modifier.testTag("nav_faculty_profile")
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (state.facultyTab) {
                FacultyTab.DASHBOARD -> FacultyHomeScreen(
                    user = user,
                    assignments = state.facultyAssignments,
                    submissions = state.submissions,
                    onNavigateTab = { tab -> viewModel.setFacultyTab(tab) }
                )
                FacultyTab.ASSIGNMENTS -> FacultyAssignmentsScreen(
                    assignments = state.facultyAssignments,
                    onCreateClick = { viewModel.setFacultyTab(FacultyTab.CREATE_ASSIGNMENT) },
                    onViewSubmissions = { assignmentId ->
                        viewModel.selectAssignmentForGrading(assignmentId)
                    },
                    onUpdateAssignment = { id, title, code, name, dept, year, sec, date, time, marks, desc ->
                        viewModel.updateAssignment(id, title, code, name, dept, year, sec, date, time, marks, desc)
                    },
                    onDeleteAssignment = { assignmentId ->
                        viewModel.deleteAssignment(assignmentId)
                    }
                )
                FacultyTab.CREATE_ASSIGNMENT -> FacultyCreateAssignmentScreen(
                    viewModel = viewModel
                )
                FacultyTab.SUBMISSIONS -> FacultySubmissionsScreen(
                    assignments = state.facultyAssignments,
                    submissions = state.submissions,
                    initialAssignmentId = state.selectedAssignmentIdForGrading,
                    onEvaluateSubmission = { subId, marks, feedback ->
                        viewModel.evaluateSubmission(subId, marks, feedback)
                    }
                )
                FacultyTab.PROFILE -> FacultyProfileScreen(
                    user = user,
                    onSwitchRole = { newRole -> viewModel.switchRole(newRole) },
                    onSignOut = { viewModel.signOut() }
                )
            }
        }
    }
}
