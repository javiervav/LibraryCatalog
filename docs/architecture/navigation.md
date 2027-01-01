# Navegación

Derived from: [ADR-002](adr/ADR-002-versiones-base-toolchain.md), [ADR-004](adr/ADR-004-gestion-de-estado-ui-mvi.md), [ADR-008](adr/ADR-008-inyeccion-de-dependencias.md), [ADR-015](adr/ADR-015-libreria-de-navegacion.md), [ADR-022](adr/ADR-022-modelos-de-ui-propios.md), [ADR-025](adr/ADR-025-estado-tras-cierre-del-proceso.md); sección 6 además de [ADR-033](adr/ADR-033-datos-de-favoritos-y-peticiones.md), [ADR-035](adr/ADR-035-fuente-unica-de-verdad-de-favoritos.md) y [ADR-036](adr/ADR-036-navegacion-con-pestanas.md); sección 6b de [ADR-042](adr/ADR-042-selector-de-imagen.md), [ADR-044](adr/ADR-044-tercer-destino-tarjeta-de-socio.md) y [ADR-045](adr/ADR-045-barra-inferior-propia.md); nota de la sección 7 del 2026-12-23 de [ADR-055](adr/ADR-055-portada-ampliada-en-la-ficha.md) (Accepted el 2026-12-23, sin cambios de navegación); nota de la sección 7 del 2026-12-24 de [ADR-056](adr/ADR-056-modo-mover-para-reordenar-favoritos.md) (Accepted el 2026-12-24, vigente desde O2: barra oculta y atrás durante el modo Mover); sección 6d de [ADR-066](adr/ADR-066-obras-de-un-autor.md), [ADR-067](adr/ADR-067-navegacion-a-las-obras-de-un-autor.md) y [ADR-068](adr/ADR-068-lista-de-autor-con-la-obra-de-origen.md) (Accepted el 2026-12-29); sección 6e de [ADR-072](adr/ADR-072-lista-de-obras-comun.md) y [ADR-073](adr/ADR-073-explorar-quinto-destino.md) (Accepted el 2026-12-30); sección 6f de [ADR-075](adr/ADR-075-tematicas-en-la-ficha.md) (Accepted el 2026-12-30)

> **Estado: Vigente.** Aprobado por el usuario el 2026-12-07. La **sección 6b** (tercer
> destino "Tarjeta de socio" y barra propia, ADR-044 y ADR-045, Accepted el 2026-12-11)
> amplía la sección 6. La **sección 6** (pestañas
> Búsqueda y Favoritos, [ADR-036](adr/ADR-036-navegacion-con-pestanas.md), Accepted el
> 2026-12-09) es el diseño vigente de la navegación y **sustituye a las secciones 1 a 3**
> (mapa, claves y pila única). El paso F11 (`ui-models.md`, 7.3) ya está implementado
> (commit `50d6bdc`, rama `feature/favorites`): las secciones 1 a 3 **ya no describen el
> código actual**; se conservan solo como registro de la navegación anterior a las
> pestañas y no deben usarse como referencia. La sección 4 (atrás, atrás predictivo, transiciones)
> sigue vigente y la completa la 6.4. Aprobada la sección 6 por el usuario el 2026-12-09:
> "Recomendaciones, pásaselo al architect".

El Kotlin de este documento es especificación, no código de producción. Los nombres de
paquete son relativos a `com.javiervav.librarycatalog.presentation`.

Diseños: [busqueda-y-resultados.md](../design/screens/busqueda-y-resultados.md),
[ficha.md](../design/screens/ficha.md) y [favoritos.md](../design/screens/favoritos.md)
(sección 1, navegación; Approved 2026-12-09). Modelos de cada pantalla:
[ui-models.md](ui-models.md). Decisiones de comportamiento: `docs/open-questions.md`
(preguntas 17, 18 y 21, 2026-12-07; atrás predictivo con el fundido de la flecha,
2026-12-09).

## 1. Mapa

```mermaid
graph LR
    Open((Abrir la app)) --> Search["Search<br/>Búsqueda y resultados"]
    Search -- "onBookClick(bookId)" --> Detail["Detail(bookId)<br/>Ficha"]
    Detail -- "atrás (flecha o gesto)" --> Search
    Search -- "atrás" --> Exit((Salir de la app))
```

- Dos destinos y una sola pila. Sin pestañas, sin enlaces profundos (*deep links*) ni
  diálogos en la v1.
- Una sola columna en cualquier tamaño de pantalla: sin escena lista-detalle (pregunta 3
  de `open-questions.md`, 2026-12-07; ADR-015).

## 2. Claves (`navigation/AppNavKey.kt`)

```kotlin
@Serializable
sealed interface AppNavKey : NavKey

/** Start destination: search and results. */
@Serializable
data object Search : AppNavKey

/** Book detail. bookId is BookId.value as a String (ADR-015, ADR-022). */
@Serializable
data class Detail(val bookId: String) : AppNavKey
```

| Clave | Argumentos | Pantalla | Diseño |
|-------|-----------|----------|--------|
| `Search` | Ninguno | `SearchScreen` | [busqueda-y-resultados.md](../design/screens/busqueda-y-resultados.md) |
| `Detail` | `bookId: String` | `DetailScreen` | [ficha.md](../design/screens/ficha.md) |

## 3. Pila y entradas (`navigation/AppNavigation.kt`)

```kotlin
@Composable
fun AppNavigation() {
    val backStack = rememberNavBackStack(Search)
    val popTransition = defaultPopTransitionSpec<NavKey>()

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        // Same fade as the top-bar arrow (section 4, "Transición"); added in 7.2, step 8.
        predictivePopTransitionSpec = { _ -> popTransition(this) },
        entryProvider = entryProvider {
            entry<Search> {
                SearchScreen(
                    onBookClick = { bookId -> backStack.add(Detail(bookId)) },
                )
            }
            entry<Detail> { key ->
                val viewModel = hiltViewModel<DetailViewModel, DetailViewModel.Factory> { factory ->
                    factory.create(BookId(key.bookId))
                }
                DetailScreen(
                    viewModel = viewModel,
                    onBack = { backStack.removeLastOrNull() },
                )
            }
        },
    )
}
```

- `:app` solo llama a `AppNavigation()` desde `MainActivity` (ADR-015).
- Solo `AppNavigation` toca la pila. Las pantallas reciben callbacks y ningún ViewModel
  conoce la pila (ADR-004, ADR-015).
- `SearchScreen` obtiene su ViewModel con `hiltViewModel()` dentro de la entrada; la
  entrada de la ficha crea el suyo con la inyección asistida y convierte la clave a
  `BookId` (ADR-015). `BookId` no llega a la UI (ADR-022).
- La firma exacta del composable con estado de cada pantalla (si recibe el ViewModel o lo
  obtiene dentro) la fija el developer en el paso 6, respetando lo anterior.

## 4. Comportamiento

### Atrás

| Desde | Acción | Resultado |
|-------|--------|-----------|
| `Detail` | Flecha de la barra superior, gesto o botón de atrás | Se quita `Detail` de la pila y se vuelve a `Search` con la lista y la posición intactas. Si la ficha estaba cargando, la petición se cancela |
| `Search` | Gesto o botón de atrás | Sale de la app (comportamiento del sistema). La pila nunca queda vacía |

Supuesto no verificado: que `NavDisplay` deja pasar el atrás al sistema cuando la pila
tiene una sola entrada. Si no fuera así, `onBack` solo quita una entrada cuando hay más de
una. Se comprobará al implementar.

### Atrás predictivo
Navigation 3 lo admite en todas sus versiones y, con targetSdk 37 (ADR-002), no hace falta
`android:enableOnBackInvokedCallback` en el manifiesto (verificado 2026-12-07, guía de
elementos compartidos con navegación). Se mantiene activado.

