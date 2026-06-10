package com.example.mealmateapp.data.repository

import com.example.mealmateapp.data.api.GroceryApiService
import com.example.mealmateapp.data.model.GroceryRequest
import com.example.mealmateapp.data.model.GroceryResponse
import com.example.mealmateapp.data.model.QuantityRequest
import com.example.mealmateapp.domain.repository.GroceryRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GroceryRepositoryImpl @Inject constructor(
    private val apiService: GroceryApiService
) : GroceryRepository {

    override suspend fun getGroceries(): Result<List<GroceryResponse>> {
        return try {
            val response = apiService.getGroceries()
            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Failed to fetch groceries"
                Result.failure(Exception(parseErrorMessage(errorMsg)))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun createGrocery(request: GroceryRequest): Result<GroceryResponse> {
        return try {
            val response = apiService.createGrocery(request)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Failed to create grocery"
                Result.failure(Exception(parseErrorMessage(errorMsg)))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateQuantity(id: String, quantity: Double): Result<Unit> {
        return try {
            val response = apiService.updateQuantity(id, QuantityRequest(quantity))
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Failed to update quantity"
                Result.failure(Exception(parseErrorMessage(errorMsg)))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteGrocery(id: String): Result<Unit> {
        return try {
            val response = apiService.deleteGrocery(id)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Failed to delete grocery"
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
