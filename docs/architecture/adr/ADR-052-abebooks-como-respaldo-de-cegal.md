# ADR-052: Portadas por ISBN desde AbeBooks como respaldo de CEGAL y orden de las tres fuentes
- Status: Accepted (opción A en los diez puntos; "Acepto ADR-052 con las tres recomendaciones")
- Date: 2026-12-21
- Depends on: ADR-046, ADR-047, ADR-048, ADR-050, ADR-051

## Context
Palabras del usuario, transmitidas literalmente por la sesión principal (2026-12-21):
"He encontrado una imagen que está fallando, para Batman: Silencio 8498140625 (ISBN-10). Con
esta url se vería la imagen: https://pictures.abebooks.com/isbn/9788498140620-us.jpg. Es posible
añadir esa url como fuente de imágenes a la app?" y "Quiero hacer también un análisis del orden en
que debo hacer las peticiones, qué fuente va primera, cuál segunda y cuál tercera."

Qué pide (lectura del architect, a confirmar por el usuario): (1) una tercera fuente de portadas,
`pictures.abebooks.com`, por ISBN; (2) el orden de consulta de las tres fuentes (CEGAL, portada
local de la Rede y AbeBooks).

**Por qué falla hoy Batman: Silencio:** el ISBN `84-9814-062-5` (fila de
`search-batman-caballero-maldito.html`) es válido (`9788498140620`, comprobado por la sesión
principal) y la app lo pide a CEGAL, que responde con su **relleno** (3,9 KB, el GIF gris con
"TODOS TUS LIBROS .COM", visto por el architect). `CoverResponseInterceptor` lo detecta y la fila
muestra el relleno propio. No es un fallo del código: CEGAL no tiene esa portada.

**Qué hay decidido:** ADR-046 (opción E) y ADR-048: CEGAL por ISBN, sin permiso. ADR-050: el ISBN
es el de la obra. ADR-051, punto 1: "ISBN válido → CEGAL; si no, y hay hueco local → Rede; si no,
relleno. **Sin cadena de respaldo**". Este ADR propone introducir una cadena de respaldo, así que
sustituiría en parte a esos ADR.

**Observación clave del modelo:** AbeBooks también se consulta **por ISBN**. Por eso no compite
con la Rede (que sirve a las filas **sin** ISBN válido), sino con CEGAL. La pregunta "qué fuente va
primera, segunda y tercera" se reduce a dos preguntas: el orden CEGAL/AbeBooks para las filas con
ISBN, y si la Rede entra en esa cadena cuando una obra tiene ISBN y hueco local (solo pasa en la
ficha; caso conocido: `biblionumber` 1567555).

### Hechos medidos (2026-12-21)
Leyenda: **[V]** verificado, **[I]** inferencia, **[NV]** no verificado.

Método: el architect no puede usar `curl` (su rol no tiene Bash). Ha medido con WebFetch, que
devuelve el tipo y el tamaño del cuerpo o el código de error, pero **no las cabeceras** (ni
`Cache-Control`, ni `ETag`, ni la latencia). Peticiones: 15 a `pictures.abebooks.com`, 12 a
`static.cegal.es`, 1 a `www.abebooks.com/robots.txt`, 2 páginas legales de AbeBooks y 1 de
Wikipedia. Ninguna al OPAC. Solo ISBN públicos de los HTML guardados y uno sintético.

1. **Batman: Silencio** [V]: AbeBooks responde con un JPEG (JFIF) de 25,2 KB, unos 260 × 400 px
   (estimado a ojo), con la portada correcta (Norma, Loeb y Lee), **sin marca de agua**. CEGAL
   responde con su relleno (3,9 KB).
2. **ISBN sin portada en AbeBooks** [V]: **404** sin cuerpo (en `9780000000002`, sintético con
   dígito de control válido, y en 5 ISBN reales de la lista). No se ha visto ninguna imagen
   genérica ni redirección. Que nunca devuelva una imagen genérica es [NV] (6 casos).
3. **Cobertura** sobre los 12 ISBN válidos de `search-batman-caballero-maldito.html` [V]:

