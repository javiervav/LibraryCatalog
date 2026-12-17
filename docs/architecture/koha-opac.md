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
| Condiciones de uso o aviso legal | No enlazados en la portada. En la lista y la ficha, enlace "Aviso Legal" del portal de la Rede solo dentro de un comentario HTML (sección 6.6, 2026-12-16) | Verificado |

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

Ampliada el 2026-12-16 (subsecciones 6.1 a 6.8) con el análisis de las páginas guardadas
`search-quijote.html`, `search-keyword-frank-miller.html`, `detail-1803751.html` y
`no-results.html` (`data/src/test/resources`), una segunda lectura de los dos scripts
estáticos, el código de Koha 18.11 (`opac-image.pl`), el aviso legal de
rbgalicia.xunta.gal y un documento de la Rede sobre Qlees. Sin peticiones a rutas
dinámicas del OPAC ni a `GetImage.php`.

### En el HTML no hay imágenes (verificado)
- Cada resultado tiene un `div.coverimages` con un hueco **vacío**. El JavaScript del
  navegador lo rellena después con peticiones aparte (cuántas, en 6.2).
- ~~La ficha no mostraba portada; no se sabe si la ficha carga portadas.~~ Corregido el
  2026-12-16: la ficha **sí** carga portadas (6.3).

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

### 6.1 Qué mecanismo lleva cada resultado (verificado en 3 páginas; regla supuesta)

| Página guardada | Resultados | Qlees | Local |
|-----------------|-----------|-------|-------|
| `q=batman` (2026-12-07) | 17 | 12 | 5 |
| `search-quijote.html` (`idx=ti`) | 18 | 12 | 6 |
| `search-keyword-frank-miller.html` (`idx=`) | 20 | 17 | 3 |
| **Total** | **55** | **41 (75 %)** | **14 (25 %)** |

- Cada resultado tiene **exactamente un** hueco: `qlees-thumbnail{n}` **o**
  `local-thumbnail{n}`, nunca los dos ni ninguno (55 de 55). El servidor elige al generar
  el HTML; el parser no necesita saber la regla, le basta con ver qué hueco hay.
- Regla **supuesta** (coherente con los 55 casos, no con el código, que es de Xercode y no
  es público): Qlees si el registro tiene un ISBN **válido**; local en otro caso. Los 14
  locales son: 11 sin ISBN, 2 con un ISSN en el campo ISBN (`1130-9091`) y 1 con un ISBN de
  dígito de control erróneo (`84-8914-219-9`: el dígito correcto sería `X`, cálculo del
  architect).
- El ISBN del hueco Qlees (atributo `class`) está **normalizado** por el servidor: sin
  guiones ni calificadores (`84-9814-218-0 (v.2)` → `8498142180`;
  `978-84-679-0331-7 (v. 1)` → `9788467903317`) y conservando su longitud (10 o 13
  dígitos). La app enviaría ese valor tal cual, no uno normalizado por ella.
- Que un hueco local tenga de verdad una imagen subida **no está verificado**: el hueco
  aparece también en registros sin portada (6.4).

### 6.2 Peticiones del navegador en la lista (verificado en los scripts)
Al final de la página de resultados se llaman las dos funciones:
`KOHA.LocalCover.GetCoverFromBibnumber('120','188')` y
`KOHA.Qlees.GetCoverPreviewFromIsbn('OPAC','','120','188','span')` (anchura y altura en
píxeles; `size` vacío). También aparecen en la página sin resultados (sin huecos, sin
efecto) y en un carrusel de novedades (`tnscarousel`), ajeno a la lista.

| Mecanismo | Petición | Número por página de 20 | Respuesta y uso |
|-----------|----------|-------------------------|-----------------|
| Local (`localcovers_18.1103002037.js`) | `GET /cgi-bin/koha/opac-checklocalresources.pl?biblionumber={id}` | **Una por hueco local**, dentro de un bucle `.each`, asíncronas | JSON; se lee `image`. Si no está vacío, se usa tal cual como `src` (no se sabe si es absoluta o relativa); si está vacío, imagen de relleno de Qlees con el título sin codificar |
| Qlees (`qlees.js`) | `POST /cgi-bin/koha/opac-checkresources.pl`, cuerpo `env=OPAC&isxn={isbn1},{isbn2},…&size=` | **Una sola para toda la página**: el bucle solo reúne los ISBN y los une con comas | XML: un `<resource isxn="…">` por ISBN con `<image>` (`0` = sin portada; si no, la URL, usada tal cual) y `<preview source="google|…">` (enlace de vista previa de Google o de Amazon, oculto por CSS) |
| Imagen | `GET` a la URL obtenida | Una por portada encontrada | Local: `opac-image.pl?thumbnail=1&biblionumber={id}` (OPAC). Qlees: `https://dixirep.qlees.es/application/GetImage.php?img={token}` (tercero) |

- Ninguno de los dos scripts tiene manejador de error: un fallo deja el hueco vacío, sin
  aviso.
- `qlees.js` no usa el atributo `bib` ni envía cabeceras o cookies propias.
- Relleno de `qlees.js` si `<image>` es `0`: con título,
  `http://dixirep.qlees.es/application/GetImage.php?img=none&title={título}` (**http sin
  cifrar**, salvo en contenedores que no sean `div`/`span`, que usan `//`); con título
  `'null'`, `/opac-tmpl/bootstrap/images/nofoto.gif` (OPAC).
