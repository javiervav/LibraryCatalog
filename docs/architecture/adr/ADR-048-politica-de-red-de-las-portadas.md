# ADR-048: Política de red de las portadas (`static.cegal.es`)
- Status: Accepted (punto 4, "nunca para Favoritos", sustituido en parte por ADR-054, punto 5: Favoritos pide las portadas de sus tarjetas compuestas con la misma regla que la lista; puntos 4 y 9 ampliados por ADR-064: Novedades pide portadas con esa regla y dibuja encima la etiqueta "Nuevo")
- Date: 2026-12-17 (Accepted el 2026-12-17)
- Depends on: ADR-001, ADR-005, ADR-007, ADR-008, ADR-011, ADR-023, ADR-030, ADR-046, ADR-047

## Context
ADR-046 (Accepted) usa `https://static.cegal.es/imagenes/marcadas/{p7}/{k12}.gif` sin
permiso de CEGAL, para uso personal y, como mucho, de un amigo. ADR-001 y ADR-007 regulan
solo el OPAC; las portadas son otro host con otro riesgo: no tiene que bloquear ni molestar
a CEGAL, no debe parecer un intento de eludir nada y, si falla, no debe romper la lista ni
la ficha. Este ADR fija cómo se piden. **Depende de ADR-047** en un punto: quién hace la
caché (Coil u OkHttp); el resto vale con cualquiera de sus opciones.

Hechos (detalle y fuentes en `koha-opac.md`, 6.9):
- HTTPS y HTTP/2; `robots.txt` del host: 404; `cache-control: max-age=15552000` (180 días),
  `last-modified` y `etag` (verificado por la sesión principal, 2026-12-17).
- Sin portada responde **200** con un relleno fijo: 3.963 bytes, md5
  `9d8c20e7b08c5f398d82cbd4f1a55d97`. Su `ETag` **no se ha medido** (6.9.7, punto 2), así que
  aquí no se usa.
- OkHttp limita por defecto a 5 llamadas asíncronas simultáneas por host
  (`maxRequestsPerHost`, código de 5.3.0).
- El parser actual **no** lee el ISBN del hueco (`ADR-046`, Consecuencias).
- Lectura legal del alcance personal en `koha-opac.md`, 6.9.9 (inferencias, no
  asesoramiento legal): no tocar la marca de agua, no evadir protecciones, y la caché en
  disco es la parte más discutible.

## Options considered
Un punto por tema, con la opción recomendada primero.

### Punto 1 - Cliente y host
- **A (recomendada):** un `OkHttpClient` **propio de imágenes**, distinto del del OPAC: sin
  el interceptor `language=es-ES`, sin cookies, sin `Referer` (OkHttp no lo envía),
  `followRedirects(false)`, timeouts por defecto de OkHttp (como ADR-023). Solo se piden
  URL `https://static.cegal.es/imagenes/marcadas/…`; nunca `http`.
- B: el cliente único del OPAC con `newBuilder()`: hereda el interceptor de idioma (habría
  que quitarlo) y mezcla dos políticas en un sitio.
- Impacto: ADR-005/ADR-008 dicen "un único `OkHttpClient` para toda la app": A añade una
  excepción explícita y acotada (un segundo cliente, solo para portadas).

### Punto 2 - User-Agent
- **A (recomendada):** el mismo de ADR-007, `LibraryCatalog/{versionName} (Android {v})`,
  sin contacto: honesto y coherente.
- B: el de OkHttp por defecto. C: imitar un navegador (**descartada**: disfraza la app;
  6.9.9, "no evadir").

### Punto 3 - Cuántas a la vez
- **A (recomendada):** como mucho **4** peticiones simultáneas al host, fijado de forma
  explícita en el cliente de imágenes (`Dispatcher.maxRequestsPerHost = 4`; si la librería
  usa llamadas síncronas, un `Semaphore` equivalente). Con HTTP/2 van por una conexión.
- B: el límite por defecto (5) sin fijarlo. C: 1 a la vez (más lento al abrir una página).