| ISBN-13 | Obra (COinS) | CEGAL | AbeBooks |
|---------|--------------|-------|----------|
| 9788460927129 | (fila con `84-609-2712-1`) | relleno | 404 |
| 9788446801900 | (`84-468-0190-6`) | relleno | 404 |
| 9788484315766 | Batman: la broma asesina | portada 74,3 KB | portada 33,4 KB |
| 9788484314745 | (`84-8431-474-X`) | portada 75,7 KB | 404 |
| 9788484313106 | Batman: el largo Halloween (v. 1) | relleno | portada 50,9 KB (foto de un ejemplar con etiqueta de precio) |
| 9788467430028 | Batman: el anillo, la flecha y el murciélago | portada 60,9 KB | portada 28,3 KB |
| 9788498140620 | Batman: Silencio | relleno | portada 25,2 KB |
| 9788498141139 | (`84-9814-113-3`) | portada 71,3 KB | portada 51,3 KB |
| 9788440647481 | (`84-406-4748-4`) | relleno | 404 |
| 9788484314400 | (`84-8431-440-5`) | portada 75,2 KB | 404 |
| 9788496325906 | Batman: la sombra del murciélago | relleno | portada 25,9 KB |
| 9788467449051 | registro "Batman: año uno" (ISBN mal catalogado) | portada **de otro libro** (Nightwing) | la **misma** portada de otro libro |

   - CEGAL: 6 de 12 (50 %). AbeBooks: 7 de 12 (58 %). **Las dos: 9 de 12 (75 %)**. Ninguna: 3.
   - AbeBooks rescata 3 de los 6 huecos de CEGAL en esta lista. Con un caso más de 6.9.5
     (`9788471541949`, *Os dous de sempre*, Galaxia, relleno en CEGAL; en AbeBooks una foto de
     un ejemplar): **4 de 7 (57 %; intervalo de Wilson al 95 %: 25-84 %)**. Cálculo del architect.
   - Muestra pequeña y sesgada (cómics de Norma y Planeta, una búsqueda). [V] sobre la muestra; la
     cobertura general es [NV].
   - El ISBN mal catalogado da la misma portada ajena en las dos fuentes: una segunda fuente por
     ISBN no lo corrige ni lo detecta. [V]
4. **Calidad** [V] en 8 imágenes vistas: JPEG de unos 255-360 px de ancho y 385-500 px de alto
   (estimado a ojo), sin marca de agua, algo más grandes que CEGAL (~270 × 360). Al menos 2 son
   **fotos de un ejemplar**, no la imagen de la editorial: etiqueta de precio (*El largo
   Halloween*) y libro fotografiado sobre una superficie (*Os dous de sempre*). [I] Son imágenes
   que suben los vendedores o de catálogo; su origen no consta.
5. **Cabeceras y latencia** [V], medidas por la sesión principal con `curl -sI` (2026-12-21),
   después de redactar este ADR:
   - `…/isbn/9788498140620-us.jpg` → **200**, `image/jpeg`, `content-length: 25767`,
     `cache-control: max-age=630720000,public` (20 años), `expires` en 2046, `last-modified` de
     2013; 0,58 s.
   - `…/isbn/9780000000002-us.jpg` → **404**, `content-length: 0`, sin cuerpo; 0,50 s. No se
     informó de cabeceras de caché en el 404. [I] Sin frescura explícita ni `Last-Modified`, OkHttp
     no lo sirve desde la caché: se vuelve a pedir una vez por ejecución (el conjunto de fallidos
     evita repetirlo dentro de la misma).
   - Consecuencia: una portada de AbeBooks se guarda en la caché de 20 MB hasta que la desaloje el
     tope (respetando sus cabeceras, sin reescribirlas); el respaldo añade ~0,5 s la primera vez a
     las filas que lo usan (una medición, desde la red de la sesión principal).

### Hechos sobre AbeBooks (condiciones, privacidad, estabilidad)
- **Quién es** [V]: AbeBooks es de Amazon desde diciembre de 2008, con sede en Victoria
  (Canadá); opera también iberlibro.com (Wikipedia).
- **`robots.txt`** [V]: `https://pictures.abebooks.com/robots.txt` da **404** (sin reglas para ese
  host). El de `www.abebooks.com` no veta nada de `pictures.abebooks.com` (es otro host) y no tiene
  `Crawl-delay`.
