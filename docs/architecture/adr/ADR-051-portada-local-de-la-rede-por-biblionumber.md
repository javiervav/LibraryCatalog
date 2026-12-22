# ADR-051: Portada local de la Rede por `biblionumber` para los resultados sin ISBN (`opac-image.pl`; sustituye en parte a ADR-046 y ADR-048, amplía ADR-001)
- Status: Accepted (opción A en los doce puntos; sin permiso de la Rede; la parte de diseño del punto 10 sigue pendiente de la decisión del usuario sobre las imágenes de la Rede, de la que depende el paso C13)
- Date: 2026-12-17
- Depends on: ADR-001, ADR-007, ADR-046, ADR-047, ADR-048, ADR-050

## Context
Palabras del usuario, transmitidas literalmente por la sesión principal (2026-12-17), en este
orden: "En la lista, no tengo el dato isbn?"; "Quiero que, si no tengo isbn en la lista,
busque la imagen por biblionumber en otra fuente. Es posible?"; "Haz la petición única a
opac-image.pl."; "Plantéalo al architect, cuando esté implementado quiero probarlo yo en mi
dispositivo".

Qué pide (lectura del architect, a confirmar por el usuario): cuando un resultado no tiene un
ISBN válido (según ADR-050), pedir la imagen por `biblionumber` a la portada local de la Rede,
`opac-image.pl`, como hace la web. Y probarlo él en su dispositivo antes de fusionar (ya es
criterio de aceptación del bloque, ADR-046, condición c).

**Qué cambia respecto a lo decidido:** ADR-046 (Accepted) eligió E, "cero peticiones nuevas
al OPAC", y descartó "de momento" E+L (E más la portada local para los sin ISBN), dejando
reabrirla con un ADR nuevo "si la cobertura medida no basta". Este ADR es esa reapertura, en la
variante B1 de ADR-046 (petición directa a la imagen). El 2026-12-07 el usuario no quería más
peticiones al OPAC por riesgo de bloqueo; ahora las pide de forma explícita.

**Dependencia:** "sin ISBN" significa "sin ISBN válido según ADR-050". Si ADR-050 no se
acepta, la regla sería "sin hueco Qlees", que en las tres listas guardadas da el mismo
resultado (`koha-opac.md`, 6.10.2). Se debate después de ADR-050; puede aceptarse en la
misma respuesta del usuario.

Hechos (detalle y fuentes en `koha-opac.md`, 6.4, 6.10 y sección 2):
- **Dónde está el `biblionumber`** [V]: en la lista, en el `class` del hueco local
  `span#local-thumbnail{n}`, en el enlace del título (`opac-detail.pl?biblionumber=…`, que el
  parser ya lee) y en la casilla del resultado; en la ficha, en
  `div#bookcover div#local-thumbnail-preview` (`class`) y donde ya lo lee el parser. En los
  casos vistos (5 + 14 huecos locales y 1 ficha), el `class` coincide con el `biblionumber`.
- **Cada resultado tiene un solo hueco**, Qlees o local; en la ficha, igual (2 de 2). [V]
- **Reparto:** 14 locales de 55 resultados (25 %); 5 de 17 (29 %) en la búsqueda del usuario.
  [V]
- **Una petición** de la sesión principal a
  `opac-image.pl?thumbnail=1&biblionumber=1567555`: 200, `image/png; charset=ISO-8859-1`,
  44.950 bytes, PNG de 140 × 215 px, sin redirecciones, portada real **sin marca de agua**;
  cabeceras solo `Content-Length`, `Content-Type` y `Expires` igual a la fecha de la petición
  (caduca al instante); sin `Cache-Control`, `ETag` ni `Last-Modified`. [V]
- **Sin portada local:** según el código de Koha 18.11 de la comunidad, `opac-image.pl`
  responde 200 con un GIF de 1 × 1 px de 43 bytes (`image/gif`), sin error. [V] en el código;
  **[NV] en esta instancia**, que no usa ese código tal cual (`Expires` y tamaño de la
  miniatura distintos) [I].
