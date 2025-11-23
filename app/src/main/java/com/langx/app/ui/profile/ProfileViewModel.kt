package com.langx.app.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.langx.app.data.repository.AuthRepository
import com.langx.app.data.repository.UserRepository
import com.langx.app.data.model.User
import com.langx.app.util.Resource
import com.langx.app.util.ResourceProvider
import com.langx.app.R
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
    private val authRepository: AuthRepository,
    private val resourceProvider: ResourceProvider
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
                        val user = result.data!!
                        _currentUser.value = user
                        android.util.Log.d("ProfileViewModel", "User loaded: ${user.displayName}, isOnline: ${user.isOnline}")
                        _profileState.value = ProfileState.Success(user)
                    }
                    is Resource.Error -> {
                        android.util.Log.e("ProfileViewModel", "Error loading profile: ${result.message}")
                        _profileState.value = ProfileState.Error(result.message ?: resourceProvider.getString(R.string.profile_load_error))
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
                    _profileState.value = ProfileState.Error(result.message ?: resourceProvider.getString(R.string.profile_update_error))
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
                    _profileState.value = ProfileState.Error(result.message ?: resourceProvider.getString(R.string.user_upload_image_error))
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
