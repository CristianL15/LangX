# Configuración de Envío de Correos para Recuperación de Contraseña

## Opción 1: Usar Firebase Extensions (Recomendado - Más fácil)

### Paso 1: Instalar la extensión
1. Ve a [Firebase Console](https://console.firebase.google.com/)
2. Selecciona tu proyecto
3. Ve a **Extensions** en el menú lateral
4. Busca e instala **"Trigger Email"**

### Paso 2: Configurar proveedor de email
Puedes usar uno de estos proveedores:
- **SendGrid** (Gratis hasta 100 emails/día)
- **Mailgun** (Gratis hasta 5,000 emails/mes)
- **Mailjet**

#### Ejemplo con SendGrid:
1. Crea cuenta en [SendGrid](https://sendgrid.com/)
2. Genera una API Key
3. En Firebase Extensions, configura:
   - SMTP Connection URI: `smtps://apikey:TU_API_KEY@smtp.sendgrid.net:465`
   - Default FROM address: tu_email@dominio.com

### Paso 3: Crear colección de emails en Firestore
La extensión escucha la colección `mail` por defecto.

## Opción 2: Almacenar código en Firestore (Solución Simple - Sin emails reales)

Si no quieres configurar emails reales ahora, podemos almacenar el código en Firestore:

### Ventajas:
- ✅ No requiere configuración externa
- ✅ Funciona inmediatamente
- ✅ Gratis
- ✅ El código se muestra en logs para desarrollo

### Desventajas:
- ❌ No envía emails reales (solo para desarrollo/testing)
- ❌ El usuario debe ver el código en logs o en la app

## Opción 3: Integrar servicio de email directamente (Requiere Cloud Functions)

Requiere:
- Plan Blaze de Firebase (pay-as-you-go)
- Configurar Cloud Functions

### Código de ejemplo para Cloud Function:

```javascript
// functions/index.js
const functions = require('firebase-functions');
const nodemailer = require('nodemailer');
const admin = require('firebase-admin');
admin.initializeApp();

// Configurar transporter (ejemplo con Gmail)
const transporter = nodemailer.createTransport({
  service: 'gmail',
  auth: {
    user: 'tu_email@gmail.com',
    pass: 'tu_contraseña_de_app' // Usa contraseña de aplicación
  }
});

exports.sendVerificationCode = functions.firestore
  .document('verificationCodes/{email}')
  .onCreate(async (snap, context) => {
    const data = snap.data();
    const email = context.params.email.replace('_AT_', '@');
    const code = data.code;
    
    const mailOptions = {
      from: 'LangX <noreply@langx.app>',
      to: email,
      subject: 'Código de verificación - LangX',
      html: `
        <h1>Recuperación de contraseña</h1>
        <p>Tu código de verificación es:</p>
        <h2 style="color: #4CAF50; font-size: 32px;">${code}</h2>
        <p>Este código expirará en 10 minutos.</p>
        <p>Si no solicitaste este código, ignora este mensaje.</p>
      `
    };
    
    try {
      await transporter.sendMail(mailOptions);
      console.log('Email sent to:', email);
    } catch (error) {
      console.error('Error sending email:', error);
    }
  });
```

## Recomendación para tu proyecto:

Para desarrollo y testing, te recomiendo **Opción 2** (almacenar en Firestore sin enviar emails reales).

Para producción, usa **Opción 1** (Firebase Extensions con SendGrid).

¿Quieres que implemente la Opción 2 (Firestore) para que funcione inmediatamente sin configuración externa?
