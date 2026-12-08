package com.example.WGuard.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.WGuard.data.repository.AdminConnection
import com.example.WGuard.data.repository.AdminConnectionsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AdminConnectionsViewModel : ViewModel() {

    private val repository =
        AdminConnectionsRepository()

    private val _connections =
        MutableStateFlow<List<AdminConnection>>(
            emptyList()
        )

    val connections:
            StateFlow<List<AdminConnection>> =
        _connections.asStateFlow()


    private val _isLoading =
        MutableStateFlow(false)

    val isLoading:
            StateFlow<Boolean> =
        _isLoading.asStateFlow()


    private val _errorMessage =
        MutableStateFlow<String?>(null)

    val errorMessage:
            StateFlow<String?> =
        _errorMessage.asStateFlow()


    private val _removeSuccess =
        MutableStateFlow(false)

    val removeSuccess:
            StateFlow<Boolean> =
        _removeSuccess.asStateFlow()


    fun loadConnections() {

        viewModelScope.launch {

            _isLoading.value = true
            _errorMessage.value = null

            val result =
                repository.getAllConnections()

            result
                .onSuccess { list ->

                    _connections.value = list
                }
                .onFailure { exception ->

                    _errorMessage.value =
                        exception.message
                            ?: "Failed to load connections"
                }

            _isLoading.value = false
        }
    }

    fun removeConnection(
        connectionId: String
    ) {

        viewModelScope.launch {

            _isLoading.value = true
            _errorMessage.value = null
            _removeSuccess.value = false

            val result =
                repository.removeConnection(
                    connectionId
                )

            result
                .onSuccess {

                    _removeSuccess.value = true

                    val reloadResult =
                        repository.getAllConnections()

                    reloadResult
                        .onSuccess { list ->
                            _connections.value = list
                        }
                        .onFailure { exception ->
                            _errorMessage.value =
                                exception.message
                                    ?: "Failed to refresh connections"
                        }
                }
                .onFailure { exception ->

                    _errorMessage.value =
                        exception.message
                            ?: "Failed to remove connection"
                }

            _isLoading.value = false
        }
    }

    fun clearError() {

        _errorMessage.value = null
    }

    fun clearRemoveSuccess() {

        _removeSuccess.value = false
    }
}