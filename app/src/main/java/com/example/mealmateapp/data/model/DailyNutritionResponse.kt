package com.example.mealmateapp.data.model

import kotlinx.serialization.Serializable

@Serializable
data class DailyNutritionResponse(
    val calories: Double,
    val protein: Double,
    val carbohydrates: Double,
    val fat: Double
)
