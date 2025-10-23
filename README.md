# LangX - Aplicación de Intercambio de Idiomas 🌍💬

## Descripción
LangX es una aplicación móvil de Android que facilita el aprendizaje de idiomas mediante intercambio lingüístico entre usuarios. Permite a hablantes nativos y estudiantes de diferentes lenguas conectarse y practicar en tiempo real mediante chat de texto con traducción automática integrada.

## 🎯 Características Principales

### Sistema de Autenticación
- ✅ Login y registro con email/contraseña
- ✅ Login con Google
- ✅ Recuperación de contraseña
- ✅ Cambio de contraseña
- ✅ Perfiles de usuario personalizables

### Gestión de Usuarios
- ✅ Perfil de usuario con idioma nativo y lenguas de aprendizaje
- ✅ Búsqueda de usuarios por idioma
- ✅ Sistema de amigos (envío y aceptación de solicitudes)
- ✅ Lista de amigos y usuarios registrados
- ✅ Estado de conexión (Online/Offline)

### Chat en Tiempo Real
- ✅ Mensajería instantánea 1:1
- ✅ Traducción automática de mensajes con ML Kit
- ✅ Envío de imágenes
- ✅ Indicadores de mensajes no leídos
- ✅ Historial de conversaciones

### Notificaciones
- ✅ Notificaciones push con Firebase Cloud Messaging
- ✅ Alertas de mensajes nuevos
- ✅ Notificaciones de solicitudes de amistad

## 🛠️ Stack Tecnológico

### Lenguajes y Frameworks
- **Lenguaje**: Kotlin
- **UI**: Jetpack Compose con Material Design 3
- **Arquitectura**: MVVM (Model-View-ViewModel) con Clean Architecture
- **Inyección de dependencias**: Hilt

### Backend y Servicios
- **Autenticación**: Firebase Authentication
- **Base de datos**: Cloud Firestore
- **Almacenamiento**: Firebase Storage
- **Notificaciones**: Firebase Cloud Messaging (FCM)
- **Traducción**: Google ML Kit Translation API

### Librerías Principales
- AndroidX Core KTX
- Lifecycle & ViewModel Compose
- Navigation Compose
- Coil (carga de imágenes)
- DataStore (preferencias)
- Coroutines (programación asíncrona)
- Material Icons Extended

## 📁 Estructura del Proyecto

```
app/src/main/java/com/langx/app/
├── data/
│   ├── model/           # Modelos de datos (User, Message, Chat, etc.)
│   ├── repository/      # Repositorios (Auth, User, Chat, Friend)
│   └── service/         # Servicios (Translation, FCM)
├── di/                  # Módulos de inyección de dependencias (Hilt)
├── navigation/          # Sistema de navegación
├── ui/
│   ├── auth/           # Pantallas de autenticación
│   │   └── login/      # Login screen
│   ├── main/           # Pantalla principal con tabs
│   └── theme/          # Tema de la aplicación
├── util/               # Utilidades (Constants, Resource, DateUtils)
├── LangXApplication.kt # Clase Application
└── MainActivity.kt     # Actividad principal
```

## 🚀 Configuración del Proyecto

### Requisitos Previos
- Android Studio Ladybug o superior
- JDK 11 o superior
- Android SDK 36
- Cuenta de Firebase

### Configuración de Firebase

