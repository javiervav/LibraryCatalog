# ADR-042: Selector de la imagen de la tarjeta de socio
- Status: Accepted
- Date: 2026-12-11
- Depends on: ADR-002, ADR-003, ADR-004, ADR-012, ADR-013, ADR-015, ADR-041

## Context
El diseño aprobado ([screens/tarjeta-de-socio.md](../../design/screens/tarjeta-de-socio.md),
sección 6) pide abrir "el **selector de archivos del sistema** (permite navegar por
carpetas, como pidió el usuario), filtrado a imágenes". Palabras del usuario en la petición
original: "un botón o algo para navegar en los directorios del dispositivo y adjuntar una
imagen. Esa imagen será una captura de pantalla que haya hecho el usuario previamente".
Si la persona cancela el selector, "no pasa nada y se queda donde estaba". El selector se
abre desde cuatro sitios: "Elegir una imagen" (vacío), "+" (barra superior), "Cambiar imagen"
(Nueva tarjeta) y "Elegir otra imagen" (estado 5 y error de Nueva tarjeta).

Restricciones: minSdk 26 y targetSdk 37 (ADR-002); la navegación son callbacks y el
ViewModel no conoce Android (ADR-004, ADR-015); tests unitarios solamente (ADR-012; los de
UI son una fase posterior).

Hechos del código (2026-12-11): `:presentation` no declara `androidx.activity:activity-compose`
(sí `:app`, versión 1.13.0 en el catálogo, entrada `androidx-activity-compose`).
`rememberLauncherForActivityResult` está en ese artefacto. No se ha comprobado si llega a
`:presentation` como transitiva.

### Hechos verificados (2026-12-11)
- **`ActivityResultContracts.OpenDocument`** (`androidx.activity:activity`, desde 1.2.0):
  `ActivityResultContract<Array<String>, Uri?>`; "The input is the mime types to filter by,
  e.g. `image/*`". Devuelve `null` si se cancela.
- **SAF** (guía oficial): "Because the user is involved in selecting the files or directories
  that your app can access, this mechanism doesn't require any system permissions"; desde
  Android 4.4 (API 19); "The user sees a system picker, allowing them to browse a documents
  provider"; el permiso sobre el URI dura hasta reiniciar el dispositivo. La misma página
  añade: "To support media file access on devices that run Android 9 (API level 28) or lower,
  declare the `READ_EXTERNAL_STORAGE` permission and set the `maxSdkVersion` to `28`"; se
  interpreta como referida al acceso a medios fuera de SAF (`MediaStore`), no a
  `ACTION_OPEN_DOCUMENT` (interpretación, no verificada).
- **Selector de fotos** (`PickVisualMedia`, guía oficial): "presents the user with their media
  library, sorted by date from newest to oldest"; disponible en Android 11+ con
  actualizaciones del sistema de Google y por retroadaptación vía Google Play services en
  Android 4.4 a 10 (requiere un `<service>` en el manifiesto); si no está disponible, la
  librería usa `ACTION_OPEN_DOCUMENT`. Permiso "until the device is restarted or until your
  app stops".

### No verificado
- Si `activity-compose` llega a `:presentation` como transitiva (lo comprueba el developer;
  la propuesta la declara igualmente, ver Consecuencias).
- Cómo se ve DocumentsUI en el móvil del usuario (algunos fabricantes muestran primero
  "Recientes" o "Imágenes"); en todos los casos permite navegar por carpetas.

## Options considered

### Option A - Selector de archivos del sistema: `OpenDocument(arrayOf("image/*"))` (SAF)
- Pros: es lo que pide el diseño aprobado (carpetas, filtrado a imágenes); sin permisos;
  funciona igual en todas las versiones desde minSdk; contrato oficial de AndroidX.
- Contras: menos visual que el selector de fotos (lista o cuadrícula de archivos, no la
  galería por fechas).

### Option B - Selector de fotos: `PickVisualMedia(ImageOnly)`
- Pros: recomendado por Google para fotos; cómodo para encontrar una captura reciente.
- Contras: **no navega por carpetas** (biblioteca por fechas y álbumes), contra el diseño
  aprobado; en Android 8 a 10 depende de la retroadaptación de Google Play services o cae
  en `ACTION_OPEN_DOCUMENT` (dos comportamientos distintos según el móvil).

