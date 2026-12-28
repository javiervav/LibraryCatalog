# ADR-054: Portadas en Favoritos: el favorito guarda la clave de portada y la imagen sale de la caché existente
- Status: Accepted (opción A; "Acepto ADR-054 con la opción A"; puntos 3 y 5 resueltos después con la opción A recomendada, "Acepto tus recomendaciones para las dos", 2026-12-22, ver `docs/open-questions.md`; pasos P1 a P3 listos; caja del punto 7, `CoverSize.LIST` "sin tamaños nuevos", sustituida por ADR-059)
- Date: 2026-12-22
- Depends on: ADR-001, ADR-033, ADR-034, ADR-035, ADR-041, ADR-046, ADR-047, ADR-048, ADR-050, ADR-051, ADR-052, ADR-053

## Context
Palabras del usuario, transmitidas literalmente por la sesión principal (2026-12-22): "Quiero que
en la pantalla de favoritos también se muestre la imagen. Se podría ya obtener de la caché (o de
donde la tengamos almacenada) para no pedirla de nuevo? Pide un diseño al designer y lo necesario a
architect y developer". Tras aprobar el diseño: "Apruebo el diseño A. Se puede guardar la imagen en
base de datos cuando se añade a favoritos? O es mejor guardar simplemente la url?"

**Diseño:** el usuario aprobó la opción A de `docs/design/screens/favoritos-portadas.md`: la caja de
72 × 96 dp de la lista, con el mismo relleno, esqueleto y fundido, a la izquierda de la cabecera y
los ejemplares; la línea de estado, a todo el ancho debajo. Favorito sin clave: relleno propio al
instante. Sin conexión y sin la imagen en caché: relleno, sin error. Sigue **abierta** la decisión
de diseño 2 (relleno propio frente a guardar la portada en el dispositivo), que depende de este ADR.
El designer pregunta en `docs/open-questions.md` (entrada del 2026-12-22).

**Hoy** (verificado en el código, 2026-12-22): `FavoriteModel` guarda `id`, título, autores, año y
signaturas. La base de datos `favorites.db` (Room 3.0.3, versión 1, esquema exportado en
`data/schemas/.../FavoritesDatabase/1.json`) no guarda nada de portada. La portada de la lista y de
la ficha sale de `CoverImageKey` (`Isbn` o `LocalRecord`), que `CoverImageKeyMapper` convierte en la
URL de CEGAL o de la Rede; `CoverResponseInterceptor` admite solo esas dos fuentes, pasa a AbeBooks
cuando CEGAL no tiene portada y limpia el GIF de CEGAL. Caché: HTTP de OkHttp de 20 MB LRU en
`cacheDir/covers/` y caché en memoria de Coil.

**Por qué un ADR:** cambia tres decisiones Accepted:
- ADR-046 deja las portadas en Favoritos "fuera de alcance".
- ADR-048, punto 4, dice "nunca para Favoritos".
- ADR-033 fija qué se guarda al añadir un favorito, y añadir columnas exige migrar el esquema (ADR-034:
  "sin migraciones destructivas").

La decisión es una: **qué guarda un favorito para mostrar su portada y de dónde sale la imagen**. Los
puntos 2 a 7 son el detalle de la opción elegida.

### Hechos (2026-12-22)
Leyenda: **[V]** verificado, **[I]** inferencia, **[NV]** no verificado. El architect no ha hecho
ninguna petición a CEGAL, AbeBooks ni al OPAC para este ADR.

1. **Clave de la caché en memoria de Coil 3.6.3** [V, código]:
   - Coil aplica los `Mapper` en cadena (`CoverImageKey` → URL `String`) y calcula la clave a partir
     del dato ya convertido.
   - Sin transformaciones (las portadas no tienen ninguna), la clave **no** incluye el tamaño
     (`MemoryCacheService.newCacheKey`: el tamaño solo entra con `transformations` no vacías).
   - `AsyncImagePainter` pone `Precision.INEXACT` si la petición no fija precisión (`updateRequest`).
     Con `INEXACT`, una imagen en memoria vale si es **al menos tan grande** como la que se pide
     (`isCacheValueValidForSize`, multiplicador ≤ 1, con un píxel de tolerancia).
   - Consecuencia: con la **misma `CoverImageKey`**, Favoritos (72 × 96 dp) reutiliza la imagen ya
     decodificada para la lista (72 × 96 dp, mismo tamaño) y para la ficha (90 × 120 dp, mayor).
