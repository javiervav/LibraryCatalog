# ADR-014: Paginación de los resultados de búsqueda
- Status: Accepted
- Date: 2026-12-06
- Depends on: ADR-004, ADR-007, ADR-009, ADR-011, ADR-012, ADR-013

## Context
El usuario decidió (2026-12-04, `docs/open-questions.md`) un scroll infinito que carga la
siguiente página de 20 resultados al llegar al final de la lista. ADR-004 dejó pendiente
cómo se implementa: manual o con Paging 3. `contracts.md` (Vigente) ya asume la forma
manual: `searchBooks(query, page)` devuelve `SearchPage(books, hasMore, totalCount)`. Se
decide antes de que el developer implemente la búsqueda.

Restricciones de ADRs aceptados:
- **ADR-004:** todo es estado; un único `StateFlow<UiState>` por pantalla; reducer puro y
  exhaustivo; el ViewModel ignora `LoadNextPage` si hay una carga en curso o no quedan
  páginas.
- **ADR-007:** sin caché; la app funciona siempre en línea.
- **ADR-009:** `:domain` solo depende de la stdlib, `kotlinx-coroutines-core` y
  `javax.inject`.
- **ADR-011:** errores como `Outcome<T, CatalogError>` con `when` exhaustivo; no
  excepciones como contrato.
- **ADR-012:** tests con `state.value`, fakes y sin librerías de test adicionales.

Datos del usuario: los favoritos (fuera de la v1) se guardarán en una base de datos local y
un usuario tendrá **decenas** de favoritos.

Hechos verificados (2026-12-06):
- **Paging 3** (AndroidX): estable 3.5.3 (12-10-2026); 3.6.0-alpha01 (18-11-2026).
  `paging-common` es multiplataforma (incluye JVM). Artefactos `paging-compose` y
  `paging-testing`.
- **Guía oficial de Paging:** ventajas: caché en memoria, deduplicación de peticiones,
  errores con reintento, integración con corrutinas, Flow y Compose, utilidades de test.
  Arquitectura: `PagingSource` en la capa de datos; `Pager` en el ViewModel que expone un
  `Flow<PagingData>`; la UI lo recoge con `collectAsLazyPagingItems()`. Los errores de
  carga son `LoadResult.Error(Throwable)`.

## Options considered

### Option A - Paginación manual
El `UiState` de resultados lleva la lista acumulada, la página, `hasMore`, el estado de
"cargando más" y el error de la última carga. La UI envía `LoadNextPage` al acercarse al
final; el ViewModel llama al caso de uso con la página siguiente.
- Pros:
  - Coherente con ADR-004, ADR-009, ADR-011 y ADR-012 sin cambiar ninguno.
  - `totalCount` cabe en el mismo estado.
  - Sin dependencias.
- Contras:
  - Unas 50-80 líneas de lógica propia (estimación del architect), cubiertas con tests
    unitarios.
  - Toda la lista en memoria; irrelevante para decenas o cientos de resultados.

### Option B - Paging 3.5.3
- Pros:
  - Estándar oficial de Android para listas paginadas.
  - Deduplicación, reintentos y caché ya resueltos.
  - Escala a listas enormes o con base de datos y red (`RemoteMediator`).
- Contras:
  - La lista vive en un `Flow<PagingData>` aparte del `UiState` (contra ADR-004).
  - Errores como excepciones: `CatalogError` envuelto en un `Throwable`, sin `when`
    exhaustivo (contra ADR-011).
  - `:domain` dependería de `paging-common` si el contrato expone `PagingData` (contra
    ADR-009).
  - `paging-testing` en los tests (ADR-012).
  - `totalCount` necesita un canal aparte.
  - Ahorro neto estimado de unas pocas decenas de líneas, en parte consumido por los
    adaptadores.

### Estado del debate
- 2026-12-06: el architect abre el ADR (pendiente desde ADR-004) y recomienda A.
- 2026-12-06: el usuario señala que habrá paginación desde base de datos con los
  favoritos. El architect explica que una lista local pequeña se expone como
  `Flow<List>` de Room sin paginar, y pregunta el tamaño esperado. El usuario indica
  **decenas** de favoritos: la búsqueda sería la única lista paginada.
