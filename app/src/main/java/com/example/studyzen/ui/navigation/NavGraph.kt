package com.example.studyzen.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.studyzen.data.auth.AuthRepository
import com.example.studyzen.data.preferences.UserPreferencesRepository
import com.example.studyzen.ui.screens.MainContainerScreen
import com.example.studyzen.ui.screens.SplashScreen
import com.example.studyzen.ui.screens.admin.AdminDashboardScreen
import com.example.studyzen.ui.screens.admin.AdminDashboardViewModel
import com.example.studyzen.ui.screens.auth.AuthViewModel
import com.example.studyzen.data.local.database.ZenSathiDatabase
import com.example.studyzen.ui.screens.auth.ForgotPasswordScreen
import com.example.studyzen.ui.screens.auth.LoginScreen

import com.example.studyzen.ui.screens.auth.RoleSelectionScreen
import com.example.studyzen.ui.screens.auth.StudentRegisterScreen
import com.example.studyzen.ui.screens.auth.FacultyRegisterScreen
import com.example.studyzen.ui.screens.faculty.FacultyDashboardScreen
import com.example.studyzen.ui.screens.onboarding.OnboardingScreen
import com.example.studyzen.ui.screens.profile.MentorshipScreen
import com.example.studyzen.ui.screens.profile.MentorshipViewModel
import com.example.studyzen.ui.screens.faculty.FacultyStudentListScreen
import com.example.studyzen.ui.screens.faculty.FacultyDashboardViewModel
import com.example.studyzen.ui.screens.faculty.FacultyStudentDetailScreen
import com.example.studyzen.ui.screens.faculty.FacultyStudentDetailScreen
import com.example.studyzen.ui.screens.faculty.FacultyStudentDetailViewModel
import com.example.studyzen.ui.screens.faculty.FacultyMaterialViewModel
import com.example.studyzen.ui.screens.faculty.FacultyMaterialManagerScreen
import com.example.studyzen.ui.screens.faculty.UploadMaterialScreen
import com.example.studyzen.ui.screens.resources.StudentLibraryViewModel
import com.example.studyzen.ui.screens.resources.LearningLibraryScreen

import com.example.studyzen.ui.screens.tutor.SyllabusUploadViewModel
import com.example.studyzen.ui.screens.tutor.AITutorViewModel
import com.example.studyzen.ui.screens.tutor.TutorDashboardScreen
import com.example.studyzen.ui.screens.tutor.SyllabusUploadScreen
import com.example.studyzen.ui.screens.tutor.TopicLearningScreen
import com.example.studyzen.ui.screens.tutor.AIToolsViewModel
import com.example.studyzen.ui.screens.tutor.QuizScreen
import com.example.studyzen.ui.screens.tutor.FlashcardScreen
import com.example.studyzen.ui.screens.faculty.FacultyAssessmentViewModel
import com.example.studyzen.ui.screens.faculty.FacultyAssessmentScreen
import com.example.studyzen.ui.screens.faculty.CreateAssignmentScreen
import com.example.studyzen.ui.screens.faculty.FacultySubmissionsViewModel
import com.example.studyzen.ui.screens.faculty.FacultySubmissionsScreen
import com.example.studyzen.ui.screens.student.StudentAssessmentViewModel
import com.example.studyzen.ui.screens.student.StudentAssessmentScreen
import com.example.studyzen.ui.screens.student.SubmitAssignmentScreen
import com.example.studyzen.ui.screens.notifications.NotificationViewModel
import com.example.studyzen.ui.screens.notifications.NotificationScreen
import com.example.studyzen.ui.screens.gamification.GamificationViewModel
import com.example.studyzen.ui.screens.gamification.AchievementsScreen
import com.example.studyzen.ui.screens.doubtsolver.DoubtSolverViewModel
import com.example.studyzen.ui.screens.doubtsolver.DoubtSolverScreen
import com.example.studyzen.ui.screens.doubtsolver.DoubtDetailScreen
import com.example.studyzen.ui.screens.planner.StudyPlannerViewModel
import com.example.studyzen.ui.screens.planner.StudyPlannerScreen
import com.example.studyzen.ui.screens.planner.StudyPlannerSetupScreen
import com.example.studyzen.ui.screens.exams.ExamScreen
import com.example.studyzen.ui.viewmodels.ExamViewModel
import com.example.studyzen.ui.screens.BottomTab
import com.example.studyzen.ui.screens.onboarding.OnboardingViewModel
import com.example.studyzen.ui.screens.support.SupportRequestViewModel
import com.example.studyzen.ui.screens.support.CreateSupportRequestScreen
import com.example.studyzen.ui.screens.faculty.FacultySupportViewModel
import com.example.studyzen.ui.screens.support.SupportListScreen
import com.example.studyzen.ui.screens.support.ChatViewModel
import com.example.studyzen.ui.screens.support.ChatScreen

