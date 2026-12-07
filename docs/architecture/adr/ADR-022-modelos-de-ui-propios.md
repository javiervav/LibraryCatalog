# ADR-022: Modelos propios por capa y sus nombres
- Status: Accepted
- Date: 2026-12-07
- Depends on: ADR-003, ADR-004, ADR-011, ADR-012, ADR-015, ADR-021

## Context
Al redactar `ui-models.md` (punto D3) se plantea si el `UiState` de cada pantalla guarda
los modelos de dominio tal cual (`BookSummary`, `BookDetail`, `CatalogError`) o modelos
propios de la capa de UI.

El architect recomendó usar los modelos de dominio, con una regla para crear modelos de
UI cuando aportasen. El usuario prefiere **modelos propios en cada capa como norma**, por
uniformidad y para no tener que refactorizar en el futuro. Al debatir los nombres, el
usuario fija también los sufijos de los modelos de dominio y de UI, y los nombres de las
funciones de conversión de las tres capas. Es una sola decisión: cómo se modelan y
nombran los datos en cada capa.

Se decide en un ADR porque:
- Es una regla transversal para todas las pantallas y capas, presentes y futuras.
- Cambia dos puntos de ADR-004 (Accepted): la estructura de seis ficheros por pantalla y
  los nombres `UiState`/`UiEvent`. Este ADR sustituye solo esos dos puntos.

Situación de partida:
- `:data` ya tiene DTO internos y `:domain` sus modelos; los DTO no salen de `:data`
  (ADR-003, `contracts.md`). Este ADR añade la tercera frontera: dominio → UI.
- ADR-004: reducer puro y exhaustivo, `Mutation` pública, seis ficheros por pantalla.
- ADR-015: las claves de navegación llevan identificadores como `String`; la entrada los
  convierte a tipos de dominio (`BookId(key.bookId)`).
- Los textos visibles salen de recursos de Android (`strings.xml`), que el reducer no puede
  usar (es puro). Los modelos de UI llevan datos estructurados, no textos traducidos.
- Rendimiento de Compose (verificado 2026-12-07): con *strong skipping*, activo por
  defecto desde Kotlin 2.0.20, los parámetros inestables se comparan por instancia. No es
  un motivo ni a favor ni en contra de este ADR.

Subdecisiones, en este orden:
1. Alcance: qué tipos de dominio quedan fuera del estado de pantalla.
2. Dónde se hace la conversión de dominio a UI y quién la llama; ficheros por pantalla.
3. Modelos de UI compartidos entre pantallas.
4. Nombres de los modelos.
5. Nombres de las funciones de conversión.

## Options considered

### Subdecisión 1 - Alcance
- **A. Estricto: ningún tipo de dominio en el estado de pantalla**, tampoco `BookId` ni
  `CatalogError`. El identificador va como `String` (coherente con las claves de ADR-015)
  y el error como tipo de UI propio. Pros: uniformidad sin excepciones; la UI no depende
  de tipos de `:domain`. Contras: más conversiones.
- **B. Estricto salvo identificadores y errores.** Pros: menos conversiones. Contras:
  excepciones cuyo límite se discute con el tiempo.

### Subdecisión 2 - Dónde se hace la conversión
- **A. Fichero `<Pantalla>UIMapper.kt` con funciones `internal` puras, llamadas desde el
  reducer.** Los modelos de UI de la pantalla van en `<Pantalla>UIState.kt`. La
  `Mutation` sigue llevando datos de dominio. Siete ficheros por pantalla. Pros: reglas de
  presentación probadas con tests puros propios; reducer centrado en transiciones;
  ViewModel sin cambios (solo orquesta, ADR-004). Contras: un fichero más por pantalla.
- **B. Conversión dentro de `<Pantalla>Reducer.kt`.** Pros: seis ficheros. Contras: el
  reducer mezcla transiciones y conversión; tests mezclados.
- **C. Conversión en el ViewModel antes de `mutate`; la `Mutation` lleva modelos de UI.**
  Pros: el reducer solo ve tipos de UI. Contras: conversiones probadas solo con tests de
  ViewModel (corrutinas y fakes); el ViewModel gana lógica.

### Subdecisión 3 - Modelos compartidos entre pantallas
Caso actual: el error (`CatalogError`), que muestran igual la búsqueda y la ficha. Caso
previsible: la tarjeta de libro, si "Buscados" la reutiliza.
- **A. Paquete `presentation/common/`** con los modelos de UI usados por dos o más
  pantallas y su conversión. Un modelo nace en su pantalla y pasa a `common/` cuando lo
  necesita otra. Pros: conversión y tests una sola vez. Contras: paquete nuevo; mover un
  fichero cuando se comparte.
