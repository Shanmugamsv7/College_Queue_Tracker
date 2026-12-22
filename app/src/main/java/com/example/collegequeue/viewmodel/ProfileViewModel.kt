package com.example.collegequeue.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.collegequeue.data.model.UserProfile
import com.example.collegequeue.data.repository.QueueRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProfileViewModel(private val repository: QueueRepository) : ViewModel() {

    val userProfile: StateFlow<UserProfile?> = repository.getCurrentUser().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            _snackbarMessage.value = "Logged out successfully"
        }
    }

    fun resetData() {
        viewModelScope.launch {
            repository.resetAllData()
                .onSuccess {
                    _snackbarMessage.value = "Sample data reset successfully!"
                }
                .onFailure {
                    _snackbarMessage.value = "Reset failed: ${it.message}"
                }
        }
    }

    fun clearSnackbarMessage() {
        _snackbarMessage.value = null
    }

    class Factory(private val repository: QueueRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ProfileViewModel(repository) as T
        }
    }
}
