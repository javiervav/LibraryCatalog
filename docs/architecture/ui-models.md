# Modelos de UI: UIState, UIEvent, Mutation y UIModel por pantalla

Derived from: [ADR-003](adr/ADR-003-modulos-y-capas.md), [ADR-004](adr/ADR-004-gestion-de-estado-ui-mvi.md), [ADR-007](adr/ADR-007-politica-de-red.md), [ADR-008](adr/ADR-008-inyeccion-de-dependencias.md), [ADR-011](adr/ADR-011-modelo-de-errores.md), [ADR-012](adr/ADR-012-librerias-de-tests-unitarios.md), [ADR-014](adr/ADR-014-paginacion-de-resultados.md), [ADR-015](adr/ADR-015-libreria-de-navegacion.md), [ADR-021](adr/ADR-021-implementacion-por-pasos.md), [ADR-022](adr/ADR-022-modelos-de-ui-propios.md), [ADR-023](adr/ADR-023-timeouts-por-defecto.md), [ADR-024](adr/ADR-024-texto-de-busqueda-en-la-ui.md), [ADR-025](adr/ADR-025-estado-tras-cierre-del-proceso.md), [ADR-026](adr/ADR-026-revision-por-bloques.md), [ADR-030](adr/ADR-030-busqueda-con-un-unico-resultado.md) (solo sección 7), [ADR-032](adr/ADR-032-busqueda-por-palabra-clave.md) (solo sección 7.1, pasos 10 y 11); [ADR-033](adr/ADR-033-datos-de-favoritos-y-peticiones.md), [ADR-034](adr/ADR-034-persistencia-local-room-3.md) y [ADR-035](adr/ADR-035-fuente-unica-de-verdad-de-favoritos.md) (secciones 3, 5b, 5c y 7.3); [ADR-036](adr/ADR-036-navegacion-con-pestanas.md) (solo 7.3, paso F11); [ADR-037](adr/ADR-037-orden-manual-de-favoritos.md), [ADR-038](adr/ADR-038-arrastre-para-reordenar.md) y [ADR-039](adr/ADR-039-orden-provisional-en-la-pantalla.md) (solo las partes de reordenar de 5c.2 y 5c.6, la sección 5c.8 y la 7.4); [ADR-040](adr/ADR-040-comprobacion-solo-en-favoritos-de-un-bloque.md) (tarjeta de un bloque y de varios bloques en 5c.1 y 5c.4 a 5c.8, y la sección 7.5); [ADR-041](adr/ADR-041-almacenamiento-de-tarjetas-de-socio.md) a [ADR-045](adr/ADR-045-barra-inferior-propia.md) (secciones 5d, 5e y 7.7); [ADR-046](adr/ADR-046-portadas-en-lista-y-ficha.md), [ADR-047](adr/ADR-047-libreria-de-imagenes-para-portadas.md) y [ADR-048](adr/ADR-048-politica-de-red-de-las-portadas.md) y [ADR-049](adr/ADR-049-artefacto-coil-en-app.md), Accepted (secciones 5f y 7.8, vigentes desde el diseño Approved del 2026-12-17, [portadas.md](../design/screens/portadas.md)); [ADR-050](adr/ADR-050-isbn-de-la-obra-para-la-portada.md), Accepted (solo 7.8.1, paso C9); [ADR-051](adr/ADR-051-portada-local-de-la-rede-por-biblionumber.md), Accepted el 2026-12-17 (5f.5 y pasos C10 a C13 de 7.8.1; diseño Approved mantenido para las imágenes de la Rede, decisión del usuario del 2026-12-17), [ADR-052](adr/ADR-052-abebooks-como-respaldo-de-cegal.md), Accepted el 2026-12-21 (paso C14 de 7.8.2, solo `:data`); [ADR-053](adr/ADR-053-limpiar-gif-de-cegal-antes-de-decodificar.md), Accepted el 2026-12-22 (paso C15 de 7.8.3, solo `:data`); [ADR-054](adr/ADR-054-portadas-en-favoritos-clave-guardada.md), **Accepted** el 2026-12-22 con la opción A, puntos 3 y 5 incluidos (5c.10 y 7.9, pasos P1 a P3 **LISTOS**); [ADR-055](adr/ADR-055-portada-ampliada-en-la-ficha.md), **Accepted** el 2026-12-23 con las dos recomendaciones (5g y 7.10; Z1 **LISTO**, Z2 tras Z1 aprobado); [ADR-056](adr/ADR-056-modo-mover-para-reordenar-favoritos.md), **Accepted** el 2026-12-24 (5c.11 y 7.11 vigentes, O1 listo; 5c.8 sustituida, rige hasta O2); [ADR-057](adr/ADR-057-titulo-corto-en-favoritos.md), **Accepted** el 2026-12-28 (5c.12 y 7.12, paso T1 **LISTO**); [ADR-058](adr/ADR-058-quitar-favoritos-solo-desde-la-ficha.md) y [ADR-059](adr/ADR-059-tamano-de-portada-en-favoritos.md), **Accepted** el 2026-12-28 (5c.13 y 7.13, pasos T5 y T6 **LISTOS**); [ADR-060](adr/ADR-060-fuente-de-novedades-de-comic.md) a [ADR-064](adr/ADR-064-portada-y-etiqueta-en-novedades.md), **Accepted** el 2026-12-29 (5h y 7.14); [ADR-065](adr/ADR-065-portadas-2-3-ajustadas-a-la-imagen.md), **Accepted** el 2026-12-29 (5f.6); [ADR-066](adr/ADR-066-obras-de-un-autor.md), [ADR-067](adr/ADR-067-navegacion-a-las-obras-de-un-autor.md) y [ADR-068](adr/ADR-068-lista-de-autor-con-la-obra-de-origen.md), **Accepted** el 2026-12-29 (5i y 7.16, pasos W1 a W7 **LISTOS**); [ADR-074](adr/ADR-074-ficha-solo-con-ejemplares-de-la-biblioteca.md), **Accepted** el 2026-12-30 (7.19, paso Y1 **LISTO**); [ADR-075](adr/ADR-075-tematicas-en-la-ficha.md), **Accepted** el 2026-12-30 (5l y 7.20, pasos G1 a G3 **LISTOS**)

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
> **Tarjeta de socio (secciones 5d, 5e y 7.7): Vigente (2026-12-11).** ADR-041 a ADR-045
> Accepted; palabras del usuario: "Recomendadas." Los tres huecos de diseño de "Nueva
> tarjeta" y del estado 5 se resuelven con las propuestas del architect como decisiones
> Minor del designer, a confirmar en la revisión del bloque (5e.6 y 7.7). **Implementado
> (M1 a M14) y probado por el usuario en dispositivo el 2026-12-11** ("está todo
> perfecto"); con ello quedan aceptadas esas decisiones Minor (7.7, "Estado del bloque").
>
> **Portadas (sección 5f y bloque 7.8): Vigente (2026-12-17).** ADR-046, ADR-047 (Coil
> 3.6.3) y ADR-048 (caché en disco de 20 MB) Accepted; diseño
> [portadas.md](../design/screens/portadas.md) **Approved** el 2026-12-17 (palabras del
> usuario: "Recomendadas las tres, apruebo el diseño"). Pasos C1 a C8 **LISTOS para el
> developer**, en orden, en la rama `feature/covers` (sección 7.8). Ampliación en 7.8.1: C9
> (ADR-050) hecho; C10 a C12 (ADR-051, Accepted el 2026-12-17) **LISTOS**, sin cambio visible;
> C13 (5f.5) **LISTO** tras C12: el usuario mantiene el diseño Approved para las imágenes de la
> Rede ("Sí, commitea la documentación y mantén el diseño", 2026-12-17).
>
> **Portada ampliada en la ficha (sección 5g y bloque 7.10): Vigente (2026-12-23).**
> Diseño [portada-ampliada.md](../design/screens/portada-ampliada.md) aprobado por el usuario
> ("Apruebo el diseño con las tres recomendaciones"); ADR-055 **Accepted** ("Acepto ADR-055 con las
> dos recomendaciones"): capa dentro de `DetailScreen` cerrada con `BackHandler` y la imagen de la
> misma petición que la ficha, desde la caché en memoria. Z1 **LISTO para el developer**; Z2, tras
> Z1 aprobado por el reviewer.
>
> **Reordenar con el modo "Mover" (sección 5c.11 y bloque 7.11): Vigente (2026-12-24).**
> Diseño M1 aprobado por el usuario ("Apruebo M1 con las otras dos recomendaciones"); ADR-056
> **Accepted** ("Acepto ADR-056 con las tres recomendaciones"): modo en la pantalla con un solo
> `Reorder` al salir, arrastre retirado entero, y las excepciones acotadas de `onMoveModeChange` y
> del temporizador de repetición. O1 **LISTO para el developer** (rama `feature/favorites-move-mode`);
> O2 tras O1 aprobado, O3 tras O2 aprobado. El arrastre (5c.8 y 7.4) sigue en el código hasta O2.
>
> **Lista compacta de Favoritos (5c.12, 5c.13, 7.12 y 7.13): 2026-12-28.** Diseño Approved ("1. A
> 2. Apruebo."). T1 a T6 vigentes y listos en orden (ADR-057, ADR-058 y ADR-059 Accepted). Rama `feature/favorites-compact-list`.
>
> **Teclado de Búsqueda sin foco inicial (sección 7.6, paso K1): Vigente (2026-12-11).**
> Cambio de diseño aprobado por el usuario; K1 se hace directamente en `main` por petición
> expresa suya (sección 8, entrada del 2026-12-11).
>
> **Novedades de cómic (sección 5h y bloque 7.14): Vigente (2026-12-29).** ADR-060 a ADR-064
> Accepted; N1 a N10 listos en orden (rama `feature/comic-news`).
>
> **Borrar (X) vuelve al estado inicial (4.1 a 4.6 y 7.15, paso S1): Vigente (2026-12-29).**
> Petición del usuario, sin ADR nuevo. S1 **LISTO para el developer** (rama `feature/search-clear`).
>
> **Más de este autor (sección 5i y bloque 7.16): Vigente (2026-12-29).** Diseño Approved;
> [ADR-066](adr/ADR-066-obras-de-un-autor.md), [ADR-067](adr/ADR-067-navegacion-a-las-obras-de-un-autor.md) y
> [ADR-068](adr/ADR-068-lista-de-autor-con-la-obra-de-origen.md) Accepted. W1 a W7 **LISTOS**, en orden
> (rama `feature/more-by-author`). Ordenar por año (5i.7, paso W8): vigente, W8 **LISTO**
> ([ADR-069](adr/ADR-069-orden-por-ano-de-las-obras-de-un-autor.md) Accepted).
>
> **Explorar (sección 5k y bloque 7.18): vigente (2026-12-30).** Deriva de ADR-071, ADR-072 y ADR-073,
> Accepted. Diseño Approved. E1 a E5 **LISTOS**, en orden (rama `feature/explore`).
>
> **Temáticas en la ficha (sección 5l y bloque 7.20): vigente (2026-12-30).** Diseño Approved; ADR-075
> Accepted. G1 a G3 **LISTOS**, en orden (rama `feature/detail-themes`).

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
  - "Borrar (X)" llama a `clearText()` en la UI y envía `ClearSearch`, que devuelve la
    pantalla a `Initial` (petición del usuario, 2026-12-29; paso S1, 7.15). El texto sigue
    solo en la UI: el evento no lo lleva (ADR-024). Vaciar el campo con el teclado no envía
    nada y conserva los resultados.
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
    /** Clear button (X) of the field: back to the initial state. The UI clears the text (ADR-024). */
    data object ClearSearch : SearchUIEvent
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
    data object SearchCleared : SearchMutation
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
| `SearchCleared` | Cualquiera | `Initial` |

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
    Loading --> Initial: ClearSearch
    Results --> Initial: ClearSearch
    Empty --> Initial: ClearSearch
    Error --> Initial: ClearSearch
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
| `ClearSearch` | Siempre | Cancela el `Job` en curso (búsqueda o página) y aplica `SearchCleared`; sin peticiones |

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

**Desde T2** (2026-12-28), la fila "5, 6. Errores" cambia: corazón relleno si `isFavorite == true`. Rige
la tabla de 5c.13, también para la fila `RemoveFavorite` de 5b.5.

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
  código de la comunidad, no en la instancia, que usa una plantilla propia. **Corrección
  (2026-12-30):** en la Rede el orden es por fecha de alta, la más reciente primero, en
  páginas de 25 (`koha-opac.md`, sección 5). Un ejemplar nuevo puede cambiar el primero.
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
- Recuento "N favoritos" / "1 favorito" con `pluralStringResource`. Desde el 2026-12-29 le sigue la
  línea de ayuda de 5c.13.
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

> **Sustituida por 5c.11 (ADR-056 Accepted, 2026-12-24; ADR-038 Superseded by ADR-056).** Describe el
> código solo hasta O2, que retira el arrastre. Desde entonces queda como registro, salvo las reglas
> que 5c.11 reutiliza (8 y 11(c), `arrangedBy`, `tapsEnabled` y `pendingOrderReached`).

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

### 5c.10 Portada en la tarjeta de favorito ([ADR-054](adr/ADR-054-portadas-en-favoritos-clave-guardada.md)) — **vigente** (2026-12-22; paso P3 **LISTO** tras P2)

> **Vigente.** Se basa en dos aprobaciones:
> - ADR-054 Accepted con la opción A: "Acepto ADR-054 con la opción A"; su punto 5 (peticiones desde
>   Favoritos con la regla de la lista) se aceptó con "Acepto tus recomendaciones para las dos";
> - el diseño [favoritos-portadas.md](../design/screens/favoritos-portadas.md), Approved con la
>   alternativa A ("Apruebo el diseño A") e integrado en `favoritos.md`.
>
> La decisión 2 del diseño (sin conexión) queda en "relleno propio" con ADR-054. Es lo que el diseño
> ya aplicaba mientras tanto; el designer solo tiene que cerrarla en su documento. Contratos:
> `contracts.md`, 3b.1 y 4b.1.

```kotlin
// favorites/FavoritesUIState.kt — FavoriteUIModel gains the cover key (step P3)
data class FavoriteUIModel(
    val id: String,
    val title: String,
    val copies: FavoriteCopiesUIModel,
    val coverIsbn: String?,      // copied from FavoriteModel; null = no key
    val localCoverId: String?,   // copied from FavoriteModel; non-null only if coverIsbn is null
)
```

- **Mapper (`FavoriteModel.toUIModel`)** copia `coverIsbn` y `localCoverId` tal cual, sin aplicar
  reglas (las aplica `:data`, 4b.1).
- **Sin `UIEvent`, `Mutation` ni cambios de reducer:** la carga de la portada es estado de elemento de
  UI dentro de `CoverImage` (5f.1). Un cambio de clave llega como un `FavoritesLoaded` más. El reducer
  ya conserva el `check` por id en cada emisión (5c.5), y la tarjeta solo cambia su `coverIsbn` o
  `localCoverId`.
- **Tarjeta (diseño A, `favoritos-portadas.md`, 3.1)**, las dos clases:
  1. **Bloque superior:** `Row` alineado arriba con `CoverImage(coverIsbn = …, localCoverId = …,
     size = CoverSize.LIST)`, separación `CoverDefaults.ListGap` y, con `weight(1f)`, la columna de
     cabecera (título de 2 líneas y corazón) y el bloque de ejemplares de hoy; en `MultipleBlocks`,
     también la línea "y {M} ejemplares más".
  2. **Debajo, a todo el ancho del relleno:** la línea de disponibilidad con su icono (`SingleBlock`)
     o el pie "Ver disponibilidad en la ficha" (`MultipleBlocks`).
  3. Sin altura fija ni `heightIn`: el bloque superior mide lo que sea mayor, 96 dp o el texto. La
     caja nunca se encoge.

  Textos, colores, foco, lectura hablada y relleno de 16 dp, sin cambios. Medidas solo en
  `CoverDefaults`; no se añade ninguna.
- **Toque y reordenar:** la caja no tiene `clickable`, `indication` ni `pointerInput` propios y
  lleva `clearAndSetSemantics { }` (5f.2). Por eso el toque y la pulsación larga llegan a la capa del
  cuerpo de la tarjeta, donde está hoy el `pointerInput` del arrastre (`FavoritesScreen.kt`; 5c.8,
  regla 3):
  - tocar la portada abre la ficha;
  - la pulsación larga inicia el reordenado;
  - la portada viaja con la tarjeta levantada;
  - el hueco discontinuo, que se dibuja detrás, no la lleva.

  Sin cambios en 5c.8.
- **Esqueleto de la pantalla (`favorites/FavoritesSkeleton.kt`, estado 2):** cada tarjeta fantasma
  gana, a la izquierda del bloque superior, un `SkeletonBlock` de `ListWidth` × `ListHeight` con
  `CornerRadius` y separación `ListGap`, como el esqueleto de la lista (5f.3). Usa el mismo
  `progress` y el mismo brillo.
- **Estado 5 del diseño (la clave llega después), único cambio en `common/CoverImage.kt`:**
  - **Disparador:** una instancia de `CoverImage` que se compuso por primera vez **sin clave**
    (`coverImageKeyFor(...) == null`) y después recibe una. Se recuerda con `remember` en la propia
    instancia; en una `LazyColumn` con `key = id` dura mientras la tarjeta esté en la lista.
  - Mientras está en `Loading`, muestra el **relleno propio** en lugar del esqueleto.
  - Con `Success`, fundido de `FADE_MILLIS` del relleno a la imagen, si las animaciones están
    activas. Sin la excepción de la caché de memoria: hay un cambio visible del relleno a la imagen.
  - Con `Error`, el relleno se queda, sin cambio.
  - En cualquier otro caso (la clave ya estaba al componerse), 5f.2 tal cual.
  - **Regla pura con test**, por ejemplo `coverLoadingAppearance(startedWithoutKey: Boolean)` y su
    fundido. Nombres Minor.
  - Lista y ficha no cambian: sus claves no pasan de nulas a no nulas en pantalla.
- **De dónde sale la imagen (ADR-054, hechos 1 y 2):**
  - **Misma clave:** la `CoverImageKey` del favorito es la de su ficha, así que la memoria de Coil
    acierta con la ficha (90 × 120 dp, mayor; `Precision.INEXACT`) y con la lista cuando la fila
    tiene la misma clave (72 × 96 dp, mismo tamaño).
  - **En memoria (misma ejecución):** imagen desde el primer fotograma, sin esqueleto ni fundido
    (estado 1 del diseño).
  - **Solo en disco:** esqueleto un instante y fundido (estado 2).
  - **Sin red ni caché:** relleno tras el fallo (estado 3).
  - **Sin clave:** relleno al instante (estado 4).
- **Cuándo se pide (ADR-054, punto 5):** solo las tarjetas compuestas; al salir de la composición,
  Coil cancela la petición. Ninguna petición al abrir el ViewModel.

### 5c.11 Reordenar con el modo "Mover" ([ADR-056](adr/ADR-056-modo-mover-para-reordenar-favoritos.md)) — **vigente** (ADR-056 Accepted, 2026-12-24)

> **Vigente.** ADR-056 Accepted ("Acepto ADR-056 con las tres recomendaciones"). Esta sección
> sustituye a 5c.8, que describe el código solo hasta O2 y luego queda como registro. Diseño: [favoritos-orden.md](../design/screens/favoritos-orden.md),
> secciones 1 a 3, variante M1, Approved el 2026-12-24 ("Apruebo M1 con las otras dos
> recomendaciones": sin selector automático; atrás = "Listo" y la X cancela). Ya está integrado en
> [favoritos.md](../design/screens/favoritos.md), sección 12. Lo escrito abajo aplica las opciones
> aceptadas de ADR-056 (1A, 2A, 3 A1 + B1).

**Qué no cambia:**
- `FavoritesUIState`, `FavoriteUIModel`, `FavoritesMutation`, el reducer y el ViewModel (la fila
  `Reorder` de 5c.6);
- `arrangedBy`, `ReorderFavoritesUseCase` y todo `:domain` y `:data`;
- `contracts.md`.

El modo es estado de elemento de UI, como lo era el arrastre (ADR-039). Solo cambia el KDoc del
evento:

```kotlin
sealed interface FavoritesUIEvent {
    // CheckAvailability and Remove unchanged.
    /**
     * ADR-056: full list as shown, top first. Sent once when the move mode ends with "Listo" or
     * back and the order changed, or once per TalkBack move action. Never on "Cancelar" (X).
     */
    data class Reorder(val orderedIds: List<String>) : FavoritesUIEvent
}
```

**Funciones puras** (paquete `favorites`, `internal`, con tests; fichero a criterio del developer):

```kotlin
/** One step of the move mode or of a TalkBack action (design M1). */
internal enum class MoveStep { TOP, UP, DOWN, BOTTOM }

/**
 * [this] with [id] moved [delta] positions (negative = up), clamped to the list.
 * Unchanged if [id] is missing or already at the limit.
 */
internal fun List<String>.movedBy(id: String, delta: Int): List<String>

/** [this] with [id] at [index] (clamped). Unchanged if [id] is missing or already there. */
internal fun List<String>.movedTo(id: String, index: Int): List<String>

/** TOP = movedTo(0), UP = movedBy(-1), DOWN = movedBy(+1), BOTTOM = movedTo(lastIndex). */
internal fun List<String>.moved(id: String, step: MoveStep): List<String>

/** Steps that change the order of [id] in [order]: none of TOP/UP at the top, none of DOWN/BOTTOM at the bottom. */
internal fun availableSteps(order: List<String>, id: String): Set<MoveStep>

/** Whether the move mode can start: 2 or more favorites, no pending order and no mode on. */
internal fun canEnterMoveMode(favoritesCount: Int, hasPendingOrder: Boolean, inMoveMode: Boolean): Boolean

/**
 * Hold to repeat (design M1; Minor values, tuned on the device): delay before the next repeat
 * for a button held for [heldMillis]. 400 - heldMillis before the first repeat; 333 until 1000 ms
 * held (about 3 per second); 125 afterwards (about 8 per second).
 */
internal fun nextRepeatDelayMillis(heldMillis: Long): Long

/**
 * Scroll in px that brings the marked card fully inside the viewport with [marginPx]: 0 if it
 * already is; negative = scroll up; positive = scroll down. A card taller than the viewport is
 * aligned to its top edge.
 */
internal fun keepVisibleDelta(
    itemTop: Float,
    itemBottom: Float,
    viewportStart: Float,
    viewportEnd: Float,
    marginPx: Float,
): Float

/** Whether to announce the position now: on every single step; while repeating, at most once per [intervalMillis] and once on release. */
internal fun shouldAnnounceMove(repeating: Boolean, released: Boolean, millisSinceLastAnnouncement: Long, intervalMillis: Long = 1_000): Boolean
```

Se conservan `tapsEnabled` y `pendingOrderReached` (5c.8, reglas 8 y 11). `canDrag` se sustituye por
`canEnterMoveMode`.

**Estado en la pantalla** (`FavoritesMoveState`, nombre Minor):
- `movingId: String?` y `draftOrder: List<String>?`, guardados con `rememberSaveable` y un `Saver`
  propio que solo guarda esos dos valores;
- `pendingOrder: List<String>?` en `remember`, como hoy.

Operaciones, en una clase sin Compose salvo `mutableStateOf`, con test en JVM como
`FavoritesReorderStateTest`:
- `enter(id, currentOrder)`;
- `step(step): Boolean`: devuelve si el orden cambió;
- `done(stateOrder): List<String>?`: el orden que hay que enviar, o `null`;
- `cancel()`;
- `onFavoritesChanged(favorites)`.

**Reglas:**

| # | Situación | Comportamiento |
|---|-----------|----------------|
| M1 | Qué se pinta | `state.favorites.arrangedBy(orden)`: el orden es `draftOrder` en el modo, `pendingOrder` después de salir, o el del `UIState` si no hay ninguno. Los `check` y las claves de portada salen del `UIState` por id |
| M2 | Entrada | `combinedClickable` en la capa del cuerpo: `onClick` abre la ficha y `onLongClick` entra en el modo, con `onLongClickLabel` "Mover favorito". `onLongClick = null` si `canEnterMoveMode` es falso. Al entrar, `draftOrder` = orden pintado, la tarjeta se marca y el foco va a ella. Háptico por defecto de `combinedClickable`; ninguno más. El corazón y "actualizar" quedan encima y conservan su toque (como la regla 3 de 5c.8, también en `MultipleBlocks`) |
| M3 | Durante el modo | `onMoveModeChange(true)`: se oculta la barra de navegación. La barra superior contextual sustituye al título. En **todas** las tarjetas se quitan el corazón, "actualizar" y "Quitar de favoritos", y el cuerpo no tiene `onClick` ni `onLongClick`. Una comprobación en curso sigue; su resultado llega por id. `scrollToTopRequest` se ignora |
| M4 | Un paso | Botón: `draftOrder = draftOrder.moved(movingId, step)`. Los botones cuyo paso no está en `availableSteps` se desactivan (aspecto del diseño). Cuando el paso deja la tarjeta en la primera o en la última posición, suena un háptico breve una vez (`SegmentTick`; diseño 1.4, Minor). Las vecinas animan su colocación con `animateItem(placementSpec = tween(MovePlacementMillis ≈ 100))` solo en el modo o con `pendingOrder`; fuera de eso, `null` |
| M5 | Mantener Subir o Bajar | Con el `MutableInteractionSource` del botón: mientras está pulsado, un bucle con `delay(nextRepeatDelayMillis(pulsado))` aplica el paso. Se para al soltar, al cancelarse la pulsación o cuando el paso no cambia el orden (extremo). Si hubo al menos una repetición, se ignora el `onClick` del final de esa pulsación. Sin pulsación (TalkBack, teclado), el `onClick` mueve 1. Al principio y Al final no repiten. Es la **única** excepción a "sin temporizadores en la UI" (ADR-056, 3(b)) |
| M6 | Tarjeta marcada a la vista | En el fotograma siguiente a cada paso: si la tarjeta está entre los elementos visibles, `keepVisibleDelta` con un margen de 16 dp, aplicado con `scrollBy` durante la repetición y con `animateScrollBy` tras un toque; si no está (Al principio o Al final con la lista larga), `scrollToItem(índice)`. Con "reducir animaciones" (`rememberAnimationsEnabled()`), siempre sin animación |
| M7 | "Listo" y atrás | Atrás con `BackHandler(enabled = modo activo)`, que hace lo mismo que "Listo": `done`. Si `draftOrder` es distinto del orden del `UIState`, se fija `pendingOrder = draftOrder` y se envía **un** `Reorder(draftOrder)`; si es igual, nada. Se sale del modo, `onMoveModeChange(false)`, y el foco vuelve a la tarjeta movida |
| M8 | X "Cancelar" | `cancel`: se descarta `draftOrder` sin enviar nada, vuelve el orden del `UIState`, se sale del modo y el foco vuelve a la tarjeta |
| M9 | Fin de `pendingOrder` | Como la regla 8 de 5c.8 (`pendingOrderReached`, reevaluado al fijarlo y al cambiar la lista). Mientras exista: no se entra en el modo, no hay acciones de TalkBack y se ignoran los toques de todas las tarjetas (regla 11(c) de 5c.8). Fallo de escritura: no se gestiona (decisión del usuario del 2026-12-10) |
| M10 | Cambios de la lista durante el modo | `onFavoritesChanged`: si `movingId` ya no está, quedan menos de 2 favoritos o el estado deja de ser `Content`, se sale del modo **sin guardar**. Una tarjeta que cambia de clase o de clave de portada se redibuja en su sitio |
| M11 | Rotación y cierre del proceso | El modo se conserva (`rememberSaveable`). Al volver, la regla M10 reconcilia en cuanto llega `Content`. `onMoveModeChange` vuelve a informar en cuanto la pantalla entra en la composición; el indicador de `AppNavigation` también es `rememberSaveable`, así que la barra no parpadea al rotar |
| M12 | TalkBack fuera del modo | En la capa del cuerpo, `customActions` con las acciones de `availableSteps`: "Mover al principio", "Subir", "Bajar" y "Mover al final". Cada una calcula `ordenPintado.moved(id, step)`, fija `pendingOrder` y envía un `Reorder`. No hay acciones con `pendingOrder` ni en el modo |
| M13 | Anuncio | Un nodo de región activa `Polite`, como el de quitar, recreado en cada anuncio, con "{título}, posición {n} de {m}". Se anuncia cuando `shouldAnnounceMove` lo diga: en cada toque, en cada acción de TalkBack y, durante la repetición, como mucho uno por segundo y uno al soltar. Textos hablados: Minor del developer |
| M14 | Barra de mover | En el `bottomBar` del `Scaffold` de `FavoritesScreen`: 64 dp más el inset de la barra del sistema (`NavigationBarDefaults.windowInsets`, como `AppBottomBar`), con cuatro botones e iconos `ic_vertical_align_top`, `ic_arrow_upward`, `ic_arrow_downward` e `ic_vertical_align_bottom`. Con la fuente al 200 %, las etiquetas pasan a dos líneas y la barra crece (sin altura fija) |

**Aspecto:** el del diseño aprobado (tarjeta marcada con `secondaryContainer` y contorno `primary` de
3 dp, barra superior contextual, barra inferior y botones desactivados al 38 %). Medidas y colores
solo de `favoritos.md` (sección 12), `favoritos-orden.md` (sección 1) y `visual-criteria.md`; sin
colores nuevos.

**Navegación** ([navigation.md](navigation.md), sección 7, entrada del 2026-12-24):
- `FavoritesScreen(…, onMoveModeChange: (Boolean) -> Unit = {})`;
- `TopLevelScaffold(…, showBottomBar: Boolean = true)`;
- en `AppNavigation`, `var favoritesMoveMode by rememberSaveable { mutableStateOf(false) }`,
  conectado a los dos.

Sin claves, rutas ni entradas nuevas.

**Textos nuevos** (`strings.xml` de `:presentation`; nombres Minor), del diseño aprobado:
- "Mover favorito": título del modo y etiqueta de la pulsación larga;
- "Cancelar" (descripción de la X) y "Listo";
- "Al principio", "Subir", "Bajar" y "Al final";
- las acciones "Mover al principio", "Subir", "Bajar" y "Mover al final";
- el anuncio "%1$s, posición %2$d de %3$d".

Una cadena que solo use un paso posterior entra en ese paso, para que lint no avise de recursos sin
uso.

### 5c.12 Título corto ([ADR-057](adr/ADR-057-titulo-corto-en-favoritos.md)) — **vigente** (ADR-057 Accepted, 2026-12-28; paso T1)

`FavoriteUIModel` gana `shortTitle`, sin valor por defecto. El resto del modelo no cambia.

```kotlin
// favorites/FavoritesUIState.kt
data class FavoriteUIModel(
    val id: String,
    val title: String,       // full catalogue text; used by screen readers
    val shortTitle: String,  // shortTitleOf(title); the visible title
    val copies: FavoriteCopiesUIModel,
    val coverIsbn: String?,
    val localCoverId: String?,
)

// favorites/FavoritesUIMapper.kt
/**
 * Text before the first "/" that has whitespace before it and whitespace or the end after it.
 * If there is no such slash, or nothing precedes it, returns [title] unchanged.
 */
internal fun shortTitleOf(title: String): String
// Reference: Regex("""\s/(?:\s|$)"""), first match only, result trimmed.
```

- El mapper rellena `shortTitle = shortTitleOf(title)`.
- El texto visible del título en la tarjeta usa `shortTitle`, con el mismo estilo y las mismas 2
  líneas con elipsis.
- Las descripciones y los anuncios de lectores de pantalla siguen usando `title` (Minor).
- No cambian `FavoriteModel`, Room, los parsers, la búsqueda ni la ficha.

La lista compacta (5c.13) usa el mismo `shortTitle`. La cuadrícula quedó descartada el 2026-12-28.

### 5c.13 Lista compacta y quitar desde la ficha (pasos T2 a T6)

Diseño: [favoritos-cuadricula.md](../design/screens/favoritos-cuadricula.md) y
[ficha.md](../design/screens/ficha.md), estados 5 y 6, Approved el 2026-12-28 ("1. A 2. Apruebo.").
Desde cada paso, esta sección sustituye lo que contradiga de 5b.1, 5b.5, 5b.6, 5c.2, 5c.6, 5c.7 y
5c.10. `contracts.md`, `navigation.md`, `:domain` y `:data` no cambian.

**Ficha: corazón en los errores (T2).** `DetailUIState`, `DetailUIEvent`, `DetailMutation` y el
reducer no cambian. Cambian dos reglas puras de `DetailFavorite.kt`:

```kotlin
/**
 * Content: any known flag. Error: only if it is a favorite (it can be removed, not added).
 * Loading and NotFound: never (NotFound has its own button).
 */
internal fun DetailUIState.showHeart(): Boolean

/** Guard of RemoveFavorite in the ViewModel: a favorite, in any load state except Loading. */
internal fun DetailUIState.canRemoveFavorite(): Boolean
```

| `load` | `isFavorite` | Corazón | `RemoveFavorite` | `AddFavorite` |
|--------|--------------|---------|------------------|---------------|
| `Content` | `true` / `false` / `null` | Relleno / contorno / no | Sí / no / no | No / sí / no |
| `Error` (los dos) | `true` / `false` / `null` | Relleno / **no** / no | **Sí** / no / no | Nunca |
| `NotFound` | cualquiera | No (botón propio si `true`) | Solo con `true` | Nunca |
| `Loading` | cualquiera | No | Nunca | Nunca |

- Al quitar en un error, el `Flow` emite `false`, el corazón desaparece y la pantalla sigue en el
  error. La escritura sigue en `NonCancellable`.
- Hoy el anuncio "Quitado de favoritos" vive dentro de `FavoriteHeart`, que en ese momento deja de
  componerse. El nodo del anuncio pasa a un nivel que siga en pantalla, y el foco va a "Reintentar"
  (ficha.md, Accesibilidad). Detalle Minor.

**Favoritos: modelo.** `FavoritesUIState`, `FavoriteUIModel`, `FavoriteCopiesUIModel`,
`AvailabilityCheckUIModel`, las `Mutation`, el mapper y el reducer no cambian. ADR-040 sigue igual:
un bloque, con comprobación; varios, sin ella.

**Hueco de disponibilidad (T3).** Regla pura con test (nombres Minor):

```kotlin
/** What the 48 dp slot of a favorite shows (favoritos-cuadricula.md, section 3). */
internal enum class AvailabilitySlot { CHECK, CHECKING, AVAILABLE, UNAVAILABLE, ERROR, NOT_IN_CATALOG, SEE_DETAIL }

/** MultipleBlocks -> SEE_DETAIL; SingleBlock -> from its check. */
internal fun FavoriteCopiesUIModel.availabilitySlot(): AvailabilitySlot
```

| Valor | Aspecto | Toque en el hueco |
|-------|---------|-------------------|
| `CHECK` | `ic_refresh` (24 dp) en `onSurfaceVariant` | `onRefreshClick` |
| `CHECKING` | Indicador de 24 dp en `primary` | Ninguno |
| `AVAILABLE` | `ic_check_circle` (28 dp) en `availableColor()` | `onRefreshClick` |
| `UNAVAILABLE` | `ic_block` (28 dp) en `error` | `onRefreshClick` |
| `ERROR` | `ic_warning` (24 dp, nuevo) en `onSurfaceVariant` | `onRefreshClick` |
| `NOT_IN_CATALOG` | Texto "Ya no está", 12 sp medio, `onSurfaceVariant`, centrado | Sin `clickable` propio: lo recibe el cuerpo, que abre la ficha |
| `SEE_DETAIL` | Texto "Ver ficha", igual | Igual |

- **Cambio del 2026-12-29** (probado por el usuario; "Perfecto, pues actualiza el diseño y crea la
  PR"): ningún estado lleva círculo, ni relleno (antes `CHECK`, en `secondaryContainer`) ni con borde
  (antes los resultados y el error). Solo cambia el aspecto: área, toque y semántica siguen igual.
- El área es de 48 dp. En los dos casos de texto es `widthIn(min = 48.dp)`, para que con fuente
  grande no se parta una palabra (Minor). Los tamaños de icono salen del mockup (Minor).
- El icono y el indicador siguen siendo un solo elemento con foco.
- El rojo de `UNAVAILABLE` es solo de Favoritos. Búsqueda y ficha siguen en tono neutro.
- La descripción de cada botón es la de la sección 8 del diseño: incluye el resultado y la acción.

**Línea de ayuda en la cabecera (2026-12-29, misma aprobación).** Tras el recuento, en el mismo
texto: "N favoritos · Toca ⟳ para ver si está disponible".
- `favorites_count` (plural) y `favorites_check_hint`, cuyo `%1$s` es la posición del icono.
- El icono es `ic_refresh`, de 16 sp (crece con la fuente), como `InlineTextContent`, con el color del
  texto (`onSurfaceVariant`). Su texto alternativo es `favorites_check_hint_icon`.
- Solo en `Content`. En el modo "Mover" se oculta, porque no hay botones de disponibilidad, y queda
  el recuento. Es un parámetro del composable derivado de `move.isActive`: `FavoritesUIState` y
  `FavoritesUIEvent` no cambian.

**Fila compacta (T4).** `FavoriteCard` pasa a ser una sola fila, centrada en vertical:
- Relleno de 8 dp (4 dp a la derecha), 8 dp entre elementos y 4 dp entre filas. Sin altura fija.
- Columna de texto con `weight(1f)`:
  - `shortTitle`: 14 sp medio, 2 líneas con elipsis;
  - signatura: 14 sp en negrita, sin etiqueta;
  - sala: 12 sp `onSurfaceVariant`, sin etiqueta; con varios bloques, " · y {M} más".
- Signatura y sala, sin `maxLines` ni elipsis. Se quita `withNonBreakingSpaces`: con espacios
  normales, la signatura solo se parte si no cabe entera, y lo hace entre palabras.
- Datos ausentes en cursiva. Sin ejemplares, "Sin ejemplares" en lugar de las dos líneas.
- El cuerpo sigue siendo una capa propia con `combinedClickable`, las acciones de mover y la lectura
  con el `title` completo.
- Modo "Mover": mismas reglas M1 a M14 de 5c.11. El hueco de disponibilidad se oculta y conserva su
  sitio.
- Esqueleto: filas con portada, tres barras y un círculo de 40 dp. El número de filas es Minor.

**Estado intermedio de T4.** T4 se definió antes de aceptarse ADR-058 y ADR-059, así que conserva dos
cosas que el diseño final no tiene y que quitan T5 y T6:
- el **corazón** para quitar, de 48 dp, entre el texto y el hueco de disponibilidad (ADR-033), con su
  evento, foco y anuncio de hoy, y oculto en el modo "Mover" como hoy;
- la **portada de 72 × 96 dp** (`CoverSize.LIST`, ADR-054, punto 7).

No son desviaciones que el reviewer deba bloquear. Con ellas la fila es más alta y el texto más
estrecho que en el diseño: la densidad se valora después de T6.

**Sin corazón en la lista (T5; [ADR-058](adr/ADR-058-quitar-favoritos-solo-desde-la-ficha.md), Accepted).**

```kotlin
sealed interface FavoritesUIEvent {
    data class CheckAvailability(val id: String) : FavoritesUIEvent
    data class Reorder(val orderedIds: List<String>) : FavoritesUIEvent
    // Remove is deleted.
}
// FavoritesViewModel no longer receives RemoveFavoriteUseCase (the detail still uses it).
```

Al volver de la ficha, la fila ya no está porque el `Flow` ha emitido. Se borran `PendingRemoval`,
`focusTargetAfterRemoval`, `FocusTarget.Title` y el anuncio de quitar. `FocusTarget.Card` se queda: lo
usa el modo "Mover".

**Portada de 48 × 64 dp (T6; [ADR-059](adr/ADR-059-tamano-de-portada-en-favoritos.md), Accepted).**
`CoverSize.FAVORITE` y, en `CoverDefaults`, `FavoriteWidth = 48.dp`, `FavoriteHeight = 64.dp` y
`FavoritePlaceholderIcon = 24.dp` (Minor, del mockup). La usan la fila y el esqueleto. El resto de
`CoverImage` no cambia. **Desde ADR-065 (Accepted, 2026-12-29), la caja es de 43 × 64 dp; ver 5f.6.**

## 5d. Pantalla Tarjeta de socio (paquete `membercards`)

> **Vigente (2026-12-11).** Según ADR-041 a ADR-045 (Accepted). Diseño:
> [tarjeta-de-socio.md](../design/screens/tarjeta-de-socio.md) (Approved 2026-12-11).
> Contratos: [contracts.md](contracts.md), 3c. Navegación: [navigation.md](navigation.md), 6b.

### 5d.1 UIModel y UIState (`MemberCardsUIState.kt`)

```kotlin
data class MemberCardUIModel(
    val id: String,          // MemberCardId.value
    val name: String,
    val imagePath: String,   // private file of the app (ADR-041); decoded in the UI (ADR-043)
)

sealed interface MemberCardsDialogUIModel {
    /** State 7: "Máximo de tarjetas". */
    data object LimitReached : MemberCardsDialogUIModel
    /** State 8: "¿Borrar «{name}»?". */
    data class ConfirmDelete(val cardId: String, val name: String) : MemberCardsDialogUIModel
    /** "Cambiar nombre"; the field starts with [name]. */
    data class Rename(val cardId: String, val name: String) : MemberCardsDialogUIModel
}

sealed interface MemberCardsUIState {
    /** State 1: skeleton. */
    data object Loading : MemberCardsUIState

    /** State 2: "Añade tu tarjeta de socio". */
    data object Empty : MemberCardsUIState

    data class Content(
        /** Order of addition, oldest first (left). 1..MemberCardRules.MAX_CARDS. */
        val cards: List<MemberCardUIModel>,
        /** The card to show. Always one of [cards]. */
        val currentCardId: String,
        /** False with MAX_CARDS cards: "+" opens the limit dialog instead of the picker. */
        val canAdd: Boolean,
        /** Card whose image is being replaced: its image slot shows the skeleton (state 6). */
        val replacingCardId: String? = null,
        val dialog: MemberCardsDialogUIModel? = null,
    ) : MemberCardsUIState
}
```

| Estado del diseño | Modelo |
|-------------------|--------|
| 1 Cargando | `Loading` |
| 2 Sin tarjetas | `Empty` |
| 3 Una tarjeta | `Content` con una tarjeta (sin puntos) |
| 4 Varias tarjetas | `Content` con 2 a 5 (puntos y swipe) |
| 5 Error al abrir la imagen guardada | Estado del composable de la imagen (no se puede decodificar `imagePath`); no está en el `UIState` (ADR-043, punto 3) |
| 6 Imagen cargando | Composable de la imagen decodificando, o `replacingCardId` igual a esa tarjeta |
| 7 Límite alcanzado | `dialog = LimitReached` (solo si `canAdd == false`) |
| 8 Borrando | `dialog = ConfirmDelete` |
| 9 Tras borrar | El reducer elige la contigua al emitir la lista (5d.5) o pasa a `Empty` |

- La tarjeta visible la decide el `UIState` (`currentCardId`), no la pantalla: así el alta
  (mostrar la nueva) y el borrado (mostrar la contigua) son reglas puras del reducer. El
  deslizamiento la cambia con `CardShown` (5d.7).

### 5d.2 UIEvent (`MemberCardsUIEvent.kt`)

```kotlin
sealed interface MemberCardsUIEvent {
    /** The pager settled on a card (swipe, or after the state changed the card). */
    data class CardShown(val cardId: String) : MemberCardsUIEvent
    /** "+" with canAdd == false. */
    data object AddBlocked : MemberCardsUIEvent
    data class DeleteClicked(val cardId: String) : MemberCardsUIEvent
    data class DeleteConfirmed(val cardId: String) : MemberCardsUIEvent
    data class RenameClicked(val cardId: String) : MemberCardsUIEvent
    data class RenameConfirmed(val cardId: String, val name: String) : MemberCardsUIEvent
    /** State 5, "Elegir otra imagen", after the picker returns a URI (ADR-042). */
    data class ReplaceImage(val cardId: String, val sourceUri: String) : MemberCardsUIEvent
    /** "Entendido", "Cancelar", tap outside or back on any dialog. */
    data object DialogDismissed : MemberCardsUIEvent
}
```

No son eventos (son UI o navegación): abrir el selector con "Elegir una imagen" o con "+"
cuando `canAdd` (lanzador en la pantalla, ADR-042); el URI elegido para una tarjeta nueva
(`onImagePicked(uri)`, callback de navegación); tocar la imagen (`onImageClick(imagePath)`).

### 5d.3 Mutation (`MemberCardsMutation.kt`)

```kotlin
sealed interface MemberCardsMutation {
    /** [lastShownId] is only used on the first load (from Loading). */
    data class CardsLoaded(val cards: List<MemberCardModel>, val lastShownId: MemberCardId?) : MemberCardsMutation
    data class CardShown(val cardId: String) : MemberCardsMutation
    data object LimitDialogShown : MemberCardsMutation
    data class DeleteDialogShown(val cardId: String) : MemberCardsMutation
    data class RenameDialogShown(val cardId: String) : MemberCardsMutation
    data object DialogDismissed : MemberCardsMutation
    data class ReplaceStarted(val cardId: String) : MemberCardsMutation
    data class ReplaceFinished(val cardId: String) : MemberCardsMutation
}
```

### 5d.4 UIMapper (`MemberCardsUIMapper.kt`)

```kotlin
internal fun MemberCardModel.toUIModel(): MemberCardUIModel  // id.value, name, imagePath
```

### 5d.5 Reducer (`MemberCardsReducer.kt`)

`internal fun reduce(state: MemberCardsUIState, mutation: MemberCardsMutation): MemberCardsUIState`,
puro y exhaustivo. "Nuevos" = ids de la emisión que no estaban en `Content.cards`.

| Estado | Mutation | Resultado |
|--------|----------|-----------|
| Cualquiera | `CardsLoaded` con lista vacía | `Empty` |
| `Loading` | `CardsLoaded` con tarjetas | `Content`; `currentCardId` = `lastShownId` si está en la lista, si no la primera |
| `Empty` | `CardsLoaded` con tarjetas | `Content`; `currentCardId` = la última de la lista (la recién añadida) |
| `Content` | `CardsLoaded` con nuevos | `currentCardId` = el último nuevo en el orden de la lista (tras "Guardar" en Nueva tarjeta se ve la nueva; diseño 6.4) |
| `Content` | `CardsLoaded` sin nuevos y con la actual presente | `currentCardId` sin cambios |
| `Content` | `CardsLoaded` sin la actual | La que ocupa ahora el índice que tenía la actual (la de la derecha); si no hay, la última (la de la izquierda). Estado 9 |
| `Content` | `CardsLoaded` (además) | `canAdd = size < MAX_CARDS`; `dialog` a `null` si es `ConfirmDelete` o `Rename` de una tarjeta ausente, o `LimitReached` con `canAdd`; `replacingCardId` a `null` si esa tarjeta ya no está |
| `Content` | `CardShown(id)` | `currentCardId = id` si está en `cards`; si no, sin cambios |
| `Content` | `LimitDialogShown` | `dialog = LimitReached` solo si `canAdd == false` |
| `Content` | `DeleteDialogShown(id)` / `RenameDialogShown(id)` | `ConfirmDelete(id, name)` / `Rename(id, name)` con el nombre actual, si `id` está |
| `Content` | `DialogDismissed` | `dialog = null` |
| `Content` | `ReplaceStarted(id)` | `replacingCardId = id` si está |
| `Content` | `ReplaceFinished(id)` | `replacingCardId = null` si era `id` |
| `Loading` o `Empty` | Cualquier otra | Sin cambios |

### 5d.6 ViewModel (`MemberCardsViewModel.kt`)

```kotlin
@HiltViewModel
class MemberCardsViewModel @Inject constructor(
    observeMemberCards: ObserveMemberCardsUseCase,
    getLastShownMemberCard: GetLastShownMemberCardUseCase,
    private val setLastShownMemberCard: SetLastShownMemberCardUseCase,
    private val renameMemberCard: RenameMemberCardUseCase,
    private val replaceMemberCardImage: ReplaceMemberCardImageUseCase,
    private val deleteMemberCard: DeleteMemberCardUseCase,
) : MviViewModel<MemberCardsUIState, MemberCardsUIEvent, MemberCardsMutation>(MemberCardsUIState.Loading, ::reduce)
```

- `init`: en `viewModelScope`, lee **una vez** la última vista y después recoge
  `observeMemberCards()`, enviando `CardsLoaded(lista, últimaVista)` en cada emisión. La
  última vista no se observa (ADR-041, punto 4).

| Evento | Condición | Acción |
|--------|-----------|--------|
| `CardShown(id)` | `Content` e `id` en `cards` | `mutate(CardShown(id))`; `setLastShownMemberCard(MemberCardId(id))` en una corrutina (se escribe siempre, aunque ya fuera la actual: el borrado cambia la tarjeta sin deslizar) |
| `AddBlocked` | `Content` | `mutate(LimitDialogShown)` |
| `DeleteClicked(id)` / `RenameClicked(id)` | `Content` | `mutate(DeleteDialogShown(id))` / `mutate(RenameDialogShown(id))` |
| `DeleteConfirmed(id)` | `dialog` es `ConfirmDelete(id)` | `mutate(DialogDismissed)`; `deleteMemberCard` dentro de `withContext(NonCancellable)`. La tarjeta desaparece cuando emite la lista |
| `RenameConfirmed(id, name)` | `dialog` es `Rename(id)` | `mutate(DialogDismissed)`; `renameMemberCard` en `NonCancellable`. `InvalidName` y `NotFound` se ignoran (la UI desactiva "Guardar"; la tarjeta ya no está) |
| `ReplaceImage(id, uri)` | `Content`, `id` en `cards` y `replacingCardId == null` | `mutate(ReplaceStarted(id))`; `replaceMemberCardImage` en `NonCancellable`; después `mutate(ReplaceFinished(id))` con cualquier resultado. Si falla, la tarjeta sigue en el estado 5 (sin texto nuevo). Decisión Minor del designer (propuesta del architect, 2026-12-11; aceptada por el usuario con el bloque tras probarlo, 2026-12-11): no se abre "Nueva tarjeta"; nombre y posición no cambian |
| `DialogDismissed` | `Content` | `mutate(DialogDismissed)` |
| Cualquiera | Otra condición | Se ignora |

### 5d.7 Notas para la pantalla (pasos M10 y M11)

- `MemberCardsScreen(onImagePicked: (String) -> Unit, onImageClick: (String) -> Unit, viewModel = hiltViewModel())`
  con estado, y la versión sin estado con `state`, `onEvent` y los dos callbacks.
- **Selector** (ADR-042): dos `rememberLauncherForActivityResult(OpenDocument())`, uno para
  añadir (resultado → `onImagePicked(uri.toString())`) y otro para sustituir (resultado →
  `ReplaceImage(id, uri.toString())`, con el id guardado en un `rememberSaveable` antes de
  lanzar). `null` no hace nada. "+": `if (canAdd) lanzar else onEvent(AddBlocked)`.
- **Deslizar:** `HorizontalPager` con `key = { cards[it].id }` y
  `rememberPagerState(initialPage = índice de currentCardId) { cards.size }`. Dos efectos:
  1. `LaunchedEffect(currentCardId)`: si el índice de `currentCardId` no es la página
     actual, `scrollToPage(índice)` (sin animación: alta y borrado).
  2. `snapshotFlow { cards.getOrNull(pagerState.settledPage)?.id }` (con
     `rememberUpdatedState(cards)`), sin repetidos → `onEvent(CardShown(id))`. Así una tarjeta
     borrada que deja la misma página con otra tarjeta también se anota como vista.
  No hay bucle: `CardShown` llega cuando la página ya está asentada y el reducer no cambia
  nada si coincide.
  - **Filtro del primer valor (implementado en M13).** El flujo del efecto 2 pasa por una
    función pura de `membercards/MemberCardsPager.kt`:
    ```kotlin
    /**
     * Ids of the settled page -> CardShown ids: drops nulls and repeats, and drops the FIRST
     * value when it differs from stateCardId() (the card the state wants shown).
     */
    internal fun Flow<String?>.cardShownIds(stateCardId: () -> String): Flow<String>
    ```
    El primer valor es la página en la que arranca el pager, no un gesto de la persona. Al
    volver de "Nueva tarjeta", el pager se restaura con su página guardada (la tarjeta
    anterior) mientras el estado ya eligió la nueva; sin el filtro, ese primer valor
    enviaría `CardShown` de la tarjeta anterior y anularía la nueva antes de que el pager se
    desplace a ella. Si el primer valor coincide con `currentCardId`, pasa como antes. Las
    demás funciones puras del pager (`pageOf`, `initialPage`, `pageToScrollTo`,
    `settledCardId`, `visibleCardIndex`) están en el mismo fichero y las cubre
    `MemberCardsPagerTest`.
- **Nombre, puntos y botones** usan `cards[pagerState.currentPage]` (el nombre cambia al
  deslizar; los botones actúan sobre la tarjeta visible).
- **Imagen:** composable compartido `common/StoredImage.kt` (ADR-043, punto 3):
  `produceState` con clave `imagePath`, decodificación en `Dispatchers.IO` con
  `BitmapFactory.decodeFile`, `Image(…, contentScale = ContentScale.Fit)`; esqueleto mientras
  decodifica o si `replacingCardId` es esa tarjeta; si no se puede decodificar, el panel del
  estado 5 con "Elegir otra imagen" (lanzador de sustituir). Tocar la imagen cargada →
  `onImageClick(imagePath)`. La captura no se invierte en tema oscuro.
- **Diálogos** (M11): `AlertDialog` por cada `MemberCardsDialogUIModel`. "Cambiar nombre" con
  `rememberTextFieldState(initialText = name)` (clave: `cardId`),
  `InputTransformation.maxLengthTrim(MemberCardRules.MAX_NAME_LENGTH)` (recorta lo que
  sobra al pegar en lugar de rechazar toda la inserción; mismo límite, en unidades UTF-16),
  "Guardar" activo si `isValidCardName(texto)` (`membercards/MemberCardNameRules.kt`:
  `MemberCardRules.normalizeName(texto) != null`, es decir, no en blanco y como mucho 24
  tras recortar; ADR-024). Borrar: "Cancelar" y "Borrar" en `primary`, foco inicial en
  "Cancelar" (diseño, sección 7).
- Ancho máximo de 640 dp centrado; textos de `strings.xml` (diseño, sección 9).

## 5e. Pantalla Nueva tarjeta (paquete `newmembercard`)

> **Vigente (2026-12-11).** Mismos ADR que 5d (Accepted). Diseño:
> [tarjeta-de-socio.md](../design/screens/tarjeta-de-socio.md), sección 6.

### 5e.1 UIModel y UIState (`NewMemberCardUIState.kt`)

```kotlin
sealed interface NewMemberCardImageUIModel {
    /** Step 5: indicator and "Preparando la imagen…". */
    data object Preparing : NewMemberCardImageUIModel
    /** Preview of the app's prepared copy. */
    data class Ready(val path: String) : NewMemberCardImageUIModel
    /** Step 6: "No se pudo abrir esa imagen…" with "Elegir otra imagen". */
    data object Unreadable : NewMemberCardImageUIModel
}

data class NewMemberCardUIState(
    val image: NewMemberCardImageUIModel = NewMemberCardImageUIModel.Preparing,
    /** Names of the saved cards, for the default "Tarjeta N"; null until the first emission. */
    val existingNames: List<String>? = null,
    val isSaving: Boolean = false,
    /** Saved: the screen calls onSaved() once. */
    val isSaved: Boolean = false,
    /** "Máximo de tarjetas" (state 7) if the limit is reached on save; "Entendido" closes the screen. */
    val showLimitDialog: Boolean = false,
    /** Design 6, case (a): dialog "No se pudo guardar" (no space); "Entendido" keeps the screen. */
    val showNoSpaceDialog: Boolean = false,
)
```

- `data class` y no jerarquía sellada: imagen, guardado y diálogo se combinan de forma
  válida. "Guardar" activo = `image is Ready && !isSaving && !isSaved` y el campo no en
  blanco (el campo vive en la UI, ADR-024). Implementado como función pura en
  `NewMemberCardUIMapper.kt` (decisión Minor del bloque):
  ```kotlin
  /** Ready image, not saving or saved, and MemberCardRules.normalizeName(name) != null. Pure. */
  internal fun NewMemberCardUIState.canSave(name: String): Boolean
  ```

### 5e.2 UIEvent (`NewMemberCardUIEvent.kt`)

```kotlin
sealed interface NewMemberCardUIEvent {
    /** "Cambiar imagen" or "Elegir otra imagen", after the picker returns a URI (ADR-042). */
    data class ChangeImage(val sourceUri: String) : NewMemberCardUIEvent
    /** "Guardar" with the text of the field. */
    data class Save(val name: String) : NewMemberCardUIEvent
    /** "Entendido", tap outside or back on the "No se pudo guardar" dialog. */
    data object NoSpaceDialogDismissed : NewMemberCardUIEvent
}
```

X, atrás y "Entendido" del diálogo del límite son navegación (`onClose`), no eventos.

### 5e.3 Mutation (`NewMemberCardMutation.kt`)

```kotlin
sealed interface NewMemberCardMutation {
    data class CardsLoaded(val cards: List<MemberCardModel>) : NewMemberCardMutation
    data object ImagePreparing : NewMemberCardMutation
    data class ImagePrepared(val result: Outcome<PreparedImageModel, MemberCardError>) : NewMemberCardMutation
    data object SaveStarted : NewMemberCardMutation
    data class SaveFinished(val result: Outcome<MemberCardId, MemberCardError>) : NewMemberCardMutation
    data object NoSpaceDialogDismissed : NewMemberCardMutation
}
```

### 5e.4 Reducer y mapper (`NewMemberCardReducer.kt`, `NewMemberCardUIMapper.kt`)

| Mutation | Resultado |
|----------|-----------|
| `CardsLoaded(cards)` | `existingNames = cards.map { it.name }` |
| `ImagePreparing` | `image = Preparing` |
| `ImagePrepared(Success(p))` | `image = Ready(p.path)` |
| `ImagePrepared(Failure(StorageFailed))` | `image = Unreadable`, `showNoSpaceDialog = true` (el diseño solo fija el caso al guardar; decisión Minor del architect: se explica con el mismo diálogo y se deja el panel del paso 6 para elegir otra imagen) |
| `ImagePrepared(Failure(otro))` | `image = Unreadable` (solo `ImageUnreadable` es posible; el resto, por exhaustividad) |
| `SaveStarted` | `isSaving = true` |
| `SaveFinished(Success)` | `isSaving = false`, `isSaved = true` |
| `SaveFinished(Failure(LimitReached))` | `isSaving = false`, `showLimitDialog = true` |
| `SaveFinished(Failure(StorageFailed))` | `isSaving = false`, `showNoSpaceDialog = true`; imagen y nombre intactos, "Guardar" vuelve a estar activo |
| `NoSpaceDialogDismissed` | `showNoSpaceDialog = false` |
| `SaveFinished(Failure(ImageUnreadable))` | `isSaving = false`, `image = Unreadable` (la copia preparada desapareció) |
| `SaveFinished(Failure(InvalidName o NotFound))` | `isSaving = false` (no deberían llegar; la UI desactiva "Guardar") |

Función pura del nombre por defecto (en `NewMemberCardUIMapper.kt`):

```kotlin
/** Smallest n >= 1 such that format(n) is not in [existingNames] (exact match). Pure. */
internal fun firstFreeCardNumber(existingNames: Collection<String>, format: (Int) -> String): Int
```

### 5e.5 ViewModel (`NewMemberCardViewModel.kt`)

```kotlin
@HiltViewModel(assistedFactory = NewMemberCardViewModel.Factory::class)
class NewMemberCardViewModel @AssistedInject constructor(
    @Assisted sourceUri: String,
    observeMemberCards: ObserveMemberCardsUseCase,
    private val prepareMemberCardImage: PrepareMemberCardImageUseCase,
    private val addMemberCard: AddMemberCardUseCase,
) : MviViewModel<NewMemberCardUIState, NewMemberCardUIEvent, NewMemberCardMutation>(NewMemberCardUIState(), ::reduce) {
    @AssistedFactory
    interface Factory { fun create(sourceUri: String): NewMemberCardViewModel }
}
```

- `init`: recoge `observeMemberCards()` (`CardsLoaded`) y prepara `sourceUri` (como
  `ChangeImage`).

| Evento | Condición | Acción |
|--------|-----------|--------|
| `ChangeImage(uri)` | `!isSaving && !isSaved` | Cancela la preparación en curso; `mutate(ImagePreparing)`; nuevo `Job` con `mutate(ImagePrepared(prepareMemberCardImage(uri)))` |
| `Save(name)` | `image is Ready && !isSaving && !isSaved` | `mutate(SaveStarted)`; `addMemberCard(name, PreparedImageModel(ready.path))` dentro de `withContext(NonCancellable)`; `mutate(SaveFinished(resultado))` |
| `NoSpaceDialogDismissed` | Siempre | `mutate(NoSpaceDialogDismissed)` |
| Cualquiera | Otra condición | Se ignora |

- Sin campos privados de datos: la imagen preparada se reconstruye desde `Ready.path`.
- Salir sin guardar no borra la copia preparada: la borra la siguiente preparación o el
  siguiente alta, sustitución o borrado (ADR-041, punto 6).

### 5e.6 Notas para la pantalla (paso M12)

- Firma del composable con estado (tal como está en el código):
  ```kotlin
  @Composable
  fun NewMemberCardScreen(
      sourceUri: String,
      onClose: () -> Unit,
      onSaved: () -> Unit,
      modifier: Modifier = Modifier,
      viewModel: NewMemberCardViewModel =
          hiltViewModel<NewMemberCardViewModel, NewMemberCardViewModel.Factory>(key = sourceUri) {
              it.create(sourceUri)
          },
  )
  ```
  y la versión sin estado `internal` con `state`, `onEvent`, `onClose`, `onSaved` y
  `modifier`. La entrada de navegación solo pasa `sourceUri` (`navigation.md`, 6b.2). Sin
  barra inferior; barra superior pequeña con X ("Cerrar", `ic_close` existente) y "Nueva
  tarjeta".
- Vista previa con `common/StoredImage.kt` para `Ready`; `Preparing`: indicador circular
  (`CircularProgressIndicator`) de 40 dp y debajo el texto "Preparando la imagen…", centrados
  en el hueco de la vista previa; `Unreadable`: icono de error neutro, texto y "Elegir otra
  imagen" (textos del diseño, sección 9, "Error al elegir"); "Guardar" desactivado.
- Diálogo sin espacio (`showNoSpaceDialog`; diseño, sección 6, caso (a), y sección 9): un
  `AlertDialog` de una acción, como el del límite, con título "No se pudo guardar", texto
  "No hay espacio para guardar la tarjeta. Libera espacio e inténtalo de nuevo." y botón
  "Entendido". "Entendido", tocar fuera o atrás → `onEvent(NoSpaceDialogDismissed)`; la
  pantalla sigue abierta con la imagen y el nombre intactos.
- Diálogo del límite al guardar (`showLimitDialog`): el mismo `AlertDialog` del estado 7
  ("Máximo de tarjetas", mismo texto y botón "Entendido"); "Entendido", tocar fuera o atrás
  → `onClose()` sin guardar.
- **Decisiones Minor (2026-12-11):** el diálogo "No se pudo guardar" y el límite al guardar
  los fija el designer (`tarjeta-de-socio.md`, sección 6, "Casos añadidos", y sección 9),
  adoptados como Minor porque el usuario pidió que no hubiera bloqueos ("no quiero que haya
  bloqueos"). Mostrar ese mismo diálogo cuando falta espacio al **preparar** la imagen (con
  el panel del paso 6 debajo) es decisión Minor del architect: el diseño no cubre ese caso.
  Aceptadas por el usuario con el bloque tras probarlo ("está todo perfecto", 2026-12-11).
- Campo "Nombre" con `rememberTextFieldState()`,
  `InputTransformation.maxLengthTrim(MemberCardRules.MAX_NAME_LENGTH)` (24 unidades UTF-16;
  recorta al pegar, el mismo mecanismo que el diálogo "Cambiar nombre" de 5d.7), ayuda "Por
  ejemplo: «Mi tarjeta» o «Hijo»" y contador "n/24"; **sin foco inicial**. Valor por
  defecto: la primera vez que `existingNames` deja de ser `null`, el campo se rellena con el
  texto "Tarjeta %d" de `strings.xml` formateado con `String.format(Locale.ROOT, …)` (cifras
  ASCII sea cual sea el idioma del sistema; decisión Minor del bloque) y el número `firstFreeCardNumber(existingNames) { n -> ese texto
  con n }`, una sola vez (indicador `rememberSaveable`): no se pisa lo que escriba la persona
  ni al rotar.
- "Cambiar imagen" (botón de texto) abre el selector; desactivado mientras se guarda.
- `LaunchedEffect(isSaved) { if (isSaved) onSaved() }`. Diálogo del límite: "Entendido" (y
  descartarlo) → `onClose()`.

### 5e.7 Imagen ampliada (paso M14, implementado)

```kotlin
// membercardimage/MemberCardImageScreen.kt
@Composable
fun MemberCardImageScreen(imagePath: String, onClose: () -> Unit, modifier: Modifier = Modifier)
```

Sin ViewModel y sin barras de la app (ni barra inferior ni barra superior). Tal como está
implementada y probada por el usuario:

- **Fondo y cierre:** fondo negro en los dos temas; imagen entera (ajustada a la pantalla)
  con `common/StoredImage.kt`; X blanca arriba al inicio ("Cerrar", `ic_close`). La X llama
  a `onClose`; el atrás lo gestiona la navegación. Los dos vuelven a la tarjeta.
- **Zoom y desplazamiento** con `Modifier.transformable` y `detectTapGestures` (Compose
  Foundation, sin librería): pellizco de 1× a 4× alrededor del **centro**; doble toque con la
  imagen ajustada amplía a 2× alrededor del **punto tocado**, y con la imagen ampliada vuelve
  al ajuste; el arrastre solo mueve la imagen cuando está ampliada (sin zoom el
  desplazamiento máximo es 0).
- **Estado:** escala y desplazamiento en `rememberSaveable` (se conservan al rotar) y se
  vuelven a acotar al tamaño nuevo en cada lectura, de modo que la imagen nunca deja hueco
  dentro de la pantalla. La matemática es pura e `internal` en el mismo fichero
  (`ImageTransform`, `fittedImageSize`, `maxImageOffset`, `coerced`, `transformedBy`,
  `afterDoubleTap`) y la cubre `MemberCardImageZoomTest`.
- **Barras del sistema:** siguen visibles (sin modo inmersivo); mientras se muestra la
  pantalla, sus iconos pasan a claros sobre el negro y al salir se restaura la apariencia
  anterior.
- **Imagen ilegible** (el fichero desapareció después de pintar la tarjeta): la pantalla se
  cierra sola llamando a `onClose`.

## 5f. Portadas en la lista y en la ficha (vigente, 2026-12-17)

> **2026-12-17, listo para el developer (pasos C1 a C8, sección 7.8).** Deriva de
> [ADR-046](adr/ADR-046-portadas-en-lista-y-ficha.md) (Accepted),
> [ADR-047](adr/ADR-047-libreria-de-imagenes-para-portadas.md) (Accepted, Coil 3.6.3) y
> [ADR-048](adr/ADR-048-politica-de-red-de-las-portadas.md) (Accepted, opción A). Diseño:
> [portadas.md](../design/screens/portadas.md) (**Approved**, 2026-12-17), integrado en
> [busqueda-y-resultados.md](../design/screens/busqueda-y-resultados.md),
> [ficha.md](../design/screens/ficha.md) y
> [visual-criteria.md](../design/visual-criteria.md), sección 9. Contratos: `contracts.md`, 3d.

### 5f.1 Modelos y composables

> **2026-12-29:** las medidas de caja y el pintado de la imagen de 5f.1, 5f.2 y 5f.5 están sustituidos por
> 5f.6 ([ADR-065](adr/ADR-065-portadas-2-3-ajustadas-a-la-imagen.md), Accepted).

```kotlin
// search/SearchUIState.kt
data class BookSummaryUIModel(
    // ...existing fields unchanged...
    val coverIsbn: String?,   // null = app placeholder, no request (ADR-048, points 7 and 9)
)

// detail/DetailUIState.kt
data class BookDetailUIModel(
    // ...existing fields unchanged...
    val coverIsbn: String?,
)

// common/CoverDefaults.kt — every cover measure lives ONLY here (one-line changes after the
// user's device test). Names are a Minor decision of the developer; values are fixed.
internal object CoverDefaults {
    val ListWidth: Dp = 72.dp            // list box, 3:4 (design 3.2, option A)
    val ListHeight: Dp = 96.dp
    val ListGap: Dp = 12.dp              // box -> text column in the result card
    val DetailWidth: Dp = 90.dp          // detail box, 3:4 (design 4.1)
    val DetailHeight: Dp = 120.dp
    val DetailGap: Dp = 16.dp            // box -> title/authors/year (side by side and stacked)
    val CornerRadius: Dp = 4.dp          // TO CONFIRM in the user's test (0.dp if the watermark looks clipped)
    val BorderWidth: Dp = 1.dp           // outlineVariant, image state only
    val ListPlaceholderIcon: Dp = 32.dp  // 45 % of 72 dp
    val DetailPlaceholderIcon: Dp = 40.dp // 45 % of 90 dp
    const val FADE_MILLIS: Int = 150
    val DetailStackBelowWidth: Dp = 320.dp        // stack the header if window width < this (340 dp until 2026-12-30)
    const val DETAIL_STACK_FONT_SCALE: Float = 1.3f // TO CONFIRM: stack the header if fontScale >= this
    const val FONT_SCALE_EPSILON: Float = 0.01f    // float tolerance for the comparison above
}

// common/CoverImage.kt — one composable for list and detail
internal enum class CoverSize { LIST, DETAIL }

@Composable
internal fun CoverImage(
    coverIsbn: String?,
    size: CoverSize,
    modifier: Modifier = Modifier,
)

/** Pure rule, unit-tested: fade only from a skeleton that was actually shown. */
internal fun shouldFadeCover(
    skeletonShown: Boolean,
    fromMemoryCache: Boolean,
    animationsEnabled: Boolean,
): Boolean = skeletonShown && !fromMemoryCache && animationsEnabled

// common/AnimationsEnabled.kt — extracted from search/SearchSkeleton.kt (same rule, no change
// of behaviour): Settings.Global.ANIMATOR_DURATION_SCALE != 0f, read once with remember.
// rememberShimmerProgress() calls it instead of reading the setting itself.
@Composable
internal fun rememberAnimationsEnabled(): Boolean

// detail/DetailHeaderLayout.kt — pure rule, unit-tested
internal fun shouldStackDetailHeader(windowWidth: Dp, fontScale: Float): Boolean =
    windowWidth < CoverDefaults.DetailStackBelowWidth ||
        fontScale >= CoverDefaults.DETAIL_STACK_FONT_SCALE - CoverDefaults.FONT_SCALE_EPSILON
```

- **Sin `UIEvent`, `Mutation` ni cambios de reducer:** la carga de cada portada es estado de
  elemento de UI (como `StoredImage`, ADR-043), lo lleva Coil dentro de `CoverImage`. Una
  portada nunca cambia `SearchUIState` ni `DetailUIState`.
- **Mappers:** `BookSummaryModel.toUIModel()` y `BookDetailModel.toUIModel()` copian
  `coverIsbn` tal cual.
- **Favoritos:** sin portadas (fuera de alcance, ADR-046). La tarjeta de Favoritos no cambia.
  *(Sustituido el 2026-12-22 por ADR-054, Accepted: desde el paso P3, la tarjeta de Favoritos usa
  `CoverImage` con `CoverSize.LIST`; ver 5c.10 y 7.9.)*
- **Textos:** ninguno nuevo, ni visible ni hablado (diseño, secciones 9 y 11).

### 5f.2 `CoverImage`: comportamiento (diseño, secciones 5 a 9)

Tamaño de la caja según `size` (`CoverDefaults`), fijo en dp; no escala con la fuente. La caja
se recorta con esquina `CornerRadius`. Cuatro aspectos posibles:

| Aspecto | Cuándo | Cómo se pinta |
|---------|--------|---------------|
| **Imagen** | Estado de Coil `Success` | Fondo `surfaceContainerLowest`, borde `BorderWidth` en `outlineVariant`, imagen con `ContentScale.Fit` centrada (nunca `Crop`: las franjas muestran el fondo; nada encima de la imagen) |
| **Relleno propio** | `coverIsbn == null` (al instante, sin petición ni esqueleto) o estado `Error` | Fondo `surfaceContainerHighest`, sin borde; `ic_open_book` centrado, de `ListPlaceholderIcon`/`DetailPlaceholderIcon`, con `tint` `onSurfaceVariant` |
| **Esqueleto** | Estado `Loading` | `SkeletonBlock` existente (`common/SkeletonBlock.kt`) con `rememberShimmerProgress()` y `cornerRadius = CornerRadius`, sin borde. Con "reducir animaciones", tono fijo (lo hace ya `rememberShimmerProgress`) |
| **Caja vacía** | Estado `Empty` (solo la primera composición) | El aspecto "Imagen" con el `painter` dibujado: si la portada está en la caché de memoria, Coil la pinta ya en el primer fotograma (documentación de Coil); si no, se ve la caja vacía un fotograma y después el esqueleto |

- **Carga:** `rememberAsyncImagePainter(model = CoverImageKey(coverIsbn), contentScale =
  ContentScale.Fit)` y su `painter.state` (`StateFlow`) recogido con `collectAsState()`. No
  se usan `AsyncImage` ni `SubcomposeAsyncImage` (la documentación de Coil desaconseja la
  subcomposición en listas perezosas) ni `ImageRequest.crossfade` (el fundido es propio, ver
  abajo). Con `coverIsbn == null` no se crea el `painter`. `CoverImageKey` es el único tipo de
  `:domain` de este fichero y no sale de él (ADR-047, ADR-022).
- **Fundido de 150 ms** (`FADE_MILLIS`, `tween`) del esqueleto a la imagen o al relleno,
  **solo si** `shouldFadeCover(...)` es cierto: el esqueleto llegó a mostrarse (se observó
  `Loading` en la composición), el resultado no viene de la caché de memoria
  (`(state as Success).result.dataSource != DataSource.MEMORY_CACHE`) y las animaciones del
  sistema están activas (`rememberAnimationsEnabled()`). En cualquier otro caso el cambio es
  inmediato. El esqueleto se desvanece mientras aparece el contenido; sin escala ni
  desplazamiento.
- **ISBN que ya falló en esta ejecución:** no sale a la red (conjunto de fallidos de `:data`,
  `contracts.md`, 3d); Coil devuelve `Error` en milisegundos. Si llega antes de que se vea el
  esqueleto, el relleno aparece sin fundido; si el esqueleto llegó a verse uno o dos
  fotogramas, aplica el fundido de 150 ms (decisión Minor del architect: es la regla del
  diseño, sección 7, puntos 3 y 4; a confirmar en la prueba del usuario).
- **Accesibilidad:** `contentDescription = null` en la imagen y el icono, y
  `Modifier.clearAndSetSemantics { }` en la caja: fuera del orden de foco, sin texto hablado.
  La caja no es clicable ni tiene `indication`: el toque lo recibe la tarjeta (lista) o nadie
  (ficha).
- **Recurso `ic_open_book`:** `presentation/src/main/res/drawable/ic_open_book.xml`, Vector
  Drawable de 24 × 24 dp con `viewportWidth`/`viewportHeight` 24 y los dos trazados del
  símbolo `i-book` del mockup aprobado (`docs/design/mockups/portadas-lista.html`), copiados
  tal cual en `android:pathData` (solo `M`, `C`, `c`, `v`, `z`; sin arcos): 
  `M11.4 6.7C9.9 5.5 7.5 5 4 5.3v11.5c3.5-.3 5.9.2 7.4 1.4z` y
  `M12.6 6.7c1.5-1.2 3.9-1.7 7.4-1.4v11.5c-3.5-.3-5.9.2-7.4 1.4z`, relleno `#FF000000` (el
  color lo pone el `tint`). Es un recurso **propio** (dibujado por el designer, mismo motivo
  que el icono de la app): comentario de una línea "App's own open book icon (design
  portadas.md, section 6)", **sin** entrada en `THIRD_PARTY_NOTICES.md` (`conventions.md`,
  "Recursos gráficos"). No se reutiliza `ic_launcher_monochrome` de `:app`: está en otro
  módulo, tiene la zona de seguridad de 108 unidades y una tercera forma (la base) que el
  relleno no lleva.

### 5f.3 Fila de resultados (`search/SearchResultsList.kt`; diseño 3)

- La tarjeta pasa a `Row` con alineación superior: `CoverImage(coverIsbn, CoverSize.LIST)`,
  separación `ListGap` y la columna de texto actual (título de 2 líneas con elipsis, autor y
  año, disponibilidad) con `Modifier.weight(1f)`. Relleno interior de 16 dp, esquina de 16 dp,
  fondo y separación de 8 dp entre tarjetas sin cambios.
- **Sin altura fija ni `heightIn`:** la altura mínima de 128 dp (96 + 2 × 16) sale de la caja;
  la tarjeta crece solo si el texto es más alto (fuente grande). La caja no cambia de tamaño
  con la fuente.
- La tarjeta sigue siendo un único destino táctil (`onBookClick`) y se lee igual que hoy.
- **Esqueleto de la lista (`search/SearchSkeleton.kt`, estado 2):** cada una de las cinco
  tarjetas fantasma pasa a `Row`: `SkeletonBlock` de `ListWidth` × `ListHeight` con
  `CornerRadius`, separación `ListGap` y la columna de barras actual con `weight(1f)`. Mismo
  brillo y mismo `progress` para todo el esqueleto.
- Ancho de más de 640 dp: sin cambios (la caja no se ensancha).

### 5f.4 Cabecera de la ficha (`detail/DetailContent.kt`; diseño 4)

- **Lado a lado (por defecto):** `Row` con alineación superior: `CoverImage(coverIsbn,
  CoverSize.DETAIL)`, separación `DetailGap` y la columna actual (título `headlineSmall` sin
  límite de líneas, autores, año) con `weight(1f)`.
- **Apilada** si `shouldStackDetailHeader(windowWidth, fontScale)`: `Column` con la caja
  alineada a la izquierda, separación vertical `DetailGap` y el texto a todo el ancho.
  - `windowWidth = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.width.toDp() }`
    (ancho de la ventana; `containerSize` está en píxeles, en Compose UI desde 1.8.0). No se usa
    `containerDpSize` (la referencia no indica desde qué versión existe) ni
    `LocalConfiguration.current.screenWidthDp` (según fuentes de la comunidad, Compose lint lo
    marca desde 1.8, y `./gradlew lint` no admite avisos).
  - `fontScale = LocalDensity.current.fontScale` (escala de fuente del sistema: 1,3 con 130 %).
  - Se recalcula sola al rotar o cambiar la fuente (son `CompositionLocal`); no es `UIState`.
- La portada no responde al toque. La barra superior y el corazón no cambian. Horizontal:
  misma regla, dentro del contenido que se desplaza.
- **Título en la barra superior** (probado por el usuario, 2026-12-30: "Me convence"): aparece
  cuando el borde inferior del título de la cabecera ha pasado media barra (28 de 56 dp) por
  detrás de ella, o cuando la cabecera ya no es el primer elemento visible. Fundido de 200 ms
  en los dos sentidos; sin él si las animaciones están desactivadas
  (`rememberAnimationsEnabled()`). La posición es estado de elemento de UI, no `UIState`:
  `DetailContent` la comunica con `onTitleBottomChange`. El título de la barra no se lee en
  voz alta (ya se lee el de la cabecera).
- **Título corto (`shortTitle`) en la cabecera y en la barra**
  ([ADR-070](adr/ADR-070-titulo-corto-en-la-ficha.md), Accepted). Modelo y línea "Autoría": 5j;
  paso X1: 7.17.
- **Esqueleto de la ficha (`detail/DetailSkeleton.kt`, estado 2):** `SkeletonBlock` de
  `DetailWidth` × `DetailHeight` con `CornerRadius` junto a las barras de título, autor y año,
  con la **misma** regla de apilado que la cabecera real (decisión Minor del architect: así no
  salta al llegar los datos). Durante el esqueleto no se pide ninguna imagen.
- Estados de error y "Ya no está en el catálogo": sin portada, como hoy.
- Si la portada ya se vio en la lista, sale de la caché de memoria: aparece sin esqueleto ni
  fundido (5f.2).

### 5f.5 Portada local de la Rede (ADR-051, Accepted; paso C13 **LISTO**) — 2026-12-17

> [ADR-051](adr/ADR-051-portada-local-de-la-rede-por-biblionumber.md) Accepted el 2026-12-17
> (opción A en los doce puntos). Esta sección es el contrato de `:presentation` del paso C13.
> **Decisión de diseño resuelta (2026-12-17):** el usuario mantiene el diseño Approved
> ([portadas.md](../design/screens/portadas.md)) para las imágenes de la Rede y acepta que la
> misma obra pueda mostrar la de la Rede en la lista y la de CEGAL en la ficha. Palabras del
> usuario, transmitidas literalmente por la sesión principal: "Sí, commitea la documentación y
> mantén el diseño". Sin cambios en `docs/design/` ni designer por ahora; la valoración visual
> queda para su prueba en el dispositivo (7.8.1, comprobaciones 11 a 14) y, si no le convence, se
> llama al designer. ADR-051 no se edita (Accepted): su texto "pendiente" del punto 10 queda
> resuelto aquí, en `docs/open-questions.md` y en el índice. En C10 `CoverImage` solo cambió
> `CoverImageKey(coverIsbn)` por `CoverImageKey.Isbn(coverIsbn)` (sin cambio visible ni de
> firma). ADR-050 (ISBN de la obra) no cambia nada de `:presentation`.

```kotlin
// search/SearchUIState.kt and detail/DetailUIState.kt
data class BookSummaryUIModel(
    // ...existing fields unchanged, coverIsbn included...
    val localCoverId: String?,   // non-null only if coverIsbn is null (rule of :data)
)
data class BookDetailUIModel(
    // ...existing fields unchanged, coverIsbn included...
    val localCoverId: String?,
)

// common/CoverImage.kt — signature change; behaviour of 5f.2 unchanged
@Composable
internal fun CoverImage(
    coverIsbn: String?,
    localCoverId: String?,
    size: CoverSize,
    modifier: Modifier = Modifier,
)

/** Pure rule, unit-tested: ISBN first, then the local record, else null (app placeholder, no request). */
internal fun coverImageKeyFor(coverIsbn: String?, localCoverId: String?): CoverImageKey? =
    coverIsbn?.let { CoverImageKey.Isbn(it) } ?: localCoverId?.let { CoverImageKey.LocalRecord(it) }
```
- **Mappers:** `BookSummaryModel.toUIModel()` y `BookDetailModel.toUIModel()` copian
  `localCoverId` tal cual, como `coverIsbn` (sin aplicar la regla: ya la aplicó `:data`). Las
  construcciones existentes de los dos `UIModel` (por ejemplo `DetailFavoriteTest`) pasan
  `localCoverId = null`. El proyecto no tiene `@Preview` y C13 no los introduce.
- **Llamadas:** la fila (5f.3, `search/SearchResultsList.kt`) y la cabecera (5f.4,
  `detail/DetailContent.kt`) pasan `coverIsbn = book.coverIsbn, localCoverId = book.localCoverId`
  (con argumentos con nombre). Ningún otro sitio llama a `CoverImage`.
- **Dentro de `CoverImage` (cambio mínimo sobre lo que hay):** `val key = coverImageKeyFor(coverIsbn,
  localCoverId)`; si `key == null`, relleno propio al instante y **sin crear el `painter`** (lo que
  hoy hace `coverIsbn == null`); si no, la parte que pide la imagen recibe `key` en lugar del ISBN,
  `rememberAsyncImagePainter(model = key, contentScale = ContentScale.Fit)`, y el indicador
  "esqueleto mostrado" se recuerda con `remember(key)` en lugar de `remember(coverIsbn)`. Nada más
  cambia: mismo esqueleto, mismo `shouldFadeCover`, mismo relleno con `Error`, mismo fondo, borde,
  esquina y `padding(BorderWidth)`, misma accesibilidad. `CoverImageKey` sigue sin salir de
  `CoverImage.kt` en el código de producción; `coverImageKeyFor` vive en ese fichero y su test lo
  usa (el test sí ve el tipo, como ve hoy los de `:domain`).
- **Qué se ve según los datos (sin decisión nueva; es la regla de ADR-051, punto 1, con el diseño
  Approved):**

  | `coverIsbn` | `localCoverId` | Clave | Qué se ve |
  |-------------|----------------|-------|-----------|
  | no nulo | `null` | `Isbn` | Igual que hoy (CEGAL): esqueleto, fundido de 150 ms a la imagen o al relleno |
  | `null` | no nulo | `LocalRecord` | Lo mismo que con ISBN: esqueleto mientras llega; fundido a la portada de la Rede (`Success`) o al relleno propio (`Error`: GIF de menos de 1 KB, 404, sin red, URL ya fallida…, que `:data` convierte en "sin portada", `contracts.md`, 3d) |
  | `null` | `null` | `null` | Relleno propio al instante, sin esqueleto ni petición (como hoy sin ISBN) |
  | no nulo | no nulo | `Isbn` | No debería darse (`:data` lo impide); gana el ISBN |

  Lectura del diseño (architect, sin cambiarlo): en `portadas.md`, sección 7, "con ISBN" (puntos
  1, 3 y 4) vale para toda fila con clave de imagen y "sin ISBN" (punto 2; sección 6, "cuando no
  hay ISBN válido") para la fila sin clave. Es la consecuencia visible de ADR-051, punto 1, que el
  usuario aceptó, con el diseño que decidió mantener.
- **Proporción y franjas (diseño Approved, sección 5: "una imagen 2:3 … deja franjas
  laterales"):** sin cambios de `CoverDefaults`. `ContentScale.Fit` centrado dentro del borde de
  1 dp. Cálculo a mano (no medido; una sola miniatura verificada, 140 × 215 px, proporción
  0,6512; densidad 3x supuesta):
  - Lista: área de imagen 70 × 94 dp (72 × 96 menos el borde) → imagen de unos 61,2 × 94 dp, franja
    de unos 4,4 dp a cada lado; a 3x, 184 × 282 px desde 140 × 215: ampliación de unos 1,31x.
  - Ficha: área 88 × 118 dp → imagen de unos 76,8 × 118 dp, franjas de unos 5,6 dp; a 3x,
    230 × 354 px: ampliación de unos 1,65x.
  - Las cifras de ADR-051, punto 10 (~62 × 96 dp, ~5 dp, ~1,34x; ~78 × 120 dp, ~1,67x) son las
    mismas sin descontar el borde de 1 dp; siguen valiendo como aproximación. Una miniatura más
    ancha que 3:4 dejaría franjas arriba y abajo (también previsto en la sección 5).
- **Misma obra, imagen distinta (aceptado):** en una obra como 1567555, la fila muestra la de la
  Rede y la ficha la de CEGAL (su ISBN solo está en la ficha). La ficha no la tiene en la caché de
  memoria (es otra clave), así que puede mostrar el esqueleto (breve si sale de la caché en disco)
  y el fundido aunque se venga de la lista;
  la comprobación 3 de 7.8 ("sin esqueleto") no aplica a esas obras (comprobación 14 de 7.8.1).
- **Sin cambios** de textos (visibles ni hablados), accesibilidad, Favoritos, esqueletos de
  pantalla (5f.3 y 5f.4), `UIState`, `UIEvent`, `Mutation` ni reducers.

### 5f.6 Cajas 2:3 y marco ajustado a la imagen (ADR-065, Accepted) — **vigente** (2026-12-29)

> **Vigente.** [ADR-065](adr/ADR-065-portadas-2-3-ajustadas-a-la-imagen.md) Accepted el 2026-12-29
> ("acepto ADR-065"). Describe el código de la rama `feature/cover-border-fit`, probado por el usuario.
> Sustituye las medidas de caja y el aspecto "Imagen" de 5f.1, 5f.2 y 5f.5, la medida de 5c.13 (T6), la caja de 5g.1 y
> la portada y la etiqueta de 5h.5.

```kotlin
// common/CoverDefaults.kt (only the values that change or are new)
val ListWidth: Dp = 64.dp                 // ListHeight stays 96.dp
val FavoriteWidth: Dp = 43.dp             // FavoriteHeight stays 64.dp
val DetailWidth: Dp = 80.dp               // DetailHeight stays 120.dp
const val NEWS_ASPECT_RATIO: Float = 2f / 3f   // NewsMaxWidth stays 160.dp
val NewsBadgeInset: Dp = 4.dp

// common/CoverImage.kt
@Composable
internal fun CoverImage(
    coverIsbn: String?,
    localCoverId: String?,
    size: CoverSize,
    modifier: Modifier = Modifier,
    onEnlarge: (() -> Unit)? = null,
    topStartLabel: (@Composable () -> Unit)? = null,   // only comic news passes it
)

/** Pure rule, unit-tested: largest frame in the box with the image proportion inside the border. */
internal fun fittedCoverFrame(box: IntSize, image: Size, border: Int): IntSize
```

- **Marco:** con `Success`, el fondo, el borde y la esquina miden lo que da `fittedCoverFrame` con el
  tamaño intrínseco de la imagen. Sin tamaño utilizable, el marco es la caja entera.
- **Alineación en la caja:** al inicio y centrada en vertical en `DETAIL`; centrada en el resto.
- **Relleno y esqueleto:** ocupan la caja entera, así que el texto no se mueve al llegar la imagen.
- **Etiqueta "Nuevo":** la celda pasa `NewBadge` en `topStartLabel` y `CoverImage` la dibuja la última, en
  la esquina superior de inicio de la imagen (de la caja, si no hay imagen).
- **Ficha:** el botón "Ampliar portada" sigue siendo la caja entera, 80 × 120 dp.
- **Sin cambios:** separaciones, iconos del relleno, fundidos, claves, peticiones, `UIState` y `UIEvent`.

## 5g. Portada ampliada en la ficha ([ADR-055](adr/ADR-055-portada-ampliada-en-la-ficha.md)) — **vigente** (2026-12-23)

> **Vigente.** ADR-055 **Accepted** el 2026-12-23 ("Acepto ADR-055 con las dos recomendaciones"):
> punto 1 A, capa dentro de la ficha cerrada con `BackHandler`; punto 2 A, la misma petición que la
> ficha desde la caché en memoria. **Contingencia:** si la comprobación 4 de 7.10 falla (atrás
> cierra la ficha en vez de la capa), se detiene el bloque y el architect propone un ADR nuevo con
> la opción B del punto 1 (destino de navegación); hasta entonces, esta sección no cambia. Diseño:
> [portada-ampliada.md](../design/screens/portada-ampliada.md), aprobado por el usuario ("Apruebo el
> diseño con las tres recomendaciones": sin indicador de pulsable, sin zoom con gestos, tope de
> 360 × 480 dp). Pasos: 7.10 (Z1 y Z2).

Sin `UIState`, `UIEvent`, `Mutation`, `UIModel` ni cambios de reducer o ViewModel: la capa es
estado de elemento de UI de la pantalla de la ficha (ADR-055, punto de detalle 1). Los datos
salen del `BookDetailUIModel` ya cargado (`coverIsbn`, `localCoverId`, `title`).

```kotlin
// common/CoverDefaults.kt — new constants; the values come from the Approved design
internal object CoverDefaults {
    // ...existing constants unchanged...
    val EnlargedMaxWidth: Dp = 360.dp      // cap of the enlarged image (4x the detail box)
    val EnlargedMaxHeight: Dp = 480.dp
    val EnlargedMargin: Dp = 16.dp         // around the image, inside the safe drawing area
    const val ENLARGED_FADE_MILLIS: Int = 200
}

// common/CoverImage.kt — new optional parameter; the list and Favorites do not pass it
@Composable
internal fun CoverImage(
    coverIsbn: String?,
    localCoverId: String?,
    size: CoverSize,
    modifier: Modifier = Modifier,
    onEnlarge: (() -> Unit)? = null,   // only the detail header passes it
)

/** Pure rule, unit-tested: a button only where asked and only with a painted image (Success). */
internal fun isCoverEnlargeable(hasOnEnlarge: Boolean, imagePainted: Boolean): Boolean =
    hasOnEnlarge && imagePainted

// common/EnlargedCover.kt — the enlarged layer; with CoverImage, the only composables that
// request covers (conventions.md, "Portadas", from Z1)
@Composable
internal fun EnlargedCover(
    coverIsbn: String?,
    localCoverId: String?,
    title: String,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
)

/** Pure rule, unit-tested: closes by itself only if it failed before painting anything (state 6). */
internal fun shouldCloseEnlargedCover(failed: Boolean, anythingPainted: Boolean): Boolean =
    failed && !anythingPainted

/** Pure rule, unit-tested: 200 ms, or no fade with system animations off. */
internal fun enlargedCoverFadeMillis(animationsEnabled: Boolean): Int =
    if (animationsEnabled) CoverDefaults.ENLARGED_FADE_MILLIS else 0

// common/LightSystemBarIcons.kt — moved without changes from membercardimage/MemberCardImageScreen.kt
// (the private findActivity() moves with it)
@Composable
internal fun LightSystemBarIcons()

// detail/DetailCoverOverlay.kt — pure rule, unit-tested
/** The layer shows only if requested, over a loaded detail whose book has a cover key. */
internal fun isCoverOverlayShown(requested: Boolean, load: DetailLoadUIState): Boolean =
    requested && load is DetailLoadUIState.Content &&
        (load.book.coverIsbn != null || load.book.localCoverId != null)
```

### 5g.1 Caja de la ficha (`common/CoverImage.kt`, `detail/DetailContent.kt`)

- Con `onEnlarge != null` y el estado de Coil en `Success`, la caja (toda, 80 × 120 dp, borde y
  franjas incluidos) es un único nodo con rol botón, descripción "Ampliar portada" y acción de
  clic que llama a `onEnlarge`; el `clearAndSetSemantics { }` actual se sustituye en ese caso por
  uno que fija esos tres datos. Respuesta al toque: el `clickable` estándar con la indicación del
  tema (velo de pulsado), recortado por la esquina de 4 dp. Sin pulsación larga.
- Esqueleto, relleno propio (sin clave o `Error`) y la caja de la lista y de Favoritos: sin cambios
  (decorativos, sin clic).
- `DetailContent` recibe `onCoverEnlarge: () -> Unit` y lo pasa como `onEnlarge` a su
  `CoverImage`; la lista (`SearchResultsList.kt`) y Favoritos (`FavoriteCard.kt`) no cambian.
- Para devolver el foco al cerrar, `DetailContent` pone un `FocusRequester` en la caja (por
  `modifier`) que le da `DetailScreen`.

### 5g.2 Capa (`common/EnlargedCover.kt`)

- **Imagen:** `rememberAsyncImagePainter(model = key, contentScale = ContentScale.Fit, filterQuality =
  FilterQuality.High)` con `key = coverImageKeyFor(coverIsbn, localCoverId)`: la **misma** clave y
  las mismas opciones que la caja (sin `ImageRequest`, sin tamaño, sin política de caché propia;
  ADR-055, punto 2 A). Acierta en la caché en memoria con la imagen original. `CoverImageKey` no
  sale de este fichero ni de `CoverImage.kt`.
- **Disposición:** caja raíz a pantalla completa, fondo `Color.Black` en los dos temas, también
  detrás de las barras del sistema. Dentro, el área de la imagen con
  `windowInsetsPadding(WindowInsets.safeDrawing)` y `padding(EnlargedMargin)`, imagen centrada con
  `sizeIn(maxWidth = EnlargedMaxWidth, maxHeight = EnlargedMaxHeight)` y `fillMaxSize()`,
  `ContentScale.Fit`: entera, sin recorte, sin borde ni esquina, sin franjas propias. En horizontal o
  con más de 640 dp de ancho, la misma regla (encaja en la altura libre; el tope solo actúa en
  pantallas grandes).
- **X:** `IconButton` de 48 dp con `ic_close` blanco (`Color.White`), arriba al inicio, con
  `windowInsetsPadding(WindowInsets.safeDrawing)` y `padding(4.dp)`, como la tarjeta de socio;
  descripción "Cerrar"; llama a `onClose`.
- **Toques:** en la caja raíz, `pointerInput` con `detectTapGestures(onTap = { onClose() })`, sin
  semántica propia. La capa recibe todos los toques: la ficha de debajo no recibe ninguno.
- **Barras del sistema:** `LightSystemBarIcons()` mientras la capa está compuesta (iconos claros y
  restauración al salir de la composición, al final del fundido de cierre).
- **Fallo:** se recuerda si llegó a pintarse algo (`state.painter != null` en algún momento). Si el
  estado pasa a `Error` y `shouldCloseEnlargedCover(failed = true, anythingPainted)` es cierto,
  `LaunchedEffect` llama a `onClose` (estado 6 del diseño, sin mensaje). Con algo ya pintado, la capa
  no se cierra.
- **Accesibilidad:** raíz con `semantics { paneTitle = "Portada de «{título}»" }`; foco inicial en la
  X (`FocusRequester` y `LaunchedEffect(Unit)`); la imagen con `contentDescription` "Portada de
  «{título}»" (título completo de la ficha); la tecla Escape cierra (`onKeyEvent`/`onPreviewKeyEvent`
  en la raíz). Sin texto visible.

### 5g.3 Pantalla de la ficha (`detail/DetailScreen.kt`)

- Estado en el composable sin estado: `var coverEnlarged by rememberSaveable { mutableStateOf(false) }`
  y `val overlayShown = isCoverOverlayShown(coverEnlarged, state.load)`.
- `LaunchedEffect(state.load is DetailLoadUIState.Content) { if (state.load !is Content)
  coverEnlarged = false }`: tras el cierre del proceso (la ficha vuelve en `Loading`) la capa no se
  recupera; al rotar, el ViewModel sigue en `Content` y la capa sigue abierta.
- `onCoverEnlarge = { coverEnlarged = true }`. Cerrar (X, toque, atrás, Escape o fallo) pone
  `coverEnlarged = false` y, tras cerrar, pide el foco para la caja (si no está compuesta, el foco
  queda donde lo deje el sistema).
- `BackHandler(enabled = overlayShown) { coverEnlarged = false }` (activity-compose, ya dependencia),
  compuesto dentro de la ficha: gana al de `NavDisplay` (ADR-055, hecho 8). Sin
  `PredictiveBackHandler`.
- Composición: un `Box` raíz con el `Scaffold` actual y, encima,
  `AnimatedVisibility(visible = overlayShown, enter = fadeIn(tween(ms)), exit = fadeOut(tween(ms)))`
  con `ms = enlargedCoverFadeMillis(rememberAnimationsEnabled())` (con `0`,
  `EnterTransition.None`/`ExitTransition.None`), que contiene `EnlargedCover` con los datos de
  `(state.load as Content).book`.
- Mientras `overlayShown`, el `Scaffold` lleva `clearAndSetSemantics { }` (fuera de TalkBack) y no
  recibe toques (los recibe la capa). La barra superior, el corazón y el contenido no cambian.

### 5g.4 Textos nuevos (`presentation/src/main/res/values/strings.xml`)

Solo hablados, del diseño aprobado (sección 10); nombres Minor:

| Uso | Texto |
|-----|-------|
| Caja de la ficha con imagen | Ampliar portada |
| Título del panel y descripción de la imagen | Portada de «%1$s» |
| X de la capa | Cerrar (cadena propia de la ficha; no se reutiliza la de "Nueva tarjeta") |

## 5h. Pantalla de Novedades de cómic (paquete `comicnews`) — vigente (2026-12-29)

> Diseño [novedades-comic.md](../design/screens/novedades-comic.md) **Approved** ("M2, apruebo el
> diseño"). Deriva de [ADR-060](adr/ADR-060-fuente-de-novedades-de-comic.md) a
> [ADR-064](adr/ADR-064-portada-y-etiqueta-en-novedades.md), todos Accepted. Contratos:
> `contracts.md`, 3e.

### 5h.1 UIModel y UIState

```kotlin
data class ComicNewsBookUIModel(
    val id: String,
    val title: String,          // shortTitleOf(model.title)
    val author: String?,
    val coverIsbn: String?,
    val localCoverId: String?,
    val isNew: Boolean,
)

data class ComicNewsHeaderUIModel(
    val totalCount: Int?,       // null: only "Cómic de adultos"
    val newCount: Int,          // 0 when totalCount is null
)

data class ComicNewsUIState(
    val header: ComicNewsHeaderUIModel = ComicNewsHeaderUIModel(totalCount = null, newCount = 0),
    val content: ComicNewsContentUIState = ComicNewsContentUIState.Loading,
)

sealed interface ComicNewsContentUIState {
    data object Loading : ComicNewsContentUIState                     // design state 1
    data class Books(                                                 // design states 2 to 6
        val books: List<ComicNewsBookUIModel>,   // never empty, unique ids
        val lastLoadedPage: Int,
        val hasMore: Boolean,
        val nextPage: NextPageUIState = NextPageUIState.Idle,
    ) : ComicNewsContentUIState
    data object Empty : ComicNewsContentUIState                       // design state 9
    data object ListUnavailable : ComicNewsContentUIState             // design state 10
    data class Error(val error: ErrorUIModel) : ComicNewsContentUIState  // design states 7 and 8
}
```

La cabecera va aparte porque llega por otro camino (el estado guardado) y puede cambiar mientras la
lista carga.

Dos piezas pasan a `common/`, sin cambiar su comportamiento, porque las usan dos pantallas (ADR-022):
`NextPageUIState` (hoy en `search`) y `shortTitleOf` (hoy en `favorites`). ADR-057 no cambia: su decisión
es sobre Favoritos, y aquí el corte lo pide el diseño aprobado de esta pantalla.

### 5h.2 UIEvent y Mutation

```kotlin
sealed interface ComicNewsUIEvent {
    data object Shown : ComicNewsUIEvent          // each time the screen enters the composition
    data object LoadNextPage : ComicNewsUIEvent
    data object RetryNextPage : ComicNewsUIEvent
    data object Retry : ComicNewsUIEvent
}

sealed interface ComicNewsMutation {
    data class StatusChanged(val status: ComicNewsStatusModel) : ComicNewsMutation
    data object LoadStarted : ComicNewsMutation
    data class FirstPageLoaded(val page: ComicNewsPageModel) : ComicNewsMutation
    data class FirstPageFailed(val error: ComicNewsError) : ComicNewsMutation
    data object NextPageStarted : ComicNewsMutation
    data class NextPageLoaded(val page: ComicNewsPageModel) : ComicNewsMutation
    data object NextPageFailed : ComicNewsMutation
}
```

Navegación por callback: `onBookClick(id: String)`.

### 5h.3 Reducer y mapper
- `NextPageLoaded` añade al final **sin los `id` ya presentes** (ADR-060). El resto, como la búsqueda.
- `FirstPageFailed`: `Network` y `Source` dan `Error`; `ListUnavailable`, su propio estado.
- `StatusChanged` solo toca la cabecera.

### 5h.4 ViewModels
**`ComicNewsViewModel`** (`MviViewModel`), con los casos de uso de observar, pedir página y marcar vistas:
- en `init`, recoge el estado y pide la página 0. El ViewModel se crea al entrar por primera vez en la
  pestaña, así que la petición nace de una acción del usuario;
- tras cada página cargada, también si la lista está vacía, llama a `markAllSeen` dentro de
  `withContext(NonCancellable)`;
- `Shown` llama a `markAllSeen` solo si la lista ya estaba cargada. Cubre el caso de que la consulta
  diaria termine después que la lista;
- `LoadNextPage`, `RetryNextPage` y `Retry`, con las mismas guardas que la búsqueda (ADR-014).

**`ComicNewsBadgeViewModel`** no es de pantalla: es un `ViewModel` normal, sin `MviViewModel`, con
`val hasUnseen: StateFlow<Boolean>`. En `init` lanza la consulta diaria e ignora su resultado, y recoge
el estado. Lo crea `AppNavigation` fuera de `NavDisplay`, así que vive con la actividad: rotar no repite
la consulta.

### 5h.5 Notas para la pantalla
- `LazyVerticalGrid` con 3 columnas, o 2 solo con fuente de 130 % o más, sea cual sea el ancho (decisión
  del usuario, 2026-12-29: "sí, 3 columnas salvo con letra muy grande"). Función pura con test,
  `comicNewsColumns(fontScale: Float): Int`, con umbral propio de `comicnews` (1,3) y la tolerancia
  `CoverDefaults.FONT_SCALE_EPSILON`. No llama a `shouldStackDetailHeader`: la cabecera de la ficha
  conserva sus dos condiciones (5f.4) y cada regla cambia por separado.
- Clave `id`. Cabecera, "cargando más" y su error ocupan todas las columnas. Estado con
  `rememberLazyGridState()`.
- `LoadNextPage` cuando quedan 5 obras o menos por ver.
- Portada: `CoverSize.NEWS`, que llena la columna en 2:3 (ADR-065) con un máximo de 160 dp de ancho; medidas en
  `CoverDefaults`. Pulsar la celda es pulsar la portada: la caja no tiene toque propio.
- Etiqueta "Nuevo": composable `NewBadge` del paquete `comicnews`, que la celda pasa a `CoverImage` en
  `topStartLabel`; `CoverImage` la coloca a 4 dp de arriba y del inicio de la imagen, o de la caja si no
  hay imagen (ADR-065; 5f.6). Sin altura fija, para que crezca con la fuente. Colores del diseño, sección 4.
- El título ocupa 1 o 2 líneas (`maxLines = 2`, elipsis), sin reservar la segunda (sin `minLines`): el
  autor va justo debajo. Decisión del usuario, 2026-12-29: "hay un espacio entre el título y el autor.
  No quiero ese espacio". El autor, 1 línea, y no se pinta si falta. Las celdas se alinean por arriba,
  así que los autores de una fila pueden quedar a distinta altura.
- El esqueleto tiene las mismas columnas y medidas que la cuadrícula.
- Textos: diseño, secciones 7 y 8. "{n} nuevos" y "{n} cómics" son `plurals`.

## 5i. Obras de un autor (paquete `authorbooks`) y filas de la ficha — vigente (2026-12-29)

> Diseño [mas-de-este-autor.md](../design/screens/mas-de-este-autor.md) **Approved**. Deriva de
> [ADR-066](adr/ADR-066-obras-de-un-autor.md),
> [ADR-067](adr/ADR-067-navegacion-a-las-obras-de-un-autor.md) y
> [ADR-068](adr/ADR-068-lista-de-autor-con-la-obra-de-origen.md), los tres **Accepted** el 2026-12-29.
> Contratos: `contracts.md`, 3f. Esta sección describe el resultado de W7.

### 5i.1 Filas de la ficha (paquete `detail`)

```kotlin
/** [name] is ready to show: "Salman Rushdie". */
data class AuthorLinkUIModel(val id: String, val name: String)

// BookDetailUIModel gains:
/** All linked authors, catalog order. Empty: the section is not shown. */
val authorLinks: List<AuthorLinkUIModel>

// detail/AuthorDisplayName.kt, pure
internal fun authorDisplayName(name: String): String
```

`authorDisplayName`: quita el paréntesis final y los espacios de los extremos; si queda exactamente una
coma y texto a los dos lados, intercambia las partes; en otro caso, lo deja igual. Si no queda nada,
devuelve el original.

- Navegación por callback, no por `UIEvent`: `onAuthorClick(authorId: String, authorName: String)` en las dos
  versiones de `DetailScreen`.
- La sección va al final de `DetailContent`, después de "Resumen" y dentro de `Content`; así no aparece en
  los errores ni en "Ya no está en el catálogo". `DetailSkeleton` no cambia.
- La cabecera sigue mostrando `authors` sin cambios.

### 5i.2 UIModel y UIState (`AuthorBooksUIState.kt`)

```kotlin
sealed interface AuthorBooksUIState {
    data object Loading : AuthorBooksUIState                        // design state 2; initial state
    data class Books(                                               // design states 1, 3 and 4
        val books: List<BookSummaryUIModel>,   // unique ids; empty only while hasMore
        /** Announced total, or null. */
        val announcedCount: Int?,
        val lastLoadedPage: Int,
        val hasMore: Boolean,
        val nextPage: NextPageUIState = NextPageUIState.Idle,
    ) : AuthorBooksUIState {
        /** Real number once the list is complete; the announced one until then. Null: not shown. */
        val shownCount: Int?
            get() = if (hasMore) announcedCount?.coerceAtLeast(books.size) else books.size
    }
    data object Empty : AuthorBooksUIState                          // design state 7
    data class Error(val error: ErrorUIModel) : AuthorBooksUIState  // design states 5 and 6
}
```

El nombre del autor no está en el estado: llega a la pantalla como parámetro desde la clave de
navegación.

### 5i.3 UIEvent y Mutation

```kotlin
sealed interface AuthorBooksUIEvent {
    data object LoadNextPage : AuthorBooksUIEvent
    data object RetryNextPage : AuthorBooksUIEvent
    data object Retry : AuthorBooksUIEvent
}

sealed interface AuthorBooksMutation {
    data object LoadStarted : AuthorBooksMutation
    data class FirstPageLoaded(val page: SearchPageModel) : AuthorBooksMutation
    data class FirstPageFailed(val error: CatalogError) : AuthorBooksMutation
    data object NextPageStarted : AuthorBooksMutation
    data class NextPageLoaded(val page: SearchPageModel) : AuthorBooksMutation
    data object NextPageFailed : AuthorBooksMutation
}
```

### 5i.4 Reducer y ViewModel
- Tras cualquier página cargada: `Empty` si no hay obras y `hasMore` es falso; si no, `Books`.
- `NextPageLoaded` añade al final sin los `id` ya presentes. `announcedCount` es siempre el de la primera
  página. `NextPageFailed` conserva `hasMore`, y con él el número anunciado.
- Las mutaciones de página siguiente fuera de `Books` no cambian el estado.
- `AuthorBooksViewModel` recibe `AuthorId` con inyección asistida (`create(authorId: AuthorId)`) y
  `GetBooksByAuthorUseCase`. Pide la página 0 en `init`: se crea al tocar la fila. Un solo `Job` y las mismas
  guardas que la búsqueda (ADR-014). Volver atrás desde la lista cancela la petición.
- Cada apertura de una lista o de una ficha crea un ViewModel nuevo, que pide sus datos de cero (ADR-067).
  Lo consigue `visitId` en la clave (`navigation.md`, 6d): ni `AuthorBooksViewModel` ni `DetailViewModel` lo
  reciben, y `DetailViewModel` no cambia.

### 5i.5 Notas para la pantalla
- Pasan de `search` a `common`, sin cambiar lo que se ve en la búsqueda (ADR-022): `BookSummaryUIModel` y su
  mapper, `BookCard`, el indicador de "cargando más", su error y la detección del final de la lista.
  `BookCard` gana `showAuthor: Boolean = true`; con `false`, la línea y la lectura en voz alta solo llevan el año.
- El esqueleto y los errores a pantalla completa reutilizan `SearchSkeleton` y `ErrorMessage`: los textos son
  los mismos.
- El número de obras es el primer elemento de la lista y se desplaza con ella. La detección del final no
  debe contarlo como obra. Debe funcionar también con `books` vacío y `hasMore` cierto: pide la página
  siguiente.
- `rememberLazyListState()` dentro de la entrada. Clave de cada tarjeta, `id`.
- Lista vacía: icono de libro existente (`ic_open_book`) y un solo texto, así que `CenteredMessage` admite
  no llevar segundo texto.
- Textos nuevos: los tres de la tabla de 5i.6 y el `plurals` "{N} obras". El resto se reutiliza.

### 5i.6 Qué cambia en W7: la obra de origen y los textos — vigente (2026-12-29)

> [ADR-068](adr/ADR-068-lista-de-autor-con-la-obra-de-origen.md) **Accepted**, opción A. Contratos:
> `contracts.md`, 3f, 4e y 4e.1. Paso W7 de 7.16. Los textos son decisión del usuario, sin ADR.

| Recurso (`strings.xml`; los nombres no cambian) | Antes | Desde W7 |
|---|---|---|
| `detail_section_authors` | Más de sus autores | **Autores** (también con un solo autor) |
| `detail_more_by_author` | Más de %1$s | **Obras de %1$s** |
| `authorbooks_empty` | No hay otras obras de %1$s en la biblioteca | **No hay obras de %1$s en la biblioteca** |

Palabras del usuario, transmitidas literalmente por la sesión principal: "sí, "Autores" y "Obras de Jeph
Loeb"" (los dos primeros) y "acepto ADR-068 y las recomendadas" (el tercero). El título de la lista sigue
siendo solo el nombre del autor.

- `AuthorBooksViewModel` recibe solo `AuthorId` y el caso de uso; su fábrica pasa a `create(authorId: AuthorId)`.
- `AuthorBooksUIState`, `AuthorBooksUIEvent`, `AuthorBooksMutation` y el reducer no cambian de firma ni de
  comportamiento. Cambian dos comentarios: `announcedCount` es el total anunciado, sin descontar nada, y
  `books` ya no se explica por la obra de origen.
- `Empty` se mantiene: la obra de origen puede no tener ejemplares en la biblioteca. Texto, en la
  tabla de arriba.
- La obra de origen es una tarjeta más, sin marca.

### 5i.7 Ordenar por año (W8) — vigente (2026-12-29)

> [ADR-069](adr/ADR-069-orden-por-ano-de-las-obras-de-un-autor.md) **Accepted**. Diseño
> [mas-de-este-autor.md](../design/screens/mas-de-este-autor.md), sección 10, Approved (opción A). Contratos:
> `contracts.md`, 4e.2. Desde W8 cambia lo que 5i.2 a 5i.6 dicen de estos tipos; el resto sigue igual.

```kotlin
/** Order shown in the menu. Converted to and from BookOrderModel in AuthorBooksUIMapper.kt. */
enum class BookOrderUIModel { NEWEST_FIRST, OLDEST_FIRST }

/** The list is being requested again in another order. [count]: number seen before the change, or null. */
data class ReorderUIModel(val count: Int?)

sealed interface AuthorBooksUIState {
    val order: BookOrderUIModel

    /** [reorder] null: first load, without number or order control. */
    data class Loading(
        override val order: BookOrderUIModel = BookOrderUIModel.NEWEST_FIRST,
        val reorder: ReorderUIModel? = null,
    ) : AuthorBooksUIState

    // Books: same fields and shownCount as in 5i.2, plus `order` and:
    /** False with a single book. */
    val showsOrder: Boolean get() = hasMore || books.size > 1

    data class Empty(override val order: BookOrderUIModel) : AuthorBooksUIState

    /** [reorder] not null: the order control stays above the message, without the number. */
    data class Error(
        val error: ErrorUIModel,
        override val order: BookOrderUIModel,
        val reorder: ReorderUIModel?,
    ) : AuthorBooksUIState
}

// AuthorBooksUIEvent gains:
data class ChangeOrder(val order: BookOrderUIModel) : AuthorBooksUIEvent

// AuthorBooksMutation gains:
data class OrderChanged(val order: BookOrderModel) : AuthorBooksMutation
```

**Reducer**
- `OrderChanged`: pasa a `Loading` con el orden nuevo. `reorder.count` es `shownCount` si se viene de `Books`;
  desde `Loading` o `Error`, conserva el que hubiera. Se guarda para que el número no parpadee mientras carga.
- `LoadStarted` (reintentar): `Loading` con el orden y el `reorder` del `Error`.
- `FirstPageLoaded`, `NextPageLoaded` y `FirstPageFailed` conservan el orden; el fallo, también `reorder`.
- `announcedCount` es el de la primera página del orden pedido. Con una sola página, el número no cambia al
  terminar; con varias, vuelve el anunciado hasta llegar al final.

**ViewModel**
- `ChangeOrder` se ignora si es el orden activo, y también en `Empty` y en `Loading` o `Error` sin `reorder`.
  En otro caso: cancela `loadJob`, aplica `OrderChanged` y pide la página 0.
- El orden de cada petición sale de `state.value.order`. No se guarda en ningún otro sitio: al rotar o volver
  de una ficha se conserva; al abrir otra lista, o si Android cierra la app, vuelve a "Más recientes".
- Cambiar de orden con una página siguiente en curso la cancela: su resultado no llega a la lista nueva.

**Pantalla**
- Una sola fila (número y botón) para `Books`, `Loading` con `reorder` y `Error` con `reorder` (aquí sin
  número). En `Books` es el primer elemento de la lista, como hoy el número; en los otros dos va encima del
  esqueleto o del aviso.
- La lista nueva aparece arriba porque `AuthorBooksList` sale de la composición durante la carga. No hace falta
  mover el desplazamiento.
- `DropdownMenu` de Material 3, ya disponible. Que esté abierto es estado local, no del `UIState`. Fila que
  parte en dos líneas con fuente grande (`FlowRow`).
- Textos nuevos: "Más recientes", "Más antiguas" y, para el lector de pantalla, "Ordenar: %1$s" (en
  minúsculas). Iconos nuevos: el de orden del botón y la marca del menú, según el mockup, con su entrada en
  `THIRD_PARTY_NOTICES.md`.

## 5j. Título corto y "Autoría" en la ficha (paquete `detail`) — vigente (2026-12-30)

> Deriva de [ADR-070](adr/ADR-070-titulo-corto-en-la-ficha.md) (**Accepted**), opción A, y de ADR-022.
> Diseño: [ficha.md](../design/screens/ficha.md).

```kotlin
// BookDetailUIModel gains, without default values:
/** shortTitleOf(title); header and top bar. [title] stays complete (enlarged cover description). */
val shortTitle: String
/** creditLinesOf(title), ready to show. Empty: no "Autoría" label. */
val credits: List<String>

// detail/CreditLines.kt, pure
internal fun creditLinesOf(title: String): List<String>
```

- **Dónde vive:** `BookDetailModel.toUIModel()` rellena los dos campos. `creditLinesOf` sale de
  `DetailContent.kt` y recibe el título completo; usa `responsibilityOf`, que sigue en
  `common/ShortTitle.kt`. Los composables no llaman a `shortTitleOf`, `responsibilityOf` ni
  `creditLinesOf`.
- `showDataSection` pasa a `credits.isNotEmpty() || publisher != null || isbns.isNotEmpty()`.
- "Autoría" es el primer elemento de "Datos", antes de Editorial e ISBN.

**Regla de `creditLinesOf`** (la probada por el usuario; no cambia en X1):

1. Sin mención de responsabilidad, lista vacía.
2. Se parte por ";", se recortan los espacios y se descartan las partes vacías. Se quita el punto
   final si va detrás de cuatro letras seguidas (las iniciales y "Jr." conservan el suyo).
3. Cada parte sin coma queda igual. Con coma, el primer caso que se cumpla:
   - lo anterior a la primera coma empieza por minúscula: "{función}: {resto}";
   - lo posterior a la última coma empieza por minúscula: "{función}: {lo anterior}";
   - lo anterior a la primera coma es una sola palabra: "{palabra}: {resto}";
   - en otro caso (lista de nombres), queda igual.
4. La línea empieza por mayúscula.

| Título (parte tras " / ") | Líneas |
|---|---|
| `guion, Séverine Vidal` | `Guion: Séverine Vidal` |
| `Guion, Séverine Vidal` | `Guion: Séverine Vidal` |
| `Frank Miller, guión` | `Guión: Frank Miller` |
| `Jeph Loeb, Tim Sale, guión` | `Guión: Jeph Loeb, Tim Sale` |
| `guion, Jeph Loeb, Tim Sale` | `Guion: Jeph Loeb, Tim Sale` |
| `Jeph Loeb, Tim Sale` | `Jeph Loeb, Tim Sale` |
| `Salman Rushdie ; traducción del inglés por Javier Calvo.` | `Salman Rushdie` y `Traducción del inglés por Javier Calvo` |
| `Jeph Loeb ... [et al.]` | sin cambios |
| `Jeph Loeb, Tim Sale ... [et al.]` | sin cambios |
| `Robert Downey Jr.` | sin cambios (conserva el punto) |
| Sin " / ", `Título /` o solo `;` tras la barra | lista vacía |

**Límite conocido:** `Hergé, Bob de Moor` da `Hergé: Bob de Moor`. No se corrige en X1.

## 5k. Explorar (paquete `explore`) y lista de obras común (paquete `booklist`) — vigente (2026-12-30)

> Deriva de [ADR-071](adr/ADR-071-comics-por-tematica.md), [ADR-072](adr/ADR-072-lista-de-obras-comun.md) y
> [ADR-073](adr/ADR-073-explorar-quinto-destino.md), los tres Accepted. Diseño
> [explorar.md](../design/screens/explorar.md) Approved, con el color A. Contratos: `contracts.md`, 3g.

### 5k.1 Lista común (`booklist`, antes `authorbooks`)
Los tipos de 5i cambian de prefijo: `AuthorBooks…` pasa a `BookList…` (`UIState`, `UIEvent`, `Mutation`,
`ViewModel`, `Screen`, reducer y mapper). El comportamiento de 5i.4 y 5i.7 es el mismo. Los recursos
`authorbooks_*` conservan su nombre.

```kotlin
/** Where the books come from. */
sealed interface BookListSource {
    data class Author(val id: AuthorId) : BookListSource
    data class Theme(val theme: ComicThemeModel) : BookListSource     // step E3
}

enum class BookOrderUIModel { NEWEST_FIRST, OLDEST_FIRST, MOST_POPULAR }   // third value: step E2

/** Orders offered in the menu, in menu order. The first one is the initial order. */
internal val BookListSource.orders: List<BookOrderUIModel>
// Author -> NEWEST_FIRST, OLDEST_FIRST
// Theme  -> MOST_POPULAR, NEWEST_FIRST, OLDEST_FIRST

// BookListViewModel.Factory
fun create(source: BookListSource): BookListViewModel

@Composable
fun BookListScreen(
    title: String,
    emptyText: String,
    orders: List<BookOrderUIModel>,
    cardInfo: BookCardInfo,
    viewModel: BookListViewModel,
    onBookClick: (bookId: String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
)

// common/BookCard.kt: replaces showAuthor
enum class BookCardInfo {
    AUTHOR_AND_YEAR,        // search: one line, "Author · year", as today
    YEAR,                   // books of an author, as today
    AUTHOR_ABOVE_YEAR,      // theme: author on one line with ellipsis, year below
}
```

- Estado inicial: `Loading(order = source.orders.first())`. `order` deja de tener valor por defecto en
  `Loading` y `Books`, para que ninguna lista empiece con el orden de la otra.
- El ViewModel recibe los dos casos de uso y elige con un `when` sobre `source`, en una sola función privada que
  usan la primera página y las siguientes.
- El menú recorre `orders`, nunca `BookOrderUIModel.entries`.
- `AUTHOR_ABOVE_YEAR`: sin autor o sin año, esa línea no se pinta. Conserva "y otros". La lectura en voz alta es la
  de la búsqueda.

### 5k.2 Pantalla Explorar (`explore`)
Sin ViewModel, `UIState` ni eventos: las casillas son fijas y no hay nada que cargar. Es una excepción a los siete
ficheros por pantalla, porque no hay estado que gestionar.

```kotlin
/** Tiles in screen order. [name] is stored in the navigation key: constants are never renamed. */
enum class ComicThemeUIModel(@StringRes val labelRes: Int, @DrawableRes val iconRes: Int)

internal fun ComicThemeUIModel.toModel(): ComicThemeModel

// common/ComicThemeColors.kt: the only place with these colours
@Composable @ReadOnlyComposable
internal fun ComicThemeUIModel.iconColor(): Color

/** 1 with a font of 130 % or more, otherwise 2. */
internal fun exploreColumns(fontScale: Float): Int

@Composable
fun ExploreScreen(onThemeClick: (themeId: String) -> Unit, scrollToTopRequest: Int, modifier: Modifier = Modifier)
```

- **Cuadrícula:** `Column` con `verticalScroll` y una `Row` por fila, con `height(IntrinsicSize.Min)` y las casillas a
  todo el alto. No `LazyVerticalGrid`: son 14 elementos fijos y no iguala el alto de una fila. Ancho máximo
  centrado, como el resto.
- **Posición:** `rememberScrollState()` dentro de la entrada. `scrollToTopRequest`, como las demás pestañas.
- **Color A:** solo el icono, con los valores claro y oscuro de `visual-criteria.md`, sección 1. Fondo
  `surfaceContainer` y texto `onSurface`. La prueba de la variante B queda fuera de este bloque; al estar los
  colores en un solo fichero, será un cambio pequeño.
- **Umbral de 1,3** propio de `explore`, con la tolerancia `CoverDefaults.FONT_SCALE_EPSILON`.
- **Iconos:** los 14 de la sección 3 del diseño, Material Symbols Outlined, sin arcos y con su entrada en
  `THIRD_PARTY_NOTICES.md`. Calavera, huella y flor se toman del repositorio oficial, no del mockup, donde son
  dibujos provisionales. `explore` entra en E5.
- **Accesibilidad:** cada casilla, `Role.Button` y su nombre; icono sin descripción.
- **Textos:** diseño, sección 8.

## 5l. Temáticas en la ficha (paquete `detail`) — vigente (2026-12-30)

> Deriva de [ADR-075](adr/ADR-075-tematicas-en-la-ficha.md) (Accepted) y de
> ADR-022. Diseño [ficha-tematicas.md](../design/screens/ficha-tematicas.md) Approved: estilo E2, posición C.
> Contratos: `contracts.md`, 3h.

```kotlin
// BookDetailUIModel gains, without default value:
/** Comic themes in the order of Explore, unique. Empty: the section is not shown. */
val themes: List<ComicThemeUIModel>

// ComicThemeUIModel, its colours and its mapper move from `explore` to `common`: two screens use them (ADR-022).
// common/ComicThemeUIMapper.kt gains the inverse of toModel():
internal fun ComicThemeModel.toUIModel(): ComicThemeUIModel

// common/ComicThemeColors.kt gains:
/** Soft background of the pill, for the light or dark theme of the system. */
@Composable @ReadOnlyComposable
internal fun ComicThemeUIModel.softColor(): Color

// detail/ThemePills.kt
@Composable
internal fun ThemePills(themes: List<ComicThemeUIModel>, onThemeClick: (themeId: String) -> Unit, modifier: Modifier = Modifier)

// Both versions of DetailScreen, and DetailContent, gain:
onThemeClick: (themeId: String) -> Unit      // name of the ComicThemeUIModel, as in ExploreScreen
```

- **Mapper:** `ComicThemeUIModel.entries.filter { it.toModel() in themes }`: el orden es el de Explorar, no el del
  catálogo.
- **Sin cambios** en `DetailUIState`, `DetailUIEvent`, `DetailMutation`, el reducer ni `DetailViewModel`. Abrir una lista es
  navegación, por callback, como `onAuthorClick`.
- **Mover de paquete** no cambia los nombres de las constantes, que van en la clave de navegación, ni los recursos
  `explore_theme_*`. `ExploreScreen` no cambia a la vista.
- **Posición:** dos elementos de `DetailContent`, título y pills, después de los ejemplares (o de "sin ejemplares") y antes
  de "Datos". No dependen de `copies`. Van dentro de `Content`: no aparecen al cargar ni en los errores.
- **Pills:** `FlowRow` (ya se usa en `BookListScreen`), con 8 dp entre pills y 0 dp entre líneas. Cada una es un `Surface`
  de Material 3 con `onClick` y forma `CircleShape`, con 32 dp de alto **mínimo** en su contenido. Se cuenta con que ese
  `Surface` reserve por sí solo el área táctil de 48 dp; se comprueba en el paso G3. El nombre puede ocupar varias
  líneas, sin elipsis.
- **Color:** fondo `softColor()`, icono `iconColor()` de 18 dp y nombre en `onSurface`, `labelLarge`. Los ocho fondos claros
  y oscuros están en `visual-criteria.md`, sección 1.
- **Accesibilidad:** título, encabezado; cada pill, `Role.Button` con "Ver cómics de la temática {nombre}"; el nombre
  visible y el icono no se leen aparte.
- **Textos nuevos:** `detail_section_themes` ("Temáticas") y `detail_theme_description` ("Ver cómics de la temática %1$s").

## 5m. Filtro de la lista (paquete `booklist`) — vigente (2027-01-01)

> Deriva de [ADR-078](adr/ADR-078-filtros-que-aplica-el-catalogo.md) y [ADR-079](adr/ADR-079-solo-disponibles-en-la-app.md),
> Accepted. Lo marcado `block 2` (la edad) es de Explorar infantil y **no se implementa** en 7.21. Diseño
> [filtro-tematicas.md](../design/screens/filtro-tematicas.md), Approved. Contratos: `contracts.md`, 3i.

```kotlin
enum class ComicOriginUIModel { EUROPEAN, AMERICAN, MANGA }
enum class ComicAudienceUIModel { ADULT, TEEN, CHILDREN }
enum class ChildrenAgeUIModel { UP_TO_5, FROM_6_TO_8, FROM_9_TO_13 }      // block 2

sealed interface YearFilterUIModel {
    data object Any : YearFilterUIModel
    data object LastTwo : YearFilterUIModel
    data object LastFive : YearFilterUIModel
    /** At least one end. Both fields empty is [Any]. */
    data class Custom(val from: Int?, val to: Int?) : YearFilterUIModel
}

/** Applied filters. Null or Any: that criterion is off. */
data class BookListFilterUIModel(
    val origin: ComicOriginUIModel? = null,
    val years: YearFilterUIModel = YearFilterUIModel.Any,
    val audience: ComicAudienceUIModel? = null,
    val age: ChildrenAgeUIModel? = null,                                  // block 2
    val onlyAvailable: Boolean = false,
)

enum class FilterCriterion { ORIGIN, YEARS, AUDIENCE, ONLY_AVAILABLE }    // block 2 adds AGE

/** Options of the panel, pure. Null: the list has no filter (books of an author). */
data class FilterOptionsUIModel(
    val origins: List<ComicOriginUIModel>,                                // empty in MANGA and in children's lists
    val audiences: List<ComicAudienceUIModel>,
    val ages: List<ChildrenAgeUIModel>,                                   // block 2; without UP_TO_5 in comics
    /** Whether to say under the ages why "0 a 5" is missing: only in the "Cómic" tile. */
    val showsComicAgeHint: Boolean,                                       // block 2
)
internal val BookListSource.filterOptions: FilterOptionsUIModel?

// BookListUIState: every state gains
val filter: BookListFilterUIModel
val currentYear: Int

// Books: `books` stays as every loaded book. New, derived:
val visibleBooks: List<BookSummaryUIModel>     // only the available ones if filter.onlyAvailable
val reviewedCount: Int get() = books.size

// BookListUIEvent gains
data class ApplyFilter(val filter: BookListFilterUIModel) : BookListUIEvent
data class RemoveFilter(val criterion: FilterCriterion) : BookListUIEvent
data object ClearFilters : BookListUIEvent                                // "Quitar filtros" of the empty list

// BookListMutation gains
data class FilterChanged(val filter: BookListFilterUIModel) : BookListMutation

// Panel, pure
enum class YearError { NOT_FOUR_DIGITS, OUT_OF_RANGE, BEFORE_FROM }
data class YearErrors(val from: YearError?, val to: YearError?)
internal fun validateYears(from: String, to: String, currentYear: Int): YearErrors
```

**Reducer y ViewModel**
- `FilterChanged` que solo cambia `onlyAvailable` en `Books`, `Loading` o `Empty`: se copia el filtro y se conserva el estado, sin
  pedir nada (`Empty`, desde 2027-01-02: el catálogo ya respondió que no hay obras). En otro caso, también en `Error`: `Loading` con el filtro nuevo y `reorder`, como `OrderChanged`, y se pide la página 0.
- Aplicar el mismo filtro no hace nada. Con otra carga en curso se cancela, salvo si solo cambia `onlyAvailable`.
- Todas las mutaciones conservan `filter` y `currentYear`; el orden y el filtro de cada petición salen del estado.
- "Últimos 2" es desde el año en curso menos 1; "Últimos 5", menos 4, sin extremo final. `currentYear` sale de `Clock`
  al crear el ViewModel.
- Con filtros activos, `ChangeOrder` y el filtro se admiten también en `Loading`, `Error` y `Empty`.

**Solo disponibles**
- No hay bucle en el ViewModel. `LoadMoreEffect` recibe `visibleBooks.size` y `lastLoadedPage`: tras cada página vuelve a mirar si
  falta pantalla por llenar. También debe estar activo en "Buscando disponibles…", con cero visibles.
- Sin visibles y con `hasMore`: "Buscando disponibles…". Sin visibles y sin `hasMore`: "Ninguna de las {M}…". Si falla la página, el
  aviso con "Reintentar".
- "Revisadas {r}" es `reviewedCount`; {M}, `shownCount`.

**Pantalla**
- El panel es un `ModalBottomSheet` de Material 3, ya disponible. Que esté abierto y el borrador de elecciones son estado local
  guardable, no del `UIState`. Los años usan `rememberTextFieldState` (ADR-024) con una transformación de solo 4 cifras.
- `Empty` con filtros de catálogo: "Ningún cómic…" o "Ningún libro con estos filtros". Sin ellos, el texto actual.
- La fila de número, "Filtrar", orden y chips es el primer elemento de la lista, como hoy.
- "Obras de {nombre}" no cambia a la vista.

## 5n. Explorar infantil y su ficha (paquetes `explore`, `booklist` y `detail`) — vigente (2027-01-01)

> Deriva de ADR-076, ADR-077, ADR-080 y ADR-082 (Accepted). Diseño
> [explorar-infantil.md](../design/screens/explorar-infantil.md), Approved.

```kotlin
// common: constants go in the navigation key and are never renamed.
enum class ChildrenThemeUIModel(@StringRes val labelRes: Int, @DrawableRes val iconRes: Int)

// BookListSource gains. Same orders as Theme.
data class Children(val list: ChildrenListModel) : BookListSource

enum class ExploreSide { COMICS, CHILDREN }

// common: where a theme tile or pill leads. Replaces onThemeClick(themeId) in Explore and in the detail.
sealed interface ThemeTargetUIModel {
    data class Comics(val theme: ComicThemeUIModel) : ThemeTargetUIModel
    data class Children(val theme: ChildrenThemeUIModel) : ThemeTargetUIModel
    data class ChildrenComics(val theme: ComicThemeUIModel) : ThemeTargetUIModel
}

// BookDetailUIModel.themes becomes, in the order of the pills and without repeated names:
val themes: List<ThemeTargetUIModel>
```

- **Explorar:** el lado es `rememberSaveable`, inicial `COMICS`, con un `ScrollState` por lado. Sin ViewModel. Si Android cierra la
  app en segundo plano y la restaura, vuelve el mismo lado con el resto del camino (ADR-025); al abrirla de nuevo, "Cómics".
- **Mapper de la ficha:** no infantil: `Comics`, como hoy. Infantil: las de cómic en su orden y después las infantiles que
  falten. "Aventuras" y "Humor" se unen en `Children`, en el sitio de la de cómic. Las demás de cómic, `ChildrenComics`,
  salvo las que no tienen `hasChildrenList` ("Erótico"), que se omiten (ADR-082).
- Dos temáticas se unen por pareja fija (`ADVENTURE`, `HUMOR`), no comparando textos.
- `SingleChoiceSegmentedButtonRow` de Material 3, ya disponible. Iconos nuevos con las reglas de 5k.2.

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

### 7.7 Tarjeta de socio y barra de tres elementos (bloque `feature/member-card`)

**Estado: Vigente (2026-12-11).** ADR-041 a ADR-045 Accepted (opción A en todos); palabras
del usuario, transmitidas literalmente por la sesión principal: "Recomendadas." y "Voy a
salir y no voy a estar en media hora, desarrolla todo para que pueda probar a la vuelta, no
quiero que haya bloqueos". Origen: diseño aprobado
([tarjeta-de-socio.md](../design/screens/tarjeta-de-socio.md) y
[visual-criteria.md](../design/visual-criteria.md), sección 5; Approved 2026-12-11, altura
de la barra provisional). Palabras del usuario: "Apruebo el diseño. Quiero que se haga en
una nueva rama." Contratos: `contracts.md`, 3c y 4c. Modelos: 5d y 5e. Navegación:
`navigation.md`, 6b. **Sin decisiones pendientes: M1 a M14 listos para el developer.**

**Estado del bloque (2026-12-11): M1 a M14 implementados** en la rama `feature/member-card`
(M14 incluido; ya no es opcional en la práctica) **y probados por el usuario en
dispositivo**. Palabras del usuario, transmitidas literalmente por la sesión principal:
"Acabo de probar y está todo perfecto. Actualiza la documentación necesaria, haz commit, push
y crea PR." La altura de la barra (opción 3 de ADR-045: 64 dp, etiquetas de 11 sp) queda
**confirmada** por el usuario tras probarla en el móvil; la decisión de ADR-045 no cambia.
Las comprobaciones manuales de abajo cuentan como probadas por el usuario en lo que cubrió
esa prueba general; no se registra un resultado fila por fila (las filas opcionales con
`adb`, 14 y 18, no consta que se hicieran).

**Rama.** Bloque nuevo (ADR-026) en la rama **`feature/member-card`**, creada por la sesión
principal desde `main` (que ya contiene favoritos, reordenar, tarjeta de varios bloques y
K1). La PR se abre contra `main` al terminar el bloque.

**Requisitos antes de empezar:** cumplidos.
- ADR-041 a ADR-045 Accepted; diseño Approved.
- Huecos de diseño (sin espacio al guardar, sustituir la imagen en el estado 5, límite al
  guardar): fijados por el designer como decisiones Minor en `tarjeta-de-socio.md`
  (sección 6, "Casos añadidos", y sección 9) y recogidos en 5d.6 y 5e.6, a confirmar en la
  revisión del bloque.
- Sin HTML del OPAC (no hay red ni parser) y sin dependencias ni versiones nuevas, salvo
  declarar `activity-compose` en `:presentation` (ADR-042, entrada del catálogo existente).

**Dependencias entre pasos** (el orden de la tabla las respeta; es el orden recomendado):

| Paso | Necesita |
|------|----------|
| M1 | Nada |
| M2 | M1 |
| M3 | M1 (y el `@IoDispatcher` de M2) |
| M4 | M2 y M3 |
| M5 | M1 |
| M6 | M5 y M4 (el `@HiltViewModel` exige que el grafo de Hilt de `:app` tenga el `@Binds` de `MemberCardRepository`; si no, `./gradlew` falla) |
| M7 | M1 |
| M8 | M7 y M4 (mismo motivo que M6) |
| M9 | Nada de este bloque (solo navegación existente) |
| M10 | M6 |
| M11 | M10 |
| M12 | M8 y M10 (`common/StoredImage.kt` y el lanzador) |
| M13 | M9, M10, M11 y M12 |
| M14 | M13 |

**Decisiones conservadoras del architect para ambigüedades residuales** (no cambian nada
visible; Minor, reversibles con una línea):
- Nombres de fichero de imagen: un UUID aleatorio sin extensión (`BitmapFactory` no la
  necesita); los pendientes, igual en su directorio.
- `FakeMemberCardRepository` genera ids `"card-1"`, `"card-2"`… en orden de alta.
- Un formato que `BitmapFactory` no sepa decodificar en el dispositivo (por ejemplo, HEIF
  en versiones antiguas) es `ImageUnreadable`, como cualquier otro archivo ilegible.
- El `@IoDispatcher` es un calificador nuevo en `data.di`, junto al de `DefaultDispatcher`
  existente, con `Dispatchers.IO`.
- `MemberCardImageScreen` va en el paquete `membercardimage` (un solo fichero).
- Si una tarjeta se borra mientras su imagen se sustituye, gana el borrado: la sustitución
  devuelve `NotFound` y no deja ficheros (4c).

**Decisiones Minor tomadas durante el bloque** (developer o reviewer; no cambian contratos
públicos ni nada visible; aceptadas con el bloque, 2026-12-11):
- `DefaultMemberCardRepository` es `@Singleton` y protege con un único `Mutex` las
  operaciones que tocan ficheros (`prepareImage`, `addCard`, `replaceImage`, `deleteCard`)
  junto con su limpieza de huérfanos, para que una limpieza no borre un fichero recién
  promovido por otra operación ni `prepareImage` vacíe los pendientes bajo un guardado en
  curso. El cerrojo se toma de forma cancelable; las escrituras van en `NonCancellable`.
  `renameCard` y la última vista no lo toman.
- El repositorio limpia los pendientes tras cada alta, sustitución o borrado con éxito
  (`deleteUnreferenced` sin `keep`, 4c) y siempre borra el fichero pendiente consumido;
  `prepareImage` vacía los pendientes al empezar (`newPendingFile`).
- `NewMemberCardUIState.canSave(name)` (5e.1) e `isValidCardName(text)`
  (`membercards/MemberCardNameRules.kt`, 5d.7): funciones puras con el criterio de
  `MemberCardRules.normalizeName`, con tests.
- Campos de nombre con `InputTransformation.maxLengthTrim` (5d.7 y 5e.6) y "Tarjeta N"
  formateado con `Locale.ROOT` (5e.6).
- Filtro del primer valor del pager, `cardShownIds` (5d.7).

**Orden.** De la capa más baja a la más alta (ADR-021). La barra (M9) va en **su propio
paso**, antes de la navegación: se revisa aislada y, si el usuario cambia de altura tras
probarla, el cambio es un commit de constantes en `navigation/BottomBarDefaults.kt`. Las
pantallas (M10 a M12) se escriben sin conectar a la navegación (como F7); se ven en el
dispositivo desde M13. Cada icono entra en el paso que lo usa, con su comentario de origen y
su entrada en `THIRD_PARTY_NOTICES.md` en el mismo commit (`conventions.md`, "Recursos
gráficos").

| Paso | ADR | Contenido | Criterios de aceptación | Tests |
|------|-----|-----------|-------------------------|-------|
| M1. Dominio | 041, 043 | `:domain` según `contracts.md` 3c: `MemberCardId`, `MemberCardModel`, `PreparedImageModel`, `MemberCardRules` (`MAX_CARDS`, `MAX_NAME_LENGTH`, `normalizeName`), `MemberCardError`, `MemberCardRepository` y los 8 casos de uso. `testFixtures`: `FakeMemberCardRepository` y `aMemberCardModel()` | Solo `:domain`; ninguna dependencia nueva; `:presentation` y `:data` siguen compilando (nadie implementa aún la interfaz) | `normalizeName`: vacío, solo espacios, recorte, 24 y 25 caracteres, interior con espacios. `AddMemberCardUseCase` y `RenameMemberCardUseCase`: `InvalidName` sin llamar al repositorio; nombre recortado al repositorio. El resto: reenvío. El *fake*: límite de 5 y orden de alta |
| M2. Persistencia local y copias de seguridad | 041 | `:data` (`contracts.md` 4c): `MemberCardsDatabase` (versión 1, `member_cards.db`, JSON del esquema subido), entidades, DAO (con la `@Transaction` de `insertIfBelowLimit`), `MemberCardsLocalDataSource` y su implementación; `MemberCardDirectories`, `MemberCardImageStore` y su implementación (`java.io`); en el `@Module`: base de datos, DAO, directorios, `@IoDispatcher` y los `@Binds` de la fuente y el almacén. `:app`: reglas `<exclude>` de `member_cards.db`, `-wal`, `-shm` y `-journal` en `backup_rules.xml` y en `<cloud-backup>` y `<device-transfer>` de `data_extraction_rules.xml` | `favorites.db` y su JSON **sin cambios** (`git diff` vacío en `data/schemas/…FavoritesDatabase`); `Context` solo en `@Provides`; ningún `android.*` en el almacén de ficheros; ningún `<include>` en los XML | Almacén con `TemporaryFolder`: `newPendingFile` vacía las pendientes; `promote` mueve con nombre nuevo y el original desaparece; `delete` idempotente; `deleteUnreferenced` (deja los referenciados y `keep`). El DAO sin tests (ADR-034) |
| M3. Preparador de la imagen | 043 | `sampleSizeFor`, `MAX_LONG_SIDE_PX`, `MAX_PIXELS`, `UnreadableImageException`, `MemberCardImagePreparer` y `AndroidMemberCardImagePreparer` (`contracts.md` 4c); `@Provides` del `ContentResolver`; `@Binds` del preparador | `android.content.ContentResolver`, `android.net.Uri`, `android.graphics.Bitmap` y `BitmapFactory` **solo** en `AndroidMemberCardImagePreparer`; ninguna recompresión si `inSampleSize == 1`; PNG si es mayor; el `Bitmap` se recicla | `sampleSizeFor`: la tabla de `contracts.md` 4c. El preparador Android sin tests (framework); se prueba a mano tras M13 |
| M4. Repositorio | 041, 043 | `DefaultMemberCardRepository` y su `@Binds`; conversión `toModel()`; función auxiliar de errores; `FakeMemberCardsLocalDataSource` y `FakeMemberCardImagePreparer` en `:data/src/test` | Excepciones solo con tipos concretos y `CancellationException` relanzada (ADR-011); todo el trabajo de ficheros en el `@IoDispatcher` | Con fuente *fake*, almacén real (`TemporaryFolder`) y preparador *fake*: orden y `imagePath`; `prepareImage` correcto, `ImageUnreadable` (sin fichero pendiente) y `StorageFailed`; `addCard` correcto, con 5 (`LimitReached`, sin fila y sin fichero promovido), sin la imagen preparada (`ImageUnreadable`); `renameCard` y `NotFound`; `replaceImage` correcto (fichero anterior borrado, nombre y posición iguales), ilegible (la tarjeta no cambia) y `NotFound` (promovido borrado); `deleteCard` (fila y fichero) e idempotente; última vista (guardar, leer, id ausente → `null`); huérfanos borrados tras alta, sustitución y borrado |
| M5. Estado de Tarjeta de socio | 041, 044 | `MemberCardUIModel`, `MemberCardsDialogUIModel`, `MemberCardsUIState`, `MemberCardsUIEvent`, `MemberCardsMutation`, mapper y `reduce` (5d.1 a 5d.5) | Reducer puro y exhaustivo; ningún tipo de `:domain` en el `UIState` | Mapper. Reducer, una prueba por fila de 5d.5: primera carga con última vista presente, ausente y `null`; de vacío a una; alta con varias (la nueva); borrar la del medio (la de la derecha), la última (la de la izquierda) y la única (`Empty`); `CardShown` de id ausente; diálogos (incluido `LimitDialogShown` con `canAdd`) y su limpieza al desaparecer la tarjeta; `replacingCardId` |
| M6. ViewModel de Tarjeta de socio | 041 | `MemberCardsViewModel` (5d.6) | Solo casos de uso en el constructor; escrituras en `NonCancellable` | Con `FakeMemberCardRepository`: `Loading` → `Empty` / `Content`; abre en la última vista; `CardShown` guarda la última vista (también si ya era la actual); borrar solo tras `ConfirmDelete` del mismo id, cierra el diálogo y la contigua aparece al emitir; renombrar; `ReplaceImage` con éxito y con fallo (`replacingCardId` vuelve a `null`) y una segunda `ReplaceImage` en curso ignorada; `AddBlocked` |
| M7. Estado de Nueva tarjeta | 041, 042, 043 | `NewMemberCardImageUIModel`, `NewMemberCardUIState`, `NewMemberCardUIEvent`, `NewMemberCardMutation`, `reduce` y `firstFreeCardNumber` (5e.1 a 5e.4) | Reducer puro y exhaustivo | Reducer, una prueba por fila de 5e.4. `firstFreeCardNumber`: sin tarjetas → 1; "Tarjeta 1" y "Tarjeta 3" → 2; nombres que no siguen el formato no cuentan; "Tarjeta 1 " (con espacio) no cuenta |
| M8. ViewModel de Nueva tarjeta | 041, 042, 043 | `NewMemberCardViewModel` con inyección asistida (5e.5) | Sin campos privados de datos; guardar en `NonCancellable` | Prepara al crearse; `ChangeImage` cancela la preparación anterior (el resultado viejo no llega al estado); `Save` ignorado sin `Ready`, mientras guarda y tras guardar; `Save` correcto → `isSaved`; `LimitReached` → diálogo; `StorageFailed` en preparar y en guardar; dos `Save` seguidos → una sola llamada |
| M9. Barra inferior propia (dos pestañas) | 045 | `navigation/BottomBarDefaults.kt` (constantes de ADR-045, opción 3) y `navigation/AppBottomBar.kt`; `TopLevelScaffold` usa `AppBottomBar` en lugar de `NavigationBar`. Todavía **sin** botón central | Mismo comportamiento que hoy (selección, reselección, colores de `visual-criteria.md` 5) con 64 dp, etiqueta de 11 sp y pastilla de 56 × 28 dp; semántica de pestaña (`Role.Tab`, `selected`) y ondulación; `heightIn` para fuente grande; márgenes del sistema con `NavigationBarDefaults.windowInsets`; altura, etiqueta y pastilla solo en `BottomBarDefaults.kt` | Ninguno (UI). Comprobación manual (tabla) |
| M10. Pantalla Tarjeta de socio | 042, 043 | `MemberCardsScreen` con y sin estado (5d.7, sin diálogos): esqueleto, vacío, una y varias tarjetas con `HorizontalPager`, puntos, nombre, botones "Cambiar nombre" y "Borrar" (envían `RenameClicked`/`DeleteClicked`), "+" en la barra superior, los dos lanzadores del selector, `common/StoredImage.kt` con los estados 5 y 6. `implementation(libs.androidx.activity.compose)` en `:presentation`. Iconos nuevos con comentario de origen y entrada en `THIRD_PARTY_NOTICES.md`: `ic_barcode` (Material Symbols, `barcode_24px.svg`, sección nueva "Material Symbols"; lienzo de 960, por ejemplo con `viewportWidth/Height = 960` y un `<group android:translateY="960">` para no tocar la geometría), `ic_add`, `ic_edit`, `ic_delete` (Material Icons, Filled; el developer comprueba que no tienen arcos y, si los tienen, los convierte). `ic_close` ya existe. Cadenas del diseño (sección 9) que use la pantalla. Sin conectar a la navegación | Textos exactos del diseño; ningún tipo de `:domain` en la pantalla salvo `MemberCardRules.MAX_CARDS` si hiciera falta; sin `takePersistableUriPermission`; `./gradlew lint` sin avisos (`UnusedResources` incluido) | Ninguno (UI) |
| M11. Diálogos de Tarjeta de socio | 041 | Límite (estado 7), borrar (estado 8, foco inicial en "Cancelar") y cambiar nombre (campo con `rememberTextFieldState`, máximo 24, "Guardar" desactivado si queda en blanco) según 5d.7. Cadenas | Ninguna `Mutation` ni evento nuevos; textos exactos | Ninguno (UI) |
| M12. Pantalla Nueva tarjeta | 042, 043 | `NewMemberCardScreen` (5e.6): vista previa, preparando, ilegible, campo con valor por defecto, ayuda y contador, "Cambiar imagen", "Guardar", diálogo del límite y diálogo "No se pudo guardar" (evento `NoSpaceDialogDismissed`, añadido en M7/M8). Cadenas | Campo sin foco inicial; el valor por defecto se pone una sola vez; textos exactos de la sección 9 del diseño (incluido "No se pudo guardar" / "No hay espacio para guardar la tarjeta. Libera espacio e inténtalo de nuevo." / "Entendido") | Ninguno (UI) |
| M13. Navegación: tercer destino y botón central | 044, 045 | `navigation.md` 6b: claves `MemberCards` y `NewMemberCard`, `TopLevelTab.MEMBER_CARDS` (en orden de barra), tercera pila con sus decoradores, entradas, `selectTab` y `NavDisplay`; botón central de 48 dp en `AppBottomBar` (`primary`/`onPrimary` explícitos, anillo interior al estar seleccionado, capa del 10 % al pulsar, descripción "Tarjeta de socio"). `onImageClick` sin destino hasta M14. Cadena de la descripción | Atrás desde la tarjeta → Búsqueda (también desde Favoritos); botón central sin efecto en la tarjeta; reselección de Búsqueda y Favoritos como antes | Ninguno (UI). Comprobación manual del bloque (tabla) |
| M14. Imagen ampliada (opcional) | 044 | Clave `MemberCardImage`, su entrada y `MemberCardImageScreen` (5e.7); `onImageClick` la abre | Zoom de 1× a 4× sin librería; sin barras de la app; atrás vuelve a la tarjeta | Ninguno (UI) |

M14 es opcional según el diseño ("no imprescindible para la v1"); si el usuario lo descarta,
el bloque termina en M13 y tocar la imagen no hace nada.

Comprobación manual del paso M9 (la anota el usuario en la revisión del bloque; es la
prueba de la altura provisional):

| # | Acción | Resultado esperado |
|---|--------|--------------------|
| 1 | Abrir la app | Barra de 64 dp (más baja que antes), etiquetas de 11 sp, pastilla de 56 × 28 dp en Búsqueda; colores como antes |
| 2 | Cambiar de pestaña y volver a tocar la activa | Cambio como antes; la lista vuelve al principio al tocar la activa |
| 3 | Navegación por gestos y por tres botones | El margen del sistema queda debajo de la barra, sin hueco doble |
| 4 | Tocar el campo de Búsqueda | El teclado tapa la barra; sin hueco encima del teclado |
| 5 | Fuente al 200 % | Las etiquetas crecen y la barra con ellas; nada se corta |
| 6 | Tema oscuro | Mismos roles de color |
| 7 | Decisión del usuario | Opción 3 confirmada, o cambio a la 1 o la 2 (cambio de diseño; si es la 1, solo `BottomBarDefaults.kt`). **Resultado (2026-12-11): opción 3 confirmada por el usuario tras probarla en el móvil** |

Comprobación manual del bloque tras M13 (y M14):

| # | Paso | Acción | Resultado esperado |
|---|------|--------|--------------------|
| 1 | M13 | Tocar el botón central desde Búsqueda y desde Favoritos | Se abre la tarjeta con la barra visible; solo el círculo marcado (anillo); Búsqueda y Favoritos sin pastilla |
| 2 | M13 | En la tarjeta, tocar de nuevo el botón central | No pasa nada |
| 3 | M13 | Atrás en la tarjeta, habiendo llegado desde Favoritos | Va a Búsqueda; Favoritos conserva su estado |
| 4 | M10 | Sin tarjetas | Estado vacío con el icono, los textos y "Elegir una imagen" |
| 5 | M10, M3 | "Elegir una imagen": navegar por carpetas, solo imágenes; cancelar | El selector del sistema muestra carpetas y filtra imágenes; al cancelar, nada cambia |
| 6 | M12, M3 | Elegir una captura de pantalla | "Nueva tarjeta" sin barra, vista previa entera, nombre "Tarjeta 1", sin teclado |
| 7 | M12 | Guardar | Vuelve a la tarjeta y se ve la nueva |
| 8 | M12, M3 | Elegir una foto grande de la cámara (más de 16 MP si la hay) y un archivo que no sea imagen o esté dañado | La foto se ve entera (reducida); el otro muestra "No se pudo abrir esa imagen…" y "Guardar" desactivado |
| 9 | M10 | Con 2 o más tarjetas, deslizar | Cambia la tarjeta, el nombre y el punto activo; en los extremos se detiene |
| 10 | M6 | Cerrar la app del todo y abrir la tarjeta | Se ve la última tarjeta mostrada |
| 11 | M11 | Cambiar nombre (vacío, 24 caracteres) | "Guardar" desactivado en blanco; no deja pasar de 24; el nombre cambia |
| 12 | M11 | Borrar la tarjeta del medio, la última y la única | Confirmación; se ve la de la derecha, la de la izquierda y el estado vacío |
| 13 | M11 | Con 5 tarjetas, "+" | Diálogo "Máximo de tarjetas" |
| 14 | M10 | Borrar con un gestor de archivos no es posible (privado); en su lugar, con `adb shell run-as` (opcional) borrar el fichero de una tarjeta | Estado 5 con "Elegir otra imagen"; al elegir otra, la tarjeta conserva nombre y posición |
| 15 | M8, M12 | Rotar en "Nueva tarjeta" con el nombre editado y en la tarjeta con un diálogo abierto | Se conservan la imagen, el nombre y el diálogo |
| 16 | M14 | Tocar la imagen; pellizcar; X y atrás | Pantalla completa sin barras de la app (las del sistema siguen visibles, con iconos claros; sin modo inmersivo); zoom hasta 4×; vuelve a la tarjeta |
| 17 | M14 | Con una captura real, ampliar el código y escanearlo con otro móvil o un lector | Se lee (la legibilidad depende de la captura, diseño sección 5) |
| 18 | M2 | (Opcional, con `adb`) `adb shell bmgr backupnow <paquete>` y revisar la copia, o `run-as … ls databases no_backup` | `member_cards.db*` y las imágenes no están en la copia; nombres de los ficheros auxiliares de SQLite como en las reglas |

### 7.8 Portadas en la lista y en la ficha (bloque `feature/covers`) — LISTO

> **2026-12-17:** C1 a C8 hechos. Ampliación en 7.8.1: C9 hecho (ADR-050 Accepted; sustituye
> la lectura del hueco Qlees de C3 y `coverIsbnFor` de C4); **C10, C11 y C12 LISTOS** (ADR-051
> Accepted); **C13 LISTO** tras C12 (el usuario mantiene el diseño Approved, 2026-12-17). Las filas C3 y C4 de
> abajo se conservan como registro de lo hecho.

**Estado: LISTO para el developer (2026-12-17).** Requisitos cumplidos:
[ADR-046](adr/ADR-046-portadas-en-lista-y-ficha.md),
[ADR-047](adr/ADR-047-libreria-de-imagenes-para-portadas.md) (Coil 3.6.3) y
[ADR-048](adr/ADR-048-politica-de-red-de-las-portadas.md) (caché en disco de 20 MB)
**Accepted**; diseño [portadas.md](../design/screens/portadas.md) **Approved** (2026-12-17,
"Recomendadas las tres, apruebo el diseño"). Sin decisiones de arquitectura abiertas que
bloqueen el bloque. La spec (caché de imágenes y envío de IP e ISBN a CEGAL) la actualiza el
usuario en `docs/product/`; no es tarea del developer y no bloquea.

- **Rama:** `feature/covers`, nueva desde `main`.
- **Orden:** C1 → C2 → C3 → C4 → C5 → C6 → C7 → C8, un paso por tarea; cada paso empieza
  solo con el anterior aprobado por el reviewer (CLAUDE.md, "Implementation workflow").
- **Done en cada paso** (CLAUDE.md): `./gradlew` compila, los tests unitarios pasan y
  `./gradlew lint` sin errores ni avisos. Ningún paso deja el proyecto sin compilar: si un
  campo nuevo obliga a tocar llamadas existentes, el mismo paso las ajusta con el valor
  indicado.
- **HTML del OPAC:** ya guardado (`search-keyword-frank-miller.html`, `search-quijote.html`,
  `detail-1803751.html`); no hace falta guardar más para el parser.
- Contratos: `contracts.md`, 3d. Modelos y composables: 5f. Reglas: `conventions.md`,
  "Portadas".

| Paso | Ámbito | Contenido | Tests |
|------|--------|-----------|-------|
| C1. Dependencias | Base común | Versión `coil = "3.6.3"` en `libs.versions.toml` (ADR-047) y tres alias: `io.coil-kt.coil3:coil-compose` en `:presentation`; `io.coil-kt.coil3:coil-core` y `io.coil-kt.coil3:coil-network-okhttp` en `:data`; `coil-core` en `:app` (hecho; en C5, ADR-049 lo cambia por `io.coil-kt.coil3:coil`, alias `coil`). Todas como `implementation`. Nada más (ni `coil-gif`, ni `coil-svg`, ni `coil-network-cache-control`, ni código). Comprobar además que el manifiesto fusionado de `:app` no gana ningún permiso nuevo (`app/build/intermediates/merged_manifest/…` o el informe de fusión). **Condición del usuario (ADR-047, Decisión):** si Coil 3.6.3 no encaja con OkHttp 5.5.1, Kotlin 2.4.21 o la Compose de la BOM 2026.12.00, si `./gradlew` o `./gradlew lint` dan cualquier aviso o error nuevo, o si aparece un permiso nuevo, el developer **se detiene**, lo anota en `docs/open-questions.md` con el aviso o error exacto, no suprime nada y no cambia de versión ni de librería; la sesión principal pide alternativas muy conocidas y usadas al architect y las presenta al usuario como Important | Ninguno nuevo; los existentes siguen pasando (compila, lint limpio) |
| C2. Dominio | Base común | `coverIsbn: String?` (sin valor por defecto) en `BookSummaryModel` y `BookDetailModel`; `CoverImageKey` en `domain.model` (`contracts.md`, 3d). Para que compile: las conversiones actuales de `:data` pasan `coverIsbn = null` (C4 las sustituye), los datos de prueba de `testFixtures` (`aBookSummaryModel()`, `aBookDetailModel()`, …) ganan `coverIsbn: String? = null` como parámetro, y cualquier otra construcción de estos modelos (fakes, tests) pasa `null` | Los existentes siguen pasando |
| C3. Parser | Base común | `coverSlotIsbn: String?` en `SearchResultDto` y `BookDetailDto`; lectura del atributo `class` del hueco en `parseSearchResults` (`span[id^=qlees-thumbnail]` dentro de `td.bibliocol`) y en `parseBookDetail` (`div#bookcover span[id^=qlees-thumbnail]`); `BookDetailDto.toSearchResultDto()` lo copia. El valor es crudo (sin validar: eso es C4) | Con `search-keyword-frank-miller.html` (huecos Qlees y locales, p. ej. `qlees-thumbnail6` → `"9788496874213"`, `local-thumbnail2` → `null`) y `detail-1803751.html` (`"9788432236372"`); hueco ausente → `null`, nunca `SourceException`; `toSearchResultDto()` copia el campo |
| C4. Datos | Base común | En `data.model`: `normalizeCoverIsbn`, el interruptor `COVERS_ENABLED = true` y `coverIsbnFor(slot, enabled)`; en `data.cover`: `cegalCoverUrl` (`contracts.md`, 3d). `SearchResultDto.toModel()` y `BookDetailDto.toModel()` rellenan `coverIsbn = coverIsbnFor(coverSlotIsbn)` en lugar del `null` de C2 | Tabla de casos de `contracts.md`, 3d, para `normalizeCoverIsbn`; `cegalCoverUrl("9788496874213")` → `https://static.cegal.es/imagenes/marcadas/9788496/978849687421.gif`; `coverIsbnFor(válido, enabled = false)` → `null`; conversiones con hueco válido, inválido y ausente |
| C5. Cliente de imágenes | Base común | En `data.cover`: `FailedCoverUrls` (con `@Singleton`), `CoverResponseInterceptor` (con `fillerSize` y `fillerMd5` con valor por defecto, solo para los tests; producción usa los valores por defecto) y `CoverImageKeyMapper`; alias nuevo `coil` (`io.coil-kt.coil3:coil`, versión `coil`) en `libs.versions.toml` y `:app` declara `implementation(libs.coil)` en lugar de `libs.coil.core` (ADR-049; si no compila, las dos; Minor en el informe); en `data.di`: `CoverImageModule` con el `@Provides @Singleton` del `ImageLoader`, que construye dentro el `OkHttpClient` de imágenes (sin exponerlo como binding: no choca con el `OkHttpClient` del OPAC) con todo lo de `contracts.md`, 3d ("Cliente de imágenes"): `UserAgentInterceptor` de `AppInfo`, `CoverResponseInterceptor` como interceptor de aplicación, `followRedirects(false)`, `Dispatcher` con `maxRequestsPerHost = 4`, `Cache(File(cacheDir, "covers"), 20 MB)`, **timeouts por defecto** (ADR-048, punto 1: no se llama a ningún `*Timeout`); `ImageLoader` con `diskCache(null)`, caché en memoria por defecto, `OkHttpNetworkFetcherFactory(callFactory = { client })` y el `Mapper`. En `:app`, `LibraryCatalogApplication` implementa `SingletonImageLoader.Factory` y devuelve un `dagger.Lazy<ImageLoader>` inyectado (nada se construye al arrancar). Sin permisos nuevos | Interceptor sobre una cadena de OkHttp sin red: un `OkHttpClient` de test con `CoverResponseInterceptor` y, detrás, un interceptor que devuelve respuestas fijas. Casos: portada válida (200, `image/gif`, 30 KB) pasa; relleno (3.963 bytes y md5) → "sin portada" y URL en fallidos; 3.963 bytes con otro md5 → pasa; 403, 404, 301, 500, `text/html`, cuerpo > 1 MB → "sin portada"; URL ya fallida → "sin portada" sin llegar al interceptor de detrás; URL de otro host o `http` → "sin portada" sin llegar; `IOException` de detrás → relanzada y URL en fallidos. `FailedCoverUrls`: añadir y consultar. Sin peticiones reales. El `@Module`, el `Mapper` y la `Application`, sin test (Android) |
| C6. Estado | Búsqueda y ficha | `coverIsbn: String?` en `BookSummaryUIModel` y `BookDetailUIModel` (5f.1); los mappers lo copian; las construcciones existentes de estos `UIModel` (tests, `@Preview`) pasan `null`. Sin cambios visibles | Mappers: copian `coverIsbn` (valor y `null`) |
| C7. Lista | Búsqueda | `common/CoverDefaults.kt`, `common/AnimationsEnabled.kt` (y `rememberShimmerProgress` pasa a usarlo, mismo comportamiento), `common/CoverImage.kt` con `ic_open_book.xml` (5f.2), la tarjeta de resultado con portada y el esqueleto de la lista (5f.3), según el diseño Approved | `shouldFadeCover`: las 8 combinaciones (solo cierto con esqueleto mostrado, sin caché de memoria y animaciones activas). El resto es UI, sin test unitario |
| C8. Ficha | Ficha | `detail/DetailHeaderLayout.kt` (`shouldStackDetailHeader`), la cabecera con portada lado a lado o apilada y el esqueleto de la ficha con el hueco (5f.4), según el diseño Approved | `shouldStackDetailHeader`: 360 dp y 1,0 → lado a lado; 319 dp → apilada; 320 dp → lado a lado (339 y 340 dp hasta el 2026-12-30); 1,15 → lado a lado; 1,3 → apilada; 2,0 → apilada. El resto es UI, sin test unitario |

**Lo que el developer no decide (y si lo necesita, se detiene y lo anota):** versiones,
dependencias o permisos distintos de C1 y del alias `coil` de C5 (ADR-049); valores de `CoverDefaults` distintos de 5f.1;
cualquier texto nuevo; tiempos de espera del cliente de imágenes (ADR-048, punto 1); usar
`AsyncImage`, `SubcomposeAsyncImage` o `crossfade` de Coil en lugar de 5f.2. Nombres de
ficheros y símbolos `internal` no fijados aquí, orden y formato son Minor (CLAUDE.md).

**Criterio de aceptación del bloque (condición c de ADR-046):** la rama `feature/covers`
**no se fusiona** hasta que el usuario, con la funcionalidad implementada, pruebe la
cobertura con sus búsquedas reales y decida. La sesión principal lo recuerda en el resumen
del bloque y en la PR (borrador). En esa misma prueba el usuario confirma los valores
marcados "a confirmar" (todos en `CoverDefaults.kt`, un cambio de una línea cada uno):
esquina de 4 dp frente a la marca de agua, umbrales de 340 dp y 130 % de la ficha apilada, y
la fila con fuente al 200 % (si la columna de texto resulta demasiado estrecha, la
alternativa de 56 × 75 dp de `portadas.md`, 3.4, es un cambio de diseño que decide el
usuario; no se implementa en este bloque). Comprobaciones manuales mínimas en el
dispositivo:

| # | Qué se hace | Qué se espera |
|---|-------------|---------------|
| 1 | Buscar algo habitual y desplazarse por 2 o 3 páginas | Portadas en las filas con ISBN; relleno propio (libro abierto) en el resto; esqueleto mientras carga y fundido corto al aparecer; ninguna fila bloqueada ni error visible; marca de agua visible y no recortada por la esquina |
| 2 | Volver hacia arriba en la misma lista | Las portadas ya vistas aparecen sin esqueleto ni fundido (caché de memoria) |
| 3 | Abrir la ficha de un resultado con portada | La misma portada de 90 × 120 dp junto al título, sin esqueleto (caché) |
| 4 | Fuente del sistema al 130 % y al 200 %; abrir una ficha y una lista | Ficha apilada (portada encima del título); en la lista la caja no crece y el texto baja; valorar si 200 % es aceptable |
| 5 | "Quitar animaciones" en Accesibilidad del sistema; nueva búsqueda | Esqueletos sin brillo; las portadas aparecen sin fundido |
| 6 | Modo avión con la lista abierta y nuevas filas | Relleno propio en las nuevas; las ya vistas siguen. Al volver la red, las que fallaron siguen con relleno hasta cerrar la app (conjunto de fallidos, ADR-048, punto 8) |
| 7 | Tema claro y oscuro | Caja con fondo y borde visibles en los dos; relleno con contraste suficiente |
| 8 | Contar a ojo, en esas búsquedas, cuántos resultados tienen portada real | El usuario decide si la cobertura le compensa (umbral suyo: al menos la mitad) |

**Resultado de la prueba de cobertura (anotado el 2026-12-28):** satisfactorio para el usuario.
Sus palabras, transmitidas literalmente por la sesión principal: "llevo unos días usando la app y
la cobertura de portadas es muy buena". Es una valoración de uso, sin cifra medida. Condición c de
ADR-046 cumplida; no cubre por sí sola los demás valores "a confirmar" de esta prueba.

### 7.8.1 Ampliación del bloque `feature/covers`: ISBN de la obra (C9, hecho) y portada local de la Rede (C10 a C13 **LISTOS**)

**Estado (2026-12-17): C9 hecho; C10, C11, C12 y C13 LISTOS para el developer, en ese orden; C13
solo después de que el reviewer apruebe C12.**
- **C9** depende solo de [ADR-050](adr/ADR-050-isbn-de-la-obra-para-la-portada.md), **Accepted**
  el 2026-12-17 ("Acepto ADR-050, haz C9"). Hecho en `feature/covers`; el usuario ya vio en su
  dispositivo la portada de CEGAL en la ficha de 1567555 (comprobación 9).
- **C10 a C13** dependen de [ADR-051](adr/ADR-051-portada-local-de-la-rede-por-biblionumber.md),
  **Accepted** el 2026-12-17 con la opción A en los doce puntos (palabras del usuario, transmitidas
  literalmente por la sesión principal: "Quiero utilizar biblionumber para obtener la imagen").
  - **C10, C11 y C12: LISTOS.** Son de `:domain` y `:data` (y en C10, una línea de `CoverImage`
    que no cambia nada en pantalla): **ningún cambio visible**. Con ellos hechos y sin C13, la app
    se ve y se comporta como con C9: ninguna fila construye todavía una clave `LocalRecord`, así
    que no sale ninguna petición nueva al OPAC. No necesitan ninguna decisión más.
  - **C13: LISTO** (2026-12-17), después de C12 aprobado por el reviewer. El usuario contestó la
    decisión de diseño (`docs/open-questions.md`, entrada del 2026-12-17 sobre la portada local,
    decisión 3): **mantiene el diseño Approved**. Palabras del usuario, transmitidas literalmente
    por la sesión principal: "Sí, commitea la documentación y mantén el diseño". Es el único paso
    con cambio visible, aceptado por el usuario: las filas sin ISBN válido y con hueco local (5 de
    17 en la búsqueda "batman caballero maldito", contadas en el HTML guardado) pasan del relleno
    propio a la portada de la Rede (140 × 215 px, sin marca de agua, con franjas laterales y algo
    menos nítida) o al relleno si la Rede no tiene imagen, y una obra como 1567555 se ve con la
    imagen de la Rede en la lista y la de CEGAL en la ficha. Sin cambios en `docs/design/` ni
    designer por ahora: el usuario lo juzga en su dispositivo (comprobaciones 11 a 14); si no le
    convence, se llama al designer (cambio de diseño que aprueba el usuario y, si cambiara la regla
    de la fuente de ADR-051, punto 1, ADR nuevo). Contrato de la UI: 5f.5, sin nada por decidir.

- **Rama:** la misma, `feature/covers` (C1 a C9 hechos, sin push), como recomendó el architect: el
  bloque no se ha fusionado y su criterio de aceptación cubre todo. El usuario no ha elegido de
  forma expresa entre esta rama y una apilada (`feature/covers-local`); C9 ya se hizo en
  `feature/covers`. Si el usuario prefiere la rama apilada, la sesión principal lo indica antes de
  delegar C10.
- **Orden:** C10 → C11 → C12 → C13; un paso por tarea, cada uno con el anterior aprobado por el
  reviewer (CLAUDE.md, "Implementation workflow"); C13 empieza solo con C12 aprobado. Antes de
  C13 nada cambia en pantalla respecto a C9.
- **Done en cada paso** (CLAUDE.md): `./gradlew` compila, los tests unitarios pasan y
  `./gradlew lint` no da errores ni avisos. Ningún paso deja el proyecto sin compilar: si un campo
  nuevo obliga a tocar construcciones existentes, el mismo paso las ajusta con el valor indicado.
- **HTML:** `detail-9788415628071.html` y `search-batman-caballero-maldito.html` ya están en
  `data/src/test/resources` (incluidos en el commit de C9). C11 los usa **sin modificarlos**, junto
  con `search-keyword-frank-miller.html` y `detail-1803751.html`. No hace falta guardar más
  páginas.
- **Criterio de aceptación (ADR-046, condición c, y petición del usuario: "cuando esté
  implementado quiero probarlo yo en mi dispositivo"):** la rama `feature/covers` **no se
  fusiona** hasta que el usuario pruebe en su dispositivo la funcionalidad implementada, con las
  8 comprobaciones de 7.8 y las 9 a 14 de abajo (9 y 10 ya se pueden hacer con C9; 11 a 14, solo
  con C13 hecho; la 10 solo vale antes de C13: con C13, esa fila la cubre la 11). La sesión principal lo recuerda en el resumen del bloque y en la PR (borrador).
- Contratos: C9, `contracts.md`, 3d; C10 a C12, `contracts.md`, 3d y 3d.1 (vigentes). UI de
  C13: 5f.5. Reglas: `conventions.md`, "Portadas".

| Paso | Ámbito | Contenido | Tests |
|------|--------|-----------|-------|
| C9. ISBN de la obra (ADR-050) — **LISTO** | Base común (`:data`; en `:domain`, solo dos comentarios) | `SearchResultDto.isbns: List<String>` (sin valor por defecto) con `coins["rft.isbn"].orEmpty()` en `parseSearchResults`; fuera `coverSlotIsbn` de `SearchResultDto` y `BookDetailDto`, su lectura en los dos parsers y `coverSlotValue()` (sin más usos); `BookDetailDto.isbns` y su parser, sin cambios. En `CoverRules.kt`, `firstIsbnCandidate` y `coverIsbnFrom(isbns, enabled)` en lugar de `coverIsbnFor` (que se retira); `normalizeCoverIsbn` sin cambios. `SearchResultDto.toModel()` y `BookDetailDto.toModel()` usan `coverIsbn = coverIsbnFrom(isbns)`; `toSearchResultDto()` copia `isbns`. Construcciones existentes de los DTO en tests: sin `coverSlotIsbn` y, en `SearchResultDto`, `isbns = emptyList()` salvo que el test necesite valor. En `:domain`, el KDoc de `coverIsbn` de `BookSummaryModel` y `BookDetailModel` pasa al texto de `contracts.md`, 3d (sin cambio de firma). Sin cambios en `:presentation` ni en `:app`; sin dependencias nuevas. El commit incluye `data/src/test/resources/detail-9788415628071.html` y `search-batman-caballero-maldito.html` **sin modificarlos** (`contracts.md`, 3d) | Las tablas de `contracts.md`, 3d ("Casos límite de `firstIsbnCandidate`" y "de `coverIsbn`"), con los HTML guardados: ficha `detail-9788415628071.html` → `isbns = ["978-84-15628-07-1"]` y `coverIsbn = "9788415628071"`; lista batman: fila 1567555 → `isbns = []` y `coverIsbn = null`; `84-609-2712-1` → `"9788460927129"`; `84-8431-474-X` → `"9788484314745"`; `84-8431-310-7 (v. 1)` → `"9788484313106"`; las 5 filas con COinS vacío → `null` y las otras 12, no nulo. Los tests de C3 y C4 que usaban el hueco pasan a esperar lo mismo desde el COinS (frank-miller, fila de `qlees-thumbnail6` → `"9788496874213"`; `local-thumbnail2` y `local-thumbnail5` → `null`; `detail-1803751.html` → `"9788432236372"`); `toSearchResultDto()` copia `isbns`; `firstIsbnCandidate` y `coverIsbnFrom` (primer válido, lista vacía, `enabled = false`). Los tests de `coverIsbnFor` se sustituyen por los de `coverIsbnFrom`. Sin red |
| C10. Clave sellada (ADR-051) — **LISTO** | Base común (`:domain`, `:data`; una línea de `:presentation`) | En `:domain`: `CoverImageKey` pasa a interfaz sellada con `Isbn(isbn13)` y `LocalRecord(biblionumber)` (`contracts.md`, 3d); `localCoverId: String?` (sin valor por defecto, con el KDoc de 3d.1) en `BookSummaryModel` y `BookDetailModel`. Para que compile: las conversiones de `:data` pasan `localCoverId = null` (C11 las sustituye); `testFixtures` (`aBookSummaryModel()`, `aBookDetailModel()`, …) ganan `localCoverId: String? = null` como parámetro; cualquier otra construcción (fakes, tests) pasa `null`. En `data.cover`: `REDE_LOCAL_COVER_PREFIX` y `redeLocalCoverUrl` (3d.1); `CoverImageKeyMapper` con las dos ramas (3d). En `:presentation`, solo `CoverImage` cambia `CoverImageKey(coverIsbn)` por `CoverImageKey.Isbn(coverIsbn)`; sin cambios de `UIModel`, mappers ni firma. Sin dependencias nuevas. **Sin cambio visible ni peticiones nuevas:** nadie construye aún `LocalRecord` y el interceptor sigue admitiendo solo el prefijo de CEGAL | `redeLocalCoverUrl("1567555")` → `https://catalogo-rbgalicia.xunta.gal/cgi-bin/koha/opac-image.pl?thumbnail=1&biblionumber=1567555`; los existentes siguen pasando. El `Mapper`, sin test (como en C5: usa `coil3.request.Options`) |
| C11. Parser y datos de la portada local — **LISTO** | Base común (`:data`) | `hasLocalCoverSlot: Boolean` (sin valor por defecto) en `SearchResultDto` y `BookDetailDto`, leído en `parseSearchResults` (`span[id^=local-thumbnail]` dentro del `td.bibliocol` de la fila) y en `parseBookDetail` (`div#bookcover [id=local-thumbnail-preview]`, `span` o `div`); el `class` del hueco no se lee; ausente o raro → `false`, nunca `SourceException`. `toSearchResultDto()` lo copia. En `CoverRules.kt`: `LOCAL_COVERS_ENABLED = true` y `localCoverIdFor` (solo dígitos ASCII `'0'..'9'`). `toModel()` de los dos DTO: `localCoverId = localCoverIdFor(coverIsbn, hasLocalCoverSlot, biblionumber)` en lugar del `null` de C10. Construcciones existentes de los DTO en tests: `hasLocalCoverSlot = false` salvo que el test necesite `true`. Sin cambios en `:presentation` | La tabla "Casos límite de `hasLocalCoverSlot` y `localCoverId`" de `contracts.md`, 3d.1, con los HTML guardados: lista batman, las 5 filas 1567555, 961610, 446580, 1247575 y 446591 → `true` y `localCoverId` = su `biblionumber`; las otras 12 → `false`/`null`; frank-miller 610143, 1220971 y 1220942 → `true` y su `biblionumber`; las otras 17 → `false`/`null`; ficha `detail-9788415628071.html` → `true`, `coverIsbn = "9788415628071"`, `localCoverId = null`; `detail-1803751.html` → `false`/`null`; `toSearchResultDto()` copia `hasLocalCoverSlot`; `localCoverIdFor`: todas las filas de la tabla (caso válido → `"1567555"`; con ISBN, sin hueco, vacío, con letra, con espacio, dígitos de ancho completo y `enabled = false` → `null`). Los tests de C9 siguen pasando. Sin red |
| C12. Cliente: prefijo, detección y caché de la Rede — **LISTO** | Base común (`:data`) | En `data.cover`: `REDE_MIN_COVER_BYTES = 1_024` y `REDE_COVER_MAX_AGE_SECONDS = 2_592_000` (3d.1); `CoverResponseInterceptor` admite los dos prefijos y aplica las reglas por fuente (3d, pasos 1 y 4: a CEGAL su relleno; a la Rede, menos de 1.024 bytes); `LocalCoverCacheInterceptor` (3d.1, interceptor **de red**); en `CoverImageModule`, `addNetworkInterceptor(LocalCoverCacheInterceptor())`. Nada más cambia en el cliente (mismo `OkHttpClient`, misma caché de 20 MB, mismo `Dispatcher`, timeouts por defecto; ADR-051, punto 5). Sin dependencias nuevas (sin `MockWebServer`). **Sin cambio visible:** sin C13 ninguna fila pide portadas de la Rede | Los de `contracts.md`, 3d.1 ("Tests de `CoverResponseInterceptor` para la Rede" y "Tests de `LocalCoverCacheInterceptor`"): PNG de la Rede de 44.950 bytes pasa; GIF de 43 bytes → "sin portada" y URL en fallidos; 1.023 → "sin portada", 1.024 → pasa; 404, 302, `text/html` y > 1 MB → "sin portada"; URL ya fallida, `opac-search.pl`, `opac-image.pl` sin `thumbnail=1` y `http://` → "sin portada" sin llegar al de detrás; reglas por fuente; los de C5 de CEGAL, igual. Interceptor de red: reescritura de `Expires`, `Pragma` y `Cache-Control` solo en 200 `image/*` de la Rede. El `@Module`, sin test (Android) |
| C13. UI de la portada local — **LISTO** (tras C12 aprobado; diseño Approved mantenido por el usuario, 2026-12-17) | Búsqueda y ficha (`:presentation`) | `localCoverId: String?` (sin valor por defecto) en `BookSummaryUIModel` y `BookDetailUIModel`; los mappers lo copian; las construcciones existentes de esos `UIModel` (tests) pasan `null`. En `common/CoverImage.kt`: `coverImageKeyFor` (`internal`, pura) y la firma nueva de `CoverImage(coverIsbn, localCoverId, size, modifier)`, con el cambio interno mínimo de 5f.5 (clave `null` → relleno al instante sin `painter`; si no, `rememberAsyncImagePainter(model = key, …)` y `remember(key)`). La fila (`SearchResultsList.kt`) y la cabecera (`DetailContent.kt`) pasan los dos campos con nombre. Sin cambios de `CoverDefaults`, esqueletos, fundido, textos, accesibilidad, `:domain`, `:data` ni `:app`; sin dependencias nuevas; sin `@Preview` (el proyecto no los usa). **Cambio visible aceptado** (ver "Estado") | `SearchUIMapperTest` y `DetailUIMapperTest`: copian `localCoverId` (`aBookSummaryModel(localCoverId = "1567555")` → `"1567555"`; por defecto → `null`; ídem con `aBookDetailModel`). `coverImageKeyFor`: (`"9788415628071"`, `null`) → `CoverImageKey.Isbn("9788415628071")`; (`null`, `"1567555"`) → `CoverImageKey.LocalRecord("1567555")`; (`"9788415628071"`, `"1567555"`) → `Isbn("9788415628071")`; (`null`, `null`) → `null`. `shouldFadeCover` sin cambios (sus 8 casos siguen pasando). El resto es UI, sin test unitario |

**Lo que el developer no decide (se detiene y lo anota):** cualquier ruta del OPAC distinta de
`opac-image.pl?thumbnail=1&biblionumber=`; `opac-checklocalresources.pl`; los valores de
`REDE_MIN_COVER_BYTES` y `REDE_COVER_MAX_AGE_SECONDS`; dependencias de test nuevas (por ejemplo,
`MockWebServer`); cambios en `CoverDefaults` o en el diseño; empezar C13 antes de que el reviewer
apruebe C12; en C13, cualquier tratamiento distinto de las imágenes de la Rede (otra escala,
recorte, otro fondo, marca, insignia o texto que diga de qué fuente es la portada). Nombres de ficheros y símbolos `internal` no fijados aquí, orden y formato son
Minor (CLAUDE.md).

**Comprobaciones manuales añadidas a la prueba del usuario** (además de las 8 de 7.8; la rama no
se fusiona sin ellas, ADR-046, condición c):

| # | Paso | Qué se hace | Qué se espera |
|---|------|-------------|---------------|
| 9 | C9 | Buscar "batman caballero maldito" y abrir "Batman: caballero maldito" | La ficha muestra la portada de CEGAL (con marca de agua) junto al título |
| 10 | C9 (sin C13) | Misma búsqueda, mirar la fila de esa obra | Relleno propio (la lista no tiene su ISBN) |
| 11 | C13 | Misma búsqueda, mirar las 5 filas sin ISBN | La de "Batman: caballero maldito" con la portada de la Rede (sin marca de agua, con franjas laterales); las demás, portada real o relleno propio, **nunca** una caja vacía ni una imagen genérica |
| 12 | C13 | Comparar la nitidez de una portada de la Rede con una de CEGAL, en la lista y en la ficha; mirar las franjas laterales | El usuario decide si es aceptable (diseño Approved mantenido el 2026-12-17; si no le convence, pregunta para el designer) |
| 13 | C13 | Cerrar la app del todo (quitarla de recientes), volver a abrirla y repetir la búsqueda | Las portadas de la Rede aparecen igual, con un esqueleto como mucho breve (salen de la caché en disco de 30 días, sin petición al OPAC; no medible a simple vista, es la única comprobación de extremo a extremo de la caché reescrita) y las filas locales sin portada siguen con el relleno |
| 14 | C13 | Desde esa lista, abrir "Batman: caballero maldito" (1567555) | La fila muestra la portada de la Rede (sin marca de agua) y la ficha la de CEGAL (con marca de agua), con un esqueleto y un fundido breves en la ficha (no está en la caché de memoria; la comprobación 3 de 7.8 no aplica a estas obras). Consecuencia aceptada por el usuario (decisión 3, 2026-12-17); si al verlo no le convence, pregunta para el designer |

### 7.8.2 Ampliación del bloque `feature/covers`: AbeBooks como respaldo de CEGAL (C14 **LISTO**)

**Estado (2026-12-21): C14 LISTO para el developer, después de que el reviewer apruebe C13.**
Depende de [ADR-052](adr/ADR-052-abebooks-como-respaldo-de-cegal.md), **Accepted** el 2026-12-21
con la opción A en los diez puntos (palabras del usuario, transmitidas literalmente por la sesión
principal: "Acepto ADR-052 con las tres recomendaciones"). Contrato: `contracts.md`, 3d.2. Reglas:
`conventions.md`, "Portadas".

- **Rama:** la misma, `feature/covers`. **Orden:** C14 después de C13 aprobado (no toca los
  ficheros de C13, pero así el usuario prueba el bloque entero de una vez).
- **Sin cambios en `:domain`, `:presentation` ni `:app`**, ni en `CoverImageModule`,
  `CoverImageKeyMapper`, `LocalCoverCacheInterceptor` (código) ni en el diseño. Sin dependencias
  nuevas. El cambio visible (más portadas en filas con ISBN, algunas sin marca de agua o fotos de un
  ejemplar) es la consecuencia aceptada por el usuario con el ADR.
- **Done** (CLAUDE.md): `./gradlew` compila, los tests unitarios pasan y `./gradlew lint` no da
  errores ni avisos.
- **Criterio de aceptación del bloque:** se suman las comprobaciones 15 a 18 de abajo a las de 7.8
  y 7.8.1; la rama no se fusiona sin ellas (ADR-046, condición c).

| Paso | Ámbito | Contenido | Tests |
|------|--------|-----------|-------|
| C14. Respaldo de AbeBooks (ADR-052) — **LISTO** (tras C13 aprobado) | Base común (`:data`) | En `data.model` (`CoverRules.kt`): `ABEBOOKS_COVERS_ENABLED = true`. En `data.cover`: `ABEBOOKS_COVER_PREFIX`, `abeBooksCoverUrl`, `isbn13FromCegalCoverUrl` (pura; recalcula el dígito de control) y `ABEBOOKS_MIN_COVER_BYTES = 1_024`. `CoverResponseInterceptor` gana el parámetro `abeBooksEnabled: Boolean = COVERS_ENABLED && ABEBOOKS_COVERS_ENABLED` (solo para tests; producción sigue pasando solo `failed`) y el algoritmo de 3d.2: con URL de CEGAL, si la respuesta no es portada por contenido (o la URL ya falló), cierra la respuesta, apunta la URL de CEGAL en fallidos y hace un segundo `chain.proceed` con `chain.request().newBuilder().url(abeBooksCoverUrl(isbn13)).build()`; con `IOException` de CEGAL o llamada cancelada, sin respaldo; reglas de AbeBooks: 200, `image/*`, como mucho 1 MB y al menos 1.024 bytes; fallo de AbeBooks → su URL a fallidos y "sin portada" (sintética, con la petición original). Una URL de AbeBooks como entrada es "sin portada". La Rede, sin cambios. Caché: se respetan las cabeceras de AbeBooks, sin reescribirlas | Los de `contracts.md`, 3d.2: tabla de `abeBooksCoverUrl` e `isbn13FromCegalCoverUrl` (incluida la ida y vuelta con `cegalCoverUrl`); los 15 casos de `CoverResponseInterceptor` con el respaldo (con un interceptor de detrás que registra las URL pedidas: portada de CEGAL sin pedir AbeBooks; relleno de CEGAL → AbeBooks 200 de 25.767 bytes devuelta; AbeBooks 404 → "sin portada" y las dos URL en fallidos; CEGAL 404, 302, `text/html` y > 1 MB → respaldo; `IOException` de CEGAL sin respaldo; URL de CEGAL ya fallida → solo AbeBooks; las dos fallidas → sin llegar al de detrás; `abeBooksEnabled = false`; límites de 1.023/1.024 bytes; `IOException` de AbeBooks; llamada cancelada; mismo `User-Agent` y sin `Referer`; URL de AbeBooks como entrada; la Rede sin respaldo; los de C5 y C12 siguen pasando); `LocalCoverCacheInterceptor` deja intacta una respuesta de AbeBooks. Sin red |

**Lo que el developer no decide (se detiene y lo anota):** otra ruta, sufijo o formato de AbeBooks
(ISBN-10, sin `-us`, otro tamaño); poner AbeBooks antes que CEGAL o usarla sin ISBN; pasar al
respaldo con `IOException` de CEGAL; añadir la Rede a la cadena; reescribir las cabeceras de
AbeBooks; cambiar `ABEBOOKS_MIN_COVER_BYTES`; un `Fetcher` propio de Coil o cambios en
`:presentation`, `:domain`, el `Mapper` o `CoverImageModule`; dependencias de test nuevas (por
ejemplo, `MockWebServer`). Nombres de símbolos `internal` no fijados aquí, orden y formato son
Minor (CLAUDE.md).

**Comprobaciones manuales añadidas a la prueba del usuario** (con C14 hecho):

| # | Paso | Qué se hace | Qué se espera |
|---|------|-------------|---------------|
| 15 | C14 | Buscar "batman caballero maldito" y mirar las filas de "Batman: Silencio", "Batman: el largo Halloween" y "Batman: la sombra del murciélago" | Muestran portada **sin** marca de agua (AbeBooks); la de "el largo Halloween" es la foto de un ejemplar con etiqueta de precio. Si alguna se queda en relleno o en caja vacía, el respaldo no funciona con Coil (dato no verificado en `contracts.md`, 3d.2): anotarlo para el architect |
| 16 | C14 | Misma lista: filas con portada de CEGAL ("la broma asesina", "el anillo, la flecha y el murciélago") y filas sin portada en ninguna de las dos (por ejemplo, la de ISBN `84-609-2712-1`) | Las de CEGAL siguen **con** marca de agua (CEGAL va primero); las demás, relleno propio, nunca caja vacía ni imagen genérica. Las 5 filas sin ISBN, como en la comprobación 11 (Rede o relleno) |
| 17 | C14 | Abrir la ficha de "Batman: Silencio" desde la lista | La misma portada de AbeBooks, sin esqueleto ni fundido (caché de memoria) |
| 18 | C14 | Cerrar la app del todo, volver a abrirla y repetir la búsqueda | Las portadas de AbeBooks vuelven a salir, con un esqueleto como mucho breve (caché en disco: la de CEGAL sale de la caché de 180 días y la de AbeBooks de la suya) |

### 7.8.3 Ampliación del bloque `feature/covers`: GIF de CEGAL sin extensiones de aplicación (C15 **LISTO**)

**Estado (2026-12-22): C15 LISTO para el developer.** Depende de
[ADR-053](adr/ADR-053-limpiar-gif-de-cegal-antes-de-decodificar.md), **Accepted** el 2026-12-22 con
la opción A y los puntos de detalle recomendados (palabras del usuario, transmitidas literalmente
por la sesión principal: "Acepto ADR-053 con GIFs sintéticos"). Contrato: `contracts.md`, 3d.3.
Reglas: `conventions.md`, "Portadas" (filas marcadas "desde C15").

- **Rama:** la misma, `feature/covers`. **Orden:** después de C14 (aprobado por el reviewer;
  commit `7fce625`).
- **Antes de empezar:** la copia de trabajo tiene cambios de diagnóstico sin commit de la sesión
  principal (`println("COVERLOG ...")` en `CoverResponseInterceptor.kt` y `.logger(DebugLogger())`
  en `CoverImageModule.kt`, vistos el 2026-12-22). Se descartan; C15 parte del último commit de la
  rama. Nada del experimento
  se copia sin pasar por el contrato y sus tests.
- **Sin cambios en `:domain`, `:presentation` ni `:app`**, ni en `CoverImageModule`,
  `CoverImageKeyMapper`, `LocalCoverCacheInterceptor`, ni en el diseño. Sin dependencias nuevas
  (tampoco de test).
- **Done** (CLAUDE.md): `./gradlew` compila, los tests unitarios pasan y `./gradlew lint` no da
  errores ni avisos.
- **Criterio de aceptación del bloque:** se suman las comprobaciones 19 a 21 de abajo.

| Paso | Ámbito | Contenido | Tests |
|------|--------|-----------|-------|
| C15. GIF de CEGAL sin extensiones de aplicación (ADR-053) — **LISTO** (tras C14, aprobado) | Base común (`:data`) | En `data.cover`, en un fichero propio: `stripGifApplicationExtensions(gif: ByteArray): ByteArray`, pura (sin `android.*`, `okhttp3.*` ni `coil3.*`), que nunca lanza y devuelve el **mismo** array si no es GIF (`GIF87a`/`GIF89a`), no tiene extensiones `0x21 0xFF` o la estructura es inesperada o está cortada; si no, los mismos bytes sin esas extensiones (recorrido de 3d.3, con comprobación de límites en cada lectura). En `CoverResponseInterceptor`, solo para la respuesta de la pata de CEGAL ya aceptada: si la función devuelve el mismo array, la respuesta sale intacta; si no, se cierra la original y se devuelve `newBuilder()` con el cuerpo nuevo (mismo `MediaType`) y `Content-Length` sustituida por el tamaño nuevo, con el resto de cabeceras, código y petición iguales. AbeBooks, la Rede y "sin portada", sin cambios. La URL no entra en fallidos. La caché HTTP sigue guardando el original | Los de `contracts.md`, 3d.3: la tabla de casos límite de la función con GIF sintéticos construidos en el test (forma del GIF real con 4 extensiones de aplicación y varios subbloques; sin extensiones → mismo array; `GIF87a`; extensión tras la imagen; bytes tras el trailer; tabla local; sin tabla global; varios fotogramas con `NETSCAPE2.0`; no GIF; cortado; longitudes fuera del array; byte desconocido) y los 7 casos del interceptor (limpieza con `Content-Length` nuevo y cabeceras conservadas; sin extensiones → idéntica; cortado → intacto y aceptado; JPEG intacto; AbeBooks y Rede con extensiones, intactas; C5, C12 y C14 siguen pasando). **Solo GIF sintéticos** construidos en el código del test (ADR-053, punto 6): sin el GIF real de CEGAL ni ningún otro fichero de terceros en el repositorio, sin descargas y sin red |

**Lo que el developer no decide (se detiene y lo anota):** quitar otros bloques (comentarios,
control gráfico, perfiles en otras fuentes) o tocar los píxeles o los datos LZW; aplicarlo a
AbeBooks, a la Rede o según el `Content-Type` en lugar de la firma; convertir un GIF raro en "sin
portada" o pasar a AbeBooks por un fallo de decodificación (opción B de ADR-053, descartada por
ahora); reescribir cabeceras de caché o guardar el GIF limpio en la caché; un decodificador propio
de Coil o cambios fuera de `:data`; dependencias nuevas; guardar el GIF real de CEGAL (u otro fichero
de terceros) en el repositorio o descargarlo en un test. Nombres de símbolos `internal` no fijados aquí, el nombre del
fichero, cómo se pasan los bytes ya leídos de la comprobación a la limpieza, orden y formato son
Minor (CLAUDE.md).

**Comprobaciones manuales añadidas a la prueba del usuario** (con C15 hecho, en el dispositivo
real del usuario; ADR-053, hecho 6: el fallo solo se reproduce con `BitmapFactory`):

| # | Paso | Qué se hace | Qué se espera |
|---|------|-------------|---------------|
| 19 | C15 | Buscar `9788410287433` (*Los reinos silenciosos*) y abrir su ficha (`biblionumber` 2181928) | La fila y la ficha muestran la portada de CEGAL **con** marca de agua (no el relleno propio ni una imagen de AbeBooks); en la ficha, sin esqueleto ni fundido (caché de memoria). Si sigue el relleno, anotarlo para el architect con la versión de Android del dispositivo |
| 20 | C15 | Buscar "batman caballero maldito" | Lo mismo que en las comprobaciones 15 y 16: las portadas de CEGAL (con marca) y las de AbeBooks se ven igual que antes de C15 |
| 21 | C15 | Cerrar la app del todo, volver a abrirla y repetir la búsqueda de la comprobación 19 | La portada vuelve a salir (la caché en disco guarda el GIF original y la limpieza se repite al leerlo) |

### 7.9 Portadas en Favoritos (bloque `feature/favorites-covers`) — **LISTO**

**Estado (2026-12-22): P1, P2 y P3 LISTOS para el developer, en ese orden.** Se basa en dos
aprobaciones:
- [ADR-054](adr/ADR-054-portadas-en-favoritos-clave-guardada.md) **Accepted** con la opción A.
  Palabras del usuario, transmitidas literalmente por la sesión principal: "Acepto ADR-054 con la
  opción A" y, para sus puntos 3 (clave al abrir la ficha y al comprobar, sin peticiones nuevas) y 5
  (Favoritos pide las portadas de las tarjetas compuestas con la regla de la lista, también las de la
  Rede), "Acepto tus recomendaciones para las dos";
- el diseño `favoritos-portadas.md` **Approved**, alternativa A, integrado en `favoritos.md`.

La decisión 2 del diseño queda en "relleno propio" por ADR-054, sin cambio sobre lo que ya rige; el
designer la cierra en su documento y no bloquea. Contratos: `contracts.md`, 3b.1 y 4b.1; pantalla:
5c.10; reglas: `conventions.md` ("Portadas", filas "desde P1", "desde P2" y "desde P3").

Cada paso es **una tarea del developer** (CLAUDE.md):
- **P1** empieza ya;
- **P2**, cuando el reviewer haya aprobado P1;
- **P3**, cuando el reviewer haya aprobado P2.

- **Rama:** `feature/favorites-covers`, desde `main` con `feature/covers` (PR n.º 9) ya fusionada.
- **Orden:** P1 → P2 → P3. Cada paso, un commit propio y su revisión (CLAUDE.md).
- **Sin dependencias ni versiones nuevas**, también en los tests (ni `room3-testing`).
- **Done** (CLAUDE.md): `./gradlew` compila, los tests unitarios pasan y `./gradlew lint` no da
  errores ni avisos.

| Paso | Ámbito | Contenido | Tests |
|------|--------|-----------|-------|
| P1. Esquema 2 y clave guardada al añadir — **LISTO** | `:domain` + `:data` | `FavoriteModel` gana `coverIsbn` y `localCoverId` (3b.1), sin valor por defecto; `aFavoriteModel()` con `null` por defecto; el resto de construcciones pasan `null`. `FavoriteEntity` gana las dos columnas nulas; `FavoritesDatabase` versión 2 con `AutoMigration(1, 2)` y `2.json` en el mismo commit (4b.1). `toFavoriteWithShelfMarks` copia la clave; `toModel` la lee con `storedFavoriteCoverKey` | Tabla de `storedFavoriteCoverKey`; conversiones en los dos sentidos; `addFavorite` guarda la clave (fake de la fuente local) |
| P2. Rellenar la clave con la ficha y la comprobación — **LISTO** (tras P1 aprobado) | `:data` | `refreshFromDetailIfFavorite` en la fuente local y en el DAO (una transacción: signaturas y clave), que sustituye a `replaceShelfMarksIfFavorite`. Lo llaman `DefaultCatalogRepository.getBookDetail` y `DefaultFavoritesRepository.checkAvailability` tras el éxito (4b.1). Ninguna petición nueva | Los de 4b.1, "Repositorios" y fake: ficha de un favorito con y sin clave (también a `null`), ficha de un no favorito, comprobación con éxito y con `Network`, `Source` y `NotFound` |
| P3. Portada en la tarjeta y en el esqueleto — **LISTO** (tras P2 aprobado) | `:presentation` | `FavoriteUIModel` con la clave y el mapper (5c.10); `FavoriteCard` con el bloque superior en `Row` y la línea de estado o el pie a todo el ancho; `FavoritesSkeleton` con la caja; `CoverImage` con el estado 5 (relleno mientras carga y fundido desde el relleno si empezó sin clave). Textos, foco y lectura hablada sin cambios | Mapper (copia la clave); regla pura del estado 5 de `CoverImage`; los tests de `shouldFadeCover` y `coverImageKeyFor` siguen pasando |

**Lo que el developer no decide (se detiene y lo anota):**
- guardar bytes de imagen o URL;
- pedir fichas o portadas para rellenar claves fuera de la ficha y la comprobación;
- una migración destructiva o tocar `1.json`;
- cambiar `CoverImageModule`, el interceptor, `FailedCoverUrls` o los tamaños de `CoverDefaults`;
- textos o lectura hablada nuevos;
- dependencias nuevas.

Nombres `internal` no fijados aquí, orden y formato son Minor (CLAUDE.md).

**Comprobaciones manuales** (prueba del usuario en su dispositivo, con P1 a P3 hechos; alturas y
aspecto según el diseño Approved):

| # | Paso | Qué se hace | Qué se espera |
|---|------|-------------|---------------|
| 1 | P1 | Instalar encima de la versión actual, con favoritos ya guardados (sin desinstalar) | Los favoritos siguen ahí, con su orden, signaturas y comprobación; todos con el relleno propio al instante (sin clave), sin esqueleto |
| 2 | P2 | Abrir la ficha de un favorito antiguo con portada y volver a Favoritos | La tarjeta muestra la portada sin esqueleto (caché de memoria de la ficha) |
| 3 | P2 | En una tarjeta de un bloque sin clave, pulsar el icono de actualizar (con red) | Al terminar, la tarjeta pasa del relleno a la portada con un fundido corto, sin esqueleto (estado 5) |
| 4 | P3 | Buscar un libro, abrir su ficha, añadirlo a favoritos e ir a Favoritos | Su portada aparece al instante, sin esqueleto ni fundido |
| 5 | P3 | Cerrar la app del todo, abrirla e ir a Favoritos | Esqueleto un instante y fundido (caché en disco); sin peticiones visibles de más |
| 6 | P3 | Con el modo avión, cerrar y abrir la app e ir a Favoritos | Las portadas en caché se ven; las demás, relleno sin error ni aviso |
| 7 | P3 | Reordenar con una pulsación larga sobre la portada | Empieza el arrastre; la portada viaja con la tarjeta; el hueco no la lleva |
| 8 | P3 | Añadir un favorito cuya ficha no tenga ISBN válido y sí hueco local (por ejemplo, 610143 de "frank miller", ISBN con control erróneo, si su ficha da lo mismo que la lista; 1567555 no sirve, su ficha da ISBN) | Se ve la portada de la Rede, la misma que en su ficha |

### 7.10 Portada ampliada en la ficha (bloque `feature/detail-cover-zoom`)

**Estado (2026-12-23): Z1 LISTO para el developer; Z2 tras Z1 aprobado.**
[ADR-055](adr/ADR-055-portada-ampliada-en-la-ficha.md) **Accepted** el 2026-12-23 (palabras del
usuario, transmitidas literalmente por la sesión principal: "Acepto ADR-055 con las dos
recomendaciones"). El diseño [portada-ampliada.md](../design/screens/portada-ampliada.md) está
aprobado ("Apruebo el diseño con las tres recomendaciones"). Modelos y comportamiento: 5g; reglas:
`conventions.md` ("Portadas", filas "desde Z1" y "desde Z2").

Cada paso es **una tarea del developer** (CLAUDE.md):
- **Z1**, listo;
- **Z2**, cuando el reviewer haya aprobado Z1.

**Contingencia (plan B, no vigente):** si la comprobación manual 4 falla en el dispositivo (atrás
cierra la ficha o muestra la animación que reduce la pantalla), la sesión principal se detiene y lo
presenta como decisión Important. La salida prevista es la opción B del punto 1 de ADR-055 (destino
de navegación propio, como la tarjeta de socio), que exige un **ADR nuevo** que sustituya ese punto,
cambios en `navigation.md` y un paso nuevo del developer. Z1 se conserva en los dos casos (las piezas
comunes valen también para un destino).

- **Rama:** `feature/detail-cover-zoom`, desde `main` (con `feature/favorites-covers`, PR n.º 10, ya
  fusionada).
- **Orden:** Z1 → Z2. Cada paso, un commit propio y su revisión (CLAUDE.md).
- **Sin dependencias ni versiones nuevas** (`BackHandler` es de activity-compose, ya en
  `:presentation`); sin cambios en `:domain`, `:data`, `contracts.md` ni `navigation`.
- **Done** (CLAUDE.md): `./gradlew` compila, los tests unitarios pasan y `./gradlew lint` no da
  errores ni avisos.

| Paso | Ámbito | Contenido | Tests |
|------|--------|-----------|-------|
| Z1. Piezas comunes de la capa — **LISTO** | `:presentation` (`common/`, `membercardimage/`) | `LightSystemBarIcons` (y `findActivity`) se mueve de `MemberCardImageScreen.kt` a `common/LightSystemBarIcons.kt` como `internal`, sin cambiar su comportamiento, y `MemberCardImageScreen` la usa desde allí. Constantes nuevas de `CoverDefaults` (5g). `common/EnlargedCover.kt` completo (5g.2) con `shouldCloseEnlargedCover` y `enlargedCoverFadeMillis`. Las cadenas "Portada de «%1$s»" y "Cerrar" de 5g.4 ("Ampliar portada" entra en Z2, donde se usa, para que lint no avise de un recurso sin uso). Todavía no se usa desde la ficha | Tabla de `shouldCloseEnlargedCover` (falla sin nada pintado → cierra; falla con algo pintado → no; sin fallo → no) y de `enlargedCoverFadeMillis` (200 con animaciones; 0 sin ellas). `MemberCardImageZoomTest` y los tests de `CoverImage` siguen pasando |
| Z2. Ficha: caja pulsable y capa — tras Z1 aprobado | `:presentation` (`common/CoverImage.kt`, `detail/`) | Cadena "Ampliar portada" (5g.4). `CoverImage` con `onEnlarge` e `isCoverEnlargeable` (5g.1); `DetailContent` con `onCoverEnlarge` y el `FocusRequester` de la caja; `DetailScreen` con el estado, `isCoverOverlayShown`, el `LaunchedEffect` de cierre fuera de `Content`, `BackHandler`, `AnimatedVisibility`, la ficha fuera de TalkBack mientras la capa está abierta y el foco devuelto a la caja (5g.3). La lista y Favoritos no cambian | Tabla de `isCoverEnlargeable` (con/sin callback × con/sin imagen) y de `isCoverOverlayShown` (sin pedir; pedida con `Loading`, `Error`, `NotFound`; pedida con `Content` con ISBN, con `localCoverId` y sin ninguno). Los tests de `coverImageKeyFor`, `shouldFadeCover`, `shouldFadeCoverOverlay` y del reducer de la ficha siguen pasando |

**Lo que el developer no decide (se detiene y lo anota en `docs/open-questions.md`):**
- convertir la capa en destino de navegación o en `Dialog`;
- un `ImageRequest` propio, otro tamaño, otra política de caché o cualquier petición distinta de la
  de la caja (ADR-055, punto 2);
- zoom, gestos de deslizar para cerrar, indicador de pulsable o ampliar desde la lista o Favoritos;
- textos visibles, colores o medidas distintos de los de 5g;
- cambiar `CoverImageModule`, el interceptor, `FailedCoverUrls` o el comportamiento de la tarjeta de
  socio;
- dependencias nuevas.

Nombres `internal` no fijados aquí, orden y formato son Minor (CLAUDE.md).

**Comprobaciones manuales** (prueba del usuario en su dispositivo, con Z1 y Z2 hechos; aspecto según
el diseño aprobado):

| # | Paso | Qué se hace | Qué se espera |
|---|------|-------------|---------------|
| 1 | Z1 | Abrir la imagen ampliada de una tarjeta de socio, en tema claro y oscuro, y cerrarla | Igual que antes de Z1: iconos de las barras claros sobre el negro y restaurados al cerrar |
| 2 | Z2 | Abrir la ficha de un libro con portada de CEGAL y tocar la portada | La capa aparece con un fundido corto; la imagen entera y centrada desde el primer fotograma (sin negro vacío ni esqueleto), suavizada, sin escalones; la marca de agua entera |
| 3 | Z2 | Con la capa abierta: tocar la imagen; volver a abrir y tocar el negro; volver a abrir y pulsar la X | Cada vez se cierra con el mismo fundido y se vuelve a la ficha, sin moverse de posición |
| 4 | Z2 | Con la capa abierta, atrás del sistema (gesto y botón) | Se cierra la capa (sin la animación que reduce la pantalla) y se queda en la ficha; un segundo atrás vuelve a la lista o a Favoritos |
| 5 | Z2 | Tocar la portada mientras se ve el esqueleto y en una ficha con el relleno propio (sin ISBN) | No pasa nada |
| 6 | Z2 | Abrir la capa, girar el móvil a horizontal y volver a vertical | La capa sigue abierta y la imagen se vuelve a encajar |
| 7 | Z2 | Abrir la capa, ir al inicio del móvil y volver a la app | La capa sigue abierta |
| 8 | Z2 | Abrir la capa y, en Opciones para desarrolladores, "No conservar actividades"; ir al inicio y volver (simula el cierre del proceso; desactivarlo al terminar) | Se ve la ficha cargándose, sin la capa |
| 9 | Z2 | Desactivar las animaciones del sistema (Accesibilidad, "Quitar animaciones") y abrir y cerrar la capa | Aparece y desaparece al instante, sin fundido |
| 10 | Z2 | Con el modo avión, abrir una ficha vista antes (portada en pantalla) y ampliarla | Se ve igual que con red, sin mensaje |
| 11 | Z2 | Ampliar una portada de la Rede (sin ISBN válido) y una de AbeBooks | Enteras, con su proporción; la de la Rede más blanda (aceptado en el diseño) |
| 12 | Z2 | Con TalkBack: llegar a la portada, abrirla, recorrer la capa y cerrarla | Se lee "Ampliar portada, botón"; al abrir, "Portada de «…»" y el foco en "Cerrar"; la ficha no se lee detrás; al cerrar, el foco vuelve a la portada |
| 13 | Z2 | Valorar la nitidez a ese tamaño | Si no convence, el ajuste es el tope de `CoverDefaults` (decisión del usuario), no el zoom |

### 7.11 Reordenar con el modo "Mover" (bloque `feature/favorites-move-mode`) — **LISTO** (O1)

**Estado (2026-12-24): O1 LISTO para el developer; O2 tras O1 aprobado; O3 tras O2 aprobado.**
[ADR-056](adr/ADR-056-modo-mover-para-reordenar-favoritos.md) está **Accepted** ("Acepto ADR-056 con
las tres recomendaciones"). Modelos y reglas: 5c.11. El diseño: M1, Approved el 2026-12-24 e
integrado en `favoritos.md`, sección 12, y en `experience.md` y `visual-criteria.md`. Las filas
"desde O2" y "desde O3" de `conventions.md` están vigentes desde su paso.

Requisitos del bloque:
- **Una tarea del developer por paso** (CLAUDE.md): O1 → O2 → O3, cada uno con su commit y su
  revisión; un paso empieza cuando el reviewer aprueba el anterior;
- **Rama:** `feature/favorites-move-mode`, desde `main` (ya creada; contiene el commit del diseño
  aprobado);
- **Sin dependencias ni versiones nuevas**, y ninguna que quitar (no hay librería de arrastre). Sin
  cambios en `:domain`, `:data`, `contracts.md`, el esquema, el `UIState`, las `Mutation`, el reducer
  ni el ViewModel;
- **Sin HTML del OPAC:** no hay paso de parser;
- **Done** (CLAUDE.md): `./gradlew` compila, los tests unitarios pasan y `./gradlew lint` no da
  errores ni avisos.

Cada paso deja la app compilando y usable:
- tras O1 sigue el arrastre;
- tras O2, el modo funciona con toques sueltos;
- O3 añade la repetición, mantener la tarjeta a la vista durante la repetición y TalkBack.

| Paso | Ámbito | Contenido | Criterios de aceptación | Tests |
|------|--------|-----------|-------------------------|-------|
| O1. Lógica pura y estado del modo | `:presentation` (`favorites/`) | `MoveStep`, `movedBy`, `movedTo`, `moved`, `availableSteps`, `canEnterMoveMode`, `nextRepeatDelayMillis`, `keepVisibleDelta` y `shouldAnnounceMove` (5c.11). `FavoritesMoveState` con su `Saver` (solo `movingId` y `draftOrder`) y las operaciones de 5c.11. Todavía no se usa desde la pantalla | Sin Compose en las funciones puras (solo tipos de Kotlin); el arrastre sigue funcionando igual; sin cadenas ni iconos | **`movedBy`:** subir 1; bajar 1; bajar 5; bajar más allá del final (se queda en el último); subir más allá del principio; en el extremo, misma lista; id ausente, misma lista; lista de 2. **`movedTo`:** 0 y `lastIndex`; índice fuera de rango (limitado); ya en su sitio. **`moved`:** los cuatro pasos. **`availableSteps`:** primera, última, intermedia y lista de 2. **`canEnterMoveMode`:** tabla de 1 y 2 favoritos × `pendingOrder` × modo activo. **`nextRepeatDelayMillis`:** 0 → 400; 399 → 1; 400 → 333; 999 → 333; 1000 → 125; 5000 → 125; y que la secuencia simulada da la primera repetición a 400 ms, unas 3 por segundo y unas 8 desde 1 s. **`keepVisibleDelta`:** dentro → 0; asoma por arriba → negativo; asoma por abajo → positivo; justo en el margen → 0; más alta que el viewport → alinea arriba. **`shouldAnnounceMove`:** toque → sí; repitiendo a 300 ms → no; a 1000 ms → sí; al soltar → sí. **`FavoritesMoveState`:** `enter` y `step` cambian `draftOrder`; un `step` en el extremo devuelve `false`; `done` con el orden cambiado devuelve el borrador y fija `pendingOrder`; `done` sin cambios devuelve `null`; `cancel` no fija nada; `onFavoritesChanged` sin el id marcado, con menos de 2 o con lista vacía sale sin guardar; el `Saver` guarda y restaura `movingId` y `draftOrder` (y `null` sin modo) |
| O2. Modo "Mover" en la pantalla y retirada del arrastre | `:presentation` (`favorites/`, `navigation/`, `res/`) | **Se quita el arrastre** (ADR-056, hecho 1). Se borran `FavoritesDragFrame.kt` y `FavoritesDragMath.kt` con `FavoritesDragMathTest`. De `FavoritesReorder.kt` salen `swapped`, `layoutMatchesOrder`, `layoutTopAfterSwap`, `offsetAfterSwap`, `shouldPinScroll` y `canDrag`, con sus tests; quedan `tapsEnabled` y `pendingOrderReached`. `FavoritesReorderState` y su test se sustituyen por `FavoritesMoveState` (O1). De `FavoriteCard` sale `liftProgress`, de `FavoritesText.kt` sale `buttonAlpha` con su test, y de `FavoritesScreen` salen el `pointerInput`, el bucle por fotograma, la bajada, `drawSlot`, la tarjeta levantada, los hápticos y sus constantes. **Se añade el modo**, reglas M1 a M4, M6 (solo tras un toque, con `animateScrollBy` o `scrollToItem`), M7 a M11 y M14 de 5c.11: entrada con `combinedClickable`, barra superior contextual, tarjeta marcada, barra inferior con los cuatro botones (un toque, un paso), `BackHandler`, X, "Listo" y reconciliación. **Navegación:** `onMoveModeChange`, `TopLevelScaffold(showBottomBar)` y el indicador `rememberSaveable` de `AppNavigation` (5c.11, "Navegación"). Iconos `ic_vertical_align_top`, `ic_vertical_align_bottom`, `ic_arrow_upward` e `ic_arrow_downward`, cada uno con su comentario de origen y licencia y su entrada en `THIRD_PARTY_NOTICES.md` en el mismo commit; `ic_close` se reutiliza. Cadenas visibles y "Mover favorito" (5c.11, "Textos nuevos") | No queda ninguna referencia a `detectDragGesturesAfterLongPress`, `swapTarget`, `autoscrollDelta` ni `liftProgress`. Sin dependencias nuevas ni cambios en `libs.versions.toml`. La lista fuera del modo es igual que hoy (quitar y añadir, instantáneos). `./gradlew lint` sin avisos (`UnusedResources` incluido) | Los de O1 siguen pasando; se borran los tests del código retirado; `FavoritesViewModelTest` sin cambios. Sin tests de UI: comprobaciones manuales 1 a 12 |
| O3. Repetición, anuncio y TalkBack | `:presentation` (`favorites/`, `res/`) | Reglas M5 (mantener pulsado, con la excepción de temporizador de ADR-056 3(b)), M6 durante la repetición (`scrollBy`), M12 (`customActions` fuera del modo) y M13 (anuncio limitado). Cadenas de las acciones y del anuncio | El `onClick` que llega tras una pulsación que repitió no mueve una posición más; la repetición se para sola en el extremo; con TalkBack no hay repetición; las acciones de TalkBack no aparecen en el modo ni con `pendingOrder` | Los de O1 cubren los intervalos, la parada en el extremo (`movedBy` sin cambios) y la frecuencia del anuncio. Si las acciones disponibles se construyen con una función nueva, lleva su test. Comprobaciones manuales 13 a 20 |

**Lo que el developer no decide** (se detiene y lo anota en `docs/open-questions.md`):
- guardar en cada paso, mover el modo al `UIState` o al ViewModel, o cambiar `Reorder`, el contrato o
  `:data`;
- mantener el arrastre o añadir cualquier librería de reordenado o de botón con repetición;
- otra forma de ocultar la barra (por ejemplo, rellenar su hueco desde `TopLevelScaffold`);
- temporizadores fuera del bucle de M5;
- textos visibles, colores o medidas distintos del diseño integrado; selector automático de orden.

Los tiempos de M5, la duración de M4, el margen de M6, los nombres `internal` y los textos hablados
son Minor: se ajustan en la revisión del bloque y se registran.

**Comprobaciones manuales** (prueba del usuario en su dispositivo, al terminar el bloque):

| # | Paso | Qué se hace | Qué se espera |
|---|------|-------------|---------------|
| 1 | O2 | Con 3 o más favoritos, pulsación larga en el cuerpo de una tarjeta (también sobre la portada) | Entra en el modo con un háptico: barra superior "Mover favorito" con X y "Listo", tarjeta marcada y barra inferior con cuatro botones en lugar de la de navegación |
| 2 | O2 | Pulsación larga sobre el corazón o "actualizar" | No entra en el modo; el icono hace su acción |
| 3 | O2 | En el modo, tocar Bajar 5 veces y "Listo"; cerrar la app del todo y abrirla | La tarjeta bajó 5 posiciones y se mantiene |
| 4 | O2 | En el modo, mover y pulsar la X | Vuelve el orden de antes de entrar; al reabrir la app, el orden anterior |
| 5 | O2 | En el modo, mover y pulsar atrás (gesto y botón) | Igual que "Listo": se guarda, se sale del modo y se queda en Favoritos (no va a Búsqueda) |
| 6 | O2 | Al principio y Al final con la lista larga | La tarjeta va al extremo, con un háptico breve, y la lista se desplaza hasta ella |
| 7 | O2 | En la primera y en la última tarjeta | Al principio y Subir (o Bajar y Al final) desactivados y sin respuesta |
| 8 | O2 | En el modo, tocar otra tarjeta, su corazón (no se ve) o su cuerpo | No pasa nada; no se abre la ficha |
| 9 | O2 | Rotar en el modo, con movimientos hechos | Sigue en el modo, con la misma tarjeta marcada y el orden movido; la barra de navegación no reaparece |
| 10 | O2 | Comprobar la disponibilidad de una tarjeta y entrar en el modo antes de que termine | El resultado aparece en su tarjeta, en su sitio nuevo |
| 11 | O2 | Con un solo favorito, pulsación larga | No pasa nada (sin háptico) |
| 12 | O2 | Fuera del modo: quitar un favorito y añadir otro desde una ficha | Quitar, instantáneo; el nuevo, arriba; el resto conserva el orden manual |
| 13 | O3 | Mantener Bajar unos 2 s con 10 o más favoritos | A los 0,4 s empieza a repetir y a 1 s acelera; la lista sigue a la tarjeta **sin saltos ni tirones**; al soltar se para, sin una posición de más |
| 14 | O3 | Mantener Bajar hasta el final | Se para sola en la última posición, con un háptico breve; Bajar y Al final se desactivan |
| 15 | O3 | Mantener Subir con la fuente al 200 % | Igual que 13; las etiquetas pueden ir a dos líneas y la barra crece |
| 16 | O3 | Con "Quitar animaciones" activado, tocar y mantener | Las tarjetas se colocan y la lista se desplaza al instante; la repetición funciona |
| 17 | O3 | Con TalkBack, fuera del modo: menú de acciones de una tarjeta intermedia, "Bajar" | Baja una posición, se guarda sin entrar en el modo y se anuncia "{título}, posición n de m" |
| 18 | O3 | Con TalkBack, en la primera tarjeta | No ofrece "Mover al principio" ni "Subir" |
| 19 | O3 | Con TalkBack: doble toque mantenido sobre una tarjeta (pulsación larga), y luego doble toque en "Bajar" varias veces y en "Listo" | Entra en el modo con el foco en la tarjeta; cada doble toque baja 1, sin repetición; al salir, el foco vuelve a la tarjeta |
| 20 | O3 | Con TalkBack, en el modo, doble toque en "Bajar" tres veces seguidas | Cada paso se anuncia con su posición, sin anuncios repetidos ni acumulados (el límite durante la repetición lo cubren los tests de `shouldAnnounceMove`: con TalkBack no hay repetición) |

Si la comprobación 13 no es fluida y el ajuste de los tiempos (Minor) no basta, la sesión principal se
detiene y lo presenta como decisión Important: el respaldo previsto es M3 (saltos fijos de 1 y 5), que
cambia el diseño aprobado y exige un ADR nuevo que sustituya el punto 3(b) de ADR-056.

### 7.12 Título corto en Favoritos (paso T1) — **LISTO**

[ADR-057](adr/ADR-057-titulo-corto-en-favoritos.md) está **Accepted**. Modelo y regla: 5c.12. Es el
primer paso del bloque de la lista compacta (7.13), rama `feature/favorites-compact-list`. Aquí no se
implementa nada de la fila compacta.

| Paso | Ámbito | Contenido | Criterios de aceptación | Tests |
|------|--------|-----------|-------------------------|-------|
| T1. Título corto | `:presentation` (`favorites/`) | `shortTitleOf` y `shortTitle` (5c.12); `FavoriteCard` pinta `shortTitle`; se ajustan los constructores de `FavoriteUIModel` en los tests | La tarjeta muestra el título sin autores. Los textos hablados no cambian. Sin cambios en `:domain`, `:data`, búsqueda, ficha, cadenas ni dependencias. `./gradlew` compila, los tests pasan y `./gradlew lint` sin avisos | **`shortTitleOf`:** una prueba por fila de la tabla de la opción A de ADR-057, con los textos reales copiados completos de los HTML guardados y los espacios normalizados, como los deja el parser. **Mapper:** `title` completo y `shortTitle` cortado |

**Comprobación manual:** en la lista de Favoritos, los favoritos guardados antes del cambio muestran
solo el título, y su ficha sigue mostrando el texto completo. Si algún favorito real se corta mal, se
anota su texto en `docs/open-questions.md` (la regla se midió con una muestra pequeña).

### 7.13 Lista compacta de Favoritos (bloque `feature/favorites-compact-list`, pasos T1 a T6)

**Estado (2026-12-28):**

| Paso | Estado |
|------|--------|
| T1 (7.12) a T4 | **LISTOS**, en este orden, cada uno tras aprobar el reviewer el anterior |
| T5 | **LISTO** tras T4 aprobado (ADR-058 Accepted) |
| T6 | **LISTO** tras T5 aprobado (ADR-059 Accepted) |

Diseño Approved ("1. A 2. Apruebo."). Modelos y reglas: 5c.13.

Requisitos: una tarea y un commit por paso; solo `:presentation` (y `THIRD_PARTY_NOTICES.md`); sin
dependencias, HTML del OPAC, ni cambios en `:domain`, `:data` o `contracts.md`. Las cadenas e iconos
que queden sin uso se borran en el paso que los deja así, con su entrada en
`THIRD_PARTY_NOTICES.md`. Done según CLAUDE.md.

| Paso | Ámbito | Contenido | Criterios de aceptación | Tests |
|------|--------|-----------|-------------------------|-------|
| T2. Ficha: quitar con error | `detail/` | `showHeart` y `canRemoveFavorite` según la tabla de 5c.13; el ViewModel usa `canRemoveFavorite`; el anuncio sale de `FavoriteHeart` y el foco pasa a "Reintentar" | Con error y favorito, corazón relleno que quita sin petición; con error y no favorito, sin corazón; nunca se puede añadir en error; tras quitar, sigue el error. `Loading` y `NotFound` como hoy | `DetailFavoriteTest`: la tabla completa de las dos funciones (se cambia "heart is hidden in loading, not found and error"). `DetailViewModelTest`: `RemoveFavorite` con `Network` y con `Source` quita y `load` sigue en `Error`; en `Loading` se ignora; `AddFavorite` en error se ignora |
| T3. Hueco de disponibilidad | `favorites/`, `res/` | `AvailabilitySlot`, `availabilitySlot()` y su composable con los siete aspectos. En la tarjeta actual sustituye al icono de actualizar (los cinco primeros); el texto de estado, el pie y "Quitar de favoritos" siguen hasta T4. `ic_warning` (Material Icons `alert/warning`, Filled, `materialicons/24px.svg`, sin arcos) con su acreditación. Descripciones habladas de la sección 8 del diseño | Rojo solo en "No disponible" y gris en error; `CHECKING` no responde; en el modo "Mover", oculto y con su sitio. Búsqueda y ficha, sin cambios | `availabilitySlot`: una prueba por cada `check` (los dos errores incluidos), sin ejemplares y varios bloques |
| T4. Fila compacta | `favorites/`, `common/CoverDefaults.kt` (solo `FavoriteGap = 8.dp`), `res/` | La fila y el esqueleto de 5c.13, con "Ver ficha" y "Ya no está" en el hueco. Conserva el corazón y `CoverSize.LIST` ("Estado intermedio"). Salen la línea de estado, el pie, "Se puede quitar de favoritos.", el botón de texto "Quitar de favoritos", las etiquetas, el recuento de iguales visible y `withNonBreakingSpaces` | Signatura y sala siempre enteras; tocar la fila, "Ver ficha" o "Ya no está" abre la ficha; el modo "Mover" se comporta igual; el resultado se sigue anunciando | Se borran los de `withNonBreakingSpaces`. Los del mapper, reducer, ViewModel y modo "Mover" pasan sin cambios |
| T5. Sin corazón en la lista | `favorites/`, `res/` | Lo de 5c.13: fuera el corazón, `Remove`, `RemoveFavoriteUseCase` en este ViewModel, el foco y el anuncio de quitar | Ninguna acción de quitar en Favoritos; quitar en la ficha y volver actualiza la lista y el recuento | Se borran los de `Remove` y `focusTargetAfterRemoval`; uno nuevo: si el `Flow` emite sin un favorito, desaparece y los demás conservan su `check` (si no existe ya) |
| T6. Portada de 48 × 64 dp | `common/`, `favorites/` | `CoverSize.FAVORITE` y sus medidas; fila y esqueleto | Fila de unos 80 dp; la lista de resultados y la ficha no cambian | Sin tests nuevos: solo medidas |

**Lo que el developer no decide:** cambiar colores o textos visibles, ni permitir añadir a favoritos desde un error.

**Comprobaciones manuales** (el usuario, en su dispositivo):

| # | Paso | Qué se hace | Qué se espera |
|---|------|-------------|---------------|
| 1 | T2 | En modo avión, abrir la ficha de un favorito y tocar el corazón | El corazón desaparece y sigue "Sin conexión"; al volver, la obra ya no está |
| 2 | T2 | En modo avión, abrir la ficha de un libro que no es favorito | Sin corazón |
| 3 | T3 | Comprobar una obra disponible, otra que no y otra sin conexión | Disco verde, señal roja de prohibido y triángulo gris, sin contorno alrededor (2026-12-29); se distinguen también en tema oscuro |
| 4 | T4 | Lista con signaturas y salas largas, sin dato y con varios ejemplares | Nada con elipsis salvo el título; "y {M} más" y "Ver ficha" |
| 5 | T4 | Fuente al 200 % | Nada cortado; "Ver ficha" sin palabras partidas |
| 6 | T4 | Modo "Mover": subir, bajar, mantener, "Listo" y X | Igual que antes; las filas no saltan al entrar ni al salir |
| 7 | T6 | Lista completa | Unas 7 obras a la vista; portadas reconocibles |

### 7.14 Novedades de cómic (bloque `feature/comic-news`, pasos N0 a N10) — **N1 a N10 LISTOS, en orden** (2026-12-29)

Diseño Approved y ADR-060 a ADR-064 Accepted. **N0 superado** (2026-12-29): RSS y lista válidos con el
cliente de la app (`koha-opac.md`, 5b); sin plan B. Modelos: 5h; contratos: `contracts.md`,
3e y 4d; navegación: `navigation.md`, 6c. Rama desde `main`. Sin dependencias ni versiones nuevas.

**Orden:** N0 va primero porque puede cambiar el plan o parar el bloque. Hasta N9 la app no
cambia a la vista ni hace peticiones nuevas.

| Paso | Ámbito | Contenido | Tests y criterios |
|------|--------|-----------|-------------------|
| N0. Comprobar el acceso | Sin commit | Versión de prueba para el móvil del usuario con las dos peticiones de ADR-060 (detalle abajo) | El usuario la abre y pulsa un botón. El resultado decide: seguir, preguntarle por el plan B o parar. Queda anotado en `docs/open-questions.md` |
| N1. Dominio | `:domain` | Todo lo de 3e, con el *fake* y los datos de prueba | Casos de uso sobre el *fake* |
| N2. Parsers | `:data` | `parseComicNewsPage`, `parseComicNewsRss`, sus DTO y las muestras anonimizadas | Tabla de tests de 4d; revisión de datos personales (abajo) |
| N2b. Ajuste de lista vacía — **LISTO** | `:data` | Paso 4 de `parseComicNewsPage`: vacía solo con el aviso reconocido (`contracts.md`, 4d; decisión del usuario, 2026-12-29). Actualizar su KDoc | Casos del paso 4 en la tabla de 4d. El test actual "an informative notice without a table is an empty list" cambia: un aviso sin enlace es `SourceException` |
| N3. Fuente remota | `:data` | `ComicNewsRemoteDataSource` y su implementación; URL de la lista y del RSS; `OPAC_BASE_URL` pasa a `internal` para compartirla | URL construidas; RSS servido como `text/html` (válido); 500, 3xx y aviso de lista retirada sobre una cadena de OkHttp simulada |
| N4. Fuente local | `:data` | `comic_news.db` con su esquema `1.json`, DAO, `ComicNewsLocalDataSource` y su *fake* | El *fake* cumple las reglas de 4d; el DAO, sin tests (ADR-034). `favorites.db` y `member_cards.db` no cambian |
| N5. Repositorio | `:data` | `DefaultComicNewsRepository`, `consumesDailyCheck`, interruptor, `Clock` y `@Binds` | Tabla de tests de 4d |
| N6. Estado | `:presentation` | `UIState`, `UIEvent`, `Mutation`, mapper y reducer; `NextPageUIState` y `shortTitleOf` pasan a `common/` | Reducer (también repetidos entre páginas) y mapper (cabecera sin total). Los tests de búsqueda y Favoritos solo cambian de import |
| N7. ViewModels | `:presentation` | `ComicNewsViewModel` y `ComicNewsBadgeViewModel` | Carga, páginas, reintentos y marcar vistas solo con la lista cargada; el fallo de la consulta diaria no se ve |
| N8. Pantalla | `:presentation` | `ComicNewsScreen`, celda, `NewBadge`, esqueleto, estados, textos y `CoverSize.NEWS` | Regla de columnas. Lista, ficha y Favoritos, iguales que antes |
| N9. Navegación | `:presentation` | Cuarto destino, barra de cuatro huecos, puntito, icono `auto_awesome` (confirmado por el usuario) con su entrada en `THIRD_PARTY_NOTICES.md` y creación del `ComicNewsBadgeViewModel` | `TabNavigationTest` con el destino nuevo |
| N10. Ajustes tras probar — **LISTO** (2026-12-29) | `:presentation` | Reglas de columnas y de título de 5h.5. `comicNewsColumns` pierde el parámetro de ancho y deja de usar `shouldStackDetailHeader`; `ComicNewsScreen` ya no calcula el ancho de la ventana; el título de la celda pierde `minLines`. KDoc e imports al día. Sin cambios en `DetailHeaderLayout.kt` ni `CoverDefaults.kt` | `ComicNewsLayoutTest`: 1,0, 1,15 y 1,28 → 3; 1,29 (tolerancia), 1,3 y 2,0 → 2; se borra el caso de ventana estrecha. `DetailHeaderLayoutTest` pasa sin tocarlo. El título, sin test unitario |

Con el plan B, que exige otra autorización del usuario (ADR-060, Decision), `parseComicNewsRss` y
`getAllIds` no se escriben, y N5 usa `newIdsInFirstPage`.

**Detalle de N0.** Cambio temporal, sin commit, que se descarta entero al terminar:
1. `debug` con un `applicationIdSuffix` propio (`.probe`) y otro nombre visible: se instala **al lado** de
   la app y no toca sus favoritos ni sus tarjetas. Hoy `debug` y `release` comparten identificador, y una
   firma distinta obligaría a desinstalar y perderlos;
2. una sola pantalla con el botón "Probar". Nada se pide al abrir ni al rotar. Al pulsarlo, una petición
   al RSS y, al terminar, otra a la primera página de la lista, con el `OkHttpClient` del OPAC de la app
   sin cambios;
3. en pantalla, por cada petición: código HTTP, tipo de contenido, tamaño, si está la estructura
   (`rss > channel` o `table#listcontents`) y número de obras; si falla la conexión, el nombre de la
   excepción. Nunca el contenido;
4. el developer entrega la ruta del APK y no hace él las peticiones.

**Qué hace el usuario:** instala el APK, lo abre, pulsa "Probar" una vez y envía una captura o copia los
datos. Lo esperado es 200 en las dos, unas 83 obras en el RSS y 20 en la lista. Después desinstala la app
de prueba. Conviene probar con la red habitual del móvil; si falla, se puede repetir una vez otro día.

**Muestras para N2.** Los HTML guardados llevan el nombre y el número de usuario de la persona (líneas
782 y 955 de los dos HTML). Reglas:
1. en el repositorio entra **solo** el fragmento `div#usershelves`, dentro de un documento mínimo, y el
   RSS tal cual;
2. del fragmento se quitan los `script`, los formularios de etiquetas y los enlaces de borrar de la lista;
3. antes del commit se busca el nombre, el número y `borrowernumber`. Un apellido puede coincidir con el
   de un autor del catálogo: se mira cada caso;
4. el informe del developer dice qué se quitó.

Faltan dos páginas, que solo puede guardar el usuario, **en una ventana de incógnito y sin iniciar
sesión**: la primera (`page=1`), para confirmar que es igual sin sesión, y la última (`page=5`). Sin
ellas se puede empezar, pero el final de la lista queda probado solo con HTML inventado.

**Comprobaciones manuales** (el usuario, en su móvil, tras N9):

| # | Qué se hace | Qué se espera |
|---|-------------|---------------|
| 1 | Instalar encima de la versión anterior y abrir | Sin puntito ni etiquetas; favoritos y tarjetas intactos |
| 2 | Entrar en Novedades y bajar hasta el final | Unas 83 obras de 20 en 20, sin repetidas; portadas y total en la cabecera |
| 3 | Abrir una ficha y volver; cambiar de pestaña y volver | Mismo sitio de la cuadrícula |
| 4 | El día que la biblioteca añada obras, abrir la app | Puntito; al entrar, "Nuevo" en esas obras y el puntito desaparece |
| 5 | Cerrar la app del todo y abrirla otra vez | Sin etiquetas "Nuevo" |
| 6 | Abrir en modo avión | Ningún aviso; en Novedades, "Sin conexión" y "Reintentar" |
| 7 | Etiqueta sobre portadas claras y oscuras; tema oscuro; fuente al 130 % y al 200 % | Legible y sin tapar la marca de agua; 2 columnas con fuente grande |
| 8 | Barra con cuatro elementos y fuente grande | Las etiquetas caben |
| 9 | Tras N10: Novedades con la letra del móvil tal como está | 3 columnas; el autor, pegado al título también cuando este ocupa 1 línea |

Para probar la 4 sin esperar, el developer puede preparar una versión de prueba, sin commit, que marque
dos obras conocidas como no vistas.

### 7.15 Borrar (X) vuelve al estado inicial (paso S1, rama `feature/search-clear`) — **LISTO**

Petición del usuario (2026-12-29), literal: "Cuando se hace click sobre la X en el input field de la
búsqueda, además de borrar lo escrito, quiero que se borren las obras mostradas, es decir, que se
vuelva a mostrar la pantalla de "Busca un libro"." Sin ADR nuevo: ADR-004 (evento y mutación),
ADR-014 (un único `Job`), ADR-024 (el texto sigue en la UI) y ADR-025 (sin `SavedStateHandle`) no
cambian. Bloque de un solo paso y un commit.

| Paso | Ámbito | Contenido | Criterios de aceptación | Tests |
|------|--------|-----------|-------------------------|-------|
| S1. Borrar la búsqueda | `:presentation` (`search/`) | `SearchUIEvent.ClearSearch`, `SearchMutation.SearchCleared`, su fila en `reduce` (4.5) y en `onEvent` (4.6: cancela `searchJob` y muta). En `SearchScreen`, `onClear` llama a `clearText()`, envía `ClearSearch` y mantiene el foco y el teclado; se quita el comentario que dice que los resultados se quedan | La X lleva a "Busca un libro" desde cualquier estado, sin que una respuesta en curso la sustituya después. Sin peticiones nuevas. Vaciar el campo con el teclado no cambia los resultados. La búsqueda siguiente empieza arriba. Sin cambios en `:domain`, `:data`, cadenas ni dependencias. Done según `CLAUDE.md` | **Reducer:** `SearchCleared` desde `Loading`, `Results`, `Empty`, `Error` e `Initial` da `Initial`. **ViewModel:** con resultados, `ClearSearch` da `Initial` sin llamadas nuevas; durante la primera página y durante la página siguiente, completar después la llamada pendiente deja `Initial`; tras borrar, `LoadNextPage` y `Retry` no hacen nada y una búsqueda nueva funciona |

**Estado guardado:** nada nuevo. Al rotar, cambiar de pestaña o volver de una ficha después de borrar,
sigue `Initial` (vive en el ViewModel) con el campo vacío; tras el cierre del proceso, también. La
posición de la lista se descarta al salir la rama `Results` de la composición (4.7).

**Comprobación manual** (el usuario): buscar, bajar por la lista y tocar la X: campo vacío, "Busca un
libro" y teclado abierto; rotar y cambiar de pestaña: sigue igual; buscar otra vez: la lista empieza
arriba. Tocar la X mientras carga: no aparecen resultados después.

### 7.16 Más de este autor (bloque `feature/more-by-author`, pasos W1 a W7) — **LISTO** (2026-12-29)

Diseño Approved; ADR-066 a ADR-068 Accepted. W1 a W7 se hacen en orden. Modelos: 5i; contratos: `contracts.md`, 3f y 4e;
navegación: `navigation.md`, 6d. Sin dependencias, versiones ni permisos nuevos; `:app` no cambia. Cada
paso compila por sí solo y hasta W6 nada cambia a la vista.

| Paso | Ámbito | Contenido | Tests y criterios |
|------|--------|-----------|-------------------|
| W1. Autores de la ficha | `:domain`, `:data` | `AuthorId`, `AuthorModel`, `linkedAuthors` en modelo, DTO, conversión y datos de prueba; lectura en `parseBookDetail` | Filas de `parseBookDetail` de 4e; los tests actuales pasan sin cambiar lo esperado |
| W2. Obras del autor | `:domain`, `:data` | `getBooksByAuthor`, su caso de uso, `searchByAuthor`, repositorio y *fakes*; muestra guardada (abajo) | El resto de la tabla de 4e; los tests de `search` pasan sin tocarlos |
| W3. Piezas comunes | `:presentation` | Traslado a `common` de 5i.5 y `showAuthor` | La búsqueda se ve y se lee igual; sus tests solo cambian de import |
| W4. Estado y ViewModel | `:presentation` | Los ficheros de 5i.2 a 5i.4 | Reducer: vacía, vacía con más páginas, repetidas, número anunciado, corregido al final, conservado tras un fallo y nulo. ViewModel: una sola petición al crearse, páginas, guardas y reintentos |
| W5. Pantalla de la lista | `:presentation` | `AuthorBooksScreen` con todos los estados y textos | Estados 1 a 7 del diseño |
| W6. Ficha y navegación | `:presentation` | `authorLinks`, `authorDisplayName`, sección y callback; clave `AuthorBooks` y su entrada; `visitId` en `Detail` y `AuthorBooks`, `canOpenDetail` y `canOpenAuthorBooks` (`navigation.md`, 6d); icono `chevron_right` con su entrada en `THIRD_PARTY_NOTICES.md` | `authorDisplayName`: "Loeb, Jeph (1958- )", "Sale, Tim (1956-)", sin fechas, sin coma, dos comas, solo un paréntesis. Mapper: orden y lista vacía. Navegación: `canOpenDetail` y `canOpenAuthorBooks` con cada tipo de clave arriba y sin ninguna; dos claves con los mismos datos y distinto `visitId` tienen distinto `toString()` |

**Muestra para W2:** `obras-an-109788.html`, que el usuario guardó sin sesión en su carpeta Descargas; se
copia a `data/src/test/resources/`. Antes del commit, el developer
busca datos personales con las reglas de 7.14 y anota el resultado en su informe.

**Comprobaciones manuales** (el usuario, en su móvil, tras W6):

| # | Qué se hace | Qué se espera |
|---|-------------|---------------|
| 1 | Ficha de una obra de Jeph Loeb, hasta el final | "Autores" es lo último, con una fila "Obras de {nombre}" por autor (textos desde W7) |
| 2 | Tocar "Obras de Jeph Loeb" | Todas sus obras, también la de origen (desde W7), y un número igual a las tarjetas |
| 3 | Ficha (bajar hasta el final) → lista → otra ficha → lista → la primera ficha; después, atrás hasta el principio | La primera ficha se carga otra vez y aparece arriba. Cada atrás deshace un paso, sin volver a cargar; al final, la primera ficha sigue abajo, como se dejó (ADR-067) |
| 4 | Bajar por la lista, abrir una ficha y volver; rotar | Misma posición, sin volver a cargar |
| 5 | Un autor con más de 20 obras | El número puede cambiar una vez, al llegar al final |
| 6 | Un autor con una sola obra | Una tarjeta, la de origen, y "1 obra" (desde W7) |
| 7 | Modo avión y tocar una fila | "Sin conexión" y "Reintentar" |
| 8 | Entrar desde Novedades y desde Favoritos | Atrás termina en la pestaña de partida |
| 9 | Tocar dos veces muy rápido una tarjeta o una fila de autor | Se abre una sola pantalla: un atrás basta para volver |
| 10 | Con el camino de la comprobación 3 abierto, hacer que Android cierre la app en segundo plano y volver | Se ve la misma pantalla, que se carga otra vez; atrás recorre el mismo camino |

**Paso W7. La lista incluye la obra de origen, y textos nuevos — LISTO** (2026-12-29), tras W6. ADR-068
Accepted y los tres textos decididos por el usuario (5i.6). Es un solo paso porque
quitar el parámetro toca las tres capas a la vez y a medias no compila.

| Ámbito | Contenido | Tests |
|--------|-----------|-------|
| `:domain` | `getBooksByAuthor` y su caso de uso sin `excluded`; `FakeCatalogRepository` (`BooksByAuthorCall` sin `excluded`) | Caso de uso: pasa autor y página |
| `:data` | `searchByAuthor` sin `excludedBiblionumber`; sin caso especial en la redirección; repositorio sin filtro ni resta | Los de `contracts.md`, 4e.1; los de `search` pasan sin tocarlos |
| `:presentation` | ViewModel y fábrica (5i.6); clave `AuthorBooks` y `openAuthorBooks` sin `sourceBookId` (`navigation.md`, 6d); comentarios; los tres textos de 5i.6 en `strings.xml` | Los actuales de ViewModel, reducer y navegación, adaptados a las firmas nuevas |

Tras W7, el usuario repite las comprobaciones manuales 1, 2 y 6 de la tabla anterior.

**Paso W8. Ordenar por año — LISTO** (2026-12-29), tras W7.
[ADR-069](adr/ADR-069-orden-por-ano-de-las-obras-de-un-autor.md) Accepted y `pubdate_asc` comprobado por el
usuario en su navegador; con más de 20 obras no consta prueba (comprobación 4). Es un solo paso porque el parámetro nuevo toca las tres capas.

| Ámbito | Contenido | Tests |
|--------|-----------|-------|
| `:domain` | `BookOrderModel`; parámetro `order` en `getBooksByAuthor` y su caso de uso; `FakeCatalogRepository` | Los de `contracts.md`, 4e.2 |
| `:data` | `sort_by` en `searchByAuthor` y `searchUrl`; `toSortBy()` | Los de 4e.2; los de `search` pasan sin tocarlos |
| `:presentation` | 5i.7: estado, evento, mutación, reducer, conversión, ViewModel, fila con botón y menú, textos e iconos | Reducer: cambio de orden desde `Books`, `Loading` y `Error`; número conservado; reintento con el mismo orden; `showsOrder` con 1 obra, 2 obras, y 1 con más páginas. ViewModel: la primera petición es la de más recientes; mismo orden, sin petición; otro orden, página 0; las páginas siguientes llevan el orden activo; cambiar durante la carga de una página o de otro orden descarta el resultado anterior; volver al otro orden tras un fallo |

**Comprobaciones manuales de W8** (el usuario, en su móvil):

| # | Qué se hace | Qué se espera |
|---|-------------|---------------|
| 1 | Abrir "Obras de Jeph Loeb" | "Más recientes" y las obras de la más nueva a la más antigua |
| 2 | Elegir "Más antiguas" | Tarjetas fantasma; después, el orden contrario, desde arriba y con el mismo número |
| 3 | Abrir una ficha y volver; rotar | Se conservan el orden y la posición. Al salir y entrar de nuevo, "Más recientes" |
| 4 | Un autor con más de 20 obras, en los dos órdenes, hasta el final | El orden sigue bien entre páginas y el número final es el mismo en los dos |
| 5 | Un autor con una sola obra | "1 obra", sin botón |
| 6 | Modo avión y cambiar el orden | Aviso con "Reintentar" bajo el botón; con conexión, reintentar pide el orden elegido |

### 7.17 Título corto y "Autoría" en la ficha (paso X1) — **LISTO** (2026-12-30)

Modelo y regla: 5j. Un solo paso y un commit, solo `:presentation`. **Parte del código sin commitear**
del árbol de trabajo (`CoverDefaults.kt`, `ShortTitle.kt`, `DetailContent.kt`, `DetailScreen.kt` y
`strings.xml`): no se descarta ni se reescribe; se conserva lo que se ve y se mueve la lógica.

| Ámbito | Contenido | Tests |
|--------|-----------|-------|
| `DetailUIState.kt`, `DetailUIMapper.kt` | `shortTitle`, `credits` y `showDataSection` (5j) | `DetailUIMapperTest`: `title` completo y `shortTitle` cortado; `credits` con mención y vacía sin ella; `showDataSection` cierta solo con mención, y falsa sin mención, editorial ni ISBN |
| `detail/CreditLines.kt` (nuevo) | `creditLinesOf`, `creditLineOf` y `ClosingPeriod`, trasladadas desde `DetailContent.kt` | `CreditLinesTest` (nuevo): todas las filas de la tabla de 5j |
| `common/ShortTitle.kt` | `responsibilityOf`, sin cambios | `responsibilityOf`: con mención, sin barra, `Título /`, `/ Autor`, y con dos barras (todo lo posterior a la primera) |
| `DetailContent.kt`, `DetailScreen.kt` | Leen `shortTitle`, `credits` y `showDataSection`; sin llamadas a las funciones de texto | `DetailCoverOverlayTest` y `DetailFavoriteTest`: solo los campos nuevos en sus construcciones |
| `CoverDefaults.kt` | Umbral de 320 dp, ya en el código | `DetailHeaderLayoutTest`: los casos de 339 y 340 dp pasan a 319 dp (apilada) y 320 dp (lado a lado), también en el nombre |

**Criterios:** se ve igual que en la versión probada por el usuario; búsqueda, Favoritos y Novedades no
cambian; sin dependencias ni cambios en `:domain` o `:data`. Done según `CLAUDE.md`.

### 7.18 Explorar (bloque `feature/explore`, pasos E1 a E5) — **E1 a E5 LISTOS, en orden** (2026-12-30)

[ADR-071](adr/ADR-071-comics-por-tematica.md), [ADR-072](adr/ADR-072-lista-de-obras-comun.md) y
[ADR-073](adr/ADR-073-explorar-quinto-destino.md) Accepted; diseño Approved. Modelos: 5k; contratos: `contracts.md`, 3g y 4f; navegación: `navigation.md`, 6e.

Un paso, una tarea del developer; en orden. Cada uno compila por sí solo y **hasta E5 nada cambia a la vista**. Sin
dependencias, versiones ni permisos nuevos; `:app` no cambia.

| Paso | Ámbito | Contenido | Tests y criterios |
|------|--------|-----------|-------------------|
| E1. Lista común | `:presentation` | `authorbooks` pasa a `booklist` (5k.1), con `BookListSource.Author`, `orders`, `emptyText` y `BookCardInfo` con sus dos primeros valores | Los tests actuales pasan, adaptados solo a los nombres y al orden inicial explícito. La lista de un autor y la búsqueda se ven y se leen igual |
| E2. Datos de una temática | `:domain`, `:data` y la conversión del orden en `:presentation` | `contracts.md`, 3g y 4f; `BookOrderUIModel.MOST_POPULAR` con su texto "Más populares" (necesario para compilar); muestra de géneros (abajo) | Tabla de 4f. El menú de un autor sigue con dos órdenes; los tests de `search` y `searchByAuthor` pasan sin tocarlos |
| E3. Lista de una temática | `:presentation` | `BookListSource.Theme`, `AUTHOR_ABOVE_YEAR` y el texto de lista vacía | ViewModel: la primera petición de una temática es la página 0 por popularidad; cambio de orden y páginas siguientes con temática; con autor nunca se llama al caso de uso de temáticas, ni al revés. `orders` de cada origen |
| E4. Pantalla Explorar | `:presentation` | Paquete `explore` (5k.2), 14 iconos, colores y textos | `toModel`: las 14, sin repetir; orden de las casillas del diseño; `exploreColumns` con 1,0, 1,29, 1,3 y 2,0. Sin vistas previas (decisión del usuario, 2026-12-30) |
| E5. Navegación y barra | `:presentation` | `navigation.md`, 6e: destino, pila, clave `ThemeBooks`, icono `explore` y tope de letra | `TabNavigationTest`: atrás y toque para `EXPLORE`, orden de la barra, `canOpenThemeBooks`. `cappedFontScale` con 0,85, 1,0, 1,2, 1,3 y 2,0 |

**Muestra para E2:** de `Generos.html` (carpeta Descargas del usuario) solo se copia el elemento
`li#index-term-genre_id`, como `data/src/test/resources/genre-facet.html`. No entra la página entera. Antes del
commit, el developer busca datos personales con las reglas de 7.14 y anota el resultado en su informe.

**Comprobaciones manuales** (el usuario, en su móvil, tras E5):

| # | Qué se hace | Qué se espera |
|---|-------------|---------------|
| 1 | Mirar la barra, con letra normal y muy grande | Cinco elementos, botón redondo en el centro, ninguna etiqueta cortada ni en dos líneas; el puntito no toca al vecino |
| 2 | Abrir Explorar, en claro y en oscuro | Las 14 casillas; cada icono en su color; las dos de una fila, igual de altas |
| 3 | Explorar en modo avión | Se ve igual; al tocar una casilla, "Sin conexión" |
| 4 | Abrir las 14 temáticas, una a una y sin prisa | Todas tienen obras y son cómics; Terror, unas 160, y Superhéroes, unas 311 |
| 5 | Superhéroes, bajar varias páginas | Carga de 20 en 20, sin repetidas; autor sobre el año |
| 6 | En Terror, cambiar entre los tres órdenes y bajar una página en cada uno. **El orden por año no está probado con esta consulta (ADR-071)** | Desde arriba y con el mismo número; en los de año, los años de verdad van en orden. Si no, se para y se avisa al architect |
| 7 | Abrir una ficha y volver; rotar; cambiar de pestaña | Mismo orden y posición, sin volver a cargar |
| 8 | Atrás desde la lista y desde Explorar | A Explorar; a Búsqueda |
| 9 | "Obras de" un autor | Como antes, con dos órdenes |
| 10 | Letra al 130 % o más | Casillas en una columna, sin palabras partidas |

### 7.19 Ejemplares que faltan en la ficha (paso Y1, rama `feature/detail-copies`) — **LISTO** (2026-12-30)

[ADR-074](adr/ADR-074-ficha-solo-con-ejemplares-de-la-biblioteca.md) Accepted. Contrato: `contracts.md`, 4g. Un solo
paso y un commit, solo `:data`, sin cambios de diseño.

La prueba previa sin ejemplares ya está hecha, con un código de biblioteca inexistente: la web no da error, avisa y
lista los de otras bibliotecas. La app los descarta con `isFromTargetLibrary()`.

| Ámbito | Contenido |
|--------|-----------|
| `OpacCatalogRemoteDataSource.kt` | `detailUrl` con `viewallitems=1` y `homebranch=BC`; `BC` definido una sola vez |
| `data/src/test/resources/detail-2118251-bc.html` (nuevo) | Fragmento de `AbismoDelOlvidoBC.html` (abajo) |
| `data/src/test/resources/detail-2118251-other-libraries.html` (nuevo) | Fragmento de `AbismoDelOlvidoVacio.html` (abajo) |
| `BookDetailParser.kt` y conversiones | Sin cambios |

**Muestras:** de cada página (carpeta Descargas del usuario) solo se copian cuatro elementos, dentro de un
`<html><body>` mínimo: `abbr.unapi-id`, `span.Z3988`, `h1.title` y `div#holdings`. De la segunda se conservan el
aviso, la paginación y las 25 filas. No entran la página entera, la cabecera ni ningún `<script>`. Antes
del commit, el developer busca datos personales, cookies y tokens con las reglas de 7.14 y anota el resultado en su informe.

| Test | Qué comprueba |
|------|---------------|
| `detailUrl` | Dirección exacta: ruta, `biblionumber`, `viewallitems=1` y `homebranch=BC`, una vez cada uno; sin `offset` ni `language` |
| `getBookDetail` | La petición lleva el filtro y `language=es-ES`; es una sola |
| Búsqueda con un único resultado | La segunda petición lleva el filtro aunque `Location` no lo traiga; siguen siendo dos |
| Parser con la muestra `bc` | Un ejemplar: biblioteca de origen González Garcés, "Comicteca", "CE ROC abi", `InStock`, `available`, sin fecha |
| Conversiones con la muestra `bc` | `toModel()`: una copia disponible. `toSearchResultDto()`: disponible |
| Sin ejemplares propios (muestra `other-libraries`) | El parser lee 25 ejemplares, varios disponibles; `toModel()` da `copies` vacía y `toSearchResultDto()`, no disponible; sin error |
| `getBookDetail` sin ejemplares propios | Con esa muestra como respuesta, una sola petición: no se pide la página 2 |
| Tabla vacía o ausente | La muestra `bc` sin filas y sin tabla da `copies` vacía y no disponible, sin error |
| Filas mezcladas | Con filas de otras bibliotecas añadidas a `bc`, `copies` solo tiene la de la González Garcés |
| Más de 25 propios | Con 26 filas propias en el HTML salen las 26: la app no pone ningún tope |

Los tests actuales pasan sin cambiar lo que esperan. Done según `CLAUDE.md`.

**Comprobaciones manuales** (el usuario, en su móvil, tras Y1):

| # | Qué se hace | Qué se espera |
|---|-------------|---------------|
| 1 | Buscar "El abismo del olvido" y abrir la ficha | Un ejemplar, "CE ROC abi", Comicteca, con el mismo estado que en la web |
| 2 | Una búsqueda que dé esa obra como único resultado | La tarjeta muestra la misma disponibilidad que la ficha |
| 3 | Guardarla en Favoritos y comprobar disponibilidad | Signatura y sala; mismo estado que la ficha |
| 4 | Si ya estaba guardada sin ejemplares, abrir su ficha y volver a Favoritos | Aparecen la signatura y la sala |
| 5 | Una obra con varios ejemplares en la biblioteca y otra con uno prestado | Los mismos que en la web, con la fecha de devolución |
| 6 | Una obra sin ejemplares en la biblioteca, si se puede llegar a ella desde la app (por ejemplo, un favorito antiguo) | "Sin ejemplares", no "ya no está en el catálogo". Es el caso real que falta por probar con `BC`; si no se encuentra ninguna, no bloquea |
| 7 | Si se conoce una obra con más de 25 ejemplares en la propia biblioteca, abrirla en el navegador con el filtro y en la app | Se anota si la web pagina y si faltan ejemplares en la app; es un límite aceptado en ADR-074, no bloquea |

### 7.20 Temáticas en la ficha (bloque `feature/detail-themes`, pasos G1 a G3) — **LISTO** (2026-12-30)

[ADR-075](adr/ADR-075-tematicas-en-la-ficha.md) Accepted. Diseño Approved. Modelos: 5l;
contratos: `contracts.md`, 3h y 4h; navegación: `navigation.md`, 6f.

Un paso, una tarea del developer; en orden. Cada uno compila por sí solo y **hasta G3 nada cambia a la vista**. Sin
dependencias, versiones ni permisos nuevos; `:app` no cambia.

| Paso | Ámbito | Contenido | Tests y criterios |
|------|--------|-----------|-------------------|
| G1. Temáticas en los datos | `:domain` y `:data` | `themes`, `subjects`, `comicThemesOf`, traslado de `genreName` y muestra nueva (abajo) | Tabla de 4h. Los tests de `searchByGenre`, `encodeGenre` y `genreName` pasan, cambiando solo imports |
| G2. Modelo compartido | `:presentation` | `ComicThemeUIModel`, `ComicThemeColors.kt` y su mapper pasan a `common`, con `ComicThemeModel.toUIModel()`; `BookDetailUIModel.themes` | Mapper: ida y vuelta de las 14; ficha con las temáticas en el orden de Explorar aunque lleguen en otro; vacía sin ninguna; iguales con `copies` vacía. Explorar se ve igual |
| G3. Pills y navegación | `:presentation` | `softColor`, `ThemePills`, la sección en `DetailContent`, textos, `onThemeClick` y `navigation.md`, 6f | `TabNavigationTest`: `canOpenBookList` es falsa sobre `AuthorBooks` y sobre `ThemeBooks`, y cierta sobre `Detail` y `Explore`. En emulador: claro, oscuro, letra al 200 % y área táctil de 48 dp |

**Muestra para G1:** `data/src/test/resources/detail-2118251-subjects.html`, con tres elementos de `AbismoDelOlvidoBC.html`
(carpeta Descargas del usuario) dentro de un `<html><body>` mínimo: `abbr.unapi-id`, `h1.title` y
`span.results_summary.subjects`. No entran la página entera, la cabecera ni ningún `<script>`. Antes del commit, el
developer busca datos personales, cookies y tokens con las reglas de 7.14 y anota el resultado en su informe.

**Comprobaciones manuales** (el usuario, en su móvil, tras G3):

| # | Qué se hace | Qué se espera |
|---|-------------|---------------|
| 1 | Abrir "El abismo del olvido" | Tras los ejemplares, "Temáticas" con Histórico y Social y político, a la vez que la ficha |
| 2 | Abrir una novela | Ni título ni hueco |
| 3 | Tocar una pill | Su lista, por popularidad, sin barra inferior; atrás vuelve al mismo punto de la ficha |
| 4 | Desde Explorar, abrir varios cómics de una temática | Todos muestran esa temática. **Si alguno no, se anota cuál y se avisa al architect** |
| 5 | Si se encuentra un libro *sobre* cómics, abrirlo | Se anota si muestra alguna temática; no bloquea (ADR-075) |
| 6 | Una obra sin ejemplares en la biblioteca, si se encuentra | Las pills se ven igual |
| 7 | Abrir fichas desde Búsqueda, Novedades, Favoritos y Explorar, y tocar una pill en cada una | Igual en las cuatro; atrás vuelve por el mismo camino |
| 8 | Ficha, pill, otra ficha, otra pill, y atrás hasta el principio | Un paso cada vez; las anteriores, como se dejaron |
| 9 | Tocar dos pills, o una pill y un autor, muy seguidos | Se abre una sola lista |
| 10 | Tocar una pill en modo avión | "Sin conexión" en la lista; atrás, la ficha sigue ahí |
| 11 | Claro, oscuro y letra muy grande | Colores del diseño; nombres enteros, en varias líneas si hace falta |
| 12 | Favoritos: abrir, comprobar disponibilidad y volver | Como antes |

### 7.21 Filtro en las temáticas de cómic (bloque `feature/theme-filter`, pasos L1 a L5) — **L1 a L5 LISTOS, en orden** (2027-01-01)

ADR-078, ADR-079 y ADR-081 Accepted; diseño Approved. Modelos: 5m; contratos: `contracts.md`, 3i, 4i y 4k. **Va primero:** la
consulta completa ya está probada, mejora listas que ya existen y el bloque infantil la reutiliza.

En orden; hasta L4 nada cambia a la vista. Sin dependencias, versiones ni permisos nuevos.

| Paso | Ámbito | Contenido | Tests y criterios |
|------|--------|-----------|-------------------|
| L1. Datos | `:domain`, `:data` y la llamada en `:presentation` | `ComicFilterModel`, `ThemeSearchRequest`, `searchByTheme`; `booklist` pasa un filtro vacío | Tabla de 4i, filas de URL y años. Sin filtros, la misma dirección que hoy |
| L2. Estado | `:presentation` | `filter`, `currentYear`, eventos, mutación, `visibleBooks`, `filterOptions` y conversiones | Reducer y ViewModel de 5m: qué pide y qué no, cancelación, disponibles sin repetir peticiones; con un autor nunca hay filtro |
| L3. Panel | `:presentation` | Panel inferior y validación de años, sin conectar | `validateYears`: las tablas de la sección 6 del diseño |
| L4. Lista | `:presentation` | Botón, chips, contadores, estados vacíos y panel conectado | Textos de los chips de año; texto de número con 0, 1 y varias disponibles. Emulador: claro, oscuro, letra al 200 % y teclado abierto |
| L5. "Infantil" sin la Comicteca | `:data` | `excludesComicRoom` | Tabla de `contracts.md`, 4k. Las demás consultas, idénticas a las de L4 |

**Comprobaciones manuales** tras L5:

| # | Qué se hace | Qué se espera |
|---|-------------|---------------|
| 1 | Histórico: Europeo, Adulto y de 2022 a 2026 | Unas 38 obras; al bajar, la segunda página sin repetidas |
| 2 | Superhéroes: Americano; Terror: Manga | Unas 274 y unas 5 |
| 3 | "Solo disponibles" en una temática larga, sin tocar nada | Se llena la pantalla y se para. **Se anota "Revisadas": si pasa de 100 sin llenarla, se avisa al architect (ADR-079)** |
| 4 | Quitar "Solo disponibles" | Aparecen todas al instante |
| 5 | Cada orden con filtros; ficha y volver; rotar | Se conservan los filtros y la posición |
| 6 | Años: uno solo, un extremo y los errores | Lo que dice el diseño |
| 7 | "Obras de" un autor | Como antes, sin "Filtrar" |
| 8 | Superhéroes: Infantil; Manga: Infantil | Unas 13, sin "El Castigador", "Kick-Ass" ni Batman (queda una edición de "Crisis en tierras infinitas"); unas 8 |

### 7.22 Explorar infantil (bloque `feature/explore-children`, pasos I1 a I5) — **I1 a I5 LISTOS, en orden** (2027-01-01)

ADR-076, ADR-077, ADR-080, ADR-081 y ADR-082 Accepted; diseño Approved. Empieza con el bloque 7.21 fusionado en `main`. Modelos: 5n; contratos:
`contracts.md`, 3j, 4j y 4k; navegación: `navigation.md`, 6g.

| Paso | Ámbito | Contenido | Tests y criterios |
|------|--------|-----------|-------------------|
| I1. Listas infantiles | `:domain` y `:data` | `getChildrenBooks`, los 12 géneros y muestras (abajo) | Tabla de 4j |
| I2. Ficha | `:domain` y `:data` | `isForChildren` y `childrenThemes`. **Ajuste de I1 (ADR-082), en un commit aparte:** `hasChildrenList` y el `require` de `ChildrenListModel.Comics` | Tabla de 4j; sin peticiones nuevas; Favoritos guarda lo mismo. Los tests de I1 que recorren las 14 temáticas con `Comics` (`ChildrenListModelTest`, `ChildrenGenresTest`, `DefaultCatalogRepositoryTest`) pasan a las 13; test nuevo: con `EROTIC` falla |
| I3. Lista | `:presentation` | `BookListSource.Children`, edad en el filtro y textos | Edades ofrecidas en cada lista; con esta fuente no se llama a los otros casos de uso |
| I4. Explorar | `:presentation` | Selector, 12 casillas, iconos y `navigation.md`, 6g | Las 12, sin repetir; `canOpenBookList` con las claves nuevas; claves guardadas de `ThemeBooks` siguen valiendo |
| I5. Pills | `:presentation` | `ThemeTargetUIModel` en la ficha y su destino | Mapper: adulto igual que hoy; infantil con las dos familias; "Aventuras" y "Humor" unidas; orden; "Erótico" se omite en un libro infantil y se conserva en otro (ADR-082) |

**Muestras para I1 e I2**, de la carpeta Descargas del usuario: `li#index-term-genre_id` de `Generos-infantil2.html` y, de
`AntonPiñon.html`, `abbr.unapi-id`, `h1.title`,
`span.results_summary.subjects` y `div#holdings`. Nunca la página entera ni un `<script>`. Antes del commit se buscan
datos personales con las reglas de 7.14.

**Comprobaciones manuales** tras I5:

| # | Qué se hace | Qué se espera |
|---|-------------|---------------|
| 1 | Abrir las 12 casillas | Todas con obras y sin vídeos. Aventuras, unas 1850, sin "Vagabond"; Animales, unas 930; Cuentos, algo menos de 3600; Humor, algo menos de 1020. Puede quedar algún cómic de adultos suelto (ADR-076) |
| 2 | En "Animales", buscar a Antón Piñón | Aparece |
| 3 | Bajar varias páginas con cada orden | Sin repetidas; en los de año, los años en orden |
| 4 | "Cómic": filtro de edad | Sin "0 a 5" y con la ayuda |
| 5 | Ficha de Antón Piñón | "Humor" y "Animales". "Humor" abre la lista infantil, donde no está este libro (ADR-080) |
| 6 | Un cómic infantil de superhéroes: tocar la pill | Solo cómics de 6 a 13 |
| 7 | Una novela y un cómic de adultos | Como antes |
| 8 | Cambiar de lado, de pestaña, rotar; cerrar la app y abrirla | Se mantiene el lado; al abrir de nuevo, "Cómics" |
| 9 | En "Humor" y en "Aventuras", aplicar cada edad sola: "0 a 5", "6 a 8" y "9 a 13" | Cada una da obras, menos que sin filtro y sin vídeos |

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
- 2026-12-11, Tarjeta de socio (Proposed, pendiente del usuario). Palabras del usuario,
  transmitidas literalmente por la sesión principal: "Quiero implementar otra
  funcionalidad: Añadir y ver la tarjeta de socio de la biblioteca. Añadir en la barra
  inferior de navegación un nuevo botón, circular y destacado. Sólo un icono, quizás un
  código de barras? Cuanco se haga click debe abrir una pantalla (no tiene por qué
  desaparecer la barra de navegación). Esa nueva pantalla tendrá dos estados: 1- Si el
  usuario no ha añadido todavía su tarjeta de socio: Se mostrará un mensaje diciendo que
  añada su tarjeta de socio y un botón o algo para navegar en los directorios del
  dispositivo y adjuntar una imagen. Esa imagen será una captura de pantalla que haya hecho
  el usuario previamente de su tarjeta de usuario de la biblioteca. 2- Si el usuario ya ha
  añadido su tarjeta de socio: Se mostrará dicha captura de pantalla. Deberá haber un botón
  o algo para borrar la tarjeta que tiene añadida, por si quiere cambiarla. También habrá
  opción de añadir varias tarjetas de socio. Para diferenciarlas, se podrá poner un nombre
  a cada tarjeta y se mostrará en pantalla. Aprovecha para hacer otro cambio: La barra
  inferior de navegación me parece muy alta, quita mucho espacio de pantalla. DAme
  opciones, quizás quitar el texto de los iconos y que sólo aparezcan la lupa y el
  corazón?"; "A) El botón debe de estar en el centro. Si se pulsa atrás debe ir a
  "Busqueda". La barra no debe hacer nada, simplemente que quede marcado el icono. El
  borrar sí debe pedir confirmación. Un máximo de 5 tarjetas. Se podrá cambiar de una
  tarjeta a otra haciendo swipe. No hacer nada de subir el brillo."; "1. El icono barcode
  está bien. 2. Opción 3: Compacta con etiquetas pequeñas. Antes de decidir, quiero probar
  y ver cómo se ve en el móvil 3. Sólo el botón central."; "Apruebo el diseño. Quiero que
  se haga en una nueva rama."
  - Secciones 5d (Tarjeta de socio), 5e (Nueva tarjeta e imagen ampliada) y 7.7 (bloque
    `feature/member-card`, pasos M1 a M14) nuevas, todas Proposed, a partir de ADR-041 a
    ADR-045.
  - La tarjeta visible vive en el `UIState` (`currentCardId`) para que el alta y el borrado
    sean reglas puras del reducer y se prueben con tests unitarios.
  - La barra va en su propio paso (M9) para probar la altura provisional antes del resto.
  - Huecos del diseño elevados al designer (`open-questions.md`, 2026-12-11): texto de
    "sin espacio" al preparar o guardar y comportamiento al sustituir la imagen en el
    estado 5. Propuesta provisional en 5d.6 y 5e.4.
  - Decisiones menores del architect: nombres de paquetes (`membercards`,
    `newmembercard`), de clases y de ficheros; `common/StoredImage.kt`; nombres de
    iconos.
- 2026-12-11: ADR-041 a ADR-045 Accepted, opción A en todos (incluida la exclusión de la
  copia en la nube y de la transferencia entre dispositivos). Palabras del usuario,
  transmitidas literalmente por la sesión principal: "Recomendadas." y "Voy a salir y no
  voy a estar en media hora, desarrolla todo para que pueda probar a la vuelta, no quiero
  que haya bloqueos".
  - 5d, 5e y 7.7 pasan a vigentes.
  - Por indicación de la sesión principal, los tres huecos de diseño no esperan al usuario:
    se adoptan las propuestas del architect como decisiones Minor del designer (texto
    "No hay espacio para guardar la imagen. Libera espacio e inténtalo de nuevo.",
    sustituir la imagen en el estado 5 sin abrir "Nueva tarjeta" y diálogo del límite al
    guardar que cierra la pantalla). Se confirman en la revisión del bloque.
  - 7.7 añade las dependencias entre pasos y las decisiones conservadoras del architect
    para ambigüedades residuales.
- 2026-12-11: alineado con el diseño del designer, a petición de la sesión principal (los
  textos y la forma visible son del designer). "Sin espacio al guardar" pasa a ser el
  diálogo de `tarjeta-de-socio.md` (sección 6, caso (a); sección 9): "No se pudo guardar" /
  "No hay espacio para guardar la tarjeta. Libera espacio e inténtalo de nuevo." /
  "Entendido", sin cerrar la pantalla. En 5e se retiran `StorageFull` y `saveFailed` y se
  añaden `showNoSpaceDialog`, el evento y la `Mutation` `NoSpaceDialogDismissed`. Sin
  espacio al preparar la imagen (caso que el diseño no cubre): mismo diálogo y panel del
  paso 6 (decisión Minor del architect). El texto anterior de la entrada de arriba queda
  sustituido. Revisados los demás textos de 5d, 5e y 7.7 frente a la sección 9 del diseño:
  coinciden.
- 2026-12-11: documentación alineada con lo implementado en `feature/member-card`, sin
  cambiar ni sustituir decisiones de ADR. El usuario probó el bloque en su móvil; palabras
  transmitidas literalmente por la sesión principal: "Acabo de probar y está todo perfecto.
  Actualiza la documentación necesaria, haz commit, push y crea PR." Cambios: 5d.7 (filtro
  `cardShownIds` del primer valor del pager; `maxLengthTrim`; `isValidCardName`); 5e.1
  (`canSave`); 5e.6 (firma real de `NewMemberCardScreen` con `hiltViewModel(key =
  sourceUri)`, estado `Preparing` con indicador y texto, `maxLengthTrim`, `Locale.ROOT`);
  5e.7 (imagen ampliada tal como está); 7.7 (M1 a M14 implementados y probados por el
  usuario; altura de la opción 3 de ADR-045 confirmada; fila 16 precisada: sin barras de la
  app; decisiones Minor del bloque); 5d.6 y 5e.6 (decisiones Minor de los huecos de diseño
  aceptadas con el bloque).
- 2026-12-17: diseño de portadas Approved (palabras del usuario, transmitidas literalmente por
  la sesión principal: "Recomendadas las tres, apruebo el diseño"). 5f y 7.8 pasan a vigentes
  y 7.8 queda LISTO: medidas exactas en `CoverDefaults` (un solo fichero para lo marcado "a
  confirmar"), comportamiento de `CoverImage` con `rememberAsyncImagePainter` y fundido
  propio, recurso `ic_open_book` del mockup (propio, sin aviso de terceros), cabecera apilada
  con `containerSize` y `fontScale`, y pasos C1 a C8 con sus tests. Decisiones Minor del
  architect: fundido solo si el esqueleto llegó a verse; esqueleto de la ficha con la misma
  regla de apilado; separación vertical de 16 dp al apilar; timeouts por defecto sin cambios
  (respuestas al designer en `docs/open-questions.md`, 2026-12-17).
- 2026-12-17, fallo de portadas visto por el usuario en su dispositivo (ficha de
  978-84-15628-07-1 sin portada) y petición de portada local por `biblionumber`. El architect
  propone ADR-050 (ISBN de la obra, Proposed) y ADR-051 (portada local de la Rede, Proposed);
  añade 5f.5 y 7.8.1 (C9 a C13, **no listos**). C9 no depende de ADR-051. Sin cambios en lo
  vigente de 5f ni de 7.8.
- 2026-12-17, ADR-050 Accepted ("Acepto ADR-050, haz C9", palabras del usuario transmitidas
  literalmente por la sesión principal): C9 pasa a **LISTO**, con el contrato en
  `contracts.md`, 3d (vigente) y el valor esperado de `84-8431-474-X` corregido a
  `9788484314745` (el plan decía `9788484314749`, mal calculado). C10 a C13 siguen **no listos**
  (ADR-051 Proposed).
- 2026-12-17, ADR-051 Accepted ("Quiero utilizar biblionumber para obtener la imagen"): C10 a C12
  **LISTOS**; C13 no listo hasta la decisión de diseño.
- 2026-12-17, decisión de diseño de las imágenes de la Rede (decisión 3 de la entrada de
  `docs/open-questions.md`). Palabras del usuario, transmitidas literalmente por la sesión
  principal: "Sí, commitea la documentación y mantén el diseño". Se mantiene el diseño Approved,
  sin cambios en `docs/design/` ni designer; ADR-051 no se edita. 5f.5 se completa sin decisiones
  nuevas (cambio interno mínimo de `CoverImage`, tabla de qué se ve, proporciones y franjas
  calculadas a mano descontando el borde de 1 dp) y C13 pasa a **LISTO** tras C12; comprobación 14
  nueva (misma obra con imagen de la Rede en la lista y de CEGAL en la ficha).
- 2026-12-21, ADR-052 Accepted ("Acepto ADR-052 con las tres recomendaciones", palabras del usuario
  transmitidas literalmente por la sesión principal): sección 7.8.2 nueva con el paso C14 (**LISTO**
  tras C13 aprobado; solo `:data`) y las comprobaciones 15 a 18. Sin cambios en 5f, `UIState`,
  `UIEvent`, `UIModel` ni en `CoverImage`.
- 2026-12-22, ADR-053 Proposed (el usuario elige la opción 1, "Sí, pásaselo al architect con la
  opción 1", palabras transmitidas literalmente por la sesión principal; falta confirmar el ADR):
  sección 7.8.3 nueva con el paso C15 (**no listo**; solo `:data`) y las comprobaciones 19 a 21.
  Sin cambios en 5f, `UIState`, `UIEvent`, `UIModel` ni en `CoverImage`.
- 2026-12-22, ADR-053 Accepted ("Acepto ADR-053 con GIFs sintéticos", palabras del usuario
  transmitidas literalmente por la sesión principal): C15 **LISTO** tras C14 (aprobado, `7fce625`);
  los tests usan solo GIF sintéticos.
- 2026-12-23, portada ampliada en la ficha. Petición del usuario: "Quiero otra funcionalidad: En la
  pantalla de detalle, cuando se haga click sobre la imagen, se muestre en grande"; diseño aprobado
  con "Apruebo el diseño con las tres recomendaciones" (palabras transmitidas literalmente por la
  sesión principal). El architect redacta ADR-055 (**Proposed**) y añade 5g y 7.10 (Z1 y Z2, **plan,
  no listos**). Hallazgo verificado: `rememberAsyncImagePainter` ya carga las portadas a su tamaño
  original, así que la capa reutiliza la imagen de la caché en memoria sin decodificar ni pedir nada
  (ADR-055, hechos 2 y 3). Decisiones Minor del architect, dentro del ADR (puntos de detalle 1 a 5):
  estado con `rememberSaveable` que se anula fuera de `Content`, fundido con `AnimatedVisibility`,
  `LightSystemBarIcons` a `common/`, ficha fuera de TalkBack con `clearAndSetSemantics`, toque sin
  semántica propia; además, "Ampliar portada" entra en Z2 (no en Z1) para que lint no avise de un
  recurso sin uso, y "Cerrar" de la capa es una cadena propia de la ficha.
- 2026-12-23, ADR-055 **Accepted** ("Acepto ADR-055 con las dos recomendaciones", palabras del
  usuario transmitidas literalmente por la sesión principal): punto 1 A (capa dentro de
  `DetailScreen` con `BackHandler`) y punto 2 A (misma petición que la ficha, desde memoria). 5g y
  7.10 pasan a vigentes; Z1 **LISTO**, Z2 tras Z1 aprobado. Se conserva como contingencia la opción
  B del punto 1 (destino de navegación, con ADR nuevo) si falla la comprobación 4 de 7.10.
- 2026-12-24, reordenar Favoritos sin arrastre. Palabras del usuario transmitidas literalmente por
  la sesión principal: "Arrastrar es incómodo"; diseño M1 aprobado con "Apruebo M1 con las otras dos
  recomendaciones". El architect redacta ADR-056 (entonces **Proposed**) y añade 5c.11 y 7.11 (O1 a O3,
  **plan, no listos**), con una nota en 5c.8.
  - Decisiones Important para el usuario: los puntos 1, 2 y 3 de ADR-056.
  - Decisiones Minor del architect, en el ADR (puntos de detalle 1 a 10):
    - `movedBy`/`movedTo`, con el destino limitado a la lista;
    - `Saver` solo con `movingId` y `draftOrder`; el modo se recupera también tras el cierre del
      proceso y se reconcilia al llegar `Content`;
    - intervalos de 400, 333 y 125 ms en una función pura, y el `onClick` ignorado tras repetir;
    - `keepVisibleDelta` con 16 dp de margen; colocación de unos 100 ms solo en el modo;
    - `combinedClickable` con su háptico por defecto y ninguno más;
    - en el modo, tocar otra tarjeta no hace nada;
    - acciones de TalkBack solo si son posibles; anuncio limitado con `shouldAnnounceMove`;
    - la barra de mover en el `Scaffold` de la pantalla, con el inset del sistema.
  - Ninguna dependencia que quitar: el arrastre usaba solo Compose Foundation.
- 2026-12-24, ADR-056 **Accepted** ("Acepto ADR-056 con las tres recomendaciones", palabras del
  usuario transmitidas literalmente por la sesión principal): punto 1 A (modo en la pantalla, un solo
  `Reorder` al salir), punto 2 A (se quita el arrastre entero) y punto 3 A1 + B1 (`onMoveModeChange`
  para ocultar la barra, nota a ADR-036 P2; temporizador solo para la repetición de Subir y Bajar).
  ADR-038 pasa a Superseded by ADR-056 y ADR-039 a sustituido en parte. 5c.11 y 7.11 pasan a
  vigentes; 5c.8 rige hasta O2. O1 **LISTO**. Rama corregida: `feature/favorites-move-mode` (no
  `feature/favorites-move`).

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
| https://coil-kt.github.io/coil/compose/ | Con `rememberAsyncImagePainter` el estado es `Empty` en la primera composición "even if the image is present in the memory cache and it will be drawn in the first frame"; la subcomposición (`SubcomposeAsyncImage`) "may not be suitable" en `LazyList`; `crossfade` integrado (sección 5f.2) | 2026-12-17 |
| https://raw.githubusercontent.com/coil-kt/coil/3.6.3/coil-compose-core/src/commonMain/kotlin/coil3/compose/AsyncImagePainter.kt | `state: StateFlow<State>` con `Empty`, `Loading`, `Success` y `Error` (Coil 3.6.3) | 2026-12-17 |
| https://raw.githubusercontent.com/coil-kt/coil/3.6.3/coil-core/src/androidMain/kotlin/coil3/transition/CrossfadeTransition.kt | El fundido integrado no anima errores ni resultados con `DataSource.MEMORY_CACHE` (Coil 3.6.3); por eso el fundido hacia el relleno es propio | 2026-12-17 |
| https://developer.android.com/reference/kotlin/androidx/compose/ui/platform/WindowInfo | `containerSize` (píxeles, desde Compose UI 1.8.0): tamaño de la ventana, "generally the correct signal to drive the overall layout structure"; `containerDpSize` sin versión indicada | 2026-12-17 |
| https://slack-chats.kotlinlang.org/t/27601891 (comunidad, no oficial) | Compose lint 1.8 sugiere cambiar `LocalConfiguration.current.screenWidthDp` por `LocalWindowInfo.current.containerSize` | 2026-12-17 |
| `presentation/.../search/SearchSkeleton.kt` (código del repositorio) | "Reducir animaciones" se detecta hoy con `Settings.Global.ANIMATOR_DURATION_SCALE != 0f`, leído una vez con `remember` | 2026-12-17 |
| https://developer.android.com/develop/ui/compose/layouts/pager | `HorizontalPager` estable; páginas por clave (`key`); `settledPage`, `currentPage` y `scrollToPage` en `PagerState` (secciones 5d.7 y 7.7). Más detalle en ADR-044 | 2026-12-11 |
| https://gitlab.e.foundation/e/os/android_frameworks_base/-/commit/bdc66cb5a0ef513f4306edf9156cc978b08e06e4 y commits relacionados (réplica de AOSP de un tercero, no oficial) | Con `targetSdk` >= 28 (`sAlwaysAssignFocus = mTargetSdkVersion < P`), en modo táctil ninguna vista recibe el foco inicial al arrancar la actividad (sección 7.6). No se ha leído la página oficial de cambios de Android 9 | 2026-12-11 |
| Las fuentes de [ADR-056](adr/ADR-056-modo-mover-para-reordenar-favoritos.md): `combinedClickable`, la repetición al pulsar de la guía de botones de icono, `customActions` y regiones activas, y los trazados de los cuatro iconos | Secciones 5c.11 y 7.11 | 2026-12-24 |
