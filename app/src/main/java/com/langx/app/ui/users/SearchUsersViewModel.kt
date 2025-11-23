package com.langx.app.ui.users

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.langx.app.data.model.User
import com.langx.app.data.repository.FriendRepository
import com.langx.app.data.repository.UserRepository
import com.langx.app.util.Resource
import com.langx.app.util.ResourceProvider
import com.langx.app.R
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SearchUsersViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val friendRepository: FriendRepository,
    private val resourceProvider: ResourceProvider
) : ViewModel() {
    
    private val _usersState = MutableStateFlow<UsersState>(UsersState.Idle)
    val usersState: StateFlow<UsersState> = _usersState.asStateFlow()
    
    private val _friendRequestState = MutableStateFlow<FriendRequestState>(FriendRequestState.Idle)
    val friendRequestState: StateFlow<FriendRequestState> = _friendRequestState.asStateFlow()
    
    private val _currentUserProfile = MutableStateFlow<User?>(null)
    val currentUserProfile: StateFlow<User?> = _currentUserProfile.asStateFlow()
    
    private var currentUserId: String = ""
    private var allUsers: List<User> = emptyList()
    
    fun loadCurrentUserProfile(userId: String) {
        viewModelScope.launch {
            userRepository.getUserProfileFlow(userId).collect { result ->
                if (result is Resource.Success) {
                    _currentUserProfile.value = result.data
                }
            }
        }
    }
    
    fun startListeningToUsers(userId: String) {
        currentUserId = userId
        viewModelScope.launch {
            _usersState.value = UsersState.Loading
            
            userRepository.getAllUsersFlow(userId).collect { result ->
                when (result) {
                    is Resource.Success -> {
                        allUsers = result.data ?: emptyList()
                        _usersState.value = UsersState.Success(allUsers)
                    }
                    is Resource.Error -> {
                        _usersState.value = UsersState.Error(result.message ?: resourceProvider.getString(R.string.user_search_error))
                    }
                    is Resource.Loading -> {
                        _usersState.value = UsersState.Loading
                    }
                }
            }
        }
    }
    
    fun searchUsers(query: String, currentUserId: String) {
        if (query.isBlank()) {
            // Mostrar todos los usuarios
            _usersState.value = UsersState.Success(allUsers)
        } else {
            // Filtrar usuarios localmente
            val filteredUsers = allUsers.filter { user ->
                user.displayName.contains(query, ignoreCase = true) ||
                user.email.contains(query, ignoreCase = true)
            }
            _usersState.value = UsersState.Success(filteredUsers)
        }
    }
    
    fun searchByLanguage(language: String, currentUserId: String) {
        viewModelScope.launch {
            _usersState.value = UsersState.Loading
            
            val result = userRepository.getUsersByLanguage(language, currentUserId)
            
            _usersState.value = when (result) {
                is Resource.Success -> UsersState.Success(result.data ?: emptyList())
                is Resource.Error -> UsersState.Error(result.message ?: resourceProvider.getString(R.string.user_search_error))
                is Resource.Loading -> UsersState.Loading
            }
        }
    }
    
    fun sendFriendRequest(
        senderId: String,
        senderName: String,
        senderPhotoUrl: String,
        receiverId: String
    ) {
        viewModelScope.launch {
            _friendRequestState.value = FriendRequestState.Loading
            
            when (val result = friendRepository.sendFriendRequest(
                senderId, senderName, senderPhotoUrl, receiverId
            )) {
                is Resource.Success -> {
                    _friendRequestState.value = FriendRequestState.Success(resourceProvider.getString(R.string.friend_request_sent))
                }
                is Resource.Error -> {
                    _friendRequestState.value = FriendRequestState.Error(result.message ?: resourceProvider.getString(R.string.error_generic))
                }
                is Resource.Loading -> {}
            }
        }
    }
    
    fun resetFriendRequestState() {
        _friendRequestState.value = FriendRequestState.Idle
    }
}

sealed class UsersState {
    object Idle : UsersState()
    object Loading : UsersState()
    data class Success(val users: List<User>) : UsersState()
    data class Error(val message: String) : UsersState()
}

sealed class FriendRequestState {
    object Idle : FriendRequestState()
    object Loading : FriendRequestState()
    data class Success(val message: String) : FriendRequestState()
    data class Error(val message: String) : FriendRequestState()
}
