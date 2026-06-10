package com.example.mealmateapp

import com.example.mealmateapp.data.model.GroceryRequest
import com.example.mealmateapp.data.model.GroceryResponse
import com.example.mealmateapp.domain.repository.GroceryRepository
import com.example.mealmateapp.ui.viewmodel.GroceryViewModel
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
class GroceryViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var fakeRepository: FakeGroceryRepository
    private lateinit var viewModel: GroceryViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeRepository = FakeGroceryRepository()
        viewModel = GroceryViewModel(fakeRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun fetchGroceries_successful_updatesState() = runTest {
        fakeRepository.getGroceriesResult = Result.success(
            listOf(
                GroceryResponse("1", "Fresh Salmon", 500.0, 100.0, 0.0, 65.0, 985.0),
                GroceryResponse("2", "Ripe Avocados", 2.0, 4.0, 17.0, 29.0, 345.0)
            )
        )

        viewModel.fetchGroceries()

        assertFalse(viewModel.uiState.value.isLoading)
        assertNull(viewModel.uiState.value.error)
        assertEquals(2, viewModel.uiState.value.groceries.size)
        assertEquals("Fresh Salmon", viewModel.uiState.value.groceries[0].name)
    }

    @Test
    fun fetchGroceries_failure_updatesErrorState() = runTest {
        fakeRepository.getGroceriesResult = Result.failure(Exception("Network error"))

        viewModel.fetchGroceries()

        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals("Network error", viewModel.uiState.value.error)
        assertTrue(viewModel.uiState.value.groceries.isEmpty())
    }

    @Test
    fun onSearchQueryChanged_filtersListCorrectly() = runTest {
        val list = listOf(
            GroceryResponse("1", "Fresh Salmon", 500.0, 100.0, 0.0, 65.0, 985.0),
            GroceryResponse("2", "Ripe Avocados", 2.0, 4.0, 17.0, 29.0, 345.0),
            GroceryResponse("3", "Greek Yogurt", 1.0, 100.0, 36.0, 0.0, 544.0)
        )
        fakeRepository.getGroceriesResult = Result.success(list)

        viewModel.fetchGroceries()

        // Filter for "salmon" (case-insensitive)
        viewModel.onSearchQueryChanged("salmon")
        assertEquals(1, viewModel.uiState.value.filteredGroceries.size)
        assertEquals("Fresh Salmon", viewModel.uiState.value.filteredGroceries[0].name)

        // Filter for "avocado"
        viewModel.onSearchQueryChanged("avocado")
        assertEquals(1, viewModel.uiState.value.filteredGroceries.size)
        assertEquals("Ripe Avocados", viewModel.uiState.value.filteredGroceries[0].name)

        // Empty search query
        viewModel.onSearchQueryChanged("")
        assertEquals(3, viewModel.uiState.value.filteredGroceries.size)
    }

    @Test
    fun createGrocery_withEmptyName_updatesError() = runTest {
        viewModel.createGrocery("", 500.0, 100.0, 0.0, 65.0)
        assertEquals("Item Name cannot be empty", viewModel.uiState.value.error)
        assertFalse(viewModel.uiState.value.isActionSuccess)
    }

    @Test
    fun createGrocery_withNonPositiveQuantity_updatesError() = runTest {
        viewModel.createGrocery("Apple", 0.0, 0.0, 15.0, 0.0)
        assertEquals("Quantity must be greater than zero", viewModel.uiState.value.error)

        viewModel.createGrocery("Apple", -2.5, 0.0, 15.0, 0.0)
        assertEquals("Quantity must be greater than zero", viewModel.uiState.value.error)
    }

    @Test
    fun createGrocery_withNegativeMacros_updatesError() = runTest {
        viewModel.createGrocery("Apple", 2.0, -1.0, 15.0, 0.0)
        assertEquals("Macronutrients cannot be negative", viewModel.uiState.value.error)

        viewModel.createGrocery("Apple", 2.0, 0.0, -15.0, 0.0)
        assertEquals("Macronutrients cannot be negative", viewModel.uiState.value.error)

        viewModel.createGrocery("Apple", 2.0, 0.0, 15.0, -0.5)
        assertEquals("Macronutrients cannot be negative", viewModel.uiState.value.error)
    }

    @Test
    fun createGrocery_successful_addsToState() = runTest {
        val newItem = GroceryResponse("3", "Apple", 2.0, 0.0, 15.0, 0.0, 60.0)
        fakeRepository.createGroceryResult = Result.success(newItem)

        viewModel.createGrocery("Apple", 2.0, 0.0, 15.0, 0.0)

        assertFalse(viewModel.uiState.value.isLoading)
        assertTrue(viewModel.uiState.value.isActionSuccess)
        assertTrue(viewModel.uiState.value.groceries.any { it.name == "Apple" })
    }

    @Test
    fun updateQuantity_successful_updatesState() = runTest {
        val initialList = listOf(
            GroceryResponse("1", "Fresh Salmon", 500.0, 100.0, 0.0, 65.0, 985.0)
        )
        fakeRepository.getGroceriesResult = Result.success(initialList)
        viewModel.fetchGroceries()

        fakeRepository.updateQuantityResult = Result.success(Unit)

        viewModel.updateQuantity("1", 750.0)

        assertFalse(viewModel.uiState.value.isLoading)
        assertTrue(viewModel.uiState.value.isActionSuccess)
        assertEquals(750.0, viewModel.uiState.value.groceries[0].quantity, 0.0)
    }

    @Test
    fun updateQuantity_negativeQuantity_updatesError() = runTest {
        viewModel.updateQuantity("1", -10.0)
        assertEquals("Quantity cannot be negative", viewModel.uiState.value.error)
        assertFalse(viewModel.uiState.value.isActionSuccess)
    }

    @Test
    fun deleteGrocery_successful_updatesState() = runTest {
        val initialList = listOf(
            GroceryResponse("1", "Fresh Salmon", 500.0, 100.0, 0.0, 65.0, 985.0)
        )
        fakeRepository.getGroceriesResult = Result.success(initialList)
        viewModel.fetchGroceries()

        fakeRepository.deleteGroceryResult = Result.success(Unit)

        viewModel.deleteGrocery("1")

        assertFalse(viewModel.uiState.value.isLoading)
        assertTrue(viewModel.uiState.value.isActionSuccess)
        assertTrue(viewModel.uiState.value.groceries.isEmpty())
    }
}

class FakeGroceryRepository : GroceryRepository {
    var getGroceriesResult: Result<List<GroceryResponse>> = Result.success(emptyList())
    var createGroceryResult: Result<GroceryResponse> = Result.success(
        GroceryResponse("", "", 0.0, 0.0, 0.0, 0.0, 0.0)
    )
    var updateQuantityResult: Result<Unit> = Result.success(Unit)
    var deleteGroceryResult: Result<Unit> = Result.success(Unit)

    override suspend fun getGroceries(): Result<List<GroceryResponse>> {
        return getGroceriesResult
    }

    override suspend fun createGrocery(request: GroceryRequest): Result<GroceryResponse> {
        return createGroceryResult
    }

    override suspend fun updateQuantity(id: String, quantity: Double): Result<Unit> {
        return updateQuantityResult
    }

    override suspend fun deleteGrocery(id: String): Result<Unit> {
        return deleteGroceryResult
    }
}
