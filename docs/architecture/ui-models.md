# Modelos de UI: UIState, UIEvent, Mutation y UIModel por pantalla

Derived from: [ADR-003](adr/ADR-003-modulos-y-capas.md), [ADR-004](adr/ADR-004-gestion-de-estado-ui-mvi.md), [ADR-007](adr/ADR-007-politica-de-red.md), [ADR-008](adr/ADR-008-inyeccion-de-dependencias.md), [ADR-011](adr/ADR-011-modelo-de-errores.md), [ADR-012](adr/ADR-012-librerias-de-tests-unitarios.md), [ADR-014](adr/ADR-014-paginacion-de-resultados.md), [ADR-015](adr/ADR-015-libreria-de-navegacion.md), [ADR-021](adr/ADR-021-implementacion-por-pasos.md), [ADR-022](adr/ADR-022-modelos-de-ui-propios.md), [ADR-023](adr/ADR-023-timeouts-por-defecto.md), [ADR-024](adr/ADR-024-texto-de-busqueda-en-la-ui.md), [ADR-025](adr/ADR-025-estado-tras-cierre-del-proceso.md), [ADR-026](adr/ADR-026-revision-por-bloques.md), [ADR-030](adr/ADR-030-busqueda-con-un-unico-resultado.md) (solo sección 7), [ADR-032](adr/ADR-032-busqueda-por-palabra-clave.md) (solo sección 7.1, pasos 10 y 11)

> **Estado: Vigente.** Aprobado por el usuario el 2026-12-07. Las decisiones están en la
> sección 8 (Registro del debate).

El Kotlin de este documento es especificación, no código de producción. Los nombres de
paquete son relativos a `com.javiervav.librarycatalog.presentation`. Los modelos de
dominio (`BookSummaryModel`, `BookDetailModel`, `CatalogError`…) están en
[contracts.md](contracts.md).

Diseños de origen (Approved, 2026-12-07):
[busqueda-y-resultados.md](../design/screens/busqueda-y-resultados.md) y
[ficha.md](../design/screens/ficha.md), con las decisiones posteriores registradas en
`docs/open-questions.md` (preguntas 17, 18, 21 y eliminación de la espera larga,
2026-12-07). El estado 3 ("Cargando, espera larga") de las dos pantallas queda eliminado;
el designer ya lo retiró de los diseños, aprobados de nuevo por el usuario el 2026-12-07
(`docs/open-questions.md`, entrada 24).

## 1. Puntos en debate

| # | Punto | Propuesta del architect | Estado |
|---|-------|-------------------------|--------|
| D1 | Dónde vive el texto del campo de búsqueda | En la UI, con `rememberTextFieldState()`; el evento `Search` lleva el texto (sección 4.2) | **Decidido: A** (2026-12-07); formalizado en [ADR-024](adr/ADR-024-texto-de-busqueda-en-la-ui.md) |
| D2 | `BookId` como `value class` y la inyección asistida de Hilt | `BookId` pasa a `data class` en `contracts.md` (sección 5) | **Decidido: A** (2026-12-07) |
| D3 | Modelos de dominio o modelos de UI en el estado de pantalla | Modelos de UI propios siempre, con nombres `UIModel`/`UIState` | **Decidido en [ADR-022](adr/ADR-022-modelos-de-ui-propios.md)** (Accepted, 2026-12-07) |
| D4 | Ubicación de `LONG_WAIT_THRESHOLD` | — | **Sin objeto**: el aviso de espera larga se elimina (2026-12-07) |

## 2. Reglas comunes

- **Un `UIState` por pantalla como jerarquía sellada:** cada estado del diseño es un
  tipo, de modo que no se pueden representar combinaciones imposibles (por ejemplo,
  "cargando" con lista de resultados). Origen: ADR-004 (todo es estado, reducer
  exhaustivo).
- **Modelos de UI propios** (ADR-022): ningún tipo de `:domain` aparece en `UIState`,
  `UIModel` ni callbacks. La `Mutation` lleva datos de dominio y el reducer los convierte
  con `toUIModel()` (`<Pantalla>UIMapper.kt`). Los `UIModel` llevan datos estructurados,
  no textos: los textos salen de `strings.xml` en los composables.
- **Modelos compartidos** en `presentation/common/` (ADR-022): hoy, `ErrorUIModel`, que
  usan las dos pantallas aprobadas.
- **Estado de elemento de UI fuera del `UIState`** (guía de Google; ADR-004 solo cubre el
  estado de pantalla): texto del campo (D1), posición de la lista, "Leer más" desplegado,
  foco, teclado y animación del esqueleto. Se guardan con `remember`/`rememberSaveable`
  dentro de la entrada de navegación (`conventions.md`, Navegación).
- **Navegación por callbacks** (ADR-004, ADR-015): abrir una ficha
  (`onBookClick: (String) -> Unit`) y volver (`onBack`) no son `UIEvent`.
- **Sin aviso de espera larga** (`conventions.md`, Capa de UI): mientras se carga se
  muestra el esqueleto hasta la respuesta o el error de red (ADR-023). No hay
  temporizadores ni botón "Cancelar".
- **Mutaciones que no aplican:** si una `Mutation` llega en un estado al que no aplica
  (por ejemplo, `NextPageLoaded` fuera de `Results`), el reducer devuelve el estado sin
  cambios. El `when` sobre la `Mutation` es exhaustivo y sin `else` (ADR-004).

## 3. Común (paquete `common`)

```kotlin
// common/ErrorUIModel.kt
sealed interface ErrorUIModel {
    /** Design: "Sin conexión". */
    data object NoConnection : ErrorUIModel
    /** Design: "El catálogo no responde". */
    data object ServiceUnavailable : ErrorUIModel
}

// common/ErrorUIMapper.kt
internal fun CatalogError.toUIModel(): ErrorUIModel
```

| `CatalogError` | `ErrorUIModel` |
|----------------|----------------|
| `Network` | `NoConnection` |
| `Source` | `ServiceUnavailable` |

## 4. Pantalla de búsqueda y resultados (paquete `search`)

### 4.1 UIModel y UIState (`SearchUIState.kt`)