- **Condiciones** [V]: el "Customer Agreement" (revisado el 22-7-2021) no dice nada de imágenes,
  reproducción ni acceso automatizado; dice que AbeBooks puede "suspend or terminate (in whole or
  in part) your permission to use the Web sites without any notice". El pie de página: "© 1996 -
  2026 AbeBooks Inc. All Rights Reserved." Las "Terms and Conditions" generales no se han
  encontrado (búsqueda del 2026-12-21).
- **Vía oficial** [V]: existe un programa de afiliados con una API de búsqueda que devuelve,
  entre otros datos, imágenes. Su licencia publicada (versión del 15-4-2008, posiblemente
  desfasada) exige aceptarla, prohíbe robots y extracción, limita la caché a 24 h y obliga a
  enlazar a AbeBooks en cada resultado. La app no es afiliada. [I] La ruta
  `pictures.abebooks.com/isbn/{isbn}-us.jpg` **no está documentada** en ninguna página revisada;
  el sufijo `-us` no tiene explicación publicada.
- **Privacidad** [I]: cada petición envía a Amazon (AbeBooks) la IP del dispositivo, el
  User-Agent de la app y el ISBN. Es un **tercero nuevo**, distinto de CEGAL, y fuera de España.
  La lectura de 6.9.9 de `koha-opac.md` (excepción doméstica del RGPD para uso personal o con un
  amigo) se aplicaría igual; sin certeza. La spec solo nombra a CEGAL.
- **Bloqueo** [I]: si AbeBooks bloquea o cambia la ruta, solo se pierden sus portadas (las filas
  vuelven al relleno propio). No afecta a la búsqueda ni a CEGAL. Riesgo bajo para un usuario
  (decenas de peticiones al día), no medible sin probarlo.
- **Marca de agua** [I]: `koha-opac.md`, 6.9.4, dice que "buscar versiones sin marca en otras
  rutas" empeoraría la posición frente a CEGAL. AbeBooks es otro proveedor con otras imágenes,
  no una versión de las de CEGAL. Pero si AbeBooks fuera **primero**, para la mitad de las obras
  la app dejaría de mostrar la imagen marcada de CEGAL teniéndola. Con CEGAL primero, AbeBooks
  solo se usa cuando CEGAL no tiene portada, y ese reproche no cabe.

### Hechos del código y de las librerías
- **OkHttp** [V]: un interceptor **de aplicación** puede "make multiple calls to
  `Chain.proceed()`" y no tiene la restricción de host: las comprobaciones "must retain the same
  host and port" y "must call proceed() exactly once" solo se aplican a los interceptores de red
  (`RealInterceptorChain.kt`, 5.3.0, dentro de `if (exchange != null)`). Los interceptores de
  aplicación se ejecutan también con respuestas de la caché. Cada `proceed` pasa por el
  `CacheInterceptor` (orden de la cadena verificado en ADR-051).
- **Cliente actual** (`contracts.md`, 3d): `CoverImageKey.Isbn` → `Mapper` → URL de CEGAL →
  `CoverResponseInterceptor` (de aplicación) → caché HTTP de 20 MB. El relleno de CEGAL se cachea
  180 días según sus cabeceras [V]. Así, en la siguiente ejecución, la pata de CEGAL de una obra
  sin portada sale de la caché sin red.

## Options considered
Un punto por tema, con la opción recomendada primero (formato de ADR-048 y ADR-051).

### Punto 1 - Si se añade AbeBooks
- **A (recomendada, si el usuario acepta el riesgo del punto 9):** AbeBooks como **respaldo**
  por ISBN, solo cuando CEGAL no tiene portada.
  - Pro: en la muestra, la cobertura de las filas con ISBN pasa del 50 % al 75 %. Arregla el caso
    del usuario. Cambio pequeño y solo en `:data` (punto 4).
  - Contra: un tercero nuevo (Amazon) sin permiso y con una ruta no documentada; mezcla en la lista
    imágenes con marca de agua (CEGAL), sin ella (AbeBooks) y de la Rede, algunas fotos de un
    ejemplar; las filas que usan el respaldo tardan algo más en salir (punto 2).
