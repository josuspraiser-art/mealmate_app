package com.example.mealmateapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mealmateapp.data.api.AuthApiService
import com.example.mealmateapp.data.model.AuthRequest
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SignUpViewModel @Inject constructor(
    private val authApiService: AuthApiService
) : ViewModel() {

    private val _uiState = MutableStateFlow(SignUpUiState())
    val uiState: StateFlow<SignUpUiState> = _uiState.asStateFlow()

    fun onUsernameChanged(username: String) {
        _uiState.update { it.copy(username = username, error = null) }
    }

    fun onPasswordChanged(password: String) {
        _uiState.update { it.copy(password = password, error = null) }
    }

    fun onTermsAcceptedChanged(accepted: Boolean) {
        _uiState.update { it.copy(isTermsAccepted = accepted, error = null) }
    }

    fun signup() {
        val currentUsername = _uiState.value.username.trim()
        val currentPassword = _uiState.value.password
        val isTermsAccepted = _uiState.value.isTermsAccepted

        if (currentUsername.isEmpty()) {
            _uiState.update { it.copy(error = "Username cannot be empty") }
            return
        }

        if (currentPassword.isEmpty()) {
            _uiState.update { it.copy(error = "Password cannot be empty") }
            return
        }

        if (!isTermsAccepted) {
            _uiState.update { it.copy(error = "You must agree to the Terms and Privacy Policy") }
            return
        }

        _uiState.update { it.copy(isLoading = true, error = null) }

        viewModelScope.launch {
            try {
                val response = authApiService.signup(AuthRequest(currentUsername, currentPassword))
                if (response.isSuccessful) {
                    _uiState.update { it.copy(isLoading = false, isSuccess = true) }
                } else {
                    val errorMsg = response.errorBody()?.string() ?: "Sign up failed"
                    val parsedError = parseErrorMessage(errorMsg)
                    _uiState.update { it.copy(isLoading = false, error = parsedError) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = "Network error: ${e.localizedMessage}") }
            }
        }
    }

    fun resetState() {
        _uiState.update { SignUpUiState() }
    }

    private fun parseErrorMessage(jsonError: String): String {
        return try {
            val start = jsonError.indexOf("\"error\":\"") + 9
            val end = jsonError.indexOf("\"", start)
            if (start in 9..end) {
                jsonError.substring(start, end)
            } else {
                "Sign up failed"
            }
        } catch (e: Exception) {
            "Sign up failed"
        }
    }
}

data class SignUpUiState(
    val username: String = "",
    val password: String = "",
    val isTermsAccepted: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false
)