```kotlin
data class BookSummaryUIModel(
    val id: String,
    val title: String,
    val firstAuthor: String?,      // null if the record has no author
    val hasMoreAuthors: Boolean,   // design: "{first author} y otros"
    val year: String?,
    val isAvailable: Boolean,
)

sealed interface SearchUIState {
    /** Design state 1. */
    data object Initial : SearchUIState

    /** Design state 2. No copy of previous results. */
    data class Loading(val query: String) : SearchUIState

    /** Design states 4 to 7. */
    data class Results(
        val query: String,
        val books: List<BookSummaryUIModel>,  // never empty
        val totalCount: Int?,                 // from the first page; null = not shown
        val lastLoadedPage: Int,              // 0-based (ADR-014)
        val hasMore: Boolean,
        val nextPage: NextPageUIState = NextPageUIState.Idle,
    ) : SearchUIState

    /** Design state 8. */
    data class Empty(val query: String) : SearchUIState

    /** Design states 9 and 10. */
    data class Error(
        val query: String,
        val error: ErrorUIModel,
    ) : SearchUIState
}

sealed interface NextPageUIState {
    data object Idle : NextPageUIState
    /** Design state 6. */
    data object Loading : NextPageUIState
    /** Design state 7. Same message for any error, so the error type is not kept. */
    data object Failed : NextPageUIState
}
```

- `query` es el texto enviado (sin espacios en los extremos), no el texto que hay en el
  campo. Se usa para el mensaje de "Sin resultados" («texto»), para "Reintentar" y para
  pedir la página siguiente.
- **Texto del campo (D1, decidido; ADR-024):** vive en la UI con `rememberTextFieldState()`.
  Desde Compose 1.13 el `BasicTextField` basado en valor y el `TextField` de Material 2
  están obsoletos en favor de `TextFieldState` (verificado 2026-12-07, ver Fuentes). Guardarlo
  en el ViewModel, como sugiere Google, añadiría estado mutable fuera del `StateFlow` y
  una propiedad pública más, contra ADR-004. Consecuencias:
  - El botón de buscar se activa en la UI con `text.isNotBlank()`; el ViewModel vuelve a
    comprobarlo (`contracts.md`, texto de búsqueda).
  - "Borrar (X)" llama a `clearText()` en la UI y no toca los resultados (diseño).
  - `rememberTextFieldState()` guarda el texto en el estado guardable, por lo que también
    sobrevive al cierre del proceso: tras un cierre en segundo plano, la búsqueda vuelve a
    `Initial` con el texto escrito (actualización de la pregunta 17(c), 2026-12-07). El
    `UIState` no se guarda para ese caso (ADR-025).

Correspondencia con el diseño:

| Estado del diseño | `SearchUIState` |
|-------------------|-----------------|
| 1. Inicial | `Initial` |
| 2. Cargando | `Loading` |
| 3. Cargando, espera larga | Eliminado (2026-12-07) |
| 4. Resultados | `Results(totalCount != null)` |
| 5. Resultados sin total | `Results(totalCount = null)` |
| 6. Cargando más | `Results(nextPage = Loading)` |
| 7. Error al cargar más | `Results(nextPage = Failed)` |
| 8. Sin resultados | `Empty` |
| 9. Error sin conexión | `Error(error = NoConnection)` |
| 10. Error del servicio | `Error(error = ServiceUnavailable)` |

### 4.2 UIEvent (`SearchUIEvent.kt`)

```kotlin
sealed interface SearchUIEvent {
    /** Search button or keyboard "Search" action. Carries the text of the field (D1). */
    data class Search(val query: String) : SearchUIEvent
    /** Sent by the UI when the last visible item is 5 or fewer from the end (ADR-014). */
    data object LoadNextPage : SearchUIEvent
    /** "Reintentar" at the end of the list (design state 7). */
    data object RetryNextPage : SearchUIEvent
    /** "Reintentar" on a full-screen error (design states 9 and 10). */
    data object Retry : SearchUIEvent
}
```

Callbacks de navegación de la pantalla: `onBookClick: (String) -> Unit` (identificador
del libro, ADR-022).

### 4.3 Mutation (`SearchMutation.kt`)

```kotlin
sealed interface SearchMutation {
    data class SearchStarted(val query: String) : SearchMutation
    data class FirstPageLoaded(val query: String, val page: SearchPageModel) : SearchMutation
    data class FirstPageFailed(val query: String, val error: CatalogError) : SearchMutation
    data object NextPageStarted : SearchMutation
    data class NextPageLoaded(val page: SearchPageModel) : SearchMutation
    data object NextPageFailed : SearchMutation
}
```

### 4.4 UIMapper (`SearchUIMapper.kt`)

```kotlin
internal fun BookSummaryModel.toUIModel(): BookSummaryUIModel
```

| Campo | Regla |
|-------|-------|
| `id` | `id.value` |
| `firstAuthor` | Primer elemento de `authors`, o `null` si está vacía |
| `hasMoreAuthors` | `authors.size > 1` |
| `title`, `year`, `isAvailable` | Sin cambios |

### 4.5 Reducer (`SearchReducer.kt`)

`internal fun reduce(state: SearchUIState, mutation: SearchMutation): SearchUIState`

| Mutation | Estado de partida | Estado resultante |
|----------|-------------------|-------------------|
| `SearchStarted(q)` | Cualquiera | `Loading(q)` |
| `FirstPageLoaded(q, page)` | Cualquiera | `Empty(q)` si `page.books` está vacía; si no, `Results(q, page.books.map { it.toUIModel() }, page.totalCount, lastLoadedPage = 0, page.hasMore)` |
| `FirstPageFailed(q, e)` | Cualquiera | `Error(q, e.toUIModel())` |
| `NextPageStarted` | `Results` | `nextPage = Loading` |
| `NextPageLoaded(page)` | `Results` | `books + page.books.map { it.toUIModel() }` (sin reordenar ni quitar duplicados, ADR-014), `lastLoadedPage + 1`, `hasMore = page.hasMore`, `nextPage = Idle`; `totalCount` se mantiene |
| `NextPageFailed` | `Results` | `nextPage = Failed` |

```mermaid
stateDiagram-v2
    [*] --> Initial
    Initial --> Loading: Search
    Loading --> Loading: Search (reinicia)
    Loading --> Results: primera página con libros
    Loading --> Empty: primera página vacía
    Loading --> Error: fallo
    Results --> Loading: Search
    Empty --> Loading: Search
    Error --> Loading: Search o Retry
    Results --> Results: página siguiente (cargando, cargada o fallida)
```

### 4.6 ViewModel (`SearchViewModel.kt`)

