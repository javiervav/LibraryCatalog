# ADR-032: Búsqueda por palabra clave en lugar de solo por título
- Status: Accepted
- Date: 2026-12-09
- Depends on: ADR-001, ADR-005, ADR-030

## Context
La app pide la búsqueda a `opac-search.pl` con `idx=ti` (índice de título), como fija la
spec (`docs/product/spec.md`, líneas 13 y 34) y recoge ADR-001 en su contexto ("Búsqueda
por título limitada a la Biblioteca González Garcés"). ADR-001 decide la fuente
(`opac-search.pl` y `opac-detail.pl`), pero el índice `ti` venía de la spec y se aplicó en
`searchUrl` (`OpacCatalogRemoteDataSource.kt`) y en `contracts.md`, sección 4.

El usuario observa en `feature/search` que la búsqueda "frank miller" da **0 resultados**
en la app y **53** en la web del OPAC. La web usa la búsqueda por **palabra clave**: el
selector "Busca por" de la cabecera tiene como primera opción `<option value="">Palabra
clave</option>` (verificado en las páginas guardadas `search-quijote.html`,
`no-results.html` y `detail-1803751.html`), es decir, envía `idx=` vacío. El título no
contiene "frank miller"; el autor sí. Con `idx=ti` el usuario no encuentra un libro por
su autor, aunque la web sí lo encuentra con la misma búsqueda.

Se decide ahora porque es comportamiento visible que el usuario ha visto en la app y
cambia lo que devuelve la búsqueda del bloque en curso.

Hechos verificados (2026-12-09):
- **Petición de la web (verificada por la sesión principal con `curl`, no por el
  architect):** `opac-search.pl?idx=&q=frank+miller&branch_group_limit=branch%3ABC&offset=0&language=gl-ES`
  devuelve "53 resultados.". El architect no repite la petición: `opac-search.pl` está
  vetado en `robots.txt` (`koha-opac.md`, sección 2).
- **Código de Koha 18.11 (`opac/opac-search.pl`, rama 18.11.x):** la plantilla de la
  respuesta (`opac-results.tt`) **no depende de `idx`**; la eligen `format`, la
  agrupación de resultados y la presencia de `q` o de límites. `idx` se lee con
  `multi_param('idx')` y se pasa sin cambios al constructor de la consulta. La única
  diferencia de salida ligada a `idx` es `ms_{idx}`, que marca la opción elegida en el
  selector de la cabecera; el parser no lo usa.
- **Página guardada con `idx=` vacío:** `data/src/test/resources/no-results.html` ya es
  una búsqueda por palabra clave (su RSS enlaza `opac-search.pl?idx=&q=asdf...`), y el
  parser la trata bien desde el paso 2 de `ui-models.md` 7.1.
- **Página de resultados por palabra clave con filas:** el usuario guardó el 2026-12-07
  `opac-search.pl?q=batman&branch_group_limit=branch:BC` (sin `idx`) para estudiar las
  portadas (`koha-opac.md`, sección 6). Tenía `div.searchresults` con un resultado por
  fila (17 en la muestra). No está en `data/src/test/resources`, así que **no hay
  fixture de resultados por palabra clave con filas**.
- **Parser actual (`SearchResultsParser.kt`, leído 2026-12-09):** usa
  `div.searchresults td.bibliocol`, `a.title`, `span.Z3988`, `a.author`,
  `span.results_summary > span.available`, `#numresults strong` y
  `div.pagination li.active`. Ninguno depende del índice.
- **Redirección con un único resultado (ADR-030):** la decide el total, no el índice;
  se aplica igual con palabra clave.

Supuestos no verificados:
- Que la plantilla de Xercode no cambie la salida según el índice (el código de la
  comunidad no lo hace).
- Cómo interpreta Koha un texto con sintaxis de consulta (por ejemplo `ti:`, `au:` o
  comillas) con `idx=` vacío. Se comporta como en la web, que es lo que se busca.
- Que `HttpUrl.Builder.addQueryParameter("idx", "")` genere `idx=` (con `=`). Lo
  comprueba el test del paso de implementación.

Choque con la spec: la spec excluye de la v1 la "búsqueda por autor, ISBN u otros
campos" (línea 22). La palabra clave busca también en esos campos (por eso encuentra
"frank miller"). No hay selector de campo en la app, pero el alcance cambia: la spec es
del usuario y tiene que actualizarla (ver Consequences).

## Options considered

### Option A - Palabra clave (`idx=` vacío), como la web
`searchUrl` envía `idx=` vacío; el resto de parámetros no cambia (`q`,
`branch_group_limit=branch:BC`, `offset`; `language` lo añade el interceptor, ADR-007).
- Pros:
  - La app da los mismos resultados que la web con el mismo texto (verificado con
    "frank miller").
  - Encuentra por título, autor, materia, ISBN y demás campos indexados sin interfaz
    nueva.
  - Cambio de una línea en `:data`; `:domain` y `:presentation` no cambian.
  - Mismo HTML de respuesta (código de Koha), así que el parser no cambia.
- Contras:
  - Más resultados y menos precisos para un título exacto (por ejemplo, libros sobre un
    autor además de los suyos). El orden sigue siendo el de relevancia del OPAC.
  - Contradice el texto aprobado del diseño ("Buscar por título") y la spec.
- Impacto: ADR-001 (contexto) y la spec quedan desfasados; textos del diseño aprobado al
  designer; `koha-opac.md` y `contracts.md` (sección 4) cambian.

### Option B - Mantener `idx=ti`
- Pros: sin cambios; resultados más precisos por título.
- Contras: búsquedas habituales (por autor) dan 0 resultados aunque la web las encuentre;
  el usuario lo ha visto como un fallo.
- Impacto: ninguno.