2. **Clave de la caché HTTP de OkHttp** [V, código de `Cache.kt`, 5.3.0]: `md5(url.toString())`. La
   misma clave de portada da la misma URL y la misma entrada en disco, para las tres fuentes. El
   respaldo de AbeBooks queda en disco con su propia URL, que el interceptor deriva de la de CEGAL, y
   en memoria con la URL de CEGAL (`contracts.md`, 3d.2): también se reutiliza.
3. **El favorito se añade desde la ficha** [V, ADR-033]: la clave que guarde será la de la **ficha**,
   cuya imagen se acaba de pintar (memoria y disco). La de la lista puede ser otra [V]: en 1567555,
   la lista usa `LocalRecord` y la ficha `Isbn` (`contracts.md`, 3d.1). En las filas con ISBN en el
   COinS, lista y ficha suelen dar el mismo ISBN [I].
4. **Sin conexión** [V, HTTP y `contracts.md`, 3d]:
   - OkHttp sirve sin red una respuesta en caché aún fresca.
   - Una caducada necesita red: con `IOException`, Coil da `Error` y se ve el relleno.
   - Además, la URL entra en `FailedCoverUrls` y **no se reintenta hasta que se cierre el proceso**,
     aunque vuelva la red. Pasa ya hoy en la lista y la ficha; no se cambia aquí.
5. **Frescura de lo guardado en disco** [V, ADR-048, 051 y 052]:
   - CEGAL: unos 180 días; su relleno, también 180.
   - AbeBooks: `max-age` de unos 20 años; sus 404 no traen frescura y se vuelven a pedir una vez por
     ejecución.
   - Rede: 30 días (cabeceras reescritas).
6. **Capacidad** [I, cálculo]:
   - 20 MB son unas 270 portadas de 75 KB o unas 1.000 de 20 KB.
   - Con el uso estimado del usuario (unas 60-120 portadas al día, `docs/open-questions.md`, entrada
     de portadas del 2026-12-07), la caché se renueva en días o en una semana.
   - Cada vez que se abre Favoritos tras arrancar la app, sus portadas se leen del disco y pasan a
     "usadas hace poco" en el LRU de `DiskLruCache` [NV: comportamiento conocido, no consultado en
     esta sesión].
   - Una portada de un favorito que no se ve en días, con muchas búsquedas entre medias, puede haberse
     desalojado. Android también puede vaciar `cacheDir` si falta espacio [V, ADR-048].
7. **Lectura de la lista de favoritos** [V, código]: `observeAll()` lee **todas** las filas de
   `favorites` con sus relaciones en cada emisión. Emite al añadir, quitar o reordenar, al cargar una
   ficha y al comprobar.
8. **`CursorWindow`** [NV, solo fuentes de la comunidad]: unos 2 MB por ventana; una fila mayor da
   `SQLiteBlobTooBigException`. Room 3 con `AndroidSQLiteDriver` usa el SQLite del sistema.
9. **Copia de seguridad** [V, guía oficial de Auto Backup]:
   - Se copian las bases de datos y `filesDir`, con un tope de 25 MB por app.
   - `cacheDir` y `noBackupFilesDir` nunca se copian.
   - Hoy `favorites.db` sí se copia; solo `member_cards.db` está excluida (ADR-041, punto 5).
