package com.langx.app.data.repository

import android.net.Uri
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import com.langx.app.data.model.Chat
import com.langx.app.data.model.Message
import com.langx.app.data.model.MessageType
import com.langx.app.data.model.UserBasicInfo
import com.langx.app.util.Constants
import com.langx.app.util.Resource
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChatRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val storage: FirebaseStorage
) {
    
    suspend fun getOrCreateChat(userId: String, otherUserId: String, otherUserInfo: UserBasicInfo): Resource<String> {
        return try {
            // Buscar chat existente
            val existingChats = firestore.collection(Constants.CHATS_COLLECTION)
                .whereArrayContains("participants", userId)
                .get()
                .await()
            
            val chat = existingChats.documents
                .mapNotNull { it.toObject(Chat::class.java) }
                .firstOrNull { it.participants.contains(otherUserId) }
            
            if (chat != null) {
                return Resource.Success(chat.id)
            }
            
            // Crear nuevo chat
            val newChatId = firestore.collection(Constants.CHATS_COLLECTION).document().id
            val currentUserInfo = getUserBasicInfo(userId)
            
            val newChat = Chat(
                id = newChatId,
                participants = listOf(userId, otherUserId),
                participantsInfo = mapOf(
                    userId to currentUserInfo,
                    otherUserId to otherUserInfo
                ),
                unreadCount = mapOf(userId to 0, otherUserId to 0)
            )
            
            firestore.collection(Constants.CHATS_COLLECTION)
                .document(newChatId)
                .set(newChat)
                .await()
            
            Resource.Success(newChatId)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error al crear chat")
        }
    }
    
    fun getUserChatsFlow(userId: String): Flow<Resource<List<Chat>>> = callbackFlow {
        val listener = firestore.collection(Constants.CHATS_COLLECTION)
            .whereArrayContains("participants", userId)
            .orderBy("lastMessageTime", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Resource.Error(error.message ?: "Error"))
                    return@addSnapshotListener
                }
                
                val chats = snapshot?.documents
                    ?.mapNotNull { it.toObject(Chat::class.java) }
                    ?: emptyList()
                
                trySend(Resource.Success(chats))
            }
        
        awaitClose { listener.remove() }
    }
    
    fun getChatMessagesFlow(chatId: String): Flow<Resource<List<Message>>> = callbackFlow {
        val listener = firestore.collection(Constants.CHATS_COLLECTION)
            .document(chatId)
            .collection(Constants.MESSAGES_COLLECTION)
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Resource.Error(error.message ?: "Error"))
                    return@addSnapshotListener
                }
                
                val messages = snapshot?.documents
                    ?.mapNotNull { it.toObject(Message::class.java) }
                    ?: emptyList()
                
                trySend(Resource.Success(messages))
            }
        
        awaitClose { listener.remove() }
    }
    
    suspend fun sendMessage(
        chatId: String,
        senderId: String,
        receiverId: String,
        text: String,
        translatedText: String? = null
    ): Resource<Unit> {
        return try {
            val messageId = firestore.collection(Constants.CHATS_COLLECTION)
                .document(chatId)
                .collection(Constants.MESSAGES_COLLECTION)
                .document().id
            
            val message = Message(
                id = messageId,
                chatId = chatId,
                senderId = senderId,
                receiverId = receiverId,
                text = text,
                translatedText = translatedText,
                isTranslated = translatedText != null,
                type = MessageType.TEXT
            )
            
            // Guardar mensaje
            firestore.collection(Constants.CHATS_COLLECTION)
                .document(chatId)
                .collection(Constants.MESSAGES_COLLECTION)
                .document(messageId)
                .set(message)
                .await()
            
            // Actualizar información del chat
            val chatRef = firestore.collection(Constants.CHATS_COLLECTION).document(chatId)
            val chatSnapshot = chatRef.get().await()
            val chat = chatSnapshot.toObject(Chat::class.java)
            
            if (chat != null) {
                val unreadCount = chat.unreadCount.toMutableMap()
                unreadCount[receiverId] = (unreadCount[receiverId] ?: 0) + 1
                
                chatRef.update(
                    mapOf(
                        "lastMessage" to text,
                        "lastMessageSenderId" to senderId,
                        "lastMessageTime" to com.google.firebase.Timestamp.now(),
                        "unreadCount" to unreadCount
                    )
                ).await()
            }
            
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error al enviar mensaje")
        }
    }
    
    suspend fun sendImageMessage(
        chatId: String,
        senderId: String,
        receiverId: String,
        imageUri: Uri
    ): Resource<Unit> {
        return try {
            // Subir imagen
            val filename = "chat_images/$chatId/${UUID.randomUUID()}.jpg"
            val storageRef = storage.reference.child(filename)
            storageRef.putFile(imageUri).await()
            val downloadUrl = storageRef.downloadUrl.await()
            
            val messageId = firestore.collection(Constants.CHATS_COLLECTION)
                .document(chatId)
                .collection(Constants.MESSAGES_COLLECTION)
                .document().id
            
            val message = Message(
                id = messageId,
                chatId = chatId,
                senderId = senderId,
                receiverId = receiverId,
                text = "📷 Imagen",
                type = MessageType.IMAGE,
                imageUrl = downloadUrl.toString()
            )
            
            firestore.collection(Constants.CHATS_COLLECTION)
                .document(chatId)
                .collection(Constants.MESSAGES_COLLECTION)
                .document(messageId)
                .set(message)
                .await()
            
            // Actualizar chat
            val chatRef = firestore.collection(Constants.CHATS_COLLECTION).document(chatId)
            val chatSnapshot = chatRef.get().await()
            val chat = chatSnapshot.toObject(Chat::class.java)
            
            if (chat != null) {
                val unreadCount = chat.unreadCount.toMutableMap()
                unreadCount[receiverId] = (unreadCount[receiverId] ?: 0) + 1
                
                chatRef.update(
                    mapOf(
                        "lastMessage" to "📷 Imagen",
                        "lastMessageSenderId" to senderId,
                        "lastMessageTime" to com.google.firebase.Timestamp.now(),
                        "unreadCount" to unreadCount
                    )
                ).await()
            }
            
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error al enviar imagen")
        }
    }
    
    suspend fun markMessagesAsRead(chatId: String, userId: String): Resource<Unit> {
        return try {
            firestore.collection(Constants.CHATS_COLLECTION)
                .document(chatId)
                .update("unreadCount.$userId", 0)
                .await()
            
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error al marcar como leído")
        }
    }
    
    suspend fun deleteChat(chatId: String): Resource<Unit> {
        return try {
            // Eliminar todos los mensajes del chat
            val messagesSnapshot = firestore.collection(Constants.CHATS_COLLECTION)
                .document(chatId)
                .collection(Constants.MESSAGES_COLLECTION)
                .get()
                .await()
            
            // Eliminar cada mensaje
            messagesSnapshot.documents.forEach { doc ->
                doc.reference.delete().await()
            }
            
            // Eliminar el chat
            firestore.collection(Constants.CHATS_COLLECTION)
                .document(chatId)
                .delete()
                .await()
            
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error al eliminar chat")
        }
    }
    
    private suspend fun getUserBasicInfo(userId: String): UserBasicInfo {
        return try {
            val userDoc = firestore.collection(Constants.USERS_COLLECTION)
                .document(userId)
                .get()
                .await()
            
            val user = userDoc.toObject(com.langx.app.data.model.User::class.java)
            UserBasicInfo(
                uid = user?.uid ?: userId,
                displayName = user?.displayName ?: "",
                photoUrl = user?.photoUrl ?: "",
                isOnline = user?.isOnline ?: false
            )
        } catch (e: Exception) {
            UserBasicInfo(uid = userId)
        }
    }
}
