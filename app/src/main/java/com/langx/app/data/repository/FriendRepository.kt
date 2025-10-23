package com.langx.app.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.langx.app.data.model.FriendRequest
import com.langx.app.data.model.FriendRequestStatus
import com.langx.app.data.model.Friendship
import com.langx.app.data.model.User
import com.langx.app.util.Constants
import com.langx.app.util.Resource
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton
import com.langx.app.R
import com.langx.app.util.ResourceProvider

@Singleton
class FriendRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val resourceProvider: ResourceProvider
) {
    
    suspend fun sendFriendRequest(
        senderId: String,
        senderName: String,
        senderPhotoUrl: String,
        receiverId: String
    ): Resource<Unit> {
        return try {
            // Verificar si ya existe una solicitud
            val existingRequest = firestore.collection(Constants.FRIEND_REQUESTS_COLLECTION)
                .whereEqualTo("senderId", senderId)
                .whereEqualTo("receiverId", receiverId)
                .whereEqualTo("status", FriendRequestStatus.PENDING.name)
                .get()
                .await()
            
            if (!existingRequest.isEmpty) {
                return Resource.Error(resourceProvider.getString(R.string.friend_request_pending))
            }
            
            // Verificar si ya son amigos
            val existingFriendship = firestore.collection(Constants.FRIENDSHIPS_COLLECTION)
                .whereArrayContains("users", senderId)
                .get()
                .await()
            
            val areFriends = existingFriendship.documents
                .mapNotNull { it.toObject(Friendship::class.java) }
                .any { it.users.contains(receiverId) }
            
            if (areFriends) {
                return Resource.Error(resourceProvider.getString(R.string.friend_request_are_friends))
            }
            
            val request = FriendRequest(
                id = firestore.collection(Constants.FRIEND_REQUESTS_COLLECTION).document().id,
                senderId = senderId,
                senderName = senderName,
                senderPhotoUrl = senderPhotoUrl,
                receiverId = receiverId,
                status = FriendRequestStatus.PENDING
            )
            
            firestore.collection(Constants.FRIEND_REQUESTS_COLLECTION)
                .document(request.id)
                .set(request)
                .await()
            
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: resourceProvider.getString(R.string.friend_request_send_error))
        }
    }
    
    fun getPendingRequestsFlow(userId: String): Flow<Resource<List<FriendRequest>>> = callbackFlow {
        val listener = firestore.collection(Constants.FRIEND_REQUESTS_COLLECTION)
            .whereEqualTo("receiverId", userId)
            .whereEqualTo("status", FriendRequestStatus.PENDING.name)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Resource.Error(error.message ?: "Error"))
                    return@addSnapshotListener
                }
                
                val requests = snapshot?.documents
                    ?.mapNotNull { it.toObject(FriendRequest::class.java) }
                    ?: emptyList()
                
                trySend(Resource.Success(requests))
            }
        
        awaitClose { listener.remove() }
    }
    
    suspend fun acceptFriendRequest(requestId: String, senderId: String, receiverId: String): Resource<Unit> {
        return try {
            // Actualizar estado de la solicitud
            firestore.collection(Constants.FRIEND_REQUESTS_COLLECTION)
                .document(requestId)
                .update("status", FriendRequestStatus.ACCEPTED.name)
                .await()
            
            // Crear amistad
            val friendship = Friendship(
                id = firestore.collection(Constants.FRIENDSHIPS_COLLECTION).document().id,
                users = listOf(senderId, receiverId)
            )
            
            firestore.collection(Constants.FRIENDSHIPS_COLLECTION)
                .document(friendship.id)
                .set(friendship)
                .await()
            
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: resourceProvider.getString(R.string.friend_request_accept_error))
        }
    }
    
    suspend fun rejectFriendRequest(requestId: String): Resource<Unit> {
        return try {
            firestore.collection(Constants.FRIEND_REQUESTS_COLLECTION)
                .document(requestId)
                .update("status", FriendRequestStatus.REJECTED.name)
                .await()
            
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: resourceProvider.getString(R.string.friend_request_reject_error))
        }
    }
    
    fun getFriendsFlow(userId: String): Flow<Resource<List<User>>> = callbackFlow {
        val listener = firestore.collection(Constants.FRIENDSHIPS_COLLECTION)
            .whereArrayContains("users", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Resource.Error(error.message ?: "Error"))
                    return@addSnapshotListener
                }
                
                val friendships = snapshot?.documents
                    ?.mapNotNull { it.toObject(Friendship::class.java) }
                    ?: emptyList()
                
                // Obtener IDs de amigos
                val friendIds = friendships.flatMap { friendship ->
                    friendship.users.filter { it != userId }
                }
                
                if (friendIds.isEmpty()) {
                    trySend(Resource.Success(emptyList()))
                    return@addSnapshotListener
                }
                
                // Obtener información de amigos
                firestore.collection(Constants.USERS_COLLECTION)
                    .whereIn("uid", friendIds)
                    .get()
                    .addOnSuccessListener { usersSnapshot ->
                        val friends = usersSnapshot.documents
                            .mapNotNull { it.toObject(User::class.java) }
                        trySend(Resource.Success(friends))
                    }
                    .addOnFailureListener { e ->
                        trySend(Resource.Error(e.message ?: resourceProvider.getString(R.string.friends_load_error)))
                    }
            }
        
        awaitClose { listener.remove() }
    }
    
    suspend fun removeFriend(userId: String, friendId: String): Resource<Unit> {
        return try {
            val friendships = firestore.collection(Constants.FRIENDSHIPS_COLLECTION)
                .whereArrayContains("users", userId)
                .get()
                .await()
            
            val friendshipToRemove = friendships.documents
                .mapNotNull { it.toObject(Friendship::class.java) }
                .firstOrNull { it.users.contains(friendId) }
            
            if (friendshipToRemove != null) {
                firestore.collection(Constants.FRIENDSHIPS_COLLECTION)
                    .document(friendshipToRemove.id)
                    .delete()
                    .await()
                Resource.Success(Unit)
            } else {
                Resource.Error(resourceProvider.getString(R.string.friendship_not_found))
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: resourceProvider.getString(R.string.friend_remove_error))
        }
    }
    
    suspend fun areFriends(userId: String, otherUserId: String): Boolean {
        return try {
            val friendships = firestore.collection(Constants.FRIENDSHIPS_COLLECTION)
                .whereArrayContains("users", userId)
                .get()
                .await()
            
            friendships.documents
                .mapNotNull { it.toObject(Friendship::class.java) }
                .any { it.users.contains(otherUserId) }
        } catch (e: Exception) {
            false
        }
    }
}
