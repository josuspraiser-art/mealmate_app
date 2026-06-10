package com.example.mealmateapp.data.model

import kotlinx.serialization.Serializable

@Serializable
data class RecipeRequest(
    val name: String,
    val type: String,
    val ingredients: List<RecipeIngredientRequest>
)
