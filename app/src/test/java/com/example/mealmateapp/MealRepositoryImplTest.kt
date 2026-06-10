package com.example.mealmateapp

import com.example.mealmateapp.data.api.MealApiService
import com.example.mealmateapp.data.model.DailyNutritionResponse
import com.example.mealmateapp.data.model.MealRequest
import com.example.mealmateapp.data.model.MealResponse
import com.example.mealmateapp.data.model.MessageResponse
import com.example.mealmateapp.data.model.PrepareMealResponse
import com.example.mealmateapp.data.repository.MealRepositoryImpl
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Response

class MealRepositoryImplTest {

    private lateinit var fakeApiService: FakeMealApiService
    private lateinit var repository: MealRepositoryImpl

    @Before
    fun setUp() {
        fakeApiService = FakeMealApiService()
        repository = MealRepositoryImpl(fakeApiService)
    }

    @Test
    fun prepareMeal_success_returnsResponse() = runTest {
        val expected = PrepareMealResponse("meal1", "PREPARED")
        fakeApiService.prepareMealResult = Response.success(expected)

        val result = repository.prepareMeal(MealRequest("2026-06-08", "BREAKFAST", "recipe1"))
        assertTrue(result.isSuccess)
        assertEquals(expected, result.getOrNull())
    }

    @Test
    fun prepareMeal_error_returnsFailureWithParsedMessage() = runTest {
        val errorJson = "{\"error\":\"Insufficient inventory for Eggs\"}"
        fakeApiService.prepareMealResult = Response.error(409, errorJson.toResponseBody(null))

        val result = repository.prepareMeal(MealRequest("2026-06-08", "BREAKFAST", "recipe1"))
        assertTrue(result.isFailure)
        assertEquals("Insufficient inventory for Eggs", result.exceptionOrNull()?.message)
    }

    @Test
    fun getMeals_success_returnsList() = runTest {
        val list = listOf(
            MealResponse("meal1", "BREAKFAST", "Oatmeal")
        )
        fakeApiService.getMealsResult = Response.success(list)

        val result = repository.getMeals("2026-06-08")
        assertTrue(result.isSuccess)
        assertEquals(list, result.getOrNull())
    }

    @Test
    fun deleteMeal_success_returnsSuccess() = runTest {
        fakeApiService.deleteMealResult = Response.success(MessageResponse("Deleted successfully"))

        val result = repository.deleteMeal("meal1")
        assertTrue(result.isSuccess)
    }

    @Test
    fun getDailyNutrition_success_returnsResponse() = runTest {
        val expected = DailyNutritionResponse(712.0, 40.0, 84.0, 24.0)
        fakeApiService.getDailyNutritionResult = Response.success(expected)

        val result = repository.getDailyNutrition("2026-06-08")
        assertTrue(result.isSuccess)
        assertEquals(expected, result.getOrNull())
    }
}

class FakeMealApiService : MealApiService {
    var prepareMealResult: Response<PrepareMealResponse> = Response.success(PrepareMealResponse("", ""))
    var getMealsResult: Response<List<MealResponse>> = Response.success(emptyList())
    var deleteMealResult: Response<MessageResponse> = Response.success(MessageResponse(""))
    var getDailyNutritionResult: Response<DailyNutritionResponse> = Response.success(DailyNutritionResponse(0.0, 0.0, 0.0, 0.0))

    override suspend fun prepareMeal(request: MealRequest): Response<PrepareMealResponse> = prepareMealResult

    override suspend fun getMeals(date: String): Response<List<MealResponse>> = getMealsResult

    override suspend fun deleteMeal(id: String): Response<MessageResponse> = deleteMealResult

    override suspend fun getDailyNutrition(date: String): Response<DailyNutritionResponse> = getDailyNutritionResult
}
