package com.example.mealmateapp

import com.example.mealmateapp.ui.viewmodel.SignUpViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SignUpViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var fakeApi: FakeAuthApiService
    private lateinit var viewModel: SignUpViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeApi = FakeAuthApiService()
        viewModel = SignUpViewModel(fakeApi)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun signup_withEmptyUsername_updatesError() = runTest {
        viewModel.onUsernameChanged("")
        viewModel.onPasswordChanged("password")
        viewModel.onTermsAcceptedChanged(true)
        viewModel.signup()

        assertEquals("Username cannot be empty", viewModel.uiState.value.error)
        assertFalse(viewModel.uiState.value.isSuccess)
    }

    @Test
    fun signup_withEmptyPassword_updatesError() = runTest {
        viewModel.onUsernameChanged("username")
        viewModel.onPasswordChanged("")
        viewModel.onTermsAcceptedChanged(true)
        viewModel.signup()

        assertEquals("Password cannot be empty", viewModel.uiState.value.error)
        assertFalse(viewModel.uiState.value.isSuccess)
    }

    @Test
    fun signup_withoutTermsAccepted_updatesError() = runTest {
        viewModel.onUsernameChanged("username")
        viewModel.onPasswordChanged("password")
        viewModel.onTermsAcceptedChanged(false)
        viewModel.signup()

        assertEquals("You must agree to the Terms and Privacy Policy", viewModel.uiState.value.error)
        assertFalse(viewModel.uiState.value.isSuccess)
    }

    @Test
    fun signup_successful_updatesSuccess() = runTest {
        fakeApi.shouldSucceed = true
        viewModel.onUsernameChanged("john_doe")
        viewModel.onPasswordChanged("password123")
        viewModel.onTermsAcceptedChanged(true)
        viewModel.signup()

        assertFalse(viewModel.uiState.value.isLoading)
        assertTrue(viewModel.uiState.value.isSuccess)
    }

    @Test
    fun signup_failedApi_updatesErrorState() = runTest {
        fakeApi.shouldSucceed = false
        fakeApi.errorJson = "{\"error\":\"Username already exists\"}"
        viewModel.onUsernameChanged("john_doe")
        viewModel.onPasswordChanged("password123")
        viewModel.onTermsAcceptedChanged(true)
        viewModel.signup()

        assertFalse(viewModel.uiState.value.isLoading)
        assertFalse(viewModel.uiState.value.isSuccess)
        assertEquals("Username already exists", viewModel.uiState.value.error)
    }
}
