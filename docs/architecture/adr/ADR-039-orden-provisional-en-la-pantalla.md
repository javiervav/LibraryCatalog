# ADR-039: Orden provisional del arrastre en la pantalla, fuera del UIState
- Status: Accepted (sustituido en parte por ADR-056: el arrastre en curso pasa a ser el modo Mover)
- Date: 2026-12-24
- Depends on: ADR-004, ADR-022, ADR-025, ADR-033, ADR-035, ADR-037, ADR-038

## Context
Mientras se arrastra una tarjeta (diseño de [favoritos.md](../../design/screens/favoritos.md),
sección 12, Approved 2026-12-10), la lista muestra un orden que todavía no está en la base
de datos. Al soltar se guarda (ADR-037). Pasa un instante hasta que el `Flow` de Room
emite el orden nuevo. Si en ese instante la pantalla pintara el `UIState`, la tarjeta
volvería un momento a su sitio antiguo antes de saltar al nuevo.

Además, el diseño pide:
- **Durante el arrastre:**
  - los resultados de "Comprobar disponibilidad" viajan con su tarjeta;
  - una comprobación que termina durante el arrastre cambia su línea en su sitio.
- **Si el sistema interrumpe el gesto** (llamada, rotación, cambio de pestaña con otro
  dedo), la lista vuelve al orden anterior **sin guardar**.

Restricciones de ADRs aceptados:
- **ADR-004:**
  - el estado de pantalla va en el `UIState` y cambia solo con `Mutation` y el reducer;
  - no hay canal de efectos;
  - el estado de elemento de UI (posición de la lista, foco, animaciones) vive en la
    UI (`ui-models.md`, sección 2).
- **ADR-035:** la base de datos es la única fuente de verdad. "Añadir o quitar no cambia
  el estado de forma optimista" (`conventions.md`).
- **ADR-033, 3a:** los resultados de las comprobaciones viven en el `UIState`, por id.
- **ADR-025:** el `UIState` no se guarda para el cierre del proceso.

Hecho verificado en el código (`feature/favorites`, 2026-12-10): `FavoritesScreen` ya
guarda en `remember` estado de UI ligado a la lista (`pendingRemoval`, `focusTarget`), y
el reducer conserva el `check` por id en cada `FavoritesLoaded`.

## Options considered

### Option A - Orden provisional en la pantalla (estado de elemento de UI)
La pantalla guarda en `remember` (no en `rememberSaveable`) el arrastre en curso: id
arrastrado, desplazamiento y orden provisional de ids. Después de soltar guarda el
"orden pendiente" hasta que el `UIState` lo alcanza. La lista se pinta así:
`state.favorites.arrangedBy(orden)`, una función pura que reordena los `FavoriteUIModel`
del `UIState` según una lista de ids. Al soltar en otro sitio, la pantalla envía un único
`UIEvent.Reorder(orderedIds)`. El `UIState` no cambia hasta que el `Flow` emite.
- Pros:
  - el `UIState` sigue siendo exactamente la base de datos (ADR-035 intacto);
  - los resultados de las comprobaciones viajan solos, porque los modelos salen del
    `UIState` por id;
  - si el gesto se interrumpe, `remember` se pierde y no se envía nada, que es lo que
    pide el diseño, también al rotar;
  - un solo evento por gesto;
  - `arrangedBy` es pura y tiene tests.
- Contras:
  - una regla de reconciliación en la pantalla: el orden pendiente se descarta cuando el
    orden del `UIState` coincide con él;
  - la lógica de la pantalla no tiene tests de UI en esta fase (sí `arrangedBy` y el
    ViewModel).
- Impacto: nada nuevo en `FavoritesUIState` ni en `FavoritesMutation`. Un `UIEvent`
  nuevo.

