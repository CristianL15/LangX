package com.langx.app.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.langx.app.data.repository.AuthRepository
import com.langx.app.data.repository.UserRepository
import com.langx.app.data.model.User
import com.langx.app.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import android.net.Uri

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val authRepository: AuthRepository
) : ViewModel() {
    
    private val _profileState = MutableStateFlow<ProfileState>(ProfileState.Loading)
    val profileState: StateFlow<ProfileState> = _profileState.asStateFlow()
    
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()
    
    init {
        loadUserProfile()
    }
    
    fun loadUserProfile() {
        val userId = authRepository.currentUser?.uid ?: return
        
        viewModelScope.launch {
            _profileState.value = ProfileState.Loading
            
            userRepository.getUserProfileFlow(userId).collect { result ->
                when (result) {
                    is Resource.Success -> {
                        _currentUser.value = result.data
                        _profileState.value = ProfileState.Success(result.data!!)
                    }
                    is Resource.Error -> {
                        _profileState.value = ProfileState.Error(result.message ?: "Error al cargar perfil")
                    }
                    is Resource.Loading -> {
                        _profileState.value = ProfileState.Loading
                    }
                }
            }
        }
    }
    
    fun updateProfile(updates: Map<String, Any>) {
        val userId = authRepository.currentUser?.uid ?: return
        
        viewModelScope.launch {
            _profileState.value = ProfileState.Loading
            
            when (val result = userRepository.updateUserProfile(userId, updates)) {
                is Resource.Success -> {
                    loadUserProfile()
                }
                is Resource.Error -> {
                    _profileState.value = ProfileState.Error(result.message ?: "Error al actualizar")
                }
                is Resource.Loading -> {}
            }
        }
    }
    
    fun uploadProfileImage(imageUri: Uri) {
        val userId = authRepository.currentUser?.uid ?: return
        
        viewModelScope.launch {
            _profileState.value = ProfileState.Loading
            
            when (val result = userRepository.uploadProfileImage(userId, imageUri)) {
                is Resource.Success -> {
                    loadUserProfile()
                }
                is Resource.Error -> {
                    _profileState.value = ProfileState.Error(result.message ?: "Error al subir imagen")
                }
                is Resource.Loading -> {}
            }
        }
    }
    
    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
        }
    }
}

sealed class ProfileState {
    object Loading : ProfileState()
    data class Success(val user: User) : ProfileState()
    data class Error(val message: String) : ProfileState()
}