- B: no añadirla. Todo sigue como hoy (Batman: Silencio con el relleno propio).
- C: **sustituir** CEGAL por AbeBooks. Descartada: cobertura parecida (7 frente a 6 de 12), pierde
  2 que solo tiene CEGAL, todas las ISBN pasan a Amazon y peor caché (punto 2).

### Punto 2 - Orden de las fuentes por ISBN
Cálculo sobre los 12 ISBN medidos (primera vez y siguientes ejecuciones):

| Criterio | A: CEGAL → AbeBooks (recomendada) | B: AbeBooks → CEGAL |
|----------|-----------------------------------|---------------------|
| Cobertura | 9 de 12 | 9 de 12 (la misma unión) |
| Peticiones la primera vez | 12 + 6 = 18 (9 sin portada: 6 rellenos y 3 404) | 12 + 5 = 17 (8 sin portada: 5 404 y 3 rellenos) |
| Peticiones en la siguiente ejecución | CEGAL: 0 (180 días de caché, verificado). AbeBooks: entre 0 y 6, según sus cabeceras [NV] | AbeBooks: entre 0 y 12 según sus cabeceras [NV]; CEGAL: 0 |
| Qué ISBN recibe Amazon | Solo los que CEGAL no tiene (6 de 12 en la muestra) | Todos |
| Imagen que se ve | La de la editorial con marca de agua cuando existe; la de AbeBooks solo como respaldo | Sin marca de agua cuando AbeBooks la tiene, pero a veces una foto de un ejemplar en lugar de la de editorial |
| Latencia [I] | Las filas sin portada en CEGAL hacen dos peticiones seguidas (la segunda, a otro host con conexión nueva) | Igual con las que no tiene AbeBooks (5 de 12) |
| Coherencia con lo aceptado | No toca nada de lo que ve hoy el usuario con CEGAL | Cambia la imagen de 4 de las 6 obras que hoy salen de CEGAL |
| Marca de agua (hechos de arriba) | Sin reproche | Deja de mostrar la imagen marcada teniéndola |

- **A (recomendada):** CEGAL primero y AbeBooks después. El coste en peticiones es casi el mismo
  y A gana en privacidad, en caché conocida, en coherencia con lo aceptado y en la lectura legal.
- B: AbeBooks primero. Una petición menos en la muestra e imágenes sin marca de agua.

### Punto 3 - Dónde queda la Rede (la "tercera" fuente)
- **A (recomendada):** igual que hoy (ADR-051, punto 1): la Rede solo para filas **sin** ISBN
  válido y con hueco local. Nunca entra en la cadena por ISBN. Orden completo, por fila:
  1. ISBN válido → **CEGAL**; si no tiene portada → **AbeBooks**; si tampoco → relleno propio.
  2. Sin ISBN válido y con hueco local → **Rede**; si no tiene portada → relleno propio.
  3. Sin ninguno → relleno propio, sin petición.
  - Pro: ninguna petición nueva al OPAC (el riesgo de bloqueo de toda la app, ADR-051, punto 12,
    no crece); la Rede y AbeBooks nunca coinciden en una fila.
  - Contra: la ficha de obras con ISBN y hueco local (1567555) sigue sin probar la Rede si CEGAL
    y AbeBooks fallan (caso no visto: esa ficha ya tiene portada de CEGAL).
- B: la Rede como tercer eslabón cuando hay ISBN y hueco local (CEGAL → AbeBooks → Rede, solo en
  la ficha). Gana algún caso raro a cambio de peticiones al OPAC y de una clave con dos datos.
- C: la Rede primero en la ficha cuando hay hueco local (misma imagen en lista y ficha). Ya
  descartada en ADR-051 (punto 1, B); el usuario mantuvo la diferencia lista/ficha el 2026-12-17.