### Punto 4 - Cuándo se piden
- **A (recomendada):** solo para las filas **compuestas** en pantalla y para la ficha
  abierta, como consecuencia de una acción del usuario (buscar, desplazarse, abrir una
  ficha). Al salir una fila de la composición se cancela su petición. Nunca en segundo
  plano, nunca para filas no compuestas, nunca para Favoritos (fuera de alcance), nunca al
  arrancar. Se acepta la precarga por defecto de la `LazyColumn` (una o dos filas de más; no
  verificado cuántas).
- B: desactivar la precarga de la `LazyColumn` (más código, poca ganancia).
- Es la extensión a CEGAL del principio de ADR-001 ("solo a petición del usuario").

### Punto 5 - Caché
- **A (recomendada):** caché en **memoria** de imágenes decodificadas (la de Coil si
  ADR-047 es A) **y en disco** con la caché HTTP de OkHttp en el cliente de imágenes, que
  respeta `cache-control` (180 días) sin configurar nada, con tope de **20 MB** (unas 400
  portadas de 50 KB; cálculo) en `cacheDir/covers/`. Con Coil: caché en disco de Coil
  **desactivada** para no guardar dos veces (Coil 3 ignora `Cache-Control` por defecto,
  ADR-047). Sin `coil-network-cache-control`.
  - **Dónde y cómo se guarda (aclaración, 2026-12-17; la opción no cambia):**
    - **No en una base de datos.** Ni en la de favoritos (ADR-034) ni en `member_cards.db`
      (ADR-041) ni en una nueva. Ningún modelo de dominio ni tabla guarda imágenes.
    - **En disco, como ficheros** de la caché HTTP de OkHttp: cada respuesta (el GIF y sus
      cabeceras) es un fichero en `cacheDir/covers/`, el directorio de caché privado de la
      app en el almacenamiento interno (no lo ven otras apps ni el usuario en sus carpetas).
    - **En memoria (RAM):** las imágenes ya decodificadas que están o han estado en pantalla
      hace poco, en la caché en memoria de Coil, con su tope propio (por defecto, una parte
      de la memoria de la app; el valor exacto no se ha verificado en esta sesión). Se pierde
      al cerrarse el proceso.
  - **Por qué no es un problema con cientos de portadas:** el disco tiene un **tope fijo de
    20 MB** (`Cache(directory, maxSize)`: "a cache of at most maxSize bytes", KDoc de OkHttp,
    verificado). Al llegar al tope, OkHttp **borra solo** las entradas menos usadas para hacer
    sitio (comportamiento LRU de su `DiskLruCache`: conocido, no consultado en esta sesión), así
    que nunca pasa de 20 MB aunque se vean miles. Unas 400 portadas caben (cálculo con 50 KB).
    Además, por estar en `cacheDir`: **Android puede borrar estos ficheros** si al dispositivo
    le falta espacio y se borran al desinstalar la app (guía oficial de almacenamiento,
    verificado); el usuario puede vaciarlos en Ajustes del sistema → la app →
    Almacenamiento → "Borrar caché" sin perder favoritos ni tarjetas, que no están en
    `cacheDir` (ruta de menús habitual en Android, no verificada en esta sesión; varía según
    el fabricante). Si un fichero falta, la
    portada se vuelve a pedir; nunca es un error. Cada entrada caduca también a los 180 días
    (`cache-control`).
  - Pro: repetir una búsqueda o abrir la ficha no vuelve a pedir la imagen: menos peticiones
    a CEGAL y menos veces su IP e ISBN (privacidad).
  - Contra: es la parte jurídicamente más discutible (6.9.9, inferencia 3); ocupa hasta
    20 MB del almacenamiento interno.
- B: solo memoria RAM (nada en disco; se pierde al cerrar la app): más conservadora
  legalmente, más peticiones (cada arranque vuelve a pedir las portadas que se vean).
- C: caché en disco de Coil sin respetar cabeceras: descartada (no sigue lo que pide el
  servidor).