El atrás predictivo (gesto de atrás y botón de atrás del sistema cuando el sistema lo
envía como atrás predictivo) usa **el mismo desvanecimiento que la flecha de la barra
superior**, no la animación predictiva por defecto de `NavDisplay` (que reduce la pantalla
saliente). Decisión del usuario, 2026-12-09, sin ADR; sustituye en ese único punto a la
pregunta 17(b) de `docs/open-questions.md`. Palabras del usuario: "Con la flecha de
"Atrás", el efecto es correcto, como que se desvanece la pantalla. Con el botón de "atrás"
del dispositivo es cuando hace efecto raro de reducirse. Quiero el primero para ambos
escenarios".

### Transición

| Navegación | Especificación en `NavDisplay` | Animación (Navigation 3 1.2.2) |
|------------|-------------------------------|--------------------------------|
| Hacia delante (`Search` → `Detail`) | `transitionSpec` por defecto, sin cambiar | Fundido: `fadeIn(tween(700))` con `fadeOut(tween(700))` |
| Atrás con la flecha (`onBack` → `removeLastOrNull()`) | `popTransitionSpec` por defecto, sin cambiar | Fundido: `fadeIn(tween(700))` con `fadeOut(tween(700))` |
| Atrás predictivo (gesto o botón del sistema) | `predictivePopTransitionSpec` **propio**, que devuelve lo mismo que `defaultPopTransitionSpec()` e ignora el borde del gesto | El mismo fundido que la flecha |

Verificado en el código fuente de la versión del proyecto (2026-12-09, `navigation3-ui`
1.2.2, `NavDisplay.android.kt` en la revisión de la versión): `defaultTransitionSpec()` y
`defaultPopTransitionSpec()` son un fundido de 700 ms
(`DEFAULT_TRANSITION_DURATION_MILLISECOND = 700`); `defaultPredictivePopTransitionSpec()`
es `fadeIn` con muelle (`dampingRatio = 1.0f`, `stiffness = 1600f`) más
`scaleOut(targetScale = 0.7f)`, es decir, la reducción que el usuario no quiere. Las tres
funciones son API pública (`public expect fun` en `NavDisplay.kt`).

Forma (especificación, no código de producción):

```kotlin
val popTransition = defaultPopTransitionSpec<NavKey>()

NavDisplay(
    // backStack, onBack, entryDecorators and entryProvider unchanged
    predictivePopTransitionSpec = { _ -> popTransition(this) },
)
```

- Se reutiliza `defaultPopTransitionSpec()` en lugar de escribir el fundido a mano para
  que el atrás predictivo siga siempre igual que la flecha si la librería cambia su
  transición por defecto.
- Sin `transitionSpec` ni `popTransitionSpec` propios, sin metadatos de transición por
  entrada (`NavDisplay.PredictivePopTransitionKey`) y sin `SharedTransitionLayout`
  (pregunta 17(b), 2026-12-07).

No verificado (se comprueba a mano en el dispositivo, `ui-models.md`, 7.2, paso 8):
- Cómo se ve el fundido **durante** el gesto. Supuesto: `NavDisplay` avanza la transición
  con el progreso del dedo, así que la ficha se desvanece a medida que se arrastra y, al
  soltar, termina el fundido; si se cancela el gesto, la ficha vuelve entera.
- Si un toque corto del botón de atrás en navegación con tres botones pasa por la fase
  predictiva o por `popTransitionSpec`. Con este cambio da igual: las dos dan el mismo
  fundido.
- Si las animaciones respetan "Quitar animaciones" (Accesibilidad) o la escala de
  animación a 0 (Opciones de desarrollador). Según fuentes de la comunidad (no
  oficiales), Compose sigue la escala de duración de animaciones del sistema desde la
  1.2.

### Qué se conserva

| Situación | Búsqueda | Ficha |
|-----------|----------|-------|
| Abrir una ficha y volver | Lista, total, página y posición del scroll; texto del campo | Se descarta (su ViewModel se elimina al salir de la pila) |
| Rotar o plegar | Todo | Todo; no se repite la carga |
| Android cierra la app en segundo plano y se vuelve (ADR-025) | Estado inicial con el texto escrito; la lista se pierde | Se restaura la pila: si la ficha estaba abierta, se vuelve a ella y se repite su carga (compatible con ADR-001, confirmado por el usuario) |

Fuentes de este comportamiento: `rememberNavBackStack` (pila guardada ante rotación y
cierre del proceso), `rememberViewModelStoreNavEntryDecorator` (un ViewModel por entrada,
eliminado al salir de la pila) y `rememberSaveableStateHolderNavEntryDecorator` (estado
guardable de cada entrada). Ver ADR-015 y `conventions.md`, Navegación.

## 5. Implementación

Corresponde al paso 7 de cada pantalla ([ui-models.md](ui-models.md), sección 7):
- Búsqueda: `AppNavKey`, `Search` como destino inicial, `AppNavigation` con su entrada;
  `onBookClick` todavía sin destino.
- Ficha: clave `Detail`, su entrada y la conexión de `onBookClick` y `onBack`.
- Ficha, paso 8: `predictivePopTransitionSpec` con el mismo fundido que la flecha
  (sección 4, "Transición").

Sin tests unitarios: la navegación es UI y sus tests son de una fase posterior (ADR-015).

## 6. Pestañas Búsqueda y Favoritos (ADR-036)

> **Vigente** (2026-12-09). [ADR-036](adr/ADR-036-navegacion-con-pestanas.md), Accepted:
> una pila por pestaña (punto 1, A) y la barra dentro de cada raíz de pestaña (punto 2,
> P2). Origen del
> comportamiento: [favoritos.md](../design/screens/favoritos.md), sección 1, y
> `docs/open-questions.md`, entrada del designer del 2026-12-09 sobre Favoritos
> (pregunta 1).

### 6.1 Mapa

```mermaid
graph LR
    Open((Abrir la app)) --> Search["Search<br/>pestaña Búsqueda"]
    Search -- "barra: Favoritos" --> Fav["Favorites<br/>pestaña Favoritos"]
    Fav -- "barra: Búsqueda, o atrás" --> Search
    Search -- "onBookClick(bookId)" --> DetailS["Detail(bookId)<br/>en la pila de Búsqueda"]
    Fav -- "onBookClick(bookId)" --> DetailF["Detail(bookId)<br/>en la pila de Favoritos"]
    DetailS -- "atrás" --> Search
    DetailF -- "atrás" --> Fav
    Search -- "atrás" --> Exit((Salir de la app))
```

- Dos pilas, una por pestaña, cada una con su raíz: `[Search, …]` y `[Favorites, …]`.
  La ficha se apila en la pila de la pestaña desde la que se abre.
- La barra inferior solo se ve en las raíces (`Search`, `Favorites`); la ficha no la
  tiene. Con el teclado abierto, el teclado la tapa (diseño).
- Sigue sin haber enlaces profundos, diálogos ni escena lista-detalle.

### 6.2 Claves (`navigation/AppNavKey.kt` y `navigation/TopLevelTab.kt`)

```kotlin
/** Root of the Favorites tab (ADR-036). */
@Serializable
data object Favorites : AppNavKey

/** Top-level tabs, in bar order. Saved with rememberSaveable (an enum is saveable). */
enum class TopLevelTab(val root: AppNavKey) {
    SEARCH(Search),
    FAVORITES(Favorites),
}
```

| Clave | Argumentos | Pantalla | Diseño |
|-------|-----------|----------|--------|
| `Search` | Ninguno | `SearchScreen` (con la barra) | [busqueda-y-resultados.md](../design/screens/busqueda-y-resultados.md) |
| `Favorites` | Ninguno | `FavoritesScreen` (con la barra) | [favoritos.md](../design/screens/favoritos.md) |
| `Detail` | `bookId: String` | `DetailScreen` (sin barra) | [ficha.md](../design/screens/ficha.md) |

`TopLevelTab` es un `enum` y no una `NavKey` guardada con `rememberNavKey` (como hace la
receta) porque no se ha verificado que `rememberSerializable` y `NavKeySerializer` existan
en las versiones del proyecto (ADR-036, "No verificado"). Nombres de las constantes a
criterio del developer.

### 6.3 Pilas, entradas y barra (`navigation/AppNavigation.kt`)

