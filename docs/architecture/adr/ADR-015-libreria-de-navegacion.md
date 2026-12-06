# ADR-015: Librería de navegación
- Status: Accepted
- Date: 2026-12-06
- Depends on: ADR-002, ADR-003, ADR-004, ADR-006, ADR-008, ADR-009, ADR-012, ADR-013

## Context
La app tiene varias pantallas (búsqueda, resultados, detalle; más adelante, favoritos).
ADR-004 dejó pendiente el paso de argumentos de navegación al ViewModel y ADR-008 lo
remitió al ADR de navegación. Las rutas concretas esperan a los diseños aprobados, pero la
librería, el paso de argumentos y la gestión de la pila se pueden decidir ya.

Restricciones de ADRs aceptados:
- **ADR-004:** la navegación iniciada por el usuario se hace con callbacks de la pantalla;
  no hay canal de efectos.
- **ADR-008:** Hilt con `hiltViewModel()` de `androidx.hilt:hilt-lifecycle-viewmodel-compose`
  1.4.0; los tests no usan Hilt.
- **ADR-009:** `:domain` solo depende de la stdlib, `kotlinx-coroutines-core` y
  `javax.inject`.
- **ADR-013:** preferencia por librerías oficiales.
- `docs/open-questions.md`: pregunta abierta al designer sobre pantallas anchas (ADR-002).

Hechos verificados (2026-12-06):
- **Navigation Compose 2.10.2** (23-09-2026). Su página de versiones indica: "This library
  is in maintenance mode and will only receive critical fixes; new features are not
  planned."
- **Navigation 3:** estable 1.2.2 (18-11-2026); 1.3.0-alpha06 (02-12-2026). "Designed to
  work with Compose". La app controla la pila como una lista de claves (`NavKey`);
  `NavDisplay` la muestra; las escenas permiten mostrar varios destinos a la vez en
  pantallas anchas. 1.2.1 bajó su `compileSdk` a 36. Entre 1.0 y 1.2 hubo cambios de API
  con elementos marcados obsoletos.
- **`rememberNavBackStack`:** crea una pila que sobrevive a cambios de configuración y al
  cierre del proceso; exige claves que implementen `NavKey` y sean `@Serializable`.
  Guardar la pila en un ViewModel obliga a serializarla y restaurarla a mano.
- **`androidx.lifecycle:lifecycle-viewmodel-navigation3`:** estable 2.11.1 (misma versión
  de Lifecycle que ADR-002 y ADR-004); `rememberViewModelStoreNavEntryDecorator()` asocia
  cada ViewModel a su entrada de la pila.
- **Hilt (guía oficial):** `hiltViewModel()` funciona con Navigation 3 dentro de cada
  entrada. Inyección asistida para ViewModels: `@HiltViewModel(assistedFactory = …)`,
  `@AssistedInject`, `@Assisted` y una interfaz `@AssistedFactory`.
- **Receta oficial de Navigation 3 "Passing Arguments to ViewModels (Hilt)":** usa la
  inyección asistida y `hiltViewModel<VM, Factory>` con un `creationCallback` que llama a
  `factory.create(key)`.
- **`kotlinx-serialization` 1.13.0** (11 de noviembre), basada en Kotlin 2.4.10.
- **Material 3 Adaptive 1.3.0** incluye `ListDetailSceneStrategy` y la librería
  `adaptive-navigation3` (dato de un resumen de búsqueda sobre la página de versiones;
  no leído directamente).

## Options considered
El ADR agrupa tres puntos de una misma decisión, debatidos por separado.

### Punto 1 - Librería
- **A. Navigation 3 (1.2.2).** Pros: librería actual de Google para Compose, en desarrollo
  activo; encaja con los callbacks de ADR-004; escenas para pantallas anchas; compatible
  con `hiltViewModel()`. Contras: más reciente, API aún en evolución; dependencias nuevas
  (Navigation 3, `lifecycle-viewmodel-navigation3`, `kotlinx-serialization`).
- **B. Navigation Compose (2.10.2).** Pros: madura y muy documentada. Contras: en modo
  mantenimiento (migración futura segura, contra el objetivo de escalar sin refactors);
  pantallas anchas aparte.

### Punto 2 - Paso del identificador al ViewModel del detalle
- **A. Inyección asistida de Hilt.** El ViewModel recibe el `BookId` en el constructor y
  carga al crearse. Pros: receta oficial; no existe un ViewModel sin identificador; en
  tests se construye directamente. Contras: una interfaz `Factory` por ViewModel con
  argumentos.
