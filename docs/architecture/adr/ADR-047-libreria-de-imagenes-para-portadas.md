# ADR-047: Librería de imágenes para las portadas
- Status: Accepted (opción A, Coil 3.6.3, con la condición de versiones de la Decisión; artefacto Coil de `:app` sustituido en parte por ADR-049)
- Date: 2026-12-17
- Depends on: ADR-003, ADR-005, ADR-006, ADR-008, ADR-010, ADR-013, ADR-016, ADR-022, ADR-043, ADR-046

## Context
ADR-046 (Accepted, 2026-12-17) decide mostrar portadas de `static.cegal.es` por ISBN en la
lista de resultados (20 filas por página, scroll infinito) y en la ficha. Falta decidir
**con qué se descargan, decodifican y pintan** esas imágenes en Compose. Es una decisión
Important: la opción recomendada añade una dependencia de terceros (CLAUDE.md, ADR-013).

Restricciones ya aceptadas:
- ADR-013: una librería de terceros solo si resuelve un caso real y es estándar de facto
  (la cita la documentación oficial) o no hay alternativa oficial; mantenimiento reciente;
  licencia permisiva en lo que llega a la app.
- ADR-043: para la tarjeta de socio se eligió **sin librería** (5 ficheros locales, sin red
  ni caché); añadir Coil "exigiría un ADR". Este es ese ADR, para otro caso.
- ADR-003/ADR-005/ADR-010: OkHttp vive solo en `:data`; `:data` no importa `android.*` ni
  `androidx.*` salvo excepción acotada en un ADR; `:presentation` depende solo de `:domain`.
- ADR-022: ningún tipo de `:domain` en `UIState`, `UIModel` ni callbacks.
- Base: Kotlin 2.4.21, AGP 9.3.3, compileSdk 37.1, minSdk 26, Compose BOM 2026.12.00
  (Compose UI 1.13.1), OkHttp 5.5.1 (`libs.versions.toml`, verificado 2026-12-17).

Qué tiene que resolver el cargador (caso real): una lista que se desplaza con hasta unas
6 filas visibles con imagen, cada una con una petición de red cancelable si la fila sale de
pantalla; GIF de 22-87 KB y unos 270×360 px; reducción al tamaño del hueco; caché en
memoria para no decodificar de nuevo al volver a una fila; caché HTTP (ADR-048); estado de
carga, éxito y "sin portada" para el relleno del designer.

### Hechos verificados (2026-12-17)
- **Coil 3.7.0** (2026-12-08) y **3.6.3** (2026-09-18), GitHub releases. Licencia Apache 2.0
  (`coil-network-okhttp-android-3.7.0.pom`).
- **Coil 3.7.0** sube minSdk a 24, compileSdk a 37.1, Kotlin a 2.5.0 con "minimum Kotlin
  language version 2.3", Compose Multiplatform 1.13.0 y OkHttp a 4.12.1 (CHANGELOG). Su
  `coil-compose-core-android` depende de `kotlin-stdlib` **2.5.0**,
  `org.jetbrains.compose.foundation:foundation-android` 1.13.0 y
  `accompanist-drawablepainter` 0.37.3 (POM).
- **Coil 3.6.3**: `coil-compose-core-android` depende de `kotlin-stdlib` **2.4.10**,
  `foundation-android` 1.12.0 y `accompanist-drawablepainter` 0.37.3 (POM).
- **Red en Coil 3:** no carga imágenes de red sin un artefacto de red; con
  `coil-network-okhttp` se le puede pasar un `OkHttpClient` propio (`callFactory`). **Por
  defecto Coil 3 no respeta `Cache-Control`** y guarda siempre en su caché en disco; para
  respetarlo existe `coil-network-cache-control` (3.7.0) (documentación "Network images").
- **GIF sin `coil-gif`:** la documentación dice "GIFs are not supported by default" (se
  refiere a la animación). En el código de 3.7.0, `BitmapFactoryDecoder.Factory` (siempre
  registrado) y `StaticImageDecoder.Factory` (API 29+, con ciertas opciones) **no filtran por
  tipo MIME**: un GIF se decodifica como imagen estática. Que se pinte el primer fotograma
  es inferencia del comportamiento de `BitmapFactory`/`ImageDecoder`; se comprueba en el
  dispositivo. Las portadas de CEGAL se suponen no animadas (6.9.6).
- **Guía oficial de Android:** para imágenes de Internet en Compose remite a librerías de
  terceros y cita Coil y Glide; la guía de bitmaps grandes recomienda "an image-loading
  library such as Coil or Glide" para imágenes de UI (ADR-043, ADR-046).

