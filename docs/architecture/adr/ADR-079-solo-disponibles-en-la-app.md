# ADR-079: "Solo disponibles" en la app, con peticiones seguidas
- Status: Accepted
- Date: 2027-01-01
- Depends on: ADR-001, ADR-007, ADR-014, ADR-072, ADR-078

## Context
"Solo disponibles" no puede pedirse al catálogo: su límite (`available`) descarta obras que sí están disponibles en la
González Garcés (comprobado por el usuario). La lista sí dice si cada obra lo está.

El usuario eligió ocultar las no disponibles "cargando al bajar". Como las ocultas no ocupan sitio, la app puede pedir
varias páginas seguidas sin que nadie toque nada. ADR-007 parte de que "una acción del usuario equivale a una petición
útil", y el `robots.txt` del catálogo veta la búsqueda a los robots (ADR-001). El diseño pide que, si hace falta un tope,
lo decida el usuario.

En el peor caso, una lista sin nada disponible se pediría entera: "Aventuras" infantil son 99 páginas. No se ha medido qué
parte de una lista suele estar disponible.

## Options considered
### Option A - Seguidas hasta llenar la pantalla, sin tope (recomendada)
Lo que dice el diseño aprobado.
- Pros: no cambia el diseño; se detiene sola cuando hay obras para llenar la pantalla; reutiliza la detección de final de
  lista que ya existe.
- Cons: con muy pocas disponibles, muchas peticiones por un solo toque, con riesgo de que el catálogo bloquee a la app.

### Option B - Con tope: cinco páginas seguidas y un botón para seguir
- Pros: nunca más de 100 obras revisadas por toque.
- Cons: cambia el diseño aprobado (estado y texto nuevos) por un caso que se espera raro.

### Option C - Páginas más grandes (`count`)
- Pros: menos peticiones.
- Cons: sin probar en la página de resultados; respuestas más pesadas.

## Recomendación del architect
**Opción A**, con estas reglas. Si en el uso aparecen cadenas largas o bloqueos, se pasa a B con un ADR nuevo.

1. **De una en una:** la siguiente se pide cuando llega la anterior. Nunca en paralelo.
2. **La pantalla manda:** solo se pide si el final de las obras **visibles** está cerca (ADR-014). Con la ficha encima, otra
   pestaña o la app en segundo plano, no se piden más.
3. **Se para** al llenar la pantalla, al terminar la lista, al fallar una página (sin reintento automático), al quitar el filtro,
   al cambiar el orden y al salir.
4. **Activar o quitar "Solo disponibles"** no vuelve a pedir lo cargado. La app guarda todas las obras y oculta al mostrar.

Incertidumbre: media, por la disponibilidad sin medir. Se comprueba en el móvil.

## Decision
**Opción A**, con las reglas de la sección anterior. Aceptada por el usuario el 2027-01-01. Palabras literales, transmitidas por la
sesión principal: "acepto ADR-078, ADR-079 y ADR-080".

## Consequences
Con la opción A:
- Sustituye en parte a ADR-007: con "Solo disponibles", una acción puede causar varias peticiones. El resto de sus reglas no
  cambia.
- La disponibilidad es la del momento de cargar cada página.
- Solo `:presentation`. `ui-models.md`, 5m.

## Sources
| Fuente | Dato | Fecha |
|--------|------|-------|
| Pruebas del usuario, comunicadas por la sesión principal | `limit=available` descarta obras disponibles en la González Garcés | 2027-01-01 |
| `HistoricoTodos.html` y `HistoricoDisponibles.html`, guardadas por el usuario | 320 obras; 231 con `available`, que se aplica como `onloan:0` | 2027-01-01 |
| `Infantil-aventuras.html`, ídem | 1963 obras (99 páginas de 20) | 2027-01-01 |
| `LoadMoreEffect.kt` y `BookListUIState.kt` (repositorio) | El final se comprueba de nuevo tras cada página, aunque no añada obras | 2027-01-01 |