### Punto 4 - Dónde vive la cadena de intentos
El modelo actual es "una clave, una URL": `CoverImageKey.Isbn` → `Mapper` → una URL de CEGAL.
- **A (recomendada):** dentro de `CoverResponseInterceptor` (interceptor de **aplicación** de
  `:data`). Si la respuesta de CEGAL no es portada, el mismo interceptor llama otra vez a
  `chain.proceed` con la URL de AbeBooks del mismo ISBN y devuelve esa respuesta o "sin portada".
  - Pro: ningún contrato público cambia (`CoverImageKey`, modelos, `UIModel`, `CoverImage` y el
    `Mapper` siguen igual). La UI ve un único `Loading` → `Success`/`Error` y el esqueleto dura lo
    que duren las dos peticiones. Se prueba con la misma técnica de C5 y C12 (cadena de OkHttp sin
    red). OkHttp permite varias llamadas a `proceed` y cambiar de host en un interceptor de
    aplicación [V]. Cada pata usa la caché HTTP por separado.
  - Contra: el interceptor gana responsabilidad (filtra y además encadena). La URL de AbeBooks se
    reconstruye a partir de la de CEGAL (12 dígitos más el control recalculado), con una función
    pura y su test. La caché en memoria de Coil guarda la imagen de AbeBooks con la clave de la URL
    de CEGAL [I], sin efecto visible.
- B: un `Fetcher` propio de Coil para `CoverImageKey.Isbn` que pruebe las URL en orden. Más código
  dependiente de Coil, fuera del patrón actual; mismo resultado visible.
- C: una lista de claves en el dominio o en la UI (`CoverImage` reintenta con la siguiente al
  recibir `Error`). Cambia contratos públicos y la UI (estado de intento, esqueleto entre
  intentos) y saca al dominio un detalle de las fuentes. Descartada.

### Punto 5 - Cuándo se pasa al respaldo
- **A (recomendada):** solo cuando CEGAL responde "sin portada" por **contenido**: su relleno
  (tamaño y md5), un código distinto de 200 (incluida una redirección, que no se sigue), un tipo
  que no es `image/*` o un cuerpo de más de 1 MB. También cuando la URL de CEGAL ya está en
  `FailedCoverUrls` (así no se vuelve a pedir CEGAL en la misma ejecución). **No** se pasa al
  respaldo con `IOException` (sin red o timeout: AbeBooks probablemente también fallaría y el
  esqueleto duraría el doble) ni si la llamada está cancelada.
- B: también con `IOException`. Más cobertura si solo CEGAL está caído, a cambio de esperas
  dobles sin red.

### Punto 6 - Petición a AbeBooks y cliente
- **A (recomendada):** `GET https://pictures.abebooks.com/isbn/{isbn13}-us.jpg`, el formato que
  dio el usuario. Mismo `OkHttpClient` de imágenes y mismas reglas de ADR-048: User-Agent de la app
  (honesto; nunca se imita a un navegador), sin `Referer`, sin cookies, sin seguir redirecciones,
  timeouts por defecto, `maxRequestsPerHost = 4` (por host, así que AbeBooks tiene su propio
  cupo). Solo filas compuestas y la ficha abierta. La URL de AbeBooks **no** se admite como
  entrada del interceptor: el `Mapper` nunca la produce; solo la crea el propio interceptor.
- B: ISBN-10 o sin el sufijo `-us`. No probados; se descarta probar rutas sin necesidad.

### Punto 7 - Detectar "no hay portada" en AbeBooks
- **A (recomendada):** las reglas comunes (200, `image/*`, como mucho 1 MB). Además, por
  prudencia, menos de 1.024 bytes es "sin portada", como con la Rede (`REDE_MIN_COVER_BYTES`). Hoy
  responde 404 sin imagen genérica (6 de 6); si algún día devolviera una imagen genérica más
  grande, se vería (degradación visible, no un error) y se añadiría su tamaño y md5, como con
  CEGAL.
- B: solo las reglas comunes.

### Punto 8 - Caché y fallidos
- **A (recomendada):** misma caché HTTP de 20 MB, **respetando las cabeceras de AbeBooks**, sin
  reescribirlas. La URL de AbeBooks que falla entra en `FailedCoverUrls` (no se repite en la
  ejecución). Si sus 404 no son cacheables [NV], una obra que no tiene ninguna de las dos fuentes
  vuelve a pedir AbeBooks una vez por ejecución (CEGAL sale de la caché).
- B: reescribir las cabeceras de AbeBooks como con la Rede (por ejemplo, 404 cacheado 30 días).
  Menos peticiones, pero contradice al servidor, añade un interceptor de red más y se decide sin
  conocer las cabeceras reales. Solo tendría sentido si la medición pendiente muestra que no
  cachean nada.

