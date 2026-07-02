package com.example.ballighandroidapp.features.official.notificaion.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ballighandroidapp.helpers.local.data.entities.NotificationEntity
import com.example.ballighandroidapp.helpers.local.data.repository.NotificationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OfficialNotificationUiState(
    val notifications: List<NotificationEntity> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class OfficialNotificationViewModel @Inject constructor(
    private val notificationRepository: NotificationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OfficialNotificationUiState())
    val uiState: StateFlow<OfficialNotificationUiState> = _uiState.asStateFlow()

    init { loadNotifications() }

    fun loadNotifications() {
        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            try {
                // Default user ID = 1 (demo session). In production use AppPreferences.
                val userId = 1
                notificationRepository.getNotificationsByUser(userId).collect { list ->
                    _uiState.update { it.copy(notifications = list, isLoading = false) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Failed to load") }
            }
        }
    }

    fun markAsRead(notifId: Int) {
        viewModelScope.launch {
            try { notificationRepository.markAsRead(notifId) } catch (_: Exception) {}
        }
    }

    fun markAllAsRead() {
        viewModelScope.launch {
            try { notificationRepository.markAllAsRead(1) } catch (_: Exception) {}
        }
    }
}
