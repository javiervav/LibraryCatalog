# ADR-025: Estado de pantalla tras el cierre del proceso
- Status: Accepted
- Date: 2026-12-07
- Depends on: ADR-001, ADR-004, ADR-007, ADR-015, ADR-024

## Context
Android puede cerrar el proceso de la app mientras está en segundo plano. Al volver, el
usuario espera ver lo mismo que dejó, pero los ViewModels no sobreviven a ese cierre. Hay
que decidir qué estado de pantalla se guarda para ese caso.

La decisión ya se tomó el 2026-12-07 (`docs/open-questions.md`, pregunta 17(c) y su
actualización), pero no quedó en un ADR. En la revisión de coherencia del 2026-12-07, el
usuario decide formalizarla en un ADR porque condiciona cómo se escriben los ViewModels
de cualquier pantalla futura. Este ADR no reabre la decisión: la registra con el
procedimiento de los ADRs.

Restricciones de ADRs aceptados:
- **ADR-001:** las peticiones al OPAC solo se hacen como respuesta a una acción del
  usuario; `opac-search.pl` está vetado en `robots.txt` para agentes automáticos
  (`opac-detail.pl` no).
- **ADR-004:** un `StateFlow<UIState>` por pantalla; todo cambio pasa por el reducer.
- **ADR-007:** sin caché; la búsqueda se lanza solo cuando el usuario la envía.
- **ADR-015:** Navigation 3. La pila (`rememberNavBackStack`) sobrevive al cierre del
  proceso; cada entrada tiene su ViewModel; los argumentos llegan por inyección asistida,
  no por `SavedStateHandle`.
- **ADR-024:** el texto de los campos vive en la UI con `rememberTextFieldState()` y
  sobrevive al cierre del proceso.

