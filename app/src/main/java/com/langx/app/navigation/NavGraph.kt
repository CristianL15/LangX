package com.langx.app.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.langx.app.ui.auth.login.LoginScreen
import com.langx.app.ui.auth.register.RegisterScreen
import com.langx.app.ui.auth.welcome.WelcomeScreen
import com.langx.app.ui.auth.forgot.ForgotPasswordScreen
import com.langx.app.ui.chat.ChatScreen
import com.langx.app.ui.friends.FriendRequestsScreen
import com.langx.app.ui.main.MainScreen
import com.langx.app.ui.profile.EditProfileScreen
import com.langx.app.ui.users.SearchUsersScreen

@Composable
fun NavGraph(
    navController: NavHostController,
    startDestination: String
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // Auth screens
        composable(Screen.Splash.route) {
            WelcomeScreen(navController)
        }
        
        composable(Screen.Login.route) {
            LoginScreen(navController)
        }
        
        composable(Screen.Register.route) {
            RegisterScreen(navController)
        }
        
        // Forgot Password
        composable(Screen.ForgotPassword.route) {
            ForgotPasswordScreen(navController)
        }
        
        // Main screens
        composable(Screen.Main.route) {
            MainScreen(navController)
        }
        
        // Search users
        composable(Screen.SearchUsers.route) {
            SearchUsersScreen(navController)
        }
        
        // Friend requests
        composable(Screen.FriendRequests.route) {
            FriendRequestsScreen(navController)
        }
        
        // Edit profile
        composable(Screen.EditProfile.route) {
            EditProfileScreen(navController)
        }
        
        // Chat
        composable(
            route = Screen.Chat.route,
            arguments = listOf(
                navArgument("chatId") { type = NavType.StringType },
                navArgument("otherUserId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val chatId = backStackEntry.arguments?.getString("chatId")
            val otherUserId = backStackEntry.arguments?.getString("otherUserId") ?: ""
            val otherUserName = backStackEntry.savedStateHandle.get<String>("otherUserName") ?: ""
            val otherUserPhoto = backStackEntry.savedStateHandle.get<String>("otherUserPhoto") ?: ""
            
            ChatScreen(
                navController = navController,
                chatId = chatId,
                otherUserId = otherUserId,
                otherUserName = otherUserName,
                otherUserPhoto = otherUserPhoto
            )
        }
    }
}
