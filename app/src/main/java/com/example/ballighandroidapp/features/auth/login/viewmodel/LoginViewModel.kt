package com.example.ballighandroidapp.features.auth.login.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ballighandroidapp.R
import com.example.ballighandroidapp.helpers.local.AppPreferences
import com.example.ballighandroidapp.helpers.local.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val appPreferences: AppPreferences
) : ViewModel() {

    var nationalId by mutableStateOf("")
        private set

    var password by mutableStateOf("")
        private set

    var rememberMe by mutableStateOf(false)
        private set

    var nationalIdErrorResId by mutableStateOf<Int?>(null)
        private set

    var passwordErrorResId by mutableStateOf<Int?>(null)
        private set

    var generalErrorResId by mutableStateOf<Int?>(null)
        private set

    var isLoading by mutableStateOf(false)
        private set

    fun onNationalIdChange(newValue: String) {
        if (newValue.length <= 14 && newValue.all { it.isDigit() }) {
            nationalId = newValue
            nationalIdErrorResId = null
            generalErrorResId = null
        }
    }

    fun onPasswordChange(newValue: String) {
        password = newValue
        passwordErrorResId = null
        generalErrorResId = null
    }

    fun onRememberMeChange(newValue: Boolean) {
        rememberMe = newValue
    }

    // 🚨 التعديل هنا: بنخلي الـ onSuccess تستقبل الـ Role كـ Int
    fun login(onSuccess: (Int) -> Unit) {
        if (validate()) {
            viewModelScope.launch {
                isLoading = true
                try {
                    val user = userRepository.loginWithNationalID(nationalId, password)
                    if (user != null) {
                        // Always store the current session ID so the dashboard can load the profile
                        appPreferences.loggedInNationalId = nationalId

                        // Persistent login flag only if Remember Me is checked
                        if (rememberMe) {
                            appPreferences.isUserLoggedIn = true
                        }

                        // 🚨 تمرير الـ role الحقيقي الخاص بالمستخدم للـ Navigation عشان يوجه صح
                        onSuccess(user.role)
                    } else {
                        generalErrorResId = R.string.error_invalid_credentials
                    }
                } catch (e: Exception) {
                    generalErrorResId = R.string.error_invalid_credentials
                } finally {
                    isLoading = false
                }
            }
        }
    }

    private fun validate(): Boolean {
        var isValid = true

        if (nationalId.length != 14) {
            nationalIdErrorResId = R.string.error_invalid_national_id
            isValid = false
        }

        val passwordPattern = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z]).{8,}$".toRegex()

        if (password.isBlank()) {
            passwordErrorResId = R.string.error_password_empty
            isValid = false
        } else if (password.length < 8) {
            passwordErrorResId = R.string.error_password_length
            isValid = false
        } else if (!passwordPattern.matches(password)) {
            passwordErrorResId = R.string.error_password_weak
            isValid = false
        }

        return isValid
    }
}