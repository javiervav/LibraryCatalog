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
- Orden por año (2026-12-29): el desplegable de la página de resultados ofrece `sort_by=pubdate_dsc` (de nuevo
  a viejo) y `sort_by=pubdate_asc` (de viejo a nuevo). El usuario probó los dos en el navegador; no consta
  ninguna prueba con más de 20 obras.
  Según el código de Koha 18.11, con Zebra y MARC21 ordena por el campo 008, no por la fecha del pie de
  imprenta que trae el COinS, y un valor desconocido se ignora sin error.
- Un parámetro `count` para cambiar el tamaño de página aparece en el RSS
  (`count=50`). En HTML no está verificado.

### Temáticas de cómic (2026-12-30)
- Verificado por el usuario en el navegador: `q=an:{código}` sirve también para materias y géneros; `OR` en
  mayúsculas suma códigos y en minúsculas no; `sort_by=popularity_dsc` funciona.
- Códigos vistos (castellano / gallego): superhéroes 405389 / 515783, terror 417024 / 659357, aventuras 382720 /
  640820, vida cotidiana 407220 / 407236, manga 661143, europeo 382718 / 638095, americano 547422 / 636342.
- Verificado en `Generos.html` (guardada por el usuario): el filtro "Xénero" es `li#index-term-genre_id`; cada
  valor lleva su recuento en `title` y enlaza con `limit=index-term-genre.raw:{nombre}`. Los nombres repiten la
  misma temática en castellano, en gallego y con grafías distintas.
- Los códigos no cubren todas las obras de un género: superhéroes da 159 con sus dos códigos y 311 con el nombre
  "Cómic de superhéroes" en toda la BC ([ADR-071](adr/ADR-071-comics-por-tematica.md)). El 274 de `Generos.html` es
  el recuento del filtro dentro de otra búsqueda (cómic europeo, americano o manga, en la BC), no el total.
- La lista no distingue los cómics: en las filas miradas, el tipo de material es siempre "Monografía".
- Deducción: el buscador es Elasticsearch (campo `.raw`), no Zebra. Afecta a lo dicho arriba sobre el campo 008.
- Verificado por el usuario en el navegador, filtro por género: funciona `q=*&limit=branch%3ABC&limit=index-term-genre.raw:{valor}`
  con `sort_by=popularity_dsc`, y `{valor}` en Latin-1 codificado dos veces (`C%25F3mic%2520de%2520terror`). "Cómic de
  terror", 160; "Cómic de superhéroes", 311; "Banda deseñada de terror", 31, todas entre las 160. Esas 31
  están etiquetadas con el nombre en gallego, no escritas en gallego: así se lee "obras en gallego" en ADR-071, que
  no se edita por estar Accepted. Varios `limit` de género se combinan con "y"; `offset=20` probado así. No funcionan: `OR` dentro de un `limit`, el género en `q`
  (cero resultados) ni `index-term-genre:` sin `.raw` (error).
- **Sin verificar:** el orden por año con el filtro de género, y si la popularidad cuenta los préstamos de toda la Rede.

### Público, año, tipo de material y géneros infantiles (2027-01-01)
Fuente: páginas guardadas por el usuario y sus pruebas en el navegador, comunicadas por la sesión principal.
- Público, `limit=ta.raw:x`: a = 0 a 5, b = 6 a 8, c = 9 a 13, d = 14 a 17, e = adulto, g = general. Para sumar varios,
  `limit=mc-ta.raw:x` repetido.
- **Todos los límites `mc-` de una consulta se unen con "o"**, aunque sean de campos distintos. `mc-ta` con `mc-rtype` da 118353
  obras en lugar de 39227.
- Año: `limit-yr=2022-2026`; la web lo aplica como `copydate:[2022 TO 2026]`. Un solo año, `2019-2019`, funciona.
  Sin probar: un solo extremo.
- Origen como segundo género, probado: superhéroes y americano, 274; terror y manga, 5.
- `limit=rtype:a`, sin `mc-`, quita los vídeos: "Aventuras" infantil pasa de 1963 a 1948 y el DVD visto desaparece.
- "Cuentos" infantil, 3602 obras; junto a "Cuentos para contar", 1718. Deducción: un género corto encuentra también los nombres
  que lo contienen ("Aventuras" incluye las 225 obras de "Cómic de aventuras" del filtro infantil).
- **Hay cómics de adultos catalogados como de 6 a 13**, también con `itype.raw:LP`: "Crisis en tierras infinitas", "El Castigador" de Ennis.
- **Excluir por signatura:** tras `idx=kw&q=*`, un `op=not&idx=callnum&q={código}` por código. `NOT (...)` dentro de `q` no excluye.
  La Comicteca de la González Garcés usa CE, CA, CM y CU. Infantiles, sin y con exclusión: "Cuentos de animales", 935 y 927;
  "Aventuras", 1948 y 1853 (también desaparece "One Piece"). Superhéroes de 6 a 13 con signatura COMIC: 44 y 9.
- COMIC no identifica lo infantil: Ferrol la usa en su Comicteca para adultos. Lugo usa CE. Sin comprobar: si `callnum` mira los
  ejemplares de toda la Rede.
- Exclusión sin exigir COMIC ni prestables, 6 a 13: superhéroes, 13; manga, 8. Con `limit-yr=2015-2026`, `pubdate_dsc` y `offset=20`,
  "Aventuras" infantil da 495 obras y la página 2, toda de 2025.
- Segunda página con género, edades y años, por año descendente: todas las obras de 2025; no contradice el orden, no lo demuestra.
- `limit=itype.raw:LP`: prestables. Con `ta.raw:a` deja fuera los libros de adultos vistos (8090 a 7076).
- `limit=available` se aplica como `onloan:0` y descarta obras disponibles en la González Garcés.
- Combinación probada entera (`FiltroCombinado.html`): dos géneros, público, año y popularidad; 38 obras, dos páginas.
- Tipo de material de cada fila: `span.results_summary.materialtype img[src]`, `BK.png` (monografía) o `VM.png` (audiovisual).
- Los recuentos del filtro "Xénero" son aproximados: "Humor", 757 en el filtro y 1025 en su lista.
- La ficha no muestra el público (está en MARC, 008/22). Salas vistas (`span.shelvingloc`): "Infantil e Xuvenil",
  "Depósito infantil", "Comicteca".
- **Una materia de la ficha puede no servir como género:** "Antón Piñón detective en acción" lleva la materia "Humor", pero el
  límite de género "Humor" no lo encuentra; "Cuentos de animales", sí. Corrige el supuesto de ADR-075.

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

### Materias de la ficha (2026-12-30)
- Verificado en tres fichas guardadas (2118251, 1567555 y 1803751): cada materia es un enlace directo de
  `span.results_summary.subjects`. Casi todos van a `opac-search.pl?q=an:{id}`, seguidos de otro con la clase
  `authlink`, que es un icono.