object Routes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val LOGIN = "login"
    const val ROLE_SELECTION = "role_selection"
    const val REGISTER_STUDENT = "register_student"
    const val REGISTER_FACULTY = "register_faculty"
    const val FORGOT_PASSWORD = "forgot_password"
    const val HOME = "home" // Generic / Student Home
    const val ADMIN_HOME = "admin_home"
    const val FACULTY_HOME = "faculty_home"
    const val MENTORSHIP = "mentorship"
    const val CREATE_SUPPORT = "create_support"
    const val SUPPORT_LIST = "support_list"
    const val CHAT = "chat/{otherEmail}"
    const val FACULTY_STUDENT_LIST = "faculty_student_list"
    const val FACULTY_STUDENT_DETAIL = "faculty_student_detail/{studentEmail}"
    const val FACULTY_MATERIAL_MANAGER = "faculty_material_manager"
    const val UPLOAD_MATERIAL = "upload_material"
    const val STUDENT_LIBRARY = "student_library"
    const val TUTOR_DASHBOARD = "tutor_dashboard"
    const val UPLOAD_SYLLABUS = "upload_syllabus"
    const val TOPIC_LEARNING = "topic_learning/{syllabusId}"
    const val QUIZ = "quiz/{syllabusId}/{topicId}/{topicName}"
    const val FLASHCARDS = "flashcards/{syllabusId}/{topicId}/{topicName}"
    const val STUDY_PLANNER = "study_planner"
    const val STUDY_PLANNER_SETUP = "study_planner_setup"
    const val FACULTY_ASSESSMENTS = "faculty_assessments"
    const val CREATE_ASSIGNMENT = "create_assignment"
    const val FACULTY_SUBMISSIONS = "faculty_submissions/{assignmentId}"
    const val STUDENT_ASSESSMENTS = "student_assessments"
    const val SUBMIT_ASSIGNMENT = "submit_assignment/{assignmentId}/{type}"
    const val NOTIFICATIONS = "notifications"
    const val ACHIEVEMENTS = "achievements"
    const val DOUBT_SOLVER = "doubt_solver"
    const val DOUBT_DETAIL = "doubt_detail/{doubtId}"
    const val BREATHING = "breathing"
    const val EXAMS = "exams"
}