### No verificado
- Si `kotlin-stdlib` 2.5.0 (transitiva de Coil 3.7.0) con el compilador 2.4.21 da avisos o
  errores en el build o en `./gradlew lint` (que trata los avisos como errores, ADR-020).
  Una charla no oficial habla de compatibilidad "n+1" del compilador; no hay fuente oficial
  consultada.
- Que `coil-network-okhttp` (compilado contra OkHttp 4.12.1) funcione con OkHttp 5.5.1, que
  ganará la resolución de Gradle. OkHttp 5 declara compatibilidad binaria con 4.x (dato
  conocido, no consultado en esta sesión).
- Qué versión de AndroidX Compose arrastra `org.jetbrains.compose.foundation` 1.12.0/1.13.0
  frente a la BOM 2026.12.00.
- Si `coil-network-okhttp` usa llamadas asíncronas de OkHttp (afecta al límite de
  concurrencia, ADR-048).
- Forma documentada de registrar un `ImageLoader` único (`SingletonImageLoader.Factory` en
  la `Application`): conocida, no consultada en esta sesión.

## Options considered

### Option A - Coil 3 (`coil-compose` + `coil-network-okhttp`), cargador creado en `:data`
- `:presentation`: `coil-compose`; un único composable `common/CoverImage.kt` con
  `AsyncImage`/`SubcomposeAsyncImage` (carga, éxito, relleno). Ninguna otra pantalla lo usa
  por ahora.
- `:data`: `coil-core` y `coil-network-okhttp`; un `@Provides @Singleton` crea el
  `ImageLoader` con su **propio** `OkHttpClient` de imágenes (ADR-048), con la caché en
  memoria de Coil y la caché HTTP según ADR-048. La URL de CEGAL se construye en `:data`
  (un `Mapper` de Coil desde la clave de portada), así que ni `:domain` ni `:presentation`
  conocen el host.
- `:app`: `LibraryCatalogApplication` implementa `SingletonImageLoader.Factory` y devuelve
  el `ImageLoader` inyectado. Es conexión, no lógica.
- **Clave de portada** (sub-punto): un tipo público mínimo en `:domain`
  (`CoverImageKey(isbn13)`, sin sufijo `Model`) que solo usa `common/CoverImage.kt` y el
  `Mapper` de `:data`; el `UIModel` lleva el ISBN como `String` (ADR-022 se cumple: el tipo
  de `:domain` no está en `UIState`, `UIModel` ni callbacks). Alternativa: que `:data` ponga
  ya la URL en el modelo de dominio (`coverUrl`), más simple pero con la URL del tercero
  viajando por `:domain` y `:presentation`.
- Pros:
  - Cancelación al salir la fila de la composición, reducción al tamaño del hueco, caché en
    memoria, deduplicación de peticiones iguales y estados de carga, todo probado por una
    librería muy usada; la guía oficial la cita (estándar de facto, ADR-013).
  - Muy poco código propio y casi nada sin test en la JVM (solo el composable).
  - La política de red queda en `:data`, en el cliente de imágenes (ADR-048).
- Contras:
  - **Dependencia de terceros nueva** (y transitivas: `accompanist-drawablepainter`, la
    `foundation` de JetBrains, Okio).
  - Amplía la excepción de ADR-010: `coil3.*` en `:data` y `android.content.Context` en el
    `@Provides` del `ImageLoader`. `:app` y `:presentation` ganan una dependencia.
  - Versión: 3.7.0 trae `kotlin-stdlib` 2.5.0, más nueva que el compilador 2.4.21 (riesgo no
    verificado); 3.6.3 trae 2.4.10 (sin ese riesgo) pero es tres meses más antigua.
  - Por defecto ignora `Cache-Control`: hay que configurarlo (ADR-048).
- Impacto: ADR-048 se escribe sobre `ImageLoader` + `OkHttpClient` de imágenes;
  `conventions.md` cambia la regla "sin librería de imágenes" de la tarjeta de socio solo
  para portadas (la tarjeta sigue con `StoredImage`, ADR-043 no cambia).

### Option B - Solución propia mínima (OkHttp + `BitmapFactory` + Compose)
- `:data`: fuente remota de portadas con un `OkHttpClient` propio y `Cache` de OkHttp
  (respeta `Cache-Control` sin configurar nada), detección del relleno y bytes del GIF;
  repositorio y caso de uso en `:domain` (`getCoverImage(isbn13)`).
- `:presentation`: algo tiene que llamar al caso de uso desde cada fila. O bien (B1) eventos
  por fila al ViewModel de la pantalla y un estado de portada por fila en el `UIState`
  (los bytes o el `Bitmap` no pueden ir en el estado: habría que guardarlos en un fichero o
  en una caché aparte), o bien (B2) un cargador propio fuera del MVI, aportado por un
  `CompositionLocal` desde un punto de entrada de Hilt, con caché LRU de `ImageBitmap`,
  límite de concurrencia, decodificación con `inSampleSize` en `Dispatchers.IO` y
  cancelación con `produceState`.