- Excepción vista: la séptima materia de 2118251, "Cómic e novela gráfica", va a `q=su,phr:"{texto}"`, sin número de
  autoridad ni `authlink`. La tabla de ADR-075 lista solo las otras seis; sus temáticas no cambian.
- Los géneros van ahí mezclados con las materias, en castellano y en gallego, y pueden repetirse. Las novelas llevan
  "Novela…"; los cómics, "Cómic…" o "Banda deseñada…".
- Uso en la app: [ADR-075](adr/ADR-075-tematicas-en-la-ficha.md) (Accepted).

### Autores y sus obras (2026-12-29)
- Verificado en las dos fichas guardadas: cada autor es `h5.author > a:not(.authlink)` y enlaza con
  `opac-search.pl?q=an:{id}` (número de autoridad). Incluye traductores, con su papel dentro del enlace en
  `span.relatorcode` ("[tradutor]"). Las materias usan el mismo prefijo, fuera de `h5.author`.
- Verificado en el código de Koha 18.11: sin número de autoridad, el enlace lleva `au:` y el nombre. No se
  ha visto ningún caso en la Rede.
- Verificado en la página guardada de `an:109788` con el límite de la biblioteca: misma estructura que la
  búsqueda, orden `relevance_dsc`, 16 resultados anunciados, 13 filas y sin paginación. No se sabe por
  qué faltan 3.
- Deducción, sin verificar: la consulta puede devolver también obras sobre el autor.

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

### Paginación y filtro de ejemplares (2026-12-30)
Fuente: tres páginas guardadas por el usuario de `biblionumber=2118251` (30 ejemplares) y su prueba en el navegador.
- Verificado: la tabla trae 25 ejemplares por página. Los enlaces llevan `viewallitems=1`, `offset=25`,
  `homebranch=`, `ob=dateaccessioned` y `sb=DESC` (alta más reciente primero). La página 1 tenía 25 filas y ninguna de
  la González Garcés; la 2, cinco filas y una de esa biblioteca.
- Verificado: el selector `select#homebranch` recarga con `biblionumber`, `viewallitems=1` y `homebranch={código}`.
  Con `homebranch=BC` llega una sola fila, la de la biblioteca, sin paginación. La estructura es la misma, sin la
  columna `item_notes`.
- La pestaña "Exemplares ( 30 )" cuenta los de toda la red, también con el filtro.
- Verificado con un código inexistente (`homebranch=ZZZ`, cuarta página guardada): sin redirección ni error. Sale
  `div.alert.alert-warning` ("A túa biblioteca non ten exemplares, amosaremos os exemplares existentes noutras
  bibliotecas"), el selector queda en `ALL` y se listan los de todas las bibliotecas, 25 por página.
- **Sin verificar:** que una obra real sin ejemplares en `BC` responda igual, y si con más de 25 propios se pagina
  también.
- Uso en la app: [ADR-074](adr/ADR-074-ficha-solo-con-ejemplares-de-la-biblioteca.md) (Accepted).

## 5b. Listas públicas (`opac-shelves.pl`, 2026-12-29)
Fuentes: tres páginas guardadas por el usuario con su sesión iniciada (lista 681 en orden por defecto,
en orden descendente y RSS) y el código de Koha 18.11.03, leído con un resumidor. Lista 681: "BPC Miguel
González Garcés. Novidades Cómic Adultos". `opac-shelves.pl` no está en `robots.txt` (revisado el
2026-12-29, sin cambios desde el 2026-12-04).

### Lista en HTML (verificado, salvo lo indicado)
- Petición: `op=view&shelfnumber=681&sortfield=dateadded&direction=desc&page=N`, con `N` desde 1.
  20 obras por página, 5 páginas.
- Contenedor `div#usershelves`; tabla `table#listcontents`; una fila `td.bibliocol` por obra.
- Título e identificador: `a.title` (texto con la mención de autoría tras " / ") y su `href`.
- Autor: `a.author`, uno por fila en las 20 filas vistas.
- ISBN: `rft.isbn` del COinS `span.Z3988`, como en la búsqueda. Lo traen las 20 filas, y ninguna tiene
  hueco de portada local.
- Página siguiente: `div.pages a[rel=next]`. No hay total de obras ni fecha de incorporación.
- Los ejemplares están dentro de un comentario HTML; la app no los usa.
- Sin sesión (primera y última página, guardadas por el usuario): misma estructura, y siempre un
  `div.alert.alert-info` dentro de `div#usershelves`, "Ingrese para crear novas listas", con enlace a
  `/cgi-bin/koha/opac-user.pl`. **No** indica lista vacía.
- La última página no trae `a[rel=next]`.

### RSS (`rss=1&op=view&shelfnumber=681`)
- 83 obras en una respuesta, sin paginar (verificado en la muestra y en el código).
- `rss > channel > item`, con `title` ("{título}  por {autor}") y `link` a `opac-detail.pl?biblionumber=`.
  Sin fechas, ISBN ni `guid`. Empieza con líneas en blanco y sin declaración XML.
- Orden: de la más antigua a la más reciente. Sus 20 últimas, al revés, coinciden una a una con la
  primera página descendente.

### Sin verificar en este servidor
- Lista vacía: según la plantilla de la comunidad (18.11.03, leída con un resumidor, 2026-12-29), sin
  `table#listcontents` y con un `div.alert.alert-info` propio, "This list is empty.", que enlaza a
  `opac-main.pl` si `opacuserlogin` está activado. En la Rede parece estarlo: el aviso de "Ingrese"
  depende de la misma preferencia.
- Lista inexistente o privada: según esa plantilla, `div.alert.alert-danger`
  (`does_not_exist`, `unauthorized_on_view`).
- Por qué un `curl` de la sesión principal al RSS recibió HTTP 500 con la página de redirección de un
  filtro. A la app no le afecta (abajo).

### Acceso con el cliente de la app (verificado, prueba N0 en el móvil del usuario, 2026-12-29)
([ADR-060](adr/ADR-060-fuente-de-novedades-de-comic.md))

| Petición | HTTP | `Content-Type` | Tamaño | Estructura | Obras |
|----------|------|----------------|--------|------------|-------|
| RSS | 200 | `text/html; charset=UTF-8` | 14 911 bytes | `rss > channel` | 83 |
| Lista, página 1 | 200 | `text/html; charset=UTF-8` | 129 977 bytes | `table#listcontents` | 20 |

