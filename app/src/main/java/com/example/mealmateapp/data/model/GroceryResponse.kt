package com.example.mealmateapp.data.model

import kotlinx.serialization.Serializable

@Serializable
data class GroceryResponse(
    val id: String,
    val name: String,
    val quantity: Double,
    val protein: Double,
    val carbohydrates: Double,
    val fat: Double,
    val calories: Double
)
