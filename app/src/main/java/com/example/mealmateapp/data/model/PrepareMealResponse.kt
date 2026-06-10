package com.example.mealmateapp.data.model

import kotlinx.serialization.Serializable

@Serializable
data class PrepareMealResponse(
    val mealId: String,
    val status: String
)
