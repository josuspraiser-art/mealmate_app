package com.example.mealmateapp.data.api

import com.example.mealmateapp.data.model.MessageResponse
import com.example.mealmateapp.data.model.RecipeRequest
import com.example.mealmateapp.data.model.RecipeResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface RecipeApiService {

    @GET("api/recipes")
    suspend fun getRecipes(): Response<List<RecipeResponse>>

    @POST("api/recipes")
    suspend fun createRecipe(
        @Body request: RecipeRequest
    ): Response<RecipeResponse>

    @PUT("api/recipes/{id}")
    suspend fun updateRecipe(
        @Path("id") id: String,
        @Body request: RecipeRequest
    ): Response<MessageResponse>

    @DELETE("api/recipes/{id}")
    suspend fun deleteRecipe(
        @Path("id") id: String
    ): Response<MessageResponse>
}
