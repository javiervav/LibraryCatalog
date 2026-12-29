# ADR-060: Fuente de las novedades de cómic: lista pública 681 y su RSS
- Status: Accepted
- Date: 2026-12-29
- Depends on: ADR-001, ADR-005, ADR-007, ADR-011, ADR-014, ADR-050

## Context
El diseño [novedades-comic.md](../../design/screens/novedades-comic.md) está Approved ("M2, apruebo
el diseño"). Muestra los cómics de la lista pública 681 del OPAC y avisa de los no vistos. ADR-001
solo autoriza `opac-search.pl` y `opac-detail.pl` (y ADR-051, `opac-image.pl`), así que hace falta
decidir de dónde salen los datos. Cuándo se piden sin acción del usuario es otra decisión: ADR-061.

Hechos verificados el 2026-12-29 (detalle en `koha-opac.md`, sección 5b):
- **Lista en HTML** (páginas guardadas por el usuario): 20 filas por página, 5 páginas, con
  identificador, título, autor e ISBN. Sin total, sin fechas. Los enlaces de página usan `page=N`,
  desde 1.
- **RSS** (guardado por el usuario): 83 obras en una sola respuesta, con enlace a la ficha. Sin ISBN
  ni fechas. Va de la más antigua a la más reciente: sus 20 últimas son, al revés, las 20 de la
  primera página de la lista descendente.
- En el código de Koha 18.11 el RSS no se pagina. Una lista inexistente o privada da un aviso de error
  en la propia página.
- `robots.txt` no veta `opac-shelves.pl`. Sí declara `Crawl-Delay: 300` y `Visit-time: 0200-0745`.
- Un `curl` de la sesión principal al RSS recibió **HTTP 500** con una página de redirección de un
  filtro. El navegador del usuario sí lo obtiene.

**No verificado:** por qué respondió 500; si el cliente de la app recibe el RSS o la lista; si el HTML
sin sesión iniciada es igual al guardado, que tenía la sesión del usuario; y el HTML de la lista vacía
o retirada en la plantilla de la Rede.

## Options considered
### Option A - Lista HTML para la pantalla y RSS para detectar novedades (recomendada)
- Pros: el RSS da todos los identificadores y el total con una sola petición; la lista da ISBN y
  autor. Es lo que describe el diseño.
- Cons: dos formatos que mantener. Depende de que el filtro deje pasar al cliente de la app.
- Impact: amplía las rutas de ADR-001 con `opac-shelves.pl`, solo para la lista 681.

### Option B - Solo la lista HTML
La detección lee la primera página de la lista. Es nueva la obra desconocida que está antes de la
última conocida de esa página.
- Pros: un solo formato y una ruta menos que pueda fallar.
- Cons: como mucho detecta 20 obras por consulta, no da el total ("83 cómics") y cada consulta descarga
  una página HTML entera en lugar de un listado.
- Impact: la cabecera quedaría en "Cómic de adultos", un estado que el diseño ya prevé.

### Option C - Solo el RSS
- Pros: una sola petición para todo.
- Cons: sin ISBN no hay portadas, salvo pidiendo la ficha de cada obra, y recorta los subtítulos.
- Impact: contradice el diseño. Descartable.

## Recomendación del architect
**Opción A, con la B como plan B aceptado de antemano**, para no parar el bloque si falla solo el RSS.

**Comprobación previa (paso N0), antes de escribir código definitivo.** Una versión de prueba que no se
commitea, instalada en el móvil del usuario. Al abrirla él, hace **dos peticiones** con el
`OkHttpClient` real de la app (User-Agent propio, `language=es-ES`, sin cookies): el RSS y la primera
página de la lista. Solo registra el código HTTP, el tipo de contenido, el tamaño, si está la
estructura esperada y cuántas obras hay. No registra el contenido.

| RSS | Lista | Qué se hace |
|-----|-------|-------------|
| Válido | Válida | Opción A |
| Falla | Válida | **Plan B:** opción B |
| Válido | Falla | Parar: sin la lista no hay portadas. Decide el usuario |
| Falla | Falla | **Parar el bloque.** Pedir acceso a la Rede o dejar la función en espera |

Si falla, se puede repetir una vez otro día, por si fuera puntual. **Nunca** se imita a un navegador, se
copian cookies, se resuelve el filtro con un `WebView` ni se cambia de red para esquivarlo (ADR-007).

Detalles incluidos en la recomendación:
1. La lista se pide con `sortfield=dateadded&direction=desc&page=N`. `:domain` cuenta las páginas desde
   0 (ADR-014) y `:data` suma 1.
2. El número 681 vive en una única constante de `:data`. Si la biblioteca cambia de lista, hay que
   actualizar la app.
3. Paginación manual, como ADR-014, con una diferencia: se descartan las obras repetidas entre páginas.
   Si la biblioteca añade una obra mientras se carga, las filas se desplazan, y una clave repetida hace
   fallar la cuadrícula.
4. Error propio, `ComicNewsError` (ADR-011): red, fuente y lista no disponible. `CatalogError` no cambia.

## Decision
**Opción A**, con los cuatro detalles de la recomendación y la comprobación previa N0.

El usuario preguntó "Para qué hay que consultar la web al abrir la app? No era sólo el RSS?" y, tras
aclararle que al abrir solo se pide el RSS, respondió: "acepto consultar el RSS al abrir la app y aplica
la spec" (2026-12-29, transmitido literalmente por la sesión principal).

**Límite del plan B:** esas palabras cubren el RSS, no pedir la página de la lista al abrir la app. Si en
N0 falla solo el RSS, el plan B no se aplica por su cuenta: se para y se le pregunta al usuario.

## Consequences
- Beneficios: datos completos con pocas peticiones; el parseo sigue aislado en `:data`.
- Costes: dependencia del HTML y del RSS de una lista concreta que mantiene la biblioteca. Puede
  desaparecer o cambiar de número sin aviso.
- Los HTML guardados tienen el nombre y el número de usuario de quien los guardó. Solo entra en el
  repositorio el fragmento `div#usershelves`, revisado (paso N2).
- Al aceptar: la línea de estado de ADR-001 indica la ruta ampliada, y las secciones "plan" de
  `contracts.md`, `ui-models.md`, `navigation.md` y `conventions.md` pasan a vigentes según su ADR.
- Sin dependencias nuevas: jsoup 1.24.1 lee también el RSS con su analizador XML.

## Sources
| Fuente | Dato | Fecha |
|--------|------|-------|
| Páginas guardadas por el usuario (lista por defecto, lista descendente y RSS) | Estructura, 20 filas, 5 páginas, 83 obras y orden | 2026-12-29 |
| https://catalogo-rbgalicia.xunta.gal/robots.txt | `opac-shelves.pl` no vetado; `Crawl-Delay` y `Visit-time` | 2026-12-29 |
| https://raw.githubusercontent.com/Koha-Community/Koha/v18.11.03/opac/opac-shelves.pl (leído con un resumidor, no línea a línea) | Parámetros, 20 por página, RSS sin paginar, `does_not_exist` y `unauthorized_on_view` | 2026-12-29 |
| https://raw.githubusercontent.com/Koha-Community/Koha/v18.11.03/koha-tmpl/opac-tmpl/bootstrap/en/modules/opac-shelves.tt (ídem) | Avisos de error y de lista vacía; paginación | 2026-12-29 |
| Sesión principal | HTTP 500 al pedir el RSS con `curl`; el navegador del usuario lo obtiene | 2026-12-29 |
| `gradle/libs.versions.toml` y ADR-005 | jsoup 1.24.1 y OkHttp 5.5.1, sin cambios de versión | 2026-12-29 |
