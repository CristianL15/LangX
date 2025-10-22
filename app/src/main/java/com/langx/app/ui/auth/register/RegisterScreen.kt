package com.langx.app.ui.auth.register

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.langx.app.navigation.Screen
import com.langx.app.ui.auth.AuthState
import com.langx.app.ui.auth.AuthViewModel
import com.langx.app.util.Constants

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    navController: NavController,
    viewModel: AuthViewModel = hiltViewModel()
) {
    var displayName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    
    var selectedNativeLanguage by remember { mutableStateOf("") }
    var selectedLearningLanguages by remember { mutableStateOf<Set<String>>(emptySet()) }
    var showNativeLanguageMenu by remember { mutableStateOf(false) }
    var showLearningLanguageMenu by remember { mutableStateOf(false) }
    
    var errorMessage by remember { mutableStateOf<String?>(null) }
    
    val authState by viewModel.authState.collectAsState()
    val scrollState = rememberScrollState()
    
    // Observar estado de autenticación
    LaunchedEffect(authState) {
        android.util.Log.d("RegisterScreen", "Estado cambiado a: $authState")
        when (authState) {
            is AuthState.Authenticated -> {
                android.util.Log.d("RegisterScreen", "Navegando a Main")
                navController.navigate(Screen.Main.route) {
                    popUpTo(Screen.Register.route) { inclusive = true }
                }
            }
            is AuthState.Error -> {
                android.util.Log.e("RegisterScreen", "Error: ${(authState as AuthState.Error).message}")
                errorMessage = (authState as AuthState.Error).message
            }
            else -> {}
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Crear Cuenta") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = androidx.compose.ui.graphics.Color.Black
                ),
                modifier = Modifier.height(56.dp)
            )
        },
        containerColor = androidx.compose.ui.graphics.Color.Black
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = padding.calculateTopPadding())
                .verticalScroll(scrollState)
                .padding(24.dp)
                .imePadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.PersonAdd,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "Únete a LangX",
                style = MaterialTheme.typography.headlineMedium
            )
            
            Text(
                text = "Aprende idiomas conversando con personas reales",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Nombre de usuario
            OutlinedTextField(
                value = displayName,
                onValueChange = { displayName = it },
                label = { Text("Nombre de usuario") },
                leadingIcon = {
                    Icon(Icons.Default.Person, contentDescription = null)
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Email
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Correo electrónico") },
                leadingIcon = {
                    Icon(Icons.Default.Email, contentDescription = null)
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Contraseña
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Contraseña") },
                leadingIcon = {
                    Icon(Icons.Default.Lock, contentDescription = null)
                },
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = if (passwordVisible) "Ocultar" else "Mostrar"
                        )
                    }
                },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Confirmar contraseña
            OutlinedTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                label = { Text("Confirmar contraseña") },
                leadingIcon = {
                    Icon(Icons.Default.Lock, contentDescription = null)
                },
                trailingIcon = {
                    IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                        Icon(
                            imageVector = if (confirmPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = if (confirmPasswordVisible) "Ocultar" else "Mostrar"
                        )
                    }
                },
                visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Divider para idiomas
            HorizontalDivider()
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "Información de idiomas",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.align(Alignment.Start)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Idioma nativo
            ExposedDropdownMenuBox(
                expanded = showNativeLanguageMenu,
                onExpandedChange = { showNativeLanguageMenu = it }
            ) {
                OutlinedTextField(
                    value = Constants.SUPPORTED_LANGUAGES[selectedNativeLanguage] ?: "Selecciona tu idioma nativo",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Idioma nativo") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = showNativeLanguageMenu)
                    },
                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                )
                
                ExposedDropdownMenu(
                    expanded = showNativeLanguageMenu,
                    onDismissRequest = { showNativeLanguageMenu = false }
                ) {
                    Constants.SUPPORTED_LANGUAGES.forEach { (code, name) ->
                        DropdownMenuItem(
                            text = { Text(name) },
                            onClick = {
                                selectedNativeLanguage = code
                                showNativeLanguageMenu = false
                            }
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Idiomas que quiere aprender
            Text(
                text = "Idiomas que quiero aprender:",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.align(Alignment.Start)
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Chips de idiomas seleccionados
            if (selectedLearningLanguages.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    selectedLearningLanguages.forEach { langCode ->
                        FilterChip(
                            selected = true,
                            onClick = {
                                selectedLearningLanguages = selectedLearningLanguages - langCode
                            },
                            label = { Text(Constants.SUPPORTED_LANGUAGES[langCode] ?: langCode) },
                            trailingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Eliminar",
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
            
            // Botón para agregar idiomas
            OutlinedButton(
                onClick = { showLearningLanguageMenu = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Agregar idioma de aprendizaje")
            }
            
            // Menú de selección de idiomas de aprendizaje
            DropdownMenu(
                expanded = showLearningLanguageMenu,
                onDismissRequest = { showLearningLanguageMenu = false }
            ) {
                Constants.SUPPORTED_LANGUAGES.forEach { (code, name) ->
                    if (code != selectedNativeLanguage && code !in selectedLearningLanguages) {
                        DropdownMenuItem(
                            text = { Text(name) },
                            onClick = {
                                selectedLearningLanguages = selectedLearningLanguages + code
                                showLearningLanguageMenu = false
                            }
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Botón de registro
            Button(
                onClick = {
                    android.util.Log.d("RegisterScreen", "Click en crear cuenta")
                    errorMessage = when {
                        displayName.isBlank() -> "Ingresa tu nombre"
                        email.isBlank() -> "Ingresa tu correo"
                        password.length < 6 -> "La contraseña debe tener al menos 6 caracteres"
                        password != confirmPassword -> "Las contraseñas no coinciden"
                        selectedNativeLanguage.isEmpty() -> "Selecciona tu idioma nativo"
                        selectedLearningLanguages.isEmpty() -> "Selecciona al menos un idioma de aprendizaje"
                        else -> {
                            android.util.Log.d("RegisterScreen", "Iniciando registro...")
                            viewModel.register(
                                email = email,
                                password = password,
                                displayName = displayName,
                                nativeLanguage = selectedNativeLanguage,
                                learningLanguages = selectedLearningLanguages.toList()
                            )
                            null
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                enabled = authState !is AuthState.Loading
            ) {
                if (authState is AuthState.Loading) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Creando cuenta...")
                    }
                } else {
                    Text("Crear Cuenta")
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Link de login
            Row {
                Text("¿Ya tienes cuenta? ")
                TextButton(onClick = { navController.popBackStack() }) {
                    Text("Inicia sesión")
                }
            }
            
            // Error message
            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