10. **Derechos** [V, `koha-opac.md`, 6.9.3 y 6.9.9; inferencia del architect, no es asesoramiento legal]:
    - Las condiciones de CEGAL piden consentimiento para la "reproducción, **almacenamiento**…".
    - El art. 31.1 de la LPI cubre las copias "provisionales" o "transitorias".
    - Una caché HTTP que respeta las cabeceras del servidor ya es "la parte más discutible" (ADR-048,
      punto 5). Una **copia permanente** de la portada de cada favorito encaja todavía peor en
      "transitoria" [I].
11. **Room 3 y migraciones** [V, documentación oficial]: Room 3.0.3 es la versión estable (18-12-2026) y
    admite `@AutoMigration` en `@Database(autoMigrations = …)`. Las clases de migración usan
    `SQLiteConnection`. El repositorio ya exporta el esquema.
12. **Peticiones que ya existen** [V, código]: cada ficha cargada con éxito
    (`DefaultCatalogRepository.getBookDetail`) y cada comprobación de disponibilidad
    (`DefaultFavoritesRepository.checkAvailability`) hacen una petición a `opac-detail.pl` y
    reescriben las signaturas del favorito (`replaceShelfMarksIfFavorite`). Las dos tienen a mano el
    detalle completo, ISBN y hueco local incluidos.

## Options considered

### Option A - Guardar solo la clave de portada y reutilizar las cachés que ya existen (recomendada)
Dos columnas nulas en `favorites`, `coverIsbn` y `localCoverId`, con el mismo significado que en
`BookDetailModel`. La tarjeta llama a `CoverImage` como la lista, con la misma `CoverImageKey`.
- Pros:
  - Acierta con la caché en memoria de la lista y de la ficha (hecho 1) y con la de disco (hecho 2):
    en la misma ejecución, la portada recién vista sale sin petición, sin esqueleto y sin fundido.
  - Respaldo de AbeBooks, limpieza del GIF, interruptores y fallidos funcionan igual, sin código nuevo
    en el cliente de imágenes.
  - Sin ficheros que borrar ni que caduquen, sin copias de imágenes de terceros fuera de la caché.
  - Fila de unos bytes: no afecta a `observeAll` ni a la copia de seguridad.
  - Si cambia una fuente, nada guardado queda obsoleto.
- Contras:
  - Sin conexión, la portada solo se ve si sigue en la caché y está fresca (hechos 4 a 6). Una portada
    no vista en días puede haber salido; se ve el relleno.
  - Migración 1 → 2 de una base de datos en uso.
  - Los favoritos antiguos no tienen clave hasta abrir su ficha o comprobarlos (punto 3).
  - Con la red, Favoritos **pide** las portadas que no estén en caché: es la parte de ADR-048,
    punto 4, que cambia (punto 5).
- Impacto: amplía ADR-033 (qué se guarda); sustituye en parte a ADR-046 ("fuera de alcance") y a
  ADR-048, punto 4 ("nunca para Favoritos"); migración del esquema (ADR-034). Sin dependencias ni
  versiones nuevas.

### Option B - Clave más una copia propia de la imagen en el dispositivo
Al añadir (y al rellenar la clave), `:data` guarda los bytes de la portada; la tarjeta los pinta desde
ahí.
- **B1, BLOB en Room:**
  - En la tabla `favorites`, cada emisión de `observeAll` (hecho 7) volvería a leer todas las
    imágenes: 50 favoritos de 50 KB son unos 2,5 MB por emisión, y el riesgo de `CursorWindow`
    (hecho 8) crece. En una tabla aparte, fuera de la `@Relation`, se evita la lectura masiva, pero
    hace falta un `Fetcher` de Coil que lea de Room.
  - En los dos casos, `favorites.db` va a Google Drive con imágenes de terceros, y compartiría el
    tope de 25 MB (hecho 9). Excluirla quitaría también los favoritos de la copia de seguridad.
- **B2, fichero en `noBackupFilesDir/favorite-covers/`** (como la imagen de la tarjeta de socio,
  ADR-041):
  - Sin `CursorWindow` y fuera de la copia de seguridad.
  - Hay que borrar el fichero al quitar el favorito, con limpieza de huérfanos si la app muere entre
    las dos escrituras.
