package com.example.data

import com.example.model.AppNotification
import com.example.model.Assignment
import com.example.model.AssignmentStatus
import com.example.model.AssignmentSubmission
import com.example.model.NotificationType
import com.example.model.StudentPerformance
import com.example.model.SubjectPerformance
import com.example.model.UserProfile
import com.example.model.UserRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

object CampusRepository {

    // Default demo student profile
    private val demoStudent = UserProfile(
        id = "std_101",
        name = "Alex Chen",
        email = "alex.chen@campussubmit.edu",
        photoUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150&auto=format&fit=crop&q=80",
        role = UserRole.STUDENT,
        department = "Computer Science & Engineering",
        year = "3rd Year",
        section = "Section A",
        studentId = "CS2023-042",
        rollNumber = "CS2023-042",
        semester = "6th Semester",
        collegeName = "St. Lawrence Institute of Technology"
    )

    // Default demo faculty profile
    private val demoFaculty = UserProfile(
        id = "fac_201",
        name = "Dr. Sarah Jenkins",
        email = "s.jenkins@campussubmit.edu",
        photoUrl = "https://images.unsplash.com/photo-1573496359142-b8d87734a5a2?w=150&auto=format&fit=crop&q=80",
        role = UserRole.FACULTY,
        department = "Computer Science & Engineering",
        year = "3rd Year",
        section = "Section A & B",
        facultyId = "FAC-CS-08",
        designation = "Associate Professor & Head of Labs",
        collegeName = "St. Lawrence Institute of Technology"
    )

    // Enrolled students in CSE 3rd Year Section A & B for realistic class views
    val classRoster = listOf(
        UserProfile("std_101", "Alex Chen", "alex.chen@campussubmit.edu", "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=100&auto=format&fit=crop&q=80", UserRole.STUDENT, "Computer Science & Engineering", "3rd Year", "Section A", "CS2023-042", "CS2023-042"),
        UserProfile("std_102", "Marcus Vance", "m.vance@campussubmit.edu", "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=100&auto=format&fit=crop&q=80", UserRole.STUDENT, "Computer Science & Engineering", "3rd Year", "Section A", "CS2023-018", "CS2023-018"),
        UserProfile("std_103", "Priya Patel", "priya.p@campussubmit.edu", "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=100&auto=format&fit=crop&q=80", UserRole.STUDENT, "Computer Science & Engineering", "3rd Year", "Section A", "CS2023-055", "CS2023-055"),
        UserProfile("std_104", "David Kim", "david.kim@campussubmit.edu", "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=100&auto=format&fit=crop&q=80", UserRole.STUDENT, "Computer Science & Engineering", "3rd Year", "Section A", "CS2023-029", "CS2023-029"),
        UserProfile("std_105", "Sophia Taylor", "sophia.t@campussubmit.edu", "https://images.unsplash.com/photo-1544005313-94ddf0286df2?w=100&auto=format&fit=crop&q=80", UserRole.STUDENT, "Computer Science & Engineering", "3rd Year", "Section A", "CS2023-088", "CS2023-088"),
        UserProfile("std_106", "Liam Johnson", "liam.j@campussubmit.edu", "https://images.unsplash.com/photo-1522075469751-3a6694fb2f61?w=100&auto=format&fit=crop&q=80", UserRole.STUDENT, "Computer Science & Engineering", "3rd Year", "Section A", "CS2023-012", "CS2023-012"),
        UserProfile("std_107", "Emma Wilson", "emma.w@campussubmit.edu", "https://images.unsplash.com/photo-1517841905240-472988babdf9?w=100&auto=format&fit=crop&q=80", UserRole.STUDENT, "Computer Science & Engineering", "3rd Year", "Section B", "CS2023-033", "CS2023-033"),
        UserProfile("std_108", "Noah Martinez", "noah.m@campussubmit.edu", "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?w=100&auto=format&fit=crop&q=80", UserRole.STUDENT, "Computer Science & Engineering", "3rd Year", "Section B", "CS2023-067", "CS2023-067"),
        UserProfile("std_109", "Olivia Brown", "olivia.b@campussubmit.edu", "https://images.unsplash.com/photo-1524504388940-b1c1722653e1?w=100&auto=format&fit=crop&q=80", UserRole.STUDENT, "Computer Science & Engineering", "3rd Year", "Section B", "CS2023-091", "CS2023-091")
    )

