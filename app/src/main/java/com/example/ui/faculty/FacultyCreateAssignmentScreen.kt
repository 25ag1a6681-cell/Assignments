package com.example.ui.faculty

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Class
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Domain
import androidx.compose.material.icons.filled.Publish
import androidx.compose.material.icons.filled.Schedule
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.common.CampusTopHeader
import com.example.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FacultyCreateAssignmentScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    var title by remember { mutableStateOf("") }
    var selectedCourseCode by remember { mutableStateOf("CS-301") }
    var courseName by remember { mutableStateOf("Database Management Systems") }
    var department by remember { mutableStateOf("Computer Science & Engineering") }
    var year by remember { mutableStateOf("3rd Year") }
    var section by remember { mutableStateOf("Section A") }
    var dueDate by remember { mutableStateOf("Aug 25, 2026") }
    var dueTime by remember { mutableStateOf("11:59 PM") }
    var totalMarksText by remember { mutableStateOf("100") }
    var description by remember { mutableStateOf("") }
    var referenceFileName by remember { mutableStateOf<String?>(null) }
    var referenceFileSize by remember { mutableStateOf<String?>(null) }

    var courseMenuExpanded by remember { mutableStateOf(false) }
    var deptMenuExpanded by remember { mutableStateOf(false) }
    var yearMenuExpanded by remember { mutableStateOf(false) }
    var sectionMenuExpanded by remember { mutableStateOf(false) }
    var showSampleAttachmentDialog by remember { mutableStateOf(false) }

    val courses = listOf(
        "CS-301" to "Database Management Systems",
        "CS-302" to "Operating Systems Architecture",
        "CS-303" to "Machine Learning Fundamentals",
        "CS-304" to "Computer Networks & Protocols",
        "CS-305" to "Software Engineering"
    )

    val departments = listOf(
        "Computer Science & Engineering",
        "Electronics & Communication Engineering",
        "Information Technology",
        "Mechanical Engineering"
    )

    val years = listOf("1st Year", "2nd Year", "3rd Year", "4th Year", "All Years")
    val sections = listOf("Section A", "Section B", "Section A & B", "Section C", "All Sections")

    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        CampusTopHeader(
            title = "Create Assignment",
            subtitle = "Publish coursework to department, year & section",
            user = null
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .padding(bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Target Class & Subject Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Department & Subject Selection",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Subject Dropdown
                    ExposedDropdownMenuBox(
                        expanded = courseMenuExpanded,
                        onExpandedChange = { courseMenuExpanded = !courseMenuExpanded }
                    ) {
                        OutlinedTextField(
                            value = "$selectedCourseCode - $courseName",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Subject / Course Code") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = courseMenuExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .testTag("course_dropdown")
                        )

                        ExposedDropdownMenu(
                            expanded = courseMenuExpanded,
                            onDismissRequest = { courseMenuExpanded = false }
                        ) {
                            courses.forEach { (code, name) ->
                                DropdownMenuItem(
                                    text = { Text("$code - $name") },
                                    onClick = {
                                        selectedCourseCode = code
                                        courseName = name
                                        courseMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Department Dropdown
                    ExposedDropdownMenuBox(
                        expanded = deptMenuExpanded,
                        onExpandedChange = { deptMenuExpanded = !deptMenuExpanded }
                    ) {
                        OutlinedTextField(
                            value = department,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Department") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = deptMenuExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .testTag("dept_dropdown")
                        )

                        ExposedDropdownMenu(
                            expanded = deptMenuExpanded,
                            onDismissRequest = { deptMenuExpanded = false }
                        ) {
                            departments.forEach { dept ->
                                DropdownMenuItem(
                                    text = { Text(dept) },
                                    onClick = {
                                        department = dept
                                        deptMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Year & Section Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ExposedDropdownMenuBox(
                            expanded = yearMenuExpanded,
                            onExpandedChange = { yearMenuExpanded = !yearMenuExpanded },
                            modifier = Modifier.weight(1f)
                        ) {
                            OutlinedTextField(
                                value = year,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Year") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = yearMenuExpanded) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .testTag("year_dropdown")
                            )

                            ExposedDropdownMenu(
                                expanded = yearMenuExpanded,
                                onDismissRequest = { yearMenuExpanded = false }
                            ) {
                                years.forEach { yr ->
                                    DropdownMenuItem(
                                        text = { Text(yr) },
                                        onClick = {
                                            year = yr
                                            yearMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        ExposedDropdownMenuBox(
                            expanded = sectionMenuExpanded,
                            onExpandedChange = { sectionMenuExpanded = !sectionMenuExpanded },
                            modifier = Modifier.weight(1f)
                        ) {
                            OutlinedTextField(
                                value = section,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Section") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = sectionMenuExpanded) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .testTag("section_dropdown")
                            )

                            ExposedDropdownMenu(
                                expanded = sectionMenuExpanded,
                                onDismissRequest = { sectionMenuExpanded = false }
                            ) {
                                sections.forEach { sec ->
                                    DropdownMenuItem(
                                        text = { Text(sec) },
                                        onClick = {
                                            section = sec
                                            sectionMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Assignment Details & Deadline Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Assignment Instructions & Marks",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Assignment Title *") },
                        placeholder = { Text("e.g. Distributed 2PC Consensus Implementation") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("assignment_title_input")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = dueDate,
                            onValueChange = { dueDate = it },
                            label = { Text("Due Date *") },
                            modifier = Modifier
                                .weight(1.2f)
                                .testTag("due_date_input")
                        )

                        OutlinedTextField(
                            value = dueTime,
                            onValueChange = { dueTime = it },
                            label = { Text("Due Time") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("due_time_input")
                        )

                        OutlinedTextField(
                            value = totalMarksText,
                            onValueChange = { totalMarksText = it.filter { char -> char.isDigit() } },
                            label = { Text("Max Marks") },
                            modifier = Modifier
                                .weight(0.9f)
                                .testTag("total_marks_input")
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Instructions / Description *") },
                        placeholder = { Text("Detail the submission requirements, report rubric, and guidelines...") },
                        minLines = 4,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("assignment_description_input")
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Reference File Attachment
                    Text(
                        text = "Reference Material / Spec Document (Optional)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    if (referenceFileName == null) {
                        OutlinedButton(
                            onClick = { showSampleAttachmentDialog = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(imageVector = Icons.Default.AttachFile, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Attach Reference Problem Sheet / Starter Code")
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(imageVector = Icons.Default.Description, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(text = referenceFileName ?: "", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        Text(text = referenceFileSize ?: "1.5 MB", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                IconButton(onClick = { referenceFileName = null; referenceFileSize = null }) {
                                    Icon(imageVector = Icons.Default.Close, contentDescription = "Remove", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }

            // Publish Button
            Button(
                onClick = {
                    val marks = totalMarksText.toIntOrNull() ?: 100
                    viewModel.createAssignment(
                        title = title,
                        courseCode = selectedCourseCode,
                        courseName = courseName,
                        department = department,
                        year = year,
                        section = section,
                        dueDate = dueDate,
                        dueTime = dueTime,
                        totalMarks = marks,
                        description = description.ifBlank { "Please refer to the problem statement and submit on time." },
                        referenceFileName = referenceFileName,
                        referenceFileSize = referenceFileSize
                    )
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("publish_assignment_button")
            ) {
                Icon(imageVector = Icons.Default.Publish, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Publish Assignment to $section",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    if (showSampleAttachmentDialog) {
        AlertDialog(
            onDismissRequest = { showSampleAttachmentDialog = false },
            title = { Text("Select Reference Document", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val sampleSpecs = listOf(
                        Pair("${selectedCourseCode.lowercase()}_lab_specification.pdf", "1.8 MB"),
                        Pair("problem_statement_and_rubric.docx", "2.1 MB"),
                        Pair("starter_test_harness.zip", "3.5 MB")
                    )
                    sampleSpecs.forEach { (name, size) ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    referenceFileName = name
                                    referenceFileSize = size
                                    showSampleAttachmentDialog = false
                                }
                        ) {
                            Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.Description, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(text = name, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text(text = size, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    referenceFileName = "${selectedCourseCode.lowercase()}_assignment_guidelines.pdf"
                    referenceFileSize = "1.6 MB"
                    showSampleAttachmentDialog = false
                }) {
                    Text("Select Default")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSampleAttachmentDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
