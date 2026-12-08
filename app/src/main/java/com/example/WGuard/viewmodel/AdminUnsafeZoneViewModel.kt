package com.example.WGuard.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.WGuard.data.model.UnsafePlaceReport
import com.example.WGuard.data.repository.AdminUnsafeZone
import com.example.WGuard.data.repository.AdminUnsafeZoneRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AdminUnsafeZoneViewModel : ViewModel() {

    private val repository =
        AdminUnsafeZoneRepository()

    private val _zones =
        MutableStateFlow<List<AdminUnsafeZone>>(
            emptyList()
        )

    val zones: StateFlow<List<AdminUnsafeZone>> =
        _zones.asStateFlow()


    private val _pendingReports =
        MutableStateFlow<List<UnsafePlaceReport>>(
            emptyList()
        )

    val pendingReports:
            StateFlow<List<UnsafePlaceReport>> =
        _pendingReports.asStateFlow()


    private val _isLoading =
        MutableStateFlow(false)

    val isLoading: StateFlow<Boolean> =
        _isLoading.asStateFlow()


    private val _isReportLoading =
        MutableStateFlow(false)

    val isReportLoading: StateFlow<Boolean> =
        _isReportLoading.asStateFlow()


    private val _errorMessage =
        MutableStateFlow<String?>(null)

    val errorMessage:
            StateFlow<String?> =
        _errorMessage.asStateFlow()


    private val _operationSuccess =
        MutableStateFlow(false)

    val operationSuccess:
            StateFlow<Boolean> =
        _operationSuccess.asStateFlow()


    fun loadZones() {

        viewModelScope.launch {

            _isLoading.value = true
            _errorMessage.value = null

            val result =
                repository.getAllUnsafeZones()

            result
                .onSuccess { zoneList ->

                    _zones.value =
                        zoneList
                }

                .onFailure { exception ->

                    _errorMessage.value =
                        exception.message
                            ?: "Failed to load unsafe zones"
                }

            _isLoading.value = false
        }
    }

    fun loadPendingReports() {

        viewModelScope.launch {

            _isReportLoading.value = true
            _errorMessage.value = null

            val result =
                repository.getPendingReports()

            result
                .onSuccess { reportList ->

                    _pendingReports.value =
                        reportList
                }

                .onFailure { exception ->

                    _errorMessage.value =
                        exception.message
                            ?: "Failed to load pending reports"
                }

            _isReportLoading.value = false
        }
    }

    fun loadAll() {

        loadZones()
        loadPendingReports()
    }

    fun addZone(
        name: String,
        description: String,
        latitude: Double,
        longitude: Double
    ) {

        viewModelScope.launch {

            _isLoading.value = true
            _errorMessage.value = null
            _operationSuccess.value = false

            val result =
                repository.addUnsafeZone(
                    name = name,
                    description = description,
                    latitude = latitude,
                    longitude = longitude
                )

            result
                .onSuccess {

                    _operationSuccess.value =
                        true

                    loadZones()
                }

                .onFailure { exception ->

                    _errorMessage.value =
                        exception.message
                            ?: "Failed to add unsafe zone"
                }

            _isLoading.value = false
        }
    }

    fun updateZone(
        zoneId: String,
        name: String,
        description: String,
        latitude: Double,
        longitude: Double
    ) {

        viewModelScope.launch {

            _isLoading.value = true
            _errorMessage.value = null
            _operationSuccess.value = false

            val result =
                repository.updateUnsafeZone(
                    zoneId = zoneId,
                    name = name,
                    description = description,
                    latitude = latitude,
                    longitude = longitude
                )

            result
                .onSuccess {

                    _operationSuccess.value =
                        true

                    loadZones()
                }

                .onFailure { exception ->

                    _errorMessage.value =
                        exception.message
                            ?: "Failed to update unsafe zone"
                }

            _isLoading.value = false
        }
    }

    fun deleteZone(
        zoneId: String
    ) {

        viewModelScope.launch {

            _isLoading.value = true
            _errorMessage.value = null
            _operationSuccess.value = false

            val result =
                repository.deleteUnsafeZone(
                    zoneId
                )

            result
                .onSuccess {

                    _operationSuccess.value =
                        true

                    loadZones()
                }

                .onFailure { exception ->

                    _errorMessage.value =
                        exception.message
                            ?: "Failed to delete unsafe zone"
                }

            _isLoading.value = false
        }
    }

    fun approveReport(
        reportId: String
    ) {

        viewModelScope.launch {

            _isReportLoading.value = true
            _errorMessage.value = null
            _operationSuccess.value = false

            val result =
                repository.approveReport(
                    reportId
                )

            result
                .onSuccess {

                    _operationSuccess.value =
                        true

                    // Refresh both lists
                    loadZones()
                    loadPendingReports()
                }

                .onFailure { exception ->

                    _errorMessage.value =
                        exception.message
                            ?: "Failed to approve report"
                }

            _isReportLoading.value = false
        }
    }

    fun rejectReport(
        reportId: String
    ) {

        viewModelScope.launch {

            _isReportLoading.value = true
            _errorMessage.value = null
            _operationSuccess.value = false

            val result =
                repository.rejectReport(
                    reportId
                )

            result
                .onSuccess {

                    _operationSuccess.value =
                        true

                    loadPendingReports()
                }

                .onFailure { exception ->

                    _errorMessage.value =
                        exception.message
                            ?: "Failed to reject report"
                }

            _isReportLoading.value = false
        }
    }


    fun clearError() {

        _errorMessage.value = null
    }

    fun clearOperationSuccess() {

        _operationSuccess.value = false
    }
}