- **B. Evento al abrir la pantalla.** Contras: estado "sin libro"; evitar repeticiones al
  rotar o recomponer; no es la forma documentada.

### Punto 3 - Dueño de la pila de pantallas
- **A. `rememberNavBackStack`.** Pros: forma oficial; sobrevive al cierre del proceso sin
  código propio. Contras: la pila vive en la UI (coherente con ADR-004).
- **B. Pila en un ViewModel de navegación.** Pros: navegación probable con tests
  unitarios. Contras: guardado y restauración manuales; más código.

### Propuesta resultante del debate con el usuario
| Punto | Elección |
|-------|----------|
| 1. Librería | **A. Navigation 3 1.2.2** |
| 2. Argumentos | **A. Inyección asistida de Hilt** |
| 3. Pila | **A. `rememberNavBackStack`** |

#### Detalles propuestos por el architect (sin debate específico; revisar al aceptar)
- **Ubicación (`:presentation`, paquete `navigation`):**
  - `AppNavKey`: `sealed interface AppNavKey : NavKey`, con una clave `@Serializable` por
    destino.
  - `AppNavigation`: composable con `rememberNavBackStack`, `NavDisplay`, los decoradores
    `rememberSaveableStateHolderNavEntryDecorator()` y
    `rememberViewModelStoreNavEntryDecorator()`, y el `entryProvider` con una entrada por
    destino.
  - `:app` solo llama a `AppNavigation()` desde su `Activity` (`@AndroidEntryPoint`).
- **Claves con tipos simples:** las claves llevan identificadores como `String` (por
  ejemplo, `Detail(bookId: String)`); la entrada los convierte a tipos de dominio
  (`BookId(key.bookId)`). Así `:domain` no depende de `kotlinx-serialization` (ADR-009).
- **Las pantallas no conocen la pila:** reciben callbacks (`onBookClick`, `onBack`) y es
  `AppNavigation` quien añade o quita claves (ADR-004). Ningún ViewModel recibe la pila.
- **ViewModels con argumentos:** `@HiltViewModel(assistedFactory = <VM>.Factory::class)`,
  `@AssistedInject constructor(@Assisted …)` y una interfaz `Factory` anidada con
  `create(...)`. Los ViewModels sin argumentos siguen con `@Inject constructor`.
- **Dependencias** (en `:presentation`; versiones en el catálogo):
  - `androidx.navigation3:navigation3-runtime` y `navigation3-ui` 1.2.2.
  - `androidx.lifecycle:lifecycle-viewmodel-navigation3` 2.11.1.
  - `org.jetbrains.kotlinx:kotlinx-serialization-core` 1.13.0.
  - Plugin `org.jetbrains.kotlin.plugin.serialization` con la versión de Kotlin (2.4.21).
  - Todas oficiales (AndroidX o JetBrains), conformes a ADR-013.
- **Tests:** la navegación no se prueba con tests unitarios (es UI; fase posterior). Los
  ViewModels con argumentos se construyen directamente en los tests, sin Hilt (ADR-008).
- **Pantallas anchas:** si el designer opta por mostrar lista y detalle a la vez, se
  usará la escena lista-detalle de Material 3 Adaptive; añadirla requiere su propio ADR
  con la versión verificada.
- **Rutas concretas, transiciones y comportamiento de "atrás":** en `navigation.md`,
  cuando haya diseños aprobados.

### Estado del debate
- 2026-12-06: el architect abre el ADR y recomienda Navigation 3 por el modo
  mantenimiento de Navigation Compose. El usuario elige **A, Navigation 3**.
- 2026-12-06: paso de argumentos. El usuario describe su forma habitual (la lista envía el
  id al detalle, que hace la llamada a red); el architect aclara que ambas opciones siguen
  ese flujo y que solo cambia cómo llega el id al ViewModel, y muestra el código paso a
  paso. Ante la impresión de "magia", el architect verifica que es la receta oficial de
  Navigation 3 con Hilt y la compara con `SavedStateHandle` de Navigation Compose. El
  usuario elige **A, inyección asistida**.
- 2026-12-06: el usuario elige **A, `rememberNavBackStack`**.

