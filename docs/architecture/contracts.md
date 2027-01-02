# Contratos de dominio y de datos

Derived from: [ADR-001](adr/ADR-001-fuente-de-datos-catalogo.md), [ADR-003](adr/ADR-003-modulos-y-capas.md), [ADR-004](adr/ADR-004-gestion-de-estado-ui-mvi.md), [ADR-005](adr/ADR-005-cliente-http-y-parseo-html.md), [ADR-007](adr/ADR-007-politica-de-red.md), [ADR-008](adr/ADR-008-inyeccion-de-dependencias.md), [ADR-009](adr/ADR-009-anotaciones-inyeccion-en-domain.md), [ADR-010](adr/ADR-010-data-como-libreria-android.md), [ADR-011](adr/ADR-011-modelo-de-errores.md), [ADR-014](adr/ADR-014-paginacion-de-resultados.md), [ADR-015](adr/ADR-015-libreria-de-navegacion.md), [ADR-022](adr/ADR-022-modelos-de-ui-propios.md), [ADR-023](adr/ADR-023-timeouts-por-defecto.md), [ADR-028](adr/ADR-028-paquete-raiz-de-app.md), [ADR-030](adr/ADR-030-busqueda-con-un-unico-resultado.md); [ADR-032](adr/ADR-032-busqueda-por-palabra-clave.md); [ADR-033](adr/ADR-033-datos-de-favoritos-y-peticiones.md), [ADR-034](adr/ADR-034-persistencia-local-room-3.md), [ADR-035](adr/ADR-035-fuente-unica-de-verdad-de-favoritos.md), [ADR-037](adr/ADR-037-orden-manual-de-favoritos.md); secciones 3c y 4c: [ADR-041](adr/ADR-041-almacenamiento-de-tarjetas-de-socio.md) y [ADR-043](adr/ADR-043-preparar-y-mostrar-la-imagen.md); sección 3d (vigente desde el diseño Approved del 2026-12-17): [ADR-046](adr/ADR-046-portadas-en-lista-y-ficha.md), [ADR-047](adr/ADR-047-libreria-de-imagenes-para-portadas.md), [ADR-048](adr/ADR-048-politica-de-red-de-las-portadas.md), [ADR-049](adr/ADR-049-artefacto-coil-en-app.md) y [ADR-050](adr/ADR-050-isbn-de-la-obra-para-la-portada.md) (los cinco Accepted; ADR-050 sustituye el origen del ISBN de ADR-048, punto 7); secciones 3d (clave, `Mapper` e interceptores) y 3d.1: [ADR-051](adr/ADR-051-portada-local-de-la-rede-por-biblionumber.md) (Accepted, 2026-12-17; sustituye en parte a ADR-046 y ADR-048), [ADR-052](adr/ADR-052-abebooks-como-respaldo-de-cegal.md) (Accepted, 2026-12-21; sección 3d.2); sección 3d.3: [ADR-053](adr/ADR-053-limpiar-gif-de-cegal-antes-de-decodificar.md) (Accepted, 2026-12-22); secciones 3b.1 y 4b.1: [ADR-054](adr/ADR-054-portadas-en-favoritos-clave-guardada.md) (Accepted, 2026-12-22); secciones 3f y 4e: [ADR-066](adr/ADR-066-obras-de-un-autor.md) y [ADR-068](adr/ADR-068-lista-de-autor-con-la-obra-de-origen.md) (Accepted, 2026-12-29); secciones 3g y 4f: [ADR-071](adr/ADR-071-comics-por-tematica.md) (Accepted el 2026-12-30); sección 4g: [ADR-074](adr/ADR-074-ficha-solo-con-ejemplares-de-la-biblioteca.md) (Accepted el 2026-12-30); secciones 3h y 4h: [ADR-075](adr/ADR-075-tematicas-en-la-ficha.md) (Accepted el 2026-12-30)

> **Estado: Vigente.** Aprobado por el usuario el 2026-12-06; `BookId` cambiado a
> `data class` con aprobación del usuario el 2026-12-07; nombres de modelos y
> `toModel()` según ADR-022 (Accepted, 2026-12-07). Las decisiones de modelado están en
> la sección 6 (Registro del debate), que conserva los nombres de cada momento.
> Contrato `AppInfo` entre `:app` y `:data` (sección 4) añadido con aprobación del
> usuario el 2026-12-08. Paquete `data.network` documentado según el código existente,
> a petición del usuario, el 2026-12-08; paquetes de `:app` según ADR-028 (Accepted,
> 2026-12-08). Búsqueda con un único resultado (contratos internos de `:data`, sección 4,
> y casos límite) según ADR-030 (Accepted, 2026-12-09); los contratos de `:domain` no
> cambian. Reordenar favoritos (`reorderFavorites`, secciones 3b y 4b) según ADR-037
> (Accepted, 2026-12-10).
>
> **Tarjetas de socio (secciones 3c y 4c): Vigente (2026-12-11)**, según ADR-041 y ADR-043
> (Accepted). Usan los paquetes existentes de la sección 1; no hay paquetes nuevos.
>
> **Portadas (sección 3d): Vigente (2026-12-17).** ADR-046, ADR-047 y ADR-048 Accepted y
> diseño [portadas.md](../design/screens/portadas.md) Approved. Se implementa en los pasos C2
> a C5 de `ui-models.md`, 7.8 (rama `feature/covers`); hasta que se fusione, las secciones 3 y
> 4 describen el código de `main`. ADR-050 (Accepted, 2026-12-17) cambia el origen del ISBN de
> portada (ISBN de la obra en lugar del hueco Qlees); se implementa en el paso C9
> (`ui-models.md`, 7.8.1). ADR-051 (Accepted, 2026-12-17) añade la portada local de la Rede por
> `biblionumber` (3d y 3d.1, vigentes); se implementa en los pasos C10 a C12 (`:domain` y
> `:data`) y C13 (`:presentation`, listo tras C12: el usuario mantiene el diseño Approved,
> 2026-12-17). ADR-052 (Accepted, 2026-12-21): respaldo de AbeBooks (3d.2, vigente; paso C14).
> ADR-053 (Accepted, 2026-12-22): GIF de CEGAL sin extensiones de aplicación (3d.3, vigente;
> paso C15).

El Kotlin de este documento es especificación, no código de producción. Los nombres de
paquete son relativos a `com.javiervav.librarycatalog`.

Fuentes del alcance: `docs/product/spec.md` (campos de lista y detalle, estados de carga,
vacío y error) y `docs/open-questions.md` (en la lista basta "disponible / no disponible"
en la Biblioteca González Garcés; el motivo solo en la ficha; scroll infinito de 20 en 20).
Estructura de la fuente: [koha-opac.md](koha-opac.md).

## 1. Organización de paquetes

Paquetes **por tipo de pieza**, siguiendo la estructura interna de `:data` de ADR-003 y
la misma lógica en `:domain` (Debate 1, revisado). Solo `:presentation` se organiza por
pantalla (ADR-004). Un caso de uso existe una sola vez y lo usan las pantallas que lo
necesiten.

```
:domain  domain.common              Outcome
         domain.model               BookId, BookSummaryModel, SearchPageModel, BookDetailModel,
                                    BookCopyModel, CopyStatusModel, FavoriteModel, ShelfMarkModel,
                                    CoverImageKey (sección 3d)
         domain.error               CatalogError
         domain.repository          CatalogRepository, FavoritesRepository
         domain.usecase             SearchBooksUseCase, GetBookDetailUseCase, casos de uso de
                                    favoritos (sección 3b)
:data    data.repository            DefaultCatalogRepository, DefaultFavoritesRepository
         data.datasource.remote     CatalogRemoteDataSource y su implementación, parsers,
                                    SourceException, NotFoundException
         data.datasource.local      Room 3: base de datos, DAO, entidades,
                                    FavoritesLocalDataSource y su implementación (sección 4b)
         data.model                 DTO (SearchPageDto, SearchResultDto, BookDetailDto, ItemDto)
                                    y sus conversiones toModel() (ADR-022)
         data.network               infraestructura de OkHttp común a todas las fuentes
                                    remotas: LanguageInterceptor, UserAgentInterceptor y
                                    Call.await() (ADR-005, ADR-007)
         data.cover                 portadas (secciones 3d y 3d.1): cegalCoverUrl, FailedCoverUrls,
                                    CoverResponseInterceptor, CoverImageKeyMapper (Coil);
                                    redeLocalCoverUrl y LocalCoverCacheInterceptor (ADR-051)
         data.di                    @Module de Hilt, calificador del dispatcher (ADR-008) y
                                    AppInfo (único tipo público de :data fuera de los
                                    contratos de :domain; lo aporta :app)
:app     (raíz)                     LibraryCatalogApplication (@HiltAndroidApp), MainActivity
         di                         AppInfoModule (único @Module de :app; sección 4)
```

- `data.di` no figura en ADR-003; lo añade este documento para ubicar el `@Module` que
  ADR-008 sitúa en `:data`.
- `data.network` tampoco figura en ADR-003; lo creó B6 y se documenta tal cual. Contiene
  solo piezas de OkHttp que no son de ninguna fuente concreta (todas `internal`): los
  interceptores del `OkHttpClient` único y el envoltorio `Call.await()`. Las fuentes
  remotas lo usan; `data.network` no conoce fuentes, parsers ni DTO.
- Paquetes de `:app` (ADR-028): relativos a la raíz `com.javiervav.librarycatalog`, que es
  a la vez su paquete base, su `namespace` y su `applicationId`. Los de `:domain` y `:data`
  cuelgan de `.domain` y `.data`.
- Las áreas futuras (por ejemplo, favoritos) añaden sus ficheros en las mismas carpetas.

## 2. Común (`:domain`, paquete `domain.common`)

### `Outcome` (ADR-011)
Propósito: resultado de una operación que puede fallar con un error conocido de su dominio.

```kotlin
sealed interface Outcome<out T, out E> {
    data class Success<out T>(val value: T) : Outcome<T, Nothing>
    data class Failure<out E>(val error: E) : Outcome<Nothing, E>
}
```

- No conoce errores concretos. Sin funciones auxiliares por ahora (ADR-011).

## 3. Dominio del catálogo (`:domain`, paquetes `domain.model`, `domain.error`, `domain.repository` y `domain.usecase`)

### `CatalogError` (ADR-011)

```kotlin
sealed interface CatalogError {
    /** No connection or timeout (IOException, ADR-005; default timeouts, ADR-023). Shown as "sin conexión". */
    data object Network : CatalogError
    /** HTTP not 2xx or unexpected HTML (ADR-001/ADR-005). Shown as "fallo del servicio". */
    data object Source : CatalogError
    /** The record no longer exists: opac-detail.pl redirects to errors/404.pl (ADR-033). */
    data object NotFound : CatalogError
}
```

- `NotFound` solo lo produce `getBookDetail` (ficha y "Comprobar disponibilidad" de
  favoritos), nunca `searchBooks` (ADR-033). Qué ve el usuario: estado 9 de
  `ficha.md` y fila 7 de la tabla de comprobación de `favoritos.md` (diseños Approved,
  2026-12-09); modelos en `ui-models.md`, secciones 3, 5b y 5c.

### `BookId`
Propósito: identificador de un registro del catálogo (el `biblionumber` de Koha).

```kotlin
data class BookId(val value: String)
```

- Opaco para el resto de la app: no se asume que sea numérico. Se usará como argumento
  de navegación.
- Es `data class`, no `value class`: Dagger podría no admitir `value class` en el
  constructor `@AssistedInject` ni en `Factory.create(...)` del ViewModel de la ficha
  (ADR-015). Ver el registro del debate (2026-12-07).

### Texto de búsqueda (Debate 2)
El texto de búsqueda es un `String`. El ViewModel comprueba `isBlank()` antes de llamar al
caso de uso y no lo llama si el texto está vacío o solo tiene espacios (ADR-007). En la
UI, el botón de buscar está desactivado en ese caso (diseño aprobado, 2026-12-07; ver
`ui-models.md`). El repositorio recibe siempre un texto no vacío; el ViewModel quita los
espacios de los extremos antes de llamar.

### Nombres (ADR-022)
Los tipos de datos del negocio llevan el sufijo `Model`. `BookId`, `CatalogError`,
`Outcome`, el repositorio y los casos de uso no lo llevan.

### `BookSummaryModel`
Propósito: un resultado de la lista (spec: título, autor, año y disponibilidad en la
Biblioteca González Garcés).

```kotlin
data class BookSummaryModel(
    val id: BookId,
    val title: String,
    val authors: List<String>,      // may be empty; display decided by the designer
    val year: String?,              // display text, ISBD punctuation removed (", 2020" -> "2020")
    val isAvailable: Boolean,       // available copies at González Garcés
)
```

- `isAvailable = false` significa que la biblioteca tiene ejemplares (por el filtro de la
  búsqueda) pero ninguno disponible ahora; el motivo no se conoce en la lista
  (`koha-opac.md`, sección 4).

### `SearchPageModel`
Propósito: una página de resultados para el scroll infinito.

```kotlin
data class SearchPageModel(
    val books: List<BookSummaryModel>,
    val hasMore: Boolean,
    /** Total results of the search, or null if it could not be read. Never an error. */
    val totalCount: Int?,
)
```

- Una búsqueda sin resultados es `Success` con `books` vacía, `hasMore = false` y
  `totalCount = 0` o `null` (estado "vacío" de la spec), no un error.
- `hasMore` se obtiene de la estructura de paginación del OPAC (enlaces hacia delante),
  no de textos.
- `totalCount` se extrae de la frase de total del OPAC (en castellano por ADR-007). Si no
  se encuentra o no se puede leer, es `null` y la pantalla no muestra el total; nunca
  provoca `CatalogError.Source`.

### `BookDetailModel`
Propósito: la ficha de un libro (spec: título, autor, año, editorial, ISBN, resumen y
disponibilidad en la Biblioteca González Garcés).

```kotlin
data class BookDetailModel(
    val id: BookId,
    val title: String,
    val authors: List<String>,      // may be empty; display decided by the designer
    val year: String?,              // display text, ISBD punctuation removed
    val publisher: String?,
    val isbns: List<String>,
    val summary: String?,
    val copies: List<BookCopyModel>, // only copies of González Garcés
)

data class BookCopyModel(
    val status: CopyStatusModel,
    /** Call number, e.g. "N RUSH qui". Required by the user to find the book. */
    val callNumber: String?,
    /** Shelving location (room), e.g. "Sala préstamo". Required by the user. */
    val location: String?,
)

sealed interface CopyStatusModel {
    data object Available : CopyStatusModel
    /** dueDate as the OPAC shows it (format not verified), or null if absent. */
    data class CheckedOut(val dueDate: String?) : CopyStatusModel
    /**
     * Any other status (not for loan, in transit, lost...). Label as the OPAC shows it,
     * or "No disponible" if the OPAC gives none (section 4).
     */
    data class Unavailable(val label: String) : CopyStatusModel
}
```

- La lista conserva el orden del OPAC. Cómo se muestra (detalle por ejemplar o resumen)
  lo decide el designer.
- `callNumber` y `location` son **imprescindibles para el usuario** y deben mostrarse; el
  designer decide cómo. Son `null` solo si el OPAC no los da para ese ejemplar.
- Una ficha sin ejemplares de la González Garcés devuelve `copies` vacía (no es error).

### `CatalogRepository`
Propósito: única entrada a los datos del catálogo. Implementación en `:data`.

```kotlin
interface CatalogRepository {
    /** page is 0-based. Main-safe. */
    suspend fun searchBooks(query: String, page: Int): Outcome<SearchPageModel, CatalogError>

    /** Main-safe. */
    suspend fun getBookDetail(id: BookId): Outcome<BookDetailModel, CatalogError>
}
```

### Casos de uso (ADR-003, ADR-009)

```kotlin
class SearchBooksUseCase @Inject constructor(
    private val repository: CatalogRepository,
) {
    suspend operator fun invoke(query: String, page: Int): Outcome<SearchPageModel, CatalogError>
}

class GetBookDetailUseCase @Inject constructor(
    private val repository: CatalogRepository,
) {
    suspend operator fun invoke(id: BookId): Outcome<BookDetailModel, CatalogError>
}
```

- En la v1 solo reenvían al repositorio (coste aceptado en ADR-003).

## 3b. Dominio de favoritos (`:domain`; ADR-033, ADR-035)

Paquetes según la sección 1: modelos en `domain.model`, repositorio en
`domain.repository`, casos de uso en `domain.usecase`. Los errores son los de
`CatalogError` (sección 3): no hay un error propio de favoritos.

### `FavoriteModel` y `ShelfMarkModel`
Propósito: la copia guardada de un favorito (ADR-033): lo que se ve siempre, también sin
conexión. **No** lleva disponibilidad ni fechas.

```kotlin
data class FavoriteModel(
    val id: BookId,
    val title: String,
    val authors: List<String>,         // may be empty
    val year: String?,
    /** González Garcés copies as of the last detail load; may be empty. */
    val shelfMarks: List<ShelfMarkModel>,
)

/** Where a copy is: call number and room, without status (ADR-033). */
data class ShelfMarkModel(
    val callNumber: String?,
    val location: String?,
)
```

- `shelfMarks` conserva el orden de `BookDetailModel.copies`. Cómo se muestran varias
  signaturas iguales o ninguna lo decide el designer.
- **Garantía de orden** (nota del 2026-12-10, sin cambio de firma). Dentro de la app el
  orden es estable: la columna `position` de `favorite_shelf_marks` guarda el índice en
  `copies` y la lectura ordena por ella. Solo cambia cuando la ficha o una comprobación
  reescriben la lista entera. Entre cargas, el orden es el del HTML del OPAC: en Koha
  18.11 es por biblioteca de origen, `enumchron`, `copynumber` y fecha de alta
  descendente. Esto está verificado en el código de la comunidad, no en la instancia. Con
  empates no hay garantía. La tarjeta de varios bloques muestra el primero
  (`ui-models.md`, 5c.4).

### `FavoritesRepository`

```kotlin
interface FavoritesRepository {
    /** Emits the full list again on every change. Saved order: manual order, new favorites on top. */
    fun observeFavorites(): Flow<List<FavoriteModel>>

    fun observeIsFavorite(id: BookId): Flow<Boolean>

    /** Saves a copy of a loaded detail. Idempotent: if already saved, nothing changes. */
    suspend fun addFavorite(book: BookDetailModel)

    /** Idempotent: removing a missing favorite does nothing. */
    suspend fun removeFavorite(id: BookId)

    /**
     * One request to opac-detail.pl (ADR-033). Main-safe.
     * Success: true if any González Garcés copy is available ("copy is available" rule,
     * section 4); false otherwise, also with no copies. Updates the stored shelf marks
     * if the book is still a favorite.
     * Failure: Network, Source or NotFound; the stored copy does not change.
     */
    suspend fun checkAvailability(id: BookId): Outcome<Boolean, CatalogError>

    /**
     * Saves the manual order (ADR-037). [orderedIds] is the full list as shown, top first.
     * Ids that are not saved are ignored. Saved favorites missing from [orderedIds]
     * (added meanwhile) stay on top, in their current order. One transaction; no request.
     * If the resulting order equals the stored one, nothing is written.
     */
    suspend fun reorderFavorites(orderedIds: List<BookId>)
}
```

- **Orden de la lista** (ADR-037; diseño `favoritos.md`, secciones 3 y 12, Approved
  2026-12-10):
  - se respeta el orden manual guardado;
  - un favorito nuevo, o uno quitado y vuelto a añadir, entra arriba;
  - el resto conserva su orden.

  Antes de ADR-037 era "el último añadido primero" (diseño del 2026-12-09).
- Ninguna operación local devuelve `Outcome`: los fallos de la base de datos no son
  errores de negocio (ADR-011) y se propagan como cualquier excepción inesperada.

### Casos de uso (ADR-003, ADR-009, ADR-035)

```kotlin
class ObserveFavoritesUseCase @Inject constructor(private val repository: FavoritesRepository) {
    operator fun invoke(): Flow<List<FavoriteModel>>
}

class ObserveIsFavoriteUseCase @Inject constructor(private val repository: FavoritesRepository) {
    operator fun invoke(id: BookId): Flow<Boolean>
}

class AddFavoriteUseCase @Inject constructor(private val repository: FavoritesRepository) {
    suspend operator fun invoke(book: BookDetailModel)
}

class RemoveFavoriteUseCase @Inject constructor(private val repository: FavoritesRepository) {
    suspend operator fun invoke(id: BookId)
}

class CheckFavoriteAvailabilityUseCase @Inject constructor(private val repository: FavoritesRepository) {
    suspend operator fun invoke(id: BookId): Outcome<Boolean, CatalogError>
}

class ReorderFavoritesUseCase @Inject constructor(private val repository: FavoritesRepository) {
    suspend operator fun invoke(orderedIds: List<BookId>)
}
```

- Solo reenvían al repositorio (coste aceptado en ADR-003 y ADR-035).
- Añadir y quitar son operaciones separadas e idempotentes, no un "alternar": dos
  pulsaciones seguidas no se anulan por carrera (ADR-035).
- `AddFavoriteUseCase` recibe el `BookDetailModel` ya cargado: añadir no hace ninguna
  petición (ADR-033).

### Reordenar favoritos ([ADR-037](adr/ADR-037-orden-manual-de-favoritos.md), Accepted 2026-12-10)

`reorderFavorites` y `ReorderFavoritesUseCase` están en las firmas de arriba. Los
implementan los pasos R1 y R2 de `ui-models.md` 7.4.

- `ReorderFavoritesUseCase` solo reenvía (ADR-003). Sin `Outcome` (fallo de base de
  datos, no de negocio; ADR-011).
- `FakeFavoritesRepository` gana `reorderFavorites`. Aplica la misma regla sobre su
  `MutableStateFlow` (los ausentes en la petición, arriba en su orden; los ids
  desconocidos se ignoran) y registra las llamadas.

### 3b.1 Portada de un favorito ([ADR-054](adr/ADR-054-portadas-en-favoritos-clave-guardada.md)) — **vigente** (2026-12-22)

> **Vigente.** ADR-054 Accepted con la opción A (palabras del usuario, transmitidas literalmente por
> la sesión principal: "Acepto ADR-054 con la opción A": solo la clave; la imagen sale de las cachés
> de 3d). Sus puntos 3 y 5 se aceptaron con la opción recomendada: "Acepto tus recomendaciones para
> las dos". Es el contrato de `:domain` del paso P1 (`ui-models.md`, 7.9).

