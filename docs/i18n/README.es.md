# HydroLoop — Divisor de circuitos de suelo radiante y equilibrador de colectores

**HydroLoop** (`com.northfield.hydroloop`) es una herramienta de ingeniería comercial para Android que funciona 100% sin conexión, diseñada para técnicos de HVAC hidrónico, instaladores de suelo radiante y estimadores mecánicos.

## Características principales
- **Lienzo interactivo de tubos PEX en serpentina**: Controles en directo de espaciado de `6"`, `9"` y `12"` con circuitos divididos por colores automáticamente limitados a `250–300 ft` para PEX con barrera de O2 de `1/2"` y `5/8"`.
- **Motor hidrónico de losas y glicol**: Calcula la capacidad del suelo en BTU/hr·ft² en construcciones sobre losa, capa fina y viguetas, valores R de revestimientos, GPM requerido (`BTU / (500 × ΔT × factorGlycol)`), pérdida de carga Hazen-Williams y vueltas de las válvulas de equilibrado del colector.
- **Diales de equilibrado con flujómetro en colector**: Panel visual de marcación de equilibrado puerto por puerto con objetivos de calibración de un cuarto de vuelta.
- **Widget de pantalla de inicio Glance**: Tabla de equilibrado de sala de calderas en directo (`Puerto N.º → GPM objetivo → Vueltas de válvula`) directamente en la pantalla de inicio de Android.
- **Exportación instantánea de lista de corte**: CSV sin conexión (protegido contra inyección de fórmulas), compartición de lista de corte en texto plano y exportación Pro en PDF con marca de programas de bombas y circuitos.
- **HydroLoop Pro**: Biblioteca de trabajos multi-edificio, preajustes de mezclas de glicol, matriz de comparación de costes de espaciado, analizador de fotos de colectores/planos de Firebase AI Logic (`gemini-2.5-flash`) y copia de seguridad opcional en Firestore + Firebase Auth vinculada al inquilino.

## Garantía de privacidad
| Categoría de datos | Modo gratuito sin conexión | Sincronización cloud e IA Pro opcionales |
|---|---|---|
| Proyectos de zonas y colectores | Almacenados localmente en Room + DataStore | Firestore cifrado y vinculado al usuario (`hydroloop`) al iniciar sesión |
| Anuncios y rastreadores | Sin anuncios, sin SDK de publicidad de terceros | Sin anuncios, sin SDK de publicidad de terceros |
| Permisos | Cero permisos sensibles en tiempo de ejecución | Selector de fotos de Android (sin necesidad de permiso de almacenamiento) |

## Compilar desde el código fuente
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleDebug
```