El RSS se anuncia como HTML: no hay que fiarse de su `Content-Type`.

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
- ~~Regla **supuesta** (coherente con los 55 casos, no con el código, que es de Xercode y no
  es público): Qlees si el registro tiene un ISBN **válido**; local en otro caso.~~
  **Falsa, corregida el 2026-12-17** (6.10): la ficha de `biblionumber=1567555` muestra un
  ISBN válido (`978-84-15628-07-1`) y aun así lleva hueco local, porque el campo que usan el
  COinS y el hueco está vacío. Regla corregida, coherente con los 55 casos de la tabla y con
  la ficha de 1567555 (sigue siendo **supuesta**, el código no es público): **Qlees si el ISBN del COinS
  (`rft.isbn`) es válido; local en otro caso**. Que ese campo sea `biblioitems.isbn` y el
  ISBN visible salga del MARC (campo 020) es una **inferencia** (Koha 18.11 genera el COinS
  desde `biblioitems`; no verificado en esta instancia). Los 14 locales de las tres primeras
  páginas son: 11 con el COinS vacío, 2 con un ISSN en el campo ISBN (`1130-9091`) y 1 con un
  ISBN de dígito de control erróneo (`84-8914-219-9`: el dígito correcto sería `X`, cálculo
  del architect). "COinS vacío" **no** significa "registro sin ISBN".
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
- ~~**No verificado:** que la ficha de un registro sin ISBN tenga un hueco
  `local-thumbnail`.~~ Verificado el 2026-12-17 en `detail-9788415628071.html`
  (`biblionumber=1567555`, con COinS vacío): `div#bookcover` lleva
  `<div class="1567555" id="local-thumbnail-preview">` (un `div`, no un `span`; `class` =
  `biblionumber`) y ningún hueco Qlees. Detalle en 6.10.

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
  **Matizado el 2026-12-17** (6.10): la respuesta medida trae `Expires` igual a la fecha de
  la petición (no +30 min) y una miniatura de 140 × 215 px (la comunidad reduce a 140 × 200
  como máximo); inferencia: la instancia no usa el código de la comunidad tal cual.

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
| ISBN mal catalogado | ~3 % (intervalo amplio) muestra la portada de otro libro | Sin mitigación posible sin más peticiones: comparar el título exigiría pedir la ficha de todostuslibros.com (otra petición y otro HTML que parsear). Validar el dígito de control solo descarta ISBN basura. Se acepta como limitación conocida o se descarta la vía. **Aceptada por el usuario como limitación conocida, 2026-12-17** (`docs/open-questions.md`, entrada del 2026-12-17, punto 4). Análisis de formas de detectarlo en 6.9.10 (2026-12-17) |
| Origen del ISBN | Lista: el atributo `class` del hueco Qlees (normalizado por el servidor y, por la regla supuesta de 6.1, ya válido). También hay `rft.isbn` en el COinS de cada resultado (verificado: 18 en `search-quijote.html`, 6 vacíos). Ficha: el hueco de `div#bookcover` o el ISBN del detalle. **2026-12-17:** el hueco no basta en la ficha (1567555: hueco local con ISBN visible válido); el primer ISBN del COinS coincide con el del hueco en 41 de 41 huecos Qlees (6.10) | Sin peticiones nuevas al OPAC: el parser lee un dato que ya descarga. Propuesta de leer el ISBN de la obra en [ADR-050](adr/ADR-050-isbn-de-la-obra-para-la-portada.md) (Proposed) |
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

#### 6.9.10 ¿Se puede detectar una portada de otro libro? (2026-12-17)
Origen: petición del usuario, transmitida literalmente por la sesión principal: "Investiga una
manera de saber si, aunque el resultado de la llamada sea ok, saber si la portada es correcta
o no". El usuario ya aceptó la limitación ("Si hay errores en los isbn, no podemos hacer
nada", 6.9.6); esto es un análisis, **no reabre ADR-046 ni ADR-048** y no hay ADR nuevo
(la recomendación es no implementar nada ahora). Peticiones de esta subsección: 1 GET a
`static.cegal.es` (la imagen de `9788467449051`), 2 GET a `www.todostuslibros.com/isbn/…` y
su `robots.txt`, 1 a Open Library (404) y 1 a Google Books (429, sin datos); el resto,
documentación oficial de ML Kit. **Ninguna petición al OPAC ni a Qlees.** Leyenda: **[V]**
verificado, **[I]** inferencia, **[NV]** no verificado.

##### Qué es el error: el caso medido
| Dato | OPAC (`search-batman-caballero-maldito.html`, `biblionumber=785340`) | `https://www.todostuslibros.com/isbn/9788467449051` |
|------|------|------|
| Título | "Batman : año uno" | "NIGHTWING Nº 02: JUSTICIA VIOLENTA" |
| Autores | Miller, Frank; Mazzucchelli, David | Chuck Dixon / Scott McDaniel |
| Editorial | Planeta DeAgostini | Planeta DeAgostini |
| Año | 2008 | 2008 ("01-02-2008") |
| ISBN | `978-84-674-4905-1` (COinS) y `9788467449051` (hueco Qlees) | `978-84-674-4905-1` |
| Portada | — | `static.cegal.es/…/9788467/978846744905.gif`: Nightwing (vista por el architect) |

Todo **[V]** (2026-12-17). Consecuencias:
- **[I, fuerte]** La imagen **sí** corresponde a su ISBN: lo que falla es el ISBN del registro
  del OPAC (otro libro de la **misma editorial y el mismo año**, probablemente un error al
  catalogar). Cualquier fuente indexada por ISBN (CEGAL, Amazon, Qlees, Open Library) da la
  misma imagen "correcta para ese ISBN"; la sesión principal ya vio que Amazon coincide con
  CEGAL. **Solo puede detectarlo algo que compare el contenido (título, autor) con el
  catálogo**: los metadatos de otra fuente o el texto de la propia portada.
- El ISBN inventado `9780000000000` (portada de otro libro) tiene el dígito de control
  erróneo **[V]** y ya lo descarta la validación de C4 (ADR-048, punto 7). Ese tipo de caso
  está resuelto; queda el de un ISBN válido pero de otra obra.
- Frecuencia: 1 de 29 portadas (~3 %, intervalo de Wilson 0,6-17 %, 6.9.5). Con 20
  resultados y ~57 % de portadas, unas **0,34 portadas erróneas por página** (cálculo: 20 ×
  0,57 × 0,03), es decir, una cada tres páginas, con el título y el autor correctos siempre
  al lado (diseño Approved).

##### 1. Metadatos del servidor o de la imagen
- La imagen de `9788467449051` es **GIF87a** **[V]**, firma leída en el fichero descargado
  (72,2 KB). El formato GIF87a **no admite bloques de extensión** (comentarios ni de
  aplicación; llegaron con GIF89a) **[V, especificación GIF89a conocida; no consultada en esta
  sesión]**: no hay dónde guardar un título. La herramienta no vio texto legible en el
  fichero **[V]**.
- Cabeceras: la sesión principal midió `cache-control`, `last-modified` (2022) y `etag`
  (6.9.6); el architect no puede leer cabeceras con sus herramientas. `Content-Disposition`
  **[NV]** (se mide con `curl -sI` desde la sesión principal). Aunque existiera, a lo sumo
  repetiría el nombre del fichero, que **ya es el ISBN** (`{k12}.gif`).
