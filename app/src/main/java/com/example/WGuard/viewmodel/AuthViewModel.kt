package com.example.WGuard.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.WGuard.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {

    private val repository = AuthRepository()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> =
        _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> =
        _errorMessage.asStateFlow()

    private val _loginSuccess = MutableStateFlow(false)
    val loginSuccess: StateFlow<Boolean> =
        _loginSuccess.asStateFlow()

    private val _registerSuccess = MutableStateFlow(false)
    val registerSuccess: StateFlow<Boolean> =
        _registerSuccess.asStateFlow()

    private val _resetPasswordSuccess = MutableStateFlow(false)
    val resetPasswordSuccess: StateFlow<Boolean> =
        _resetPasswordSuccess.asStateFlow()

    fun register(
        fullName: String,
        email: String,
        phone: String,
        password: String
    ) {

        viewModelScope.launch {

            _isLoading.value = true
            _errorMessage.value = null
            _registerSuccess.value = false

            val result = repository.register(
                fullName = fullName,
                email = email,
                phone = phone,
                password = password
            )

            result
                .onSuccess {
                    _registerSuccess.value = true
                }
                .onFailure { exception ->
                    _errorMessage.value =
                        exception.message
                            ?: "Registration failed"
                }

            _isLoading.value = false
        }
    }

    fun login(
        email: String,
        password: String
    ) {

        viewModelScope.launch {

            _isLoading.value = true
            _errorMessage.value = null

            val result = repository.login(
                email = email.trim(),
                password = password
            )

            result
                .onSuccess {
                    _loginSuccess.value = true
                }
                .onFailure { exception ->
                    _errorMessage.value =
                        exception.message
                            ?: "Login failed"
                }

            _isLoading.value = false
        }
    }

    fun resetPassword(email: String) {

        viewModelScope.launch {

            _isLoading.value = true
            _errorMessage.value = null
            _resetPasswordSuccess.value = false

            val result =
                repository.resetPassword(email)

            result
                .onSuccess {
                    _resetPasswordSuccess.value = true
                }
                .onFailure { exception ->
                    _errorMessage.value =
                        exception.message
                            ?: "Unable to send reset email"
                }

            _isLoading.value = false
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun clearResetPasswordSuccess() {
        _resetPasswordSuccess.value = false
    }

    fun logout() {

        repository.logout()

        _loginSuccess.value = false
        _registerSuccess.value = false
        _resetPasswordSuccess.value = false
        _errorMessage.value = null
    }
}