> **Código actual.** El bloque de abajo es la
> versión de dos pestañas del paso F11 y queda como registro. Hoy hay **cinco** destinos en
> orden de barra (`SEARCH`, `EXPLORE`, `MEMBER_CARDS`, `COMIC_NEWS`, `FAVORITES`; 6e, ADR-073), cinco pilas, y las decisiones de
> la barra y del atrás salen de funciones puras de `navigation/TabNavigation.kt`
> (`tabClickAction`, `backAction`, `isTabSelected`, `visibleStackTabs`); la barra es
> `AppBottomBar` (ADR-045), no `NavigationBar`. Especificación vigente en 6b.3. Las reglas
> de esta sección (una pila por pestaña, barra solo en las raíces, `scrollToTopRequest`,
> consumo de márgenes) no cambian.

```kotlin
@Composable
fun AppNavigation() {
    val searchStack = rememberNavBackStack(Search)
    val favoritesStack = rememberNavBackStack(Favorites)
    var currentTab by rememberSaveable { mutableStateOf(TopLevelTab.SEARCH) }
    // "Back to top" request per tab (tab tapped again). UI signal, not saved.
    val scrollToTopRequests = remember { TopLevelTab.entries.associateWith { mutableIntStateOf(0) } }
    val popTransition = defaultPopTransitionSpec<NavKey>()

    fun currentStack() = if (currentTab == TopLevelTab.SEARCH) searchStack else favoritesStack
    fun openDetail(bookId: String) { currentStack().add(Detail(bookId)) }
    fun selectTab(tab: TopLevelTab) {
        if (tab == currentTab) scrollToTopRequests.getValue(tab).intValue++ else currentTab = tab
    }
    // "Exit through home": the root of Favorites goes back to Search; the root of Search
    // is never reached here (NavDisplay lets the system handle back with one entry).
    fun goBack() {
        val stack = currentStack()
        if (stack.size > 1) stack.removeLastOrNull()
        else if (currentTab != TopLevelTab.SEARCH) currentTab = TopLevelTab.SEARCH
    }

    val entryProvider = entryProvider<NavKey> {
        entry<Search> {
            TopLevelScaffold(selectedTab = TopLevelTab.SEARCH, onTabClick = ::selectTab) {
                SearchScreen(
                    onBookClick = ::openDetail,
                    scrollToTopRequest = scrollToTopRequests.getValue(TopLevelTab.SEARCH).intValue,
                )
            }
        }
        entry<Favorites> {
            TopLevelScaffold(selectedTab = TopLevelTab.FAVORITES, onTabClick = ::selectTab) {
                FavoritesScreen(
                    onBookClick = ::openDetail,
                    scrollToTopRequest = scrollToTopRequests.getValue(TopLevelTab.FAVORITES).intValue,
                )
            }
        }
        entry<Detail> { key ->
            val viewModel = hiltViewModel<DetailViewModel, DetailViewModel.Factory> { factory ->
                factory.create(BookId(key.bookId))
            }
            DetailScreen(viewModel = viewModel, onBack = ::goBack)
        }
    }

    // One set of decorators per stack (ADR-036): the inactive tab keeps its ViewModels and
    // saveable state because its keys stay in its own stack.
    val searchEntries = rememberDecoratedNavEntries(
        backStack = searchStack,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider,
    )
    val favoritesEntries = rememberDecoratedNavEntries(
        backStack = favoritesStack,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider,
    )

    NavDisplay(
        entries = if (currentTab == TopLevelTab.SEARCH) searchEntries else searchEntries + favoritesEntries,
        onBack = ::goBack,
        // Same fade as the top-bar arrow (section 4, "Transición"); unchanged by ADR-036.
        predictivePopTransitionSpec = { _ -> popTransition(this) },
    )
}
```

```kotlin
// navigation/TopLevelScaffold.kt (internal)
/**
 * Scaffold of a tab root: the content plus the AppBottomBar with its three items (ADR-045).
 * Screens do not know about the bar (ADR-036, point 2, P2).
 */
@Composable
internal fun TopLevelScaffold(
    selectedTab: TopLevelTab,
    onTabClick: (TopLevelTab) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
)
```

- Solo `AppNavigation` toca las pilas y la pestaña activa (ADR-004, ADR-015). Las
  pantallas reciben callbacks y, las dos raíces, la señal `scrollToTopRequest`.
- `TopLevelScaffold`: `Scaffold` con `bottomBar = AppBottomBar(selectedTab, onTabClick)`,
  la barra propia de ADR-045 (paso M9; botón central desde M13, sección 6b). **No** usa
  `NavigationBar` de Material 3 (hasta M9 usaba `NavigationBar` con dos
  `NavigationBarItem`). `AppBottomBar` (`internal`): `Surface` `surfaceContainer` con una
  `Row` (`windowInsetsPadding(NavigationBarDefaults.windowInsets)`,
  `heightIn(min = BottomBarHeight)`, `selectableGroup()`) y **cinco huecos iguales**
  (`weight(1f)`; ADR-073) en el orden de `TopLevelTab.entries`: Búsqueda (`ic_search`),
  Explorar (`ic_explore`), botón
  central Tarjeta de socio (círculo `primary` de 48 dp con `ic_barcode` en `onPrimary`, sin
  etiqueta; anillo interior `onPrimary` si está seleccionado), Novedades
  (`ic_auto_awesome`) y Favoritos (`ic_favorite`
  si está seleccionada, `ic_favorite_border` si no). Cada hueco es `selectable` con
  `Role.Tab`; todos menos el botón central llevan pastilla `secondaryContainer` /
  `onSecondaryContainer` y etiqueta siempre visible. La marca de seleccionado sale de
  `isTabSelected(tab, selectedTab)`: solo la pestaña activa. Medidas en
  `navigation/BottomBarDefaults.kt` (64 dp, 11 sp, 56 × 28 dp, 48 dp; opción 3 de ADR-045,
  confirmada por el usuario tras probarla en el móvil, 2026-12-11). El contenido recibe el
  relleno del `Scaffold` y lo marca como consumido (`padding(innerPadding)` +
  `consumeWindowInsets(innerPadding)`), para que el `Scaffold` interno de cada pantalla,
  que usa `WindowInsets.safeDrawing`, no sume dos veces la barra del sistema ni el
  teclado.
- `scrollToTopRequest` es un contador. La pantalla solo reacciona a los **cambios
  posteriores** a su entrada en la composición (por ejemplo, `rememberUpdatedState` +
  `snapshotFlow { … }.drop(1)` dentro de un `LaunchedEffect`), de modo que volver a la
  pestaña o rotar no mueve la lista. No se usa `SharedFlow` ni `Channel` (como hace la
  receta oficial) para no introducir un canal de eventos (ADR-004). Si la pantalla no
  tiene lista (por ejemplo, Búsqueda en estado inicial o Favoritos vacío), no hace nada.
- Supuesto: con dos pilas no puede haber dos `Detail` con la misma clave visibles a la
  vez, porque la barra no está en la ficha y no se puede cambiar de pestaña con una
  ficha abierta. Por eso no hay colisión de `contentKey` en la lista combinada. Desde W6, además,
  cada clave `Detail` es única por su `visitId` (6d, ADR-067).

### 6.4 Comportamiento

#### Atrás

| Desde | Acción | Resultado |
|-------|--------|-----------|
| `Detail` (en cualquier pila) | Flecha, gesto o botón de atrás | Se quita `Detail` de su pila y se vuelve a la raíz de esa pestaña con su estado intacto. Una carga en curso se cancela |
| `Favorites` (raíz) | Gesto o botón de atrás | La pestaña activa pasa a Búsqueda con su estado intacto. La pila de Favoritos **no** se vacía: su ViewModel y los resultados de comprobación siguen vivos (ADR-033, 3a) |
| `Search` (raíz) | Gesto o botón de atrás | Sale de la app: con una sola entrada visible `NavDisplay` no intercepta el atrás (verificado en el código de `androidx-main`, ADR-036) |

#### Transiciones

