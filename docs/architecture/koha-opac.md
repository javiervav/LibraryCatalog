# Fuente externa: Koha OPAC de la Rede de Bibliotecas de Galicia

Derivado de: [ADR-001](adr/ADR-001-fuente-de-datos-catalogo.md); [ADR-032](adr/ADR-032-busqueda-por-palabra-clave.md) (índice de búsqueda)

Documento de referencia sobre cómo es la fuente de datos. No contiene decisiones: las
decisiones están en los ADRs. Cada dato indica si está **verificado** o es un
**supuesto**.

Método: análisis de `robots.txt`, de dos peticiones puntuales (`/api/v1/` y la portada)
y de dos páginas guardadas manualmente por el usuario desde su navegador el 2026-12-04:

- Búsqueda: `opac-search.pl?idx=ti&q=quijote&branch_group_limit=branch:BC`
- Detalle: `opac-detail.pl?biblionumber=1803751`

Ampliado con otras páginas guardadas por el usuario (sección 4, búsqueda sin resultados,
2026-12-09; sección 6, portadas, 2026-12-07) y con el código de Koha 18.11 (sección 4,
búsqueda con un único resultado, y sección 5, redirecciones, 2026-12-09); ver "Fuentes".

El architect no hace peticiones a rutas vetadas por `robots.txt`.

## 1. Servidor

| Dato | Valor | Estado |
|------|-------|--------|
| URL base | `https://catalogo-rbgalicia.xunta.gal` | Verificado |
| Software | `<meta name="generator" content="Koha 18.1103002037">` (Koha 18.11) | Verificado |
| Personalización | `<meta name="author" content="Xercode Media Software S.L.">`, plantilla `bootstrap` con iconos `icons-xercode` | Verificado |
| Idioma por defecto | `<html lang="gl">`. Menú con Galego, Castellano (`es-ES`) e English (`en`) | Verificado |
| Mecanismo para cambiar idioma | Koha 18.11 elige por: parámetro `language` (si está habilitado), cookie `KohaOpacLanguage`, cabecera `Accept-Language` y, si no, el primer idioma habilitado (código de `C4::Languages`). `?language=es-ES` en `opac-detail.pl` da la interfaz en castellano; el contenido del catálogo sigue en gallego (2026-12-05). `Accept-Language` no probado | Verificado (parámetro); supuesto (`Accept-Language`) |
| Codificación | `charset=utf-8` | Verificado |
| Soporte de Koha 18.11 | Probablemente fuera de soporte por la comunidad | Supuesto |

## 2. robots.txt (verificado 2026-12-04)

```
User-Agent: *
Crawl-Delay: 300
Visit-time: 0200-0745
Disallow: /cgi-bin/koha/opac-search.pl
Disallow: /cgi-bin/koha/opac-showmarc.pl
Disallow: /cgi-bin/koha/opac-detailprint.pl
Disallow: /cgi-bin/koha/opac-ISBDdetail.pl
Disallow: /cgi-bin/koha/opac-authoritiesdetail.pl
Disallow: /cgi-bin/koha/opac-MARCdetail.pl
Disallow: /cgi-bin/koha/opac-checkresources.pl
Disallow: /cgi-bin/koha/opac-authorities-home.pl
```

`opac-detail.pl` y `unapi` no están vetados. El uso de `opac-search.pl` por la app se
rige por el [ADR-001](adr/ADR-001-fuente-de-datos-catalogo.md).

## 3. Vías de acceso alternativas

| Vía | Resultado | Estado |
|-----|-----------|--------|
| API REST `/api/v1/` | HTTP 404 | Verificado |
| unAPI `/cgi-bin/koha/unapi` | Anunciado con `<link rel="unapi-server">`. El detalle expone `koha:biblionumber:{id}`. No probado | Verificado que existe; contenido supuesto |
| RSS de búsqueda | `<link rel="alternate" type="application/rss+xml">` con `opac-search.pl?...&format=rss2` (mismo endpoint vetado) | Verificado que existe; contenido no inspeccionado |
| Z39.50, SRU, OAI-PMH | Sin mención en la portada | Verificado (solo portada) |
| Condiciones de uso o aviso legal | No enlazados en la portada | Verificado (solo portada) |

## 4. Búsqueda (`opac-search.pl`)

