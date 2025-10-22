package com.langx.app.ui.chats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.langx.app.data.model.Chat
import com.langx.app.data.repository.ChatRepository
import com.langx.app.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class ChatsState {
    object Idle : ChatsState()
    object Loading : ChatsState()
    data class Success(val chats: List<Chat>) : ChatsState()
    data class Error(val message: String) : ChatsState()
}

@HiltViewModel
class ChatsViewModel @Inject constructor(
    private val chatRepository: ChatRepository,
    private val auth: FirebaseAuth
) : ViewModel() {
    
    private val _chatsState = MutableStateFlow<ChatsState>(ChatsState.Idle)
    val chatsState: StateFlow<ChatsState> = _chatsState.asStateFlow()
    
    fun loadChats() {
        val userId = auth.currentUser?.uid ?: return
        
        viewModelScope.launch {
            _chatsState.value = ChatsState.Loading
            chatRepository.getUserChatsFlow(userId).collect { result ->
                _chatsState.value = when (result) {
                    is Resource.Success -> ChatsState.Success(result.data ?: emptyList())
                    is Resource.Error -> ChatsState.Error(result.message ?: "Error al cargar chats")
                    is Resource.Loading -> ChatsState.Loading
                }
            }
        }
    }
    
    fun deleteChat(chatId: String) {
        viewModelScope.launch {
            chatRepository.deleteChat(chatId)
        }
    }
}
