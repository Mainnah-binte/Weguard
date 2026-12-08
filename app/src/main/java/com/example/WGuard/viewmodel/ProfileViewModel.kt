package com.example.WGuard.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.WGuard.data.repository.ProfileRepository
import com.example.WGuard.data.repository.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProfileViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository =
        ProfileRepository(
            application.applicationContext
        )

    private val _profile =
        MutableStateFlow<UserProfile?>(null)

    val profile: StateFlow<UserProfile?> =
        _profile.asStateFlow()

    private val _isLoading =
        MutableStateFlow(false)

    val isLoading: StateFlow<Boolean> =
        _isLoading.asStateFlow()

    private val _isSaving =
        MutableStateFlow(false)

    val isSaving: StateFlow<Boolean> =
        _isSaving.asStateFlow()

    private val _isSavingImage =
        MutableStateFlow(false)

    val isSavingImage: StateFlow<Boolean> =
        _isSavingImage.asStateFlow()

    private val _errorMessage =
        MutableStateFlow<String?>(null)

    val errorMessage: StateFlow<String?> =
        _errorMessage.asStateFlow()

    private val _updateSuccess =
        MutableStateFlow(false)

    val updateSuccess: StateFlow<Boolean> =
        _updateSuccess.asStateFlow()

    fun loadProfile() {

        viewModelScope.launch {

            _isLoading.value = true
            _errorMessage.value = null

            try {

                _profile.value =
                    repository.getProfile()

            } catch (e: Exception) {

                _errorMessage.value =
                    e.message
                        ?: "Failed to load profile."

            } finally {

                _isLoading.value = false
            }
        }
    }

    fun updateProfile(
        fullName: String,
        phone: String
    ) {

        if (fullName.trim().isBlank()) {

            _errorMessage.value =
                "Full name cannot be empty."

            return
        }

        viewModelScope.launch {

            _isSaving.value = true
            _errorMessage.value = null
            _updateSuccess.value = false

            try {

                repository.updateProfile(
                    fullName = fullName,
                    phone = phone
                )

                _profile.value =
                    _profile.value?.copy(
                        fullName = fullName.trim(),
                        phone = phone.trim()
                    )

                _updateSuccess.value = true

            } catch (e: Exception) {

                _errorMessage.value =
                    e.message
                        ?: "Failed to update profile."

            } finally {

                _isSaving.value = false
            }
        }
    }

    fun saveProfileImage(
        uri: Uri
    ) {

        viewModelScope.launch {

            _isSavingImage.value = true
            _errorMessage.value = null

            try {

                val imageUrl =
                    repository.saveProfileImage(uri)

                _profile.value =
                    _profile.value?.copy(
                        profileImageUrl = imageUrl
                    )

            } catch (e: Exception) {

                _errorMessage.value =
                    e.message
                        ?: "Failed to upload profile picture."

            } finally {

                _isSavingImage.value = false
            }
        }
    }

    fun removeProfileImage() {

        viewModelScope.launch {

            _isSavingImage.value = true
            _errorMessage.value = null

            try {

                repository.removeProfileImage()
                _profile.value =
                    _profile.value?.copy(
                        profileImageUrl = null
                    )

            } catch (e: Exception) {

                _errorMessage.value =
                    e.message
                        ?: "Failed to remove profile picture."

            } finally {

                _isSavingImage.value = false
            }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun clearUpdateSuccess() {
        _updateSuccess.value = false
    }
}