    private val _currentUser = MutableStateFlow<UserProfile?>(null)
    val currentUser: StateFlow<UserProfile?> = _currentUser.asStateFlow()

    private val _studentAssignments = MutableStateFlow<List<Assignment>>(emptyList())
    val studentAssignments: StateFlow<List<Assignment>> = _studentAssignments.asStateFlow()

    private val _facultyAssignments = MutableStateFlow<List<Assignment>>(emptyList())
    val facultyAssignments: StateFlow<List<Assignment>> = _facultyAssignments.asStateFlow()

    private val _submissions = MutableStateFlow<List<AssignmentSubmission>>(emptyList())
    val submissions: StateFlow<List<AssignmentSubmission>> = _submissions.asStateFlow()

    private val _notifications = MutableStateFlow<List<AppNotification>>(emptyList())
    val notifications: StateFlow<List<AppNotification>> = _notifications.asStateFlow()

    private val _studentPerformance = MutableStateFlow(
        StudentPerformance(
            gpa = 3.84,
            totalAssignments = 16,
            submittedAssignments = 14,
            pendingAssignments = 2,
            lateSubmissions = 1,
            gradedAssignments = 12,
            totalMarksObtained = 1098,
            totalMaxMarks = 1200,
            overallPercentage = 91.5,
            averageScorePercent = 91.5,
            onTimeSubmissionRate = 93.0,
            subjectBreakdown = listOf(
                SubjectPerformance("CS-301", "Database Management Systems", 94, 4, 4, "A", 376, 400, 0),
                SubjectPerformance("CS-302", "Operating Systems Architecture", 88, 3, 4, "A-", 264, 300, 1),
                SubjectPerformance("CS-303", "Machine Learning Fundamentals", 96, 4, 4, "A+", 384, 400, 0),
                SubjectPerformance("CS-304", "Computer Networks & Protocols", 89, 3, 4, "A-", 267, 300, 1)
            )
        )
    )
    val studentPerformance: StateFlow<StudentPerformance> = _studentPerformance.asStateFlow()

    init {
        loadInitialData()
    }