### Petición
- Parámetros de la spec: `idx=ti`, `q={query}`, `branch_group_limit=branch:BC`. La app
  usa `idx=` vacío desde ADR-032 (la spec está pendiente de actualizar por el usuario).
- Índice (`idx`), verificado 2026-12-09:
  - El selector "Busca por" de la cabecera (`select[name=idx]#masthead_search`) tiene
    como primera opción `<option value="">Palabra clave</option>`: la web busca por
    **palabra clave** con `idx=` vacío. `ti` es solo título.
  - Con el mismo texto, los índices dan resultados distintos: "frank miller" da 0 con
    `idx=ti` (la app) y 53 con `idx=` vacío (la web; petición hecha por la sesión
    principal con `curl`, no por el architect). La palabra clave busca también en autor
    y otros campos.
  - En `opac/opac-search.pl` (Koha 18.11.x) la plantilla de la respuesta
    (`opac-results.tt`) **no depende de `idx`**: `idx` solo pasa al constructor de la
    consulta y marca la opción del selector (`ms_{idx}`). La estructura del HTML de
    resultados, sin resultados y la redirección con un único resultado son las mismas.
    Supuesto: que la plantilla de Xercode no lo cambie.
  - `no-results.html` (guardada por el usuario) ya es una búsqueda con `idx=` vacío. No
    hay en `data/src/test/resources` una página guardada de resultados por palabra clave
    con filas.
  - Qué índice usa la app: `idx=` vacío, según
    [ADR-032](adr/ADR-032-busqueda-por-palabra-clave.md) (Accepted, 2026-12-09).
- El OPAC muestra el límite aplicado como `(homebranch:BC) AND (suppress:0)` en
  `<title>`, así que se filtra por **biblioteca de origen** del ejemplar.
- Los enlaces internos de paginación usan `limit=branch%3ABC` en lugar de
  `branch_group_limit`. Hay que verificar que ambos son equivalentes.

### Biblioteca
- `BC` = "A Coruña – Biblioteca Pública Miguel González Garcés". Se verifica en la
  faceta: `<a ... title="BC (397)">A Coruña – Biblioteca Pública Miguel González Garcés</a>`.

### Paginación (verificado)
- 20 resultados por página.
- Parámetro `offset` (0, 20, 40…). El enlace "Último" usa `offset=380` para 397
  resultados.
- Total en texto: `<strong>A súa busca xerou 397 resultados.</strong>`, en gallego y
  dependiente del idioma.
- Contenedor: `<div class="pagination pagination-small noprint">`.
- Orden por defecto en los enlaces: `sort_by=relevance_dsc`.
- Un parámetro `count` para cambiar el tamaño de página aparece en el RSS
  (`count=50`). En HTML no está verificado.

### Búsqueda sin resultados (verificado 2026-12-09)
Fuente: página guardada por el usuario el 2026-12-09
(`data/src/test/resources/no-results.html`, consulta `asdf` con el límite
`(homebranch:BC) AND (suppress:0)`).
- `p#numresults` existe pero está **vacío** (solo espacios).
- `div#userresults` existe, sin resultados dentro (solo `div#top-pages` vacío).
- No hay ningún elemento `div.searchresults` ni filas de resultado. El selector
  `div.searchresults` aparece solo en una regla CSS del `<head>`, no como elemento.
- El aviso visible está en un bloque aparte, en gallego: `<strong>Non se atoparon
  resultados!</strong>` dentro de `div.container-fluid.maincontent > div.row-fluid >
  div.span12`, sin `id` ni clase propios.
- No aparecen `#noresultsfound` ni `#noresults` (marcadores supuestos antes y
  descartados).
- El parser reconoce la búsqueda vacía por estructura, no por texto: `p#numresults`
  vacío, `div#userresults` presente y ningún `div.searchresults`. Cualquier otra página
  sin filas se trata como HTML inesperado (error de la fuente, ADR-001;
  `open-questions.md`, entrada del developer del 2026-12-09).

### Búsqueda con un único resultado (verificado en el código, 2026-12-09)
Fuente: `opac/opac-search.pl` de Koha, rama 18.11.x (código de la comunidad; el
comportamiento lo observó el usuario en la app).
- Si el total es 1 y `format` no es `rss`, `opensearchdescription` ni `atom`, el script
  **no devuelve la página de resultados**: redirige a
  `/cgi-bin/koha/opac-detail.pl?biblionumber={id}` y termina. Con la preferencia
  `BiblioDefaultView` en `isbd` o `marc` redirigiría a `opac-ISBDdetail.pl` u
  `opac-MARCdetail.pl` (las dos vetadas en `robots.txt`). Hoy redirige a `opac-detail.pl`.
