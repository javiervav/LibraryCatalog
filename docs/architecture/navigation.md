# Navegación

Derived from: [ADR-002](adr/ADR-002-versiones-base-toolchain.md), [ADR-004](adr/ADR-004-gestion-de-estado-ui-mvi.md), [ADR-008](adr/ADR-008-inyeccion-de-dependencias.md), [ADR-015](adr/ADR-015-libreria-de-navegacion.md), [ADR-022](adr/ADR-022-modelos-de-ui-propios.md), [ADR-025](adr/ADR-025-estado-tras-cierre-del-proceso.md)

> **Estado: Vigente.** Aprobado por el usuario el 2026-12-07.

El Kotlin de este documento es especificación, no código de producción. Los nombres de
paquete son relativos a `com.javiervav.librarycatalog.presentation`.

Diseños: [busqueda-y-resultados.md](../design/screens/busqueda-y-resultados.md) y
[ficha.md](../design/screens/ficha.md). Modelos de cada pantalla:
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

## 6. Registro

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