    private fun loadInitialData() {
        val initialStudentAssignments = listOf(
            Assignment(
                id = "asg_1",
                title = "SQL Query Optimization & Indexing",
                courseCode = "CS-301",
                courseName = "Database Management Systems",
                subject = "Database Management Systems",
                department = "Computer Science & Engineering",
                year = "3rd Year",
                section = "Section A",
                facultyId = "fac_201",
                facultyName = "Dr. Sarah Jenkins",
                description = "Implement B-Tree indices and optimize multi-table JOIN queries on PostgreSQL with EXPLAIN ANALYZE benchmarks.",
                dueDate = "Aug 16, 2026",
                dueTime = "11:59 PM",
                totalMarks = 100,
                maximumMarks = 100,
                studentStatus = AssignmentStatus.PENDING,
                totalSubmissions = 34,
                totalStudents = 45,
                pendingGrading = 8,
                createdAt = "Aug 08, 2026",
                referenceFileName = "cs301_lab_spec_indexing.pdf",
                referenceFileSize = "1.4 MB"
            ),
            Assignment(
                id = "asg_2",
                title = "Kernel Process Scheduler Simulation",
                courseCode = "CS-302",
                courseName = "Operating Systems Architecture",
                subject = "Operating Systems Architecture",
                department = "Computer Science & Engineering",
                year = "3rd Year",
                section = "Section A",
                facultyId = "fac_202",
                facultyName = "Prof. Robert Davis",
                description = "Build a multi-level feedback queue CPU scheduler in C++ and generate latency histograms for CPU/IO bound tasks.",
                dueDate = "Aug 19, 2026",
                dueTime = "05:00 PM",
                totalMarks = 50,
                maximumMarks = 50,
                studentStatus = AssignmentStatus.PENDING,
                totalSubmissions = 19,
                totalStudents = 45,
                pendingGrading = 4,
                createdAt = "Aug 10, 2026",
                referenceFileName = "mlfq_scheduler_starter.zip",
                referenceFileSize = "3.2 MB"
            ),
            Assignment(
                id = "asg_3",
                title = "CNN Image Classifier on CIFAR-10",
                courseCode = "CS-303",
                courseName = "Machine Learning Fundamentals",
                subject = "Machine Learning Fundamentals",
                department = "Computer Science & Engineering",
                year = "3rd Year",
                section = "Section A",
                facultyId = "fac_203",
                facultyName = "Dr. Ananya Sharma",
                description = "Train a ResNet-18 architecture with PyTorch, perform ablation on learning rates, and submit test confusion matrix.",
                dueDate = "Aug 10, 2026",
                dueTime = "11:59 PM",
                totalMarks = 100,
                maximumMarks = 100,
                studentStatus = AssignmentStatus.GRADED,
                gradeScore = 96,
                gradeFeedback = "Exceptional hyperparameter tuning and well-articulated ablation analysis. Model accuracy reached 91.2%.",
                evaluatedAt = "Aug 12, 2026, 03:30 PM",
                submissionFileName = "alex_chen_cifar10_resnet.pdf",
                submissionFileSize = "4.5 MB",
                submissionFileType = "PDF",
                submissionDate = "Aug 10, 2026, 09:15 PM",
                totalSubmissions = 45,
                totalStudents = 45,
                pendingGrading = 0,
                createdAt = "Aug 01, 2026"
            ),
            Assignment(
                id = "asg_4",
                title = "TCP Flow Control Socket Implementation",
                courseCode = "CS-304",
                courseName = "Computer Networks & Protocols",
                subject = "Computer Networks & Protocols",
                department = "Computer Science & Engineering",
                year = "3rd Year",
                section = "Section A",
                facultyId = "fac_204",
                facultyName = "Prof. Michael Chang",
                description = "Implement sliding window protocol with selective repeat ARQ over UDP socket emulation with packet loss.",
                dueDate = "Aug 12, 2026",
                dueTime = "11:59 PM",
                totalMarks = 100,
                maximumMarks = 100,
                studentStatus = AssignmentStatus.SUBMITTED,
                submissionFileName = "tcp_selective_repeat_chen.pdf",
                submissionFileSize = "2.1 MB",
                submissionFileType = "PDF",
                submissionDate = "Aug 12, 2026, 10:45 PM",
                totalSubmissions = 42,
                totalStudents = 45,
                pendingGrading = 12,
                createdAt = "Aug 03, 2026"
            ),
            Assignment(
                id = "asg_5",
                title = "Software Design Patterns Case Study",
                courseCode = "CS-305",
                courseName = "Software Engineering",
                subject = "Software Engineering",
                department = "Computer Science & Engineering",
                year = "3rd Year",
                section = "Section A",
                facultyId = "fac_201",
                facultyName = "Dr. Sarah Jenkins",
                description = "Refactor legacy e-commerce backend code applying Factory, Observer, and Decorator design patterns.",
                dueDate = "Aug 02, 2026",
                dueTime = "06:00 PM",
                totalMarks = 50,
                maximumMarks = 50,
                studentStatus = AssignmentStatus.GRADED,
                gradeScore = 48,
                gradeFeedback = "Clean class diagram and elegant usage of Dependency Inversion Principle throughout the refactored modules.",
                evaluatedAt = "Aug 04, 2026, 11:00 AM",
                submissionFileName = "design_patterns_report.docx",
                submissionFileSize = "1.8 MB",
                submissionFileType = "DOCX",
                submissionDate = "Aug 02, 2026, 04:20 PM",
                totalSubmissions = 45,
                totalStudents = 45,
                pendingGrading = 0,
                createdAt = "Jul 24, 2026"
            )
        )

        val initialFacultyAssignments = listOf(
            Assignment(
                id = "asg_1",
                title = "SQL Query Optimization & Indexing",
                courseCode = "CS-301",
                courseName = "Database Management Systems",
                subject = "Database Management Systems",
                department = "Computer Science & Engineering",
                year = "3rd Year",
                section = "Section A & B",
                facultyId = "fac_201",
                facultyName = "Dr. Sarah Jenkins",
                description = "Implement B-Tree indices and optimize multi-table JOIN queries on PostgreSQL with EXPLAIN ANALYZE benchmarks.",
                dueDate = "Aug 16, 2026",
                dueTime = "11:59 PM",
                totalMarks = 100,
                maximumMarks = 100,
                studentStatus = AssignmentStatus.ACTIVE,
                totalSubmissions = 6,
                totalStudents = 9,
                pendingGrading = 3,
                createdAt = "Aug 08, 2026",
                referenceFileName = "cs301_lab_spec_indexing.pdf",
                referenceFileSize = "1.4 MB"
            ),
            Assignment(
                id = "asg_5",
                title = "Software Design Patterns Case Study",
                courseCode = "CS-305",
                courseName = "Software Engineering",
                subject = "Software Engineering",
                department = "Computer Science & Engineering",
                year = "3rd Year",
                section = "Section A",
                facultyId = "fac_201",
                facultyName = "Dr. Sarah Jenkins",
                description = "Refactor legacy e-commerce backend code applying Factory, Observer, and Decorator design patterns.",
                dueDate = "Aug 02, 2026",
                dueTime = "06:00 PM",
                totalMarks = 50,
                maximumMarks = 50,
                studentStatus = AssignmentStatus.CLOSED,
                totalSubmissions = 8,
                totalStudents = 9,
                pendingGrading = 0,
                createdAt = "Jul 24, 2026"
            ),
            Assignment(
                id = "asg_6",
                title = "Distributed Transactions & 2PC Protocol",
                courseCode = "CS-301",
                courseName = "Database Management Systems",
                subject = "Database Management Systems",
                department = "Computer Science & Engineering",
                year = "3rd Year",
                section = "Section A",
                facultyId = "fac_201",
                facultyName = "Dr. Sarah Jenkins",
                description = "Design consensus coordinator simulating network partitions and vote abort mechanisms.",
                dueDate = "Aug 28, 2026",
                dueTime = "11:59 PM",
                totalMarks = 100,
                maximumMarks = 100,
                studentStatus = AssignmentStatus.ACTIVE,
                totalSubmissions = 2,
                totalStudents = 9,
                pendingGrading = 2,
                createdAt = "Aug 13, 2026"
            )
        )

        val initialSubmissions = listOf(
            AssignmentSubmission(
                id = "sub_1",
                assignmentId = "asg_1",
                assignmentTitle = "SQL Query Optimization & Indexing",
                courseCode = "CS-301",
                studentId = "std_102",
                studentName = "Marcus Vance",
                studentRoll = "CS2023-018",
                studentEmail = "m.vance@campussubmit.edu",
                studentAvatarUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=100&auto=format&fit=crop&q=80",
                submittedAt = "Aug 14, 01:15 PM",
                status = "Submitted",
                isEvaluated = false,
                totalMarks = 100,
                fileName = "marcus_vance_cs301.pdf",
                fileSize = "2.8 MB",
                fileType = "PDF"
            ),
            AssignmentSubmission(
                id = "sub_2",
                assignmentId = "asg_1",
                assignmentTitle = "SQL Query Optimization & Indexing",
                courseCode = "CS-301",
                studentId = "std_103",
                studentName = "Priya Patel",
                studentRoll = "CS2023-055",
                studentEmail = "priya.p@campussubmit.edu",
                studentAvatarUrl = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=100&auto=format&fit=crop&q=80",
                submittedAt = "Aug 13, 08:30 PM",
                status = "Evaluated",
                isEvaluated = true,
                marksObtained = 95,
                totalMarks = 100,
                feedback = "Excellent query analysis and EXPLAIN query plan comparison graphs. Great work on index selectivity.",
                evaluatedAt = "Aug 14, 10:00 AM",
                fileName = "priya_sql_benchmark.pdf",
                fileSize = "4.2 MB",
                fileType = "PDF"
            ),
            AssignmentSubmission(
                id = "sub_3",
                assignmentId = "asg_1",
                assignmentTitle = "SQL Query Optimization & Indexing",
                courseCode = "CS-301",
                studentId = "std_104",
                studentName = "David Kim",
                studentRoll = "CS2023-029",
                studentEmail = "david.kim@campussubmit.edu",
                studentAvatarUrl = "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=100&auto=format&fit=crop&q=80",
                submittedAt = "Aug 13, 05:10 PM",
                status = "Submitted",
                isEvaluated = false,
                totalMarks = 100,
                fileName = "david_kim_asg1.pdf",
                fileSize = "1.9 MB",
                fileType = "PDF"
            ),
            AssignmentSubmission(
                id = "sub_4",
                assignmentId = "asg_1",
                assignmentTitle = "SQL Query Optimization & Indexing",
                courseCode = "CS-301",
                studentId = "std_105",
                studentName = "Sophia Taylor",
                studentRoll = "CS2023-088",
                studentEmail = "sophia.t@campussubmit.edu",
                studentAvatarUrl = "https://images.unsplash.com/photo-1544005313-94ddf0286df2?w=100&auto=format&fit=crop&q=80",
                submittedAt = "Aug 14, 04:50 PM",
                status = "Evaluated",
                isEvaluated = true,
                marksObtained = 88,
                totalMarks = 100,
                feedback = "Good work on index creation. Please improve explanation on Hash Join vs Merge Join in Question 3.",
                evaluatedAt = "Aug 14, 05:15 PM",
                fileName = "sophia_taylor_sql_opt.pdf",
                fileSize = "3.4 MB",
                fileType = "PDF"
            ),
            AssignmentSubmission(
                id = "sub_5",
                assignmentId = "asg_1",
                assignmentTitle = "SQL Query Optimization & Indexing",
                courseCode = "CS-301",
                studentId = "std_108",
                studentName = "Noah Martinez",
                studentRoll = "CS2023-067",
                studentEmail = "noah.m@campussubmit.edu",
                studentAvatarUrl = "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?w=100&auto=format&fit=crop&q=80",
                submittedAt = "Aug 14, 07:10 PM",
                status = "Late",
                isEvaluated = false,
                totalMarks = 100,
                fileName = "noah_db_queries.pdf",
                fileSize = "2.1 MB",
                fileType = "PDF"
            ),
            AssignmentSubmission(
                id = "sub_6",
                assignmentId = "asg_6",
                assignmentTitle = "Distributed Transactions & 2PC Protocol",
                courseCode = "CS-301",
                studentId = "std_103",
                studentName = "Priya Patel",
                studentRoll = "CS2023-055",
                studentEmail = "priya.p@campussubmit.edu",
                studentAvatarUrl = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=100&auto=format&fit=crop&q=80",
                submittedAt = "Aug 14, 09:30 AM",
                status = "Submitted",
                isEvaluated = false,
                totalMarks = 100,
                fileName = "priya_2pc_coordinator.pdf",
                fileSize = "3.7 MB",
                fileType = "PDF"
            )
        )

        val initialNotifications = listOf(
            AppNotification(
                id = "notif_1",
                title = "Deadline Approaching",
                message = "SQL Query Optimization & Indexing (CS-301) is due Aug 16 at 11:59 PM.",
                timeAgo = "2 hours ago",
                isRead = false,
                type = NotificationType.DEADLINE_SOON
            ),
            AppNotification(
                id = "notif_2",
                title = "Grade Published: CS-303",
                message = "Dr. Ananya Sharma published grades for CNN Image Classifier. You scored 96/100!",
                timeAgo = "1 day ago",
                isRead = false,
                type = NotificationType.GRADED
            ),
            AppNotification(
                id = "notif_3",
                title = "New Assignment Posted",
                message = "Dr. Sarah Jenkins posted Distributed Transactions (CS-301) due on Aug 28.",
                timeAgo = "2 days ago",
                isRead = true,
                type = NotificationType.ASSIGNMENT_NEW
            ),
            AppNotification(
                id = "notif_4",
                title = "Mid-Semester Evaluation Schedule",
                message = "Campus academic dean released the laboratory evaluation calendar for all engineering sections.",
                timeAgo = "3 days ago",
                isRead = true,
                type = NotificationType.ANNOUNCEMENT
            )
        )

        _studentAssignments.value = initialStudentAssignments
        _facultyAssignments.value = initialFacultyAssignments
        _submissions.value = initialSubmissions
        _notifications.value = initialNotifications
    }