1. **Crear proyecto en Firebase Console**
   - Ve a [Firebase Console](https://console.firebase.google.com/)
   - Crea un nuevo proyecto o usa uno existente
   - Registra tu aplicación Android con el package name: `com.langx.app`

2. **Descargar google-services.json**
   - Descarga el archivo `google-services.json`
   - Colócalo en `app/google-services.json`

3. **Activar servicios de Firebase**
   - **Authentication**: Habilita Email/Password y Google Sign-In
   - **Firestore Database**: Crea una base de datos en modo de producción
   - **Storage**: Habilita Firebase Storage
   - **Cloud Messaging**: Ya está habilitado por defecto

4. **Configurar reglas de seguridad de Firestore**
   ```javascript
   rules_version = '2';
   service cloud.firestore {
     match /databases/{database}/documents {
       match /users/{userId} {
         allow read: if request.auth != null;
         allow write: if request.auth.uid == userId;
       }
       
       match /chats/{chatId} {
         allow read, write: if request.auth != null && 
           request.auth.uid in resource.data.participants;
         
         match /messages/{messageId} {
           allow read, write: if request.auth != null && 
             request.auth.uid in get(/databases/$(database)/documents/chats/$(chatId)).data.participants;
         }
       }
       
       match /friend_requests/{requestId} {
         allow read: if request.auth != null && 
           (request.auth.uid == resource.data.senderId || 
            request.auth.uid == resource.data.receiverId);
         allow create: if request.auth != null && 
           request.auth.uid == request.resource.data.senderId;
         allow update: if request.auth != null && 
           request.auth.uid == resource.data.receiverId;
       }
       
       match /friendships/{friendshipId} {
         allow read: if request.auth != null && 
           request.auth.uid in resource.data.users;
         allow write: if request.auth != null && 
           request.auth.uid in resource.data.users;
       }
     }
   }
   ```

5. **Configurar reglas de seguridad de Storage**
   ```javascript
   rules_version = '2';
   service firebase.storage {
     match /b/{bucket}/o {
       match /profile_images/{userId}/{allPaths=**} {
         allow read: if request.auth != null;
         allow write: if request.auth != null && request.auth.uid == userId;
       }
       
       match /chat_images/{chatId}/{allPaths=**} {
         allow read, write: if request.auth != null;
       }
     }
   }
   ```

### Instalación

1. **Clonar el repositorio**
   ```bash
   git clone https://github.com/anonymous928392/LangX.git
   cd LangX
   ```

2. **Abrir en Android Studio**
   - Abre Android Studio
   - File -> Open -> Selecciona la carpeta del proyecto

3. **Sincronizar dependencias**
   - Android Studio sincronizará automáticamente las dependencias de Gradle
   - Si no, ejecuta: File -> Sync Project with Gradle Files

4. **Configurar Firebase**
   - Asegúrate de tener `google-services.json` en `app/`

5. **Compilar y ejecutar**
   - Conecta un dispositivo Android o inicia un emulador
   - Click en Run (▶️) o Shift+F10

## 📱 Uso de la Aplicación

### Registro e Inicio de Sesión
1. Al abrir la app, verás la pantalla de login
2. Regístrate con email y contraseña o usa Google Sign-In
3. Completa tu perfil con:
   - Nombre de usuario
   - Idioma nativo
   - Idiomas que quieres aprender
   - Foto de perfil (opcional)

### Búsqueda y Conexión
1. En la pestaña "Amigos", busca usuarios por idioma
2. Envía solicitudes de amistad
3. Acepta o rechaza solicitudes recibidas
4. Una vez conectados, puedes iniciar conversaciones

### Chatear con Traducción
1. Selecciona un amigo de tu lista
2. Escribe mensajes en tu idioma
3. El sistema traducirá automáticamente al idioma del receptor
4. Envía imágenes o emojis
5. Recibe notificaciones de mensajes nuevos

## 🔧 Configuración Adicional

### Google Sign-In
Para habilitar el login con Google:

1. En Firebase Console -> Authentication -> Sign-in method
2. Habilita "Google"
3. Descarga el archivo `google-services.json` actualizado
4. En tu código, configura el GoogleSignInOptions:
   ```kotlin
   val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
       .requestIdToken(getString(R.string.default_web_client_id))
       .requestEmail()
       .build()
   ```

### Notificaciones Push
Las notificaciones ya están configuradas. Para probar:
1. El token FCM se guarda automáticamente al iniciar sesión
2. Los mensajes nuevos generan notificaciones push
3. Las solicitudes de amistad también envían notificaciones

## 🧪 Testing

### Ejecutar Tests
```bash
# Tests unitarios
./gradlew test

# Tests instrumentados
./gradlew connectedAndroidTest
```

## 📝 Próximas Características

- [ ] Chat de voz en tiempo real
- [ ] Videollamadas
- [ ] Corrección de gramática con IA
- [ ] Gamificación y logros
- [ ] Grupos de estudio
- [ ] Modo offline
- [ ] Traducción de imágenes (OCR)
- [ ] Estadísticas de aprendizaje

## 🤝 Contribuir

1. Fork el proyecto
2. Crea una rama para tu feature (`git checkout -b feature/AmazingFeature`)
3. Commit tus cambios (`git commit -m 'Add some AmazingFeature'`)
4. Push a la rama (`git push origin feature/AmazingFeature`)
5. Abre un Pull Request

## 📄 Licencia

Este proyecto es parte de un trabajo académico de la Universidad de Antioquia.

## 👥 Autores

- Estudiantes de Computación Móvil - Universidad de Antioquia

## 📞 Soporte

Para preguntas o problemas:
- Abre un issue en GitHub
- Contacta al equipo de desarrollo

---

**LangX** - Conectando el mundo a través de idiomas 🌍✨