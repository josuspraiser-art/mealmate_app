package com.example.mealmateapp.data.model

import kotlinx.serialization.Serializable

@Serializable
data class AuthResponse(
    val accessToken: String,
    val expiresIn: Long
)
