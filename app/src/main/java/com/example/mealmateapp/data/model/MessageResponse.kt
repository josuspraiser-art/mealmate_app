package com.example.mealmateapp.data.model

import kotlinx.serialization.Serializable

@Serializable
data class MessageResponse(
    val message: String? = null,
    val error: String? = null
)
