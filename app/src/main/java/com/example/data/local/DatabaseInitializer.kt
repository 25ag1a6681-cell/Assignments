package com.example.data.local

import com.example.data.local.entity.AssignmentEntity
import com.example.data.local.entity.NotificationEntity
import com.example.data.local.entity.SubmissionEntity
import com.example.data.local.entity.UserEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object DatabaseInitializer {

    suspend fun seedDatabaseIfEmpty(database: AppDatabase) = withContext(Dispatchers.IO) {
        val userDao = database.userDao()
        val assignmentDao = database.assignmentDao()
        val submissionDao = database.submissionDao()
        val notificationDao = database.notificationDao()

        // Check if database already initialized
        val existingFaculty = userDao.getUserById("fac_cs_01")
        if (existingFaculty != null) {
            return@withContext
        }

        // 1. Seed 20 Faculty Members across 5 Departments
        val facultyList = listOf(
            UserEntity(
                id = "fac_cs_01",
                email = "sarah.mitchell@college.edu",
                name = "Dr. Sarah Mitchell",
                avatarUrl = "https://images.unsplash.com/photo-1573496359142-b8d87734a5a2?w=150",
                role = "FACULTY",
                department = "Computer Science",
                section = "All",
                studentRollNumber = null,
                facultyDesignation = "Professor & Head of Department",
                facultyEmployeeId = "FAC-CS-001",
                semester = null,
                subjectsJson = "CS501 - Advanced Algorithms,CS503 - Database Engineering"
            ),
            UserEntity(
                id = "fac_cs_02",
                email = "alan.turing.edu@college.edu",
                name = "Dr. Alan Vance",
                avatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150",
                role = "FACULTY",
                department = "Computer Science",
                section = "All",
                studentRollNumber = null,
                facultyDesignation = "Associate Professor",
                facultyEmployeeId = "FAC-CS-002",
                semester = null,
                subjectsJson = "CS502 - Distributed Cloud Systems,CS505 - Compiler Design"
            ),
            UserEntity(
                id = "fac_cs_03",
                email = "elena.rostova@college.edu",
                name = "Prof. Elena Rostova",
                avatarUrl = "https://images.unsplash.com/photo-1580489944761-15a19d654956?w=150",
                role = "FACULTY",
                department = "Computer Science",
                section = "All",
                studentRollNumber = null,
                facultyDesignation = "Assistant Professor",
                facultyEmployeeId = "FAC-CS-003",
                semester = null,
                subjectsJson = "CS504 - Machine Learning Systems,CS302 - Operating Systems"
            ),
            UserEntity(
                id = "fac_cs_04",
                email = "marcus.brooks@college.edu",
                name = "Dr. Marcus Brooks",
                avatarUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=150",
                role = "FACULTY",
                department = "Computer Science",
                section = "All",
                studentRollNumber = null,
                facultyDesignation = "Associate Professor",
                facultyEmployeeId = "FAC-CS-004",
                semester = null,
                subjectsJson = "CS401 - Cybersecurity & Cryptography,CS201 - Data Structures"
            ),
            UserEntity(
                id = "fac_ee_01",
                email = "robert.chen@college.edu",
                name = "Dr. Robert Chen",
                avatarUrl = "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=150",
                role = "FACULTY",
                department = "Electrical Engineering",
                section = "All",
                studentRollNumber = null,
                facultyDesignation = "Professor & HOD",
                facultyEmployeeId = "FAC-EE-001",
                semester = null,
                subjectsJson = "EE301 - Digital Signal Processing,EE405 - Embedded Microcontrollers"
            ),
            UserEntity(
                id = "fac_ee_02",
                email = "priya.nair@college.edu",
                name = "Prof. Priya Nair",
                avatarUrl = "https://images.unsplash.com/photo-1567532939604-b6b5b0db2604?w=150",
                role = "FACULTY",
                department = "Electrical Engineering",
                section = "All",
                studentRollNumber = null,
                facultyDesignation = "Associate Professor",
                facultyEmployeeId = "FAC-EE-002",
                semester = null,
                subjectsJson = "EE302 - Control Systems,EE204 - Analog Circuits"
            ),
            UserEntity(
                id = "fac_ee_03",
                email = "david.miller@college.edu",
                name = "Dr. David Miller",
                avatarUrl = "https://images.unsplash.com/photo-1472099645785-5658abf4ff4e?w=150",
                role = "FACULTY",
                department = "Electrical Engineering",
                section = "All",
                studentRollNumber = null,
                facultyDesignation = "Assistant Professor",
                facultyEmployeeId = "FAC-EE-003",
                semester = null,
                subjectsJson = "EE401 - Power Electronics,EE303 - Electromagnetic Fields"
            ),
            UserEntity(
                id = "fac_ee_04",
                email = "anita.deshmukh@college.edu",
                name = "Prof. Anita Deshmukh",
                avatarUrl = "https://images.unsplash.com/photo-1544005313-94ddf0286df2?w=150",
                role = "FACULTY",
                department = "Electrical Engineering",
                section = "All",
                studentRollNumber = null,
                facultyDesignation = "Assistant Professor",
                facultyEmployeeId = "FAC-EE-004",
                semester = null,
                subjectsJson = "EE201 - VLSI Design,EE102 - Network Theory"
            ),
            UserEntity(
                id = "fac_me_01",
                email = "william.hayes@college.edu",
                name = "Dr. William Hayes",
                avatarUrl = "https://images.unsplash.com/photo-1519085360753-af0119f7cbe7?w=150",
                role = "FACULTY",
                department = "Mechanical Engineering",
                section = "All",
                studentRollNumber = null,
                facultyDesignation = "Professor & HOD",
                facultyEmployeeId = "FAC-ME-001",
                semester = null,
                subjectsJson = "ME401 - Applied Thermodynamics,ME302 - Fluid Dynamics"
            ),
            UserEntity(
                id = "fac_me_02",
                email = "clara.oswald@college.edu",
                name = "Prof. Clara Oswald",
                avatarUrl = "https://images.unsplash.com/photo-1573497019940-1c28c88b4f3e?w=150",
                role = "FACULTY",
                department = "Mechanical Engineering",
                section = "All",
                studentRollNumber = null,
                facultyDesignation = "Associate Professor",
                facultyEmployeeId = "FAC-ME-002",
                semester = null,
                subjectsJson = "ME301 - Mechanics of Materials,ME203 - Kinematics of Machines"
            ),
            UserEntity(
                id = "fac_me_03",
                email = "hassan.malik@college.edu",
                name = "Dr. Hassan Malik",
                avatarUrl = "https://images.unsplash.com/photo-1506794778202-cad84cf45f1d?w=150",
                role = "FACULTY",
                department = "Mechanical Engineering",
                section = "All",
                studentRollNumber = null,
                facultyDesignation = "Assistant Professor",
                facultyEmployeeId = "FAC-ME-003",
                semester = null,
                subjectsJson = "ME403 - Robotics & Automation,ME304 - Heat Transfer"
            ),
            UserEntity(
                id = "fac_me_04",
                email = "rachel.adams@college.edu",
                name = "Prof. Rachel Adams",
                avatarUrl = "https://images.unsplash.com/photo-1580894732444-8ecded7900cd?w=150",
                role = "FACULTY",
                department = "Mechanical Engineering",
                section = "All",
                studentRollNumber = null,
                facultyDesignation = "Assistant Professor",
                facultyEmployeeId = "FAC-ME-004",
                semester = null,
                subjectsJson = "ME202 - CAD/CAM Engineering,ME101 - Engineering Drawing"
            ),
            UserEntity(
                id = "fac_ba_01",
                email = "jonathan.sterling@college.edu",
                name = "Dr. Jonathan Sterling",
                avatarUrl = "https://images.unsplash.com/photo-1522075469751-3a6694fb2f61?w=150",
                role = "FACULTY",
                department = "Business Administration",
                section = "All",
                studentRollNumber = null,
                facultyDesignation = "Professor & Dean",
                facultyEmployeeId = "FAC-BA-001",
                semester = null,
                subjectsJson = "BA201 - Strategic Management,BA401 - Corporate Finance"
            ),
            UserEntity(
                id = "fac_ba_02",
                email = "monica.geller@college.edu",
                name = "Prof. Monica Geller",
                avatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150",
                role = "FACULTY",
                department = "Business Administration",
                section = "All",
                studentRollNumber = null,
                facultyDesignation = "Associate Professor",
                facultyEmployeeId = "FAC-BA-002",
                semester = null,
                subjectsJson = "BA202 - Organizational Behavior,BA303 - Marketing Analytics"
            ),
            UserEntity(
                id = "fac_ba_03",
                email = "vikram.singh@college.edu",
                name = "Dr. Vikram Singh",
                avatarUrl = "https://images.unsplash.com/photo-1501196354995-cbb51c65aaea?w=150",
                role = "FACULTY",
                department = "Business Administration",
                section = "All",
                studentRollNumber = null,
                facultyDesignation = "Assistant Professor",
                facultyEmployeeId = "FAC-BA-003",
                semester = null,
                subjectsJson = "BA301 - Operations & Supply Chain,BA105 - Business Law"
            ),
            UserEntity(
                id = "fac_ba_04",
                email = "lisa.turner@college.edu",
                name = "Prof. Lisa Turner",
                avatarUrl = "https://images.unsplash.com/photo-1548142813-c348350df52b?w=150",
                role = "FACULTY",
                department = "Business Administration",
                section = "All",
                studentRollNumber = null,
                facultyDesignation = "Assistant Professor",
                facultyEmployeeId = "FAC-BA-004",
                semester = null,
                subjectsJson = "BA204 - Human Resource Management,BA101 - Principles of Management"
            ),
            UserEntity(
                id = "fac_ds_01",
                email = "andrew.nguyen@college.edu",
                name = "Dr. Andrew Nguyen",
                avatarUrl = "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?w=150",
                role = "FACULTY",
                department = "Data Science",
                section = "All",
                studentRollNumber = null,
                facultyDesignation = "Professor & Program Director",
                facultyEmployeeId = "FAC-DS-001",
                semester = null,
                subjectsJson = "DS501 - Deep Learning & Neural Nets,DS602 - Big Data Architectures"
            ),
            UserEntity(
                id = "fac_ds_02",
                email = "sophia.alvarez@college.edu",
                name = "Dr. Sophia Alvarez",
                avatarUrl = "https://images.unsplash.com/photo-1573496359142-b8d87734a5a2?w=150",
                role = "FACULTY",
                department = "Data Science",
                section = "All",
                studentRollNumber = null,
                facultyDesignation = "Associate Professor",
                facultyEmployeeId = "FAC-DS-002",
                semester = null,
                subjectsJson = "DS401 - Statistical Modeling,DS302 - Data Visualization"
            ),
            UserEntity(
                id = "fac_ds_03",
                email = "karthik.ramesh@college.edu",
                name = "Prof. Karthik Ramesh",
                avatarUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=150",
                role = "FACULTY",
                department = "Data Science",
                section = "All",
                studentRollNumber = null,
                facultyDesignation = "Assistant Professor",
                facultyEmployeeId = "FAC-DS-003",
                semester = null,
                subjectsJson = "DS301 - Natural Language Processing,DS201 - Python for Data Science"
            ),
            UserEntity(
                id = "fac_ds_04",
                email = "emily.watson@college.edu",
                name = "Prof. Emily Watson",
                avatarUrl = "https://images.unsplash.com/photo-1544005313-94ddf0286df2?w=150",
                role = "FACULTY",
                department = "Data Science",
                section = "All",
                studentRollNumber = null,
                facultyDesignation = "Assistant Professor",
                facultyEmployeeId = "FAC-DS-004",
                semester = null,
                subjectsJson = "DS402 - Cloud Data Pipelines,DS101 - Intro to Artificial Intelligence"
            )
        )
        userDao.insertUsers(facultyList)

        // 2. Seed Student Accounts
        val studentList = listOf(
            UserEntity(
                id = "std_cs_101",
                email = "alex.johnson@student.college.edu",
                name = "Alex Johnson",
                avatarUrl = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150",
                role = "STUDENT",
                department = "Computer Science",
                section = "CSE-3A",
                studentRollNumber = "CS-2023-042",
                facultyDesignation = null,
                facultyEmployeeId = null,
                semester = "Semester 5",
                subjectsJson = "CS501 - Advanced Algorithms,CS502 - Distributed Cloud Systems,CS503 - Database Engineering,CS504 - Machine Learning Systems"
            ),
            UserEntity(
                id = "std_cs_102",
                email = "priya.sharma@student.college.edu",
                name = "Priya Sharma",
                avatarUrl = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=150",
                role = "STUDENT",
                department = "Computer Science",
                section = "CSE-3A",
                studentRollNumber = "CS-2023-088",
                facultyDesignation = null,
                facultyEmployeeId = null,
                semester = "Semester 5",
                subjectsJson = "CS501 - Advanced Algorithms,CS502 - Distributed Cloud Systems,CS503 - Database Engineering,CS504 - Machine Learning Systems"
            ),
            UserEntity(
                id = "std_ee_201",
                email = "david.kim@student.college.edu",
                name = "David Kim",
                avatarUrl = "https://images.unsplash.com/photo-1570295999919-56ceb5ecca61?w=150",
                role = "STUDENT",
                department = "Electrical Engineering",
                section = "EEE-2B",
                studentRollNumber = "EE-2024-019",
                facultyDesignation = null,
                facultyEmployeeId = null,
                semester = "Semester 3",
                subjectsJson = "EE301 - Digital Signal Processing,EE302 - Control Systems,EE204 - Analog Circuits"
            ),
            UserEntity(
                id = "std_ds_301",
                email = "maya.patel@student.college.edu",
                name = "Maya Patel",
                avatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150",
                role = "STUDENT",
                department = "Data Science",
                section = "DS-4A",
                studentRollNumber = "DS-2022-015",
                facultyDesignation = null,
                facultyEmployeeId = null,
                semester = "Semester 7",
                subjectsJson = "DS501 - Deep Learning & Neural Nets,DS401 - Statistical Modeling,DS301 - Natural Language Processing"
            ),
            UserEntity(
                id = "std_ba_401",
                email = "jordan.lee@student.college.edu",
                name = "Jordan Lee",
                avatarUrl = "https://images.unsplash.com/photo-1527980965255-d3b416303d12?w=150",
                role = "STUDENT",
                department = "Business Administration",
                section = "BBA-1A",
                studentRollNumber = "BA-2025-063",
                facultyDesignation = null,
                facultyEmployeeId = null,
                semester = "Semester 1",
                subjectsJson = "BA201 - Strategic Management,BA202 - Organizational Behavior,BA101 - Principles of Management"
            )
        )
        userDao.insertUsers(studentList)

        // 3. Seed Realistic Assignments
        val now = 1786713720000L // around Aug 14, 2026
        val hourMs = 3600 * 1000L
        val dayMs = 24 * hourMs

        val assignments = listOf(
            AssignmentEntity(
                id = "asg_cs_01",
                title = "Distributed Consensus & Raft Implementation",
                description = "Design and implement a replicated state machine using Raft consensus protocol. Include leader election, heartbeat mechanism, and log replication test suite.",
                subjectName = "Distributed Cloud Systems",
                subjectCode = "CS502",
                department = "Computer Science",
                targetSection = "CSE-3A",
                facultyId = "fac_cs_02",
                facultyName = "Dr. Alan Vance",
                facultyAvatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150",
                totalPoints = 100,
                dueDateEpochMs = now + (18 * hourMs), // Due in 18 hours (Urgent!)
                createdDateEpochMs = now - (6 * dayMs),
                allowedFormats = "ZIP, TAR.GZ (Source Code & Report)",
                instructions = "Submit clean modular code with a PDF design benchmark analysis (max 6 pages). Ensure zero race conditions.",
                priority = "HIGH"
            ),
            AssignmentEntity(
                id = "asg_cs_02",
                title = "B-Tree Indexing & Query Execution Engine",
                description = "Implement an on-disk B+ Tree index supporting concurrency-safe inserts, range queries, and node rebalancing for relational tables.",
                subjectName = "Database Engineering",
                subjectCode = "CS503",
                department = "Computer Science",
                targetSection = "CSE-3A",
                facultyId = "fac_cs_01",
                facultyName = "Dr. Sarah Mitchell",
                facultyAvatarUrl = "https://images.unsplash.com/photo-1573496359142-b8d87734a5a2?w=150",
                totalPoints = 100,
                dueDateEpochMs = now + (2 * dayMs), // Due in 2 days
                createdDateEpochMs = now - (5 * dayMs),
                allowedFormats = "ZIP, PDF",
                instructions = "Provide disk I/O cost comparisons against hash index baselines. Include automated unit test scripts.",
                priority = "HIGH"
            ),
            AssignmentEntity(
                id = "asg_cs_03",
                title = "Dynamic Programming & Max-Flow Ford-Fulkerson",
                description = "Solve the bipartite matching and network capacity problem using Edmonds-Karp with Big-O runtime analysis proofs.",
                subjectName = "Advanced Algorithms",
                subjectCode = "CS501",
                department = "Computer Science",
                targetSection = "CSE-3A",
                facultyId = "fac_cs_01",
                facultyName = "Dr. Sarah Mitchell",
                facultyAvatarUrl = "https://images.unsplash.com/photo-1573496359142-b8d87734a5a2?w=150",
                totalPoints = 50,
                dueDateEpochMs = now + (5 * dayMs), // Due in 5 days
                createdDateEpochMs = now - (3 * dayMs),
                allowedFormats = "PDF (LaTeX preferred)",
                instructions = "Show complete induction proofs for correctness and residual capacity graphs.",
                priority = "MEDIUM"
            ),
            AssignmentEntity(
                id = "asg_cs_04",
                title = "Transformer Architecture from Scratch",
                description = "Construct a multi-head self-attention module in PyTorch/KotlinDL and evaluate perplexity on the WikiText dataset.",
                subjectName = "Machine Learning Systems",
                subjectCode = "CS504",
                department = "Computer Science",
                targetSection = "CSE-3A",
                facultyId = "fac_cs_03",
                facultyName = "Prof. Elena Rostova",
                facultyAvatarUrl = "https://images.unsplash.com/photo-1580489944761-15a19d654956?w=150",
                totalPoints = 100,
                dueDateEpochMs = now + (7 * dayMs), // Due next week
                createdDateEpochMs = now - (2 * dayMs),
                allowedFormats = "IPYNB, PDF, ZIP",
                instructions = "Include training loss curves, attention heatmaps, and ablation study report.",
                priority = "MEDIUM"
            ),
            AssignmentEntity(
                id = "asg_cs_05",
                title = "Zero-Knowledge Proofs & zk-SNARKs Case Study",
                description = "Investigate polynomial commitments and write an interactive verification simulator demonstrating arithmetic circuits.",
                subjectName = "Cybersecurity & Cryptography",
                subjectCode = "CS401",
                department = "Computer Science",
                targetSection = "All",
                facultyId = "fac_cs_04",
                facultyName = "Dr. Marcus Brooks",
                facultyAvatarUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=150",
                totalPoints = 75,
                dueDateEpochMs = now + (12 * dayMs),
                createdDateEpochMs = now - (1 * dayMs),
                allowedFormats = "PDF, DOCX",
                instructions = "Literature review with mathematical formulations and security assumption threat models.",
                priority = "LOW"
            ),
            AssignmentEntity(
                id = "asg_cs_06",
                title = "Lexical Analyzer & AST Parser Generator",
                description = "Build a recursive descent parser with abstract syntax tree generation for a simplified statically-typed language.",
                subjectName = "Compiler Design",
                subjectCode = "CS505",
                department = "Computer Science",
                targetSection = "CSE-3A",
                facultyId = "fac_cs_02",
                facultyName = "Dr. Alan Vance",
                facultyAvatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150",
                totalPoints = 100,
                dueDateEpochMs = now - (3 * dayMs), // Past / Completed
                createdDateEpochMs = now - (14 * dayMs),
                allowedFormats = "ZIP, PDF",
                instructions = "Provide grammar specification (EBNF) and test inputs covering edge-case syntax errors.",
                priority = "MEDIUM"
            ),
            AssignmentEntity(
                id = "asg_ee_01",
                title = "Butterworth & Chebyshev Filter Synthesis",
                description = "Design a 6th-order lowpass IIR filter using bilinear transform and evaluate phase distortion on audio signals.",
                subjectName = "Digital Signal Processing",
                subjectCode = "EE301",
                department = "Electrical Engineering",
                targetSection = "EEE-2B",
                facultyId = "fac_ee_01",
                facultyName = "Dr. Robert Chen",
                facultyAvatarUrl = "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=150",
                totalPoints = 80,
                dueDateEpochMs = now + (3 * dayMs),
                createdDateEpochMs = now - (4 * dayMs),
                allowedFormats = "MATLAB .m, PDF",
                instructions = "Submit Bode plots, pole-zero constellation diagrams, and audio sample outputs.",
                priority = "HIGH"
            ),
            AssignmentEntity(
                id = "asg_ds_01",
                title = "Distributed MapReduce Graph Clustering",
                description = "Implement PageRank and Louvain community detection on a 10M node network dataset using Spark cluster scripts.",
                subjectName = "Big Data Architectures",
                subjectCode = "DS602",
                department = "Data Science",
                targetSection = "DS-4A",
                facultyId = "fac_ds_01",
                facultyName = "Dr. Andrew Nguyen",
                facultyAvatarUrl = "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?w=150",
                totalPoints = 100,
                dueDateEpochMs = now + (4 * dayMs),
                createdDateEpochMs = now - (3 * dayMs),
                allowedFormats = "ZIP, PDF",
                instructions = "Include cluster execution performance profiles and convergence step charts.",
                priority = "HIGH"
            )
        )
        assignmentDao.insertAssignments(assignments)

        // 4. Seed Submissions for Student (Alex Johnson) and Faculty overview
        val submissions = listOf(
            SubmissionEntity(
                id = "sub_01",
                assignmentId = "asg_cs_06", // Graded Assignment
                assignmentTitle = "Lexical Analyzer & AST Parser Generator",
                subjectName = "Compiler Design",
                studentId = "std_cs_101",
                studentName = "Alex Johnson",
                studentRollNumber = "CS-2023-042",
                studentAvatarUrl = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150",
                department = "Computer Science",
                section = "CSE-3A",
                submittedAtEpochMs = now - (4 * dayMs),
                status = "GRADED",
                fileName = "AlexJohnson_CS505_Parser.zip",
                fileSizeBytes = 4_820_000L, // 4.8MB
                submissionNotes = "Implemented recursive descent with detailed error recovery tokens and unit tests.",
                gradeScore = 96.0,
                maxScore = 100.0,
                feedback = "Outstanding error recovery and comprehensive grammar AST visualization. Well structured!",
                gradedAtEpochMs = now - (1 * dayMs),
                gradedByFacultyName = "Dr. Alan Vance"
            ),
            SubmissionEntity(
                id = "sub_02",
                assignmentId = "asg_cs_03", // Submitted, Pending Evaluation
                assignmentTitle = "Dynamic Programming & Max-Flow Ford-Fulkerson",
                subjectName = "Advanced Algorithms",
                studentId = "std_cs_101",
                studentName = "Alex Johnson",
                studentRollNumber = "CS-2023-042",
                studentAvatarUrl = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150",
                department = "Computer Science",
                section = "CSE-3A",
                submittedAtEpochMs = now - (12 * hourMs),
                status = "PENDING_EVALUATION",
                fileName = "CS501_Assignment3_AlexJohnson.pdf",
                fileSizeBytes = 2_150_000L,
                submissionNotes = "LaTeX proofs attached with Edmonds-Karp runtime simulations.",
                gradeScore = null,
                maxScore = 50.0,
                feedback = null,
                gradedAtEpochMs = null,
                gradedByFacultyName = null
            ),
            // Priya Sharma submissions (for faculty evaluation view)
            SubmissionEntity(
                id = "sub_03",
                assignmentId = "asg_cs_02",
                assignmentTitle = "B-Tree Indexing & Query Execution Engine",
                subjectName = "Database Engineering",
                studentId = "std_cs_102",
                studentName = "Priya Sharma",
                studentRollNumber = "CS-2023-088",
                studentAvatarUrl = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=150",
                department = "Computer Science",
                section = "CSE-3A",
                submittedAtEpochMs = now - (5 * hourMs),
                status = "PENDING_EVALUATION",
                fileName = "PriyaSharma_BTree_DBEngine.zip",
                fileSizeBytes = 8_300_000L,
                submissionNotes = "Completed concurrent B+ tree locks with multi-threaded benchmark suite.",
                gradeScore = null,
                maxScore = 100.0,
                feedback = null,
                gradedAtEpochMs = null,
                gradedByFacultyName = null
            ),
            SubmissionEntity(
                id = "sub_04",
                assignmentId = "asg_cs_06",
                assignmentTitle = "Lexical Analyzer & AST Parser Generator",
                subjectName = "Compiler Design",
                studentId = "std_cs_102",
                studentName = "Priya Sharma",
                studentRollNumber = "CS-2023-088",
                studentAvatarUrl = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=150",
                department = "Computer Science",
                section = "CSE-3A",
                submittedAtEpochMs = now - (3 * dayMs),
                status = "GRADED",
                fileName = "Priya_CS505_ASTParser.zip",
                fileSizeBytes = 3_400_000L,
                submissionNotes = "Tested on standard ANSI C grammar subset.",
                gradeScore = 92.0,
                maxScore = 100.0,
                feedback = "Very clean code and modular visitor pattern implementation.",
                gradedAtEpochMs = now - (1 * dayMs),
                gradedByFacultyName = "Dr. Alan Vance"
            )
        )
        submissionDao.insertSubmissions(submissions)

        // 5. Seed Notifications
        val notifications = listOf(
            NotificationEntity(
                id = "notif_01",
                userId = "std_cs_101",
                title = "Grade Published: Compiler Design",
                message = "Dr. Alan Vance graded your 'Lexical Analyzer & AST Parser' submission. Score: 96/100 (A+).",
                type = "GRADE_PUBLISHED",
                timestampEpochMs = now - (1 * dayMs),
                isRead = false,
                relatedAssignmentId = "asg_cs_06"
            ),
            NotificationEntity(
                id = "notif_02",
                userId = "std_cs_101",
                title = "Urgent Deadline: Raft Implementation",
                message = "Assignment 'Distributed Consensus & Raft' is due in less than 18 hours. Submit your ZIP bundle.",
                type = "DEADLINE_REMINDER",
                timestampEpochMs = now - (2 * hourMs),
                isRead = false,
                relatedAssignmentId = "asg_cs_01"
            ),
            NotificationEntity(
                id = "notif_03",
                userId = "ROLE_STUDENT",
                title = "New Assignment Posted: Machine Learning",
                message = "Prof. Elena Rostova published 'Transformer Architecture from Scratch'. Due next week.",
                type = "NEW_ASSIGNMENT",
                timestampEpochMs = now - (2 * dayMs),
                isRead = true,
                relatedAssignmentId = "asg_cs_04"
            ),
            NotificationEntity(
                id = "notif_04",
                userId = "fac_cs_01",
                title = "New Submission Received",
                message = "Priya Sharma (CS-2023-088) submitted 'B-Tree Indexing & Query Execution Engine'.",
                type = "NEW_ASSIGNMENT",
                timestampEpochMs = now - (5 * hourMs),
                isRead = false,
                relatedAssignmentId = "asg_cs_02"
            )
        )
        notificationDao.insertNotifications(notifications)
    }
}
