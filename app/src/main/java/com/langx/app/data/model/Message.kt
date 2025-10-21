package com.langx.app.data.model

import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class Message(
    val id: String = "",
    val chatId: String = "",
    val senderId: String = "",
    val receiverId: String = "",
    val text: String = "",
    val translatedText: String? = null, // Texto traducido automáticamente
    val isTranslated: Boolean = false,
    val type: MessageType = MessageType.TEXT,
    val imageUrl: String? = null,
    @ServerTimestamp
    val timestamp: Date? = null,
    val isRead: Boolean = false
) {
    constructor() : this("", "", "", "", "", null, false, MessageType.TEXT, null, null, false)
}

enum class MessageType {
    TEXT,
    IMAGE
}
