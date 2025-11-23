# LangX - Explicación Técnica Completa del Proyecto

## Tabla de Contenidos
1. [Arquitectura del Proyecto](#arquitectura)
2. [Estructura de Carpetas](#estructura-carpetas)
3. [Tecnologías y Librerías](#tecnologias)
4. [Sistema de Chat en Tiempo Real](#chat-tiempo-real)
5. [Sistema de Traducción](#traduccion)
6. [Búsqueda de Usuarios](#busqueda-usuarios)
7. [Sistema de Amigos](#sistema-amigos)
8. [Persistencia de Datos](#persistencia)
9. [Patrones de Diseño](#patrones-diseño)

---

## 1. Arquitectura del Proyecto {#arquitectura}

### MVVM + Clean Architecture

El proyecto utiliza la arquitectura **MVVM (Model-View-ViewModel)** combinada con principios de **Clean Architecture**, separando claramente las responsabilidades en capas:

```
┌─────────────────────────────────────────┐
│           UI Layer (View)               │
│     Jetpack Compose Screens             │
└──────────────┬──────────────────────────┘
               │
┌──────────────▼──────────────────────────┐
│        ViewModel Layer                  │
│   Estado + Lógica de Presentación       │
└──────────────┬──────────────────────────┘
               │
┌──────────────▼──────────────────────────┐
│       Repository Layer                  │
│   Abstracción de Fuente de Datos        │
└──────────────┬──────────────────────────┘
               │
┌──────────────▼──────────────────────────┐
│        Data Sources                     │
│   Firebase (Firestore, Auth, Storage)   │
│   ML Kit (Translation)                  │
└─────────────────────────────────────────┘
```

### ¿Por qué MVVM?

1. **Separación de Responsabilidades**: La UI no conoce la lógica de negocio
2. **Testeable**: Cada capa se puede probar independientemente
3. **Reactive**: Usa Flow y StateFlow para programación reactiva
4. **Lifecycle Aware**: Los ViewModels sobreviven a cambios de configuración
5. **Recomendado por Google**: Best practice oficial para Android moderno

### Inyección de Dependencias con Hilt

**¿Por qué Hilt?**
- Reduce código boilerplate
- Gestión automática del ciclo de vida
- Facilita testing con mocks
- Scope management (Singleton, ViewModelScoped, etc.)

**Configuración**: `AppModule.kt`
```kotlin
@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()
    
    @Provides @Singleton
    fun provideFirebaseFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()
    
    @Provides @Singleton
    fun provideFirebaseStorage(): FirebaseStorage = FirebaseStorage.getInstance()
}
```

---

## 2. Estructura de Carpetas {#estructura-carpetas}

```
app/src/main/java/com/langx/app/
│
├── data/                          # Capa de Datos
│   ├── model/                     # Modelos de datos
│   │   ├── User.kt               # Modelo de usuario
│   │   ├── Chat.kt               # Modelo de chat
│   │   ├── Message.kt            # Modelo de mensaje
│   │   ├── FriendRequest.kt      # Solicitud de amistad
│   │   └── Friendship.kt         # Relación de amistad
│   │
│   ├── repository/               # Repositorios (Single Source of Truth)
│   │   ├── AuthRepository.kt     # Autenticación
│   │   ├── UserRepository.kt     # Gestión de usuarios
│   │   ├── ChatRepository.kt     # Chat en tiempo real
│   │   └── FriendRepository.kt   # Sistema de amigos
│   │
│   └── service/                  # Servicios especializados
│       └── TranslationService.kt # Traducción con ML Kit
│
├── di/                           # Dependency Injection
│   └── AppModule.kt              # Configuración de Hilt
│
├── navigation/                   # Navegación
│   ├── NavGraph.kt               # Grafo de navegación
│   └── Screen.kt                 # Definición de rutas
│
├── ui/                           # Capa de Presentación
│   ├── auth/                     # Autenticación
│   │   ├── login/                # Inicio de sesión
│   │   ├── register/             # Registro
│   │   └── forgot/               # Recuperación de contraseña
│   │
│   ├── main/                     # Pantalla principal con BottomBar
│   │
│   ├── chat/                     # Chat individual
│   │   ├── ChatScreen.kt         # UI del chat
│   │   └── ChatViewModel.kt      # Lógica del chat
│   │
│   ├── chats/                    # Lista de chats
│   │   ├── ChatsScreen.kt
│   │   └── ChatsViewModel.kt
│   │
│   ├── users/                    # Búsqueda de usuarios
│   │   ├── SearchUsersScreen.kt
│   │   └── SearchUsersViewModel.kt
│   │
│   ├── friends/                  # Gestión de amigos
│   │   ├── FriendRequestsScreen.kt
│   │   └── FriendRequestsViewModel.kt
│   │
│   ├── profile/                  # Perfil de usuario
│   │   ├── ProfileScreen.kt
│   │   ├── EditProfileScreen.kt
│   │   ├── ProfileViewModel.kt
│   │   └── EditProfileViewModel.kt
│   │
│   └── theme/                    # Tema de la app
│       ├── Color.kt
│       ├── Theme.kt
│       └── Type.kt
│
├── util/                         # Utilidades
│   ├── Constants.kt              # Constantes globales
│   ├── Resource.kt               # Wrapper para estados
│   └── ResourceProvider.kt       # Acceso a strings desde repos
│
├── LangXApplication.kt           # Application class con Hilt
└── MainActivity.kt               # Activity única (Compose)
```

### Explicación de cada Carpeta

#### **data/model/**
Contiene las **clases de datos** (Data Classes) que representan entidades del dominio:
- `User`: Información del usuario (uid, email, displayName, languages, etc.)
- `Chat`: Información del chat (participants, lastMessage, unreadCount)
- `Message`: Mensajes individuales con traducción opcional
- `FriendRequest`: Solicitudes de amistad con estados (PENDING, ACCEPTED, REJECTED)
- `Friendship`: Relaciones de amistad entre usuarios

**¿Por qué separar modelos?**
- Facilita el mantenimiento
- Permite usar `@ServerTimestamp` de Firestore
- Validación centralizada de datos

#### **data/repository/**
**Patrón Repository**: Abstrae el acceso a datos, actuando como **Single Source of Truth**

**Ventajas:**
- La UI no conoce Firebase directamente
- Fácil cambiar backend (ej: de Firebase a REST API)
- Centraliza lógica de negocio relacionada con datos
- Facilita testing con repositorios mock

**Repositorios implementados:**
1. **AuthRepository**: Login, registro, recuperación de contraseña
2. **UserRepository**: Perfil, búsqueda, actualización de usuarios
3. **ChatRepository**: Chat en tiempo real, mensajes, traducciones
4. **FriendRepository**: Solicitudes, amistades, validaciones

#### **data/service/**
Servicios especializados que no son repositorios:
- **TranslationService**: Servicio de traducción usando ML Kit

**¿Por qué separar?**
- No es un repositorio de datos
- Es un servicio de procesamiento
- Puede ser usado por múltiples repositorios

#### **di/**
**Dependency Injection con Hilt**:
- Configura instancias Singleton de Firebase
- Inyecta dependencias automáticamente
- Scope management (un solo FirebaseAuth para toda la app)

#### **navigation/**
**Jetpack Compose Navigation**:
- `Screen.kt`: Define todas las rutas como sealed class
- `NavGraph.kt`: Define el grafo de navegación y composables

**Ventajas:**
- Type-safe navigation
- Deep linking support
- Animaciones entre pantallas

#### **ui/**
**Arquitectura por features**: Cada feature tiene su carpeta con Screen + ViewModel

**¿Por qué esta estructura?**
- Escalable: Fácil agregar nuevos features
- Cohesión: Todo lo relacionado está junto
- Modular: Se puede extraer a módulos separados

#### **util/**
**Clases auxiliares**:
- `Resource<T>`: Wrapper para estados (Success, Error, Loading)
- `Constants`: Nombres de colecciones de Firebase
- `ResourceProvider`: Acceso a strings desde repositorios (i18n)

---

## 3. Tecnologías y Librerías {#tecnologias}

### Firebase Suite

#### **Firebase Authentication**
**¿Para qué?** Autenticación segura de usuarios
**Implementación:**
- Email/Password authentication
- Google Sign-In (OAuth2)
- Password reset con email

**Ventajas:**
- Seguridad: Hash BCrypt automático
- Escalable: Millones de usuarios
- Gratuito hasta 10K MAU

#### **Cloud Firestore**
**¿Para qué?** Base de datos NoSQL en tiempo real
**Colecciones utilizadas:**
```
users/                              # Usuarios
  {userId}/
    - uid, email, displayName
    - nativeLanguage, learningLanguages
    - photoUrl, bio, isOnline
    
chats/                              # Chats
  {chatId}/
    - participants: [userId1, userId2]
    - participantsInfo: Map<uid, UserBasicInfo>
    - lastMessage, lastMessageTime
    - unreadCount: Map<uid, count>
    
    messages/                       # Subcolección
      {messageId}/
        - senderId, receiverId
        - text, translatedText
        - timestamp, isRead
        
        translations/               # Subcolección personalizada
          {userId}/
            - translatedText        # Traducción específica del usuario
    
friendRequests/                     # Solicitudes de amistad
  {requestId}/
    - senderId, receiverId
    - status: PENDING/ACCEPTED/REJECTED
    - createdAt
    
friendships/                        # Amistades
  {friendshipId}/
    - users: [userId1, userId2]
    - createdAt
```

**¿Por qué Firestore?**
- Real-time listeners (chat en vivo)
- Queries complejas con índices
- Offline support automático
- Transacciones ACID
- Escalabilidad horizontal

#### **Firebase Storage**
**¿Para qué?** Almacenar imágenes
**Uso:**
- Fotos de perfil: `profile_images/{userId}/{uuid}.jpg`
- Imágenes de chat: `chat_images/{chatId}/{uuid}.jpg`

**Ventajas:**
- CDN global (baja latencia)
- Integración con Firebase Security Rules
- URLs de descarga permanentes

### Jetpack Compose

**¿Qué es?** Toolkit moderno de UI declarativa para Android

**Ventajas sobre XML:**
- Menos código boilerplate
- Type-safe
- Reactive por defecto
- Preview en tiempo real
- Animaciones fluidas

**Componentes usados:**
- Material 3 Design
- Navigation Compose
- Lifecycle ViewModel Compose
- Coil para carga de imágenes

### ML Kit Translation

**¿Qué es ML Kit?**
- **Librería de Google** para Machine Learning en dispositivos móviles
- Parte del ecosistema de **Google AI** y Firebase
- **100% GRATUITO** (no requiere plan de pago de Firebase)
- Código abierto y optimizado por Google

**Dependencia en build.gradle.kts:**
```gradle
dependencies {
    // ML Kit Translation - Librería de Google
    implementation("com.google.mlkit:translate:17.0.3")
}
```

**¿Para qué?** Traducción automática offline/online

**Características:**
- **59 idiomas soportados** (español, inglés, francés, alemán, italiano, portugués, chino, japonés, árabe, etc.)
- Modelos descargables (~30MB por idioma)
- **Funciona 100% offline** después de descargar modelos
- Traducción rápida (<100ms)
- **Privacidad**: Traduce ON-DEVICE, no envía datos a servidores de Google
- **No requiere API Key** ni autenticación

**Implementación:**
```kotlin
val translator = Translation.getClient(
    TranslatorOptions.Builder()
        .setSourceLanguage(TranslateLanguage.SPANISH)
        .setTargetLanguage(TranslateLanguage.ENGLISH)
        .build()
)

translator.downloadModelIfNeeded()
val translated = translator.translate(text)
```

**Gestión de modelos:**
- Cache de traductores en memoria
- Descarga bajo demanda
- Cierre de traductores al destruir servicio

**Ventajas de ML Kit vs Google Translate API:**
1. **Gratis**: ML Kit es gratis, Translate API cuesta $20 por millón de caracteres
2. **Offline**: Funciona sin internet una vez descargado
3. **Privacidad**: No envía datos a la nube
4. **Rápido**: <100ms vs varios segundos con API
5. **Sin límites**: No hay cuotas ni rate limits

**Desventajas:**
1. Modelos grandes: ~30MB por idioma (se almacenan en el dispositivo)
2. Calidad: Google Translate API es más preciso (usa modelos en la nube más grandes)
3. Idiomas: Translate API soporta 133 idiomas, ML Kit solo 59

### Hilt (Dagger)

**¿Qué es?** Framework de inyección de dependencias

**Anotaciones usadas:**
- `@HiltAndroidApp`: Application class
- `@AndroidEntryPoint`: Activities, Fragments, etc.
- `@HiltViewModel`: ViewModels
- `@Inject`: Constructor injection
- `@Singleton`: Scope de app
- `@ViewModelScoped`: Scope de ViewModel

**Ejemplo:**
```kotlin
@HiltViewModel
class ChatViewModel @Inject constructor(
    private val chatRepository: ChatRepository,
    private val translationService: TranslationService
) : ViewModel()
```

### Kotlin Coroutines + Flow

**¿Para qué?** Programación asíncrona reactiva

**Coroutines:**
- `viewModelScope`: Scope del ViewModel
- `suspend fun`: Funciones asíncronas
- `async/await`: Ejecución paralela

**Flow:**
- `StateFlow`: Estado observable con valor inicial
- `MutableStateFlow`: Flow mutable
- `callbackFlow`: Convertir callbacks a Flow
- `collectAsState()`: Observar Flow en Compose

**Ejemplo Chat en Tiempo Real:**
```kotlin
fun getChatMessagesFlow(chatId: String): Flow<Resource<List<Message>>> = callbackFlow {
    val listener = firestore.collection("chats")
        .document(chatId)
        .collection("messages")
        .addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(Resource.Error(error.message))
            } else {
                val messages = snapshot?.toObjects(Message::class.java)
                trySend(Resource.Success(messages))
            }
        }
    
    awaitClose { listener.remove() }
}
```

### Coil

**¿Para qué?** Carga eficiente de imágenes

**Ventajas:**
- Kotlin-first
- Coroutines nativas
- Cache automático (memoria + disco)
- Placeholders y error handling
- Transformaciones (circular, blur, etc.)

**Uso:**
```kotlin
AsyncImage(
    model = user.photoUrl,
    contentDescription = null,
    placeholder = painterResource(R.drawable.ic_person),
    modifier = Modifier.size(40.dp).clip(CircleShape)
)
```

---

## 4. Sistema de Chat en Tiempo Real {#chat-tiempo-real}

### Arquitectura del Chat

```
Usuario A                  Firestore                 Usuario B
    │                         │                          │
    ├──── sendMessage() ─────>│                          │
    │                         │                          │
    │                    [Guarda en DB]                  │
    │                         │                          │
    │                         ├────── onSnapshot() ────> │
    │                         │                          │
    │                    [Listener activo]               │
    │                         │                          │
    │ <──── onSnapshot() ─────┤                          │
    │                         │                          │
    └─── [Actualiza UI] ──────┘                          │
```

### Implementación Paso a Paso

#### 1. Crear o Obtener Chat

**Flujo:**
1. Usuario selecciona a alguien para chatear
2. Sistema busca chat existente entre ambos usuarios
3. Si no existe, crea uno nuevo
4. Retorna el `chatId`

**Código:**
```kotlin
suspend fun getOrCreateChat(
    userId: String, 
    otherUserId: String, 
    otherUserInfo: UserBasicInfo
): Resource<String> {
    // 1. Buscar chats del usuario actual
    val existingChats = firestore.collection("chats")
        .whereArrayContains("participants", userId)
        .get()
        .await()
    
    // 2. Filtrar para encontrar chat con el otro usuario
    val chat = existingChats.documents
        .mapNotNull { it.toObject(Chat::class.java) }
        .firstOrNull { it.participants.contains(otherUserId) }
    
    // 3. Si existe, retornar ID
    if (chat != null) {
        return Resource.Success(chat.id)
    }
    
    // 4. Si no existe, crear nuevo chat
    val newChatId = firestore.collection("chats").document().id
    val currentUserInfo = getUserBasicInfo(userId)
    
    val newChat = Chat(
        id = newChatId,
        participants = listOf(userId, otherUserId),
        participantsInfo = mapOf(
            userId to currentUserInfo,
            otherUserId to otherUserInfo
        ),
        unreadCount = mapOf(userId to 0, otherUserId to 0)
    )
    
    firestore.collection("chats")
        .document(newChatId)
        .set(newChat)
        .await()
    
    return Resource.Success(newChatId)
}
```

**Optimización: Chat Creation Delay**
Para evitar chats vacíos, el chat se crea **solo cuando se envía el primer mensaje**, no al abrir la pantalla.

#### 2. Listener de Mensajes en Tiempo Real

**Flow Pattern con Firestore Snapshots:**

```kotlin
fun getChatMessagesFlow(chatId: String): Flow<Resource<List<Message>>> = callbackFlow {
    // Listener de Firestore
    val listener = firestore.collection("chats")
        .document(chatId)
        .collection("messages")
        .orderBy("timestamp", Query.Direction.ASCENDING)
        .addSnapshotListener { snapshot, error ->
            // Manejo de errores
            if (error != null) {
                trySend(Resource.Error(error.message ?: "Error"))
                return@addSnapshotListener
            }
            
            // Convertir documentos a objetos Message
            val messages = snapshot?.documents
                ?.mapNotNull { it.toObject(Message::class.java) }
                ?: emptyList()
            
            // Emitir resultado
            trySend(Resource.Success(messages))
        }
    
    // Limpiar listener al cerrar Flow
    awaitClose { listener.remove() }
}
```

**En el ViewModel:**
```kotlin
init {
    chatRepository.getChatMessagesFlow(chatId)
        .onEach { result ->
            when (result) {
                is Resource.Success -> {
                    _messages.value = result.data ?: emptyList()
                }
                is Resource.Error -> {
                    _chatState.value = ChatState.Error(result.message)
                }
            }
        }
        .launchIn(viewModelScope)
}
```

**En Compose:**
```kotlin
val messages by viewModel.messages.collectAsState()

LazyColumn {
    items(messages) { message ->
        MessageBubble(message)
    }
}
```

#### 3. Enviar Mensaje

**Flujo completo:**
1. Usuario escribe mensaje
2. Se traduce automáticamente (si está activado)
3. Se guarda en Firestore
4. Se actualiza info del chat (último mensaje, timestamp)
5. Se incrementa contador de no leídos del receptor
6. Firestore notifica a ambos usuarios via listeners

**Código:**
```kotlin
suspend fun sendMessage(
    chatId: String,
    senderId: String,
    receiverId: String,
    text: String,
    translatedText: String? = null
): Resource<Unit> {
    return try {
        // 1. Crear mensaje
        val messageId = firestore.collection("chats")
            .document(chatId)
            .collection("messages")
            .document().id
        
        val message = Message(
            id = messageId,
            chatId = chatId,
            senderId = senderId,
            receiverId = receiverId,
            text = text,
            translatedText = translatedText,
            isTranslated = translatedText != null,
            type = MessageType.TEXT,
            timestamp = Timestamp.now()
        )
        
        // 2. Guardar mensaje en Firestore
        firestore.collection("chats")
            .document(chatId)
            .collection("messages")
            .document(messageId)
            .set(message)
            .await()
        
        // 3. Actualizar información del chat
        val chatRef = firestore.collection("chats").document(chatId)
        val chat = chatRef.get().await().toObject(Chat::class.java)
        
        if (chat != null) {
            // Incrementar contador de no leídos
            val unreadCount = chat.unreadCount.toMutableMap()
            unreadCount[receiverId] = (unreadCount[receiverId] ?: 0) + 1
            
            // Actualizar último mensaje
            chatRef.update(
                mapOf(
                    "lastMessage" to text,
                    "lastMessageSenderId" to senderId,
                    "lastMessageTime" to Timestamp.now(),
                    "unreadCount" to unreadCount
                )
            ).await()
        }
        
        Resource.Success(Unit)
    } catch (e: Exception) {
        Resource.Error(e.message ?: "Error al enviar mensaje")
    }
}
```

#### 4. Marcar como Leído

```kotlin
suspend fun markMessagesAsRead(chatId: String, userId: String): Resource<Unit> {
    return try {
        firestore.collection("chats")
            .document(chatId)
            .update("unreadCount.$userId", 0)
            .await()
        
        Resource.Success(Unit)
    } catch (e: Exception) {
        Resource.Error(e.message)
    }
}
```

**Llamado automático:**
```kotlin
// En ChatScreen
LaunchedEffect(chatId) {
    viewModel.markAsRead(chatId)
}
```

#### 5. Enviar Imágenes

**Flujo:**
1. Usuario selecciona imagen
2. Se sube a Firebase Storage
3. Se obtiene URL de descarga
4. Se envía mensaje con tipo IMAGE y la URL

```kotlin
suspend fun sendImageMessage(
    chatId: String,
    senderId: String,
    receiverId: String,
    imageUri: Uri
): Resource<Unit> {
    return try {
        // 1. Subir imagen a Storage
        val filename = "chat_images/$chatId/${UUID.randomUUID()}.jpg"
        val storageRef = storage.reference.child(filename)
        storageRef.putFile(imageUri).await()
        
        // 2. Obtener URL de descarga
        val downloadUrl = storageRef.downloadUrl.await()
        
        // 3. Crear mensaje de tipo imagen
        val message = Message(
            id = messageId,
            chatId = chatId,
            senderId = senderId,
            receiverId = receiverId,
            text = "📷 Imagen",
            type = MessageType.IMAGE,
            imageUrl = downloadUrl.toString()
        )
        
        // 4. Guardar mensaje
        firestore.collection("chats")
            .document(chatId)
            .collection("messages")
            .document(messageId)
            .set(message)
            .await()
        
        Resource.Success(Unit)
    } catch (e: Exception) {
        Resource.Error(e.message)
    }
}
```

### Sincronización y Consistencia

**Problema:** ¿Cómo asegurar que ambos usuarios vean los mismos mensajes?

**Solución:** Firestore Snapshots
- Los listeners se activan automáticamente cuando hay cambios
- Firestore garantiza consistencia eventual
- Timestamps del servidor (`@ServerTimestamp`) evitan desincronización de clocks

**Offline Support:**
- Firestore cachea datos localmente
- Mensajes enviados offline se sincronizan al reconectar
- `enablePersistence()` en Firestore mantiene datos locales

---

## 5. Sistema de Traducción {#traduccion}

### ML Kit Translation - Arquitectura

**¿Cómo funciona?**
1. Se descarga modelo de idioma (~30MB) la primera vez
2. Modelo se almacena en el dispositivo
3. Traducciones se ejecutan ON-DEVICE (offline)
4. Cache de traductores para reutilización

### Implementación

#### 1. TranslationService (Singleton)

```kotlin
@Singleton
class TranslationService @Inject constructor() {
    
    // Cache de traductores (evita recrear instancias)
    private val translators = mutableMapOf<Pair<String, String>, Translator>()
    
    suspend fun translateText(
        text: String,
        sourceLanguage: String,
        targetLanguage: String
    ): Result<String> {
        return try {
            // 1. Mapear códigos de idioma
            val sourceLang = mapLanguageCode(sourceLanguage) // "es" -> SPANISH
            val targetLang = mapLanguageCode(targetLanguage) // "en" -> ENGLISH
            
            // 2. Mismo idioma? No traducir
            if (sourceLang == targetLang) {
                return Result.success(text)
            }
            
            // 3. Obtener o crear traductor
            val translator = getOrCreateTranslator(sourceLang, targetLang)
            
            // 4. Descargar modelo si es necesario
            val conditions = DownloadConditions.Builder().build()
            translator.downloadModelIfNeeded(conditions).await()
            
            // 5. Traducir
            val translatedText = translator.translate(text).await()
            
            Result.success(translatedText)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    private fun getOrCreateTranslator(
        sourceLanguage: String,
        targetLanguage: String
    ): Translator {
        val key = Pair(sourceLanguage, targetLanguage)
        
        return translators.getOrPut(key) {
            val options = TranslatorOptions.Builder()
                .setSourceLanguage(sourceLanguage)
                .setTargetLanguage(targetLanguage)
                .build()
            Translation.getClient(options)
        }
    }
    
    private fun mapLanguageCode(code: String): String {
        return when (code.lowercase()) {
            "es" -> TranslateLanguage.SPANISH
            "en" -> TranslateLanguage.ENGLISH
            "fr" -> TranslateLanguage.FRENCH
            "de" -> TranslateLanguage.GERMAN
            "it" -> TranslateLanguage.ITALIAN
            "pt" -> TranslateLanguage.PORTUGUESE
            // ... más idiomas
            else -> TranslateLanguage.ENGLISH
        }
    }
    
    fun closeTranslators() {
        translators.values.forEach { it.close() }
        translators.clear()
    }
}
```

#### 2. Integración en ChatViewModel

**Traducción Automática al Enviar:**

```kotlin
fun sendMessage(text: String, autoTranslate: Boolean = true) {
    viewModelScope.launch {
        var translatedText: String? = null
        
        // Traducir si está habilitado
        if (autoTranslate) {
            val result = translationService.translateText(
                text = text,
                sourceLanguage = currentUserLanguage,
                targetLanguage = otherUserLanguage
            )
            translatedText = result.getOrNull()
        }
        
        // Enviar mensaje con traducción
        chatRepository.sendMessage(
            chatId = chatId,
            senderId = currentUserId,
            receiverId = otherUserId,
            text = text,
            translatedText = translatedText
        )
    }
}
```

**Traducción Manual de Mensajes Recibidos:**

```kotlin
fun translateMessage(message: Message) {
    viewModelScope.launch {
        // Verificar si ya tiene traducción
        val existingTranslation = chatRepository.getMessageTranslation(
            chatId = message.chatId,
            messageId = message.id,
            userId = currentUserId
        )
        
        if (existingTranslation != null) {
            // Ya traducido, usar cache
            updateMessageWithTranslation(message.id, existingTranslation)
            return@launch
        }
        
        // Traducir
        val result = translationService.translateText(
            text = message.text,
            sourceLanguage = otherUserLanguage,
            targetLanguage = currentUserLanguage
        )
        
        result.onSuccess { translatedText ->
            // Guardar traducción personalizada
            chatRepository.updateMessageTranslation(
                chatId = message.chatId,
                messageId = message.id,
                translatedText = translatedText,
                userId = currentUserId
            )
            
            updateMessageWithTranslation(message.id, translatedText)
        }
    }
}
```

#### 3. Almacenamiento de Traducciones Personalizadas

**Problema:** Cada usuario puede querer traducir al mismo mensaje a diferentes idiomas

**Solución:** Subcolección `translations` por mensaje

```
chats/{chatId}/messages/{messageId}/translations/{userId}
{
    translatedText: "Hello",
    userId: "user123"
}
```

**Ventajas:**
- Cada usuario tiene su traducción
- No interfiere con otros usuarios
- Se puede cachear localmente

**Código:**
```kotlin
suspend fun updateMessageTranslation(
    chatId: String,
    messageId: String,
    translatedText: String,
    userId: String
): Resource<Unit> {
    return try {
        val translationRef = firestore.collection("chats")
            .document(chatId)
            .collection("messages")
            .document(messageId)
            .collection("translations")
            .document(userId)
        
        translationRef.set(
            hashMapOf(
                "translatedText" to translatedText,
                "userId" to userId
            )
        ).await()
        
        Resource.Success(Unit)
    } catch (e: Exception) {
        Resource.Error(e.message)
    }
}
```

#### 4. UI - Botón de Traducción

```kotlin
@Composable
fun MessageBubble(
    message: Message,
    onTranslate: (Message) -> Unit
) {
    Column {
        // Texto original
        Text(text = message.text)
        
        // Mostrar traducción si existe
        if (message.translatedText != null) {
            Text(
                text = message.translatedText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        
        // Botón para traducir
        if (!message.isFromCurrentUser) {
            IconButton(onClick = { onTranslate(message) }) {
                Icon(Icons.Default.Translate, contentDescription = "Traducir")
            }
        }
    }
}
```

### Optimizaciones

1. **Cache de Traductores**: Reutilizar instancias en memoria
2. **Descarga Inteligente**: Solo descargar modelos cuando sea necesario
3. **Traducción On-Device**: No requiere internet después de descargar
4. **Batch Translation**: Se podría traducir múltiples mensajes en paralelo

```kotlin
suspend fun translateMultipleMessages(messages: List<Message>): List<String> {
    return messages.map { message ->
        async {
            translationService.translateText(
                message.text,
                sourceLanguage,
                targetLanguage
            ).getOrDefault(message.text)
        }
    }.awaitAll()
}
```

---

## 6. Búsqueda de Usuarios {#busqueda-usuarios}

### Estrategias de Búsqueda Implementadas

#### 1. Búsqueda por Nombre

**Algoritmo: Client-Side Filtering**

```kotlin
suspend fun searchUsers(query: String, currentUserId: String): Resource<List<User>> {
    return try {
        // 1. Obtener todos los usuarios (excepto el actual)
        val snapshot = firestore.collection("users")
            .orderBy("displayName")
            .get()
            .await()
        
        // 2. Filtrar en cliente
        val users = snapshot.documents
            .mapNotNull { it.toObject(User::class.java) }
            .filter { 
                it.uid != currentUserId && 
                it.displayName.contains(query, ignoreCase = true)
            }
        
        Resource.Success(users)
    } catch (e: Exception) {
        Resource.Error(e.message)
    }
}
```

**¿Por qué client-side filtering?**
- Firestore no soporta `LIKE` queries nativamente
- Permite búsqueda case-insensitive
- Para apps pequeñas (<10K usuarios) es eficiente

**Alternativas para apps grandes:**
- Algolia Search
- Elasticsearch
- Firebase Extensions: Full Text Search

#### 2. Búsqueda por Idioma que Aprende

**Algoritmo: whereArrayContains**

```kotlin
suspend fun getUsersByLanguage(
    learningLanguage: String,
    currentUserId: String
): Resource<List<User>> {
    return try {
        val snapshot = firestore.collection("users")
            .whereArrayContains("learningLanguages", learningLanguage)
            .get()
            .await()
        
        val users = snapshot.documents
            .mapNotNull { it.toObject(User::class.java) }
            .filter { it.uid != currentUserId }
        
        Resource.Success(users)
    } catch (e: Exception) {
        Resource.Error(e.message)
    }
}
```

**Índice requerido en Firestore:**
```
Collection: users
Field: learningLanguages (Array)
Query scope: Collection
```

#### 3. Búsqueda de Amigos

**Algoritmo: Two-Step Query**

```kotlin
fun getFriendsFlow(userId: String): Flow<Resource<List<User>>> = callbackFlow {
    val listener = firestore.collection("friendships")
        .whereArrayContains("users", userId)
        .addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(Resource.Error(error.message))
                return@addSnapshotListener
            }
            
            // 1. Obtener IDs de amigos
            val friendships = snapshot?.documents
                ?.mapNotNull { it.toObject(Friendship::class.java) }
                ?: emptyList()
            
            val friendIds = friendships.flatMap { friendship ->
                friendship.users.filter { it != userId }
            }
            
            if (friendIds.isEmpty()) {
                trySend(Resource.Success(emptyList()))
                return@addSnapshotListener
            }
            
            // 2. Obtener información completa de amigos
            firestore.collection("users")
                .whereIn("uid", friendIds) // Máximo 10 IDs por query
                .get()
                .addOnSuccessListener { usersSnapshot ->
                    val friends = usersSnapshot.documents
                        .mapNotNull { it.toObject(User::class.java) }
                    trySend(Resource.Success(friends))
                }
        }
    
    awaitClose { listener.remove() }
}
```

**Limitación de Firestore:**
- `whereIn` soporta máximo 10 elementos
- Para más de 10 amigos, se necesitan múltiples queries

**Solución para muchos amigos:**
```kotlin
suspend fun getManyFriends(friendIds: List<String>): List<User> {
    return friendIds.chunked(10).flatMap { chunk ->
        firestore.collection("users")
            .whereIn("uid", chunk)
            .get()
            .await()
            .toObjects(User::class.java)
    }
}
```

### Indexación y Performance

**Índices Compuestos Necesarios:**

1. **users collection:**
   - `displayName ASC`
   - `learningLanguages ARRAY, displayName ASC`

2. **friendships collection:**
   - `users ARRAY, createdAt DESC`

**Configuración:**
```json
{
  "indexes": [
    {
      "collectionGroup": "users",
      "queryScope": "COLLECTION",
      "fields": [
        {"fieldPath": "displayName", "order": "ASCENDING"}
      ]
    },
    {
      "collectionGroup": "users",
      "queryScope": "COLLECTION",
      "fields": [
        {"fieldPath": "learningLanguages", "arrayConfig": "CONTAINS"},
        {"fieldPath": "displayName", "order": "ASCENDING"}
      ]
    }
  ]
}
```

### Algoritmo de Búsqueda con Debounce

**Problema:** Evitar hacer queries en cada tecla presionada

**Solución: Debounce con Flow**

```kotlin
// En SearchUsersViewModel
private val searchQuery = MutableStateFlow("")

init {
    searchQuery
        .debounce(300) // Esperar 300ms después de última tecla
        .distinctUntilChanged() // Solo si cambió el valor
        .onEach { query ->
            if (query.isNotBlank()) {
                searchUsers(query)
            } else {
                _searchResults.value = emptyList()
            }
        }
        .launchIn(viewModelScope)
}

fun onSearchQueryChanged(query: String) {
    searchQuery.value = query
}
```

**En Compose:**
```kotlin
OutlinedTextField(
    value = searchQuery,
    onValueChange = { viewModel.onSearchQueryChanged(it) },
    label = { Text("Buscar usuarios") }
)
```

### UI - Resultados de Búsqueda

```kotlin
LazyColumn {
    items(searchResults) { user ->
        UserItem(
            user = user,
            onSendFriendRequest = { viewModel.sendFriendRequest(user) },
            onOpenChat = { navController.navigate(Screen.Chat.createRoute(user.uid)) }
        )
    }
}
```

---

## 7. Sistema de Amigos {#sistema-amigos}

### Modelo de Datos

#### FriendRequest
```kotlin
data class FriendRequest(
    val id: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val senderPhotoUrl: String = "",
    val receiverId: String = "",
    val status: FriendRequestStatus = FriendRequestStatus.PENDING,
    @ServerTimestamp
    val createdAt: Date? = null
)

enum class FriendRequestStatus {
    PENDING,
    ACCEPTED,
    REJECTED
}
```

#### Friendship
```kotlin
data class Friendship(
    val id: String = "",
    val users: List<String> = emptyList(), // [userId1, userId2]
    @ServerTimestamp
    val createdAt: Date? = null
)
```

### Flujos de Usuario

#### 1. Enviar Solicitud de Amistad

**Validaciones:**
1. ¿Ya existe solicitud pendiente?
2. ¿Ya son amigos?
3. ¿El usuario existe?

```kotlin
suspend fun sendFriendRequest(
    senderId: String,
    senderName: String,
    senderPhotoUrl: String,
    receiverId: String
): Resource<Unit> {
    return try {
        // 1. Verificar solicitud pendiente
        val existingRequest = firestore.collection("friendRequests")
            .whereEqualTo("senderId", senderId)
            .whereEqualTo("receiverId", receiverId)
            .whereEqualTo("status", "PENDING")
            .get()
            .await()
        
        if (!existingRequest.isEmpty) {
            return Resource.Error("Ya enviaste una solicitud a este usuario")
        }
        
        // 2. Verificar si ya son amigos
        val areFriends = areFriends(senderId, receiverId)
        if (areFriends) {
            return Resource.Error("Ya son amigos")
        }
        
        // 3. Crear solicitud
        val request = FriendRequest(
            id = firestore.collection("friendRequests").document().id,
            senderId = senderId,
            senderName = senderName,
            senderPhotoUrl = senderPhotoUrl,
            receiverId = receiverId,
            status = FriendRequestStatus.PENDING
        )
        
        firestore.collection("friendRequests")
            .document(request.id)
            .set(request)
            .await()
        
        Resource.Success(Unit)
    } catch (e: Exception) {
        Resource.Error(e.message)
    }
}
```

#### 2. Recibir Solicitudes (Real-time)

```kotlin
fun getPendingRequestsFlow(userId: String): Flow<Resource<List<FriendRequest>>> = callbackFlow {
    val listener = firestore.collection("friendRequests")
        .whereEqualTo("receiverId", userId)
        .whereEqualTo("status", "PENDING")
        .orderBy("createdAt", Query.Direction.DESCENDING)
        .addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(Resource.Error(error.message))
                return@addSnapshotListener
            }
            
            val requests = snapshot?.documents
                ?.mapNotNull { it.toObject(FriendRequest::class.java) }
                ?: emptyList()
            
            trySend(Resource.Success(requests))
        }
    
    awaitClose { listener.remove() }
}
```

**Badge de notificación:**
```kotlin
val pendingRequests by viewModel.pendingRequests.collectAsState()

BadgedBox(
    badge = {
        if (pendingRequests.isNotEmpty()) {
            Badge { Text(pendingRequests.size.toString()) }
        }
    }
) {
    Icon(Icons.Default.PersonAdd, contentDescription = "Friend Requests")
}
```

#### 3. Aceptar Solicitud

**Transacción:**
1. Actualizar estado de solicitud a ACCEPTED
2. Crear registro de amistad

```kotlin
suspend fun acceptFriendRequest(
    requestId: String,
    senderId: String,
    receiverId: String
): Resource<Unit> {
    return try {
        // 1. Actualizar solicitud
        firestore.collection("friendRequests")
            .document(requestId)
            .update("status", "ACCEPTED")
            .await()
        
        // 2. Crear amistad
        val friendship = Friendship(
            id = firestore.collection("friendships").document().id,
            users = listOf(senderId, receiverId),
            createdAt = Timestamp.now()
        )
        
        firestore.collection("friendships")
            .document(friendship.id)
            .set(friendship)
            .await()
        
        Resource.Success(Unit)
    } catch (e: Exception) {
        Resource.Error(e.message)
    }
}
```

**¿Por qué no usar transacciones de Firestore?**
- Para esta lógica simple, `await()` es suficiente
- Si falla algún paso, se lanza excepción
- Para lógica más compleja, usar `runTransaction`

#### 4. Rechazar Solicitud

```kotlin
suspend fun rejectFriendRequest(requestId: String): Resource<Unit> {
    return try {
        firestore.collection("friendRequests")
            .document(requestId)
            .update("status", "REJECTED")
            .await()
        
        Resource.Success(Unit)
    } catch (e: Exception) {
        Resource.Error(e.message)
    }
}
```

#### 5. Eliminar Amigo

```kotlin
suspend fun removeFriend(userId: String, friendId: String): Resource<Unit> {
    return try {
        // Buscar amistad
        val friendships = firestore.collection("friendships")
            .whereArrayContains("users", userId)
            .get()
            .await()
        
        val friendshipToRemove = friendships.documents
            .mapNotNull { it.toObject(Friendship::class.java) }
            .firstOrNull { it.users.contains(friendId) }
        
        if (friendshipToRemove != null) {
            firestore.collection("friendships")
                .document(friendshipToRemove.id)
                .delete()
                .await()
            
            Resource.Success(Unit)
        } else {
            Resource.Error("Amistad no encontrada")
        }
    } catch (e: Exception) {
        Resource.Error(e.message)
    }
}
```

### Estados y Validación

**Verificar si son amigos:**
```kotlin
suspend fun areFriends(userId: String, otherUserId: String): Boolean {
    return try {
        val friendships = firestore.collection("friendships")
            .whereArrayContains("users", userId)
            .get()
            .await()
        
        friendships.documents
            .mapNotNull { it.toObject(Friendship::class.java) }
            .any { it.users.contains(otherUserId) }
    } catch (e: Exception) {
        false
    }
}
```

**UI condicional:**
```kotlin
@Composable
fun UserProfileActions(user: User, areFriends: Boolean) {
    if (areFriends) {
        Button(onClick = { /* Open Chat */ }) {
            Text("Enviar Mensaje")
        }
        OutlinedButton(onClick = { /* Remove Friend */ }) {
            Text("Eliminar Amigo")
        }
    } else {
        Button(onClick = { /* Send Friend Request */ }) {
            Text("Agregar Amigo")
        }
    }
}
```

---

## 8. Persistencia de Datos {#persistencia}

### NO se usa Room ni DataStore

**¿Por qué NO?**

1. **Firebase Firestore ya incluye:**
   - Persistencia local automática
   - Sincronización con la nube
   - Cache offline
   - Queries complejas

2. **Room sería redundante:**
   - Duplicaría datos
   - Requeriría sincronización manual
   - Más complejidad sin beneficio

3. **DataStore no es necesario:**
   - Firebase Auth maneja sesión automáticamente
   - Preferencias simples se pueden guardar en SharedPreferences si es necesario

### Cómo Firestore Maneja Persistencia

```kotlin
// Configuración implícita en Firebase
FirebaseFirestore.getInstance().apply {
    firestoreSettings = FirebaseFirestoreSettings.Builder()
        .setPersistenceEnabled(true) // Habilitado por defecto
        .build()
}
```

**Características:**
- **Offline first**: Lee de cache local primero
- **Sync automático**: Cuando hay internet, sincroniza cambios
- **Conflictos**: Last-write-wins por defecto
- **Espacio**: Hasta 100MB de cache local

**Ejemplo de uso offline:**
```kotlin
// Esto funciona sin internet si los datos están cacheados
val users = firestore.collection("users").get().await()
```

### Firebase Authentication State

**¿Cómo se mantiene la sesión?**

Firebase Auth usa:
- Tokens JWT con refresh automático
- SharedPreferences encrypted
- Biometric authentication support

**Verificar sesión:**
```kotlin
val currentUser = FirebaseAuth.getInstance().currentUser
if (currentUser != null) {
    // Usuario autenticado
    val uid = currentUser.uid
} else {
    // No autenticado
}
```

**Listener de autenticación:**
```kotlin
FirebaseAuth.getInstance().addAuthStateListener { auth ->
    if (auth.currentUser != null) {
        // Usuario logueado
    } else {
        // Usuario no logueado
    }
}
```

---

## 9. Patrones de Diseño {#patrones-diseño}

### 1. Repository Pattern

**Definición:** Abstrae el acceso a datos

**Ventajas:**
- Separa lógica de negocio de lógica de datos
- Fácil testing con repositorios mock
- Permite cambiar backend sin afectar UI

**Implementación:**
```kotlin
interface ChatRepository {
    suspend fun sendMessage(chatId: String, text: String): Resource<Unit>
    fun getMessagesFlow(chatId: String): Flow<Resource<List<Message>>>
}

class ChatRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : ChatRepository {
    override suspend fun sendMessage(chatId: String, text: String): Resource<Unit> {
        // Implementación
    }
}
```

### 2. Singleton Pattern

**Uso:** Servicios que deben tener una sola instancia

**Implementación con Hilt:**
```kotlin
@Singleton
class TranslationService @Inject constructor() {
    private val translators = mutableMapOf<Pair<String, String>, Translator>()
}
```

### 3. Observer Pattern

**Uso:** Observar cambios en datos (Flow)

**Implementación:**
```kotlin
// ViewModel
val messages: StateFlow<List<Message>> = _messages.asStateFlow()

// Compose
val messages by viewModel.messages.collectAsState()
```

### 4. Factory Pattern

**Uso:** Creación de ViewModels

**Implementación automática con Hilt:**
```kotlin
@HiltViewModel
class ChatViewModel @Inject constructor(
    private val repository: ChatRepository
) : ViewModel()
```

### 5. Dependency Injection

**Uso:** Proveer dependencias automáticamente

**Ventajas:**
- Reduce acoplamiento
- Facilita testing
- Configuración centralizada

### 6. State Management Pattern

**Sealed Classes para Estados:**
```kotlin
sealed class ChatState {
    object Loading : ChatState()
    data class Success(val messages: List<Message>) : ChatState()
    data class Error(val message: String) : ChatState()
}
```

**Resource Wrapper:**
```kotlin
sealed class Resource<T> {
    data class Success<T>(val data: T) : Resource<T>()
    data class Error<T>(val message: String) : Resource<T>()
    data class Loading<T>(val data: T? = null) : Resource<T>()
}
```

### 7. Reactive Programming

**Kotlin Flow:**
- Hot vs Cold Flows
- StateFlow para estados
- callbackFlow para convertir callbacks

### 8. Clean Architecture Layers

```
Presentation (UI) → ViewModel → Use Cases (opcional) → Repository → Data Source
```

**En este proyecto:**
- Use Cases omitidos (lógica simple)
- ViewModel llama directamente a Repository

---

## Resumen Ejecutivo para la Presentación

### Tecnologías Clave:
1. **Kotlin** - Lenguaje oficial de Android
2. **Jetpack Compose** - UI declarativa moderna
3. **Firebase Suite** - Backend as a Service
   - Authentication
   - Cloud Firestore
   - Storage
4. **ML Kit Translation** - IA on-device
5. **Hilt** - Inyección de dependencias
6. **Coroutines + Flow** - Asincronía reactiva

### Arquitectura:
- **MVVM** + Clean Architecture
- **Repository Pattern** para abstracción de datos
- **Reactive Programming** con Flow
- **Dependency Injection** con Hilt

### Features Implementados:
1. ✅ Autenticación (Email + Google)
2. ✅ Chat en tiempo real
3. ✅ Traducción automática on-device
4. ✅ Sistema de amigos
5. ✅ Búsqueda de usuarios
6. ✅ Perfiles personalizables
7. ✅ Soporte multiidioma (i18n)
8. ✅ Imágenes de perfil y chat

### No se Usó:
- ❌ Room (Firestore ya incluye persistencia)
- ❌ DataStore (Firebase Auth maneja sesión)
- ❌ WorkManager (No hay tareas programadas)

### Diferenciadores Técnicos:
1. **Traducción On-Device**: No requiere internet después de descargar modelos
2. **Real-time Sync**: Firestore listeners actualizan UI automáticamente
3. **Offline Support**: App funciona sin internet (con datos cacheados)
4. **Escalable**: Arquitectura preparada para crecer

---

## Preguntas Frecuentes del Profesor

### ¿Por qué no usaron Room?
Firestore ya incluye:
- Persistencia local automática
- Sincronización con la nube
- Offline support
- Cache de hasta 100MB

Room sería redundante y requeriría sincronización manual.

### ¿Cómo funciona el chat en tiempo real?
Firestore Snapshots:
```kotlin
firestore.collection("messages")
    .addSnapshotListener { snapshot, error ->
        // Se ejecuta automáticamente cuando hay cambios
        val messages = snapshot.toObjects(Message::class.java)
        updateUI(messages)
    }
```

### ¿Cómo se traduce sin internet?
ML Kit descarga modelos de idioma al dispositivo:
- Primera vez: Descarga ~30MB por idioma
- Después: Funciona 100% offline
- Traducción en <100ms

### ¿Cómo se buscan usuarios?
1. Por nombre: Client-side filtering
2. Por idioma: Firestore `whereArrayContains`
3. Con debounce para evitar queries excesivos

### ¿Qué pasa si dos usuarios envían mensaje al mismo tiempo?
Firestore maneja concurrencia:
- Cada mensaje tiene timestamp del servidor
- No hay conflictos (documentos diferentes)
- Orden garantizado por timestamp

### ¿Cómo se mantiene la sesión del usuario?
Firebase Auth:
- Tokens JWT con refresh automático
- SharedPreferences encrypted
- Válido hasta logout manual

---

**Autor:** LangX Team  
**Fecha:** Noviembre 2025  
**Tecnologías:** Kotlin, Jetpack Compose, Firebase, ML Kit
