package com.example.mealmateapp

import com.example.mealmateapp.data.api.AuthApiService
import com.example.mealmateapp.data.model.AuthRequest
import com.example.mealmateapp.data.model.AuthResponse
import com.example.mealmateapp.data.model.MessageResponse
import com.example.mealmateapp.data.session.SessionManager
import com.example.mealmateapp.ui.viewmodel.LoginViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Response

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var fakeApi: FakeAuthApiService
    private lateinit var sessionManager: SessionManager
    private lateinit var viewModel: LoginViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeApi = FakeAuthApiService()
        sessionManager = SessionManager(FakeSharedPreferences())
        viewModel = LoginViewModel(fakeApi, sessionManager)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun login_withEmptyUsername_updatesError() = runTest {
        viewModel.onUsernameChanged("")
        viewModel.onPasswordChanged("password")
        viewModel.login()

        assertEquals("Username cannot be empty", viewModel.uiState.value.error)
        assertFalse(viewModel.uiState.value.isSuccess)
    }

    @Test
    fun login_withEmptyPassword_updatesError() = runTest {
        viewModel.onUsernameChanged("username")
        viewModel.onPasswordChanged("")
        viewModel.login()

        assertEquals("Password cannot be empty", viewModel.uiState.value.error)
        assertFalse(viewModel.uiState.value.isSuccess)
    }

    @Test
    fun login_successful_savesTokenAndSetsSuccess() = runTest {
        fakeApi.shouldSucceed = true
        viewModel.onUsernameChanged("john_doe")
        viewModel.onPasswordChanged("password123")
        viewModel.login()

        assertFalse(viewModel.uiState.value.isLoading)
        assertTrue(viewModel.uiState.value.isSuccess)
        assertEquals("test_token_123", sessionManager.getToken())
        assertTrue(sessionManager.hasToken())
    }

    @Test
    fun login_failedApi_updatesErrorState() = runTest {
        fakeApi.shouldSucceed = false
        fakeApi.errorJson = "{\"error\":\"Invalid username or password\"}"
        viewModel.onUsernameChanged("john_doe")
        viewModel.onPasswordChanged("password123")
        viewModel.login()

        assertFalse(viewModel.uiState.value.isLoading)
        assertFalse(viewModel.uiState.value.isSuccess)
        assertEquals("Invalid username or password", viewModel.uiState.value.error)
        assertFalse(sessionManager.hasToken())
    }
}

class FakeAuthApiService : AuthApiService {
    var shouldSucceed = true
    var errorJson = ""

    override suspend fun signup(request: AuthRequest): Response<MessageResponse> {
        return if (shouldSucceed) {
            Response.success(201, MessageResponse(message = "User created successfully"))
        } else {
            Response.error(409, errorJson.toResponseBody(null))
        }
    }

    override suspend fun login(request: AuthRequest): Response<AuthResponse> {
        return if (shouldSucceed) {
            Response.success(AuthResponse(accessToken = "test_token_123", expiresIn = 86400))
        } else {
            Response.error(400, errorJson.toResponseBody(null))
        }
    }
}
