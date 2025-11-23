# Guía de Desarrollo - LangX

## 📋 Estado Actual del Proyecto

### ✅ Completado

1. **Configuración Base**
   - ✅ Dependencias de Firebase (Auth, Firestore, Storage, Messaging)
   - ✅ Jetpack Compose y Material Design 3
   - ✅ Hilt para inyección de dependencias
   - ✅ Navigation Compose
   - ✅ Coil para carga de imágenes
   - ✅ ML Kit Translation API

2. **Arquitectura**
   - ✅ Estructura MVVM con Clean Architecture
   - ✅ Paquetes organizados (data, ui, navigation, util, di)
   - ✅ Application class configurada con Hilt

3. **Modelos de Datos**
   - ✅ User (perfil completo con idiomas)
   - ✅ Message (texto, imagen, traducción)
   - ✅ Chat (conversaciones 1:1)
   - ✅ FriendRequest (solicitudes de amistad)
   - ✅ Friendship (amistades establecidas)

4. **Repositorios**
   - ✅ AuthRepository (login, registro, Google Sign-In, recuperación)
   - ✅ UserRepository (perfiles, búsqueda, actualización)
   - ✅ ChatRepository (mensajes, imágenes, chats)
   - ✅ FriendRepository (solicitudes, amigos, aceptar/rechazar)

5. **Servicios**
   - ✅ TranslationService (traducción con ML Kit)
   - ✅ LangXMessagingService (notificaciones FCM)

6. **UI Básica**
   - ✅ LoginScreen (pantalla de inicio de sesión)
   - ✅ MainScreen (navegación con tabs)
   - ✅ AuthViewModel (gestión de autenticación)
   - ✅ Sistema de navegación configurado

### 🚧 Pendiente de Implementar

#### 1. Pantallas de Autenticación Restantes
**Archivos a crear:**

- `app/src/main/java/com/langx/app/ui/auth/register/RegisterScreen.kt`
  - Formulario de registro
  - Validación de campos
  - Integración con AuthViewModel

- `app/src/main/java/com/langx/app/ui/auth/forgot/ForgotPasswordScreen.kt`
  - Input de email
  - Envío de correo de recuperación

- `app/src/main/java/com/langx/app/ui/auth/profile/CompleteProfileScreen.kt`
  - Selección de idioma nativo
  - Selección de idiomas a aprender
  - Upload de foto de perfil

#### 2. ViewModels Principales
**Archivos a crear:**

- `app/src/main/java/com/langx/app/ui/main/ChatViewModel.kt`
  ```kotlin
  @HiltViewModel
  class ChatViewModel @Inject constructor(
      private val chatRepository: ChatRepository,
      private val translationService: TranslationService
  ) : ViewModel() {
      // Gestionar lista de chats
      // Enviar mensajes
      // Traducir mensajes
  }
  ```

- `app/src/main/java/com/langx/app/ui/main/FriendViewModel.kt`
  ```kotlin
  @HiltViewModel
  class FriendViewModel @Inject constructor(
      private val friendRepository: FriendRepository,
      private val userRepository: UserRepository
  ) : ViewModel() {
      // Gestionar amigos
      // Solicitudes de amistad
      // Búsqueda de usuarios
  }
  ```

- `app/src/main/java/com/langx/app/ui/main/ProfileViewModel.kt`
  ```kotlin
  @HiltViewModel
  class ProfileViewModel @Inject constructor(
      private val userRepository: UserRepository,
      private val authRepository: AuthRepository
  ) : ViewModel() {
      // Perfil del usuario
      // Editar perfil
      // Cerrar sesión
  }
  ```

#### 3. Pantallas de Chat
**Archivos a crear:**

- `app/src/main/java/com/langx/app/ui/chat/ChatScreen.kt`
  - Lista de mensajes
  - Input de texto
  - Botón de traducción
  - Envío de imágenes
  - Estado de conexión del otro usuario

- `app/src/main/java/com/langx/app/ui/chat/components/MessageBubble.kt`
  - Componente reutilizable para mensajes
  - Diseño diferente para mensajes propios y recibidos
  - Mostrar traducción

- `app/src/main/java/com/langx/app/ui/main/chats/ChatsListScreen.kt`
  - Lista de conversaciones activas
  - Preview del último mensaje
  - Contador de no leídos
  - Estado online/offline

#### 4. Pantallas de Amigos
**Archivos a crear:**

- `app/src/main/java/com/langx/app/ui/friends/FriendsListScreen.kt`
  - Lista de amigos
  - Estado online/offline
  - Botón para chatear

- `app/src/main/java/com/langx/app/ui/friends/SearchUsersScreen.kt`
  - Barra de búsqueda
  - Filtros por idioma
  - Lista de resultados
  - Botón para enviar solicitud

- `app/src/main/java/com/langx/app/ui/friends/FriendRequestsScreen.kt`
  - Solicitudes pendientes
  - Botones aceptar/rechazar
  - Información del solicitante

- `app/src/main/java/com/langx/app/ui/friends/UserProfileScreen.kt`
  - Perfil de otro usuario
  - Idiomas
  - Botón de amistad/chat

#### 5. Pantallas de Perfil
**Archivos a crear:**

- `app/src/main/java/com/langx/app/ui/profile/ProfileScreen.kt`
  - Foto de perfil
  - Información del usuario
  - Idiomas
  - Botón editar
  - Botón cerrar sesión

- `app/src/main/java/com/langx/app/ui/profile/EditProfileScreen.kt`
  - Editar nombre
  - Editar bio
  - Cambiar foto
  - Editar idiomas
  - Cambiar contraseña

#### 6. Componentes Reutilizables
**Archivos a crear:**

