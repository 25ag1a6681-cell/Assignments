package com.example.ui.student

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.Assignment

enum class StudentTab {
    HOME,
    ASSIGNMENTS,
    PERFORMANCE,
    NOTIFICATIONS,
    PROFILE
}

@Composable
fun StudentMainScreen(
    viewModel: StudentViewModel,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    var currentTab by remember { mutableStateOf(StudentTab.HOME) }
    val dashboardState by viewModel.dashboardState.collectAsStateWithLifecycle()

    Scaffold(
        bottomBar = {
            NavigationBar(
                modifier = Modifier.testTag("student_bottom_navigation")
            ) {
                NavigationBarItem(
                    selected = currentTab == StudentTab.HOME,
                    onClick = { currentTab = StudentTab.HOME },
                    icon = {
                        Icon(
                            imageVector = if (currentTab == StudentTab.HOME) Icons.Filled.Home else Icons.Outlined.Home,
                            contentDescription = "Home"
                        )
                    },
                    label = { Text("Home") },
                    modifier = Modifier.testTag("nav_student_home")
                )

                NavigationBarItem(
                    selected = currentTab == StudentTab.ASSIGNMENTS,
                    onClick = { currentTab = StudentTab.ASSIGNMENTS },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (dashboardState.pendingAssignments.isNotEmpty()) {
                                    Badge { Text(dashboardState.pendingAssignments.size.toString()) }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = if (currentTab == StudentTab.ASSIGNMENTS) Icons.Filled.Assignment else Icons.Outlined.Assignment,
                                contentDescription = "Assignments"
                            )
                        }
                    },
                    label = { Text("Assignments") },
                    modifier = Modifier.testTag("nav_student_assignments")
                )

                NavigationBarItem(
                    selected = currentTab == StudentTab.PERFORMANCE,
                    onClick = { currentTab = StudentTab.PERFORMANCE },
                    icon = {
                        Icon(
                            imageVector = if (currentTab == StudentTab.PERFORMANCE) Icons.Filled.Assessment else Icons.Outlined.Assessment,
                            contentDescription = "Performance"
                        )
                    },
                    label = { Text("Performance") },
                    modifier = Modifier.testTag("nav_student_performance")
                )

                NavigationBarItem(
                    selected = currentTab == StudentTab.NOTIFICATIONS,
                    onClick = { currentTab = StudentTab.NOTIFICATIONS },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (dashboardState.unreadNotificationsCount > 0) {
                                    Badge { Text(dashboardState.unreadNotificationsCount.toString()) }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = if (currentTab == StudentTab.NOTIFICATIONS) Icons.Filled.Notifications else Icons.Outlined.Notifications,
                                contentDescription = "Notifications"
                            )
                        }
                    },
                    label = { Text("Notifications") },
                    modifier = Modifier.testTag("nav_student_notifications")
                )

                NavigationBarItem(
                    selected = currentTab == StudentTab.PROFILE,
                    onClick = { currentTab = StudentTab.PROFILE },
                    icon = {
                        Icon(
                            imageVector = if (currentTab == StudentTab.PROFILE) Icons.Filled.Person else Icons.Outlined.Person,
                            contentDescription = "Profile"
                        )
                    },
                    label = { Text("Profile") },
                    modifier = Modifier.testTag("nav_student_profile")
                )
            }
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                StudentTab.HOME -> {
                    StudentHomeScreen(
                        viewModel = viewModel,
                        onNavigateToAssignments = { filter ->
                            viewModel.setFilter(filter)
                            currentTab = StudentTab.ASSIGNMENTS
                        },
                        onNavigateToPerformance = {
                            currentTab = StudentTab.PERFORMANCE
                        },
                        onNavigateToNotifications = {
                            currentTab = StudentTab.NOTIFICATIONS
                        },
                        onNavigateToProfile = {
                            currentTab = StudentTab.PROFILE
                        },
                        onAssignmentClick = {
                            currentTab = StudentTab.ASSIGNMENTS
                        }
                    )
                }
                StudentTab.ASSIGNMENTS -> {
                    StudentAssignmentsScreen(viewModel = viewModel)
                }
                StudentTab.PERFORMANCE -> {
                    StudentPerformanceScreen(viewModel = viewModel)
                }
                StudentTab.NOTIFICATIONS -> {
                    StudentNotificationsScreen(viewModel = viewModel)
                }
                StudentTab.PROFILE -> {
                    StudentProfileScreen(
                        student = dashboardState.student,
                        onLogout = onLogout
                    )
                }
            }
        }
    }
}
