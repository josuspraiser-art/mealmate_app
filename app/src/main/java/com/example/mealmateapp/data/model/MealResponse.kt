package com.example.mealmateapp.data.model

import kotlinx.serialization.Serializable

@Serializable
data class MealResponse(
    val mealId: String,
    val mealType: String,
    val recipeName: String
)
