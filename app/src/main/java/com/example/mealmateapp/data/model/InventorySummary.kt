package com.example.mealmateapp.data.model

import kotlinx.serialization.Serializable

@Serializable
data class InventorySummary(
    val name: String,
    val quantity: Double
)
