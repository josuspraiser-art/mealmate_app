package com.example.mealmateapp.data.api

import com.example.mealmateapp.data.model.GroceryRequest
import com.example.mealmateapp.data.model.GroceryResponse
import com.example.mealmateapp.data.model.MessageResponse
import com.example.mealmateapp.data.model.QuantityRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface GroceryApiService {

    @GET("api/groceries")
    suspend fun getGroceries(): Response<List<GroceryResponse>>

    @POST("api/groceries")
    suspend fun createGrocery(
        @Body request: GroceryRequest
    ): Response<GroceryResponse>

    @PUT("api/groceries/{id}")
    suspend fun updateQuantity(
        @Path("id") id: String,
        @Body request: QuantityRequest
    ): Response<MessageResponse>

    @DELETE("api/groceries/{id}")
    suspend fun deleteGrocery(
        @Path("id") id: String
    ): Response<MessageResponse>
}