- Conclusión **[I, fuerte]**: los metadatos identifican, como mucho, el ISBN de la imagen, y
  la imagen sí es de ese ISBN. **No pueden detectar este error, por construcción.**

##### 2. OCR en el dispositivo
Candidatos (2026-12-17):
| Dato | ML Kit Text Recognition v2 | Tesseract4Android |
|------|-----------------------------|-------------------|
| Artefacto y versión | Con el modelo dentro: `com.google.mlkit:text-recognition:16.0.1` (última actualización real, 2024-08-07, "16 KB page sizes"). Por Play Services: `play-services-mlkit-text-recognition:19.0.2` (2026-10-26, recompilado sin cambios de API) **[V]** | 4.9.0 (Tesseract 5.5.1), en JitPack, no en Maven Central **[NV]**: solo un espejo de la página de etiquetas y un artículo de terceros |
| Tamaño en el APK | ~4 MB por escritura y por arquitectura (con el modelo) o ~260 KB (Play Services) **[V]**. El proyecto no filtra ABI (sin `abiFilters` en `app`, verificado): con el modelo dentro, ~4 MB por cada ABI que incluya la librería **[NV cuántas]** | Librería nativa más ficheros `traineddata` por idioma (tamaño **[NV]**) |
| minSdk | API 23 **[V]**; ML Kit común 18.11.1 subió a 23 el 2026-12-08 **[V]**. Compatible con minSdk 26 (ADR-002) | **[NV]** |
| Dónde corre el modelo | Con el modelo dentro: en el APK. Por Play Services: lo descarga Google Play services y, hasta que termina, "Requests you make before the download has completed produce no results" **[V]** | En el dispositivo |
| Privacidad | Las imágenes y los resultados no salen del móvil ("does not send that data and the resultant outputs to Google servers"), **pero** "The ML Kit APIs also send metrics about the performance and utilization of the APIs in your app to Google" (dispositivo, latencia, configuración, eventos, identificador por instalación), y el desarrollador debe informar a los usuarios **[V, términos de ML Kit de 2025-05-14 y página de divulgación de datos]**. Un tercero nuevo (Google) en una app que hoy solo habla con el OPAC y CEGAL | Sin envíos **[I]** |
| Licencia | Propietaria, gratuita (Términos de ML Kit sobre los de Google APIs; prohíbe ingeniería inversa) **[V]**. **Choca con ADR-013, punto 4** ("solo licencias permisivas" en lo que llega a la app): exigiría un ADR que lo sustituya en parte | Apache 2.0 **[NV]** |
| Tests | El emparejamiento difuso (función pura) sí. El OCR no corre en la JVM (nativo o Play Services) **[I]**: la parte cara no se prueba con tests unitarios, los únicos que fija CLAUDE.md | Igual |

Precisión esperada con estas portadas (todo **[I]**, sin dispositivo no se puede medir):
- **Tamaño del texto:** las portadas tienen ~270 px de ancho (algunas 120×190). ML Kit pide
  caracteres de al menos 16×16 px **[V]**. El título suele llegar; el autor, la colección o el
  subtítulo, a menudo no. En las de 120×190, casi nada.
- **Tipografías de cómic y logotipos** ("NIGHTWING" dibujado, "JUSTICIA VIOLENTA" caligrafiado,
  vistos en la imagen) se leen mal o en parte. La marca de agua "TODOS TUS LIBROS .COM" y la
  editorial ("PLANETA DeAGOSTINI") **sí** se leerán y hay que excluirlas: la editorial es la
  misma en el caso medido, así que compararla daría un falso "correcto".
