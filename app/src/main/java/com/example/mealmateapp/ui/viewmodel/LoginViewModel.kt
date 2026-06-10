package com.example.mealmateapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mealmateapp.data.api.AuthApiService
import com.example.mealmateapp.data.model.AuthRequest
import com.example.mealmateapp.data.session.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authApiService: AuthApiService,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onUsernameChanged(username: String) {
        _uiState.update { it.copy(username = username, error = null) }
    }

    fun onPasswordChanged(password: String) {
        _uiState.update { it.copy(password = password, error = null) }
    }

    fun login() {
        val currentUsername = _uiState.value.username.trim()
        val currentPassword = _uiState.value.password

        if (currentUsername.isEmpty()) {
            _uiState.update { it.copy(error = "Username cannot be empty") }
            return
        }

        if (currentPassword.isEmpty()) {
            _uiState.update { it.copy(error = "Password cannot be empty") }
            return
        }

        _uiState.update { it.copy(isLoading = true, error = null) }

        viewModelScope.launch {
            try {
                val response = authApiService.login(AuthRequest(currentUsername, currentPassword))
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null) {
                        sessionManager.saveToken(body.accessToken)
                        _uiState.update { it.copy(isLoading = false, isSuccess = true) }
                    } else {
                        _uiState.update { it.copy(isLoading = false, error = "Login failed: Invalid response") }
                    }
                } else {
                    val errorMsg = response.errorBody()?.string() ?: "Login failed"
                    val parsedError = parseErrorMessage(errorMsg)
                    _uiState.update { it.copy(isLoading = false, error = parsedError) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = "Network error: ${e.localizedMessage}") }
            }
        }
    }

    fun resetState() {
        _uiState.update { LoginUiState() }
    }

    private fun parseErrorMessage(jsonError: String): String {
        return try {
            val start = jsonError.indexOf("\"error\":\"") + 9
            val end = jsonError.indexOf("\"", start)
            if (start in 9..end) {
                jsonError.substring(start, end)
            } else {
                "Invalid username or password"
            }
        } catch (e: Exception) {
            "Invalid username or password"
        }
    }
}

data class LoginUiState(
    val username: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false
)
