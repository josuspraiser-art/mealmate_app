package com.example.mealmateapp.data.model

import kotlinx.serialization.Serializable

@Serializable
data class GroceryRequest(
    val name: String,
    val quantity: Double,
    val protein: Double,
    val carbohydrates: Double,
    val fat: Double
)