- **Falsos positivos** (portada correcta marcada como errónea): portadas solo con
  ilustración; ediciones españolas con el título original en inglés frente al título
  traducido del catálogo (en la lista de "frank miller" hay "El regreso del señor de la
  noche", "El contraataque del caballero oscuro"); títulos en gallego frente a portada en
  castellano o al revés; logotipos ilegibles. La regla tendría que ser "marcar solo si se
  leyeron al menos N palabras y ninguna coincide", que baja los falsos positivos y también la
  detección.
- **Falsos negativos:** errores dentro de la misma serie o personaje (otro número de Batman
  con "BATMAN" en la portada) coinciden por palabra y no se detectan; es el tipo de error más
  probable cuando el ISBN equivocado es de la misma editorial (como el medido).
- El caso medido **probablemente** se detectaría (lee "NIGHTWING" o "JUSTICIA VIOLENTA" y
  ninguna palabra de "Batman año uno" ni "Miller") **[I]**.
- Rendimiento y batería: una pasada por portada cargada, con el resultado guardado por ISBN;
  la latencia de ML Kit en una imagen de 270 px **[NV]**.

Cómo lo mediría el usuario (si quisiera seguir): una compilación de prueba, fuera de `main`,
que registre en el log el texto leído y el tiempo de cada portada en 5 páginas de búsquedas
reales; luego anotar a mano qué portadas son correctas y contar aciertos, falsos positivos y
falsos negativos frente al criterio de abajo.

##### 3. Segunda fuente de metadatos por ISBN para cotejar el título
- **todostuslibros.com (CEGAL):** `https://www.todostuslibros.com/isbn/{ISBN}` devuelve la
  ficha con título, autores, editorial, fecha e ISBN **[V]**, y **detecta el caso medido**:
  título y autores no comparten ninguna palabra con el registro del OPAC **[V]**, aunque
  editorial y año coinciden. Segundo ejemplo, sin error: `9788498142181` da "SIN CITY 02:
  MATARÍA POR ELLA", Frank Miller, Norma Editorial **[V]**, compatible con los dos registros
  del OPAC que usan ese ISBN ("Sin City" y "Mataría por ella").
  - `robots.txt` **no** veta `/isbn/` (veta `/cgi-bin`, `/busquedas`, `/cubiertas`,
    `/libros/*/mapas*`, `/libros/*/librerias`; bloquea los robots de Amazon; `Crawl-delay: 1`
    para algunos robots con nombre) **[V]**. Es el enlace que CEGAL ofrece a terceros en
    "Enlázanos" (6.9.3), pero **para enlazarlo, no para leerlo de forma automática**; el aviso
    legal no habla de acceso automatizado **[V]**. Leer el título no reproduce imágenes, pero
    es raspado sin permiso de una segunda ruta de CEGAL **[I]**.
  - Según la herramienta, la ficha no trae JSON-LD, `schema.org` ni metadatos `og:` **[V,
    lectura de la herramienta]**: habría que parsear HTML visible de otro sitio, otro punto
    frágil. Tamaño de la página **[NV]**; si `/isbn/` redirige a otra ruta **[NV]**.
  - Coste: +1 GET por portada mostrada (~11 por página de 20) o +1 por ficha abierta si solo
    se coteja en la ficha (pero la portada errónea seguiría en la lista).
  - Privacidad: el destinatario es el mismo responsable (CEGAL) que ya recibe la IP y el ISBN
    por la imagen **[I]**: el coste marginal es bajo, aunque es otro host.
  - Sin ficha (libros antiguos, sin datos) → "no se puede cotejar" → se muestra la portada.
- **Otras fuentes:** Open Library no tiene el ISBN (404) **[V]**; Google Books respondió 429
  a una sola consulta **[V]** (sin datos; además manda el ISBN a Google); DILVE, descartada por
  el usuario (de pago).
- Falsos positivos **[I]**: títulos con número de serie, subtítulo o mención de
  responsabilidad (el título del OPAC lleva "/ guión, Frank Miller…" y hay que cortarlo);
  mayúsculas y tildes; título uniforme frente a título de la edición. Con "basta una palabra
  significativa en común en el título o un apellido de autor", los dos ejemplos de arriba
  salen bien. Falsos negativos: el mismo caso de "misma serie" que en el OCR.
- Tests: sí (parser y comparación con HTML guardado, sin red).

##### 4. Comparar imágenes de dos fuentes (portada local de la Rede frente a CEGAL)
No es viable **[I, fuerte]**:
- Los huecos son excluyentes (55 de 55, 6.1): `local-thumbnail` solo en registros **sin** ISBN
  válido, que nunca piden a CEGAL. Para un registro con ISBN, `opac-image.pl` devuelve casi
  siempre la imagen genérica de Koha, sin error (6.4): no habría con qué comparar.
- Cuesta al menos +1 petición al OPAC por fila, justo lo que ADR-046 quiso evitar; Qlees está
  vetado (`opac-checkresources.pl`) y, al ir por ISBN, coincidiría con CEGAL en el error.
- Un hash perceptual sí se haría en Kotlin puro y con test, pero no resuelve nada aquí.

##### 5. Heurísticas sin red ni OCR, contra lo medido
| Heurística | ¿Detecta el caso de Batman? | Comentario |
|------------|-----------------------------|------------|
| Proporción o tamaño anómalos | No **[I]**: es una portada real de proporción normal (vista) | Solo detectaría rellenos raros, ya tratados |
| Prefijo editorial del ISBN frente a la editorial del catálogo | **No [V]**: los dos libros son de Planeta DeAgostini | Además exige el registro de prefijos de la Agencia del ISBN, cuya descarga como tabla **[NV]**; solo cazaría ISBN de otra editorial |
| Año del registro frente al ISBN | **No [V]**: los dos de 2008 | — |
| Dígito de control | No (es válido) **[V]** | Ya hecho en C4; caza el ISBN inventado |
| Mismo ISBN con títulos distintos en la lista | **No [V]**: en la lista de "batman" el ISBN aparece una sola vez | **Falso positivo [V]**: en `search-keyword-frank-miller.html`, `8498142180` está en "Sin City" (`712595`) y en "Mataría por ella" (`650234`), y los dos son correctos (vol. 2) |

Ninguna detecta lo medido; una da un falso positivo medido.

##### 6. Modelos de visión o IA
- En el dispositivo (modelos multimodales tipo Gemini Nano a través de ML Kit GenAI): solo en
  algunos móviles y con términos adicionales (según el resumen del buscador: mayores de 18
  años y sin uso en producción de lo marcado como "Preview") **[NV en detalle]**.
- Con una API externa: enviaría cada portada y el título a otro tercero, exigiría una clave
  dentro del APK (un secreto expuesto, tema de seguridad), coste por llamada y red extra.
- Para ~0,3 portadas erróneas por página en una app personal, **coste, privacidad y
  complejidad desproporcionados**. No se recomienda.

##### 7. No hacer nada o mitigar en la interfaz
- **7a. Nada (estado actual):** el título y el autor del catálogo van siempre junto a la
  portada (diseño Approved); una portada ajena es un fallo estético, no de datos.
- **7b. Acción manual "esta portada no es de este libro"** que la oculte en ese móvil:
  cambia el diseño Approved (acción nueva, texto, dónde va, cómo deshacer), añade un caso de
  uso y un contrato, y persistencia local (otra tabla de Room con migración, ADR-034, u otro
  almacén). Debe ir **por `biblionumber`, no por ISBN**: la Rede puede tener también el
  Nightwing nº 2 bien catalogado con ese ISBN, y ocultar por ISBN le quitaría su portada
  correcta. Important (diseño, contrato y persistencia).
- **7c. Lista fija en el código de pares (`biblionumber`, ISBN) con portada ajena**, que el
  usuario comunica y el developer añade (una línea por caso): sin cambio de diseño, con test,
  sin red ni dependencias; solo arregla los casos que el usuario ve. Cambia la regla de
  ADR-048, punto 7, y `coverIsbnFor` de `contracts.md` 3d: Important (ADR nuevo pequeño).

##### Tabla comparativa
| Opción | Detecta qué | Falsos positivos / negativos | Coste | Privacidad | Dependencias | Testeable (unitario) | Cambia el diseño aprobado |
|--------|-------------|------------------------------|-------|------------|--------------|----------------------|---------------------------|
| 1. Metadatos HTTP o GIF | Nada de este tipo de error (GIF87a, nombre = ISBN) | — / 100 % | Nulo | Nulo | Ninguna | Sí, pero inútil | No |
| 2. OCR (ML Kit) | Probablemente el caso medido [I] | Altos en cómic, logotipos, títulos traducidos y portadas sin texto / altos en errores de la misma serie [I] | +~4 MB por ABI o descarga por Play Services; CPU por portada [NV] | Métricas de uso a Google y deber de informar [V] | Nueva, propietaria: choca con ADR-013 [V] | Solo la comparación, no el OCR | Sí (qué se muestra al marcarla: relleno) |
| 3. Ficha de todostuslibros | El caso medido [V] | Bajos si la comparación es por palabras y apellidos [I, sin medir] / misma serie; sin ficha = no se coteja | +1 GET por portada (~11 por página) y un parser de HTML ajeno | Mismo responsable que ya recibe IP e ISBN [I] | Ninguna librería; otra ruta de CEGAL sin permiso | Sí | Sí (relleno al marcarla) |
| 4. Imagen local frente a CEGAL | Nada (conjuntos disjuntos) | — | +1 al OPAC por fila | OPAC | Ninguna | Sí, pero inútil | Sí |
| 5. Heurísticas offline | Nada de lo medido [V] | 1 falso positivo medido [V] | Nulo | Nulo | Ninguna (salvo tabla de prefijos) | Sí | No |
| 6. IA de visión | Probable [I] | Desconocidos | Alto (API) o solo algunos móviles | Portada y título a un tercero; clave en el APK | Nueva | No | Sí |
| 7a. Nada | — | 0 / todos (~3 %) | Nulo | Nulo | Ninguna | — | No |
| 7b. Ocultar a mano | Lo que el usuario ve | 0 / lo no visto | Medio (UI, contrato, persistencia) | Nulo | Ninguna | Sí, la lógica | **Sí** |
| 7c. Lista fija en el código | Lo que el usuario comunica | 0 / lo no comunicado | Una línea por caso | Nulo | Ninguna | Sí | No |

##### Criterio: qué tasa de acierto justificaría un detector automático
Sea `p` la proporción de portadas erróneas (~3 %), `s` la parte de ellas que el detector
caza y `f` la parte de portadas **correctas** que marca por error (y que pasarían a mostrar el
relleno). Por cada 100 portadas oculta `100·p·s` erróneas y `100·(1-p)·f` correctas. Si perder
una portada correcta pesa lo mismo que ver una ajena, compensa solo si `f < p·s/(1-p)`:
**con p = 3 % y s = 80 %, f debe quedar por debajo de ~2,5 %**; aunque una portada ajena
molestara tres veces más que perder una buena, `f` < ~7,4 % (cálculo del architect). Para
demostrar `f` ≤ 3 % con un 95 % de confianza hacen falta **unas 100 portadas correctas sin
ningún falso positivo** (regla del tres, 3/n). Propuesta de umbral para reabrir el tema:
- la tasa medida en la prueba de cobertura del usuario supera ~5 % de las portadas mostradas
  (o más de una portada ajena cada dos páginas), o al usuario le molesta en la práctica; **y**
- el detector candidato demuestra `s` ≥ 80 % y `f` ≤ 2,5 % sobre una muestra etiquetada de al
  menos 100 portadas reales.
Con lo que se sabe hoy, el OCR no se acerca a ese `f` en un fondo con muchos cómics **[I]**;
la ficha de todostuslibros sí podría, pero no está medido.

Cómo lo mide el usuario sin código: en la prueba de cobertura que ya es criterio de
aceptación del bloque (ADR-046, condición c), anotar por cada portada real si corresponde al
título de su fila; contar "ajenas / portadas mostradas". Con 100 portadas, el intervalo de
la tasa ya es útil (por ejemplo, 3 de 100 → 1-8,5 %, Wilson).

##### Recomendación del architect
**No implementar detección ahora (7a) y medir la tasa en la prueba de cobertura.** Motivos:
el error está en el catálogo y las fuentes por ISBN lo repiten (1, 4 y 5 no pueden verlo); el
OCR añade una dependencia propietaria que choca con ADR-013, envía métricas a Google y tiene
falsos positivos previsibles por encima del umbral; la segunda fuente es la única que detecta
el caso medido, pero dobla las peticiones a CEGAL por una ruta sin permiso y un parser ajeno,
para ~0,3 portadas por página que ya llevan al lado el título correcto. **Si el usuario quiere
quitar las ajenas que vea**, la opción proporcionada es **7c** (lista fija por `biblionumber`
e ISBN, sin diseño nuevo); si la tasa medida supera el umbral, la candidata a estudiar es **3**,
con la muestra etiquetada antes de decidir. No se crea ADR: solo haría falta si el usuario
elige 7b, 7c o 3.

**Decisión del usuario (2026-12-28): 7a, no hacer nada** ("Lo dejamos así.").

### 6.10 ISBN de la obra frente al hueco, y portada local por `biblionumber` (2026-12-17)
Origen: fallo visto por el usuario en su dispositivo (palabras transmitidas literalmente por
la sesión principal: "En el detalle de una obra se muestra el isbn 978-84-15628-07-1. No se
está mostrando la imagen."). Datos: dos páginas guardadas por el usuario el 2026-12-17
(`data/src/test/resources/detail-9788415628071.html` y
`search-batman-caballero-maldito.html`), leídas por el architect; **una** petición de la
sesión principal a `opac-image.pl`; código de Koha 18.11 de la comunidad. **El architect no ha
hecho ninguna petición al OPAC.** Leyenda: **[V]** verificado, **[I]** inferencia, **[NV]**
no verificado.

#### 6.10.1 La ficha `biblionumber=1567555` ("Batman: caballero maldito")
| Dato | Estado |
|------|--------|
| `div#bookcover` lleva solo `<div style="block" title="Batman" class="1567555" id="local-thumbnail-preview">`; ningún hueco Qlees | [V] |
| COinS: `rft.isbn=` **vacío** (también `rft.issn=`) | [V] |
| ISBN visible: `span.results_summary.isbn` = `ISBN: 978-84-15628-07-1.`; el parser ya lo lleva a `BookDetailDto.isbns` cuando el COinS está vacío (`BookDetailParser.kt`, código del repositorio) | [V] |
| `coverIsbn` sale hoy solo del hueco Qlees (`coverSlotIsbn`), que aquí es `null`: por eso la ficha muestra el relleno | [V] (código y HTML) |
| `9788415628071` tiene dígito de control válido (1; cálculo del architect) y `https://static.cegal.es/imagenes/marcadas/9788415/978841562807.gif` responde 200, `image/gif`, 43.557 bytes, no es el relleno de CEGAL | [V] (medición de la sesión principal) |
| La ficha llama a `KOHA.LocalCover.GetCoverFromBibnumber(120,'')` y a `KOHA.Qlees.GetCoverPreviewFromIsbn('OPAC','','112','','span')`, como la de 6.3 | [V] |
| El campo vacío es `biblioitems.isbn` y el visible sale del MARC 020 | [I] |

#### 6.10.2 La lista `search-batman-caballero-maldito.html` (17 resultados)
- 12 con `qlees-thumbnail{n}` y COinS `rft.isbn` relleno; 5 con `local-thumbnail{n}`
  (`class` = `biblionumber`: `1567555`, `961610`, `446580`, `1247575`, `446591`) y COinS
  vacío. [V]
- Las cifras del ISBN de 1567555 no aparecen en ningún sitio de la página de lista: la lista
  **no** tiene su ISBN. [V] (búsqueda de la sesión principal)
- En los 12 Qlees, el **primer ISBN del COinS coincide** con el del hueco, una vez quitados
  guiones y calificadores. El COinS no viene limpio: `84-8431-310-7+(v.+1)`, `84-8431-474-X`,
  `84-609-2712-1`, `978-84-674-4905-1`. [V]
- Comprobado también por el architect en las otras dos listas guardadas: 17 de 17 en
  `search-keyword-frank-miller.html` (incluidos `84-9814-218-0+(v.2)` → `8498142180` y
  `978-84-96874-21-3+(v.1)` → `9788496874213`) y 12 de 12 en `search-quijote.html`. **Total:
  41 de 41 huecos Qlees**; el hueco no aporta nada que el COinS no tenga. [V]
- Los 3 locales de `search-keyword-frank-miller.html` tienen COinS relleno pero no válido
  (`84-8914-219-9`, `1130-9091` dos veces); los 6 de `search-quijote.html` y los 5 de esta
  página, COinS vacío. Ningún caso en las tres listas ni en las dos fichas guardadas con COinS
  válido y hueco local. [V]
- El `biblionumber` de cada resultado está además en el enlace del título
  (`opac-detail.pl?biblionumber=…`, que el parser ya lee) y en la casilla del resultado. [V]
- Reparto local en esta página: 5 de 17 (29 %); en las tres listas del repositorio, 14 de 55
  (25 %). [V] La página `q=batman` del 2026-12-07 (tabla de 6.1) tiene el mismo reparto (12 y
  5); se supone que es esta misma búsqueda y no se cuenta dos veces. [I]

#### 6.10.3 Petición única a `opac-image.pl` (sesión principal, 2026-12-17)
`GET https://catalogo-rbgalicia.xunta.gal/cgi-bin/koha/opac-image.pl?thumbnail=1&biblionumber=1567555`:
| Dato | Valor |
|------|-------|
| Respuesta | HTTP 200, HTTP/1.1, sin redirecciones |
| Cabeceras | Solo `Content-Length`, `Content-Type: image/png; charset=ISO-8859-1` y `Expires` igual a la fecha de la propia petición (caduca al instante); **sin** `Cache-Control`, `ETag` ni `Last-Modified` |
| Cuerpo | 44.950 bytes, PNG de 140 × 215 px; la portada real de la obra (coincide con el título), **sin marca de agua** |
| No probado | Qué devuelve para un registro **sin** portada local; `opac-checklocalresources.pl` |

#### 6.10.4 Código de Koha 18.11 de la comunidad (leído el 2026-12-17)
- `opac/opac-image.pl`: cabeceras con `-type => $mimetype, -expires => '+30m',
  -Content_Length`; con `thumbnail=1` sirve la miniatura; si el registro no tiene imagen (o
  `OPACLocalCoverImages` está desactivada), sirve `C4::Images->NoImage`. [V]
- `C4/Images.pm`, `NoImage`: devuelve una constante, un **GIF de 1 × 1 px de 43 bytes**
  (`GIF89a`), con tipo `image/gif`. `PutImage` guarda siempre **PNG**: la miniatura reducida a
  140 × 200 px como máximo y la imagen grande a 600 × 800. [V]
- `charset=ISO-8859-1` lo añade, probablemente, `CGI.pm` por defecto a cualquier tipo
  (comportamiento conocido de `CGI.pm`, no consultado). [I]
- **Diferencias con lo medido:** `Expires` inmediato en lugar de +30 min, y 215 px de alto
  frente a 200 como máximo. Inferencia: la instancia (personalizada por Xercode) no usa este
  código tal cual; por tanto, que "sin portada" sea el GIF de 43 bytes es solo **probable**.
  [I]

#### 6.10.5 Cómo verificar lo que falta (lo hace el usuario en su navegador, sin la app)
1. **"Sin portada local":** abrir en el navegador de escritorio, con las herramientas de
   desarrollo (pestaña "Red"),
   `https://catalogo-rbgalicia.xunta.gal/cgi-bin/koha/opac-image.pl?thumbnail=1&biblionumber=446564`
   (un registro con hueco Qlees, así que probablemente sin portada local). Anotar tipo y tamaño:
   si es `image/gif` de 43 bytes, la regla de detección propuesta (cuerpo de menos de 1 KB) es
   correcta; si es otra imagen genérica más grande, hay que anotar su tamaño (y, si puede, su
   md5) para detectarla como el relleno de CEGAL.
2. **Cobertura local real:** abrir igual las cuatro de esta página (`961610`, `446580`,
   `1247575`, `446591`) y contar cuántas son portadas reales. Hoy solo hay 1 caso verificado.
3. En total, 5 peticiones del usuario al OPAC, de una en una. Son opcionales: la prueba en el
   dispositivo con la funcionalidad implementada también lo muestra (filas con relleno frente a
   filas con imagen genérica).

#### 6.10.6 `robots.txt` y aviso legal para `opac-image.pl`
- `opac-image.pl`, `opac-detail.pl` y `unapi` **no** están vetados; `opac-search.pl`,
  `opac-checkresources.pl`, `opac-MARCdetail.pl` y otras sí; `Crawl-Delay: 300` y
  `Visit-time: 0200-0745` para `*` (sección 2, verificado 2026-12-04). La app ya no cumple los
  dos últimos (ADR-001). [V]
- El aviso legal de la Rede (6.6) autoriza reutilizar la información del portal citando la
  fuente; no habla de cubiertas ni del catálogo. Los derechos de una imagen que sube una
  biblioteca no están claros (suelen ser de la editorial o del ilustrador). [V] lo que dice;
  [I] la lectura. No hay permiso de la Rede y el usuario no le va a escribir por ahora.
- Propuesta de uso en [ADR-051](adr/ADR-051-portada-local-de-la-rede-por-biblionumber.md)
  (Proposed).

### 6.11 Respaldo por ISBN: `pictures.abebooks.com` (2026-12-21)

Origen: hallazgo del usuario (Batman: Silencio, `8498140625`, sin portada en CEGAL). Uso decidido
en [ADR-052](adr/ADR-052-abebooks-como-respaldo-de-cegal.md) (**Accepted** el 2026-12-21: AbeBooks
solo como respaldo de CEGAL, para filas con ISBN válido). Peticiones: 15 GET del architect con
WebFetch a `pictures.abebooks.com`, 12 a `static.cegal.es` y 2 `curl -sI` de la sesión principal.
**Ninguna al OPAC.** Leyenda: **[V]** verificado, **[I]** inferencia, **[NV]** no verificado.

- **URL** [V]: `https://pictures.abebooks.com/isbn/{isbn13}-us.jpg` (formato que dio el usuario).
  No documentada en ninguna página de AbeBooks; el sufijo `-us` no tiene explicación publicada.
- **Con portada** [V]: 200, `image/jpeg`; Batman: Silencio, 25.767 bytes,
  `cache-control: max-age=630720000,public` (20 años), `expires` en 2046, `last-modified` de
  2013, 0,58 s (sesión principal). Imágenes de unos 255-360 × 385-500 px (estimado a ojo), sin
  marca de agua; al menos 2 de 8 son fotos de un ejemplar (etiqueta de precio, fondo).
- **Sin portada** [V]: 404 con `content-length: 0`, sin cuerpo, 0,50 s; 6 de 6 casos, sin imagen
  genérica ni redirección. [I] Sin frescura informada, OkHttp no lo sirve desde la caché.
- **Cobertura** [V] en los 12 ISBN válidos de `search-batman-caballero-maldito.html`: CEGAL 6,
  AbeBooks 7, las dos juntas 9 (75 %). AbeBooks rescata 4 de 7 huecos de CEGAL medidos (con
  *Os dous de sempre*, Galaxia; Wilson al 95 %: 25-84 %). Muestra pequeña y sesgada. El ISBN mal
  catalogado `9788467449051` da la misma portada ajena en las dos fuentes. Tabla completa en
  ADR-052.
- **Quién y condiciones** [V]: AbeBooks es de Amazon desde 2008 (Wikipedia, fuente de terceros).
  `pictures.abebooks.com/robots.txt` da 404. El "Customer Agreement" (22-7-2021) no habla de
  imágenes ni de acceso automatizado y permite retirar el acceso a su criterio. La licencia de su
  API de afiliados (15-4-2008) prohíbe robots, limita la caché a 24 h y exige enlazar a AbeBooks;
  la app no la usa. Sin permiso de AbeBooks.
- **Privacidad** [I]: cada petición envía a Amazon la IP, el User-Agent y el ISBN; con CEGAL
  primero, solo de las obras que CEGAL no tiene. Misma lectura que 6.9.9 (excepción doméstica en
  uso personal, sin certeza).
- **Plan de salida:** si AbeBooks bloquea, cambia la ruta o pide retirarlas, se apaga
  `ABEBOOKS_COVERS_ENABLED` y se borra la caché de portadas; no se prueban otras rutas.

### 6.12 GIF de CEGAL que `BitmapFactory` no decodifica (2026-12-22)

Origen: *Los reinos silenciosos* (ISBN `9788410287433`, `biblionumber` 2181928) sale sin portada en
la app. Mediciones de la sesión principal (emulador, `curl` y la caché del emulador); el architect
no hizo peticiones. Propuesta en [ADR-053](adr/ADR-053-limpiar-gif-de-cegal-antes-de-decodificar.md)
(**Accepted** el 2026-12-22). Leyenda: **[V]** verificado, **[I]** inferencia, **[NV]** no verificado.

- **Respuesta** [V]: `https://static.cegal.es/imagenes/marcadas/9788410/978841028743.gif` → 200,
  `image/gif`, 74.442 bytes, GIF89a de 266 × 405 px, un fotograma, sin entrelazado, trailer correcto.
  No es el relleno. El interceptor la acepta.
- **Fallo** [V]: Coil 3.6.3 → `IllegalStateException: BitmapFactory returned a null bitmap`
  (`BitmapFactoryDecoder`). El visor de imágenes del emulador sí abre el fichero.
- **Causa probable** [V en el experimento; mecanismo NV]: ~9 KB de extensiones de aplicación
  (`0x21 0xFF`) antes de la imagen: ImageMagick (gamma), Photoshop 8BIM/IPTC y un perfil ICC de
  Adobe. Quitarlas (74.442 → 65.896 bytes) hace que Coil lo decodifique y la portada se vea. Qué
  extensión exacta rechaza el decodificador GIF de Android y en qué versiones no se ha investigado.
- **Frecuencia** [NV]: otros GIF reales de CEGAL de la caché (52-67 KB) traen de 0 a 3
  extensiones y se ven bien. No se sabe cuántas portadas de CEGAL tienen esta forma.
- **Consecuencia** [I]: CEGAL puede servir GIF generados con herramientas distintas (con o sin
  metadatos de Photoshop o ImageMagick). El tamaño "22-87 KB" de 6.9.6 sigue siendo correcto, pero
  "Android decodifica GIF de serie" no basta para todos: un GIF válido con estos bloques puede
  fallar con `BitmapFactory`.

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
| https://static.cegal.es/imagenes/marcadas/9788467/978846744905.gif (un GET con WebFetch: GIF87a, 72,2 KB, portada de Nightwing; 6.9.10) | 2026-12-17 |
| https://www.todostuslibros.com/robots.txt (segunda lectura: `/isbn/` no vetado; `Crawl-delay: 1` para algunos robots con nombre) (6.9.10) | 2026-12-17 |
| https://www.todostuslibros.com/isbn/9788467449051 ("NIGHTWING Nº 02: JUSTICIA VIOLENTA", Dixon / McDaniel, Planeta DeAgostini, 2008) y https://www.todostuslibros.com/isbn/9788498142181 ("SIN CITY 02: MATARÍA POR ELLA", Norma) (6.9.10) | 2026-12-17 |
| https://openlibrary.org/isbn/9788467449051.json (404) y https://www.googleapis.com/books/v1/volumes?q=isbn:9788467449051 (429) (6.9.10) | 2026-12-17 |
| https://developers.google.com/ml-kit/vision/text-recognition/v2/android (artefactos, tamaño, API 23, 16×16 px por carácter, descarga por Play Services) (6.9.10) | 2026-12-17 |
| https://developers.google.com/ml-kit/release-notes (text-recognition 16.0.1 sin cambios desde 2024-08-07; play-services 19.0.2, 2026-10-26; ML Kit común 18.11.1 sube minSdk a 23, 2026-12-08) (6.9.10) | 2026-12-17 |
| https://developers.google.com/ml-kit/terms (2025-05-14: datos y resultados no salen del móvil; métricas de uso a Google; deber de informar) y https://developers.google.com/ml-kit/android-data-disclosure (6.9.10) | 2026-12-17 |
| Búsqueda web sobre Tesseract4Android (4.9.0 en JitPack, según un espejo y un artículo de terceros; no verificado en el repositorio oficial) y sobre los términos de ML Kit GenAI (solo resumen del buscador) (6.9.10) | 2026-12-17 |
| `data/src/test/resources/search-batman-caballero-maldito.html` (`biblionumber=785340`, ISBN `9788467449051`) y `search-keyword-frank-miller.html` (`8498142180` en `712595` y `650234`) (6.9.10) | 2026-12-17 |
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
| `data/src/test/resources/detail-9788415628071.html` y `search-batman-caballero-maldito.html` (guardadas por el usuario; huecos, COinS e ISBN visible) y relectura de `search-keyword-frank-miller.html`, `search-quijote.html` y `detail-1803751.html` (COinS frente a hueco) (6.10) | 2026-12-17 |
| `https://catalogo-rbgalicia.xunta.gal/cgi-bin/koha/opac-image.pl?thumbnail=1&biblionumber=1567555` (una petición de la sesión principal: 200, `image/png`, 44.950 bytes, 140 × 215 px, `Expires` inmediato) (6.10.3) | 2026-12-17 |
| `https://static.cegal.es/imagenes/marcadas/9788415/978841562807.gif` (medición de la sesión principal: 200, `image/gif`, 43.557 bytes) (6.10.1) | 2026-12-17 |
| https://git.koha-community.org/Koha-community/Koha/raw/branch/18.11.x/opac/opac-image.pl (segunda lectura: `-expires => '+30m'`, `NoImage` sin imagen) y https://git.koha-community.org/Koha-community/Koha/raw/branch/18.11.x/C4/Images.pm (`NoImage`: GIF de 1 × 1 px, 43 bytes, `image/gif`; miniatura PNG de 140 × 200 como máximo) (6.10.4) | 2026-12-17 |
| `AbismoDelOlvido1.html`, `AbismoDelOlvido2.html` y `AbismoDelOlvidoBC.html`, guardadas por el usuario (sección 5, paginación y filtro) | 2026-12-30 |
