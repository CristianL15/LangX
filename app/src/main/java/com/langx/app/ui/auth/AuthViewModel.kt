package com.langx.app.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.langx.app.data.repository.AuthRepository
import com.langx.app.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {
    
    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()
    
    init {
        checkAuthStatus()
    }
    
    private fun checkAuthStatus() {
        if (authRepository.isUserAuthenticated()) {
            val uid = authRepository.currentUser?.uid ?: ""
            _authState.value = AuthState.Authenticated(uid)
            
            // Marcar como online de forma asíncrona (no bloquea)
            viewModelScope.launch {
                try {
                    authRepository.updateUserOnlineStatus(uid, true)
                } catch (e: Exception) {
                    // Ignorar errores de presencia para no afectar login
                }
            }
        } else {
            _authState.value = AuthState.Unauthenticated
        }
    }
    
    fun login(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val result = authRepository.login(email, password)
            _authState.value = when (result) {
                is Resource.Success -> AuthState.Authenticated(result.data?.uid ?: "")
                is Resource.Error -> AuthState.Error(result.message ?: "Error al iniciar sesión")
                is Resource.Loading -> AuthState.Loading
            }
        }
    }
    
    fun register(
        email: String,
        password: String,
        displayName: String,
        nativeLanguage: String,
        learningLanguages: List<String>
    ) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val result = authRepository.register(email, password, displayName, nativeLanguage, learningLanguages)
            _authState.value = when (result) {
                is Resource.Success -> AuthState.Authenticated(result.data?.uid ?: "")
                is Resource.Error -> AuthState.Error(result.message ?: "Error al registrarse")
                is Resource.Loading -> AuthState.Loading
            }
        }
    }
    
    fun loginWithGoogle(account: GoogleSignInAccount) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val result = authRepository.loginWithGoogle(account)
            _authState.value = when (result) {
                is Resource.Success -> {
                    // Verificar si necesita completar perfil
                    AuthState.Authenticated(result.data?.uid ?: "")
                }
                is Resource.Error -> AuthState.Error(result.message ?: "Error al iniciar sesión con Google")
                is Resource.Loading -> AuthState.Loading
            }
        }
    }
    
    fun resetPassword(email: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val result = authRepository.resetPassword(email)
            _authState.value = when (result) {
                is Resource.Success -> AuthState.PasswordResetSent
                is Resource.Error -> AuthState.Error(result.message ?: "Error al enviar correo")
                is Resource.Loading -> AuthState.Loading
            }
        }
    }
    
    fun logout() {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            
            // Marcar como offline de forma asíncrona (no bloquea el logout)
            authRepository.currentUser?.uid?.let { uid ->
                launch {
                    try {
                        authRepository.updateUserOnlineStatus(uid, false)
                    } catch (e: Exception) {
                        // Ignorar errores de presencia
                    }
                }
            }
            
            authRepository.logout()
            _authState.value = AuthState.Unauthenticated
        }
    }
    
    fun clearError() {
        _authState.value = AuthState.Idle
    }
}

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    object Unauthenticated : AuthState()
    data class Authenticated(val userId: String) : AuthState()
    data class Error(val message: String) : AuthState()
    object PasswordResetSent : AuthState()
}