| Navegación | Entradas que recibe `NavDisplay` | Animación |
|------------|-------------------------------|-----------|
| Búsqueda → Favoritos (barra) | `[Search]` → `[Search, Favorites]` | `transitionSpec` por defecto: fundido de 700 ms |
| Favoritos → Búsqueda (barra) | `[Search, Favorites]` → `[Search]` | `popTransitionSpec` por defecto: el mismo fundido |
| Favoritos → Búsqueda (atrás predictivo) | Igual | `predictivePopTransitionSpec` propio: el mismo fundido (sección 4) |
| Abrir / cerrar la ficha | Se añade o quita `Detail` al final | Como en la sección 4, sin cambios |

Supuesto no verificado: que `NavDisplay` trata la reducción de `[Search, Favorites]` a
`[Search]` como "atrás" (por eso `popTransitionSpec`). Da igual para el usuario: las dos
transiciones son el mismo fundido. Sin movimiento propio entre pestañas (diseño).

#### Teclado de Búsqueda
La navegación no abre el teclado en ningún caso (diseño aprobado el 2026-12-11,
[busqueda-y-resultados.md](../design/screens/busqueda-y-resultados.md), "Teclado"): ni al
abrir la app, ni al volver a la pestaña Búsqueda desde Favoritos, ni al volver de la
ficha, ni tras un cierre del proceso. El campo no tiene el foco al entrar en la
composición; el teclado se abre solo cuando la persona toca el campo. Como nada se abre
por su cuenta, que la entrada vuelva a la composición en cada cambio de pestaña ya no
importa y no hace falta ningún indicador. La X de borrar sigue devolviendo el foco con el
teclado visible, y buscar o desplazar la lista lo ocultan (sin cambios; `conventions.md`,
Navegación).

Hasta el paso K1 (`ui-models.md`, 7.6), el código abre el teclado la primera vez que la
pestaña entra en la composición en `Initial`, con un indicador `rememberSaveable` en
`SearchScreen` (regla anterior, diseño del 2026-12-09). K1 lo retira.

### 6.5 Qué se conserva

| Situación | Búsqueda | Favoritos | Ficha |
|-----------|----------|-----------|-------|
| Cambiar de pestaña y volver | Texto, lista, total, página y posición | Lista, posición y resultados de comprobación | No aplica (no hay barra en la ficha) |
| Abrir una ficha y volver | Todo | Todo | Se descarta |
| Rotar o plegar | Todo | Todo | Todo; no se repite la carga |
| Android cierra la app en segundo plano y se vuelve (ADR-025) | Estado inicial con el texto escrito | Lista guardada (de la base de datos) con todo en "no comprobado" (ADR-033, 3a) | Se restaura su pila y la pestaña activa; la ficha se recarga |

### 6.6 Implementación
Paso F11 de [ui-models.md](ui-models.md), sección 7.3 (último del bloque de favoritos).
El teclado sin foco inicial, paso K1 de la sección 7.6. Sin tests unitarios (UI; fase
posterior).

## 6b. Tercer destino: Tarjeta de socio (ADR-044 y ADR-045)

> **Vigente (2026-12-11).** [ADR-044](adr/ADR-044-tercer-destino-tarjeta-de-socio.md)
> (tercer destino con su pila; amplía ADR-036) y
> [ADR-045](adr/ADR-045-barra-inferior-propia.md) (barra propia), Accepted. La sección 6
> sigue vigente para Búsqueda, Favoritos y la ficha; esta sección añade el tercer destino
> y sustituye, desde M9 y M13, el `NavigationBar` de `TopLevelScaffold`. Diseño:
> [tarjeta-de-socio.md](../design/screens/tarjeta-de-socio.md), secciones 1, 5, 6 y 8, y
> [visual-criteria.md](../design/visual-criteria.md), sección 5 (Approved 2026-12-11; la
> altura de la barra, provisional en el diseño, la confirmó el usuario tras probarla en el
> móvil el 2026-12-11).
>
> **Implementado** (M9, M13 y M14, rama `feature/member-card`) y probado por el usuario en
> dispositivo ("está todo perfecto", 2026-12-11).

### 6b.1 Mapa

```mermaid
graph LR
    Open((Abrir la app)) --> Search["Search<br/>Búsqueda"]
    Search -- "barra: Favoritos" --> Fav["Favorites"]
    Search -- "barra: botón central" --> MC["MemberCards<br/>Tarjeta de socio"]
    Fav -- "barra: botón central" --> MC
    MC -- "barra: Búsqueda, o atrás" --> Search
    MC -- "barra: Favoritos" --> Fav
    Fav -- "barra: Búsqueda, o atrás" --> Search
    MC -- "onImagePicked(uri)" --> New["NewMemberCard(sourceUri)<br/>Nueva tarjeta, sin barra"]
    New -- "X, atrás o Guardar" --> MC
    MC -- "onImageClick(path)" --> Zoom["MemberCardImage(imagePath)<br/>Imagen ampliada, sin barra"]
    Zoom -- "X o atrás" --> MC
    Search -- "atrás" --> Exit((Salir de la app))
```

- Tres pilas: `[Search, …]`, `[Favorites, …]` y `[MemberCards, …]`. "Nueva tarjeta" y la
  imagen ampliada se apilan en la de la tarjeta. La ficha sigue como en la sección 6.
- La barra solo se ve en las tres raíces (`TopLevelScaffold`). Con la tarjeta abierta, solo
  el botón central está marcado.
- Los diálogos (límite, borrar, cambiar nombre) **no** son destinos: son estado de la
  pantalla (`ui-models.md`, 5d). El selector de archivos del sistema es una actividad
  externa, no una clave (ADR-042).

### 6b.2 Claves

```kotlin
/** Root of the member card destination (ADR-044). */
@Serializable
data object MemberCards : AppNavKey

/** "Nueva tarjeta". [sourceUri] is the content URI chosen in the system picker, as text (ADR-042). */
@Serializable
data class NewMemberCard(val sourceUri: String) : AppNavKey

/** Full-screen image (design, section 5). [imagePath] is MemberCardUIModel.imagePath. */
@Serializable
data class MemberCardImage(val imagePath: String) : AppNavKey

/** Top-level destinations, in bar order (ADR-036, ADR-044). */
enum class TopLevelTab(val root: AppNavKey) {
    SEARCH(Search),
    MEMBER_CARDS(MemberCards),
    FAVORITES(Favorites),
}
```

| Clave | Argumentos | Pantalla | Barra | Diseño |
|-------|-----------|----------|-------|--------|
| `MemberCards` | Ninguno | `MemberCardsScreen` | Sí (botón central marcado) | [tarjeta-de-socio.md](../design/screens/tarjeta-de-socio.md), secciones 1, 3 y 4 |
| `NewMemberCard` | `sourceUri: String` | `NewMemberCardScreen` | No | Ídem, sección 6 |
| `MemberCardImage` | `imagePath: String` | `MemberCardImageScreen` | No | Ídem, sección 5 (opcional) |

- `NewMemberCardViewModel` recibe `sourceUri` con inyección asistida, como la ficha. A
  diferencia de la ficha, la entrada **no** crea el ViewModel: le pasa `sourceUri` a
  `NewMemberCardScreen`, cuyo composable con estado lo obtiene en su parámetro por defecto
  con `hiltViewModel<NewMemberCardViewModel, NewMemberCardViewModel.Factory>(key = sourceUri) { it.create(sourceUri) }`
  (`ui-models.md`, 5e.6). Se llama dentro del contenido de la entrada, así que el
  ViewModel sigue viviendo en el `ViewModelStore` de esa entrada (decorador de la pila).
  `MemberCardImage` no tiene ViewModel: la ruta basta para pintar la imagen.

### 6b.3 Cambios en `AppNavigation` (especificación)

Funciones puras, `internal`, en `navigation/TabNavigation.kt` (tal como están en el código;
las cubre `TabNavigationTest` en `:presentation/src/test`):

