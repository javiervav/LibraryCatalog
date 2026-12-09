# ADR-036: Navegación con pestañas: una pila por pestaña
- Status: Accepted
- Date: 2026-12-09
- Depends on: ADR-004, ADR-015, ADR-025, ADR-033, ADR-035

## Context
El diseño de Favoritos está aprobado (2026-12-09, `docs/design/screens/favoritos.md`,
sección 1; palabras del usuario: "Confirmo la recomendada, apruebo el diseño"). ADR-033
dejó "navegación con pestañas en un ADR posterior, tras el diseño". Hoy la app tiene una
sola pila (`Search` → `Detail`, `navigation.md`).

Requisitos del diseño aprobado y de los ADRs aceptados:
1. Dos destinos de primer nivel, **Búsqueda** (inicio) y **Favoritos**, con barra de
   navegación inferior. La barra **no** se ve en la ficha.
2. Cambiar de pestaña **conserva el estado de cada una**: en Búsqueda, texto, lista y
   posición; en Favoritos, los resultados de "Comprobar disponibilidad". Esos resultados
   viven en el `UIState` del ViewModel de Favoritos (ADR-033, subpunto 3a; ADR-035), así
   que **el ViewModel de Favoritos debe sobrevivir al cambio de pestaña**.
3. La ficha se abre desde las dos pestañas y "atrás" vuelve a la pestaña de origen con su
   estado.
4. Atrás del sistema: en la raíz de Favoritos vuelve a Búsqueda; en la raíz de Búsqueda
   sale de la app.
5. Volver a tocar la pestaña activa lleva su lista al principio.
6. Transiciones: las de `NavDisplay` por defecto, sin movimiento propio; atrás predictivo
   con el mismo fundido que la flecha (`navigation.md`, sección 4).
7. Tras el cierre del proceso, cada pantalla recupera su estado por sus propios medios
   (ADR-025): sin `SavedStateHandle`.

ADR-015 fija Navigation 3 1.2.2, `rememberNavBackStack` y los decoradores
`rememberSaveableStateHolderNavEntryDecorator()` y
`rememberViewModelStoreNavEntryDecorator()`, pero no prevé más de una pila. Las rutas,
transiciones y el "atrás" los dejó a `navigation.md`; la estructura de pilas cambia una
regla de `conventions.md` ("La pila se crea con `rememberNavBackStack`; `NavDisplay` usa
[los dos decoradores]"), por eso se decide aquí.

### Hechos verificados (2026-12-09)
- **Receta oficial "Multiple back stacks" de Navigation 3** (developer.android.com): una
  `NavBackStack` por ruta de primer nivel, creada con `rememberNavBackStack`; la ruta
  activa se guarda aparte; cada pila se decora con **sus propios**
  `rememberSaveableStateHolderNavEntryDecorator()` y
  `rememberViewModelStoreNavEntryDecorator()` mediante `rememberDecoratedNavEntries`; a
  `NavDisplay` se le pasan las entradas ya decoradas (sobrecarga `entries`). Patrón "exit
  through home": las entradas de la pila de inicio están siempre en la lista; la de otra
  pestaña se añade detrás. Texto literal de la receta: "Note that even if a top level
  route is not in use its state is still retained." `goBack()`: si la pila activa solo
  tiene su raíz, cambia a la pestaña de inicio; si no, quita la última entrada.
  Reselección: la barra avisa a la pantalla, que lleva su lista al índice 0.
- **KDoc de `rememberDecoratedNavEntries`** (código de `androidx-main`): "If you want to
  support multiple backStacks (i.e. each bottom tab with their own backStack), then each
  backStack should be their own [rememberDecoratedNavEntries] with new [backStack] and
  [entryDecorators] passed in." Una entrada solo cuenta como quitada (`onPop`, que borra
  su ViewModel y su estado guardable) cuando su clave **sale de la lista `backStack`**
  que recibe la función, no cuando deja de mostrarse. Por tanto, las entradas de la
  pestaña inactiva conservan ViewModel y estado guardable.
- **Versiones:** `rememberDecoratedNavEntries` y la sobrecarga de `NavDisplay` con
  `entries` existen desde 1.0.0-alpha09/alpha10 (notas de versión), luego están en la
  1.2.2 del proyecto. 1.2.2 sigue siendo la estable más reciente.
- **Atrás con una sola entrada** (código de `NavigationBackHandler` de escenas, rama
  `androidx-main`, función añadida en 1.2.0): `isBackEnabled =
  sceneState.currentScene.previousEntries.isNotEmpty()`. Con una sola entrada visible no
  intercepta el atrás y el sistema cierra la app.
- **Código actual** (leído 2026-12-09): `AppNavigation.kt` con una pila; `SearchScreen.kt`
  muestra el teclado con `LaunchedEffect(Unit)` si el estado es `Initial`, lo que se
  repetiría cada vez que la entrada vuelve a la composición (al volver a la pestaña).

