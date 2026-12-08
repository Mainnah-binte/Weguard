package com.example.WGuard.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.WGuard.data.repository.AdminRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AdminViewModel : ViewModel() {

    private val repository = AdminRepository()

    private val _isLoading =
        MutableStateFlow(false)

    val isLoading: StateFlow<Boolean> =
        _isLoading.asStateFlow()

    private val _isAdmin =
        MutableStateFlow<Boolean?>(null)

    val isAdmin: StateFlow<Boolean?> =
        _isAdmin.asStateFlow()

    private val _errorMessage =
        MutableStateFlow<String?>(null)

    val errorMessage: StateFlow<String?> =
        _errorMessage.asStateFlow()

    fun checkAdminRole() {

        viewModelScope.launch {

            _isLoading.value = true
            _errorMessage.value = null
            _isAdmin.value = null

            val result =
                repository.checkAdminRole()

            result
                .onSuccess { admin ->

                    _isAdmin.value = admin
                }
                .onFailure { exception ->

                    _errorMessage.value =
                        exception.message
                            ?: "Unable to verify admin"
                }

            _isLoading.value = false
        }
    }

    fun clearError() {

        _errorMessage.value = null
    }
}