- **B. Duplicar por pantalla.** Pros: pantallas independientes; nunca se mueve nada.
  Contras: código y tests duplicados; un cambio en `CatalogError` toca cada pantalla.
- Variante descartada: poner en `common/` desde el principio lo que probablemente se
  comparta; obliga a adivinar el futuro.

### Subdecisión 4 - Nombres de los modelos
Situación: en `contracts.md` los modelos de dominio no llevan sufijo (`BookSummary`) y
los de datos llevan `Dto` (`SearchResultDto`). ADR-004 fija `UiState` y `UiEvent`.

Opciones presentadas por el architect para los modelos de UI: `<Modelo>Ui`,
`<Modelo>UiModel` o `Ui<Modelo>`. El usuario propone otra: **sufijo `Model` en dominio
y `UIModel` en UI**.

Mayúsculas de "UI" (guía de Kotlin, verificada 2026-12-07: acrónimos de dos letras en
mayúsculas, `IOStream`; Google usa `UiState` en su guía de la capa de UI):
- **A. `UIModel` y se mantienen `UiState`/`UiEvent`.** Contras: dos estilos en
  `:presentation`.
- **B. `UiModel`, `UiState` y `UiEvent`.** Pros: un estilo, el de Google, sin tocar
  ADR-004. Contras: no sigue la guía de Kotlin. Recomendada por el architect.
- **C. `UI` en todo: `UIModel`, `UIState`, `UIEvent`, `UIMapper`.** Pros: un estilo, el
  de la guía de Kotlin. Contras: distinto de la documentación de Google; sustituye los
  nombres `Ui*` de ADR-004.

Qué tipos de dominio llevan el sufijo `Model`:
- **A. Solo los tipos de datos del negocio** (`BookSummaryModel`, `SearchPageModel`,
  `BookDetailModel`, `BookCopyModel`, `CopyStatusModel`). `BookId`, `CatalogError`,
  `Outcome`, repositorios y casos de uso no cambian. Pros: se mantienen los nombres de
  ADR-011; sin nombres forzados. Contras: hay que distinguir "dato" de "rol" al crear un
  tipo.
- **B. Todos los tipos que no son comportamiento** (también `BookIdModel`,
  `CatalogErrorModel`, `OutcomeModel`). Pros: sin excepciones. Contras: nombres forzados;
  sustituye nombres de ADR-011.

### Subdecisión 5 - Nombres de las funciones de conversión
Hoy no hay nombre fijado para la conversión DTO → dominio (`contracts.md` solo dice que
el repositorio convierte).
- **A. Por el sufijo del tipo de destino: `toModel()` y `toUIModel()`.** Pros: el nombre
  de la función se lee igual que el tipo que devuelve. Contras: ninguno relevante.
- **B. Por la capa de destino: `toDomain()` y `toUI()`.** Pros: más cortos. Contras:
  rompen la correspondencia con los sufijos `Model`/`UIModel`.

### Estado del debate
- 2026-12-07: en el debate de `ui-models.md` (D3) el architect recomienda modelos de
  dominio en el `UiState` con regla para crear modelos de UI cuando aporten. El usuario
  elige **modelos de UI propios siempre**, por uniformidad y para evitar refactorizaciones
  futuras. Se abre este ADR.
- 2026-12-07, subdecisión 1: el usuario elige **A, estricto**.
- 2026-12-07, subdecisión 2: el architect recomienda A. El usuario elige **A, fichero
  `UIMapper` llamado desde el reducer**.
- 2026-12-07, subdecisión 3: el architect recomienda A. El usuario elige **A, paquete
  `common/`** para lo que usan dos o más pantallas.
- 2026-12-07, subdecisión 4: el usuario pregunta por los nombres de dominio y de datos y
  propone **`<Modelo>Model` en dominio y `<Modelo>UIModel` en UI**. Sobre las mayúsculas,
  el architect recomienda B; el usuario pregunta si estaría mal `UIState`, el architect
  explica que sigue la guía de Kotlin y difiere de la de Google, y el usuario elige **C,
  `UI` en todo**, sustituyendo los nombres `Ui*` de ADR-004.
- 2026-12-07, subdecisión 4 (alcance del sufijo `Model`): el architect recomienda A. El
  usuario elige **A, solo los tipos de datos del negocio**.
- 2026-12-07, subdecisión 5: el architect propone A y cambiar el título del ADR (antes
  "Modelos de UI propios en `:presentation`"). El usuario acepta ambas cosas.

### Propuesta resultante del debate con el usuario

