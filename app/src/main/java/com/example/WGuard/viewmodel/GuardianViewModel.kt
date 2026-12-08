package com.example.WGuard.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.WGuard.data.repository.GuardianRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class GuardianViewModel : ViewModel() {
    private val repository = GuardianRepository()
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> =
        _isLoading.asStateFlow()

    private val _errorMessage =
        MutableStateFlow<String?>(null)

    val errorMessage: StateFlow<String?> =
        _errorMessage.asStateFlow()

    private val _guardianAdded =
        MutableStateFlow(false)

    val guardianAdded: StateFlow<Boolean> =
        _guardianAdded.asStateFlow()

    private val _guardians =
        MutableStateFlow<List<Map<String, String>>>(
            emptyList()
        )

    val guardians: StateFlow<List<Map<String, String>>> =
        _guardians.asStateFlow()

    private val _peopleIAmGuardianFor =
        MutableStateFlow<List<Map<String, String>>>(
            emptyList()
        )

    val peopleIAmGuardianFor:
            StateFlow<List<Map<String, String>>> =
        _peopleIAmGuardianFor.asStateFlow()


    fun addGuardian(
        name: String,
        email: String
    ) {

        viewModelScope.launch {

            _isLoading.value = true
            _errorMessage.value = null
            _guardianAdded.value = false

            val result =
                repository.addGuardian(
                    name = name,
                    email = email
                )

            result
                .onSuccess {

                    _guardianAdded.value = true


                    loadGuardians()
                }
                .onFailure { exception ->

                    _errorMessage.value =
                        exception.message
                            ?: "Failed to add guardian"
                }

            _isLoading.value = false
        }
    }

    fun loadGuardians() {

        viewModelScope.launch {

            _isLoading.value = true

            val result =
                repository.getGuardians()

            result
                .onSuccess { guardianList ->

                    _guardians.value =
                        guardianList
                }
                .onFailure { exception ->

                    _errorMessage.value =
                        exception.message
                            ?: "Failed to load guardians"
                }

            _isLoading.value = false
        }
    }

    fun removeGuardian(
        email: String
    ) {

        viewModelScope.launch {

            _isLoading.value = true
            _errorMessage.value = null

            val result =
                repository.removeGuardian(email)

            result
                .onSuccess {

                    loadGuardians()
                }
                .onFailure { exception ->

                    _errorMessage.value =
                        exception.message
                            ?: "Failed to remove guardian"
                }

            _isLoading.value = false
        }
    }

    fun loadPeopleIAmGuardianFor() {

        viewModelScope.launch {

            _isLoading.value = true

            val result =
                repository.getPeopleIAmGuardianFor()

            result
                .onSuccess { people ->

                    _peopleIAmGuardianFor.value =
                        people
                }
                .onFailure { exception ->

                    _errorMessage.value =
                        exception.message
                            ?: "Failed to load users"
                }

            _isLoading.value = false
        }
    }

    fun clearError() {

        _errorMessage.value = null
    }

    fun clearGuardianAdded() {

        _guardianAdded.value = false
    }
}