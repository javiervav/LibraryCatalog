# ADR-043: Preparar y mostrar la imagen de la tarjeta de socio
- Status: Accepted
- Date: 2026-12-11
- Depends on: ADR-003, ADR-004, ADR-008, ADR-010, ADR-011, ADR-012, ADR-013, ADR-022, ADR-034, ADR-041, ADR-042

## Context
Con ADR-041 la app guarda su propia copia de la imagen elegida. Falta decidir:
1. **Dónde vive el código que lee el URI y decodifica la imagen**, que necesita `android.*`
   (`ContentResolver`, `Uri`, `BitmapFactory`, `Bitmap`), cuando `:data` no puede importar
   `android.*` salvo lo que autorice un ADR (ADR-010) y `:domain` es JVM puro.
2. **Reducción de imágenes enormes**, formato de salida y límites. Diseño aprobado, sección
   6.7: "Imagen enorme: no se rechaza por tamaño por sí solo; si hace falta, la app la reduce
   sin que la persona lo note. El límite de reducción (que no destroce la legibilidad del
   código) y el de rechazo los fija el architect". Sección 6.6: "La imagen no se puede leer
   (no es una imagen, está dañada o es demasiado grande)" → un único mensaje.
3. **Cómo se muestra** (pregunta 3 del designer: ¿hace falta una librería?). La imagen se ve
   entera, sin recortar ni deformar, con esqueleto mientras carga (estado 6) y el estado 5 si
   no se puede abrir; en la vista ampliada, zoom hasta 4×.

Una captura de pantalla debe seguir leyéndose como código de barras o QR: no se degrada con
compresión con pérdida.

### Hechos verificados (2026-12-11)
- **Guía oficial "Load large bitmaps efficiently":** `inJustDecodeBounds = true` lee
  `outWidth`, `outHeight` y `outMimeType` sin reservar memoria; `inSampleSize` en potencias de
  2 ("the decoder uses a final value by rounding down to the nearest power of two"); "check
  the dimensions of a bitmap before decoding it". La misma guía recomienda `ImageDecoder` en
  Android 9+ y `BitmapFactory` en 8.1 o anterior, y abre con: "To load UI images, use an
  image-loading library such as Coil or Glide instead of manual bitmap decoding".
- **`Bitmap.CompressFormat`:** "PNG is lossless, so `quality` is ignored"; `WEBP` está
  obsoleto desde la API 30 "in favor of the more explicit `CompressFormat.WEBP_LOSSY` and
  `CompressFormat.WEBP_LOSSLESS`" (la página no muestra el nivel de API de estos dos; se
  deduce que son de la API 30); `JPEG` y `WEBP_LOSSY` son con pérdida.
- **Código de `:data`:** solo hay un calificador de dispatcher (`@DefaultDispatcher`, para el
  parseo).

### No verificado
- Que `BitmapFactory` ignore la orientación EXIF (se asume que sí; las capturas de pantalla
  no la llevan, las fotos de cámara sí pueden).
- Límite de tamaño de un `Bitmap` al dibujarlo (se cita en la comunidad un máximo de unos
  100 MB por `Canvas`); los límites de abajo lo dejan en un máximo de 64 MB.
- Tamaño típico de una captura en PNG (se asume 1 a 3 MB).

## Options considered

### Punto 1 - Dónde vive la lectura y la decodificación

#### Option A - En `:data`, aislado en una sola clase, con excepción a ADR-010 (recomendada)
`MemberCardImagePreparer` (interfaz `internal`) con una implementación Android
(`AndroidMemberCardImagePreparer`) en `data.datasource.local`: abre el URI con
`ContentResolver`, copia los bytes, decodifica con `BitmapFactory` y, si hace falta, escribe
un PNG reducido. Es la **única** clase de `:data` con esos `android.*`. El cálculo de la
reducción es una función pura con test; el repositorio se prueba con un *fake* del
preparador.
- Pros: el ViewModel solo recibe casos de uso y un `String` (ADR-003, ADR-004); errores como
  `Outcome` en el repositorio (ADR-011); la parte frágil y no probable en la JVM queda en un
  fichero pequeño y señalado.
- Contras: amplía la excepción de ADR-010 (la vigila el reviewer); esa clase no tiene test
  unitario (como el DAO, ADR-034).

#### Option B - En `:presentation` (el composable o el ViewModel decodifica y pasa bytes)
- Contras: el ViewModel con `android.graphics` no se prueba en la JVM; o bien la lógica de
  preparación queda en la UI; pasar `ByteArray` de varios MB por casos de uso y estado.

