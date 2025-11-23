# Configuración de Google Sign-In

## ⚠️ IMPORTANTE: El botón "Continue with Google" necesita configuración adicional

El código ya está implementado, pero necesitas configurar Google Sign-In en Firebase Console.

## Pasos para Habilitar Google Sign-In:

### 1. Ir a Firebase Console
1. Abre: https://console.firebase.google.com/
2. Selecciona tu proyecto: **langx-kotlin**

### 2. Habilitar Google Sign-In
1. En el menú lateral, ve a **Authentication** (Autenticación)
2. Haz clic en la pestaña **Sign-in method** (Método de inicio de sesión)
3. En la lista de proveedores, encuentra **Google**
4. Haz clic en **Google** y luego en **Enable** (Habilitar)
5. Configura:
   - **Project support email**: Selecciona tu email
   - **Project public-facing name**: "LangX"
6. Haz clic en **Save** (Guardar)

### 3. Obtener SHA-1 del Proyecto

Necesitas registrar el SHA-1 de tu keystore para que Google Sign-In funcione.

#### En la terminal del proyecto, ejecuta:

```bash
# Para debug keystore (desarrollo)
keytool -list -v -keystore ~/.android/debug.keystore -alias androiddebugkey -storepass android -keypass android
```

#### Para Windows:
```bash
keytool -list -v -keystore "C:\Users\TU_USUARIO\.android\debug.keystore" -alias androiddebugkey -storepass android -keypass android
```

Copia el **SHA-1** que aparece (algo como: `AA:BB:CC:DD:...`)

### 4. Agregar SHA-1 a Firebase

1. En Firebase Console, ve a **Project Settings** (⚙️ arriba a la izquierda)
2. Baja hasta la sección de tu app Android
3. Haz clic en **Add fingerprint**
4. Pega el SHA-1 que copiaste
5. Haz clic en **Save**

### 5. Descargar Nuevo google-services.json

1. En la misma página de **Project Settings**
2. En tu app Android, haz clic en **google-services.json**
3. Descarga el archivo
4. **IMPORTANTE**: Reemplaza el archivo actual en:
   ```
   app/google-services.json
   ```

### 6. Verificar que el Nuevo google-services.json Tiene OAuth Client

Abre el nuevo `google-services.json` y verifica que tenga una sección como esta:

```json
"oauth_client": [
  {
    "client_id": "XXXXXXXXX.apps.googleusercontent.com",
    "client_type": 3
  }
]
```

Si NO tiene esta sección, repite los pasos 3-5.

### 7. Rebuild del Proyecto

Después de reemplazar el archivo:

1. En Android Studio: **Build** → **Clean Project**
2. Luego: **Build** → **Rebuild Project**
3. Ejecuta la app nuevamente

### 8. Probar Google Sign-In

1. Abre la app
2. Ve a la pantalla de Login
3. Haz clic en **Continue with Google**
4. Debería aparecer el selector de cuentas de Google
5. Selecciona tu cuenta
6. ¡Listo! Deberías iniciar sesión

## Troubleshooting

### Error: "Developer Error" o "Sign in failed"
- **Causa**: SHA-1 no configurado o incorrecto
- **Solución**: Verifica que agregaste el SHA-1 correcto en Firebase Console

### Error: "API not enabled"
- **Causa**: Google Sign-In API no habilitada
- **Solución**: Ve a Firebase Console → Authentication → Sign-in method → Habilita Google

### Error: "default_web_client_id not found"
- **Causa**: google-services.json no tiene el OAuth client
- **Solución**: Descarga nuevamente el google-services.json después de configurar SHA-1

### El botón no hace nada
- **Causa**: google-services.json desactualizado
- **Solución**: Clean + Rebuild proyecto después de reemplazar el archivo

## Código Implementado

El código ya está listo en `LoginScreen.kt`:

```kotlin
// Google Sign-In Launcher
val googleSignInLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.StartActivityForResult()
) { result ->
    if (result.resultCode == Activity.RESULT_OK) {
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)
            if (account != null) {
                viewModel.loginWithGoogle(account)
            }
        } catch (e: ApiException) {
            Log.e("LoginScreen", "Google sign in failed", e)
        }
    }
}

// Botón de Google Sign-In
OutlinedButton(
    onClick = { startGoogleSignIn() }
) {
    Icon(Icons.Default.AccountCircle)
    Text("Continue with Google")
}
```

## Verificar Logs

Para debuggear, mira los logs en Logcat:

```
adb logcat | grep -i "google\|signin\|oauth"
```

Si ves:
- ✅ "Google sign in successful" → Funciona
- ❌ "API not enabled" → Habilita Google Sign-In en Firebase
- ❌ "Invalid SHA-1" → Verifica el SHA-1 en Firebase Console

## Alternativa: Usar Email/Password

Mientras configuras Google Sign-In, puedes usar login con email/password que ya funciona:

1. Crea cuenta con email
2. Inicia sesión con email

Google Sign-In es opcional pero mejora la UX.