- ADR-007 ("sin caché") sigue rigiendo el cliente del OPAC. La spec excluye la caché de
  búsquedas y fichas, no la de imágenes; el usuario debe recogerlo en la spec.

### Punto 6 - Relleno de CEGAL y respuestas que no son portada
- **A (recomendada):** un interceptor de aplicación del cliente de imágenes trata como
  **"sin portada"** cualquier respuesta que no sea 200 con `Content-Type` `image/*`, cuyo
  cuerpo pase de 1 MB, o que sea el relleno (exactamente 3.963 bytes **y** md5
  `9d8c20e7b08c5f398d82cbd4f1a55d97`, leído con `peekBody`). Primero el tamaño (barato) y
  solo si coincide el hash. Como es interceptor de aplicación, también filtra las respuestas
  servidas desde la caché.
- B: también por `ETag`: solo cuando se haya medido que es constante (6.9.7, punto 2).
- Si CEGAL cambia su relleno, se verá su imagen gris con logotipo (degradación tolerable,
  6.9.6).

### Punto 7 - ISBN: origen, validación y URL
- **A (recomendada):**
  - **Origen:** solo el hueco que ya trae el HTML: `span[id^=qlees-thumbnail]` de cada
    resultado (atributo `class`) y, en la ficha, el de `div#bookcover`. Sin hueco Qlees
    (resultados locales, ~25 %) → sin ISBN de portada, aunque el COinS traiga uno. Así la
    lista y la ficha muestran la misma imagen y no se piden portadas de ISBN que el propio
    servidor considera no válidos.
  - **Validación** (función pura de `:data`, con test): quitar espacios; aceptar solo 10
    caracteres (9 dígitos + dígito o `X`) o 13 dígitos con prefijo `978`/`979`; dígito de
    control correcto (ISBN-10: suma ponderada 10…1 módulo 11; ISBN-13: pesos 1 y 3, módulo
    10). Si no pasa → sin portada, sin petición.
  - **Normalización:** ISBN-10 → `978` + sus 9 primeros dígitos; ISBN-13 → sus 12 primeros.
    Son los 12 dígitos `k12` (sin dígito de control); `p7` = los 7 primeros de `k12`. URL:
    `https://static.cegal.es/imagenes/marcadas/{p7}/{k12}.gif`. El modelo de dominio guarda
    el **ISBN-13 completo** (con el ISBN-10 convertido y su dígito recalculado), que es
    neutro respecto a la fuente; la URL solo se construye en `:data`.
- B: usar también los ISBN del COinS cuando no hay hueco Qlees: más cobertura teórica, pero
  ISBN sin normalizar y discrepancias entre lista y ficha.

### Punto 8 - Errores y degradación
- **A (recomendada):** cualquier fallo (sin red, timeout, 403, 404, 3xx, 5xx, relleno, no es
  imagen, no decodifica) → la fila o la ficha muestran el **relleno propio**, **sin error
  visible**, sin reintento automático (como ADR-007, punto 4) y sin `CatalogError`: no
  existe un error de dominio de portadas. Un cambio de ruta de CEGAL degrada sola toda la
  app al relleno. Además, un conjunto en memoria de ISBN fallidos evita repetir la petición
  de una portada que ya falló **en la misma ejecución** al volver a desplazarse sobre ella
  (se vacía al cerrar el proceso).
- B: sin conjunto de fallidos (cada vez que la fila reaparece se vuelve a pedir).

### Punto 9 - Interruptor y reglas de respeto
- **A (recomendada):** una única constante `internal` en `:data` que, apagada, hace que
  ningún modelo lleve ISBN de portada (toda la app con relleno, ninguna petición). Es el
  plan de salida de `koha-opac.md`, 6.9.9 (una línea). Reglas fijas: no recortar ni tapar la
  marca de agua (escala "encajar", nunca "recortar"; decide el designer el hueco); no buscar
  versiones sin marca ni otras rutas; nunca incluir portadas en el APK ni servirlas desde un
  servidor propio; nunca pedir `GetImage.php?img=none` ni nada al OPAC o a Qlees para el
  relleno.

