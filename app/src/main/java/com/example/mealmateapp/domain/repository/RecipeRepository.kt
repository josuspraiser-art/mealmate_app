package com.example.mealmateapp.domain.repository

import com.example.mealmateapp.data.model.RecipeRequest
import com.example.mealmateapp.data.model.RecipeResponse

interface RecipeRepository {
    suspend fun getRecipes(): Result<List<RecipeResponse>>
    suspend fun createRecipe(request: RecipeRequest): Result<RecipeResponse>
    suspend fun updateRecipe(id: String, request: RecipeRequest): Result<Unit>
    suspend fun deleteRecipe(id: String): Result<Unit>
}
