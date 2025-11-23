# Configuración de Correos de Recuperación de Contraseña

## Problema
Los correos de recuperación se envían desde Firebase pero no llegan al destinatario.

## Solución

### 1. Verificar Email en Firebase Authentication

1. Ve a Firebase Console: https://console.firebase.google.com/
2. Selecciona tu proyecto **LangX**
3. Ve a **Authentication** → **Users**
4. Busca el email `duvanito098@gmail.com`
5. Verifica que el email esté **verificado** (debe tener un ✓ verde)
6. Si no está verificado, el usuario debe verificar su email primero

### 2. Configurar Dominios Autorizados

1. En Firebase Console, ve a **Authentication** → **Settings** → **Authorized domains**
2. Asegúrate de que estos dominios estén en la lista:
   - `localhost`
   - `*.firebaseapp.com`
   - Tu dominio de la app (si tienes uno)

### 3. Personalizar Plantilla de Email

1. Ve a **Authentication** → **Templates** (o **Plantillas**)
2. Selecciona **Password reset** (Restablecer contraseña)
3. Personaliza:
   ```
   Nombre del remitente: LangX
   Asunto: Recupera tu contraseña de LangX
   ```
4. En el cuerpo del mensaje, puedes personalizar el texto pero mantén el enlace `%LINK%`
5. Haz clic en **Save** (Guardar)

### 4. Verificar Configuración de Idioma

1. En la plantilla de email, asegúrate de seleccionar **Español** como idioma predeterminado
2. Esto asegura que los emails lleguen en español

### 5. Revisar Bandeja de SPAM

⚠️ **IMPORTANTE**: Los correos de Firebase a menudo llegan a SPAM la primera vez.

1. Revisa la carpeta de **Correo no deseado** / **SPAM** en Gmail
2. Si encuentras el correo ahí:
   - Márcalo como "No es spam"
   - Agrega `noreply@tu-proyecto.firebaseapp.com` a tus contactos

### 6. Tiempo de Espera

- Los correos pueden tardar **1-5 minutos** en llegar
- Si después de 5 minutos no llega, intenta con otro email de prueba

### 7. Verificar Límites de Firebase

Firebase tiene límites en el plan gratuito (Spark):
- **100 emails por día** para password reset
- Si superas este límite, debes esperar 24 horas o actualizar al plan Blaze

### 8. Probar con Otro Email

Intenta enviar el correo de recuperación a:
- Una cuenta de Gmail diferente
- Un email de Outlook/Hotmail
- Un email corporativo o educativo

Esto ayuda a identificar si el problema es específico del email o general.

## Logs Importantes

Este log confirma que Firebase procesó la solicitud correctamente:
```
FirebaseAuth: Password reset request duvanito098@gmail.com with empty reCAPTCHA token
```

El mensaje "empty reCAPTCHA token" es **normal** para aplicaciones móviles nativas.

## Testing

Para probar que funciona:

1. En la app, ve a "¿Olvidaste tu contraseña?"
2. Ingresa un email registrado
3. Haz clic en "Enviar enlace"
4. **Espera 1-5 minutos**
5. Revisa todas las bandejas (Entrada, Spam, Social, Promociones)
6. Busca un email de `noreply@tu-proyecto.firebaseapp.com`
7. El asunto será "Recupera tu contraseña de LangX" (o el predeterminado de Firebase)

## Alternativa: Verificar desde Firebase Console

Puedes probar enviando un email directamente desde Firebase Console:

1. Ve a **Authentication** → **Users**
2. Encuentra el usuario `duvanito098@gmail.com`
3. Haz clic en los tres puntos (⋮) al lado del usuario
4. Selecciona **Send password reset email**
5. Esto enviará el correo directamente desde la consola

Si el correo llega de esta manera pero no desde la app, entonces hay un problema de configuración en la app.

## Solución Rápida: Email de Prueba

Crea un email de prueba en Gmail específicamente para testing:
- Ejemplo: `langxtest123@gmail.com`
- Regístralo en la app
- Intenta la recuperación de contraseña
- Esto elimina variables relacionadas con configuraciones específicas de tu email personal

## Nota sobre Producción

Para producción, considera:
1. Usar un dominio personalizado para los emails
2. Configurar SendGrid o similar para mayor confiabilidad
3. Implementar verificación de email al registrarse
4. Agregar logs más detallados para debugging
