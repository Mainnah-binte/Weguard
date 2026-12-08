package com.example.WGuard.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.WGuard.data.model.Connection
import com.example.WGuard.data.repository.ConnectionRepository
import com.example.WGuard.data.repository.TrustedContact
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ConnectionViewModel : ViewModel() {

    private val repository =
        ConnectionRepository()

    private val _trustedContacts =
        MutableStateFlow<List<TrustedContact>>(emptyList())

    val trustedContacts: StateFlow<List<TrustedContact>> =
        _trustedContacts

    private val _connectedPeople =
        MutableStateFlow<List<TrustedContact>>(emptyList())

    val connectedPeople: StateFlow<List<TrustedContact>> =
        _connectedPeople

    private val _sosContacts =
        MutableStateFlow<List<TrustedContact>>(emptyList())

    val sosContacts: StateFlow<List<TrustedContact>> =
        _sosContacts

    private val _pendingRequests =
        MutableStateFlow<List<TrustedContact>>(emptyList())

    val pendingRequests: StateFlow<List<TrustedContact>> =
        _pendingRequests

    private val _isLoading =
        MutableStateFlow(false)

    val isLoading: StateFlow<Boolean> =
        _isLoading

    private val _errorMessage =
        MutableStateFlow<String?>(null)

    val errorMessage: StateFlow<String?> =
        _errorMessage

    private val _connectionAdded =
        MutableStateFlow(false)

    val connectionAdded: StateFlow<Boolean> =
        _connectionAdded

    private val _primaryEmergencyContact =
        MutableStateFlow<TrustedContact?>(null)

    val primaryEmergencyContact:
            StateFlow<TrustedContact?> =
        _primaryEmergencyContact

    fun addTrustedContact(
        email: String,
        relationship: String
    ) {

        viewModelScope.launch {

            try {

                _isLoading.value = true
                _errorMessage.value = null
                _connectionAdded.value = false

                val userId =
                    repository.findUserByEmail(email)

                if (userId == null) {

                    _errorMessage.value =
                        "No user found with this email"

                    return@launch
                }

                repository.addTrustedContact(
                    contactUserId = userId,
                    relationship = relationship
                )

                _connectionAdded.value = true

            } catch (e: Exception) {

                _errorMessage.value =
                    e.message
                        ?: "Failed to add trusted contact"

            } finally {

                _isLoading.value = false
            }
        }
    }

    fun loadTrustedContacts() {

        viewModelScope.launch {

            try {

                _isLoading.value = true
                _errorMessage.value = null

                _trustedContacts.value =
                    repository.getTrustedContacts()

                _primaryEmergencyContact.value =
                    repository.getPrimaryEmergencyContact()

            } catch (e: Exception) {

                _errorMessage.value =
                    e.message
                        ?: "Failed to load trusted contacts"

            } finally {

                _isLoading.value = false
            }
        }
    }

    fun loadConnectedPeople() {

        viewModelScope.launch {

            try {

                _isLoading.value = true
                _errorMessage.value = null

                _connectedPeople.value =
                    repository.getConnectedPeople()

            } catch (e: Exception) {

                _errorMessage.value =
                    e.message
                        ?: "Failed to load connected people"

            } finally {

                _isLoading.value = false
            }
        }
    }

    fun loadPendingRequests() {

        viewModelScope.launch {

            try {

                _isLoading.value = true
                _errorMessage.value = null

                _pendingRequests.value =
                    repository.getPendingRequests()

            } catch (e: Exception) {

                _errorMessage.value =
                    e.message
                        ?: "Failed to load pending requests"

            } finally {

                _isLoading.value = false
            }
        }
    }

    fun loadSOSContacts() {

        viewModelScope.launch {

            try {

                _isLoading.value = true
                _errorMessage.value = null

                _sosContacts.value =
                    repository.getSOSContacts()

            } catch (e: Exception) {

                _errorMessage.value =
                    e.message
                        ?: "Failed to load SOS contacts"

            } finally {

                _isLoading.value = false
            }
        }
    }

    fun loadPrimaryEmergencyContact() {

        viewModelScope.launch {

            try {

                _errorMessage.value = null

                _primaryEmergencyContact.value =
                    repository.getPrimaryEmergencyContact()

            } catch (e: Exception) {

                _errorMessage.value =
                    e.message
                        ?: "Failed to load primary emergency contact"
            }
        }
    }

    fun setPrimaryEmergencyContact(
        connectionId: String
    ) {

        viewModelScope.launch {

            try {

                _isLoading.value = true
                _errorMessage.value = null

                repository.setPrimaryEmergencyContact(
                    connectionId
                )

                _trustedContacts.value =
                    repository.getTrustedContacts()

                _primaryEmergencyContact.value =
                    repository.getPrimaryEmergencyContact()

                _sosContacts.value =
                    repository.getSOSContacts()

            } catch (e: Exception) {

                _errorMessage.value =
                    e.message
                        ?: "Failed to set primary emergency contact"

            } finally {

                _isLoading.value = false
            }
        }
    }

    fun removePrimaryEmergencyContact(
        connectionId: String
    ) {

        viewModelScope.launch {

            try {

                _isLoading.value = true
                _errorMessage.value = null

                repository.removePrimaryEmergencyContact(
                    connectionId
                )

                _trustedContacts.value =
                    repository.getTrustedContacts()

                _primaryEmergencyContact.value =
                    null

            } catch (e: Exception) {

                _errorMessage.value =
                    e.message
                        ?: "Failed to remove primary emergency contact"

            } finally {

                _isLoading.value = false
            }
        }
    }

    fun acceptConnection(
        connectionId: String
    ) {

        viewModelScope.launch {

            try {

                _isLoading.value = true
                _errorMessage.value = null

                repository.acceptConnection(
                    connectionId
                )

                loadConnectedPeople()

            } catch (e: Exception) {

                _errorMessage.value =
                    e.message
                        ?: "Failed to accept connection"

            } finally {

                _isLoading.value = false
            }
        }
    }

    fun rejectConnection(
        connectionId: String
    ) {

        viewModelScope.launch {

            try {

                _isLoading.value = true
                _errorMessage.value = null

                repository.rejectConnection(
                    connectionId
                )

                loadConnectedPeople()

            } catch (e: Exception) {

                _errorMessage.value =
                    e.message
                        ?: "Failed to reject connection"

            } finally {

                _isLoading.value = false
            }
        }
    }
    fun removeConnection(
        connectionId: String
    ) {

        viewModelScope.launch {

            try {

                _isLoading.value = true
                _errorMessage.value = null

                repository.removeConnection(
                    connectionId
                )

                loadTrustedContacts()
                loadConnectedPeople()

            } catch (e: Exception) {

                _errorMessage.value =
                    e.message
                        ?: "Failed to remove connection"

            } finally {

                _isLoading.value = false
            }
        }
    }

    fun updatePermissions(
        connectionId: String,
        canViewLocation: Boolean,
        canViewJourney: Boolean,
        receiveSOS: Boolean,
        receiveSafetyAlert: Boolean
    ) {

        viewModelScope.launch {

            try {

                _isLoading.value = true
                _errorMessage.value = null

                repository.updatePermissions(
                    connectionId = connectionId,
                    canViewLocation = canViewLocation,
                    canViewJourney = canViewJourney,
                    receiveSOS = receiveSOS,
                    receiveSafetyAlert = receiveSafetyAlert
                )
                _trustedContacts.value =
                    repository.getTrustedContacts()

                _connectedPeople.value =
                    repository.getConnectedPeople()

                _sosContacts.value =
                    repository.getSOSContacts()

            } catch (e: Exception) {

                _errorMessage.value =
                    e.message
                        ?: "Failed to update permissions"

            } finally {

                _isLoading.value = false
            }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun clearConnectionAdded() {
        _connectionAdded.value = false
    }
}