| Subdecisión | Elección |
|-------------|----------|
| 1. Alcance | **A. Estricto**: ningún tipo de `:domain` en `UIState`, `UIModel` ni callbacks de pantalla |
| 2. Conversión | **A. `<Pantalla>UIMapper.kt`**, funciones `internal` puras llamadas desde el reducer |
| 3. Compartidos | **A. `presentation/common/`** cuando un modelo lo usan dos o más pantallas |
| 4. Nombres | **`Dto`** en datos (sin cambios), **`Model`** en los tipos de datos del dominio, **`UIModel`** en los de UI; **`UI`** en mayúsculas en todo `:presentation` |
| 5. Conversión | **`toModel()`** en `:data` y **`toUIModel()`** en `:presentation` |

#### Nombres por capa

| Capa | Tipos de datos | Otros tipos | Conversión |
|------|----------------|-------------|------------|
| `:data` | `<Fuente>Dto` (`SearchResultDto`, `ItemDto`), `internal` | — | `SearchResultDto.toModel(): BookSummaryModel` |
| `:domain` | `<Concepto>Model` (`BookSummaryModel`, `SearchPageModel`, `BookDetailModel`, `BookCopyModel`, `CopyStatusModel`) | `BookId`, `CatalogError`, `Outcome`, repositorios y casos de uso, sin sufijo | — |
| `:presentation` | `<Concepto>UIModel` (`BookSummaryUIModel`, `BookDetailUIModel`, `BookCopyUIModel`, `CopyStatusUIModel`, `ErrorUIModel`) | `<Pantalla>UIState` y sus partes (`NextPageUIState`), `<Pantalla>UIEvent`, `<Pantalla>Mutation` | `BookSummaryModel.toUIModel(): BookSummaryUIModel` |

#### Ficheros por pantalla (sustituye a los seis de ADR-004)

```
presentation/<pantalla>/
├── <Pantalla>Screen.kt       composable con estado + sin estado
├── <Pantalla>ViewModel.kt    extiende MviViewModel<…UIState, …UIEvent, …Mutation>
├── <Pantalla>UIState.kt      estado de pantalla y UIModel de la pantalla (públicos)
├── <Pantalla>UIEvent.kt      lo que pide el usuario (público)
├── <Pantalla>Mutation.kt     cambios de estado (público; lleva datos de dominio)
├── <Pantalla>Reducer.kt      internal fun reduce(state, mutation), pura; llama a toUIModel()
└── <Pantalla>UIMapper.kt     internal fun <Model>.toUIModel(), puras
presentation/common/
├── <Concepto>UIModel.kt      UIModel usado por dos o más pantallas (público)
└── <Concepto>UIMapper.kt     su conversión (internal, pura)
```

#### Detalles propuestos por el architect (sin debate específico; revisar al aceptar)
- **Textos:** los `UIModel` llevan datos estructurados, no textos de `strings.xml`. Por
  ejemplo, `BookSummaryUIModel` lleva `firstAuthor` y `hasMoreAuthors`; la pantalla
  compone "Primer autor y otros" con un recurso.
- **Error:** `ErrorUIModel` en `common/` (lo usan la búsqueda y la ficha), con
  `NoConnection` (de `CatalogError.Network`) y `ServiceUnavailable` (de
  `CatalogError.Source`).
- **Identificadores:** como `String` en los `UIModel`; el callback de la lista es
  `onBookClick: (String) -> Unit` y `AppNavigation` crea la clave `Detail(bookId)`
  (ADR-015). La entrada de la ficha sigue convirtiendo a `BookId` para el ViewModel.
- **Conversión en `:data`:** funciones `internal` `toModel()` en el paquete `data.model`,
  junto a los DTO; el repositorio las llama.
- **Tests:** un test por regla de conversión en `:presentation/src/test`
  (`<Pantalla>UIMapperTest`) y en `:data/src/test`; los tests del reducer comprueban
  transiciones, no reglas de formato.
- **Datos de prueba:** las funciones de `testFixtures` siguen el nombre del tipo:
  `aBookSummaryModel()`, `aBookDetailModel()`.
- **Composables:** se nombran por lo que pintan, sin sufijo `UI` (`BookCard`,
  `CopyCard`, `ErrorContent`).
- **APIs externas** (`collectAsStateWithLifecycle`, `androidx.compose.ui`…) mantienen sus
  nombres; la regla de `UI` solo afecta a los nombres del proyecto.
- **Visibilidad:** `UIModel` públicos (forman parte de `UIState`, que es público);
  `UIMapper` `internal`.