- `app/src/main/java/com/langx/app/ui/components/UserItem.kt`
  - Card de usuario para listas
  - Foto, nombre, idiomas, estado

- `app/src/main/java/com/langx/app/ui/components/ChatItem.kt`
  - Card de chat para lista de conversaciones

- `app/src/main/java/com/langx/app/ui/components/LanguageSelector.kt`
  - Selector de idiomas con chips

- `app/src/main/java/com/langx/app/ui/components/ImagePicker.kt`
  - Selector de imágenes
  - Integración con permisos

#### 7. Integración de Google Sign-In
**Archivos a modificar:**

- `LoginScreen.kt`: Implementar el flujo completo de Google Sign-In
  ```kotlin
  val googleSignInClient = remember {
      GoogleSignIn.getClient(context, gso)
  }
  
  val launcher = rememberLauncherForActivityResult(
      contract = ActivityResultContracts.StartActivityForResult()
  ) { result ->
      // Manejar resultado
  }
  ```

#### 8. Manejo de Permisos
**Archivos a crear:**

- `app/src/main/java/com/langx/app/util/PermissionHandler.kt`
  - Solicitar permisos de cámara
  - Solicitar permisos de almacenamiento
  - Solicitar permisos de notificaciones

#### 9. Splash Screen
**Archivos a crear:**

- `app/src/main/java/com/langx/app/ui/splash/SplashScreen.kt`
  - Logo animado
  - Verificar estado de autenticación
  - Navegar a Login o Main

## 🔧 Próximos Pasos Recomendados

### Paso 1: Completar Autenticación (1-2 días)
1. Crear `RegisterScreen.kt`
2. Crear `ForgotPasswordScreen.kt`
3. Crear `CompleteProfileScreen.kt`
4. Implementar Google Sign-In en LoginScreen
5. Probar flujo completo de autenticación

### Paso 2: Implementar Perfiles (1 día)
1. Crear `ProfileViewModel.kt`
2. Implementar `ProfileScreen.kt` con datos reales
3. Crear `EditProfileScreen.kt`
4. Probar actualización de perfil y foto

### Paso 3: Sistema de Amigos (2 días)
1. Crear `FriendViewModel.kt`
2. Implementar `FriendsListScreen.kt` con datos reales
3. Crear `SearchUsersScreen.kt`
4. Crear `FriendRequestsScreen.kt`
5. Probar envío y aceptación de solicitudes

### Paso 4: Chat en Tiempo Real (2-3 días)
1. Crear `ChatViewModel.kt`
2. Implementar `ChatsListScreen.kt`
3. Crear `ChatScreen.kt` completa
4. Implementar traducción en tiempo real
5. Probar envío de mensajes e imágenes
6. Probar notificaciones

### Paso 5: Pulir y Optimizar (1-2 días)
1. Crear `SplashScreen.kt`
2. Mejorar diseño y UX
3. Manejar estados de carga y error
4. Optimizar rendimiento
5. Testing completo

## 📚 Recursos Útiles

### Documentación
- [Jetpack Compose](https://developer.android.com/jetpack/compose)
- [Firebase Android](https://firebase.google.com/docs/android/setup)
- [ML Kit Translation](https://developers.google.com/ml-kit/language/translation)
- [Hilt](https://developer.android.com/training/dependency-injection/hilt-android)

### Ejemplos de Código

#### Cargar Imagen de Perfil
```kotlin
@Composable
fun ProfileImage(
    imageUrl: String,
    modifier: Modifier = Modifier
) {
    AsyncImage(
        model = ImageRequest.Builder(LocalContext.current)
            .data(imageUrl)
            .crossfade(true)
            .build(),
        contentDescription = null,
        modifier = modifier.clip(CircleShape)
    )
}
```

#### Observar Chat en Tiempo Real
```kotlin
@Composable
fun ChatScreen(chatId: String, viewModel: ChatViewModel) {
    val messages by viewModel.getMessages(chatId)
        .collectAsState(initial = Resource.Loading())
    
    when (messages) {
        is Resource.Success -> {
            MessagesList(messages.data ?: emptyList())
        }
        is Resource.Error -> {
            ErrorMessage(messages.message ?: "Error")
        }
        is Resource.Loading -> {
            LoadingIndicator()
        }
    }
}
```

#### Solicitar Permisos
```kotlin
@Composable
fun RequestNotificationPermission() {
    val permissionState = rememberPermissionState(
        android.Manifest.permission.POST_NOTIFICATIONS
    )
    
    LaunchedEffect(Unit) {
        if (!permissionState.hasPermission) {
            permissionState.launchPermissionRequest()
        }
    }
}
```

## 🐛 Problemas Comunes y Soluciones

### Error: "Default FirebaseApp is not initialized"
**Solución:** Asegúrate de tener `google-services.json` en `app/` y el plugin configurado.

### Error de compilación con Hilt
**Solución:** Verifica que `@HiltAndroidApp` esté en Application y `@AndroidEntryPoint` en Activity.

### Traducción no funciona
**Solución:** 
1. Verifica conexión a internet
2. Los modelos de ML Kit se descargan la primera vez
3. Usa `downloadModelIfNeeded()` antes de traducir

### Notificaciones no llegan
**Solución:**
1. Verifica que FCM esté configurado en Firebase
2. El token FCM debe guardarse en Firestore
3. Las notificaciones en primer plano requieren manejo manual

## 📞 Contacto y Ayuda

Si encuentras problemas:
1. Revisa los logs de Android Studio (Logcat)
2. Verifica la consola de Firebase
3. Consulta la documentación oficial
4. Abre un issue en GitHub con detalles del error

---

¡Éxito con el desarrollo! 🚀