```kotlin
// domain.model — FavoriteModel gains two fields (step P1). No default value, like BookDetailModel.
data class FavoriteModel(
    // ...existing fields unchanged (id, title, authors, year, shelfMarks)...
    /** Same meaning and rule as BookDetailModel.coverIsbn (ADR-050), as of the last detail load. Null for favorites saved before ADR-054 until refreshed. */
    val coverIsbn: String?,
    /** Same meaning and rule as BookDetailModel.localCoverId (ADR-051). Non-null only if coverIsbn is null. */
    val localCoverId: String?,
)
```

- `FavoritesRepository` y los casos de uso **no cambian de firma**. `addFavorite(book)` guarda también
  `book.coverIsbn` y `book.localCoverId`.
- `observeFavorites()` emite también cuando cambia la clave. La clave se escribe junto con las
  signaturas, así que no hay emisiones de más.
- `checkAvailability(id)` actualiza la clave si el libro sigue siendo favorito, igual que las
  signaturas. Ante un fallo no cambia nada.
- Ningún `CatalogError` nuevo: una portada que falla no es un error de dominio (3d).
- `testFixtures`: `aFavoriteModel(coverIsbn: String? = null, localCoverId: String? = null, …)`. El
  resto de construcciones (fakes, tests de `:presentation`) pasan `null`.
- **Invariante** (garantizado en `:data`, 4b.1): como mucho uno de los dos no es nulo, y
  `localCoverId`, si no es nulo, es igual a `id.value`.

## 4. Datos del catálogo (`:data`, internos; paquetes según la sección 1)

Todo lo de esta sección es `internal` y no sale de `:data`, salvo `AppInfo`.

### `AppInfo`: datos de plataforma para el User-Agent (ADR-007, ADR-008, ADR-010)
Propósito: llevar a `:data` la versión de la app y la de Android, que el User-Agent
necesita (ADR-007) y que `:data` no puede leer porque no importa `android.*` (ADR-010).

```kotlin
// data.di, public: :app creates it
data class AppInfo(
    /** versionName of the installed app, e.g. "1.0". */
    val versionName: String,
    /** Android release, e.g. "16" (Build.VERSION.RELEASE). */
    val androidVersion: String,
)
```

- Es **público** porque `:app` lo construye; es el único tipo público de `:data` aparte
  de lo que Hilt necesita. No es un modelo de negocio: no lleva sufijo `Model`
  (ADR-022) ni sale hacia `:domain` o `:presentation`.
- **Quién lo aporta:** `:app`, con un único `@Provides` en un `@Module` `internal` propio
  (`AppInfoModule`, paquete `com.javiervav.librarycatalog.di` según ADR-028,
  `@InstallIn(SingletonComponent::class)`).
  Lee `versionName` de `PackageManager` (`getPackageInfo(packageName, 0).versionName`) y
  la versión de Android de `Build.VERSION.RELEASE`. Ese `@Module` no contiene nada más:
  ni configuración de red, ni `OkHttpClient`, ni interceptores.
- **Quién lo usa:** solo el `@Provides` del `OkHttpClient` en el `@Module` de `:data`,
  que compone el User-Agent `LibraryCatalog/{versionName} (Android {versión})` y se lo
  pasa al interceptor. Ninguna otra clase de `:data` lo recibe.
- Sin `@Named` ni otros calificadores: el tipo identifica la dependencia.
- Sin `@Singleton`: se lee una vez al crear el `OkHttpClient`, que ya es `@Singleton`.

```kotlin
// :app, package com.javiervav.librarycatalog.di (specification)
@Module
@InstallIn(SingletonComponent::class)
internal object AppInfoModule {
    @Provides
    fun provideAppInfo(@ApplicationContext context: Context): AppInfo
}

// :data, data.di (specification)
@Provides
@Singleton
fun provideOkHttpClient(appInfo: AppInfo): OkHttpClient
```

### Fuente remota (ADR-005, ADR-007)

```kotlin
internal interface CatalogRemoteDataSource {
    /**
     * Throws IOException (network) or SourceException (HTTP not 2xx, unexpected HTML).
     * A redirect to opac-detail.pl (single result, ADR-030) is returned as a page with
     * that one result.
     */
    suspend fun search(query: String, offset: Int): SearchPageDto

    /**
     * Throws IOException, NotFoundException (3xx to /cgi-bin/koha/errors/404.pl,
     * ADR-033) or SourceException (any other 3xx included).
     */
    suspend fun getBookDetail(biblionumber: String): BookDetailDto
}

internal class SourceException(message: String, cause: Throwable? = null) : Exception(message, cause)

/** The OPAC redirected the detail request to errors/404.pl (ADR-033). */
internal class NotFoundException(message: String) : Exception(message)
```

- **Registro inexistente (ADR-033).** Si `getBookDetail` recibe un 3xx cuyo `Location`,
  resuelto contra la URL pedida, tiene la ruta `/cgi-bin/koha/errors/404.pl`, lanza
  `NotFoundException`. Cualquier otro 3xx sigue siendo `SourceException` (ADR-030),
  incluido `opac-blocked.pl`. En `search`, la ficha pedida tras la redirección de un
  único resultado (ADR-030) no convierte nada: si esa ficha da `NotFoundException`, la
  búsqueda la trata como `SourceException`, porque `searchBooks` nunca devuelve
  `NotFound`.

- Construye las URL de `opac-search.pl` (`idx`, `q`, `branch_group_limit=branch:BC`,
  `offset`) y `opac-detail.pl` (`biblionumber`). El parámetro `language=es-ES` lo añade el
  interceptor (ADR-007), no la fuente.
- **Índice de búsqueda ([ADR-032](adr/ADR-032-busqueda-por-palabra-clave.md)):** `idx`
  va **vacío** (`idx=`, palabra clave), igual que la web del OPAC: no se envía `idx=ti`
  ni se omite el parámetro. El HTML de respuesta es el mismo (código de
  Koha 18.11, `koha-opac.md`, sección 4), así que `parseSearchResults` no cambia.
- El `OkHttpClient` no sigue redirecciones (ADR-030). Respuesta no 2xx, incluida
  cualquier 3xx: `SourceException`, con dos excepciones: la redirección a
  `errors/404.pl` en `getBookDetail` (`NotFoundException`, ADR-033, más abajo) y esta
  de `search`:
- **Búsqueda con un único resultado (ADR-030).** Koha responde 3xx hacia
  `opac-detail.pl` (`koha-opac.md`, sección 4). Si `search` recibe un 3xx cuyo
  `Location`, resuelto contra la URL pedida (`response.request.url.resolve(...)`), tiene
  la ruta `/cgi-bin/koha/opac-detail.pl` y un `biblionumber` no vacío:
  1. Pide esa ficha por el mismo camino que `getBookDetail(biblionumber)` (URL construida
     por la fuente; `language` lo añade el interceptor).
  2. Devuelve `SearchPageDto(results = listOf(detail.toSearchResultDto()),
     hasNextPage = false, totalCount = 1)`.
  3. El `biblionumber` es el de `Location`, no uno leído del HTML.
  Un 3xx sin `Location`, con un `Location` ilegible o hacia otra ruta es
  `SourceException`. Los errores de la petición de ficha se propagan igual
  (`IOException` o `SourceException`).
- Parsea en el dispatcher con calificador `@DefaultDispatcher` (ADR-008).

### Parsers (ADR-005)

```kotlin
internal fun parseSearchResults(html: String): SearchPageDto
internal fun parseBookDetail(html: String): BookDetailDto
```

- Funciones puras. Lanzan `SourceException` si falta la estructura esperada.
- `parseSearchResults` omite los resultados sin título o sin `biblionumber`; si la
  página tenía resultados y todos se omiten, lanza `SourceException`. Los datos menores
  ausentes (autor, año, editorial, total) quedan vacíos o `null`.
- `parseBookDetail` lanza `SourceException` si falta el título **o el `biblionumber`**.
  El `biblionumber` se lee de `input[name=biblionumber]` y, si falta, del `title` de
  `abbr.unapi-id` (`koha:biblionumber:{id}`); si no está en ninguno de los dos, la
  página es `SourceException` aunque tenga título. Motivo: es un dato crítico (igual
  que en la lista, sección 5) y su ausencia indica un cambio de plantilla o una página
  que no es una ficha; `BookDetailDto.biblionumber` no admite `null`. En la búsqueda
  con un único resultado el `biblionumber` del resultado es el de `Location` (ver
  arriba), pero la ficha sin `biblionumber` sigue siendo `SourceException`: se usa el
  mismo parser y la misma regla en los dos caminos. Es el único parser de ficha: lo
  usan `getBookDetail` y la búsqueda con un único resultado (ADR-030).
- Selectores según `koha-opac.md`: clases CSS, `schema.org` y COinS antes que textos.

### DTO

```kotlin
internal data class SearchPageDto(
    val results: List<SearchResultDto>,
    val hasNextPage: Boolean,
    val totalCount: Int?,           // null if the total sentence is missing or unreadable
)

internal data class SearchResultDto(
    val biblionumber: String,
    val title: String,
    val authors: List<String>,
    val rawDate: String?,           // e.g. ", 2005" from COinS
    val availableAtTargetLibrary: Boolean,
)

internal data class BookDetailDto(
    val biblionumber: String,
    val title: String,
    val authors: List<String>,
    val rawDate: String?,
    val publisher: String?,
    val isbns: List<String>,
    val summary: String?,
    val items: List<ItemDto>,
)

internal data class ItemDto(
    val homeLibrary: String,        // td.location span (visible name)
    val shelvingLocation: String?,  // span.shelvingloc
    val callNumber: String?,        // td.call_no
    val availability: String?,      // schema.org InStock / OutOfStock
    val statusClass: String?,       // available, checkedout, ...
    val statusLabel: String?,
    val dueDate: String?,
)
```

### Repositorio

```kotlin
internal class DefaultCatalogRepository @Inject constructor(
    private val remote: CatalogRemoteDataSource,
) : CatalogRepository
```

- Convierte excepciones en `Outcome` con una función auxiliar `internal` (ADR-011):
  `CancellationException` se relanza; `IOException` → `CatalogError.Network`;
  `SourceException` → `CatalogError.Source`; `NotFoundException` →
  `CatalogError.NotFound` (solo en `getBookDetail`, ADR-033).
- Calcula `offset = page * 20` (tamaño de página del OPAC).
- Filtra los ejemplares de la Biblioteca González Garcés y convierte DTO en modelos de
  dominio (normalización del año, estado de cada ejemplar) con las funciones de
  conversión siguientes.

### Conversiones DTO → dominio (ADR-022)

```kotlin
// data.model, internal and pure
internal fun SearchPageDto.toModel(): SearchPageModel
internal fun SearchResultDto.toModel(): BookSummaryModel
internal fun BookDetailDto.toModel(): BookDetailModel   // keeps only González Garcés items
internal fun ItemDto.toModel(): BookCopyModel

// data.model, internal and pure: DTO -> DTO for a single-result search (ADR-030)
internal fun BookDetailDto.toSearchResultDto(): SearchResultDto
```

- `toSearchResultDto()` copia `biblionumber`, `title`, `authors` y `rawDate`, y calcula
  `availableAtTargetLibrary` = algún ejemplar de la biblioteca objetivo está disponible.
- **Reglas compartidas (ADR-030), definidas una sola vez** en `data.model` (`internal`,
  puras). Nombres a criterio del developer.
  - "El ejemplar es de la biblioteca objetivo": compara `homeLibrary` con el nombre de la
    biblioteca objetivo, que vive en una única constante `internal`. Hoy es
    `TARGET_LIBRARY_NAME`, privada en `SearchResultsParser.kt`; la usan también
    `parseSearchResults` y esta regla.
  - "El ejemplar está disponible" (`ItemDto.isAvailable()`): **las dos señales a la
    vez**, `availability == "InStock"` (token de `schema.org` de
    `link[property=availability]`) **y** `statusClass == "available"` (clase de
    `span.item-status`), según `koha-opac.md`, sección 5. Si falta cualquiera de las
    dos o no coinciden, el ejemplar no está disponible. Es la opción más prudente:
    nunca muestra "disponible" un ejemplar que no se puede prestar (decidido por el
    usuario, 2026-12-09, `docs/open-questions.md`).
  - `ItemDto.toModel()` (7.2, paso 3) devuelve `CopyStatusModel.Available` si y solo si
    `isAvailable()` es cierto; no repite ni reescribe la condición.
  - **Ejemplares no disponibles** (`isAvailable()` falso), en este orden (decidido por
    el usuario, 2026-12-09: "Confirmo tu recomendación, pásalo al architect"):
    1. Si `statusClass == "checkedout"` (comparación exacta, como en
       `available`): `CopyStatusModel.CheckedOut(dueDate)`, con `dueDate` tal cual si
       tiene texto y `null` si falta o está en blanco. Da igual el valor de
       `availability`.
    2. En cualquier otro caso (otra clase, clase ausente, o `available` sin
       `InStock`): `CopyStatusModel.Unavailable(label)`, con `label` = `statusLabel`
       tal cual si tiene texto (sin traducir ni reescribir, `ficha.md`).
    3. Si `statusLabel` falta o está en blanco: `label = "No disponible"` (texto de
       reserva aprobado por el usuario, 2026-12-09: "Aprobado "No disponible", relanza
       el paso 3"). Vive en una única constante `internal` de `data.model` (nombre a
       criterio del developer); no hay otro texto de reserva. Es la única cadena
       visible que fija `:data`: va como constante y no como recurso porque
       `Unavailable.label` es `String` no nulo en `:domain` y `:data` no usa recursos
       de Android (ADR-010).
    Como `ficha.md` muestra la etiqueta de "Otro estado" tal cual, el usuario ve
    "No disponible" con el icono de bloqueo y el tono neutro de ese estado.
  - **Provisional**: la única ficha real guardada (`detail-1803751.html`) solo tiene
    ejemplares con las dos señales de acuerdo (InStock + `available`, OutOfStock +
    `checkedout`), así que no distingue esta regla de "una u otra" o de una sola
    señal. Se revisa cuando haya una ficha guardada con ejemplares no prestables, en
    tránsito, perdidos o reservados; cambiarla no afecta a `:domain`. El reparto
    entre `CheckedOut` y `Unavailable` es igual de **provisional** (solo se ha
    observado OutOfStock + `checkedout`, etiqueta "Prestado", con fecha) y se revisa
    con la misma condición.
  - Las usan `BookDetailDto.toModel()` (filtro), `ItemDto.toModel()` (estado) y
    `toSearchResultDto()` (disponibilidad), para que la lista y la ficha no discrepen.
- Supuesto no verificado (ADR-030): "Dispoñible(s) para préstamo" en la lista equivale a
  esta regla en la ficha.
- Cada una tiene su test en `:data/src/test`. Si una regla necesita datos externos al
  DTO (por ejemplo, el nombre de la biblioteca objetivo), se pasan como parámetro.

## 4b. Datos de favoritos (`:data`, internos; ADR-033, ADR-034, ADR-035)

Todo `internal`. Room 3 solo en `data.datasource.local` y en el `@Module` (ADR-034).

### Fuente local

```kotlin
// data.datasource.local
internal interface FavoritesLocalDataSource {
    /** Saved order (position key descending): manual order, new favorites on top. Emits again on every change. */
    fun observeAll(): Flow<List<FavoriteWithShelfMarks>>
    fun observeIsFavorite(biblionumber: String): Flow<Boolean>
    /** Insert-or-ignore: an existing favorite keeps its data and its position. */
    suspend fun insert(favorite: FavoriteWithShelfMarks)
    suspend fun delete(biblionumber: String)
    /** Replaces the shelf marks only if the favorite exists; otherwise does nothing. */
    suspend fun replaceShelfMarksIfFavorite(biblionumber: String, shelfMarks: List<ShelfMarkEntity>)
    /** Rewrites the position key in one transaction (ADR-037). See mergeOrder. */
    suspend fun reorder(orderedIds: List<String>)
}
```

- Esquema (versión 1; nombres de tablas y columnas a criterio del developer):
  - `favorites`: `biblionumber` (clave primaria), `title`, `year` (nulo) y la clave de
    posición `addedOrder` (ADR-037; ver "Reordenar en la fuente local"). El
    insert-or-ignore no la altera.
  - `favorite_authors`: `biblionumber`, posición y nombre.
  - `favorite_shelf_marks`: `biblionumber`, posición, `callNumber` (nulo) y `location`
    (nulo).
  - Las dos tablas hijas con clave foránea a `favorites` y borrado en cascada. Autores y
    signaturas en tablas propias, no en una columna con separador ni en JSON (evita
    `kotlinx-serialization-json`, que no está aprobada).
  - `replaceShelfMarksIfFavorite`, `insert` y `reorder` son transacciones únicas.
- `FavoriteWithShelfMarks` (entidad con sus relaciones) y `ShelfMarkEntity` viven en
  `data.datasource.local` y no salen de `:data` (ADR-003). Nombres a criterio del
  developer.

#### Reordenar en la fuente local ([ADR-037](adr/ADR-037-orden-manual-de-favoritos.md), Accepted 2026-12-10)

`reorder` está en la interfaz de arriba. Función pura de la regla:

```kotlin
// data.datasource.local
/**
 * Final order, top first: saved ids missing from [requested] first (current order), then the
 * ids of [requested] that are saved, in the requested order. Unknown ids are ignored;
 * a repeated id counts once (first occurrence). Pure.
 */
internal fun mergeOrder(current: List<String>, requested: List<String>): List<String>
```

- **Esquema sin cambios** (versión 1; el JSON exportado no cambia). La columna
  `addedOrder` pasa a ser la **clave de posición**:
  - cuanto mayor, más arriba;
  - `insert` sigue usando `MAX + 1` (lo nuevo, arriba);
  - `reorder` la reescribe con n…1.

  Antes de ADR-037 la columna era "un orden de inserción que no cambia al actualizar".
  El nombre ya no describe su uso: lo explican el KDoc de la entidad y este documento.
  Renombrar solo la propiedad Kotlin con `@ColumnInfo(name = "addedOrder")` queda a
  criterio del developer, siempre que el JSON no cambie.
- **DAO:** una `@Transaction` hace cuatro cosas:
  - lee los ids con `ORDER BY addedOrder DESC`;
  - calcula `mergeOrder`;
  - si el resultado es igual al orden leído, no escribe (no hay emisión);
  - si no, actualiza la clave de cada id (`UPDATE ... WHERE biblionumber = :id`).
  
  `replaceShelfMarksIfFavorite` no toca la clave.
- **Repositorio:** `reorderFavorites(ids)` llama a `local.reorder(ids.map { it.value })`.
- **Tests:**
  - `mergeOrder`, una prueba por regla: el mismo orden, mover arriba y abajo, id
    desconocido, id repetido, guardado ausente en la petición (va arriba), lista vacía;
  - el repositorio reenvía los ids en orden.

  `FakeFavoritesLocalDataSource.reorder` usa `mergeOrder`. El DAO sigue sin tests
  (ADR-034).

### Repositorio

```kotlin
// data.repository
internal class DefaultFavoritesRepository @Inject constructor(
    private val local: FavoritesLocalDataSource,
    private val remote: CatalogRemoteDataSource,
) : FavoritesRepository
```

- `addFavorite(book)`: convierte `BookDetailModel` a entidad (`copies` →
  `ShelfMarkEntity` con `callNumber` y `location`, mismo orden) y llama a `insert`.
- `checkAvailability(id)`: `remote.getBookDetail(id.value)`; filtra los ejemplares de la
  biblioteca objetivo y calcula la disponibilidad con las **reglas compartidas** de la
  sección 4 (no las repite); llama a `replaceShelfMarksIfFavorite` (lista vacía si no
  hay ejemplares) y devuelve `Success(disponible)`. Excepciones a `CatalogError` con la
  misma función auxiliar que `DefaultCatalogRepository` (sección 4), incluida
  `NotFoundException` → `NotFound`.
- Conversiones entidad → dominio (`toModel()`, ADR-022) en `data.datasource.local` o
  `data.model`, `internal` y puras, con su test.

### Cambio en `DefaultCatalogRepository` (ADR-033, ADR-035)

```kotlin
internal class DefaultCatalogRepository @Inject constructor(
    private val remote: CatalogRemoteDataSource,
    private val favoritesLocal: FavoritesLocalDataSource,
) : CatalogRepository
```

- Tras cargar con éxito una ficha, llama a `favoritesLocal.replaceShelfMarksIfFavorite`
  con sus ejemplares de la González Garcés, sin petición extra. Si el libro no es
  favorito, no cambia nada. `searchBooks` no toca la fuente local.

### Inyección (ADR-008, ADR-034)
- En el `@Module` de `:data`: `@Provides @Singleton` de la base de datos
  (`Room.databaseBuilder` con `@ApplicationContext` y `setDriver(AndroidSQLiteDriver())`),
  `@Provides` del DAO y `@Binds` de `FavoritesLocalDataSource` y `FavoritesRepository`.

### Tests (ADR-012)
- `:domain/src/testFixtures`: `FakeFavoritesRepository` (con `MutableStateFlow`,
  resultado de `checkAvailability` configurable) y `aFavoriteModel()`.
- `:data/src/test`: `FakeFavoritesLocalDataSource`; tests de `DefaultFavoritesRepository`
  (añadir, quitar, comprobar con disponible, no disponible, sin ejemplares, `Network`,
  `Source`, `NotFound`, y que las signaturas solo se actualizan si sigue siendo
  favorito) y del cambio en `DefaultCatalogRepository`. El DAO no tiene tests unitarios
  (ADR-034).

### 4b.1 Clave de portada en la fuente local ([ADR-054](adr/ADR-054-portadas-en-favoritos-clave-guardada.md)) — **vigente** (2026-12-22)

> **Vigente.** ADR-054 Accepted con la opción A en los siete puntos. El punto 3 (clave al cargar la
> ficha y al comprobar, sin peticiones nuevas) se aceptó con "Acepto tus recomendaciones para las
> dos". Contrato de `:data` de los pasos P1 y P2 (`ui-models.md`, 7.9).

**Esquema, versión 2 (paso P1; ADR-054, punto 2):**
- `favorites` gana `coverIsbn` (`TEXT`, nula) y `localCoverId` (`TEXT`, nula), sin `defaultValue`.
  Las tablas hijas no cambian.
- `@Database(version = 2, autoMigrations = [AutoMigration(from = 1, to = 2)], exportSchema = true)`,
  sin `AutoMigrationSpec`.
