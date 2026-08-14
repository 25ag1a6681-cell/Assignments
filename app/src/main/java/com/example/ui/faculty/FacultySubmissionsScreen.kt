package com.example.ui.faculty

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Grade
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.InsertDriveFile
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CampusRepository
import com.example.model.Assignment
import com.example.model.AssignmentSubmission
import com.example.model.UserProfile
import com.example.ui.common.CampusTopHeader
import com.example.ui.common.EmptyStateView
import com.example.ui.common.UserAvatar
import com.example.ui.theme.StatusGraded
import com.example.ui.theme.StatusOverdue
import com.example.ui.theme.StatusPending
import com.example.ui.theme.StatusSubmitted

data class StudentSubmissionDisplayItem(
    val student: UserProfile,
    val submission: AssignmentSubmission?,
    val displayStatus: String, // "Submitted", "Not Submitted", "Late", "Evaluated"
    val assignment: Assignment?
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FacultySubmissionsScreen(
    assignments: List<Assignment>,
    submissions: List<AssignmentSubmission>,
    initialAssignmentId: String? = null,
    onEvaluateSubmission: (submissionId: String, marks: Int, feedback: String) -> Boolean = { _, _, _ -> true },
    modifier: Modifier = Modifier
) {
    var selectedAssignmentId by remember(initialAssignmentId) {
        mutableStateOf(initialAssignmentId ?: assignments.firstOrNull()?.id)
    }
    var assignmentDropdownExpanded by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("All Students", "Submitted", "Not Submitted", "Late", "Evaluated")
    var searchQuery by remember { mutableStateOf("") }

    // Dialog states
    var submissionToGrade by remember { mutableStateOf<AssignmentSubmission?>(null) }
    var submissionToViewFile by remember { mutableStateOf<AssignmentSubmission?>(null) }

    val activeAssignment = remember(assignments, selectedAssignmentId) {
        assignments.find { it.id == selectedAssignmentId } ?: assignments.firstOrNull()
    }

    // Build the complete student roster view for the active assignment
    val studentDisplayList = remember(activeAssignment, submissions, searchQuery, selectedTab) {
        val roster = CampusRepository.classRoster
        val relevantSubmissions = if (activeAssignment != null) {
            submissions.filter { it.assignmentId == activeAssignment.id }
        } else submissions

        val fullList = roster.map { student ->
            val sub = relevantSubmissions.find { it.studentId == student.id }
            val status = when {
                sub == null -> "Not Submitted"
                sub.isEvaluated -> "Evaluated"
                sub.status.equals("Late", ignoreCase = true) -> "Late"
                else -> "Submitted"
            }
            StudentSubmissionDisplayItem(
                student = student,
                submission = sub,
                displayStatus = status,
                assignment = activeAssignment
            )
        }

        fullList.filter { item ->
            val matchesTab = when (selectedTab) {
                1 -> item.displayStatus == "Submitted" || item.displayStatus == "Late" || item.displayStatus == "Evaluated"
                2 -> item.displayStatus == "Not Submitted"
                3 -> item.displayStatus == "Late"
                4 -> item.displayStatus == "Evaluated"
                else -> true
            }

            val matchesSearch = searchQuery.isBlank() ||
                    item.student.name.contains(searchQuery, ignoreCase = true) ||
                    item.student.rollNumber.contains(searchQuery, ignoreCase = true) ||
                    item.student.email.contains(searchQuery, ignoreCase = true)

            matchesTab && matchesSearch
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        CampusTopHeader(
            title = "Class Submissions & Grading",
            subtitle = "Review student coursework & publish marks",
            user = null
        )

        // Assignment Selector Dropdown
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                ExposedDropdownMenuBox(
                    expanded = assignmentDropdownExpanded,
                    onExpandedChange = { assignmentDropdownExpanded = !assignmentDropdownExpanded }
                ) {
                    OutlinedTextField(
                        value = if (activeAssignment != null)
                            "${activeAssignment.courseCode}: ${activeAssignment.title} (${activeAssignment.section})"
                        else "All Coursework",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Select Course Assignment") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = assignmentDropdownExpanded) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .testTag("submissions_assignment_dropdown")
                    )

                    ExposedDropdownMenu(
                        expanded = assignmentDropdownExpanded,
                        onDismissRequest = { assignmentDropdownExpanded = false }
                    ) {
                        assignments.forEach { asg ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text("${asg.courseCode}: ${asg.title}", fontWeight = FontWeight.Bold)
                                        Text("${asg.section} • Due: ${asg.dueDate}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                },
                                onClick = {
                                    selectedAssignmentId = asg.id
                                    assignmentDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                // Assignment Class Performance & Report Metrics
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Coursework Class Report",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Class Size: ${CampusRepository.classRoster.size} Students",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        val roster = CampusRepository.classRoster
                        val relevantSubs = if (activeAssignment != null) {
                            submissions.filter { it.assignmentId == activeAssignment.id }
                        } else submissions
                        val totalCount = roster.size
                        val subCount = relevantSubs.size
                        val notSubCount = maxOf(0, totalCount - subCount)
                        val lateSubCount = relevantSubs.count { it.status.equals("Late", ignoreCase = true) }
                        val evalCount = relevantSubs.count { it.isEvaluated }
                        val evaluatedList = relevantSubs.filter { it.isEvaluated && it.marksObtained != null }
                        val avgScore = if (evaluatedList.isNotEmpty()) {
                            (evaluatedList.sumOf { it.marksObtained ?: 0 }.toDouble() / evaluatedList.size).let { (it * 10).toInt() / 10.0 }
                        } else 0.0
                        val maxMarksVal = activeAssignment?.maximumMarks ?: 100

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(text = "$subCount", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = StatusSubmitted)
                                    Text(text = "Submitted", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (notSubCount > 0) StatusOverdue.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surface,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { selectedTab = 2 }
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(text = "$notSubCount", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = if (notSubCount > 0) StatusOverdue else MaterialTheme.colorScheme.onSurface)
                                    Text(text = "Missing", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(text = "$lateSubCount", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = StatusPending)
                                    Text(text = "Late", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(text = "$evalCount", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = StatusGraded)
                                    Text(text = "Graded", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.weight(1.2f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(text = "$avgScore/$maxMarksVal", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    Text(text = "Avg Marks", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Search Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search by student name or roll number...", fontSize = 13.sp) },
                leadingIcon = {
                    Icon(imageVector = Icons.Default.Search, contentDescription = "Search", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear")
                        }
                    }
                },
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .testTag("submissions_student_search")
            )
        }

        // Status Tabs (All Students, Submitted, Not Submitted, Late, Evaluated)
        PrimaryTabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = {
                        Text(
                            text = title,
                            fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 12.sp
                        )
                    },
                    modifier = Modifier.testTag("submissions_tab_$index")
                )
            }
        }

        // Student Submissions Roster List
        if (studentDisplayList.isEmpty()) {
            EmptyStateView(
                icon = Icons.Default.People,
                title = "No Students Found",
                description = "No students match your search or filter selection."
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(studentDisplayList, key = { it.student.id + (it.assignment?.id ?: "") }) { item ->
                    StudentRosterItemCard(
                        item = item,
                        onViewFile = { sub -> submissionToViewFile = sub },
                        onGrade = { sub -> submissionToGrade = sub }
                    )
                }
            }
        }
    }

    // =========================================================================
    // Faculty Grading & Feedback Dialog
    // =========================================================================
    submissionToGrade?.let { submission ->
        val maxMarks = activeAssignment?.maximumMarks ?: submission.totalMarks
        FacultyGradingDialog(
            submission = submission,
            maxMarks = maxMarks,
            onSave = { marks, feedback ->
                onEvaluateSubmission(submission.id, marks, feedback)
                submissionToGrade = null
            },
            onDismiss = { submissionToGrade = null }
        )
    }

    // =========================================================================
    // Document Preview Viewer Dialog
    // =========================================================================
    submissionToViewFile?.let { sub ->
        AlertDialog(
            onDismissRequest = { submissionToViewFile = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Description, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = sub.fileName, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.InsertDriveFile,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(50.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Student Submission: ${sub.studentName}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Format: ${sub.fileType} • Size: ${sub.fileSize}\nTimestamp: ${sub.submittedAt}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            },
            confirmButton = {
                Button(onClick = { submissionToViewFile = null }) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
fun StudentRosterItemCard(
    item: StudentSubmissionDisplayItem,
    onViewFile: (AssignmentSubmission) -> Unit,
    onGrade: (AssignmentSubmission) -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("roster_student_${item.student.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header: Student Avatar, Name, Roll, and Status Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    UserAvatar(
                        photoUrl = item.student.photoUrl,
                        name = item.student.name,
                        size = 42.dp
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = item.student.name,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${item.student.rollNumber} • ${item.student.email}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Status Badge
                StatusDisplayChip(status = item.displayStatus, marks = item.submission?.marksObtained, maxMarks = item.assignment?.maximumMarks ?: 100)
            }

            // Submission File & Evaluation details (if submitted)
            if (item.submission != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = Icons.Default.AttachFile,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${item.submission.fileName} (${item.submission.fileSize})",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Text(
                            text = item.submission.submittedAt,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (!item.submission.feedback.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Feedback: \"${item.submission.feedback}\"",
                        fontSize = 11.sp,
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                Spacer(modifier = Modifier.height(8.dp))

                // Actions: View File & Grade
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { onViewFile(item.submission) },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Description, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("View File", fontSize = 12.sp)
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = { onGrade(item.submission) },
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (item.submission.isEvaluated) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .height(34.dp)
                            .testTag("grade_submission_${item.submission.id}")
                    ) {
                        Icon(
                            imageVector = if (item.submission.isEvaluated) Icons.Default.Edit else Icons.Default.Grade,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (item.submission.isEvaluated) "Edit Grade" else "Award Marks",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Awaiting student submission for ${item.assignment?.dueDate ?: "this assignment"}.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun StatusDisplayChip(
    status: String,
    marks: Int?,
    maxMarks: Int
) {
    val (bgColor, textColor, label, icon) = when (status) {
        "Evaluated" -> Quad(StatusGraded.copy(alpha = 0.15f), Color(0xFF047857), if (marks != null) "$marks/$maxMarks" else "Graded", Icons.Default.CheckCircle)
        "Submitted" -> Quad(StatusSubmitted.copy(alpha = 0.15f), Color(0xFF1D4ED8), "Submitted", Icons.Default.CheckCircle)
        "Late" -> Quad(StatusOverdue.copy(alpha = 0.15f), Color(0xFFB91C1C), "Late", Icons.Default.Schedule)
        else -> Quad(StatusPending.copy(alpha = 0.15f), Color(0xFFB45309), "Not Submitted", Icons.Default.HourglassEmpty)
    }

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = bgColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = textColor, modifier = Modifier.size(13.dp))
            Text(text = label, color = textColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@Composable
fun FacultyGradingDialog(
    submission: AssignmentSubmission,
    maxMarks: Int,
    onSave: (marks: Int, feedback: String) -> Unit,
    onDismiss: () -> Unit
) {
    var marksInput by remember { mutableStateOf(submission.marksObtained?.toString() ?: "") }
    var feedbackInput by remember { mutableStateOf(submission.feedback ?: "") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val quickPercentages = listOf(100, 90, 80, 75)
    val quickFeedbacks = listOf(
        "Excellent work! Thorough analysis and clean execution.",
        "Good effort. Please review edge cases in Question 3.",
        "Well-structured solution with clear documentation.",
        "Submitted on time with comprehensive benchmarks."
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(text = "Grade Submission", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(
                    text = "${submission.studentName} (${submission.studentRoll})",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Submission summary preview
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = "Coursework: ${submission.assignmentTitle}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "File: ${submission.fileName} (${submission.fileSize})",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Marks Input Field
                OutlinedTextField(
                    value = marksInput,
                    onValueChange = {
                        val numeric = it.filter { char -> char.isDigit() }
                        marksInput = numeric
                        val score = numeric.toIntOrNull()
                        errorMessage = if (score != null && score > maxMarks) {
                            "Marks cannot exceed maximum marks ($maxMarks)"
                        } else null
                    },
                    label = { Text("Awarded Marks (Max $maxMarks) *") },
                    isError = errorMessage != null,
                    supportingText = {
                        if (errorMessage != null) {
                            Text(errorMessage!!, color = MaterialTheme.colorScheme.error)
                        } else {
                            Text("Enter score out of $maxMarks")
                        }
                    },
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("marks_input_field")
                )

                // Quick percentage score chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    quickPercentages.forEach { pct ->
                        val calcScore = (maxMarks * pct / 100)
                        FilterChip(
                            selected = marksInput == calcScore.toString(),
                            onClick = {
                                marksInput = calcScore.toString()
                                errorMessage = null
                            },
                            label = { Text("$pct% ($calcScore)", fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                    }
                }

                // Feedback text input
                OutlinedTextField(
                    value = feedbackInput,
                    onValueChange = { feedbackInput = it },
                    label = { Text("Feedback & Comments for Student") },
                    placeholder = { Text("Write constructive remarks...") },
                    minLines = 3,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("grading_feedback_input")
                )

                // Quick feedback presets
                Text(
                    text = "Quick Feedback Presets:",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    quickFeedbacks.take(2).forEach { preset ->
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { feedbackInput = preset }
                        ) {
                            Text(
                                text = preset,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val marks = marksInput.toIntOrNull()
                    if (marks == null) {
                        errorMessage = "Please enter valid marks"
                        return@Button
                    }
                    if (marks > maxMarks) {
                        errorMessage = "Marks cannot exceed $maxMarks"
                        return@Button
                    }
                    onSave(marks, feedbackInput)
                },
                modifier = Modifier.testTag("save_grade_button")
            ) {
                Text("Save Grade")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
