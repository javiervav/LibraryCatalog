# ADR-067: Navegación encadenada entre fichas y listas de autor
- Status: Proposed
- Date: 2026-12-29
- Depends on: ADR-015, ADR-025, ADR-036, ADR-066

## Context
El diseño permite ir de una ficha a la lista de un autor, de ahí a otra ficha, y así sin límite; atrás
deshace el camino paso a paso. Hasta ahora una pila tenía como mucho una ficha, y `navigation.md` (6.3)
da por hecho que no hay dos fichas con la misma clave a la vez. Con las cadenas, una misma ficha puede
aparecer dos veces en la pila: ficha 1, lista, ficha 2, lista, ficha 1.

Navigation 3 identifica cada entrada por su clave convertida en texto. Dos entradas con la misma clave
comparten ViewModel y posición de la lista.

Verificado (2026-12-29, código de `androidx-main`, no fijado a la versión 1.2.2 del proyecto): al quitar
una entrada, su estado solo se borra si la misma clave ya no está en ningún otro sitio de la pila.

## Options considered
### Option A - Claves con sus datos; las repetidas comparten estado (recomendada)
Destino `AuthorBooks(authorId, authorName, sourceBookId)`. Si se vuelve a una ficha o lista que ya está
en la pila, se muestra tal como quedó.
- Pros: sin código extra; no se repite la petición, como prefiere el usuario; ADR-036 no cambia.
- Cons: la ficha repetida aparece en la posición en la que se dejó, no arriba.
- Impact: solo una clave nueva.

### Option B - Número de visita en cada clave
Cada entrada es única.
- Pros: cada visita empieza de cero.
- Cons: repite la petición de una ficha ya cargada; cambia la clave `Detail` y quien la crea.
- Impact: más peticiones al catálogo.

### Option C - Volver a la ficha que ya está en la pila
- Pros: la pila no crece.
- Cons: borra pasos del camino; atrás deja de deshacerlo paso a paso, y no cumple el diseño.

## Recomendación del architect
**Opción A.** El nombre del autor viaja en la clave, ya en la forma "Nombre Apellido", porque el título se
ve mientras la lista carga. `sourceBookId` identifica la obra que no se muestra.

Incertidumbre: no se ha probado una clave repetida en la versión del proyecto. Se comprueba en el
dispositivo (`ui-models.md`, 7.16). Si falla, se propone la opción B en un ADR nuevo.

## Decision
Pendiente del usuario.

## Consequences
- La lista se apila en la pestaña desde la que se abrió la ficha, sin barra inferior. ADR-036 no cambia.
- La pila puede crecer sin límite; cada entrada conserva su contenido en memoria. Se acepta: son listas
  de texto y las portadas tienen su propia caché.
- Tras cerrar Android la app en segundo plano, se restaura el camino. Cada pantalla se vuelve a cargar
  solo al mostrarse (ADR-025).
- Al aceptar: `navigation.md`, sección 6d, pasa a vigente.

## Sources
| Fuente | Dato | Fecha |
|--------|------|-------|
| https://raw.githubusercontent.com/androidx/androidx/androidx-main/navigation3/navigation3-runtime/src/commonMain/kotlin/androidx/navigation3/runtime/DecoratedNavEntries.kt | `onPop` no se llama si la clave sigue en la pila | 2026-12-29 |
| Hilos del Slack de Kotlin sobre Navigation 3 (comunidad, vistos solo en el resumen del buscador) | Dos entradas con la misma clave comparten estado; añadir un identificador único las separa | 2026-12-29 |
| `AppNavigation.kt`, `AppNavKey.kt`, `TabNavigation.kt` | Una pila por pestaña; `openDetail` añade a la pila activa; `backAction` quita una entrada si hay más de una | 2026-12-29 |