```kotlin
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchBooks: SearchBooksUseCase,
) : MviViewModel<SearchUIState, SearchUIEvent, SearchMutation>(SearchUIState.Initial, ::reduce)
```

Decisiones de `onEvent` (ADR-004: el ViewModel decide leyendo `state.value`):

| Evento | Procede si | Acción |
|--------|-----------|--------|
| `Search(text)` | `text.trim()` no está vacío | Cancela el `Job` en curso (búsqueda o página) y lanza la búsqueda de la página 0 |
| `LoadNextPage` | `Results` con `hasMore` y `nextPage == Idle` | Lanza la página `lastLoadedPage + 1` |
| `RetryNextPage` | `Results` con `nextPage == Failed` | Igual que `LoadNextPage` |
| `Retry` | `Error` | Igual que `Search(state.query)` |

- Un único `Job` para todo el trabajo de la búsqueda (primera página o siguientes): una
  búsqueda nueva cancela también una carga de página en curso (ADR-014).
- "Reintentar" repite la búsqueda fallida (`state.query`), aunque el usuario haya cambiado
  después el texto del campo.

### 4.7 Notas para la pantalla (paso 6)

- El `LazyListState` de los resultados se crea con `rememberLazyListState()` dentro de la
  rama `Results`. Así cada búsqueda nueva empieza arriba (el estado sale de la composición
  durante `Loading`) y la posición se conserva al volver de la ficha y al rotar (pregunta
  17(c)). Supuesto no verificado: que el estado guardable de una rama que sale de la
  composición se descarta; se comprobará al implementar.
- Cada tarjeta lleva `key = { it.id }` (`conventions.md`, Navegación).
- La línea "Autor · año" se compone con `firstAuthor`, `hasMoreAuthors` y `year`; si
  falta uno, no hay separador; si faltan los dos, la línea no aparece (diseño).

## 5. Pantalla de ficha (paquete `detail`)

### 5.1 UIModel y UIState (`DetailUIState.kt`)

```kotlin
data class BookDetailUIModel(
    val title: String,
    val authors: List<String>,             // all of them (design: no "y otros")
    val year: String?,
    val publisher: String?,
    val isbns: List<String>,
    val summary: String?,
    val copies: List<BookCopyUIModel>,     // OPAC order; empty = "Sin ejemplares…"
    val availableCopies: Int,
    val showCopiesSummary: Boolean,        // design: only with 2 or more copies
    val showDataSection: Boolean,          // design: only if publisher or ISBN exist
)

data class BookCopyUIModel(
    val status: CopyStatusUIModel,
    val callNumber: String?,               // null = "Signatura no indicada"
    val location: String?,                 // null = "Sala no indicada"
)

sealed interface CopyStatusUIModel {
    data object Available : CopyStatusUIModel
    data class CheckedOut(val dueDate: String?) : CopyStatusUIModel  // null = "Prestado"
    data class Other(val label: String) : CopyStatusUIModel          // OPAC label as is
}

sealed interface DetailUIState {
    /** Design state 2. Initial state: the load starts when the ViewModel is created. */
    data object Loading : DetailUIState

    /** Design states 1, 7 (no copies) and 8 (missing data). */
    data class Content(val book: BookDetailUIModel) : DetailUIState

    /** Design states 5 and 6 (including a record that does not exist). */
    data class Error(val error: ErrorUIModel) : DetailUIState
}
```

| Estado del diseño | `DetailUIState` |
|-------------------|-----------------|
| 1. Ideal | `Content` |
| 2. Cargando | `Loading` |
| 3. Cargando, espera larga | Eliminado (2026-12-07) |
| 4. Cargando con datos del resultado | Descartado (pregunta 18) |
| 5. Error sin conexión | `Error(NoConnection)` |
| 6. Error del servicio | `Error(ServiceUnavailable)` |
| 7. Sin ejemplares | `Content` con `book.copies` vacía |
| 8. Datos incompletos | `Content` con campos `null` o vacíos |

"Leer más / Leer menos" es estado de elemento de UI (`rememberSaveable`), no del
`UIState`.

**Texto no seleccionable en la v1** (decidido por el usuario, 2026-12-07): la ficha no
usa `SelectionContainer`. La propuesta de `ficha.md` (seleccionar y copiar textos) queda
fuera de la v1. Si se retoma, la opción preferida es un `SelectionContainer` por dato
(signatura, ISBN, título), comprobando con TalkBack que cada tarjeta de ejemplar se sigue
leyendo como una unidad.

### 5.2 UIEvent (`DetailUIEvent.kt`)

```kotlin
sealed interface DetailUIEvent {
    /** "Reintentar" on design states 5 and 6. */
    data object Retry : DetailUIEvent
}
```

Callbacks de navegación: `onBack: () -> Unit`, usado por la flecha y el gesto de atrás.
Si hay una carga en curso, se cancela al salir la entrada de la pila (pregunta 17(c)).

### 5.3 Mutation (`DetailMutation.kt`)

```kotlin
sealed interface DetailMutation {
    data object LoadStarted : DetailMutation
    data class Loaded(val book: BookDetailModel) : DetailMutation
    data class Failed(val error: CatalogError) : DetailMutation
}
```

### 5.4 UIMapper (`DetailUIMapper.kt`)

```kotlin
internal fun BookDetailModel.toUIModel(): BookDetailUIModel
internal fun BookCopyModel.toUIModel(): BookCopyUIModel
internal fun CopyStatusModel.toUIModel(): CopyStatusUIModel
```

| Campo | Regla |
|-------|-------|
| `availableCopies` | Número de ejemplares con estado `Available` |
| `showCopiesSummary` | `copies.size >= 2` (también con 0 disponibles: "0 de 2") |
| `showDataSection` | `publisher != null` o `isbns` no vacía |
| `CopyStatusModel.Available` / `CheckedOut` / `Unavailable` | `Available` / `CheckedOut` / `Other`, sin cambiar `dueDate` ni `label` (un `Unavailable("No disponible")` de reserva de `:data` llega como `Other("No disponible")`; `contracts.md`, sección 4) |
| Resto | Sin cambios |

### 5.5 Reducer (`DetailReducer.kt`)

| Mutation | Estado de partida | Estado resultante |
|----------|-------------------|-------------------|
| `LoadStarted` | Cualquiera | `Loading` |
| `Loaded(book)` | Cualquiera | `Content(book.toUIModel())` |
| `Failed(e)` | Cualquiera | `Error(e.toUIModel())` |

### 5.6 ViewModel (`DetailViewModel.kt`)