- `data/schemas/.../FavoritesDatabase/2.json`, generado por el compilador, se sube en el mismo commit;
  `1.json` no se toca.
- Nunca `fallbackToDestructiveMigration*`.
- Si `@AutoMigration` no compila con Room 3.0.3: `Migration(1, 2)` manual con
  `ALTER TABLE favorites ADD COLUMN coverIsbn TEXT` y lo mismo para `localCoverId`, registrada en
  `Room.databaseBuilder(...).addMigrations(...)`. `2.json` debe salir igual (Minor del developer; lo
  comprueba el reviewer).

```kotlin
// data.datasource.local
@Entity(tableName = "favorites")
internal data class FavoriteEntity(
    @PrimaryKey val biblionumber: String,
    val title: String,
    val year: String?,
    val addedOrder: Long,
    val coverIsbn: String?,     // ADR-054; NULL for rows migrated from version 1
    val localCoverId: String?,  // ADR-054; NULL for rows migrated from version 1
)

internal interface FavoritesLocalDataSource {
    // ...observeAll, observeIsFavorite, insert, delete, reorder unchanged...
    /**
     * Step P2 (ADR-054, point 3). Replaces replaceShelfMarksIfFavorite: in ONE transaction and only
     * if the favorite exists, replaces its shelf marks and sets its cover key (both columns, also to
     * null). Otherwise does nothing.
     */
    suspend fun refreshFromDetailIfFavorite(
        biblionumber: String,
        shelfMarks: List<ShelfMarkEntity>,
        coverIsbn: String?,
        localCoverId: String?,
    )
    // replaceShelfMarksIfFavorite: REMOVED in P2 (its two callers move to the new function)
}

// data.model, CoverRules.kt — pure (step P1; ADR-054, point 4)
/**
 * Cover key of a stored favorite, with today's rules and switches: coverIsbn = normalizeCoverIsbn(stored)
 * if [coversEnabled], else null; localCoverId = localCoverIdFor(coverIsbn, hasLocalCoverSlot =
 * (storedLocalCoverId == biblionumber), biblionumber, enabled = coversEnabled && localCoversEnabled).
 */
internal fun storedFavoriteCoverKey(
    storedCoverIsbn: String?,
    storedLocalCoverId: String?,
    biblionumber: String,
    coversEnabled: Boolean = COVERS_ENABLED,
    localCoversEnabled: Boolean = LOCAL_COVERS_ENABLED,
): Pair<String?, String?>   // (coverIsbn, localCoverId); the developer may use a small internal data class instead (Minor)
```

- **DAO (P2):** `@Query("UPDATE favorites SET coverIsbn = :coverIsbn, localCoverId = :localCoverId
  WHERE biblionumber = :biblionumber")` y una `@Transaction open suspend fun
  refreshFromDetailIfFavorite(...)` en cuatro pasos:
  1. Si no es favorito, termina.
  2. Borra las signaturas.
  3. Inserta las nuevas.
  4. Actualiza la clave.

  `insert` (insert-or-ignore) guarda la clave al añadir; un favorito ya guardado conserva lo suyo,
  como hoy.
- **Conversiones (P1):**
  - `BookDetailModel.toFavoriteWithShelfMarks()` copia `coverIsbn` y `localCoverId` a la entidad.
  - `FavoriteWithShelfMarks.toModel()` los lee con `storedFavoriteCoverKey(...)`, nunca tal cual.
- **Repositorios (P2):**
  - `DefaultCatalogRepository.getBookDetail`, tras el éxito, llama a
    `refreshFromDetailIfFavorite(id.value, detail.copies.toShelfMarkEntities(id.value),
    detail.coverIsbn, detail.localCoverId)`, con el `BookDetailModel` ya convertido.
  - `DefaultFavoritesRepository.checkAvailability`, tras el éxito, hace lo mismo con las signaturas
    de hoy y la clave de `detail.toModel()` (la misma conversión que usa la ficha). Así la clave
    coincide con la de la ficha (ADR-050 y ADR-051).
  - Con `Network`, `Source` o `NotFound` no se escribe nada (como hoy).
- **Ninguna petición nueva**: la clave sale de la petición que ya se hace (ADR-054, punto 3).
- **Casos límite** de `storedFavoriteCoverKey` (la tabla es la regla; ISBN de 3d):

| `storedCoverIsbn` | `storedLocalCoverId` | `biblionumber` | Interruptores | Resultado `(coverIsbn, localCoverId)` |
|-------------------|----------------------|----------------|---------------|----------------------------------------|
| `null` | `null` (fila migrada de la versión 1) | `"1567555"` | encendidos | `(null, null)` |
| `"9788415628071"` | `null` | `"1567555"` | encendidos | `("9788415628071", null)` |
| `null` | `"1567555"` | `"1567555"` | encendidos | `(null, "1567555")` |
| `"9788415628071"` | `"1567555"` (no debería darse) | `"1567555"` | encendidos | `("9788415628071", null)`: gana el ISBN |
| `null` | `"961610"` (distinto del `biblionumber`) | `"1567555"` | encendidos | `(null, null)` |
| `"9788484314749"` (control erróneo) | `null` | `"1567555"` | encendidos | `(null, null)` |
| `"9788415628071"` | `null` | `"1567555"` | `coversEnabled = false` | `(null, null)` |
| `null` | `"1567555"` | `"1567555"` | `localCoversEnabled = false` | `(null, null)` |

- **Tests (ADR-012; sin red, sin base de datos real):**
  - la tabla anterior;
  - `toFavoriteWithShelfMarks` copia la clave;
  - `toModel` usa la regla;
  - `FakeFavoritesLocalDataSource.refreshFromDetailIfFavorite` (no hace nada si no es favorito;
    sustituye signaturas y clave si lo es);
  - `DefaultCatalogRepository` (la ficha de un favorito escribe signaturas y clave; la de un no
    favorito no escribe; un fallo no escribe);
  - `DefaultFavoritesRepository` (`addFavorite` guarda la clave; `checkAvailability` con éxito la
    actualiza, también a `null`; con `Network`, `Source` o `NotFound` no).

  El DAO y la migración siguen sin tests unitarios (ADR-034; `room3-testing` sería una dependencia
  nueva).

## 3c. Dominio de tarjetas de socio (`:domain`; ADR-041 y ADR-043)

> **Vigente (2026-12-11).** Según [ADR-041](adr/ADR-041-almacenamiento-de-tarjetas-de-socio.md)
> y [ADR-043](adr/ADR-043-preparar-y-mostrar-la-imagen.md) (Accepted). Diseño: [tarjeta-de-socio.md](../design/screens/tarjeta-de-socio.md)
> (Approved 2026-12-11). Paquetes según la sección 1: `domain.model`, `domain.error`,
> `domain.repository` y `domain.usecase`.

### Modelos y reglas

```kotlin
// domain.model
/** Id of a saved member card. Generated by :data (random UUID as text). */
data class MemberCardId(val value: String)

data class MemberCardModel(
    val id: MemberCardId,
    /** Trimmed, 1..MAX_NAME_LENGTH characters; repeated names are allowed. */
    val name: String,
    /**
     * Absolute path of the app's private copy of the image (ADR-041). A new path for every
     * image written (never overwritten in place). The UI only reads it.
     */
    val imagePath: String,
)

/** An image already copied (and reduced if needed) by :data, not yet saved as a card (ADR-043). */
data class PreparedImageModel(val path: String)

object MemberCardRules {
    const val MAX_CARDS = 5
    const val MAX_NAME_LENGTH = 24

    /** The name to save: [name] trimmed, or null if it is blank or longer than MAX_NAME_LENGTH. Pure. */
    fun normalizeName(name: String): String?
}
```

- Longitud en caracteres de `String` (unidades UTF-16), igual que el límite del campo de
  texto en la UI (`InputTransformation.maxLength(24)`). Un emoji puede contar 2.
- El orden es el **de alta** (diseño, sección 3): la primera a la izquierda, sin reordenar.

### `MemberCardError` (ADR-011)

```kotlin
// domain.error
sealed interface MemberCardError {
    /** The chosen file is not an image, is damaged or cannot be read (also: no permission). */
    data object ImageUnreadable : MemberCardError
    /** There are already MemberCardRules.MAX_CARDS cards. */
    data object LimitReached : MemberCardError
    /** Blank, or longer than MAX_NAME_LENGTH after trimming. */
    data object InvalidName : MemberCardError
    /** The card no longer exists. */
    data object NotFound : MemberCardError
    /** The app's own copy could not be written (for example, storage full). */
    data object StorageFailed : MemberCardError
}
```

### `MemberCardRepository`

```kotlin
// domain.repository
interface MemberCardRepository {
    /** Order of addition, oldest first. Emits the full list again on every change. */
    fun observeCards(): Flow<List<MemberCardModel>>

    /** The last card shown (ADR-041, point 4), or null if none or no longer saved. */
    suspend fun getLastShownCardId(): MemberCardId?

    /** Remembers the card shown. Does not make observeCards emit. Unknown id: no effect. */
    suspend fun setLastShownCard(id: MemberCardId)

    /**
     * Copies [sourceUri] (content URI as text, ADR-042) into private storage, validates it and
     * reduces it if over the limits (ADR-043). Deletes any previous prepared image. Main-safe.
     * Failure: ImageUnreadable or StorageFailed.
     */
    suspend fun prepareImage(sourceUri: String): Outcome<PreparedImageModel, MemberCardError>

    /**
     * Saves a new card at the end, in one transaction with the MAX_CARDS check (ADR-041,
     * point 3). [name] is already normalized. On any failure nothing is saved and the
     * prepared file is deleted.
     * Failure: LimitReached, StorageFailed, or ImageUnreadable if [image] no longer exists.
     */
    suspend fun addCard(name: String, image: PreparedImageModel): Outcome<MemberCardId, MemberCardError>

    /** [name] is already normalized. Failure: NotFound. */
    suspend fun renameCard(id: MemberCardId, name: String): Outcome<Unit, MemberCardError>

    /**
     * Prepares [sourceUri] (as prepareImage) and swaps the card's image, keeping name and
     * position (design, state 5). The old file is deleted after the swap.
     * Failure: ImageUnreadable, StorageFailed or NotFound; the card does not change.
     */
    suspend fun replaceImage(id: MemberCardId, sourceUri: String): Outcome<Unit, MemberCardError>

    /** Idempotent: deleting a missing card does nothing. Deletes the row and then its file. */
    suspend fun deleteCard(id: MemberCardId)
}
```

- Las operaciones de base de datos sin regla de negocio (`deleteCard`,
  `setLastShownCard`, `getLastShownCardId`) no devuelven `Outcome`: un fallo de la base de
  datos se propaga como excepción inesperada, como en favoritos (sección 3b).

### Casos de uso (ADR-003, ADR-009)

```kotlin
class ObserveMemberCardsUseCase @Inject constructor(private val repository: MemberCardRepository) {
    operator fun invoke(): Flow<List<MemberCardModel>>
}
class GetLastShownMemberCardUseCase @Inject constructor(private val repository: MemberCardRepository) {
    suspend operator fun invoke(): MemberCardId?
}
class SetLastShownMemberCardUseCase @Inject constructor(private val repository: MemberCardRepository) {
    suspend operator fun invoke(id: MemberCardId)
}
class PrepareMemberCardImageUseCase @Inject constructor(private val repository: MemberCardRepository) {
    suspend operator fun invoke(sourceUri: String): Outcome<PreparedImageModel, MemberCardError>
}
/** Normalizes [name] with MemberCardRules; InvalidName without calling the repository. */
class AddMemberCardUseCase @Inject constructor(private val repository: MemberCardRepository) {
    suspend operator fun invoke(name: String, image: PreparedImageModel): Outcome<MemberCardId, MemberCardError>
}
/** Normalizes [name] with MemberCardRules; InvalidName without calling the repository. */
class RenameMemberCardUseCase @Inject constructor(private val repository: MemberCardRepository) {
    suspend operator fun invoke(id: MemberCardId, name: String): Outcome<Unit, MemberCardError>
}
class ReplaceMemberCardImageUseCase @Inject constructor(private val repository: MemberCardRepository) {
    suspend operator fun invoke(id: MemberCardId, sourceUri: String): Outcome<Unit, MemberCardError>
}
class DeleteMemberCardUseCase @Inject constructor(private val repository: MemberCardRepository) {
    suspend operator fun invoke(id: MemberCardId)
}
```

- Solo `AddMemberCardUseCase` y `RenameMemberCardUseCase` tienen lógica: validan el nombre
  con `MemberCardRules.normalizeName` (regla de negocio en `:domain`); el resto reenvía
  (ADR-003).
- `testFixtures`: `FakeMemberCardRepository` (`MutableStateFlow` de la lista, última vista,
  resultados configurables de `prepareImage`, `addCard` y `replaceImage`, aplica el límite
  de 5 y registra las llamadas) y `aMemberCardModel()`.

### Casos límite

| Caso | Resultado |
|------|-----------|
| Nombre vacío, solo espacios o de más de 24 caracteres tras recortar | `Failure(InvalidName)`; no se llama al repositorio (la UI ya desactiva "Guardar") |
| Nombre con espacios alrededor | Se guarda recortado |
| Nombre repetido | Se guarda (diseño, sección 6.3) |
| Añadir con 5 tarjetas (también dos guardados casi a la vez) | `Failure(LimitReached)`; nada guardado; la copia preparada se borra (ADR-041, punto 3) |
| Archivo que no es imagen, dañado, URI sin permiso o ilegible | `Failure(ImageUnreadable)` |
| Imagen enorme | Se reduce (potencias de 2) hasta 4096 px de lado y 16,7 MP; nunca se rechaza por tamaño (ADR-043) |
| Almacenamiento lleno al copiar o guardar | `Failure(StorageFailed)`; nada guardado |
| La imagen preparada ya no existe al guardar | `Failure(ImageUnreadable)` |
| Renombrar o sustituir la imagen de una tarjeta borrada | `Failure(NotFound)` |
| Borrar una tarjeta que no existe | Nada cambia |
| Fichero de una tarjeta borrado o dañado fuera de la app | La lista la sigue emitiendo; la pantalla muestra el estado 5 al no poder decodificarlo |
| Última vista que ya no existe | `getLastShownCardId()` devuelve `null` |

## 4c. Datos de tarjetas de socio (`:data`, internos; ADR-041 y ADR-043)

> **Vigente (2026-12-11).** ADR-041 y ADR-043 Accepted. Todo
> `internal` en `data.datasource.local`, salvo el repositorio (`data.repository`) y el
> `@Module` (`data.di`).

### Base de datos propia (ADR-041, punto 1)

```kotlin
// data.datasource.local
@Database(entities = [MemberCardEntity::class, LastShownMemberCardEntity::class], version = 1, exportSchema = true)
internal abstract class MemberCardsDatabase : RoomDatabase() {
    abstract fun memberCardsDao(): MemberCardsDao
}
```

- Fichero `member_cards.db` (no `favorites.db`). JSON del esquema en `data/schemas/`
  (subido al repositorio). Versión 1; sin migraciones destructivas.
- Esquema (nombres de tablas y columnas a criterio del developer):
  - `member_cards`: `id` (texto, clave primaria), `name`, `imageFile` (solo el nombre del
    fichero, no la ruta) y `position` (entero; `MAX + 1` al insertar; orden de alta,
    ascendente).
  - `last_shown_member_card`: una sola fila (clave fija) con `cardId` (texto, nulo). Sin
    clave foránea: un id ausente se trata como `null` al leer.

### Fuente local

```kotlin
internal interface MemberCardsLocalDataSource {
    /** Order of addition (position ascending). Emits again on every change of member_cards. */
    fun observeAll(): Flow<List<MemberCardEntity>>
    /** One transaction: inserts at the end only if there are fewer than [maxCards]. Returns false otherwise. */
    suspend fun insertIfBelowLimit(id: String, name: String, imageFile: String, maxCards: Int): Boolean
    /** Returns false if the card does not exist. */
    suspend fun rename(id: String, name: String): Boolean
    /** Swaps the file name; returns the previous one, or null if the card does not exist. */
    suspend fun replaceImageFile(id: String, imageFile: String): String?
    /** Returns the deleted card's file name, or null if it did not exist. */
    suspend fun delete(id: String): String?
    suspend fun imageFiles(): Set<String>
    /** Null if none or if the id is no longer in member_cards. */
    suspend fun lastShownId(): String?
    suspend fun setLastShownId(id: String)
}
```

### Ficheros de imagen (ADR-041, punto 2; solo `java.io`)

```kotlin
/** Where the files live. Built by the @Module from context.noBackupFilesDir. */
internal data class MemberCardDirectories(val cards: File, val pending: File)

/** Private image files. java.io only: tested in the JVM with a temporary folder (JUnit TemporaryFolder). */
internal interface MemberCardImageStore {
    /** Empties [MemberCardDirectories.pending] and returns a new, unique file there (not created). */
    fun newPendingFile(): File
    /** Moves [pending] into the cards directory under a new unique name; returns that name. Throws IOException. */
    fun promote(pending: File): String
    fun cardFile(fileName: String): File
    /** Idempotent. */
    fun delete(fileName: String)
    /** Deletes the files of the cards directory not in [referenced], and every pending file except [keep]. */
    fun deleteUnreferenced(referenced: Set<String>, keep: File? = null)
}
```

- Directorios: `noBackupFilesDir/member_cards/` (tarjetas) y
  `noBackupFilesDir/member_card_pending/` (imágenes preparadas). Ambos fuera de la copia de
  seguridad siempre (ADR-041, punto 5).
- Cada fichero escrito tiene un nombre nuevo (por ejemplo, un UUID); nunca se sobrescribe
  uno existente, así la UI vuelve a decodificar cuando cambia `imagePath`.

### Preparador de la imagen (ADR-043; única clase de `:data` con `android.graphics`)

```kotlin
/** Thrown for any failure reading or decoding the source (not an image, damaged, no permission). */
internal class UnreadableImageException(cause: Throwable? = null) : Exception(cause)

internal interface MemberCardImagePreparer {
    /**
     * Copies [sourceUri] into [target], validates it and, if over the limits, rewrites [target]
     * as a reduced PNG (ADR-043, point 2). Runs on the injected IO dispatcher.
     * Throws UnreadableImageException (source) or IOException (writing [target]).
     */
    suspend fun prepare(sourceUri: String, target: File)
}

/** Smallest power of 2 that leaves the long side <= MAX_LONG_SIDE_PX and width * height <= MAX_PIXELS. Pure. */
internal fun sampleSizeFor(width: Int, height: Int): Int

internal const val MAX_LONG_SIDE_PX = 4096
internal const val MAX_PIXELS = 4096 * 4096
```

- `AndroidMemberCardImagePreparer` (implementación): `ContentResolver.openInputStream(Uri.parse(sourceUri))`
  copiado a `target`; `BitmapFactory` con `inJustDecodeBounds` y después con
  `inSampleSize = sampleSizeFor(…)`; si `inSampleSize > 1`, `Bitmap.compress(PNG, 100, …)`
  sobre un fichero nuevo que sustituye a `target`. Un `null` de `BitmapFactory`, dimensiones
  no válidas, `FileNotFoundException` o `SecurityException` al abrir el URI →
  `UnreadableImageException`. Recicla el `Bitmap` al terminar. Sin tests unitarios (necesita
  el framework); lo cubre la comprobación manual de M12.

### Repositorio

```kotlin
// data.repository
internal class DefaultMemberCardRepository @Inject constructor(
    private val local: MemberCardsLocalDataSource,
    private val images: MemberCardImageStore,
    private val preparer: MemberCardImagePreparer,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : MemberCardRepository
```

- `observeCards()`: `local.observeAll()` → `MemberCardModel` con
  `imagePath = images.cardFile(imageFile).absolutePath` (conversión `toModel()` pura,
  ADR-022).
- `prepareImage(uri)`: `images.newPendingFile()` → `preparer.prepare(uri, file)` →
  `Success(PreparedImageModel(file.absolutePath))`. Si falla, borra el fichero.
- `addCard(name, image)`: si el fichero de `image` no existe → `ImageUnreadable`;
  `images.promote(file)` → `local.insertIfBelowLimit(newId, name, fileName, MAX_CARDS)`; si
  devuelve `false` → borra el fichero promovido y `LimitReached`; si no, `Success(id)`.
- `replaceImage(id, uri)`: prepara como `prepareImage`, promueve, `local.replaceImageFile`;
  si devuelve `null` → borra el promovido y `NotFound`; si no, borra el fichero anterior.
- `deleteCard(id)`: `local.delete(id)` y, si había fichero, `images.delete(…)`.
- Tras un `addCard`, `replaceImage` o `deleteCard` con éxito, el repositorio llama a
  `images.deleteUnreferenced(local.imageFiles())` (huérfanos de un cierre a mitad o de una
  imagen preparada y no guardada; ADR-041, punto 6). Un fallo de esa limpieza no cambia el
  resultado de la operación.
- Excepciones a `MemberCardError` con una función auxiliar `internal` propia (ADR-011):
  `UnreadableImageException` → `ImageUnreadable`; `IOException` → `StorageFailed`;
  `CancellationException` se relanza. Nunca `Exception` ni `Throwable`.
- Todo el trabajo de ficheros en `ioDispatcher`.

### Inyección (ADR-008, ADR-041, ADR-043)
- En el `@Module` de `:data`: `@Provides @Singleton` de `MemberCardsDatabase`
  (`Room.databaseBuilder(context, "member_cards.db")` con `setDriver(AndroidSQLiteDriver())`),
  `@Provides` del DAO, `@Provides` de `MemberCardDirectories` (desde
  `context.noBackupFilesDir`), `@Provides` de `ContentResolver`
  (`context.contentResolver`), `@Provides @IoDispatcher` de `Dispatchers.IO`; `@Binds` de
  `MemberCardsLocalDataSource`, `MemberCardImageStore`, `MemberCardImagePreparer` y
  `MemberCardRepository`. El `Context` (con `@ApplicationContext`) solo en esos
  `@Provides`.

### Copias de seguridad (ADR-041, punto 5; ficheros de `:app`)
- `app/src/main/res/xml/backup_rules.xml` (`<full-backup-content>`) y, en
  `data_extraction_rules.xml`, dentro de `<cloud-backup>` y de un `<device-transfer>`
  nuevo: `<exclude domain="database" path="member_cards.db"/>` y lo mismo para
  `member_cards.db-wal`, `member_cards.db-shm` y `member_cards.db-journal`. Ningún
  `<include>` (añadir uno cambiaría lo que se copia del resto). Se borran los comentarios
  de ejemplo de la plantilla. Sin `<cross-platform-transfer>`.

