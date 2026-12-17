# ADR-050: ISBN de portada: el ISBN de la obra, no el hueco Qlees (sustituye en parte a ADR-048, punto 7)
- Status: Accepted
- Date: 2026-12-17
- Depends on: ADR-046, ADR-048

## Context
Fallo visto por el usuario en su dispositivo, con la rama `feature/covers` (pasos C1 a C8)
implementada. Palabras del usuario, transmitidas literalmente por la sesión principal
(2026-12-17):
- "Encontré un error mostrando las imágenes. En el detalle de una obra se muestra el isbn
  978-84-15628-07-1. No se está mostrando la imagen. En cambio, con la url
  https://static.cegal.es/imagenes/marcadas/9788415/978841562807.gif se ve que sí existe"
- "No tiene más sentido leer el isbn de la obra y ya está? Es lo que necesito en la url de
  las imágenes"
- "En la lista, no tengo el dato isbn?"

ADR-048 (Accepted), punto 7, fijó como **único** origen del ISBN de portada el hueco Qlees
que el servidor escribe en el HTML (`span[id^=qlees-thumbnail]` en la lista y en
`div#bookcover` en la ficha), con este motivo: "así la lista y la ficha muestran la misma
imagen y no se piden portadas de ISBN que el propio servidor considera no válidos". Apoyaba
esa elección una regla **supuesta** de `koha-opac.md`, 6.1 ("Qlees si el registro tiene ISBN
válido"), que hoy se ha demostrado falsa.

Hechos (detalle en `koha-opac.md`, 6.10; leídos por el architect en el HTML guardado, sin
peticiones al OPAC):
- Ficha `biblionumber=1567555`: hueco **local**, ningún hueco Qlees, COinS con `rft.isbn`
  vacío y ISBN visible `978-84-15628-07-1.` en `span.results_summary.isbn`. El parser ya lo
  lleva a `BookDetailDto.isbns` (si el COinS está vacío, toma el ISBN visible), y la ficha lo
  muestra; pero `coverIsbn` sale solo del hueco, que es `null`. [V]
- El ISBN es válido (dígito de control 1) y la URL de CEGAL devuelve una portada real
  (200, `image/gif`, 43.557 bytes; medición de la sesión principal). [V]
- En las tres listas guardadas, el **primer ISBN del COinS** de cada resultado coincide con
  el del hueco Qlees en **41 de 41** huecos (quitando guiones y calificadores). [V]
- El COinS no viene limpio: `84-8431-310-7+(v.+1)`, `84-9814-218-0+(v.2)`, `84-8431-474-X`;
  tras decodificar la URL, el primer ISBN va seguido de un espacio y un calificador. [V]
- Ningún resultado de las tres listas tiene COinS válido y hueco local: en la lista, leer el
  COinS da **la misma** cobertura que leer el hueco. [V]
- La lista **no** tiene el ISBN de 1567555 en ningún sitio (respuesta a "En la lista, no
  tengo el dato isbn?": no). [V]

Por qué ahora: es el fallo que el usuario ha visto y la rama no se fusiona hasta su prueba
(ADR-046, condición c). Esta decisión **no depende** de ADR-051 (portada local por
`biblionumber`) y se puede implementar antes.

## Options considered

### Option A - El ISBN de la obra: COinS en la lista; `isbns` del detalle en la ficha; sin leer el hueco (recomendada)
- **Lista:** se guarda en `SearchResultDto` la lista de valores `rft.isbn` del COinS (el
  parser ya lo lee para autores y año, `parseCoins`); el ISBN de portada es el **primer
  valor válido**.
- **Ficha:** el ISBN de portada es el primer valor válido de `BookDetailDto.isbns`, que hoy ya
  es "los `rft.isbn` del COinS o, si no hay, el ISBN visible". Sin cambio en el parser de la
  ficha.
- **Extracción del primer ISBN** de cada valor (función pura nueva): se recortan espacios y
  se toman los caracteres iniciales que sean dígitos, `-`, `X` o `x`, hasta el primero que no
  lo sea (`"84-8431-310-7 (v. 1)"` → `"84-8431-310-7"`; `"978-84-15628-07-1."` →
  `"978-84-15628-07-1"`). Después, la validación y la normalización de ADR-048, punto 7, **sin
  cambios** (`normalizeCoverIsbn`).
- **El hueco Qlees se deja de leer:** se retiran `coverSlotIsbn` de los dos DTO y su lectura
  en los dos parsers.
- Pros: una sola regla y un solo dato, el que el usuario ve en pantalla ("el isbn de la
  obra"); arregla el caso de 1567555; en la lista la cobertura no cambia (41 de 41); quita
  código (la lectura del hueco) en lugar de añadirlo.
- Contras: la lista y la ficha pueden mostrar distinto para la misma obra (1567555: relleno en
  la lista, portada en la ficha), porque la lista no tiene su ISBN. El motivo de ADR-048 para
  el hueco ("misma imagen en lista y ficha") deja de cumplirse en esos casos. Se pedirá a CEGAL
  alguna portada de un ISBN que el servidor no usa para Qlees (como la de 1567555); el riesgo
  es el mismo de cualquier ISBN.
- Impacto: sustituye en parte a ADR-048 (punto 7, "Origen"); validación, normalización, URL,
  interruptor y el resto de ADR-048 no cambian. Cambia `contracts.md` 3d (campos internos de
  `:data`; **ningún contrato público**: `coverIsbn` sigue igual en `:domain` y en la UI).

### Option B - Como A, y el hueco Qlees como respaldo
Se lee el COinS y, si no da un ISBN válido, el `class` del hueco Qlees.
- Pros: cubre un hipotético caso de hueco Qlees con COinS inválido.
- Contras: ese caso no aparece en 41 de 41 huecos; dos lecturas y dos fuentes que mantener
  para nada medible.
- Impacto: como A, conservando `coverSlotIsbn`.

### Option C - Solo arreglar la ficha (hueco y, si no hay, `isbns`)
La lista sigue con el hueco; la ficha añade `isbns` como respaldo del hueco.
- Pros: el cambio más pequeño para el fallo visto.
- Contras: dos reglas distintas (lista por hueco, ficha por hueco o ISBN); no es lo que pide
  el usuario ("leer el isbn de la obra y ya está").
- Impacto: como A, solo en la ficha.

### Option D - Como A, y en la ficha, además, el ISBN visible aunque el COinS traiga valores
Si ningún `rft.isbn` es válido (por ejemplo, un ISSN en el campo ISBN), se mira también el
ISBN visible.
- Pros: algún caso más, en teoría.
- Contras: sin ningún caso medido; el parser de la ficha tendría que guardar el ISBN visible
  aparte de `isbns`.
- Impacto: un campo más en `BookDetailDto`.

## Recomendación del architect
**Option A.** Es lo más simple y conservador: un solo dato (el ISBN de la obra que ya se
muestra), una sola regla en lista y ficha, ningún cambio de contrato público, la misma
validación de ADR-048 y menos código. La diferencia entre lista y ficha para obras como
1567555 es consecuencia de que la lista no tiene ese ISBN; si el usuario quiere cubrirla, es
la decisión aparte de ADR-051.

Incertidumbre: que el COinS y el hueco coincidan en otras búsquedas (41 de 41 en tres páginas,
muestra pequeña); que todos los calificadores vayan **detrás** del ISBN (es lo único visto;
si alguno fuera delante, ese resultado quedaría sin portada, sin error).

## Decision
**Option A**, aceptada por el usuario el 2026-12-17. Palabras del usuario, transmitidas
literalmente por la sesión principal: "Acepto ADR-050, haz C9".

- **Origen del ISBN de portada** (sustituye a ADR-048, punto 7, solo en el "Origen"): el primer
  ISBN válido de la obra. En la lista, los valores `rft.isbn` del COinS de cada resultado
  (`SearchResultDto.isbns`); en la ficha, `BookDetailDto.isbns` (COinS o, si está vacío, el ISBN
  visible), sin cambios en su parser.
- De cada valor se toma el primer ISBN (`firstIsbnCandidate`) y se valida y normaliza con
  `normalizeCoverIsbn` de ADR-048, sin cambios. El primer valor que dé un ISBN-13 válido es el
  `coverIsbn`; si ninguno lo da, o el interruptor está apagado, `null`.
- El hueco Qlees deja de leerse: fuera `coverSlotIsbn` de los dos DTO y su lectura en los dos
  parsers.
- Sin cambio de contrato público: `coverIsbn` en `:domain` y en la UI sigue igual (solo cambia
  su comentario). Validación, normalización, URL, interruptor y el resto de ADR-048 no cambian.
- ADR-051 (portada local por `biblionumber`) sigue Proposed y no forma parte de esta decisión.
- Se implementa en el paso C9 (`ui-models.md`, 7.8.1).

Corrección del architect al pasar a Accepted (cálculo, no decisión): en la tabla de casos de
`contracts.md`, `84-8431-474-X` da `9788484314745`; el valor `9788484314749` escrito en el plan
estaba mal calculado.

## Consequences
Si se acepta A:
- **Documentos:** `contracts.md` 3d (pasa a vigente la parte "ADR-050" de 3d.1),
  `conventions.md` (la fila "El ISBN de portada sale solo del hueco…" se sustituye por "el
  primer ISBN válido de la obra: COinS en la lista, `isbns` en la ficha"), `modules.md` si
  cita el hueco, `ui-models.md` 7.8 (paso C9 pasa a LISTO). README: ADR-048 pasa a "Accepted
  (punto 7, origen del ISBN, sustituido por ADR-050)".
- **Developer:** una tarea, el paso C9 (`ui-models.md`, 7.8.1), independiente de ADR-051. Toca
  código ya hecho en C3 y C4 (parser y conversiones de `:data`); no toca `:domain` ni
  `:presentation`.
- **Prueba del usuario:** la ficha de "Batman: caballero maldito" muestra la portada de CEGAL;
  en la lista, esa fila sigue con el relleno propio (salvo que se acepte ADR-051).
- **Tests:** con los dos HTML nuevos, ya añadidos al índice de git por el usuario; el developer
  los incluye sin modificarlos en el commit de C9.

## Sources
| Fuente | Dato verificado | Fecha de consulta |
|--------|-----------------|-------------------|
| `data/src/test/resources/detail-9788415628071.html` | Hueco `local-thumbnail-preview` (`class="1567555"`), COinS `rft.isbn=` vacío, `span.results_summary.isbn` = `978-84-15628-07-1.` | 2026-12-17 |
| `data/src/test/resources/search-batman-caballero-maldito.html` | 12 huecos Qlees con COinS relleno y coincidente; 5 locales con COinS vacío | 2026-12-17 |
| `data/src/test/resources/search-keyword-frank-miller.html`, `search-quijote.html`, `detail-1803751.html` | 17 de 17 y 12 de 12 coincidencias COinS-hueco; locales con COinS inválido o vacío; ficha con COinS `978-84-322-3637-2` | 2026-12-17 |
| `data/src/main/.../BookDetailParser.kt`, `SearchResultsParser.kt`, `CoverRules.kt`, `BookDetailConversions.kt` (código del repositorio, rama `feature/covers`) | `isbns` = COinS o ISBN visible; `coverIsbn = coverIsbnFor(coverSlotIsbn)`; `parseCoins` decodifica la URL | 2026-12-17 |
| Medición de la sesión principal en `static.cegal.es` (`9788415/978841562807.gif`) | 200, `image/gif`, 43.557 bytes, no es el relleno | 2026-12-17 |
| `koha-opac.md`, 6.1 (corregida) y 6.10 | Regla de huecos falsa y regla corregida (supuesta) | 2026-12-17 |
