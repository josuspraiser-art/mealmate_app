package com.example.mealmateapp.data.model

import kotlinx.serialization.Serializable

@Serializable
data class RecipeIngredientResponse(
    val groceryId: String,
    val name: String,
    val quantity: Double
)
