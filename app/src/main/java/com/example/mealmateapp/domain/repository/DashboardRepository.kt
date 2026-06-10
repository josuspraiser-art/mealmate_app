package com.example.mealmateapp.domain.repository

import com.example.mealmateapp.data.model.DailyNutritionResponse
import com.example.mealmateapp.data.model.DashboardResponse

interface DashboardRepository {
    suspend fun getDashboardData(date: String?): Result<DashboardResponse>
    suspend fun getRolling30DayNutrition(date: String?): Result<DailyNutritionResponse>
}
