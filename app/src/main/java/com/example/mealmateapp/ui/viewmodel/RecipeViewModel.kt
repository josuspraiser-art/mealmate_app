package com.example.mealmateapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mealmateapp.data.model.GroceryResponse
import com.example.mealmateapp.data.model.RecipeIngredientRequest
import com.example.mealmateapp.data.model.RecipeIngredientResponse
import com.example.mealmateapp.data.model.RecipeRequest
import com.example.mealmateapp.data.model.RecipeResponse
import com.example.mealmateapp.domain.repository.GroceryRepository
import com.example.mealmateapp.domain.repository.RecipeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RecipeViewModel @Inject constructor(
    private val recipeRepository: RecipeRepository,
    private val groceryRepository: GroceryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecipeUiState())
    val uiState: StateFlow<RecipeUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            // Fetch groceries first
            groceryRepository.getGroceries()
                .onSuccess { groceryList ->
                    _uiState.update { it.copy(groceries = groceryList) }
                    // Now fetch recipes
                    fetchRecipes(groceryList)
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = error.message ?: "Failed to load pantry ingredients"
                        )
                    }
                }
        }
    }

    private suspend fun fetchRecipes(groceryList: List<GroceryResponse>) {
        recipeRepository.getRecipes()
            .onSuccess { recipeList ->
                _uiState.update { state ->
                    val uiModels = mapToUiModels(recipeList, groceryList)
                    state.copy(
                        isLoading = false,
                        recipes = recipeList,
                        filteredRecipes = filterList(uiModels, state.searchQuery)
                    )
                }
            }
            .onFailure { error ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = error.message ?: "Failed to load recipes"
                    )
                }
            }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { state ->
            val uiModels = mapToUiModels(state.recipes, state.groceries)
            state.copy(
                searchQuery = query,
                filteredRecipes = filterList(uiModels, query)
            )
        }
    }

    fun createRecipe(name: String, type: String, ingredients: List<RecipeIngredientRequest>) {
        val trimmedName = name.trim()
        if (trimmedName.isEmpty()) {
            _uiState.update { it.copy(error = "Recipe Name cannot be empty") }
            return
        }
        if (ingredients.isEmpty()) {
            _uiState.update { it.copy(error = "Recipe ingredients list cannot be empty") }
            return
        }
        if (ingredients.any { it.quantity <= 0.0 }) {
            _uiState.update { it.copy(error = "Ingredient quantity must be greater than zero") }
            return
        }

        // Unique name check (case-insensitive)
        val nameExists = _uiState.value.recipes.any { it.name.equals(trimmedName, ignoreCase = true) }
        if (nameExists) {
            _uiState.update { it.copy(error = "Recipe with name '$trimmedName' already exists") }
            return
        }

        _uiState.update { it.copy(isLoading = true, error = null, isActionSuccess = false) }

        viewModelScope.launch {
            val request = RecipeRequest(name = trimmedName, type = type, ingredients = ingredients)
            recipeRepository.createRecipe(request)
                .onSuccess { createdRecipe ->
                    _uiState.update { state ->
                        // Re-fetch or append. To be robust, let's append and map.
                        // Wait, the API returns the created recipe response.
                        // Note that createdRecipe might only contain id and name, so we enrich it with ingredients.
                        val enrichedRecipe = createdRecipe.copy(
                            type = type,
                            ingredients = ingredients.map { req ->
                                val nameInPantry = state.groceries.firstOrNull { it.id == req.groceryId }?.name ?: ""
                                RecipeIngredientResponse(req.groceryId, nameInPantry, req.quantity)
                            }
                        )
                        val updatedList = state.recipes + enrichedRecipe
                        val uiModels = mapToUiModels(updatedList, state.groceries)
                        state.copy(
                            isLoading = false,
                            isActionSuccess = true,
                            recipes = updatedList,
                            filteredRecipes = filterList(uiModels, state.searchQuery)
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = error.message ?: "Failed to create recipe"
                        )
                    }
                }
        }
    }

    fun updateRecipe(id: String, name: String, type: String, ingredients: List<RecipeIngredientRequest>) {
        val trimmedName = name.trim()
        if (trimmedName.isEmpty()) {
            _uiState.update { it.copy(error = "Recipe Name cannot be empty") }
            return
        }
        if (ingredients.isEmpty()) {
            _uiState.update { it.copy(error = "Recipe ingredients list cannot be empty") }
            return
        }
        if (ingredients.any { it.quantity <= 0.0 }) {
            _uiState.update { it.copy(error = "Ingredient quantity must be greater than zero") }
            return
        }

        // Unique name check excluding current recipe
        val nameExists = _uiState.value.recipes.any {
            it.name.equals(trimmedName, ignoreCase = true) && it.id != id
        }
        if (nameExists) {
            _uiState.update { it.copy(error = "Recipe with name '$trimmedName' already exists") }
            return
        }

        _uiState.update { it.copy(isLoading = true, error = null, isActionSuccess = false) }

        viewModelScope.launch {
            val request = RecipeRequest(name = trimmedName, type = type, ingredients = ingredients)
            recipeRepository.updateRecipe(id, request)
                .onSuccess {
                    _uiState.update { state ->
                        val updatedList = state.recipes.map {
                            if (it.id == id) {
                                it.copy(
                                    name = trimmedName,
                                    type = type,
                                    ingredients = ingredients.map { req ->
                                        val nameInPantry = state.groceries.firstOrNull { it.id == req.groceryId }?.name ?: ""
                                        RecipeIngredientResponse(req.groceryId, nameInPantry, req.quantity)
                                    }
                                )
                            } else it
                        }
                        val uiModels = mapToUiModels(updatedList, state.groceries)
                        state.copy(
                            isLoading = false,
                            isActionSuccess = true,
                            recipes = updatedList,
                            filteredRecipes = filterList(uiModels, state.searchQuery)
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = error.message ?: "Failed to update recipe"
                        )
                    }
                }
        }
    }

    fun deleteRecipe(id: String) {
        _uiState.update { it.copy(isLoading = true, error = null, isActionSuccess = false) }
        viewModelScope.launch {
            recipeRepository.deleteRecipe(id)
                .onSuccess {
                    _uiState.update { state ->
                        val updatedList = state.recipes.filter { it.id != id }
                        val uiModels = mapToUiModels(updatedList, state.groceries)
                        state.copy(
                            isLoading = false,
                            isActionSuccess = true,
                            recipes = updatedList,
                            filteredRecipes = filterList(uiModels, state.searchQuery)
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = error.message ?: "Failed to delete recipe"
                        )
                    }
                }
        }
    }

    fun resetActionSuccess() {
        _uiState.update { it.copy(isActionSuccess = false, error = null) }
    }

    private fun mapToUiModels(
        recipes: List<RecipeResponse>,
        groceries: List<GroceryResponse>
    ): List<RecipeUiModel> {
        return recipes.map { recipe ->
            var totalProtein = 0.0
            var totalCarbs = 0.0
            var totalFat = 0.0
            var totalCalories = 0.0

            recipe.ingredients.forEach { ingredient ->
                val grocery = groceries.firstOrNull { it.id == ingredient.groceryId }
                if (grocery != null) {
                    totalProtein += grocery.protein * ingredient.quantity
                    totalCarbs += grocery.carbohydrates * ingredient.quantity
                    totalFat += grocery.fat * ingredient.quantity
                    totalCalories += grocery.calories * ingredient.quantity
                }
            }

            RecipeUiModel(
                id = recipe.id,
                name = recipe.name,
                type = recipe.type,
                ingredients = recipe.ingredients,
                protein = totalProtein,
                carbohydrates = totalCarbs,
                fat = totalFat,
                calories = totalCalories
            )
        }
    }

    private fun filterList(list: List<RecipeUiModel>, query: String): List<RecipeUiModel> {
        if (query.trim().isEmpty()) return list
        return list.filter { it.name.contains(query, ignoreCase = true) }
    }
}

data class RecipeUiState(
    val recipes: List<RecipeResponse> = emptyList(),
    val filteredRecipes: List<RecipeUiModel> = emptyList(),
    val groceries: List<GroceryResponse> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val isActionSuccess: Boolean = false
)

data class RecipeUiModel(
    val id: String,
    val name: String,
    val type: String,
    val ingredients: List<RecipeIngredientResponse>,
    val protein: Double,
    val carbohydrates: Double,
    val fat: Double,
    val calories: Double
)