### Option C - `GetContent("image/*")`
- Pros: también sin permisos.
- Contras: puede mostrar un selector de aplicaciones (galería, Fotos, Archivos) en lugar del
  selector de archivos, así que el comportamiento depende de lo instalado.

## Cómo se invoca y cómo se prueba (con la opción A)
- En la pantalla (composable con estado), un
  `rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument())` por propósito
  (añadir y sustituir), y `launcher.launch(arrayOf("image/*"))` en el clic. El registro
  sobrevive a la rotación y a la recreación de la actividad (el resultado llega al
  `launcher` registrado de nuevo).
- El resultado `Uri?` se convierte a `String` (`uri.toString()`) en el composable: `null`
  no hace nada; un URI va al callback de navegación (`onImagePicked`, que abre "Nueva
  tarjeta") o a un `UIEvent` (`ReplaceImage`). Ni el ViewModel ni `:domain` conocen `Uri`.
- No se llama a `takePersistableUriPermission`: la imagen se copia en cuanto se elige
  (ADR-041). Tras el cierre del proceso con "Nueva tarjeta" abierta, se vuelve a leer el URI
  guardado en la clave de navegación; si el permiso se hubiera perdido, se ve el error de
  "Nueva tarjeta" con "Elegir otra imagen".
- **Tests:** el lanzador no tiene test unitario (UI). Todo lo que hay detrás del URI sí: el
  ViewModel recibe el URI como `String` y se prueba con el repositorio *fake*; la preparación
  de la imagen se prueba en `:data` (ADR-043).

## Recomendación del architect
**Opción A.** Es la única que cumple el diseño aprobado tal cual, sin permisos y con el mismo
comportamiento en todas las versiones. La incertidumbre es de experiencia, no técnica: si en
el móvil el selector de archivos resulta incómodo para encontrar una captura, la opción B es
un cambio de una línea por lanzador (y un cambio de diseño).

## Decision
Opción A (Accepted, 2026-12-11). Palabras del usuario, transmitidas literalmente por la
sesión principal: "Recomendadas." y "Voy a salir y no voy a estar en media hora, desarrolla
todo para que pueda probar a la vuelta, no quiero que haya bloqueos".

`ActivityResultContracts.OpenDocument` con `arrayOf("image/*")`, lanzado con
`rememberLauncherForActivityResult` en la pantalla (un lanzador por propósito); el URI pasa
como `String`; sin `takePersistableUriPermission` ni permisos de almacenamiento.
`:presentation` declara `implementation(libs.androidx.activity.compose)` (entrada existente
del catálogo, 1.13.0). Motivo: el usuario pidió navegar por los directorios del dispositivo,
y es la única opción que lo permite sin permisos.

## Consequences
- **Dependencia en un módulo más:** `:presentation` declara
  `implementation(libs.androidx.activity.compose)` (la misma entrada del catálogo que ya usa
  `:app`, 1.13.0). No es una versión ni una librería nueva, pero sí una dependencia nueva de
  un módulo.
- **Manifiesto:** sin permisos ni `<service>` nuevos.
- **Documentos al aceptar:** `modules.md` (dependencias de `:presentation`),
  `conventions.md` (Tarjeta de socio), `navigation.md` (6b), `ui-models.md` (5d, 5e).
- **Developer:** pasos M10 y M12 de `ui-models.md`, 7.7.

## Sources
| Fuente | Dato verificado | Fecha de consulta |
|--------|-----------------|-------------------|
| https://developer.android.com/reference/kotlin/androidx/activity/result/contract/ActivityResultContracts.OpenDocument | Firma, entrada de tipos MIME (`image/*`), resultado `Uri?`, desde 1.2.0 | 2026-12-11 |
| https://developer.android.com/training/data-storage/shared/documents-files | Sin permisos; API 19+; selector del sistema para navegar por el proveedor; duración del permiso; nota sobre `READ_EXTERNAL_STORAGE` en API ≤ 28 | 2026-12-11 |
| https://developer.android.com/training/data-storage/shared/photo-picker | Biblioteca por fechas; disponibilidad, retroadaptación y caída a `ACTION_OPEN_DOCUMENT`; duración del permiso | 2026-12-11 |
| Repositorio: `presentation/build.gradle.kts`, `gradle/libs.versions.toml` | `:presentation` sin `activity-compose`; catálogo con `activityCompose = "1.13.0"` | 2026-12-11 |
