package com.langx.app.ui.friends

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.langx.app.data.model.User
import com.langx.app.data.repository.FriendRepository
import com.langx.app.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class FriendsState {
    object Idle : FriendsState()
    object Loading : FriendsState()
    data class Success(val friends: List<User>) : FriendsState()
    data class Error(val message: String) : FriendsState()
}

@HiltViewModel
class FriendsViewModel @Inject constructor(
    private val friendRepository: FriendRepository
) : ViewModel() {
    
    private val _friendsState = MutableStateFlow<FriendsState>(FriendsState.Idle)
    val friendsState: StateFlow<FriendsState> = _friendsState.asStateFlow()
    
    fun loadFriends(userId: String) {
        viewModelScope.launch {
            _friendsState.value = FriendsState.Loading
            friendRepository.getFriendsFlow(userId).collect { result ->
                _friendsState.value = when (result) {
                    is Resource.Success -> FriendsState.Success(result.data ?: emptyList())
                    is Resource.Error -> FriendsState.Error(result.message ?: "Error desconocido")
                    is Resource.Loading -> FriendsState.Loading
                }
            }
        }
    }
    
    fun removeFriend(userId: String, friendId: String) {
        viewModelScope.launch {
            val result = friendRepository.removeFriend(userId, friendId)
            // No necesitamos hacer nada aquí porque el Flow se actualizará automáticamente
        }
    }
}