```kotlin
internal enum class TabClickAction { SwitchTab, ScrollToTop, None }

/** Other tab -> SwitchTab; the active member card button -> None; the active Search/Favorites -> ScrollToTop. */
internal fun tabClickAction(currentTab: TopLevelTab, tappedTab: TopLevelTab): TabClickAction

internal enum class BackAction { PopEntry, GoToSearch, LeaveApp }

/** stackSize > 1 -> PopEntry; root of a tab other than Search -> GoToSearch; root of Search -> LeaveApp. */
internal fun backAction(currentTab: TopLevelTab, stackSize: Int): BackAction

/** Only the active tab is marked (design: on the card, only the central button). */
internal fun isTabSelected(tab: TopLevelTab, activeTab: TopLevelTab): Boolean

/** Tabs whose entries NavDisplay gets: [SEARCH], or [SEARCH, currentTab] when the active tab is not Search. */
internal fun visibleStackTabs(currentTab: TopLevelTab): List<TopLevelTab>
```

Uso en `AppNavigation`:

```kotlin
val memberCardsStack = rememberNavBackStack(MemberCards)

fun stackOf(tab: TopLevelTab) = when (tab) {
    TopLevelTab.SEARCH -> searchStack
    TopLevelTab.FAVORITES -> favoritesStack
    TopLevelTab.MEMBER_CARDS -> memberCardsStack
}
fun currentStack() = stackOf(currentTab)

fun selectTab(tab: TopLevelTab) {
    when (tabClickAction(currentTab, tab)) {
        TabClickAction.SwitchTab -> currentTab = tab
        TabClickAction.ScrollToTop -> scrollToTopRequests.getValue(tab).intValue++
        TabClickAction.None -> Unit   // design: the central button on the card does nothing
    }
}

// "Exit through home": the roots of Favorites and of the member card go back to Search.
fun goBack() {
    when (backAction(currentTab, currentStack().size)) {
        BackAction.PopEntry -> currentStack().removeLastOrNull()
        BackAction.GoToSearch -> currentTab = TopLevelTab.SEARCH
        BackAction.LeaveApp -> Unit   // never reached: NavDisplay lets the system handle it
    }
}

entry<MemberCards> {
    TopLevelScaffold(selectedTab = TopLevelTab.MEMBER_CARDS, onTabClick = ::selectTab) {
        MemberCardsScreen(
            onImagePicked = { uri -> memberCardsStack.add(NewMemberCard(uri)) },
            onImageClick = { path -> memberCardsStack.add(MemberCardImage(path)) },
        )
    }
}
entry<NewMemberCard> { key ->
    // No bar. The screen gets its own ViewModel (hiltViewModel(key = sourceUri), 5e.6).
    NewMemberCardScreen(sourceUri = key.sourceUri, onClose = ::goBack, onSaved = ::goBack)
}
entry<MemberCardImage> { key ->
    // No bar (step M14). The X and back both pop it.
    MemberCardImageScreen(imagePath = key.imagePath, onClose = ::goBack)
}

// A third rememberDecoratedNavEntries for memberCardsStack, with its own two decorators.
NavDisplay(
    entries = visibleStackTabs(currentTab).flatMap { tab ->
        when (tab) {
            TopLevelTab.SEARCH -> searchEntries
            TopLevelTab.FAVORITES -> favoritesEntries
            TopLevelTab.MEMBER_CARDS -> memberCardsEntries
        }
    },
    onBack = ::goBack,
    predictivePopTransitionSpec = { _ -> popTransition(this) },
)
```

- `TopLevelScaffold` pasa a usar la barra propia de ADR-045 (`AppBottomBar`) con los tres
  elementos; las pantallas siguen sin conocer la barra.
- `onSaved` y `onClose` hacen lo mismo (quitar la entrada): la tarjeta nueva se ve porque el
  estado de la pantalla de la tarjeta la elige al emitir la lista (`ui-models.md`, 5d.5).

### 6b.4 Comportamiento

| Desde | Acción | Resultado |
|-------|--------|-----------|
| Búsqueda o Favoritos (raíz) | Botón central | La activa pasa a `MemberCards` (con su pila tal como quedó). Búsqueda y Favoritos conservan su estado |
| `MemberCards` (raíz) | Botón central | Nada |
| `MemberCards` (raíz) | Búsqueda o Favoritos en la barra | Cambia de pestaña; la tarjeta conserva su ViewModel y la tarjeta visible |
| `MemberCards` (raíz) | Atrás (gesto o botón) | La activa pasa a **Búsqueda**, también si se llegó desde Favoritos. La pila de la tarjeta no se vacía |
| `NewMemberCard` | X, atrás o "Guardar" con éxito | Se quita la entrada y se vuelve a la tarjeta. X y atrás descartan sin confirmación (diseño, 6.4) |
| `MemberCardImage` | X o atrás | Se quita la entrada y se vuelve a la tarjeta |

| Situación | Tarjeta de socio | Nueva tarjeta |
|-----------|------------------|---------------|
| Cambiar de pestaña y volver | Todo (ViewModel vivo) | No aplica (sin barra) |
| Rotar o plegar | Todo; la tarjeta visible y el diálogo abierto | Imagen preparada, nombre escrito |
| Android cierra la app en segundo plano y se vuelve (ADR-025) | Se relee la base de datos; se abre en la última vista (ADR-041); sin diálogo | Se vuelve a preparar la imagen desde `sourceUri`; el nombre escrito se conserva (`rememberTextFieldState`); si el permiso del URI se perdió, error con "Elegir otra imagen" |

Transiciones: las de la sección 6.4 (fundido por defecto; el mismo en el atrás predictivo).

### 6b.5 Implementación
Pasos M9 (barra) y M13 (navegación), y M14 (imagen ampliada) de
[ui-models.md](ui-models.md), sección 7.7; los tres implementados y probados por el
usuario en dispositivo (2026-12-11). La UI no tiene tests unitarios; las funciones puras de
`TabNavigation.kt` sí (`TabNavigationTest`).

## 6c. Cuarto destino: Novedades — vigente desde el paso N9 (2026-12-29)

> [ADR-063](adr/ADR-063-novedades-cuarto-destino.md) y
> [ADR-061](adr/ADR-061-consulta-diaria-de-novedades-al-abrir.md), Accepted. Hasta N9, el código
> sigue la sección 6b; después, donde 6b dice "tres" o "central", rige esta. Diseño: [novedades-comic.md](../design/screens/novedades-comic.md), sección 6
> (Approved). Paso N9 de `ui-models.md`, 7.14.

```mermaid
graph LR
    Open((Abrir la app)) --> Search["Search"]
    Search -- "barra" --> News["ComicNews<br/>Novedades"]
    News -- "barra: Búsqueda, o atrás" --> Search
    News -- "onBookClick(bookId)" --> Detail["Detail(bookId)<br/>en la pila de Novedades"]
    Detail -- "atrás" --> News
```

```kotlin
/** Root of the comic news tab (ADR-063). No arguments. */
@Serializable
data object ComicNews : AppNavKey

enum class TopLevelTab(val root: AppNavKey) {
    SEARCH(Search),
    COMIC_NEWS(ComicNews),
    MEMBER_CARDS(MemberCards),
    FAVORITES(Favorites),
}
```

- Cuarta pila, con sus propios decoradores, como las demás. `tabClickAction`, `backAction` y
  `visibleStackTabs` no cambian: ya dan "volver al principio" y "atrás a Búsqueda" para este destino.
- `AppNavigation` crea `ComicNewsBadgeViewModel` con `hiltViewModel()` **fuera** de `NavDisplay`. Es lo
  que lanza la consulta diaria, una vez por actividad. `:app` no cambia.
- `hasUnseen` pasa a `TopLevelScaffold` y de ahí a `AppBottomBar`, que dibuja el punto: un
  círculo propio (`Box` con `CircleShape`, sin `BadgedBox` ni `Badge`) de 10 dp, color
  `colorScheme.error`, con su centro a 18 dp hacia el final y 11 dp hacia arriba del centro del icono de
  Novedades, separado de la estrella pequeña del icono. Nunca entre el icono y la etiqueta. Las medidas
  son constantes de `AppBottomBar.kt`. Las pantallas no lo conocen.
- Icono: `auto_awesome` de Material Icons, como Vector Drawable, con su entrada en
  `THIRD_PARTY_NOTICES.md`.
- El destino se lee "Novedades, hay obras nuevas" cuando hay punto.

