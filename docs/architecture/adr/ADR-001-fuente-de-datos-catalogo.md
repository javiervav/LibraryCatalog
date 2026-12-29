# ADR-001: Fuente de datos del catálogo
- Status: Accepted (búsqueda solo por título sustituida por ADR-032; rutas ampliadas por ADR-060 con `opac-shelves.pl`, lista 681; "solo a petición del usuario" sustituido en parte por ADR-061: consulta diaria del RSS al abrir la app)
- Date: 2026-12-04
- Depends on: —

## Context
La app necesita dos operaciones sobre el catálogo de la Rede de Bibliotecas de Galicia
(Koha OPAC, `https://catalogo-rbgalicia.xunta.gal`):

1. Búsqueda por título limitada a la Biblioteca González Garcés.
2. Detalle de un registro bibliográfico con su disponibilidad en esa biblioteca.

La spec propone `opac-search.pl` y `opac-detail.pl`, que devuelven HTML, y pide validar
si existen formatos alternativos. Es la primera decisión porque condiciona la capa de
datos, el cliente HTTP, el parseo y los riesgos de mantenimiento.

Hechos verificados el 2026-12-04:

- `robots.txt` del OPAC, para `User-Agent: *`:
  - `Disallow: /cgi-bin/koha/opac-search.pl`
  - También vetados: `opac-showmarc.pl`, `opac-MARCdetail.pl`, `opac-ISBDdetail.pl`,
    `opac-detailprint.pl` y otros.
  - `opac-detail.pl` **no** está vetado.
  - Declara `Crawl-Delay: 300` y `Visit-time: 0200-0745`. Son extensiones no estándar,
    fuera de RFC 9309.
- RFC 9309 se aplica a rastreadores ("automated clients") y sus reglas "are not a form of
  access authorization".
- `GET /api/v1/` del OPAC devuelve **HTTP 404**, así que la API REST de Koha no parece
  expuesta públicamente.
- En la portada del OPAC no hay enlaces a condiciones de uso, aviso legal, API, Z39.50,
  SRU ni OAI-PMH. El único RSS visible es el de noticias (`opac-news-rss.pl`).
- La interfaz del OPAC está en gallego por defecto, con castellano (`es-ES`) e inglés.

Supuestos no verificados:

- La herramienta de consulta descartó la cabecera HTML de la portada. Por eso **no se ha
  podido comprobar** si existen enlaces OpenSearch o unAPI, ni la versión de Koha.
- Que la API REST no esté publicada en otra ruta.
- Que una app que busca solo a petición del usuario no se considere un rastreador. Es una
  interpretación, apoyada por precedentes como los "user-triggered fetchers" de Google.

Decisión de producto del usuario (2026-12-04): acepta usar `opac-search.pl` **solo a
petición del usuario**, asumiendo el riesgo de bloqueo. La app debe estar disponible de
día, así que no puede atenerse a `Visit-time`.

## Options considered

### Option A - HTML del OPAC (`opac-search.pl` + `opac-detail.pl`)
La app hace peticiones HTTP a las páginas públicas del OPAC y extrae los datos del HTML.

- Pros:
  - Es la única vía verificada que da búsqueda y detalle hoy.
  - No requiere infraestructura propia.
  - Ofrece los mismos datos que ve un usuario en el navegador.
- Cons:
  - Contraviene el `Disallow` de `opac-search.pl` (riesgo aceptado por el usuario).
  - Es frágil ante cambios de plantilla del OPAC, un riesgo ya identificado en la spec.
  - Hay que fijar el idioma de la interfaz del OPAC para obtener textos estables
    (gallego/castellano).
- Impacto:
  - Requiere decidir más adelante la librería de parseo HTML y el cliente HTTP.
  - La capa de datos debe aislar el parseo para que un cambio de plantilla solo afecte a
    un sitio.
  - Si la disponibilidad no aparece en la lista de resultados, habría que pedir el
    detalle de cada resultado, con más peticiones. Eso queda pendiente de verificar.

### Option B - API REST pública de Koha (`/api/v1/public/...`)
- Pros:
  - JSON estructurado, contrato estable y versionado.
  - No depende de la plantilla HTML.
- Cons:
  - Responde HTTP 404 en este servidor: no está disponible.
  - Incluso donde existe, no consta una ruta pública de búsqueda.
- Impacto: inviable hoy. Se podría reconsiderar con un ADR nuevo si la Rede la habilita.

### Option C - Backend intermedio propio
Un servidor propio consulta el OPAC, cachea y ofrece una API a la app.