## Decision
Se adopta la "Propuesta resultante del debate con el usuario", incluidos los detalles
propuestos por el architect:

- **Modelos propios en cada capa, sin excepciones:** ningún tipo de `:domain` en
  `UIState`, `UIModel` ni callbacks de pantalla.
- **Conversión dominio → UI** en `<Pantalla>UIMapper.kt`, con funciones `internal` puras
  llamadas desde el reducer. Siete ficheros por pantalla.
- **Modelos compartidos** en `presentation/common/` cuando los usan dos o más pantallas.
- **Nombres:** `Dto` en datos, `Model` en los tipos de datos del dominio, `UIModel` en
  los de UI y `UI` en mayúsculas en todo `:presentation` (`UIState`, `UIEvent`,
  `UIMapper`).
- **Funciones de conversión:** `toModel()` en `:data` y `toUIModel()` en
  `:presentation`.

Motivo:
- Uniformidad: el mismo patrón en todas las capas y pantallas, sin decidir caso por caso.
- Evitar refactorizaciones futuras al crecer la app.
- Las reglas de presentación quedan en funciones puras con tests unitarios.

Aprobado por el usuario el 2026-12-07.

## Consequences
- **Beneficios:**
  - Cada capa tiene sus propios modelos con un patrón de nombres uniforme y previsible.
  - Las reglas de presentación (autores, resumen de ejemplares, errores) tienen tests
    unitarios puros.
  - La UI no depende de tipos de `:domain`; un cambio de dominio se absorbe en el
    `UIMapper`.
- **Costes aceptados:**
  - Un `UIModel` y su conversión por cada modelo mostrado, con sus tests.
  - Siete ficheros por pantalla en lugar de seis.
  - Nombres distintos de los de la documentación de Google (`UIState` frente a
    `UiState`).
- **Sustituye:** en ADR-004, la estructura de seis ficheros por pantalla y los nombres
  `UiState`/`UiEvent`. Al aceptar, el estado de ADR-004 pasa a "Accepted (estructura de
  ficheros y nombres `Ui*` sustituidos por ADR-022)". El resto de ADR-004 sigue vigente.
- **Nombres en ADRs anteriores:** ADR-004, ADR-011, ADR-014 y ADR-015 usan los nombres
  antiguos (`BookSummary`, `SearchPage`, `UiState`…). No se editan; sus decisiones no
  cambian. La referencia vigente de nombres es `contracts.md` y `ui-models.md`.

  | Antes | Ahora |
  |-------|-------|
  | `BookSummary`, `SearchPage`, `BookDetail`, `BookCopy`, `CopyStatus` | `BookSummaryModel`, `SearchPageModel`, `BookDetailModel`, `BookCopyModel`, `CopyStatusModel` |
  | `<Pantalla>UiState`, `<Pantalla>UiEvent` | `<Pantalla>UIState`, `<Pantalla>UIEvent` |
  | `aBookSummary()` | `aBookSummaryModel()` |

- **Documentos que se actualizarán al aceptar:**
  - `contracts.md`: nombres de dominio, `toModel()` en `:data` (cambio en documento
    Vigente aprobado con este ADR).
  - `ui-models.md`: `UIState`, `UIEvent`, `UIModel` y `UIMapper` de cada pantalla.
  - `modules.md`: estructura de `:presentation` (siete ficheros, paquete `common/`).
  - `conventions.md`: reglas de nombres, de conversión y de ficheros; se actualizan las
    que citan seis ficheros, `UiState` y `aBookSummary()`.
  - `README.md`: índice (ADR-022 y estado de ADR-004).
- **Tarea para el developer:** ninguna sobre código existente (no hay pantallas ni
  dominio implementados). `MviViewModel` no cambia (sus parámetros genéricos se llaman
  `State`, `Event` y `Mutation`).

## Sources
| Fuente | Dato verificado | Fecha de consulta |
|--------|-----------------|-------------------|
| https://developer.android.com/develop/ui/compose/performance/stability/strongskipping | *Strong skipping* activo por defecto desde Kotlin 2.0.20; parámetros inestables comparados por instancia (`===`); precaución al marcar como estables modelos con colecciones en listas perezosas | 2026-12-07 |
| https://kotlinlang.org/docs/coding-conventions.html | Acrónimos de dos letras en mayúsculas (`IOStream`); más largos, solo la inicial (`XmlFormatter`) | 2026-12-07 |
| https://developer.android.com/topic/architecture/ui-layer | Convención de Google "*functionality* + *UiState*" (`NewsUiState`, `NewsItemUiState`); obtener textos con `Resources` es lógica de UI | 2026-12-07 |