| Situación | Novedades |
|-----------|-----------|
| Cambiar de pestaña, abrir una ficha y volver, rotar | Se conserva todo; no se vuelve a pedir la lista |
| Android cierra la app en segundo plano y se vuelve | Se restaura la pestaña y se pide la lista otra vez. "Nuevo" desaparece en lo ya visto (ADR-062) |

## 6d. Obras de un autor — vigente (2026-12-29)

> [ADR-067](adr/ADR-067-navegacion-a-las-obras-de-un-autor.md), Accepted (opción B), y
> [ADR-068](adr/ADR-068-lista-de-autor-con-la-obra-de-origen.md), Accepted (opción A). Diseño
> [mas-de-este-autor.md](../design/screens/mas-de-este-autor.md), Approved. Pasos W6 y W7 de `ui-models.md`,
> 7.16. El código tiene el campo `sourceBookId` hasta W7, que lo quita.

```mermaid
graph LR
    Root["Búsqueda, Novedades o Favoritos"] --> Detail["Detail(bookId)"]
    Detail -- "onAuthorClick(id, nombre)" --> Books["AuthorBooks(authorId, authorName)<br/>sin barra"]
    Books -- "onBookClick(bookId)" --> Detail2["Detail(otro bookId)"]
    Detail2 -- "onAuthorClick" --> Books2["AuthorBooks(...)"]
```

```kotlin
/** Book detail. [visitId] makes each opening a separate entry (ADR-067). */
@Serializable
data class Detail(val bookId: String, val visitId: String = "") : AppNavKey

/** Author's books. [authorName] is ready to show. [visitId] makes each opening a separate entry (ADR-067). */
@Serializable
data class AuthorBooks(val authorId: String, val authorName: String, val visitId: String) : AppNavKey

// TabNavigation.kt, pure. False when the top entry is already of the same kind (double tap).
internal fun canOpenDetail(top: NavKey?): Boolean = top !is Detail
// Book lists use canOpenBookList (6f).
```

- **`visitId`:** `UUID.randomUUID().toString()`, creado en `openDetail` y `openAuthorBooks`, los únicos sitios
  que crean estas claves. Siempre se pasa. El valor por defecto de `Detail` solo sirve para leer una pila
  guardada por una versión anterior de la app (precaución, no comprobado). No se crea dentro de la entrada
  ni con `remember`: cambiaría al recomponer.
- Se apila en la pila activa, como la ficha: `openAuthorBooks(authorId, authorName)` junto a
  `openDetail`. La entrada de `Detail` no aporta su `bookId`.
- La entrada crea `AuthorBooksViewModel` con inyección asistida, convierte el identificador a `AuthorId` y
  pasa `authorName` a la pantalla.
- La lista contiene la obra de origen: tocarla abre una ficha nueva, cargada de cero, como cualquier otra.
- Atrás quita una entrada (`backAction` no cambia). Transiciones por defecto, como el resto.
- **La misma ficha o lista, dos veces en la pila:** son entradas independientes, con su ViewModel y su
  posición. El `contentKey` por defecto es el texto de la clave, que incluye `visitId`; no se define uno
  propio. El supuesto de 6.3 (no hay dos claves `Detail` iguales) se cumple ahora por `visitId`.

| Situación | Fichas y listas de obras |
|-----------|--------------------------|
| Abrir una ficha o una lista, esté o no ya en el camino | Se carga de cero y aparece arriba |
| Atrás | Se quita la de arriba con su estado. La anterior sigue como se dejó; no se vuelve a pedir |
| Rotar | Se conserva todo; no se vuelve a pedir |
| Atrás con la petición en curso | Se cancela |
| Android cierra la app en segundo plano y se vuelve | Se restaura el camino con los mismos `visitId`; cada pantalla se vuelve a pedir al mostrarse (ADR-025) |

Ejemplo: ficha 1 (a mitad), lista, ficha 2, lista, ficha 1. La última ficha 1 se pide otra vez y aparece
arriba. Cuatro veces atrás llevan a la primera ficha 1, que sigue a mitad y no se pide.

## 6e. Quinto destino: Explorar — vigente (2026-12-30)

> [ADR-073](adr/ADR-073-explorar-quinto-destino.md) y [ADR-072](adr/ADR-072-lista-de-obras-comun.md), Accepted. Diseño
> [explorar.md](../design/screens/explorar.md), Approved. Paso E5 de `ui-models.md`, 7.18. Hasta E5 rige 6c.

```mermaid
graph LR
    Search["Search"] -- "barra" --> Explore["Explore<br/>14 temáticas"]
    Explore -- "barra: Búsqueda, o atrás" --> Search
    Explore -- "onThemeClick(themeId)" --> Theme["ThemeBooks(themeId)<br/>sin barra"]
    Theme -- "onBookClick(bookId)" --> Detail["Detail(bookId)<br/>en la pila de Explorar"]
    Detail -- "onAuthorClick" --> Books["AuthorBooks(...)"]
```

```kotlin
/** Root of the Explore tab. */
@Serializable
data object Explore : AppNavKey

/** Comics of a theme. [themeId] is the name of a ComicThemeUIModel. [visitId]: a new entry per opening (ADR-067). */
@Serializable
data class ThemeBooks(val themeId: String, val visitId: String) : AppNavKey

enum class TopLevelTab(val root: AppNavKey) {
    SEARCH(Search),
    EXPLORE(Explore),
    MEMBER_CARDS(MemberCards),
    COMIC_NEWS(ComicNews),
    FAVORITES(Favorites),
}

// TabNavigation.kt, pure: opening a theme uses canOpenBookList (6f).

// BottomBarDefaults.kt
internal const val BottomBarMaxFontScale: Float = 1.2f
internal fun cappedFontScale(systemFontScale: Float): Float   // min(system, BottomBarMaxFontScale)
```

- Quinta pila, con sus propios decoradores. `tabClickAction`, `backAction` y `visibleStackTabs` no cambian.
- La entrada de `ThemeBooks` busca la temática por su nombre y pasa a `BookListScreen` el título, el texto de lista
  vacía, los órdenes y `AUTHOR_ABOVE_YEAR`. Crea el ViewModel con `BookListSource.Theme`. La de `AuthorBooks` usa la
  misma pantalla con `BookListSource.Author`; su clave no cambia.
- `openThemeBooks(themeId)` crea el `visitId`, junto a `openDetail` y `openAuthorBooks`.
- **Tope de letra:** `AppBottomBar` sustituye `LocalDensity` para su contenido solo si la escala del sistema supera
  1,2; por debajo no toca nada. Etiquetas en una línea, sin partir.
- El puntito sigue siendo de Novedades, ahora en cuarto lugar.

| Situación | Explorar |
|-----------|----------|
| Cambiar de pestaña, abrir una ficha y volver, rotar | Se conservan la posición, la lista y el orden; no se pide nada |
| Abrir otra vez una temática | Se carga de cero, por popularidad |
| Atrás con la petición en curso | Se cancela |
| Android cierra la app en segundo plano y se vuelve | Se restaura el camino. La lista visible se pide otra vez, con el orden inicial (ADR-025) |

## 6f. De la ficha a una temática — vigente (2026-12-30)

> [ADR-075](adr/ADR-075-tematicas-en-la-ficha.md) Accepted. Reutiliza 6e y las
> reglas de ADR-067. Diseño [ficha-tematicas.md](../design/screens/ficha-tematicas.md), Approved. Paso G3 de
> `ui-models.md`, 7.20.

```mermaid
graph LR
    Root["Búsqueda, Novedades, Favoritos<br/>o una lista"] --> Detail["Detail(bookId)"]
    Detail -- "onThemeClick(themeId)" --> Theme["ThemeBooks(themeId)<br/>en la misma pila, sin barra"]
    Theme -- "onBookClick(bookId)" --> Detail2["Detail(otro bookId)"]
    Detail2 -- "onThemeClick o onAuthorClick" --> Books["Otra lista"]
```

```kotlin
// TabNavigation.kt, pure. Replaces canOpenAuthorBooks and canOpenThemeBooks.
internal fun canOpenBookList(top: NavKey?): Boolean = top !is AuthorBooks && top !is ThemeBooks
```