```kotlin
@HiltViewModel(assistedFactory = DetailViewModel.Factory::class)
class DetailViewModel @AssistedInject constructor(
    @Assisted bookId: BookId,                 // data class, see D2 (section 6)
    private val getBookDetail: GetBookDetailUseCase,
) : MviViewModel<DetailUIState, DetailUIEvent, DetailMutation>(DetailUIState.Loading, ::reduce) {

    @AssistedFactory
    interface Factory {
        fun create(bookId: BookId): DetailViewModel
    }
}
```

- La entrada de navegación convierte la clave (`Detail(bookId: String)`) a `BookId` y
  llama a `create(...)` (ADR-015). `BookId` no sale del ViewModel hacia la UI (ADR-022).
- Al crearse lanza la carga. Al rotar no se repite (el ViewModel
  sobrevive); al salir de la pila se cancela (pregunta 17(c)).
- `Retry` procede solo en `Error`: emite `LoadStarted` y repite la carga.

## 6. D2: `BookId` y la inyección asistida (decidido)

ADR-015 pasa el identificador al ViewModel de la ficha con la inyección asistida de
Hilt, y `conventions.md` dice que la entrada lo convierte a `BookId` antes de llamar a
`create(...)`. Según mantenedores de Dagger en el Slack de Kotlin (fuente comunitaria,
no verificada con KSP), Dagger no admite clases `value`. Para quitar el riesgo,
`BookId` pasa a ser `data class BookId(val value: String)` en `contracts.md`. ADR-015 y
`conventions.md` no cambian.

## 7. Pasos de implementación por pantalla (ADR-021)

Orden genérico en [modules.md](modules.md). La base común previa (tareas B1 a B8 de
`modules.md`, "Base común: tareas") va antes de la primera pantalla; el tema visual
llega de B7, así que el paso 6 de cada pantalla lo usa y no lo crea. Cada paso es una tarea; los pasos vacíos se omiten. Cada pantalla es un bloque:
el reviewer revisa cada paso y el usuario revisa al final del bloque (ADR-026).

### 7.1 Búsqueda y resultados (primera pantalla)

| Paso | Contenido | Tests |
|------|-----------|-------|
| 1. Dominio | `Outcome`, `CatalogError`, `BookId`, `BookSummaryModel`, `SearchPageModel`; `CatalogRepository` **solo con `searchBooks`**; `SearchBooksUseCase`; en `testFixtures`, `FakeCatalogRepository` (solo búsqueda) y `aBookSummaryModel()`; borrar `DomainPlaceholder.kt` (B2, `modules.md`) | Caso de uso con el fake |
| 2. Parser | `parseSearchResults`, `SearchPageDto`, `SearchResultDto`; HTML real de búsqueda en `src/test/resources` | Parser con HTML real e incompleto (`contracts.md`, casos límite) |
| 3. Datos | `SearchPageDto.toModel()` y `SearchResultDto.toModel()`; `CatalogRemoteDataSource.search` y su implementación; `DefaultCatalogRepository.searchBooks` (offset, errores); `@Binds` | Conversiones; repositorio con fuente fake |
| 4. Estado | `common/ErrorUIModel` y su `toUIModel()`; `BookSummaryUIModel`, `SearchUIState`, `NextPageUIState`, `SearchUIEvent`, `SearchMutation`, `SearchUIMapper`, `reduce` | Mappers (tablas 3 y 4.4); reducer (una prueba por fila de la tabla 4.5) |
| 5. ViewModel | `SearchViewModel` | Flujo de eventos de la tabla 4.6; una búsqueda nueva cancela la anterior y la carga de página en curso |
| 6. Pantalla | `SearchScreen` (con y sin estado) según el diseño | Ninguno |
| 7. Navegación | `AppNavKey.Search` como destino inicial y su entrada en `AppNavigation`; `onBookClick` sin destino todavía (se conecta en 7.2, paso 7) | Ninguno |
| 8. Parser de ficha (ADR-030) | `parseBookDetail`, `BookDetailDto`, `ItemDto` (adelantado desde 7.2, paso 2); HTML real `data/src/test/resources/detail-1803751.html` | Parser con HTML real, sin ejemplares e incompleto (`contracts.md`, casos límite) |
| 9. Un único resultado (ADR-030) | `followRedirects(false)` en el `OkHttpClient`; constante `internal` única con el nombre de la biblioteca objetivo (sale de `SearchResultsParser.kt`); reglas compartidas "ejemplar de la biblioteca objetivo" y "ejemplar disponible" sobre `ItemDto`; `BookDetailDto.toSearchResultDto()`; `CatalogRemoteDataSource.getBookDetail` y su implementación; en `search`, tratamiento del 3xx hacia `opac-detail.pl` y `SourceException` para cualquier otro 3xx (`contracts.md`, sección 4) | Reglas compartidas; `toSearchResultDto()`; fuente con respuestas 3xx simuladas (hacia la ficha, hacia otra ruta, sin `Location`) y la ficha pedida con `language`, sin peticiones reales al OPAC |

Los pasos 8 y 9 se añaden con ADR-030 (2026-12-09), después de implementados los pasos 1
a 7. No cambian `:domain` ni `:presentation`: una búsqueda con un resultado llega como
una página de un elemento.

**Paso 10. Búsqueda por palabra clave ([ADR-032](adr/ADR-032-busqueda-por-palabra-clave.md)).**
ADR-032 Accepted (2026-12-09): el paso está desbloqueado. Requisito previo: el
usuario guarda desde su navegador una página de resultados por palabra clave con filas
(por ejemplo, `opac-search.pl?idx=&q=frank+miller&branch_group_limit=branch:BC`) y la
deja en `data/src/test/resources/search-keyword-frank-miller.html`. Si falta, la sesión
principal se detiene (CLAUDE.md, flujo de implementación).