- Pros (B1 y B2): la portada de un favorito se ve siempre sin conexión una vez guardada. Ocupa poco
  (unos 20-75 KB por favorito).
- Contras (B1 y B2):
  - **Obtener los bytes**: el `OkHttpClient` de imágenes es privado del proveedor del `ImageLoader`
    (ADR-048: "no es un binding de Hilt"). Habría que exponerlo, o pedir la imagen otra vez con un
    cliente que repita el respaldo, la limpieza y los fallidos.
  - Si al añadir no hay red, o la portada no ha cargado, la copia falla y hay que reintentarla.
  - Un tipo nuevo de clave o `Fetcher` en Coil, con otra clave de memoria que no acierta con la de
    la lista (primer pintado desde el fichero).
  - La copia no se refresca nunca, salvo que se reescriba al cargar la ficha.
  - Es "almacenamiento" permanente de imágenes de CEGAL (hecho 10).
  - 3 o 4 pasos más que A.
  - La ventaja solo existe en el caso "sin conexión **y** desalojada de la caché".
- Impacto: además de lo de A, sustituye en parte a ADR-048, punto 5 ("ningún modelo de dominio ni
  tabla guarda imágenes"), y probablemente a su punto 1 (cliente de imágenes como binding).

### Option C - Guardar la URL de la imagen
Una columna `coverUrl` en `favorites`. Se contrasta la opinión de la sesión principal ("la URL se
deriva de la clave, el interceptor solo admite ciertas URLs y gestiona el respaldo y la limpieza").

Lo que **no** es un problema:
- Si se guarda la URL de CEGAL o de la Rede, el interceptor la admite (empieza por un prefijo
  permitido).
- Esa URL pasa por el mismo interceptor, que aplica el respaldo de AbeBooks (deriva el ISBN de la
  URL de CEGAL, `isbn13FromCegalCoverUrl`) y la limpieza del GIF.
- La caché en memoria y la de disco aciertan igual: la clave es la misma URL (hechos 1 y 2).

Esos dos argumentos de la sesión principal no se sostienen.

Lo que **sí** es un problema:
- **Acoplamiento:** se persiste un detalle de `:data` (ruta y prefijo de cada fuente). Si una fuente
  cambia de ruta, se sustituye o se reordena (ya pasó con ADR-050 a 052), las URL guardadas quedan
  obsoletas: el interceptor las rechaza (relleno) o apuntan a la fuente vieja. Habría que migrar los
  datos. Con la clave, basta cambiar el `Mapper`.
- **Contratos:** `FavoriteModel` llevaría una URL (el dominio es neutro respecto a la fuente; ADR-048,
  punto 7, y ADR-051). Si no, `:data` tendría que volver a convertir la URL en clave. `:presentation`
  pasaría a Coil un `String` en lugar de `CoverImageKey` (ADR-047).
- **Interruptores:** una URL guardada salta `COVERS_ENABLED` y `LOCAL_COVERS_ENABLED` si no se vuelve
  a comprobar al leer.
- Guardar la URL **final** (la de AbeBooks tras el respaldo) sería peor: se saltaría CEGAL y no
  coincidiría con la clave en memoria de la lista y la ficha.

Conclusión: la sesión principal acierta en que C es peor que A, pero por otros motivos (acoplamiento
y contratos, no el interceptor). C no gana nada frente a A: misma caché y ningún dato extra útil.

## Decision
**Opción A, aceptada por el usuario el 2026-12-22.** Palabras del usuario, transmitidas
literalmente por la sesión principal: "Acepto ADR-054 con la opción A". Antes, al valorar B, el
usuario preguntó por las llamadas que A no evita ("Pero si escojo A, se harán llamadas que se pueden
evitar"). La sesión principal le explicó tres cosas, y tras eso aceptó A:
- con A solo se piden las portadas ya expulsadas de la caché o caducadas;
- A no cierra la puerta a B, porque B necesitaría la misma clave;
- B tiene el riesgo de las condiciones de CEGAL.

**Lo que esta aceptación decide:**
- Un favorito guarda **solo la clave de portada** (`coverIsbn` / `localCoverId`). La imagen sale de
  las cachés que ya existen: la memoria de Coil y la caché HTTP de OkHttp de 20 MB.
- **B (copia propia de la imagen) queda descartada por ahora.** Puede añadirse después, con un ADR
  propio, sobre la misma clave, sin rehacer lo de A.
- **C (URL) queda descartada.**
- La **decisión de diseño 2** de `favoritos-portadas.md` queda en "**relleno propio**": sin conexión y
  sin la imagen en caché se ve el relleno, sin promesa de portada. El designer puede cerrarla.
- Los puntos 2 (esquema y migración), 4 (lectura con reglas e interruptores), 6 (sin conexión) y 7
  (interfaz) son el detalle de A, con su opción A recomendada. El usuario no los ha discutido por
  separado.

**Lo que esta aceptación NO decide (pendiente de respuesta explícita del usuario):**
- **Punto 3:** cómo se rellena la clave de los favoritos antiguos. Recomendada A: al cargar la ficha
  y al comprobar, sin peticiones nuevas.
- **Punto 5:** si Favoritos pide portadas que no estén en caché, incluidas las de la Rede
  (`opac-image.pl`). Recomendada A. Sustituiría en parte a ADR-048, punto 4.

Hasta que se respondan, **ADR-048, punto 4, sigue vigente** y los pasos P1 a P3 (`ui-models.md`, 7.9)
**no están listos**. Cuando el usuario responda, la respuesta se recoge en `docs/open-questions.md` y
en el índice; este ADR no se vuelve a editar, salvo su línea de estado.

**Recomendación del architect (texto de la propuesta, se conserva): opción A**, con los puntos 2 a 7 de abajo. Con A, la decisión de
diseño 2 de `favoritos-portadas.md` queda en "relleno propio, sin promesa de portada sin conexión".
B queda como posible mejora con un ADR propio, solo si en uso real se echan de menos portadas sin
conexión. **Dónde está la incertidumbre:** cuánto dura de verdad una portada de favorito en la caché
de 20 MB con el uso real (hecho 6, no medido). Si el usuario pasa a menudo días sin abrir Favoritos y
luego lo abre sin red, verá rellenos.

### Punto 2 - Esquema y migración
- **A (recomendada):**
  - `favorites` gana `coverIsbn TEXT` y `localCoverId TEXT`, las dos nulas y sin valor por defecto.
  - `FavoritesDatabase` pasa a versión 2 con `autoMigrations = [AutoMigration(from = 1, to = 2)]`
    (añadir columnas nulas no necesita `AutoMigrationSpec`) y se sube `2.json` al repositorio.
  - Las filas existentes quedan con las dos a `NULL`.
  - Nunca `fallbackToDestructiveMigration` (borraría los favoritos; ADR-034).
- B: `Migration(1, 2)` manual con dos `ALTER TABLE favorites ADD COLUMN … TEXT`. Mismo resultado,
  escrito a mano. Solo si `@AutoMigration` no compila con Room 3.0.3 (Minor del developer; el
  reviewer comprueba que `2.json` es el mismo).

### Punto 3 - Favoritos antiguos sin clave: cómo se rellena
- **A (recomendada):** la clave se escribe en la **misma transacción** que ya reescribe las
  signaturas, con lo que trae la petición que ya se hace:
  - al cargar con éxito la ficha de un favorito;
  - y al comprobar su disponibilidad con éxito.

  **Ninguna petición nueva.** Siempre se escribe lo que dice el detalle, también `null`: es una foto
  completa, como las signaturas.
- B: solo al cargar la ficha. Más simple, pero una tarjeta de un bloque que se comprueba a menudo
  seguiría sin portada.
- C: rellenar todas al migrar o al abrir Favoritos, pidiendo cada ficha. **Descartada**: peticiones
  al OPAC en segundo plano y en bloque (ADR-001, ADR-033).
- Lo que ve el usuario es el diseño, estados 4 y 5: relleno al instante y, cuando llega la clave,
  fundido del relleno a la imagen.

### Punto 4 - Lectura
- **A (recomendada):** al convertir la entidad en `FavoriteModel`, se vuelven a aplicar las reglas y
  los interruptores de hoy:
  - `coverIsbn` solo si `COVERS_ENABLED` y pasa `normalizeCoverIsbn`;
  - `localCoverId` con `localCoverIdFor`, que exige que no haya ISBN, que se cumplan los dos
    interruptores y que el valor guardado sea el propio `biblionumber`.

  Así, el plan de salida (ADR-048, punto 9; ADR-051, punto 9) apaga también Favoritos sin tocar la
  base de datos.
- B: confiar en lo guardado. Un interruptor apagado seguiría mostrando portadas en Favoritos.

### Punto 5 - Cuándo pide Favoritos una portada
- **A (recomendada):**
  - **Cuándo:** la misma regla que la lista (ADR-048, punto 4): solo para las tarjetas **compuestas**
    en pantalla, al abrir la pestaña o desplazarse (acción del usuario). Se cancela al salir de la
    composición; nunca en segundo plano ni al arrancar.
  - **Qué fuentes:** las tres, en el orden de ADR-052. Con `LocalRecord`, eso son peticiones a
    `opac-image.pl` desde Favoritos cuando la portada no está en caché (más de 30 días o
    desalojada). El riesgo es el de ADR-051: el mismo servidor que la búsqueda.
- B: en Favoritos, solo claves `Isbn`; los favoritos con `LocalRecord` muestran el relleno. Ninguna
  petición nueva al OPAC, a cambio de menos portadas.
- C: Favoritos solo desde caché (`only-if-cached`), sin ninguna petición. Exige construir un
  `ImageRequest` con cabeceras en `:presentation` o una variante de clave nueva. La portada de un
  favorito no visto en mucho tiempo no volvería nunca, salvo al abrir su ficha.

### Punto 6 - Sin conexión
- **A (recomendada):** sin promesa (diseño A, estado 3). Si la imagen está en la caché y es fresca,
  se ve; si no, relleno, sin aviso.
- `FailedCoverUrls` no cambia (hecho 4): una portada que falló sin red no se reintenta en esa
  ejecución. Reintentar al volver la red sería otra decisión, para las tres pantallas a la vez.

### Punto 7 - Interfaz
- **A (recomendada):**
  - **Caja:** la de la lista (`CoverImage` con `CoverSize.LIST`), sin tamaños nuevos.
  - **Esqueleto:** el de la pantalla (estado 2) reserva la caja.
  - **Clave que llega después (estado 5 del diseño):** una `CoverImage` que empezó sin clave y la
    recibe más tarde mantiene el relleno mientras carga, sin esqueleto, y hace el fundido de 150 ms
    del relleno a la imagen. Con `Error` el relleno se queda, y con "reducir animaciones" no hay
    fundido.
  - **Lista y ficha no cambian:** sus claves no pasan de nulas a no nulas en pantalla.

## Consequences
- **Beneficios (con A):**
  - Favoritos muestra la portada ya vista sin pedirla otra vez: desde la memoria en la misma
    ejecución y desde el disco después. Es la petición del usuario.
  - Sin dependencias ni versiones nuevas y sin cambios en el cliente de imágenes.
  - La base de datos gana dos columnas de texto.
- **Costes aceptados (con A):**
  - Sin conexión, una portada desalojada o caducada se ve como relleno.
  - Favoritos hace peticiones de portada (las tres fuentes) para las tarjetas visibles sin caché.
  - Los favoritos antiguos no tienen portada hasta abrir su ficha o comprobarlos.
  - Una migración 1 → 2 sin test automático: el DAO y la migración no tienen tests unitarios
    (ADR-034). `room3-testing` sería una dependencia nueva y no se añade. La migración se comprueba
    en el dispositivo (7.9, comprobación 1).
- **Decisiones que cambian si se acepta:**
  - ADR-033: "qué se guarda al añadir" se amplía con la clave de portada.
  - ADR-046: "Fuera de alcance: portadas en Favoritos", sustituido.
  - ADR-048, punto 4: "nunca para Favoritos", sustituido por el punto 5 de este ADR.

  Esos ADR no se editan salvo su línea de estado.
- **Documentos:**
  - `contracts.md`, 3b.1 y 4b.1 (plan).
  - `ui-models.md`, 5c.10 y 7.9 (plan, pasos P1 a P3).
  - Al aceptarse, además, `conventions.md` ("Portadas" y "Favoritos"), `modules.md` y la nota de 3d
    ("`FavoriteModel` no cambia").
- **Bloque:** `feature/favorites-covers`, pasos P1 a P3 (`ui-models.md`, 7.9). **No listos** hasta que
  este ADR esté Accepted y el diseño integrado esté Approved.
- **Seguimiento:**
  - Si en uso real faltan portadas sin conexión, valorar B2 con un ADR propio.
  - Si `FailedCoverUrls` molesta al volver la red, valorar reintentar al recuperar la conexión, para
    las tres pantallas.

## Sources
- Coil 3.6.3, `coil-core/src/commonMain/kotlin/coil3/memory/MemoryCacheService.kt` (etiqueta `3.6.3`,
  GitHub, consultado el 2026-12-22): `newCacheKey` añade el tamaño solo con transformaciones;
  `isCacheValueValidForSize`, reglas de `EXACT` e `INEXACT`.
- Coil 3.6.3, `coil-compose-core/.../AsyncImagePainter.kt` y `.../internal/utils.kt` (2026-12-22):
  `updateRequest` pone `Precision.INEXACT` si no está definida; `requestOfWithSizeResolver`.
- Coil 3.6.3, `coil-core/.../request/ImageRequest.kt` (2026-12-22): `Defaults.precision = EXACT` (la
  que se sustituye en Compose).
- OkHttp `parent-5.3.0`, `okhttp/src/commonJvmAndroid/kotlin/okhttp3/Cache.kt` (2026-12-22): clave =
  `md5` de la URL; `only-if-cached` y `max-stale`.
- Room 3 release notes, developer.android.com/jetpack/androidx/releases/room3 (2026-12-22): 3.0.3
  estable (18-12-2026), 3.1.0-rc01. Guías "Migrate your Room database" y "Migrate from Room 2.x to
  Room 3.0" (2026-12-22): `@AutoMigration`, `AutoMigrationSpec` y `Migration` con `SQLiteConnection`.
- Auto Backup, developer.android.com/identity/data/autobackup (2026-12-22): 25 MB por app; se copian
  las bases de datos y `filesDir`; `cacheDir` y `noBackupFilesDir` siempre excluidos.
- `CursorWindow` de unos 2 MB: solo fuentes de la comunidad (issue de
  `react-native-async-storage/async-storage` n.º 10 y foros de B4X, 2026-12-22); **sin confirmación
  oficial**.
- Repositorio (leído el 2026-12-22): `FavoriteEntities.kt`, `FavoritesDatabase.kt` (versión 1,
  `exportSchema = true`), `FavoritesDao.kt`, `FavoriteConversions.kt`, `DefaultFavoritesRepository.kt`,
  `DefaultCatalogRepository.kt`, `CoverImage.kt`, `CoverImageModule.kt`, `FavoritesScreen.kt`;
  `gradle/libs.versions.toml` (Room 3.0.3, Coil 3.6.3, Kotlin 2.4.21, AGP 9.3.3);
  `data/schemas/.../FavoritesDatabase/1.json`.
- `docs/architecture/koha-opac.md`, 6.9.3 y 6.9.9 (condiciones de CEGAL, LPI art. 31), y ADR-041, 046,
  048, 051, 052 y 053.
