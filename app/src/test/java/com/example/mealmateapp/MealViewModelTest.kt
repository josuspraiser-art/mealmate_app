package com.example.mealmateapp

import com.example.mealmateapp.data.model.DailyNutritionResponse
import com.example.mealmateapp.data.model.GroceryResponse
import com.example.mealmateapp.data.model.MealRequest
import com.example.mealmateapp.data.model.MealResponse
import com.example.mealmateapp.data.model.PrepareMealResponse
import com.example.mealmateapp.data.model.RecipeIngredientResponse
import com.example.mealmateapp.data.model.RecipeRequest
import com.example.mealmateapp.data.model.RecipeResponse
import com.example.mealmateapp.domain.repository.GroceryRepository
import com.example.mealmateapp.domain.repository.MealRepository
import com.example.mealmateapp.domain.repository.RecipeRepository
import com.example.mealmateapp.ui.viewmodel.MealViewModel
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
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class MealViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var fakeMealRepository: FakeMealRepository
    private lateinit var fakeRecipeRepository: FakeRecipeRepository
    private lateinit var fakeGroceryRepository: FakeGroceryRepositoryForMeals
    private lateinit var viewModel: MealViewModel

    private val sampleGroceries = listOf(
        GroceryResponse("g1", "Avocado", 1.0, 2.0, 8.0, 15.0, 160.0), // 1 Avocado left
        GroceryResponse("g2", "Eggs", 0.0, 6.0, 1.0, 5.0, 73.0)      // 0 Eggs left
    )

    private val sampleRecipes = listOf(
        RecipeResponse(
            id = "r1",
            name = "Avocado Toast",
            type = "VEG",
            ingredients = listOf(
                RecipeIngredientResponse("g1", "Avocado", 1.0)
            )
        ),
        RecipeResponse(
            id = "r2",
            name = "Egg Toast",
            type = "NON_VEG",
            ingredients = listOf(
                RecipeIngredientResponse("g1", "Avocado", 1.0),
                RecipeIngredientResponse("g2", "Eggs", 2.0)
            )
        )
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeMealRepository = FakeMealRepository()
        fakeRecipeRepository = FakeRecipeRepository()
        fakeGroceryRepository = FakeGroceryRepositoryForMeals()

        fakeGroceryRepository.getGroceriesResult = Result.success(sampleGroceries)
        fakeRecipeRepository.getRecipesResult = Result.success(sampleRecipes)
        fakeMealRepository.getMealsResult = Result.success(emptyList())
        fakeMealRepository.getDailyNutritionResult = Result.success(DailyNutritionResponse(0.0, 0.0, 0.0, 0.0))

        viewModel = MealViewModel(fakeMealRepository, fakeRecipeRepository, fakeGroceryRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun init_setsSelectedDateToTodayAndCalculatesPills() = runTest {
        val today = LocalDate.now()
        assertEquals(today, viewModel.uiState.value.selectedDate)
        assertEquals(5, viewModel.uiState.value.datePills.size)
        assertEquals(today.minusDays(2), viewModel.uiState.value.datePills[0])
        assertEquals(today.plusDays(2), viewModel.uiState.value.datePills[4])
    }

    @Test
    fun selectDate_updatesSelectedDateAndPillsAndReloads() = runTest {
        val newDate = LocalDate.now().plusDays(5)
        viewModel.selectDate(newDate)

        assertEquals(newDate, viewModel.uiState.value.selectedDate)
        assertEquals(5, viewModel.uiState.value.datePills.size)
        assertEquals(newDate.minusDays(2), viewModel.uiState.value.datePills[0])
        assertEquals(newDate.plusDays(2), viewModel.uiState.value.datePills[4])
    }

    @Test
    fun selectRecipe_allIngredientsInStock_noWarnings() = runTest {
        // Avocado Toast requires 1 Avocado. We have 1 Avocado.
        viewModel.selectRecipe(sampleRecipes[0])

        assertTrue(viewModel.uiState.value.missingIngredients.isEmpty())
        assertEquals(sampleRecipes[0], viewModel.uiState.value.selectedRecipe)
    }

    @Test
    fun selectRecipe_ingredientsUnderstocked_triggersWarning() = runTest {
        // Egg Toast requires 1 Avocado (we have 1) and 2 Eggs (we have 0).
        viewModel.selectRecipe(sampleRecipes[1])

        val missing = viewModel.uiState.value.missingIngredients
        assertEquals(1, missing.size)
        assertEquals("Eggs", missing[0].name)
        assertEquals(2.0, missing[0].required, 0.001)
        assertEquals(0.0, missing[0].available, 0.001)
    }

    @Test
    fun selectMealType_updatesTypeInState() = runTest {
        viewModel.selectMealType("LUNCH")
        assertEquals("LUNCH", viewModel.uiState.value.selectedMealType)
    }

    @Test
    fun prepareMeal_success_resetsSelectionAndRefreshes() = runTest {
        viewModel.selectRecipe(sampleRecipes[0])
        viewModel.selectMealType("BREAKFAST")

        fakeMealRepository.prepareMealResult = Result.success(PrepareMealResponse("m1", "PREPARED"))
        fakeMealRepository.getMealsResult = Result.success(listOf(MealResponse("m1", "BREAKFAST", "Avocado Toast")))

        viewModel.prepareMeal()

        assertFalse(viewModel.uiState.value.isLoading)
        assertNull(viewModel.uiState.value.error)
        assertTrue(viewModel.uiState.value.isActionSuccess)
        assertNull(viewModel.uiState.value.selectedRecipe)
        assertEquals(1, viewModel.uiState.value.meals.size)
        assertEquals("Avocado Toast", viewModel.uiState.value.meals[0].recipeName)
    }

    @Test
    fun deleteMeal_success_triggersDeleteAndRefreshes() = runTest {
        fakeMealRepository.deleteMealResult = Result.success(Unit)
        fakeMealRepository.getMealsResult = Result.success(emptyList())

        viewModel.deleteMeal("m1")

        assertFalse(viewModel.uiState.value.isLoading)
        assertTrue(viewModel.uiState.value.isActionSuccess)
        assertTrue(viewModel.uiState.value.meals.isEmpty())
    }
}

class FakeMealRepository : MealRepository {
    var prepareMealResult: Result<PrepareMealResponse> = Result.success(PrepareMealResponse("", ""))
    var getMealsResult: Result<List<MealResponse>> = Result.success(emptyList())
    var deleteMealResult: Result<Unit> = Result.success(Unit)
    var getDailyNutritionResult: Result<DailyNutritionResponse> = Result.success(DailyNutritionResponse(0.0, 0.0, 0.0, 0.0))

    override suspend fun prepareMeal(request: MealRequest): Result<PrepareMealResponse> = prepareMealResult

    override suspend fun getMeals(date: String): Result<List<MealResponse>> = getMealsResult

    override suspend fun deleteMeal(id: String): Result<Unit> = deleteMealResult

    override suspend fun getDailyNutrition(date: String): Result<DailyNutritionResponse> = getDailyNutritionResult
}

class FakeGroceryRepositoryForMeals : GroceryRepository {
    var getGroceriesResult: Result<List<GroceryResponse>> = Result.success(emptyList())
    override suspend fun getGroceries(): Result<List<GroceryResponse>> = getGroceriesResult
    override suspend fun updateQuantity(id: String, quantity: Double): Result<Unit> = Result.success(Unit)
    override suspend fun deleteGrocery(id: String): Result<Unit> = Result.success(Unit)
    override suspend fun createGrocery(request: com.example.mealmateapp.data.model.GroceryRequest): Result<GroceryResponse> =
        Result.success(GroceryResponse("", "", 0.0, 0.0, 0.0, 0.0, 0.0))
}
