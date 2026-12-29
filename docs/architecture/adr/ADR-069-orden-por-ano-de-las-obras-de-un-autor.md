# ADR-069: Orden por año de las obras de un autor
- Status: Accepted
- Date: 2026-12-29
- Depends on: ADR-001, ADR-014, ADR-030, ADR-066, ADR-068

## Context
El diseño [mas-de-este-autor.md](../../design/screens/mas-de-este-autor.md), sección 10 (Approved, opción A;
el usuario: "Acepto la A"), permite ordenar la lista de un autor por año: "Más recientes" (por defecto) o "Más
antiguas". Cambiar el orden vuelve a pedir la lista y la muestra desde arriba; la elección no se recuerda.

Choca con [ADR-066](ADR-066-obras-de-un-autor.md), punto 5: "el de la web (relevancia). No se envía
`sort_by`". Hay que decidir quién ordena: el catálogo o la app.

Verificado (2026-12-29):
- El desplegable de orden de la página guardada de `an:109788` ofrece `pubdate_dsc` ("novos a vellos") y
  `pubdate_asc` ("vellos a novos").
- El usuario comprobó en el navegador que `sort_by=pubdate_dsc` ordena por año.
- El usuario abrió en el navegador el enlace con `sort_by=pubdate_asc`: "el enlace funciona".
- En el código de Koha 18.11, la redirección con un único resultado no depende de `sort_by`; la paginación
  de la web repite `sort_by` en cada enlace.
- En ese mismo código, con el buscador Zebra y registros MARC21, el año por el que se ordena sale del campo
  de control 008. La app muestra otro dato: la fecha del pie de imprenta (COinS).

Sin verificar:
- Los dos órdenes con más de una página, y el número de obras con cada uno.
- Qué buscador y qué formato de registro usa la Rede, y dónde quedan las obras sin año.

## Options considered
### Option A - Ordena el catálogo, con `sort_by` (recomendada)
La app envía `pubdate_dsc` o `pubdate_asc` en todas las páginas y muestra las obras como llegan.
- Pros: el orden es correcto también con más de 20 obras; las mismas peticiones que hoy al abrir la lista;
  poco código; es lo que hace la web.
- Cons: una petición por cada cambio de orden; el orden puede no coincidir con el año de la tarjeta en
  alguna obra.
- Impact: sustituye el punto 5 de ADR-066; la operación del repositorio gana un parámetro.

### Option B - Ordena la app lo ya cargado
- Pros: cambiar el orden no cuesta peticiones; coincide con el año de la tarjeta.
- Cons: con más de 20 obras el orden es falso hasta cargar todas; hay que interpretar textos como "[2007]",
  "D.L. 2005" o "2006-2007"; contradice el diseño, que vuelve a pedir la lista.
- Impact: lógica nueva de lectura del año (`contracts.md`, debate 4, lo dejó como texto).

### Option C - La app pide todas las páginas y ordena
- Pros: orden correcto y número real desde el principio.
- Cons: muchas peticiones seguidas con autores prolíficos, contra ADR-001; espera larga; la misma lectura
  de años que B.
- Impact: contradice la carga por páginas de ADR-014.

## Decision
**Opción A**, la recomendada por el architect. Pregunta: "¿aceptas ADR-069?", junto con la prueba del enlace
`sort_by=pubdate_asc`. Respuesta del usuario, transmitida literalmente por la sesión principal (2026-12-29):
**"acepto ADR-069, el enlace funciona"**.

## Consequences
- Sustituye solo el punto 5 de ADR-066. La búsqueda normal no cambia: sigue sin enviar `sort_by`.
- **Un único resultado:** igual que hoy, dos peticiones y "1 obra" (ADR-030, ADR-068). Sin control de orden,
  así que no se repite.
- **Páginas:** cada página lleva el mismo `sort_by`. Al cambiar el orden se cancela la carga en curso y se
  empieza por la primera página; nunca se mezclan páginas de dos órdenes.
- **Número:** cambiar el orden no debería cambiarlo. Con una lista de varias páginas vuelve el anunciado
  hasta llegar al final, como pide el diseño.
- **Riesgo aceptado:** con muchas obras del mismo año, el catálogo podría repetir u omitir alguna entre
  páginas. Las repetidas se descartan (ADR-066); una omitida no se puede detectar.
- **Riesgo aceptado:** una obra puede parecer fuera de sitio si sus dos fechas no coinciden. La app no lo
  corrige.
- **Comprobación previa a W8, superada** por el usuario en su navegador, con
  `https://catalogo-rbgalicia.xunta.gal/cgi-bin/koha/opac-search.pl?idx=&q=an:109788&branch_group_limit=branch:BC&sort_by=pubdate_asc`.
  No informó de ninguna prueba con más de 20 obras: queda para la comprobación manual 4 de W8.
- Sin dependencias ni versiones nuevas. Paso W8 de `ui-models.md`, 7.16.

## Sources
| Fuente | Dato | Fecha |
|--------|------|-------|
| `data/src/test/resources/obras-an-109788.html` | Valores del desplegable de orden; 13 obras con fechas entre 2001 y 2012, algunas como "2006-2007." o "D.L. 2005." | 2026-12-29 |
| Prueba del usuario en el navegador, comunicada por la sesión principal: "he probado el enlace y ordena por año." | `pubdate_dsc` | 2026-12-29 |
| Prueba del usuario en el navegador, comunicada por la sesión principal: "el enlace funciona" | `pubdate_asc`, con `an:109788` (13 obras) | 2026-12-29 |
| https://git.koha-community.org/Koha-community/Koha/raw/branch/18.11.x/opac/opac-search.pl | La redirección depende del total y del formato, no de `sort_by`; `sort_by` se pasa a la paginación. Leído con un resumidor | 2026-12-29 |
| https://git.koha-community.org/Koha-community/Koha/raw/branch/18.11.x/C4/Search.pm | `pubdate_asc` y `pubdate_dsc` son órdenes ascendente y descendente del mismo índice; un valor desconocido se ignora sin error. Leído con un resumidor | 2026-12-29 |
| https://git.koha-community.org/Koha-community/Koha/raw/branch/18.11.x/etc/zebradb/marc_defs/marc21/biblios/biblio-koha-indexdefs.xml | El índice de orden `pubdate:s` sale del campo 008, posiciones 7 a 10. Es el código de la comunidad: la instalación de la Rede puede diferir | 2026-12-29 |