## Recomendación del architect
**A en los nueve puntos.** Incertidumbre: el número de filas que la `LazyColumn` compone
por adelantado; si la librería elegida usa llamadas asíncronas (punto 3); la lectura legal
de la caché en disco (punto 5, inferencia); y que el relleno de CEGAL siga siendo el mismo
fichero (punto 6).

## Decision
Aceptada el 2026-12-17. Palabras literales del usuario, transmitidas por la sesión
principal: "Acepto ADR-048 con la caché en disco de 20 MB."

Se adopta la **opción A en los nueve puntos**, y en el punto 5 en concreto la caché en disco
de **20 MB** en `cacheDir/covers/` con la caché HTTP de OkHttp del cliente de imágenes (que
respeta `cache-control`), más la caché en memoria de Coil, con la caché en disco de Coil
desactivada (frente a la opción B, solo memoria). Motivo: menos peticiones a CEGAL y menos
envíos de IP e ISBN, con un tope fijo de almacenamiento y ficheros que Android y el usuario
pueden borrar; el usuario acepta el matiz legal de la caché en disco (`koha-opac.md`, 6.9.9).

## Consequences
- **Excepción a "un único `OkHttpClient`"** (ADR-005, ADR-008): un segundo cliente, solo de
  imágenes, en el `@Module` de `:data`, que recibe `AppInfo` para el User-Agent y un
  directorio de caché (`Context` solo en su `@Provides`, excepción a ADR-010 junto con la de
  ADR-047).
- **ADR-001 y ADR-007 no cambian** para el OPAC; ninguna petición nueva al OPAC.
- **Tests (JVM, sin red):** validación y normalización del ISBN; construcción de la URL;
  interceptor del relleno y de respuestas no válidas sobre una cadena de OkHttp simulada;
  conjunto de fallidos; interruptor.
- **Documentos al aceptar:** `conventions.md` (sección "Portadas" pasa de plan a vigente),
  `contracts.md` (3d), `modules.md`, `ui-models.md` (7.8).
- **Fuera de `docs/architecture/`:** el usuario añade a la spec la caché de imágenes y que
  CEGAL recibe IP e ISBN; el designer define el relleno propio y el hueco.
- **Developer:** ninguna tarea hasta que el diseño de la fila y de la ficha con portada esté
  Approved (ADR-047 y este ADR ya están Accepted).

## Sources
| Fuente | Dato verificado | Fecha de consulta |
|--------|-----------------|-------------------|
| `koha-opac.md`, 6.9 (mediciones de la sesión principal y del architect) | Host, cabeceras, relleno (tamaño y md5), formato y tamaños | 2026-12-17 |
| https://raw.githubusercontent.com/square/okhttp/parent-5.3.0/okhttp/src/commonJvmAndroid/kotlin/okhttp3/Dispatcher.kt | `maxRequestsPerHost` 5 por defecto | 2026-12-17 |
| https://coil-kt.github.io/coil/network/ | Coil 3 no respeta `Cache-Control` por defecto; `callFactory` propio | 2026-12-17 |
| https://raw.githubusercontent.com/square/okhttp/parent-5.3.0/okhttp/src/commonJvmAndroid/kotlin/okhttp3/Cache.kt | Caché de respuestas en el sistema de ficheros, "at most maxSize bytes" en un directorio; respeta las cabeceras de caché HTTP/1.1 (RFC 7234) | 2026-12-17 |
| https://developer.android.com/training/data-storage/app-specific | `cacheDir` privado en almacenamiento interno; Android puede borrar sus ficheros con poco espacio; se borran al desinstalar | 2026-12-17 |
| `data/src/main/.../SearchResultsParser.kt`, `BookDetailParser.kt`; HTML de `data/src/test/resources` | El parser no lee el hueco; estructura del hueco en lista y ficha | 2026-12-17 |
| `koha-opac.md`, 6.9.9 (RGPD, AEPD, TJUE C-40/17, LPI art. 31) | Lectura legal del alcance personal (inferencia) | 2026-12-17 |