| Paso | Contenido | Tests |
|------|-----------|-------|
| 10. Palabra clave (ADR-032) | En `searchUrl` (`OpacCatalogRemoteDataSource.kt`), `idx` pasa de `"ti"` a vacío (`""`); el resto de parámetros (`q`, `branch_group_limit=branch:BC`, `offset`) y su orden no cambian. Sin cambios en el parser, en `:domain` ni en `:presentation`; los textos de la UI que dicen "título" **no** se tocan en este paso (dependen del designer, `docs/open-questions.md`) | (1) `searchUrl("frank miller", 0)`: `queryParameterValues("idx") == listOf("")`, la consulta codificada contiene `idx=` (con `=`), `q == "frank miller"`, `branch_group_limit == "branch:BC"`, `offset == "0"`; ningún valor `ti`. (2) En `OpacCatalogRemoteDataSourceTest`, la petición de búsqueda que llega al cliente, ya con el interceptor de idioma, conserva `idx=` vacío y lleva `language=es-ES`. (3) `parseSearchResults` con `search-keyword-frank-miller.html`: tantas filas como resultados muestre la página (20 si hay más de 20), cada una con título y `biblionumber`, `totalCount` igual al total de la página (53 el 2026-12-09, o el que tenga la copia guardada) y `hasNextPage` coherente con la paginación de la copia. Los tests existentes del parser y de la redirección con un único resultado siguen pasando sin cambios. Sin peticiones reales al OPAC |

El paso 10 se añade con ADR-032 (2026-12-09), después de implementados los pasos 1 a 9.
Cambia solo `:data`. Los textos de la pantalla ("Buscar por título" y los otros dos)
irán en un paso aparte cuando el designer actualice el diseño y el usuario lo apruebe.
Los tests existentes que comprueben `idx=ti` (si los hay) se actualizan a `idx=` vacío
en este mismo paso.

