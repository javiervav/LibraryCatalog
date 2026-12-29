# ADR-068: La lista de un autor incluye la obra de la que se viene
- Status: Accepted
- Date: 2026-12-29
- Depends on: ADR-001, ADR-030, ADR-066, ADR-067

## Context
[ADR-066](ADR-066-obras-de-un-autor.md) quita de la lista la obra desde la que se abre y descuenta una del
número anunciado. Tras probarlo, el usuario pide (transmitido literalmente por la sesión principal,
2026-12-29): **"Quiero cambiar una cosa: Que cuando hago click sobre ver las obras de algún autor, que
aparezcan todas, incluída la actual."**

Que la obra aparezca ya lo ha pedido el usuario. Queda por decidir qué pasa cuando es la **única** del autor
en la biblioteca: Koha no devuelve una lista, sino una redirección a su ficha (ADR-030), y esa respuesta no
trae los datos de la tarjeta. Hoy no se pide la ficha y la lista sale vacía. El usuario prefiere pocas
peticiones y también la simplicidad, y aquí las dos cosas chocan.

Con dos obras o más, la obra de origen ya viene en la página: mostrarla no cuesta ninguna petición.

## Options considered
### Option A - Tratarla como cualquier búsqueda con un único resultado (recomendada)
Se sigue la redirección como en ADR-030: se pide la ficha y se muestra una tarjeta.
- Pros: quita código en lugar de añadirlo; ninguna pieza necesita saber de qué obra se viene; la tarjeta
  sale con datos recién pedidos y con las mismas reglas que en la búsqueda.
- Cons: dos peticiones en lugar de una, solo con autores de una única obra. La segunda repite la ficha que
  se acaba de ver.
- Impact: `sourceBookId` y `excluded` desaparecen de la clave, del ViewModel y de los contratos.

### Option B - Pasar a la lista los datos de la ficha
La ficha envía título, año, disponibilidad y portada, y la lista crea la tarjeta con ellos.
- Pros: una sola petición.
- Cons: la clave de navegación lleva casi toda la obra (ADR-015 pide claves con datos simples) o hace falta
  otro modo de compartirla; un camino especial para un solo caso, con sus tests; los datos pueden ser
  antiguos si Android restaura la pantalla.
- Impact: amplía la clave y los contratos; `sourceBookId` se mantiene.

### Option C - Guardar en memoria la última ficha pedida
`:data` recuerda la última ficha y la usa si la redirección apunta a ella.
- Pros: una sola petición; `:presentation` no sabe de qué obra se viene.
- Cons: añade una caché, con la duda de cuánto dura un dato que cambia (la disponibilidad); si Android cierra
  la app, se pide igualmente.
- Impact: estado nuevo en `:data`, que hoy no guarda respuestas del catálogo en memoria.

## Decision
**Opción A**, la recomendada por el architect. Pregunta: "¿Aceptas ADR-068?". Respuesta del usuario,
transmitida literalmente por la sesión principal (2026-12-29): **"acepto ADR-068 y las recomendadas"**.

Sustituye en parte a:
- **ADR-066:** los puntos 2 (quitar la obra) y 3 (una sola petición sin más obras), y el "menos uno" del
  punto 4. El resto sigue: número de autor, orden, repetidas, final marcado por la paginación, y número
  real al llegar al final.
- **ADR-067:** solo el campo `sourceBookId` de la clave `AuthorBooks`. `visitId` y la apertura de cero no
  cambian.

## Consequences
- Autor con una sola obra: dos peticiones y una lista con "1 obra". Con más obras, el mismo número de
  peticiones que hoy.
- El número incluye la obra de origen. Mientras quedan páginas es el que anuncia la web, sin ajustar.
- La lista sigue limitada a la biblioteca: si la obra de origen no tiene ejemplares en ella, no aparece.
  Por eso la lista todavía puede quedar vacía, aunque será raro.
- Tocar en la lista la obra de la que se viene abre su ficha de cero, con una petición más (ADR-067). No se
  marca de ningún modo.
- El texto de la lista vacía, "No hay otras obras de…", deja de ser exacto. Es una decisión de diseño, no de
  este ADR: el usuario aprobó en la misma respuesta "No hay obras de {nombre} en la biblioteca".
- Cambia código ya hecho en W2, W4 y W6: paso W7 de `ui-models.md`, 7.16. Sin dependencias nuevas.

## Sources
| Fuente | Dato | Fecha |
|--------|------|-------|
| [ADR-030](ADR-030-busqueda-con-un-unico-resultado.md) | Con un único resultado, Koha redirige a la ficha; la redirección solo lleva el identificador. No consultado de nuevo | 2026-12-29 |
| `OpacCatalogRemoteDataSource.kt`, `DefaultCatalogRepository.kt` | Dónde se quita la obra de origen y se evita la segunda petición; sin `excluded`, el camino es el mismo que el de `search` | 2026-12-29 |
| `AppNavKey.kt`, `AppNavigation.kt`, `AuthorBooksViewModel.kt` | `sourceBookId` solo se usa para excluir la obra | 2026-12-29 |
