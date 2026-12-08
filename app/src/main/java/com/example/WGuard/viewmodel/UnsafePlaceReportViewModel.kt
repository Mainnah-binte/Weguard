package com.example.WGuard.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.WGuard.data.model.UnsafePlaceReport
import com.example.WGuard.data.repository.UnsafePlaceReportRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class UnsafePlaceReportViewModel : ViewModel() {

    private val repository =
        UnsafePlaceReportRepository()

    private val _isLoading =
        MutableStateFlow(false)

    val isLoading: StateFlow<Boolean> =
        _isLoading.asStateFlow()

    private val _isSubmitting =
        MutableStateFlow(false)

    val isSubmitting: StateFlow<Boolean> =
        _isSubmitting.asStateFlow()

    private val _reports =
        MutableStateFlow<List<UnsafePlaceReport>>(emptyList())

    val reports: StateFlow<List<UnsafePlaceReport>> =
        _reports.asStateFlow()

    private val _reportSubmitted =
        MutableStateFlow(false)

    val reportSubmitted: StateFlow<Boolean> =
        _reportSubmitted.asStateFlow()

    private val _errorMessage =
        MutableStateFlow<String?>(null)

    val errorMessage: StateFlow<String?> =
        _errorMessage.asStateFlow()

    fun submitReport(
        placeName: String,
        description: String,
        latitude: Double,
        longitude: Double
    ) {

        viewModelScope.launch {

            _isSubmitting.value = true
            _errorMessage.value = null
            _reportSubmitted.value = false

            val result =
                repository.submitReport(
                    placeName = placeName,
                    description = description,
                    latitude = latitude,
                    longitude = longitude
                )

            result
                .onSuccess {
                    _reportSubmitted.value = true
                }
                .onFailure { exception ->
                    _errorMessage.value =
                        exception.message
                            ?: "Failed to submit report"
                }

            _isSubmitting.value = false
        }
    }

    fun loadMyReports() {

        viewModelScope.launch {

            _isLoading.value = true
            _errorMessage.value = null

            val result =
                repository.getMyReports()

            result
                .onSuccess { reportList ->
                    _reports.value = reportList
                }
                .onFailure { exception ->
                    _errorMessage.value =
                        exception.message
                            ?: "Failed to load reports"
                }

            _isLoading.value = false
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun clearSubmitted() {
        _reportSubmitted.value = false
    }
}