Hechos verificados en la documentación oficial (2026-12-07, ver Sources):
- El ViewModel sobrevive a los cambios de configuración, pero no al cierre del proceso
  iniciado por el sistema. El estado guardado (`SavedStateHandle`, `rememberSaveable`)
  sí sobrevive, pero solo para datos pequeños ("only for primitive types and small
  objects such as `String`").
- Google recomienda guardar lo mínimo para reconstruir la pantalla (por ejemplo, la
  consulta) y, al volver, que el ViewModel vuelva a cargar los datos con ella. Indica que
  "most apps should implement this".
- Si el usuario cierra la app del todo (la quita de recientes), el estado guardado no se
  restaura: ese caso no cambia con ninguna opción.
- `rememberNavBackStack` conserva la pila ante el cierre del proceso.

## Options considered

### Option A - No guardar el `UIState`
Ningún ViewModel usa `SavedStateHandle`. Al volver tras un cierre:
- Búsqueda: estado `Initial`, con el texto escrito en el campo (ADR-024). La lista se
  pierde; el usuario vuelve a pulsar "Buscar".
- Ficha: la pila se restaura y la ficha abierta se vuelve a cargar con el identificador
  de su clave (ADR-015).
- Pros:
  - Sin código ni tests de guardado y restauración.
  - Ninguna petición a `opac-search.pl` sin que el usuario la envíe (ADR-001).
  - El usuario conserva lo escrito, así que repetir la búsqueda es un toque.
- Contras:
  - Se aparta de la recomendación de Google: tras un cierre, la lista de resultados no
    reaparece sola.
  - La recarga de la ficha es una petición que no pide el usuario de forma explícita
    (ver "Punto a confirmar" más abajo).

### Option B - Guardar la consulta y repetir la búsqueda al volver (patrón de Google)
`SearchViewModel` guarda la última consulta enviada en `SavedStateHandle` y, al
recrearse, relanza la búsqueda de la página 0.
- Pros: forma recomendada por Google; el usuario ve resultados sin pulsar nada.
- Contras:
  - Petición automática a `opac-search.pl`, la ruta vetada, sin acción explícita del
    usuario: contra el criterio de ADR-001.
  - Solo se recupera la primera página: si el usuario había cargado varias, la posición
    del scroll no corresponde a la lista restaurada.
  - `SavedStateHandle` en el constructor del ViewModel (excepción a "solo casos de uso",
    ADR-003) y tests de restauración.

### Option C - Guardar la consulta y ofrecer repetirla
Igual que B, pero en lugar de buscar sola, la pantalla muestra un estado nuevo ("Repetir
la búsqueda «texto»").
- Pros: sin peticiones automáticas; el usuario ve qué había buscado.
- Contras: un estado de pantalla nuevo que tiene que diseñar el designer y aprobar el
  usuario; aporta poco frente a A, donde el texto ya está en el campo.

### Estado del debate
- 2026-12-07 (pregunta 17(c)): el usuario decide que la lista se conserve al volver de
  la ficha y al rotar, y que tras un cierre del proceso la búsqueda vuelva al estado
  inicial, sin `SavedStateHandle`. Actualización del mismo día: con ADR-024 (entonces D1)
  el texto escrito se conserva.
- 2026-12-07 (revisión de coherencia): el usuario decide formalizarlo en este ADR. Al
  redactarlo, el architect añade B y C (no debatidas entonces) para dejar constancia de
  las alternativas, y señala el punto a confirmar sobre la ficha.

### Punto a confirmar: recarga de la ficha tras el cierre
Con cualquier opción, si la ficha estaba abierta, al volver se recrea su ViewModel y se
repite su petición a `opac-detail.pl`. `navigation.md` ya lo documenta. El architect lo
considera compatible con ADR-001: es una sola petición, a una ruta no vetada, provocada
por el usuario al volver a abrir la app. No es una petición en segundo plano ni masiva.
Si el usuario no lo considera así, la alternativa sería quitar la ficha de la pila
restaurada, lo que exigiría otro ADR que modificase ADR-015.

**Confirmado por el usuario el 2026-12-07:** la recarga de la ficha al volver tras un
cierre del proceso es compatible con ADR-001.

## Decision
Se adopta la **Option A**: ningún ViewModel guarda su `UIState` para el cierre del
proceso (sin `SavedStateHandle`). Tras un cierre en segundo plano:
- La búsqueda vuelve a `Initial` con el texto escrito en el campo (ADR-024); la lista se
  pierde y el usuario repite la búsqueda.
- La pila de navegación se restaura (ADR-015); si la ficha estaba abierta, se vuelve a
  cargar con el identificador de su clave. El usuario confirma que esta petición es
  compatible con ADR-001.

Motivo:
- Ninguna petición automática a `opac-search.pl` (ADR-001).
- Simplicidad: sin código ni tests de restauración en una app personal.
- El coste para el usuario es un toque, porque el texto ya está escrito.

Aprobado por el usuario el 2026-12-07.

## Consequences
- **Beneficios:** ViewModels sin `SavedStateHandle` ni lógica de restauración; ninguna
  petición automática a `opac-search.pl`.
- **Costes aceptados:** tras un cierre del proceso se pierde la lista de resultados; el
  usuario repite la búsqueda con el texto ya escrito.
- **Alcance:** aplica a todas las pantallas. Guardar estado de pantalla para el cierre
  del proceso en cualquier pantalla requiere un ADR nuevo. El estado de elementos de UI
  (texto, posición de la lista, "Leer más") se sigue guardando con `remember…Saveable`
  en la entrada de navegación (ADR-015, ADR-024).
- **Documentos que se actualizarán al aceptar:**
  - `conventions.md`: la regla "El `UIState` de las pantallas no se guarda para el cierre
    del proceso" enlaza a ADR-025.
  - `navigation.md`: la tabla "Qué se conserva" cita ADR-025 y la cabecera lo añade.
  - `ui-models.md`: la nota sobre el cierre del proceso (sección 4.1) cita ADR-025.
  - `README.md`: índice.
- **Tarea para el developer:** ninguna sobre código existente (no hay pantallas
  implementadas).

## Sources
| Fuente | Dato verificado | Fecha de consulta |
|--------|-----------------|-------------------|
| https://developer.android.com/topic/libraries/architecture/saving-states | Tabla: el ViewModel no sobrevive al cierre del proceso iniciado por el sistema; el estado guardado sí, solo para tipos primitivos y objetos pequeños; guardar lo mínimo (la consulta) y recargar al volver; "Most apps should implement this"; tras cerrar la app del usuario, el estado guardado no se restaura | 2026-12-07 |
| https://developer.android.com/topic/libraries/architecture/viewmodel/viewmodel-savedstate | `SavedStateHandle` como respaldo ante el cierre del proceso, recibido por el constructor del ViewModel; estado pequeño y ligero | 2026-12-07 |
| https://developer.android.com/guide/navigation/navigation-3/save-state | `rememberNavBackStack` sobrevive a cambios de configuración y al cierre del proceso (consultada para `navigation.md`) | 2026-12-07 |
