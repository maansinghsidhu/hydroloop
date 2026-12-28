# Política de privacidad — HydroLoop (`com.northfield.hydroloop`)

**Fecha de entrada en vigor:** 28 de diciembre de 2026  
**Desarrollador:** Northfield Software LTD (`support@northfieldsoftware.co.uk`)

## 1. Arquitectura basada en el funcionamiento sin conexión
HydroLoop opera 100% sin conexión por defecto. Todos los cálculos de suelo radiante, diseños de circuitos PEX, zonas de colectores y programas de equilibrado se almacenan localmente en su dispositivo mediante Android Room y Preferences DataStore. HydroLoop solicita **cero permisos sensibles en tiempo de ejecución** (sin ubicación, contactos, micrófono ni acceso amplio al almacenamiento).

## 2. Sincronización en la nube y autenticación opcionales (Pro)
Si decide iniciar sesión con Google opcionalmente en los Ajustes para habilitar la copia de seguridad entre dispositivos:
- La autenticación se gestiona mediante Google Credential Manager y Firebase Authentication (inquilino de Identity Platform `hydroloop-kpk3z`).
- Las copias de seguridad de sus trabajos hidrónicos y preferencias se almacenan estrictamente bajo su ruta de usuario privada en Cloud Firestore (base de datos `hydroloop`) y nunca se comparten con terceros ni se utilizan con fines publicitarios.
- Puede cerrar sesión o eliminar sus datos sincronizados en cualquier momento desde los Ajustes.

## 3. Asistente opcional de IA de foto a equilibrado (Pro)
Cuando selecciona explícitamente una foto de un colector o plano mediante el selector de fotos de Android para la extracción de zonas por IA, la imagen seleccionada y el contexto del mensaje se transmiten mediante TLS a Firebase AI Logic (`gemini-2.5-flash`) exclusivamente para generar sus recomendaciones de zonas radiantes.

## 4. Suscripciones y pagos
Las suscripciones dentro de la aplicación y los desbloqueos vitalicios se procesan de forma segura mediante Google Play Billing. Northfield Software LTD no recopila ni almacena información de tarjetas de crédito o cuentas bancarias.

## 5. Contacto
Preguntas o solicitudes de eliminación de datos: **support@northfieldsoftware.co.uk**
