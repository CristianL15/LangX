package com.langx.app.ui.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.langx.app.data.model.Message
import com.langx.app.data.model.User
import com.langx.app.data.model.UserBasicInfo
import com.langx.app.data.repository.ChatRepository
import com.langx.app.data.repository.UserRepository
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

data class OtherUserInfo(
    val name: String = "",
    val photoUrl: String = ""
)

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val chatRepository: ChatRepository,
    private val userRepository: UserRepository,
    private val translationService: com.langx.app.data.service.TranslationService,
    private val auth: FirebaseAuth
) : ViewModel() {
    
    private val _chatState = MutableStateFlow<ChatState>(ChatState.Idle)
    val chatState: StateFlow<ChatState> = _chatState.asStateFlow()
    
    private val _sendMessageState = MutableStateFlow<SendMessageState>(SendMessageState.Idle)
    val sendMessageState: StateFlow<SendMessageState> = _sendMessageState.asStateFlow()
    
    private val _otherUserInfo = MutableStateFlow(OtherUserInfo())
    val otherUserInfo: StateFlow<OtherUserInfo> = _otherUserInfo.asStateFlow()
    
    private var currentChatId: String? = null
    private var otherUserId: String? = null
    private var pendingOtherUserInfo: UserBasicInfo? = null // Para crear el chat al enviar primer mensaje
    
    fun initializeChat(chatId: String?, otherUserId: String, otherUserName: String, otherUserPhoto: String) {
        this.otherUserId = otherUserId
        
        viewModelScope.launch {
            // Cargar información del otro usuario desde Firestore
            userRepository.getUserProfileFlow(otherUserId).collect { result ->
                if (result is Resource.Success && result.data != null) {
                    val otherUser = result.data
                    _otherUserInfo.value = OtherUserInfo(
                        name = otherUser.displayName,
                        photoUrl = otherUser.photoUrl
                    )
                }
            }
        }
        
        viewModelScope.launch {
            if (chatId != null && chatId != "new") {
                // Chat existente
                currentChatId = chatId
                loadMessages(chatId)
                markMessagesAsRead(chatId)
            } else {
                // Nuevo chat - solo cargar información del usuario, no crear el chat aún
                val userId = auth.currentUser?.uid ?: return@launch
                
                // Guardar el otherUserId para usarlo cuando se envíe el primer mensaje
                this@ChatViewModel.otherUserId = otherUserId
                
                // Obtener información del otro usuario
                userRepository.getUserProfileFlow(otherUserId).collect { result ->
                    if (result is Resource.Success && result.data != null) {
                        val otherUser = result.data
                        val userBasicInfo = UserBasicInfo(
                            uid = otherUser.uid,
                            displayName = otherUser.displayName,
                            photoUrl = otherUser.photoUrl,
                            isOnline = otherUser.isOnline
                        )
                        pendingOtherUserInfo = userBasicInfo
                        _otherUserInfo.value = OtherUserInfo(
                            name = otherUser.displayName,
                            photoUrl = otherUser.photoUrl
                        )
                        _chatState.value = ChatState.Success(emptyList()) // Chat vacío hasta enviar primer mensaje
                        return@collect
                    } else if (result is Resource.Error) {
                        _chatState.value = ChatState.Error(result.message ?: "Error al cargar usuario")
                    }
                }
            }
        }
    }
    
    private fun loadMessages(chatId: String) {
        viewModelScope.launch {
            _chatState.value = ChatState.Loading
            chatRepository.getChatMessagesFlow(chatId).collect { result ->
                when (result) {
                    is Resource.Success -> {
                        val messages = result.data ?: emptyList()
                        android.util.Log.d("ChatViewModel", "Messages loaded: ${messages.size} messages")
                        messages.forEach { msg ->
                            android.util.Log.d("ChatViewModel", "Message ${msg.id}: isTranslated=${msg.isTranslated}, translatedText=${msg.translatedText}")
                        }
                        _chatState.value = ChatState.Success(messages)
                    }
                    is Resource.Error -> {
                        android.util.Log.e("ChatViewModel", "Error loading messages: ${result.message}")
                        _chatState.value = ChatState.Error(result.message ?: "Error al cargar mensajes")
                    }
                    is Resource.Loading -> {
                        _chatState.value = ChatState.Loading
                    }
                }
            }
        }
    }
    
    fun sendMessage(text: String) {
        if (text.isBlank()) return
        
        val userId = auth.currentUser?.uid ?: return
        val receiverId = otherUserId ?: return
        
        viewModelScope.launch {
            _sendMessageState.value = SendMessageState.Loading
            
            // Si no hay chatId, crear el chat primero
            var chatId = currentChatId
            if (chatId == null && pendingOtherUserInfo != null) {
                val createChatResult = chatRepository.getOrCreateChat(userId, receiverId, pendingOtherUserInfo!!)
                when (createChatResult) {
                    is Resource.Success -> {
                        chatId = createChatResult.data
                        currentChatId = chatId
                        // Empezar a escuchar mensajes
                        chatId?.let { loadMessages(it) }
                    }
                    is Resource.Error -> {
                        _sendMessageState.value = SendMessageState.Error(createChatResult.message ?: "Error al crear chat")
                        return@launch
                    }
                    is Resource.Loading -> {}
                }
            }
            
            if (chatId == null) {
                _sendMessageState.value = SendMessageState.Error("No se pudo crear el chat")
                return@launch
            }
            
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
    
    // Caché local de traducciones del usuario
    private val _messageTranslations = MutableStateFlow<Map<String, String>>(emptyMap())
    val messageTranslations: StateFlow<Map<String, String>> = _messageTranslations.asStateFlow()
    
    fun translateMessage(message: Message) {
        val userId = auth.currentUser?.uid ?: return
        val chatId = currentChatId ?: return
        
        android.util.Log.d("ChatViewModel", "translateMessage called for message: ${message.id}")
        
        viewModelScope.launch {
            try {
                // Obtener el idioma nativo del usuario actual
                android.util.Log.d("ChatViewModel", "Getting user profile for userId: $userId")
                val userResult = userRepository.getUserProfile(userId)
                if (userResult !is Resource.Success || userResult.data == null) {
                    android.util.Log.e("ChatViewModel", "Failed to get user profile")
                    return@launch
                }
                
                val userNativeLanguage = userResult.data.nativeLanguage.ifEmpty { "es" }
                android.util.Log.d("ChatViewModel", "User native language: $userNativeLanguage")
                
                // Obtener el idioma del remitente
                android.util.Log.d("ChatViewModel", "Getting sender profile for senderId: ${message.senderId}")
                val senderResult = userRepository.getUserProfile(message.senderId)
                if (senderResult !is Resource.Success || senderResult.data == null) {
                    android.util.Log.e("ChatViewModel", "Failed to get sender profile")
                    return@launch
                }
                
                val senderLanguage = senderResult.data.nativeLanguage.ifEmpty { "en" }
                android.util.Log.d("ChatViewModel", "Sender language: $senderLanguage")
                android.util.Log.d("ChatViewModel", "Translating from $senderLanguage to $userNativeLanguage")
                
                // Traducir el mensaje
                val translationResult = translationService.translateText(
                    text = message.text,
                    sourceLanguage = senderLanguage,
                    targetLanguage = userNativeLanguage
                )
                
                translationResult.onSuccess { translatedText ->
                    android.util.Log.d("ChatViewModel", "Translation successful: $translatedText")
                    
                    // Guardar la traducción en Firestore (personal del usuario)
                    chatRepository.updateMessageTranslation(
                        chatId = chatId,
                        messageId = message.id,
                        translatedText = translatedText,
                        userId = userId
                    )
                    
                    // Actualizar caché local
                    _messageTranslations.value = _messageTranslations.value + (message.id to translatedText)
                    
                    android.util.Log.d("ChatViewModel", "Translation saved to Firestore")
                }
                
                translationResult.onFailure { error ->
                    // Manejar error de traducción
                    android.util.Log.e("ChatViewModel", "Translation failed: ${error.message}", error)
                }
            } catch (e: Exception) {
                android.util.Log.e("ChatViewModel", "Error in translateMessage: ${e.message}", e)
            }
        }
    }
    
    fun loadMessageTranslations(chatId: String, messageIds: List<String>) {
        val userId = auth.currentUser?.uid ?: return
        
        viewModelScope.launch {
            val translations = mutableMapOf<String, String>()
            messageIds.forEach { messageId ->
                val translatedText = chatRepository.getMessageTranslation(chatId, messageId, userId)
                if (translatedText != null) {
                    translations[messageId] = translatedText
                }
            }
            _messageTranslations.value = translations
        }
    }
    
    fun resetSendMessageState() {
        _sendMessageState.value = SendMessageState.Idle
    }
}
