# ADR-038: Arrastre para reordenar: código propio sobre Compose Foundation
- Status: Superseded by ADR-056
- Date: 2026-12-24
- Depends on: ADR-002, ADR-004, ADR-012, ADR-013, ADR-016, ADR-037

## Context
El diseño aprobado ([favoritos.md](../../design/screens/favoritos.md), sección 12,
Approved 2026-12-10) pide lo siguiente:
- **Gesto:** pulsación larga sobre el cuerpo de la tarjeta (no sobre el corazón ni el
  icono de actualizar); arrastre solo en vertical.
- **Mientras se arrastra:**
  - las demás tarjetas se apartan en 150-200 ms y queda un hueco con borde discontinuo;
  - el cambio de sitio ocurre cuando el centro de la tarjeta arrastrada pasa por el de
    la vecina;
  - hay autodesplazamiento en franjas de unos 72 dp, más rápido cuanto más cerca del
    borde.
- **Al soltar:**
  - se guarda, con un toque háptico al levantar y otro al soltar;
  - soltar en el hueco original no cambia nada;
  - si el sistema interrumpe el gesto, la lista vuelve al orden anterior **sin
    guardar**.
- **"Reducir animaciones":** saltos sin desplazamiento animado y sin escala.

Compose Foundation no trae un componente de lista reordenable. Hay que decidir si se
escribe sobre sus primitivas o se añade una librería. Una librería nueva exige ADR
(ADR-013, ADR-016).

Versiones del proyecto: Compose BOM 2026.12.00 (Compose UI y Foundation de la línea 1.13,
material3 1.5.0), Kotlin 2.4.21, minSdk 26 (ADR-002, ADR-006).

Hechos verificados (2026-12-10):
- **Primitivas de Foundation:**
  - `detectDragGesturesAfterLongPress(onDragStart, onDragEnd, onDragCancel, onDrag)`
    separa la cancelación (`onDragCancel`) del final normal (`onDragEnd`).
  - `LazyListState.layoutInfo` da la posición y el tamaño de cada elemento visible.
  - `LazyItemScope.animateItem` anima la recolocación.
- **Ejemplo oficial en AOSP** (`LazyColumnDragAndDropDemo.kt`, androidx-main, Apache 2.0,
  unas 200 líneas de lógica). Usa:
  - `detectDragGesturesAfterLongPress` sobre la lista;
  - `graphicsLayer { translationY }` para la tarjeta arrastrada y `animateItem` para las
    demás;
  - `scrollBy` desde un bucle para el autodesplazamiento;
  - `requestScrollToItem` para que la lista no salte al intercambiar el primer elemento.

  Es una demo, no una API publicada ni probada como producto.
- **Hápticos:** `HapticFeedbackType.LongPress` (desde Compose UI 1.0.0), y
  `GestureThresholdActivate`, `GestureEnd`, `SegmentTick` y `SegmentFrequentTick`
  (desde 1.8.0). Todos existen en la línea 1.13 del proyecto.
- **"Reducir animaciones":**
  - `MotionDurationScale` (Compose UI 1.2.0): con `scaleFactor` 0, la animación termina
    en el siguiente fotograma.
  - `ValueAnimator.areAnimatorsEnabled()` (API 26, igual que el minSdk) devuelve `false`
    si la escala de animación del sistema es 0 o si está activo el ahorro de batería.
    La documentación lo propone para "show a different experience when animators are
    disabled".
- **Librería "Reorderable"** (`sh.calvin.reorderable:reorderable`):
  - versión 3.1.0 en Maven Central (20-04-2026; la anterior, 3.0.0, el 18-08-2025);
  - Apache 2.0; 19 issues abiertos en GitHub;
  - el POM de `reorderable-android` 3.1.0 depende de `org.jetbrains.compose.*` 1.7.0
    (runtime, animation, foundation).
  - Su código (`main`):
    - `Modifier.longPressDraggableHandle(enabled, interactionSource, onDragStarted,
      onDragStopped: () -> Unit)`;
    - `onDragStopped` **no distingue** la cancelación del final normal;
    - el intercambio ocurre cuando el rectángulo arrastrado **contiene el centro** de la
      vecina (`shouldItemMove`, privado, no configurable);
    - el autodesplazamiento es lineal dentro de `scrollThreshold`.

Supuestos no verificados:
- Que en Android los artefactos `org.jetbrains.compose.*` 1.7.0 de la librería se
  resuelvan a los de AndroidX del BOM. Es el comportamiento habitual de Compose
  Multiplatform, pero no se ha comprobado en este proyecto.