- **Cobertura local real:** 1 portada verificada (1567555); las otras 18 de las listas, sin
  medir. Un hueco local no garantiza imagen (6.4). [V]
- **`robots.txt`** (2026-12-04): `opac-image.pl` **no** vetado; `Crawl-Delay: 300` y
  `Visit-time: 0200-0745` para `*`, que la app ya no cumple (ADR-001). [V]
- **Aviso legal de la Rede:** reutilización de la información del portal citando la fuente;
  nada sobre cubiertas. Sin permiso de la Rede; el usuario no le va a escribir por ahora. [V]
- **Cliente de imágenes actual** (ADR-048, contratos de 3d): solo admite URL que empiecen por
  `https://static.cegal.es/imagenes/marcadas/` (cualquier otra es "sin portada" sin salir a la
  red), caché HTTP de OkHttp que **respeta** las cabeceras, 4 peticiones simultáneas por host.
  [V] (código del repositorio)
- **Coil 3.6.3:** un `Mapper` registrado para un tipo se aplica a sus subtipos
  (`type.isInstance`). [V]
- **OkHttp:** un interceptor de red puede reescribir las cabeceras de la respuesta (el ejemplo
  oficial cambia `Cache-Control` a `max-age=60`) y la documentación avisa de que puede
  "violate the webserver's expectations"; los interceptores de red no se ejecutan con
  respuestas servidas desde la caché; los de aplicación, siempre. [V] En OkHttp 5.3.0 la cadena
  es: interceptores de aplicación, reintentos y redirecciones, `BridgeInterceptor`,
  `CacheInterceptor`, conexión, **interceptores de red**, servidor (`RealCall.kt`): la caché
  recibe la respuesta ya reescrita por un interceptor de red. [V] Que guarde y reutilice esa
  respuesta tal como se espera no se ha probado. [NV]

## Options considered
Un punto por tema, con la opción recomendada primero (formato de ADR-048).

### Punto 1 - Qué fuente lleva cada resultado
- **A (recomendada):** una sola regla, en la lista y en la ficha, con los datos que tiene cada
  pantalla: **ISBN válido (ADR-050) → CEGAL; si no, y el HTML trae hueco local → portada local
  de la Rede; si no, relleno propio.** Sin cadena de respaldo (si CEGAL da su relleno, no se
  prueba la Rede).
  - Consecuencia visible: en obras como 1567555, la lista muestra la portada de la Rede (sin
    marca de agua) y la ficha la de CEGAL (con marca de agua), porque solo la ficha tiene el
    ISBN.
- B: en la ficha, **hueco local primero** (si lo hay) y si no, ISBN. Misma imagen en lista y
  ficha y, si se vio en la lista, 0 peticiones; pero una petición al OPAC en lugar de a CEGAL
  cuando la ficha se abre sin pasar por la lista (búsqueda con un único resultado, ADR-030), y
  no es lo que pidió el usuario ("leer el isbn de la obra").
- C: respaldo CEGAL → Rede cuando CEGAL no tiene portada. Descartada: esos resultados tienen
  hueco Qlees, así que la Rede probablemente no tiene imagen local (inferencia), y duplicaría
  peticiones y complejidad.

### Punto 2 - De dónde sale el `biblionumber`
- **A (recomendada):** el parser solo anota si hay hueco local
  (`span[id^=local-thumbnail]` dentro de `td.bibliocol`; `div#bookcover [id=local-thumbnail-preview]`
  en la ficha, sea `span` o `div`) y el identificador es el `biblionumber` del registro que el
  parser ya lee y valida (enlace del título o ficha). En `:data` se exige que sea solo dígitos;
  si no, sin portada.
- B: leer el `class` del hueco. Es el mismo valor en los casos vistos, pero añade un segundo
  origen del identificador que puede discrepar.
- C: pedir la portada local para **todo** resultado sin ISBN aunque no tenga hueco. Descartada:
  pediría imágenes que la web no pide.

### Punto 3 - Petición
- **A (recomendada, B1 de ADR-046):** `GET https://catalogo-rbgalicia.xunta.gal/cgi-bin/koha/opac-image.pl?thumbnail=1&biblionumber={id}`
  directamente, una por fila con hueco local compuesta en pantalla.