### Tests (ADR-012)
- `:data/src/test`: `FakeMemberCardsLocalDataSource` (aplica el límite, orden de alta) y
  `FakeMemberCardImagePreparer` (copia un fichero de prueba o lanza la excepción
  configurada).
- `sampleSizeFor`: 1080 × 2400 → 1; 4096 × 4096 → 1; 4097 × 100 → 2; 8160 × 6120 → 2;
  20000 × 20000 → 8; 1 × 1 → 1; lado largo en la altura o en la anchura.
- `MemberCardImageStore` (real, con `TemporaryFolder`): `newPendingFile` vacía las
  pendientes; `promote` mueve con nombre nuevo; `delete` idempotente; `deleteUnreferenced`.
- `DefaultMemberCardRepository` (fuente *fake*, almacén real, preparador *fake*): los casos
  de la tabla de 3c y el orden de las operaciones de fichero (promovido borrado si no se
  inserta; fichero anterior borrado al sustituir; ninguna fila si falla la escritura).
- El DAO y `AndroidMemberCardImagePreparer` sin tests unitarios (framework de Android).

## 3d. Portadas (`:domain` y `:data`) — vigente (2026-12-17)

> **2026-12-17, listo para el developer (pasos C2 a C5 de `ui-models.md`, 7.8).** Deriva de
> [ADR-046](adr/ADR-046-portadas-en-lista-y-ficha.md) (Accepted, opción E),
> [ADR-047](adr/ADR-047-libreria-de-imagenes-para-portadas.md) (Accepted, opción A, Coil
> 3.6.3) y [ADR-048](adr/ADR-048-politica-de-red-de-las-portadas.md) (Accepted, opción A;
> caché en disco de 20 MB). Diseño [portadas.md](../design/screens/portadas.md) Approved el
> 2026-12-17. La parte de `:presentation` está en `ui-models.md`, 5f.
>
> **2026-12-17, ADR-050 (Accepted, opción A; "Acepto ADR-050, haz C9"):** el origen del ISBN de
> portada es el **ISBN de la obra**, no el hueco Qlees. Sustituye lo que C3 y C4 implementaron
> con el hueco (`coverSlotIsbn`, `coverIsbnFor`, `coverSlotValue`); se implementa en el paso C9
> (`ui-models.md`, 7.8.1). Ningún contrato público cambia de firma.
>
> **2026-12-17, ADR-051 (Accepted, opción A en los doce puntos; "Quiero utilizar biblionumber
> para obtener la imagen"):** portada local de la Rede (`opac-image.pl`) para los resultados sin
> ISBN válido y con hueco local. En esta sección cambian `CoverImageKey` (sellada), el `Mapper`
> (dos ramas), `CoverResponseInterceptor` (dos prefijos y regla de menos de 1 KB para la Rede) y
> `provideCoverImageLoader` (interceptor de red de caché); el resto (`localCoverId`,
> `hasLocalCoverSlot`, reglas y constantes de la Rede, casos límite) está en 3d.1. Cambio de
> contrato público aceptado con el ADR. Pasos C10 a C12 (`ui-models.md`, 7.8.1).
>
> **2026-12-21, ADR-052 (Accepted, opción A en los diez puntos; "Acepto ADR-052 con las tres
> recomendaciones"):** AbeBooks como respaldo de CEGAL para las claves `Isbn`. Solo cambia
> `CoverResponseInterceptor` (cadena CEGAL → AbeBooks dentro del interceptor, un parámetro nuevo
> solo para tests) y se añaden funciones y constantes internas de `data.cover` y `data.model`;
> detalle en 3d.2. **Ningún contrato público cambia** (`CoverImageKey`, modelos, `Mapper` y UI
> igual). Paso C14 (`ui-models.md`, 7.8.2).

### Cambios en los modelos de dominio
```kotlin
data class BookSummaryModel(
    // ...existing fields unchanged...
    /**
     * Valid ISBN-13 (13 digits, ISBN-10 converted with recomputed check digit): the first valid
     * ISBN among the result's COinS rft.isbn values, or null: none valid or covers disabled.
     * Source-neutral: the image URL is built only in :data (ADR-048, point 7; origin, ADR-050).
     */
    val coverIsbn: String?,
)

data class BookDetailModel(
    // ...existing fields unchanged (isbns: COinS rft.isbn, or the visible ISBN if the COinS has none)...
    /** Same rule as in [BookSummaryModel], applied to [isbns] (ADR-050). */
    val coverIsbn: String?,
)

// domain.model, public. Key that :presentation hands to the image loader (ADR-047, option A).
// Not a business model (no Model suffix); never part of UIState, UIModel or callbacks.
// ADR-051 (step C10): sealed; replaces `data class CoverImageKey(val isbn13: String)`.
// The domain only says "by ISBN" or "by catalogue record"; the source and the URL are :data's.
sealed interface CoverImageKey {
    data class Isbn(val isbn13: String) : CoverImageKey
    /** The catalogue's own (local) cover of a record; [biblionumber] = BookId.value, digits only. */
    data class LocalRecord(val biblionumber: String) : CoverImageKey
}
```

- `BookSummaryModel` y `BookDetailModel` ganan además `localCoverId` (ADR-051, 3d.1).
- Los dos comentarios de `coverIsbn` de arriba son los únicos cambios de ADR-050 en `:domain`
  (texto del KDoc; la firma no cambia). Los actuales del código citan el hueco ("cover slot") y C9
  los sustituye por estos.
- Sin error de dominio nuevo: una portada que falla no es un `CatalogError` (ADR-048,
  punto 8). Sin caso de uso nuevo con la opción A de ADR-047.
- `FavoriteModel` gana `coverIsbn` y `localCoverId` desde el paso P1 (ADR-054, Accepted el 2026-12-22;
  ver 3b.1 y 4b.1). Antes, portadas en Favoritos fuera de alcance (ADR-046, sustituido en ese punto).
  Favoritos usa la misma `CoverImageKey`, el mismo `Mapper` y el mismo cliente de imágenes; esta
  sección no cambia.
- Datos de prueba de `testFixtures` (`aBookSummaryModel()`, …) ganan `coverIsbn = null` por
  defecto.

### Cambios en `:data` (internos)
```kotlin
internal data class SearchResultDto(
    // ...existing fields unchanged...
    /**
     * Raw `rft.isbn` values of the row's COinS, in order, as parseCoins gives them (URL-decoded,
     * trimmed, non-blank). Empty if none. No default value (ADR-050).
     */
    val isbns: List<String>,
    // coverSlotIsbn: REMOVED (ADR-050)
)

internal data class BookDetailDto(
    // ...existing fields unchanged; isbns stays as today: COinS rft.isbn, or the visible ISBN
    // (trailing '.' and spaces removed) if the COinS has none...
    // coverSlotIsbn: REMOVED (ADR-050)
)

// data.model, internal and pure (ADR-048, points 7 and 9; ADR-050) — file CoverRules.kt
/** Returns the valid ISBN-13, or null if [raw] is not a valid ISBN-10/ISBN-13. Unchanged. */
internal fun normalizeCoverIsbn(raw: String?): String?

/**
 * Leading ISBN-like run of [raw] after trimming: characters '0'..'9', '-', 'X' or 'x', up to the
 * first other character. "84-8431-310-7 (v. 1)" -> "84-8431-310-7";
 * "978-84-15628-07-1." -> "978-84-15628-07-1"; "(v. 1) 84-..." -> null (nothing at the start).
 * Null if the run is empty. No validation here.
 */
internal fun firstIsbnCandidate(raw: String): String?

/** The single cover switch (exit plan, ADR-048 point 9). false = no cover ISBN anywhere. */
internal const val COVERS_ENABLED: Boolean = true

/**
 * What the conversions store in coverIsbn: if [enabled], the first value of [isbns] whose
 * firstIsbnCandidate passes normalizeCoverIsbn (in list order); else, or if none, null.
 */
internal fun coverIsbnFrom(isbns: List<String>, enabled: Boolean = COVERS_ENABLED): String?
// coverIsbnFor(slot, enabled): REMOVED (replaced by coverIsbnFrom, ADR-050)

// data.cover, internal and pure
/** https://static.cegal.es/imagenes/marcadas/{p7}/{k12}.gif from a valid ISBN-13. */
internal fun cegalCoverUrl(isbn13: String): String

/**
 * URL prefix of CEGAL covers (ADR-048, point 1). Since step C12 it is one of the two prefixes the
 * image client may request; the other is REDE_LOCAL_COVER_PREFIX (ADR-051, 3d.1).
 */
internal const val CEGAL_COVER_PREFIX: String = "https://static.cegal.es/imagenes/marcadas/"
```

### Cliente de imágenes (`:data`, internos; ADR-047 y ADR-048)
```kotlin
// data.cover — failed covers of this process run (ADR-048, point 8). Thread-safe
// (ConcurrentHashMap.newKeySet()); never persisted; emptied when the process dies.
// @Singleton: one set per process; unscoped, Hilt would create one per injection point and
// "never repeat a failed URL" would not hold.
@Singleton
internal class FailedCoverUrls @Inject constructor() {
    fun contains(url: String): Boolean
    fun add(url: String)
}

// data.cover — filler of CEGAL (ADR-048, point 6)
internal const val CEGAL_FILLER_SIZE_BYTES: Int = 3_963
internal const val CEGAL_FILLER_MD5: String = "9d8c20e7b08c5f398d82cbd4f1a55d97"

// data.cover — OkHttp APPLICATION interceptor of the image client (so it also filters
// responses served from the HTTP cache). No android.*, no coil3.*.
// fillerSize and fillerMd5 exist only so tests can exercise the hash branch without the real
// filler file; production (provideCoverImageLoader) always uses the defaults.
internal class CoverResponseInterceptor(
    private val failed: FailedCoverUrls,
    private val fillerSize: Int = CEGAL_FILLER_SIZE_BYTES,
    private val fillerMd5: String = CEGAL_FILLER_MD5,
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response
}

// data.cover — Coil Mapper (coil3.* allowed here, ADR-047). One Mapper for both variants:
// Coil 3.6.3 applies a Mapper registered for a type to its subtypes (ADR-051, sources).
// Two branches since step C10 (ADR-051); before, cegalCoverUrl(data.isbn13) only.
internal class CoverImageKeyMapper : Mapper<CoverImageKey, String> {
    override fun map(data: CoverImageKey, options: Options): String = when (data) {
        is CoverImageKey.Isbn -> cegalCoverUrl(data.isbn13)
        is CoverImageKey.LocalRecord -> redeLocalCoverUrl(data.biblionumber)
    }
}

// data.cover — OkHttp NETWORK interceptor of the image client (ADR-051, point 7; step C12).
// Detail in 3d.1.
internal class LocalCoverCacheInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response
}

// data.di — new @Module, @InstallIn(SingletonComponent::class). coil3.* and Context allowed
// only in this file (ADR-047, ADR-048). The image OkHttpClient is built INSIDE this provider
// and is not a Hilt binding (no clash with the OPAC OkHttpClient, no qualifier needed).
@Provides @Singleton
fun provideCoverImageLoader(
    @ApplicationContext context: Context,
    appInfo: AppInfo,
    failed: FailedCoverUrls,
): ImageLoader
```

**`CoverResponseInterceptor.intercept`, en este orden** (con ADR-051, paso C12, la fuente de
cada URL se decide por su prefijo: CEGAL si empieza por `CEGAL_COVER_PREFIX`, Rede si empieza por
`REDE_LOCAL_COVER_PREFIX`, 3d.1):
1. URL que no empieza por **ninguno** de los dos prefijos → "sin portada", sin llamar a
   `proceed`. (Hasta C12, solo se admite `CEGAL_COVER_PREFIX`.)
2. URL en `failed` → "sin portada", sin llamar a `proceed`.
3. `proceed`. Si lanza `IOException` (sin red, timeout…): si `chain.call().isCanceled()` es
   falso, añade la URL a `failed`; relanza siempre. Una cancelación (la fila salió de pantalla;
   Coil 3.6.3 cancela la llamada al cancelarse la corrutina) **no** cuenta como fallo.
4. Respuesta que no es "portada" → la cierra, añade la URL a `failed` y devuelve "sin
   portada". No es portada si: código distinto de 200; `Content-Type` ausente o que no empieza
   por `image/`; cuerpo de más de 1 MB (`peekBody(1 MB + 1)`) — estas tres, para las dos
   fuentes —; y, según la fuente: **CEGAL**, su relleno: primero el tamaño (3.963 bytes) y solo
   entonces el md5 `9d8c20e7b08c5f398d82cbd4f1a55d97` (ADR-048, punto 6); **Rede**, cuerpo de
   menos de `REDE_MIN_COVER_BYTES` (1.024) bytes (ADR-051, punto 6). La regla del relleno de CEGAL
   no se aplica a la Rede, ni la de menos de 1.024 bytes a CEGAL.
5. Si no, devuelve la respuesta intacta.

**Desde C14 (ADR-052)**, para las URL de CEGAL, "sin portada" en los pasos 2 y 4 ya no se devuelve
directamente: se pasa al respaldo de AbeBooks según el algoritmo de 3d.2, que sustituye a estos
pasos para CEGAL. Con `IOException` (paso 3) no hay respaldo. Las URL de la Rede siguen
exactamente los pasos 1 a 5.

"Sin portada" = respuesta sintética 404, cuerpo vacío, mensaje `"No cover"`, con la petición
original; Coil la convierte en `Error` y la UI pinta el relleno. Nunca se registra la URL en
logs con datos del usuario (no hay logs de red).

**`provideCoverImageLoader`:**
- `OkHttpClient` de imágenes: `UserAgentInterceptor` (de `data.network`, con `AppInfo`, el
  mismo User-Agent de ADR-007) y `CoverResponseInterceptor` como interceptores de aplicación;
  **sin** `LanguageInterceptor`; `followRedirects(false)`; `Dispatcher` con
  `maxRequestsPerHost = 4` (Coil 3.6.3 usa `enqueue`, así que el límite aplica; verificado en
  su código); `Cache(File(context.cacheDir, "covers"), 20L * 1024 * 1024)`; cookies por defecto
  (ninguna); **timeouts por defecto de OkHttp** (conexión, lectura y escritura de 10 s; sin
  límite total; ADR-048, punto 1, y ADR-023). Desde C12, además,
  `addNetworkInterceptor(LocalCoverCacheInterceptor())` (ADR-051, punto 7); es el único
  interceptor de red. Mismo cliente, misma caché de 20 MB y mismo `Dispatcher` para las dos
  fuentes (ADR-051, punto 5: `maxRequestsPerHost = 4` es por host, así que hasta 4 portadas a
  la vez al OPAC, además de la búsqueda o la ficha, que van por su propio cliente).
- `ImageLoader.Builder(context)`: `diskCache(null)` (no se guarda dos veces), caché en memoria
  por defecto de Coil, `components { add(OkHttpNetworkFetcherFactory(callFactory = { client }));
  add(CoverImageKeyMapper()) }`. Sin `crossfade` (el fundido es de la UI, `ui-models.md`, 5f.2).
- No se añade el permiso `ACCESS_NETWORK_STATE`: sin él, el comprobador de conectividad de
  Coil 3.6.3 informa "en línea" y la petición la decide OkHttp y su caché (verificado en el
  código de `ConnectivityChecker`).
- `:app`: `LibraryCatalogApplication : SingletonImageLoader.Factory`;
  `@Inject lateinit var imageLoader: dagger.Lazy<ImageLoader>` y
  `newImageLoader(context) = imageLoader.get()`. El `ImageLoader` solo se crea al pintar la
  primera portada. `SingletonImageLoader` está en el artefacto `io.coil-kt.coil3:coil`, no en
  `coil-core`: `:app` declara `libs.coil` en lugar de `libs.coil.core` (ADR-049; si no compila,
  las dos).
- **Diferencias con la primera versión de 3d, aceptadas por el usuario el 2026-12-17**
  (palabras transmitidas literalmente por la sesión principal: "Acepto ambas"):
  `CoverResponseInterceptor` gana `fillerSize` y `fillerMd5` con valor por defecto (solo para
  probar la rama del hash; `provideCoverImageLoader` lo construye solo con `failed`), y
  `FailedCoverUrls` lleva `@Singleton`.

- **Parser (ADR-050; sustituye a la lectura del hueco de C3):** `parseSearchResults` guarda
  `coins["rft.isbn"].orEmpty()` (el mapa que ya da `parseCoins` para autores y año) en
  `SearchResultDto.isbns`, y deja de leer `span[id^=qlees-thumbnail]`. `parseBookDetail` no
  cambia su `isbns` y deja de leer `div#bookcover span[id^=qlees-thumbnail]`. `coverSlotValue()`
  se retira (sus dos únicos usos son esos; verificado en el código el 2026-12-17). Un COinS
  ausente, vacío o raro **nunca** es `SourceException`: da `isbns` vacía (dato menor, como el
  año o el total). El hueco Qlees no se lee en ningún sitio.
- **Conversiones:** `SearchResultDto.toModel()` y `BookDetailDto.toModel()` rellenan
  `coverIsbn = coverIsbnFrom(isbns)`: el primer ISBN válido normalizado si `COVERS_ENABLED`, y
  `null` si no (ADR-048, punto 9). `BookDetailDto.toSearchResultDto()` (ADR-030) copia
  `isbns = isbns` (así la búsqueda con un único resultado da en la lista el mismo `coverIsbn` que
  la ficha). `BookDetailModel.isbns` sigue siendo `BookDetailDto.isbns` sin cambios: lo que se
  muestra en la ficha no cambia.
- **Construcciones existentes de los DTO** (tests, datos de prueba): se quita `coverSlotIsbn`;
  las de `SearchResultDto` pasan `isbns = emptyList()` salvo que el test necesite un valor.
- **Cargador:** `ImageLoader` de Coil creado en `:data` con el `OkHttpClient` de imágenes
  (ADR-047, A; ADR-048, puntos 1 a 6 y 8) y un `Mapper` `CoverImageKey` → URL
  (`cegalCoverUrl` o, desde C10, `redeLocalCoverUrl`; detalle en "Cliente de imágenes", arriba).
- **Casos límite:** `"8484311511"` → `"9788484311515"` (dígito recalculado, cálculo del architect);
  `"9788496874213"` → igual; `"84-8914-219-9"` (control erróneo) → `null`; `"1130-9091"`
  (ISSN) → `null`; vacío, con letras o de otra longitud → `null`; `979…` válido → se acepta
  (ejemplo sintético: `"9791034301232"` → igual; `"9791034301233"` → `null`; cálculo del
  architect); `" 9788496874213 "` (espacios) → `"9788496874213"`; `"978849687421X"` → `null`.
  (Tabla de `normalizeCoverIsbn`, sin cambios con ADR-050.)
- **Casos límite de `firstIsbnCandidate`** (ADR-050): `"84-8431-310-7 (v. 1)"` →
  `"84-8431-310-7"`; `"978-84-96874-21-3 (v.1)"` → `"978-84-96874-21-3"`; `"84-9814-218-0 (v.2)"`
  → `"84-9814-218-0"`; `"84-8431-474-X"` → igual; `"84-8431-474-x"` → igual (la `x` minúscula la
  acepta `normalizeCoverIsbn`, que pasa a mayúsculas); `" 9788496874213 "` → `"9788496874213"`;
  `"978-84-15628-07-1."` → `"978-84-15628-07-1"`; `"(v. 1)"`, `"(v. 1) 84-8431-310-7"`, `""` y
  `"   "` → `null`.
- **Casos límite de `coverIsbn`** (ADR-050; con los HTML reales de `data/src/test/resources`;
  cálculos del architect, comprobados a mano el 2026-12-17: dígito de control del ISBN-10
  divisible entre 11 y el del ISBN-13 recalculado):

| Entrada | `coverIsbn` |
|---------|-------------|
| Ficha `detail-9788415628071.html` (`biblionumber=1567555`; COinS `rft.isbn` vacío; ISBN visible `978-84-15628-07-1.` → `isbns = ["978-84-15628-07-1"]`) | `"9788415628071"` (con el hueco daba `null`: era el fallo) |
| Ficha `detail-1803751.html` (COinS `978-84-322-3637-2`) | `"9788432236372"` (igual que con el hueco) |
| Lista `search-batman-caballero-maldito.html`, fila `biblionumber=1567555` (COinS `rft.isbn` vacío → `isbns = []`; hueco local) | `null` |
| Misma lista, fila con COinS `84-609-2712-1` | `"9788460927129"` |
| Misma lista, fila con COinS `84-8431-474-X` | `"9788484314745"` |
| Misma lista, fila con COinS `84-8431-310-7+(v.+1)` (decodificado por `parseCoins`: `84-8431-310-7 (v. 1)`) | `"9788484313106"` |
| Misma lista, las 5 filas con COinS `rft.isbn` vacío | `null` (las otras 12 filas, no nulo) |
| `search-keyword-frank-miller.html`, fila de `qlees-thumbnail6` (COinS `978-84-96874-21-3+(v.1)`) | `"9788496874213"` (igual que con el hueco) |
| Misma lista, fila de `local-thumbnail2` (COinS `84-8914-219-9`, control erróneo) y de `local-thumbnail5` (`1130-9091`, ISSN) | `null` |
| `isbns = ["1130-9091", "84-8431-151-1"]` (sintético) | `"9788484311515"` (el primero válido) |
| `isbns = []`, `[""]`, `["(v. 1)"]` | `null` |
| Cualquiera de las anteriores con `enabled = false` | `null` |

- **Tests:** `normalizeCoverIsbn` y `cegalCoverUrl` (tabla anterior; URL del ejemplo del
  usuario: `…/9788496/978849687421.gif`); `firstIsbnCandidate` y `coverIsbnFrom` (primer
  válido, lista vacía, `enabled = false`) con las dos tablas de ADR-050; parser con
  `search-batman-caballero-maldito.html`, `search-keyword-frank-miller.html`,
  `detail-9788415628071.html` y `detail-1803751.html` (`isbns` de la lista y valores de la tabla
  tras la conversión); `toSearchResultDto()` copia `isbns`; `CoverResponseInterceptor` y
  `FailedCoverUrls` con los casos de `ui-models.md`, 7.8, paso C5 (cadena de OkHttp sin red).
  Sin red real en ningún test.
- **Fuentes de 3d (consultadas el 2026-12-17):** OkHttp `OkHttpClient.kt` (`parent-5.3.0`):
  `callTimeout` 0 ("imposes no timeout"), conexión, lectura y escritura de 10 s; Coil 3.6.3
  `coil-network-okhttp/.../internal/calls.kt`: `Call.await()` usa `enqueue` y
  `invokeOnCancellation { cancel() }`; Coil 3.6.3 `coil-network-core/.../ConnectivityChecker.kt`:
  sin `ACCESS_NETWORK_STATE` devuelve `ConnectivityChecker.ONLINE`; Coil 3.6.3
  `OkHttpNetworkFetcher.kt`: `OkHttpNetworkFetcherFactory(callFactory: () -> Call.Factory)`.
  Documentación de Coil ("Image pipeline"): un `Mapper<Item, String>` que devuelve la URL es el
  ejemplo oficial; la URL "will be handled later in the pipeline". No verificado en el código
  de 3.6.3 ni en dispositivo (se ve en C7: si las portadas no cargan por esto, el developer se
  detiene y lo anota).

### 3d.1 Portada local de la Rede por `biblionumber` (ADR-051) — vigente (2026-12-17)

> **Vigente.** [ADR-051](adr/ADR-051-portada-local-de-la-rede-por-biblionumber.md) Accepted el
> 2026-12-17 con la opción A en los doce puntos (palabras del usuario, transmitidas literalmente
> por la sesión principal: "Quiero utilizar biblionumber para obtener la imagen"). Sin permiso de
> la Rede. Junto con los cambios de 3d (`CoverImageKey` sellada, `Mapper` con dos ramas,
> `CoverResponseInterceptor` con dos prefijos, interceptor de red), es el contrato de los pasos
> C10, C11 y C12 de `ui-models.md`, 7.8.1. La parte de `:presentation` (C13) está en
> `ui-models.md`, 5f.5, lista tras C12 (el usuario mantiene el diseño Approved, 2026-12-17).
>
> **2026-12-17:** la antigua "Parte ADR-050" de esta sección pasó a 3d al aceptarse ADR-050
> ("Acepto ADR-050, haz C9"); el caso `84-8431-474-X` se corrigió allí a `9788484314745` (el
> plan decía `9788484314749`, mal calculado).

**Regla de la fuente (ADR-051, punto 1), la misma en la lista y en la ficha:** ISBN válido
(`coverIsbn`, ADR-050) → CEGAL; si no, y el HTML trae hueco local → portada local de la Rede
(`localCoverId`); si no, relleno propio. Sin cadena de respaldo: si CEGAL no tiene portada, no se
prueba la Rede. Como mucho uno de `coverIsbn` y `localCoverId` no es nulo; lo garantiza
`localCoverIdFor` (con test).

```kotlin
// domain.model, public (step C10). CoverImageKey (sealed) is in 3d.
data class BookSummaryModel(
    // ...existing fields unchanged, coverIsbn included...
    /**
     * Biblionumber (BookId.value, ASCII digits only) of the record whose local catalogue cover is
     * shown, or null. Non-null only if coverIsbn is null, the page had a local cover slot and both
     * cover switches are on (ADR-051). Source-neutral: the image URL is built only in :data.
     * No default value.
     */
    val localCoverId: String?,
)

data class BookDetailModel(
    // ...existing fields unchanged, coverIsbn included...
    /** Same rule as in [BookSummaryModel]. No default value. */
    val localCoverId: String?,
)

// :data, internal (step C11). No default value in either DTO.
internal data class SearchResultDto(
    // ...existing fields unchanged, isbns included...
    /** True if the row (td.bibliocol) contains a span[id^=local-thumbnail]. The class is not read. */
    val hasLocalCoverSlot: Boolean,
)
internal data class BookDetailDto(
    // ...existing fields unchanged...
    /** True if div#bookcover contains an element [id=local-thumbnail-preview] (span or div). */
    val hasLocalCoverSlot: Boolean,
)

// data.model, CoverRules.kt — pure (step C11)
/** Switch for the Rede's local covers only (exit plan, ADR-051 point 9). COVERS_ENABLED still turns off everything. */
internal const val LOCAL_COVERS_ENABLED: Boolean = true

/**
 * [biblionumber] if [enabled], [coverIsbn] is null, [hasLocalCoverSlot] is true and [biblionumber]
 * is non-empty and made only of the ASCII digits '0'..'9' (not Char.isDigit(), which accepts other
 * Unicode digits); else null.
 */
internal fun localCoverIdFor(
    coverIsbn: String?,
    hasLocalCoverSlot: Boolean,
    biblionumber: String,
    enabled: Boolean = COVERS_ENABLED && LOCAL_COVERS_ENABLED,
): String?

// data.cover — pure (step C10: prefix and URL; step C12: the two other constants)
internal const val REDE_LOCAL_COVER_PREFIX: String =
    "https://catalogo-rbgalicia.xunta.gal/cgi-bin/koha/opac-image.pl?thumbnail=1&biblionumber="
internal fun redeLocalCoverUrl(biblionumber: String): String = REDE_LOCAL_COVER_PREFIX + biblionumber
internal const val REDE_MIN_COVER_BYTES: Int = 1_024             // fewer bytes = "no local cover" (Koha NoImage: 43 bytes)
internal const val REDE_COVER_MAX_AGE_SECONDS: Long = 2_592_000  // 30 days = 30 x 86,400 s (ADR-051, point 7)
```

**`LocalCoverCacheInterceptor.intercept`** (interceptor **de red** del cliente de imágenes, paso
C12; los interceptores de red no se ejecutan con respuestas servidas desde la caché y la caché
recibe la respuesta ya reescrita, ADR-051, hechos):
1. Llama a `chain.proceed(chain.request())` una sola vez.
2. Si la URL de la petición empieza por `REDE_LOCAL_COVER_PREFIX`, el código es 200 y
   `Content-Type` empieza por `image/` (también el GIF de 43 bytes "sin portada", que así no se
   vuelve a pedir en 30 días; el interceptor de aplicación lo sigue convirtiendo en relleno, también
   desde la caché): devuelve la respuesta con `Expires` y `Pragma` quitados y `Cache-Control`
   **sustituido** por `max-age=2592000` (`header(...)`, no `addHeader`), con el mismo cuerpo y las
   demás cabeceras intactas.
3. Cualquier otra respuesta (CEGAL, otro código, otro tipo), intacta.

- **Parser (C11):** `parseSearchResults` rellena `hasLocalCoverSlot =
  row.selectFirst("span[id^=local-thumbnail]") != null` (la fila es el `td.bibliocol` que ya
  recorre); `parseBookDetail`, `document.selectFirst("div#bookcover [id=local-thumbnail-preview]")
  != null`. El identificador **no** se lee del `class` del hueco: es el `biblionumber` que el parser
  ya lee y valida (enlace del título en la lista; `input[name=biblionumber]` o `unapi` en la
  ficha). Un hueco ausente o raro **nunca** es `SourceException`: da `false`.
- **Conversiones (C10 y C11):** en C10, `toModel()` de los dos DTO pasa `localCoverId = null`; en
  C11, `localCoverId = localCoverIdFor(coverIsbn, hasLocalCoverSlot, biblionumber)`, con el
  `coverIsbn` ya calculado por `coverIsbnFrom(isbns)` (3d). `BookDetailDto.toSearchResultDto()`
  (ADR-030) copia `hasLocalCoverSlot`. `BookDetailModel.isbns` y lo que se muestra no cambian.
- **Construcciones existentes:** de los modelos de dominio (C10): datos de prueba de
  `testFixtures` (`aBookSummaryModel()`, `aBookDetailModel()`, …) con `localCoverId: String? =
  null` como parámetro, y el resto (fakes, tests, `:presentation`) pasan `null`; de los DTO (C11):
  pasan `hasLocalCoverSlot = false` salvo que el test necesite `true`.
- **Casos límite de `hasLocalCoverSlot` y `localCoverId`** (C11; con los HTML reales de
  `data/src/test/resources`, revisados por el architect el 2026-12-17: en la lista, el hueco
  `span#local-thumbnail{n}` está dentro del `td.bibliocol` de su fila, junto al enlace del título,
  y su `class` coincide con el `biblionumber` del enlace en los 8 casos de las dos listas; ese
  `class` no se lee):

| Entrada | `hasLocalCoverSlot` | `coverIsbn` | `localCoverId` |
|---------|---------------------|-------------|----------------|
| Lista `search-batman-caballero-maldito.html`, filas 1567555 (`local-thumbnail1`), 961610 (`local-thumbnail6`), 446580 (`local-thumbnail11`), 1247575 (`local-thumbnail15`) y 446591 (`local-thumbnail17`); las 5 con COinS `rft.isbn` vacío | `true` | `null` | su `biblionumber`: `"1567555"`, `"961610"`, `"446580"`, `"1247575"`, `"446591"` |
| Misma lista, las otras 12 filas (hueco Qlees, ISBN válido en el COinS) | `false` | no nulo (3d) | `null` |
| `search-keyword-frank-miller.html`, fila 610143 (`local-thumbnail2`, COinS `84-8914-219-9`, control erróneo) | `true` | `null` | `"610143"` |
| Misma lista, filas 1220971 (`local-thumbnail5`) y 1220942 (`local-thumbnail15`), COinS `1130-9091` (ISSN) | `true` | `null` | `"1220971"`, `"1220942"` |
| Misma lista, las otras 17 filas (de 20) | `false` | (3d) | `null` |
| Ficha `detail-9788415628071.html` (`div#local-thumbnail-preview` dentro de `div#bookcover`; `biblionumber` 1567555) | `true` | `"9788415628071"` | `null` (ISBN primero, ADR-051, punto 1) |
| Ficha `detail-1803751.html` (hueco Qlees) | `false` | `"9788432236372"` | `null` |
| `toSearchResultDto()` de `detail-9788415628071.html` y su `toModel()` | `true` (copiado) | `"9788415628071"` | `null` |
| `localCoverIdFor(null, true, "1567555")` | — | — | `"1567555"` |
| `localCoverIdFor("9788415628071", true, "1567555")` | — | — | `null` |
| `localCoverIdFor(null, false, "1567555")` | — | — | `null` |
| `localCoverIdFor(null, true, "")`, `"15675a5"`, `"1567555 "` (espacio) y `"１５６"` (dígitos de ancho completo) | — | — | `null` |
| `localCoverIdFor(null, true, "1567555", enabled = false)` | — | — | `null` |

  (Las conversiones usan el valor por defecto de `enabled`; con `LOCAL_COVERS_ENABLED = false` o
  `COVERS_ENABLED = false`, `localCoverId` siempre es `null`. El interruptor se prueba con el
  parámetro, como en `coverIsbnFrom`.)
- **Tests de `redeLocalCoverUrl` (C10):** `redeLocalCoverUrl("1567555")` →
  `https://catalogo-rbgalicia.xunta.gal/cgi-bin/koha/opac-image.pl?thumbnail=1&biblionumber=1567555`
  (es la URL de la petición única de `koha-opac.md`, 6.10.3).
- **Tests de `CoverResponseInterceptor` para la Rede (C12)**, como en C5 (un `OkHttpClient` de
  test con el interceptor y, detrás, un interceptor que devuelve respuestas fijas; sin red), con la
  URL `redeLocalCoverUrl("1567555")`:
  - 200, `image/png; charset=ISO-8859-1` (el tipo que da el OPAC), 44.950 bytes → pasa intacta y
    la URL no entra en fallidos.
  - 200, `image/gif`, 43 bytes → "sin portada" y URL en fallidos.
  - 200, `image/png`, 1.023 bytes → "sin portada"; 1.024 bytes → pasa (el límite es "menos de").
  - 404; 302 (sin seguir); 200 `text/html` de 5.000 bytes; 200 `image/png` de 1 MB + 1 →
    "sin portada".
  - URL de la Rede ya en fallidos → "sin portada" sin llegar al interceptor de detrás.
  - Sin llegar al de detrás: `https://catalogo-rbgalicia.xunta.gal/cgi-bin/koha/opac-search.pl?q=batman`,
    `https://catalogo-rbgalicia.xunta.gal/cgi-bin/koha/opac-image.pl?biblionumber=1567555` (sin
    `thumbnail=1`, no casa con el prefijo) y la URL de la Rede con `http://`.
  - Regla por fuente: una respuesta de la Rede del tamaño y md5 del relleno de prueba (parámetros
    `fillerSize`/`fillerMd5` del test) pasa; una de CEGAL de 500 bytes `image/gif` pasa.
  - Los casos de C5 para CEGAL siguen pasando sin cambios.
- **Tests de `LocalCoverCacheInterceptor` (C12)**, en un `OkHttpClient` de test donde se añade
  como interceptor delante del que devuelve respuestas fijas (su lógica no depende de ser de red;
  que `CoverImageModule` lo registre con `addNetworkInterceptor` lo comprueba el reviewer):
  - Rede, 200 `image/png` con `Expires: <fecha>` y `Pragma: no-cache` → sale con `Cache-Control:
    max-age=2592000`, sin `Expires` ni `Pragma`, con el mismo cuerpo, `Content-Type` y
    `Content-Length`.
  - Rede, 200 `image/png` con `Cache-Control: no-cache` → queda solo `Cache-Control:
    max-age=2592000` (sustituida, un único valor).
  - Rede, 200 `image/gif` de 43 bytes → también reescrita.
  - Rede, 404 y 200 `text/html` → intactas (conservan su `Expires`).
  - CEGAL, 200 `image/gif` con su `Cache-Control` → intacta.
  - No se prueba la caché de extremo a extremo (haría falta `MockWebServer`, fuera de ADR-012); el
    orden de la cadena de OkHttp que lo hace funcionar está verificado en su código (ADR-051,
    hechos). Se comprueba en la prueba del usuario (`ui-models.md`, 7.8.1, comprobación 13).

### 3d.2 AbeBooks como respaldo de CEGAL (ADR-052) — vigente (2026-12-21)

> **Vigente.** [ADR-052](adr/ADR-052-abebooks-como-respaldo-de-cegal.md) Accepted el 2026-12-21
> con la opción A en los diez puntos (palabras del usuario, transmitidas literalmente por la
> sesión principal: "Acepto ADR-052 con las tres recomendaciones"). Sin permiso de AbeBooks. Es el
> contrato del paso C14 (`ui-models.md`, 7.8.2). Solo `:data`; ningún contrato público cambia.

**Orden de las fuentes (ADR-052, puntos 2 y 3), la misma regla en la lista y en la ficha:**
1. `coverIsbn` no nulo (clave `Isbn`) → CEGAL; si no tiene portada → AbeBooks; si tampoco →
   relleno propio.
2. `coverIsbn` nulo y `localCoverId` no nulo (clave `LocalRecord`) → Rede; si no tiene portada →
   relleno propio. **Sin** respaldo de AbeBooks (no hay ISBN).
3. Ninguno → relleno propio, sin petición.

`localCoverIdFor`, `coverImageKeyFor` y `CoverImageKeyMapper` no cambian: la cadena es invisible
fuera de `CoverResponseInterceptor`.

```kotlin
// data.cover — pure (step C14)
internal const val ABEBOOKS_COVER_PREFIX: String = "https://pictures.abebooks.com/isbn/"
/** https://pictures.abebooks.com/isbn/{isbn13}-us.jpg from a valid ISBN-13 (no validation here). */
internal fun abeBooksCoverUrl(isbn13: String): String = "$ABEBOOKS_COVER_PREFIX$isbn13-us.jpg"
/**
 * ISBN-13 rebuilt from a CEGAL cover URL: [url] must be exactly CEGAL_COVER_PREFIX + p7 + "/" +
 * k12 + ".gif", with k12 made of 12 ASCII digits and p7 equal to the first 7 of k12; the result is
 * k12 + its recomputed ISBN-13 check digit. Null otherwise.
 */
internal fun isbn13FromCegalCoverUrl(url: String): String?
internal const val ABEBOOKS_MIN_COVER_BYTES: Int = 1_024   // fewer bytes = "no cover" (prudence; today AbeBooks answers 404)

// data.model, CoverRules.kt (step C14) — exit plan (ADR-052, point 9). COVERS_ENABLED still turns off everything.
internal const val ABEBOOKS_COVERS_ENABLED: Boolean = true

// data.cover — one new parameter, only for tests (like fillerSize/fillerMd5). Production
// (provideCoverImageLoader) keeps constructing it with `failed` only.
internal class CoverResponseInterceptor(
    private val failed: FailedCoverUrls,
    private val fillerSize: Int = CEGAL_FILLER_SIZE_BYTES,
    private val fillerMd5: String = CEGAL_FILLER_MD5,
    private val abeBooksEnabled: Boolean = COVERS_ENABLED && ABEBOOKS_COVERS_ENABLED,
) : Interceptor
```

**`CoverResponseInterceptor.intercept` desde C14:**
1. URL que no empieza por `CEGAL_COVER_PREFIX` ni por `REDE_LOCAL_COVER_PREFIX` → "sin portada",
   sin `proceed`. Una URL de AbeBooks como **entrada** también es "sin portada": solo la crea el
   propio interceptor.
2. URL de la Rede → pasos 1 a 5 de 3d, sin cambios y sin respaldo.
3. URL de CEGAL:
   1. **Pata de CEGAL.** Si la URL está en `failed`, se salta a 3.2. Si no, `proceed`. Con
      `IOException`: a `failed` si la llamada no está cancelada; se relanza; **sin respaldo**.
      Si la respuesta es portada (reglas comunes y relleno de CEGAL, 3d, paso 4) → se devuelve
      intacta. Si no, se **cierra**, la URL entra en `failed` y se sigue en 3.2.
   2. **Respaldo.** Solo si `abeBooksEnabled`, `chain.call().isCanceled()` es falso e
      `isbn13FromCegalCoverUrl(url)` no es nulo; si no → "sin portada". Con la URL
      `abeBooksCoverUrl(isbn13)`: si está en `failed` → "sin portada"; si no, `proceed` con
      `chain.request().newBuilder().url(abeUrl).build()` (conserva las cabeceras ya puestas, como
      el User-Agent de `UserAgentInterceptor`; no se añade ninguna). Con `IOException`: la URL de
      AbeBooks a `failed` si no está cancelada; se relanza. Es portada si: código 200,
      `Content-Type` que empieza por `image/`, cuerpo de como mucho 1 MB y de al menos
      `ABEBOOKS_MIN_COVER_BYTES` (con `peekBody(1 MB + 1)`) → se devuelve intacta. Si no, se cierra,
      la URL de AbeBooks entra en `failed` y se devuelve "sin portada".
4. "Sin portada" es la misma respuesta sintética de 3d (404, cuerpo vacío, `"No cover"`) con la
   petición **original** (la de CEGAL).

- **Caché (ADR-052, punto 8):** misma caché HTTP de 20 MB; las cabeceras de AbeBooks se respetan,
  **sin reescribirlas** (`LocalCoverCacheInterceptor` no las toca: solo actúa sobre el prefijo de la
  Rede). Medido el 2026-12-21: la portada llega con `cache-control: max-age=630720000,public`, así
  que queda en caché hasta que la desaloje el tope; el 404 llega con `content-length: 0` y sin
  frescura informada, así que se vuelve a pedir una vez por ejecución (el conjunto de fallidos
  evita repetirlo dentro de la misma). El relleno de CEGAL queda en caché 180 días: en la siguiente
  ejecución la pata de CEGAL no sale a la red.
- **Cliente:** el mismo `OkHttpClient` de imágenes (User-Agent de la app, sin `Referer`, sin
  cookies, `followRedirects(false)`, timeouts por defecto, `maxRequestsPerHost = 4`, por host).
  `provideCoverImageLoader` no cambia.
- **Coil:** la caché en memoria guarda la imagen de AbeBooks bajo la clave de la URL de CEGAL (sin
  efecto visible). Que Coil 3.6.3 acepte una respuesta cuya petición final no es la original no se
  ha verificado en su código [NV]: se comprueba en la prueba del usuario (`ui-models.md`, 7.8.2,
  comprobación 15). Si no carga, el developer o el usuario lo anotan y el architect lo revisa.
- **Casos límite de las funciones puras** (cálculos del architect, 2026-12-21):

| Entrada | Resultado |
|---------|-----------|
| `abeBooksCoverUrl("9788498140620")` | `https://pictures.abebooks.com/isbn/9788498140620-us.jpg` (la URL del usuario) |
| `isbn13FromCegalCoverUrl("https://static.cegal.es/imagenes/marcadas/9788498/978849814062.gif")` | `"9788498140620"` |
| `isbn13FromCegalCoverUrl(".../marcadas/9788484/978848431310.gif")` (URL completa) | `"9788484313106"` |
| `isbn13FromCegalCoverUrl(".../marcadas/9788496/978849632590.gif")` | `"9788496325906"` |
| `isbn13FromCegalCoverUrl(".../marcadas/9791388/979138841204.gif")` | `"9791388412042"` (suma ponderada 108, dígito 2; corregido el 2026-12-21, antes decía `…040`) |
| `isbn13FromCegalCoverUrl(cegalCoverUrl(x))` para cada ISBN-13 válido `x` de la tabla de `coverIsbn` (3d) | `x` (ida y vuelta) |
| `.../marcadas/9788499/978849814062.gif` (p7 no coincide) | `null` |
| `.../marcadas/9788498/9788498140620.gif` (13 dígitos), `.../9788498/97884981406X.gif`, sin `.gif`, con `?a=1` al final | `null` |
| `redeLocalCoverUrl("1567555")`, `http://static.cegal.es/imagenes/marcadas/9788498/978849814062.gif`, `""` | `null` |

- **Tests de `CoverResponseInterceptor` con el respaldo (C14)**, como en C5 y C12 (un
  `OkHttpClient` de test con el interceptor y, detrás, un interceptor que devuelve respuestas fijas
  y **registra las URL pedidas**; sin red). URL de entrada: `cegalCoverUrl("9788498140620")`;
  URL de respaldo esperada: `https://pictures.abebooks.com/isbn/9788498140620-us.jpg`.
  1. CEGAL 200 `image/gif` de 74.300 bytes → se devuelve; solo se pidió CEGAL; nada en fallidos.
  2. CEGAL relleno (parámetros `fillerSize`/`fillerMd5` del test) y AbeBooks 200 `image/jpeg` de
     25.767 bytes → se devuelve la de AbeBooks (200, mismo cuerpo); se pidieron CEGAL y AbeBooks,
     en ese orden; la URL de CEGAL en fallidos y la de AbeBooks no.
  3. CEGAL relleno y AbeBooks 404 con cuerpo vacío → "sin portada"; las dos URL en fallidos.
  4. CEGAL 404, CEGAL 302 (sin seguir), CEGAL 200 `text/html` y CEGAL 200 `image/gif` de 1 MB + 1,
     cada uno con AbeBooks 200 `image/jpeg` de 25.767 bytes → se devuelve la de AbeBooks.
  5. CEGAL lanza `IOException` con la llamada no cancelada → se relanza, CEGAL en fallidos y
     **no** se pide AbeBooks.
  6. URL de CEGAL ya en fallidos → se pide solo AbeBooks; con su 200, se devuelve.
  7. CEGAL y AbeBooks ya en fallidos → "sin portada" sin llegar al interceptor de detrás.
  8. `abeBooksEnabled = false` y CEGAL relleno → "sin portada"; no se pide AbeBooks.
  9. AbeBooks 200 `image/jpeg` de 1.023 bytes → "sin portada"; de 1.024 → se devuelve; AbeBooks
     200 `text/html`, 302 y 200 `image/jpeg` de 1 MB + 1 → "sin portada" (URL de AbeBooks en
     fallidos).
  10. CEGAL relleno y AbeBooks lanza `IOException` (no cancelada) → se relanza y la URL de
      AbeBooks entra en fallidos.
  11. CEGAL relleno con la llamada cancelada (`call.cancel()` antes de comprobar el respaldo) →
      "sin portada", sin petición a AbeBooks y sin añadir la URL de AbeBooks a fallidos.
  12. La petición a AbeBooks conserva el `User-Agent` de la original y no lleva `Referer`.
  13. Entrada con URL de AbeBooks (`https://pictures.abebooks.com/isbn/9788498140620-us.jpg`) →
      "sin portada" sin llegar al de detrás.
  14. Rede "sin portada" (GIF de 43 bytes) → "sin portada"; no se pide AbeBooks.
  15. Los casos de C5 (CEGAL) y C12 (Rede) siguen pasando; los de C5 que esperaban "sin portada"
      de CEGAL se ejecutan con `abeBooksEnabled = false` o esperan ahora la petición a AbeBooks
      (Minor del developer, siempre que los casos 1 a 14 estén cubiertos).
- **Test de `LocalCoverCacheInterceptor` (C14):** una respuesta de AbeBooks 200 `image/jpeg` con
  `cache-control: max-age=630720000,public` sale intacta.
- **Tests de las funciones puras (C14):** la tabla de casos límite de arriba.

### 3d.3 GIF de CEGAL sin extensiones de aplicación (ADR-053) — vigente (2026-12-22)

> **Vigente.** [ADR-053](adr/ADR-053-limpiar-gif-de-cegal-antes-de-decodificar.md) Accepted el
> 2026-12-22 con la opción A y los puntos de detalle recomendados (palabras del usuario,
> transmitidas literalmente por la sesión principal: "Acepto ADR-053 con GIFs sintéticos"). Es el
> contrato del paso C15 (`ui-models.md`, 7.8.3). Solo `:data`; ningún contrato público cambia.
> Los tests usan **solo GIF sintéticos** construidos en el código del test: sin fichero real de
> CEGAL en el repositorio y sin descargas.

Motivo (ADR-053, hechos): un GIF real de CEGAL (`9788410287433`, 74.442 bytes) con ~9 KB de
extensiones de aplicación no lo decodifica `BitmapFactory` (Coil 3.6.3, `BitmapFactoryDecoder`);
sin ellas (65.896 bytes) sí.

```kotlin
// data.cover, its own file (e.g. GifApplicationExtensions.kt) — pure: no android.*, no okhttp3.*,
// no coil3.*. Never throws.
/**
 * Returns [gif] without its Application Extension blocks (0x21 0xFF, block size 11, data
 * sub-blocks, 0x00 terminator), keeping every other byte, in the same order and unchanged:
 * header, logical screen descriptor, global colour table, Graphic Control (0xF9), Comment (0xFE)
 * and Plain Text (0x01) extensions, image descriptors (0x2C) with their local colour tables and
 * LZW data, the trailer (0x3B) and any byte after it.
 *
 * Returns the very same array instance ([gif] itself) when:
 * - [gif] does not start with "GIF87a" or "GIF89a", or is shorter than 13 bytes;
 * - it has no Application Extension;
 * - its structure is unexpected: an unknown block introducer, a length or sub-block that runs past
 *   the end of the array, or the end of the array reached before the trailer (truncated).
 */
internal fun stripGifApplicationExtensions(gif: ByteArray): ByteArray
```

**Recorrido** (especificación GIF89a, W3C; ADR-053, hecho 7):
1. Cabecera (6) y descriptor de pantalla (7). Si el bit `0x80` del byte 10 está a 1, sigue la tabla
   global de `3 × 2^((byte10 and 7) + 1)` bytes.
2. Bloques hasta el trailer: `0x21` → etiqueta y subbloques hasta el terminador `0x00` (se omiten
   si la etiqueta es `0xFF`; se copian si no); `0x2C` → descriptor de 10 bytes, tabla local si su
   bit `0x80` está a 1 (`3 × 2^((flags and 7) + 1)`), un byte de tamaño mínimo de código LZW y
   subbloques hasta `0x00`; `0x3B` → se copia desde ahí hasta el final y se termina; cualquier otro
   byte → original.
3. Cada lectura comprueba los límites del array antes de leer (un índice fuera de rango es
   "estructura inesperada", nunca una excepción). Capturar excepciones genéricas como red de
   seguridad no sustituye esas comprobaciones; si el developer añade una, es Minor siempre que
   `./gradlew lint` y el análisis estático no den avisos.
4. Salida ≤ entrada; la entrada ya está limitada a 1 MB por las reglas comunes (3d, paso 4). Un
   solo array de salida, sin copias intermedias del fichero entero aparte de esa.

**`CoverResponseInterceptor`: dónde se aplica** (amplía el paso 3.1 de 3d.2; el resto del algoritmo
no cambia):
- Solo a la respuesta de la **pata de CEGAL** ya **aceptada** como portada (200, `image/*`, ≤ 1 MB,
  no es el relleno), justo antes de devolverla. Nunca a la respuesta de AbeBooks (paso 3.2 de 3d.2),
  ni a la de la Rede, ni a "sin portada".
- La función recibe el cuerpo completo. Como el cuerpo aceptado mide como mucho 1 MB, los bytes de
  `peekBody(1 MB + 1)` que ya leen las reglas comunes **son** el cuerpo entero y pueden reutilizarse
  (cómo se pasan de la comprobación a este paso es Minor del developer).
- Si la función devuelve el **mismo** array (`===`): se devuelve la respuesta original intacta, sin
  consumir su cuerpo.
- Si devuelve otro array: se **cierra** la respuesta original y se devuelve
  `response.newBuilder().body(stripped.toResponseBody(<MediaType del cuerpo original>))
  .header("Content-Length", stripped.size.toString()).build()`. Se conservan el código, el mensaje,
  la petición, `cacheResponse`/`networkResponse` y las demás cabeceras (`Content-Type`,
  `Cache-Control`, `ETag`, `Last-Modified`…). `Content-Length` se **sustituye** (`header`, no
  `addHeader`) por el tamaño nuevo, para no anunciar 74.442 bytes con un cuerpo de 65.896.
- La URL **no** entra en `failed` (es una portada válida) y no se pide AbeBooks.

**Caché (ADR-053, hecho 8):** la caché HTTP está por debajo de los interceptores de aplicación, así
que guarda el GIF **original** de CEGAL con sus cabeceras (180 días); `LocalCoverCacheInterceptor`
no cambia. La limpieza se repite en cada carga que llega al interceptor (red o caché en disco); la
caché en memoria de Coil guarda el bitmap decodificado y no repite nada.

**Casos límite** (sobre `stripGifApplicationExtensions`):

| Entrada | Resultado |
|---------|-----------|
| GIF89a con tabla global, 4 extensiones de aplicación (identificadores `ImageMagick`, `MGK8BIM0000`, `MGKIPTC0000`, `ICCRGBG1012`, alguna con más de 255 bytes, es decir, varios subbloques), una de control gráfico, una imagen y trailer (la forma del GIF real) | Los mismos bytes sin las 4 extensiones; tamaño = original − suma exacta de las 4 |
| GIF sin extensiones de aplicación (con control gráfico y comentario) | El mismo array (`===`) |
| `GIF87a` sin extensiones | El mismo array |
| Extensión de aplicación **después** de la imagen, antes del trailer | Se quita; el resto igual |
| Bytes después del trailer | Se conservan tal cual |
| Imagen con tabla local de colores y una extensión de aplicación delante | Se quita la extensión; la tabla local y los datos LZW, intactos |
| Sin tabla global (bit `0x80` del byte 10 a 0) | Se recorre igual |
| Varios fotogramas con `NETSCAPE2.0` (bucle) y control gráfico delante de cada uno | Se quita `NETSCAPE2.0`; los fotogramas y sus controles gráficos, intactos |
| PNG, JPEG, `""`, `"GIF89"` (5 bytes), 12 bytes de cabecera | El mismo array |
| Cortado dentro de una extensión de aplicación, dentro de los datos LZW o sin trailer | El mismo array |
| Tabla global anunciada más larga que el array; subbloque cuya longitud pasa del final | El mismo array |
| Byte de bloque desconocido (por ejemplo `0x00` donde se espera `0x21`, `0x2C` o `0x3B`) | El mismo array |

- **Datos de prueba (ADR-053, punto 6, A, Accepted):** **solo** GIF sintéticos construidos por un
  ayudante del test (cabecera, tablas, bloques y subbloques), con un GIF mínimo válido de 1 × 1 o
  2 × 2 como base. Ningún fichero de terceros en el repositorio (tampoco el GIF real de CEGAL en
  `data/src/test/resources/`) y ningún test descarga ni pide nada a la red.
- **Comprobación opcional de validez:** si compila sin dependencias nuevas en los tests de `:data`,
  el test puede decodificar la salida con `javax.imageio.ImageIO` (JDK) y comprobar el tamaño en
  píxeles; si no compila, se omite (Minor). No sustituye a la prueba en el dispositivo: el fallo es
  de `BitmapFactory` y no se reproduce en la JVM.

**Tests de `CoverResponseInterceptor` (C15)**, como en C5, C12 y C14 (un `OkHttpClient` de test con
el interceptor y, detrás, un interceptor de respuestas fijas que registra las URL; sin red), con la
URL `cegalCoverUrl("9788410287433")`:
1. CEGAL 200 `image/gif` con el GIF sintético con extensiones de aplicación (≥ 1.024 bytes, con
   `Cache-Control`, `ETag` y `Content-Length` originales) → 200, cuerpo = la salida de la función,
   `Content-Type` `image/gif`, `Content-Length` = tamaño nuevo (un único valor), `Cache-Control` y
   `ETag` iguales; solo se pidió CEGAL; nada en fallidos.
2. CEGAL 200 `image/gif` sin extensiones de aplicación → cuerpo y cabeceras idénticos a los
   originales.
3. CEGAL 200 `image/gif` cortado (estructura inesperada) → se devuelve intacto, como portada (no
   "sin portada", no AbeBooks).
4. CEGAL 200 `image/jpeg` con bytes de JPEG → intacto.
5. CEGAL relleno → AbeBooks como en C14; una respuesta de AbeBooks 200 `image/gif` con extensiones
   de aplicación se devuelve **intacta** (AbeBooks no se limpia).
6. Rede 200 `image/gif` de ≥ 1.024 bytes con extensiones de aplicación → intacta.
7. Los casos de C5, C12 y C14 siguen pasando sin cambios.

No se prueba la caché de extremo a extremo (haría falta `MockWebServer`, fuera de ADR-012): se ve en
la prueba del usuario (`ui-models.md`, 7.8.3, comprobación 21).

## 3e. Dominio de Novedades de cómic (`:domain`) — vigente (2026-12-29)

> Deriva de [ADR-060](adr/ADR-060-fuente-de-novedades-de-comic.md),
> [ADR-061](adr/ADR-061-consulta-diaria-de-novedades-al-abrir.md) y
> [ADR-062](adr/ADR-062-comics-vistos-en-el-dispositivo.md), los tres Accepted. Se implementa
> desde N1, tras el resultado de N0 (`ui-models.md`, 7.14).

```kotlin
// domain.model
data class ComicNewsBookModel(
    val id: BookId,
    /** Full text of the row, responsibility statement included. The UI shortens it. */
    val title: String,
    /** Main author as the OPAC gives it ("Surname, Name"), or null. */
    val author: String?,
    /** Same rules as BookSummaryModel (ADR-050, ADR-051). At most one of the two is not null. */
    val coverIsbn: String?,
    val localCoverId: String?,
    /** Never seen before this app launch (ADR-062). Computed when the page is loaded. */
    val isNew: Boolean,
)

data class ComicNewsPageModel(val books: List<ComicNewsBookModel>, val hasMore: Boolean)

data class ComicNewsStatusModel(
    /** Drives the dot of the bottom bar. */
    val hasUnseen: Boolean,
    /** Unseen books plus the ones seen during this app launch. */
    val newCount: Int,
    /** Books in the list as of the last check, or null if that check failed or never ran. */
    val totalCount: Int?,
)

// domain.error
sealed interface ComicNewsError {
    data object Network : ComicNewsError
    data object Source : ComicNewsError
    /** The OPAC says the list does not exist or is no longer public. */
    data object ListUnavailable : ComicNewsError
}

// domain.repository
interface ComicNewsRepository {
    fun observeStatus(): Flow<ComicNewsStatusModel>

    /**
     * At most one request per calendar day (ADR-061). Success without any request if today's
     * check is already done or the switch is off. The caller ignores the failure.
     */
    suspend fun checkForNews(): Outcome<Unit, ComicNewsError>

    /** page is 0-based. One request. */
    suspend fun getPage(page: Int): Outcome<ComicNewsPageModel, ComicNewsError>

    /** Everything unseen becomes seen; it stays "new" until the next app launch. Idempotent. */
    suspend fun markAllSeen()
}
```

Casos de uso, uno por operación, solo reenvían: `ObserveComicNewsStatusUseCase`,
`CheckComicNewsUseCase`, `GetComicNewsPageUseCase` y `MarkComicNewsSeenUseCase`. En `testFixtures`:
`FakeComicNewsRepository` y `aComicNewsBookModel(...)`.

- Una lista vacía es `Success` con `books` vacía, no un error.
- `CatalogError` no cambia: ninguna otra pantalla se ve afectada por el error nuevo.

## 4d. Datos de Novedades de cómic (`:data`, internos) — vigente (2026-12-29)

> Misma condición que 3e. Lo marcado "Plan B" **no se implementa**: N0 superado con las dos fuentes
> (2026-12-29).

### Fuente remota y parsers

```kotlin
// data.model
internal data class ComicNewsPageDto(val rows: List<ComicNewsRowDto>, val hasNextPage: Boolean)
internal data class ComicNewsRowDto(
    val biblionumber: String,
    val title: String,
    val author: String?,
    val isbns: List<String>,
    val hasLocalCoverSlot: Boolean,
)

// data.datasource.remote
internal const val COMIC_NEWS_SHELF_NUMBER = "681"

internal interface ComicNewsRemoteDataSource {
    /** page is 1-based (OPAC). Throws IOException, SourceException or ListUnavailableException. */
    suspend fun getPage(page: Int): ComicNewsPageDto
    /** Biblionumbers of the RSS, in feed order. Throws IOException or SourceException. */
    suspend fun getAllIds(): List<String>
}
internal class ListUnavailableException(message: String) : Exception(message)

internal fun parseComicNewsPage(html: String): ComicNewsPageDto
internal fun parseComicNewsRss(xml: String): List<String>
```

- Usa el `OkHttpClient` único del OPAC (User-Agent, idioma, sin redirecciones, cookies ni caché). Todo
  lo que no sea 2xx, 3xx incluido, es `SourceException`. La página del filtro no tiene la estructura
  esperada, así que también lo es aunque llegue con 200.
- `parseComicNewsPage`, por orden:
  1. sin `div#usershelves`: `SourceException`;
  2. con `table#listcontents`: filas `td.bibliocol`, con las reglas de `parseSearchResults` (se omite la
     fila sin título o identificador; si se omiten todas, `SourceException`). ISBN con `parseCoins`;
     autor, el primer `a.author` no vacío;
  3. sin tabla y con `div.alert-danger` dentro de `div#usershelves`: `ListUnavailableException`;
  4. sin tabla y con el **aviso de lista vacía** dentro de `div#usershelves`, es decir,
     `div.alert-info a[href*=opac-main.pl]`: página vacía, sin siguiente;
  5. cualquier otra cosa: `SourceException`.

  Regla del paso 4 (decisión del usuario, 2026-12-29: "muestra un error salvo que la lista esté vacía, con
  botón de reintentar"): solo cuenta el aviso reconocido, nunca un `div.alert-info` cualquiera. Sin sesión
  la página lleva siempre otro, "Ingrese para crear novas listas", que enlaza a `opac-user.pl`. Se mira el
  enlace y no el texto, así que no depende del idioma. Koha 18.11 pone ese enlace en el aviso de vacía
  cuando el acceso de usuarios está activado, la misma condición que muestra el de "Ingrese".

  Vale igual para todas las páginas: en una posterior a la primera, el aviso significa que la lista se ha
  acortado y termina la paginación; sin él, es un error y se muestra "Error al cargar más".

  Los pasos 3 y 4 salen de la plantilla de la comunidad, sin verificar en la Rede. Si la plantilla real
  difiere, una lista vacía se verá como error del servicio con "Reintentar" (diseño, estados 6 y 8).
- `hasNextPage`: existe `div.pages a[rel=next]`.
- **El `Content-Type` no se comprueba ni decide el analizador:** el servidor envía el RSS como
  `text/html; charset=UTF-8` (prueba N0, 2026-12-29). La validez la da solo la estructura. N3 lo prueba
  con un RSS servido como `text/html`.
- `parseComicNewsRss` usa siempre el analizador **XML** de jsoup (con el de HTML, `link` queda vacío). Exige
  `rss > channel`; si no, `SourceException`. Lee el identificador de `item > link`, omite los que no lo
  tengan y quita repetidos. Si había `item` y ninguno sirve, `SourceException`. Sin `item`, lista vacía.

### Fuente local (`comic_news.db`, ADR-062)

| Tabla | Columnas |
|-------|----------|
| `known_comics` | `biblionumber` TEXT (clave), `seen` INTEGER |
| `comic_news_state` (una fila, `id = 0`) | `baselineDone` INTEGER, `lastCheckDay` INTEGER nulo (día natural, `LocalDate.toEpochDay()`), `lastTotal` INTEGER nulo |

```kotlin
internal interface ComicNewsLocalDataSource {
    fun observeUnseenIds(): Flow<Set<String>>
    fun observeLastTotal(): Flow<Int?>
    suspend fun lastCheckDay(): Long?
    /** One transaction. Without baseline: all ids seen, baseline done. With it: unknown ids unseen. */
    suspend fun recordCheck(ids: List<String>, day: Long)
    /** Clears the total. day = null leaves lastCheckDay unchanged, so the next launch tries again. */
    suspend fun recordFailedCheck(day: Long?)
    /** One transaction. With baseline, unknown ids are stored as unseen. Returns the unseen among [ids]. */
    suspend fun recordPage(ids: List<String>): Set<String>
    suspend fun unseenIds(): Set<String>
    suspend fun markSeen(ids: Set<String>)
}
```

- `recordCheck` con `ids` vacía guarda el día y total 0, sin tocar la línea base ni las conocidas.
- `recordPage` sin línea base no escribe nada y devuelve vacío.

### Repositorio

```kotlin
@Singleton
internal class DefaultComicNewsRepository @Inject constructor(
    private val remote: ComicNewsRemoteDataSource,
    private val local: ComicNewsLocalDataSource,
    private val clock: Clock,          // java.time; @Provides Clock.systemDefaultZone()
) : ComicNewsRepository

internal const val COMIC_NEWS_DAILY_CHECK_ENABLED = true   // exit plan (ADR-061)

/** False only for UnknownHostException, ConnectException and NoRouteToHostException. */
internal fun consumesDailyCheck(error: Exception): Boolean
```

- `@Singleton` es obligatorio: guarda en memoria `seenThisLaunch`, los identificadores vistos desde que
  arrancó el proceso. Al arrancar está vacío y por eso "Nuevo" desaparece.
- `checkForNews`: si `lastCheckDay` es hoy, no pide nada. Se compara con "distinto de hoy", para que un
  cambio de fecha hacia atrás no bloquee la consulta. Con éxito, `recordCheck`. Con error,
  `recordFailedCheck(hoy)` si `consumesDailyCheck`, y `recordFailedCheck(null)` si no. Una cancelación se
  relanza sin guardar nada.
- `getPage`: pide `page + 1`, llama a `recordPage` y marca `isNew` si el identificador está sin ver o en
  `seenThisLaunch`.
- `markAllSeen`: primero añade los pendientes a `seenThisLaunch` y después los marca en la base de datos.
  `newCount` cuenta la **unión** de los dos conjuntos, así que no parpadea entre los dos pasos.
- **Plan B:** `checkForNews` pide la primera página y usa una función pura,
  `newIdsInFirstPage(pageIds, knownIds)`: son nuevas las desconocidas situadas antes de la última
  conocida de la página, o todas si no hay ninguna conocida. Las desconocidas del final son obras
  antiguas que han subido al salir otras. `getPage` no crea nuevas en páginas posteriores a la primera, y
  el total es siempre nulo.

### Tests (JVM, sin red)

| Pieza | Casos |
|-------|-------|
| `parseComicNewsPage` | Página real (20 filas; primera 2212794, última 2209262; hay siguiente); última página; autor ausente; sin `#usershelves`; aviso de error, también junto al de "Ingrese"; página del filtro (HTML inventado). Paso 4, sin tabla: aviso de vacía solo y junto al de "Ingrese" (vacía, sin siguiente); solo el de "Ingrese", un `alert-info` sin enlace, y un enlace a `opac-main.pl` fuera de un `alert-info` (los tres, `SourceException`); la página real y la última con la tabla quitada (`SourceException`) |
| `parseComicNewsRss` | RSS real (83, primero 2194269, último 2212794); repetidos; sin `item`; HTML en lugar de RSS |
| Repositorio, con fuentes *fake* y reloj fijo | Primera consulta sin nuevas; segunda con dos nuevas; segunda del mismo día sin petición; día siguiente; RSS vacío que no crea línea base; cada tipo de error y el día guardado; página sin línea base; `markAllSeen` conserva `isNew`; un repositorio nuevo sobre la misma fuente local (arranque nuevo) ya no lo da |
| `consumesDailyCheck` | Cada excepción de la lista, un tiempo agotado y `SourceException` |

## 3f. Dominio de las obras de un autor (`:domain`) — vigente (2026-12-29)

> Deriva de [ADR-066](adr/ADR-066-obras-de-un-autor.md) y
> [ADR-068](adr/ADR-068-lista-de-autor-con-la-obra-de-origen.md) (Accepted). Diseño
> [mas-de-este-autor.md](../design/screens/mas-de-este-autor.md) Approved. Pasos W1, W2 y W7 de `ui-models.md`,
> 7.16. El código tiene el parámetro `excluded` hasta W7, que lo quita (4e.1).

```kotlin
/** Authority number of an author in the catalog. Opaque outside :data. */
data class AuthorId(val value: String)

/** [name] is the catalog heading without the role, e.g. "Rushdie, Salman (1947- )". */
data class AuthorModel(val id: AuthorId, val name: String)

// BookDetailModel gains one property; `authors` does not change.
/** Authors with an authority number, in catalog order, unique ids. May be empty. */
val linkedAuthors: List<AuthorModel>

// CatalogRepository gains one operation.
/**
 * All the books of [authorId] at González Garcés. page is 0-based. Main-safe. totalCount is the announced
 * total, or null: only an estimate, it can be higher than the rows the OPAC returns.
 * Never fails with CatalogError.NotFound.
 */
suspend fun getBooksByAuthor(authorId: AuthorId, page: Int): Outcome<SearchPageModel, CatalogError>

class GetBooksByAuthorUseCase @Inject constructor(private val repository: CatalogRepository) {
    suspend operator fun invoke(authorId: AuthorId, page: Int): Outcome<SearchPageModel, CatalogError>
}
```

- `FakeCatalogRepository` y `aBookDetailModel` (`linkedAuthors = emptyList()` por defecto) se amplían.

## 4e. Datos de las obras de un autor (`:data`, internos) — vigente (2026-12-29)

> Deriva de ADR-066 y ADR-068 (Accepted), como 3f.

```kotlin
internal data class AuthorDto(val authorityId: String, val name: String)

// BookDetailDto gains:
val linkedAuthors: List<AuthorDto>

// CatalogRemoteDataSource gains:
/** Same request, parser, single-result handling (ADR-030) and errors as [search], with q=an:{authorityId}. */
suspend fun searchByAuthor(authorityId: String, offset: Int): SearchPageDto
```

- **Autores (`parseBookDetail`):** de cada `h5.author > a:not(.authlink)` cuyo `href` tenga `q=an:` seguido
  de un número. Expresión: `[?&]q=an(?::|%3A)(?:"|%22)?(\d+)`; las comillas son opcionales porque las lleva
  el código de la comunidad. El nombre es el texto del enlace sin `span.relatorcode`, tomado de una copia
  para no alterar `authors`. Se omiten los nombres vacíos y los números repetidos (queda el primero). Los
  enlaces de materias están fuera de `h5.author` y no cuentan.
- **Petición:** `searchUrl("an:{id}", offset)`, sin cambios en esa función. `searchByAuthor` equivale a
  `search("an:{id}", offset)`, también con la redirección; `search` se comporta igual que hoy.
- **Repositorio:** `offset = page * 20`; devuelve la página sin filtrar y sin tocar el total.

| Pieza | Tests |
|-------|-------|
| `parseBookDetail` | `detail-1803751.html`: (167108, "Rushdie, Salman (1947- )") y (34580, "Calvo, Javier (1973- )"), sin "[tradutor]" ni materias. `detail-9788415628071.html`: (109788, "Loeb, Jeph") y (168761, "Sale, Tim (1956-)"). Con HTML inventado: enlace `au:`, autor sin enlace, número repetido, `an%3A` y comillas |
| `parseSearchResults` | Página de `an:109788`: 13 filas, total 16, sin siguiente |
| Fuente remota | URL con `q=an:109788` y el límite; redirección a una ficha (dos llamadas, un resultado); 500 y otra redirección dan `SourceException` |
| Repositorio | Devuelve todas las obras y el total tal cual (16, nulo); `offset` de la página 1 |

### 4e.1 Qué cambia en W7 respecto al código de W2 — vigente (2026-12-29)

> [ADR-068](adr/ADR-068-lista-de-autor-con-la-obra-de-origen.md) (Accepted). 3f y 4e ya describen el resultado.

- Se quitan `excluded` y `excludedBiblionumber` de las tres firmas, el caso especial de la redirección, el
  filtro y la resta del repositorio.
- Tests que cambian. Fuente remota: con redirección, siempre dos llamadas y un resultado; se quita el caso de
  la página vacía con una llamada. Repositorio: devuelve todas las obras y el total tal cual (16, nulo), y
  `offset` de la página 1; se quitan los casos de exclusión.

### 4e.2 Orden por año (W8) — vigente (2026-12-29)

> [ADR-069](adr/ADR-069-orden-por-ano-de-las-obras-de-un-autor.md) **Accepted**. Desde W8, estas firmas
> sustituyen a las de 3f y 4e. Amplía contratos públicos de `:domain`.

```kotlin
// :domain, domain.model
/** Order of an author's books by publication year, as sorted by the catalog. */
enum class BookOrderModel { NEWEST_FIRST, OLDEST_FIRST }

// CatalogRepository: `order` is required, with no default value
suspend fun getBooksByAuthor(authorId: AuthorId, order: BookOrderModel, page: Int): Outcome<SearchPageModel, CatalogError>

// GetBooksByAuthorUseCase
suspend operator fun invoke(authorId: AuthorId, order: BookOrderModel, page: Int): Outcome<SearchPageModel, CatalogError>

// :data, internal. CatalogRemoteDataSource; `search` does not change
suspend fun searchByAuthor(authorityId: String, sortBy: String, offset: Int): SearchPageDto

/** NEWEST_FIRST -> "pubdate_dsc", OLDEST_FIRST -> "pubdate_asc". */
internal fun BookOrderModel.toSortBy(): String

/** [sortBy] null: the parameter is not sent. */
internal fun searchUrl(query: String, offset: Int, sortBy: String? = null): HttpUrl
```

- `search` y `searchByAuthor` comparten el mismo código privado, incluida la redirección con un único
  resultado (ADR-030). La petición de la ficha no lleva `sort_by`.
- Los valores `pubdate_*` no salen de `:data`. El orden recibido no se toca: ni se reordena ni se comprueba.

| Pieza | Tests |
|-------|-------|
| `searchUrl` y `search` | Sin `sort_by`, como hoy |
| `searchByAuthor` | `sort_by` enviado una sola vez, también con `offset` 20; redirección a una ficha: dos llamadas, la segunda sin `sort_by`, un resultado y total 1 |
| `toSortBy` y repositorio | Los dos valores; `offset` de la página 1 con cada orden; las obras, en el orden recibido |
| Caso de uso | Pasa autor, orden y página |

## 3g. Dominio de Explorar (`:domain`) — vigente (2026-12-30)

> [ADR-071](adr/ADR-071-comics-por-tematica.md) Accepted. Diseño
> [explorar.md](../design/screens/explorar.md) Approved. Paso E2 de `ui-models.md`, 7.18. Amplía contratos públicos.

```kotlin
/** Themes of the Explore screen. How the catalog names them is known only by :data. */
enum class ComicThemeModel {
    ADVENTURE, FANTASY, SCIENCE_FICTION, HORROR, MYSTERY, HUMOR, HISTORICAL, BIOGRAPHICAL,
    EVERYDAY_LIFE, SOCIAL_POLITICAL, SUPERHERO, MANGA, ROMANCE, EROTIC,
}

/** Order of a list of books, as sorted by the catalog. */
enum class BookOrderModel { NEWEST_FIRST, OLDEST_FIRST, MOST_POPULAR }

// CatalogRepository gains one operation.
/**
 * Comics of [theme] at González Garcés. page is 0-based. Main-safe. totalCount is the announced total, or
 * null. Never fails with CatalogError.NotFound.
 */
suspend fun getComicsByTheme(theme: ComicThemeModel, order: BookOrderModel, page: Int): Outcome<SearchPageModel, CatalogError>

class GetComicsByThemeUseCase @Inject constructor(private val repository: CatalogRepository) {
    suspend operator fun invoke(theme: ComicThemeModel, order: BookOrderModel, page: Int): Outcome<SearchPageModel, CatalogError>
}
```

- El dominio no impide pedir las obras de un autor por popularidad; la pantalla no lo ofrece.
- `FakeCatalogRepository` se amplía.

## 4f. Datos de Explorar (`:data`, internos) — vigente (2026-12-30)

> Deriva de ADR-071 (Accepted).

```kotlin
// CatalogRemoteDataSource gains:
/** Same parser, single-result handling (ADR-030) and errors as [search]. Only the URL differs (below). */
suspend fun searchByGenre(genre: String, sortBy: String, offset: Int): SearchPageDto

/** Percent-encodes [genre] as ISO-8859-1, with spaces as %20: "Cómic de terror" -> "C%F3mic%20de%20terror". */
internal fun encodeGenre(genre: String): String

/** Exact Spanish name of the genre in the catalog, accents included. */
internal fun ComicThemeModel.genreName(): String

// BookOrderModel.toSortBy(): MOST_POPULAR -> "popularity_dsc"
```

URL, con los parámetros en este orden. Es la forma que probó el usuario:

```
opac-search.pl?idx=&q=*&limit=branch%3ABC&limit=index-term-genre.raw:C%25F3mic%2520de%2520terror&sort_by=popularity_dsc&offset=20
```

- **Doble codificación.** `encodeGenre` hace la primera, en Latin-1; la segunda la hace `addQueryParameter`, que
  convierte cada `%` en `%25`. No se usa `addEncodedQueryParameter`. En la URL los dos puntos pueden salir como `%3A`:
  equivale. `URLEncoder` escribe los espacios como `+`; tienen que acabar en `%20`.
- La biblioteca va en `limit=branch:BC`, no en `branch_group_limit`: es lo probado con el filtro de género. `search` y
  `searchByAuthor` no cambian.
- **Un solo `limit` de género.** Varios se combinan con "y" y pierden obras.

Nombres, comprobados uno a uno en el filtro "Xénero" de `Generos.html`:

| Temática | Nombre |
|----------|--------|
| `ADVENTURE` | Cómic de aventuras |
| `FANTASY` | Cómic fantástico |
| `SCIENCE_FICTION` | Cómic de ciencia ficción |
| `HORROR` | Cómic de terror |
| `MYSTERY` | Cómic de intriga y misterio |
| `HUMOR` | Cómic de humor |
| `HISTORICAL` | Cómic histórico |
| `BIOGRAPHICAL` | Cómic biográfico |
| `EVERYDAY_LIFE` | Cómic de la vida cotidiana |
| `SOCIAL_POLITICAL` | Cómic social y político |
| `SUPERHERO` | Cómic de superhéroes |
| `MANGA` | Cómic manga |
| `ROMANCE` | Cómic romántico |
| `EROTIC` | Cómic erótico |

| Pieza | Tests |
|-------|-------|
| `genreName` | Las 14 temáticas, sin repetir; todos empiezan por "Cómic"; cada uno existe tal cual en el fragmento guardado del filtro (`genre-facet.html`) |
| `encodeGenre` | "Cómic de terror" y "Cómic de superhéroes"; espacios como `%20`, nunca `+` |
| `searchByGenre` | La URL **en crudo** contiene `C%25F3mic%2520de%2520terror`; `q=*`, los dos `limit`, `sort_by` y `offset`; redirección a una ficha: un resultado; 500: `SourceException` |
| `toSortBy` | El valor nuevo; los dos de año no cambian |
| Repositorio y caso de uso | Pasan temática, orden y página; `offset` de la página 1; obras en el orden recibido |

## 4g. Ficha filtrada por biblioteca (`:data`, interno) — vigente (2026-12-30)

[ADR-074](adr/ADR-074-ficha-solo-con-ejemplares-de-la-biblioteca.md) (Accepted). No cambia ningún contrato de
`:domain`, ninguna firma ni el parser: solo la dirección que construye `detailUrl`.

```kotlin
/**
 * Detail page with only the copies of González Garcés. Without the filter the OPAC lists the
 * copies of every library in pages of 25, and only the first page is read (ADR-074).
 */
internal fun detailUrl(biblionumber: String): HttpUrl
// cgi-bin/koha/opac-detail.pl?biblionumber={id}&viewallitems=1&homebranch=BC
```

- El código `BC` se define una sola vez: `LIBRARY_LIMIT` pasa a formarse con él. Las direcciones de búsqueda no
  cambian.
- `isFromTargetLibrary()` se mantiene en los tres usos (ficha, búsqueda con un único resultado y Favoritos).
- No se lee la paginación de ejemplares ni el número de la pestaña "Exemplares", que cuenta los de toda la red.

| Caso | Resultado |
|------|-----------|
| El ejemplar de la biblioteca no está entre los 25 más recientes de la red | Aparece, con su disponibilidad |
| Página filtrada sin filas o sin tabla | `copies` vacía; no es error |
| Sin ejemplares propios: la web avisa y manda los de otras bibliotecas, de 25 en 25 | Se descartan todos; `copies` vacía; no es error ni se piden más páginas |
| Más de 25 ejemplares propios | Los que traiga la primera página; sin más peticiones |

## 3h. Temáticas de una obra (`:domain`) — vigente (2026-12-30)

> [ADR-075](adr/ADR-075-tematicas-en-la-ficha.md) Accepted. Diseño
> [ficha-tematicas.md](../design/screens/ficha-tematicas.md) Approved. Paso G1 de `ui-models.md`, 7.20. Amplía un
> contrato público.

```kotlin
// BookDetailModel gains one property, without default value.
/** Comic themes of the book. Empty for novels and for comics without any of them. The order has no meaning. */
val themes: Set<ComicThemeModel>
```

- `ComicThemeModel` no cambia de valores; su KDoc pasa a "Comic themes of the app", porque ya no es solo de Explorar.
- No hay operación ni caso de uso nuevos: llega con `getBookDetail`, y la lista se pide con `getComicsByTheme`.
- `FavoriteModel` y `BookSummaryModel` no cambian. `aBookDetailModel` gana `themes = emptySet()` por defecto.

## 4h. Datos de las temáticas de una obra (`:data`, internos) — vigente (2026-12-30)

> Deriva de ADR-075 (Accepted), como 3h.

```kotlin
// BookDetailDto gains:
/** Text of every subject link, in page order, repeated ones included. */
val subjects: List<String>

// data.model/ComicGenres.kt: genreName() moves here from data.datasource.remote, unchanged.
internal fun ComicThemeModel.genreName(): String

/** Themes whose [genreName] is exactly one of [subjects]. */
internal fun comicThemesOf(subjects: List<String>): Set<ComicThemeModel>
```

- **Parser:** texto, sin espacios en los extremos, de `span.results_summary.subjects a:not(.authlink)`; se omiten los
  vacíos. Sin ese bloque, lista vacía: no es error. No se usa la etiqueta "Materia(s)".
- **Conversión:** `BookDetailDto.toModel()` rellena `themes` con `comicThemesOf(subjects)`. `toSearchResultDto()` no cambia.
- **Comparación exacta**, con tildes y mayúsculas. No se normaliza, ni se busca una parte del texto, ni se añaden variantes.
- **Un solo sitio para los nombres.** `genreName` cambia de paquete para que `data.model` no dependa de
  `data.datasource.remote`. `encodeGenre` se queda allí, en `GenreEncoding.kt`.
- **Favoritos:** `checkAvailability` usa la misma conversión e ignora `themes`. Ni entidades, ni esquema, ni migración.

| Pieza | Tests |
|-------|-------|
| Parser | `detail-9788415628071.html`: cuatro materias, con "Cómic americano" repetida y sin autores. `detail-1803751.html`: cuatro, todas "Novela…". Fragmento nuevo de 2118251 (`ui-models.md`, 7.20): siete, la última ("Cómic e novela gráfica") sin número de autoridad; ADR-075 lista solo las otras seis. Sin el bloque, y con enlaces vacíos: lista vacía |
| `comicThemesOf` | Cada uno de los 14 nombres da solo su temática; repetidas, una. Dan vacío: "Novela histórica", "Banda deseñada de terror", "Cómic de superheroes", "Cómic de fantasía", "Cómic", "Cómic manga -- Historia" y "cómic de terror" |
| `toModel` | 1567555: `SUPERHERO`. 2118251: `HISTORICAL` y `SOCIAL_POLITICAL`. 1803751: vacío. Sin ejemplares propios, las mismas temáticas |
| Repositorios | `getBookDetail` devuelve `themes` con una sola petición. `checkAvailability` guarda lo mismo que hoy |

## 3i. Filtro de una temática de cómic (`:domain`) — vigente (2027-01-01)

> [ADR-078](adr/ADR-078-filtros-que-aplica-el-catalogo.md) Accepted. Diseño
> [filtro-tematicas.md](../design/screens/filtro-tematicas.md), Approved. Paso L1 de `ui-models.md`, 7.21. Cambia un
> contrato público.

```kotlin
enum class ComicOriginModel { EUROPEAN, AMERICAN, MANGA }

/** Audience of a comic. Which catalog values each one groups is known only by :data. */
enum class ComicAudienceModel { ADULT, TEEN, CHILDREN }

/** Both ends included. Null: open. At least one end is set, and from <= to. */
data class YearRangeModel(val from: Int?, val to: Int?)

/** Null: no limit. */
data class ComicFilterModel(
    val origin: ComicOriginModel? = null,
    val years: YearRangeModel? = null,
    val audience: ComicAudienceModel? = null,
)

// CatalogRepository.getComicsByTheme and GetComicsByThemeUseCase gain `filter`, without default value:
suspend fun getComicsByTheme(
    theme: ComicThemeModel, filter: ComicFilterModel, order: BookOrderModel, page: Int,
): Outcome<SearchPageModel, CatalogError>

```

- "Solo disponibles" no está en el dominio: es cosa de la pantalla (ADR-079).
- `FakeCatalogRepository` se amplía. `SearchPageModel` y `BookSummaryModel` no cambian.

## 4i. Datos del filtro (`:data`, internos) — vigente (2027-01-01)

> Deriva de ADR-078 (Accepted), como 3i.

```kotlin
/** Everything a theme list sends besides the library. */
internal data class ThemeSearchRequest(
    val genres: List<String>,        // one; two only with an origin
    val audiences: List<Char>,       // "ta" values; empty: not sent
    val years: IntRange?,            // both ends always set
    val sortBy: String,
    val offset: Int,
)

// CatalogRemoteDataSource: replaces searchByGenre(genre, sortBy, offset).
suspend fun searchByTheme(request: ThemeSearchRequest): SearchPageDto

/** Null ends become 1900 and the year of [clock]. */
internal fun YearRangeModel.toClosedRange(clock: Clock): IntRange
```

Ejemplo, "Cómic histórico" europeo, de 2022 en adelante e infantil:

```
opac-search.pl?idx=&q=*&limit=branch%3ABC&limit=index-term-genre.raw:C%25F3mic%2520hist%25F3rico
  &limit=index-term-genre.raw:C%25F3mic%2520europeo&limit=mc-ta.raw:b&limit=mc-ta.raw:c
  &limit-yr=2022-2027&sort_by=popularity_dsc&offset=0
```

- **Público:** con un valor, `limit=ta.raw:x`; con varios, un `limit=mc-ta.raw:x` por valor. Ningún otro límite `mc-`: todos se
  suman entre sí (`koha-opac.md`, sección 4).
- Sin filtros, la dirección es **idéntica** a la de 4f.
- El `Clock` ya lo aporta `DataModule`.

| Pieza | Tests |
|-------|-------|
| URL | En crudo: cada filtro solo y todos juntos; uno y varios públicos; segundo género codificado dos veces; sin filtros, igual que hoy; todos los filtros también con `offset` 20 |
| `toClosedRange` | Los dos extremos, solo uno, un solo año |
| Repositorio y caso de uso | Cada origen y cada público, con sus valores; pasan temática, filtro, orden y página |

## 3j. Libros infantiles (`:domain`) — vigente (2027-01-01)

> Deriva de ADR-076, ADR-080 y ADR-082 (Accepted). Pasos I1 e I2 de `ui-models.md`, 7.22. ADR-080 cita
> esta sección y la 4j con su número anterior, 3i y 4i. Diseño
> [explorar-infantil.md](../design/screens/explorar-infantil.md), Approved. Cambia contratos públicos.

```kotlin
enum class ChildrenThemeModel {
    STORIES, ANIMALS, ADVENTURE, FANTASY, HUMOR, MYSTERY, SCARY, REAL_LIFE, WORLD_AROUND_ME, POETRY_AND_SONGS,
    SURPRISE_BOOKS, COMIC,
}

enum class ChildrenAgeModel { UP_TO_5, FROM_6_TO_8, FROM_9_TO_13 }

/** What a children's list contains. */
sealed interface ChildrenListModel {
    data class Theme(val theme: ChildrenThemeModel) : ChildrenListModel
    /** Comics of [theme], from 6 to 13. Requires [hasChildrenList] (IllegalArgumentException). */
    data class Comics(val theme: ComicThemeModel) : ChildrenListModel
}

/** False only for EROTIC (ADR-082). */
val ComicThemeModel.hasChildrenList: Boolean

/** False for Theme(COMIC) and for Comics: they start at 6. */
val ChildrenListModel.includesUpTo5: Boolean

/** Null: no limit. */
data class ChildrenFilterModel(val age: ChildrenAgeModel? = null, val years: YearRangeModel? = null)

// CatalogRepository gains one operation, and GetChildrenBooksUseCase with the same parameters:
/**
 * Loanable books from 0 to 13 at González Garcés. page is 0-based. Main-safe. Never fails with
 * CatalogError.NotFound. [ChildrenFilterModel.age] UP_TO_5 requires [includesUpTo5] (IllegalArgumentException).
 */
suspend fun getChildrenBooks(
    list: ChildrenListModel, filter: ChildrenFilterModel, order: BookOrderModel, page: Int,
): Outcome<SearchPageModel, CatalogError>

// BookDetailModel gains, without default value (ADR-080):
/** True if any copy of González Garcés is in a children's room. */
val isForChildren: Boolean
/** Children's themes found in the subjects, also when [isForChildren] is false. */
val childrenThemes: Set<ChildrenThemeModel>
```

- `FakeCatalogRepository` y `aBookDetailModel` se amplían. `FavoriteModel` y `BookSummaryModel` no cambian.
- `hasChildrenList` y el `require` de `Comics` se añaden en I2, con su test: `false` solo en `EROTIC`, y crear esa lista falla.
  `BookDetailModel.themes` sigue incluyendo `EROTIC` si está en las materias: se filtra en la pantalla.

## 4j. Datos de las listas infantiles (`:data`, internos) — vigente (2027-01-01)

> Deriva de ADR-076, ADR-077 y ADR-080 (Accepted).

```kotlin
// ThemeSearchRequest (4i) gains:
val loanableBooksOnly: Boolean       // itype.raw:LP and rtype:a

// data.model/ChildrenGenres.kt, same rules as ComicGenres.kt
internal fun ChildrenThemeModel.genreName(): String
internal fun childrenThemesOf(subjects: List<String>): Set<ChildrenThemeModel>

// data.model/CopyRules.kt
internal val CHILDREN_ROOMS = setOf("Infantil e Xuvenil", "Depósito infantil")
/** Target library and exact room name. */
internal fun ItemDto.isInChildrenRoom(): Boolean
```

Ejemplo, "Aventuras" infantil de 2022 en adelante:

```
opac-search.pl?idx=kw&q=*
  &op=not&idx=callnum&q=CE&op=not&idx=callnum&q=CA&op=not&idx=callnum&q=CM&op=not&idx=callnum&q=CU
  &limit=branch%3ABC&limit=index-term-genre.raw:Aventuras&limit=itype.raw:LP&limit=rtype:a
  &limit=mc-ta.raw:a&limit=mc-ta.raw:b&limit=mc-ta.raw:c&limit-yr=2022-2027&sort_by=popularity_dsc&offset=0
```

Público y años, como en 4i. `excludesComicRoom` (4k) siempre es `true`. El parser no cambia.

| Pieza | Tests |
|-------|-------|
| `genreName` infantil | Las 12, sin repetir; cada uno existe en la muestra guardada |
| `getChildrenBooks` | La URL en crudo, con `itype.raw:LP`, `rtype:a` y las cuatro exclusiones; 0 a 13 por defecto; solo b y c en `COMIC` y en los cómics de las 13 temáticas con `hasChildrenList`; cada edad; `UP_TO_5` no admitido; único resultado |
| Temática de cómic | Sigue sin `itype.raw` ni `rtype` |
| Ficha | Antón Piñón: infantil, `HUMOR` y `ANIMALS`. Otra sala u otra biblioteca: no infantil. 2118251: no infantil |

## 4k. Sin la Comicteca (`:data`, interno) — vigente (2027-01-01)

> Deriva de ADR-076 y ADR-081 (Accepted). Amplía 4i. Lo añade L5 (`ui-models.md`, 7.21) y lo reutiliza I1. Ni `:domain` ni `:presentation` cambian.

```kotlin
// ThemeSearchRequest (4i) gains:
/** Leaves out the works with a call number of the adult comics room. */
val excludesComicRoom: Boolean

/** Call number codes of the adult comics room of González Garcés. */
internal val COMIC_ROOM_CODES = listOf("CE", "CA", "CM", "CU")
```

- Con `true`, la dirección empieza por `idx=kw&q=*` y, **seguidos y en este orden**, `op=not`, `idx=callnum` y `q={código}` por cada
  código; después, los límites de siempre. Con `false`, es idéntica a la de hoy (`idx=&q=*`).
- En una temática de cómic es `true` solo con `ComicAudienceModel.CHILDREN`.

| Pieza | Tests |
|-------|-------|
| URL | En crudo, con el orden de los parámetros; con `false`, igual que hoy; `true` con origen, años y `offset` 20 |
| `getComicsByTheme` | `true` solo con `CHILDREN`; sin `itype.raw` ni `rtype` |

## 5. Casos límite

| Caso | Resultado |
|------|-----------|
| Texto vacío o solo espacios | El ViewModel no llama al caso de uso; no hay petición. En la UI, el botón de buscar está desactivado (`ui-models.md`) |
| Búsqueda sin resultados | `Success(SearchPageModel(emptyList(), hasMore = false, totalCount = 0))`, o `totalCount = null` si el total no se puede leer |
| Texto que coincide con el autor, la materia u otro campo y no con el título (por ejemplo, "frank miller") | Los mismos resultados que la web (`idx=` vacío, ADR-032); con el antiguo `idx=ti` daba 0 |
| Búsqueda con un único resultado (Koha redirige a `opac-detail.pl`) | Se pide la ficha y se devuelve `Success(SearchPageModel(listOf(libro), hasMore = false, totalCount = 1))` (ADR-030) |
| Redirección no esperada (cualquier 3xx que no sea la anterior, también en la ficha) | `Failure(CatalogError.Source)` (ADR-030) |
| Sin conexión o timeout de conexión o de lectura (10 s, valores por defecto de OkHttp, ADR-023) | `Failure(CatalogError.Network)` |
| HTTP no 2xx (incluido un bloqueo 403/429) | `Failure(CatalogError.Source)` |
| HTML sin la estructura esperada | `Failure(CatalogError.Source)` |
| Un resultado sin autor, año o editorial | Campo vacío o `null`; no es error |
| Total de resultados ausente o ilegible | `totalCount = null`; no es error |
| Un resultado sin título o sin `biblionumber` (datos críticos) | Se omite ese resultado; el resto de la página se muestra |
| Página con resultados pero todos omitidos por faltar datos críticos | `Failure(CatalogError.Source)` (probable cambio de plantilla) |
| Ficha sin título | `Failure(CatalogError.Source)` |
| Ficha con título pero sin `biblionumber` (ni en `input[name=biblionumber]` ni en `abbr.unapi-id`) | `Failure(CatalogError.Source)`, también en la búsqueda con un único resultado |
| Ejemplar con una sola de las dos señales de disponibilidad, o con las dos en desacuerdo | No disponible (regla "ejemplar disponible", sección 4; provisional) |
| Ejemplar no disponible con `statusClass == "checkedout"` | `CheckedOut(dueDate)`; `dueDate = null` si falta o está en blanco (sección 4; provisional) |
| Ejemplar no disponible con otra clase o sin clase | `Unavailable(statusLabel)`; si `statusLabel` falta o está en blanco, `Unavailable("No disponible")` (sección 4; provisional) |
| Ficha sin ejemplares de la González Garcés | `copies` vacía; no es error |
| Ficha que no existe | `Failure(CatalogError.NotFound)`: Koha 18.11 redirige a `errors/404.pl` (código verificado, ADR-030) y la fuente lo reconoce (ADR-033). Antes de ADR-033 era `Source` |
| Búsqueda con un único resultado cuya ficha redirige a `errors/404.pl` | `Failure(CatalogError.Source)`: `searchBooks` nunca devuelve `NotFound` (ADR-033) |
| Cancelación (nueva búsqueda, salir de la pantalla) | Se relanza `CancellationException`; no es error |
| Añadir un favorito que ya existe | Nada cambia (ni datos ni posición) (ADR-035) |
| Quitar un favorito que no existe | Nada cambia (ADR-035) |
| Comprobar un favorito sin ejemplares de la González Garcés | `Success(false)`; las signaturas guardadas pasan a lista vacía (ADR-033) |
| Comprobar un favorito que se quita mientras la petición está en curso | Devuelve el resultado; no lo vuelve a crear (`replaceShelfMarksIfFavorite`) |
| Comprobar un favorito que ya no está en el catálogo | `Failure(CatalogError.NotFound)`; el favorito no se borra (ADR-033) |
| Abrir la ficha de un favorito | Sus signaturas guardadas se sustituyen por las de la ficha, sin petición extra (ADR-033) |
| Reordenar con el mismo orden guardado (ADR-037) | No se escribe nada; el `Flow` no emite |
| Reordenar con un id que ya no está guardado (ADR-037) | Se ignora ese id; el resto se ordena como se pidió |
| Reordenar mientras se añade un favorito en otro sitio (ADR-037) | El nuevo queda arriba (por `mergeOrder` si entró antes; por `MAX + 1` si entró después); las escrituras no se mezclan (un escritor en SQLite) |
| Añadir tras reordenar (ADR-037) | Entra arriba; el orden manual del resto no cambia |

## 6. Registro del debate

- 2026-12-06, Debate 1 (paquetes): A) por funcionalidad (`domain.common`,
  `domain.catalog`, `data.catalog`); B) por tipo de pieza (`domain.model`,
  `domain.repository`…). El architect recomienda A por escalabilidad y coherencia con
  `:presentation`. El usuario elige **A**.
- 2026-12-06, Debate 2 (búsqueda vacía): A) comprobación `isBlank()` en el ViewModel,
  `String` en las firmas; B) tipo `SearchQuery` que solo se crea con texto válido; C)
  error `CatalogError.EmptyQuery` desde el caso de uso. El architect recomienda B. El
  usuario prioriza la simplicidad y elige **A**. Lo que ve el usuario ante una búsqueda
  vacía se pasa al designer (`docs/open-questions.md`).
