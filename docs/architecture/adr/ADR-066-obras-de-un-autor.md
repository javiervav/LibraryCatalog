# ADR-066: De dónde salen las obras de un autor
- Status: Accepted (puntos 2 y 3, y el "menos uno" del punto 4, sustituidos por ADR-068: la obra de origen se incluye; punto 5, orden, sustituido por ADR-069)
- Date: 2026-12-29
- Depends on: ADR-001, ADR-007, ADR-011, ADR-014, ADR-030, ADR-032

## Context
El diseño [mas-de-este-autor.md](../../design/screens/mas-de-este-autor.md) (Approved) añade a la ficha una
fila por autor que abre la lista de sus obras en la Biblioteca González Garcés, sin la obra de la que se
viene y con el número real de obras. El usuario quiere pocas peticiones: nada se comprueba antes de
tocar la fila. Hay que decidir cómo se identifica a un autor y cómo se piden sus obras.

Hechos verificados (2026-12-29):
- En las dos fichas guardadas, cada autor de `h5.author` enlaza con `opac-search.pl?q=an:{id}`, donde `id`
  es su número en el fichero de autoridades. Los traductores también están, y su papel va dentro del
  enlace, en `span.relatorcode` ("[tradutor]").
- En el código de Koha 18.11, el enlace lleva `an:` solo si el registro tiene ese número y el catálogo
  tiene activada la opción correspondiente; si no, lleva `au:` con el nombre como texto.
- La consulta `an:109788` funciona desde la app con el límite de la biblioteca (prueba del usuario).
- La página guardada de esa consulta tiene la misma estructura que la búsqueda. Anuncia 16 resultados,
  trae 13 filas y no tiene paginación.
- Las materias de la ficha usan el mismo prefijo `an:` (por ejemplo, `an:400382`, "Novela de aventuras").

Sin verificar:
- Qué autores no tienen número, y por qué faltan 3 filas de las 16 anunciadas.
- Que la lista pueda incluir obras **sobre** el autor. Es una deducción del último hecho: autores y
  materias comparten el prefijo.

## Options considered
### Option A - Número de autor (`an:`) con una operación propia (recomendada)
La ficha lee el número de cada autor. Una operación nueva del repositorio pide sus obras con la misma
URL de búsqueda (`idx=` vacío, `q=an:{id}`) y el mismo parser.
- Pros: distingue a dos autores con el mismo nombre; es lo que hace la web; la sintaxis de Koha no sale
  de `:data`; la obra de origen se quita en un solo sitio.
- Cons: un autor sin número no tiene fila; amplía los contratos públicos.
- Impact: `BookDetailModel` y `CatalogRepository` ganan un miembro cada uno.

### Option B - Reutilizar `searchBooks` con el texto "an:{id}"
- Pros: sin operación nueva en el repositorio.
- Cons: la sintaxis de Koha llega a `:presentation`; quitar la obra de origen y ajustar el número
  quedaría en la pantalla; un autor sin más obras costaría dos peticiones en lugar de una.
- Impact: contradice el reparto de capas de ADR-003.

### Option C - Buscar por el nombre
- Pros: sirve para cualquier autor, tenga número o no.
- Cons: mezcla autores con el mismo nombre y depende de cómo esté escrito.
- Impact: resultados distintos de los de la web.

## Decision
**Opción A**, la recomendada por el architect. Pregunta: "¿Aceptas ADR-066?". Respuesta del usuario,
transmitida literalmente por la sesión principal (2026-12-29): **"acepto ADR-066"**. Puntos:
1. **Autor sin número:** no tiene fila. No se recurre a la opción C.
2. **Obra de origen:** se quita en `:data`, en todas las páginas.
3. **Autor sin más obras:** cuando hay un único resultado, Koha redirige a su ficha (ADR-030). Si es la
   obra de origen, no se pide esa ficha: la lista está vacía con **una** sola petición. Si es otra obra,
   se sigue ADR-030.
4. **Número de obras:** mientras quedan páginas, el anunciado menos uno; al llegar al final, las obras de
   la lista. El fin de la lista lo marca la paginación de la página, nunca el total.
5. **Orden:** el de la web (relevancia). No se envía `sort_by`.
6. **Obras repetidas entre páginas:** se descartan al añadir la página.

Incertidumbre: con una obra de origen sin ejemplares en la biblioteca, el número provisional se queda una
unidad corto; se corrige al llegar al final.

## Consequences
- Ninguna petición nueva al abrir la ficha: los números de autor ya vienen en esa página. Una petición al
  tocar una fila y una por cada página siguiente.
- Amplía ADR-030 en el punto 3 para esta consulta; la búsqueda normal no cambia. ADR-001 se cumple: cada
  petición responde a una acción del usuario.
- La lista puede contener alguna obra sobre el autor, como en la web.
- Sin dependencias ni versiones nuevas.
- `contracts.md` 3f y 4e, y las filas de `conventions.md`, son vigentes desde el 2026-12-29.

## Sources
| Fuente | Dato | Fecha |
|--------|------|-------|
| `data/src/test/resources/detail-1803751.html` y `detail-9788415628071.html` | Enlaces `an:` de autores y materias; `span.relatorcode` | 2026-12-29 |
| Página de resultados de `an:109788` guardada por el usuario, sin sesión | 16 anunciados, 13 filas, sin paginación, misma estructura; orden `relevance_dsc` | 2026-12-29 |
| Prueba del usuario en la app, comunicada por la sesión principal | `an:109788` con el límite de la biblioteca devuelve sus obras | 2026-12-29 |
| https://git.koha-community.org/Koha-community/Koha/raw/branch/18.11.x/koha-tmpl/opac-tmpl/bootstrap/en/xslt/MARC21slim2OPACDetail.xsl | Cuándo el enlace usa `an:` o `au:`; el papel va dentro del enlace. Es el código de la comunidad: la plantilla de la Rede puede diferir | 2026-12-29 |
| [ADR-030](ADR-030-busqueda-con-un-unico-resultado.md) | Redirección con un único resultado, no consultada de nuevo | 2026-12-29 |