- B (B2 de ADR-046): antes, `opac-checklocalresources.pl?biblionumber={id}` (JSON) como la
  web. Siempre igual o más peticiones que A (2 en lugar de 1 cuando hay imagen; 1 en ambos casos
  cuando no), depende de un script propio de la personalización sin documentar y no se ha
  probado.

### Punto 4 - Clave de imagen en el dominio y modelos
- **A (recomendada):** `CoverImageKey` pasa a ser una interfaz sellada con `Isbn(isbn13)` y
  `LocalRecord(biblionumber)`. `BookSummaryModel`, `BookDetailModel` y sus `UIModel` **ganan**
  `localCoverId: String?` junto a `coverIsbn` (sin tocarlo); como mucho uno de los dos no es
  nulo (lo garantiza la conversión de `:data`, con test). `CoverImage` recibe los dos y construye
  la clave. El `Mapper` único traduce las dos variantes (Coil lo aplica a los subtipos).
  - Pro: no se toca nada de C2 a C8 salvo el constructor de la clave; cambio pequeño.
  - Contra: dos campos con una regla ("como mucho uno") en lugar de un tipo que la imponga.
- B: sustituir `coverIsbn` por un `cover` sellado en dominio y otro en UI (ADR-022). Más limpio,
  pero renombra lo ya hecho en C2, C4, C6, C7 y C8 y sus tests.
- La fuente sigue siendo detalle de `:data`: el dominio solo dice "por ISBN" o "por registro del
  catálogo"; las URL se construyen solo en `:data`.

### Punto 5 - Cliente HTTP
- **A (recomendada):** el **mismo** `OkHttpClient` de imágenes de ADR-048 y el mismo
  `ImageLoader`, con un **segundo prefijo permitido**
  (`https://catalogo-rbgalicia.xunta.gal/cgi-bin/koha/opac-image.pl?thumbnail=1&biblionumber=`).
  Hereda todo: User-Agent de ADR-007 (el OPAC ya lo ve en las búsquedas; honesto), sin
  interceptor de idioma, sin cookies, sin `Referer`, sin seguir redirecciones (una redirección
  es "sin portada"), timeouts por defecto, `maxRequestsPerHost = 4` (es **por host**: hasta 4
  imágenes a la vez al OPAC, además de la búsqueda o la ficha, que van por su propio cliente),
  solo filas compuestas y la ficha abierta, nunca en segundo plano, al arrancar ni en
  Favoritos, cancelación al salir la fila, conjunto de fallidos por URL.
- B: un tercer cliente solo para la Rede, por ejemplo con 2 peticiones simultáneas. Más código y
  otro binding; con 1 o 2 filas locales visibles a la vez (cálculo: ~5 filas visibles × 25-30 %)
  el límite de 4 casi nunca se alcanza.
- El cliente del OPAC (ADR-007) no cambia.

### Punto 6 - Detectar "no hay portada local"
- **A (recomendada):** además de las reglas comunes de ADR-048 (200, `image/*`, como mucho
  1 MB), una respuesta de la Rede con cuerpo de **menos de 1.024 bytes** es "sin portada"
  (relleno propio). Cubre el GIF de 43 bytes de la comunidad y cualquier imagen mínima; una
  miniatura real pesa decenas de KB (medido: 44.950). Si la instancia devolviera otra imagen
  genérica más grande, se vería esa imagen (degradación visible, no un error) y se añadiría su
  tamaño y md5 como con CEGAL (una constante).
- B: exigir `image/png` (las portadas de Koha se guardan siempre en PNG, código de la
  comunidad). Más estricto, pero se apoya en el código de la comunidad, que esta instancia no
  sigue del todo.
- C: comprobar antes con `opac-checklocalresources.pl` (punto 3, B): más peticiones.
- D: aceptar lo que llegue: un GIF transparente de 1 × 1 se pintaría como una caja vacía con
  borde (ni portada ni relleno). Descartada.
