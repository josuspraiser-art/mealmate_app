package com.example.mealmateapp

import com.example.mealmateapp.data.model.DailyNutritionResponse
import com.example.mealmateapp.data.model.DashboardResponse
import com.example.mealmateapp.data.model.GroceryRequest
import com.example.mealmateapp.data.model.GroceryResponse
import com.example.mealmateapp.data.model.InventorySummary
import com.example.mealmateapp.data.model.MealResponse
import com.example.mealmateapp.data.model.RecipeIngredientResponse
import com.example.mealmateapp.data.model.RecipeRequest
import com.example.mealmateapp.data.model.RecipeResponse
import com.example.mealmateapp.domain.repository.DashboardRepository
import com.example.mealmateapp.domain.repository.GroceryRepository
import com.example.mealmateapp.domain.repository.RecipeRepository
import com.example.mealmateapp.ui.viewmodel.DashboardViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var fakeDashboardRepository: DashboardFakeDashboardRepository
    private lateinit var fakeRecipeRepository: DashboardFakeRecipeRepository
    private lateinit var fakeGroceryRepository: DashboardFakeGroceryRepository
    private lateinit var viewModel: DashboardViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeDashboardRepository = DashboardFakeDashboardRepository()
        fakeRecipeRepository = DashboardFakeRecipeRepository()
        fakeGroceryRepository = DashboardFakeGroceryRepository()
    }

    private fun initViewModel() {
        viewModel = DashboardViewModel(
            fakeDashboardRepository,
            fakeRecipeRepository,
            fakeGroceryRepository
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun loadData_success_updatesStateWithEnrichedMealsAndLowStock() = runTest {
        // Prepare mock data
        val sampleRecipes = listOf(
            RecipeResponse(
                "1", "Avocado Bowl", "VEG",
                listOf(RecipeIngredientResponse("g1", "Avocado", 1.5))
            )
        )
        val sampleGroceries = listOf(
            GroceryResponse("g1", "Avocado", 100.0, 10.0, 2.0, 15.0, 150.0)
        )
        val sampleMeals = listOf(
            MealResponse("m1", "BREAKFAST", "Avocado Bowl")
        )
        val sampleInventory = listOf(
            InventorySummary("Whole Milk", 1.2),
            InventorySummary("Greek Yogurt", 0.8),
            InventorySummary("Brown Rice", 4.0)
        )

        fakeRecipeRepository.getRecipesResult = Result.success(sampleRecipes)
        fakeGroceryRepository.getGroceriesResult = Result.success(sampleGroceries)
        fakeDashboardRepository.getDashboardDataResult = Result.success(
            DashboardResponse(
                todayMeals = sampleMeals,
                dailyNutrition = DailyNutritionResponse(1840.0, 142.0, 180.0, 36.0),
                weeklyNutrition = DailyNutritionResponse(12450.0, 800.0, 1300.0, 240.0),
                remainingInventory = sampleInventory
            )
        )
        fakeDashboardRepository.getRollingResult = Result.success(
            DailyNutritionResponse(1840.0, 142.0, 180.0, 36.0)
        )

        initViewModel()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNull(state.error)

        // Verify Daily & Weekly nutrition mapping
        assertEquals(1840.0, state.dailyNutrition.calories, 0.0)
        assertEquals(12450.0, state.weeklyNutrition.calories, 0.0)

        // Verify Enriched Meals
        assertEquals(1, state.todayMeals.size)
        val enriched = state.todayMeals[0]
        assertEquals("m1", enriched.mealId)
        assertEquals("BREAKFAST", enriched.mealType)
        assertEquals("Avocado Bowl", enriched.recipeName)
        assertEquals("VEG", enriched.recipeType)
        // 1.5 qty * 150 calories = 225.0
        assertEquals(225.0, enriched.calories, 0.0)

        // Verify Low Stock Alerts (quantity <= 1.5)
        // Milk (1.2 <= 1.5) -> low stock, Yogurt (0.8 <= 1.5) -> low stock
        assertEquals(2, state.lowStockAlerts.size)
        assertEquals("Whole Milk", state.lowStockAlerts[0].name)
        assertEquals("500ml", state.lowStockAlerts[0].unitLabel) // Milk matches "500ml"
        assertEquals("Greek Yogurt", state.lowStockAlerts[1].name)
        assertEquals("150g", state.lowStockAlerts[1].unitLabel) // Yogurt matches "150g"

        // Verify Pantry Essentials
        // Brown Rice qty = 4.0, maxCap = 5.0 -> 80% percentage, status GREEN, formatted "4.0 KG"
        assertEquals(3, state.pantryEssentials.size)
        val riceEssential = state.pantryEssentials.first { it.name == "Brown Rice" }
        assertEquals(80, riceEssential.percentage)
        assertEquals("GREEN", riceEssential.statusColor)
        assertEquals("4.0 KG", riceEssential.formattedQuantity)

        val milkEssential = state.pantryEssentials.first { it.name == "Whole Milk" }
        assertEquals(24, milkEssential.percentage) // 1.2 / 5.0 * 100
        assertEquals("GREEN", milkEssential.statusColor) // quantity 1.2 >= 1.0
        assertEquals("1.2 LITERS", milkEssential.formattedQuantity)
    }

    @Test
    fun loadData_recipeFailure_updatesError() = runTest {
        fakeRecipeRepository.getRecipesResult = Result.failure(Exception("Recipes failure"))
        initViewModel()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals("Recipes failure", state.error)
    }

    @Test
    fun loadData_groceryFailure_updatesError() = runTest {
        fakeRecipeRepository.getRecipesResult = Result.success(emptyList())
        fakeGroceryRepository.getGroceriesResult = Result.failure(Exception("Groceries failure"))
        initViewModel()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals("Groceries failure", state.error)
    }

    @Test
    fun loadData_dashboardFailure_updatesError() = runTest {
        fakeRecipeRepository.getRecipesResult = Result.success(emptyList())
        fakeGroceryRepository.getGroceriesResult = Result.success(emptyList())
        fakeDashboardRepository.getDashboardDataResult = Result.failure(Exception("Dashboard failure"))
        initViewModel()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals("Dashboard failure", state.error)
    }
}

class DashboardFakeDashboardRepository : DashboardRepository {
    var getDashboardDataResult: Result<DashboardResponse> = Result.success(
        DashboardResponse(
            todayMeals = emptyList(),
            dailyNutrition = DailyNutritionResponse(0.0, 0.0, 0.0, 0.0),
            weeklyNutrition = DailyNutritionResponse(0.0, 0.0, 0.0, 0.0),
            remainingInventory = emptyList()
        )
    )
    var getRollingResult: Result<DailyNutritionResponse> = Result.success(
        DailyNutritionResponse(0.0, 0.0, 0.0, 0.0)
    )

    override suspend fun getDashboardData(date: String?): Result<DashboardResponse> {
        return getDashboardDataResult
    }

    override suspend fun getRolling30DayNutrition(date: String?): Result<DailyNutritionResponse> {
        return getRollingResult
    }
}

class DashboardFakeRecipeRepository : RecipeRepository {
    var getRecipesResult: Result<List<RecipeResponse>> = Result.success(emptyList())

    override suspend fun getRecipes(): Result<List<RecipeResponse>> {
        return getRecipesResult
    }

    override suspend fun createRecipe(request: RecipeRequest): Result<RecipeResponse> {
        return Result.failure(Exception("Not implemented"))
    }

    override suspend fun updateRecipe(id: String, request: RecipeRequest): Result<Unit> {
        return Result.failure(Exception("Not implemented"))
    }

    override suspend fun deleteRecipe(id: String): Result<Unit> {
        return Result.failure(Exception("Not implemented"))
    }
}

class DashboardFakeGroceryRepository : GroceryRepository {
    var getGroceriesResult: Result<List<GroceryResponse>> = Result.success(emptyList())

    override suspend fun getGroceries(): Result<List<GroceryResponse>> {
        return getGroceriesResult
    }

    override suspend fun createGrocery(request: GroceryRequest): Result<GroceryResponse> {
        return Result.failure(Exception("Not implemented"))
    }

    override suspend fun updateQuantity(id: String, quantity: Double): Result<Unit> {
        return Result.failure(Exception("Not implemented"))
    }

    override suspend fun deleteGrocery(id: String): Result<Unit> {
        return Result.failure(Exception("Not implemented"))
    }
}
