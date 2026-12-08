package com.example.WGuard.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.WGuard.data.repository.AdminUser
import com.example.WGuard.data.repository.AdminUsersRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AdminUsersViewModel : ViewModel() {

    private val repository = AdminUsersRepository()

    private val _users = MutableStateFlow<List<AdminUser>>(emptyList())
    val users: StateFlow<List<AdminUser>> = _users.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> =
        _errorMessage.asStateFlow()

    private val _deleteSuccess = MutableStateFlow(false)
    val deleteSuccess: StateFlow<Boolean> =
        _deleteSuccess.asStateFlow()

    fun loadUsers() {

        viewModelScope.launch {

            _isLoading.value = true
            _errorMessage.value = null

            val result = repository.getAllUsers()

            result
                .onSuccess { userList ->
                    _users.value = userList
                }
                .onFailure { exception ->
                    _errorMessage.value =
                        exception.message ?: "Unable to load users"
                }

            _isLoading.value = false
        }
    }

    fun deleteUser(uid: String) {

        viewModelScope.launch {

            _isLoading.value = true
            _errorMessage.value = null
            _deleteSuccess.value = false

            val result =
                repository.deleteUserData(uid)

            result
                .onSuccess {

                    _deleteSuccess.value = true

                    // Refresh user list
                    loadUsers()
                }
                .onFailure { exception ->

                    _errorMessage.value =
                        exception.message
                            ?: "Unable to delete user"
                }

            _isLoading.value = false
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun clearDeleteSuccess() {
        _deleteSuccess.value = false
    }
}