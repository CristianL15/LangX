package com.langx.app.data.repository

import android.net.Uri
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import com.langx.app.data.model.User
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
class UserRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val storage: FirebaseStorage
) {
    
    suspend fun getUserProfile(uid: String): Resource<User> {
        return try {
            val snapshot = firestore.collection(Constants.USERS_COLLECTION)
                .document(uid)
                .get()
                .await()
            
            val user = snapshot.toObject(User::class.java)
            if (user != null) {
                Resource.Success(user)
            } else {
                Resource.Error("Usuario no encontrado")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error al obtener perfil")
        }
    }
    
    fun getUserProfileFlow(uid: String): Flow<Resource<User>> = callbackFlow {
        android.util.Log.d("UserRepository", "Setting up snapshot listener for user: $uid")
        
        val listener = firestore.collection(Constants.USERS_COLLECTION)
            .document(uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    android.util.Log.e("UserRepository", "Error in snapshot listener: ${error.message}")
                    trySend(Resource.Error(error.message ?: "Error"))
                    return@addSnapshotListener
                }
                
                var user = snapshot?.toObject(User::class.java)
                if (user != null) {
                    // Calcular online basándose en lastSeen con mayor tolerancia
                    val now = System.currentTimeMillis()
                    val lastSeenMillis = user.lastSeen?.time ?: 0
                    val timeSinceLastSeen = now - lastSeenMillis
                    val isActuallyOnline = timeSinceLastSeen < 30000 // 30 segundos (compensar delay de fire-and-forget)
                    
                    user = user.copy(isOnline = isActuallyOnline)
                    android.util.Log.d("UserRepository", "Profile - User ${user.displayName}: isOnline=${user.isOnline}, timeSince=${timeSinceLastSeen}ms")
                    
                    trySend(Resource.Success(user))
                } else {
                    android.util.Log.e("UserRepository", "User not found in snapshot")
                    trySend(Resource.Error("Usuario no encontrado"))
                }
            }
        
        awaitClose { 
            android.util.Log.d("UserRepository", "Removing snapshot listener for user: $uid")
            listener.remove() 
        }
    }
    
    suspend fun updateUserProfile(uid: String, updates: Map<String, Any>): Resource<Unit> {
        return try {
            firestore.collection(Constants.USERS_COLLECTION)
                .document(uid)
                .update(updates)
                .await()
            
            // Si se actualizó el nombre o la foto, actualizar en todos los chats
            if (updates.containsKey("displayName") || updates.containsKey("photoUrl")) {
                updateUserInfoInChats(uid, updates)
            }
            
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error al actualizar perfil")
        }
    }
    
    private suspend fun updateUserInfoInChats(uid: String, updates: Map<String, Any>) {
        try {
            // Buscar todos los chats donde participa el usuario
            val chats = firestore.collection(Constants.CHATS_COLLECTION)
                .whereArrayContains("participants", uid)
                .get()
                .await()
            
            // Actualizar la información del usuario en cada chat
            chats.documents.forEach { chatDoc ->
                val updateMap = mutableMapOf<String, Any>()
                
                if (updates.containsKey("displayName")) {
                    updateMap["participantsInfo.$uid.displayName"] = updates["displayName"]!!
                }
                if (updates.containsKey("photoUrl")) {
                    updateMap["participantsInfo.$uid.photoUrl"] = updates["photoUrl"]!!
                }
                
                if (updateMap.isNotEmpty()) {
                    chatDoc.reference.update(updateMap).await()
                }
            }
        } catch (e: Exception) {
            // Log el error pero no fallar la operación principal
            android.util.Log.e("UserRepository", "Error updating chats: ${e.message}")
        }
    }
    
    suspend fun uploadProfileImage(uid: String, imageUri: Uri): Resource<String> {
        return try {
            val filename = "profile_images/$uid/${UUID.randomUUID()}.jpg"
            val storageRef = storage.reference.child(filename)
            
            storageRef.putFile(imageUri).await()
            val downloadUrl = storageRef.downloadUrl.await()
            
            // Actualizar URL en Firestore
            firestore.collection(Constants.USERS_COLLECTION)
                .document(uid)
                .update("photoUrl", downloadUrl.toString())
                .await()
            
            // Actualizar la foto en todos los chats
            updateUserInfoInChats(uid, mapOf("photoUrl" to downloadUrl.toString()))
            
            Resource.Success(downloadUrl.toString())
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error al subir imagen")
        }
    }
    
    suspend fun searchUsers(query: String, currentUserId: String): Resource<List<User>> {
        return try {
            val snapshot = firestore.collection(Constants.USERS_COLLECTION)
                .orderBy("displayName")
                .get()
                .await()
            
            val users = snapshot.documents
                .mapNotNull { it.toObject(User::class.java) }
                .filter { 
                    it.uid != currentUserId && 
                    it.displayName.contains(query, ignoreCase = true)
                }
            
            Resource.Success(users)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error al buscar usuarios")
        }
    }
    
    suspend fun getUsersByLanguage(
        learningLanguage: String,
        currentUserId: String
    ): Resource<List<User>> {
        return try {
            val snapshot = firestore.collection(Constants.USERS_COLLECTION)
                .whereArrayContains("learningLanguages", learningLanguage)
                .get()
                .await()
            
            val users = snapshot.documents
                .mapNotNull { it.toObject(User::class.java) }
                .filter { it.uid != currentUserId }
            
            Resource.Success(users)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error al buscar usuarios")
        }
    }
    
    suspend fun getAllUsers(currentUserId: String): Resource<List<User>> {
        return try {
            val snapshot = firestore.collection(Constants.USERS_COLLECTION)
                .get()
                .await()
            
            val users = snapshot.documents
                .mapNotNull { it.toObject(User::class.java) }
                .filter { it.uid != currentUserId }
            
            Resource.Success(users)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error al obtener usuarios")
        }
    }
    
    fun getAllUsersFlow(currentUserId: String): Flow<Resource<List<User>>> = callbackFlow {
        val listener = firestore.collection(Constants.USERS_COLLECTION)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Resource.Error(error.message ?: "Error"))
                    return@addSnapshotListener
                }
                
                val now = System.currentTimeMillis()
                val users = snapshot?.documents
                    ?.mapNotNull { it.toObject(User::class.java) }
                    ?.filter { it.uid != currentUserId }
                    ?.map { user ->
                        // Calcular online basándose en lastSeen con mayor tolerancia
                        val lastSeenMillis = user.lastSeen?.time ?: 0
                        val timeSinceLastSeen = now - lastSeenMillis
                        val isActuallyOnline = timeSinceLastSeen < 30000 // 30 segundos (compensar delay de fire-and-forget)
                        
                        user.copy(isOnline = isActuallyOnline)
                    }
                    ?: emptyList()
                
                android.util.Log.d("UserRepository", "Emitting ${users.size} users, online count: ${users.count { it.isOnline }}")
                trySend(Resource.Success(users))
            }
        
        awaitClose { listener.remove() }
    }
    
    suspend fun updateFcmToken(uid: String, token: String): Resource<Unit> {
        return try {
            firestore.collection(Constants.USERS_COLLECTION)
                .document(uid)
                .update("fcmToken", token)
                .await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error al actualizar token")
        }
    }
    
    suspend fun updateUserOnlineStatus(uid: String, isOnline: Boolean): Resource<Unit> {
        return try {
            val updates = hashMapOf<String, Any>(
                "isOnline" to isOnline,
                "lastSeen" to com.google.firebase.Timestamp.now()
            )
            
            // NO usar await() - fire and forget para no bloquear
            firestore.collection(Constants.USERS_COLLECTION)
                .document(uid)
                .update(updates)
                .addOnSuccessListener {
                    android.util.Log.d("UserRepository", "User $uid status updated to: ${if (isOnline) "online" else "offline"}")
                }
                .addOnFailureListener { e ->
                    android.util.Log.e("UserRepository", "Error updating online status: ${e.message}")
                }
            
            Resource.Success(Unit)
        } catch (e: Exception) {
            android.util.Log.e("UserRepository", "Error updating online status: ${e.message}")
            Resource.Error(e.message ?: "Error al actualizar estado")
        }
    }
}
