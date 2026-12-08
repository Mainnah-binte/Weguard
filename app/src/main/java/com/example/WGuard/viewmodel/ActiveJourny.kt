package com.example.WGuard.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.WGuard.data.model.Journey
import com.example.WGuard.data.repository.JourneyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ActiveJourneyViewModel : ViewModel() {

    private val repository =
        JourneyRepository()

    private val _activeJourney =
        MutableStateFlow<Journey?>(null)

    val activeJourney: StateFlow<Journey?> =
        _activeJourney

    private val _isLoading =
        MutableStateFlow(false)

    val isLoading: StateFlow<Boolean> =
        _isLoading

    private val _errorMessage =
        MutableStateFlow<String?>(null)

    val errorMessage: StateFlow<String?> =
        _errorMessage

    private val _journeyId =
        MutableStateFlow<String?>(null)

    val journeyId: StateFlow<String?> =
        _journeyId

    fun loadActiveJourney() {

        viewModelScope.launch {

            try {

                _isLoading.value =
                    true

                _errorMessage.value =
                    null

                val journey =
                    repository.getActiveJourney()

                _activeJourney.value =
                    journey

                _journeyId.value =
                    journey?.id

            } catch (e: Exception) {

                _errorMessage.value =
                    e.message
                        ?: "Failed to load journey"

            } finally {

                _isLoading.value =
                    false
            }
        }
    }

    fun startJourney(
        fromLocation: String,
        fromLatitude: Double?,
        fromLongitude: Double?,
        destination: String,
        startTime: Long,
        expectedArrivalTime: Long
    ) {

        viewModelScope.launch {

            try {

                _isLoading.value =
                    true

                _errorMessage.value =
                    null

                val createdJourneyId =
                    repository.startJourney(
                        fromLocation =
                            fromLocation,
                        fromLatitude =
                            fromLatitude,
                        fromLongitude =
                            fromLongitude,
                        destination =
                            destination,
                        startTime =
                            startTime,
                        expectedArrivalTime =
                            expectedArrivalTime
                    )

                _journeyId.value =
                    createdJourneyId

                val journey =
                    repository.getJourneyById(
                        createdJourneyId
                    )

                _activeJourney.value =
                    journey

            } catch (e: Exception) {

                _errorMessage.value =
                    e.message
                        ?: "Failed to start journey"

            } finally {

                _isLoading.value =
                    false
            }
        }
    }

    fun markOverdue(
        journeyId: String,
        gracePeriodEndTime: Long,
        onCompleted:
        ((Boolean) -> Unit)? = null
    ) {

        viewModelScope.launch {

            try {

                val updated =
                    repository.updateGracePeriod(
                        journeyId =
                            journeyId,
                        gracePeriodEndTime =
                            gracePeriodEndTime
                    )

                _activeJourney.value =
                    repository.getJourneyById(
                        journeyId
                    )

                onCompleted?.invoke(
                    updated
                )

            } catch (e: Exception) {

                _errorMessage.value =
                    e.message
                        ?: "Failed to update journey"

                onCompleted?.invoke(false)
            }
        }
    }

    fun extendJourney(
        journeyId: String,
        newExpectedArrivalTime: Long
    ) {

        viewModelScope.launch {

            try {

                _isLoading.value =
                    true

                _errorMessage.value =
                    null

                repository.extendJourney(
                    journeyId =
                        journeyId,
                    newExpectedArrivalTime =
                        newExpectedArrivalTime
                )

                _activeJourney.value =
                    repository.getJourneyById(
                        journeyId
                    )

                _journeyId.value =
                    journeyId

            } catch (e: Exception) {

                _errorMessage.value =
                    e.message
                        ?: "Failed to extend journey"

            } finally {

                _isLoading.value =
                    false
            }
        }
    }

    fun sendNeedHelp(
        journeyId: String,
        onCompleted:
        ((Boolean) -> Unit)? = null
    ) {

        viewModelScope.launch {

            try {

                _isLoading.value =
                    true

                _errorMessage.value =
                    null

                repository.sendNeedHelpNotification(
                    journeyId =
                        journeyId
                )

                onCompleted?.invoke(true)

            } catch (e: Exception) {

                _errorMessage.value =
                    e.message
                        ?: "Failed to send help request"

                onCompleted?.invoke(false)

            } finally {

                _isLoading.value =
                    false
            }
        }
    }

    fun completeJourney(
        journeyId: String
    ) {

        viewModelScope.launch {

            try {

                _isLoading.value =
                    true

                _errorMessage.value =
                    null

                repository.completeJourney(
                    journeyId
                )

                _activeJourney.value =
                    null

                _journeyId.value =
                    null

            } catch (e: Exception) {

                _errorMessage.value =
                    e.message
                        ?: "Failed to end journey"

            } finally {

                _isLoading.value =
                    false
            }
        }
    }

    fun clearError() {

        _errorMessage.value =
            null
    }
}