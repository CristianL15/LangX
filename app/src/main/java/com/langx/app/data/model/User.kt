package com.langx.app.data.model

import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class User(
    val uid: String = "",
    val email: String = "",
    val displayName: String = "",
    val photoUrl: String = "",
    val bio: String = "",
    val nativeLanguage: String = "", // Código de idioma: "es", "en", etc.
    val learningLanguages: List<String> = emptyList(), // Lista de idiomas que está aprendiendo
    val isOnline: Boolean = false,
    @ServerTimestamp
    val lastSeen: Date? = null,
    @ServerTimestamp
    val createdAt: Date? = null,
    val fcmToken: String = "" // Para notificaciones push
) {
    // Constructor sin argumentos requerido por Firebase
    constructor() : this("", "", "", "", "", "", emptyList(), false, null, null, "")
}