### No verificado
- La receta usa un ayudante `rememberNavKey` (con `rememberSerializable` y
  `NavKeySerializer`) para guardar la pestaña activa. No se ha comprobado que esas dos
  APIs existan en las versiones del proyecto; por eso la propuesta guarda la pestaña con
  `rememberSaveable` y un `enum`, que no las necesita.
- El comportamiento de `onPop` y del atrás se ha leído en `androidx-main`, no en la
  etiqueta exacta de 1.2.2. Se comprueba en el dispositivo (prueba manual del paso).
- El aspecto de la barra durante las transiciones (punto 2) no se ha visto en un
  dispositivo.

## Options considered

### Punto 1 - Estructura de pilas

#### Option A - Una pila por pestaña (receta oficial "Multiple back stacks")
Dos `rememberNavBackStack` (raíz `Search` y raíz `Favorites`), la pestaña activa en un
`rememberSaveable`, cada pila con sus dos decoradores y `NavDisplay(entries = …)` con
las entradas de Búsqueda y, si la pestaña activa es Favoritos, las de Favoritos detrás.
- Pros: cumple los requisitos 1 a 7 sin código propio de guardado; los ViewModels y el
  estado guardable de la pestaña inactiva se conservan (requisito 2, ADR-033 3a); "atrás"
  sale siempre por Búsqueda (requisito 4); las pilas y la pestaña sobreviven a la
  rotación y al cierre del proceso (`rememberNavBackStack`, `rememberSaveable`); receta
  oficial; sin dependencias nuevas.
- Contras: `AppNavigation` crece (un pequeño estado de navegación con "ir a pestaña",
  "abrir ficha" y "atrás"); se usa la sobrecarga de `NavDisplay` con entradas ya
  decoradas en lugar de la de `backStack`.
- Impacto: amplía ADR-015 sin sustituirlo (misma librería, mismos decoradores, mismo
  `rememberNavBackStack`, uno por pestaña); cambia reglas de `conventions.md`
  (Navegación).

#### Option B - Una sola pila que se reinicia al cambiar de pestaña
Al tocar una pestaña, la pila pasa a ser solo su raíz.
- Pros: la `NavDisplay` actual apenas cambia.
- Contras: la pestaña que se deja sale de la pila, su ViewModel se borra y su estado se
  pierde: rompe el requisito 2 y ADR-033 (3a). Descartable.

#### Option C - Una sola pila con las dos raíces, moviendo la raíz activa al final
- Pros: una sola pila.
- Contras: "atrás" desde la raíz de Favoritos la quita de la pila y borra su ViewModel
  (se pierden las comprobaciones), mientras que tocar la pestaña Búsqueda no lo hace: dos
  caminos al mismo sitio con resultados distintos; las fichas abiertas desde cada pestaña
  quedan mezcladas en la misma lista al reordenar. Más código propio que A.

### Punto 2 - Dónde se dibuja la barra inferior (solo con la opción A)

#### P1 - Un `Scaffold` alrededor de `NavDisplay`, con la barra solo si la entrada visible es una raíz
Es lo que hacen las recetas oficiales (sin ocultar la barra).
- Pros: una sola barra; al cambiar de pestaña la barra no se desvanece y el indicador de
  Material 3 se desplaza con su propia animación.
- Contras: al abrir o cerrar la ficha la barra aparece o desaparece de golpe mientras el
  contenido hace el fundido de 700 ms, y el área de `NavDisplay` cambia de alto en ese
  momento (salto del contenido saliente); al atrás predictivo, la barra solo vuelve al
  terminar el gesto. Evitarlo exige animar la barra a mano, que el diseño no pide.

#### P2 - La barra forma parte de cada raíz de pestaña (envoltorio en `navigation`)
`AppNavigation` envuelve el contenido de las entradas `Search` y `Favorites` en un
composable propio del paquete `navigation` con un `Scaffold` y la barra; las pantallas no
saben que hay barra.
- Pros: la ficha cubre toda la pantalla y entra y sale con el mismo fundido que hoy, sin
  saltos ni código de animación; la ficha no tiene barra por construcción; las pantallas
  no cambian su firma.
- Contras: dos instancias de la barra; al cambiar de pestaña la barra entera participa en
  el fundido de 700 ms (las dos barras son iguales salvo el indicador, así que el cambio
  visible es el indicador fundiéndose de un destino al otro, y es probable una ligera
  atenuación de la barra a mitad del fundido; no verificado en el dispositivo).

## Recomendación del architect
**Punto 1: A. Punto 2: P2.** A es la única opción que cumple el diseño y ADR-033 3a, y es
la receta oficial. En el punto 2 la incertidumbre es solo visual y no se ha visto en un
dispositivo; P2 conserva intacto el comportamiento aprobado de la ficha (fundido de
pantalla completa, también en el atrás predictivo) y no necesita código de animación. Si
el efecto de la barra al cambiar de pestaña no gusta, pasar a P1 solo cambia
`AppNavigation` (y el envoltorio), sin tocar pantallas, ViewModels ni contratos.

Especificación: `navigation.md`, sección 6.