- La entrada de `Detail` pasa `onThemeClick = ::openThemeBooks`. Ya apila en la pestaña activa, así que sirve desde
  cualquiera. No hay claves ni entradas nuevas, y `ThemeBooks` no cambia.
- **Doble toque:** la ficha tiene ahora dos puertas a una lista. Con las dos funciones actuales, tocar muy seguido una pill
  y un autor apilaría dos listas. `openAuthorBooks` y `openThemeBooks` usan `canOpenBookList`.
- Abrir, atrás, rotar y volver tras el cierre de la app: como en 6d y 6e.

## 6g. Listas infantiles — PENDIENTE DE ACEPTACIÓN (2027-01-01)

> Deriva de ADR-076 (**Proposed**: no implementar) y ADR-080 (Accepted, a la espera de ADR-076). Reutiliza 6e, 6f y las reglas de ADR-067. Diseño
> [explorar-infantil.md](../design/screens/explorar-infantil.md), Approved. Pasos I4 e I5 de `ui-models.md`, 7.22.

```mermaid
graph LR
    Explore["Explore<br/>lado Cómics"] --> Theme["ThemeBooks"]
    ExploreC["Explore<br/>lado Infantil"] --> Children["ChildrenThemeBooks"]
    Detail["Detail de un libro infantil"] -- "nombre de las 12" --> Children
    Detail -- "solo de cómic" --> ChildrenComics["ChildrenComicBooks<br/>6 a 13"]
    DetailA["Detail de otro libro"] --> Theme
```

```kotlin
/** [themeId] is the name of a ChildrenThemeUIModel. [visitId]: ADR-067. */
@Serializable
data class ChildrenThemeBooks(val themeId: String, val visitId: String) : AppNavKey

/** Comics from 6 to 13. [themeId] is the name of a ComicThemeUIModel. [visitId]: ADR-067. */
@Serializable
data class ChildrenComicBooks(val themeId: String, val visitId: String) : AppNavKey

// TabNavigation.kt: canOpenBookList is also false over the two new keys.
```

- Las tres listas usan `BookListScreen`. `ThemeBooks` no cambia: una pila guardada por la versión anterior sigue valiendo.
- El lado de Explorar no es un destino: atrás va a Búsqueda desde los dos.
- El filtro tampoco (ADR-078): atrás cierra el panel si está abierto y, si no, sale de la lista.

## 7. Registro

- 2026-12-07: el architect redacta el borrador a partir de ADR-015, ADR-022 y las
  decisiones del mismo día (preguntas 17, 18 y 21).
- 2026-12-07: el usuario aprueba el documento y pasa a Vigente.
- 2026-12-07: el comportamiento tras el cierre del proceso se formaliza en ADR-025
  (Accepted). Sin cambio de comportamiento; se citan ADR-025 y la confirmación de que la
  recarga de la ficha es compatible con ADR-001.
- 2026-12-09: el atrás predictivo usa el mismo fundido que la flecha (decisión del
  usuario, sin ADR; `docs/open-questions.md`, entrada del 2026-12-09). Se documenta la
  animación por defecto verificada en Navigation 3 1.2.2 y se añade el paso 8 de 7.2 en
  `ui-models.md`. Sustituye a la pregunta 17(b) solo en "sin `predictivePopTransitionSpec`
  propio".
- 2026-12-09: sección 6 (Proposed), pestañas Búsqueda y Favoritos según la opción
  recomendada de ADR-036 (Proposed), a partir del diseño de Favoritos aprobado
  ("Confirmo la recomendada, apruebo el diseño"). Las secciones 1 a 5 siguen vigentes
  hasta que ADR-036 se acepte.
- 2026-12-09: ADR-036 Accepted y sección 6 aprobada tal cual; palabras del usuario:
  "Recomendaciones, pásaselo al architect". La sección 6 sustituye a las secciones 1 a 3
  (que describen el código hasta el paso F11).
- 2026-12-10: aclaración sin cambio de decisiones. El paso F11 está implementado
  (`50d6bdc`, rama `feature/favorites`, sin fusionar en `main`), así que las secciones 1 a
  3 ya no describen el código de esa rama; quedan como registro histórico. En `main`, hasta
  que se fusione el bloque, el código sigue teniendo una sola pila.
- 2026-12-11: teclado de Búsqueda sin foco inicial (6.4, "Teclado de Búsqueda", y 6.6).
  Diseño aprobado por el usuario; sus palabras, transmitidas literalmente por la sesión
  principal: "Cuando abro la app, el input field del buscador tiene el foco, así que se
  abre directamente el teclado. No quiero que haga eso, porque si quiero abrir la app e ir
  a favoritos, tengo que cerrar primero el teclado y es un paso innecesario. Quiero que
  los cambios se hagan directamente en main." Se retira el indicador `rememberSaveable`
  del teclado. Sin cambios en las pilas, la barra, el atrás ni las transiciones (la
  decisión de ADR-036 no cambia). Implementación: paso K1 de `ui-models.md`, 7.6.
- 2026-12-11: sección 6b (Proposed), tercer destino "Tarjeta de socio" con su pila
  (ADR-044) y barra propia de tres elementos (ADR-045), a partir del diseño aprobado.
  Palabras del usuario, transmitidas por la sesión principal: "A) El botón debe de estar en
  el centro. Si se pulsa atrás debe ir a "Busqueda". La barra no debe hacer nada,
  simplemente que quede marcado el icono.", "3. Sólo el botón central." y "Apruebo el
  diseño. Quiero que se haga en una nueva rama." Las secciones 6.1 a 6.6 siguen vigentes
  hasta que se acepten los dos ADR.
- 2026-12-11: ADR-044 y ADR-045 Accepted (opción A). Palabras del usuario, transmitidas
  literalmente por la sesión principal: "Recomendadas." y "Voy a salir y no voy a estar en
  media hora, desarrolla todo para que pueda probar a la vuelta, no quiero que haya
  bloqueos". La sección 6b pasa a vigente; la 6 sigue vigente para lo que no cambia.
- 2026-12-11: documentación alineada con lo implementado en `feature/member-card`, sin
  cambiar decisiones. El usuario probó el bloque en su móvil; palabras transmitidas
  literalmente por la sesión principal: "Acabo de probar y está todo perfecto. Actualiza la
  documentación necesaria, haz commit, push y crea PR." Cambios: 6.3 describe la barra
  `AppBottomBar` de tres elementos (no `NavigationBar`) y remite a 6b.3; 6b.2 y 6b.3 recogen
  que `NewMemberCardScreen` obtiene su ViewModel con `hiltViewModel(key = sourceUri)` y las
  funciones puras de `TabNavigation.kt`; `MemberCardImage` tiene entrada y pantalla (M14);
  la altura de la opción 3 de ADR-045 queda confirmada por el usuario (la decisión de
  ADR-045 no cambia).
- 2026-12-17: portadas en la lista y la ficha (ADR-046, Accepted; ADR-047 y ADR-048
  Proposed). **Sin cambios de navegación:** ni rutas, ni claves, ni argumentos, ni atrás,
  ni transiciones. La ficha sigue recibiendo solo `bookId` (ADR-015, pregunta 18): no se
  pasa el ISBN ni la imagen en la clave; la ficha lee su propio ISBN del hueco de
  `div#bookcover` y la imagen ya vista en la lista sale de la caché del cargador. Sin
  transición compartida de la portada entre lista y ficha (la pregunta 17(b) sigue
  vigente: transición por defecto); si el designer la propone, es una decisión aparte.
- 2026-12-17: ADR-047 y ADR-048 Accepted y diseño de portadas Approved
  ([portadas.md](../design/screens/portadas.md)): el diseño no propone transición compartida
  ni cambios de navegación; la entrada anterior sigue valiendo. Tocar la portada de la fila
  es tocar la tarjeta (mismo `onBookClick`); en la ficha la portada no responde al toque.