#### Option C - En `:app`, aportada a `:data` como `AppInfo`
- Contras: `:app` no contiene lógica (conventions.md); es lógica de datos, no un dato de
  plataforma.

### Punto 2 - Reducción, formato y límites

#### Option A - Copia tal cual si cabe; PNG reducido por potencias de 2 si no (recomendada)
1. Copiar los bytes del URI a un fichero pendiente propio (una sola lectura del URI).
2. Leer las dimensiones de la copia (`inJustDecodeBounds`). Si no hay dimensiones válidas →
   `ImageUnreadable`.
3. Calcular `inSampleSize` = la menor potencia de 2 que deja **el lado largo ≤ 4096 px** y
   **el total ≤ 16.777.216 px** (4096²). Con 1, la imagen no se toca.
4. Decodificar con ese `inSampleSize` (también con 1, para validar que no está dañada). Si
   devuelve `null` → `ImageUnreadable`.
5. Si `inSampleSize == 1`: la copia del paso 1 **es** la imagen guardada (mismos bytes que el
   original, sin recomprimir). Si es mayor: se escribe el `Bitmap` reducido como **PNG** y se
   borra la copia.
- **Rechazo:** solo si no se puede leer o decodificar (no es imagen, dañada, URI ilegible,
  sin permiso). Nunca por tamaño: una imagen gigante se reduce.
- **Por qué esos límites:** ninguna captura de un móvil actual llega a 4096 px de lado
  (supuesto: las mayores rondan 3200 px), así que **una captura nunca se reduce ni se
  recomprime**; una foto de 12 MP (4000 × 3000) tampoco; una de 50 MP se reduce a la mitad por
  lado (4080 × 3060), que sigue sobrada para un código. El peor caso en memoria es de 64 MB
  (4096² × 4 bytes).
- **Por qué PNG:** sin pérdida (no añade artefactos alrededor de las barras); disponible en
  todas las versiones (WebP sin pérdida exige API 30 y minSdk es 26). Coste: una foto
  reducida en PNG puede pesar más de 10 MB (supuesto); es un caso raro.
- Valores en constantes `internal` de `:data` (`MAX_LONG_SIDE_PX`, `MAX_PIXELS`), fáciles de
  ajustar.

#### Option B - Recodificar siempre a PNG
- Pros: un solo formato guardado.
- Contras: una foto JPEG sin reducir pasaría de unos 3 MB a más de 15 MB; trabajo inútil con
  las capturas, que ya son PNG.

#### Option C - JPEG o WebP con pérdida
- Contras: artefactos de compresión junto a las barras y los módulos del QR; contra el
  requisito de no degradar.

#### Option D - `ImageDecoder` en Android 9+ y `BitmapFactory` en 8.x
- Pros: lo que recomienda la guía para 9+; tamaño exacto en lugar de potencias de 2.
- Contras: dos caminos de código para el mismo resultado práctico (las capturas no se
  reducen); no aporta nada visible en este caso.

### Punto 3 - Cómo se muestra (¿librería?)

#### Option A - Sin librería: decodificar en un composable propio (recomendada)
Un composable de `:presentation` recibe la ruta del fichero (`imagePath`, `String`), la
decodifica fuera del hilo principal (`produceState` + `withContext(Dispatchers.IO)` +
`BitmapFactory.decodeFile`) y pinta `Image(bitmap = ….asImageBitmap(), contentScale =
ContentScale.Fit)`. Mientras decodifica, esqueleto (estado 6); si devuelve `null`, el estado 5.
El zoom de la vista ampliada usa los gestos de Compose Foundation (`transformable` o
`detectTransformGestures`), sin librería.
- Pros: ninguna dependencia; como mucho 5 imágenes locales, sin red ni caché que gestionar;
  la imagen guardada ya está acotada (punto 2).
- Contras: el estado de carga de la imagen vive en el composable (estado de elemento de UI,
  como haría una librería), no en el `UIState`; `Dispatchers.IO` fijo en el composable (no se
  puede inyectar en un composable; no tiene test unitario).

#### Option B - Coil 3 (o Glide)
- Pros: lo que recomienda la guía oficial para imágenes de UI; caché, reducción al tamaño
  del hueco, ciclo de vida.
- Contras: **dependencia de terceros nueva** (ADR-013 solo la admite si hace falta para un
  caso real); para 5 ficheros locales no aporta nada que no dé la opción A; Glide no está
  pensado para Compose.
