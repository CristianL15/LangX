# 🔧 Prueba de Diagnóstico Firebase

## Verifica que google-services.json esté correcto:

1. Abre: app/google-services.json
2. Verifica que tenga:
   - "project_id": "tu-proyecto"
   - "client_id": (debe existir)
   - "api_key": (debe existir)

## Reglas de Firestore (TEMPORALES para pruebas):

Ve a Firebase Console → Firestore Database → Rules
Cambia a:

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /{document=**} {
      allow read, write: if true; // Permite TODO (solo para pruebas)
    }
  }
}
```

Haz click en "Publicar"

⚠️ IMPORTANTE: Esto es INSEGURO, solo para pruebas.

## Después de hacer esto:

1. Intenta registrarte de nuevo en la app
2. Revisa los logs en Logcat
3. Debería funcionar
