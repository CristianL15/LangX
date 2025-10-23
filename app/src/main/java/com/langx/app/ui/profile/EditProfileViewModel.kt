package com.langx.app.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.langx.app.data.repository.UserRepository
import com.langx.app.util.Resource
import com.langx.app.util.ResourceProvider
import com.langx.app.R
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class UpdateProfileState {
    object Idle : UpdateProfileState()
    object Loading : UpdateProfileState()
    object Success : UpdateProfileState()
    data class Error(val message: String) : UpdateProfileState()
}

@HiltViewModel
class EditProfileViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val auth: FirebaseAuth,
    private val resourceProvider: ResourceProvider
) : ViewModel() {
    
    private val _profileState = MutableStateFlow<ProfileState>(ProfileState.Loading)
    val profileState: StateFlow<ProfileState> = _profileState.asStateFlow()
    
    private val _updateState = MutableStateFlow<UpdateProfileState>(UpdateProfileState.Idle)
    val updateState: StateFlow<UpdateProfileState> = _updateState.asStateFlow()
    
    init {
        loadUserProfile()
    }
    
    fun loadUserProfile() {
        viewModelScope.launch {
            _profileState.value = ProfileState.Loading
            val userId = auth.currentUser?.uid
            
            if (userId == null) {
                _profileState.value = ProfileState.Error("Usuario no autenticado")
                return@launch
            }
            
            userRepository.getUserProfileFlow(userId).collect { result ->
                _profileState.value = when (result) {
                    is Resource.Success -> {
                        result.data?.let { ProfileState.Success(it) }
                            ?: ProfileState.Error("Usuario no encontrado")
                    }
                    is Resource.Error -> ProfileState.Error(result.message ?: "Error desconocido")
                    is Resource.Loading -> ProfileState.Loading
                }
            }
        }
    }
    
    fun updateProfile(
        displayName: String,
        bio: String,
        nativeLanguage: String,
        learningLanguages: List<String>,
        photoUrl: String
    ) {
        viewModelScope.launch {
            _updateState.value = UpdateProfileState.Loading
            val userId = auth.currentUser?.uid
            
            if (userId == null) {
                _updateState.value = UpdateProfileState.Error("Usuario no autenticado")
                return@launch
            }
            
            if (displayName.isBlank()) {
                _updateState.value = UpdateProfileState.Error(resourceProvider.getString(R.string.profile_name_empty))
                return@launch
            }
            
            if (nativeLanguage.isBlank()) {
                _updateState.value = UpdateProfileState.Error("Debes seleccionar un idioma nativo")
                return@launch
            }
            
            val updates = mapOf(
                "displayName" to displayName,
                "bio" to bio,
                "nativeLanguage" to nativeLanguage,
                "learningLanguages" to learningLanguages,
                "photoUrl" to photoUrl
            )
            
            val result = userRepository.updateUserProfile(userId, updates)
            
            _updateState.value = when (result) {
                is Resource.Success -> UpdateProfileState.Success
                is Resource.Error -> UpdateProfileState.Error(result.message ?: "Error al actualizar perfil")
                is Resource.Loading -> UpdateProfileState.Loading
            }
        }
    }
}