    fun signInAsStudent(
        name: String = demoStudent.name,
        email: String = demoStudent.email,
        photoUrl: String? = demoStudent.photoUrl
    ) {
        _currentUser.value = demoStudent.copy(
            name = name,
            email = email,
            photoUrl = photoUrl
        )
    }

    fun signInAsFaculty(
        name: String = demoFaculty.name,
        email: String = demoFaculty.email,
        photoUrl: String? = demoFaculty.photoUrl
    ) {
        _currentUser.value = demoFaculty.copy(
            name = name,
            email = email,
            photoUrl = photoUrl
        )
    }

    fun signInWithGoogleCredentials(
        name: String,
        email: String,
        photoUrl: String?,
        selectedRole: UserRole
    ) {
        if (selectedRole == UserRole.STUDENT) {
            _currentUser.value = demoStudent.copy(
                name = name,
                email = email,
                photoUrl = photoUrl ?: demoStudent.photoUrl
            )
        } else {
            _currentUser.value = demoFaculty.copy(
                name = name,
                email = email,
                photoUrl = photoUrl ?: demoFaculty.photoUrl
            )
        }
    }

    fun switchRole(role: UserRole) {
        val current = _currentUser.value
        if (role == UserRole.STUDENT) {
            _currentUser.value = demoStudent.copy(
                name = current?.name ?: demoStudent.name,
                email = current?.email ?: demoStudent.email,
                photoUrl = current?.photoUrl ?: demoStudent.photoUrl
            )
        } else {
            _currentUser.value = demoFaculty.copy(
                name = current?.name ?: demoFaculty.name,
                email = current?.email ?: demoFaculty.email,
                photoUrl = current?.photoUrl ?: demoFaculty.photoUrl
            )
        }
    }