- 2026-12-06, Debate 3 (autores): A) lista `authors: List<String>`, fiel a la fuente
  (COinS `rft.au` repetible); B) un solo `author: String?`. El architect recomienda A. El
  usuario elige **A**. Cómo se muestran (primero, todos, "y otros") lo decide el designer.
- 2026-12-06, Debate 4 (año): A) texto `year: String?`, quitando la puntuación ISBD y
  conservando formas como "[1990?]" o "199-"; B) número `year: Int?`. El usuario considera
  muy poco probable ordenar o filtrar por año y elige **A**.
- 2026-12-06, Debate 5 (página de resultados): A) solo `hasMore`; B) además el total,
  extraído de una frase de texto (más frágil). El architect recomienda A. El usuario elige
  **B, con total opcional**: si no se encuentra o falla su lectura, `totalCount = null` y
  no se muestra; nunca es un error.
- 2026-12-06, Debate 6 (disponibilidad en la ficha): A) lista de ejemplares de la González
  Garcés con su estado (`Available`, `CheckedOut(dueDate)`, `Unavailable(label)`); B)
  resumen `isAvailable` + motivo. El architect recomienda A y pasa la fecha de devolución
  a texto (formato no verificado). El usuario elige **A** y añade que **la signatura y la
  sala son imprescindibles y deben mostrarse** (el designer decide cómo). Se añaden
  `callNumber` y `location` a `BookCopy`. La spec no los incluye: actualizarla
  corresponde al usuario (registrado en `docs/open-questions.md`).
