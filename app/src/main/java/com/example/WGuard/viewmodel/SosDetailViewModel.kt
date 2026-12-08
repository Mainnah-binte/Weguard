package com.example.WGuard.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.WGuard.data.model.SosAlert
import com.example.WGuard.data.repository.SosRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SosDetailViewModel : ViewModel() {

    private val repository =
        SosRepository()

    private val _sosAlert =
        MutableStateFlow<SosAlert?>(null)

    val sosAlert: StateFlow<SosAlert?> =
        _sosAlert.asStateFlow()


    private val _isLoading =
        MutableStateFlow(false)

    val isLoading: StateFlow<Boolean> =
        _isLoading.asStateFlow()


    private val _isResolving =
        MutableStateFlow(false)

    val isResolving: StateFlow<Boolean> =
        _isResolving.asStateFlow()


    private val _errorMessage =
        MutableStateFlow<String?>(null)

    val errorMessage: StateFlow<String?> =
        _errorMessage.asStateFlow()


    private val _resolveSuccess =
        MutableStateFlow(false)

    val resolveSuccess: StateFlow<Boolean> =
        _resolveSuccess.asStateFlow()


    fun loadSosAlert(
        alertId: String
    ) {

        if (alertId.isBlank()) {

            _errorMessage.value =
                "Invalid SOS alert"

            return
        }


        viewModelScope.launch {

            _isLoading.value = true

            _errorMessage.value = null

            try {

                val alert =
                    repository.getSosAlertById(
                        alertId
                    )


                if (alert == null) {

                    _errorMessage.value =
                        "SOS alert not found"

                    _sosAlert.value =
                        null

                } else {

                    _sosAlert.value =
                        alert
                }

            } catch (e: Exception) {

                _errorMessage.value =
                    e.message
                        ?: "Failed to load SOS alert"

                _sosAlert.value =
                    null

            } finally {

                _isLoading.value =
                    false
            }
        }
    }

    fun resolveSos(
        alertId: String
    ) {

        if (alertId.isBlank()) {
            return
        }


        viewModelScope.launch {

            _isResolving.value =
                true

            _errorMessage.value =
                null

            _resolveSuccess.value =
                false


            try {

                repository.resolveSosAlert(
                    alertId
                )


                val currentAlert =
                    _sosAlert.value


                if (currentAlert != null) {

                    _sosAlert.value =
                        currentAlert.copy(
                            status = "resolved"
                        )
                }


                _resolveSuccess.value =
                    true

            } catch (e: Exception) {

                _errorMessage.value =
                    e.message
                        ?: "Failed to resolve SOS alert"

            } finally {

                _isResolving.value =
                    false
            }
        }
    }

    fun clearError() {

        _errorMessage.value =
            null
    }

    fun clearResolveSuccess() {

        _resolveSuccess.value =
            false
    }
}