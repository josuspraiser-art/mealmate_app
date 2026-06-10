package com.example.mealmateapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mealmateapp.data.model.GroceryRequest
import com.example.mealmateapp.data.model.GroceryResponse
import com.example.mealmateapp.domain.repository.GroceryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GroceryViewModel @Inject constructor(
    private val repository: GroceryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(GroceryUiState())
    val uiState: StateFlow<GroceryUiState> = _uiState.asStateFlow()

    init {
        fetchGroceries()
    }

    fun fetchGroceries() {
        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            repository.getGroceries()
                .onSuccess { list ->
                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            groceries = list,
                            filteredGroceries = filterList(list, state.searchQuery)
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false, error = error.message ?: "Failed to load groceries") }
                }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { state ->
            state.copy(
                searchQuery = query,
                filteredGroceries = filterList(state.groceries, query)
            )
        }
    }

    fun createGrocery(
        name: String,
        quantity: Double,
        protein: Double,
        carbohydrates: Double,
        fat: Double
    ) {
        val trimmedName = name.trim()
        if (trimmedName.isEmpty()) {
            _uiState.update { it.copy(error = "Item Name cannot be empty") }
            return
        }
        if (quantity <= 0.0) {
            _uiState.update { it.copy(error = "Quantity must be greater than zero") }
            return
        }
        if (protein < 0.0 || carbohydrates < 0.0 || fat < 0.0) {
            _uiState.update { it.copy(error = "Macronutrients cannot be negative") }
            return
        }

        _uiState.update { it.copy(isLoading = true, error = null, isActionSuccess = false) }

        viewModelScope.launch {
            val request = GroceryRequest(
                name = trimmedName,
                quantity = quantity,
                protein = protein,
                carbohydrates = carbohydrates,
                fat = fat
            )
            repository.createGrocery(request)
                .onSuccess { newItem ->
                    _uiState.update { state ->
                        val updatedList = state.groceries + newItem
                        state.copy(
                            isLoading = false,
                            isActionSuccess = true,
                            groceries = updatedList,
                            filteredGroceries = filterList(updatedList, state.searchQuery)
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false, error = error.message ?: "Failed to create grocery item") }
                }
        }
    }

    fun updateQuantity(id: String, quantity: Double) {
        if (quantity < 0.0) {
            _uiState.update { it.copy(error = "Quantity cannot be negative") }
            return
        }

        _uiState.update { it.copy(isLoading = true, error = null, isActionSuccess = false) }

        viewModelScope.launch {
            repository.updateQuantity(id, quantity)
                .onSuccess {
                    _uiState.update { state ->
                        val updatedList = state.groceries.map {
                            if (it.id == id) it.copy(quantity = quantity) else it
                        }
                        state.copy(
                            isLoading = false,
                            isActionSuccess = true,
                            groceries = updatedList,
                            filteredGroceries = filterList(updatedList, state.searchQuery)
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false, error = error.message ?: "Failed to update quantity") }
                }
        }
    }

    fun deleteGrocery(id: String) {
        _uiState.update { it.copy(isLoading = true, error = null, isActionSuccess = false) }

        viewModelScope.launch {
            repository.deleteGrocery(id)
                .onSuccess {
                    _uiState.update { state ->
                        val updatedList = state.groceries.filter { it.id != id }
                        state.copy(
                            isLoading = false,
                            isActionSuccess = true,
                            groceries = updatedList,
                            filteredGroceries = filterList(updatedList, state.searchQuery)
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false, error = error.message ?: "Failed to delete item") }
                }
        }
    }

    fun resetActionSuccess() {
        _uiState.update { it.copy(isActionSuccess = false, error = null) }
    }

    private fun filterList(list: List<GroceryResponse>, query: String): List<GroceryResponse> {
        if (query.trim().isEmpty()) return list
        return list.filter { it.name.contains(query, ignoreCase = true) }
    }
}

data class GroceryUiState(
    val groceries: List<GroceryResponse> = emptyList(),
    val filteredGroceries: List<GroceryResponse> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val isActionSuccess: Boolean = false
)