- Ningún parámetro lo evita en HTML: `offset` y `count` no intervienen.
- `format=rss2` no redirige, pero el RSS (`opac-opensearch.tt`) no da la disponibilidad
  por biblioteca.
- La URL de destino lleva solo `biblionumber`, **sin `language`**. Un cliente que siga la
  redirección recibe la ficha en gallego (idioma por defecto).
- Supuesto: que la plantilla de Xercode no haya modificado el script.
- Cómo lo trata la app: [ADR-030](adr/ADR-030-busqueda-con-un-unico-resultado.md).

### Estructura de cada resultado (verificado)
- Contenedor: `div.searchresults`.
- Título y enlace: `a.title[href="/cgi-bin/koha/opac-detail.pl?biblionumber={id}"]`. El
  `biblionumber` es el identificador del registro.
- Autor: `a.author`, cuyo `href` contiene `opac-search.pl?q=an:{id}`.
- Editorial y año: `span.results_summary.publisher` (texto como
  `Barcelona : Planeta-De Agostini, 2005`).
- Datos estructurados COinS: `span.Z3988[title]`, con `rft.btitle`, `rft.isbn`, `rft.au`
  (repetible), `rft.pub` y `rft.date` en formato KEV, URL-encoded y con doble escape
  `&amp;amp;`.

### Disponibilidad en la lista (verificado)
- Bloque `span.results_summary > span.available` con la etiqueta "Dispoñible(s) para
  préstamo:".
- Dentro, un `<span>` por biblioteca con ejemplares **disponibles**: nombre de la
  biblioteca y recuento, por ejemplo `A Coruña – Biblioteca Pública Miguel González
  Garcés (1)`.
- `span.checkedout` y `span.unavailable` están **vacíos**. El código contiene
  `<!-- TODO: 18.11.x ... -->`.
- Consecuencia: en la lista solo se sabe si la González Garcés tiene ejemplares
  disponibles y cuántos. Si no aparece, tiene ejemplares (por el filtro) pero ninguno
  disponible, y no se sabe el motivo.
- La biblioteca se identifica por **nombre visible**, no por código.

## 5. Detalle (`opac-detail.pl?biblionumber={id}`)

### Redirecciones (verificado en el código, 2026-12-09)
Fuente: `opac/opac-detail.pl` de Koha, rama 18.11.x.
- Registro inexistente, o con todos sus ejemplares ocultos: redirige a
  `/cgi-bin/koha/errors/404.pl`.
- Registro suprimido (preferencia `OpacSuppression`): redirige a
  `/cgi-bin/koha/opac-blocked.pl` o a `errors/404.pl`, según `OpacSuppressionRedirect`.
- Cómo lo trata la app: la redirección a `errors/404.pl` es "ya no está en el catálogo"
  (`CatalogError.NotFound`, [ADR-033](adr/ADR-033-datos-de-favoritos-y-peticiones.md));
  cualquier otra, error de la fuente (ADR-030). Supuesto: un registro suprimido que
  redirige a `errors/404.pl` también se muestra como "ya no está en el catálogo".

### Datos bibliográficos (verificado)
Están en una línea HTML generada por XSLT:

| Campo | Selector o etiqueta |
|-------|---------------------|
| Título | `.title` |
| Autor | `.author` |
| Editorial | `span.results_summary.publisher`, etiqueta "Editor:" |
| Edición | `span.results_summary.edition` |
| Descripción física | `span.results_summary.description` |
| ISBN | `span.results_summary.isbn`, etiqueta "ISBN:" |
| Materias | `span.results_summary.subjects` |
| Resumen | `span.results_summary.summary`, etiqueta "Resumo:" |
| COinS | `span.Z3988[title]`. Ejemplo: `rft.isbn=978-84-322-3637-2`, `rft.pub=: Seix Barral`, `rft.date=, 2020` |

Hay que revisar el año: en COinS viene con puntuación ISBD (`, 2020`) y requiere
normalización.

