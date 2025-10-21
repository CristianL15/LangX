package com.langx.app.data.model

import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class FriendRequest(
    val id: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val senderPhotoUrl: String = "",
    val receiverId: String = "",
    val status: FriendRequestStatus = FriendRequestStatus.PENDING,
    @ServerTimestamp
    val createdAt: Date? = null
) {
    constructor() : this("", "", "", "", "", FriendRequestStatus.PENDING, null)
}

enum class FriendRequestStatus {
    PENDING,
    ACCEPTED,
    REJECTED
}
