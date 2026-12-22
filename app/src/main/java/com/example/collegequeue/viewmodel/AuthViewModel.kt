package com.example.collegequeue.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.collegequeue.data.repository.QueueRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(private val repository: QueueRepository) : ViewModel() {

    var anonymousName = MutableStateFlow("Guest Student")
    var email = MutableStateFlow("")
    var emailName = MutableStateFlow("")

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _isSuccess = MutableStateFlow(false)
    val isSuccess: StateFlow<Boolean> = _isSuccess.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun loginAnonymous() {
        viewModelScope.launch {
            _isLoading.value = true
            repository.loginAnonymous(anonymousName.value.trim())
                .onSuccess {
                    _isLoading.value = false
                    _isSuccess.value = true
                }
                .onFailure {
                    _isLoading.value = false
                    _errorMessage.value = "Login failed: ${it.message}"
                }
        }
    }

    fun loginWithEmail() {
        viewModelScope.launch {
            val userEmail = email.value.trim()
            val userName = emailName.value.trim()

            if (userEmail.isBlank() || !userEmail.contains("@")) {
                _errorMessage.value = "Please enter a valid email address."
                return@launch
            }

            _isLoading.value = true
            repository.loginWithEmail(userEmail, userName)
                .onSuccess {
                    _isLoading.value = false
                    _isSuccess.value = true
                }
                .onFailure {
                    _isLoading.value = false
                    _errorMessage.value = "Login failed: ${it.message}"
                }
        }
    }

    fun clearErrorMessage() {
        _errorMessage.value = null
    }

    class Factory(private val repository: QueueRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AuthViewModel(repository) as T
        }
    }
}
