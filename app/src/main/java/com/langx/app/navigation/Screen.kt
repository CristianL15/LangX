package com.langx.app.navigation

sealed class Screen(val route: String) {
    // Auth
    object Splash : Screen("splash")
    object Login : Screen("login")
    object Register : Screen("register")
    object ForgotPassword : Screen("forgot_password")
    object CompleteProfile : Screen("complete_profile")
    
    // Main
    object Main : Screen("main")
    object Chats : Screen("chats")
    object Friends : Screen("friends")
    object Profile : Screen("profile")
    
    // Details
    object Chat : Screen("chat/{chatId}/{otherUserId}") {
        fun createRoute(chatId: String, otherUserId: String) = "chat/$chatId/$otherUserId"
    }
    object UserProfile : Screen("user_profile/{userId}") {
        fun createRoute(userId: String) = "user_profile/$userId"
    }
    object EditProfile : Screen("edit_profile")
    object SearchUsers : Screen("search_users")
    object FriendRequests : Screen("friend_requests")
}
