package com.example.mealmateapp.data.repository

import com.example.mealmateapp.data.api.MealApiService
import com.example.mealmateapp.data.model.DailyNutritionResponse
import com.example.mealmateapp.data.model.MealRequest
import com.example.mealmateapp.data.model.MealResponse
import com.example.mealmateapp.data.model.PrepareMealResponse
import com.example.mealmateapp.domain.repository.MealRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MealRepositoryImpl @Inject constructor(
    private val apiService: MealApiService
) : MealRepository {

    override suspend fun prepareMeal(request: MealRequest): Result<PrepareMealResponse> {
        return try {
            val response = apiService.prepareMeal(request)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Failed to prepare meal"
                Result.failure(Exception(parseErrorMessage(errorMsg)))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getMeals(date: String): Result<List<MealResponse>> {
        return try {
            val response = apiService.getMeals(date)
            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Failed to fetch meals"
                Result.failure(Exception(parseErrorMessage(errorMsg)))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteMeal(id: String): Result<Unit> {
        return try {
            val response = apiService.deleteMeal(id)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Failed to delete meal"
                Result.failure(Exception(parseErrorMessage(errorMsg)))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getDailyNutrition(date: String): Result<DailyNutritionResponse> {
        return try {
            val response = apiService.getDailyNutrition(date)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Failed to fetch daily nutrition"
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
