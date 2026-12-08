package com.example.WGuard.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.WGuard.data.model.SosAlert
import com.example.WGuard.data.repository.SosEmergencyResult
import com.example.WGuard.data.repository.SosRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class SosViewModel : ViewModel() {

    private val repository =
        SosRepository()

    private val _isLoading =
        MutableStateFlow(false)

    val isLoading: StateFlow<Boolean> =
        _isLoading

    private val _sosCreated =
        MutableStateFlow(false)

    val sosCreated: StateFlow<Boolean> =
        _sosCreated

    private val _errorMessage =
        MutableStateFlow<String?>(null)

    val errorMessage: StateFlow<String?> =
        _errorMessage

    private val _emergencyResult =
        MutableStateFlow<SosEmergencyResult?>(null)

    val emergencyResult:
            StateFlow<SosEmergencyResult?> =
        _emergencyResult

    private val _mySosAlerts =
        MutableStateFlow<List<SosAlert>>(
            emptyList()
        )

    val mySosAlerts:
            StateFlow<List<SosAlert>> =
        _mySosAlerts

    private val _receivedSosAlerts =
        MutableStateFlow<List<SosAlert>>(
            emptyList()
        )

    val receivedSosAlerts:
            StateFlow<List<SosAlert>> =
        _receivedSosAlerts

    private val _sosHistory =
        MutableStateFlow<List<SosAlert>>(
            emptyList()
        )

    val sosHistory:
            StateFlow<List<SosAlert>> =
        _sosHistory

    fun createSosAlert(
        latitude: Double,
        longitude: Double
    ) {

        viewModelScope.launch {

            try {

                _isLoading.value = true

                _sosCreated.value = false

                _errorMessage.value = null

                _emergencyResult.value = null


                val result =
                    repository.createSosAlert(
                        latitude = latitude,
                        longitude = longitude
                    )


                _emergencyResult.value =
                    result

                _sosCreated.value =
                    true

            } catch (e: Exception) {

                _errorMessage.value =
                    e.message
                        ?: "Failed to send SOS alert"

            } finally {

                _isLoading.value = false
            }
        }
    }

    fun loadMyActiveSosAlerts() {

        viewModelScope.launch {

            try {

                _isLoading.value = true

                _errorMessage.value = null

                _mySosAlerts.value =
                    repository
                        .getMyActiveSosAlerts()

            } catch (e: Exception) {

                _errorMessage.value =
                    e.message
                        ?: "Failed to load SOS alerts"

            } finally {

                _isLoading.value = false
            }
        }
    }

    fun loadReceivedSosAlerts() {

        viewModelScope.launch {

            try {

                _isLoading.value = true

                _errorMessage.value = null

                _receivedSosAlerts.value =
                    repository
                        .getReceivedSosAlerts()

            } catch (e: Exception) {

                _errorMessage.value =
                    e.message
                        ?: "Failed to load received SOS alerts"

            } finally {

                _isLoading.value = false
            }
        }
    }

    fun loadMySosHistory() {

        viewModelScope.launch {

            try {

                _isLoading.value = true

                _errorMessage.value = null

                _sosHistory.value =
                    repository
                        .getMySosHistory()

            } catch (e: Exception) {

                _errorMessage.value =
                    e.message
                        ?: "Failed to load SOS history"

            } finally {

                _isLoading.value = false
            }
        }
    }

    fun resolveSosAlert(
        alertId: String
    ) {

        viewModelScope.launch {

            try {

                _isLoading.value = true

                _errorMessage.value = null

                repository.resolveSosAlert(
                    alertId = alertId
                )

                _mySosAlerts.value =
                    repository
                        .getMyActiveSosAlerts()

            } catch (e: Exception) {

                _errorMessage.value =
                    e.message
                        ?: "Failed to resolve SOS alert"

            } finally {

                _isLoading.value = false
            }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun clearSosCreated() {
        _sosCreated.value = false
    }

    fun clearEmergencyResult() {
        _emergencyResult.value = null
    }
}