**Paso 11. Textos de la búsqueda por palabra clave (ADR-032).** Origen: diseño
[busqueda-y-resultados.md](../design/screens/busqueda-y-resultados.md), Approved el
2026-12-09 (sección "Textos"; palabras del usuario: "Apruebo los tres textos, pásalo al
designer"). Pedido por el usuario el 2026-12-09: "Sí, pídele al architect el paso de los
strings". Depende del paso 10 (hecho).

| Paso | Contenido | Tests |
|------|-----------|-------|
| 11. Textos (ADR-032) | En `presentation/src/main/res/values/strings.xml`, solo estos tres valores (los nombres de recurso no cambian): `search_field_placeholder` = `Buscar por título, autor o ISBN`; `search_initial_text` = `Búsqueda por título, autor o ISBN en los fondos de la Biblioteca González Garcés.`; `search_empty_text` = `No se ha encontrado ningún libro con «%1$s». Probar con otras palabras o con menos.` (se conserva el marcador `%1$s` y las comillas angulares «»). El diseño admite que el marcador se trunque con elipsis si no cabe (línea 29 del diseño): el `Text` del marcador en `SearchInputBar.kt` lleva `maxLines = 1` y `overflow = TextOverflow.Ellipsis` si aún no los tiene (hoy no los tiene, leído 2026-12-09). Nada más cambia: ni `:data`, ni `:domain`, ni el estado, ni otras cadenas | Sin tests nuevos: ningún test unitario usa estas cadenas ni `R.string` (verificado 2026-12-09) y los tests de UI son de una fase posterior (CLAUDE.md). Comprobaciones: `./gradlew` compila, los tests unitarios pasan y `./gradlew lint` sin errores ni avisos (en particular, sin avisos de formato de `search_empty_text`). Comprobación manual que el developer anota en su informe si la hace: el marcador en una línea, con elipsis en un ancho estrecho o con fuente al 200 % |

**Paso 12. Color del botón de buscar: se mantiene `primary`; botón e icono con color
explícito.** Origen: diseño
[busqueda-y-resultados.md](../design/screens/busqueda-y-resultados.md) y
[visual-criteria.md](../design/visual-criteria.md) (sección 5, "Botón circular de
buscar"): fondo `primary` e icono `onPrimary`, el color original. Palabras del usuario
(2026-12-09): "Perdón, me equivoqué de opción, déjalo de la forma original. El problema
que había es que la lupa en mi dispositivo se veia negra, no blanca". Sin ADR: corrige un
componente para que pinte los roles que el tema ya tiene; no cambia dependencias,
versiones, contratos ni el tema. Rama: commits directos sobre `main`, sin pull request
("al ser algo pequeño, quiero los commits en main y push directo sin pull request"); nadie
hace push hasta que el usuario lo pruebe ("Quiero hacer la prueba antes de que hagas
push").

Historia: la primera versión de este paso (opción B, fondo `secondary` e icono
`onSecondary`) se implementó en el commit `d83fd31`, local en `main` y sin push. El
usuario la revierte: la opción B fue un error al elegir. No se reescribe la historia: el
developer hace un commit nuevo encima de `d83fd31`.

**Causa del icono negro (análisis del architect, 2026-12-09).**

- Verificado en el código del proyecto: en el tema claro, `onPrimary` es `0xFFFFFFFF`
  (`theme/Color.kt`); el tema no tiene color dinámico (`theme/Theme.kt`). El tema **no** es
  la causa y no cambia.
- Verificado en el código del proyecto: `res/drawable/ic_search.xml` tiene
  `android:fillColor="#FF000000"`. `Icon` aplica su `tint` como filtro de color y tapa ese
  negro; si el `tint` fuese `Color.Unspecified`, se vería el negro del XML. No es el caso:
  el `Icon` del botón usa el `tint` por defecto (`LocalContentColor.current`).
- Verificado en el código de `material3` (rama `androidx-main`, no la etiqueta exacta del
  BOM `2026.12.00`): `filledIconButtonColors(containerColor = Color.Unspecified,
  contentColor = contentColorFor(containerColor), ...)`. Con `containerColor` sin pasar,
  `ColorScheme.contentColorFor(Color.Unspecified)` devuelve `Color.Unspecified` y el
  `contentColorFor` componible lo sustituye por `LocalContentColor.current` **del sitio de
  la llamada**, no por `onPrimary`. Después, `copy(...)` conserva el fondo por defecto
  (`primary`) porque el fondo vino sin especificar, pero toma ese color de contenido. En
  `SearchInputBar`, dentro del `Scaffold` de `SearchScreen` (sin `containerColor` propio),
  `LocalContentColor` es `contentColorFor(background)` = `onBackground`: `#1A1C1E` en claro
  y `#E1E2E8` en oscuro.
- Supuesto, no verificado (el architect no puede ejecutar `git show`): que el código de
  `d83fd31^` llamaba a `filledIconButtonColors` solo con `disabledContainerColor` y
  `disabledContentColor`, sin `containerColor` ni `contentColor`. Lo apoyan la versión
  anterior de este paso ("los dos últimos, como ahora") y el contraste que midió el
  designer en la captura, unos 2,7:1, que coincide con `#1A1C1E` sobre `#0061A4`. Con ese
  código, el botón sale azul `primary` con la lupa casi negra en claro y la lupa clara
  sobre azul claro en oscuro. El developer confirma o desmiente el supuesto en su informe,
  citando las líneas del botón de `git show d83fd31^:presentation/src/main/kotlin/com/javiervav/librarycatalog/presentation/search/SearchInputBar.kt`.

Arreglo: pasar `containerColor` **y** `contentColor` juntos, así el color de contenido no
depende del contexto, y fijar el `tint` del icono de forma explícita.

| Paso | Contenido | Tests |
|------|-----------|-------|
| 12. Color del botón de buscar (`primary`, color explícito) | Solo `presentation/.../search/SearchInputBar.kt`, en el `FilledIconButton` de buscar, en un commit nuevo encima de `d83fd31` (ver detalle debajo) | Ninguno (ver debajo) |

Contenido, solo en el `FilledIconButton` de `SearchInputBar.kt`:
1. `colors = IconButtonDefaults.filledIconButtonColors(...)` con los cuatro argumentos:
   `containerColor = MaterialTheme.colorScheme.primary`,
   `contentColor = MaterialTheme.colorScheme.onPrimary`,
   `disabledContainerColor = disabledContainerColor()` y
   `disabledContentColor = disabledContentColor()` (los dos últimos, como ahora).
2. Icono con color explícito: el `Icon` de dentro del botón lleva
   `tint = if (canSearch) MaterialTheme.colorScheme.onPrimary else disabledContentColor()`.
   Se usa `canSearch`, el mismo valor que se pasa a `enabled`. No se deja el `tint` por
   defecto.
3. Pulsado: sin código propio. El ripple de Material 3 usa el color de contenido del
   botón (ahora `onPrimary`) con opacidad de pulsado `0.1f`. No se añaden `indication`,
   `interactionSource`, `LocalRippleConfiguration` ni colores de pulsado a mano.
4. Nada más. No cambian: `Color.kt`, `Theme.kt`, `SearchColors.kt`, `ic_search.xml` (su
   `fillColor` negro no se ve con `tint`; los demás iconos tienen el mismo patrón y no se
   tocan), el tamaño, la forma y el área táctil del botón, el `contentDescription`,
   `enabled`, `onClick`, la lupa de la izquierda, el botón de borrar, el cursor, las
   cadenas, los demás componentes con `primary`, `:data`, `:domain`, dependencias ni
   versiones. Tras el cambio, `SearchInputBar.kt` no usa `secondary` ni `onSecondary`.

Tests: ninguno nuevo. Es UI y los tests de UI son de una fase posterior (CLAUDE.md).
Comprobaciones del developer: `./gradlew` compila, los tests unitarios pasan y
`./gradlew lint` sin errores ni avisos. El informe incluye la confirmación del supuesto
sobre `d83fd31^` (arriba).

Comprobación manual del usuario en el dispositivo, antes del push:

| # | Configuración | Acción | Resultado esperado |
|---|--------------|--------|--------------------|
| 1 | Tema claro | Escribir texto | Botón azul `#0061A4` con lupa **blanca** `#FFFFFF` (no negra) |
| 2 | Tema oscuro | Escribir texto | Botón azul claro `#9FCAFF` con lupa azul muy oscura `#003258` (no clara) |
| 3 | Claro y oscuro | Mantener pulsado el botón con texto | Ligero cambio del fondo (claro, aprox. `#1A71AD`; oscuro, aprox. `#8FBBEE`); la lupa no cambia de color |
| 4 | Claro y oscuro | Campo vacío | Botón desactivado como hasta ahora (`#DDE1E8` / `#8B9199` claro, `#2F343A` / `#6F757D` oscuro) |
| 5 | Claro y oscuro | Escribir y borrar el texto | La lupa pasa de desactivada a blanca (claro) u oscura (oscuro) y vuelve, sin quedarse en otro color |
| 6 | Cualquiera | Revisar la lupa de la izquierda, el cursor, "Reintentar", "Leer más", el progreso y el icono del estado inicial | Sin cambios respecto a antes de `d83fd31` |

`ErrorUIModel` va a `common/` desde el principio porque las dos pantallas aprobadas lo
usan (ADR-022: dos o más pantallas).

### 7.2 Ficha

| Paso | Contenido | Tests |
|------|-----------|-------|
| 1. Dominio | `BookDetailModel`, `BookCopyModel`, `CopyStatusModel`; `getBookDetail` en `CatalogRepository` y en el fake; `GetBookDetailUseCase`; `aBookDetailModel()` | Caso de uso con el fake |
| 2. Parser | Hecho en 7.1, paso 8 (ADR-030). Solo si la ficha necesita más HTML real (por ejemplo, otros estados de ejemplar), se amplían los tests del parser; si no, el paso se omite | Los que se añadan |
| 3. Datos | `BookDetailDto.toModel()` (filtro de la González Garcés) e `ItemDto.toModel()` (estado de cada ejemplar), usando las reglas compartidas de 7.1, paso 9 (`CopyStatusModel.Available` si y solo si `ItemDto.isAvailable()`; `contracts.md`, sección 4). Si no está disponible: `CheckedOut(dueDate)` si y solo si `statusClass == "checkedout"` (`dueDate` `null` si falta o está en blanco); si no, `Unavailable(statusLabel)`, y `Unavailable("No disponible")` si `statusLabel` falta o está en blanco (texto de reserva en una única constante `internal` de `data.model`; `contracts.md`, sección 4). `DefaultCatalogRepository.getBookDetail`. `CatalogRemoteDataSource.getBookDetail` ya existe (7.1, paso 9) | Conversiones, incluidos: disponible; `checkedout` con fecha, sin fecha y con fecha en blanco; `checkedout` con `OutOfStock` y con `availability` ausente; otra clase con etiqueta; clase ausente; `statusLabel` `null` y en blanco (→ "No disponible"); `available` sin `InStock` (→ `Unavailable`); filtro de la González Garcés y orden conservado. Repositorio con fuente fake |
| 4. Estado | `BookDetailUIModel`, `BookCopyUIModel`, `CopyStatusUIModel`, `DetailUIState`, `DetailUIEvent`, `DetailMutation`, `DetailUIMapper`, `reduce` | Mapper (tabla 5.4); reducer (tabla 5.5) |
| 5. ViewModel | `DetailViewModel` con `Factory` | Carga al crearse, reintento |
| 6. Pantalla | `DetailScreen` según el diseño | Ninguno |
| 7. Navegación | `AppNavKey.Detail(bookId: String)` y su entrada; conectar `onBookClick` y `onBack` | Ninguno |
| 8. Atrás predictivo con el mismo desvanecimiento | Ver detalle debajo. Solo cambia `presentation/.../navigation/AppNavigation.kt` | Ninguno (ver debajo) |

**Paso 8. Atrás predictivo con el mismo desvanecimiento.** Origen: decisión del usuario
del 2026-12-09, sin ADR (`docs/open-questions.md`, entrada del 2026-12-09;
[navigation.md](navigation.md), sección 4, "Atrás predictivo" y "Transición"). Palabras
del usuario: "Con la flecha de "Atrás", el efecto es correcto, como que se desvanece la
pantalla. Con el botón de "atrás" del dispositivo es cuando hace efecto raro de reducirse.
Quiero el primero para ambos escenarios". Depende del paso 7 (hecho).

Contenido, solo en `AppNavigation.kt`:
1. En el cuerpo de `AppNavigation()`, después de `rememberNavBackStack(Search)` y fuera de
   `NavDisplay`, obtener la transición de "atrás" por defecto de la librería:
   `val popTransition = defaultPopTransitionSpec<NavKey>()` (imports
   `androidx.navigation3.ui.defaultPopTransitionSpec` y
   `androidx.navigation3.runtime.NavKey`). Se llama fuera de la lambda porque no se ha
   verificado si la función es `@Composable`; así compila en los dos casos.
2. Pasar a `NavDisplay` `predictivePopTransitionSpec = { _ -> popTransition(this) }`. El
   parámetro (borde del gesto, `Int`) se ignora con `_`.
3. Nada más: no se pasan `transitionSpec` ni `popTransitionSpec` (siguen los de por
   defecto), no se añaden metadatos de transición a las entradas, no se toca el
   manifiesto (`enableOnBackInvokedCallback`), ni `onBack`, ni las pantallas, ni
   dependencias o versiones. No se escribe el fundido a mano
   (`fadeIn(tween(700)) togetherWith fadeOut(tween(700))`): se reutiliza la función de la
   librería para que el gesto y la flecha sigan siempre iguales.
4. Un comentario de una línea en inglés junto al parámetro que explique por qué (el
   usuario quiere el mismo fundido que la flecha, sin la reducción por defecto).

Si `defaultPopTransitionSpec` no resuelve, no es pública o su tipo no encaja con
`predictivePopTransitionSpec` en 1.2.2, el developer para y lo anota en
`docs/open-questions.md`; no escribe el fundido a mano sin consultarlo.

Tests: ninguno nuevo. Es UI y los tests de UI son de una fase posterior
([navigation.md](navigation.md), sección 5; CLAUDE.md). Comprobaciones del developer:
`./gradlew` compila, los tests unitarios pasan y `./gradlew lint` sin errores ni avisos.

Comprobación manual del usuario en el dispositivo (la anota en la revisión del bloque):

| # | Configuración | Acción | Resultado esperado |
|---|--------------|--------|--------------------|
| 1 | Cualquiera | Abrir una ficha y pulsar la flecha de la barra superior | Fundido, como hasta ahora (referencia) |
| 2 | Navegación por gestos | Abrir una ficha y deslizar desde el borde izquierdo hasta completar el gesto | Fundido; la ficha **no** se reduce |
| 3 | Navegación por gestos | Igual, desde el borde derecho | Igual que 2 |
| 4 | Navegación por gestos | Empezar el gesto, mover despacio y observar; después devolver el dedo al borde y soltar (cancelar) | Mientras se arrastra, la ficha se desvanece sin reducirse; al cancelar, la ficha vuelve entera y se sigue en ella |
| 5 | Navegación con tres botones | Abrir una ficha y tocar el botón de atrás | Fundido; sin reducción |
| 6 | Navegación con tres botones (Android 16 o superior) | Mantener pulsado el botón de atrás y soltar | Fundido; sin reducción |
| 7 | Cualquiera | Tras cada vuelta (2 a 6) | Lista, total y posición del scroll intactos |
| 8 | Cualquiera | Desde la búsqueda, atrás | Sale de la app con la animación del sistema (no es de la app; no cambia) |
| 9 | "Quitar animaciones" (Accesibilidad) activado, o "Escala de duración de animador" a "Animación desactivada" (Opciones de desarrollador) | Repetir 1, 2 y 5 | Sin animación (cambio inmediato) o casi inmediato. Si sigue habiendo fundido, se anota en `docs/open-questions.md`; no bloquea el paso |

Si en 2 a 6 se sigue viendo la reducción, el paso no está hecho.

## 8. Registro del debate

- 2026-12-07: el architect redacta el borrador a partir de los diseños aprobados y de las
  decisiones del mismo día. Quedan abiertos D1 a D4.
- 2026-12-07, D1 (texto del campo): A) en la UI con `rememberTextFieldState()`, el evento
  `Search` lleva el texto; B) `TextFieldState` en el ViewModel, como sugiere Google, con
  un ADR nuevo por romper la API `state` + `onEvent` de ADR-004. El architect recomienda
  A. El usuario elige **A**. Consecuencia aceptada: el texto sobrevive al cierre del
  proceso (se actualizan la pregunta 17(c) y `conventions.md`).
- 2026-12-07, D2 (`BookId`): A) `data class`; B) `value class` y `String` en la fábrica
  (ADR nuevo); C) comprobar al compilar. El architect recomienda A. El usuario elige
  **A**; se cambia `contracts.md` (registrado en su sección 6).