### Punto 9 - Interruptor, condiciones de uso y privacidad (decisión del usuario)
- **A (recomendada):** una tercera constante `internal` en `:data`, `ABEBOOKS_COVERS_ENABLED`,
  que apaga solo el respaldo; `COVERS_ENABLED` sigue apagando todo. Sin atribución visible (como
  CEGAL y la Rede, alcance personal). Plan de salida: si AbeBooks bloquea, cambia la ruta o pide
  retirarlas, se apaga el interruptor (una línea) y se borra la caché de portadas; nunca se prueban
  rutas alternativas ni se evaden filtros.
- Riesgo que asume el usuario: ruta no documentada, sin permiso de AbeBooks ni de Amazon, sin
  condiciones publicadas para las imágenes, que puede desaparecer en cualquier momento, y un
  tercero nuevo que recibe la IP y los ISBN que CEGAL no tiene. Si la app se publicara, haría falta
  permiso o la API de afiliados con sus condiciones (enlace a AbeBooks en cada resultado, caché de
  24 h), o retirar la fuente.

### Punto 10 - Calidad y diseño
- **A (recomendada):** sin cambios de diseño. El diseño Approved (`portadas.md`) ya encaja
  cualquier proporción con fondo y borde. Una imagen de AbeBooks de ~260 × 400 px (proporción
  ~0,65) se encaja en la caja de la lista (72 × 96 dp) a unos 62 × 96 dp, con franjas de ~5 dp,
  como la Rede, y a 3x es nítida (~188 × 288 px necesarios, cálculo del architect). Las fotos de
  un ejemplar (etiqueta de precio, fondo) se ven tal cual. El usuario lo valora en su prueba; si no
  le convence, es una pregunta para el designer.
- B: pedir antes al designer que revise la mezcla de estilos.

## Recomendación del architect
**A en los diez puntos, si el usuario acepta el riesgo del punto 9.** Orden: **CEGAL → AbeBooks**
para las filas con ISBN válido, **Rede** solo para las filas sin ISBN válido y con hueco local, y
relleno propio en el resto. La cadena vive dentro de `CoverResponseInterceptor`, en `:data`, sin
tocar el dominio ni la UI. Es un paso del developer (C14).

Incertidumbre: la cobertura general del respaldo (4 de 7 en una muestra pequeña y sesgada); las
cabeceras de caché y la latencia de AbeBooks (sin medir); que el sufijo `-us` y la ruta sigan
funcionando; que Coil acepte sin problemas una respuesta cuya URL final no es la de la petición
original [NV] (se comprueba en la prueba del dispositivo); y la reacción de AbeBooks al tráfico
(muy bajo).

### Qué falta medir
1. ~~Cabeceras y tiempo de respuesta de AbeBooks~~: medidos por la sesión principal el 2026-12-21
   (hecho 5). Confirman el punto 8, A: se respeta la caché de AbeBooks, sin reescribirla.
2. La cobertura en búsquedas reales del usuario, en su prueba del bloque.

### Cambios de contrato previstos (aplicados el 2026-12-21 en `contracts.md`, 3d.2, al aceptarse)
Solo en `:data` (internos). Ningún contrato público cambia: `CoverImageKey`, los modelos de
dominio, los `UIModel`, `CoverImage` y `CoverImageKeyMapper` no se tocan.

```kotlin
// data.cover — pure
internal const val ABEBOOKS_COVER_PREFIX: String = "https://pictures.abebooks.com/isbn/"
/** https://pictures.abebooks.com/isbn/{isbn13}-us.jpg from a valid ISBN-13. */
internal fun abeBooksCoverUrl(isbn13: String): String
/** ISBN-13 rebuilt from a CEGAL cover URL (its 12 digits + recomputed check digit), or null if [url] is not one. */
internal fun isbn13FromCegalCoverUrl(url: String): String?
internal const val ABEBOOKS_MIN_COVER_BYTES: Int = 1_024

// data.model, CoverRules.kt — exit plan (point 9). COVERS_ENABLED still turns off everything.
internal const val ABEBOOKS_COVERS_ENABLED: Boolean = true

// data.cover — signature unchanged; new optional parameter only for tests, as fillerSize/fillerMd5
internal class CoverResponseInterceptor(
    private val failed: FailedCoverUrls,
    private val fillerSize: Int = CEGAL_FILLER_SIZE_BYTES,
    private val fillerMd5: String = CEGAL_FILLER_MD5,
    private val abeBooksEnabled: Boolean = COVERS_ENABLED && ABEBOOKS_COVERS_ENABLED,
) : Interceptor
```

