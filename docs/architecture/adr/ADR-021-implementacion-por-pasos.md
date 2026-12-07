# ADR-021: Implementación de cada pantalla por pasos
- Status: Accepted (revisión del usuario entre pasos sustituida por ADR-026)
- Date: 2026-12-06
- Depends on: ADR-003, ADR-004, ADR-005, ADR-008, ADR-012, ADR-015

## Context
El usuario quiere revisar el código del developer poco a poco, no una pantalla entera de
una vez.

Situación actual:
- El developer se ejecuta como subagente: recibe una tarea, la completa y devuelve el
  resultado al final (`CLAUDE.md`, "How roles run"). No se detiene a mitad de tarea.
- `developer.md` pide implementar "layer by layer" y en commits pequeños, pero eso ordena
  el trabajo **dentro** de una tarea; no limita su tamaño. Una tarea "implementa la
  pantalla de búsqueda" devolvería la pantalla completa.
- Ningún documento de arquitectura define en qué pasos se divide una pantalla.

Se decide ahora, antes de que el developer empiece la primera pantalla.

Fuera de este ADR: la regla de proceso "una tarea = un paso; el developer se detiene al
terminarlo" es gobernanza (`CLAUDE.md` o `developer.md`) y la escribe el usuario. Este ADR
solo define **cómo se trocea** una pantalla y **dónde se documenta**.

## Options considered

### Option A - Orden genérico en `modules.md` y pasos concretos por pantalla en `ui-models.md`
- Pros: una pantalla nueva ya tiene guía; el orden genérico es reutilizable (por ejemplo,
  en las skills personales del usuario al final del proyecto); los pasos concretos quedan
  junto al `UiState` y `UiEvent` de cada pantalla.
- Contras: un orden fijo puede no encajar en todas las pantallas (la de detalle no tiene
  paginación); se resuelve permitiendo omitir pasos vacíos.

### Option B - Solo pasos concretos por pantalla en `ui-models.md`
- Pros: menos texto.
- Contras: cada pantalla nueva empieza sin guía; no queda una regla reutilizable.

### Estado del debate
- 2026-12-06: el architect explica que el tamaño de la revisión depende del tamaño de la
  tarea y propone trocear cada pantalla por capas. Presenta A y B y recomienda A. El
  usuario elige **A**.

### Propuesta resultante del debate con el usuario
1. **Orden genérico** en `modules.md`, sección "Orden de implementación".
2. **Pasos concretos** de cada pantalla en `ui-models.md`, en la sección de la pantalla,
   cuando haya diseño aprobado.
3. Al developer se le encarga **un paso por tarea**; el usuario revisa entre pasos.

#### Detalles propuestos por el architect (sin debate específico; revisar al aceptar)

**Orden genérico de una pantalla** (de abajo arriba, para que cada paso compile solo):

| Paso | Contenido | Módulo | Tests |
|------|-----------|--------|-------|
| 1. Dominio | Modelos, errores, interfaz de repositorio y caso de uso; fake del repositorio y datos de prueba en `testFixtures` | `:domain` | Caso de uso con el fake |
| 2. Parser | Función pura HTML → modelo de `model/`; copias de páginas reales en `src/test/resources` | `:data` | Parser con HTML real e incompleto |
| 3. Datos | Fuente remota, repositorio (conversión a dominio y errores) y `@Binds` en el `@Module` de `:data` | `:data` | Repositorio con fuente fake |
| 4. Estado | `UiState`, `UiEvent`, `Mutation` y reducer | `:presentation` | Reducer como función pura |
| 5. ViewModel | ViewModel sobre `MviViewModel` | `:presentation` | ViewModel con casos de uso sobre repositorio fake |
| 6. Pantalla | Composable con estado y sin estado, según el diseño aprobado | `:presentation` | Ninguno (los tests de UI son una fase posterior) |
| 7. Navegación | Clave en `AppNavKey` y entrada en `AppNavigation`; conexión con las otras pantallas | `:presentation` | Ninguno |

- **Paso terminado** = compila con `./gradlew`, sus tests pasan y no toca nada de pasos
  posteriores.
- **Pasos vacíos se omiten.** Si una pantalla reutiliza dominio o datos de otra (por
  ejemplo, el mismo repositorio), ese paso solo incluye lo nuevo o desaparece.
- **Los pasos concretos** de cada pantalla, en `ui-models.md`, nombran las clases y
  funciones de cada paso, con referencia a `contracts.md`.
- **Base común previa:** las tareas ya fijadas en los ADRs aceptados (módulos, toolchain,
  `MviViewModel`, `Call.await()`, `OkHttpClient`, DI, Lint…) se hacen antes de la primera
  pantalla, cada una como tarea separada, tal como las describen sus ADRs.
- **Alternativa no elegida, para que conste:** empezar por un "corte vertical" mínimo
  (búsqueda de extremo a extremo con lo justo) y enriquecerlo después. Da antes algo
  visible en el emulador, pero cada paso toca todas las capas y la revisión es más
  dispersa. El orden por capas encaja mejor con revisar poco a poco y con los tests de
  cada capa.

## Decision
Se adopta la **Option A**, según la "Propuesta resultante del debate con el usuario",
incluidos los detalles propuestos por el architect (orden genérico de 7 pasos, definición
de paso terminado, omisión de pasos vacíos y base común previa).

Motivo:
- El tamaño de cada revisión lo fija el tamaño de la tarea; trocear la pantalla por capas
  da revisiones pequeñas, cada una con sus tests.
- El orden genérico sirve para pantallas futuras y es reutilizable fuera del proyecto.
- El orden de abajo arriba hace que cada paso compile sin depender de los siguientes.

Aprobado por el usuario el 2026-12-06.

## Consequences
- **Beneficios:** revisiones pequeñas y centradas en una capa; cada paso llega con sus
  tests; el orden es reutilizable en pantallas futuras y en otros proyectos.
- **Costes aceptados:** más tareas y más rondas de revisión; la pantalla no se ve en el
  emulador hasta los pasos 6 y 7.
- **Documentos que se actualizarán al aceptar:**
  - `modules.md`: sección "Orden de implementación" con la tabla anterior.
  - `conventions.md`: reglas "un paso por tarea" y "paso terminado".
  - `ui-models.md`: pasos concretos de cada pantalla, cuando se escriba.
- **Seguimiento para el usuario (fuera de arquitectura):** añadir a `CLAUDE.md` o a
  `developer.md` que el developer implementa solo el paso encargado y se detiene al
  terminarlo. Lo edita el usuario o una sesión normal de Claude Code.
- **Tarea para el developer:** ninguna nueva; afecta a cómo se le encargan las tareas de
  cada pantalla.

## Sources
Sin hechos externos: la decisión se basa en documentos del repositorio.

| Fuente | Dato verificado | Fecha de consulta |
|--------|-----------------|-------------------|
| `CLAUDE.md` | El developer se delega como subagente: recibe una tarea y devuelve un resultado | 2026-12-06 |
| `.claude/agents/developer.md` | "Implement layer by layer" y commits pequeños, sin límite al tamaño de la tarea | 2026-12-06 |
| `modules.md`, `contracts.md` | Capas, paquetes y estructura de tests en que se basa el orden | 2026-12-06 |
