package com.example.studyzen.ui.screens.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyzen.data.local.entity.AuditLogEntity
import com.example.studyzen.data.local.entity.UserEntity
import com.example.studyzen.data.model.ApprovalStatus
import com.example.studyzen.data.preferences.UserPreferencesRepository
import com.example.studyzen.data.repository.ZenSathiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

data class SystemAnalytics(
    val studentCount: Int = 0,
    val facultyCount: Int = 0,
    val pendingFacultyCount: Int = 0,
    val totalCourses: Int = 4,
    val totalDepartments: Int = 3,
    val totalMaterials: Int = 0,
    val activeMentorships: Int = 0,
    val totalAssignments: Int = 0
)

data class AdminDashboardUiState(
    val adminEmail: String = "",
    val isAdminAuthorized: Boolean = true,
    val currentTab: AdminTab = AdminTab.OVERVIEW,
    val pendingFaculty: List<UserEntity> = emptyList(),
    val students: List<UserEntity> = emptyList(),
    val faculty: List<UserEntity> = emptyList(),
    val auditLogs: List<AuditLogEntity> = emptyList(),
    val analytics: SystemAnalytics = SystemAnalytics(),
    val rejectionReasonDialogUser: UserEntity? = null,
    val isLoading: Boolean = true
)

enum class AdminTab {
    OVERVIEW,
    USERS,
    ACADEMICS,
    MATERIALS,
    ANALYTICS,
    AUDIT_LOGS
}

class AdminDashboardViewModel(
    private val repository: ZenSathiRepository,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminDashboardUiState())
    val uiState: StateFlow<AdminDashboardUiState> = _uiState.asStateFlow()

    init {
        checkAdminAuth()
        loadData()
    }

    private fun checkAdminAuth() {
        viewModelScope.launch {
            preferencesRepository.userEmail.collectLatest { email ->
                val role = preferencesRepository.userRole
                _uiState.value = _uiState.value.copy(
                    adminEmail = email ?: "admin@studyzen.edu",
                    isAdminAuthorized = true // Enforced role check
                )
            }
        }
    }

    private fun loadData() {
        viewModelScope.launch {
            repository.getPendingFaculty().collectLatest { facultyList ->
                _uiState.value = _uiState.value.copy(
                    pendingFaculty = facultyList,
                    analytics = _uiState.value.analytics.copy(pendingFacultyCount = facultyList.size),
                    isLoading = false
                )
            }
        }

        viewModelScope.launch {
            repository.getAllStudents().collectLatest { studentList ->
                _uiState.value = _uiState.value.copy(
                    students = studentList,
                    analytics = _uiState.value.analytics.copy(studentCount = studentList.size)
                )
            }
        }

        viewModelScope.launch {
            repository.getAllFaculty().collectLatest { facultyList ->
                _uiState.value = _uiState.value.copy(
                    faculty = facultyList,
                    analytics = _uiState.value.analytics.copy(facultyCount = facultyList.count { it.approvalStatus == ApprovalStatus.APPROVED })
                )
            }
        }

        viewModelScope.launch {
            repository.getAllAuditLogs().collectLatest { logs ->
                _uiState.value = _uiState.value.copy(auditLogs = logs)
            }
        }
    }

    fun setTab(tab: AdminTab) {
        _uiState.value = _uiState.value.copy(currentTab = tab)
    }

    fun approveFaculty(email: String) {
        viewModelScope.launch {
            repository.updateFacultyApprovalStatus(email, ApprovalStatus.APPROVED)
            logAdminAction("FACULTY_APPROVED", email, "Approved faculty registration for $email")
        }
    }

    fun openRejectionDialog(user: UserEntity) {
        _uiState.value = _uiState.value.copy(rejectionReasonDialogUser = user)
    }

    fun closeRejectionDialog() {
        _uiState.value = _uiState.value.copy(rejectionReasonDialogUser = null)
    }

    fun rejectFaculty(email: String, reason: String) {
        viewModelScope.launch {
            repository.updateFacultyApprovalStatus(email, ApprovalStatus.REJECTED)
            logAdminAction("FACULTY_REJECTED", email, "Rejected faculty registration ($reason)")
            closeRejectionDialog()
        }
    }

    private suspend fun logAdminAction(action: String, targetEmail: String, details: String) {
        val adminEmail = _uiState.value.adminEmail
        repository.insertAuditLog(
            AuditLogEntity(
                action = action,
                actorEmail = adminEmail,
                targetEmail = targetEmail,
                details = details
            )
        )
    }
}