- Pros:
  - Aísla la app de los cambios de plantilla, porque el parser se actualiza sin publicar
    una versión nueva de la app.
  - Permite cachear y reducir peticiones al OPAC.
- Cons:
  - Exige infraestructura, coste y mantenimiento.
  - Desproporcionado para uso personal.
  - Las peticiones salen de una sola IP, que es más fácil de bloquear y se parece más a
    un rastreador.
  - Cachear y trabajar sin conexión están fuera de la v1.
- Impacto: añade un sistema fuera del alcance del proyecto.

### Option D - Esperar a un canal oficial de la Rede
- Pros: es la vía legítima y sin riesgo.
- Cons:
  - Bloquea la v1 por tiempo indefinido.
  - No hay garantía de respuesta.
- Impacto: ninguna decisión técnica posterior puede avanzar.

**Recomendación del architect: Option A**, con estas medidas de contención:

- Peticiones solo iniciadas por el usuario, nunca en segundo plano ni precargadas.
- Un User-Agent que identifique la app.
- Debounce o envío explícito de la búsqueda.

En paralelo, contactar con la Rede para pedir permiso o una API. Incertidumbre principal:
la estabilidad de la plantilla HTML y la reacción del operador.

## Decision
Se adopta la **Option A**: la app obtiene los datos de las páginas HTML públicas del OPAC.

- Búsqueda: `opac-search.pl`.
- Detalle: `opac-detail.pl`.
- Las peticiones se hacen **solo a petición del usuario**, nunca en segundo plano, de
  forma masiva ni precargadas.

Motivo: es la única vía verificada que cubre el alcance de la v1. La API REST no está
expuesta, un backend propio es desproporcionado y esperar a un canal oficial bloquea la
v1. El usuario asume explícitamente el riesgo derivado del `Disallow` de
`opac-search.pl` (aprobado el 2026-12-04).

## Consequences
Beneficios:
- La v1 es viable sin infraestructura propia.
- La app muestra los mismos datos que el OPAC en el navegador.

Costes aceptados:
- Riesgo de bloqueo por parte del operador.
- Fragilidad ante cambios de plantilla HTML.
- Dependencia de textos de la interfaz del OPAC (idioma).

Obligaciones para el diseño técnico:
- El parseo HTML queda aislado en la capa de datos, detrás de contratos de dominio, para
  que un cambio de plantilla solo afecte a ese punto.
- Los errores de parseo, o una estructura inesperada, se tratan como un error de la
  fuente que el usuario puede ver y reintentar, nunca como un fallo de la app.

Si la Rede publica una API o responde a una solicitud de permiso, la decisión se revisa
con un ADR nuevo que sustituya a este.

Seguimientos:

- Verificar la estructura del HTML de resultados:
  - Si incluye disponibilidad por biblioteca.
  - Cómo funciona la paginación.
  - Si `branch:BC` corresponde a la Biblioteca González Garcés.
- ADR sobre la política de peticiones al OPAC: User-Agent, ausencia de tráfico en segundo
  plano, debounce, timeouts e idioma de la interfaz.
- ADR sobre el cliente HTTP y la librería de parseo HTML.

## Sources
| Fuente | Dato | Fecha de consulta |
|--------|------|-------------------|
| https://catalogo-rbgalicia.xunta.gal/robots.txt | Disallow de opac-search.pl y otros; Crawl-Delay 300; Visit-time 0200-0745 | 2026-12-04 |
| https://catalogo-rbgalicia.xunta.gal/api/v1/ | HTTP 404 | 2026-12-04 |
| https://catalogo-rbgalicia.xunta.gal/ | Interfaz en gallego, índices de búsqueda, sin condiciones de uso ni API enlazadas (cabecera HTML no inspeccionada) | 2026-12-04 |
| https://rbgalicia.xunta.gal/gl/catalogo-da-rede-de-bibliotecas-publicas-de-galicia | URL oficial del OPAC | 2026-12-04 |
| https://www.rfc-editor.org/rfc/rfc9309.html | Alcance del protocolo robots.txt (rastreadores); no es autorización de acceso | 2026-12-04 |
| https://developers.google.com/crawling/docs/crawlers-fetchers/google-user-triggered-fetchers | Precedente: las peticiones iniciadas por usuarios suelen ignorar robots.txt | 2026-12-04 |
| https://api.koha-community.org/ y https://lists.koha-community.org/pipermail/koha-devel/2020-June/045800.html | Rutas públicas de la API REST de Koha y preferencia RESTPublicAnonymousRequests (vía resultados de búsqueda, no la spec OpenAPI completa) | 2026-12-04 |
