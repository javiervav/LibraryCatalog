# Contratos de dominio y de datos

Derived from: [ADR-001](adr/ADR-001-fuente-de-datos-catalogo.md), [ADR-003](adr/ADR-003-modulos-y-capas.md), [ADR-004](adr/ADR-004-gestion-de-estado-ui-mvi.md), [ADR-005](adr/ADR-005-cliente-http-y-parseo-html.md), [ADR-007](adr/ADR-007-politica-de-red.md), [ADR-008](adr/ADR-008-inyeccion-de-dependencias.md), [ADR-009](adr/ADR-009-anotaciones-inyeccion-en-domain.md), [ADR-011](adr/ADR-011-modelo-de-errores.md)

> **Estado: Vigente.** Aprobado por el usuario el 2026-12-06. Las decisiones de modelado
> están en la sección 6 (Registro del debate).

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
         domain.model               BookId, BookSummary, SearchPage, BookDetail, BookCopy, CopyStatus
         domain.error               CatalogError
         domain.repository          CatalogRepository
         domain.usecase             SearchBooksUseCase, GetBookDetailUseCase
:data    data.repository            DefaultCatalogRepository
         data.datasource.remote     CatalogRemoteDataSource y su implementación, Call.await(),
                                    parsers, SourceException
         data.datasource.local      (vacío en la v1)
         data.model                 DTO (SearchPageDto, SearchResultDto, BookDetailDto, ItemDto)
         data.di                    @Module de Hilt y calificador del dispatcher (ADR-008)
```

- `data.di` no figura en ADR-003; lo añade este documento para ubicar el `@Module` que
  ADR-008 sitúa en `:data`.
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
    /** No connection or timeout (IOException, ADR-005/ADR-007). Shown as "sin conexión". */
    data object Network : CatalogError
    /** HTTP not 2xx or unexpected HTML (ADR-001/ADR-005). Shown as "fallo del servicio". */
    data object Source : CatalogError
}
```

### `BookId`
Propósito: identificador de un registro del catálogo (el `biblionumber` de Koha).

```kotlin
@JvmInline
value class BookId(val value: String)
```

- Opaco para el resto de la app: no se asume que sea numérico. Se usará como argumento
  de navegación.

### Texto de búsqueda (Debate 2)
El texto de búsqueda es un `String`. El ViewModel comprueba `isBlank()` antes de llamar al
caso de uso y no lo llama si el texto está vacío o solo tiene espacios (ADR-007). Lo que
ve el usuario en ese caso lo decide el designer (`docs/open-questions.md`). El
repositorio recibe siempre un texto no vacío; se recomienda quitar los espacios de los
extremos en el ViewModel antes de llamar.

### `BookSummary`
Propósito: un resultado de la lista (spec: título, autor, año y disponibilidad en la
Biblioteca González Garcés).

```kotlin
data class BookSummary(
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

### `SearchPage`
Propósito: una página de resultados para el scroll infinito.

```kotlin
data class SearchPage(
    val books: List<BookSummary>,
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

### `BookDetail`
Propósito: la ficha de un libro (spec: título, autor, año, editorial, ISBN, resumen y
disponibilidad en la Biblioteca González Garcés).

```kotlin
data class BookDetail(
    val id: BookId,
    val title: String,
    val authors: List<String>,      // may be empty; display decided by the designer
    val year: String?,              // display text, ISBD punctuation removed
    val publisher: String?,
    val isbns: List<String>,
    val summary: String?,
    val copies: List<BookCopy>,     // only copies of González Garcés
)

data class BookCopy(
    val status: CopyStatus,
    /** Call number, e.g. "N RUSH qui". Required by the user to find the book. */
    val callNumber: String?,
    /** Shelving location (room), e.g. "Sala préstamo". Required by the user. */
    val location: String?,
)

sealed interface CopyStatus {
    data object Available : CopyStatus
    /** dueDate as the OPAC shows it (format not verified), or null if absent. */
    data class CheckedOut(val dueDate: String?) : CopyStatus
    /** Any other status (not for loan, in transit, lost...). Label as the OPAC shows it. */
    data class Unavailable(val label: String) : CopyStatus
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
    suspend fun searchBooks(query: String, page: Int): Outcome<SearchPage, CatalogError>

    /** Main-safe. */
    suspend fun getBookDetail(id: BookId): Outcome<BookDetail, CatalogError>
}
```

### Casos de uso (ADR-003, ADR-009)

```kotlin
class SearchBooksUseCase @Inject constructor(
    private val repository: CatalogRepository,
) {
    suspend operator fun invoke(query: String, page: Int): Outcome<SearchPage, CatalogError>
}

class GetBookDetailUseCase @Inject constructor(
    private val repository: CatalogRepository,
) {
    suspend operator fun invoke(id: BookId): Outcome<BookDetail, CatalogError>
}
```

- En la v1 solo reenvían al repositorio (coste aceptado en ADR-003).

## 4. Datos del catálogo (`:data`, internos; paquetes según la sección 1)

Todo lo de esta sección es `internal` y no sale de `:data`.

### Fuente remota (ADR-005, ADR-007)

```kotlin
internal interface CatalogRemoteDataSource {
    /** Throws IOException (network) or SourceException (HTTP not 2xx, unexpected HTML). */
    suspend fun search(query: String, offset: Int): SearchPageDto

    /** Throws IOException or SourceException. */
    suspend fun getBookDetail(biblionumber: String): BookDetailDto
}

internal class SourceException(message: String, cause: Throwable? = null) : Exception(message, cause)
```

- Construye las URL de `opac-search.pl` (`idx=ti`, `q`, `branch_group_limit=branch:BC`,
  `offset`) y `opac-detail.pl` (`biblionumber`). El parámetro `language=es-ES` lo añade el
  interceptor (ADR-007), no la fuente.
- Respuesta no 2xx: `SourceException`.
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
- `parseBookDetail` lanza `SourceException` si falta el título.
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
  `SourceException` → `CatalogError.Source`.
- Calcula `offset = page * 20` (tamaño de página del OPAC).
- Filtra los ejemplares de la Biblioteca González Garcés y convierte DTO en modelos de
  dominio (normalización del año, estado de cada ejemplar).

## 5. Casos límite

| Caso | Resultado |
|------|-----------|
| Texto vacío o solo espacios | El ViewModel no llama al caso de uso; no hay petición. Presentación según el designer |
| Búsqueda sin resultados | `Success(SearchPage(emptyList(), hasMore = false))` |
| Sin conexión o timeout de 15 s | `Failure(CatalogError.Network)` |
| HTTP no 2xx (incluido un bloqueo 403/429) | `Failure(CatalogError.Source)` |
| HTML sin la estructura esperada | `Failure(CatalogError.Source)` |
| Un resultado sin autor, año o editorial | Campo vacío o `null`; no es error |
| Total de resultados ausente o ilegible | `totalCount = null`; no es error |
| Un resultado sin título o sin `biblionumber` (datos críticos) | Se omite ese resultado; el resto de la página se muestra |
| Página con resultados pero todos omitidos por faltar datos críticos | `Failure(CatalogError.Source)` (probable cambio de plantilla) |
| Ficha sin título | `Failure(CatalogError.Source)` |
| Ficha sin ejemplares de la González Garcés | `copies` vacía; no es error |
| Ficha que no existe | `Failure(CatalogError.Source)` (respuesta de Koha no verificada) |
| Cancelación (nueva búsqueda, salir de la pantalla) | Se relanza `CancellationException`; no es error |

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