- Coste del navegador por página de 20 con el reparto medio de 6.1 (unos 15 Qlees y 5
  locales), sin contar el relleno: al OPAC, 1 búsqueda + 1 `checkresources` + 5
  `checklocalresources` + hasta 5 `opac-image.pl` = **hasta 12**; a `dixirep.qlees.es`,
  hasta 15 imágenes más los rellenos.

### 6.3 Peticiones del navegador en la ficha (verificado en `detail-1803751.html`)
- Hay un `div#bookcover` con `span#qlees-thumbnail1` (`class` = `9788432236372`,
  `title` = título, **sin** `bib`) y, justo detrás, `span#qlees-preview1` dentro de un
  `<a href="#">`, oculto por CSS. No hay hueco local en esta ficha (el registro tiene ISBN).
- Llamadas: `GetCoverFromBibnumber(120,'')` y
  `GetCoverPreviewFromIsbn('OPAC','','112','','span')`: una petición `checkresources` con
  un ISBN y la imagen; ancho máximo 112 px.
- **No verificado:** que la ficha de un registro sin ISBN tenga un hueco
  `local-thumbnail`. Se comprobaría guardando la ficha de uno de los resultados locales
  (por ejemplo, `biblionumber=492216` de `search-quijote.html`).

### 6.4 `opac-image.pl` sin portada (verificado en el código de Koha 18.11)
- Con `biblionumber`, toma la primera imagen del registro; con `thumbnail=1`, la miniatura.
  Responde con el tipo MIME de la imagen, `Expires` a 30 minutos y `Content-Length`.
- Si el registro **no** tiene imagen (o `OPACLocalCoverImages` está desactivada), responde
  con la imagen genérica `C4::Images->NoImage`, **sin redirección ni código de error**.
  Pedir la URL directa no distingue "sin portada" de "portada": por eso el navegador pide
  antes `opac-checklocalresources.pl`.
- `opac-checklocalresources.pl` **no existe** en Koha 18.11 de la comunidad (HTTP 404 en su
  repositorio): es un script propio de la personalización (supuesto: de Xercode).
- Supuesto: que el servidor use el `opac-image.pl` de la comunidad sin cambios.

### 6.5 Qué es Qlees (parcialmente verificado)
- Documento de la Rede "Procedemento subir portadas en Qlees", v. 1, 27/08/2020
  (rbgalicia.xunta.gal; leído a través del resumen de una búsqueda web, porque la
  herramienta no pudo extraer el texto del PDF): Qlees **"recolecta" imágenes de
  Internet**; si un documento no tiene cubierta en esas fuentes, el personal la sube desde
  la intranet de Koha ("Cargar imaxe de cuberta ó servizo Qlees", GIF, JPEG o PNG). Qlees
  rechaza cubiertas con ISBN incorrecto, no verifica que la imagen subida corresponda al
  registro y un administrador del servicio revisa los avisos de cubiertas erróneas.
- Consecuencia: las portadas de Qlees se identifican por ISBN y las cuidan las propias
  bibliotecas; las locales de Koha son otro almacén distinto.
- **No verificado:** quién opera Qlees (empresa, contrato), si tiene condiciones de uso o
  API para terceros y si el token `img=` es estable. Búsquedas web con "Qlees" + Xunta,
  Rede de Bibliotecas, Koha, Xercode y `qlees.es` (2026-12-16) no dan ninguna página del
  servicio. Supuesto, sin prueba: que lo aporte la empresa que personaliza el OPAC
  (Xercode, `<meta name="author">`).
- No se ha leído `robots.txt` de `dixirep.qlees.es` (fuera del alcance autorizado de este
  análisis).

### 6.6 Aviso legal (verificado 2026-12-16)
- El pie del OPAC enlaza "Aviso Legal" (`http://rbgalicia.xunta.gal/gl/aviso-legal`) solo
  dentro de un **comentario HTML** (no visible), en la lista y en la ficha.
- La página es el aviso legal del portal de la Xunta: la información del portal "é
  susceptible de reutilización" para usos comerciales y no comerciales, citando la fuente
  y sin desnaturalizarla; excluye diseño, código fuente, marcas y logotipos.
- **No menciona** el catálogo, sus registros, las imágenes de cubierta, Qlees, el acceso
  automatizado ni da un contacto para pedir permisos.
- Supuesto (no es asesoramiento legal): esa licencia de reutilización no alcanza a las
  cubiertas, cuyos derechos suelen ser de las editoriales y que Qlees recoge de terceros.
  Ni el aviso ni la Rede pueden darse por permiso para mostrarlas.

### 6.7 Cómo verificar lo que falta sin que la app haga peticiones
Lo hace el usuario en su navegador de escritorio, con las herramientas de desarrollo
(pestaña "Red"), en búsquedas normales:
1. Respuesta XML de `opac-checkresources.pl` en dos o tres búsquedas (copiar la respuesta
   o guardar un HAR **quitando cookies y cabeceras**): da la **cobertura real** de Qlees
   (cuántos `<image>` distintos de `0`) y la forma exacta de las URL (http o https).
2. Respuestas JSON de `opac-checklocalresources.pl` en las mismas búsquedas: cobertura
   real local y si `image` es absoluta o relativa.
3. Repetir una búsqueda al día siguiente y comparar el `img=` de un mismo ISBN: si el
   token es estable (permitiría guardar la URL).