- 2026-12-06, Debate 7 (resultados incompletos): A) omitir el resultado sin título o sin
  `biblionumber`; si todos se omiten, `Source`; B) fallar la página entera; C) mostrarlo
  con un título de reserva. El architect recomienda A. El usuario elige **A**, precisando
  que solo se omite por datos críticos (título, identificador); si falta un dato menor
  (año, autor, editorial), el resultado se muestra igualmente.
- 2026-12-06: el usuario aprueba el documento y pasa a Vigente.
- 2026-12-06, Debate 1 revisado: tras aprobar el documento, el architect detecta que la
  organización por funcionalidad contradice la estructura interna de `:data` de ADR-003
  (Accepted), lo que habría exigido un ADR-012. Aclara que "funcionalidad" significaba
  área de negocio (`catalog`, `favorites`), no pantalla, y muestra ambas opciones con
  búsqueda, detalle y favoritos. El usuario elige **B, por tipo de pieza**, como ADR-003:
  considera que A facilita equivocarse y podría obligar a reorganizar directorios al
  escalar. No hace falta ADR nuevo. Se añade el paquete `data.di` para el `@Module` de
  ADR-008.
- 2026-12-06: el usuario aprueba el paquete `data.di`.
- 2026-12-07, `BookId` (debate D2 de `ui-models.md`): según mantenedores de Dagger
  (Slack de Kotlin, fuente comunitaria, época de kapt; no verificado con KSP), Dagger no
  admite `value class`, lo que rompería la inyección asistida de ADR-015. Opciones: A)
  `BookId` como `data class`; B) mantener la `value class` y pasar un `String` a la
  fábrica (exigiría un ADR que sustituyera ese detalle de ADR-015); C) no cambiar y
  comprobarlo al compilar. El architect recomienda A. El usuario elige **A**: `BookId`
  pasa a `data class`. ADR-015 y `conventions.md` no cambian.