- **Cómo se verifica** (sin que el architect haga más peticiones): el usuario abre en su
  navegador `opac-image.pl?thumbnail=1&biblionumber=446564` (hueco Qlees, probablemente sin
  portada local) y mira tipo y tamaño en la pestaña "Red" (`koha-opac.md`, 6.10.5); o, en la
  prueba en el dispositivo, comprueba que las filas locales sin portada muestran el relleno
  propio y no una caja vacía ni una imagen genérica.

### Punto 7 - Caché
La respuesta caduca al instante y no tiene validadores: la caché HTTP de ADR-048 (que respeta
cabeceras) la guarda, pero no la reutiliza nunca. Sin cambiar nada, cada arranque de la app
vuelve a pedir cada portada local al OPAC (solo la caché en memoria de Coil evita repetirlas
dentro de la misma ejecución).
- **A (recomendada):** un **interceptor de red** del cliente de imágenes que, solo para las
  respuestas 200 `image/*` del prefijo de la Rede, quita `Expires` y `Pragma` y fija
  `Cache-Control: max-age=2592000` (**30 días**, una constante). Misma caché de 20 MB en
  `cacheDir/covers/` (una portada local pesa como una de CEGAL). También se guarda la respuesta
  "sin portada" de 43 bytes, así que un registro sin imagen no se vuelve a pedir en 30 días (el
  interceptor de aplicación la sigue convirtiendo en relleno, también desde la caché). CEGAL
  sigue con sus cabeceras (180 días).
  - Pro: **menos peticiones al OPAC**, que es el riesgo principal (bloqueo); repetir una
    búsqueda en 30 días no pide ninguna portada local; menos tráfico que la propia web (que,
    con esas cabeceras, las vuelve a pedir cada vez, inferencia).
  - Contra: contradice lo que declara el servidor (caducidad inmediata) y la documentación de
    OkHttp lo desaconseja salvo para corregir servidores mal configurados; si una biblioteca
    cambia una portada, la app la ve hasta 30 días tarde; la lectura legal de la caché en disco
    es la de ADR-048 (`koha-opac.md`, 6.9.9, inferencia 3), aplicada a imágenes de la Rede.
- B: 30 minutos (lo que fija el código de la comunidad): evita repetirlas en una sesión larga,
  casi nada entre días.
- C: respetar al servidor (solo caché en memoria de Coil): lo más fiel a las cabeceras, el que
  más peticiones hace al OPAC (todas en cada arranque).

### Punto 8 - Fallos y relleno
- **A (recomendada):** como ADR-048, punto 8: cualquier fallo (sin red, timeout, 3xx, 4xx,
  5xx, no imagen, menos de 1 KB, no decodifica) → relleno propio, sin error visible, sin
  reintento y sin `CatalogError`; la URL entra en el conjunto de fallidos de la ejecución. Un
  fallo de una portada local nunca afecta a la búsqueda ni a la ficha (otro cliente).
- Nunca se pide el relleno de Qlees ni `nofoto.gif` del OPAC.

### Punto 9 - Interruptor y reglas de respeto
- **A (recomendada):** una segunda constante `internal` en `:data`, `LOCAL_COVERS_ENABLED`, que
  apaga solo las portadas de la Rede (plan de salida si la Rede lo pide o hay señales de
  bloqueo); `COVERS_ENABLED` sigue apagando todas. Sin atribución visible (como CEGAL; el aviso
  legal pide citar la fuente al reutilizar información del portal: inferencia, una app personal
  que muestra la imagen en el móvil del usuario no la "reutiliza"; si se publicara, habría que
  revisarlo). Nunca se imita a un navegador ni se cambia de ruta si fallan.
- B: un único interruptor para las dos fuentes.

### Punto 10 - Calidad y diseño
- Hecho: miniatura de 140 × 215 px (proporción 0,65, casi 2:3), sin marca de agua. [V] en un
  caso.
- Cálculo: en la caja de la lista (72 × 96 dp, 3:4) se encaja a unos 62 × 96 dp, con franjas de
  unos 5 dp a cada lado; a densidad 3x son unos 188 × 288 px, una ampliación de ~1,34x. En la
  ficha (90 × 120 dp) se encaja a unos 78 × 120 dp, ~1,67x: algo menos nítida que una portada de
  CEGAL (~270 × 360 px).
