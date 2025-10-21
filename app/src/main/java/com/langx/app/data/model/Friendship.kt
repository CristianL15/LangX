package com.langx.app.data.model

import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class Friendship(
    val id: String = "",
    val users: List<String> = emptyList(), // UIDs de los dos amigos
    @ServerTimestamp
    val createdAt: Date? = null
) {
    constructor() : this("", emptyList(), null)
}
