# ADR-024: Estado de los campos de texto en la UI
- Status: Accepted
- Date: 2026-12-07
- Depends on: ADR-002, ADR-004, ADR-007

## Context
La pantalla de búsqueda tiene un campo de texto. Hay que decidir quién guarda su
contenido mientras el usuario escribe: la UI o el ViewModel.

La decisión ya se tomó el 2026-12-07 en el debate de `ui-models.md` (punto D1), pero no
quedó en un ADR. En la revisión de coherencia del 2026-12-07, el usuario decide
formalizarla en un ADR porque condiciona cómo se escriben los ViewModels de cualquier
pantalla futura con campos de texto. Este ADR no reabre la decisión: la registra con el
procedimiento de los ADRs (sustitución con un ADR nuevo si cambia).

Restricciones de ADRs aceptados:
- **ADR-004:** la API pública del ViewModel se limita a `state` (`StateFlow<UIState>`) y
  `onEvent`. Todo cambio de estado pasa por `mutate` y el reducer.
- **ADR-007:** la búsqueda solo se lanza cuando el usuario la envía, nunca mientras
  escribe; una búsqueda vacía no llega a `:data`.
- **ADR-002:** Compose BOM 2026.12.00 (Compose 1.13.1).

Hechos verificados en la documentación oficial (2026-12-07, ver Sources):
- Desde Compose 1.13 están obsoletos el `BasicTextField` basado en valor, el `TextField`
  de **Material 2** y `VisualTransformation`, en favor de los campos basados en
  `TextFieldState`. La página no dice que el `TextField` de Material 3 basado en `String`
  (`value`/`onValueChange`) esté obsoleto; no se ha verificado su estado.
- `rememberTextFieldState()` crea el estado en el composable y "provides built-in save
  and restore functionality". Desde Compose 1.13 guarda y restaura también ante la
  recreación del proceso.