4. Guardar la ficha de un registro con hueco local (6.3).
5. Abrir una URL `img=none&title=…` y una `opac-image.pl` de un registro sin portada para
   ver las dos imágenes genéricas.

### 6.8 Resumen para las decisiones
- Cobertura máxima posible (huecos, no portadas reales): local 25 % de los resultados,
  Qlees 75 %. Solo con el mecanismo local, la app no podría pasar del 25 %, por debajo del
  umbral del usuario (al menos la mitad, `open-questions.md`, 2026-12-07).
- La única vía que puede superar ese umbral es Qlees (su cobertura real de imágenes no está
  medida, 6.7), y pasa por `opac-checkresources.pl`, vetado en `robots.txt`.
- Las opciones y su coste están en
  [ADR-046](adr/ADR-046-portadas-en-lista-y-ficha.md) (Proposed).

### 6.9 Vía por ISBN sin el OPAC ni Qlees: `static.cegal.es` (2026-12-17)

Origen: hallazgo del usuario (2026-12-17). Datos: mediciones de la sesión principal (41
GET espaciados, 2026-12-17), 16 GET del architect con WebFetch (en lotes de tres, sin
cabeceras propias ni `Referer`), una consulta a la API pública de Open Library y páginas
públicas estáticas de cegal.es, todostuslibros.com y dilve.es. **Sin peticiones al OPAC ni
a Qlees.** Nada de esta subsección es asesoramiento legal.

#### 6.9.1 La URL (verificado)
- `https://static.cegal.es/imagenes/marcadas/{p7}/{k12}.gif`, donde `k12` son los 12
  primeros dígitos del ISBN-13 (sin dígito de control) y `p7` los 7 primeros de `k12`. Con
  un ISBN-10 se antepone `978` a sus 9 primeros dígitos.
- Funciona también con el prefijo `979`: la portada de todostuslibros.com usa, por ejemplo,
  `.../9791388/979138841204.gif` (2026-12-17). Un ISBN-10 nunca da `979`.
- Es la ruta que usa **la propia todostuslibros.com** para sus portadas (5 de 5 portadas de
  su página principal, 2026-12-17) y la que enlazan directamente terceros (por ejemplo, la
  bibliografía de un grupo de investigación de la Universidad de León). Eso prueba que el
  enlace directo (hotlinking) funciona y se usa; **no** prueba que esté permitido.
- Ninguna página de cegal.es ni de todostuslibros.com describe la ruta: es **no
  documentada**.

#### 6.9.2 Quién la opera y de dónde salen las portadas
| Dato | Estado | Fuente |
|------|--------|--------|
| todostuslibros.com es de CEGAL (Confederación Española de Gremios y Asociaciones de Libreros, Madrid) | Verificado | Aviso legal y "Quiénes somos" de todostuslibros.com |
| `static.cegal.es` es de CEGAL | Inferido (dominio de CEGAL; lo usa todostuslibros.com). No hay página del host | — |
| La web recibe una subvención del Ministerio de Cultura | Verificado (lo dice "Quiénes somos") | todostuslibros.com |
| La base de datos de CEGAL en Red recibe ventas y existencias de las librerías, existencias de las distribuidoras y los datos bibliográficos de las editoriales **a través de DILVE y de la Agencia del ISBN**, y los publica en todostuslibros.com | Verificado | cegal.es, página "CEGAL en Red" |
| Origen de las **cubiertas** | **No consta** en ninguna página. Inferencia: DILVE (que distribuye "imágenes de cubierta" a las librerías) o las distribuidoras | dilve.es, "DILVE para librerías" |
| Marca de agua "TODOS TUS LIBROS .COM" (de ahí `marcadas`) | Hecho observado. El motivo no consta; inferencia: identificar la fuente y disuadir la reutilización | — |

#### 6.9.3 Condiciones de uso publicadas (verificado: lo que dicen los textos)
| Fuente | Qué dice |
|--------|----------|
| Aviso legal de todostuslibros.com | Textos, **imágenes** y demás contenidos son de CEGAL o de sus licenciantes. "Cualquier acto de transmisión, distribución, cesión, reproducción, almacenamiento o comunicación pública total o parcial" requiere el "consentimiento expreso de CEGAL". No menciona acceso automatizado, API, afiliados ni bibliotecas |
| Aviso legal de cegal.es (apartado 4) | Contenidos "propiedad exclusiva de CEGAL y/o de terceros"; "Queda terminantemente prohibida la utilización de tales elementos, su reproducción…" sin autorización. No menciona `static.cegal.es` ni las cubiertas |
| `https://www.todostuslibros.com/robots.txt` | `Disallow: /cubiertas` (también `/busquedas` y `/cgi-bin`) para todos; `Crawl-delay: 1` para algunos robots. Se aplica a `www.todostuslibros.com`, **no** a `static.cegal.es` |
| `https://static.cegal.es/robots.txt` | 404 (medido por la sesión principal): sin reglas |
| "Enlázanos" (`/servicios/compartir`) | Única vía oficial para terceros: enlazar la ficha de un libro por ISBN (`https://www.todostuslibros.com/isbn/{ISBN}`) y unos banners. **Sin portadas** y sin condiciones escritas |
| Política de privacidad de todostuslibros.com | Responsable: CEGAL. Derechos: `cegal@cegal.es`. Conserva hasta 12 meses los datos para identificar el origen de lo alojado (LSSI). Nada sobre registros de `static.cegal.es` |
| DILVE (FGEE) | Las librerías pueden "descargar contenidos ricos (imágenes de cubierta…)"; tarifas anuales por entidad (gratis para colaboradores de CEGAL en Red). No publica condiciones para mostrar las cubiertas |

