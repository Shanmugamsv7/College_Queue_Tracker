package com.example.collegequeue.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.collegequeue.data.model.Place
import com.example.collegequeue.data.repository.QueueRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class AddPlaceViewModel(private val repository: QueueRepository) : ViewModel() {

    var name = MutableStateFlow("")
    var category = MutableStateFlow("Food Court")
    var description = MutableStateFlow("")
    var averageServiceTime = MutableStateFlow("2")
    var openingTime = MutableStateFlow("08:00 AM")
    var closingTime = MutableStateFlow("06:00 PM")

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _isSuccess = MutableStateFlow(false)
    val isSuccess: StateFlow<Boolean> = _isSuccess.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun addPlace() {
        viewModelScope.launch {
            val placeName = name.value.trim()
            val placeCat = category.value.trim()
            val placeDesc = description.value.trim()
            val serviceTimeInt = averageServiceTime.value.toIntOrNull() ?: -1

            if (placeName.isBlank()) {
                _errorMessage.value = "Place name cannot be empty."
                return@launch
            }
            if (placeDesc.isBlank()) {
                _errorMessage.value = "Description cannot be empty."
                return@launch
            }
            if (serviceTimeInt <= 0) {
                _errorMessage.value = "Average service time must be a positive number."
                return@launch
            }

            if (repository.isPlaceNameExists(placeName)) {
                _errorMessage.value = "A place named '$placeName' already exists!"
                return@launch
            }

            _isLoading.value = true
            val newPlace = Place(
                id = "place_${UUID.randomUUID().toString().take(8)}",
                name = placeName,
                category = placeCat,
                description = placeDesc,
                averageServiceTime = serviceTimeInt,
                openingTime = openingTime.value.ifBlank { "08:00 AM" },
                closingTime = closingTime.value.ifBlank { "06:00 PM" },
                queueLength = 0,
                waitingTime = 0,
                countersOpen = 1,
                status = "Low",
                remarks = "New place added.",
                updatedBy = "Student",
                updatedAt = System.currentTimeMillis(),
                createdAt = System.currentTimeMillis()
            )

            repository.addPlace(newPlace)
                .onSuccess {
                    _isLoading.value = false
                    _isSuccess.value = true
                }
                .onFailure {
                    _isLoading.value = false
                    _errorMessage.value = "Error adding place: ${it.message}"
                }
        }
    }

    fun clearErrorMessage() {
        _errorMessage.value = null
    }

    class Factory(private val repository: QueueRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AddPlaceViewModel(repository) as T
        }
    }
}
