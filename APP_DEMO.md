# 📱 ¿Qué Verás Cuando Inicies la App?

## 🚀 Flujo de Inicio Actual

### 1️⃣ **Al abrir la app (SIN Firebase configurado)**

```
❌ CRASH - La app se cerrará inmediatamente
```

**Error que verás en Logcat:**
```
java.lang.IllegalStateException: 
Default FirebaseApp is not initialized in this process
Make sure to call FirebaseApp.initializeApp(Context) first.
```

**Motivo:** Firebase no está configurado porque falta el archivo `google-services.json`

---

### 2️⃣ **Al abrir la app (CON Firebase configurado)**

#### Escenario A: Usuario NO autenticado (primera vez)

```
┌─────────────────────────────────┐
│      📱 Pantalla de Carga       │
│                                 │
│    🔄 CircularProgressIndicator │
│                                 │
│     (Verificando sesión...)     │
└─────────────────────────────────┘
                ↓
        (Después de 1-2 segundos)
                ↓
┌─────────────────────────────────┐
│    🔐 PANTALLA DE LOGIN         │
│                                 │
│   🌐 [Icono de idiomas grande]  │
│                                 │
│   Bienvenido a LangX            │
│   Aprende idiomas conversando   │
│                                 │
│   📧 [Correo electrónico]       │
│                                 │
│   🔒 [Contraseña]               │
│                                 │
│   [¿Olvidaste tu contraseña?]   │
│                                 │
│   [    INICIAR SESIÓN    ]      │
│                                 │
│   ──────── O ────────           │
│                                 │
│   [  Continuar con Google ]     │
│                                 │
│   ¿No tienes cuenta? [Regístrate]│
└─────────────────────────────────┘
```

**Funcionalidad actual:**
- ✅ Puedes escribir email y contraseña
- ✅ El botón "Iniciar sesión" está funcional
- ❌ No hay usuarios registrados todavía
- ❌ El botón de Google no funciona aún (falta implementar)
- ❌ "Regístrate" y "¿Olvidaste tu contraseña?" no funcionan (pantallas pendientes)

---

#### Escenario B: Usuario YA autenticado

```
┌─────────────────────────────────┐
│    💬 PANTALLA PRINCIPAL        │
│                                 │
│  ┌──────────────────────────┐  │
│  │       Chats              │  │
│  └──────────────────────────┘  │
│                                 │
│         📭                      │
│      No hay chats               │
│                                 │
│   Busca amigos y comienza       │
│     a conversar                 │
│                                 │
│                                 │
│  ┌─────┬─────┬─────┐           │
│  │ 💬  │ 👥  │ 👤  │           │
│  │Chat │Amig │Perf │           │
│  └─────┴─────┴─────┘           │
└─────────────────────────────────┘
```

**Funcionalidad de cada tab:**

1. **Tab Chats 💬** (activo por defecto):
   ```
   - Mensaje: "No hay chats"
   - Icono de búsqueda en el toolbar
   - Estado: Vacío (sin funcionalidad real aún)
   ```

2. **Tab Amigos 👥**:
   ```
   - Mensaje: "No hay amigos"
   - Botón de solicitudes en el toolbar
   - Estado: Vacío (sin funcionalidad real aún)
   ```

3. **Tab Perfil 👤**:
   ```
   - Icono de persona grande
   - Texto: "Perfil de usuario"
   - Botón: "Editar perfil" (no funcional)
   - Botón: "Cerrar sesión" (no funcional)
   ```

---

## 🎬 Demo Visual Paso a Paso

### Inicio de la App:

```
PASO 1: Splash (1 segundo)
┌─────────────────┐
│                 │
│       🔄        │
│    Cargando...  │
│                 │
└─────────────────┘

PASO 2: Login detectado → NO hay usuario
┌─────────────────┐
│  LangX          │
├─────────────────┤
│                 │
│   🌐 (logo)     │
│                 │
│  Bienvenido     │
│                 │
│  [📧 Email]     │
│  [🔒 Pass]      │
│                 │
│  [INICIAR]      │
│                 │
│  [Regístrate]   │
└─────────────────┘

PASO 3: Si intentas login SIN cuenta
┌─────────────────┐
│  Error ❌       │
│                 │
│  "Usuario no    │
│   encontrado"   │
│                 │
│  (Texto rojo)   │
└─────────────────┘

PASO 4: Si tuvieras cuenta y login exitoso
┌─────────────────┐
│  Chats     [🔍] │
├─────────────────┤
│                 │
│     📭          │
│  No hay chats   │
│                 │
│                 │
├─────────────────┤
│ 💬  👥  👤     │
└─────────────────┘
```