- Google anima a crear y guardar `TextFieldState` en los ViewModels ("It is encouraged to
  instantiate and hold `TextFieldState` instances in your ViewModels"), aunque no lo
  impone ("designed to be hoisted wherever it fits in your architecture").
- La guía de estado distingue: el estado de lógica de negocio va en el ViewModel (con
  `SavedStateHandle`); el de lógica de UI, en `rememberSaveable`/`rememberSerializable`.

## Options considered

### Option A - `TextFieldState` en la UI; el evento lleva el texto
El composable crea el estado con `rememberTextFieldState()`. Al pulsar "Buscar", la UI
envía `SearchUIEvent.Search(query = state.text.toString())`. El ViewModel vuelve a
validar el texto (`isBlank()`, `trim()`).
- Pros:
  - Respeta la API `state` + `onEvent` de ADR-004 sin excepciones.
  - El texto sobrevive a rotación y al cierre del proceso sin código propio.
  - El ViewModel no ve cada pulsación, coherente con ADR-007 (solo actúa al enviar).
  - El botón "Buscar" se activa en la UI con `text.isNotBlank()`; "Borrar (X)" llama a
    `clearText()` sin pasar por el ViewModel.
- Contras:
  - Se aparta de la sugerencia de Google de guardar `TextFieldState` en el ViewModel.
  - Si en el futuro hiciera falta lógica de negocio mientras se escribe (por ejemplo,
    sugerencias), habría que revisar la decisión.
  - El ViewModel repite la validación que la UI ya hace (defensa en profundidad).
- Impacto: `ui-models.md` (sección 4.1) y `conventions.md` ya lo recogen.

### Option B - `TextFieldState` en el ViewModel (sugerencia de Google)
El ViewModel expone una propiedad pública `val query = TextFieldState()` que el composable
usa directamente.
- Pros:
  - Forma que anima la documentación oficial.
  - El ViewModel lee el texto sin que la UI lo envíe.
- Contras:
  - Añade estado mutable público fuera del `StateFlow` y una segunda vía de cambio de
    estado, contra ADR-004. Exigiría un ADR que sustituyera esa parte de ADR-004.
  - Ante el cierre del proceso, el texto se pierde salvo que se guarde además con
    `SavedStateHandle` (más código).
  - Los tests del ViewModel tendrían que manipular `TextFieldState`.

### Option C - Texto como `String` en el `UIState` con un evento por cambio
La UI envía `QueryChanged(text)` en cada pulsación y pinta `state.query`.
- Pros: todo el estado de la pantalla en el `UIState`.
- Contras:
  - Necesita un campo basado en `String` (`value`/`onValueChange`). El de Material 2 y el
    `BasicTextField` basado en valor están obsoletos desde Compose 1.13; el de
    Material 3 no está verificado.
  - Un evento y una pasada por el reducer por cada pulsación; riesgo conocido de saltos
    del cursor con actualizaciones asíncronas.
  - Ante el cierre del proceso, el texto se pierde (ADR-004 no guarda el `UIState`).
- No se debatió el 2026-12-07; se incluye para dejar constancia de por qué no es viable.

### Estado del debate
- 2026-12-07 (`ui-models.md`, D1): el architect presenta A y B y recomienda A. El usuario
  elige **A** y acepta la consecuencia de que el texto sobreviva al cierre del proceso.
- 2026-12-07 (revisión de coherencia): el usuario decide formalizar la decisión en este
  ADR. Al redactarlo, el architect detecta que `conventions.md` dice que los campos
  basados en `String` están obsoletos desde Compose 1.13 en general; la documentación
  solo lo dice del `BasicTextField` basado en valor y del `TextField` de Material 2. La
  regla no cambia; solo se corrige su motivo al aceptar.

## Decision
Se adopta la **Option A**: el contenido de los campos de texto vive en la UI, en un
`TextFieldState` creado con `rememberTextFieldState()`. El ViewModel no guarda
`TextFieldState` ni recibe cada pulsación: recibe el texto en el `UIEvent` que lo envía
(`SearchUIEvent.Search(query)`) y lo vuelve a validar. No se usan campos de texto
basados en `String` (`value`/`onValueChange`).

Motivo:
- Mantiene la API `state` + `onEvent` de ADR-004 sin excepciones.
- El texto sobrevive a rotación y al cierre del proceso sin código propio.
- Coherente con ADR-007: el ViewModel solo actúa cuando el usuario envía la búsqueda.

Aprobado por el usuario el 2026-12-07.

## Consequences
- **Beneficios:** la API del ViewModel sigue siendo `state` + `onEvent` (ADR-004); el
  texto escrito se conserva ante rotación y cierre del proceso sin código propio.
- **Costes aceptados:** se aparta de la sugerencia de Google; validación duplicada en UI
  y ViewModel.
- **Alcance:** aplica a todo campo de texto de cualquier pantalla. Un campo cuyo contenido
  necesite lógica de negocio mientras se escribe requiere un ADR nuevo.
- **Documentos que se actualizarán al aceptar:**
  - `conventions.md`: la regla de campos de texto enlaza a ADR-024 y su motivo se corrige
    ("el `BasicTextField` basado en valor y el `TextField` de Material 2 están obsoletos
    desde Compose 1.13"; no se usan campos basados en `String`).
  - `ui-models.md`: D1 remite a ADR-024 y la cabecera lo añade.
  - `README.md`: índice.
- **Tarea para el developer:** ninguna sobre código existente (no hay pantallas
  implementadas).

## Sources
| Fuente | Dato verificado | Fecha de consulta |
|--------|-----------------|-------------------|
| https://developer.android.com/develop/ui/compose/text/user-input | Desde Compose 1.13, obsoletos el `BasicTextField` basado en valor, el `TextField` de Material 2 y `VisualTransformation`; `rememberTextFieldState()` guarda y restaura el estado (también ante la recreación del proceso desde 1.13); "It is encouraged to instantiate and hold `TextFieldState` instances in your ViewModels" | 2026-12-07 |
| https://developer.android.com/topic/libraries/architecture/saving-states | Estado de lógica de negocio en el ViewModel con `SavedStateHandle`; estado de lógica de UI con `rememberSaveable`/`rememberSerializable`; el texto de un campo es un ejemplo de estado guardable | 2026-12-07 |
