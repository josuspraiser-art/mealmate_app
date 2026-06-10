package com.example.mealmateapp.data.model

import kotlinx.serialization.Serializable

@Serializable
data class DashboardResponse(
    val todayMeals: List<MealResponse> = emptyList(),
    val dailyNutrition: DailyNutritionResponse = DailyNutritionResponse(0.0, 0.0, 0.0, 0.0),
    val weeklyNutrition: DailyNutritionResponse = DailyNutritionResponse(0.0, 0.0, 0.0, 0.0),
    val remainingInventory: List<InventorySummary> = emptyList()
)
