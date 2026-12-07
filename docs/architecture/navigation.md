# Navegación

Derived from: [ADR-002](adr/ADR-002-versiones-base-toolchain.md), [ADR-004](adr/ADR-004-gestion-de-estado-ui-mvi.md), [ADR-008](adr/ADR-008-inyeccion-de-dependencias.md), [ADR-015](adr/ADR-015-libreria-de-navegacion.md), [ADR-022](adr/ADR-022-modelos-de-ui-propios.md), [ADR-025](adr/ADR-025-estado-tras-cierre-del-proceso.md)

> **Estado: Vigente.** Aprobado por el usuario el 2026-12-07.

El Kotlin de este documento es especificación, no código de producción. Los nombres de
paquete son relativos a `com.javiervav.librarycatalog.presentation`.

Diseños: [busqueda-y-resultados.md](../design/screens/busqueda-y-resultados.md) y
[ficha.md](../design/screens/ficha.md). Modelos de cada pantalla:
[ui-models.md](ui-models.md). Decisiones de comportamiento: `docs/open-questions.md`
(preguntas 17, 18 y 21, 2026-12-07).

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

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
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
elementos compartidos con navegación). Se usa la animación por defecto.

### Transición
La de `NavDisplay` por defecto: sin `transitionSpec`, `popTransitionSpec` ni
`predictivePopTransitionSpec` propios, y sin `SharedTransitionLayout` (pregunta 17(b),
2026-12-07). No verificado qué animación es exactamente ni si respeta "reducir
animaciones"; se comprobará al implementar.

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

Sin tests unitarios: la navegación es UI y sus tests son de una fase posterior (ADR-015).

## 6. Registro

- 2026-12-07: el architect redacta el borrador a partir de ADR-015, ADR-022 y las
  decisiones del mismo día (preguntas 17, 18 y 21).
- 2026-12-07: el usuario aprueba el documento y pasa a Vigente.
- 2026-12-07: el comportamiento tras el cierre del proceso se formaliza en ADR-025
  (Accepted). Sin cambio de comportamiento; se citan ADR-025 y la confirmación de que la
  recarga de la ficha es compatible con ADR-001.

## Fuentes

| Fuente | Dato verificado | Fecha de consulta |
|--------|-----------------|-------------------|
| https://developer.android.com/guide/navigation/navigation-3/save-state | `rememberNavBackStack` sobrevive a cambios de configuración y al cierre del proceso; claves `NavKey` + `@Serializable`; ViewModel asociado a la entrada, creado al añadirla y eliminado al quitarla; decoradores en `NavDisplay` | 2026-12-07 |
| https://developer.android.com/guide/navigation/navigation-3/naventrydecorators | `SaveableStateHolderNavEntryDecorator` conserva el estado guardable de cada entrada ante cambios de configuración y cierre del proceso | 2026-12-07 |
| https://developer.android.com/guide/navigation/navigation-3/animate-destinations | `transitionSpec`, `popTransitionSpec` y `predictivePopTransitionSpec` opcionales; sin ellos se usa la transición por defecto | 2026-12-07 |
| https://developer.android.com/develop/ui/compose/animation/shared-elements/navigation | Todas las versiones de Navigation 3 admiten atrás predictivo; activado por defecto en Android 15+; `enableOnBackInvokedCallback` solo necesario con target 14 o inferior | 2026-12-07 |
