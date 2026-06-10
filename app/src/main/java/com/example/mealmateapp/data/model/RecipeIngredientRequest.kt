package com.example.mealmateapp.data.model

import kotlinx.serialization.Serializable

@Serializable
data class RecipeIngredientRequest(
    val groceryId: String,
    val quantity: Double
)
