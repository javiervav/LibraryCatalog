# ADR-030: Búsqueda con un único resultado
- Status: Accepted
- Date: 2026-12-09
- Depends on: ADR-001, ADR-005, ADR-007, ADR-011, ADR-022

## Context
En `feature/search` (bloque de búsqueda y resultados, ui-models.md 7.1), el usuario
observa que una búsqueda con **un único resultado** falla. Koha no devuelve la página de
resultados, sino una redirección a `opac-detail.pl`. El `OkHttpClient` único de `:data`
(ADR-005, ADR-008) sigue las redirecciones (`followRedirects = true`, valor por defecto de
OkHttp que ADR-007 registró como hecho verificado, no como decisión). La fuente recibe la
ficha, y `parseSearchResults` lanza `SourceException`, que llega al usuario como
`CatalogError.Source` ("fallo del servicio"). El usuario lo ha visto en la app.

Requisito del usuario: **la búsqueda siempre muestra una lista, aunque tenga un solo
elemento**. Es comportamiento visible y hay que decidirlo ahora, porque bloquea el cierre
del bloque de búsqueda.

Hechos verificados (2026-12-09):
- **Código de Koha 18.11 (`opac/opac-search.pl`, rama 18.11.x):** si el total es 1 y
  `format` no es `rss`, `opensearchdescription` ni `atom`, el script redirige a
  `/cgi-bin/koha/opac-detail.pl?biblionumber={id}` (o a las vistas ISBD/MARC según la
  preferencia `BiblioDefaultView`) y termina. Ni `offset`, ni `count`, ni otro parámetro
  lo evita en HTML.
- **Salida RSS (`opac-opensearch.tt`, rama 18.11.x):** `format=rss2` no redirige y da
  título, enlace, ISBN, total y paginación, pero **no la disponibilidad** por biblioteca.
  No sirve para la lista (spec: disponible / no disponible en la González Garcés).
- **URL de la redirección:** lleva solo `biblionumber`, sin `language`.
- **OkHttp (documentación de interceptores):** los interceptores de aplicación se
  ejecutan **una vez** por llamada y no ven las redirecciones. La URL final está en
  `response.request.url`. Consecuencia: con `followRedirects = true`, la petición
  redirigida sale **sin `language=es-ES`** (`LanguageInterceptor` es de aplicación,
  `DataModule`, leído 2026-12-09) y la ficha llega en gallego. Eso no cumple ADR-007,
  punto 1 ("en cada petición").
- **`opac/opac-detail.pl` (rama 18.11.x):** redirige a `/cgi-bin/koha/errors/404.pl` si
  el registro no existe o tiene todos los ejemplares ocultos, y a `opac-blocked.pl` o
  `errors/404.pl` si el registro está suprimido.
- **robots.txt (koha-opac.md, sección 2):** `opac-detail.pl` no está vetado.
- **Página real de ficha** ya guardada en `data/src/test/resources/detail-1803751.html`.
  `parseBookDetail` aún no existe: es el paso 2 de ui-models.md 7.2.

Supuestos (no verificados):
- Que la plantilla de Xercode no haya modificado `opac-search.pl`. El comportamiento
  observado por el usuario coincide con el código de la comunidad.
- Que "Dispoñible(s) para préstamo" en la lista equivale a que algún ejemplar de la
  González Garcés esté en `InStock` (o `span.item-status.available`) en la ficha. La
  equivalencia exacta no se ha comprobado con ejemplares "no prestables".
- Que el OPAC no haga hoy otras redirecciones en las rutas que usa la app. La URL base ya
  es `https`.

## Options considered

### Option C - Parámetro de Koha que fuerce la lista
- No existe en Koha 18.11 para la salida HTML (código citado en el contexto). Los formatos
  que no redirigen (RSS, Atom) no dan la disponibilidad.
- **Descartada por inviable.**

### Option B1 - Seguir la redirección y aceptar la ficha en gallego
Se mantiene `followRedirects = true`. La fuente detecta la ficha porque
`response.request.url` apunta a `opac-detail.pl`, saca el `biblionumber` de esa URL y la
convierte en un resultado.
- Pros: es la opción con menos código.
- Contras: esa petición incumple ADR-007, punto 1 (idioma), y haría falta sustituirlo en
  parte. El parser de ficha recibiría la página en un idioma distinto según el camino
  (gallego desde la búsqueda, castellano desde la ficha). Solo se usarían datos que no
  dependen del idioma (título, autores, COinS, `schema.org`), pero eso es un supuesto.
- Impacto: un ADR que sustituya el punto 1 de ADR-007 para este caso.

