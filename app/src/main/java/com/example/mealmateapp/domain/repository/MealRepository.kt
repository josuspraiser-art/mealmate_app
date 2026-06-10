package com.example.mealmateapp.domain.repository

import com.example.mealmateapp.data.model.DailyNutritionResponse
import com.example.mealmateapp.data.model.MealRequest
import com.example.mealmateapp.data.model.MealResponse
import com.example.mealmateapp.data.model.PrepareMealResponse

interface MealRepository {
    suspend fun prepareMeal(request: MealRequest): Result<PrepareMealResponse>
    suspend fun getMeals(date: String): Result<List<MealResponse>>
    suspend fun deleteMeal(id: String): Result<Unit>
    suspend fun getDailyNutrition(date: String): Result<DailyNutritionResponse>
}