---

## 🔧 ¿Qué Funciona y Qué No?

### ✅ LO QUE SÍ FUNCIONA:

1. **Navegación básica:**
   - ✅ Cambiar entre tabs (Chats, Amigos, Perfil)
   - ✅ Ver la UI básica de cada sección

2. **LoginScreen:**
   - ✅ Campos de texto editables
   - ✅ Mostrar/ocultar contraseña
   - ✅ Validación básica
   - ✅ Loading indicator al hacer login

3. **Backend (si configuras Firebase):**
   - ✅ AuthRepository puede hacer login real
   - ✅ Puede detectar si hay sesión activa
   - ✅ Todos los repositorios están listos

### ❌ LO QUE NO FUNCIONA (TODAVÍA):

1. **Pantallas pendientes:**
   - ❌ Registro de nuevos usuarios
   - ❌ Recuperación de contraseña
   - ❌ Editar perfil
   - ❌ Búsqueda de usuarios
   - ❌ Lista de amigos con datos reales
   - ❌ Chat real

2. **Funcionalidades:**
   - ❌ Google Sign-In (falta implementar el flujo)
   - ❌ Ver perfil real del usuario
   - ❌ Cerrar sesión (botón no conectado)
   - ❌ Todas las acciones de los tabs

---

## 📋 Para Probar la App AHORA Mismo:

### Opción 1: Sin Firebase (ver solo UI)

```bash
# Comenta temporalmente el uso de Firebase en MainActivity
# Esto te permitirá ver solo la UI sin backend
```

### Opción 2: Con Firebase (funcional)

**Pasos:**

1. **Configurar Firebase:**
   ```
   1. Ve a https://console.firebase.google.com/
   2. Crea proyecto "LangX"
   3. Agrega app Android
   4. Package: com.langx.app
   5. Descarga google-services.json
   6. Ponlo en: app/google-services.json
   ```

2. **Habilitar servicios:**
   ```
   - Authentication → Email/Password ✅
   - Firestore Database → Crear DB ✅
   - Storage → Habilitar ✅
   ```

3. **Crear usuario de prueba:**
   ```
   En Firebase Console → Authentication → Users
   → Add User
   Email: test@langx.com
   Password: test123456
   ```

4. **Iniciar app:**
   ```
   - Verás pantalla de login
   - Ingresa: test@langx.com / test123456
   - ¡Deberías ver la pantalla principal!
   ```

---

## 🎯 Resumen Visual

```
┌────────────────────────────────────────┐
│         ESTADO ACTUAL DE LA APP        │
├────────────────────────────────────────┤
│                                        │
│  SIN Firebase:                         │
│  ❌ App se cierra (crash)              │
│                                        │
│  CON Firebase + sin usuario:           │
│  ✅ Ves pantalla de Login             │
│  ⚠️  No puedes registrarte aún        │
│  ⚠️  No puedes usar Google login      │
│                                        │
│  CON Firebase + usuario creado manual: │
│  ✅ Puedes hacer login                │
│  ✅ Ves pantalla principal            │
│  ✅ Puedes cambiar tabs               │
│  ❌ Los tabs están vacíos             │
│  ❌ No hay funcionalidad real         │
│                                        │
└────────────────────────────────────────┘
```

---

## 🚀 Próximo Paso Recomendado:

**Para que la app sea usable, necesitas:**

1. Configurar Firebase (30 minutos)
2. Crear RegisterScreen (1-2 horas)
3. Implementar funcionalidad básica de perfil (1-2 horas)

**Entonces podrás:**
- ✅ Registrar nuevos usuarios
- ✅ Ver tu perfil
- ✅ Tener una app funcional básica

---

¿Quieres que cree ahora la pantalla de Registro para que puedas crear usuarios desde la app?
