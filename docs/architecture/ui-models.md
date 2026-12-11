# Modelos de UI: UIState, UIEvent, Mutation y UIModel por pantalla

Derived from: [ADR-003](adr/ADR-003-modulos-y-capas.md), [ADR-004](adr/ADR-004-gestion-de-estado-ui-mvi.md), [ADR-007](adr/ADR-007-politica-de-red.md), [ADR-008](adr/ADR-008-inyeccion-de-dependencias.md), [ADR-011](adr/ADR-011-modelo-de-errores.md), [ADR-012](adr/ADR-012-librerias-de-tests-unitarios.md), [ADR-014](adr/ADR-014-paginacion-de-resultados.md), [ADR-015](adr/ADR-015-libreria-de-navegacion.md), [ADR-021](adr/ADR-021-implementacion-por-pasos.md), [ADR-022](adr/ADR-022-modelos-de-ui-propios.md), [ADR-023](adr/ADR-023-timeouts-por-defecto.md), [ADR-024](adr/ADR-024-texto-de-busqueda-en-la-ui.md), [ADR-025](adr/ADR-025-estado-tras-cierre-del-proceso.md), [ADR-026](adr/ADR-026-revision-por-bloques.md), [ADR-030](adr/ADR-030-busqueda-con-un-unico-resultado.md) (solo sección 7), [ADR-032](adr/ADR-032-busqueda-por-palabra-clave.md) (solo sección 7.1, pasos 10 y 11); [ADR-033](adr/ADR-033-datos-de-favoritos-y-peticiones.md), [ADR-034](adr/ADR-034-persistencia-local-room-3.md) y [ADR-035](adr/ADR-035-fuente-unica-de-verdad-de-favoritos.md) (secciones 3, 5b, 5c y 7.3); [ADR-036](adr/ADR-036-navegacion-con-pestanas.md) (solo 7.3, paso F11); [ADR-037](adr/ADR-037-orden-manual-de-favoritos.md), [ADR-038](adr/ADR-038-arrastre-para-reordenar.md) y [ADR-039](adr/ADR-039-orden-provisional-en-la-pantalla.md) (solo las partes de reordenar de 5c.2 y 5c.6, la sección 5c.8 y la 7.4); [ADR-040](adr/ADR-040-comprobacion-solo-en-favoritos-de-un-bloque.md) (tarjeta de un bloque y de varios bloques en 5c.1 y 5c.4 a 5c.8, y la sección 7.5)

