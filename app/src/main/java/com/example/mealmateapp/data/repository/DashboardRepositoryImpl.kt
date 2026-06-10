package com.example.mealmateapp.data.repository

import com.example.mealmateapp.data.api.DashboardApiService
import com.example.mealmateapp.data.model.DailyNutritionResponse
import com.example.mealmateapp.data.model.DashboardResponse
import com.example.mealmateapp.domain.repository.DashboardRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DashboardRepositoryImpl @Inject constructor(
    private val apiService: DashboardApiService
) : DashboardRepository {

    override suspend fun getDashboardData(date: String?): Result<DashboardResponse> {
        return try {
            val response = apiService.getDashboard(date)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Failed to fetch dashboard data"
                Result.failure(Exception(parseErrorMessage(errorMsg)))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getRolling30DayNutrition(date: String?): Result<DailyNutritionResponse> {
        return try {
            val response = apiService.getRolling30DaysNutrition(date)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Failed to fetch 30-day nutrition data"
                Result.failure(Exception(parseErrorMessage(errorMsg)))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun parseErrorMessage(jsonError: String): String {
        return try {
            val start = jsonError.indexOf("\"error\":\"") + 9
            val end = jsonError.indexOf("\"", start)
            if (start in 9..end) {
                jsonError.substring(start, end)
            } else {
                "Server error"
            }
        } catch (e: Exception) {
            "Server error"
        }
    }
}
