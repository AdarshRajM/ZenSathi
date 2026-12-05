package com.example.studyzen.ui.screens.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyzen.data.local.entity.NotificationEntity
import com.example.studyzen.data.model.NotificationCategory
import com.example.studyzen.data.preferences.UserPreferencesRepository
import com.example.studyzen.data.repository.ZenSathiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

data class NotificationUiState(
    val email: String = "",
    val notifications: List<NotificationEntity> = emptyList(),
    val filteredNotifications: List<NotificationEntity> = emptyList(),
    val unreadCount: Int = 0,
    val selectedCategory: NotificationCategory? = null,
    val isLoading: Boolean = true
)

class NotificationViewModel(
    private val repository: ZenSathiRepository,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(NotificationUiState())
    val uiState: StateFlow<NotificationUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            preferencesRepository.userEmail.collectLatest { email ->
                if (email != null) {
                    _uiState.value = _uiState.value.copy(email = email)
                    loadNotifications(email)
                    loadUnreadCount(email)
                }
            }
        }
    }

    private fun loadNotifications(email: String) {
        viewModelScope.launch {
            repository.getNotificationsForUser(email).collectLatest { list ->
                _uiState.value = _uiState.value.copy(
                    notifications = list,
                    isLoading = false
                )
                applyFilter(_uiState.value.selectedCategory)
            }
        }
    }

    private fun loadUnreadCount(email: String) {
        viewModelScope.launch {
            repository.getUnreadNotificationCount(email).collectLatest { count ->
                _uiState.value = _uiState.value.copy(unreadCount = count)
            }
        }
    }

    fun setCategoryFilter(category: NotificationCategory?) {
        _uiState.value = _uiState.value.copy(selectedCategory = category)
        applyFilter(category)
    }

    private fun applyFilter(category: NotificationCategory?) {
        val all = _uiState.value.notifications
        val filtered = if (category == null) all else all.filter { it.category == category }
        _uiState.value = _uiState.value.copy(filteredNotifications = filtered)
    }

    fun markAsRead(id: Int) {
        viewModelScope.launch {
            repository.markNotificationAsRead(id)
        }
    }

    fun markAllAsRead() {
        viewModelScope.launch {
            val email = _uiState.value.email
            if (email.isNotEmpty()) {
                repository.markAllNotificationsAsRead(email)
            }
        }
    }
    
    fun clearAll() {
        viewModelScope.launch {
            val email = _uiState.value.email
            if (email.isNotEmpty()) {
                repository.deleteAllNotificationsForUser(email)
            }
        }
    }
}
