package com.example.WGuard.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.WGuard.data.model.Notification
import com.example.WGuard.data.repository.NotificationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class NotificationViewModel : ViewModel() {

    private val repository =
        NotificationRepository()

    private val _notifications =
        MutableStateFlow<List<Notification>>(
            emptyList()
        )

    val notifications:
            StateFlow<List<Notification>> =
        _notifications.asStateFlow()


    private val _unreadCount =
        MutableStateFlow(0)

    val unreadCount:
            StateFlow<Int> =
        _unreadCount.asStateFlow()


    private val _isLoading =
        MutableStateFlow(false)

    val isLoading:
            StateFlow<Boolean> =
        _isLoading.asStateFlow()

    private val _isOperating =
        MutableStateFlow(false)

    val isOperating:
            StateFlow<Boolean> =
        _isOperating.asStateFlow()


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

    private fun updateUnreadCount(
        list: List<Notification>
    ) {

        _unreadCount.value =
            list.count {
                !it.isRead
            }
    }

    fun loadNotifications() {

        viewModelScope.launch {

            _isLoading.value =
                true

            _errorMessage.value =
                null


            val result =
                repository.getMyNotifications()


            result.onSuccess { list ->

                _notifications.value =
                    list

                updateUnreadCount(
                    list
                )

            }.onFailure { exception ->

                _errorMessage.value =
                    exception.message
                        ?: "Failed to load notifications"
            }


            _isLoading.value =
                false
        }
    }

    fun markAsRead(
        notificationId: String
    ) {

        val currentList =
            _notifications.value


        val notification =
            currentList.find {
                it.id == notificationId
            }


        if (
            notification == null ||
            notification.isRead
        ) {
            return
        }


        viewModelScope.launch {

            _errorMessage.value =
                null

            _isOperating.value =
                true


            val result =
                repository.markAsRead(
                    notificationId
                )


            result.onSuccess {

                val updatedList =
                    _notifications.value.map { item ->

                        if (
                            item.id ==
                            notificationId
                        ) {

                            item.copy(
                                isRead = true
                            )

                        } else {

                            item
                        }
                    }


                _notifications.value =
                    updatedList


                updateUnreadCount(
                    updatedList
                )


                _operationSuccess.value =
                    true

            }.onFailure { exception ->

                _errorMessage.value =
                    exception.message
                        ?: "Failed to mark notification as read"
            }


            _isOperating.value =
                false
        }
    }

    fun markAllAsRead() {

        val currentList =
            _notifications.value


        if (
            currentList.none {
                !it.isRead
            }
        ) {
            return
        }


        viewModelScope.launch {

            _errorMessage.value =
                null

            _isOperating.value =
                true


            val result =
                repository.markAllAsRead()


            result.onSuccess {

                val updatedList =
                    _notifications.value.map {
                        it.copy(
                            isRead = true
                        )
                    }


                _notifications.value =
                    updatedList

                _unreadCount.value =
                    0

                _operationSuccess.value =
                    true

            }.onFailure { exception ->

                _errorMessage.value =
                    exception.message
                        ?: "Failed to mark notifications as read"
            }


            _isOperating.value =
                false
        }
    }

    fun deleteNotification(
        notificationId: String
    ) {

        val notification =
            _notifications.value.find {
                it.id == notificationId
            }


        if (notification == null) {
            return
        }


        viewModelScope.launch {

            _errorMessage.value =
                null

            _isOperating.value =
                true


            val result =
                repository.deleteNotification(
                    notificationId
                )


            result.onSuccess {

                val updatedList =
                    _notifications.value.filter {
                        it.id != notificationId
                    }


                _notifications.value =
                    updatedList


                updateUnreadCount(
                    updatedList
                )


                _operationSuccess.value =
                    true

            }.onFailure { exception ->

                _errorMessage.value =
                    exception.message
                        ?: "Failed to delete notification"
            }


            _isOperating.value =
                false
        }
    }

    fun getUnreadCount(): Int =
        _unreadCount.value

    fun clearError() {
        _errorMessage.value =
            null
    }

    fun clearOperationSuccess() {
        _operationSuccess.value =
            false
    }
}