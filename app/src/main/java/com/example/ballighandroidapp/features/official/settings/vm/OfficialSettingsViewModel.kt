package com.example.ballighandroidapp.features.official.settings.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ballighandroidapp.R
import com.example.ballighandroidapp.helpers.local.data.entities.UserEntity
import com.example.ballighandroidapp.helpers.local.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OfficialSettingsViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _user = MutableStateFlow<UserEntity?>(null)
    val user: StateFlow<UserEntity?> = _user.asStateFlow()

    // Edit fields (used by PersonalInfoScreen)
    var editName by mutableStateOf("")
        private set
    var editPhone by mutableStateOf("")
        private set
    var editPassword by mutableStateOf("")
        private set

    var isSaving by mutableStateOf(false)
        private set

    var isNotificationsEnabled by mutableStateOf(true)
        private set

    init { loadUser() }

    fun loadUser() {
        viewModelScope.launch {
            try {
                // Default user ID = 1 (demo session). In production use AppPreferences.
                val user = userRepository.getUserById(1)
                _user.value = user
            } catch (_: Exception) {}
        }
    }

    fun prepareEdit() {
        _user.value?.let { u ->
            editName = u.fullName
            editPhone = u.phone
            editPassword = u.password
        }
    }

    fun onNameChange(value: String) { editName = value }
    fun onPhoneChange(value: String) { editPhone = value }
    fun onPasswordChange(value: String) { editPassword = value }

    fun updateProfile(onSuccess: () -> Unit) {
        val current = _user.value ?: return
        viewModelScope.launch {
            isSaving = true
            try {
                val updated = current.copy(
                    fullName = editName.trim().ifBlank { current.fullName },
                    phone = editPhone.trim().ifBlank { current.phone },
                    password = editPassword.ifBlank { current.password }
                )
                userRepository.updateUser(updated)
                _user.value = updated
                isSaving = false
                onSuccess()
            } catch (e: Exception) {
                isSaving = false
            }
        }
    }

    fun toggleNotifications(): Int {
        isNotificationsEnabled = !isNotificationsEnabled
        return if (isNotificationsEnabled) R.string.settings_notifications_enabled
        else R.string.settings_notifications_disabled
    }
}