- 2026-12-07, D3 (modelos en el estado de pantalla): el architect recomienda modelos de
  dominio con regla para crear modelos de UI cuando aporten. El usuario elige modelos de
  UI propios siempre, por uniformidad. Se decide en ADR-022 (Accepted el mismo día), que
  fija también los nombres (`Model`, `UIModel`, `UIState`, `UIEvent`, `UIMapper`). El
  documento se reescribe con esos nombres.
- 2026-12-07, D4 (ubicación de `LONG_WAIT_THRESHOLD`): el usuario pregunta qué son los
  5 s y considera que el aviso de espera larga complica demasiado una app personal. El
  architect expone ventajas (tranquilizar, cancelar antes de 15 s) y coste, y señala que
  ya se cancela con otra búsqueda o volviendo atrás. El usuario decide **eliminar el
  aviso**. Se retiran `isLongWait`, `LongWaitReached`, `CancelSearch`,
  `SearchCancelled` y la constante; D4 queda sin objeto.
- 2026-12-07: el usuario aprueba el documento y pasa a Vigente.
- 2026-12-07: corrección de coherencia, sin cambio de decisiones. La nota sobre el
  estado 3 recoge que el designer ya lo retiró de los diseños (entrada 24 de
  `docs/open-questions.md`).
- 2026-12-07, texto seleccionable en la ficha: A) nada seleccionable en la v1; B) solo
  signatura, ISBN y título, cada uno en su `SelectionContainer`; C) toda la ficha
  (obliga a `Column` con scroll en lugar de `LazyColumn`, a excluir los controles y es la
  de más riesgo con TalkBack). El architect recomienda A: la spec no pide copiar y la
  signatura se lee en la estantería. El usuario elige **A** (no necesita copiar nada).
