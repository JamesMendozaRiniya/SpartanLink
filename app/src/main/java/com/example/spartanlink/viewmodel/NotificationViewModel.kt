package com.example.spartanlink.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spartanlink.data.NotificationRepository
import com.example.spartanlink.data.model.Notification
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class NotificationViewModel(
    private val repository: NotificationRepository = NotificationRepository()
) : ViewModel() {

    private val _notifications = MutableStateFlow<List<Notification>>(emptyList())
    val notifications: StateFlow<List<Notification>> = _notifications.asStateFlow()

    private val _unreadCount = MutableStateFlow(0)
    val unreadCount: StateFlow<Int> = _unreadCount.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        observeNotifications()
        observeUnreadCount()
    }

    private fun observeNotifications() {
        viewModelScope.launch {
            try {
                repository.observeNotifications().collect { notificationList ->
                    _notifications.value = notificationList
                    _isLoading.value = false
                    _errorMessage.value = null
                }
            } catch (e: Exception) {
                _isLoading.value = false
                _errorMessage.value =
                    e.localizedMessage ?: "Could not load notifications."
            }
        }
    }

    private fun observeUnreadCount() {
        viewModelScope.launch {
            try {
                repository.observeUnreadCount().collect { count ->
                    _unreadCount.value = count
                }
            } catch (e: Exception) {
                _errorMessage.value =
                    e.localizedMessage ?: "Could not load unread notification count."
            }
        }
    }

    fun markAsRead(notificationId: String) {
        viewModelScope.launch {
            try {
                repository.markAsRead(notificationId)
                _errorMessage.value = null
            } catch (e: Exception) {
                _errorMessage.value =
                    e.localizedMessage ?: "Could not mark notification as read."
            }
        }
    }

    fun markAllAsRead() {
        viewModelScope.launch {
            try {
                repository.markAllAsRead()
                _errorMessage.value = null
            } catch (e: Exception) {
                _errorMessage.value =
                    e.localizedMessage ?: "Could not mark notifications as read."
            }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }
}
