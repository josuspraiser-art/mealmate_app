package com.example.mealmateapp.data.api

import com.example.mealmateapp.data.model.DailyNutritionResponse
import com.example.mealmateapp.data.model.MealRequest
import com.example.mealmateapp.data.model.MealResponse
import com.example.mealmateapp.data.model.MessageResponse
import com.example.mealmateapp.data.model.PrepareMealResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface MealApiService {

    @POST("api/meals")
    suspend fun prepareMeal(
        @Body request: MealRequest
    ): Response<PrepareMealResponse>

    @GET("api/meals")
    suspend fun getMeals(
        @Query("date") date: String
    ): Response<List<MealResponse>>

    @DELETE("api/meals/{id}")
    suspend fun deleteMeal(
        @Path("id") id: String
    ): Response<MessageResponse>

    @GET("api/nutrition/daily")
    suspend fun getDailyNutrition(
        @Query("date") date: String
    ): Response<DailyNutritionResponse>
}
