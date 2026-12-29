# ADR-067: Navegación encadenada entre fichas y listas de autor
- Status: Accepted (campo `sourceBookId` de `AuthorBooks` retirado por ADR-068)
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
### Option A - Claves con sus datos; las repetidas comparten estado
Destino `AuthorBooks(authorId, authorName, sourceBookId)`. Si se vuelve a una ficha o lista que ya está
en la pila, se muestra tal como quedó.
- Pros: sin código extra; no se repite la petición; `Detail` no cambia.
- Cons: la ficha repetida aparece en la posición en la que se dejó, no arriba.
- Impact: solo una clave nueva.

### Option B - Identificador de visita en cada clave
Cada entrada es única, aunque muestre la misma obra.
- Pros: cada visita empieza de cero y arriba; no depende de cómo trate la librería las claves repetidas.
- Cons: repite la petición de una ficha ya cargada; cambia la clave `Detail` y quien la crea.
- Impact: más peticiones al catálogo, siempre por una acción del usuario (ADR-001).

### Option C - Volver a la ficha que ya está en la pila
- Pros: la pila no crece.
- Cons: borra pasos del camino; atrás deja de deshacerlo paso a paso, y no cumple el diseño.

## Decision
**Opción B.** El architect recomendó la A. Se explicó al usuario la diferencia: mostrar la ficha como se
dejó, o cargarla de cero y que aparezca arriba, a costa de pedirla otra vez. Palabras del usuario,
transmitidas literalmente por la sesión principal (2026-12-29): **"Quiero que se cargue de cero"**.

1. **Claves:** `Detail(bookId, visitId)` y `AuthorBooks(authorId, authorName, sourceBookId, visitId)`.
   `visitId` es un UUID en texto que `AppNavigation` crea al abrir. Solo hace única la entrada: ni la
   pantalla ni el ViewModel lo reciben.
2. **Abrir siempre es de cero:** entrada nueva, ViewModel nuevo, petición nueva y contenido desde arriba,
   esté o no la misma ficha en la pila. Vale igual para una lista de autor repetida.
3. **Atrás no es abrir:** quita la entrada de arriba, con su estado y su petición en curso, y muestra la
   anterior como se dejó, sin pedirla otra vez. Las dos visitas a una misma ficha son independientes.
4. **Doble toque:** no se abre una ficha si lo de arriba ya es una ficha, ni una lista si ya es una lista.
   Fichas y listas siempre se alternan, así que no impide ningún camino, y evita una petición doble.
5. **Cierre del proceso:** se restaura el camino con los mismos `visitId`, así que las entradas siguen
   siendo distintas. Cada una se vuelve a pedir al mostrarse (ADR-025).

El nombre del autor viaja en la clave, ya en la forma "Nombre Apellido", porque el título se ve mientras
la lista carga. `sourceBookId` identifica la obra que no se muestra.

Los puntos 4 y 5 y la forma del identificador son detalles del architect que se derivan de la opción B.

## Consequences
- Volver a abrir una ficha del camino cuesta una petición más.
- La lista se apila en la pestaña desde la que se abrió la ficha, sin barra inferior. ADR-036 no cambia.
- `Detail` gana un campo. La regla de ADR-015 (claves con tipos simples) se mantiene; su `Detail(bookId)`
  era un ejemplo.
- La pila puede crecer sin límite; cada entrada conserva su contenido en memoria. Se acepta: son listas
  de texto y las portadas tienen su propia caché.
- El favorito se ve igual en todas las visitas a una ficha: sale de la base de datos (ADR-035).
- `navigation.md`, sección 6d, es la referencia. Se comprueba en el dispositivo (`ui-models.md`, 7.16).

## Sources
| Fuente | Dato | Fecha |
|--------|------|-------|
| https://raw.githubusercontent.com/androidx/androidx/androidx-main/navigation3/navigation3-runtime/src/commonMain/kotlin/androidx/navigation3/runtime/DecoratedNavEntries.kt | `onPop` no se llama si la clave sigue en la pila | 2026-12-29 |
| https://raw.githubusercontent.com/androidx/androidx/androidx-main/navigation3/navigation3-runtime/src/commonMain/kotlin/androidx/navigation3/runtime/EntryProvider.kt | El identificador de la entrada es, por defecto, el `toString()` de la clave: un campo más en la `data class` basta para separarlas. Rama principal, no fijada a 1.2.2 | 2026-12-29 |
| Hilos del Slack de Kotlin sobre Navigation 3 (comunidad, vistos solo en el resumen del buscador) | Dos entradas con la misma clave comparten estado; añadir un identificador único las separa | 2026-12-29 |
| `AppNavigation.kt`, `AppNavKey.kt`, `TabNavigation.kt` | Una pila por pestaña; `openDetail` añade a la pila activa y es el único sitio que crea `Detail`; `backAction` quita una entrada si hay más de una | 2026-12-29 |