- 2026-12-06: el usuario pregunta cuánto código ahorra Paging 3. El architect muestra el
  núcleo manual y estima el ahorro neto en unas pocas decenas de líneas. El usuario elige
  **A, paginación manual**.

### Propuesta resultante del debate con el usuario
Paginación manual sobre el contrato vigente de `contracts.md` (`searchBooks(query, page)` y
`SearchPage`), sin Paging 3.

#### Detalles propuestos por el architect (sin debate específico; revisar al aceptar)
- **Páginas desde 0:** la primera búsqueda pide `page = 0`; `:data` calcula
  `offset = page * 20` (`contracts.md`).
- **Estado:** el `UiState` de resultados contiene, como mínimo, la lista acumulada, la
  última página cargada, `hasMore`, `totalCount`, si se está cargando la página
  siguiente y el error de esa carga. Los nombres exactos se fijan en `ui-models.md`.
- **Reducer:** al recibir una página, añade sus libros al final de la lista; no reordena
  ni elimina duplicados (el OPAC no repite registros en páginas consecutivas; supuesto
  no verificado).
- **Detección del final:** la UI envía `LoadNextPage` cuando el último elemento visible
  está a 5 elementos o menos del final de la lista. Es la única lógica de paginación en
  la UI; el ViewModel decide si procede.
- **Guardas en el ViewModel** (ADR-004): ignora `LoadNextPage` si hay una carga en curso,
  si `hasMore` es `false` o si la última carga de página falló (en ese caso solo se
  reintenta con un evento explícito de reintento).
- **Error al cargar la página siguiente:** se conservan los resultados ya cargados y el
  error se guarda en el estado; cómo se muestra y cómo se reintenta lo decide el
  designer.
- **Búsqueda nueva:** cancela la carga en curso (ADR-004) y reinicia lista, página,
  `hasMore`, `totalCount` y errores.

## Decision
Se adopta la **Option A, paginación manual**, según la "Propuesta resultante del debate
con el usuario", incluidos los detalles propuestos por el architect.

Motivo:
- Coherente con ADR-004, ADR-009, ADR-011 y ADR-012 sin cambiar ninguno.
- La búsqueda es la única lista paginada de la app (favoritos: decenas, sin paginar).
- El ahorro de Paging 3 en este caso es pequeño y se consumiría en adaptadores.

Aprobado por el usuario el 2026-12-06.

## Consequences
- **Beneficios:**
  - Ningún ADR aceptado cambia; `contracts.md` sigue vigente sin cambios.
  - Toda la paginación es estado del `UiState`, probada con tests del reducer y del
    ViewModel.
- **Costes aceptados:**
  - Lógica de paginación propia, pequeña y con tests.
- **Revisión futura:** si aparece una lista de miles de elementos o caché local de
  resultados de red, se valora Paging 3 en un ADR nuevo para esa pantalla. Los favoritos
  (decenas) se expondrán como `Flow<List>` sin paginar; su persistencia se decidirá en su
  propio ADR.
- **Para el designer:** cómo se ven "cargando más" y el error al cargar más, y cómo se
  reintenta (se registra en `docs/open-questions.md`).
- **Documentos que se actualizarán al aceptar:** `conventions.md` (reglas de paginación);
  `ui-models.md` recogerá el estado concreto cuando haya diseño aprobado.
- **Tarea para el developer:** ninguna inmediata fuera de lo ya previsto; la paginación
  se implementa con la pantalla de resultados.

## Sources
| Fuente | Dato verificado | Fecha de consulta |
|--------|-----------------|-------------------|
| https://developer.android.com/jetpack/androidx/releases/paging | Paging 3.5.3 estable (12-10-2026); 3.6.0-alpha01; `paging-common` multiplataforma con JVM; `paging-compose` y `paging-testing` | 2026-12-06 |
| https://developer.android.com/topic/libraries/architecture/paging/v3-overview | Ventajas; `PagingSource`, `Pager`, `PagingData`, `collectAsLazyPagingItems()` | 2026-12-06 |