- **No hay** API, programa de afiliados ni servicio de portadas para bibliotecas o apps en
  ninguna página revisada (pie de todostuslibros.com, "Quiénes somos", "Contactar",
  "Enlázanos", "CEGAL en Red" y búsquedas web del 2026-12-17).
- Contacto: formulario de todostuslibros.com (pide nombre, correo y **teléfono
  obligatorio**; sin selector de asunto) y `cegal@cegal.es`. El aviso legal de cegal.es da
  `datospersonales@cegal.es` para notificaciones y reclamaciones de propiedad intelectual.

#### 6.9.4 Lectura legal (inferencia; no es asesoramiento legal)
- **Derechos:** una cubierta suele ser obra protegida (ilustración, fotografía, diseño) de
  la editorial o del ilustrador; CEGAL la muestra, se supone, con licencia. Nadie ha dado
  licencia a la app, y el texto de CEGAL exige consentimiento expreso para reproducir o
  comunicar sus imágenes: **el uso sin permiso no encaja en sus condiciones escritas**.
- **Enlace directo frente a copia:** según la jurisprudencia del TJUE (Svensson, C-466/12;
  BestWater, C-348/13; VG Bild-Kunst, C-392/19, de 9-3-2021), insertar en otra página una
  obra accesible libremente sin restricciones no es comunicación a un público nuevo,
  **salvo** que el titular haya adoptado medidas contra esa inserción. Hoy no se observa
  protección (no hay `robots.txt` en el host y las peticiones sin `Referer` funcionan).
  Inferencia: descargar la imagen del servidor de CEGAL en el móvil del usuario, sin
  redistribuirla, es la forma de menor riesgo; el riesgo es más de incumplir sus
  condiciones que de derechos de autor. Solo se han leído resúmenes, no las sentencias.
- **Lo que empeoraría la posición** (inferencia): recortar, tapar o quitar la marca de
  agua; buscar versiones sin marca en otras rutas (el architect **no** las ha buscado);
  incluir portadas en el APK o servirlas desde un servidor propio.
- **Caché en el dispositivo:** el servidor declara `cache-control: max-age=15552000`
  (180 días); una caché que lo respete es el comportamiento normal de HTTP, no una
  licencia. No se ha analizado el artículo 31 de la Ley de Propiedad Intelectual
  (reproducciones provisionales y copia privada).
- **Uso personal frente a distribución:** la spec fija "uso personal y de un grupo
  reducido" y pide revisar las condiciones de uso si el alcance pasa a público general. No
  dice si la app se publicará en una tienda (pregunta abierta en `open-questions.md`). Con
  publicación, pedir permiso a CEGAL pasa de prudente a necesario (inferencia).
- **RGPD:** cada petición envía a CEGAL la IP del usuario, el User-Agent y el ISBN, es
  decir, qué libros aparecen en sus búsquedas. La IP es dato personal según el TJUE
  (Breyer, C-582/14; no consultado en esta sesión) y, según una sentencia alemana
  (LG München I, 20-1-2022, Google Fonts), enviarla a un tercero sin base legal, cuando se
  puede evitar, vulnera el RGPD (100 € de indemnización). Inferencia: en uso personal se
  aplicaría la excepción doméstica (art. 2.2.c del RGPD; no verificado); con más usuarios,
  la app debería informar de que contacta con CEGAL para las portadas y, quizá, permitir
  desactivarlas. Matiz: la web del OPAC ya envía los ISBN de cada página a un tercero
  (Qlees, 6.2).

#### 6.9.5 Medición del architect (2026-12-17)
Muestra: 15 libros en gallego de Editorial Galaxia, tomados de una consulta a Open Library
(`publisher=Galaxia&language=glg`), con un ISBN por obra. Clasificación por tamaño (relleno
3,9 KB; portadas 34-83 KB) y comprobación visual del relleno y de dos portadas
(*Filosofía da saudade* y *Quintana viva*: coinciden con el título).

| ISBN usado | Título | Prefijo | Resultado |
|------------|--------|---------|-----------|
| 8471541947 | Os dous de sempre | 84-7154 | Relleno |
| 8471549131 | Retrincos | 84-7154 | Relleno |
| 8471546612 | Antoloxía do conto galego | 84-7154 | Relleno |
| 8471544091 | O porco de pé | 84-7154 | Relleno |
| 847154315X | Obra completa de Manoel-Antonio | 84-7154 | Relleno |
| 8471544776 | Filosofía da saudade | 84-7154 | Portada (34 KB) |
| 8471547139 | Quintana viva | 84-7154 | Portada (43 KB) |
| 8471540576 | Comedia bífida | 84-7154 | Portada (35 KB) |
| 848288428X | Diccionario enciclopédico gallego-castellano | 84-8288 | Portada (43 KB) |
| 8482887467 | Anagnórise | 84-8288 | Portada (63 KB) |
| 8482884069 | As rulas de Bakunin | 84-8288 | Relleno |
| 8482880276 | Que me queres, amor? | 84-8288 | Relleno |
| 8498654122 | Morgana en Esmelle | 978-84-9865 | Portada (83 KB) |
| 8498655072 | O derradeiro libro de Emma Olsen | 978-84-9865 | Portada (78 KB) |
| 8498650526 | Vento de sal | 978-84-9865 | Portada (57 KB) |