`CoverResponseInterceptor.intercept`, previsto (las reglas de la Rede no cambian):
1. URL que no empieza por `CEGAL_COVER_PREFIX` ni por `REDE_LOCAL_COVER_PREFIX` → "sin portada"
   (la de AbeBooks tampoco se admite como entrada).
2. URL de la Rede → igual que hoy (3d y 3d.1).
3. URL de CEGAL:
   1. Si no está en fallidos: `proceed`. Con `IOException`, igual que hoy (a fallidos si no está
      cancelada; se relanza; **sin respaldo**). Si es portada → se devuelve. Si no, se cierra y la
      URL entra en fallidos.
   2. Respaldo: si `abeBooksEnabled`, la llamada no está cancelada, `isbn13FromCegalCoverUrl` da un
      ISBN y la URL de AbeBooks no está en fallidos → `proceed` con
      `request.newBuilder().url(abeBooksCoverUrl(isbn13)).build()`. Con `IOException`, la URL de
      AbeBooks entra en fallidos si no está cancelada y se relanza. Si es portada (200,
      `image/*`, como mucho 1 MB y al menos `ABEBOOKS_MIN_COVER_BYTES`) → se devuelve. Si no, se
      cierra, entra en fallidos y se devuelve "sin portada".
   3. Si no hay respaldo → "sin portada".

Documentos que cambiarían al aceptarse: `contracts.md` 3d (lo de arriba, casos límite y tests con
los ISBN medidos); `conventions.md`, "Portadas" (filas de fuente, cliente, "sin portada", fallos e
interruptores; la regla "sin respaldo de una fuente a otra" pasa a "solo CEGAL → AbeBooks");
`ui-models.md`, 7.8.2 (paso C14, solo `:data`, sin cambio de UI salvo que aparecen más portadas) y
comprobaciones de la prueba del usuario; `modules.md` (fila `:data` de "Portadas");
`koha-opac.md` (subsección de AbeBooks con estas mediciones). Fuera de `docs/architecture/`: el
usuario añade a la spec que, si CEGAL no tiene la portada, se pide a AbeBooks (Amazon), que recibe
la IP y el ISBN.

## Decision
**Accepted el 2026-12-21: opción A en los diez puntos.**

Palabras del usuario, transmitidas literalmente por la sesión principal (2026-12-21): "Acepto
ADR-052 con las tres recomendaciones". La sesión principal las relaciona con las tres decisiones
Important que se le presentaron: (1) AbeBooks como respaldo por ISBN (punto 1, A); (2) orden
CEGAL → AbeBooks (punto 2, A); (3) la Rede queda como hoy, solo para obras sin ISBN válido
(punto 3, A). El resto de puntos (4 a 10) eran la recomendación del architect dentro del mismo
ADR y se aceptan con él.

Orden de las fuentes, por fila:
1. ISBN válido → CEGAL; si no tiene portada → AbeBooks; si tampoco → relleno propio.
2. Sin ISBN válido y con hueco local → Rede; si no tiene portada → relleno propio.
3. Sin ninguno → relleno propio, sin petición.

Con el usuario asume el riesgo del punto 9: una ruta no documentada, sin permiso de AbeBooks ni de
Amazon, y un tercero nuevo que recibe la IP y los ISBN que CEGAL no tiene. Con las cabeceras
medidas (hecho 5), el punto 8 queda en A: se respeta la caché de AbeBooks, sin reescribirla.

## Consequences
Con A en todo (aceptado el 2026-12-21):
- **Sustituye en parte a ADR-046:** la fuente por ISBN deja de ser solo CEGAL (CEGAL sigue siendo
  la primera).
- **Sustituye en parte a ADR-048:** punto 1 (el cliente pide también a `pictures.abebooks.com`,
  solo como respaldo creado por el interceptor), punto 6 (reglas de "sin portada" de AbeBooks),
  punto 8 (un fallo de contenido de CEGAL ya no es relleno directo, sino paso al respaldo) y punto 9
  (tercer interruptor).