## Decision
Se adopta la "Propuesta resultante del debate con el usuario", incluidos los detalles
propuestos por el architect: **Navigation 3 1.2.2**, **inyección asistida de Hilt** para
los argumentos de navegación y **`rememberNavBackStack`** para la pila.

Motivo:
- Navigation Compose está en modo mantenimiento; Navigation 3 es la librería actual de
  Google para Compose y evita una migración futura (escalar sin refactors).
- La inyección asistida es la receta oficial de Navigation 3 con Hilt y elimina el estado
  "ViewModel sin identificador".
- `rememberNavBackStack` es la forma oficial y conserva la pila sin código propio.
- Todas las dependencias son oficiales (ADR-013).

Aprobado por el usuario el 2026-12-06.

## Consequences
- **Beneficios:**
  - Librería en desarrollo activo, sin migración prevista.
  - El ViewModel del detalle nunca existe sin su identificador; el compilador comprueba
    el tipo.
  - La pila sobrevive al cierre del proceso sin código propio.
  - Vía preparada para pantallas anchas.
- **Costes aceptados:**
  - API de Navigation 3 aún en evolución entre versiones menores.
  - Una interfaz `Factory` por ViewModel con argumentos.
  - Tres dependencias nuevas y un plugin de Gradle.
- **Riesgos y supuestos no verificados:**
  - No se ha verificado con qué versión de Kotlin se compila Navigation 3 1.2.2; se asume
    compatible con Kotlin 2.4.21. Lo confirmará la primera compilación.
  - Se asume que `hilt-lifecycle-viewmodel-compose` 1.4.0 incluye la sobrecarga de
    `hiltViewModel` con `creationCallback` (la usa la receta oficial). Lo confirmará la
    primera compilación.
  - Se asume que `rememberNavBackStack` solo necesita `kotlinx-serialization-core`.
- **Resuelve pendientes:** paso de argumentos de navegación (ADR-004 y ADR-008).
- **Documentos que se actualizarán al aceptar:** `conventions.md` (navegación),
  `modules.md` (paquete `navigation` y dependencias de `:presentation`); `navigation.md`
  se escribirá con los diseños aprobados.
- **Tarea para el developer:** añadir las dependencias y el plugin, y crear `AppNavKey` y
  `AppNavigation` con la pantalla inicial cuando se implemente la primera pantalla
  aprobada.

## Sources
| Fuente | Dato verificado | Fecha de consulta |
|--------|-----------------|-------------------|
| https://developer.android.com/jetpack/androidx/releases/navigation | Navigation 2.10.2; modo mantenimiento | 2026-12-06 |
| https://developer.android.com/jetpack/androidx/releases/navigation3 | Navigation 3 1.2.2 estable (18-11-2026); 1.3.0-alpha06; `compileSdk` 36 desde 1.2.1; cambios de API 1.0–1.2 | 2026-12-06 |
| https://developer.android.com/guide/navigation/navigation-3 | Conceptos, mejoras frente a Navigation 2, escenas | 2026-12-06 |
| https://developer.android.com/guide/navigation/navigation-3/save-state | `rememberNavBackStack`, `NavKey` + `@Serializable`; pila en ViewModel con guardado manual; `rememberViewModelStoreNavEntryDecorator` | 2026-12-06 |
| https://dl.google.com/android/maven2/androidx/lifecycle/lifecycle-viewmodel-navigation3/maven-metadata.xml | `lifecycle-viewmodel-navigation3` 2.11.1 estable | 2026-12-06 |
| https://developer.android.com/training/dependency-injection/hilt-jetpack | `hiltViewModel` con Navigation 3; inyección asistida de ViewModels | 2026-12-06 |
| https://developer.android.com/guide/navigation/navigation-3/recipes/passingarguments | Receta oficial con Hilt e inyección asistida | 2026-12-06 |
| https://github.com/android/nav3-recipes | Recetas de paso de argumentos (básica, Hilt, Koin, Metro) | 2026-12-06 |
| https://github.com/Kotlin/kotlinx.serialization/releases y https://repo1.maven.org/maven2/org/jetbrains/kotlinx/kotlinx-serialization-core/maven-metadata.xml | `kotlinx-serialization` 1.13.0, basada en Kotlin 2.4.10 | 2026-12-06 |
| https://developer.android.com/jetpack/androidx/releases/compose-material3-adaptive | (Resumen de búsqueda, no leído directamente) Material 3 Adaptive 1.3.0 con `ListDetailSceneStrategy` | 2026-12-06 |