- 2026-12-07, ADR-022 (Accepted): los tipos de datos del dominio pasan a `BookSummaryModel`,
  `SearchPageModel`, `BookDetailModel`, `BookCopyModel` y `CopyStatusModel`; se fijan las
  conversiones `toModel()` de `:data`. Las entradas anteriores de este registro conservan
  los nombres de su momento.
- 2026-12-07: corrección de coherencia, sin cambio de decisiones, autorizada por el
  usuario. Se completa `totalCount` en el caso límite "búsqueda sin resultados", el
  comentario de `CatalogError.Network` cita ADR-023 para los timeouts y la cabecera añade
  ADR-014, ADR-015 y ADR-023, que el documento ya citaba.
- 2026-12-08, `AppInfo` (`docs/open-questions.md`, pregunta 29): el User-Agent de ADR-007
  necesita `versionName` y la versión de Android, que `:data` no puede leer (ADR-010).
  B6 los aportó de forma provisional con dos `String` con `@Named` desde `:app`.
  Opciones: A) formalizar los `@Named`; B) un tipo `AppInfo` público en `:data`,
  aportado por `:app` con un `@Module` propio sin configuración de red; C) `:app`
  compone la cadena entera del User-Agent. B y C no necesitan ADR (no cambian ADR-008
  ni ADR-010); abrir `android.os.Build` en `:data` sí lo necesitaría. El usuario elige
  **B, sin ADR**: contrato tipado y comprobado por el compilador, y el formato del
  User-Agent sigue en `:data`, junto a la política de red.
