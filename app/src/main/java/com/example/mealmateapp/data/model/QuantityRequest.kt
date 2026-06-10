package com.example.mealmateapp.data.model

import kotlinx.serialization.Serializable

@Serializable
data class QuantityRequest(
    val quantity: Double
)