### Option C - Título y, si no hay resultados, palabra clave
- Pros: precisión del título cuando hay coincidencias.
- Contras: dos peticiones a una ruta vetada en `robots.txt` cuando falla la primera
  (ADR-001 pide pocas peticiones); lógica y estado nuevos en `:data`; resultados que
  cambian de criterio sin que el usuario lo sepa.
- Impacto: más tests y casos límite en `contracts.md`.

### Option D - No enviar `idx`
- Pros: URL más corta.
- Contras: no verificado; la web envía `idx=` vacío y lo verificado es eso.
- Impacto: igual que A si Koha lo trata igual, sin pruebas que lo confirmen.

Recomendación del architect: **Option A**, con `idx=` vacío exactamente como la web
(no la D, porque no está verificada). Incertidumbre: la precisión de los resultados para
títulos cortos o comunes, que solo se comprueba con el uso, y la plantilla de Xercode,
que solo se descarta del todo con una página guardada de resultados por palabra clave.

## Decision
Se adopta la **Option A**: la búsqueda se pide a `opac-search.pl` con `idx=` vacío
(palabra clave), exactamente como la web del OPAC. No se envía `idx=ti` ni se omite el
parámetro. El resto de la petición no cambia (`q`, `branch_group_limit=branch:BC`,
`offset`; `language` lo añade el interceptor, ADR-007). Sustituye a ADR-001 solo en la
búsqueda por título; el resto de ADR-001 sigue vigente.

Motivo: con el mismo texto la app encuentra lo mismo que la web (verificado con
"frank miller": 0 resultados con `idx=ti`, 53 con `idx=` vacío), con un cambio de una
línea en `:data` y sin cambiar el parser (la plantilla de Koha 18.11 no depende de
`idx`).

Registro (2026-12-09), palabras literales del usuario:
- Elección de la opción: "Opción 1, pásalo al architect", donde la opción 1 era "Pasar a
  búsqueda por palabra clave (`idx=` vacío), como la web".
- Aceptación: "Acepto el ADR-032, pásalo al architect".

## Consequences
Beneficios:
- La app encuentra lo mismo que la web con el mismo texto.
- Sin cambios en `:domain`, `:presentation`, el parser ni las dependencias.

Costes aceptados:
- Resultados más amplios y menos precisos para búsquedas de un título exacto.
- La spec y los textos del diseño aprobado quedan desfasados hasta que se actualicen.

Hecho al aceptarse (2026-12-09):
- ADR-001 pasa a "Accepted (búsqueda solo por título sustituida por ADR-032)" en su
  línea de estado y en `README.md`. Es la única edición de ADR-001.
- `conventions.md` gana la regla de datos "La búsqueda se pide con `idx=` vacío (palabra
  clave), como la web; no se envía `idx=ti` ni se omite `idx`".
- `contracts.md` (sección 4) y `ui-models.md` (7.1, paso 10) dejan de marcar el cambio
  como pendiente.

Seguimientos:
- **Usuario (spec, `docs/product/spec.md`):** línea 13 ("Búsqueda por título."), línea 22
  ("búsqueda por autor, ISBN u otros campos" en lo excluido: ya no es cierto con palabra
  clave, salvo que se entienda como "selector de campo"), línea 34 ("Búsqueda por título:
  opac-search.pl (idx=ti, ...)") y, opcional, línea 39 ("Un usuario busca un título...").
- **Designer:** textos del diseño aprobado que dicen "título" (`docs/design/screens/busqueda-y-resultados.md`,
  líneas 9, 23, 49, 56, 93, 101 y 104; mockup `busqueda-y-resultados.html`, líneas 98,
  103 y 205). En código son `search_field_placeholder`, `search_initial_text` y
  `search_empty_text` de `presentation/src/main/res/values/strings.xml`. Cambiarlos es
  comportamiento visible: los decide el designer y los aprueba el usuario; el developer
  los cambia en un paso aparte, después de esa aprobación.
- **Usuario (fixture):** guardar desde el navegador una página de resultados por palabra
  clave con filas (por ejemplo, `opac-search.pl?idx=&q=frank+miller&branch_group_limit=branch:BC`)
  para el test del parser del paso 10 (`ui-models.md`, 7.1).
- **Developer:** `ui-models.md`, 7.1, paso 10 (desbloqueado; requiere la página guardada
  por el usuario).

## Sources
| Fuente | Dato | Fecha de consulta |
|--------|------|-------------------|
| https://git.koha-community.org/Koha-community/Koha/raw/branch/18.11.x/opac/opac-search.pl | La plantilla (`opac-results.tt`) no depende de `idx`; `idx` se lee con `multi_param` y pasa sin cambios al constructor de la consulta; `ms_{idx}` solo marca el selector de la cabecera | 2026-12-09 |
| Petición `opac-search.pl?idx=&q=frank+miller&branch_group_limit=branch%3ABC&offset=0&language=gl-ES` (hecha por la sesión principal con `curl`, no por el architect) | "53 resultados."; la app, con `idx=ti`, da 0 | 2026-12-09 |
| `data/src/test/resources/search-quijote.html`, `no-results.html`, `detail-1803751.html` (guardadas por el usuario) | Selector "Busca por" con `<option value="">Palabra clave</option>` como primera opción; `no-results.html` es una búsqueda con `idx=` vacío | 2026-12-09 |
| `data/src/main/kotlin/.../datasource/remote/SearchResultsParser.kt` y `OpacCatalogRemoteDataSource.kt` (repositorio) | Selectores del parser, independientes del índice; `searchUrl` añade `idx=ti` | 2026-12-09 |
| `docs/architecture/koha-opac.md`, sección 6 | Página guardada por el usuario el 2026-12-07 con `q=batman` sin `idx`, con `div.searchresults` por resultado | 2026-12-09 |
