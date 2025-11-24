package com.langx.app.data.repository

import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.langx.app.data.model.User
import com.langx.app.util.Constants
import com.langx.app.util.Resource
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) {
    val currentUser: FirebaseUser? get() = auth.currentUser
    
    fun isUserAuthenticated(): Boolean = auth.currentUser != null
    
    suspend fun login(email: String, password: String): Resource<FirebaseUser> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            val user = result.user!!
            
            // Marcar usuario como online de forma asíncrona (no bloquea login)
            try {
                updateUserOnlineStatus(user.uid, true)
            } catch (e: Exception) {
                // Ignorar errores de presencia
            }
            
            Resource.Success(user)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error al iniciar sesión")
        }
    }
    
    suspend fun register(
        email: String,
        password: String,
        displayName: String,
        nativeLanguage: String,
        learningLanguages: List<String>
    ): Resource<FirebaseUser> {
        return try {
            android.util.Log.d("AuthRepository", "Iniciando registro para: $email")
            
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val user = result.user!!
            
            android.util.Log.d("AuthRepository", "Usuario creado en Auth: ${user.uid}")
            
            // Crear perfil de usuario en Firestore
            val userProfile = User(
                uid = user.uid,
                email = email,
                displayName = displayName,
                nativeLanguage = nativeLanguage,
                learningLanguages = learningLanguages,
                isOnline = true
            )
            
            android.util.Log.d("AuthRepository", "Guardando perfil en Firestore...")
            
            firestore.collection(Constants.USERS_COLLECTION)
                .document(user.uid)
                .set(userProfile)
                .await()
            
            android.util.Log.d("AuthRepository", "Registro completado exitosamente")
            
            Resource.Success(user)
        } catch (e: Exception) {
            android.util.Log.e("AuthRepository", "Error en registro: ${e.message}", e)
            Resource.Error(e.message ?: "Error al registrarse")
        }
    }
    
    suspend fun loginWithGoogle(account: GoogleSignInAccount): Resource<FirebaseUser> {
        return try {
            val credential = GoogleAuthProvider.getCredential(account.idToken, null)
            val result = auth.signInWithCredential(credential).await()
            val user = result.user!!
            
            // Verificar si el usuario ya existe en Firestore
            val userDoc = firestore.collection(Constants.USERS_COLLECTION)
                .document(user.uid)
                .get()
                .await()
            
            if (!userDoc.exists()) {
                // Crear nuevo perfil si no existe
                val userProfile = User(
                    uid = user.uid,
                    email = user.email ?: "",
                    displayName = user.displayName ?: "",
                    photoUrl = user.photoUrl?.toString() ?: "",
                    isOnline = true
                )
                
                firestore.collection(Constants.USERS_COLLECTION)
                    .document(user.uid)
                    .set(userProfile)
                    .await()
            }
            
            // Marcar como online de forma asíncrona (no bloquea login)
            try {
                updateUserOnlineStatus(user.uid, true)
            } catch (e: Exception) {
                // Ignorar errores de presencia
            }
            
            Resource.Success(user)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error al iniciar sesión con Google")
        }
    }
    
    suspend fun resetPassword(email: String): Resource<Unit> {
        return try {
            android.util.Log.d("AuthRepository", "Enviando correo de recuperación a: $email")
            auth.sendPasswordResetEmail(email).await()
            android.util.Log.d("AuthRepository", "Correo de recuperación enviado exitosamente a: $email")
            android.util.Log.d("AuthRepository", "IMPORTANTE: Revisa la bandeja de SPAM si no llega el correo")
            Resource.Success(Unit)
        } catch (e: Exception) {
            android.util.Log.e("AuthRepository", "Error al enviar correo: ${e.message}", e)
            Resource.Error(e.message ?: "Error al enviar correo de recuperación")
        }
    }
    
    suspend fun updatePassword(newPassword: String): Resource<Unit> {
        return try {
            auth.currentUser?.updatePassword(newPassword)?.await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error al actualizar contraseña")
        }
    }
    
    suspend fun logout(): Resource<Unit> {
        return try {
            // Marcar como offline de forma asíncrona (no bloquea logout)
            currentUser?.uid?.let { uid ->
                try {
                    updateUserOnlineStatus(uid, false)
                } catch (e: Exception) {
                    // Ignorar errores de presencia
                }
            }
            auth.signOut()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error al cerrar sesión")
        }
    }
    
    suspend fun updateUserOnlineStatus(uid: String, isOnline: Boolean) {
        try {
            val updates = hashMapOf<String, Any>(
                "isOnline" to isOnline,
                "lastSeen" to com.google.firebase.Timestamp.now()
            )
            
            // NO usar await() - fire and forget para no bloquear
            firestore.collection(Constants.USERS_COLLECTION)
                .document(uid)
                .update(updates)
                .addOnSuccessListener {
                    android.util.Log.d("AuthRepository", "User $uid status updated to: ${if (isOnline) "online" else "offline"}")
                }
                .addOnFailureListener { e ->
                    android.util.Log.e("AuthRepository", "Error updating status: ${e.message}")
                }
        } catch (e: Exception) {
            android.util.Log.e("AuthRepository", "Error updating status: ${e.message}")
        }
    }
}
