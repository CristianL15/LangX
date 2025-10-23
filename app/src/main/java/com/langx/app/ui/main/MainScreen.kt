package com.langx.app.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.google.firebase.auth.FirebaseAuth
import com.langx.app.R
import com.langx.app.data.model.User
import com.langx.app.navigation.Screen
import com.langx.app.ui.chats.ChatsState
import com.langx.app.ui.chats.ChatsViewModel
import com.langx.app.ui.friends.FriendsState
import com.langx.app.ui.friends.FriendsViewModel
import com.langx.app.ui.profile.ProfileScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    navController: NavController
) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf(
        stringResource(R.string.nav_chats),
        stringResource(R.string.nav_friends),
        stringResource(R.string.nav_profile)
    )
    val icons = listOf(
        Icons.Default.Chat,
        Icons.Default.People,
        Icons.Default.Person
    )
    
    Scaffold(
        topBar = {
            if (selectedTab != 2) { // No mostrar TopBar en perfil (tiene el suyo)
                TopAppBar(
                    title = { 
                        Text(
                            text = tabs[selectedTab],
                            style = MaterialTheme.typography.titleMedium
                        ) 
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Black
                    ),
                    actions = {
                        if (selectedTab == 0) {
                            // Botón de búsqueda de usuarios en la pestaña de chats
                            IconButton(onClick = { navController.navigate(Screen.SearchUsers.route) }) {
                                Icon(Icons.Default.Search, stringResource(R.string.chats_search))
                            }
                        }
                        if (selectedTab == 1) {
                            // Botón de solicitudes de amistad
                            IconButton(onClick = { navController.navigate(Screen.FriendRequests.route) }) {
                                Icon(Icons.Default.PersonAdd, stringResource(R.string.friends_requests))
                            }
                        }
                    },
                    modifier = Modifier.height(56.dp)
                )
            }
        },
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .background(Color.Black),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEachIndexed { index, title ->
                    IconButton(
                        onClick = { selectedTab = index },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            icons[index],
                            contentDescription = title,
                            modifier = Modifier.size(30.dp),
                            tint = if (selectedTab == index) 
                                Color(0xFFBB86FC) 
                            else 
                                Color(0xFF808080)
                        )
                    }
                }
            }
        },
        containerColor = Color.Black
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
                0 -> ChatsTab(navController)
                1 -> FriendsTab(navController)
                2 -> ProfileScreen(navController)
            }
        }
    }
}