- **Sustituye en parte a ADR-051, punto 1:** "sin cadena de respaldo" pasa a "única cadena: CEGAL
  → AbeBooks, para filas con ISBN válido". La regla de la Rede no cambia.
- ADR-001 y ADR-007 no cambian (ninguna petición nueva al OPAC).
- **Visible:** más portadas en filas con ISBN (75 % frente a 50 % en la muestra), algunas sin marca
  de agua y algunas fotos de un ejemplar. Las filas que usan el respaldo tardan algo más en salir la
  primera vez.
- **Costes aceptados:** tercero nuevo (Amazon) sin permiso, ruta no documentada, más código en
  `CoverResponseInterceptor`.
- **Developer:** un paso (C14) en `feature/covers` después de C13, solo `:data`, con tests de
  cadena de OkHttp sin red. Definido en `ui-models.md`, 7.8.2; contrato en `contracts.md`, 3d.2.
- **Fuera de `docs/architecture/`:** el usuario añade a la spec que, si CEGAL no tiene la portada,
  se pide a AbeBooks (Amazon), que recibe la IP y el ISBN.

## Sources
| Fuente | Dato verificado | Fecha de consulta |
|--------|-----------------|-------------------|
| `https://pictures.abebooks.com/isbn/9788498140620-us.jpg` (WebFetch) | JPEG de 25,2 KB, portada correcta, sin marca de agua | 2026-12-21 |
| `https://pictures.abebooks.com/isbn/9780000000002-us.jpg` y 5 ISBN reales de la tabla | 404 | 2026-12-21 |
| `https://pictures.abebooks.com/isbn/{isbn13}-us.jpg`, 11 ISBN de `search-batman-caballero-maldito.html` y `9788471541949` | Tabla de cobertura y tamaños | 2026-12-21 |
| `https://static.cegal.es/imagenes/marcadas/{p7}/{k12}.gif`, los 12 ISBN de la tabla | Relleno de 3,9 KB o portada (60-76 KB) | 2026-12-21 |
| `data/src/test/resources/search-batman-caballero-maldito.html` | `rft.isbn` y títulos de las filas | 2026-12-21 |
| https://pictures.abebooks.com/robots.txt | 404 | 2026-12-21 |
| https://www.abebooks.com/robots.txt | Reglas de `User-agent: *`; nada sobre `pictures` ni `Crawl-delay` | 2026-12-21 |
| https://www.abebooks.com/docs/Legal/customerAgreement.shtml | Revisado el 22-7-2021; suspensión a discreción; nada sobre imágenes | 2026-12-21 |
| https://www.abebooks.com/docs/AffiliateProgram/WebServices/terms-printable.shtml | Licencia de la API (15-4-2008): sin robots, caché de 24 h, enlaces obligatorios | 2026-12-21 |
| https://www.abebooks.co.uk/docs/AffiliateProgram/ (vía búsqueda web, sin leer entera) | La API de afiliados devuelve imágenes | 2026-12-21 |
| https://en.wikipedia.org/wiki/AbeBooks (fuente de terceros) | Propiedad de Amazon desde 2008; iberlibro.com | 2026-12-21 |
| https://raw.githubusercontent.com/square/okhttp/master/docs/features/interceptors.md | Interceptores de aplicación: varias llamadas a `proceed`; se ejecutan con respuestas de caché | 2026-12-21 |
| https://raw.githubusercontent.com/square/okhttp/parent-5.3.0/okhttp/src/commonJvmAndroid/kotlin/okhttp3/internal/http/RealInterceptorChain.kt | "same host and port" y "exactly once" solo para interceptores de red | 2026-12-21 |
| `curl -sI` de la sesión principal a `…/isbn/9788498140620-us.jpg` y `…/isbn/9780000000002-us.jpg` | 200 `image/jpeg` 25.767 bytes, `max-age=630720000,public`, `expires` 2046, `last-modified` 2013, 0,58 s; 404 con `content-length: 0`, 0,50 s | 2026-12-21 |
| `koha-opac.md` 6.9.4, 6.9.5 y 6.9.9; ADR-048; ADR-051; `contracts.md` 3d y 3d.1 | Caché de CEGAL de 180 días, relleno, reglas actuales, lectura legal | 2026-12-21 |
