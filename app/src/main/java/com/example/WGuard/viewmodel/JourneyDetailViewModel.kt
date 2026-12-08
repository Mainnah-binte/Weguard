package com.example.WGuard.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.WGuard.data.repository.JourneyDetailData
import com.example.WGuard.data.repository.JourneyDetailRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class JourneyDetailViewModel : ViewModel() {

    private val repository =
        JourneyDetailRepository()

    private val _journey =
        MutableStateFlow<JourneyDetailData?>(null)

    val journey:
            StateFlow<JourneyDetailData?> =
        _journey.asStateFlow()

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


    fun loadJourney(
        journeyId: String
    ) {

        if (journeyId.isBlank()) {

            _errorMessage.value =
                "Invalid journey ID"

            return
        }


        viewModelScope.launch {

            _isLoading.value = true

            _errorMessage.value = null

            val result =
                repository.getJourneyById(
                    journeyId
                )


            result.onSuccess { journey ->

                _journey.value =
                    journey
            }


            result.onFailure { exception ->

                _journey.value =
                    null

                _errorMessage.value =
                    exception.message
                        ?: "Failed to load journey"
            }


            _isLoading.value = false
        }
    }

    fun refreshJourney(
        journeyId: String
    ) {

        loadJourney(
            journeyId
        )
    }

    fun clearError() {

        _errorMessage.value =
            null
    }
}