@Composable
fun ChatsTab(
    navController: NavController,
    viewModel: ChatsViewModel = hiltViewModel()
) {
    val chatsState by viewModel.chatsState.collectAsState()
    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    
    var chatToDelete by remember { mutableStateOf<String?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    
    LaunchedEffect(Unit) {
        viewModel.loadChats()
    }
    
    when (val state = chatsState) {
        is ChatsState.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
        is ChatsState.Success -> {
            if (state.chats.isEmpty()) {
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
                            stringResource(R.string.chats_no_chats),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            stringResource(R.string.chats_start_conversation),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 0.dp,
                        top = 16.dp,
                        end = 0.dp,
                        bottom = 90.dp
                    ),
                    verticalArrangement = Arrangement.Top
                ) {
                    items(state.chats, key = { it.id }) { chat ->
                        val otherUserId = chat.participants.firstOrNull { it != currentUserId } ?: ""
                        val otherUserInfo = chat.participantsInfo[otherUserId]
                        val unreadCount = chat.unreadCount[currentUserId] ?: 0
                        
                        val dismissState = rememberSwipeToDismissBoxState(
                            confirmValueChange = { dismissValue ->
                                if (dismissValue == SwipeToDismissBoxValue.EndToStart) {
                                    chatToDelete = chat.id
                                    showDeleteDialog = true
                                    false // No eliminar todavía, esperar confirmación
                                } else {
                                    false
                                }
                            }
                        )
                        
                        SwipeToDismissBox(
                            state = dismissState,
                            backgroundContent = {
                                val color = when (dismissState.dismissDirection) {
                                    SwipeToDismissBoxValue.EndToStart -> MaterialTheme.colorScheme.error
                                    else -> Color.Transparent
                                }
                                
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(color)
                                        .padding(horizontal = 20.dp),
                                    contentAlignment = Alignment.CenterEnd
                                ) {
                                    if (dismissState.dismissDirection == SwipeToDismissBoxValue.EndToStart) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Eliminar",
                                            tint = Color.White,
                                            modifier = Modifier.size(32.dp)
                                        )
                                    }
                                }
                            },
                            enableDismissFromStartToEnd = false,
                            enableDismissFromEndToStart = true
                        ) {
                            ChatListItem(
                                chat = chat,
                                otherUserName = otherUserInfo?.displayName ?: "Usuario",
                                otherUserPhoto = otherUserInfo?.photoUrl ?: "",
                                unreadCount = unreadCount,
                                isOwnMessage = chat.lastMessageSenderId == currentUserId,
                                onClick = {
                                    navController.currentBackStackEntry?.savedStateHandle?.set("otherUserName", otherUserInfo?.displayName ?: "")
                                    navController.currentBackStackEntry?.savedStateHandle?.set("otherUserPhoto", otherUserInfo?.photoUrl ?: "")
                                    navController.navigate(Screen.Chat.createRoute(chat.id, otherUserId))
                                }
                            )
                        }
                    }
                }
            }
        }
        is ChatsState.Error -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.Error,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(state.message, color = MaterialTheme.colorScheme.error)
                }
            }
        }
        is ChatsState.Idle -> {
            // Estado inicial
        }
    }
    
    // Diálogo de confirmación para eliminar chat
    if (showDeleteDialog && chatToDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            icon = {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            },
            title = { Text(stringResource(R.string.delete_chat_title)) },
            text = { Text(stringResource(R.string.delete_chat_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        chatToDelete?.let { viewModel.deleteChat(it) }
                        showDeleteDialog = false
                        chatToDelete = null
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text(stringResource(R.string.delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { 
                    showDeleteDialog = false
                    chatToDelete = null
                }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}

@Composable
fun ChatListItem(
    chat: com.langx.app.data.model.Chat,
    otherUserName: String,
    otherUserPhoto: String,
    unreadCount: Int,
    isOwnMessage: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Foto de perfil
            AsyncImage(
                model = otherUserPhoto.ifEmpty { "https://ui-avatars.com/api/?name=$otherUserName&background=random" },
                contentDescription = "Foto de $otherUserName",
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
            
            Spacer(modifier = Modifier.width(12.dp))
            
            // Información del chat
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = otherUserName,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f)
                    )
                    
                    chat.lastMessageTime?.let { timestamp ->
                        Text(
                            text = formatChatTimestamp(timestamp),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isOwnMessage) {
                            stringResource(R.string.chats_you, chat.lastMessage)
                        } else {
                            chat.lastMessage
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (unreadCount > 0 && !isOwnMessage) 
                            MaterialTheme.colorScheme.onSurface 
                        else 
                            MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        modifier = Modifier.weight(1f)
                    )
                    
                    if (unreadCount > 0) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Badge(
                            containerColor = MaterialTheme.colorScheme.primary
                        ) {
                            Text(
                                text = if (unreadCount > 99) "99+" else unreadCount.toString(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatChatTimestamp(date: java.util.Date): String {
    val now = java.util.Calendar.getInstance()
    val messageTime = java.util.Calendar.getInstance().apply { time = date }
    
    return when {
        now.get(java.util.Calendar.DATE) == messageTime.get(java.util.Calendar.DATE) -> {
            java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(date)
        }
        now.get(java.util.Calendar.YEAR) == messageTime.get(java.util.Calendar.YEAR) &&
        now.get(java.util.Calendar.WEEK_OF_YEAR) == messageTime.get(java.util.Calendar.WEEK_OF_YEAR) -> {
            java.text.SimpleDateFormat("EEE", java.util.Locale.getDefault()).format(date)
        }
        now.get(java.util.Calendar.YEAR) == messageTime.get(java.util.Calendar.YEAR) -> {
            java.text.SimpleDateFormat("dd MMM", java.util.Locale.getDefault()).format(date)
        }
        else -> {
            java.text.SimpleDateFormat("dd/MM/yy", java.util.Locale.getDefault()).format(date)
        }
    }
}

@Composable
fun FriendsTab(
    navController: NavController,
    viewModel: FriendsViewModel = hiltViewModel()
) {
    val friendsState by viewModel.friendsState.collectAsState()
    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    
    LaunchedEffect(Unit) {
        if (currentUserId.isNotEmpty()) {
            viewModel.loadFriends(currentUserId)
        }
    }
    
    when (val state = friendsState) {
        is FriendsState.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
        is FriendsState.Success -> {
            if (state.friends.isEmpty()) {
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
                            stringResource(R.string.friends_no_friends),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            stringResource(R.string.friends_send_requests),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        top = 16.dp,
                        end = 16.dp,
                        bottom = 90.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.friends) { friend ->
                        FriendItem(
                            friend = friend,
                            onChatClick = {
                                navController.currentBackStackEntry?.savedStateHandle?.set("otherUserName", friend.displayName)
                                navController.currentBackStackEntry?.savedStateHandle?.set("otherUserPhoto", friend.photoUrl)
                                navController.navigate(Screen.Chat.createRoute("new", friend.uid))
                            }
                        )
                    }
                }
            }
        }
        is FriendsState.Error -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Error,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        state.message,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
        is FriendsState.Idle -> {
            // Estado inicial, no mostrar nada
        }
    }
}

@Composable
fun FriendItem(
    friend: User,
    onChatClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onChatClick)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Foto de perfil
            AsyncImage(
                model = friend.photoUrl.ifEmpty { "https://ui-avatars.com/api/?name=${friend.displayName}&background=random" },
                contentDescription = "Foto de ${friend.displayName}",
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            // Información del amigo
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = friend.displayName,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "${stringResource(R.string.search_users_learning)} ${friend.learningLanguages.firstOrNull() ?: "N/A"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "•",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${stringResource(R.string.search_users_speaks)} ${friend.nativeLanguage}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
            
            // Botón de chat
            IconButton(onClick = onChatClick) {
                Icon(
                    imageVector = Icons.Default.Chat,
                    contentDescription = "Chatear",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
