# ADR-056: Reordenar favoritos con el modo "Mover" (botones repetibles) en lugar del arrastre
- Status: Accepted
- Date: 2026-12-24
- Depends on: ADR-004, ADR-025, ADR-035, ADR-036, ADR-037, ADR-038, ADR-039, ADR-040, ADR-045, ADR-054, ADR-055
- Sustituye: ADR-038 entero; ADR-039 en parte (solo lo que habla del arrastre). No toca ADR-037.

## Context
El usuario pide cambiar cómo se ordena Favoritos. Sus palabras, transmitidas literalmente por la
sesión principal: "Quiero modificar la funcionalidad de ordenar la lista de favoritos, no funciona
bien. Dame otras opciones" y, al preguntarle qué falla, "Arrastrar es incómodo". Tras descartar la
hoja inferior ("Me gusta la opción A, pero no con un bottom sheet. Si quiero bajar un elemento 5
posiciones, es muy lento. Dame otra alternativa similar"), aprueba el diseño con estas palabras:
"Apruebo M1 con las otras dos recomendaciones".

Diseño aprobado: [favoritos-orden.md](../../design/screens/favoritos-orden.md), Approved el
2026-12-24, variante **M1** (secciones 1 a 3). El designer ya lo integró en
[favoritos.md](../../design/screens/favoritos.md), sección 12, y en `experience.md` y
`visual-criteria.md` (favoritos-orden.md, sección 4). Las "otras dos recomendaciones" son: **sin
selector automático** de orden por ahora, y **atrás = "Listo"**, con la X para cancelar. Lo que fija
M1:
- **Entrada:** pulsación larga sobre el cuerpo de la tarjeta (fuera del corazón y de actualizar). Con
  un solo favorito, en `Loading` y en `Empty`, no hace nada.
- **Durante el modo:**
  - barra superior contextual: X "Cancelar", título "Mover favorito" y acción "Listo";
  - la tarjeta elegida, marcada con `secondaryContainer` y un contorno `primary` de 3 dp;
  - barra inferior fija de 64 dp con cuatro botones: Al principio, Subir, Bajar y Al final. Sustituye
    a la barra de navegación, que se oculta;
  - la lista se desplaza para que la tarjeta marcada no salga de la vista;
  - el corazón, "actualizar" y abrir la ficha no responden: se quitan de la tarjeta.
- **Repetición:** un toque mueve 1. Mantener Subir o Bajar repite: empieza a los 0,4 s, a unas 3
  posiciones por segundo, y a 1 s sube a unas 8. Se para al soltar o al llegar al extremo. Las cifras
  son propuestas, sin probar, y se ajustan en el dispositivo (Minor).
- **Guardado:** cada movimiento es solo visual. "Listo" y atrás guardan **una vez**; la X descarta
  todo y deja el orden de antes de entrar.
- **Rotar** conserva el modo (estado de UI; Minor del designer).
- **Hápticos:** una respuesta breve al entrar en el modo y al llegar a un extremo. Es Minor del
  designer, con su soporte sin verificar.
- **Sin cambios:** sin peticiones de red, sin deshacer global, los favoritos nuevos siguen entrando
  arriba y el orden manual se guarda.
- **TalkBack (Minor del designer):**
  - fuera del modo, la tarjeta tiene cuatro acciones personalizadas (Mover al principio, Subir, Bajar
    y Mover al final), que mueven y guardan sin entrar en el modo;
  - dentro del modo, los botones son botones normales, sin repetición;
  - anuncio cortés "{título}, posición n de m", sin repetirse durante la repetición: al soltar o cada
    1 s.

El designer pregunta al architect (`docs/open-questions.md`, entrada del 2026-12-24):
1. ¿Encaja con ADR-035 y con el contrato de reordenar (`ui-models.md` 5c.8)? ¿Cambios en memoria
   hasta salir, o guardar cada paso?
2. Mover n posiciones, al principio y al final.
3. El modo debe sobrevivir a la rotación según ADR-004 y ocultar la barra de navegación.
4. Fluidez al reordenar y desplazar unas 8 veces por segundo.
5. Acciones personalizadas de TalkBack.

La sesión principal añade: qué pasa con el código de arrastre actual, y si hay dependencias o
librerías de arrastre que quitar. Las dudas 2 a 5 de la primera ronda (selector automático) quedan
**sin objeto**: el usuario no lo quiere por ahora.

### Hechos verificados (2026-12-24)
1. **Código actual** (`main`, `2daf545`; leído, no ejecutado). El arrastre está todo en
   `:presentation`, paquete `favorites`:
   - `FavoritesScreen.kt`: el `pointerInput` con `detectDragGesturesAfterLongPress`, el bucle por
     fotograma, la bajada al soltar, el hueco discontinuo (`drawSlot`), la tarjeta levantada
     (`graphicsLayer`) y los hápticos;
   - `FavoritesDragFrame.kt` (`dragFrame`) y `FavoritesDragMath.kt` (`DragItemBounds`, `swapTarget`,
     `autoscrollDelta`);
   - en `FavoritesReorder.kt`: `swapped`, `layoutMatchesOrder`, `layoutTopAfterSwap`,
     `offsetAfterSwap` y `shouldPinScroll`; además `canDrag`, `tapsEnabled` y `pendingOrderReached`;
   - `FavoritesReorderState.kt`, `FavoriteCard(liftProgress)` y `buttonAlpha` en `FavoritesText.kt`;
   - sus tests: `FavoritesDragMathTest`, `FavoritesReorderTest`, `FavoritesReorderStateTest` y la
     parte de `buttonAlpha` en `FavoritesTextTest`.

   Lo que **no** es arrastre y se conserva:
   - `arrangedBy` (`FavoritesOrder.kt`);
   - `FavoritesUIEvent.Reorder`, la fila `Reorder` del ViewModel y `ReorderFavoritesUseCase`;
   - `FavoritesRepository.reorderFavorites`, `mergeOrder` y el DAO (ADR-037).
2. **Dependencias:** no hay ninguna librería de arrastre ni de reordenado. En `libs.versions.toml` y
   en los `build.gradle.kts` no aparece "reorder", "calvin" ni "drag": ADR-038 usó solo primitivas de
   Compose Foundation. **No hay nada que quitar** de Gradle.
3. **`Modifier.combinedClickable`** (Foundation; la sobrecarga sin `indication` existe desde 1.9.0, y
   el proyecto usa la línea 1.13 con el BOM 2026.12.00). Parámetros:
   - `onLongClick` y `onLongClickLabel`: etiqueta de la pulsación larga para la accesibilidad;
   - `hapticFeedbackEnabled = true`, que usa "the default HapticFeedback behavior".
4. **Repetición al mantener pulsado.** Compose no trae un botón con repetición. La guía oficial de
   botones de icono ("Repeated actions on press") lo hace con un `MutableInteractionSource`,
   `collectIsPressedAsState()` y un bucle con `delay` dentro de un `LaunchedEffect(isPressed)`. En
   ese ejemplo el `onClick` normal **también** se dispara al soltar.
5. **Acciones personalizadas:** `Modifier.semantics { customActions = listOf(CustomAccessibilityAction(label) { …; true }) }`.
   La guía oficial las propone precisamente como alternativa al arrastre ("drag and drop").
6. **Regiones activas:** la guía oficial dice que "shouldn't be used on content that updates
   frequently". Por eso el anuncio va con un límite de frecuencia, como pide el diseño.
7. **`BackHandler` dentro de una pantalla** gana al de `NavDisplay` en esta app. Lo comprobó el
   usuario en el dispositivo con la portada ampliada (ADR-055, comprobación 4 de `ui-models.md`
   7.10). Palabras transmitidas por la sesión principal: "Ya lo he probado y funciona".
8. **La barra inferior vive en `TopLevelScaffold`** (`navigation`): ADR-036, punto 2, opción P2,
   "las pantallas no saben que hay barra". Hoy `FavoritesScreen` no puede ocultarla.
9. **`rememberSaveable`** sobrevive a la rotación y al cierre del proceso, "only for primitive types
   and small objects such as `String`" (ADR-025, hechos). Una lista de ids `String` cabe; no se ha
   medido con listas muy largas.
10. **Iconos nuevos de Material Icons** (Apache 2.0; trazados leídos del repositorio oficial): sus
    trazados no usan arcos, como exige `conventions.md`. Son `editor/vertical_align_top`,
    `editor/vertical_align_bottom`, `navigation/arrow_upward` y `navigation/arrow_downward`.
    `ic_close.xml` ya existe en `:presentation`.

### Supuestos no verificados
- **Fluidez.** Reordenar unas 8 veces por segundo una `LazyColumn` con claves estables, con 2 o 3
  tarjetas visibles y portadas desde la caché en memoria, no produce saltos. Cada paso es un cambio
  de estado, una lista nueva de O(n) y una recolocación, sin escrituras en la base de datos. Unos
  125 ms son 7 u 8 fotogramas a 60 Hz. **No medido**: es una comprobación manual.
- **`animateItem`** redirige su animación de colocación cuando llega otro movimiento antes de
  terminar, sin saltos. Es el comportamiento conocido de las animaciones de Compose; no se ha
  comprobado con este ritmo.
- **Botón desactivado durante la pulsación.** Al desactivar un botón mientras se mantiene pulsado
  (llega al extremo), su interacción de pulsado termina. Da igual para el resultado, porque el
  bucle se para solo cuando el movimiento ya no cambia nada (punto de detalle 3).
- **Hápticos.** El háptico por defecto de `combinedClickable` en la pulsación larga es el mismo
  `LongPress` que hoy. No se ha leído el código.

## Options considered

### Punto 1 - Dónde vive el modo y cuándo se guarda (decisión Important 1)

#### Opción A - Estado de la pantalla con `rememberSaveable`; un solo `Reorder` al salir (recomendada)
La pantalla guarda el **id marcado** y el **orden borrador** (lista de ids). Los guarda en un
`rememberSaveable`, no en el `UIState`:
- la lista se pinta con `state.favorites.arrangedBy(borrador)`, como hoy el orden provisional
  (ADR-039);
- "Listo" o atrás: si el borrador es distinto del orden del `UIState`, se fija `pendingOrder` y se
  envía **un** `FavoritesUIEvent.Reorder(borrador)`; si es igual, nada;
- la X descarta el borrador sin enviar nada. No hace falta guardar el orden de entrada: la base de
  datos no cambia de orden durante el modo, porque solo esta pantalla reordena y en el modo no se
  puede añadir.

Pros:
- `UIState`, `Mutation`, reducer, ViewModel, `contracts.md`, `:domain` y `:data` **no cambian**: el
  contrato C1 de ADR-037 (orden completo, idempotente) es exactamente lo que hace falta;
- ADR-035 intacto, porque el `UIState` sigue siendo la base de datos;
- los `check` viajan solos por id;
- sobrevive a la rotación y también al cierre del proceso, sin código propio;
- cero escrituras durante la repetición;
- una sola escritura por modo, que cumple "guarda una sola vez".

Contras:
- la lógica del modo queda en la pantalla. Se mitiga como hoy: una clase de estado y funciones puras
  con tests en JVM (`FavoritesReorderStateTest` ya lo hace);
- el pegamento de Compose no tiene tests de UI en esta fase.

#### Opción B - El modo en el `UIState` (ViewModel)
`Content(favorites, move: MoveUIModel?)`, con eventos `StartMove`, `Move(step)`, `ConfirmMove` y
`CancelMove`, y sus `Mutation`.

Pros:
- el reducer prueba cada transición;
- sobrevive a la rotación porque el ViewModel sobrevive.

Contras:
- el orden borrador en el `UIState` deja de ser la base de datos: va contra ADR-035 y
  `conventions.md`, y sustituiría también esa regla;
- 8 eventos por segundo por el ViewModel;
- se pierde tras el cierre del proceso, salvo que se use `SavedStateHandle` (ADR-025 lo evita);
- más código y más tests.

#### Opción C - Guardar en cada paso; la X restaura el orden inicial
Pros: lo guardado siempre coincide con lo que se ve.

Contras:
- hasta 8 transacciones por segundo, cada una reescribe n filas, y el `Flow` emite y se vuelve a
  mapear en cada una: más riesgo para la fluidez;
- la X necesita una escritura de compensación y guardar el orden inicial;
- tras el cierre del proceso a mitad del modo queda un orden a medias;
- contradice el diseño aprobado ("Cada movimiento es solo visual hasta que se sale").

### Punto 2 - Qué pasa con el arrastre (decisión Important 2)

#### Opción A - Quitarlo entero (recomendada)
Se borra todo lo del hecho 1 que es arrastre. La pulsación larga pasa a `combinedClickable` en la
capa del cuerpo, que ya lleva el `clickable`.

Pros:
- un solo mecanismo;
- unas 300 líneas menos de código delicado (el primer elemento, el autodesplazamiento, la
  cancelación);
- sin conflicto de gestos, porque la pulsación larga solo entra en el modo.

Contras:
- se pierde un trabajo aprobado y probado. Volver al arrastre exigiría otro ADR (el código queda en
  la historia de git).

Impacto: sustituye entero a ADR-038 y en parte a ADR-039.

#### Opción B - Mantener el arrastre además del modo
Descartada por el designer en la primera ronda ("dobla el mantenimiento y vuelve el conflicto de la
pulsación larga con el menú"). El diseño aprobado no la incluye.

### Punto 3 - Dos excepciones acotadas a reglas vigentes (decisión Important 3)

**(a) Ocultar la barra de navegación.** La barra la dibuja `TopLevelScaffold` y "las pantallas no
saben que hay barra" (ADR-036, P2).

- **A1 (recomendada):**
  - `FavoritesScreen` recibe `onMoveModeChange: (Boolean) -> Unit`, un callback de UI como
    `onBookClick`;
  - `AppNavigation` guarda un indicador `rememberSaveable` y lo pasa a
    `TopLevelScaffold(showBottomBar = …)`.

  La pantalla no sabe que hay barra: solo informa de su modo. La decisión P2 (la barra en cada raíz
  de pestaña) no cambia. Sin animación de la barra, que desaparece y aparece al instante. Si el
  diseño pide otra cosa, es un cambio aparte.
- **A2:** la pantalla rellena el hueco de la barra desde `TopLevelScaffold`, con un estado
  compartido o un `CompositionLocal`. Acopla más la navegación a Favoritos.
- **A3:** no ocultarla y poner la barra de mover encima. Contradice el diseño aprobado ("sustituye a
  la de navegación"). Descartada.

**(b) Temporizador de la repetición en la UI.** `conventions.md` dice "No se añaden temporizadores en
ViewModels ni en la UI". La regla nació para el aviso de espera larga (2026-12-07), pero su texto es
general. El mantener pulsado del diseño aprobado necesita un `delay` en bucle, como el ejemplo
oficial (hecho 4).

- **B1 (recomendada):** excepción acotada, escrita en `conventions.md`: solo el bucle de repetición
  de los botones Subir y Bajar, mientras están pulsados, con los intervalos de una función pura.
- **B2:** sin repetición; M3 (saltos fijos de 1 y 5). Cambia el diseño aprobado. Es el respaldo que
  ya prevé el designer si la repetición falla en el dispositivo.

### Puntos de detalle (decisiones Minor del architect, en el ADR; se ajustan sin ADR nuevo)
1. **Mover n posiciones:**
   - una función pura `List<String>.movedBy(id, delta)`, con el destino limitado a `0..size-1`;
   - Subir es `-1`, Bajar `+1`, y Al principio y Al final son `movedTo(id, 0)` y
     `movedTo(id, lastIndex)`;
   - en un extremo devuelve la misma lista. Así "mover n" sirve para cualquier salto, incluso si se
     cambia a M3.
2. **Estado del modo:**
   - una clase `FavoritesMoveState` en `remember`, con un `Saver` que guarda solo `movingId` y
     `draftOrder`;
   - `pendingOrder` sigue en `remember` (ADR-039; si se rota entre "Listo" y la emisión, se pierde,
     como hoy).

   Tras la rotación o el cierre del proceso, el modo se recupera. Al llegar `Content`, se reconcilia:
   - si el id marcado ya no está, o quedan menos de 2 favoritos, se sale **sin guardar**;
   - si el estado pasa a `Empty`, también.
3. **Repetición:**
   - `nextRepeatDelayMillis(heldMillis)`, pura: 400 ms hasta la primera repetición, 333 ms (unas 3
     por segundo) hasta 1 s pulsado, y 125 ms (unas 8 por segundo) después. Constantes en un solo
     sitio;
   - el bucle se para al soltar, al cancelarse la pulsación o cuando `movedBy` no cambia nada (en el
     extremo);
   - el **toque** mueve 1 con el `onClick` del botón. Si la pulsación ya repitió, se ignora el
     `onClick` que llega al soltar (el ejemplo oficial lo dispara también, hecho 4);
   - con TalkBack, el doble toque es un `onClick`: mueve 1 y no hay repetición.
4. **Tarjeta marcada a la vista:**
   - `keepVisibleDelta(itemTop, itemBottom, viewportStart, viewportEnd, marginPx)`, pura: 0 si cabe
     entera dentro del margen, negativo si hay que subir y positivo si hay que bajar; si es más alta
     que el viewport, alinea el borde superior;
   - tras cada movimiento, en el fotograma siguiente: con la tarjeta visible, `scrollBy(delta)`
     durante la repetición y `animateScrollBy(delta)` con un toque; sin ella entre los elementos
     visibles (Al principio o Al final), `scrollToItem(índice)`;
   - con "reducir animaciones" (`rememberAnimationsEnabled()`), siempre sin animación;
   - margen de 16 dp.
5. **Movimiento de las vecinas:**
   - `animateItem(fadeInSpec = null, fadeOutSpec = null, placementSpec = tween(MovePlacementMillis))`,
     con unos 100 ms, solo durante el modo o con `pendingOrder`. Fuera de eso, `null`, para que
     quitar y añadir sigan siendo instantáneos;
   - sigue `MotionDurationScale` sin código propio.
6. **Entrada al modo:**
   - `combinedClickable(onClick = abrir ficha, onLongClick = entrar, onLongClickLabel = "Mover
     favorito")` en la capa del cuerpo;
   - `onLongClick = null` cuando no se puede entrar: un favorito, `pendingOrder`, o ya en el modo;
   - háptico por defecto de `combinedClickable` al entrar;
   - un háptico breve cuando un paso deja la tarjeta en la primera o en la última posición, una vez
     por llegada (`HapticFeedbackType.SegmentTick`, disponible desde Compose UI 1.8.0, verificado en
     ADR-038; si el dispositivo no lo distingue, otro tipo, a criterio del developer);
   - ninguno en los demás pasos ni al salir.
7. **Durante el modo:**
   - en **todas** las tarjetas: sin corazón, sin "actualizar" ni "Quitar de favoritos", y el cuerpo
     sin `onClick` ni `onLongClick`. Tocar otra tarjeta no cambia la marcada. Si el designer quiere
     otra cosa, es Minor del designer;
   - una comprobación en curso sigue y su resultado llega a su tarjeta por id;
   - `scrollToTopRequest` se ignora (no puede llegar: la barra está oculta);
   - `BackHandler(enabled = modo activo)` equivale a "Listo".
8. **TalkBack** (decisión Minor del designer, aplicada así):
   - fuera del modo, en la capa del cuerpo, `customActions` con las cuatro acciones, **solo las
     posibles** (la primera tarjeta no tiene "Mover al principio" ni "Subir", y la última no tiene
     "Bajar" ni "Mover al final");
   - cada acción calcula el orden con `movedBy`/`movedTo` sobre el orden pintado, fija `pendingOrder`
     y envía un `Reorder`. Con `pendingOrder`, no hay acciones;
   - anuncio con un nodo de región activa `Polite`, como el de quitar: en cada toque y, durante la
     repetición, como mucho uno por segundo y uno al soltar;
   - el foco va a la tarjeta marcada al entrar y al salir. Textos hablados: Minor del developer.
9. **Barra de mover:**
   - en el `bottomBar` del `Scaffold` de `FavoritesScreen`, con 64 dp más el inset de la barra del
     sistema (`NavigationBarDefaults.windowInsets`, como `AppBottomBar`);
   - la barra superior contextual sustituye a `FavoritesTopBar` mientras dura el modo;
   - medidas, colores y textos del diseño aprobado.
10. **Iconos:** cuatro recursos nuevos (hecho 10), cada uno con su comentario de origen y licencia y
    su entrada en `THIRD_PARTY_NOTICES.md` en el mismo commit. `ic_close` se reutiliza.

### Estado del debate
- 2026-12-24: el architect recomienda **1A, 2A y 3 (A1 + B1)**.
- 2026-12-24: el usuario acepta, con sus palabras transmitidas literalmente por la sesión
  principal: "Acepto ADR-056 con las tres recomendaciones".

## Decision
Aceptado por el usuario el 2026-12-24: "Acepto ADR-056 con las tres recomendaciones". Se adoptan las
tres recomendaciones del architect:
1. **Punto 1, opción A:** el modo Mover vive en la pantalla (id marcado y orden borrador en
   `rememberSaveable`, fuera del `UIState`), sin escrituras durante el modo y con **un solo**
   `FavoritesUIEvent.Reorder` al salir con "Listo" o atrás, solo si el orden cambió; la X descarta.
2. **Punto 2, opción A:** se quita el arrastre entero (todo lo del hecho 1 que es arrastre). No hay
   dependencias que quitar.
3. **Punto 3, A1 + B1:** dos excepciones acotadas a reglas vigentes:
   - (a) `FavoritesScreen` informa de su modo con `onMoveModeChange(Boolean)` para que
     `AppNavigation` oculte la barra inferior con `TopLevelScaffold(showBottomBar)`; es una nota a
     ADR-036, P2, que no cambia esa decisión;
   - (b) el temporizador se permite **solo** para la repetición de Subir y Bajar mientras están
     pulsados, con los intervalos de `nextRepeatDelayMillis`.

Los puntos de detalle 1 a 10 se aplican como están escritos (Minor del architect).

## Consequences
- **Al aceptarse como se recomienda:**
  - Sin cambios en `:domain`, `:data`, `contracts.md`, el esquema, `FavoritesUIState`,
    `FavoritesMutation`, el reducer ni el ViewModel. Solo cambia el KDoc de
    `FavoritesUIEvent.Reorder`: "una vez al salir del modo con cambios, o una vez por acción de
    TalkBack".
  - `:presentation`, paquete `favorites`: se borra el código de arrastre (hecho 1) y se añaden el
    modo, sus funciones puras y sus tests.
  - Paquete `navigation`: `TopLevelScaffold(showBottomBar)` y el indicador en `AppNavigation`.
  - Sin dependencias ni versiones nuevas, y ninguna que quitar.
  - Cuatro iconos y cadenas nuevos.
- **Sustituciones al aceptarse:**
  - **ADR-038** pasa a "Superseded by ADR-056".
  - **ADR-039**, a "Accepted (sustituido en parte por ADR-056: el arrastre en curso pasa a ser el modo
    Mover)". Se mantienen su regla central (el orden provisional en la pantalla, fuera del `UIState`),
    `pendingOrder`, un `Reorder` por acción y `arrangedBy`.
  - **ADR-036**, P2, gana una nota: la pantalla informa de su modo con un callback; la barra sigue
    dentro de cada raíz.
  - La regla "sin temporizadores" de `conventions.md` gana la excepción 3(b).
- **Documentos:**
  - `ui-models.md`: 5c.2 (KDoc), 5c.8 (queda como registro, sustituida), 5c.11 nueva y bloque 7.11;
  - `conventions.md`: las filas de reordenar;
  - `navigation.md` (sección 7) y `modules.md` (bloques).
  - La spec (`docs/product/spec.md`, línea 54, del usuario) dice "con una pulsación larga y
    arrastrando". Hay que reescribirla; texto propuesto en `favoritos-orden.md`, sección 4.
- **Riesgos aceptados:**
  - fluidez y tiempos de repetición sin medir. Se ajustan como Minor; si la repetición no funciona,
    el respaldo es M3, que cambia el diseño y lo decide el usuario;
  - el pegamento de Compose sin tests automáticos hasta la fase de tests de UI.
- **Developer:** pasos O1 a O3 de `ui-models.md` 7.11, solo cuando este ADR esté Accepted. El diseño
  ya está Approved e integrado en `favoritos.md`, sección 12.

## Sources
| Fuente | Dato | Fecha de consulta |
|--------|------|-------------------|
| Repositorio, `main` en `2daf545` (`FavoritesScreen.kt`, `FavoritesDragFrame.kt`, `FavoritesDragMath.kt`, `FavoritesReorder.kt`, `FavoritesReorderState.kt`, `FavoritesOrder.kt`, `FavoriteCard.kt`, `FavoritesText.kt`, `navigation/AppNavigation.kt`, `navigation/TopLevelScaffold.kt`, `gradle/libs.versions.toml`) | Dónde está el arrastre y qué se conserva; ninguna librería de arrastre; barra en `TopLevelScaffold`; BOM 2026.12.00; `ic_close.xml` existente | 2026-12-24 |
| https://developer.android.com/reference/kotlin/androidx/compose/foundation/combinedClickable.modifier | Firmas de `combinedClickable` (sobrecarga sin `indication` desde 1.9.0) con `onLongClickLabel`, `onLongClick`, `hapticFeedbackEnabled = true` e `interactionSource` | 2026-12-24 |
| https://developer.android.com/develop/ui/compose/components/icon-button ("Repeated actions on press") | Ejemplo oficial de repetición con `MutableInteractionSource`, `collectIsPressedAsState()` y `delay` en `LaunchedEffect`; el `onClick` se dispara también | 2026-12-24 |
| https://developer.android.com/develop/ui/compose/accessibility/semantics | `customActions` con `CustomAccessibilityAction` para gestos complejos como "drag and drop"; las regiones activas no deben usarse en contenido que cambia a menudo | 2026-12-24 |
| https://proandroiddev.com/creating-a-repeating-button-with-jetpack-compose-b39c4f559f7d (terceros, no oficial) | Compose no trae un botón con repetición; patrón propio con interacciones | 2026-12-24 |
| https://raw.githubusercontent.com/google/material-design-icons/master/src/editor/vertical_align_top/materialicons/24px.svg, `editor/vertical_align_bottom`, `navigation/arrow_upward` y `navigation/arrow_downward` (mismo patrón de ruta) | Trazados sin comandos de arco | 2026-12-24 |
| ADR-025 (hechos verificados el 2026-12-07) | `rememberSaveable` sobrevive al cierre del proceso, solo para datos pequeños | 2026-12-07 |
| ADR-055 y `ui-models.md` 7.10, comprobación 4 (prueba del usuario en el dispositivo) | Un `BackHandler` habilitado dentro de una pantalla gana al de `NavDisplay` | 2026-12-24 |