### Option B2 - No seguir redirecciones y tratar a mano la de un único resultado
`followRedirects(false)` en el `OkHttpClient` único. Si la búsqueda responde 3xx con
`Location` hacia `opac-detail.pl` y un `biblionumber`, la fuente hace la petición normal
de ficha para ese `biblionumber`, con `language` añadido por el interceptor. Después la
convierte en una página de resultados de un elemento.
- Pros: cumple ADR-007 tal cual. La lista y la ficha leen la misma página, en el mismo
  idioma y con el mismo parser. Son 2 peticiones, igual que el navegador, y ninguna nueva
  a la ruta vetada.
- Contras: cambia el comportamiento de todo el cliente. Cualquier otra redirección pasa a
  ser `CatalogError.Source`. Para la ficha no cambia nada visible, porque un registro
  inexistente o suprimido ya era `Source` (contracts.md, caso límite "Ficha que no
  existe"). Además, el parser de ficha se adelanta al bloque de búsqueda.
- Impacto: ADR-007 no se edita ni se sustituye, porque `followRedirects` no era una
  decisión suya. contracts.md (solo la parte interna de `:data`), koha-opac.md,
  ui-models.md 7.1/7.2, modules.md y conventions.md.

### Option B3 - `LanguageInterceptor` como interceptor de red
El parámetro también se añade a la petición redirigida.
- Pros: no hay que tratar la redirección a mano.
- Contras: los interceptores de red siguen reglas propias de OkHttp (por ejemplo, no
  pueden cambiar de servidor) y se ejecutan en cada reintento y redirección. Es menos
  obvio para quien revisa el código, y el architect no lo ha comprobado más a fondo. La
  fuente tendría que detectar igualmente la ficha por la URL final.
- Impacto: cambia cómo está implementado ADR-007 (B6).

### Estado del debate
- 2026-12-09: el usuario pide evaluar (C) un parámetro de Koha para forzar la lista y,
  si no existe, (B) convertir la ficha en un resultado. El architect verifica en el
  código de Koha 18.11 que (C) no existe en HTML y que el RSS no da la disponibilidad.
  También detecta que, al seguir la redirección, se pierde `language=es-ES`. Presenta
  B1, B2 y B3 y recomienda B2. El usuario elige **B2** y pide redactar el ADR como
  Proposed.
- 2026-12-09: el usuario acepta el ADR ("Sí, márcalo como Accepted").

## Decision
Se adopta la **Option B2**: el `OkHttpClient` no sigue redirecciones. La fuente remota
trata a mano la redirección de una búsqueda con un único resultado a `opac-detail.pl`:
pide esa ficha por el camino normal (con `language=es-ES`) y la convierte en una página
de resultados de un elemento. Cualquier otra redirección es un error de la fuente.

Motivo:
- Cumple el requisito del usuario: la búsqueda siempre muestra una lista.
- Mantiene ADR-007 intacto: cada petición lleva `language=es-ES`.
- La lista y la ficha leen la misma página, en el mismo idioma, con el mismo parser y la
  misma regla de disponibilidad.
- Mismo número de peticiones que el navegador y ninguna nueva a la ruta vetada.

Aprobado por el usuario el 2026-12-09.

## Consequences

- **Cliente HTTP** (`@Module` de `:data`, ADR-008): `followRedirects(false)`. El resto
  de la configuración de ADR-007 y ADR-023 no cambia.
- **Fuente remota, `search`:**
  - Respuesta 2xx: como hasta ahora (`parseSearchResults`).
  - Respuesta 3xx con `Location` que, resuelta contra la URL pedida
    (`response.request.url.resolve(...)`), tiene la ruta `/cgi-bin/koha/opac-detail.pl`
    y un `biblionumber` no vacío: se pide la ficha de ese `biblionumber` por el mismo
    camino que `getBookDetail`. Esa ficha se convierte en
    `SearchPageDto(results = listOf(...), hasNextPage = false, totalCount = 1)`.
  - Cualquier otra respuesta no 2xx (incluidas otras redirecciones o un `Location`
    ausente o ilegible): `SourceException`.
  - El `biblionumber` del resultado es el de `Location`, no uno leído del HTML.
  - Se trata en cualquier `offset`. En la práctica solo ocurre en la página 0, porque con
    un total de 1 no hay más páginas.
- **Fuente remota, `getBookDetail`:** cualquier 3xx es `SourceException`, como el resto
  de respuestas no 2xx. Mismo resultado visible que antes para un registro inexistente o
  suprimido.
- **Lógica compartida con la ficha** (todo `internal` en `:data`):
  - `parseBookDetail(html): BookDetailDto`: un único parser para la ficha y para este
    caso. No hay parser parcial.
  - Conversión nueva DTO → DTO en `data.model`:
    `BookDetailDto.toSearchResultDto(): SearchResultDto` (`biblionumber`, `title`,
    `authors`, `rawDate`, y `availableAtTargetLibrary` = algún ejemplar de la biblioteca
    objetivo está disponible).
  - La pertenencia a la biblioteca objetivo y la regla "ejemplar disponible" viven
    **una sola vez**. Las usan `BookDetailDto.toModel()` (filtro), `ItemDto.toModel()`
    (`CopyStatusModel.Available`) y `toSearchResultDto()`. Así la lista y la ficha no
    pueden discrepar. El nombre de la biblioteca objetivo (hoy `TARGET_LIBRARY_NAME`,
    privado en `SearchResultsParser.kt`) pasa a una constante `internal` compartida.
  - Desde `SearchPageDto`, el camino `toModel()` → `SearchPageModel` no cambia.
- **Contratos públicos de `:domain`:** sin cambios. `searchBooks` devuelve
  `Success(SearchPageModel(books = [1 libro], hasMore = false, totalCount = 1))`.
- **Visible para el usuario:** una lista de un elemento con el total "1 resultado", como
  en el diseño aprobado (screens/busqueda-y-resultados.md). El diseño no cambia.
- **Errores (ADR-011):** sin tipos nuevos. Si falla la petición de la ficha: una
  `IOException` da `Network` y una `SourceException` da `Source`, igual que en cualquier
  búsqueda.
- **Orden de implementación:** el parser de ficha (hoy ui-models.md 7.2, paso 2) pasa a
  un paso nuevo de 7.1, junto con `BookDetailDto`, `ItemDto` y la regla de
  disponibilidad compartida. El paso 2 de 7.2 queda vacío o se reduce a lo que la ficha
  necesite además. La página real necesaria ya está guardada.
- **Riesgos aceptados:**
  - Si el OPAC introduce otra redirección (por ejemplo, un cambio de dominio), la app
    mostrará "fallo del servicio" hasta que se revise.
  - La equivalencia de disponibilidad entre lista y ficha es un supuesto. Si en uso real
    no coincide, se revisará.
- **Documentos que se actualizarán al aceptar:**
  - `contracts.md`: sección 4, documentación de `CatalogRemoteDataSource.search` y
    `getBookDetail`, conversión `toSearchResultDto()`, regla de disponibilidad
    compartida; sección 5, filas "búsqueda con un único resultado" y "redirección no
    esperada"; registro del debate.
  - `koha-opac.md`: sección 4, subsección "Búsqueda con un único resultado"; sección 5,
    redirecciones de `opac-detail.pl`; fuentes.
  - `ui-models.md`: sección 7.1 (paso nuevo) y 7.2 (paso 2).
  - `modules.md`: configuración del `OkHttpClient`.
  - `conventions.md`: regla "el cliente no sigue redirecciones; toda redirección es
    `Source`, salvo la de una búsqueda con un único resultado (ADR-030)".
  - `README.md`: índice.
- **Tarea para el developer:** una tarea nueva en `feature/search`, tras la aceptación,
  según el paso que fije ui-models.md 7.1. Afecta a código ya implementado
  (`DataModule`, `OpacCatalogRemoteDataSource`, `SearchResultsParser.kt` por la constante
  compartida), con tests unitarios de la fuente usando una respuesta 3xx simulada, sin
  peticiones reales al OPAC.

## Sources
| Fuente | Dato verificado | Fecha de consulta |
|--------|-----------------|-------------------|
| https://git.koha-community.org/Koha-community/Koha/raw/branch/18.11.x/opac/opac-search.pl | Redirección a `opac-detail.pl?biblionumber={id}` si el total es 1 y `format` no es rss/opensearchdescription/atom. Sin parámetro que lo evite en HTML. `count` y `offset` no intervienen | 2026-12-09 |
| https://git.koha-community.org/Koha-community/Koha/raw/branch/18.11.x/koha-tmpl/opac-tmpl/bootstrap/en/modules/opac-opensearch.tt | El RSS da título, enlace, ISBN, total y paginación, sin disponibilidad | 2026-12-09 |
| https://git.koha-community.org/Koha-community/Koha/raw/branch/18.11.x/opac/opac-detail.pl | Redirección a `errors/404.pl` (registro inexistente o con todos los ejemplares ocultos) y a `opac-blocked.pl`/`errors/404.pl` (registro suprimido) | 2026-12-09 |
| https://raw.githubusercontent.com/square/okhttp/master/docs/features/interceptors.md | Los interceptores de aplicación se ejecutan una vez y no ven redirecciones; los de red sí. URL final en `response.request.url` | 2026-12-09 |
| `data/src/main/kotlin/.../data/di/DataModule.kt` (repositorio, lectura) | `LanguageInterceptor` y `UserAgentInterceptor` registrados con `addInterceptor` (de aplicación) | 2026-12-09 |
| docs/architecture/koha-opac.md | robots.txt: `opac-detail.pl` no vetado | 2026-12-04 |
