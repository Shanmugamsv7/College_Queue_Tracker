package com.example.collegequeue.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.collegequeue.data.model.Place
import com.example.collegequeue.data.repository.QueueRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(private val repository: QueueRepository) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    val places: StateFlow<List<Place>> = combine(
        repository.getPlaces(),
        searchQuery,
        selectedCategory
    ) { allPlaces, query, category ->
        allPlaces.filter { place ->
            val matchesQuery = query.isBlank() ||
                    place.name.contains(query, ignoreCase = true) ||
                    place.category.contains(query, ignoreCase = true) ||
                    place.description.contains(query, ignoreCase = true)

            val matchesCategory = category.equals("All", ignoreCase = true) ||
                    place.category.equals(category, ignoreCase = true)

            matchesQuery && matchesCategory
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun onCategorySelected(category: String) {
        _selectedCategory.value = category
    }

    fun refreshPlaces() {
        viewModelScope.launch {
            _isRefreshing.value = true
            // Local & Firestore refresh simulation
            _isRefreshing.value = false
            _snackbarMessage.value = "Places refreshed successfully"
        }
    }

    fun seedSampleData() {
        viewModelScope.launch {
            repository.seedSampleData()
                .onSuccess {
                    _snackbarMessage.value = "Sample places loaded successfully!"
                }
                .onFailure {
                    _snackbarMessage.value = "Failed to seed sample data: ${it.message}"
                }
        }
    }

    fun clearSnackbarMessage() {
        _snackbarMessage.value = null
    }

    class Factory(private val repository: QueueRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HomeViewModel(repository) as T
        }
    }
}