## Decision
Se adoptan las recomendaciones del architect: **punto 1, opción A (una pila por
pestaña)** y **punto 2, P2 (la barra dentro de cada raíz de pestaña, con
`TopLevelScaffold`)**, tal como se especifican en `navigation.md`, sección 6.

Motivo: A es la única opción que conserva el estado de cada pestaña (diseño y ADR-033,
3a) y es la receta oficial de Navigation 3; P2 mantiene sin cambios el fundido de pantalla
completa de la ficha, sin código de animación. El efecto de la barra al cambiar de
pestaña se comprueba en el dispositivo (prueba manual de F11); pasar a P1 solo tocaría
`AppNavigation`.

Aceptado por el usuario el 2026-12-09, palabras: "Recomendaciones, pásaselo al
architect" (respuesta a las tres decisiones del architect, la primera de ellas este ADR).

Amplía ADR-015 sin sustituirlo: misma librería, mismos decoradores y
`rememberNavBackStack`, ahora uno por pestaña.

## Consequences
- **Beneficios:** estado de cada pestaña conservado sin código de guardado; "atrás"
  coherente; sin dependencias nuevas.
- **Costes aceptados:** `AppNavigation` con un estado de navegación de dos pilas; un
  envoltorio de barra en `navigation`; un indicador `rememberSaveable` en `SearchScreen`
  para que el teclado solo se abra la primera vez (requisito del diseño); una señal de
  "volver arriba" por pestaña.
- **Sin cambios en:** versiones y dependencias (Navigation 3 1.2.2,
  `lifecycle-viewmodel-navigation3` 2.11.1, `material3` del BOM para `NavigationBar`),
  contratos de `:domain`, `UIState`/`UIEvent` de las pantallas, ADR-025 (sin
  `SavedStateHandle`).
- **Tras el cierre del proceso:** se restauran las dos pilas y la pestaña activa; cada
  pantalla se comporta según ADR-025 (Búsqueda vuelve al estado inicial con el texto;
  Favoritos vuelve a "no comprobado", ADR-033 3a; una ficha abierta se recarga).
- **Documentos al aceptar:** `navigation.md` (la sección 6 pasa a ser la vigente y
  sustituye a las secciones 1 a 3), `conventions.md` (Navegación), `modules.md`
  (paquete `navigation`), `README.md` (ADR-015 "ampliado por ADR-036").
- **Developer:** paso F11 de `ui-models.md`, sección 7.3 (último paso del bloque de
  favoritos).

## Sources
| Fuente | Dato verificado | Fecha de consulta |
|--------|-----------------|-------------------|
| https://developer.android.com/guide/navigation/navigation-3/recipes/multiple-backstacks | Una pila por ruta de primer nivel con `rememberNavBackStack`; decoradores propios por pila con `rememberDecoratedNavEntries`; `NavDisplay(entries = …)`; "exit through home"; "even if a top level route is not in use its state is still retained"; `goBack()`; reselección que lleva la lista a 0; ayudante `rememberNavKey` | 2026-12-09 |
| https://github.com/androidx/androidx, `navigation3/navigation3-runtime/src/commonMain/kotlin/androidx/navigation3/runtime/DecoratedNavEntries.kt` (rama `androidx-main`) | KDoc: un `rememberDecoratedNavEntries` por pila para pestañas; `onPop` solo cuando la clave sale de la lista `backStack` | 2026-12-09 |
| https://github.com/androidx/androidx, `navigation3/navigation3-ui/src/commonMain/kotlin/androidx/navigation3/scene/NavigationEventHandler.kt` (rama `androidx-main`) | `isBackEnabled = sceneState.currentScene.previousEntries.isNotEmpty()` | 2026-12-09 |
| https://github.com/androidx/androidx, `navigation3/navigation3-ui/src/commonMain/kotlin/androidx/navigation3/ui/NavDisplay.kt` (rama `androidx-main`) | Sobrecarga `NavDisplay(entries: List<NavEntry<T>>, …, transitionSpec, popTransitionSpec, predictivePopTransitionSpec, onBack)` | 2026-12-09 |
| https://developer.android.com/reference/kotlin/androidx/navigation3/scene/NavigationBackHandler.composable | `NavigationBackHandler(sceneState, …)` añadido en 1.2.0 | 2026-12-09 |
| https://developer.android.com/jetpack/androidx/releases/navigation3 | 1.2.2 estable más reciente (1.3.0-alpha06 en alfa); `rememberDecoratedNavEntries` (1.0.0-alpha09) y sobrecarga de `NavDisplay` con entradas decoradas (1.0.0-alpha10) | 2026-12-09 |
| https://developer.android.com/guide/navigation/navigation-3/recipes/common-ui (solo resumen de búsqueda, no leído) | Receta con barra inferior; según el resumen, al salir de una ruta de primer nivel se borra su historial | 2026-12-09 |
| Repositorio: `presentation/.../navigation/AppNavigation.kt`, `presentation/.../search/SearchScreen.kt`, `gradle/libs.versions.toml` | Pila única actual; teclado con `LaunchedEffect(Unit)` en `Initial`; Navigation 3 1.2.2 y Lifecycle 2.11.1 | 2026-12-09 |