### Option B - Arrastre y orden provisional en el `UIState`
Eventos `DragStarted`, `DragMoved(toIndex)`, `DragEnded` y `DragCancelled`; el reducer
mantiene `Content(favorites, drag)`. Al soltar, el orden queda en el estado de forma
optimista hasta que el `Flow` confirma.
- Pros: reducer con tests de cada transición.
- Contras:
  - el orden optimista en el `UIState` va en contra de la regla de ADR-035
    (habría que cambiar `conventions.md` con un ADR);
  - el desplazamiento en píxeles sigue fuera (es estado de UI), así que el gesto queda
    partido entre dos sitios;
  - un evento por intercambio;
  - al rotar, el ViewModel sobrevive con un arrastre "a medias" que hay que cancelar
    desde la UI al salir de la composición, lo que es frágil;
  - choca con la guía de ADR-004 sobre el estado de elemento de UI.

### Option C - Guardar en cada intercambio
Descartada: el diseño guarda al soltar, y una interrupción no debe guardar.

### Estado del debate
- 2026-12-10: el architect recomienda **A**. Palabras del usuario, transmitidas
  literalmente por la sesión principal: "Recomendaciones".

## Decision
Se adopta la **Option A: orden provisional en la pantalla, fuera del `UIState`**.

Motivo: el `UIState` sigue siendo la base de datos (ADR-035). Los resultados de las
comprobaciones viajan por id sin código propio. Una interrupción o una rotación no
guardan nada. Hay un solo evento por gesto.

Aceptado por el usuario el 2026-12-10, palabras: "Recomendaciones".

Detalle incluido en la aceptación (especificación completa en `ui-models.md`, 5c.2, 5c.6
y 5c.8):
- **`UIEvent` nuevo:** `FavoritesUIEvent.Reorder(orderedIds: List<String>)`.
- **ViewModel:** procesa el evento solo si se cumplen dos condiciones: el estado es
  `Content` y el orden resultante (`arrangedBy`) es distinto del actual. Entonces llama
  a `ReorderFavoritesUseCase` dentro de `withContext(NonCancellable)`, igual que las
  escrituras de la ficha. No emite ninguna `Mutation`.
- **Pantalla:**
  - el arrastre y el orden pendiente van en `remember`;
  - la lista se pinta con `arrangedBy`;
  - el orden pendiente se descarta cuando los ids del `UIState` coinciden con él;
  - soltar en el hueco original no envía nada;
  - si el id arrastrado desaparece del `UIState`, el arrastre se cancela sin enviar
    nada.
- **`arrangedBy`** sigue la misma regla que `mergeOrder` de ADR-037: los ids que no
  estén en la lista pedida van arriba, en su orden actual, y se ignoran los ids
  ausentes.

## Consequences
- **Beneficios:** sin estado optimista en el `UIState`; sin parpadeo al soltar; la
  cancelación sale de forma natural; un solo evento por gesto.
- **Costes aceptados:** una regla de reconciliación en la pantalla (sin test de UI) y una
  regla de orden repetida en `:data` y `:presentation` (dos funciones pequeñas con sus
  tests; no se comparte por `:domain` para no añadir lógica de presentación al dominio).
- **`conventions.md`:** regla nueva de favoritos, la del orden provisional en la
  pantalla. La regla "sin estado optimista" no cambia.
- **Developer:** paso R3 (evento, `arrangedBy` y ViewModel) y paso R5 (pantalla) de
  `ui-models.md`, 7.4.

## Sources
| Fuente | Dato | Fecha de consulta |
|--------|------|-------------------|
| Repositorio, rama `feature/favorites` (`FavoritesScreen.kt`, `FavoritesReducer.kt`, `FavoritesViewModel.kt`) | Estado de UI en `remember` en la pantalla; el reducer conserva `check` por id; el ViewModel no emite `Mutation` al quitar | 2026-12-10 |
| https://developer.android.com/topic/architecture/ui-layer/stateholders (vía ADR-004 y `ui-models.md`, sección 2) | El estado de elemento de UI puede vivir en la UI | 2026-12-07 |