- Pros: ninguna dependencia nueva; un solo formato y un solo host; reutiliza el patrón de
  `StoredImage` (ADR-043); la caché HTTP de OkHttp ya respeta los 180 días.
- Contras:
  - Reimplementa en pequeño lo que da Coil (caché en memoria, cancelación, deduplicación,
    reducción), con la parte de Android sin test unitario; más código para el developer y
    el reviewer.
  - B1 mete en el MVI un estado por fila y eventos de visibilidad (más mutaciones y
    recomposiciones de la lista); B2 rompe "todo pasa por el ViewModel" de ADR-004 para un
    elemento de UI (como hace ADR-043 con `StoredImage`, pero con red).
  - La guía oficial desaconseja decodificar a mano para imágenes de UI.
- Impacto: excepción de ADR-010 parecida a la de ADR-043 (o decodificación en
  `:presentation`); contratos nuevos en `:domain`; ADR-048 sobre OkHttp directamente.

### Option C - Glide
- Citada también por la guía oficial. Su integración con Compose y su mantenimiento no se
  han verificado en esta sesión; ADR-043 la consideró "no pensada para Compose" (sin fuente
  en esa sesión). Se incluye solo para completar; no se recomienda.

## Recomendación del architect
**Opción A, Coil 3, con la versión 3.6.3** (`coil-compose` y `coil-network-okhttp`), el
`ImageLoader` en `:data` y la clave `CoverImageKey` en `:domain`.
- Por qué Coil: el caso real (lista con red y desplazamiento) es justo el que ADR-043 dejó
  fuera; la guía oficial lo recomienda; la opción B cuesta bastante más código no probado.
- Por qué 3.6.3 y no 3.7.0: evita que la app compile contra una `kotlin-stdlib` más nueva
  que el compilador (2.5.0 frente a 2.4.21). Subir a 3.7.x quedaría para cuando el proyecto
  suba de Kotlin (ADR nuevo, ADR-016). Si el usuario prefiere 3.7.0, el primer paso del
  bloque comprobaría que `./gradlew` y `./gradlew lint` siguen sin avisos.
- Incertidumbre: compatibilidad real de `coil-network-okhttp` con OkHttp 5.5.1 y de la
  `foundation` de JetBrains con la BOM (se comprueba en el paso de dependencias, que se
  detiene y lo anota en `docs/open-questions.md` si falla); que el GIF se pinte bien sin
  `coil-gif` (verificado en el código que no se rechaza; falta verlo en el dispositivo).

## Decision
Aceptada el 2026-12-17. Palabras del usuario, transmitidas literalmente por la sesión
principal: "1. Usa la librería recomendada. Si por cualquier motivo no encajan las versiones,
propón otras librerías muy conocidas y usadas."

**Opción A, Coil 3, versión 3.6.3:** `io.coil-kt.coil3:coil-compose` en `:presentation`;
`coil-core` y `coil-network-okhttp` en `:data`; `coil-core` en `:app` para
`SingletonImageLoader.Factory`. El `ImageLoader` se crea en `:data` con el `OkHttpClient` de
imágenes; la clave `CoverImageKey(isbn13)` vive en `:domain` y el `UIModel` lleva el ISBN como
`String`. Sin `coil-gif`, sin `coil-svg`; `coil-network-cache-control` solo si ADR-048 lo
elige. Por qué: la recomendación del architect (arriba), elegida por el usuario.

**Condición del usuario (versiones):** si por cualquier motivo Coil 3.6.3 no encaja con la
base del proyecto (OkHttp 5.5.1, Kotlin 2.4.21, la Compose de la BOM 2026.12.00, o
`./gradlew` / `./gradlew lint` con algún aviso o error nuevo):
1. El developer **se detiene en el paso C1** (`ui-models.md`, 7.8), no suprime avisos ni
   cambia versiones por su cuenta, y lo anota en `docs/open-questions.md` con el aviso o error
   exacto.
2. La sesión principal pide al architect alternativas **muy conocidas y usadas** (por
   ejemplo Glide, otra versión de Coil u otra que el architect valore tras verificarla) y las
   presenta al usuario como decisión **Important**.
3. **No se cambia de librería ni de versión sin la decisión del usuario.** Un cambio de
   librería es un ADR nuevo que sustituye a este.

## Consequences
Con la opción A aceptada:
- **Dependencias nuevas** (catálogo `libs.versions.toml`, una versión `coil`):
  `io.coil-kt.coil3:coil-compose` en `:presentation`; `coil-core` (o la que exija el
  `ImageLoader`) y `coil-network-okhttp` en `:data`; `coil-core` en `:app` para
  `SingletonImageLoader.Factory`. Sin `coil-gif`, sin `coil-svg`, sin
  `coil-network-cache-control` salvo que ADR-048 lo elija.