Resultado: 8 de 15 (53 %). Juntando la medición de la sesión principal (25 de 28):

| Grupo | Portadas | % | Intervalo de Wilson al 95 % |
|-------|----------|---|-----------------------------|
| Las dos muestras (43 ISBN) | 33 | 77 % | 62-87 % |
| Prefijos anteriores a 2007 (ISBN-10 de origen) | 18 de 28 | 64 % | 46-79 % |
| Prefijos posteriores a 2007 (ISBN-13 de origen) | 15 de 15 | 100 % | 80-100 % |
| Solo Galaxia, en gallego | 8 de 15 | 53 % | 30-75 % |

- **Las dos muestras están sesgadas** (cómics, *El Quijote*, libros de Galaxia conocidos por
  Open Library) y no se conoce la composición del fondo de la Biblioteca González Garcés.
  Patrón probable (inferencia): los libros antiguos, sobre todo de editoriales pequeñas o en
  gallego, tienen mucha menos cobertura.
- **Cobertura estimada sobre todos los resultados** (75 % con hueco Qlees, 6.1): entre el
  47 % y el 65 % (punto medio, ~57 %). Está **en el límite** del umbral del usuario (al menos
  la mitad, entrada de portadas del 2026-12-07).
- **Portadas erróneas:** 1 caso conocido de 29 (`9788467449051`), intervalo de Wilson
  0,6-17 %. Su dígito de control es **válido** (cálculo del architect: 1), así que validar el
  ISBN no lo detecta. El control inventado `9780000000000` tiene el dígito de control
  **erróneo** (el correcto sería 2): validar sí lo habría descartado.

#### 6.9.6 Limitaciones técnicas
| Tema | Hecho o inferencia | Consecuencia para el diseño técnico |
|------|--------------------|-------------------------------------|
| Estabilidad | Ruta no documentada, sin contrato (verificado). CEGAL puede cambiarla, cerrarla o filtrar por `Referer` (inferencia) | Cualquier respuesta que no sea una imagen válida se trata como "sin portada": relleno propio, sin error visible ni reintento (boceto de ADR-046) |
| Relleno de CEGAL | Siempre el mismo fichero: 3.963 bytes, md5 `9d8c20e7b08c5f398d82cbd4f1a55d97`, gris con el logotipo (verificado por la sesión principal; visto también por el architect, 250×375 aparente) | Comparar tamaño y hash antes de decodificar; si coincide, relleno propio. Si CEGAL cambia el fichero, se vería su relleno gris (degradación tolerable). Su `ETag` no se ha medido |
| ISBN mal catalogado | ~3 % (intervalo amplio) muestra la portada de otro libro | Sin mitigación posible sin más peticiones: comparar el título exigiría pedir la ficha de todostuslibros.com (otra petición y otro HTML que parsear). Validar el dígito de control solo descarta ISBN basura. Se acepta como limitación conocida o se descarta la vía. **Aceptada por el usuario como limitación conocida, 2026-12-17** (`docs/open-questions.md`, entrada del 2026-12-17, punto 4) |
| Origen del ISBN | Lista: el atributo `class` del hueco Qlees (normalizado por el servidor y, por la regla supuesta de 6.1, ya válido). También hay `rft.isbn` en el COinS de cada resultado (verificado: 18 en `search-quijote.html`, 6 vacíos). Ficha: el hueco de `div#bookcover` o el ISBN del detalle | Sin peticiones nuevas al OPAC: el parser lee un dato que ya descarga |
| Resultados sin ISBN (~25 %) | No tienen esta vía (verificado por la regla de 6.1) | Relleno propio de la app, o combinarlo con la portada local de la Rede (opción B), que sí pide al OPAC |
| Tamaño y calidad | GIF de ~270×360 px (alguno de 120×190), 22-87 KB | Suficiente para una miniatura de lista de hasta ~90 dp de ancho a 3× (cálculo). En la ficha, por encima de ~90 dp se amplía y pierde nitidez. Decodificar reduciendo al tamaño del hueco (memoria) |
| Marca de agua | Esquina inferior derecha; a veces tapa texto (verificado) | El designer no debe recortarla (ajuste "encajar", no "recortar"); afecta al aspecto de la fila |
| Formato GIF | Android decodifica GIF de serie (tabla oficial de formatos). `BitmapFactory` da el primer fotograma; `ImageDecoder` existe desde API 28 y minSdk es 26 (ADR-002). La doc de Coil dice "GIFs are not supported by default" (se refiere a la animación, con `coil-gif`); que Coil sin `coil-gif` muestre un GIF estático **no está verificado** | Se verifica en el ADR de librería. Se supone que las imágenes no son animadas |
| Carga perezosa | Solo filas compuestas en pantalla. La `LazyColumn` puede componer alguna fila por adelantado (no verificado en la versión del proyecto) | Una o dos imágenes de más por desplazamiento; se decide en el ADR de red de imágenes |
| Red | HTTPS y HTTP/2 (verificado): las imágenes comparten una conexión. OkHttp limita a 5 peticiones simultáneas por host las llamadas asíncronas (`maxRequestsPerHost`, código de 5.3.0); si una librería usa llamadas síncronas, el límite es el suyo (no verificado) | Cliente propio para imágenes, sin el interceptor `language=es-ES` (es del OPAC), sin cookies ni `Referer`, con límite de concurrencia explícito |
| Caché | `cache-control: max-age=15552000`, `last-modified` de 2022 y `etag` (verificado) | Caché en disco con tope de tamaño: repetir una búsqueda o abrir la ficha no vuelve a pedir la imagen. ADR-007 fija "sin caché" para el OPAC y la spec excluye la caché de búsquedas y fichas, no la de imágenes: se decide en el ADR de red de imágenes |
| ADR-001 y ADR-007 | Regulan el OPAC (verificado en sus textos). Esta vía no añade ninguna petición al OPAC | ADR-001 no cambia. El principio "solo a petición del usuario, nunca en segundo plano" se extiende a CEGAL en el ADR de red de imágenes |