- **A (recomendada):** sin cambios de diseño: el diseño Approved ya prevé imágenes de otra
  proporción ("una imagen 2:3 … deja franjas laterales", `portadas.md`, sección 5), encaje
  entero, fondo y borde. El usuario valora la nitidez en su prueba; si no le convence, es una
  pregunta para el designer (cambio de diseño).
- B: pedir antes al designer que revise la fila y la ficha con estas imágenes.

### Punto 11 - Volumen de peticiones al OPAC (cálculo, no medición)
| Situación | Hoy (C1 a C8) | Con este ADR (A en todo) | Web del OPAC (6.2) |
|-----------|---------------|--------------------------|--------------------|
| Página de 20, recorrida entera, 25-30 % locales | 1 (búsqueda) | 1 + hasta 5-6 imágenes la primera vez; 1 + 0 si se repite en 30 días | 1 + 1 `checkresources` + 5-6 `checklocalresources` + hasta 5-6 imágenes ≈ hasta 14 |
| Primera pantalla de una búsqueda (~5 filas) | 1 | 1 + 1 o 2 | — |
| Ficha | 1 | 1 si tiene ISBN; 1 + 1 si es local y no está en caché; 1 + 0 si se vio en la lista | 1 + 1 o 2 |
| Día de uso estimado (60-120 portadas al día, estimación del usuario del 2026-12-07) | ~10-30 (búsquedas, páginas y fichas; estimación) | + ~15-36 imágenes como mucho, menos con la caché | — |

- Tope: no hay tope numérico nuevo; lo limitan la carga perezosa (solo filas compuestas), 4 a
  la vez, el conjunto de fallidos y la caché de 30 días. En el peor caso, el tráfico de la app
  al OPAC puede **duplicarse o algo más** en un día de uso, siempre por debajo de lo que hace la
  web en las mismas páginas.

### Punto 12 - Riesgo de bloqueo y legal (decisión del usuario)
- **Hechos:** `opac-image.pl` no está vetado; la app ya incumple `Crawl-Delay: 300` (una
  petición cada 5 minutos) y `Visit-time` (solo de madrugada) desde ADR-001, y con este ADR los
  incumple más (ráfagas de hasta 4 imágenes). No hay permiso de la Rede. El aviso legal no
  habla de cubiertas.
- **Inferencias (no verificadas):**
  - Diferencia clave con CEGAL: si el operador bloquea a la app, el bloqueo es del **mismo
    servidor** que da la búsqueda y la ficha: el usuario podría perder la app entera, no solo
    las portadas; si bloquea por IP, también la web desde esa red. Con CEGAL, un bloqueo solo
    deja el relleno.
  - El User-Agent propio permite al operador distinguir y bloquear solo a la app (no al
    navegador del usuario), lo que limita ese daño.
  - Probabilidad: baja (un usuario, menos tráfico que la web en las mismas páginas, rutas no
    vetadas), pero no medible sin probarlo.
  - Derechos: las imágenes las sube una biblioteca y suelen ser de la editorial o del
    ilustrador; se muestran solo en el móvil del usuario, sin redistribuirlas. Riesgo práctico
    bajo en el alcance personal (ADR-046, condición a), **sin certeza**. Si la app se publicara,
    hace falta pedir permiso a la Rede antes (borrador en ADR-046).
  - Privacidad: no hay tercero nuevo; el OPAC ya recibe la IP y las búsquedas del usuario.
- Es un riesgo parecido al que el usuario aceptó en ADR-001 para `opac-search.pl`, pero en
  otra ruta y con más tráfico: lo decide el usuario.

## Recomendación del architect
**A en los doce puntos, si el usuario acepta el riesgo del punto 12.** Es la versión más
pequeña de lo que pide: una petición directa por fila local visible, el mismo cliente con un
prefijo más, una regla de detección de una línea, la caché de 30 días para no repetir
peticiones al OPAC y un interruptor propio para apagarlo. Si el usuario prefiere no añadir
tráfico al OPAC, lo coherente es rechazar este ADR: con ADR-050, esas filas siguen con el
relleno propio.

