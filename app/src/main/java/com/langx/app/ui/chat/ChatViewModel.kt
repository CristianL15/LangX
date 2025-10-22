package com.langx.app.ui.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.langx.app.data.model.Message
import com.langx.app.data.model.UserBasicInfo
import com.langx.app.data.repository.ChatRepository
import com.langx.app.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class ChatState {
    object Idle : ChatState()
    object Loading : ChatState()
    data class Success(val messages: List<Message>) : ChatState()
    data class Error(val message: String) : ChatState()
}

sealed class SendMessageState {
    object Idle : SendMessageState()
    object Loading : SendMessageState()
    object Success : SendMessageState()
    data class Error(val message: String) : SendMessageState()
}

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val chatRepository: ChatRepository,
    private val auth: FirebaseAuth
) : ViewModel() {
    
    private val _chatState = MutableStateFlow<ChatState>(ChatState.Idle)
    val chatState: StateFlow<ChatState> = _chatState.asStateFlow()
    
    private val _sendMessageState = MutableStateFlow<SendMessageState>(SendMessageState.Idle)
    val sendMessageState: StateFlow<SendMessageState> = _sendMessageState.asStateFlow()
    
    private var currentChatId: String? = null
    private var otherUserId: String? = null
    
    fun initializeChat(chatId: String?, otherUserId: String, otherUserName: String, otherUserPhoto: String) {
        this.otherUserId = otherUserId
        
        viewModelScope.launch {
            if (chatId != null && chatId != "new") {
                // Chat existente
                currentChatId = chatId
                loadMessages(chatId)
                markMessagesAsRead(chatId)
            } else {
                // Crear nuevo chat
                val userId = auth.currentUser?.uid ?: return@launch
                val otherUserInfo = UserBasicInfo(
                    uid = otherUserId,
                    displayName = otherUserName,
                    photoUrl = otherUserPhoto
                )
                
                val result = chatRepository.getOrCreateChat(userId, otherUserId, otherUserInfo)
                when (result) {
                    is Resource.Success -> {
                        currentChatId = result.data
                        result.data?.let { 
                            loadMessages(it)
                            markMessagesAsRead(it)
                        }
                    }
                    is Resource.Error -> {
                        _chatState.value = ChatState.Error(result.message ?: "Error al crear chat")
                    }
                    is Resource.Loading -> {}
                }
            }
        }
    }
    
    private fun loadMessages(chatId: String) {
        viewModelScope.launch {
            _chatState.value = ChatState.Loading
            chatRepository.getChatMessagesFlow(chatId).collect { result ->
                _chatState.value = when (result) {
                    is Resource.Success -> ChatState.Success(result.data ?: emptyList())
                    is Resource.Error -> ChatState.Error(result.message ?: "Error al cargar mensajes")
                    is Resource.Loading -> ChatState.Loading
                }
            }
        }
    }
    
    fun sendMessage(text: String) {
        if (text.isBlank()) return
        
        val chatId = currentChatId ?: return
        val userId = auth.currentUser?.uid ?: return
        val receiverId = otherUserId ?: return
        
        viewModelScope.launch {
            _sendMessageState.value = SendMessageState.Loading
            
            val result = chatRepository.sendMessage(
                chatId = chatId,
                senderId = userId,
                receiverId = receiverId,
                text = text
            )
            
            _sendMessageState.value = when (result) {
                is Resource.Success -> SendMessageState.Success
                is Resource.Error -> SendMessageState.Error(result.message ?: "Error al enviar mensaje")
                is Resource.Loading -> SendMessageState.Loading
            }
        }
    }
    
    private fun markMessagesAsRead(chatId: String) {
        val userId = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            chatRepository.markMessagesAsRead(chatId, userId)
        }
    }
    
    fun resetSendMessageState() {
        _sendMessageState.value = SendMessageState.Idle
    }
}
