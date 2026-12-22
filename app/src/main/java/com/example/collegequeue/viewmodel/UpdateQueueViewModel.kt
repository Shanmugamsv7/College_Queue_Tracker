package com.example.collegequeue.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.collegequeue.data.firebase.FirebaseSyncStatus
import com.example.collegequeue.data.model.Place
import com.example.collegequeue.data.repository.QueueRepository
import com.example.collegequeue.utils.QueueUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class UpdateUiState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null
)

class UpdateQueueViewModel(
    private val repository: QueueRepository,
    private val placeId: String
) : ViewModel() {

    private val _place = MutableStateFlow<Place?>(null)
    val place: StateFlow<Place?> = _place.asStateFlow()

    var queueLength = MutableStateFlow("0")
    var countersOpen = MutableStateFlow("1")
    var remarks = MutableStateFlow("")
    var updatedBy = MutableStateFlow("Student")

    private val _uiState = MutableStateFlow(UpdateUiState())
    val uiState: StateFlow<UpdateUiState> = _uiState.asStateFlow()

    init {
        loadPlace()
    }

    private fun loadPlace() {
        viewModelScope.launch {
            repository.getPlaceById(placeId).collect { currentPlace ->
                if (currentPlace != null) {
                    _place.value = currentPlace
                    queueLength.value = currentPlace.queueLength.toString()
                    countersOpen.value = currentPlace.countersOpen.toString()
                    remarks.value = currentPlace.remarks
                    updatedBy.value = currentPlace.updatedBy
                }
            }
        }
    }

    fun updateQueue() {
        if (_uiState.value.isLoading) return // Prevent duplicate submission while saving

        val qLen = queueLength.value.toIntOrNull()
        val counters = countersOpen.value.toIntOrNull()

        if (qLen == null || qLen < 0) {
            _uiState.value = _uiState.value.copy(errorMessage = "Queue length must be 0 or a positive number.")
            return
        }
        if (counters == null || counters < 1) {
            _uiState.value = _uiState.value.copy(errorMessage = "Open counters must be at least 1.")
            return
        }

        val currentPlace = _place.value ?: return
        val calculatedWait = QueueUtils.calculateWaitingTime(
            queueLength = qLen,
            averageServiceTime = currentPlace.averageServiceTime,
            countersOpen = counters
        )

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null, infoMessage = null)
            try {
                val result = repository.updateQueue(
                    placeId = placeId,
                    queueLength = qLen,
                    waitingTime = calculatedWait,
                    countersOpen = counters,
                    remarks = remarks.value.trim(),
                    updatedBy = updatedBy.value.trim().ifBlank { "Student" }
                )

                result.onSuccess { syncStatus ->
                    val message = when (syncStatus) {
                        FirebaseSyncStatus.SUCCESS -> "Queue updated and synced with Firebase cloud!"
                        FirebaseSyncStatus.LOCAL_ONLY -> "Queue updated locally (cloud sync requires valid Firebase setup)."
                        else -> "Queue updated."
                    }
                    _uiState.value = UpdateUiState(
                        isLoading = false,
                        isSuccess = true,
                        infoMessage = message
                    )
                }.onFailure { e ->
                    _uiState.value = UpdateUiState(
                        isLoading = false,
                        errorMessage = "Update failed: ${e.message}"
                    )
                }
            } catch (e: Throwable) {
                _uiState.value = UpdateUiState(
                    isLoading = false,
                    errorMessage = "Error: ${e.message}"
                )
            } finally {
                // Ensure spinner stops in all cases
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(errorMessage = null, infoMessage = null)
    }

    class Factory(
        private val repository: QueueRepository,
        private val placeId: String
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return UpdateQueueViewModel(repository, placeId) as T
        }
    }
}