- Si el usuario la quisiera, sería una decisión Important (dependencia nueva) con su propio
  ADR.

## Recomendación del architect
**Punto 1: A. Punto 2: A. Punto 3: A.** La incertidumbre está en el punto 2: los límites
(4096 px y 16,7 MP) son del architect, no un requisito ni un dato medido; su objetivo es que
una captura no se toque nunca. Se comprueban en el dispositivo (paso M12) con una captura
real y con una foto grande, mirando que el código siga siendo legible en la vista ampliada.

## Decision
Opción A en los tres puntos (Accepted, 2026-12-11). Palabras del usuario, transmitidas
literalmente por la sesión principal: "Recomendadas." y "Voy a salir y no voy a estar en
media hora, desarrolla todo para que pueda probar a la vuelta, no quiero que haya
bloqueos".

1. `MemberCardImagePreparer` en `:data`, con `AndroidMemberCardImagePreparer` como única
   clase de `:data` que importa `android.content.ContentResolver`, `android.net.Uri`,
   `android.graphics.Bitmap` y `android.graphics.BitmapFactory` (excepción acotada a
   ADR-010).
2. Copia tal cual si cabe en 4096 px de lado largo y 16 777 216 px; si no, reducción con
   `inSampleSize` (potencia de 2) y PNG. Solo se rechaza lo ilegible.
3. Sin librería de imágenes: la UI decodifica la ruta con `BitmapFactory.decodeFile` en
   `Dispatchers.IO`; zoom con Compose Foundation.

Motivo: preserva la legibilidad del código de barras y no añade dependencias (ADR-013).

## Consequences
- **Excepción a ADR-010 (amplía la de ADR-034 y ADR-041):** en `:data` se permiten
  `android.content.ContentResolver`, `android.net.Uri`, `android.graphics.Bitmap` y
  `android.graphics.BitmapFactory` **solo** en `AndroidMemberCardImagePreparer`
  (`data.datasource.local`); el `ContentResolver` lo aporta un `@Provides` con
  `@ApplicationContext` (el `Context` solo en ese `@Provides`). Lo comprueba el reviewer.
- **Dispatcher:** nuevo calificador `@IoDispatcher` (`Dispatchers.IO`) en `data.di`, para el
  preparador y el almacén de ficheros (ADR-008: dispatchers inyectados).
- **Errores:** `UnreadableImageException` `internal` en `:data` para todo fallo de lectura o
  decodificación del origen (incluidos `FileNotFoundException` y `SecurityException` al abrir
  el URI); `IOException` al escribir la copia propia es `StorageFailed`. El repositorio los
  convierte a `MemberCardError` (ADR-011: tipos concretos, `CancellationException` relanzada).
- **Sin dependencias nuevas.** Ninguna librería de imágenes; añadir Coil o Glide exigiría un
  ADR.
- **Limitación aceptada:** una foto de cámara con orientación EXIF puede verse girada (no
  verificado); el caso de uso es una captura de pantalla.
- **Memoria:** una imagen de hasta 64 MB al mostrarla (solo fotos grandes; una captura de
  1080 × 2400 ocupa unos 10 MB).
- **Documentos al aceptar:** `contracts.md` (4c), `conventions.md` (Tarjeta de socio,
  lista del reviewer), `modules.md`; la línea de estado de ADR-010 cita también este ADR.
- **Developer:** pasos M3 (preparador) y M10 (composable de la imagen) de `ui-models.md`, 7.7.

## Sources
| Fuente | Dato verificado | Fecha de consulta |
|--------|-----------------|-------------------|
| https://developer.android.com/topic/performance/graphics/load-bitmap | `inJustDecodeBounds`; `inSampleSize` en potencias de 2; comprobar dimensiones antes de decodificar; `ImageDecoder` en 9+, `BitmapFactory` en 8.1 o anterior; recomendación de Coil o Glide para imágenes de UI | 2026-12-11 |
| https://developer.android.com/reference/android/graphics/Bitmap.CompressFormat | PNG sin pérdida (ignora `quality`); `WEBP` obsoleto desde la API 30 a favor de `WEBP_LOSSY` y `WEBP_LOSSLESS` (su nivel de API, deducido) | 2026-12-11 |
| Repositorio: `data/.../di/DataModule.kt`, `data/.../di/DefaultDispatcher.kt` | Un solo calificador de dispatcher | 2026-12-11 |
