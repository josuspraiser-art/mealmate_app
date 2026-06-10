package com.example.mealmateapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mealmateapp.data.model.DailyNutritionResponse
import com.example.mealmateapp.data.model.DashboardResponse
import com.example.mealmateapp.data.model.GroceryResponse
import com.example.mealmateapp.data.model.InventorySummary
import com.example.mealmateapp.data.model.MealResponse
import com.example.mealmateapp.data.model.RecipeResponse
import com.example.mealmateapp.domain.repository.DashboardRepository
import com.example.mealmateapp.domain.repository.GroceryRepository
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
class DashboardViewModel @Inject constructor(
    private val dashboardRepository: DashboardRepository,
    private val recipeRepository: RecipeRepository,
    private val groceryRepository: GroceryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        val todayStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
        _uiState.update { it.copy(isLoading = true, error = null) }

        viewModelScope.launch {
            try {
                // Fetch recipes and groceries first for enrichment
                recipeRepository.getRecipes().onSuccess { recipes ->
                    groceryRepository.getGroceries().onSuccess { groceries ->
                        
                        // Fetch dashboard summary
                        dashboardRepository.getDashboardData(todayStr).onSuccess { dashboardData ->
                            
                            // Fetch 30-day nutrition totals
                            dashboardRepository.getRolling30DayNutrition(todayStr).onSuccess { rolling30 ->
                                
                                val enrichedMeals = enrichPreparedMeals(dashboardData.todayMeals, recipes, groceries)
                                val lowStockItems = calculateLowStockAlerts(dashboardData.remainingInventory)
                                val essentials = mapPantryEssentials(dashboardData.remainingInventory)

                                _uiState.update {
                                    it.copy(
                                        isLoading = false,
                                        todayMeals = enrichedMeals,
                                        dailyNutrition = dashboardData.dailyNutrition,
                                        weeklyNutrition = dashboardData.weeklyNutrition,
                                        rolling30Nutrition = rolling30,
                                        remainingInventory = dashboardData.remainingInventory,
                                        lowStockAlerts = lowStockItems,
                                        pantryEssentials = essentials
                                    )
                                }

                            }.onFailure { err ->
                                _uiState.update {
                                    it.copy(isLoading = false, error = err.message ?: "Failed to load 30-day nutrition")
                                }
                            }
                        }.onFailure { err ->
                            _uiState.update {
                                it.copy(isLoading = false, error = err.message ?: "Failed to load dashboard overview")
                            }
                        }
                    }.onFailure { err ->
                        _uiState.update {
                            it.copy(isLoading = false, error = err.message ?: "Failed to load groceries")
                        }
                    }
                }.onFailure { err ->
                    _uiState.update {
                        it.copy(isLoading = false, error = err.message ?: "Failed to load recipe book")
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, error = e.message ?: "An unexpected error occurred")
                }
            }
        }
    }

    private fun enrichPreparedMeals(
        meals: List<MealResponse>,
        recipes: List<RecipeResponse>,
        groceries: List<GroceryResponse>
    ): List<EnrichedMealModel> {
        return meals.map { meal ->
            val recipe = recipes.firstOrNull { it.name.equals(meal.recipeName, ignoreCase = true) }
            val type = recipe?.type ?: "VEG"

            val calories = if (recipe != null) {
                recipe.ingredients.sumOf { ingredient ->
                    val grocery = groceries.firstOrNull { it.id == ingredient.groceryId }
                    (grocery?.calories ?: 0.0) * ingredient.quantity
                }
            } else 0.0

            EnrichedMealModel(
                mealId = meal.mealId,
                mealType = meal.mealType,
                recipeName = meal.recipeName,
                recipeType = type,
                calories = calories
            )
        }
    }

    private fun calculateLowStockAlerts(inventory: List<InventorySummary>): List<LowStockAlert> {
        return inventory.filter { it.quantity <= 1.5 }.map {
            val unitLabel = when {
                it.name.uppercase().contains("YOGURT") -> "150g"
                it.name.uppercase().contains("SPINACH") -> "1 pkt"
                it.name.uppercase().contains("MILK") -> "500ml"
                it.name.uppercase().contains("EGG") -> "2 pcs"
                else -> "Low"
            }
            LowStockAlert(name = it.name, unitLabel = unitLabel)
        }
    }

    private fun mapPantryEssentials(inventory: List<InventorySummary>): List<PantryEssentialModel> {
        val maxCap = 5.0
        return inventory.take(4).map {
            val percent = ((it.quantity / maxCap) * 100).toInt().coerceIn(0, 100)
            val colorIndicator = when {
                it.quantity >= 1.0 -> "GREEN"
                it.quantity > 0.0 -> "ORANGE"
                else -> "RED"
            }

            val formattedQtyUnit = when {
                it.name.uppercase().contains("MILK") -> {
                    if (it.quantity == 1.0) "1.0 LITER" else "${it.quantity} LITERS"
                }
                it.name.uppercase().contains("OIL") -> {
                    if (it.quantity == 1.0) "1.0 LITER" else "${it.quantity} LITERS"
                }
                it.name.uppercase().contains("RICE") || it.name.uppercase().contains("FLOUR") -> {
                    "${it.quantity} KG"
                }
                it.name.uppercase().contains("CHICKEN") || it.name.uppercase().contains("MEAT") || it.name.uppercase().contains("YOGURT") -> {
                    "${(it.quantity * 100).toInt()} GRAMS"
                }
                it.name.uppercase().contains("EGG") -> {
                    if (it.quantity == 1.0) "1.0 EGG" else "${it.quantity.toInt()} EGGS"
                }
                else -> {
                    if (it.quantity % 1.0 == 0.0) "${it.quantity.toInt()} UNITS" else "${it.quantity} UNITS"
                }
            }

            PantryEssentialModel(
                name = it.name,
                percentage = percent,
                statusColor = colorIndicator,
                formattedQuantity = formattedQtyUnit
            )
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}

data class DashboardUiState(
    val todayMeals: List<EnrichedMealModel> = emptyList(),
    val dailyNutrition: DailyNutritionResponse = DailyNutritionResponse(0.0, 0.0, 0.0, 0.0),
    val weeklyNutrition: DailyNutritionResponse = DailyNutritionResponse(0.0, 0.0, 0.0, 0.0),
    val rolling30Nutrition: DailyNutritionResponse = DailyNutritionResponse(0.0, 0.0, 0.0, 0.0),
    val remainingInventory: List<InventorySummary> = emptyList(),
    val lowStockAlerts: List<LowStockAlert> = emptyList(),
    val pantryEssentials: List<PantryEssentialModel> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val dailyCalorieGoal: Double = 2400.0,
    val proteinGoal: Double = 180.0,
    val carbsGoal: Double = 300.0,
    val fatGoal: Double = 80.0
)

data class EnrichedMealModel(
    val mealId: String,
    val mealType: String,
    val recipeName: String,
    val recipeType: String,
    val calories: Double
)

data class LowStockAlert(
    val name: String,
    val unitLabel: String
)

data class PantryEssentialModel(
    val name: String,
    val percentage: Int,
    val statusColor: String, // "GREEN", "ORANGE", "RED"
    val formattedQuantity: String
)
