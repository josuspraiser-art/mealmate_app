package com.example.mealmateapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mealmateapp.data.model.DailyNutritionResponse
import com.example.mealmateapp.data.model.GroceryResponse
import com.example.mealmateapp.data.model.MealRequest
import com.example.mealmateapp.data.model.MealResponse
import com.example.mealmateapp.data.model.RecipeResponse
import com.example.mealmateapp.domain.repository.GroceryRepository
import com.example.mealmateapp.domain.repository.MealRepository
import com.example.mealmateapp.domain.repository.RecipeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class MealViewModel @Inject constructor(
    private val mealRepository: MealRepository,
    private val recipeRepository: RecipeRepository,
    private val groceryRepository: GroceryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MealUiState())
    val uiState: StateFlow<MealUiState> = _uiState.asStateFlow()

    init {
        // Initialize date to today
        val today = LocalDate.now()
        _uiState.update {
            it.copy(
                selectedDate = today,
                datePills = calculateDatePills(today)
            )
        }
        loadData()
    }

    fun loadData() {
        val dateStr = formatDateToApi(_uiState.value.selectedDate)
        _uiState.update { it.copy(isLoading = true, error = null) }

        viewModelScope.launch {
            try {
                // Fetch groceries first to validate stock
                groceryRepository.getGroceries().onSuccess { groceries ->
                    _uiState.update { it.copy(groceries = groceries) }

                    // Fetch recipes for dropdown selection
                    recipeRepository.getRecipes().onSuccess { recipes ->
                        _uiState.update { it.copy(recipes = recipes) }

                        // Fetch planned meals for the selected date
                        mealRepository.getMeals(dateStr).onSuccess { meals ->
                            _uiState.update { it.copy(meals = meals) }

                            // Fetch nutrition aggregates
                            mealRepository.getDailyNutrition(dateStr).onSuccess { nutrition ->
                                _uiState.update {
                                    it.copy(
                                        isLoading = false,
                                        dailyNutrition = nutrition
                                    )
                                }
                                validateIngredientsStock()
                            }.onFailure { err ->
                                _uiState.update {
                                    it.copy(
                                        isLoading = false,
                                        error = err.message ?: "Failed to load nutrition totals"
                                    )
                                }
                            }
                        }.onFailure { err ->
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    error = err.message ?: "Failed to load scheduled meals"
                                )
                            }
                        }
                    }.onFailure { err ->
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                error = err.message ?: "Failed to load recipes"
                            )
                        }
                    }
                }.onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = err.message ?: "Failed to load grocery inventory"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "An unexpected error occurred"
                    )
                }
            }
        }
    }

    fun selectDate(date: LocalDate) {
        _uiState.update {
            it.copy(
                selectedDate = date,
                datePills = calculateDatePills(date)
            )
        }
        loadData()
    }

    fun selectRecipe(recipe: RecipeResponse?) {
        _uiState.update { it.copy(selectedRecipe = recipe) }
        validateIngredientsStock()
    }

    fun selectMealType(mealType: String) {
        _uiState.update { it.copy(selectedMealType = mealType) }
    }

    fun prepareMeal() {
        val state = _uiState.value
        val recipe = state.selectedRecipe
        if (recipe == null) {
            _uiState.update { it.copy(error = "Please select a recipe first") }
            return
        }

        _uiState.update { it.copy(isLoading = true, error = null, isActionSuccess = false) }

        viewModelScope.launch {
            val dateStr = formatDateToApi(state.selectedDate)
            val request = MealRequest(
                mealDate = dateStr,
                mealType = state.selectedMealType,
                recipeId = recipe.id
            )

            mealRepository.prepareMeal(request)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            selectedRecipe = null,
                            isActionSuccess = true
                        )
                    }
                    loadData()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = err.message ?: "Failed to confirm meal plan"
                        )
                    }
                }
        }
    }

    fun deleteMeal(mealId: String) {
        _uiState.update { it.copy(isLoading = true, error = null, isActionSuccess = false) }

        viewModelScope.launch {
            mealRepository.deleteMeal(mealId)
                .onSuccess {
                    _uiState.update { it.copy(isActionSuccess = true) }
                    loadData()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = err.message ?: "Failed to delete meal log"
                        )
                    }
                }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun resetActionSuccess() {
        _uiState.update { it.copy(isActionSuccess = false) }
    }

    private fun validateIngredientsStock() {
        val state = _uiState.value
        val selectedRecipe = state.selectedRecipe
        if (selectedRecipe == null) {
            _uiState.update { it.copy(missingIngredients = emptyList()) }
            return
        }

        val missing = mutableListOf<MissingIngredient>()
        selectedRecipe.ingredients.forEach { ingredient ->
            val grocery = state.groceries.firstOrNull { it.id == ingredient.groceryId }
            val available = grocery?.quantity ?: 0.0
            if (available < ingredient.quantity) {
                missing.add(
                    MissingIngredient(
                        name = ingredient.name.ifEmpty { grocery?.name ?: "Unknown Ingredient" },
                        required = ingredient.quantity,
                        available = available
                    )
                )
            }
        }
        _uiState.update { it.copy(missingIngredients = missing) }
    }

    private fun calculateDatePills(centerDate: LocalDate): List<LocalDate> {
        return listOf(
            centerDate.minusDays(2),
            centerDate.minusDays(1),
            centerDate,
            centerDate.plusDays(1),
            centerDate.plusDays(2)
        )
    }

    private fun formatDateToApi(date: LocalDate): String {
        return date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
    }
}

data class MealUiState(
    val selectedDate: LocalDate = LocalDate.now(),
    val datePills: List<LocalDate> = emptyList(),
    val meals: List<MealResponse> = emptyList(),
    val recipes: List<RecipeResponse> = emptyList(),
    val groceries: List<GroceryResponse> = emptyList(),
    val dailyNutrition: DailyNutritionResponse = DailyNutritionResponse(0.0, 0.0, 0.0, 0.0),
    val selectedRecipe: RecipeResponse? = null,
    val selectedMealType: String = "BREAKFAST",
    val missingIngredients: List<MissingIngredient> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val isActionSuccess: Boolean = false,
    val calorieGoal: Double = 2100.0
)

data class MissingIngredient(
    val name: String,
    val required: Double,
    val available: Double
)
