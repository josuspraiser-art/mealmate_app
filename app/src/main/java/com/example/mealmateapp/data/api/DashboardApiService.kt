package com.example.mealmateapp.data.api

import com.example.mealmateapp.data.model.DailyNutritionResponse
import com.example.mealmateapp.data.model.DashboardResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface DashboardApiService {

    @GET("api/dashboard")
    suspend fun getDashboard(
        @Query("date") date: String?
    ): Response<DashboardResponse>

    @GET("api/nutrition/rolling-30-days")
    suspend fun getRolling30DaysNutrition(
        @Query("date") date: String?
    ): Response<DailyNutritionResponse>
}