    fun signOut() {
        _currentUser.value = null
    }

    // =========================================================================
    // Student Assignment Submission
    // =========================================================================
    fun submitAssignment(
        assignmentId: String,
        fileName: String,
        fileType: String,
        fileSize: String,
        fileUri: String? = null
    ): Boolean {
        val user = _currentUser.value ?: demoStudent
        val currentTimeStr = SimpleDateFormat("MMM dd, yyyy, hh:mm a", Locale.getDefault()).format(Date())
        val shortTimeStr = SimpleDateFormat("MMM dd, hh:mm a", Locale.getDefault()).format(Date())

        val targetAssignment = _studentAssignments.value.find { it.id == assignmentId } ?: return false

        // Check if deadline has passed to mark as Late
        val isLate = targetAssignment.dueDate.contains("Aug 02", ignoreCase = true) || targetAssignment.dueDate.contains("Aug 10", ignoreCase = true)
        val statusText = if (isLate) "Late" else "Submitted"
        val assignmentStatus = AssignmentStatus.SUBMITTED

        // Update student assignment record
        _studentAssignments.value = _studentAssignments.value.map { asg ->
            if (asg.id == assignmentId) {
                asg.copy(
                    studentStatus = assignmentStatus,
                    submissionFileName = fileName,
                    submissionFileType = fileType,
                    submissionFileSize = fileSize,
                    submissionDate = currentTimeStr,
                    totalSubmissions = asg.totalSubmissions + (if (asg.studentStatus == AssignmentStatus.PENDING) 1 else 0),
                    pendingGrading = asg.pendingGrading + (if (asg.studentStatus == AssignmentStatus.PENDING) 1 else 0)
                )
            } else asg
        }

        // Update faculty assignments list to reflect new submission count
        _facultyAssignments.value = _facultyAssignments.value.map { asg ->
            if (asg.id == assignmentId) {
                asg.copy(
                    totalSubmissions = asg.totalSubmissions + 1,
                    pendingGrading = asg.pendingGrading + 1
                )
            } else asg
        }

        // Check if submission already exists for this student & assignment (replace / update)
        val existingIndex = _submissions.value.indexOfFirst { it.assignmentId == assignmentId && it.studentId == user.id }
        val newSubmission = AssignmentSubmission(
            id = if (existingIndex != -1) _submissions.value[existingIndex].id else "sub_" + UUID.randomUUID().toString().take(8),
            assignmentId = assignmentId,
            assignmentTitle = targetAssignment.title,
            courseCode = targetAssignment.courseCode,
            studentId = user.id,
            studentName = user.name,
            studentRoll = user.rollNumber.ifEmpty { user.studentId }.ifEmpty { "CS2023-042" },
            studentEmail = user.email,
            studentAvatarUrl = user.photoUrl,
            submittedAt = shortTimeStr,
            status = statusText,
            isEvaluated = false,
            marksObtained = null,
            totalMarks = targetAssignment.maximumMarks,
            fileName = fileName,
            fileSize = fileSize,
            fileType = fileType,
            fileUri = fileUri
        )

        if (existingIndex != -1) {
            _submissions.value = _submissions.value.toMutableList().apply { set(existingIndex, newSubmission) }
        } else {
            _submissions.value = listOf(newSubmission) + _submissions.value
        }

        // Add confirmation notification
        val confirmationNotif = AppNotification(
            id = "notif_" + UUID.randomUUID().toString().take(8),
            title = "Assignment Submitted: ${targetAssignment.courseCode}",
            message = "Your submission '$fileName' for ${targetAssignment.title} was successfully recorded on $shortTimeStr.",
            timeAgo = "Just now",
            isRead = false,
            type = NotificationType.SUBMISSION_SUCCESS
        )
        _notifications.value = listOf(confirmationNotif) + _notifications.value

        return true
    }