- 2026-12-23: portada ampliada en la ficha ([ADR-055](adr/ADR-055-portada-ampliada-en-la-ficha.md),
  **Accepted** el 2026-12-23: "Acepto ADR-055 con las dos recomendaciones"). **No cambia la
  navegación**: la capa no es un destino ni una clave, sino un composable de `DetailScreen`
  (`ui-models.md`, 5g.3). Atrás con la capa abierta la cierra (`BackHandler` habilitado dentro de la
  ficha, que gana al de `NavDisplay` por "last composed wins"; a comprobar en el dispositivo) y un
  segundo atrás quita la ficha como siempre. Sin atrás predictivo propio: con la capa abierta no se
  ve la animación de `NavDisplay`. Las transiciones de la sección 4 y la 6.4 no cambian.
  Contingencia (no vigente): si la comprobación 4 de `ui-models.md`, 7.10 falla en el dispositivo,
  la salida es la opción B del punto 1 de ADR-055 (destino propio, como `MemberCardImage`), con un
  ADR nuevo; solo entonces se añaden aquí la clave, la entrada y su atrás.
- 2026-12-24: modo "Mover" de Favoritos
  ([ADR-056](adr/ADR-056-modo-mover-para-reordenar-favoritos.md), Accepted el 2026-12-24, "Acepto
  ADR-056 con las tres recomendaciones"; **vigente desde O2**). Sin claves, rutas ni entradas nuevas.
  Punto 3a aceptado (A1, nota a ADR-036, P2):
  - `FavoritesScreen` gana `onMoveModeChange: (Boolean) -> Unit = {}` (callback de UI, no `UIEvent`);
  - `AppNavigation` guarda `favoritesMoveMode` con `rememberSaveable` y lo pasa a la raíz de Favoritos
    como `TopLevelScaffold(showBottomBar = !favoritesMoveMode)`. La barra desaparece y aparece al
    instante, y no parpadea al rotar;
  - mientras dura el modo, atrás lo cierra como "Listo", con un `BackHandler` habilitado dentro de
    `FavoritesScreen`, el mismo mecanismo que la portada ampliada, comprobado en el dispositivo
    (ADR-055). **No** va a Búsqueda ni sale de la app. Un segundo atrás, ya fuera del modo, sigue la
    regla de 6.4 (raíz de Favoritos → Búsqueda);
  - sin barra no se puede cambiar de pestaña, así que `scrollToTopRequest` no llega durante el modo;
  - la decisión P2 de ADR-036 (la barra dentro de cada raíz de pestaña) no cambia.

  Detalle en `ui-models.md`, 5c.11 (regla M7 y "Navegación").
- 2026-12-29: aspecto del punto de Novedades (6c), tras la prueba del usuario en el dispositivo.
  Palabras transmitidas literalmente por la sesión principal: "prueba en rojo, más grande y separado
  de la estrella" y, tras verlo, "Me convence, actualiza el diseño y haz commit". Pasa de `primary`
  (`BadgedBox` y `Badge`) a un círculo propio de 10 dp en `colorScheme.error`, desplazado del icono. Es
  un cambio de diseño: ADR-063 no fija color ni medidas y no cambia.
- 2026-12-29: ADR-067 Accepted con la opción B; la sección 6d pasa a vigente. Palabras del usuario,
  transmitidas literalmente por la sesión principal: "Quiero que se cargue de cero". `Detail` gana
  `visitId` y cada apertura es una entrada nueva; atrás conserva el estado de las anteriores.
- 2026-12-29: ADR-068 Accepted con la opción A ("acepto ADR-068 y las recomendadas"): `AuthorBooks` pierde
  `sourceBookId` desde W7. El resto de 6d no cambia.

## Fuentes

| Fuente | Dato verificado | Fecha de consulta |
|--------|-----------------|-------------------|
| https://developer.android.com/guide/navigation/navigation-3/save-state | `rememberNavBackStack` sobrevive a cambios de configuración y al cierre del proceso; claves `NavKey` + `@Serializable`; ViewModel asociado a la entrada, creado al añadirla y eliminado al quitarla; decoradores en `NavDisplay` | 2026-12-07 |
| https://developer.android.com/guide/navigation/navigation-3/naventrydecorators | `SaveableStateHolderNavEntryDecorator` conserva el estado guardable de cada entrada ante cambios de configuración y cierre del proceso | 2026-12-07 |
| https://developer.android.com/guide/navigation/navigation-3/animate-destinations | `transitionSpec`, `popTransitionSpec` y `predictivePopTransitionSpec` opcionales; sin ellos se usa la transición por defecto | 2026-12-07 |
| https://developer.android.com/develop/ui/compose/animation/shared-elements/navigation | Todas las versiones de Navigation 3 admiten atrás predictivo; activado por defecto en Android 15+; `enableOnBackInvokedCallback` solo necesario con target 14 o inferior | 2026-12-07 |
| https://developer.android.com/guide/navigation/navigation-3/animate-destinations | `predictivePopTransitionSpec` define la transición del gesto de atrás predictivo; también por entrada con `NavDisplay.PredictivePopTransitionKey`; si no se define, se usa la transición por defecto | 2026-12-09 |
| https://developer.android.com/reference/kotlin/androidx/navigation3/ui/NavDisplay.composable | Firma: `predictivePopTransitionSpec: AnimatedContentTransitionScope<Scene<T>>.(Int) -> ContentTransform = defaultPredictivePopTransitionSpec()`; `popTransitionSpec` por defecto `defaultPopTransitionSpec()`; prioridad metadatos de la entrada > metadatos de la escena > valores de `NavDisplay` (referencia de la rama actual, no fijada a 1.2.2) | 2026-12-09 |
| https://android.googlesource.com/platform/frameworks/support/+/8eea7e4915d0d6e9d91414ece089f31f05493e02/navigation3/navigation3-ui/src/androidMain/kotlin/androidx/navigation3/ui/NavDisplay.android.kt (revisión final de 1.2.2 según sus notas de versión) | `defaultTransitionSpec` y `defaultPopTransitionSpec`: `fadeIn(tween(700))` con `fadeOut(tween(700))`; `defaultPredictivePopTransitionSpec`: `fadeIn(spring(dampingRatio = 1.0f, stiffness = 1600f))` con `scaleOut(targetScale = 0.7f)`, sin usar el borde del gesto | 2026-12-09 |
| https://github.com/androidx/androidx, `navigation3/navigation3-ui/src/commonMain/kotlin/androidx/navigation3/ui/NavDisplay.kt` (rama `androidx-main`) | Las tres funciones por defecto son `public expect fun`; en la fase del gesto se usa el `PredictivePopTransitionKey` de la escena y, si no hay, `predictivePopTransitionSpec(swipeEdge)` | 2026-12-09 |
| https://developer.android.com/jetpack/androidx/releases/navigation3 | 1.2.2 es la estable más reciente (2026-11-18); las notas de 1.2.1 y 1.2.2 no mencionan cambios en las transiciones; 1.3.0-alpha06 en alfa | 2026-12-09 |
| https://www.androidauthority.com/android-16-predictive-back-three-button-navigation-3566000 (prensa, no oficial) | Android 16 extiende el atrás predictivo a la navegación con tres botones (vista previa al mantener pulsado atrás) | 2026-12-09 |
| https://slack-chats.kotlinlang.org/t/505584/in-latest-compose-the-animation-duration-scale-now-affects-t (comunidad, no oficial) | Las animaciones de Compose siguen la escala de duración de animaciones del sistema desde 1.2.0-alpha05 | 2026-12-09 |
| https://developer.android.com/guide/navigation/navigation-3/recipes/multiple-backstacks | Sección 6: una pila por pestaña, decoradores por pila con `rememberDecoratedNavEntries`, `NavDisplay(entries = …)`, "exit through home", estado de la pestaña inactiva conservado, reselección | 2026-12-09 |
| https://github.com/androidx/androidx, `navigation3-runtime/.../DecoratedNavEntries.kt` y `navigation3-ui/.../scene/NavigationEventHandler.kt` (rama `androidx-main`) | `onPop` solo al salir la clave de su pila; atrás desactivado con una sola entrada (`previousEntries.isNotEmpty()`) | 2026-12-09 |
| https://developer.android.com/jetpack/androidx/releases/navigation3 | `rememberDecoratedNavEntries` (1.0.0-alpha09) y `NavDisplay` con entradas decoradas (1.0.0-alpha10), presentes en 1.2.2 | 2026-12-09 |
