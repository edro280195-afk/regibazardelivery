package com.example.regibazarapp.ui.screens.login

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.regibazarapp.data.TokenManager
import com.example.regibazarapp.data.models.AdminLoginRequest
import com.example.regibazarapp.data.network.NetworkModule
import com.example.regibazarapp.service.RegiBazarFirebaseService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class LoginResult {
    NONE,
    SUCCESS
}

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val loginResult: LoginResult = LoginResult.NONE
)

class LoginViewModel(application: Application) : AndroidViewModel(application) {

    private val tokenManager = TokenManager(application)
    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val savedEmail = tokenManager.getEmail().orEmpty()
            tokenManager.clearLegacyBiometricCredentials()
            _uiState.update { it.copy(email = savedEmail) }
        }
    }

    fun onEmailChange(email: String) {
        _uiState.update { it.copy(email = email, error = null) }
    }

    fun onPasswordChange(password: String) {
        _uiState.update { it.copy(password = password, error = null) }
    }

    fun login() {
        val currentState = _uiState.value
        if (currentState.isLoading) return

        val email = currentState.email.trim()
        val password = currentState.password

        if (email.isBlank()) {
            _uiState.update { it.copy(error = "Ingresa tu correo") }
            return
        }

        if (password.isBlank()) {
            _uiState.update { it.copy(error = "Ingresa tu contraseña") }
            return
        }

        performLogin(email, password)
    }

    private fun performLogin(email: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            try {
                val response = NetworkModule.adminApi.login(AdminLoginRequest(email, password))
                val body = response.body()

                if (!response.isSuccessful || body == null) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = if (response.isSuccessful) {
                                "No se pudo completar el acceso. Inténtalo de nuevo."
                            } else {
                                "Correo o contraseña incorrectos."
                            }
                        )
                    }
                    return@launch
                }

                tokenManager.saveJwtToken(body.token)
                tokenManager.saveLoginEmail(email)
                NetworkModule.jwtToken = body.token
                RegiBazarFirebaseService.registerCurrentToken(getApplication())

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = null,
                        loginResult = LoginResult.SUCCESS
                    )
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (exception: Exception) {
                val message = exception.localizedMessage
                    ?.takeIf(String::isNotBlank)
                    ?.let { "Error de conexión: $it" }
                    ?: "No se pudo conectar. Revisa tu conexión e inténtalo de nuevo."

                _uiState.update {
                    it.copy(isLoading = false, error = message)
                }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            RegiBazarFirebaseService.unregisterToken(getApplication())
            tokenManager.clearDriverToken()
            tokenManager.clearJwtToken()
            NetworkModule.jwtToken = null
            val savedEmail = tokenManager.getEmail().orEmpty()
            _uiState.value = LoginUiState(email = savedEmail)
        }
    }
}