    // =========================================================================
    // Faculty Grading & Evaluation
    // =========================================================================
    fun evaluateSubmission(
        submissionId: String,
        marksObtained: Int,
        feedback: String
    ): Boolean {
        val currentTimeStr = SimpleDateFormat("MMM dd, yyyy, hh:mm a", Locale.getDefault()).format(Date())
        var targetAssignmentId = ""
        var targetStudentId = ""
        var courseCode = ""
        var asgTitle = ""
        var maxMarks = 100

        // 1. Update submission
        _submissions.value = _submissions.value.map { sub ->
            if (sub.id == submissionId) {
                targetAssignmentId = sub.assignmentId
                targetStudentId = sub.studentId
                courseCode = sub.courseCode
                asgTitle = sub.assignmentTitle
                maxMarks = sub.totalMarks

                sub.copy(
                    isEvaluated = true,
                    status = "Evaluated",
                    marksObtained = marksObtained,
                    feedback = feedback.trim(),
                    evaluatedAt = currentTimeStr
                )
            } else sub
        }

        // 2. Update Student Assignment status if it was for the current active student
        _studentAssignments.value = _studentAssignments.value.map { asg ->
            if (asg.id == targetAssignmentId) {
                asg.copy(
                    studentStatus = AssignmentStatus.GRADED,
                    gradeScore = marksObtained,
                    gradeFeedback = feedback.trim(),
                    evaluatedAt = currentTimeStr,
                    pendingGrading = maxOf(0, asg.pendingGrading - 1)
                )
            } else asg
        }

        // 3. Update Faculty Assignments pending grading count
        _facultyAssignments.value = _facultyAssignments.value.map { asg ->
            if (asg.id == targetAssignmentId) {
                asg.copy(
                    pendingGrading = maxOf(0, asg.pendingGrading - 1)
                )
            } else asg
        }

        // 4. Update Student GPA / Performance
        val currentPerf = _studentPerformance.value
        val newGradedCount = currentPerf.gradedAssignments + 1
        val newMarksObtained = currentPerf.totalMarksObtained + marksObtained
        val newMaxMarks = currentPerf.totalMaxMarks + maxMarks
        val newOverallPercentage = if (newMaxMarks > 0) ((newMarksObtained.toDouble() / newMaxMarks.toDouble()) * 100.0) else currentPerf.overallPercentage
        val newGpa = (newOverallPercentage / 25.0).coerceIn(1.0, 4.0)

        _studentPerformance.value = currentPerf.copy(
            gradedAssignments = newGradedCount,
            pendingAssignments = maxOf(0, currentPerf.pendingAssignments - 1),
            totalMarksObtained = newMarksObtained,
            totalMaxMarks = newMaxMarks,
            overallPercentage = (newOverallPercentage * 10).toInt() / 10.0,
            averageScorePercent = (newOverallPercentage * 10).toInt() / 10.0,
            gpa = (newGpa * 100).toInt() / 100.0
        )

        // 5. Notify student with Grade and Feedback notifications
        val gradeNotif = AppNotification(
            id = "notif_" + UUID.randomUUID().toString().take(8),
            title = "Grade Published: $courseCode",
            message = "Evaluation for $asgTitle has been published. Score: $marksObtained/$maxMarks.",
            timeAgo = "Just now",
            isRead = false,
            type = NotificationType.GRADED
        )

        val notifsToAdd = mutableListOf(gradeNotif)
        if (feedback.isNotBlank()) {
            notifsToAdd.add(
                AppNotification(
                    id = "notif_" + UUID.randomUUID().toString().take(8),
                    title = "Faculty Feedback: $courseCode",
                    message = "Instructor remarks added for $asgTitle: \"${feedback.take(60)}${if (feedback.length > 60) "..." else ""}\"",
                    timeAgo = "Just now",
                    isRead = false,
                    type = NotificationType.FACULTY_FEEDBACK
                )
            )
        }
        _notifications.value = notifsToAdd + _notifications.value

        return true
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
    ) {
        val user = _currentUser.value
        val newId = "asg_" + UUID.randomUUID().toString().take(8)
        val newAssignment = Assignment(
            id = newId,
            title = title,
            courseCode = courseCode,
            courseName = courseName,
            subject = courseName,
            department = department,
            year = year,
            section = section,
            facultyId = user?.id ?: "fac_201",
            facultyName = user?.name ?: "Dr. Sarah Jenkins",
            description = description,
            dueDate = dueDate,
            dueTime = dueTime,
            totalMarks = totalMarks,
            maximumMarks = totalMarks,
            studentStatus = AssignmentStatus.ACTIVE,
            totalSubmissions = 0,
            totalStudents = 45,
            pendingGrading = 0,
            createdAt = "Just now",
            referenceFileName = referenceFileName,
            referenceFileSize = referenceFileSize
        )

        // Add to faculty list
        _facultyAssignments.value = listOf(newAssignment) + _facultyAssignments.value

        // Automatically make visible to students matching Department, Year, and Section (or Section A & B)
        val student = demoStudent
        val matchesStudent = (department == student.department) &&
                (year == student.year || year.contains("All", ignoreCase = true)) &&
                (section.contains(student.section, ignoreCase = true) || section.contains("All", ignoreCase = true) || section.contains("&"))

        if (matchesStudent) {
            _studentAssignments.value = listOf(
                newAssignment.copy(studentStatus = AssignmentStatus.PENDING)
            ) + _studentAssignments.value
        }

        // Add notification
        val newNotif = AppNotification(
            id = "notif_" + UUID.randomUUID().toString().take(8),
            title = "New Assignment Published: $courseCode",
            message = "$title has been published for $department, $year, $section.",
            timeAgo = "Just now",
            isRead = false,
            type = NotificationType.ASSIGNMENT_NEW
        )
        _notifications.value = listOf(newNotif) + _notifications.value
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
        _facultyAssignments.value = _facultyAssignments.value.map { asg ->
            if (asg.id == assignmentId) {
                asg.copy(
                    title = title,
                    courseCode = courseCode,
                    courseName = courseName,
                    subject = courseName,
                    department = department,
                    year = year,
                    section = section,
                    dueDate = dueDate,
                    dueTime = dueTime,
                    totalMarks = totalMarks,
                    maximumMarks = totalMarks,
                    description = description
                )
            } else asg
        }

        _studentAssignments.value = _studentAssignments.value.map { asg ->
            if (asg.id == assignmentId) {
                asg.copy(
                    title = title,
                    courseCode = courseCode,
                    courseName = courseName,
                    subject = courseName,
                    department = department,
                    year = year,
                    section = section,
                    dueDate = dueDate,
                    dueTime = dueTime,
                    totalMarks = totalMarks,
                    maximumMarks = totalMarks,
                    description = description
                )
            } else asg
        }
        return true
    }

    fun deleteAssignment(assignmentId: String): Boolean {
        _facultyAssignments.value = _facultyAssignments.value.filterNot { it.id == assignmentId }
        _studentAssignments.value = _studentAssignments.value.filterNot { it.id == assignmentId }
        _submissions.value = _submissions.value.filterNot { it.assignmentId == assignmentId }
        return true
    }

    fun markNotificationRead(id: String) {
        _notifications.value = _notifications.value.map {
            if (it.id == id) it.copy(isRead = true) else it
        }
    }

    fun markAllNotificationsRead() {
        _notifications.value = _notifications.value.map { it.copy(isRead = true) }
    }
}
