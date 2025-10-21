package com.langx.app.util

object Constants {
    // Firebase Collections
    const val USERS_COLLECTION = "users"
    const val CHATS_COLLECTION = "chats"
    const val MESSAGES_COLLECTION = "messages"
    const val FRIEND_REQUESTS_COLLECTION = "friend_requests"
    const val FRIENDSHIPS_COLLECTION = "friendships"
    
    // DataStore Keys
    const val USER_PREFERENCES = "user_preferences"
    const val USER_ID_KEY = "user_id"
    const val IS_LOGGED_IN_KEY = "is_logged_in"
    
    // Request Codes
    const val RC_SIGN_IN = 9001
    
    // Languages
    val SUPPORTED_LANGUAGES = mapOf(
        "es" to "Español",
        "en" to "English",
        "fr" to "Français",
        "de" to "Deutsch",
        "it" to "Italiano",
        "pt" to "Português",
        "ru" to "Русский",
        "zh" to "中文",
        "ja" to "日本語",
        "ko" to "한국어",
        "ar" to "العربية"
    )
}
