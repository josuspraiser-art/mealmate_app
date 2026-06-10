package com.example.mealmateapp.data.model

import kotlinx.serialization.Serializable

@Serializable
data class RecipeResponse(
    val id: String,
    val name: String,
    val type: String = "VEG",
    val ingredients: List<RecipeIngredientResponse> = emptyList()
)
