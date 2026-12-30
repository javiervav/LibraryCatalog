# ADR-072: Una sola lista de obras para autores y temáticas
- Status: Accepted
- Date: 2026-12-30
- Depends on: ADR-004, ADR-008, ADR-022, ADR-066, ADR-067, ADR-069

## Context
La lista de una temática ([explorar.md](../../design/screens/explorar.md), sección 4) se comporta igual que la de
un autor: número de obras, botón de orden, carga por páginas, errores y lista vacía. Solo cambian el título,
la consulta, los órdenes que se ofrecen, el texto de lista vacía y que la tarjeta lleva el autor.

En el código (2026-12-30), el paquete `authorbooks` tiene pantalla, ViewModel, estado, eventos, mutaciones,
reducer y mapper, con dos ficheros de tests. ADR-022 prevé un paquete por pantalla.

## Options considered
### Option A - Convertir la lista de autor en una lista común (recomendada)
`authorbooks` pasa a llamarse `booklist`. El ViewModel recibe de dónde salen las obras: un autor o una temática.
- Pros: un solo sitio para paginación, orden y errores; los tests actuales siguen sirviendo; un arreglo vale para
  las dos; el filtro futuro tendría dónde ir.
- Cons: toca una pantalla que ya funciona; si algún día las dos listas se separan mucho, habrá que dividirla.
- Impact: solo `:presentation`. La lista de un autor no cambia a la vista.

### Option B - Pantalla nueva, copia de la de autor
- Pros: no toca lo que funciona.
- Cons: unas siete piezas y sus tests, casi iguales, que hay que cambiar siempre a la vez.

### Option C - Compartir solo la pantalla, con dos ViewModels
- Pros: cada ViewModel, muy simple.
- Cons: la lógica delicada (páginas, orden, cancelación) está en el ViewModel y quedaría duplicada.

## Recomendación del architect
**Opción A.** Incertidumbre baja: el cambio de nombre va en su propio paso (E1), que no cambia nada a la vista y se
comprueba con los tests que ya existen.

## Decision
**Opción A.** Aceptada por el usuario el 2026-12-30: "acepto ADR-071, ADR-072 y ADR-073", respuesta literal a la
pregunta de la sesión principal, que la transmite.

## Consequences
- ADR-066 a ADR-069 no cambian: las reglas de las obras de un autor son las mismas.
- La lista de un autor sigue ofreciendo solo "Más recientes" y "Más antiguas".
- `ui-models.md` 5i sigue describiendo la lista de autor; 5k dice qué cambia de nombre.
- Sin dependencias nuevas. Pasos E1 y E3 de `ui-models.md`, 7.18.

## Sources
| Fuente | Dato | Fecha |
|--------|------|-------|
| Paquete `presentation/.../authorbooks/`, `common/BookCard.kt` y sus tests | Piezas y comportamiento actuales | 2026-12-30 |
| [explorar.md](../../design/screens/explorar.md), sección 4 | Diferencias entre las dos listas | 2026-12-30 |
