package com.langx.app.ui.auth.forgot

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.langx.app.data.repository.AuthRepository
import com.langx.app.util.Resource
import com.langx.app.util.ResourceProvider
import com.langx.app.R
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class ForgotPasswordState {
    object Idle : ForgotPasswordState()
    object Loading : ForgotPasswordState()
    object Success : ForgotPasswordState()
    data class Error(val message: String) : ForgotPasswordState()
}

@HiltViewModel
class ForgotPasswordViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val resourceProvider: ResourceProvider
) : ViewModel() {
    
    private val _forgotPasswordState = MutableStateFlow<ForgotPasswordState>(ForgotPasswordState.Idle)
    val forgotPasswordState: StateFlow<ForgotPasswordState> = _forgotPasswordState.asStateFlow()
    
    fun sendPasswordResetEmail(email: String) {
        if (!isValidEmail(email)) {
            _forgotPasswordState.value = ForgotPasswordState.Error(
                resourceProvider.getString(R.string.forgot_password_invalid_email)
            )
            return
        }
        
        viewModelScope.launch {
            _forgotPasswordState.value = ForgotPasswordState.Loading
            
            when (val result = authRepository.resetPassword(email)) {
                is Resource.Success -> {
                    _forgotPasswordState.value = ForgotPasswordState.Success
                }
                is Resource.Error -> {
                    _forgotPasswordState.value = ForgotPasswordState.Error(
                        result.message ?: resourceProvider.getString(R.string.forgot_password_error)
                    )
                }
                is Resource.Loading -> {}
            }
        }
    }
    
    fun resetState() {
        _forgotPasswordState.value = ForgotPasswordState.Idle
    }
    
    private fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }
}
