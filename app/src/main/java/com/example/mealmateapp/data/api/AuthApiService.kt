package com.example.mealmateapp.data.api

import com.example.mealmateapp.data.model.AuthRequest
import com.example.mealmateapp.data.model.AuthResponse
import com.example.mealmateapp.data.model.MessageResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApiService {

    @POST("api/auth/signup")
    suspend fun signup(
        @Body request: AuthRequest
    ): Response<MessageResponse>

    @POST("api/auth/login")
    suspend fun login(
        @Body request: AuthRequest
    ): Response<AuthResponse>
}
