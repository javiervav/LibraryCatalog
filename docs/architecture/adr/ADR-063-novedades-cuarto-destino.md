# ADR-063: Novedades como cuarto destino de la barra inferior
- Status: Accepted (número de destinos y posición de Novedades sustituidos por ADR-073)
- Date: 2026-12-29
- Depends on: ADR-015, ADR-036, ADR-044, ADR-045

## Context
El usuario eligió la barra B1 ("Vamos con B1"): Búsqueda, Novedades, Tarjeta de socio (botón redondo) y
Favoritos, en cuatro huecos iguales. ADR-044 (Accepted) sitúa la tarjeta "en el centro" con tres
destinos y ADR-045 (Accepted) define una barra de tres elementos. No se pueden editar.

En el código (2026-12-29), `AppBottomBar` recorre `TopLevelTab.entries` con huecos iguales, y las
funciones de `TabNavigation.kt` ya tratan cualquier destino que no sea la tarjeta como una pestaña con
lista. Un destino más encaja sin rehacer nada.

## Options considered
### Option A - Cuarto destino con su propia pila (recomendada)
`TopLevelTab.COMIC_NEWS`, segundo en el orden de la barra, con raíz `ComicNews` y su pila decorada como
las otras. La ficha se apila en ella. La barra dibuja el puntito.
- Pros: misma receta ya probada; atrás a Búsqueda, estado conservado y "volver al principio" salen sin
  reglas nuevas.
- Cons: cuatro pilas; el botón redondo deja de estar centrado (asimetría aceptada en el diseño).
- Impact: sustituye en parte a ADR-044 (posición central) y a ADR-045 (tres elementos).

### Option B - Pantalla apilada sobre Búsqueda
- Pros: sin pila nueva.
- Cons: atrás, selección de la barra y conservación del estado habría que tratarlos aparte. No cumple
  el diseño.

## Recomendación del architect
**Opción A.** Incertidumbre baja. Falta ver en el móvil si las etiquetas caben con cuatro huecos (unos
90 dp cada uno en 360 dp de ancho, cálculo a mano) y con fuente grande.

El puntito llega a la barra como un dato de `AppNavigation`: las pantallas siguen sin conocer la barra.

## Decision
**Opción A.** Palabras del usuario, transmitidas literalmente por la sesión principal: "Apruebo todo."
(respuesta a "¿El resto del diseño técnico? (ADR-062 a 064)", 2026-12-29). El icono del destino es
`auto_awesome` de Material Icons: "Sí." (respuesta a "¿El destello como icono de Novedades?").

## Consequences
- ADR-036 no cambia: una pila por pestaña y la barra dentro de cada raíz. La altura y las medidas de
  ADR-045 tampoco.
- Al aceptar: líneas de estado de ADR-044 y ADR-045; `navigation.md`, sección 6c, pasa a vigente.
- Sin dependencias ni versiones nuevas. Paso N9 (`ui-models.md`, 7.14).

## Sources
| Fuente | Dato | Fecha |
|--------|------|-------|
| `AppNavigation.kt`, `AppBottomBar.kt`, `TabNavigation.kt` | Tres pilas; huecos iguales por destino; reglas de atrás y de toque | 2026-12-29 |
| ADR-036 y ADR-044 | Receta de varias pilas en Navigation 3 1.2.2, no consultada de nuevo: la versión no cambia | 2026-12-29 |
| [novedades-comic.md](../../design/screens/novedades-comic.md), sección 6 | Orden, puntito y atrás | 2026-12-29 |
