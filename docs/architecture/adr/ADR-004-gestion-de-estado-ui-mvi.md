# ADR-004: Gestión del estado de la UI (MVI)
- Status: Accepted (estructura de ficheros por pantalla y nombres `UiState`/`UiEvent` sustituidos por ADR-022)
- Date: 2026-12-04
- Depends on: ADR-003

## Context
ADR-003 sitúa en `:presentation` las pantallas Compose, los ViewModels y los modelos
UiState/UiEvent, y establece que los ViewModels solo reciben casos de uso. Falta decidir
cómo fluyen los eventos y el estado dentro de cada pantalla. El usuario propone un
patrón MVI con un reducer.

Se decide ahora porque `ui-models.md` (UiState y UiEvent por pantalla) y las
convenciones de `:presentation` dependen de esta decisión. No depende del diseño ni del
cliente HTTP.

Factores del proyecto:
- App pequeña en la v1: búsqueda, resultados con scroll infinito (páginas de 20) y ficha.
  A corto plazo se prevé la pestaña "Buscados" (ADR-003).
- El developer es un agente: conviene un patrón explícito, homogéneo y fácil de revisar.
- Solo tests unitarios por ahora (CLAUDE.md). La lógica de estado debe poder probarse
  sin Compose.
- Kotlin 2.2.10 (ADR-002): las librerías compiladas con Kotlin 2.4 no tienen garantizada
  la compatibilidad (ver Sources).

Guía oficial de Google (verificada el 2026-12-04):
- Los eventos de usuario que requieren lógica de negocio los procesa el ViewModel. La
  lógica de comportamiento de la UI (navegar, mostrar un snackbar) la gestiona la UI.
- "ViewModel events should always result in a UI state update."
- Desaconseja exponer eventos de una sola vez del ViewModel mediante `Channel` u otros
  flujos: no garantizan la entrega cuando el productor sobrevive al consumidor.