- Que la opción del sistema "Quitar animaciones" pone a 0 la escala del animador y que
  Compose lo refleja en `MotionDurationScale`. Lo segundo viene de respuestas de
  ingenieros de Compose en el Slack de Kotlin (fuente comunitaria); se comprueba a mano.
- Que la documentación oficial de Android no cite "Reorderable". No se buscó a fondo.

## Options considered

### Option A - Código propio sobre Compose Foundation (siguiendo el ejemplo de AOSP)
Un detector `detectDragGesturesAfterLongPress` en el cuerpo de la tarjeta. El cálculo del
gesto se escribe como funciones puras con tests (qué vecina se intercambia, cuánto se
autodesplaza). La pantalla hace de pegamento: desplazamiento de la tarjeta, `animateItem`
para las demás, hueco y hápticos.
- Pros:
  - sin dependencias;
  - `onDragCancel` permite cumplir "interrumpido = sin guardar";
  - el umbral del centro y las franjas siguen el diseño al pie de la letra;
  - el cálculo del gesto tiene tests unitarios;
  - API estable de Foundation, que se actualiza con el BOM.
- Contras:
  - unas 200-250 líneas propias con casos delicados: el primer elemento, el
    autodesplazamiento y el cambio de alto durante el gesto;
  - el pegamento de Compose queda sin tests hasta la fase de tests de UI y se valida
    con una comprobación manual;
  - hay que evitar que soltar tras una pulsación larga sin mover abra la ficha (el
    `clickable` del cuerpo); se fija como criterio de aceptación.
- Impacto: ninguno en dependencias ni en ADR-013/016.

### Option B - Librería "Reorderable" 3.1.0
- Pros:
  - menos código propio;
  - autodesplazamiento, animación y casos límite ya resueltos;
  - en uso en la comunidad.
- Contras:
  - dependencia de terceros: ADR-013 solo la admite sin alternativa oficial razonable o
    si es un estándar de facto. Aquí sí hay alternativa oficial (las primitivas de
    Foundation y el ejemplo de AOSP).
  - **no distingue cancelar de soltar**: no cumple "interrumpido = sin guardar" del
    diseño aprobado sin un rodeo propio;
  - el intercambio usa otro umbral (antes que el centro) y no se puede configurar;
  - trae artefactos `org.jetbrains.compose` 1.7.0 al grafo;
  - versión de abril de 2026, con 19 issues abiertos;
  - cada versión nueva necesita ADR (ADR-016).
- Impacto: ADR nuevo de dependencia y entrada en `libs.versions.toml`; desviación del
  diseño aprobado (umbral y cancelación) que debería aprobar el usuario.

### Option C - Modo "Reordenar" con botones subir y bajar
Descartada: el usuario eligió la pulsación larga y arrastrar ("A"); no es lo aprobado.

### Estado del debate
- 2026-12-10: el architect recomienda **A**. Palabras del usuario, transmitidas
  literalmente por la sesión principal: "Recomendaciones".

## Decision
Se adopta la **Option A: código propio sobre Compose Foundation**
(`detectDragGesturesAfterLongPress`), sin librería ni dependencia nueva.

Motivo: es la única opción que cumple entero el diseño aprobado, incluida la cancelación
sin guardar y el umbral del centro. No añade dependencias, y ADR-013 no admitiría la
librería habiendo alternativa oficial.

Aceptado por el usuario el 2026-12-10, palabras: "Recomendaciones".

Detalle incluido en la aceptación:
- **Gesto:** `pointerInput` con `detectDragGesturesAfterLongPress` en la capa del cuerpo
  de la tarjeta (la que ya lleva el `clickable`). El corazón y el icono de actualizar
  están encima y siguen recibiendo sus toques, así que la pulsación larga sobre ellos no
  inicia el arrastre. Se comprueba en la prueba manual.
- **Funciones puras del gesto** (paquete `favorites`, `internal`, con tests):
  - `swapTarget`: intercambio cuando el centro de la arrastrada cruza el de la vecina,
    en el sentido del movimiento;
  - `autoscrollDelta`: 0 fuera de la franja y lineal hasta un máximo en el borde.

  Firmas en `ui-models.md`, 5c.8.
- **Hápticos:** `LongPress` al levantar y `GestureEnd` al soltar; nada al cancelar ni en
  cada intercambio (el diseño solo pide dos). Tipos exactos: Minor del developer si el
  dispositivo no los distingue.
