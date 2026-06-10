package com.example.mealmateapp

import com.example.mealmateapp.data.model.GroceryResponse
import com.example.mealmateapp.data.model.RecipeIngredientRequest
import com.example.mealmateapp.data.model.RecipeIngredientResponse
import com.example.mealmateapp.data.model.RecipeRequest
import com.example.mealmateapp.data.model.RecipeResponse
import com.example.mealmateapp.domain.repository.GroceryRepository
import com.example.mealmateapp.domain.repository.RecipeRepository
import com.example.mealmateapp.ui.viewmodel.RecipeViewModel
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
class RecipeViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var fakeRecipeRepository: FakeRecipeRepository
    private lateinit var fakeGroceryRepository: FakeGroceryRepository
    private lateinit var viewModel: RecipeViewModel

    private val sampleGroceries = listOf(
        GroceryResponse("g1", "Rolled Oats", 10.0, 12.0, 60.0, 7.0, 351.0),
        GroceryResponse("g2", "Blueberries", 5.0, 1.0, 14.0, 0.0, 60.0),
        GroceryResponse("g3", "Peanut Butter", 2.0, 25.0, 20.0, 50.0, 630.0)
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeRecipeRepository = FakeRecipeRepository()
        fakeGroceryRepository = FakeGroceryRepository()
        fakeGroceryRepository.getGroceriesResult = Result.success(sampleGroceries)
        viewModel = RecipeViewModel(fakeRecipeRepository, fakeGroceryRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun loadData_successful_mapsMacrosAndCalculations() = runTest {
        val sampleRecipes = listOf(
            RecipeResponse(
                id = "r1",
                name = "Morning Oats",
                type = "VEG",
                ingredients = listOf(
                    RecipeIngredientResponse("g1", "Rolled Oats", 2.0),
                    RecipeIngredientResponse("g2", "Blueberries", 1.5)
                )
            )
        )
        fakeRecipeRepository.getRecipesResult = Result.success(sampleRecipes)

        viewModel.loadData()

        assertFalse(viewModel.uiState.value.isLoading)
        assertNull(viewModel.uiState.value.error)
        assertEquals(1, viewModel.uiState.value.recipes.size)

        val recipeUi = viewModel.uiState.value.filteredRecipes[0]
        assertEquals("Morning Oats", recipeUi.name)
        // Protein: (12.0 * 2.0) + (1.0 * 1.5) = 24.0 + 1.5 = 25.5
        assertEquals(25.5, recipeUi.protein, 0.001)
        // Carbs: (60.0 * 2.0) + (14.0 * 1.5) = 120.0 + 21.0 = 141.0
        assertEquals(141.0, recipeUi.carbohydrates, 0.001)
        // Fat: (7.0 * 2.0) + (0.0 * 1.5) = 14.0
        assertEquals(14.0, recipeUi.fat, 0.001)
        // Calories: (351.0 * 2.0) + (60.0 * 1.5) = 702.0 + 90.0 = 792.0
        assertEquals(792.0, recipeUi.calories, 0.001)
    }

    @Test
    fun loadData_groceriesFailure_updatesError() = runTest {
        fakeGroceryRepository.getGroceriesResult = Result.failure(Exception("Pantry error"))

        viewModel.loadData()

        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals("Pantry error", viewModel.uiState.value.error)
        assertTrue(viewModel.uiState.value.filteredRecipes.isEmpty())
    }

    @Test
    fun loadData_recipesFailure_updatesError() = runTest {
        fakeRecipeRepository.getRecipesResult = Result.failure(Exception("Recipes error"))

        viewModel.loadData()

        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals("Recipes error", viewModel.uiState.value.error)
        assertTrue(viewModel.uiState.value.filteredRecipes.isEmpty())
    }

    @Test
    fun onSearchQueryChanged_filtersListCorrectly() = runTest {
        val sampleRecipes = listOf(
            RecipeResponse("r1", "Morning Oats", "VEG", emptyList()),
            RecipeResponse("r2", "Grilled Salmon", "NON_VEG", emptyList())
        )
        fakeRecipeRepository.getRecipesResult = Result.success(sampleRecipes)
        viewModel.loadData()

        viewModel.onSearchQueryChanged("salmon")
        assertEquals(1, viewModel.uiState.value.filteredRecipes.size)
        assertEquals("Grilled Salmon", viewModel.uiState.value.filteredRecipes[0].name)

        viewModel.onSearchQueryChanged("")
        assertEquals(2, viewModel.uiState.value.filteredRecipes.size)
    }

    @Test
    fun createRecipe_emptyName_updatesError() = runTest {
        viewModel.createRecipe("", "VEG", listOf(RecipeIngredientRequest("g1", 1.0)))
        assertEquals("Recipe Name cannot be empty", viewModel.uiState.value.error)
    }

    @Test
    fun createRecipe_emptyIngredients_updatesError() = runTest {
        viewModel.createRecipe("Oats", "VEG", emptyList())
        assertEquals("Recipe ingredients list cannot be empty", viewModel.uiState.value.error)
    }

    @Test
    fun createRecipe_invalidQuantity_updatesError() = runTest {
        viewModel.createRecipe("Oats", "VEG", listOf(RecipeIngredientRequest("g1", 0.0)))
        assertEquals("Ingredient quantity must be greater than zero", viewModel.uiState.value.error)

        viewModel.createRecipe("Oats", "VEG", listOf(RecipeIngredientRequest("g1", -2.5)))
        assertEquals("Ingredient quantity must be greater than zero", viewModel.uiState.value.error)
    }

    @Test
    fun createRecipe_duplicateName_updatesError() = runTest {
        val sampleRecipes = listOf(
            RecipeResponse("r1", "Morning Oats", "VEG", emptyList())
        )
        fakeRecipeRepository.getRecipesResult = Result.success(sampleRecipes)
        viewModel.loadData()

        viewModel.createRecipe("Morning Oats", "VEG", listOf(RecipeIngredientRequest("g1", 1.0)))
        assertEquals("Recipe with name 'Morning Oats' already exists", viewModel.uiState.value.error)
    }

    @Test
    fun createRecipe_success_savesToState() = runTest {
        val created = RecipeResponse("r3", "Deluxe Oats", "VEG", emptyList())
        fakeRecipeRepository.createRecipeResult = Result.success(created)

        viewModel.createRecipe("Deluxe Oats", "VEG", listOf(RecipeIngredientRequest("g1", 1.0)))

        assertFalse(viewModel.uiState.value.isLoading)
        assertTrue(viewModel.uiState.value.isActionSuccess)
        assertTrue(viewModel.uiState.value.recipes.any { it.name == "Deluxe Oats" })
    }

    @Test
    fun updateRecipe_duplicateNameExcludingCurrentId_updatesError() = runTest {
        val sampleRecipes = listOf(
            RecipeResponse("r1", "Morning Oats", "VEG", emptyList()),
            RecipeResponse("r2", "Berry Bowl", "VEG", emptyList())
        )
        fakeRecipeRepository.getRecipesResult = Result.success(sampleRecipes)
        viewModel.loadData()

        // updating "r2" to "Morning Oats" should fail because r1 is named "Morning Oats"
        viewModel.updateRecipe("r2", "Morning Oats", "VEG", listOf(RecipeIngredientRequest("g1", 1.0)))
        assertEquals("Recipe with name 'Morning Oats' already exists", viewModel.uiState.value.error)

        // updating "r2" to "Berry Bowl Deluxe" should succeed
        fakeRecipeRepository.updateRecipeResult = Result.success(Unit)
        viewModel.updateRecipe("r2", "Berry Bowl Deluxe", "VEG", listOf(RecipeIngredientRequest("g1", 1.0)))
        assertTrue(viewModel.uiState.value.isActionSuccess)
    }

    @Test
    fun deleteRecipe_success_updatesState() = runTest {
        val sampleRecipes = listOf(
            RecipeResponse("r1", "Morning Oats", "VEG", emptyList())
        )
        fakeRecipeRepository.getRecipesResult = Result.success(sampleRecipes)
        viewModel.loadData()

        fakeRecipeRepository.deleteRecipeResult = Result.success(Unit)

        viewModel.deleteRecipe("r1")

        assertFalse(viewModel.uiState.value.isLoading)
        assertTrue(viewModel.uiState.value.isActionSuccess)
        assertTrue(viewModel.uiState.value.recipes.isEmpty())
    }
}

class FakeRecipeRepository : RecipeRepository {
    var getRecipesResult: Result<List<RecipeResponse>> = Result.success(emptyList())
    var createRecipeResult: Result<RecipeResponse> = Result.success(
        RecipeResponse("", "")
    )
    var updateRecipeResult: Result<Unit> = Result.success(Unit)
    var deleteRecipeResult: Result<Unit> = Result.success(Unit)

    override suspend fun getRecipes(): Result<List<RecipeResponse>> = getRecipesResult

    override suspend fun createRecipe(request: RecipeRequest): Result<RecipeResponse> = createRecipeResult

    override suspend fun updateRecipe(id: String, request: RecipeRequest): Result<Unit> = updateRecipeResult

    override suspend fun deleteRecipe(id: String): Result<Unit> = deleteRecipeResult
}