#### 6.9.7 Qué falta medir (sin peticiones al OPAC)
1. **Cobertura en búsquedas reales del usuario** (lo más importante, porque la estimación
   está en el límite del umbral): guardar en el navegador 2 o 3 páginas de resultados de
   búsquedas típicas (las que hace de verdad, no cómics) y añadirlas a
   `data/src/test/resources` o a una carpeta temporal. El architect saca los ISBN de los
   huecos y pide como mucho 60 imágenes espaciadas, o el usuario abre las URL en el
   navegador. La página "batman" no está en el repositorio.
2. **`ETag` y tamaño del relleno** en 2 o 3 peticiones (cabeceras): si el `ETag` es
   constante, sirve para detectarlo sin leer el cuerpo. Lo puede hacer la sesión principal
   con `curl -I`.
3. **Revalidación:** una petición con `If-None-Match` o `If-Modified-Since` que responda
   304 (caché más barata al caducar).
4. **Filtro por `Referer`:** una petición con un `Referer` de otro dominio, para saber si
   hoy hay protección contra el enlace directo.
5. **Coil y GIF estático:** se verifica en el código o la documentación de Coil al
   redactar el ADR de librería, no con peticiones.

#### 6.9.8 Borrador de preguntas para CEGAL (no enviado)
Canal: formulario de todostuslibros.com (teléfono obligatorio) o `cegal@cegal.es`; para
propiedad intelectual, `datospersonales@cegal.es`. El usuario decide cuánto se identifica.
1. Una app Android gratuita, sin publicidad, de uso personal y de un grupo reducido, para
   consultar el catálogo de una biblioteca pública, ¿puede mostrar las cubiertas de
   `static.cegal.es/imagenes/marcadas/` por ISBN, cargadas directamente desde su servidor
   en el móvil del usuario, sin recortar ni ocultar la marca de agua?
2. ¿Puede la app guardarlas en la caché del dispositivo el tiempo que indica la cabecera
   `cache-control` (180 días)?
3. ¿Quieren una atribución visible (por ejemplo, "Cubiertas: todostuslibros.com") o un
   enlace a la ficha `https://www.todostuslibros.com/isbn/{ISBN}`?
4. ¿Tienen límites de ritmo o requisitos de identificación (User-Agent, contacto)?
5. ¿Es estable esa ruta? ¿Hay una vía oficial (API, servicio para bibliotecas) que
   prefieran?
6. ¿Quién tiene los derechos de las cubiertas y bajo qué licencia las muestran? ¿Cambia la
   respuesta si la app se publica en una tienda de aplicaciones?

Estado (2026-12-17): el usuario **no** escribe a CEGAL por ahora (ADR-046, condición b). El
borrador se conserva por si cambia de idea.