Incertidumbre: la cobertura local real (1 caso verificado de 19); qué devuelve esta instancia
sin portada (el GIF de 43 bytes es lo probable, no lo medido); la reacción del operador al
tráfico nuevo; y si la caché reutiliza la respuesta reescrita como se espera (el orden de la
cadena está verificado en el código; probarlo de extremo a extremo pediría `MockWebServer`, que
no está entre las librerías de ADR-012, así que no se prueba: el test de C12 comprueba solo la
reescritura de cabeceras).

## Decision
**Accepted el 2026-12-17: opción A en los doce puntos.**

Palabras del usuario, transmitidas literalmente por la sesión principal (2026-12-17), tras ver
en su dispositivo que la ficha de "Batman: caballero maldito" (`biblionumber` 1567555) ya
muestra la portada de CEGAL (paso C9, ADR-050) y la lista no (su COinS no trae ISBN):
"Quiero utilizar biblionumber para obtener la imagen".

Antes de esa respuesta, la sesión principal le presentó este ADR con sus riesgos y la
recomendación del architect: más tráfico al OPAC, **sin permiso de la Rede**; un posible bloqueo
afectaría a toda la app (mismo servidor que la búsqueda y la ficha), no solo a las portadas;
unas 5-6 peticiones más por página de 20 la primera vez y 0 durante 30 días con la caché del
punto 7; imágenes de 140 × 215 px sin marca de agua; 4 pasos más del developer. La sesión
principal relaciona la respuesta con esta decisión (aceptar ADR-051 con A en sus doce puntos).

Alcance de la aceptación, sin ampliarlo: el usuario decide **usar el `biblionumber` para obtener
la imagen** por la vía de este ADR, y con ello asume el riesgo del punto 12 tal como se le
presentó. No hay permiso de la Rede y el usuario no le va a escribir por ahora.

**Lo que esta aceptación no decide:** si el diseño Approved (`portadas.md`) se mantiene para las
imágenes de la Rede (más suaves, sin marca de agua) y si es aceptable que la misma obra muestre la
imagen de la Rede en la lista y la de CEGAL en la ficha (consecuencia visible del punto 1). Es una
decisión del usuario aparte, sin contestar a fecha 2026-12-17 (`docs/open-questions.md`). Del punto
10 queda aceptada la parte técnica (las imágenes de la Rede se pintan con las mismas reglas, sin
cambios en `CoverDefaults`); la de diseño queda pendiente de esa decisión. Hasta entonces, el paso
C13 (el único con cambio visible) no se empieza; C10 a C12 sí, porque no cambian nada en pantalla.
Si el usuario no acepta mantener el diseño, el designer lo revisa y lo aprueba el usuario; si para
ello hubiera que cambiar el punto 1 (por ejemplo, la misma imagen en lista y ficha) o el 10, será
un ADR nuevo que sustituya en parte a este.

## Consequences
Con A en todo (aceptado el 2026-12-17):
- **Sustituye en parte a ADR-046:** E+L deja de estar descartada (en la variante B1), y la regla
  "ninguna petición nueva al OPAC por portadas" pasa a "solo `opac-image.pl`, para filas con
  hueco local compuestas en pantalla y para la ficha abierta".
- **Sustituye en parte a ADR-048:** punto 1 (el cliente admite un segundo prefijo, del OPAC);
  punto 5 (la caché respeta las cabeceras salvo para la Rede, con 30 días fijos); punto 6 (regla
  de menos de 1 KB para la Rede); punto 9 (segundo interruptor). El resto (User-Agent,
  concurrencia, carga perezosa, fallos, marca de agua de CEGAL) no cambia.
- **Amplía ADR-001:** `opac-image.pl` se suma a `opac-search.pl` y `opac-detail.pl`, con las
  mismas reglas (solo a petición del usuario, nunca en segundo plano ni precargadas: solo filas
  compuestas). ADR-007 no cambia (rige el cliente del OPAC, que sigue sin caché).