### Ejemplares (verificado)
- Tabla `table#holdingst` dentro de `div#holdings`. Una fila `tr[typeof="Offer"]` por
  ejemplar.
- Columnas (`th[data-colname]`):
  - `item_home_location`: biblioteca de origen.
  - `item_current_location`: localización actual.
  - `item_callnumber`: signatura.
  - `item_copy`: número de volumen.
  - `item_status`: disponibilidad.
  - `item_datedue`: fecha de vencimiento.
  - `item_barcode`: código de barras.
  - `item_holds`: reservas.
  - `item_itemdata`: datos del ejemplar.
- Biblioteca: `td.location span` con el nombre visible, por ejemplo "A Coruña –
  Biblioteca Pública Miguel González Garcés". Además, `span.shelvingloc` (por ejemplo
  "Sala préstamo").
- Signatura: `td.call_no`, por ejemplo `N RUSH qui`.
- Estado legible por máquina, en dos formas:
  - `td.status link[property="availability"][href]`: `http://schema.org/InStock` u
    `http://schema.org/OutOfStock`.
  - `span.item-status.{clase}`: `available` ("Dispoñible") o `checkedout` ("Prestado").
- En la ficha guardada (`detail-1803751.html`, 13 ejemplares) las dos formas siempre
  coinciden: 12 `InStock` + `available` y 1 `OutOfStock` + `checkedout`. Con esa muestra
  no se puede saber si alguna vez discrepan.
- Regla de la app (decidida por el usuario, 2026-12-09; `contracts.md`, sección 4): un
  ejemplar está disponible solo si `InStock` **y** `available` a la vez. **Provisional**
  hasta guardar una ficha con otros estados.
- Ejemplar no disponible (decidido por el usuario, 2026-12-09; `contracts.md`,
  sección 4): "prestado" si y solo si la clase es `checkedout`; cualquier otro, "otro
  estado" con la etiqueta leída por el parser (`ItemDto.statusLabel`), o
  "No disponible" si falta o está en blanco.
  **Provisional** con la misma condición.
- Otras clases de estado (no prestable, en tránsito, perdido, reservado…) **nunca se han
  observado** en la muestra. Son un **supuesto pendiente**: no se sabe qué token de
  `schema.org` ni qué clase llevan.
- Textos de estado en JS: `"Prestado"` y `"Prestado ata (%s)"`.

## 6. Portadas (imágenes de cubierta)

Fuente: página de resultados `opac-search.pl?q=batman&branch_group_limit=branch:BC`
guardada por el usuario el 2026-12-07, URLs de imagen copiadas por el usuario desde su
navegador y lectura de dos scripts estáticos del OPAC (2026-12-07).

### En el HTML no hay imágenes (verificado)
- Cada resultado tiene un `div.coverimages` con un hueco **vacío**. El JavaScript del
  navegador lo rellena después con una petición aparte por resultado.
- La ficha (`opac-detail.pl?biblionumber=1803751`) consultada el 2026-12-04/05 no
  mostraba portada. Esa consulta convirtió la página a texto y pudo descartar scripts,
  así que no se sabe si la ficha carga portadas.

### Dos mecanismos según el registro (verificado)

| Mecanismo | Hueco en el HTML | Petición del JS | URL final de la imagen | `robots.txt` |
|-----------|------------------|-----------------|------------------------|--------------|
| Portada local de Koha | `span#local-thumbnail{n}`, `class` = `biblionumber`, `title` = título | `GET /cgi-bin/koha/opac-checklocalresources.pl?biblionumber={id}` (JSON, campo `image`) | `https://catalogo-rbgalicia.xunta.gal/cgi-bin/koha/opac-image.pl?thumbnail=1&biblionumber={id}` | Ninguna de las dos rutas está vetada |
| Qlees (servicio externo por ISBN) | `span#qlees-thumbnail{n}`, `class` = ISBN, `bib` = `biblionumber` | `POST /cgi-bin/koha/opac-checkresources.pl`, cuerpo `env=OPAC&isxn={isbn}&size=…` (XML: `resource[isxn] > image`, `preview`) | `https://dixirep.qlees.es/application/GetImage.php?img={token opaco}` | `opac-checkresources.pl` **vetado** |

- El token `img=` de Qlees es opaco: no se deduce del ISBN. Solo se obtiene con
  `opac-checkresources.pl` (vetado) o con una API de Qlees de la que no hay datos
  públicos.
