package com.example.mealmateapp

import com.example.mealmateapp.data.api.DashboardApiService
import com.example.mealmateapp.data.model.DailyNutritionResponse
import com.example.mealmateapp.data.model.DashboardResponse
import com.example.mealmateapp.data.model.InventorySummary
import com.example.mealmateapp.data.model.MealResponse
import com.example.mealmateapp.data.repository.DashboardRepositoryImpl
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Response

class DashboardRepositoryImplTest {

    private lateinit var fakeApiService: FakeDashboardApiService
    private lateinit var repository: DashboardRepositoryImpl

    @Before
    fun setUp() {
        fakeApiService = FakeDashboardApiService()
        repository = DashboardRepositoryImpl(fakeApiService)
    }

    @Test
    fun getDashboardData_success_returnsResponse() = runTest {
        val daily = DailyNutritionResponse(1840.0, 142.0, 180.0, 36.0)
        val inventory = listOf(InventorySummary("Whole Milk", 1.5))
        val responseBody = DashboardResponse(
            todayMeals = emptyList(),
            dailyNutrition = daily,
            weeklyNutrition = daily,
            remainingInventory = inventory
        )
        fakeApiService.getDashboardResult = Response.success(responseBody)

        val result = repository.getDashboardData("2026-06-08")
        assertTrue(result.isSuccess)
        assertEquals(responseBody, result.getOrNull())
    }

    @Test
    fun getDashboardData_error_returnsFailureWithParsedMessage() = runTest {
        val errorJson = "{\"error\":\"Missing token\"}"
        fakeApiService.getDashboardResult = Response.error(401, errorJson.toResponseBody(null))

        val result = repository.getDashboardData("2026-06-08")
        assertTrue(result.isFailure)
        assertEquals("Missing token", result.exceptionOrNull()?.message)
    }

    @Test
    fun getRolling30DayNutrition_success_returnsResponse() = runTest {
        val daily = DailyNutritionResponse(1840.0, 142.0, 180.0, 36.0)
        fakeApiService.getRollingResult = Response.success(daily)

        val result = repository.getRolling30DayNutrition("2026-06-08")
        assertTrue(result.isSuccess)
        assertEquals(daily, result.getOrNull())
    }

    @Test
    fun getRolling30DayNutrition_error_returnsFailure() = runTest {
        val errorJson = "{\"error\":\"Fatal database error\"}"
        fakeApiService.getRollingResult = Response.error(500, errorJson.toResponseBody(null))

        val result = repository.getRolling30DayNutrition("2026-06-08")
        assertTrue(result.isFailure)
        assertEquals("Fatal database error", result.exceptionOrNull()?.message)
    }
}

class FakeDashboardApiService : DashboardApiService {
    var getDashboardResult: Response<DashboardResponse> = Response.success(
        DashboardResponse(
            todayMeals = emptyList(),
            dailyNutrition = DailyNutritionResponse(0.0, 0.0, 0.0, 0.0),
            weeklyNutrition = DailyNutritionResponse(0.0, 0.0, 0.0, 0.0),
            remainingInventory = emptyList()
        )
    )
    var getRollingResult: Response<DailyNutritionResponse> = Response.success(
        DailyNutritionResponse(0.0, 0.0, 0.0, 0.0)
    )

    override suspend fun getDashboard(date: String?): Response<DashboardResponse> {
        return getDashboardResult
    }

    override suspend fun getRolling30DaysNutrition(date: String?): Response<DailyNutritionResponse> {
        return getRollingResult
    }
}