#### 6.9.9 Alcance concreto: uso personal y, como mucho, una persona más (2026-12-17)
Origen: respuesta del usuario a ADR-046 ("1. Personal o, como mucho, a un amigo. 2. Haz una
investigación para ver los requisitos legales, de uso, etc."). Alcance analizado: la app la
usa el usuario y, como mucho, un amigo; APK instalado fuera de cualquier tienda; sin
publicidad ni cobro; la app no redistribuye imágenes (cada móvil las descarga de CEGAL).
Solo páginas públicas estáticas; ninguna petición al OPAC, a Qlees ni a `static.cegal.es`
en esta subsección. **Nada de esto es asesoramiento legal.**

**Hechos verificados (lo que dicen los textos):**
| Fuente | Qué dice |
|--------|----------|
| RGPD, art. 2.2.c (citado por la AEPD y gdpr-text.com) | No se aplica al tratamiento efectuado por una persona física "en el ejercicio de actividades exclusivamente personales o domésticas" |
| RGPD, considerando 18 (gdpr-text.com; leído parafraseado por la herramienta) | Esas actividades son las que no tienen conexión con una actividad profesional o comercial (correspondencia, agenda, redes sociales). **Pero** el Reglamento sí se aplica a los responsables o encargados que **proporcionen los medios** para tratar datos en esas actividades |
| AEPD, preguntas frecuentes, FAQ-0012 | La excepción cubre actividades "que se inscriben en el marco de la vida privada o familiar"; deja de aplicarse si el tratamiento permite que los datos "resultasen accesibles a un grupo indeterminado de personas" |
| TJUE C-40/17, Fashion ID, 29-7-2019 (resúmenes de Osborne Clarke, Economist & Jurist; no se leyó la sentencia) | Quien inserta en su web un componente de un tercero que transmite la IP del visitante es **corresponsable** de la recogida y la transmisión (no de lo que el tercero haga después) |
| Ley de Propiedad Intelectual, art. 31.1 (BOE) | No requieren autorización las reproducciones provisionales "transitorios o accesorios", parte "de un proceso tecnológico", cuya finalidad sea "una utilización lícita, entendiendo por tal la autorizada por el autor o por la ley" |
| LPI, art. 31.2 (BOE) | Copia privada: persona física, uso privado sin fines comerciales, "a partir de una fuente lícita" y sin que "se vulneren las condiciones de acceso a la obra" |
| Condiciones de CEGAL (6.9.3) | Toda reproducción o comunicación pública de sus imágenes requiere su "consentimiento expreso"; no hay API ni servicio para terceros |

**Inferencias del architect (no verificadas, no son asesoramiento legal):**
1. **RGPD, solo el usuario:** la IP que llega a CEGAL es la suya, por un uso suyo y privado.
   No hay tratamiento de datos de otra persona: la excepción doméstica no hace falta.
2. **RGPD, una persona más:** al darle la app a un amigo, el usuario aporta el medio que
   envía a CEGAL la IP y los ISBN **del amigo**. Dárselo a una persona concreta, sin
   publicarlo ni cobrar, sigue siendo vida privada (no es "un grupo indeterminado"): lo
   probable es que siga dentro de la excepción doméstica. La duda viene del considerando 18
   ("quien proporciona los medios") y de Fashion ID (quien inserta el componente de un
   tercero es corresponsable de la transmisión); ambos apuntan a entidades que ofrecen un
   servicio, no a un particular que comparte una app con un amigo. **Riesgo práctico bajo;
   certeza, ninguna.**
3. **Derechos de las imágenes con una persona más:** no cambia lo esencial. La app no copia
   ni sirve imágenes a nadie: cada móvil las pide a CEGAL. Lo que sí pesa es la **caché**:
   el 31.2 exige no vulnerar las condiciones de acceso (las de CEGAL piden consentimiento)
   y el 31.1 cubre lo transitorio o accesorio; una caché en memoria encaja mejor en "copia
   provisional" que una en disco de hasta 180 días, que es más discutible. El riesgo
   principal sigue siendo contractual (incumplir las condiciones de CEGAL) y técnico (que
   bloqueen la ruta), no una reclamación por derechos de autor en un uso privado.
4. **APK fuera de tienda:** compartir el APK con una persona no es distribución al público.
   Las portadas nunca van dentro del APK (6.9.4).

**Medidas mínimas para este alcance:**
| Medida | ¿Exigida? (inferencia) | Recomendación del architect |
|--------|------------------------|-----------------------------|
| No recortar, tapar ni quitar la marca de agua; no buscar versiones sin marca | Sí, en la práctica: alterarla empeora la posición (6.9.4) | Regla de ADR-048 y de diseño |
| No evadir protecciones (no imitar a un navegador, no falsear `Referer`, no cambiar de ruta si bloquean) | Sí, en la práctica (VG Bild-Kunst, 6.9.4) | Regla de ADR-048; si bloquean, se retira (plan de salida) |
| Avisar al amigo de que las portadas se piden a CEGAL (recibe su IP y qué ISBN ve) | Probablemente no (excepción doméstica), pero cuesta poco | Decírselo al darle la app. Un texto dentro de la app sería decisión de diseño; no se recomienda en este alcance |
| Ajuste para desactivar las portadas | No en este alcance | No; basta un interruptor único en el código (plan de salida). Sí al publicar |
| Atribución visible ("Portadas: todostuslibros.com") | No consta exigida: CEGAL no define atribución; la marca de agua ya identifica la fuente | No en este alcance; sí si CEGAL la pide o al publicar |
| Caché en disco | No exigida; es la parte jurídicamente más discutible (inferencia 3) y la que más ahorra peticiones e IP enviadas | Se decide en ADR-048 con este matiz a la vista |

**Si algún día se publica (en una tienda o para más gente):** hace falta, antes, un ADR
nuevo y como mínimo: (1) permiso escrito de CEGAL (borrador en 6.9.8) o retirar las
portadas; (2) informar en la app de que se contacta con CEGAL y qué recibe, con una forma
de desactivarlas; (3) una política de privacidad (que la tienda la exija **no está
verificado** en esta sesión); (4) revisar el contacto en el User-Agent y el ritmo (ADR-007)
y el uso del OPAC (ADR-001, `opac-search.pl` vetado); (5) revisar los derechos de las
cubiertas y la caché en disco. La spec ya pide revisar las condiciones de uso si el alcance
pasa a público general.

**Plan de salida (si CEGAL cierra, cambia la ruta, bloquea o pide retirarlas):**
| Disparador | Qué pasa sin hacer nada | Qué se hace |
|------------|-------------------------|-------------|
| La ruta cambia, responde 403/404, redirige o devuelve algo que no es imagen | Cada fila muestra el relleno propio, sin error visible (ADR-048); la lista y la ficha siguen igual | El usuario lo nota (todo relleno). Se decide retirar o buscar otra fuente con un ADR nuevo. **No** se prueban rutas alternativas ni se evaden filtros |
| CEGAL pide retirarlas (o el usuario decide hacerlo) | — | Desactivar el interruptor único (una línea, sin quitar código) en una tarea del developer y **borrar la caché de portadas** del dispositivo; después, retirar el código en un bloque si no se va a volver |
| Otra fuente (permiso de la Rede, D; otra vía por ISBN) | — | La fuente vive solo en `:data` (una función que construye la URL y un cliente de imágenes): cambiarla no toca `:domain` ni `:presentation` mientras siga siendo "imagen por ISBN" |

Fuentes de esta subsección en "Fuentes" (2026-12-17).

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
| Páginas guardadas `search-quijote.html`, `search-keyword-frank-miller.html`, `detail-1803751.html`, `no-results.html` (`data/src/test/resources`): huecos de portada, llamadas a los scripts, CSS (sección 6.1 a 6.3) | 2026-12-16 |
| https://catalogo-rbgalicia.xunta.gal/opac-tmpl/bootstrap/js/qlees.js (dos peticiones): una sola petición por página, respuesta XML, rellenos, sin manejador de error | 2026-12-16 |
| https://catalogo-rbgalicia.xunta.gal/opac-tmpl/bootstrap/js/localcovers_18.1103002037.js (dos peticiones): una petición por hueco, JSON `image`, sin manejador de error | 2026-12-16 |
| https://git.koha-community.org/Koha-community/Koha/raw/branch/18.11.x/opac/opac-image.pl: imagen genérica `NoImage` sin error, `Expires` 30 min | 2026-12-16 |
| https://git.koha-community.org/Koha-community/Koha/raw/branch/18.11.x/opac/opac-checklocalresources.pl: HTTP 404 (no es de la comunidad) | 2026-12-16 |
| https://rbgalicia.xunta.gal/gl/aviso-legal: reutilización de la información del portal; sin mención a catálogo, cubiertas ni acceso automatizado | 2026-12-16 |
| https://rbgalicia.xunta.gal/sites/default/files/media/document/2023-11/procedemento_subir_portadas_en_qlees_v._1.pdf ("Procedemento subir portadas en Qlees", v. 1, 27/08/2020). Contenido conocido **solo por el resumen del buscador web**: la herramienta no extrajo el texto del PDF | 2026-12-16 |
| Búsquedas web sobre el operador de Qlees ("Qlees" con Xunta, Rede de Bibliotecas, Koha, Xercode, `qlees.es`, `dixirep`): sin resultados sobre el servicio | 2026-12-16 |
| Mediciones de la sesión principal en `static.cegal.es` (41 GET: 10 ejemplos del usuario, 28 ISBN de las páginas guardadas, controles, `robots.txt` 404, cabeceras) (6.9) | 2026-12-17 |
| `https://static.cegal.es/imagenes/marcadas/…` (16 GET del architect: 1 de la bibliografía de la Universidad de León y 15 de la muestra de Galaxia) (6.9.5) | 2026-12-17 |
| https://openlibrary.org/search.json?publisher=Galaxia&language=glg (una consulta; ISBN de la muestra) | 2026-12-17 |
| https://www.todostuslibros.com/ (portadas servidas desde `static.cegal.es`, prefijo 979 incluido; enlaces del pie) | 2026-12-17 |
| https://www.todostuslibros.com/pages/aviso-legal, `/pages/politica-de-privacidad`, `/servicios/quienes_somos`, `/servicios/contacto`, `/servicios/compartir` | 2026-12-17 |
| https://www.todostuslibros.com/robots.txt (`Disallow: /cubiertas`) | 2026-12-17 |
| https://www.cegal.es/aviso-legal/ y https://www.cegal.es/que-hacemos/proyectos-tecnologicos-y-de-innovacion/cegal-en-red/ | 2026-12-17 |
| https://web.dilve.es/dilve/dilve-para-librerias-y-tiendas-en-linea/ (descarga de cubiertas para librerías; tarifas) | 2026-12-17 |
| https://parlamentarismo.unileon.es/bibliografia/ (enlace directo de terceros a `static.cegal.es`) | 2026-12-17 |
| TJUE C-392/19 (VG Bild-Kunst): comunicado de prensa y resúmenes (fra.europa.eu, curia.europa.eu, Kluwer Copyright Blog); no se leyó la sentencia completa | 2026-12-17 |
| LG München I, 3 O 17493/20, de 20-1-2022 (Google Fonts): resúmenes secundarios (gesetze-bayern.de, it-recht-kanzlei.de, bitdefender.com); no se leyó la sentencia completa | 2026-12-17 |
| https://developer.android.com/media/platform/supported-formats (GIF decodificable) y https://coil-kt.github.io/coil/gifs/ ("GIFs are not supported by default") | 2026-12-17 |
| https://raw.githubusercontent.com/square/okhttp/parent-5.3.0/okhttp/src/commonJvmAndroid/kotlin/okhttp3/Dispatcher.kt (`maxRequests` 64, `maxRequestsPerHost` 5) | 2026-12-17 |
| https://gdpr-text.com/es/read/recital-18 (considerando 18, parafraseado por la herramienta) y art. 2.2.c del RGPD citado en https://www.aepd.es/preguntas-frecuentes/0-conceptos-basicos/FAQ-0012-sobre-datos-personales-tratados-por-un-particular-en-actividades-privadas (6.9.9) | 2026-12-17 |
| TJUE C-40/17 (Fashion ID): resúmenes de https://www.osborneclarke.com/es/insights/sentencia-c-4017-del-tjue-que-implicaciones-tiene-el-boton-gusta-en-materia-de-proteccion-de-datos y Economist & Jurist; no se leyó la sentencia (6.9.9) | 2026-12-17 |
| https://www.boe.es/buscar/act.php?id=BOE-A-1996-8930 (LPI, art. 31.1 y 31.2) (6.9.9) | 2026-12-17 |