- En la muestra de "batman", 5 de 17 resultados usan portada local y 12 usan Qlees.
  Los resultados sin ISBN no usan Qlees.
- La URL de portada local sigue un patrón fijo a partir del `biblionumber`. Que sea
  válida para todo registro con `local-thumbnail` es un **supuesto** (es el script
  estándar de Koha para portadas locales), comprobado en un solo caso.

### Imagen de relleno (verificado)
- Si no hay portada, los dos scripts ponen
  `http(s)://dixirep.qlees.es/application/GetImage.php?img=none&title={título}`. El
  usuario observó una con `http://` (sin cifrar).
- Por la URL, se **supone** que es una imagen genérica con el título, no una portada
  real. Por eso "cada resultado tiene imagen" en el navegador no implica que exista
  portada.

## 7. Fragilidad identificada

| Punto | Riesgo | Mitigación posible (a decidir en ADR) |
|-------|--------|----------------------------------------|
| Identificar la biblioteca por nombre visible | Un cambio de nombre o de idioma rompe el filtro | Comparar con una constante normalizada; considerar el código `BC` donde aparezca |
| Textos en gallego ("xerou N resultados", "Dispoñible") | Dependencia del idioma | Usar clases CSS, `schema.org` y COinS antes que textos |
| Plantilla personalizada (Xercode) sobre Koha 18.11 | Una actualización de Koha cambiaría el HTML | Aislar el parseo y tratar una estructura inesperada como error de fuente (ADR-001) |
| Disponibilidad incompleta en la lista | Solo se ve "disponible o no" | Decisión de producto o diseño |

## Fuentes

| Fuente | Fecha |
|--------|-------|
| https://catalogo-rbgalicia.xunta.gal/robots.txt | 2026-12-04 |
| https://catalogo-rbgalicia.xunta.gal/api/v1/ (HTTP 404) | 2026-12-04 |
| https://catalogo-rbgalicia.xunta.gal/ (portada) | 2026-12-04 |
| Página de resultados guardada por el usuario (`idx=ti&q=quijote&branch_group_limit=branch:BC`) | 2026-12-04 |
| Página de detalle guardada por el usuario (`biblionumber=1803751`) | 2026-12-04 |
| https://catalogo-rbgalicia.xunta.gal/cgi-bin/koha/opac-detail.pl?biblionumber=1803751&language=es-ES (una petición) | 2026-12-05 |
| https://git.koha-community.org/Koha-community/Koha/raw/branch/18.11.x/C4/Languages.pm | 2026-12-05 |
| Página de resultados guardada por el usuario (`q=batman&branch_group_limit=branch:BC`) | 2026-12-07 |
| URLs de imagen copiadas por el usuario desde su navegador (portada local, Qlees y relleno) | 2026-12-07 |
| https://catalogo-rbgalicia.xunta.gal/opac-tmpl/bootstrap/js/qlees.js (una petición) | 2026-12-07 |
| https://catalogo-rbgalicia.xunta.gal/opac-tmpl/bootstrap/js/localcovers_18.1103002037.js (dos peticiones) | 2026-12-07 |
| Página de búsqueda sin resultados guardada por el usuario (`q=asdf`, límite `homebranch:BC`), copia en `data/src/test/resources/no-results.html` | 2026-12-09 |
| https://git.koha-community.org/Koha-community/Koha/raw/branch/18.11.x/opac/opac-search.pl (redirección con un único resultado) | 2026-12-09 |
| https://git.koha-community.org/Koha-community/Koha/raw/branch/18.11.x/koha-tmpl/opac-tmpl/bootstrap/en/modules/opac-opensearch.tt (campos del RSS) | 2026-12-09 |
| https://git.koha-community.org/Koha-community/Koha/raw/branch/18.11.x/opac/opac-detail.pl (redirecciones de la ficha) | 2026-12-09 |
| https://git.koha-community.org/Koha-community/Koha/raw/branch/18.11.x/opac/opac-search.pl (la plantilla no depende de `idx`) | 2026-12-09 |
| Búsqueda `idx=&q=frank+miller&branch_group_limit=branch%3ABC&offset=0&language=gl-ES` hecha por la sesión principal con `curl` ("53 resultados."; con `idx=ti`, 0 en la app) | 2026-12-09 |