- **Excepción a ADR-010 (amplía la de ADR-034, ADR-041 y ADR-043):** `coil3.*` solo en el
  fichero del `@Provides` del `ImageLoader` y en el `Mapper` de portadas;
  `android.content.Context` solo en ese `@Provides`.
- **`:app`:** `LibraryCatalogApplication` implementa `SingletonImageLoader.Factory`; sigue
  sin lógica ni `@Module` nuevos.
- **`conventions.md`:** la regla "sin librería de imágenes" pasa a decir "solo Coil y solo
  para portadas"; la tarjeta de socio sigue con `StoredImage` (ADR-043 no cambia).
- **Licencias:** Apache 2.0 (Coil, verificado en los POM de 3.7.0 y de 3.6.3; el de
  `coil-network-okhttp` 3.6.3 declara OkHttp 4.12.0 y `kotlin-stdlib` 2.4.10, 2026-12-17). `THIRD_PARTY_NOTICES.md` si la convención de acreditación lo pide para
  librerías (hoy es para iconos y recursos).
- **Developer:** pasos del bloque `feature/covers` (`ui-models.md`, 7.8), solo cuando
  ADR-048 esté Accepted y el diseño Approved (este ADR ya lo está). En C1 aplica la
  condición de versiones de la Decisión.
- La opción B no se adopta.

## Sources
| Fuente | Dato verificado | Fecha de consulta |
|--------|-----------------|-------------------|
| https://github.com/coil-kt/coil/releases | 3.7.0 (2026-12-08), 3.6.3 (2026-09-18), 3.6.2 (2026-09-04) | 2026-12-17 |
| https://raw.githubusercontent.com/coil-kt/coil/3.7.0/CHANGELOG.md | 3.7.0: minSdk 24, compileSdk 37.1, Kotlin 2.5.0 (lenguaje mínimo 2.3), CMP 1.13.0, OkHttp 4.12.1 | 2026-12-17 |
| https://repo1.maven.org/maven2/io/coil-kt/coil3/coil-compose-core-android/3.7.0/coil-compose-core-android-3.7.0.pom | `kotlin-stdlib` 2.5.0, `foundation-android` 1.13.0, `accompanist-drawablepainter` 0.37.3 | 2026-12-17 |
| https://repo1.maven.org/maven2/io/coil-kt/coil3/coil-compose-core-android/3.6.3/coil-compose-core-android-3.6.3.pom | `kotlin-stdlib` 2.4.10, `foundation-android` 1.12.0, `accompanist-drawablepainter` 0.37.3 | 2026-12-17 |
| https://repo1.maven.org/maven2/io/coil-kt/coil3/coil-network-okhttp-android/3.7.0/coil-network-okhttp-android-3.7.0.pom | Apache 2.0; OkHttp 4.12.1 | 2026-12-17 |
| https://repo1.maven.org/maven2/io/coil-kt/coil3/coil-network-okhttp-android/3.6.3/coil-network-okhttp-android-3.6.3.pom | Apache 2.0; OkHttp 4.12.0; `kotlin-stdlib` 2.4.10 | 2026-12-17 |
| https://repo1.maven.org/maven2/io/coil-kt/coil3/coil-network-cache-control-android/maven-metadata.xml | `coil-network-cache-control` 3.7.0 | 2026-12-17 |
| https://coil-kt.github.io/coil/network/ | Red solo con artefacto; `callFactory` propio; no respeta `Cache-Control` por defecto | 2026-12-17 |
| https://coil-kt.github.io/coil/gifs/ | "GIFs are not supported by default" | 2026-12-17 |
| https://raw.githubusercontent.com/coil-kt/coil/3.7.0/coil-core/src/androidMain/kotlin/coil3/decode/BitmapFactoryDecoder.kt, `StaticImageDecoder.kt`, `RealImageLoader.android.kt` | Decodificadores sin filtro de MIME; `BitmapFactoryDecoder` siempre registrado; `StaticImageDecoder` en API 29+ | 2026-12-17 |
| https://developer.android.com/develop/ui/compose/graphics/images/loading y https://developer.android.com/topic/performance/graphics/load-bitmap (vía ADR-046 y ADR-043) | Coil y Glide para imágenes de UI | 2026-12-16 |
| `gradle/libs.versions.toml` | Kotlin 2.4.21, AGP 9.3.3, BOM 2026.12.00, OkHttp 5.5.1 | 2026-12-17 |
| Talk deck "metadata" (speakerdeck.com/martinbonnin), **no oficial** | Compatibilidad hacia delante "n+1" del compilador | 2026-12-17 |