- **Contratos:** `CoverImageKey` sellada y `localCoverId` en dos modelos de dominio y dos
  `UIModel` (cambio de contrato público, aceptado con este ADR). Detalle en `contracts.md` 3d y
  3d.1 (vigentes) y `ui-models.md` 5f.5.
- **Developer:** pasos C10 a C13 (`ui-models.md`, 7.8.1), después de C9 (ADR-050, hecho). C10, C11
  y C12 listos (sin cambio visible); C13 no listo hasta la decisión de diseño de arriba.
- **Prueba del usuario** (criterio de aceptación del bloque): filas locales con portada real o
  relleno, nunca caja vacía; nitidez aceptable; la ficha de obras como 1567555 con la portada de
  CEGAL.
- **Fuera de `docs/architecture/`:** el usuario añade a la spec que las portadas de los
  resultados sin ISBN se piden al OPAC y se guardan 30 días en el dispositivo.
- Si en uso real hubiera señales de bloqueo (errores del OPAC que antes no había), se apaga
  `LOCAL_COVERS_ENABLED` (una línea) y se borra la caché de portadas.

## Sources
| Fuente | Dato verificado | Fecha de consulta |
|--------|-----------------|-------------------|
| `data/src/test/resources/detail-9788415628071.html`, `search-batman-caballero-maldito.html`, `search-keyword-frank-miller.html`, `search-quijote.html`, `detail-1803751.html` | Huecos locales y Qlees, `class` = `biblionumber`, un hueco por resultado y por ficha | 2026-12-17 |
| Petición única de la sesión principal a `opac-image.pl?thumbnail=1&biblionumber=1567555` (`koha-opac.md`, 6.10.3) | 200, `image/png`, 44.950 bytes, 140 × 215 px, `Expires` inmediato, sin `Cache-Control` ni `ETag`, sin marca de agua | 2026-12-17 |
| https://git.koha-community.org/Koha-community/Koha/raw/branch/18.11.x/opac/opac-image.pl | `-expires => '+30m'`; `NoImage` si no hay imagen | 2026-12-17 |
| https://git.koha-community.org/Koha-community/Koha/raw/branch/18.11.x/C4/Images.pm | `NoImage`: GIF de 1 × 1 px, 43 bytes, `image/gif`; miniaturas PNG de 140 × 200 como máximo | 2026-12-17 |
| https://catalogo-rbgalicia.xunta.gal/robots.txt (`koha-opac.md`, sección 2) | `opac-image.pl` no vetado; `Crawl-Delay: 300`; `Visit-time: 0200-0745` | 2026-12-04 |
| https://rbgalicia.xunta.gal/gl/aviso-legal (`koha-opac.md`, 6.6) | Reutilización citando la fuente; nada sobre cubiertas | 2026-12-16 |
| https://raw.githubusercontent.com/square/okhttp/master/docs/features/interceptors.md | Reescribir respuestas (ejemplo con `Cache-Control: max-age=60`) y su aviso; interceptores de red no se ejecutan con respuestas de la caché; los de aplicación, siempre | 2026-12-17 |
| https://raw.githubusercontent.com/square/okhttp/parent-5.3.0/okhttp/src/commonJvmAndroid/kotlin/okhttp3/internal/connection/RealCall.kt | Orden de la cadena: `CacheInterceptor` antes de los interceptores de red | 2026-12-17 |
| https://raw.githubusercontent.com/coil-kt/coil/3.6.3/coil-core/src/commonMain/kotlin/coil3/ComponentRegistry.kt | `map` aplica un `Mapper` si `type.isInstance(data)` (subtipos incluidos) | 2026-12-17 |
| `data/src/main/.../cover/CoverResponseInterceptor.kt`, `di/CoverImageModule.kt` (código del repositorio, rama `feature/covers`) | Prefijo único de CEGAL; caché de 20 MB; `maxRequestsPerHost = 4` | 2026-12-17 |
| `ADR-046`, tabla de opciones (B1, B2, E+L) y estimación de uso del 2026-12-07 (`docs/open-questions.md`) | Coste de la web por página; 60-120 portadas al día | 2026-12-17 |
