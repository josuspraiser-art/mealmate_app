package com.example.mealmateapp.data.repository

import com.example.mealmateapp.data.api.RecipeApiService
import com.example.mealmateapp.data.model.RecipeRequest
import com.example.mealmateapp.data.model.RecipeResponse
import com.example.mealmateapp.domain.repository.RecipeRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RecipeRepositoryImpl @Inject constructor(
    private val apiService: RecipeApiService
) : RecipeRepository {

    override suspend fun getRecipes(): Result<List<RecipeResponse>> {
        return try {
            val response = apiService.getRecipes()
            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Failed to fetch recipes"
                Result.failure(Exception(parseErrorMessage(errorMsg)))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun createRecipe(request: RecipeRequest): Result<RecipeResponse> {
        return try {
            val response = apiService.createRecipe(request)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Failed to create recipe"
                Result.failure(Exception(parseErrorMessage(errorMsg)))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateRecipe(id: String, request: RecipeRequest): Result<Unit> {
        return try {
            val response = apiService.updateRecipe(id, request)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Failed to update recipe"
                Result.failure(Exception(parseErrorMessage(errorMsg)))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteRecipe(id: String): Result<Unit> {
        return try {
            val response = apiService.deleteRecipe(id)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Failed to delete recipe"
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
