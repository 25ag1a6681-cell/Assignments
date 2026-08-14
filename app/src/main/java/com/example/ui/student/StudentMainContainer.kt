package com.example.ui.student

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AssignmentStatus
import com.example.viewmodel.MainUiState
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.StudentTab

@Composable
fun StudentMainContainer(
    state: MainUiState,
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val user = state.currentUser ?: return
    val unreadNotifsCount = state.notifications.count { !it.isRead }
    val pendingAssignmentsCount = state.studentAssignments.count { it.studentStatus == AssignmentStatus.PENDING }
    val snackbarHostState = remember { androidx.compose.material3.SnackbarHostState() }

    androidx.compose.runtime.LaunchedEffect(state.assignmentCreationSuccessMessage) {
        state.assignmentCreationSuccessMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessages()
        }
    }

    androidx.compose.runtime.LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let { err ->
            snackbarHostState.showSnackbar(err)
            viewModel.clearMessages()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { androidx.compose.material3.SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 3.dp
            ) {
                // Home
                NavigationBarItem(
                    selected = state.studentTab == StudentTab.HOME,
                    onClick = { viewModel.setStudentTab(StudentTab.HOME) },
                    icon = {
                        Icon(
                            imageVector = if (state.studentTab == StudentTab.HOME) Icons.Filled.Home else Icons.Outlined.Home,
                            contentDescription = "Home"
                        )
                    },
                    label = { Text("Home", fontSize = 11.sp, fontWeight = FontWeight.Medium) },
                    modifier = Modifier.testTag("nav_student_home")
                )

                // Assignments
                NavigationBarItem(
                    selected = state.studentTab == StudentTab.ASSIGNMENTS,
                    onClick = { viewModel.setStudentTab(StudentTab.ASSIGNMENTS) },
                    icon = {
                        if (pendingAssignmentsCount > 0) {
                            BadgedBox(badge = {
                                Badge(containerColor = MaterialTheme.colorScheme.tertiary) {
                                    Text("$pendingAssignmentsCount")
                                }
                            }) {
                                Icon(
                                    imageVector = if (state.studentTab == StudentTab.ASSIGNMENTS) Icons.AutoMirrored.Filled.Assignment else Icons.AutoMirrored.Outlined.Assignment,
                                    contentDescription = "Assignments"
                                )
                            }
                        } else {
                            Icon(
                                imageVector = if (state.studentTab == StudentTab.ASSIGNMENTS) Icons.AutoMirrored.Filled.Assignment else Icons.AutoMirrored.Outlined.Assignment,
                                contentDescription = "Assignments"
                            )
                        }
                    },
                    label = { Text("Assignments", fontSize = 11.sp, fontWeight = FontWeight.Medium) },
                    modifier = Modifier.testTag("nav_student_assignments")
                )

                // Performance
                NavigationBarItem(
                    selected = state.studentTab == StudentTab.PERFORMANCE,
                    onClick = { viewModel.setStudentTab(StudentTab.PERFORMANCE) },
                    icon = {
                        Icon(
                            imageVector = if (state.studentTab == StudentTab.PERFORMANCE) Icons.AutoMirrored.Filled.TrendingUp else Icons.AutoMirrored.Outlined.TrendingUp,
                            contentDescription = "Performance"
                        )
                    },
                    label = { Text("Performance", fontSize = 11.sp, fontWeight = FontWeight.Medium) },
                    modifier = Modifier.testTag("nav_student_performance")
                )

                // Notifications
                NavigationBarItem(
                    selected = state.studentTab == StudentTab.NOTIFICATIONS,
                    onClick = { viewModel.setStudentTab(StudentTab.NOTIFICATIONS) },
                    icon = {
                        if (unreadNotifsCount > 0) {
                            BadgedBox(badge = {
                                Badge {
                                    Text("$unreadNotifsCount")
                                }
                            }) {
                                Icon(
                                    imageVector = if (state.studentTab == StudentTab.NOTIFICATIONS) Icons.Filled.Notifications else Icons.Outlined.Notifications,
                                    contentDescription = "Notifications"
                                )
                            }
                        } else {
                            Icon(
                                imageVector = if (state.studentTab == StudentTab.NOTIFICATIONS) Icons.Filled.Notifications else Icons.Outlined.Notifications,
                                contentDescription = "Notifications"
                            )
                        }
                    },
                    label = { Text("Alerts", fontSize = 11.sp, fontWeight = FontWeight.Medium) },
                    modifier = Modifier.testTag("nav_student_notifications")
                )

                // Profile
                NavigationBarItem(
                    selected = state.studentTab == StudentTab.PROFILE,
                    onClick = { viewModel.setStudentTab(StudentTab.PROFILE) },
                    icon = {
                        Icon(
                            imageVector = if (state.studentTab == StudentTab.PROFILE) Icons.Filled.Person else Icons.Outlined.Person,
                            contentDescription = "Profile"
                        )
                    },
                    label = { Text("Profile", fontSize = 11.sp, fontWeight = FontWeight.Medium) },
                    modifier = Modifier.testTag("nav_student_profile")
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (state.studentTab) {
                StudentTab.HOME -> StudentHomeScreen(
                    user = user,
                    assignments = state.studentAssignments,
                    performance = state.performance,
                    onNavigateTab = { tab -> viewModel.setStudentTab(tab) }
                )
                StudentTab.ASSIGNMENTS -> StudentAssignmentsScreen(
                    assignments = state.studentAssignments,
                    onSubmitAssignment = { assignmentId, fileName, fileType, fileSize ->
                        viewModel.submitAssignment(assignmentId, fileName, fileType, fileSize)
                    },
                    onProfileClick = { viewModel.setStudentTab(StudentTab.PROFILE) }
                )
                StudentTab.PERFORMANCE -> StudentPerformanceScreen(
                    performance = state.performance
                )
                StudentTab.NOTIFICATIONS -> StudentNotificationsScreen(
                    notifications = state.notifications,
                    onMarkRead = { id -> viewModel.markNotificationRead(id) },
                    onMarkAllRead = { viewModel.markAllNotificationsRead() }
                )
                StudentTab.PROFILE -> StudentProfileScreen(
                    user = user,
                    onSwitchRole = { newRole -> viewModel.switchRole(newRole) },
                    onSignOut = { viewModel.signOut() }
                )
            }
        }
    }
}