- Nombres de los callbacks en Compose: `on` + verbo + objetivo (`onQueryChange`).
- No pasar el ViewModel a composables hijos. Prefiere lambdas individuales a clases que
  envuelvan estado y eventos ("property drilling is preferable over creating wrapper
  classes").

Subdecisiones de este ADR (se debatieron en este orden):
1. MVI propio o con librería.
2. Qué recibe el reducer y cómo se llaman esos tipos.
3. Cómo se tratan los efectos de una sola vez (navegación, mensajes).
4. Dónde vive cada pieza: (a) reducer, (b) clase base, (c) ficheros, (d) conexión entre
   la pantalla y el ViewModel.

## Options considered

### Subdecisión 1 - MVI propio o con librería

#### Option A - MVI propio sobre `ViewModel` + `StateFlow`
Un ViewModel por pantalla que expone `StateFlow<UiState>`, recibe `UiEvent` y calcula el
nuevo estado con un reducer, una función pura.
- Pros:
  - Sin dependencias nuevas ni riesgo de compatibilidad con Kotlin 2.2.10.
  - El reducer es una función pura que se prueba en JVM sin infraestructura.
  - El patrón queda definido entero en `conventions.md`, sin depender de la documentación
    de un tercero.
  - Encaja con la guía de Google: el estado como única salida.
- Contras:
  - Hay que escribir y mantener el código base: una clase base o un patrón repetido en
    cada ViewModel.
  - Sin utilidades de test específicas: los tests de ViewModel usan corrutinas de test.
- Impacto: las subdecisiones 2 a 4 quedan abiertas y se deciden aquí.

#### Option B - Orbit MVI 12.0.1
Librería MVI multiplataforma con integración con `ViewModel` y Compose. El ViewModel
implementa `OrbitContainerHost` y la lógica se escribe en bloques `intent { reduce { … } }`.
- Pros:
  - Infraestructura probada: contenedor, gestión de corrutinas y módulo de test.
  - Mantenida: 12.0.0 (julio de 2026) y 12.0.1 (agosto de 2026).
  - La 12.0.1 está compilada con Kotlin 2.1.21, que Kotlin 2.2.10 puede consumir.
- Contras:
  - El reducer es una lambda dentro de cada intent, no una función que recibe un tipo.
    Desaparece la pregunta de cómo se llaman los tipos que recibe el reducer, pero
    también el reducer puro y testeable por separado.
  - Incluye un canal de *side effects*, que es justo el patrón que Google desaconseja.
    Habría que prohibir su uso por convención (`Nothing` como tipo de efecto).
  - Ha tenido cambios incompatibles frecuentes: 11.0.0 y 12.0.0 en menos de un año.
  - La rama principal ya compila con Kotlin 2.4.10. Las próximas versiones podrían no
    ser compatibles con Kotlin 2.2.10 (supuesto, no verificado).
- Impacto: las subdecisiones 2 y 4 quedan determinadas por la librería.

#### Option C - MVIKotlin 4.4.0
Librería MVI multiplataforma con `Store`, `Executor` y `Reducer`. Los tipos tienen nombres
fijados: `Intent` (entrada), `Action` (arranque), `Message` (lo que recibe el reducer) y
`Label` (efectos de una sola vez).
- Pros:
  - Reducer puro que recibe un tipo (`Message`), testeable por separado.
  - Nombres ya resueltos por la librería.
  - La 4.4.0 está compilada con Kotlin 2.2.21, misma versión de lenguaje que el proyecto.
- Contras:
  - Más ceremonia: Store, StoreFactory, Executor, Bootstrapper. Está pensada para KMP y
    para apps grandes.
  - Introduce su propio contenedor de estado junto al `ViewModel`, una capa más.
  - `Label` es otro canal de efectos de una sola vez, que Google desaconseja.
  - Ritmo de publicación bajo: 4.2.0, 4.3.0 y 4.4.0 en unos dos años.
- Impacto: las subdecisiones 2 y 4 quedan determinadas por la librería.

#### Option D - Circuit (Slack) 0.40.0 (descartada)
- Sustituye los ViewModels por *presenters* y trae su propia navegación. Esto contradice
  ADR-003, que fija ViewModels en `:presentation`.
- La 0.40.0 está compilada con Kotlin 2.4.21, sin compatibilidad garantizada con Kotlin
  2.2.10.
- Se descarta y no se debate.

### Subdecisión 2 - Qué recibe el reducer y cómo se llama

Punto de partida: la UI envía `UiEvent`. El nombre ya figura en ADR-003 y en la
definición de `ui-models.md`, y evita chocar con `android.content.Intent`.

#### Option 2A - Un solo tipo: el reducer recibe el `UiEvent`
`reduce(state: UiState, event: UiEvent): UiState`
- Pros: un tipo menos por pantalla.
- Contras:
  - Los resultados asíncronos (página cargada, error de red) no son eventos de la UI.
    Habría que meterlos en `UiEvent`, y entonces la UI podría enviarlos. `internal` no lo
    impide, porque la UI y el ViewModel están en el mismo módulo.
  - Un mismo tipo mezcla "lo que pide el usuario" con "lo que ha pasado".
  - La lógica de un evento se reparte entre el reducer y el ViewModel, y aparecen ramas
    vacías.

#### Option 2B - Dos tipos: `UiEvent` de entrada y un tipo interno para el reducer
La UI envía `UiEvent`. El ViewModel lo procesa (llama a casos de uso, decide qué hacer) y
emite uno o varios valores de otro tipo. Solo ese tipo llega al reducer:
`reduce(state: UiState, x: X): UiState`.
- Pros:
  - El reducer es puro, determinista y exhaustivo (`when` sobre una `sealed interface`).
  - La UI no puede hacer llegar resultados al reducer.
  - Separa la intención del usuario de los cambios de estado.
- Contras: un tipo más por pantalla y una traducción de `UiEvent` al tipo interno.

Nombres candidatos para el tipo interno de 2B:

| Nombre | A favor | En contra |
|--------|---------|-----------|
| `Mutation` | Dice exactamente lo que es: un cambio a aplicar al estado. No choca con tipos de Kotlin ni de Android | Puede sugerir mutabilidad, aunque el estado sea inmutable |
| `Change` / `StateChange` | Claro y neutro | `Change` es muy genérico |
| `Action` | Habitual en Redux | En Redux es la entrada desde la UI y en MVIKotlin es el arranque: ambiguo |
| `Result` | Habitual en algunos MVI | Choca con `kotlin.Result` |
| `Message` | Término de Elm y MVIKotlin | Se confunde con los mensajes al usuario (snackbar) |
| `PartialState` | Habitual en algunos artículos | Engañoso: no es un estado, es un cambio |

### Subdecisión 3 - Efectos de una sola vez (navegación, mensajes)

Casos de la v1:
- Abrir la ficha al pulsar un resultado. La inicia el usuario y no requiere lógica de
  negocio.
- Errores: sin conexión o fallo de la fuente, al buscar, al cargar la siguiente página o
  al abrir la ficha. Cómo se muestran (pantalla completa, fila al final de la lista,
  snackbar) lo decide el designer.

#### Option 3A - Todo es estado (guía de Google)
- La navegación iniciada por el usuario no pasa por el ViewModel. La pantalla expone un
  callback (`onBookClick: (BookId) -> Unit`) y quien la llama navega.
- Los mensajes transitorios son un campo del `UiState` (por ejemplo,
  `userMessage: UserMessage?`). Cuando la UI lo ha mostrado, envía un `UiEvent` de
  confirmación (por ejemplo, `UserMessageShown`) que lo limpia.
- No existe canal de efectos.
- Pros:
  - Sigue la guía oficial.
  - Nada se pierde en una rotación ni si la UI no está escuchando.
  - Todo se prueba con el reducer.
- Contras: los mensajes transitorios necesitan un evento de confirmación.

#### Option 3B - Canal de efectos (`Channel` o `SharedFlow` de `UiEffect`)
- Pros: patrón habitual en MVI y cómodo para disparar acciones.
- Contras:
  - Google lo desaconseja: no garantiza la entrega si el ViewModel sobrevive a la UI.
  - Añade un tercer tipo por pantalla y un segundo flujo que recoger.

#### Option 3C - Estado por defecto y canal solo como excepción justificada
- Pros: flexible.
- Contras: hay que decidir caso por caso, lo que es justo lo que se quiso evitar en
  ADR-003 (regla estricta).

### Subdecisión 4 - Dónde vive cada pieza

#### 4a - Ubicación y visibilidad del reducer y de la `Mutation`

##### Option 4a-1 - `private` en el fichero del ViewModel
- Pros: máxima ocultación, ya que nada fuera del fichero ve la `Mutation`.
- Contras: el reducer no se puede probar directamente. Los tests pasan por el ViewModel,
  con corrutinas de test y `Dispatchers.Main` sustituido.

##### Option 4a-2 - `internal` en su propio fichero (`<Pantalla>Reducer.kt`)
Función de nivel superior
`internal fun reduce(state: <Pantalla>UiState, mutation: <Pantalla>Mutation): <Pantalla>UiState`.
- Pros:
  - El reducer se prueba directamente, como función pura y en JVM, sin corrutinas.
  - Se mantiene la garantía de 2B: la API pública del ViewModel solo acepta `UiEvent` y
    `mutate` no es pública, así que la UI no puede hacer llegar una `Mutation` al reducer.
- Contras: el reducer es visible en todo `:presentation`. Que solo lo use su ViewModel es
  una regla que comprueba el reviewer, no el compilador.

##### Option 4a-3 - Reducer inyectado en el constructor del ViewModel (descartada)
Planteada por el usuario durante el debate. Se descarta porque:
- Contradice ADR-003, que solo admite casos de uso en el constructor del ViewModel.
  Habría que sustituir esa regla con un ADR nuevo.
- `:app` tendría que ver el reducer y la `Mutation`, que pasarían a ser públicos.
- Un reducer puro no necesita sustituirse en los tests. Lo único que aportaría es probar
  la secuencia de `Mutation` emitida, un test más acoplado a la implementación que
  comprobar el estado final.

Se replantearía con un ADR propio si un ViewModel necesitase probar su orquestación de
forma aislada.

#### 4b - Clase base para los ViewModels MVI

##### Option 4b-1 - Sin clase base: cada ViewModel repite el patrón
Cada ViewModel declara `_state`, `state`, `onEvent` y `mutate` (unas cinco líneas).
- Pros: sin herencia ni genéricos. Cada ViewModel se lee de forma aislada.
- Contras: nada impide modificar el estado sin pasar por el reducer
  (`_state.update { it.copy(...) }`) ni exponer el `MutableStateFlow`. Solo lo detectaría
  el reviewer.

##### Option 4b-2 - Clase base abstracta en `:presentation`
```kotlin
abstract class MviViewModel<State : Any, Event : Any, Mutation : Any>(
    initialState: State,
    private val reducer: (State, Mutation) -> State,
) : ViewModel() {
    private val _state = MutableStateFlow(initialState)
    val state: StateFlow<State> = _state.asStateFlow()

    abstract fun onEvent(event: Event)

    protected fun mutate(mutation: Mutation) {
        _state.update { reducer(it, mutation) }
    }
}
```
El reducer se pasa al constructor de la clase base, no al del ViewModel concreto
(`: MviViewModel<…>(ResultsUiState(), ::reduce)`). La DI no lo ve, así que no contradice
ADR-003.
- Pros:
  - El compilador obliga a que todo cambio de estado pase por el reducer, porque `_state`
    es privado en la clase base.
  - Todos los ViewModels tienen la misma forma, algo que un developer agente sigue sin
    desviarse.
- Contras: herencia y tres parámetros genéricos. Si algún ViewModel necesitase algo
  distinto, la clase base tendría que crecer.
- **Conflicto con una `Mutation` `internal`** (según fuentes comunitarias, no oficiales).
  Kotlin no permite que una clase pública herede de un tipo genérico con un argumento
  `internal`: `class ResultsViewModel : MviViewModel<…, ResultsMutation>` no compilaría si
  `ResultsMutation` es `internal`. Salidas posibles:
  - `<Pantalla>Mutation` pública y el reducer `internal`. Se mantiene la garantía de 2B,
    porque `mutate` es `protected`. Es la salida elegida.
  - ViewModels `internal`. Depende del ADR de inyección de dependencias, porque `:app`
    tiene que poder construirlos.
  - Una clase base sin el parámetro `Mutation`, que pierde la protección del estado.

##### Option 4b-3 - Composición: un `StateStore<State, Mutation>` dentro de cada ViewModel
- Pros: la misma protección que 4b-2, sin herencia.
- Contras: cada ViewModel sigue declarando y exponiendo el `state` y el `onEvent` a mano.
  Tiene más piezas que 4b-2 y la forma no es tan homogénea.

#### 4c - Ficheros y paquetes por pantalla
Un paquete por pantalla y un fichero por pieza. Variantes debatidas para la `Mutation`:
- `<Pantalla>Mutation` junto al reducer en `<Pantalla>Reducer.kt` (propuesta inicial). Se
  aparta de la convención de Kotlin: un fichero con una sola clase o interfaz y
  funciones relacionadas debe llamarse como la clase.
- Ambos en `<Pantalla>Mutation.kt`. Sigue la convención, pero el reducer no tiene un
  fichero con su nombre.
- **`<Pantalla>Mutation.kt` y `<Pantalla>Reducer.kt` separados.** Un fichero por pieza,
  homogéneo con `UiState` y `UiEvent`, y con nombres conformes a la convención.

Alternativa descartada: un único `<Pantalla>Contract.kt` con `UiState`, `UiEvent` y
`Mutation`. Mezcla lo que ve la UI con lo que solo usa el ViewModel, y `ui-models.md`
documenta `UiState` y `UiEvent` por separado.

#### 4d - Conexión entre la pantalla y el ViewModel

Punto de partida, según la guía de Google y sin alternativa razonable:
- Cada pantalla tiene un composable con estado. Obtiene el ViewModel, recoge `state` con
  `collectAsStateWithLifecycle()` y llama a una versión sin estado que recibe el
  `UiState` y los callbacks.
- El ViewModel nunca se pasa a composables hijos.
- La navegación son callbacks de la pantalla (`onBookClick`), no `UiEvent` (3A).

Lo que se decide es cómo llegan los eventos de usuario desde la UI sin estado:

##### Option 4d-1 - Un único `onEvent: (<Pantalla>UiEvent) -> Unit` en todos los niveles
- Pros: firmas cortas y patrón MVI uniforme.
- Contras:
  - Los componentes hijos dependen del `UiEvent` de su pantalla y no son reutilizables.
  - Google prefiere lambdas individuales a envoltorios.

##### Option 4d-2 - Lambdas individuales en todos los niveles (guía de Google)
El composable con estado traduce cada lambda: `onRetryClick = { vm.onEvent(Retry) }`.
- Pros: cada firma muestra exactamente qué hace el composable. Es lo que recomienda
  Google.
- Contras: firmas largas en la pantalla y una traducción por evento en el composable con
  estado.

##### Option 4d-3 - Híbrido
El composable sin estado de nivel de pantalla recibe `onEvent`. Los componentes hijos
reciben lambdas individuales (`onRetryClick: () -> Unit`) y no conocen el `UiEvent`.
- Pros:
  - La frontera de la pantalla sigue el patrón MVI.
  - Los componentes son reutilizables y siguen la guía de Google.
- Contras:
  - Dos estilos según el nivel, con la regla "solo el nivel de pantalla recibe
    `onEvent`".
  - Se aparta de la guía de Google en la firma de la pantalla.

### Estado del debate
Registro de lo acordado durante el debate. No es la decisión final hasta que el ADR pase
a Accepted.

- 2026-12-04: se abre el ADR. El debate anterior sobre los nombres de los tipos que
  recibe el reducer no quedó registrado y se retoma desde cero.
- 2026-12-04, subdecisión 1: el usuario elige la **Option A, MVI propio** sobre `ViewModel`
  y `StateFlow`, sin librería MVI.
- 2026-12-04, subdecisión 2 (estructura): el usuario elige la **Option 2B, dos tipos**, a
  partir de un ejemplo de la pantalla de resultados con scroll infinito.
- 2026-12-04, subdecisión 2 (nombre): el usuario elige **`Mutation`** con el nombre de la
  pantalla delante (`ResultsMutation`, `DetailMutation`…). El reducer queda como
  `reduce(state, mutation)`.
- 2026-12-04, subdecisión 3: el usuario elige la **Option 3A, todo es estado**.
- 2026-12-04, subdecisión 4a: el usuario plantea inyectar el reducer en el ViewModel. Se
  descarta (ver 4a-3) y se elige la **Option 4a-2**: reducer `internal` en su fichero,
  llamado directamente desde el ViewModel.
- 2026-12-04, subdecisión 4b: el usuario elige la **Option 4b-2, clase base
  `MviViewModel`**. Por la restricción de visibilidad de Kotlin, `<Pantalla>Mutation` pasa
  a ser **pública**. El reducer sigue siendo `internal`.
- 2026-12-04, subdecisión 4c: un paquete por pantalla y un fichero por pieza, con
  **`<Pantalla>Mutation.kt` separado de `<Pantalla>Reducer.kt`**.
- 2026-12-04, subdecisión 4d: el usuario elige la **Option 4d-3, híbrido**.
- 2026-12-04: todas las subdecisiones están cerradas. Se redacta la propuesta consolidada.
- 2026-12-04: el usuario acepta el ADR, incluidos los detalles propuestos por el architect.

### Propuesta resultante del debate con el usuario (2026-12-04)

Elecciones: 1-A, 2B con nombre `Mutation`, 3A, 4a-2 (con `Mutation` pública), 4b-2, 4c
con `Mutation` en su propio fichero, y 4d-3.

#### Flujo

```mermaid
graph LR
    subgraph UI["UI (Compose)"]
        Stateless["Pantalla sin estado"]
        Stateful["Pantalla con estado"]
    end
    subgraph VM["ViewModel : MviViewModel"]
        OnEvent["onEvent(UiEvent)"]
        Work["procesamiento<br/>(casos de uso, corrutinas)"]
        Mutate["mutate(Mutation)<br/>protected"]
    end
    Reducer["reduce(state, mutation)<br/>internal, función pura"]
    StateFlow[("state: StateFlow")]

    Stateless -- "onEvent(UiEvent)" --> Stateful
    Stateful --> OnEvent
    OnEvent --> Work
    OnEvent --> Mutate
    Work --> Mutate
    Mutate --> Reducer
    Reducer --> StateFlow
    StateFlow -- "collectAsStateWithLifecycle" --> Stateful
    Stateful -- "UiState" --> Stateless
```

#### Clase base (`presentation/mvi/MviViewModel.kt`)

```kotlin
abstract class MviViewModel<State : Any, Event : Any, Mutation : Any>(
    initialState: State,
    private val reducer: (State, Mutation) -> State,
) : ViewModel() {
    private val _state = MutableStateFlow(initialState)
    val state: StateFlow<State> = _state.asStateFlow()

    abstract fun onEvent(event: Event)

    protected fun mutate(mutation: Mutation) {
        _state.update { reducer(it, mutation) }
    }
}
```

#### Piezas por pantalla (paquete `presentation/<pantalla>/`)

```
:presentation  (com.javiervav.librarycatalog.presentation)
├── mvi/
│   └── MviViewModel.kt
├── <pantalla>/                  p. ej. results/, detail/ (según diseño)
│   ├── <Pantalla>Screen.kt
│   ├── <Pantalla>ViewModel.kt
│   ├── <Pantalla>UiState.kt
│   ├── <Pantalla>UiEvent.kt
│   ├── <Pantalla>Mutation.kt
│   └── <Pantalla>Reducer.kt
└── theme/                       (movido desde :app según ADR-003)
```

| Fichero | Contenido | Visibilidad |
|---------|-----------|-------------|
| `<Pantalla>Screen.kt` | Composable con estado (obtiene el ViewModel y recoge `state`) y composable sin estado (`state`, `onEvent` y callbacks de navegación) | Composable con estado público; el resto, la mínima necesaria |
| `<Pantalla>ViewModel.kt` | Extiende `MviViewModel<…UiState, …UiEvent, …Mutation>(estadoInicial, ::reduce)`. Su constructor solo recibe casos de uso (ADR-003) | Público |
| `<Pantalla>UiState.kt` | Estado inmutable de la pantalla | Público |
| `<Pantalla>UiEvent.kt` | `sealed interface` con lo que el usuario puede pedir | Público |
| `<Pantalla>Mutation.kt` | `sealed interface` con los cambios de estado | Público (restricción de Kotlin, ver 4b-2) |
| `<Pantalla>Reducer.kt` | `internal fun reduce(state, mutation): <Pantalla>UiState` | `internal` |

#### Reglas
1. Lo que envía la UI se llama `<Pantalla>UiEvent`. Lo que recibe el reducer se llama
   `<Pantalla>Mutation`. Solo el ViewModel de la pantalla crea `Mutation` y llama a su
   reducer.
2. El reducer es una función pura: sin corrutinas, sin E/S, sin llamadas a casos de uso,
   sin reloj ni aleatoriedad. Es exhaustivo (`when` sin `else`).
3. Todo cambio de estado pasa por `mutate`. La API pública del ViewModel se limita a
   `state` y `onEvent`.
4. No hay canal de efectos (`Channel`, `SharedFlow` de efectos). Los mensajes transitorios
   son campos del `UiState` y se limpian con un `UiEvent` de confirmación. La navegación
   iniciada por el usuario son callbacks de la pantalla.
5. El ViewModel no se pasa a composables hijos. Solo el composable sin estado de nivel de
   pantalla recibe `onEvent`. Los componentes hijos reciben lambdas individuales con el
   nombre `on` + verbo + objetivo y no conocen el `UiEvent`.

#### Detalles propuestos por el architect (sin debate específico; revisar al aceptar)
- **Operaciones concurrentes:** el ViewModel decide en `onEvent`, leyendo `state.value`,
  si una petición procede. Por ejemplo, ignora `LoadNextPage` si ya hay una carga en curso
  o no quedan páginas. Si una operación nueva sustituye a otra (una búsqueda nueva),
  cancela el `Job` anterior antes de lanzarla.
- **Tests unitarios** (en `:presentation/src/test`, JVM):
  - Reducer: un test por transición relevante, sin corrutinas.
  - ViewModel: el flujo de `UiEvent` a `state` con casos de uso reales sobre repositorios
    *fake* (ADR-003) y `kotlinx-coroutines-test`, sustituyendo `Dispatchers.Main`.
- **Dependencias** (versiones verificadas el 2026-12-04):
  - `androidx.lifecycle:lifecycle-viewmodel` y `lifecycle-runtime-compose` 2.11.1 (este
    último aporta `collectAsStateWithLifecycle`).
  - `kotlinx-coroutines-test` 1.11.0, alineada con ADR-003.
  - El proyecto tiene hoy `lifecycle-runtime-ktx` 2.6.1, de la plantilla. Se alinean
    todas las de `androidx.lifecycle` a 2.11.1.
  - Cómo se obtiene el ViewModel en el composable (`viewModel()`, Hilt, Koin…) lo decide
    el ADR de inyección de dependencias.

## Decision
Se adopta la "Propuesta resultante del debate con el usuario", incluidos los detalles
propuestos por el architect:

- **MVI propio** sobre `ViewModel` y `StateFlow`, sin librería MVI.
- **Dos tipos por pantalla:**
  - La UI envía `<Pantalla>UiEvent`.
  - El ViewModel procesa ese evento y emite `<Pantalla>Mutation`.
  - Un reducer puro aplica la `Mutation`: `reduce(state, mutation)`.
- **Todo es estado:** no hay canal de efectos. La navegación iniciada por el usuario se
  hace con callbacks de la pantalla.
- **Clase base `MviViewModel<State, Event, Mutation>`:** todo cambio de estado pasa por
  `mutate` y el reducer.
- **Visibilidad:**
  - `<Pantalla>Mutation` es pública, por la restricción de Kotlin.
  - El reducer es `internal`, en su propio fichero.
- **Seis ficheros por pantalla**, en un paquete por pantalla.
- **Conexión híbrida con la UI:** solo el composable sin estado de nivel de pantalla
  recibe `onEvent`. Los componentes hijos reciben lambdas individuales.

Motivo:
- La lógica de estado queda en funciones puras, que se prueban con tests unitarios en
  JVM.
- El compilador impide saltarse el reducer.
- Sigue la guía de Google en el tratamiento de eventos y estado.
- No añade dependencias con riesgo de compatibilidad con Kotlin 2.2.10.

Aprobado por el usuario el 2026-12-04.

## Consequences

- **Beneficios:**
  - Lógica de estado concentrada en funciones puras, probables en JVM.
  - El compilador impide saltarse el reducer.
  - Forma idéntica en todas las pantallas.
  - Sigue la guía de Google en eventos y estado.
- **Costes aceptados:**
  - Una clase base genérica.
  - Seis ficheros por pantalla.
  - La `Mutation` es pública por la restricción de Kotlin. Que solo la cree su ViewModel lo
    comprueba el reviewer.
  - Un evento de confirmación por cada mensaje transitorio.
- **Riesgos y supuestos no verificados:**
  - La restricción de visibilidad de los argumentos de tipo en supertipos se ha
    comprobado en fuentes comunitarias, no oficiales. La confirmará la primera
    compilación.
  - No se ha verificado con qué versión de Kotlin está compilada Lifecycle 2.11.1. Se
    asume compatible con Kotlin 2.2.10. Si no compila, el developer lo anotará en
    `open-questions.md`.
- **Documentos que se actualizarán al aceptar:**
  - `conventions.md`: las reglas de este ADR.
  - `modules.md`: estructura interna de `:presentation`.
  - `ui-models.md` y `navigation.md` se escribirán con este molde cuando haya diseños
    aprobados.
- **Tarea para el developer**, tras la de ADR-003:
  - Crear `MviViewModel` en `:presentation`.
  - Añadir las dependencias de Lifecycle y `kotlinx-coroutines-test`.
  - Probar `MviViewModel` con un test unitario mínimo.
  - Las pantallas concretas esperan a los diseños aprobados y a sus ADRs (DI, navegación).
- **Pendiente para otros ADRs:**
  - Obtención del ViewModel (DI).
  - Paso de argumentos de navegación al ViewModel (navegación).
  - Paginación concreta del scroll infinito (manual o Paging 3).

## Sources
| Fuente | Dato verificado | Fecha de consulta |
|--------|-----------------|-------------------|
| https://developer.android.com/topic/architecture/ui-layer/events | Eventos de usuario en el ViewModel; "ViewModel events should always result in a UI state update"; desaconseja `Channel` y otros flujos para eventos de una sola vez; convención `on` + verbo + objetivo | 2026-12-04 |
| https://developer.android.com/develop/ui/compose/state-hoisting | No pasar el ViewModel a composables hijos; "property drilling is preferable over creating wrapper classes"; composable de pantalla con `collectAsStateWithLifecycle` | 2026-12-04 |
| https://developer.android.com/jetpack/androidx/releases/lifecycle | Lifecycle 2.11.1, la última estable (18-11-2026); 2.12.0-alpha07 (02-12-2026); Compose con compileSdk 37 requiere AGP ≥ 9.2.0 | 2026-12-04 |
| https://developer.android.com/reference/kotlin/androidx/lifecycle/compose/package-summary | `collectAsStateWithLifecycle` en `androidx.lifecycle.compose`, artefacto `lifecycle-runtime-compose` | 2026-12-04 |
| https://kotlinlang.org/docs/coding-conventions.html | Nombre de fichero: si contiene una sola clase o interfaz (con o sin declaraciones de nivel superior relacionadas), se llama como ella; agrupar declaraciones relacionadas está fomentado | 2026-12-04 |
| https://kotlinlang.org/docs/kotlin-evolution-principles.html | El formato binario es "mostly forwards compatible with the next language release, but not later ones", sin garantía | 2026-12-04 |
| https://slack-chats.kotlinlang.org/t/13432039 y https://slack-chats.kotlinlang.org/t/454518 (comunidad, no oficial) | Una clase pública no puede heredar de un supertipo genérico con un argumento `internal` | 2026-12-04 |
| https://github.com/orbit-mvi/orbit-mvi/releases | Orbit 12.0.1 (28 de agosto) y 12.0.0 (13 de julio); 12.0.0 unifica el contenedor en `OrbitContainerHost`; 11.0.0 (15 de octubre). La página no muestra el año | 2026-12-04 |
| https://mvnrepository.com/artifact/org.orbit-mvi/orbit-core-linuxarm64 (vía resultados de búsqueda, fuente de terceros) | Fechas 12.0.0 del 14-07-2026 y 12.0.1 del 29-08-2026 | 2026-12-04 |
| https://raw.githubusercontent.com/orbit-mvi/orbit-mvi/12.0.1/gradle/libs.versions.toml | Orbit 12.0.1: Kotlin 2.1.21, coroutines 1.10.2 | 2026-12-04 |
| https://raw.githubusercontent.com/orbit-mvi/orbit-mvi/main/gradle/libs.versions.toml | Rama principal de Orbit: Kotlin 2.4.10, coroutines 1.11.0 | 2026-12-04 |
| https://orbit-mvi.org/ViewModel/ (vía resultados de búsqueda) | Uso de `OrbitContainerHost<State, State, Nothing>` en ViewModels | 2026-12-04 |
| https://github.com/arkivanov/MVIKotlin/releases | MVIKotlin 4.4.0 (25 de abril, Kotlin 2.2.21), 4.3.0 (16 de enero, Kotlin 2.1.0), 4.2.0 (8 de agosto, Kotlin 2.0.10). La página no muestra el año; se asume 2026 para la 4.4.0 | 2026-12-04 |
| https://github.com/slackhq/circuit/releases | Circuit 0.40.0 (3 de diciembre, Kotlin 2.4.21) | 2026-12-04 |
| `gradle/libs.versions.toml` del repositorio | `lifecycleRuntimeKtx` 2.6.1 (plantilla) | 2026-12-04 |
