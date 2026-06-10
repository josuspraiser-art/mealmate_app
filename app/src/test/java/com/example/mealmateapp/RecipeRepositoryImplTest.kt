package com.example.mealmateapp

import com.example.mealmateapp.data.api.RecipeApiService
import com.example.mealmateapp.data.model.MessageResponse
import com.example.mealmateapp.data.model.RecipeIngredientRequest
import com.example.mealmateapp.data.model.RecipeRequest
import com.example.mealmateapp.data.model.RecipeResponse
import com.example.mealmateapp.data.repository.RecipeRepositoryImpl
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Response

class RecipeRepositoryImplTest {

    private lateinit var fakeApiService: FakeRecipeApiService
    private lateinit var repository: RecipeRepositoryImpl

    @Before
    fun setUp() {
        fakeApiService = FakeRecipeApiService()
        repository = RecipeRepositoryImpl(fakeApiService)
    }

    @Test
    fun getRecipes_success_returnsList() = runTest {
        val list = listOf(
            RecipeResponse("r1", "Egg Toast", "NON_VEG", emptyList())
        )
        fakeApiService.getRecipesResult = Response.success(list)

        val result = repository.getRecipes()
        assertTrue(result.isSuccess)
        assertEquals(list, result.getOrNull())
    }

    @Test
    fun getRecipes_error_returnsFailureWithParsedMessage() = runTest {
        val errorJson = "{\"error\":\"Recipe book access restricted\"}"
        fakeApiService.getRecipesResult = Response.error(403, errorJson.toResponseBody(null))

        val result = repository.getRecipes()
        assertTrue(result.isFailure)
        assertEquals("Recipe book access restricted", result.exceptionOrNull()?.message)
    }

    @Test
    fun createRecipe_success_returnsResponse() = runTest {
        val created = RecipeResponse("r1", "Egg Toast", "NON_VEG", emptyList())
        fakeApiService.createRecipeResult = Response.success(created)

        val result = repository.createRecipe(
            RecipeRequest("Egg Toast", "NON_VEG", listOf(RecipeIngredientRequest("g1", 2.0)))
        )
        assertTrue(result.isSuccess)
        assertEquals(created, result.getOrNull())
    }

    @Test
    fun updateRecipe_success_returnsSuccess() = runTest {
        fakeApiService.updateRecipeResult = Response.success(MessageResponse("Recipe updated"))

        val result = repository.updateRecipe(
            "r1",
            RecipeRequest("Egg Toast", "NON_VEG", listOf(RecipeIngredientRequest("g1", 2.0)))
        )
        assertTrue(result.isSuccess)
    }

    @Test
    fun deleteRecipe_success_returnsSuccess() = runTest {
        fakeApiService.deleteRecipeResult = Response.success(MessageResponse("Recipe deleted"))

        val result = repository.deleteRecipe("r1")
        assertTrue(result.isSuccess)
    }
}

class FakeRecipeApiService : RecipeApiService {
    var getRecipesResult: Response<List<RecipeResponse>> = Response.success(emptyList())
    var createRecipeResult: Response<RecipeResponse> = Response.success(RecipeResponse("", ""))
    var updateRecipeResult: Response<MessageResponse> = Response.success(MessageResponse(""))
    var deleteRecipeResult: Response<MessageResponse> = Response.success(MessageResponse(""))

    override suspend fun getRecipes(): Response<List<RecipeResponse>> = getRecipesResult

    override suspend fun createRecipe(request: RecipeRequest): Response<RecipeResponse> = createRecipeResult

    override suspend fun updateRecipe(id: String, request: RecipeRequest): Response<MessageResponse> = updateRecipeResult

    override suspend fun deleteRecipe(id: String): Response<MessageResponse> = deleteRecipeResult
}
