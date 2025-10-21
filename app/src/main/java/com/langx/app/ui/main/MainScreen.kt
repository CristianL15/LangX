package com.langx.app.ui.main

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.langx.app.navigation.Screen
import com.langx.app.ui.profile.ProfileScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    navController: NavController
) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Chats", "Amigos", "Perfil")
    val icons = listOf(
        Icons.Default.Chat,
        Icons.Default.People,
        Icons.Default.Person
    )
    
    Scaffold(
        topBar = {
            if (selectedTab != 2) { // No mostrar TopBar en perfil (tiene el suyo)
                TopAppBar(
                    title = { Text(tabs[selectedTab]) },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    actions = {
                        if (selectedTab == 0) {
                            // Botón de búsqueda de usuarios en la pestaña de chats
                            IconButton(onClick = { navController.navigate(Screen.SearchUsers.route) }) {
                                Icon(Icons.Default.Search, "Buscar usuarios")
                            }
                        }
                        if (selectedTab == 1) {
                            // Botón de solicitudes de amistad
                            IconButton(onClick = { navController.navigate(Screen.FriendRequests.route) }) {
                                Icon(Icons.Default.PersonAdd, "Solicitudes")
                            }
                        }
                    }
                )
            }
        },
        bottomBar = {
            NavigationBar {
                tabs.forEachIndexed { index, title ->
                    NavigationBarItem(
                        icon = { Icon(icons[index], contentDescription = title) },
                        label = { Text(title) },
                        selected = selectedTab == index,
                        onClick = { selectedTab = index }
                    )
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (selectedTab != 2) Modifier.padding(padding)
                    else Modifier // ProfileScreen maneja su propio padding
                )
        ) {
            when (selectedTab) {
                0 -> ChatsTab()
                1 -> FriendsTab()
                2 -> ProfileScreen(navController)
            }
        }
    }
}

@Composable
fun ChatsTab() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.Chat,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "No hay chats",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Busca amigos y comienza a conversar",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun FriendsTab() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.People,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "No hay amigos",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Envía solicitudes de amistad para practicar idiomas",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
