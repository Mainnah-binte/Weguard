package com.example.WGuard.viewmodel

import android.Manifest
import android.app.Application
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.WGuard.data.location.LiveLocationTracker
import com.example.WGuard.data.model.LiveLocation
import com.example.WGuard.data.repository.LiveLocationRepository
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class LiveLocationViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository =
        LiveLocationRepository()

    private val fusedLocationClient =
        LocationServices.getFusedLocationProviderClient(
            application
        )

    private val locationTracker =
        LiveLocationTracker(
            context = application,
            fusedLocationClient = fusedLocationClient
        )

    private val _isSharing =
        MutableStateFlow(false)

    val isSharing: StateFlow<Boolean> =
        _isSharing.asStateFlow()


    private val _isLoading =
        MutableStateFlow(false)

    val isLoading: StateFlow<Boolean> =
        _isLoading.asStateFlow()


    private val _liveLocation =
        MutableStateFlow<LiveLocation?>(null)

    val liveLocation: StateFlow<LiveLocation?> =
        _liveLocation.asStateFlow()


    private val _errorMessage =
        MutableStateFlow<String?>(null)

    val errorMessage: StateFlow<String?> =
        _errorMessage.asStateFlow()


    private var locationListener:
            ListenerRegistration? = null


    fun startSharing(
        receiverIds: Set<String>
    ) {

        if (receiverIds.isEmpty()) {

            _errorMessage.value =
                "Please select at least one contact"

            return
        }

        viewModelScope.launch {

            _isLoading.value = true
            _errorMessage.value = null

            try {

                val context =
                    getApplication<Application>()

                val fineLocation =
                    ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.ACCESS_FINE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED

                val coarseLocation =
                    ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED

                if (!fineLocation && !coarseLocation) {

                    _errorMessage.value =
                        "Location permission is required"

                    _isLoading.value = false

                    return@launch
                }

                var location =
                    fusedLocationClient
                        .getCurrentLocation(
                            Priority.PRIORITY_HIGH_ACCURACY,
                            null
                        )
                        .await()

                if (location == null) {

                    location =
                        fusedLocationClient
                            .lastLocation
                            .await()
                }

                if (location == null) {

                    _errorMessage.value =
                        "Unable to get your current location"

                    _isLoading.value = false

                    return@launch
                }

                val result =
                    repository.startSharing(
                        latitude = location.latitude,
                        longitude = location.longitude,
                        accuracy = location.accuracy,
                        receiverIds = receiverIds
                    )

                result
                    .onSuccess {

                        _isSharing.value = true

                        _liveLocation.value =
                            LiveLocation(
                                userId = "",
                                userName = "",
                                latitude = location.latitude,
                                longitude = location.longitude,
                                accuracy = location.accuracy,
                                isSharing = true,
                                updatedAt =
                                    System.currentTimeMillis()
                            )
                        startLocationTracking()
                    }

                    .onFailure { exception ->

                        _errorMessage.value =
                            exception.message
                                ?: "Unable to start sharing"
                    }

            } catch (e: SecurityException) {

                _errorMessage.value =
                    "Location permission is required"

            } catch (e: Exception) {

                _errorMessage.value =
                    e.message
                        ?: "Unable to start live location sharing"
            }

            _isLoading.value = false
        }
    }

    private fun startLocationTracking() {

        locationTracker.startTracking(

            onLocationUpdate = {
                    latitude,
                    longitude,
                    accuracy ->

                updateLocation(
                    latitude = latitude,
                    longitude = longitude,
                    accuracy = accuracy
                )
            }
        )
    }

    private fun updateLocation(
        latitude: Double,
        longitude: Double,
        accuracy: Float
    ) {

        if (!_isSharing.value) {
            return
        }

        viewModelScope.launch {

            val result =
                repository.updateLocation(
                    latitude = latitude,
                    longitude = longitude,
                    accuracy = accuracy
                )

            result.onSuccess {

                val oldLocation =
                    _liveLocation.value

                _liveLocation.value =
                    LiveLocation(
                        userId =
                            oldLocation?.userId ?: "",

                        userName =
                            oldLocation?.userName ?: "",

                        latitude = latitude,
                        longitude = longitude,
                        accuracy = accuracy,

                        isSharing = true,

                        updatedAt =
                            System.currentTimeMillis()
                    )
            }
        }
    }

    fun stopSharing() {

        viewModelScope.launch {

            _isLoading.value = true
            _errorMessage.value = null
            locationTracker.stopTracking()

            val result =
                repository.stopSharing()

            result
                .onSuccess {

                    _isSharing.value = false

                    _liveLocation.value =
                        _liveLocation.value?.copy(
                            isSharing = false
                        )
                }

                .onFailure { exception ->

                    _errorMessage.value =
                        exception.message
                            ?: "Unable to stop sharing"
                }

            _isLoading.value = false
        }
    }

    fun loadLiveLocation(
        userId: String
    ) {

        viewModelScope.launch {

            _isLoading.value = true
            _errorMessage.value = null

            val result =
                repository.getLiveLocation(userId)

            result
                .onSuccess { location ->

                    _liveLocation.value =
                        location
                }

                .onFailure { exception ->

                    _errorMessage.value =
                        exception.message
                            ?: "Unable to load live location"
                }

            _isLoading.value = false
        }
    }

    fun observeLiveLocation(
        userId: String
    ) {
        stopObserving()

        _isLoading.value = true
        _errorMessage.value = null

        locationListener =
            repository.observeLiveLocation(

                userId = userId,

                onLocationChanged = { location ->

                    _liveLocation.value =
                        location

                    _isLoading.value = false
                },

                onError = { exception ->

                    _isLoading.value = false

                    _errorMessage.value =
                        exception.message
                            ?: "Unable to observe live location"
                }
            )
    }

    fun stopObserving() {

        locationListener?.remove()

        locationListener = null
    }

    fun clearError() {

        _errorMessage.value = null
    }

    override fun onCleared() {
        locationListener?.remove()
        locationListener = null
        locationTracker.stopTracking()
        super.onCleared()
    }
}