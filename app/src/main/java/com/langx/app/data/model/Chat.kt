package com.langx.app.data.model

import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class Chat(
    val id: String = "",
    val participants: List<String> = emptyList(), // UIDs de los usuarios
    val participantsInfo: Map<String, UserBasicInfo> = emptyMap(), // Info básica de cada participante
    val lastMessage: String = "",
    val lastMessageSenderId: String = "",
    @ServerTimestamp
    val lastMessageTime: Date? = null,
    val unreadCount: Map<String, Int> = emptyMap(), // Mensajes no leídos por cada usuario
    @ServerTimestamp
    val createdAt: Date? = null
) {
    constructor() : this("", emptyList(), emptyMap(), "", "", null, emptyMap(), null)
}

data class UserBasicInfo(
    val uid: String = "",
    val displayName: String = "",
    val photoUrl: String = "",
    val isOnline: Boolean = false
) {
    constructor() : this("", "", "", false)
}
