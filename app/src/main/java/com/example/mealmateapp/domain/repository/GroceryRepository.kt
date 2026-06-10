package com.example.mealmateapp.domain.repository

import com.example.mealmateapp.data.model.GroceryRequest
import com.example.mealmateapp.data.model.GroceryResponse

interface GroceryRepository {
    suspend fun getGroceries(): Result<List<GroceryResponse>>
    suspend fun createGrocery(request: GroceryRequest): Result<GroceryResponse>
    suspend fun updateQuantity(id: String, quantity: Double): Result<Unit>
    suspend fun deleteGrocery(id: String): Result<Unit>
}