> **Estado: Vigente.** Aprobado por el usuario el 2026-12-07. Las decisiones están en la
> sección 8 (Registro del debate).
>
> **Bloque de favoritos (secciones 5b, 5c y 7.3, y la fila `NotFound` de la sección 3):
> Vigente.** Aprobado por el usuario el 2026-12-09, palabras: "Recomendaciones, pásaselo
> al architect". La sección 5c se ajustó el mismo día a la tarjeta B3 del diseño
> (Approved: "Apruebo B3, actualiza el spec. No va a haber ejemplares con el mismo título.
> Actualiza tú las specs").
>
> **Reordenar favoritos (evento `Reorder` en 5c.2 y 5c.6, sección 5c.8 y sección 7.4):
> Vigente.** ADR-037 a ADR-039 aceptados por el usuario el 2026-12-10, palabras:
> "Recomendaciones"; rama: "Apila el bloque sobre feature/favorites".
>
> **Tarjeta de un bloque y de varios bloques (5c.1, 5c.4 a 5c.8 y sección 7.5):
> Vigente.** ADR-040 aceptado por el usuario el 2026-12-10, palabras: "Recomendadas las
> dos" (ADR-040 con la opción A y la rama `feature/favorites-copies`).
>
> **Teclado de Búsqueda sin foco inicial (sección 7.6, paso K1): Vigente (2026-12-11).**
> Cambio de diseño aprobado por el usuario; K1 se hace directamente en `main` por petición
> expresa suya (sección 8, entrada del 2026-12-11).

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
| `NotFound` (ADR-033; paso F1) | `ServiceUnavailable`. Solo para que el `when` siga siendo exhaustivo: la búsqueda nunca recibe `NotFound` (`contracts.md`, sección 3) y la ficha y Favoritos lo tratan antes de llamar a este mapper (secciones 5b y 5c). `ErrorUIModel` no gana un caso nuevo |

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

## 5b. Ficha: favorito y "ya no está en el catálogo" (bloque de favoritos)

Origen: [ficha.md](../design/screens/ficha.md) (corazón en la barra superior y estado 9;
Approved 2026-12-09) y [favoritos.md](../design/screens/favoritos.md), sección 2;
ADR-033 (solo se añade desde una ficha cargada, sin petición; `NotFound`) y ADR-035 (el
icono refleja la base de datos, sin estado optimista). Sustituye a las secciones 5.1 a 5.6
cuando se implementen los pasos F8 a F10; hasta entonces rigen aquellas.

### 5b.1 UIState (`DetailUIState.kt`)

El "es favorito" llega de un `Flow` independiente de la carga y puede emitir mientras la
ficha carga, falla o no existe; el estado 9 necesita saberlo sin ficha cargada
(pregunta 3 del designer). Por eso el estado deja de ser una jerarquía sellada en la raíz
y pasa a una clase con dos partes: la carga (sellada, como antes) y el favorito.

```kotlin
data class DetailUIState(
    val load: DetailLoadUIState = DetailLoadUIState.Loading,
    /** From ObserveIsFavoriteUseCase. null until its first value: heart and button hidden. */
    val isFavorite: Boolean? = null,
)

sealed interface DetailLoadUIState {
    /** Design state 2. Initial state: the load starts when the ViewModel is created. */
    data object Loading : DetailLoadUIState
    /** Design states 1, 7 (no copies) and 8 (missing data). */
    data class Content(val book: BookDetailUIModel) : DetailLoadUIState
    /** Design state 9 (new): the record no longer exists (CatalogError.NotFound). */
    data object NotFound : DetailLoadUIState
    /** Design states 5 and 6. */
    data class Error(val error: ErrorUIModel) : DetailLoadUIState
}
```

`BookDetailUIModel`, `BookCopyUIModel` y `CopyStatusUIModel` no cambian (sección 5.1).

| Estado del diseño | `DetailUIState` | Corazón (barra) | "Quitar de favoritos" |
|-------------------|-----------------|-----------------|------------------------|
| 1, 7, 8 | `load = Content` | Visible si `isFavorite != null`: contorno con `false`, relleno con `true` | No |
| 2. Cargando | `load = Loading` | No | No |
| 5, 6. Errores | `load = Error` | No | No |
| 9. Ya no está en el catálogo | `load = NotFound` | No | Solo si `isFavorite == true` |

### 5b.2 UIEvent (`DetailUIEvent.kt`)

```kotlin
sealed interface DetailUIEvent {
    /** "Reintentar" on design states 5 and 6. */
    data object Retry : DetailUIEvent
    /** Heart while the book is not a favorite (design state 1). */
    data object AddFavorite : DetailUIEvent
    /** Heart while the book is a favorite, or "Quitar de favoritos" (design state 9). */
    data object RemoveFavorite : DetailUIEvent
}
```

Añadir y quitar son eventos distintos, no un "alternar" (ADR-035, `conventions.md`).

### 5b.3 Mutation (`DetailMutation.kt`)

```kotlin
sealed interface DetailMutation {
    data object LoadStarted : DetailMutation
    data class Loaded(val book: BookDetailModel) : DetailMutation
    data class Failed(val error: CatalogError) : DetailMutation
    data class FavoriteChanged(val isFavorite: Boolean) : DetailMutation
}
```

### 5b.4 Reducer (`DetailReducer.kt`)

| Mutation | Estado de partida | Estado resultante |
|----------|-------------------|-------------------|
| `LoadStarted` | Cualquiera | `load = Loading`; `isFavorite` sin cambios |
| `Loaded(book)` | Cualquiera | `load = Content(book.toUIModel())` |
| `Failed(NotFound)` | Cualquiera | `load = NotFound` |
| `Failed(e)`, `e` no es `NotFound` | Cualquiera | `load = Error(e.toUIModel())` |
| `FavoriteChanged(v)` | Cualquiera | `isFavorite = v`; `load` sin cambios |

El mapper `DetailUIMapper` no cambia (tabla 5.4).

### 5b.5 ViewModel (`DetailViewModel.kt`)

```kotlin
@HiltViewModel(assistedFactory = DetailViewModel.Factory::class)
class DetailViewModel @AssistedInject constructor(
    @Assisted private val bookId: BookId,
    private val getBookDetail: GetBookDetailUseCase,
    observeIsFavorite: ObserveIsFavoriteUseCase,
    private val addFavorite: AddFavoriteUseCase,
    private val removeFavorite: RemoveFavoriteUseCase,
) : MviViewModel<DetailUIState, DetailUIEvent, DetailMutation>(DetailUIState(), ::reduce) {

    /**
     * Last detail loaded with success: input of AddFavoriteUseCase (ADR-033: adding makes
     * no request). Not screen state: the UI never sees it and the reducer never reads it.
     */
    private var loadedBook: BookDetailModel? = null

    @AssistedFactory
    interface Factory {
        fun create(bookId: BookId): DetailViewModel
    }
}
```

- `init`: recoge `observeIsFavorite(bookId)` en `viewModelScope` y emite
  `FavoriteChanged` con cada valor (`conventions.md`, favoritos: siempre, también
  mientras carga o con `NotFound`; respuesta a la pregunta 3 del designer); después
  lanza la carga como hoy.
- La carga guarda `loadedBook` justo antes de emitir `Loaded` y lo pone a `null` al
  empezar una carga.

| Evento | Procede si | Acción |
|--------|-----------|--------|
| `Retry` | `load` es `Error` | Como hoy: `LoadStarted` y repite la carga |
| `AddFavorite` | `load` es `Content`, `isFavorite == false` y `loadedBook != null` | `addFavorite(loadedBook)` |
| `RemoveFavorite` | `isFavorite == true` y `load` es `Content` o `NotFound` | `removeFavorite(bookId)` |

- Sin estado optimista: el icono cambia cuando el `Flow` emite (ADR-035).
- Las escrituras se lanzan en `viewModelScope` dentro de `withContext(NonCancellable)`,
  para que un toque seguido de "atrás" inmediato no cancele la escritura a medias al
  borrarse el ViewModel. Decisión Minor del architect (2026-12-09), reversible con una
  línea.

**Decidido (2026-12-09): `loadedBook` en un campo privado del ViewModel** (opción a).
Palabras del usuario: "Recomendaciones, pásaselo al architect". Alternativas descartadas:
(b) llevar el `BookDetailModel` en el `UIState`, que rompe ADR-022; (c) que
`AddFavoriteUseCase` reciba solo `BookId` y `:data` recuerde la última ficha (caché que
la spec excluye y cambio de contrato público). Es la única excepción al "todo el dato de
pantalla vive en el `UIState`": un campo privado con el último `BookDetailModel` cargado,
que solo se usa como entrada de `AddFavoriteUseCase` (`conventions.md`, Capa de UI).

### 5b.6 Notas para la pantalla (paso F10)

- Corazón: `IconButton` de 48 dp a la derecha de la barra superior (`DetailTopBar`), solo
  con `load = Content` e `isFavorite != null`. `ic_favorite_border` en
  `onSurfaceVariant` si no es favorito; `ic_favorite` en `primary` si lo es. Descripción
  de acción "Añadir a favoritos" / "Quitar de favoritos" y anuncio del cambio de estado
  (textos y anuncios: [ficha.md](../design/screens/ficha.md), Textos y Accesibilidad).
- Estado 9: `CenteredMessage` con `ic_info` en tono neutro, título y texto de la ficha,
  sin "Reintentar"; botón "Quitar de favoritos" (48 dp) solo con `isFavorite == true`.
  Se anuncia con prioridad alta (`LiveRegionMode.Assertive`).
- Al quitar desde el estado 9 el botón desaparece cuando el `Flow` emite `false`; la
  pantalla sigue en el estado 9.

## 5c. Pantalla de Favoritos (paquete `favorites`; bloque de favoritos)

Origen: [favoritos.md](../design/screens/favoritos.md).
- Tarjeta **B3**, Approved 2026-12-09: título, "Signatura: …" y "Sala: …", **sin autor ni
  año** (se ven en la ficha).
- Tarjeta híbrida, Approved 2026-12-10 (secciones 3, 5, 6, 7, 12 y 14; "Recomendadas las
  tres, apruebo el diseño"): las tarjetas de **un solo bloque** son la B3 con su
  comprobación; las de **varios bloques** muestran el primer bloque, "y {M} ejemplares más"
  y el pie "Ver disponibilidad en la ficha", sin comprobación. Un **bloque** es un grupo
  de ejemplares con la misma signatura y la misma sala.

ADRs:
- ADR-033: sin peticiones al abrir; resultados solo en el estado de la pantalla
  (subpunto 3a). Sustituido en parte por ADR-040: "Comprobar disponibilidad" solo en las
  tarjetas de un bloque, y el resultado se descarta cuando la tarjeta pasa a varios
  bloques.
- ADR-035: la lista sale del `Flow` de la base de datos.

La clase de la tarjeta y M se calculan en `:presentation` (mapper, 5c.4). No cambian
`:domain`, `:data`, `contracts.md` (firmas), el esquema ni lo que se guarda: se siguen
guardando todos los ejemplares (ADR-033).

### 5c.1 UIModel y UIState (`FavoritesUIState.kt`)

```kotlin
/** Card B3 (no authors, no year). Its class depends on the saved copies (design, sections 3 and 14; ADR-040). */
data class FavoriteUIModel(
    val id: String,
    val title: String,
    val copies: FavoriteCopiesUIModel,
)

/** A block = saved copies with the same call number and the same room. */
sealed interface FavoriteCopiesUIModel {
    /** One block or no copies: full B3 card with its availability check. */
    data class SingleBlock(
        val group: ShelfMarkGroupUIModel?,          // null = "Sin ejemplares en la Biblioteca…"
        val check: AvailabilityCheckUIModel,
    ) : FavoriteCopiesUIModel

    /** Two or more distinct blocks: first block, "y {moreCopies} ejemplares más" and the footer. No check. */
    data class MultipleBlocks(
        val first: ShelfMarkGroupUIModel,
        val moreCopies: Int,                        // >= 1: saved copies that are not in `first`
    ) : FavoriteCopiesUIModel
}

/** Identical copies (same call number and same room) shown as one two-line block. */
data class ShelfMarkGroupUIModel(
    val callNumber: String?,                        // null = "Signatura no indicada"
    val location: String?,                          // null = "Sala no indicada"
    val copies: Int,                                // >= 1; "· {n} ejemplares" only if >= 2
)

/** Design table "Estados de la comprobación de disponibilidad". Single-block cards only. */
sealed interface AvailabilityCheckUIModel {
    /** Row 1. Initial state of every single-block card. */
    data object NotChecked : AvailabilityCheckUIModel
    /** Row 2. The refresh icon becomes a progress indicator; taps are ignored. */
    data object Checking : AvailabilityCheckUIModel
    /** Row 3. */
    data object Available : AvailabilityCheckUIModel
    /** Rows 4 and 8 (row 8 when SingleBlock.group is null; no state of its own). */
    data object Unavailable : AvailabilityCheckUIModel
    /** Rows 5 and 6. */
    data class Failed(val error: ErrorUIModel) : AvailabilityCheckUIModel
    /** Row 7. No refresh icon; "Quitar de favoritos" button. */
    data object NotInCatalog : AvailabilityCheckUIModel
}

sealed interface FavoritesUIState {
    /** Design state 2 (skeleton) until the first value of the Flow. */
    data object Loading : FavoritesUIState
    /** Design state 3. */
    data object Empty : FavoritesUIState
    /** Design state 1. Never empty; the count line is favorites.size. Most recent first. */
    data class Content(val favorites: List<FavoriteUIModel>) : FavoritesUIState
}
```

| Estado del diseño | `FavoritesUIState` |
|-------------------|--------------------|
| 1. Ideal | `Content`. Las tarjetas `SingleBlock` llevan su `check`; las `MultipleBlocks` no tienen ninguno |
| 2. Cargando | `Loading` |
| 3. Vacío | `Empty` |
| 4. Sin conexión | No es un estado de pantalla: `Failed(NoConnection)` en la tarjeta de un bloque que se comprueba |
| 5. Error al leer los datos guardados | No se modela: los fallos de la base de datos no son errores de negocio (`contracts.md`, sección 3b) |

### 5c.2 UIEvent (`FavoritesUIEvent.kt`)

```kotlin
sealed interface FavoritesUIEvent {
    /** Refresh icon of a single-block card: check, check again or retry (one request per tap). */
    data class CheckAvailability(val id: String) : FavoritesUIEvent
    /** Heart of a card, or "Quitar de favoritos" (row 7). Instant, no confirmation. */
    data class Remove(val id: String) : FavoritesUIEvent
    /**
     * ADR-039: a drag was dropped in a new slot. Full list as shown, top first.
     * Sent once per gesture; never on cancel or when dropped in the original slot.
     */
    data class Reorder(val orderedIds: List<String>) : FavoritesUIEvent
}
```

Callbacks de navegación: `onBookClick: (String) -> Unit` (tocar la tarjeta abre la
ficha). Parámetro de la raíz de pestaña: `scrollToTopRequest: Int = 0`
([navigation.md](navigation.md), sección 6.3; lo conecta el paso F11).

### 5c.3 Mutation (`FavoritesMutation.kt`)

```kotlin
sealed interface FavoritesMutation {
    data class FavoritesLoaded(val favorites: List<FavoriteModel>) : FavoritesMutation
    data class CheckStarted(val id: BookId) : FavoritesMutation
    data class CheckFinished(val id: BookId, val result: Outcome<Boolean, CatalogError>) : FavoritesMutation
}
```

### 5c.4 UIMapper (`FavoritesUIMapper.kt`)

```kotlin
/** [check] is used only if the card has one block; a multiple-block card has none. */
internal fun FavoriteModel.toUIModel(check: AvailabilityCheckUIModel): FavoriteUIModel
internal fun List<ShelfMarkModel>.toGroupUIModels(): List<ShelfMarkGroupUIModel>
internal fun List<ShelfMarkModel>.toCopiesUIModel(check: AvailabilityCheckUIModel): FavoriteCopiesUIModel
internal fun Outcome<Boolean, CatalogError>.toCheckUIModel(): AvailabilityCheckUIModel
```

| Campo o entrada | Regla |
|-----------------|-------|
| `id` | `id.value` |
| `title` | Sin cambios |
| `authors`, `year` de `FavoriteModel` | Se guardan (ADR-033, opción A del 2026-12-09) pero no se usan: la tarjeta B3 no los muestra ni los lee TalkBack |
| Agrupado (`toGroupUIModels`) | Se agrupan los elementos con igual `callNumber` **e** igual `location` (`null` igual a `null`), en el orden de su primera aparición; `copies` = número de elementos del grupo. Lista vacía → lista vacía |
| Clase (`toCopiesUIModel`, ADR-040) | Con `groups = shelfMarks.toGroupUIModels()`: si `groups` está vacía, `SingleBlock(null, check)`; si tiene un grupo, `SingleBlock(groups[0], check)`; si tiene dos o más, `MultipleBlocks(groups[0], moreCopies)` |
| Primer bloque | `groups[0]`: el grupo del **primer ejemplar guardado**, con todos sus ejemplares iguales, también los que no estén seguidos. Si le falta la signatura o la sala, se muestra así: no se busca "el primero con signatura" (diseño 14.3) |
| M (`moreCopies`) | `shelfMarks.size - groups[0].copies`: ejemplares guardados que no están en el primer bloque. Siempre ≥ 1 en `MultipleBlocks` |
| `Success(true)` | `Available` |
| `Success(false)` | `Unavailable` |
| `Failure(NotFound)` | `NotInCatalog` |
| `Failure(Network)` / `Failure(Source)` | `Failed(error.toUIModel())` (`NoConnection` / `ServiceUnavailable`) |

Ejemplos de clase y M (A, B y C son pares signatura y sala distintos; `n` = `copies`):

| `shelfMarks` guardadas (en orden) | Resultado | Texto |
|-----------------------------------|-----------|-------|
| `[]` | `SingleBlock(null, check)` | "Sin ejemplares en la Biblioteca González Garcés" y comprobación |
| `[A]` | `SingleBlock(A n=1, check)` | Signatura y sala, sin recuento; comprobación |
| `[A, A, A]` | `SingleBlock(A n=3, check)` | "Sala: … · 3 ejemplares"; comprobación |
| `[A, B]` | `MultipleBlocks(A n=1, 1)` | "y 1 ejemplar más" |
| `[A, A, B]` | `MultipleBlocks(A n=2, 1)` | "Sala: … · 2 ejemplares" y "y 1 ejemplar más" (diseño 14.4.6) |
| `[A, B, A]` | `MultipleBlocks(A n=2, 1)` | Igual que el anterior (agrupado no consecutivo) |
| `[B, A, A]` | `MultipleBlocks(B n=1, 2)` | Se ve B; "y 2 ejemplares más" |
| `[A, B, C]` | `MultipleBlocks(A n=1, 2)` | "y 2 ejemplares más" |
| 38 ejemplares distintos (Mortadelo) | `MultipleBlocks(primero n=1, 37)` | "y 37 ejemplares más" |
| `[(null, null), A]` | `MultipleBlocks((null, null) n=1, 1)` | "Signatura no indicada" / "Sala no indicada" y "y 1 ejemplar más" |
| `[("N RUSH qui", "Sala préstamo"), ("N RUSH qui", "Depósito")]` | `MultipleBlocks(primero n=1, 1)` | Misma signatura y distinta sala: dos bloques |

**Orden guardado (qué bloque es el primero).** Verificado en el código (2026-12-10):
- `favorite_shelf_marks` tiene la columna `position` (clave primaria con `biblionumber`).
  Al guardar se escribe el índice del ejemplar en `BookDetailModel.copies`, y al leer se
  ordena por `position` (`FavoriteConversions.kt`). No hay `ORDER BY` en SQL: lo hace la
  conversión.
- `copies` sigue el orden del documento HTML de la ficha (`BookDetailParser.kt`), filtrado
  por la biblioteca de origen.
- Por tanto, el orden es **estable dentro de la app**. Solo cambia cuando la ficha o una
  comprobación reescriben la lista entera (`replaceShelfMarksIfFavorite`).
- **Entre cargas** depende del OPAC. En Koha 18.11, la ficha sale de `GetItemsInfo`, con
  `ORDER BY home.branchname, items.enumchron, LPAD(items.copynumber, 8, '0'),
  items.dateaccessioned DESC`, y `opac-detail.pl` no reordena (salvo
  `HighlightOwnItemsOnOPAC`, que solo afecta a un usuario identificado). Verificado en el
  código de la comunidad, no en la instancia, que usa una plantilla propia.
- Es un orden determinista mientras la biblioteca no añada, quite o renumere ejemplares.
  Con empates en todas las columnas, el orden lo decide la base de datos de Koha, sin
  garantía.
- El usuario dijo que la signatura mostrada da igual ("Una cualquiera, da igual"), así que
  no se añade ninguna regla de orden. La clase y M no dependen del orden, solo del
  conjunto de ejemplares.

### 5c.5 Reducer (`FavoritesReducer.kt`)

| Mutation | Estado de partida | Estado resultante |
|----------|-------------------|-------------------|
| `FavoritesLoaded(list)` | Cualquiera | `Empty` si `list` está vacía; si no, `Content(list.map { it.toUIModel(check = <check anterior> ?: NotChecked) })` en el orden recibido. `<check anterior>` es el `check` de la tarjeta con el mismo id en el `Content` anterior **solo si esa tarjeta era `SingleBlock`**; si era `MultipleBlocks` o no existía, `null`. Si la tarjeta nueva es `MultipleBlocks`, el `check` no se usa. Los resultados de los favoritos que ya no están se descartan |
| `CheckStarted(id)` | `Content` con ese id y tarjeta `SingleBlock` | Su `check` pasa a `Checking` |
| `CheckFinished(id, result)` | `Content` con ese id, tarjeta `SingleBlock` **y `check == Checking`** | Su `check` pasa a `result.toCheckUIModel()` |
| `CheckStarted` / `CheckFinished` | Cualquier otro: el favorito se quitó, la tarjeta es `MultipleBlocks` o (solo `CheckFinished`) su `check` no es `Checking` | Sin cambios |

Cambio de clase en una emisión (ADR-040):

| Cambio | `check` antes | `check` después |
|--------|---------------|-----------------|
| Un bloque → un bloque (por ejemplo, la ficha cambia la sala) | Cualquiera, también `Checking` | El mismo |
| Un bloque → varios | Cualquiera | Ninguno: se descarta. Un `CheckFinished` posterior se ignora |
| Varios → un bloque | — | `NotChecked`. Un `CheckFinished` de una comprobación anterior se ignora (la tarjeta no está en `Checking`) |
| Varios → varios | — | — |

Respuesta a la pregunta 4 del designer: el orden entre `CheckFinished` y la nueva emisión
del `Flow` (con las signaturas actualizadas por `checkAvailability`) **no está
garantizado**: Room avisa del cambio de tablas de forma asíncrona. Mientras la tarjeta
sigue siendo de un bloque, da igual para el resultado final: el reducer conserva el
`check` por id en cada emisión, y la fila 8 ("sin ejemplares") sale de `group == null`,
sin estado propio. Como mucho, durante un instante se ve "No disponible" con las
signaturas antiguas hasta que llega la emisión.

**Qué escribe las signaturas** (sin cambios en `:data`). Las escriben la ficha al cargar y
cada comprobación. Las dos reescriben la lista entera con lo que acaba de dar el OPAC, así
que gana la última escritura, y las dos son una foto completa. Una comprobación ignorada
por cambio de clase **sí** ha hecho su petición y su escritura. No se cancela: la petición
ya se hizo, y su escritura es tan válida como la de la ficha.

**Una comprobación que descubre más bloques (ADR-040).** El usuario pulsa el icono de
actualizar en una tarjeta de un bloque, y la ficha del OPAC trae dos o más bloques
distintos. La comprobación reescribe las signaturas guardadas, el `Flow` emite y la
tarjeta pasa a `MultipleBlocks`. Comportamiento exacto, según qué llegue antes:
- **Primero la emisión:** la tarjeta pasa de `SingleBlock(…, Checking)` a
  `MultipleBlocks`. El indicador de carga desaparece y la tarjeta muestra el primer
  bloque, "y {M} ejemplares más" y "Ver disponibilidad en la ficha". El `CheckFinished`
  que llega después se ignora, porque la tarjeta no es `SingleBlock`.
- **Primero el resultado:** durante un instante la tarjeta de un bloque muestra
  "Disponible" o "No disponible". La emisión llega a continuación y lo descarta, como en
  el caso anterior.
- En los dos órdenes, el estado final es una tarjeta `MultipleBlocks` **sin resultado**.
  Solo puede ocurrir con un `Success`. Con `Network`, `Source` o `NotFound` la copia
  guardada no cambia (ADR-033), así que no hay emisión, la tarjeta sigue en un bloque y
  muestra su error o "Ya no está en el catálogo".
- Si el resultado llegó primero, la región activa de la tarjeta de un bloque puede
  anunciarlo antes del cambio. Es aceptable y no se añade código para evitarlo (decisión
  Minor, sin ampliar TalkBack).

**Caso límite aceptado (ADR-040).** La tarjeta pasa a varios, vuelve a un bloque con la
primera comprobación aún en vuelo y el usuario pulsa otra vez. El primer resultado se
aplica a la segunda `Checking` y el segundo lo sustituye al llegar. Los dos son consultas
recién hechas a una tarjeta de un bloque.

### 5c.6 ViewModel (`FavoritesViewModel.kt`)

```kotlin
@HiltViewModel
class FavoritesViewModel @Inject constructor(
    observeFavorites: ObserveFavoritesUseCase,
    private val checkFavoriteAvailability: CheckFavoriteAvailabilityUseCase,
    private val removeFavorite: RemoveFavoriteUseCase,
) : MviViewModel<FavoritesUIState, FavoritesUIEvent, FavoritesMutation>(FavoritesUIState.Loading, ::reduce)
```

- `init`: recoge `observeFavorites()` en `viewModelScope` y emite `FavoritesLoaded` con
  cada valor. **Ninguna petición al crearse** (ADR-033).

| Evento | Procede si | Acción |
|--------|-----------|--------|
| `CheckAvailability(id)` | `Content` contiene `id`, su tarjeta es `SingleBlock` (ADR-040) y su `check` no es `Checking` ni `NotInCatalog` | `CheckStarted`; en una corrutina propia, `checkFavoriteAvailability(BookId(id))` y `CheckFinished` con el resultado. La UI nunca lo envía desde una tarjeta `MultipleBlocks`; la condición es una defensa |
| `Remove(id)` | `Content` contiene `id` | `removeFavorite(BookId(id))`; la tarjeta desaparece cuando el `Flow` emite |
| `Reorder(orderedIds)` (ADR-039) | `Content` y `favorites.arrangedBy(orderedIds).map { it.id }` distinto de `favorites.map { it.id }` | En una corrutina, `withContext(NonCancellable) { reorderFavorites(orderedIds.map(::BookId)) }`. **Ninguna `Mutation`**: el orden cambia cuando el `Flow` emite (ADR-035). El constructor recibe además `ReorderFavoritesUseCase` |

- Cada comprobación es independiente: varias tarjetas a la vez; una segunda pulsación
  sobre la misma mientras está en `Checking` se ignora (ADR-033). Quitar un favorito no
  cancela su comprobación; el resultado se ignora en el reducer. Lo mismo vale si la
  tarjeta cambia de clase: no se guardan ni se cancelan `Job` (ADR-040).
- Los resultados viven mientras vive el ViewModel: cambio de pestaña, ficha y vuelta, y
  rotación (con ADR-036, el ViewModel de la pestaña inactiva sigue vivo). Se pierden al
  cerrar la app o tras el cierre del proceso (ADR-033, 3a), y también cuando la tarjeta
  pasa a varios bloques (ADR-040, 5c.5).

### 5c.7 Notas para la pantalla (paso F7)

- **Esqueleto (pregunta 6 del designer):** sí hay un instante observable: el `Flow` de
  Room ejecuta la consulta fuera del hilo principal y su primer valor llega después de la
  primera composición (supuesto razonable sobre Room 3, no medido; la primera vez incluye
  abrir la base de datos). Se mantiene el estado 2 del diseño con el esqueleto y el
  anuncio "Cargando favoritos…". Sin temporizadores para retrasarlo u ocultarlo
  (`conventions.md`, Capa de UI). Si en el dispositivo se ve un parpadeo molesto, se
  vuelve a plantear al designer.
- `LazyListState` con `rememberLazyListState()` dentro de la rama `Content`; cada tarjeta
  con `key = { it.id }` (`conventions.md`, Navegación).
- `scrollToTopRequest`: reacciona solo a cambios posteriores a la entrada en la
  composición y lleva la lista al elemento 0 ([navigation.md](navigation.md), 6.3).
- Recuento "N favoritos" / "1 favorito" con `pluralStringResource`.
- **Título de la tarjeta:** `titleMedium`, **máximo 2 líneas con elipsis a cualquier
  tamaño de fuente**, también al 200 %. Lo decidió el usuario el 2026-12-10 (opción A),
  y lo recogen `favoritos.md` y `visual-criteria.md`. El título completo se ve en la
  ficha. El código de F7 ya lo cumple (`maxLines = 2`, `TextOverflow.Ellipsis`).
- **Bloque de ejemplares (tarjeta B3):** el `group` de `SingleBlock` o el `first` de
  `MultipleBlocks` se pinta con dos líneas, con 2 dp entre ellas y sin divisores:
  - "Signatura: {signatura}": "Signatura:" en 14 sp `onSurfaceVariant` y el valor en
    18 sp, peso medio, sin partirse (los espacios de la signatura se sustituyen por
    espacios no separables, U+00A0, al componer el texto en la UI).
  - "Sala: {sala}": "Sala:" en 14 sp `onSurfaceVariant` y el valor en 14 sp `onSurface`,
    sin paréntesis; con `copies >= 2` se añade al final " · {n} ejemplares"
    (`pluralStringResource`).
  - Si falta la signatura o la sala, su línea es "Signatura no indicada" / "Sala no
    indicada" en cursiva y `onSurfaceVariant`, sin los dos puntos.
  - `SingleBlock` con `group == null`: "Sin ejemplares en la Biblioteca González Garcés"
    con el icono de bloqueo en tono neutro (como hoy en la ficha).
  - TalkBack: "Signatura {signatura}. Sala {sala}." (sin los dos puntos; sin autor ni
    año). Textos y tamaños exactos: [favoritos.md](../design/screens/favoritos.md),
    tarjeta B3 y "Textos".
- **Tarjeta `SingleBlock`:** tocar el cuerpo llama a `onBookClick(id)`. El corazón y el
  icono de actualizar son elementos propios con foco (orden: cuerpo, actualizar,
  quitar).
  - En `Checking`, el icono se sustituye en su hueco de 48 dp por un indicador circular
    de 24 dp sin acción.
  - En `Failed`, el icono de actualizar va en color `error`.
  - En `NotInCatalog`, sin icono de actualizar y con el botón de texto "Quitar de
    favoritos".
- **Tarjeta `MultipleBlocks`** (ADR-040; diseño, secciones 3 y 14), de arriba abajo, con
  el relleno de 16 dp de siempre:
  1. **Cabecera:** el título y el corazón, igual que en la otra clase.
  2. **Primer bloque** (`first`): las dos líneas de arriba, con " · {n} ejemplares" si
     `first.copies >= 2` y las faltas en cursiva.
  3. **Línea de resto:** "y {M} ejemplares más" / "y 1 ejemplar más", 2 dp bajo la sala.
     14 sp en `onSurfaceVariant`, línea de 20 dp. Sin icono ni área táctil.
  4. **Pie:** "Ver disponibilidad en la ficha" y, a su derecha, la flecha
     `ic_chevron_right` de 20 dp en `onSurfaceVariant`. Texto de 14 sp, peso medio,
     `onSurfaceVariant`, una línea de 20 dp.
     - **No es un botón**: sin `clickable`, sin foco ni semántica propios (como el resto
       del contenido, con `clearAndSetSemantics {}`).
     - Tocarlo es tocar el cuerpo, que llama a `onBookClick(id)`.
  5. **Sin** línea de disponibilidad, icono de actualizar, indicador ni región activa de
     resultado.

  Más detalles de la tarjeta `MultipleBlocks`:
  - Foco: cuerpo y corazón.
  - Lectura hablada del cuerpo: la de la sección 6 del diseño ("Mortadelo. Signatura …,
    sala …. Y 37 ejemplares más. Ver disponibilidad en la ficha."). Los textos hablados
    son decisión Minor del developer y no se amplían.
  - Alto aproximado: 166 dp. No crece con el número de ejemplares.
- **Cambio de clase en pantalla:** cuando el `UIState` trae otra clase para el mismo id,
  la tarjeta se redibuja con la clase nueva, sin animación propia. La `key` de la lista
  sigue siendo el id.
- **Textos nuevos** (`strings.xml` de `:presentation`, en castellano, como el resto;
  nombres Minor):
  - `<plurals>` con `one` = "y %d ejemplar más" y `other` = "y %d ejemplares más". Se
    usa con `pluralStringResource(id, m, m)`, igual que `favorites_count` y
    `favorites_copies_suffix`, que solo declaran `one` y `other` y hoy pasan
    `./gradlew lint`.
  - Una `<string>` con "Ver disponibilidad en la ficha".

  Los `UIModel` llevan el número, no el texto (ADR-022).
- **Icono nuevo** `ic_chevron_right`: Material Icons, `navigation/chevron_right`, estilo
  Filled `materialicons/24px.svg`. El trazado no tiene arcos (verificado el 2026-12-10).
  Lleva su comentario de origen y licencia y su entrada en `THIRD_PARTY_NOTICES.md` en el
  mismo commit (`conventions.md`, "Recursos gráficos").
- **Recursos que quedan sin uso.** Con un bloque como máximo en la tarjeta de un bloque,
  la lectura numerada por ejemplar (hoy `favorites_copy_numbered`, "ejemplar {n}: …") deja
  de usarse. Si queda sin referencias, se borra en el mismo commit, porque Lint marca
  `UnusedResources` y ADR-020 trata los avisos como errores.
- **Accesibilidad al quitar y al terminar una comprobación** (pregunta 2 del designer):
  es lógica de UI, compatible con ADR-004 (no entra en el `UIState` ni hay evento de
  confirmación). El anuncio "Quitado de favoritos" y el del resultado se hacen con
  semántica de región activa (`liveRegion`, `Polite`; errores `Assertive`), no con
  `View.announceForAccessibility`, que AOSP marca como obsoleta (versión exacta no
  verificada). Mover el foco a la tarjeta siguiente (o a la anterior, o al título) se
  hace en la pantalla recordando el índice de la tarjeta quitada y pidiendo el foco
  cuando la lista cambia. Mecanismo y textos hablados a criterio del developer
  (decisiones Minor).

### 5c.8 Reordenar arrastrando (ADR-037, ADR-038 y ADR-039, Accepted 2026-12-10; pasos R3 a R5)

Origen: [favoritos.md](../design/screens/favoritos.md), sección 12 (Approved
2026-12-10); `visual-criteria.md`, secciones 5 y 6. Sin nada para TalkBack, teclado ni
switch (indicación del usuario: "No tengas en cuenta Talkback").

**Qué no cambia al reordenar:** `FavoritesUIState`, `FavoriteUIModel`,
`FavoritesMutation` y el reducer. El arrastre es estado de elemento de UI (ADR-039). El `UIState` sigue siendo la
base de datos (ADR-035).

**Funciones puras** (paquete `favorites`, `internal`, con tests; fichero a criterio del
developer):

```kotlin
/**
 * Cards in the order of [ids]: cards whose id is not in [ids] first, in their current order;
 * then the cards of [ids], in that order. Ids with no card are ignored; a repeated id counts
 * once. Same rule as mergeOrder in :data (ADR-037). The models (and their check) are not copied.
 */
internal fun List<FavoriteUIModel>.arrangedBy(ids: List<String>): List<FavoriteUIModel>

/** One visible item as the drag sees it: viewport coordinates in px. */
internal data class DragItemBounds(val id: String, val top: Float, val bottom: Float)

/**
 * Id of the neighbour to swap with, or null: the nearest visible item in the direction of
 * movement whose centre the dragged card's centre has crossed (design 12.2).
 */
internal fun swapTarget(
    draggedId: String,
    draggedTop: Float,
    draggedBottom: Float,
    movingDown: Boolean,
    visible: List<DragItemBounds>,
): String?

/**
 * Autoscroll per frame in px, negative = up. 0 when no edge of the dragged card is inside
 * a band of [bandPx] at the top or bottom of the viewport; grows linearly up to [maxPx]
 * at the edge (design 12.2: about 72 dp, faster the closer to the edge).
 */
internal fun autoscrollDelta(
    draggedTop: Float,
    draggedBottom: Float,
    viewportStart: Float,
    viewportEnd: Float,
    bandPx: Float,
    maxPx: Float,
): Float
```

**Estado en la pantalla** (`remember`, **no** `rememberSaveable`; una clase de estado
propia de la pantalla, con el nombre que elija el developer):
- arrastre en curso: id arrastrado, desplazamiento vertical en píxeles y orden
  provisional de ids;
- `pendingOrder: List<String>?`: el orden enviado al soltar.

**Reglas:**

| # | Situación | Comportamiento |
|---|-----------|----------------|
| 1 | Qué se pinta | `state.favorites.arrangedBy(orden)`. El orden es el provisional durante el arrastre, `pendingOrder` después de soltar, o el del `UIState` si no hay ninguno. Los `check` salen siempre del `UIState`, así que viajan con su tarjeta y se actualizan en su sitio. Si una tarjeta cambia de clase durante un arrastre (porque termina una comprobación o porque una ficha abierta en la otra pestaña termina de cargar), se redibuja en su sitio con su clase nueva y el arrastre sigue: el id no cambia. Puede cambiar de alto, como ya acepta el diseño 12.3 (ADR-040) |
| 2 | Cuándo se puede arrastrar | Solo en `Content` con 2 o más favoritos, sin otro arrastre en curso y **sin `pendingOrder`** (no se inicia un segundo arrastre hasta que la base de datos tiene el orden del anterior, regla 8). Con uno, la pulsación larga no hace nada (sin elevación ni háptico). En `Loading` y en `Empty`, nada |
| 3 | Inicio | La pulsación larga (tiempo del sistema) sobre la capa del cuerpo de la tarjeta, la que ya lleva el `clickable`. Los botones de la tarjeta quedan encima y conservan su toque. En `SingleBlock` son el corazón y el icono de actualizar (o el botón "Quitar de favoritos" de la fila 7). En `MultipleBlocks` es **solo el corazón**: la línea de resto y el pie son cuerpo, así que la pulsación larga sobre ellos inicia el arrastre (ADR-040). Si el dedo se mueve antes del tiempo, es desplazamiento normal de la lista. Háptico `LongPress` |
| 4 | Intercambio | Con `swapTarget`, al mover la tarjeta. El primer elemento se trata como en el ejemplo de AOSP (ADR-038) para que la lista no salte |
| 5 | Autodesplazamiento | Con `autoscrollDelta`, franja de 72 dp. Valor máximo en el borde: unos 10 dp por fotograma (decisión Minor del architect, no cambia el diseño aprobado; se ajusta en la revisión del bloque si se ve lento o brusco). La franja inferior es el final del viewport de la `LazyColumn`, que ya termina sobre la barra de navegación |
| 6 | Soltar | Si el orden provisional es distinto del inicial: `pendingOrder = orden`, se envía `Reorder(orden)` y suena el háptico `GestureEnd`. Si es igual: no se envía nada y suena el háptico igualmente (el gesto terminó; decisión Minor del architect, no cambia el diseño aprobado). La tarjeta baja a su hueco (unos 150 ms) |
| 7 | Cancelación (`onDragCancel`, salir de la composición, rotar, cambiar de pestaña, también tocando una pestaña con un segundo dedo) | Se descarta el arrastre sin enviar nada y vuelve el orden anterior. Sin háptico. La barra de pestañas no se toca (ADR-036 no cambia): el cambio de pestaña con un segundo dedo cuenta como una interrupción del sistema (diseño 12.2). Decisión Minor del architect, no cambia el diseño aprobado |
| 8 | Fin de `pendingOrder` | Se descarta cuando `state.favorites.map { it.id }` es igual a `state.favorites.arrangedBy(pendingOrder).map { it.id }`, es decir, cuando la base de datos ya tiene el orden. La comprobación se evalúa **cada vez que cambia cualquiera de los dos**: la lista del `UIState` **o** `pendingOrder` (también en el momento de fijarlo al soltar). Así no se queda atascado si el `UIState` ya tiene ese orden cuando se suelta (por ejemplo, porque el `Flow` emitió antes o porque el ViewModel ignora un `Reorder` sin cambios). Mecanismo a criterio del developer (por ejemplo, un efecto con las dos claves). Si se rota entre soltar y la emisión, se pierde: durante un instante se ve el orden antiguo y luego llega el nuevo (aceptado). **Fallo de escritura de `Reorder`: no se gestiona** (ni limpieza de `pendingOrder` por fallo ni temporizador). Un fallo de la base de datos no es un error de negocio: se propaga como excepción inesperada (`contracts.md`, 3b), cierra la app y el estado local se pierde con ella. Lo decidió el usuario el 2026-12-10 ("No hagas nada con el fallo de escritura") y no se vuelve a plantear |
| 9 | El id arrastrado desaparece del `UIState` | Se cancela el arrastre (regla 7). No debería pasar desde esta pantalla |
| 10 | Pulsación larga y soltar sin mover | **No abre la ficha.** El `clickable` del cuerpo no debe disparar `onBookClick` cuando la pulsación larga ya inició el arrastre. Mecanismo a criterio del developer (por ejemplo, consumir los eventos del puntero desde el inicio del arrastre) |
| 11 | Toques durante el arrastre, la bajada y `pendingOrder` | En tres momentos la pantalla ignora, en **todas** las tarjetas, `onBookClick` y los botones que tenga cada una: el corazón siempre, y el icono de actualizar (o el botón "Quitar de favoritos" de la fila 7) solo en `SingleBlock` (ADR-040). Los tres momentos son: (a) mientras hay un arrastre, por ejemplo con un segundo dedo; (b) durante la bajada al soltar (unos 150 ms, regla 6); (c) mientras exista `pendingOrder`, hasta que se descarta (regla 8; dura una emisión de la base de datos). Los iconos de la tarjeta arrastrada se atenúan durante el arrastre, como pide el diseño; los de las demás no cambian de aspecto, y en (b) y (c) ninguno cambia de aspecto. (a) y (b): decisión Minor del architect, no cambia el diseño aprobado (`docs/open-questions.md`, entrada del 2026-12-10, punto 1; (b) es lo que ya hace R5). (c): decisión del usuario del 2026-12-10, transmitida literalmente por la sesión principal: "Las decisiones important aprueba lo recomendado.." |
| 12 | `scrollToTopRequest` durante un arrastre | Se ignora (no puede ocurrir con un solo dedo) |

**Aspecto** (valores de `favoritos.md` 12.2 y `visual-criteria.md` 5 y 6):
- **Tarjeta levantada:**
  - fondo `surfaceContainerHigh` en lugar de `surfaceContainer`, escala 1.03 y una sombra
    suave de 6 dp de elevación (decisión Minor del architect, no cambia el diseño
    aprobado; se ajusta en la revisión del bloque);
  - `zIndex` por encima de las demás;
  - se desplaza con `graphicsLayer { translationY }`;
  - se atenúan sus botones: el corazón y, en `SingleBlock`, el icono de actualizar (o
    "Quitar de favoritos"). En `MultipleBlocks`, solo el corazón. La flecha del pie no es
    un botón y no se atenúa (ADR-040).
- **Hueco:** borde discontinuo `outline` con 16 dp de esquina, del alto real de la
  tarjeta, dibujado en el sitio de la tarjeta arrastrada dentro de la lista (por
  ejemplo, `drawBehind` con `PathEffect.dashPathEffect`). Sin colores nuevos.
- **Las demás tarjetas:** `Modifier.animateItem(fadeInSpec = null, fadeOutSpec = null,
  placementSpec = tween(~180 ms))`, **solo mientras hay arrastre o `pendingOrder`**. Fuera
  de eso, `placementSpec = null`, para que quitar y añadir sigan siendo instantáneos
  (diseño aprobado de F7). La tarjeta arrastrada no anima su colocación mientras se
  arrastra.
- **Movimiento reducido** (ADR-038):
  - `animateItem` y la bajada al soltar siguen `MotionDurationScale` sin código propio;
  - si `ValueAnimator.areAnimatorsEnabled()` es `false`, no hay escala ni sombra;
  - el hueco, el fondo más claro y los hápticos se mantienen.

  El valor se lee al empezar cada arrastre.

**Con la tarjeta de varios bloques (ADR-040)**, dos comprobaciones manuales de R5 (7.4)
cambian: la 6 pasa a ser "Pulsación larga sobre el corazón (y sobre el icono de actualizar
en una tarjeta de un bloque)", y la 8 solo aplica a tarjetas de un bloque.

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

### 7.3 Favoritos (bloque `feature/favorites`)

Bloque nuevo (ADR-026), rama `feature/favorites`. Origen: diseño de Favoritos con la
tarjeta B3 y cambios en la ficha y la búsqueda (Approved, 2026-12-09); ADR-033, ADR-034,
ADR-035 y ADR-036 (Accepted). Contratos: `contracts.md`, secciones 3, 3b, 4b y 5. Modelos:
secciones 3, 5b y 5c de este documento. Navegación: [navigation.md](navigation.md),
sección 6. Aprobado por el usuario el 2026-12-09 ("Recomendaciones, pásaselo al
architect").

**Requisitos antes de empezar el bloque:**
- Ninguna decisión pendiente. `FavoriteModel` sigue guardando autores y año (opción A,
  palabras del usuario: "A, y haz tú el commit de los documentos", 2026-12-09): F1, F3 y
  F4 se hacen tal como están, y el mapper de la tarjeta B3 los ignora (5c.4).
- Sin HTML nuevo del OPAC: el bloque no tiene paso de parser (los parsers no cambian).
  `NotFound` se prueba con respuestas 3xx simuladas, como ADR-030.

**Orden.** De la capa más baja a la más alta (ADR-021). La navegación con pestañas va la
última porque su entrada necesita `FavoritesScreen` (F7). La ficha
(F8 a F10) va después de Favoritos porque comparte sus iconos (F7). Los iconos no son un
paso propio: un recurso sin usar haría fallar `./gradlew lint` (`UnusedResources` es un
aviso de Lint activado por defecto y ADR-020 trata los avisos como errores; no
comprobado en este proyecto), así que cada icono entra en el paso que lo usa, con su
comentario de origen y su entrada en `THIRD_PARTY_NOTICES.md` en el mismo commit
(`conventions.md`, "Recursos gráficos (iconos)").

| Paso | Contenido | Tests |
|------|-----------|-------|
| F1. Dominio de favoritos y `NotFound` | `:domain`: `CatalogError.NotFound` (con su KDoc de `contracts.md`); `FavoriteModel`, `ShelfMarkModel`; `FavoritesRepository`; `ObserveFavoritesUseCase`, `ObserveIsFavoriteUseCase`, `AddFavoriteUseCase`, `RemoveFavoriteUseCase`, `CheckFavoriteAvailabilityUseCase` (`contracts.md`, 3b). `testFixtures`: `FakeFavoritesRepository` (`MutableStateFlow`, resultado de `checkAvailability` configurable, registro de llamadas) y `aFavoriteModel()`. En `:presentation`, **solo** la fila `NotFound → ServiceUnavailable` de `common/ErrorUIMapper.kt` (sección 3), para que el `when` exhaustivo compile; nada más de `:presentation` | Cada caso de uso con el fake (reenvío y emisiones del `Flow`); fila `NotFound` del mapper |
| F2. `NotFound` en la fuente remota | `:data`: `NotFoundException` `internal` en `data.datasource.remote`. En `getBookDetail`, un 3xx cuyo `Location`, resuelto contra la URL pedida, tiene la ruta `/cgi-bin/koha/errors/404.pl` lanza `NotFoundException`; cualquier otro 3xx o no 2xx sigue siendo `SourceException` (ADR-030, ADR-033). En `search`, si la ficha del único resultado lanza `NotFoundException`, se convierte en `SourceException` (`searchBooks` nunca devuelve `NotFound`). `outcomeOf` traduce `NotFoundException` → `CatalogError.NotFound` (función compartida, sección 4 de `contracts.md`) | Fuente: 3xx a `errors/404.pl` con `Location` absoluto y relativo (→ `NotFoundException`); 3xx a otra ruta y sin `Location` (→ `SourceException`); búsqueda con un único resultado cuya ficha redirige a `errors/404.pl` (→ `SourceException`). Repositorio: `getBookDetail` → `Failure(NotFound)`. Sin peticiones reales |
| F3. Persistencia local (Room 3) | `:data`, según ADR-034 y `contracts.md` 4b: versiones en `libs.versions.toml` (`room3-runtime` y `room3-compiler` 3.0.3; plugin `androidx.room3` 3.0.3; `androidx.sqlite:sqlite-framework` 2.7.1 solo si no llega como transitiva, y se anota en el informe); `ksp` con `room3-compiler`; `schemaDirectory("$projectDir/schemas")`. En `data.datasource.local`: entidades de las tres tablas, relación `FavoriteWithShelfMarks` (con autores), DAO, base de datos (versión 1, esquema exportado), `FavoritesLocalDataSource` y su implementación. En el `@Module`: `@Provides @Singleton` de la base de datos (`Room.databaseBuilder` con `@ApplicationContext` y `setDriver(AndroidSQLiteDriver())`), `@Provides` del DAO y `@Binds` de la fuente local. Conversiones puras `internal`: `BookDetailModel` → entidad (ejemplares → signatura y sala, mismo orden) y entidad → `FavoriteModel` (ADR-022). JSON del esquema subido | Conversiones (orden de autores y de signaturas, nulos, lista vacía). El DAO sin tests (ADR-034) |
| F4. Repositorios | `DefaultFavoritesRepository` y su `@Binds` (`contracts.md` 4b). `DefaultCatalogRepository` recibe `FavoritesLocalDataSource` y, tras cargar con éxito una ficha, llama a `replaceShelfMarksIfFavorite` con sus ejemplares de la González Garcés (sin petición extra); `searchBooks` no toca la fuente local. `FakeFavoritesLocalDataSource` en `:data/src/test` | Los de `contracts.md`, 4b ("Tests"): añadir, quitar, comprobar (disponible, no disponible, sin ejemplares, `Network`, `Source`, `NotFound`), signaturas solo si sigue siendo favorito; `getBookDetail` actualiza las signaturas de un favorito y no crea uno nuevo; `searchBooks` no llama a la fuente local. Los tests existentes de `DefaultCatalogRepository` se adaptan al constructor nuevo |
| F5. Estado de Favoritos | `FavoriteUIModel`, `ShelfMarkGroupUIModel`, `AvailabilityCheckUIModel`, `FavoritesUIState`, `FavoritesUIEvent`, `FavoritesMutation`, `FavoritesUIMapper`, `reduce` (sección 5c) | Mapper (una prueba por fila de 5c.4, incluida la agrupación: iguales, distintos, nulos, no consecutivos); reducer (una prueba por fila de 5c.5, incluidos conservar el `check` al volver a emitir, descartar el de un favorito quitado e ignorar `CheckFinished` de un id ausente) |
| F6. ViewModel de Favoritos | `FavoritesViewModel` (5c.6) | `Loading` inicial; emisión vacía → `Empty`; con datos → `Content`; **ninguna** llamada a `checkAvailability` al crearse; comprobar → `Checking` y resultado; segunda pulsación en `Checking` ignorada; dos tarjetas a la vez; `NotFound` → `NotInCatalog` y sin nueva comprobación; quitar llama al caso de uso y la tarjeta desaparece al emitir el fake; quitar durante una comprobación no la resucita |
| F6b. Corrutinas como `api` en `:domain` | Un solo commit, solo `domain/build.gradle.kts`: `implementation(libs.kotlinx.coroutines.core)` pasa a `api(libs.kotlinx.coroutines.core)` (`modules.md`, regla 7). Nada más: ni versiones, ni catálogo, ni otros módulos (`:presentation` no añade la dependencia; `:data` conserva su `implementation`), ni `testFixturesImplementation`. Si `api` no resolviera en `:domain` (módulo Kotlin/JVM con `java-test-fixtures`), el developer para y lo anota en `docs/open-questions.md` | Ninguno nuevo. Criterio de aceptación: `./gradlew` compila, los tests unitarios pasan y `./gradlew lint` sin errores ni avisos; con `./gradlew :presentation:dependencyInsight --configuration debugCompileClasspath --dependency kotlinx-coroutines-core` y lo mismo en `:data`, ambos resuelven `kotlinx-coroutines-core` **1.11.0** (la del catálogo); el informe incluye esa salida |
| F7. Pantalla de Favoritos | `FavoritesScreen` (con y sin estado) según [favoritos.md](../design/screens/favoritos.md): barra superior "Favoritos", recuento, tarjetas B3 (título y ejemplares en dos líneas, sin autor ni año; 5c.7), estados de comprobación, vacío, esqueleto y accesibilidad (5c.7); parámetro `scrollToTopRequest: Int = 0`. Cadenas en `strings.xml` (sección "Textos" del diseño, sin las de las pestañas). Iconos nuevos, usados en esta pantalla: `ic_favorite`, `ic_favorite_border`, `ic_help_outline`, `ic_info`, `ic_refresh` (Material Icons, estilo Filled `materialicons/24px.svg`; ninguno tiene arcos, verificado 2026-12-09), cada uno con su comentario de origen y licencia y su entrada en `THIRD_PARTY_NOTICES.md` en el mismo commit. Sin conectar a la navegación | Ninguno (UI) |
| F8. Estado de la ficha | `DetailUIState` y `DetailLoadUIState`, `DetailUIEvent` (`AddFavorite`, `RemoveFavorite`), `DetailMutation.FavoriteChanged`, filas nuevas del reducer (5b.1 a 5b.4). Adaptación **mecánica** de `DetailViewModel` y `DetailScreen` a la forma nueva del estado (`state.load`), sin comportamiento nuevo: los eventos nuevos se ignoran en el ViewModel y `NotFound` se muestra por ahora como el error del servicio (hasta F10) | Reducer: una prueba por fila de 5b.4 (incluido que `FavoriteChanged` no toca `load` y que `LoadStarted` no toca `isFavorite`). Los tests existentes del reducer y del ViewModel se adaptan a la forma nueva |
| F9. ViewModel de la ficha | `DetailViewModel` con los casos de uso de favoritos, el campo privado `loadedBook` (decidido, 5b.5) y la tabla de 5b.5 | Recoge `observeIsFavorite` desde el principio (también en `Loading` y con `NotFound`); `AddFavorite` solo con `Content` y no favorito, y pasa el `BookDetailModel` cargado sin pedir nada más; `RemoveFavorite` en `Content` y en `NotFound`; eventos ignorados fuera de esas condiciones; `Failed(NotFound)` → `load = NotFound` |
| F10. Pantalla de la ficha | Corazón en `DetailTopBar` y estado 9 con su botón (5b.6), según [ficha.md](../design/screens/ficha.md). Cadenas nuevas de la ficha. Usa los iconos de F7 (ningún icono nuevo) | Ninguno (UI) |
| F11. Navegación con pestañas (ADR-036) | [navigation.md](navigation.md), sección 6: clave `Favorites`, `TopLevelTab`, `TopLevelScaffold` con la barra, `AppNavigation` con dos pilas, `onBookClick` de las dos raíces, atrás y reselección; en `SearchScreen`, el indicador `rememberSaveable` del teclado (**retirado en K1**, sección 7.6: desde el diseño del 2026-12-11 el teclado no se abre al abrir la app) y el parámetro `scrollToTopRequest` (lleva la lista de resultados al principio; se mantiene). Cadenas de las pestañas ("Búsqueda", "Favoritos"). Ningún icono nuevo | Ninguno (UI). Comprobación manual del usuario (tabla debajo) |

Comprobación manual del paso F11 (la anota el usuario en la revisión del bloque):

| # | Acción | Resultado esperado |
|---|--------|--------------------|
| 1 | Abrir la app | Pestaña Búsqueda, barra inferior visible, sin foco en el campo y sin teclado; tocar el campo abre el teclado (cambio del 2026-12-11, paso K1; antes: teclado abierto) |
| 2 | Buscar, desplazar la lista, ir a Favoritos y volver con la barra | La lista, el total, la posición y el texto siguen igual; el teclado **no** se abre |
| 3 | En Favoritos, comprobar la disponibilidad de una tarjeta, ir a Búsqueda y volver | El resultado de la comprobación sigue ahí |
| 4 | Abrir una ficha desde Búsqueda y desde Favoritos; volver con la flecha, con el gesto y con el botón | Sin barra en la ficha; vuelve a la pestaña de origen con su estado; mismo fundido que hoy |
| 5 | En la raíz de Favoritos, atrás (gesto y botón) | Va a Búsqueda con su estado; desde ahí, tocar Favoritos conserva sus resultados |
| 6 | En la raíz de Búsqueda, atrás | Sale de la app |
| 7 | Tocar la pestaña activa con la lista desplazada (en las dos) | La lista vuelve al principio. Volver a la pestaña o rotar **no** la mueve |
| 8 | Rotar en cada pestaña y en una ficha abierta desde Favoritos | Todo se conserva |
| 9 | Con el teclado abierto en Búsqueda (tras tocar el campo) | El teclado tapa la barra; el contenido no queda con hueco doble encima del teclado ni encima de la barra |
| 10 | Cambiar de pestaña varias veces | Fundido sin movimiento propio. Anotar si la barra parpadea o se atenúa a mitad del fundido (punto 2 de ADR-036) |

### 7.4 Reordenar favoritos (bloque `feature/favorites-reorder`)

**Estado: Vigente (2026-12-10).** ADR-037, ADR-038 y ADR-039 Accepted; palabras del
usuario: "Recomendaciones". Sin decisiones pendientes: R1 puede empezar. Origen:
diseño de reordenar (Approved, 2026-12-10: "Apruebo el diseño de reordenar, pásaselo al
designer"). Contratos: `contracts.md`, subsecciones "Reordenar" de 3b y 4b. Modelos:
5c.2, 5c.6 y 5c.8 de este documento.

**Rama y código del que depende.** Es un bloque nuevo (ADR-026). Necesita el código del
bloque de favoritos, que está en `feature/favorites` (F1 a F11 y F6b; último commit
`50d6bdc`) y todavía **no está en `main`**:
- `FavoriteEntity`, `FavoritesDao`, `FavoritesLocalDataSource` y su implementación con
  Room (F3);
- `FavoritesRepository`, `DefaultFavoritesRepository` y los fakes de los dos (F1 y F4);
- `FavoritesUIEvent`, `FavoritesViewModel` y sus tests (F5 y F6);
- `FavoritesScreen` y `FavoriteCard` (F7);
- la navegación con pestañas (F11): un cambio de pestaña durante el arrastre debe
  cancelarlo.

**Rama (decidida por el usuario: "Apila el bloque sobre feature/favorites"):**
`feature/favorites-reorder`, creada por la sesión principal encima de `feature/favorites`
en `50d6bdc`. Los pasos R1 a R5 parten de ese código. Si `feature/favorites` se fusiona
en `main` antes de terminar el bloque, la rama se rebasa sobre `main` sin cambios en los
pasos. La PR del bloque se abre contra `main` cuando esté fusionada la de favoritos.

**Requisitos antes de empezar:** cumplidos (ADR aceptados, sección vigente). Sin HTML
nuevo del OPAC: no hay paso de parser. Sin iconos ni cadenas nuevas: el diseño
no añade textos (12.6). Sin dependencias nuevas.

**Orden.** De la capa más baja a la más alta (ADR-021). R1 no toca `:domain`. R2 añade el
método al contrato y lo implementa en `:data` en el mismo commit, para que todo compile.
R4 (funciones puras del gesto) va antes de la pantalla para revisarlo por separado.

| Paso | Contenido | Criterios de aceptación | Tests |
|------|-----------|-------------------------|-------|
| R1. Orden en la fuente local | `:data`, `data.datasource.local`: `mergeOrder` (pura, `internal`); en el DAO, la consulta de ids por `addedOrder DESC`, el `UPDATE` de la clave y la `@Transaction` `reorder` (`contracts.md` 4b, "Reordenar en la fuente local"); `FavoritesLocalDataSource.reorder` y su implementación con Room; `FakeFavoritesLocalDataSource.reorder` (con `mergeOrder`). KDoc de `FavoriteEntity.addedOrder` y de `observeAll` según ADR-037 | Base de datos en la **versión 1**; el JSON del esquema exportado **no cambia** (`git diff` vacío en `data/schemas/`); ninguna migración; sin escrituras si el orden no cambia | `mergeOrder`: mismo orden; subir; bajar; mover al principio y al final; id desconocido; id repetido; guardado ausente en la petición (arriba, en su orden); dos ausentes (arriba, en su orden); `current` vacío; `requested` vacío (orden actual sin cambios). El DAO sin tests (ADR-034) |
| R2. Dominio y repositorio | `:domain`: `FavoritesRepository.reorderFavorites` y el KDoc nuevo de `observeFavorites`; `ReorderFavoritesUseCase`; `FakeFavoritesRepository.reorderFavorites` (aplica la regla y registra llamadas). `:data`: `DefaultFavoritesRepository.reorderFavorites` → `local.reorder(ids.map { it.value })` | `./gradlew` compila con la interfaz nueva implementada en el mismo commit; ningún otro cambio de firma en `:domain` | Caso de uso: reenvía la lista en orden. Repositorio con `FakeFavoritesLocalDataSource`: reenvía los ids como `String` en orden y la lista observada sale en el orden nuevo. Fake de dominio: el orden emitido cumple la regla (lo usa R3) |
| R3. Evento, orden en la UI y ViewModel | `FavoritesUIEvent.Reorder`; `arrangedBy` (5c.8); `FavoritesViewModel` con `ReorderFavoritesUseCase` y la fila `Reorder` de 5c.6 | Ninguna `Mutation` nueva; reducer sin cambios; escritura en `withContext(NonCancellable)` | `arrangedBy`: las mismas reglas que `mergeOrder` y que conserva los `check` de cada modelo. ViewModel: `Reorder` llama al caso de uso con los `BookId` en orden; ignorado fuera de `Content` y con el mismo orden; el `UIState` no cambia hasta que el fake emite; tras la emisión, los `check` siguen con su id (también `Checking`); un `CheckFinished` que llega después de reordenar actualiza la tarjeta correcta. Los tests existentes del ViewModel se adaptan al constructor nuevo |
| R4. Cálculo del gesto | `DragItemBounds`, `swapTarget` y `autoscrollDelta` (5c.8), puras e `internal` en `favorites` | Sin Compose en estas funciones (solo tipos de Kotlin) | `swapTarget`: no hay intercambio antes de cruzar el centro y sí al cruzarlo, hacia abajo y hacia arriba; vecinas de alto distinto; la arrastrada no es su propia vecina; sin vecina en el sentido del movimiento → `null`. `autoscrollDelta`: 0 fuera de las franjas; signo negativo arriba y positivo abajo; máximo en el borde; lineal dentro de la franja; tarjeta más alta que el viewport (gana el borde más cercano) |
| R5. Pantalla | `FavoritesScreen` y `FavoriteCard` según 5c.8 y `favoritos.md` 12: el gesto en la capa del cuerpo, la tarjeta levantada, el hueco, `animateItem` solo durante el arrastre o con `pendingOrder`, el autodesplazamiento, la bajada al soltar, los hápticos, el movimiento reducido, los toques de todas las tarjetas ignorados durante el arrastre, durante la bajada al soltar y mientras exista `pendingOrder` (regla 11), ningún arrastre nuevo mientras exista `pendingOrder` (regla 2) y la reconciliación de `pendingOrder` reevaluada al fijarlo y al cambiar la lista (regla 8). Si el código se inspira en la demo de AOSP, lo cita en un comentario (ADR-038) | Las reglas 1 a 12 de 5c.8; quitar y añadir siguen siendo instantáneos (sin animación de colocación fuera del arrastre); sin cadenas ni iconos nuevos; `./gradlew lint` sin avisos | Ninguno (UI). Comprobación manual del usuario (tabla debajo) |

Comprobación manual del paso R5 (la anota el usuario en la revisión del bloque):

| # | Acción | Resultado esperado |
|---|--------|--------------------|
| 1 | Con 3 o más favoritos, pulsación larga en el cuerpo de una tarjeta | Se levanta (más clara, 103 %, sombra) con háptico; queda el hueco con borde discontinuo |
| 2 | Arrastrar hacia abajo y hacia arriba | Las vecinas se apartan al cruzar su centro; movimiento corto |
| 3 | Soltar en otro sitio, cerrar la app del todo y abrirla | El orden nuevo se mantiene |
| 4 | Soltar en el hueco original | Nada cambia; no se abre la ficha |
| 5 | Pulsación larga y soltar sin mover | No se abre la ficha |
| 6 | Pulsación larga sobre el corazón o el icono de actualizar | No se levanta nada; el icono hace su acción normal |
| 7 | Arrastrar hasta el borde superior o inferior con la lista larga (o con fuente al 200 %) | Autodesplazamiento, más rápido cerca del borde; la franja inferior termina sobre la barra |
| 8 | Comprobar la disponibilidad de una tarjeta y arrastrarla (o arrastrar otra) mientras comprueba | El resultado aparece en la tarjeta correcta, también tras soltar |
| 9 | Rotar con una tarjeta levantada | La lista vuelve al orden anterior; no se guarda (al reabrir la app, orden anterior) |
| 10 | Con un solo favorito, pulsación larga | No pasa nada (sin háptico) |
| 11 | Reordenar y después añadir un favorito desde una ficha | El nuevo aparece arriba; el resto conserva el orden manual |
| 12 | Quitar un favorito (sin arrastrar) | Desaparece al instante, como antes (sin animación nueva) |
| 13 | Con "Quitar animaciones" activado en el sistema | Sin escala ni desplazamiento animado; hueco y hápticos se mantienen |
| 14 | Tocar con un segundo dedo un corazón o una tarjeta mientras se arrastra | No hace nada |

### 7.5 Tarjeta de favorito con varios ejemplares (bloque `feature/favorites-copies`)

**Estado: Vigente (2026-12-10).** ADR-040 Accepted (opción A) y rama decidida por el
usuario, palabras: "Recomendadas las dos". Sin decisiones pendientes: U1 puede empezar.
Origen: diseño de la tarjeta híbrida (Approved, 2026-12-10: "Recomendadas las tres,
apruebo el diseño"), [favoritos.md](../design/screens/favoritos.md), secciones 3, 5, 6, 7,
12 y 14. Modelos: 5c.1, 5c.4, 5c.5, 5c.6, 5c.7 y 5c.8.

**Rama (decidida por el usuario).** Es un bloque nuevo (ADR-026), con la rama
`feature/favorites-copies` apilada sobre la última versión de
`feature/favorites-reorder`. La crea la sesión principal.
- Necesita el código de los dos bloques anteriores: el modelo, el reducer y el ViewModel
  de `feature/favorites`, y la tarjeta con `liftProgress` y las reglas 3 y 11 de R5 en
  `feature/favorites-reorder`.
- Si esas ramas se fusionan antes en `main`, se rebasa sobre `main` sin cambiar los pasos.
- La PR se abre contra `main` cuando estén fusionadas las anteriores.
**Requisitos antes de empezar:** cumplidos (ADR-040 Accepted, diseño Approved).
- Sin HTML nuevo del OPAC (no hay paso de parser), sin dependencias nuevas y sin cambios en
  `:domain` ni en `:data`.
- En U2, un icono nuevo (`ic_chevron_right`) y cadenas nuevas: la línea de resto, el pie
  y, si hace falta, la lectura hablada.

**Orden.** U1 es la lógica pura con sus tests. U2 es la pantalla. U1 deja la app
compilando y funcionando: adapta la tarjeta de forma mecánica, sin la línea de resto ni
el pie, que llegan en U2. El usuario solo ve el bloque al final (ADR-026).

| Paso | Contenido | Criterios de aceptación | Tests |
|------|-----------|-------------------------|-------|
| U1. Modelo, mapper, reducer y ViewModel | `FavoriteUIModel` con `copies: FavoriteCopiesUIModel` (`SingleBlock`, `MultipleBlocks`); `toCopiesUIModel` y `toUIModel` (5c.4); filas del reducer de 5c.5; condición nueva de `CheckAvailability` en `FavoritesViewModel` (5c.6). Adaptación **mecánica** de `FavoriteCard` y `FavoritesScreen` a la forma nueva: `SingleBlock` se pinta exactamente como hoy (con `group` o "Sin ejemplares"); `MultipleBlocks`, por ahora, solo con la cabecera y el primer bloque, sin línea de disponibilidad (provisional, se completa en U2). Los tests que construyen `FavoriteUIModel` se adaptan (por ejemplo, con un ayudante de test) | Sin cambios en `:domain`, `:data`, `contracts.md` ni el esquema. Ninguna `Mutation` ni `UIEvent` nuevos. `arrangedBy` y las reglas 1 a 12 de 5c.8 siguen funcionando. Sin cadenas ni iconos nuevos. **Comprobación que descubre más bloques** (5c.5): si el `Flow` emite la lista nueva antes del resultado, la tarjeta pasa de `SingleBlock(…, Checking)` a `MultipleBlocks` y el `CheckFinished` posterior no cambia nada. Si el resultado llega antes, se aplica a la tarjeta de un bloque y la emisión siguiente lo descarta. En los dos órdenes, el estado final es `MultipleBlocks` sin resultado, y no se hace ni se cancela ninguna petición extra | **Mapper**: una prueba por fila de la tabla de ejemplos de 5c.4 (vacía, uno, idénticos, dos distintos, primer bloque agrupado, no consecutivos, primer bloque con un ejemplar, tres distintos, signatura y sala nulas en el primero, misma signatura con distinta sala) y que `check` se ignora en `MultipleBlocks`. **Reducer**: un bloque → un bloque conserva el `check` (también `Checking`); un bloque → varios lo descarta; varios → un bloque da `NotChecked`; `CheckStarted` sobre `MultipleBlocks` no cambia nada; `CheckFinished` sobre `MultipleBlocks` no cambia nada; `CheckFinished` sobre `SingleBlock` en `NotChecked` no cambia nada (secuencia: `CheckStarted`, emisión a varios, emisión a un bloque, `CheckFinished` → `NotChecked`); comprobación que descubre más bloques, con dos pruebas: (i) `CheckStarted`, después `FavoritesLoaded` con dos bloques y después `CheckFinished(Success(true))` → `MultipleBlocks` sin `check`; (ii) `CheckStarted`, después `CheckFinished(Success(true))` → `Available`, y después `FavoritesLoaded` con dos bloques → `MultipleBlocks` sin `check`. **ViewModel**: `CheckAvailability` sobre una tarjeta de varios bloques no llama al caso de uso. Los tests existentes del reducer que aplicaban `CheckFinished` sin `CheckStarted` se adaptan a la regla nueva |
| U2. Tarjeta de varios bloques | `FavoriteCard` para `MultipleBlocks` según 5c.7: primer bloque, línea de resto, pie con `ic_chevron_right` (comentario de origen y licencia, y entrada en `THIRD_PARTY_NOTICES.md` en el mismo commit), sin línea de disponibilidad, foco en el cuerpo y el corazón, y lectura hablada del diseño (sección 6). Cadenas en `strings.xml`: el `<plurals>` de la línea de resto, el pie y la lectura hablada nueva si hace falta. Se borran los recursos que queden sin uso (`favorites_copy_numbered`, si es el caso). Reordenar según 5c.8 (reglas 1, 3 y 11, y "Aspecto"): zonas fuera de la pulsación larga y atenuado según la clase | Textos exactos de [favoritos.md](../design/screens/favoritos.md), sección 5. El pie no es `clickable` ni tiene foco propio. Cuando el `UIState` cambia la clase de una tarjeta (también la que se está comprobando: el indicador de carga desaparece y aparecen el primer bloque, la línea de resto y el pie), se redibuja en su sitio sin animación propia y sin anuncio nuevo, también durante un arrastre. `./gradlew lint` sin avisos (`UnusedResources` incluido). La tarjeta de un bloque no cambia de aspecto | Ninguno de UI. Si la lectura hablada o los textos se construyen con una función pura nueva (como las de `FavoritesText.kt`), lleva su test |

Comprobación manual del bloque (la anota el usuario en la revisión del bloque):

| # | Acción | Resultado esperado |
|---|--------|--------------------|
| 1 | Favorito con un solo ejemplar (por ejemplo, "Quichotte") | Tarjeta como hoy: signatura, sala, "Disponibilidad sin comprobar" e icono de actualizar |
| 2 | Favorito con varios ejemplares distintos (por ejemplo, "Mortadelo / [Francisco Ibáñez]") | Solo la primera signatura con su sala, "y {M} ejemplares más" y "Ver disponibilidad en la ficha" con la flecha; sin icono de actualizar ni estado. Unos 166 dp de alto |
| 3 | Tocar la línea de resto o el pie de la tarjeta del paso 2 | Se abre la ficha (como al tocar el cuerpo) |
| 4 | Pulsación larga sobre el pie o la línea de resto | Se levanta la tarjeta (arrastre); solo el corazón se atenúa |
| 5 | Pulsación larga sobre el corazón de una tarjeta de varios bloques | No se levanta; el corazón hace su acción normal |
| 6 | Cambio de clase. (a) Comprobar una tarjeta de un bloque, abrir su ficha y volver a Favoritos. (b) Pulsar el icono de actualizar de una tarjeta de un bloque cuyo libro tenga ya más bloques en el catálogo | (a) Si la ficha trae más bloques, la tarjeta pasa a varios bloques sin resultado; si no, conserva el resultado. (b) Tras el indicador de carga, la tarjeta pasa a varios bloques con "Ver disponibilidad en la ficha" y sin resultado. Puede verse un instante "Disponible" o "No disponible" antes del cambio |
| 7 | Quitar un favorito de varios bloques con el corazón | Desaparece al instante, como los demás |
| 8 | Fuente al 200 % | La línea de resto y el pie pasan a varias líneas sin cortarse; el título sigue a 2 líneas |

La comprobación 6 depende de que exista en el catálogo un libro cuyos ejemplares cambien
respecto a lo guardado. Si no se puede reproducir, se anota como no probada y la cubren
los tests del reducer de U1.

### 7.6 Teclado de Búsqueda sin foco inicial (paso K1, directamente en `main`)

**Estado: Vigente (2026-12-11).** Origen: cambio de diseño aprobado por el usuario el
2026-12-11 ([busqueda-y-resultados.md](../design/screens/busqueda-y-resultados.md),
"Teclado"; [favoritos.md](../design/screens/favoritos.md), sección 1;
`experience.md`, "Sensación de uso"). Palabras del usuario, transmitidas literalmente por
la sesión principal: "Cuando abro la app, el input field del buscador tiene el foco, así
que se abre directamente el teclado. No quiero que haga eso, porque si quiero abrir la app
e ir a favoritos, tengo que cerrar primero el teclado y es un paso innecesario. Quiero que
los cambios se hagan directamente en main." Reglas: `conventions.md`, Navegación (fila del
teclado); `navigation.md`, 6.4, "Teclado de Búsqueda".

**Decisiones: cerradas (2026-12-11).** Palabras del usuario, transmitidas literalmente
por la sesión principal: "Recomendadas las dos". Sin ADR nuevo (decisión del usuario; la
decisión de ADR-036 no cambia y el ADR no se toca) y K1 directamente en `main`.
**Sin pendientes: K1 está listo para el developer.**

**Rama.** K1 se hace **directamente en `main`, sin rama**, por petición expresa del
usuario (sus palabras, arriba). Es una excepción a "una rama por bloque" de `CLAUDE.md`,
que es gobernanza del usuario (ADR-026 deja la organización de ramas a `CLAUDE.md`). K1 es
un bloque de un solo paso: el reviewer lo revisa y el usuario revisa el resultado; no hay
rama ni PR. Aunque `.claude/agents/developer.md` dice "Never on main", el usuario lo ha
autorizado para K1: la sesión principal pasa al developer la petición literal del usuario.
El commit queda en `main` local y la subida la hace el usuario.

**Cómo está hoy el código** (leído en `main` el 2026-12-11, solo lectura):
- `presentation/.../search/SearchScreen.kt`, `SearchScreen` sin estado: un indicador
  `var keyboardShown by rememberSaveable { mutableStateOf(false) }` y un
  `LaunchedEffect(Unit)` que, si el indicador es `false` y el estado es
  `SearchUIState.Initial`, lo pone a `true`, llama a `focusRequester.requestFocus()` y a
  `keyboardController?.show()`, con un comentario que cita el diseño anterior y
  `navigation.md` 6.4. Es la única petición de foco al entrar en la composición.
- El mismo `focusRequester` (`remember { FocusRequester() }`, pasado a `SearchInputBar`,
  que lo pone en el `BasicTextField` con `Modifier.focusRequester`) lo usa la X de borrar
  (`onClear`: `requestFocus()` y `show()`). `hideKeyboard` (`hide()` y
  `clearFocus()`) se usa al buscar y al empezar a desplazar la lista.
- `scrollToTopRequest` **no tiene que ver con el teclado**: es la señal de reselección de
  la pestaña (ADR-036) y se queda como está, igual que su parámetro en `AppNavigation`.
- Tests: **no hay ningún test del indicador** ni de `SearchScreen` (`presentation/src/test`
  solo tiene tests de reducer, mapper y ViewModel de búsqueda; no hay `androidTest`).
- Ni `ComposeUiFlags` ni `android:windowSoftInputMode` aparecen en el código ni en el
  `AndroidManifest.xml` de `:app`.

**¿Puede el campo recibir el foco por defecto si se quita la petición?**
- Compose: `ComposeUiFlags.isInitialFocusOnFocusableAvailable` ("Enable initial focus when
  a focusable is added to a screen with no focusable content") vale `false` por defecto
  (verificado en el código fuente de `androidx-main`, 2026-12-11; no comprobado en la
  versión exacta del BOM 2026.12.00) y el proyecto no lo activa.
- Vistas de Android: con `targetSdk` 28 o superior (el proyecto usa 37), en modo táctil
  ninguna vista recibe el foco inicial al arrancar la actividad (commit de AOSP que
  introduce `sAlwaysAssignFocus`, leído en una réplica de terceros; no se ha leído la
  página oficial de cambios de Android 9).
- No verificado: en modo no táctil (teclado físico o mando), si Android da el foco a la
  `ComposeView` y Compose lo pasa al primer elemento enfocable (el campo). Aun así, con
  teclado físico el teclado en pantalla no se espera. Lo cubre la comprobación manual 1.
- Conclusión: en un móvil táctil, quitar la petición basta; no hace falta añadir código
  para "quitar" el foco.

| Paso | Contenido | Criterios de aceptación | Tests |
|------|-----------|-------------------------|-------|
| K1. Teclado sin foco inicial | Un commit, en `main`, solo en `presentation/.../search/SearchScreen.kt`: se borran el indicador `keyboardShown` (`rememberSaveable`), el `LaunchedEffect(Unit)` que pide el foco y muestra el teclado, y su comentario. Se borran los imports que queden sin uso (previsiblemente `rememberSaveable`, `mutableStateOf` y `setValue`; `LaunchedEffect`, `remember`, `getValue`, `FocusRequester` y `LocalSoftwareKeyboardController` siguen en uso). Se mantienen `focusRequester`, `onClear` (foco y teclado), `hideKeyboard` (al buscar y al desplazar) y `scrollToTopRequest`. Ningún otro fichero: ni `AppNavigation`, ni `SearchInputBar`, ni el manifiesto | El campo no pide el foco al abrir la app, al cambiar de pestaña, al volver de la ficha ni tras el cierre del proceso. El estado del teclado y el `rememberSaveable` que ya no se usan desaparecen sin dejar código muerto (ni variables, ni imports, ni comentarios que citen el comportamiento anterior). La X de borrar y tocar el campo siguen abriendo el teclado; buscar y desplazar lo siguen ocultando. Sin `ComposeUiFlags` ni `windowSoftInputMode`. `./gradlew` compila, los tests unitarios pasan y `./gradlew lint` sin errores ni avisos | Ninguno (UI; no hay tests del indicador que borrar). Comprobación manual del usuario en el dispositivo (tabla debajo) |

Comprobación manual del paso K1 (la anota el usuario en la revisión):

| # | Acción | Resultado esperado |
|---|--------|--------------------|
| 1 | Cerrar la app del todo y abrirla | Pestaña Búsqueda con la barra inferior visible; el campo sin cursor y sin teclado; tocar Favoritos funciona al primer toque |
| 2 | Tocar el campo, escribir y buscar | El teclado se abre al tocar y se oculta al buscar; con texto, la X vacía el campo y vuelve a abrir el teclado |
| 3 | Ir a Favoritos y volver con la barra; abrir una ficha y volver | Sin teclado en ningún caso; texto, lista y posición conservados |
| 4 | Con texto escrito, dejar la app en segundo plano y forzar su cierre (por ejemplo, "No conservar actividades" en las opciones de desarrollador) y volver | Estado inicial con el texto escrito, sin foco y sin teclado |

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
- 2026-12-09, bloque de favoritos (Proposed, pendiente de aprobación del usuario): el
  architect redacta las secciones 5b (ficha con favorito y `NotFound`), 5c (pantalla de
  Favoritos) y 7.3 (pasos F1 a F11), y la fila `NotFound` de la sección 3, a partir del
  diseño aprobado ("Confirmo la recomendada, apruebo el diseño") y de ADR-033 a 035;
  F11 depende de ADR-036 (Proposed). `DetailUIState` deja de ser sellado en la raíz para
  llevar `isFavorite` junto a la carga. Pendiente del usuario: `loadedBook` (5b.5).
  Decisiones Minor del architect: escrituras de la ficha con `NonCancellable`;
  agrupación de signaturas iguales en el orden de primera aparición; `NotFound` →
  `ServiceUnavailable` en el mapper común; iconos dentro de los pasos que los usan; la
  navegación con pestañas como último paso del bloque.
- 2026-12-09: el usuario acepta las tres recomendaciones ("Recomendaciones, pásaselo al
  architect"): ADR-036 Accepted (A + P2), `loadedBook` como campo privado (5b.5) y
  secciones 3, 5b, 5c y 7.3 aprobadas tal cual. Mismo día, tarjeta B3 aprobada en el
  diseño ("Apruebo B3, actualiza el spec. No va a haber ejemplares con el mismo título.
  Actualiza tú las specs"): `FavoriteUIModel` pierde `firstAuthor`, `hasMoreAuthors` y
  `year`; 5c.7 recoge las dos líneas por ejemplar. Los pasos F1 a F11 no cambian de
  número ni de orden; F5 y F7 se ajustan a B3. Pendiente del usuario: si `FavoriteModel`
  sigue guardando autores y año.
- 2026-12-09: `FavoriteModel` sigue guardando autores y año (opción A); palabras del
  usuario: "A, y haz tú el commit de los documentos". Sin ADR ni cambios de contrato; F1
  desbloqueado. No queda ninguna decisión pendiente en el bloque.
- 2026-12-10, revisión de F6: `Flow` en la API pública de `:domain` llegaba a
  `:presentation` solo por transitividad de AndroidX (1.9.0). Palabras del usuario:
  "Opción B, es la que recomiendas, no?". Se añade la tarea F6b (corrutinas como `api` en
  `:domain`), entre F6 y F7. Sin cambios en modelos ni en el resto de pasos.
- 2026-12-10: 5c.7 recoge que el título de la tarjeta se limita a 2 líneas con elipsis a
  cualquier tamaño de fuente (decisión del usuario, opción A; ya en el diseño). El código
  de F7 ya lo cumple.
- 2026-12-10, reordenar favoritos (Proposed, pendiente del usuario): a partir del diseño
  aprobado ("Apruebo el diseño de reordenar, pásaselo al designer"), el architect
  propone:
  - ADR-037: `addedOrder` como clave de posición, sin migración, y
    `reorderFavorites(orderedIds)`;
  - ADR-038: arrastre con código propio sobre Foundation, sin librería;
  - ADR-039: orden provisional en la pantalla, fuera del `UIState`.

  Se añaden el evento `Reorder` (5c.2), su fila en 5c.6, la sección 5c.8 y el bloque
  7.4 (R1 a R5). Decisiones Minor del architect:
  - animación de colocación solo durante el arrastre;
  - los toques en todas las tarjetas se ignoran durante el arrastre;
  - háptico también al soltar en el hueco original;
  - hápticos `LongPress` y `GestureEnd`;
  - el movimiento reducido se lee al empezar cada arrastre.
- 2026-12-10: ADR-037, ADR-038 y ADR-039 Accepted. Palabras del usuario, transmitidas
  literalmente por la sesión principal: "Recomendaciones" y, para la rama, "Apila el
  bloque sobre feature/favorites". Quitadas las marcas Proposed de 5c.2, 5c.6, 5c.8 y
  7.4. El usuario no contestó las cuatro preguntas al designer, así que quedan como
  decisiones Minor del architect que no cambian el diseño aprobado:
  - se ignoran los toques en todas las tarjetas durante un arrastre (regla 11);
  - tocar una pestaña con un segundo dedo cancela el arrastre sin guardar y no cambia la
    navegación (regla 7);
  - sombra de 6 dp y autodesplazamiento máximo de unos 10 dp por fotograma;
  - háptico también al soltar en el hueco original (regla 6).

  No queda ninguna decisión pendiente en el bloque.
- 2026-12-10, revisión de R5 (commit `a4ea622`): la fila R5 de 7.4 hablaba de toques
  ignorados "durante el arrastre y `pendingOrder`" y la regla 11 de 5c.8 solo del
  arrastre. Decisión Important del usuario, transmitida literalmente por la sesión
  principal: "Las decisiones important aprueba lo recomendado..". Cambios, sin ADR nuevo
  (es detalle de pantalla dentro de ADR-039; ninguna firma ni contrato cambia):
  - regla 11: los toques de todas las tarjetas se ignoran durante el arrastre, durante
    la bajada al soltar y mientras exista `pendingOrder`;
  - regla 2: no se inicia un segundo arrastre mientras exista `pendingOrder` (ya lo hace
    R5);
  - regla 8: la reconciliación se evalúa también al fijar `pendingOrder`, no solo cuando
    cambia la lista del `UIState`;
  - fila R5 de 7.4 alineada con las tres reglas.

  Para el developer: tarea nueva sobre R5 (ignorar los toques mientras exista
  `pendingOrder` y comprobar la regla 8 al fijarlo).
- 2026-12-10, tarjeta híbrida de Favoritos (Proposed, pendiente del usuario). Diseño
  aprobado; palabras del usuario, transmitidas literalmente por la sesión principal:
  "Recomendadas las tres, apruebo el diseño". Antes había dicho: "1. Sólo las de varios
  ejemplares. 2. Una cualquiera, da igual. 3. No". La petición original: "Busco por
  "mortadelo" y añado a favoritos "Mortadelo / [Francisco Ibañez]"... Como esa obra es una
  colección de muchos títulos, en la pantalla de favoritos me aparecen muchas signaturas.
  No quiero ver todas las signaturas, queda mal." y "Quiero que sólo aparezca una
  signatura. Además no tiene sentido el botón de comprobar disponibilidad, ya que no lo
  comprueba individualmente para cada signatura."

  El architect propone ADR-040 (Proposed, Option A). Sustituye en parte a ADR-033: la
  comprobación por elemento pasa a existir solo en las tarjetas de un bloque, y el
  resultado también se descarta al pasar a varios bloques. Añade la sección 5c.9 y el
  bloque 7.5 (U1 y U2, rama propuesta `feature/favorites-copies`, apilada sobre
  `feature/favorites-reorder`).

  Decisiones Minor del architect:
  - la clase y M se calculan en el mapper, sin tocar `:domain` ni `:data`;
  - `CheckFinished` solo se aplica en `Checking`;
  - las comprobaciones ignoradas no se cancelan;
  - los nombres `FavoriteCopiesUIModel`, `SingleBlock` y `MultipleBlocks`;
  - plurales de Android con `one` y `other`.

  Orden de los ejemplares guardados: es estable en la app (columna `position`, verificado)
  y entre cargas depende del orden de Koha 18.11 (verificado en el código de la
  comunidad, no en la instancia). No hace falta ninguna decisión, porque el usuario dijo
  que la signatura da igual.
- 2026-12-10: ADR-040 Accepted con la opción A, y rama `feature/favorites-copies` apilada
  sobre `feature/favorites-reorder`. Palabras del usuario, transmitidas literalmente por
  la sesión principal: "Recomendadas las dos".
  - La sección 5c.9 se integra en 5c.1 (modelo), 5c.4 (mapper, ejemplos y orden
    guardado), 5c.5 (reducer, cambio de clase y comprobación que descubre más bloques),
    5c.6, 5c.7 (tarjeta de varios bloques, textos e icono) y 5c.8 (reglas 1, 3 y 11, y
    "Aspecto"), y se retira.
  - El bloque 7.5 pasa a Vigente, con criterios y tests explícitos del caso "la
    comprobación descubre más bloques" en U1 y U2 y en la comprobación manual 6.
  - Sin decisiones pendientes: U1 puede empezar.
- 2026-12-10, fallo de escritura de `Reorder` con `pendingOrder` pendiente: se preguntó si
  limpiarlo por fallo o por tiempo. Palabras del usuario, transmitidas literalmente por
  la sesión principal: "No hagas nada con el fallo de escritura". La regla 8 de 5c.8
  recoge que no se gestiona: el fallo se propaga como excepción inesperada y cierra la
  app. Sin otros cambios.
- 2026-12-11, teclado de Búsqueda sin foco inicial. Diseño aprobado; palabras del usuario,
  transmitidas literalmente por la sesión principal: "Cuando abro la app, el input field
  del buscador tiene el foco, así que se abre directamente el teclado. No quiero que haga
  eso, porque si quiero abrir la app e ir a favoritos, tengo que cerrar primero el teclado
  y es un paso innecesario. Quiero que los cambios se hagan directamente en main."
  - Fila F11 de 7.3: el indicador `rememberSaveable` del teclado queda marcado como
    retirado en K1; `scrollToTopRequest` se mantiene.
  - Comprobación manual de F11: fila 1 pasa a "sin foco en el campo y sin teclado; tocar
    el campo abre el teclado"; fila 2 sin cambios; fila 9 aclara que el teclado se abre
    tocando el campo.
  - Sección 7.6 nueva: paso K1, un commit directamente en `main` (excepción a "una rama
    por bloque" pedida por el usuario), con lo que hay hoy en el código, los criterios de
    aceptación y una comprobación manual de 4 filas.
  - Decisiones Minor del designer, sin cambio de código: la X de borrar sigue devolviendo
    el foco con el teclado; buscar lo sigue ocultando.
  - Sin cambios de `UIState`, `UIEvent`, contratos ni dependencias. La decisión de ADR-036
    no cambia; su línea de costes que cita el indicador queda desfasada. Pendiente del
    usuario si se registra en un ADR nuevo (`open-questions.md`, 2026-12-11); no bloquea
    K1.
- 2026-12-11: decidido. Palabras del usuario, transmitidas literalmente por la sesión
  principal: "Recomendadas las dos". Sin ADR nuevo: el cambio queda como decisión del
  usuario y ADR-036 no se toca. K1 se hace directamente en `main`, sin rama; se pasa al
  developer la petición literal del usuario; el commit queda en `main` local y la subida la
  hace el usuario. Sin decisiones pendientes: K1 puede empezar.

## Fuentes

| Fuente | Dato verificado | Fecha de consulta |
|--------|-----------------|-------------------|
| https://developer.android.com/develop/ui/compose/text/user-input | Desde Compose 1.13, `BasicTextField` basado en valor y `TextField` de Material 2 obsoletos en favor de `TextFieldState`; `rememberTextFieldState()` guarda y restaura el texto; se anima a guardar `TextFieldState` en ViewModels | 2026-12-07 |
| https://developer.android.com/kotlin/coroutines/test | Con `Dispatchers.Main` sustituido por un `TestDispatcher`, `runTest` comparte su planificador y `advanceTimeBy` avanza el tiempo virtual | 2026-12-07 |
| https://developer.android.com/develop/ui/compose/text/user-interactions | El texto no es seleccionable por defecto; `SelectionContainer` lo habilita y `DisableSelection` excluye partes | 2026-12-07 |
| https://developer.android.com/reference/kotlin/androidx/compose/foundation/text/selection/SelectionContainer.composable | Comportamiento indefinido con listas perezosas dentro de `SelectionContainer` para elementos no compuestos | 2026-12-07 |
| https://slack-chats.kotlinlang.org/t/12904057 y https://slack-chats.kotlinlang.org/t/496510 (comunidad, no oficial) | Dagger no admite inyectar clases `value` | 2026-12-07 |
| Código de `material3` en androidx-main (`Ripple.kt`, `tokens/StateLayerTokens.kt`, `IconButton.kt`; android.googlesource.com) | El ripple sin color propio usa `LocalContentColor`; opacidad de pulsado `StateLayerTokens.PressedOpacity = 0.1f`; `FilledIconButton` pasa `colors.contentColor(enabled)` a su `Surface`. No verificado en el código: que `Surface` publique ese color en `LocalContentColor` y use `ripple()` (comportamiento conocido de Material 3, supuesto); se comprueba en el dispositivo (paso 12 de 7.1, prueba 3). Rama `androidx-main`, no la etiqueta exacta del BOM `2026.12.00` | 2026-12-09 |
| https://raw.githubusercontent.com/google/material-design-icons/master/src/action/favorite/materialicons/24px.svg, `action/favorite_border`, `action/help_outline`, `action/info` y `navigation/refresh` (mismo patrón de ruta) | Trazados de los cinco iconos nuevos de F7; ninguno usa comandos de arco (`A`/`a`) | 2026-12-09 |
| https://gitlab.e.foundation/e/os/android_frameworks_base/-/commit/6f6a513b4d896394d938753587f52ca88cf88680 (réplica de AOSP de un tercero, no oficial) | `View#announceForAccessibility` y `TYPE_ANNOUNCEMENT` marcados como obsoletos; alternativa: regiones activas. Versión de Android no verificada | 2026-12-09 |
| https://developer.android.com/guide/navigation/navigation-3/recipes/multiple-backstacks | El estado de la pestaña inactiva se conserva (sección 5c.6, con ADR-036) | 2026-12-09 |
| Código de `material3` en androidx-main (`IconButton.kt` / `IconButtonDefaults`, `ColorScheme.kt`, `ContentColor.kt`, `Scaffold.kt`; android.googlesource.com) | `filledIconButtonColors(containerColor = Color.Unspecified, contentColor = contentColorFor(containerColor), ...)` aplicado con `copy` sobre los colores por defecto; `ColorScheme.contentColorFor` devuelve `Color.Unspecified` si el fondo no es un rol y el `contentColorFor` componible lo sustituye por `LocalContentColor.current`; `LocalContentColor` vale `Color.Black` por defecto; `Scaffold` usa `background` y `contentColorFor(background)` en su `Surface`. Rama `androidx-main`, no la etiqueta exacta del BOM `2026.12.00` (supuesto: mismo comportamiento) | 2026-12-09 |
| https://raw.githubusercontent.com/androidx/androidx/androidx-main/compose/ui/ui/src/commonMain/kotlin/androidx/compose/ui/ComposeUiFlags.kt y https://developer.android.com/reference/kotlin/androidx/compose/ui/ComposeUiFlags | `isInitialFocusOnFocusableAvailable` (añadido en Compose UI 1.10.0): "Enable initial focus when a focusable is added to a screen with no focusable content", `= false` por defecto; `isFocusRestorationEnabled` depende de él y también vale `false` (sección 7.6). Rama `androidx-main`, no la etiqueta exacta del BOM `2026.12.00` | 2026-12-11 |
| https://gitlab.e.foundation/e/os/android_frameworks_base/-/commit/bdc66cb5a0ef513f4306edf9156cc978b08e06e4 y commits relacionados (réplica de AOSP de un tercero, no oficial) | Con `targetSdk` >= 28 (`sAlwaysAssignFocus = mTargetSdkVersion < P`), en modo táctil ninguna vista recibe el foco inicial al arrancar la actividad (sección 7.6). No se ha leído la página oficial de cambios de Android 9 | 2026-12-11 |
