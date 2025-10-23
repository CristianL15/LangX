package com.langx.app.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.langx.app.R
import com.langx.app.util.Constants

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    navController: NavController,
    viewModel: EditProfileViewModel = hiltViewModel()
) {
    val profileState by viewModel.profileState.collectAsState()
    val updateState by viewModel.updateState.collectAsState()
    val scrollState = rememberScrollState()
    
    var displayName by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("") }
    var nativeLanguage by remember { mutableStateOf("") }
    var learningLanguages by remember { mutableStateOf<List<String>>(emptyList()) }
    var photoUrl by remember { mutableStateOf("") }
    
    var showNativeLanguageMenu by remember { mutableStateOf(false) }
    var showLearningLanguagesDialog by remember { mutableStateOf(false) }
    
    val snackbarHostState = remember { SnackbarHostState() }
    
    // Cargar datos iniciales
    LaunchedEffect(Unit) {
        viewModel.loadUserProfile()
    }
    
    // Actualizar campos cuando se carga el perfil
    LaunchedEffect(profileState) {
        if (profileState is ProfileState.Success) {
            val user = (profileState as ProfileState.Success).user
            displayName = user.displayName
            bio = user.bio
            nativeLanguage = user.nativeLanguage
            learningLanguages = user.learningLanguages
            photoUrl = user.photoUrl
        }
    }
    
    // Capturar el string fuera del LaunchedEffect
    val profileUpdatedMessage = stringResource(R.string.profile_updated_success)
    
    // Observar estado de actualización
    LaunchedEffect(updateState) {
        when (updateState) {
            is UpdateProfileState.Success -> {
                snackbarHostState.showSnackbar(profileUpdatedMessage)
                navController.popBackStack()
            }
            is UpdateProfileState.Error -> {
                snackbarHostState.showSnackbar((updateState as UpdateProfileState.Error).message)
            }
            else -> {}
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.edit_profile_title)) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.register_back))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = androidx.compose.ui.graphics.Color.Black
                ),
                actions = {
                    TextButton(
                        onClick = {
                            viewModel.updateProfile(
                                displayName = displayName,
                                bio = bio,
                                nativeLanguage = nativeLanguage,
                                learningLanguages = learningLanguages,
                                photoUrl = photoUrl
                            )
                        },
                        enabled = updateState !is UpdateProfileState.Loading,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                    ) {
                        Text(
                            stringResource(R.string.edit_profile_save),
                            color = androidx.compose.ui.graphics.Color(0xFF4A90E2),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                },
                modifier = Modifier.height(56.dp)
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = androidx.compose.ui.graphics.Color.Black
    ) { padding ->
        when (val state = profileState) {
            is ProfileState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            
            is ProfileState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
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
                        Text(state.message)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { viewModel.loadUserProfile() }) {
                            Text("Reintentar")
                        }
                    }
                }
            }
            
            is ProfileState.Success -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(scrollState)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Foto de perfil
                    Box(
                        modifier = Modifier.clickable { /* TODO: Cambiar foto */ }
                    ) {
                        if (photoUrl.isNotEmpty()) {
                            AsyncImage(
                                model = photoUrl,
                                contentDescription = "Foto de perfil",
                                modifier = Modifier
                                    .size(120.dp)
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(120.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.Person,
                                    contentDescription = null,
                                    modifier = Modifier.size(60.dp),
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                        
                        // Indicador de edición
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.CameraAlt,
                                contentDescription = "Cambiar foto",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(32.dp))
                    
                    // Nombre
                    OutlinedTextField(
                        value = displayName,
                        onValueChange = { displayName = it },
                        label = { Text(stringResource(R.string.name_user)) },
                        leadingIcon = {
                            Icon(Icons.Default.Person, contentDescription = null)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Biografía
                    OutlinedTextField(
                        value = bio,
                        onValueChange = { bio = it },
                        label = { Text(stringResource(R.string.edit_profile_bio)) },
                        leadingIcon = {
                            Icon(Icons.Default.Info, contentDescription = null)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        maxLines = 5
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Idioma nativo
                    ExposedDropdownMenuBox(
                        expanded = showNativeLanguageMenu,
                        onExpandedChange = { showNativeLanguageMenu = it }
                    ) {
                        OutlinedTextField(
                            value = Constants.SUPPORTED_LANGUAGES[nativeLanguage] ?: nativeLanguage,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(stringResource(R.string.edit_profile_native_language)) },
                            leadingIcon = {
                                Icon(Icons.Default.Language, contentDescription = null)
                            },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = showNativeLanguageMenu)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(),
                            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                        )
                        
                        ExposedDropdownMenu(
                            expanded = showNativeLanguageMenu,
                            onDismissRequest = { showNativeLanguageMenu = false }
                        ) {
                            Constants.SUPPORTED_LANGUAGES.forEach { (code, name) ->
                                DropdownMenuItem(
                                    text = { Text(name) },
                                    onClick = {
                                        nativeLanguage = code
                                        showNativeLanguageMenu = false
                                    }
                                )
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Idiomas que está aprendiendo
                    OutlinedCard(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { showLearningLanguagesDialog = true }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.School, contentDescription = null)
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.learning_languages_title),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                if (learningLanguages.isEmpty()) {
                                    Text(
                                        text = stringResource(R.string.select_languages),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                } else {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        learningLanguages.forEach { langCode ->
                                            AssistChip(
                                                onClick = { },
                                                label = {
                                                    Text(
                                                        Constants.SUPPORTED_LANGUAGES[langCode] ?: langCode,
                                                        style = MaterialTheme.typography.bodySmall
                                                    )
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                            Icon(Icons.Default.ChevronRight, contentDescription = null)
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(32.dp))
                    
                    // Botón guardar (también en el TopBar)
                    if (updateState is UpdateProfileState.Loading) {
                        CircularProgressIndicator()
                    }
                }
            }
        }
    }
    
    // Diálogo para seleccionar idiomas de aprendizaje
    if (showLearningLanguagesDialog) {
        var tempSelectedLanguages by remember { mutableStateOf(learningLanguages.toSet()) }
        
        AlertDialog(
            onDismissRequest = { showLearningLanguagesDialog = false },
            title = { Text(stringResource(R.string.learning_languages_title)) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    Constants.SUPPORTED_LANGUAGES.forEach { (code, name) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    tempSelectedLanguages = if (tempSelectedLanguages.contains(code)) {
                                        tempSelectedLanguages - code
                                    } else {
                                        tempSelectedLanguages + code
                                    }
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = tempSelectedLanguages.contains(code),
                                onCheckedChange = {
                                    tempSelectedLanguages = if (it) {
                                        tempSelectedLanguages + code
                                    } else {
                                        tempSelectedLanguages - code
                                    }
                                }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(name)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        learningLanguages = tempSelectedLanguages.toList()
                        showLearningLanguagesDialog = false
                    }
                ) {
                    Text(stringResource(R.string.accept))
                }
            },
            dismissButton = {
                TextButton(onClick = { showLearningLanguagesDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}