- 2026-12-07: corrección de coherencia, sin cambio de decisiones, autorizada por el
  usuario. La cabecera añade ADR-023, que el documento ya citaba.
- 2026-12-07: D1 se formaliza en ADR-024 (Accepted). Se corrige la afirmación sobre qué
  campos están obsoletos en Compose 1.13 (solo el `BasicTextField` basado en valor y el
  `TextField` de Material 2) y la referencia a la sección del evento `Search` (4.2).
- 2026-12-07: el comportamiento tras el cierre del proceso se formaliza en ADR-025
  (Accepted); la sección 4.1 lo cita. Sin cambio de comportamiento.
- 2026-12-07: ADR-026 (Accepted) cambia la revisión del usuario a una por bloque; la
  sección 7 lo recoge.
- 2026-12-07: la sección 7 remite a la lista de tareas de la base común (B1 a B8) de
  `modules.md`, aprobada por el usuario; el tema visual se crea en B7.
- 2026-12-08: el paso 1 de 7.1 borra el fichero provisional `DomainPlaceholder.kt` que
  crea B2 para que Lint funcione en `:domain` sin clases (pregunta 27 de
  `docs/open-questions.md`, opción b, decidida por el usuario). Sin cambio de decisiones.
- 2026-12-09: ADR-030 (Accepted, búsqueda con un único resultado) añade los pasos 8 y 9
  a 7.1. Adelanta el parser de ficha (7.2, paso 2) y `CatalogRemoteDataSource.getBookDetail`
  (7.2, paso 3). Sin cambios en `UIState`, `UIEvent`, `Mutation` ni `UIModel`.
- 2026-12-09: paso 8 de 7.2 (atrás predictivo con el mismo fundido que la flecha),
  decisión del usuario sin ADR (`navigation.md`, sección 4). Sin cambios en `UIState`,
  `UIEvent`, `Mutation` ni `UIModel`.
- 2026-12-09: paso 12 de 7.1, botón de buscar en `secondary`/`onSecondary` (opción B del
  diseño); implementado en `d83fd31`.
- 2026-12-09: paso 12 de 7.1 redefinido por decisión del usuario ("Perdón, me equivoqué
  de opción, déjalo de la forma original..."): el botón vuelve a `primary`/`onPrimary`
  con `containerColor`, `contentColor` y `tint` explícitos. Causa del icono negro:
  `filledIconButtonColors` sin `containerColor` toma el color de contenido del contexto
  (`onBackground`), no `onPrimary`. Sin cambios en `UIState`, `UIEvent`, `Mutation`,
  `UIModel` ni en el tema.

## Fuentes

| Fuente | Dato verificado | Fecha de consulta |
|--------|-----------------|-------------------|
| https://developer.android.com/develop/ui/compose/text/user-input | Desde Compose 1.13, `BasicTextField` basado en valor y `TextField` de Material 2 obsoletos en favor de `TextFieldState`; `rememberTextFieldState()` guarda y restaura el texto; se anima a guardar `TextFieldState` en ViewModels | 2026-12-07 |
| https://developer.android.com/kotlin/coroutines/test | Con `Dispatchers.Main` sustituido por un `TestDispatcher`, `runTest` comparte su planificador y `advanceTimeBy` avanza el tiempo virtual | 2026-12-07 |
| https://developer.android.com/develop/ui/compose/text/user-interactions | El texto no es seleccionable por defecto; `SelectionContainer` lo habilita y `DisableSelection` excluye partes | 2026-12-07 |
| https://developer.android.com/reference/kotlin/androidx/compose/foundation/text/selection/SelectionContainer.composable | Comportamiento indefinido con listas perezosas dentro de `SelectionContainer` para elementos no compuestos | 2026-12-07 |
| https://slack-chats.kotlinlang.org/t/12904057 y https://slack-chats.kotlinlang.org/t/496510 (comunidad, no oficial) | Dagger no admite inyectar clases `value` | 2026-12-07 |
| Código de `material3` en androidx-main (`Ripple.kt`, `tokens/StateLayerTokens.kt`, `IconButton.kt`; android.googlesource.com) | El ripple sin color propio usa `LocalContentColor`; opacidad de pulsado `StateLayerTokens.PressedOpacity = 0.1f`; `FilledIconButton` pasa `colors.contentColor(enabled)` a su `Surface`. No verificado en el código: que `Surface` publique ese color en `LocalContentColor` y use `ripple()` (comportamiento conocido de Material 3, supuesto); se comprueba en el dispositivo (paso 12 de 7.1, prueba 3). Rama `androidx-main`, no la etiqueta exacta del BOM `2026.12.00` | 2026-12-09 |
| Código de `material3` en androidx-main (`IconButton.kt` / `IconButtonDefaults`, `ColorScheme.kt`, `ContentColor.kt`, `Scaffold.kt`; android.googlesource.com) | `filledIconButtonColors(containerColor = Color.Unspecified, contentColor = contentColorFor(containerColor), ...)` aplicado con `copy` sobre los colores por defecto; `ColorScheme.contentColorFor` devuelve `Color.Unspecified` si el fondo no es un rol y el `contentColorFor` componible lo sustituye por `LocalContentColor.current`; `LocalContentColor` vale `Color.Black` por defecto; `Scaffold` usa `background` y `contentColorFor(background)` en su `Surface`. Rama `androidx-main`, no la etiqueta exacta del BOM `2026.12.00` (supuesto: mismo comportamiento) | 2026-12-09 |
