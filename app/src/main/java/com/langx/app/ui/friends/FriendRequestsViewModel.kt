package com.langx.app.ui.friends

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.langx.app.data.model.FriendRequest
import com.langx.app.data.repository.FriendRepository
import com.langx.app.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FriendRequestsViewModel @Inject constructor(
    private val friendRepository: FriendRepository,
    private val auth: FirebaseAuth
) : ViewModel() {
    
    private val _requestsState = MutableStateFlow<RequestsState>(RequestsState.Loading)
    val requestsState: StateFlow<RequestsState> = _requestsState.asStateFlow()
    
    private val _actionState = MutableStateFlow<ActionState>(ActionState.Idle)
    val actionState: StateFlow<ActionState> = _actionState.asStateFlow()
    
    init {
        loadRequests()
    }
    
    fun loadRequests() {
        val userId = auth.currentUser?.uid ?: return
        
        viewModelScope.launch {
            friendRepository.getPendingRequestsFlow(userId).collect { result ->
                _requestsState.value = when (result) {
                    is Resource.Success -> RequestsState.Success(result.data ?: emptyList())
                    is Resource.Error -> RequestsState.Error(result.message ?: "Error al cargar solicitudes")
                    is Resource.Loading -> RequestsState.Loading
                }
            }
        }
    }
    
    fun acceptRequest(request: FriendRequest) {
        viewModelScope.launch {
            _actionState.value = ActionState.Loading
            
            val result = friendRepository.acceptFriendRequest(
                requestId = request.id,
                senderId = request.senderId,
                receiverId = request.receiverId
            )
            
            _actionState.value = when (result) {
                is Resource.Success -> ActionState.Success("Solicitud aceptada")
                is Resource.Error -> ActionState.Error(result.message ?: "Error al aceptar")
                is Resource.Loading -> ActionState.Loading
            }
        }
    }
    
    fun rejectRequest(requestId: String) {
        viewModelScope.launch {
            _actionState.value = ActionState.Loading
            
            val result = friendRepository.rejectFriendRequest(requestId)
            
            _actionState.value = when (result) {
                is Resource.Success -> ActionState.Success("Solicitud rechazada")
                is Resource.Error -> ActionState.Error(result.message ?: "Error al rechazar")
                is Resource.Loading -> ActionState.Loading
            }
        }
    }
    
    fun resetActionState() {
        _actionState.value = ActionState.Idle
    }
}

sealed class RequestsState {
    object Loading : RequestsState()
    data class Success(val requests: List<FriendRequest>) : RequestsState()
    data class Error(val message: String) : RequestsState()
}

sealed class ActionState {
    object Idle : ActionState()
    object Loading : ActionState()
    data class Success(val message: String) : ActionState()
    data class Error(val message: String) : ActionState()
}