- **Movimiento reducido:**
  - las animaciones de Compose (`animateItem`, la bajada al soltar) siguen
    `MotionDurationScale` sin código propio;
  - la escala del 103 % y la sombra se quitan si `ValueAnimator.areAnimatorsEnabled()`
    es `false`;
  - el hueco y los hápticos se mantienen.
- **Sin dependencias nuevas.** El código propio que se inspire en la demo de AOSP la cita
  en un comentario (Apache 2.0, como el proyecto). No se copia el fichero entero.

## Consequences
- **Beneficios:** el comportamiento aprobado se cumple entero, incluida la cancelación sin
  guardar; sin dependencias; el cálculo del gesto tiene tests.
- **Costes aceptados:**
  - código de gesto propio;
  - el pegamento de Compose sin tests automáticos (comprobación manual en la revisión
    del bloque, `ui-models.md` 7.4);
  - riesgo de detalles visuales que se ajustan en el dispositivo.
- **Si se acepta B en su lugar:** hace falta un ADR de dependencia (versión 3.1.0,
  licencia, compatibilidad comprobada con el BOM) y que el usuario apruebe la desviación
  del diseño (umbral distinto; una interrupción guarda el orden).
- **Developer:** pasos R4 (funciones puras del gesto) y R5 (pantalla) de `ui-models.md`,
  7.4.

## Sources
| Fuente | Dato | Fecha de consulta |
|--------|------|-------------------|
| https://developer.android.com/reference/kotlin/androidx/compose/foundation/gestures/package-summary | Firma de `detectDragGesturesAfterLongPress(onDragStart, onDragEnd, onDragCancel, onDrag)` | 2026-12-10 |
| https://raw.githubusercontent.com/androidx/androidx/androidx-main/compose/foundation/foundation/integration-tests/foundation-demos/src/main/java/androidx/compose/foundation/demos/LazyColumnDragAndDropDemo.kt | Demo oficial de AOSP (Apache 2.0): pulsación larga, `graphicsLayer`, `animateItem`, `scrollBy` desde un `Channel`, `requestScrollToItem`; rama `androidx-main`, no la etiqueta del BOM | 2026-12-10 |
| https://developer.android.com/reference/kotlin/androidx/compose/ui/hapticfeedback/HapticFeedbackType | `LongPress` (1.0.0); `GestureThresholdActivate`, `GestureEnd`, `SegmentTick`, `SegmentFrequentTick`, `Confirm`, `Reject` (1.8.0) | 2026-12-10 |
| https://developer.android.com/reference/kotlin/androidx/compose/ui/MotionDurationScale | `scaleFactor` 0: la animación termina en el siguiente fotograma (1.2.0) | 2026-12-10 |
| https://developer.android.com/reference/android/animation/ValueAnimator | `areAnimatorsEnabled()`: falso con escala 0 o ahorro de batería; para ofrecer otra experiencia sin animaciones | 2026-12-10 |
| https://developer.android.com/sdk/api_diff/26/changes/pkg_android.animation (resumen de búsqueda) | `areAnimatorsEnabled` añadido en la API 26 | 2026-12-10 |
| https://slack-chats.kotlinlang.org/t/505584 y https://slack-chats.kotlinlang.org/t/8096551 (comunidad, no oficial) | La escala de animación del sistema afecta a las animaciones de Compose desde 1.2.0-alpha05 mediante `MotionDurationScale` | 2026-12-10 |
| https://repo1.maven.org/maven2/sh/calvin/reorderable/reorderable/maven-metadata.xml | "Reorderable" 3.1.0, última versión, actualizada el 20-04-2026 | 2026-12-10 |
| https://repo1.maven.org/maven2/sh/calvin/reorderable/reorderable-android/3.1.0/reorderable-android-3.1.0.pom | Apache 2.0; dependencias `org.jetbrains.compose.{runtime,animation,foundation}` 1.7.0 | 2026-12-10 |
| https://github.com/Calvin-LL/Reorderable | Apache 2.0; 19 issues abiertos; `longPressDraggableHandle`; ejemplo con hápticos | 2026-12-10 |
| https://raw.githubusercontent.com/Calvin-LL/Reorderable/main/reorderable/src/commonMain/kotlin/sh/calvin/reorderable/ReorderableLazyCollection.kt | `onDragStopped: () -> Unit` sin indicar cancelación; `shouldItemMove` privado: el rectángulo arrastrado contiene el centro de la vecina; autodesplazamiento lineal (rama `main`, no la etiqueta 3.1.0) | 2026-12-10 |
| https://klibs.io/project/Calvin-LL/Reorderable (terceros) | 3.0.0 del 18-08-2025 | 2026-12-10 |
