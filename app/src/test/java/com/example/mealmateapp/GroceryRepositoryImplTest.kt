package com.example.mealmateapp

import com.example.mealmateapp.data.api.GroceryApiService
import com.example.mealmateapp.data.model.GroceryRequest
import com.example.mealmateapp.data.model.GroceryResponse
import com.example.mealmateapp.data.model.MessageResponse
import com.example.mealmateapp.data.model.QuantityRequest
import com.example.mealmateapp.data.repository.GroceryRepositoryImpl
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Response

class GroceryRepositoryImplTest {

    private lateinit var fakeApiService: FakeGroceryApiService
    private lateinit var repository: GroceryRepositoryImpl

    @Before
    fun setUp() {
        fakeApiService = FakeGroceryApiService()
        repository = GroceryRepositoryImpl(fakeApiService)
    }

    @Test
    fun getGroceries_success_returnsList() = runTest {
        val list = listOf(
            GroceryResponse("1", "Salmon", 500.0, 100.0, 0.0, 65.0, 985.0)
        )
        fakeApiService.getGroceriesResult = Response.success(list)

        val result = repository.getGroceries()
        assertTrue(result.isSuccess)
        assertEquals(list, result.getOrNull())
    }

    @Test
    fun getGroceries_error_returnsFailureWithParsedMessage() = runTest {
        val errorJson = "{\"error\":\"Access denied\"}"
        fakeApiService.getGroceriesResult = Response.error(403, errorJson.toResponseBody(null))

        val result = repository.getGroceries()
        assertTrue(result.isFailure)
        assertEquals("Access denied", result.exceptionOrNull()?.message)
    }

    @Test
    fun createGrocery_success_returnsResponse() = runTest {
        val responseItem = GroceryResponse("1", "Salmon", 500.0, 100.0, 0.0, 65.0, 985.0)
        fakeApiService.createGroceryResult = Response.success(responseItem)

        val result = repository.createGrocery(
            GroceryRequest("Salmon", 500.0, 100.0, 0.0, 65.0)
        )
        assertTrue(result.isSuccess)
        assertEquals(responseItem, result.getOrNull())
    }

    @Test
    fun updateQuantity_success_returnsSuccess() = runTest {
        fakeApiService.updateQuantityResult = Response.success(MessageResponse("Updated"))

        val result = repository.updateQuantity("1", 750.0)
        assertTrue(result.isSuccess)
    }

    @Test
    fun deleteGrocery_success_returnsSuccess() = runTest {
        fakeApiService.deleteGroceryResult = Response.success(MessageResponse("Deleted"))

        val result = repository.deleteGrocery("1")
        assertTrue(result.isSuccess)
    }
}

class FakeGroceryApiService : GroceryApiService {
    var getGroceriesResult: Response<List<GroceryResponse>> = Response.success(emptyList())
    var createGroceryResult: Response<GroceryResponse> = Response.success(
        GroceryResponse("", "", 0.0, 0.0, 0.0, 0.0, 0.0)
    )
    var updateQuantityResult: Response<MessageResponse> = Response.success(MessageResponse(""))
    var deleteGroceryResult: Response<MessageResponse> = Response.success(MessageResponse(""))

    override suspend fun getGroceries(): Response<List<GroceryResponse>> {
        return getGroceriesResult
    }

    override suspend fun createGrocery(request: GroceryRequest): Response<GroceryResponse> {
        return createGroceryResult
    }

    override suspend fun updateQuantity(id: String, request: QuantityRequest): Response<MessageResponse> {
        return updateQuantityResult
    }

    override suspend fun deleteGrocery(id: String): Response<MessageResponse> {
        return deleteGroceryResult
    }
}