@Composable
fun ZenSathiNavGraph(
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current
    val database = remember { com.example.studyzen.data.local.database.ZenSathiDatabase.getInstance(context) }
    val repo = remember { com.example.studyzen.data.repository.ZenSathiRepositoryImpl(database) }
    val preferencesRepository = remember { UserPreferencesRepository(context) }
    val authRepository = remember { AuthRepository(preferencesRepository, database.userDao()) }

    val isOnboardingCompleted by preferencesRepository.isOnboardingCompleted.collectAsState(initial = false)
    val isLoggedIn by preferencesRepository.isLoggedIn.collectAsState(initial = false)
    val isGuestMode by preferencesRepository.isGuestMode.collectAsState(initial = false)
    val userRole by preferencesRepository.userRole.collectAsState(initial = null)

    val onboardingViewModel = remember { OnboardingViewModel(preferencesRepository) }
    val authViewModel = remember { AuthViewModel(authRepository) }

    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH
    ) {
        // Splash Screen
        composable(Routes.SPLASH) {
            SplashScreen(
                onSplashFinished = {
                    val targetRoute = when {
                        !isOnboardingCompleted -> Routes.ONBOARDING
                        isLoggedIn || isGuestMode -> {
                            when (userRole) {
                                "ADMIN" -> Routes.ADMIN_HOME
                                "FACULTY" -> Routes.FACULTY_HOME
                                else -> Routes.HOME
                            }
                        }
                        else -> Routes.LOGIN
                    }
                    navController.navigate(targetRoute) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                }
            )
        }

        // Onboarding Screen
        composable(Routes.ONBOARDING) {
            OnboardingScreen(
                onFinishOnboarding = {
                    onboardingViewModel.completeOnboarding {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(Routes.ONBOARDING) { inclusive = true }
                        }
                    }
                }
            )
        }

        // Login Screen
        composable(Routes.LOGIN) {
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = { role: String? ->
                    val target = when (role) {
                        "ADMIN" -> Routes.ADMIN_HOME
                        "FACULTY" -> Routes.FACULTY_HOME
                        else -> Routes.HOME
                    }
                    navController.navigate(target) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onNavigateToRoleSelection = {
                    navController.navigate(Routes.ROLE_SELECTION)
                },
                onNavigateToForgotPassword = {
                    navController.navigate(Routes.FORGOT_PASSWORD)
                },
                onGuestLogin = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onGoogleSignIn = {
                    authViewModel.loginWithGoogle {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    }
                }
            )
        }

        // Role Selection
        composable(Routes.ROLE_SELECTION) {
            RoleSelectionScreen(
                onSelectStudent = {
                    navController.navigate(Routes.REGISTER_STUDENT)
                },
                onSelectFaculty = {
                    navController.navigate(Routes.REGISTER_FACULTY)
                },
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }

        // Student Registration Screen
        composable(Routes.REGISTER_STUDENT) {
            StudentRegisterScreen(
                viewModel = authViewModel,
                onRegisterSuccess = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.REGISTER_STUDENT) { inclusive = true }
                    }
                },
                onBack = {
                    navController.popBackStack()
                }
            )
        }
        
        // Faculty Registration Screen
        composable(Routes.REGISTER_FACULTY) {
            FacultyRegisterScreen(
                viewModel = authViewModel,
                onRegisterSuccess = {
                    // Route back to login or show pending status
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.ROLE_SELECTION) { inclusive = true }
                    }
                },
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        // Forgot Password Screen
        composable(Routes.FORGOT_PASSWORD) {
            ForgotPasswordScreen(
                viewModel = authViewModel,
                onBackToLogin = {
                    navController.popBackStack()
                }
            )
        }

        // Main Home Container with Bottom Navigation (Student default)
        composable(Routes.HOME) {
            MainContainerScreen(
                onLogout = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.HOME) { inclusive = true }
                    }
                },
                onNavigateToMentorship = { navController.navigate(Routes.MENTORSHIP) },
                onNavigateToLibrary = { navController.navigate(Routes.STUDENT_LIBRARY) },
                onNavigateToTutor = { navController.navigate(Routes.TUTOR_DASHBOARD) },
                onNavigateToPlanner = { navController.navigate(Routes.STUDY_PLANNER) },
                onNavigateToAssessments = { navController.navigate(Routes.STUDENT_ASSESSMENTS) },
                onNavigateToNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                onNavigateToAchievements = { navController.navigate(Routes.ACHIEVEMENTS) },
                onNavigateToDoubtSolver = { navController.navigate(Routes.DOUBT_SOLVER) },
                onNavigateToBreathing = { navController.navigate(Routes.BREATHING) },
                onNavigateToExams = { navController.navigate(Routes.EXAMS) }
            )
        }
        
        // Student Learning Library
        composable(Routes.STUDENT_LIBRARY) {
            val database = remember { com.example.studyzen.data.local.database.ZenSathiDatabase.getInstance(context) }
            val repo = remember { com.example.studyzen.data.repository.ZenSathiRepositoryImpl(database) }
            val libraryViewModel = remember { StudentLibraryViewModel(repo) }
            LearningLibraryScreen(
                viewModel = libraryViewModel,
                onBack = { navController.popBackStack() }
            )
        }
        
        // AI Tutor Dashboard
        composable(Routes.TUTOR_DASHBOARD) {
            val database = remember { com.example.studyzen.data.local.database.ZenSathiDatabase.getInstance(context) }
            val repo = remember { com.example.studyzen.data.repository.ZenSathiRepositoryImpl(database) }
            val tutorUploadViewModel = remember { SyllabusUploadViewModel(repo, preferencesRepository) }
            TutorDashboardScreen(
                viewModel = tutorUploadViewModel,
                onNavigateToUpload = { navController.navigate(Routes.UPLOAD_SYLLABUS) },
                onNavigateToLearning = { syllabusId -> navController.navigate("topic_learning/$syllabusId") },
                onBack = { navController.popBackStack() }
            )
        }

        // Upload Syllabus Screen
        composable(Routes.UPLOAD_SYLLABUS) {
            val database = remember { com.example.studyzen.data.local.database.ZenSathiDatabase.getInstance(context) }
            val repo = remember { com.example.studyzen.data.repository.ZenSathiRepositoryImpl(database) }
            val tutorUploadViewModel = remember { SyllabusUploadViewModel(repo, preferencesRepository) }
            SyllabusUploadScreen(
                viewModel = tutorUploadViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        // Topic Learning Screen
        composable(Routes.TOPIC_LEARNING) { backStackEntry ->
            val syllabusId = backStackEntry.arguments?.getString("syllabusId")?.toIntOrNull()
            if (syllabusId != null) {
                val database = remember { com.example.studyzen.data.local.database.ZenSathiDatabase.getInstance(context) }
                val repo = remember { com.example.studyzen.data.repository.ZenSathiRepositoryImpl(database) }
                val tutorViewModel = remember { AITutorViewModel(repo, syllabusId) }
                TopicLearningScreen(
                    viewModel = tutorViewModel,
                    onNavigateToQuiz = { sid, tid, tName -> navController.navigate("quiz/$sid/$tid/$tName") },
                    onNavigateToFlashcards = { sid, tid, tName -> navController.navigate("flashcards/$sid/$tid/$tName") },
                    onBack = { navController.popBackStack() }
                )
            }
        }
        
        // Quiz Screen
        composable(Routes.QUIZ) { backStackEntry ->
            val syllabusId = backStackEntry.arguments?.getString("syllabusId")?.toIntOrNull()
            val topicId = backStackEntry.arguments?.getString("topicId")?.toIntOrNull()
            val topicName = backStackEntry.arguments?.getString("topicName") ?: ""
            if (syllabusId != null && topicId != null) {
                val database = remember { com.example.studyzen.data.local.database.ZenSathiDatabase.getInstance(context) }
                val repo = remember { com.example.studyzen.data.repository.ZenSathiRepositoryImpl(database) }
                val toolsViewModel = remember { AIToolsViewModel(repo, topicId, syllabusId, topicName) }
                QuizScreen(
                    viewModel = toolsViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
        }
        
        // Flashcards Screen
        composable(Routes.FLASHCARDS) { backStackEntry ->
            val syllabusId = backStackEntry.arguments?.getString("syllabusId")?.toIntOrNull()
            val topicId = backStackEntry.arguments?.getString("topicId")?.toIntOrNull()
            val topicName = backStackEntry.arguments?.getString("topicName") ?: ""
            if (syllabusId != null && topicId != null) {
                val database = remember { com.example.studyzen.data.local.database.ZenSathiDatabase.getInstance(context) }
                val repo = remember { com.example.studyzen.data.repository.ZenSathiRepositoryImpl(database) }
                val toolsViewModel = remember { AIToolsViewModel(repo, topicId, syllabusId, topicName) }
                FlashcardScreen(
                    viewModel = toolsViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
        }
        
        // Study Planner Screen
        composable(Routes.STUDY_PLANNER) {
            val database = remember { com.example.studyzen.data.local.database.ZenSathiDatabase.getInstance(context) }
            val repo = remember { com.example.studyzen.data.repository.ZenSathiRepositoryImpl(database) }
            val plannerViewModel = remember { StudyPlannerViewModel(repo, preferencesRepository) }
            StudyPlannerScreen(
                viewModel = plannerViewModel,
                onNavigateToSetup = { navController.navigate(Routes.STUDY_PLANNER_SETUP) },
                onNavigateToPomodoro = { navController.navigate(BottomTab.Focus.route) }, // Mapping to focus timer tab
                onBack = { navController.popBackStack() }
            )
        }
        
        // Study Planner Setup Screen
        composable(Routes.STUDY_PLANNER_SETUP) {
            val database = remember { com.example.studyzen.data.local.database.ZenSathiDatabase.getInstance(context) }
            val repo = remember { com.example.studyzen.data.repository.ZenSathiRepositoryImpl(database) }
            val plannerViewModel = remember { StudyPlannerViewModel(repo, preferencesRepository) }
            StudyPlannerSetupScreen(
                viewModel = plannerViewModel,
                onBack = { navController.popBackStack() }
            )
        }
        
        // Faculty Assessments Manager
        composable(Routes.FACULTY_ASSESSMENTS) {
            val database = remember { com.example.studyzen.data.local.database.ZenSathiDatabase.getInstance(context) }
            val repo = remember { com.example.studyzen.data.repository.ZenSathiRepositoryImpl(database) }
            val assessmentViewModel = remember { FacultyAssessmentViewModel(repo, preferencesRepository) }
            FacultyAssessmentScreen(
                viewModel = assessmentViewModel,
                onNavigateToCreate = { navController.navigate(Routes.CREATE_ASSIGNMENT) },
                onNavigateToSubmissions = { assignmentId -> navController.navigate("faculty_submissions/$assignmentId") },
                onBack = { navController.popBackStack() }
            )
        }

        // Create Assignment Screen
        composable(Routes.CREATE_ASSIGNMENT) {
            val database = remember { com.example.studyzen.data.local.database.ZenSathiDatabase.getInstance(context) }
            val repo = remember { com.example.studyzen.data.repository.ZenSathiRepositoryImpl(database) }
            val assessmentViewModel = remember { FacultyAssessmentViewModel(repo, preferencesRepository) }
            CreateAssignmentScreen(
                viewModel = assessmentViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        // Faculty Submissions Screen
        composable(Routes.FACULTY_SUBMISSIONS) { backStackEntry ->
            val assignmentId = backStackEntry.arguments?.getString("assignmentId")?.toIntOrNull() ?: 0
            val database = remember { com.example.studyzen.data.local.database.ZenSathiDatabase.getInstance(context) }
            val repo = remember { com.example.studyzen.data.repository.ZenSathiRepositoryImpl(database) }
            val submissionsViewModel = remember { FacultySubmissionsViewModel(repo, assignmentId) }
            FacultySubmissionsScreen(
                viewModel = submissionsViewModel,
                onBack = { navController.popBackStack() }
            )
        }
        
        // Student Assessments
        composable(Routes.STUDENT_ASSESSMENTS) {
            val database = remember { com.example.studyzen.data.local.database.ZenSathiDatabase.getInstance(context) }
            val repo = remember { com.example.studyzen.data.repository.ZenSathiRepositoryImpl(database) }
            val assessmentViewModel = remember { StudentAssessmentViewModel(repo, preferencesRepository) }
            StudentAssessmentScreen(
                viewModel = assessmentViewModel,
                onNavigateToSubmit = { assignmentId, type -> navController.navigate("submit_assignment/$assignmentId/$type") },
                onBack = { navController.popBackStack() }
            )
        }

        // Exam Countdown & Manager Screen
        composable(Routes.EXAMS) {
            val database = remember { com.example.studyzen.data.local.database.ZenSathiDatabase.getInstance(context) }
            val repo = remember { com.example.studyzen.data.repository.ZenSathiRepositoryImpl(database) }
            val examViewModel = remember { ExamViewModel(repo) }
            ExamScreen(
                viewModel = examViewModel
            )
        }

        // Submit Assignment Screen
        composable(Routes.SUBMIT_ASSIGNMENT) { backStackEntry ->
            val assignmentId = backStackEntry.arguments?.getString("assignmentId")?.toIntOrNull() ?: 0
            val type = backStackEntry.arguments?.getString("type") ?: "FILE"
            val database = remember { com.example.studyzen.data.local.database.ZenSathiDatabase.getInstance(context) }
            val repo = remember { com.example.studyzen.data.repository.ZenSathiRepositoryImpl(database) }
            val assessmentViewModel = remember { StudentAssessmentViewModel(repo, preferencesRepository) }
            SubmitAssignmentScreen(
                viewModel = assessmentViewModel,
                assignmentId = assignmentId,
                type = type,
                onBack = { navController.popBackStack() }
            )
        }

        // Notifications Center
        composable(Routes.NOTIFICATIONS) {
            val database = remember { com.example.studyzen.data.local.database.ZenSathiDatabase.getInstance(context) }
            val repo = remember { com.example.studyzen.data.repository.ZenSathiRepositoryImpl(database) }
            val notificationViewModel = remember { NotificationViewModel(repo, preferencesRepository) }
            NotificationScreen(
                viewModel = notificationViewModel,
                onBack = { navController.popBackStack() },
                onNavigateAction = { route -> navController.navigate(route) }
            )
        }

        // Achievements & Gamification Screen
        composable(Routes.ACHIEVEMENTS) {
            val database = remember { com.example.studyzen.data.local.database.ZenSathiDatabase.getInstance(context) }
            val repo = remember { com.example.studyzen.data.repository.ZenSathiRepositoryImpl(database) }
            val gamificationViewModel = remember { GamificationViewModel(repo, preferencesRepository) }
            AchievementsScreen(
                viewModel = gamificationViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        // Smart Doubt Solver Screen
        composable(Routes.DOUBT_SOLVER) {
            val database = remember { com.example.studyzen.data.local.database.ZenSathiDatabase.getInstance(context) }
            val repo = remember { com.example.studyzen.data.repository.ZenSathiRepositoryImpl(database) }
            val doubtViewModel = remember { DoubtSolverViewModel(repo, preferencesRepository) }
            DoubtSolverScreen(
                viewModel = doubtViewModel,
                onNavigateToDetail = { doubtId -> navController.navigate("doubt_detail/$doubtId") },
                onBack = { navController.popBackStack() }
            )
        }

        // Doubt Detail Screen
        composable(Routes.DOUBT_DETAIL) { backStackEntry ->
            val doubtId = backStackEntry.arguments?.getString("doubtId")?.toIntOrNull() ?: 0
            val database = remember { com.example.studyzen.data.local.database.ZenSathiDatabase.getInstance(context) }
            val repo = remember { com.example.studyzen.data.repository.ZenSathiRepositoryImpl(database) }
            val doubtViewModel = remember { DoubtSolverViewModel(repo, preferencesRepository) }
            DoubtDetailScreen(
                viewModel = doubtViewModel,
                doubtId = doubtId,
                onBack = { navController.popBackStack() }
            )
        }

        // Dedicated Breathing Screen
        composable(Routes.BREATHING) {
            com.example.studyzen.ui.screens.resources.BreathingScreen()
        }
        
        // Create Support Request
        composable(Routes.CREATE_SUPPORT) {
            val database = remember { com.example.studyzen.data.local.database.ZenSathiDatabase.getInstance(context) }
            val repo = remember { com.example.studyzen.data.repository.ZenSathiRepositoryImpl(database) }
            val supportViewModel = remember { SupportRequestViewModel(repo, preferencesRepository) }
            CreateSupportRequestScreen(
                viewModel = supportViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        // Admin Dashboard
        composable(Routes.ADMIN_HOME) {
            val database = remember { com.example.studyzen.data.local.database.ZenSathiDatabase.getInstance(context) }
            val repo = remember { com.example.studyzen.data.repository.ZenSathiRepositoryImpl(database) }
            val adminViewModel = remember { AdminDashboardViewModel(repo, preferencesRepository) }
            AdminDashboardScreen(
                viewModel = adminViewModel,
                onLogout = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.ADMIN_HOME) { inclusive = true }
                    }
                }
            )
        }

        // Faculty Dashboard
        composable(Routes.FACULTY_HOME) {
            val database = remember { com.example.studyzen.data.local.database.ZenSathiDatabase.getInstance(context) }
            val repo = remember { com.example.studyzen.data.repository.ZenSathiRepositoryImpl(database) }
            val facultyViewModel = remember { FacultyDashboardViewModel(repo, preferencesRepository) }
            FacultyDashboardScreen(
                viewModel = facultyViewModel,
                onNavigateToStudentList = { navController.navigate(Routes.FACULTY_STUDENT_LIST) },
                onNavigateToSupport = { navController.navigate(Routes.SUPPORT_LIST) },
                onNavigateToMaterialManager = { navController.navigate(Routes.FACULTY_MATERIAL_MANAGER) },
                onNavigateToAssessments = { navController.navigate(Routes.FACULTY_ASSESSMENTS) },
                onNavigateToNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                onLogout = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.FACULTY_HOME) { inclusive = true }
                    }
                }
            )
        }
        
        // Faculty Material Manager
        composable(Routes.FACULTY_MATERIAL_MANAGER) {
            val database = remember { com.example.studyzen.data.local.database.ZenSathiDatabase.getInstance(context) }
            val repo = remember { com.example.studyzen.data.repository.ZenSathiRepositoryImpl(database) }
            val materialViewModel = remember { FacultyMaterialViewModel(repo, preferencesRepository) }
            FacultyMaterialManagerScreen(
                viewModel = materialViewModel,
                onNavigateToUpload = { navController.navigate(Routes.UPLOAD_MATERIAL) },
                onBack = { navController.popBackStack() }
            )
        }

        // Upload Material Screen
        composable(Routes.UPLOAD_MATERIAL) {
            val database = remember { com.example.studyzen.data.local.database.ZenSathiDatabase.getInstance(context) }
            val repo = remember { com.example.studyzen.data.repository.ZenSathiRepositoryImpl(database) }
            // Note: In real setup, ViewModel state should be shared or elevated to NavGraph level if managing complex cross-screen state, but this works for basic flow.
            val materialViewModel = remember { FacultyMaterialViewModel(repo, preferencesRepository) }
            UploadMaterialScreen(
                viewModel = materialViewModel,
                onBack = { navController.popBackStack() }
            )
        }
        
        // Faculty Support List
        composable(Routes.SUPPORT_LIST) {
            val database = remember { com.example.studyzen.data.local.database.ZenSathiDatabase.getInstance(context) }
            val repo = remember { com.example.studyzen.data.repository.ZenSathiRepositoryImpl(database) }
            val supportViewModel = remember { FacultySupportViewModel(repo, preferencesRepository) }
            SupportListScreen(
                viewModel = supportViewModel,
                onBack = { navController.popBackStack() },
                onNavigateToChat = { email -> navController.navigate("chat/$email") }
            )
        }
        
        // Chat Screen
        composable(Routes.CHAT) { backStackEntry ->
            val otherEmail = backStackEntry.arguments?.getString("otherEmail") ?: ""
            val myEmail by preferencesRepository.userEmail.collectAsState(initial = "")
            
            if (myEmail != null && otherEmail.isNotEmpty()) {
                val database = remember { com.example.studyzen.data.local.database.ZenSathiDatabase.getInstance(context) }
                val repo = remember { com.example.studyzen.data.repository.ZenSathiRepositoryImpl(database) }
                val chatViewModel = remember { ChatViewModel(repo, myEmail!!, otherEmail) }
                ChatScreen(
                    viewModel = chatViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
        }
        
        // Faculty Student List
        composable(Routes.FACULTY_STUDENT_LIST) {
            val facultyViewModel = remember { FacultyDashboardViewModel(repo, preferencesRepository) }
            FacultyStudentListScreen(
                viewModel = facultyViewModel,
                onStudentClick = { studentEmail ->
                    navController.navigate("faculty_student_detail/$studentEmail")
                },
                onBack = { navController.popBackStack() }
            )
        }
        
        // Faculty Student Detail
        composable(Routes.FACULTY_STUDENT_DETAIL) { backStackEntry ->
            val studentEmail = backStackEntry.arguments?.getString("studentEmail") ?: ""
            val facultyEmail by preferencesRepository.userEmail.collectAsState(initial = "")
            
            if (facultyEmail != null && studentEmail.isNotEmpty()) {
                val detailViewModel = remember { FacultyStudentDetailViewModel(repo, studentEmail, facultyEmail!!) }
                FacultyStudentDetailScreen(
                    viewModel = detailViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
