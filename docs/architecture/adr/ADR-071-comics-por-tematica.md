# ADR-071: De dónde salen los cómics de una temática
- Status: Accepted (punto 2, "un `limit` de género", sustituido en parte por ADR-078: un segundo género solo para el origen)
- Date: 2026-12-30
- Depends on: ADR-001, ADR-007, ADR-014, ADR-030, ADR-066, ADR-069

## Context
El diseño [explorar.md](../../design/screens/explorar.md) (Approved) añade 14 temáticas de cómic. Cada una
abre la lista de sus obras en la Biblioteca González Garcés, las más populares primero. Hay que decidir
cómo se le pide al catálogo "los cómics de terror", cómo se garantiza que sean cómics y quién ordena.

El catálogo clasifica cada obra con uno o varios **géneros** ("Cómic de terror"), en castellano o en gallego y, a
veces, con varias grafías. Se pueden pedir por el **código** de la materia (`an:417024`) o por el **nombre** del
género, como hace el filtro "Xénero" de la web. El idioma del nombre es el de la clasificación, no el de la obra.

Comprobado por el usuario en su navegador (2026-12-30, comunicado por la sesión principal):

| Consulta | Resultado |
|----------|-----------|
| `q=*` con `limit=branch:BC` y `limit=index-term-genre.raw:{nombre}`, por popularidad | Funciona. "Cómic de terror", 160; "Cómic de superhéroes", 311; "Banda deseñada de terror", 31 |
| Dos o tres `limit` de género a la vez | Se combinan con "y": terror 31, superhéroes 153. Las 31 obras en gallego de terror ya están entre las 160 |
| Un `limit` con `OR` dentro | Nada |
| `q=index-term-genre.raw:"{nombre}"`, solo o con `OR` | Cero resultados |
| `limit=index-term-genre:` (sin `.raw`) | Error |
| Prefijo `mc-` | Sin comillas, 160 (no concluyente); con comillas, 225 (no puede ser correcto) |
| `offset=20` | Funciona; probado con varios `limit` de género (153 obras) |
| Códigos: `an:515783 OR an:405389` (superhéroes) | 159 obras |

El nombre solo funciona **codificado como lo escribe la web**: en Latin-1 y vuelto a codificar
(`C%25F3mic%2520de%2520terror`).

Comprobado en las páginas guardadas por el usuario: `Generos.html` contiene los 14 nombres en castellano, con su
grafía exacta; solo se conocen códigos para 5 temáticas.

`robots.txt` veta `opac-search.pl` a los robots (consultado el 2026-12-30, sin cambios). ADR-001 acepta usarlo
solo a petición del usuario.

## Options considered
### Option A - Un solo nombre de género por temática, en castellano
- Pros: probada; una petición por página; hay nombre para las 14; el nombre dice "Cómic"; más obras que con
  códigos (superhéroes, 311 frente a 159).
- Cons: puede quedar fuera algún cómic etiquetado solo de otra forma (en gallego o con otra grafía). No se sabe
  cuántos; en terror no falta ninguno de los 31 en gallego.
- Impact: una operación nueva en `CatalogRepository`. Misma ruta y mismo parser.

### Option B - Por códigos de materia
- Pros: probada; admite varios códigos con `OR`.
- Cons: pierde obras (superhéroes, 159 frente a 311); faltan los códigos de 9 temáticas; el código puede ser el
  tema de un libro sobre cómics, no su género.

### Option C - Todas las grafías en una consulta
Era la recomendación inicial. **Descartada: no funciona** en ninguna de las formas probadas.

### Option D - Una petición por grafía, unidas en la app
- Pros: no perdería obras.
- Cons: el doble o el triple de peticiones, y la app tendría que mezclar órdenes y páginas y quitar repetidas. No
  compensa.

## Decision
**Opción A: un solo nombre de género en castellano por temática.** Aceptada por el usuario el 2026-12-30. Pregunta
de la sesión principal: "¿Aceptas ADR-071 con un solo nombre por categoría, ADR-072 y ADR-073? Si es que sí, escribe
«acepto ADR-071, ADR-072 y ADR-073»". Respuesta literal, transmitida por la sesión principal: "acepto ADR-071,
ADR-072 y ADR-073". Antes se le explicó que puede quedar fuera algún cómic etiquetado solo de otra forma.

1. **Nombres fijos en la app**, uno por temática, en `:data` (`contracts.md`, 4f). La sintaxis y la codificación de
   Koha no salen de ahí.
2. **Consulta:** `q=*`, `limit=branch:BC`, un `limit` de género, `sort_by` y `offset`.
3. **Solo cómics:** lo garantiza el nombre del género. Depende de cómo catalogue la biblioteca. Incluye cómics
   infantiles.
4. **Orden:** ordena el catálogo, como en ADR-069. `popularity_dsc` por defecto, más los dos de año. "Más populares"
   solo se ofrece aquí, no en las obras de un autor.
5. **Si el catálogo renombra un género:** la temática pierde obras o queda vacía, sin error. Se corrige actualizando
   la app.
6. **Peticiones:** una al tocar una casilla, una por página y una por cambio de orden. Ninguna al abrir Explorar.
7. **Un único resultado y obras repetidas:** como en ADR-030 y ADR-066.

## Consequences
- Amplía contratos públicos: `ComicThemeModel`, `BookOrderModel.MOST_POPULAR`, `getComicsByTheme` y su caso de
  uso (`contracts.md`, 3g).
- ADR-066 y ADR-069 no cambian: las obras de un autor se siguen pidiendo igual.
- **Sin probar:** el orden por año con esta consulta. Se comprueba en el móvil (`ui-models.md`, 7.18). Si falla, se
  para y se pregunta al usuario.
- **Riesgo:** muchas obras comparten popularidad. Entre páginas puede repetirse alguna (se descarta) u omitirse (no
  se detecta), como en ADR-069.
- Entra en el repositorio solo el fragmento de géneros de `Generos.html`, sin datos de sesión, para probar que cada
  nombre de la app existe tal cual.
- El usuario actualiza `spec.md`: función nueva y consulta por género.
- Sin dependencias, versiones ni permisos nuevos. Paso E2 de `ui-models.md`, 7.18.

## Sources
| Fuente | Dato | Fecha |
|--------|------|-------|
| Pruebas del usuario en el navegador, comunicadas por la sesión principal | La tabla de Context | 2026-12-30 |
| `Generos.html`, guardada por el usuario (carpeta Descargas) | Grafía de los 14 nombres; enlace `index-term-genre.raw` y su codificación | 2026-12-30 |
| `SuperheroesPopularity.html`, ídem | Paginación, `popularity_dsc` en el desplegable, filas con la estructura habitual | 2026-12-30 |
| `Terror.html`, `Manga.html`, `European.html` y `detail-9788415628071.html` | Nombre de cada código conocido | 2026-12-30 |
| https://git.koha-community.org/Koha-community/Koha/raw/branch/18.11.x/Koha/SearchEngine/Elasticsearch/QueryBuilder.pm (leído con un resumidor) | "Popularidad" ordena por `issues` (préstamos). Según este código, la consulta en `q` debía funcionar; en la Rede no funciona | 2026-12-30 |
| https://catalogo-rbgalicia.xunta.gal/robots.txt (leído con un resumidor) | Ocho rutas vetadas, `opac-search.pl` entre ellas; 300 s entre peticiones; de 2:00 a 7:45 | 2026-12-30 |
