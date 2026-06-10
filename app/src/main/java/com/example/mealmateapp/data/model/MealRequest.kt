package com.example.mealmateapp.data.model

import kotlinx.serialization.Serializable

@Serializable
data class MealRequest(
    val mealDate: String,
    val mealType: String,
    val recipeId: String
)