- 2026-12-08, paquetes existentes: el código de B1 a B6 usa dos paquetes que este
  documento no recogía: `:app` en la raíz `com.javiervav.librarycatalog` (no en `.app`)
  y `data.network` (interceptores y `Call.await()`, que la sección 1 situaba en
  `data.datasource.remote`). El usuario pide documentar los paquetes actuales en lugar
  de mover las clases. `data.network` se documenta sin ADR: ADR-003 no fija un
  subpaquete para la infraestructura de red, y `data.di` se añadió por la misma vía. El
  paquete de `:app` **no** se documenta: ADR-003 (Accepted) fija
  `com.javiervav.librarycatalog.app`, y cambiarlo exige un ADR nuevo que sustituya ese
  detalle. Queda pendiente de decisión del usuario.
- 2026-12-08, ADR-028 (Accepted): `:app` usa la raíz `com.javiervav.librarycatalog` como
  paquete base, igual que su `namespace` y su `applicationId`. Se documentan sus paquetes
  en la sección 1.
- 2026-12-09, ADR-030 (Accepted): una búsqueda con un único resultado hace que Koha
  redirija a `opac-detail.pl`, y `parseSearchResults` fallaba. El cliente deja de seguir
  redirecciones. `search` trata esa redirección pidiendo la ficha y devolviendo una
  página de un resultado (`BookDetailDto.toSearchResultDto()`). Las reglas de biblioteca
  objetivo y de disponibilidad se comparten entre la lista y la ficha. Los contratos de
  `:domain` no cambian.
- 2026-12-09, regla "ejemplar disponible" (`docs/open-questions.md`, pregunta del
  developer en el paso 9 de 7.1): la sección 4 no decía cómo se combinan
  `availability` y `statusClass` y definía la regla de forma circular (por
  `ItemDto.toModel()`, que aún no existe). Opciones: Y, O o una sola señal; la única
  ficha real no las distingue. El reviewer recomienda Y por prudencia. El usuario
  decide: "Mantén Y y pásaselo al architect". Se define la regla de forma explícita
  (Y), `ItemDto.toModel()` la reutiliza y queda provisional hasta tener una ficha con
  otros estados. Sin ADR: no cambia dependencias ni contratos de `:domain`. Además, a
  petición del reviewer, se documenta lo ya implementado: una ficha con título pero
  sin `biblionumber` es `SourceException` (opción prudente; el dato es crítico).
- 2026-12-09, índice de búsqueda: "frank miller" da 0 resultados en la app (`idx=ti`) y
  53 en la web (`idx=` vacío, palabra clave). El usuario elige pasar a palabra clave
  ("Opción 1, pásalo al architect"). Se redacta ADR-032, que el usuario acepta el mismo
  día ("Acepto el ADR-032, pásalo al architect"). La sección 4 fija `idx=` vacío. Los
  contratos de `:domain` no cambian.
- 2026-12-09, ejemplares no disponibles (`docs/open-questions.md`, pregunta del
  developer en 7.2, paso 3): la sección 4 no decía cuándo un ejemplar no disponible es
  `CheckedOut` o `Unavailable`, ni qué etiqueta lleva `Unavailable` sin `statusLabel`.
  Regla: `CheckedOut(dueDate)` si y solo si `statusClass == "checkedout"` (`dueDate`
  `null` si falta o está en blanco); el resto, `Unavailable(statusLabel)`, con
  "No disponible" si falta o está en blanco. Palabras del usuario: "Confirmo tu
  recomendación, pásalo al architect" (regla) y "Aprobado "No disponible", relanza el
  paso 3" (texto de reserva). Provisional, como la regla "ejemplar disponible". Sin
  ADR: no cambia dependencias ni contratos de `:domain`.
- 2026-12-09, ADR-033 (Accepted; palabras del usuario: "Sí, marca ADR-033 como
  Accepted"): `CatalogError` gana `NotFound` para una ficha que redirige a
  `errors/404.pl`; `NotFoundException` interna en `:data`. Solo lo produce
  `getBookDetail`. **Pendiente:** (1) resuelto el mismo día, ver la entrada siguiente; (2) el
  `when` exhaustivo sobre `CatalogError` en los mappers de `:presentation` deja de
  compilar al añadir `NotFound`. Qué ve el usuario con `NotFound` en la ficha lo decide
  el designer (`docs/open-questions.md`); el paso del developer que añade `NotFound`
  se define en `ui-models.md` con el plan del bloque de favoritos.
- 2026-12-09, ADR-034 y ADR-035 (Accepted; palabras del usuario: "Sí, marca ADR-034 como
  Accepted" y "Sí, marca ADR-035 como Accepted"): secciones 3b (dominio de favoritos) y
  4b (datos de favoritos) y casos límite de favoritos. Decisiones menores del architect,
  reversibles con una línea: nombres `ShelfMarkModel` y `shelfMarks`; orden "el último
  añadido primero" a falta de diseño; autores y signaturas en tablas propias.
- 2026-12-09, diseño de Favoritos aprobado ("Confirmo la recomendada, apruebo el
  diseño"): se actualizan dos notas, sin cambiar ninguna firma. El orden "el último
  añadido primero" queda confirmado por el diseño. El pendiente (2) de la entrada de
  ADR-033 se resuelve en `ui-models.md`: el mapper común trata `NotFound` en el paso F1
  y la ficha lo muestra como estado propio (secciones 3 y 5b, 7.3; aprobadas por el
  usuario el mismo día).
- 2026-12-09, tarjeta B3 del diseño (sin autor ni año en Favoritos): `FavoriteModel`
  **no cambia**: sigue con `authors` y `year` (ADR-033). Decidido por el usuario, opción
  A: "A, y haz tú el commit de los documentos".
- 2026-12-10, reordenar favoritos (Proposed, pendiente del usuario): con el diseño
  aprobado ("Apruebo el diseño de reordenar, pásaselo al designer"), el architect
  propone ADR-037:
  - reutilizar `addedOrder` como clave de posición, sin migración;
  - `reorderFavorites(orderedIds)` con la regla `mergeOrder`.

  Subsecciones nuevas en 3b y 4b y cuatro casos límite, todas marcadas como Proposed.
  Nada del contrato vigente cambia hasta que se acepte.
- 2026-12-10: ADR-037 Accepted. Palabras del usuario, transmitidas literalmente por la
  sesión principal: "Recomendaciones". Se integran en el contrato vigente
  `reorderFavorites`, `ReorderFavoritesUseCase`, `FavoritesLocalDataSource.reorder` y
  `mergeOrder`; cambian el KDoc del orden de `observeFavorites` y `observeAll` y la nota
  del esquema (`addedOrder` como clave de posición, sin cambio de esquema). Quitadas las
  marcas Proposed.
- 2026-12-10: la tarjeta híbrida de Favoritos (diseño aprobado; ADR-040, Accepted el mismo día) no
  cambia ningún contrato: la clase de la tarjeta y el recuento se calculan en
  `:presentation`. En la sección 3b se añade la nota sobre la garantía de orden de
  `shelfMarks`, verificada en el código de `:data` y en el de Koha 18.11.
- 2026-12-11, tarjetas de socio (Proposed, pendiente del usuario): con el diseño aprobado
  (palabras del usuario, transmitidas por la sesión principal: "Apruebo el diseño. Quiero
  que se haga en una nueva rama."), el architect propone ADR-041 (base de datos propia
  `member_cards.db`, copia propia de la imagen en `noBackupFilesDir`, límite de 5 en la
  transacción, última vista persistida, fuera de la copia de seguridad) y ADR-043
  (preparador de imagen en `:data` con excepción a ADR-010; copia tal cual o PNG reducido;
  sin librería de imágenes). Secciones 3c y 4c nuevas, marcadas como Proposed. Decisiones
  menores del architect, reversibles con una línea: nombres de clases, `MemberCardId` como
  `data class` con un UUID en texto, nombre del fichero de la base de datos y de los
  directorios, longitud del nombre en unidades UTF-16.
- 2026-12-11: ADR-041 a ADR-045 Accepted, opción A en todos (incluida la exclusión de la
  copia en la nube y de la transferencia entre dispositivos). Palabras del usuario,
  transmitidas literalmente por la sesión principal: "Recomendadas." y "Voy a salir y no
  voy a estar en media hora, desarrolla todo para que pueda probar a la vuelta, no quiero
  que haya bloqueos". Las secciones 3c y 4c pasan a vigentes, sin cambios de firma.
