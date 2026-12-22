# ADR-046: Portadas en la lista de resultados y en la ficha: fuente y mecanismo
- Status: Accepted (opción E, portadas de CEGAL por ISBN; "fuera de alcance: portadas en Favoritos" sustituido por ADR-054)
- Date: 2026-12-17
- Depends on: ADR-001, ADR-007, ADR-013, ADR-014, ADR-022, ADR-030, ADR-043

## Context
El 2026-12-07 el usuario decidió **no mostrar portadas en la v1** (opción D,
`docs/open-questions.md`, entrada del 2026-12-07 sobre portadas) por el riesgo de bloqueo
de más peticiones al OPAC, la baja cobertura de fuentes externas y su coste. No hubo ADR:
fue la resolución de una pregunta abierta, que ya dejaba como vía pendiente pedir permiso
a la Rede de Bibliotecas.

El 2026-12-16 el usuario lo retoma: "Quiero mostrar una imagen en cada una de las obras de
la lista de resultados, además de la pantalla de detalle. Puedes realizar un análisis de
cómo lo hace la web?". Además, está valorando pedir permiso a la Rede. Reabre una decisión
suya: es Important.

Este ADR decide **solo la fuente y el mecanismo** para obtener la imagen. La librería de
imágenes, la caché y la política de red de las imágenes son decisiones aparte que dependen
de esta (ver "Consecuencias").

### Hechos verificados (2026-12-16; detalle en `koha-opac.md`, sección 6)
- **Paginación:** 20 resultados por página (`koha-opac.md`, sección 4; `PAGE_SIZE = 20` en
  `DefaultCatalogRepository`). No 50: `count=50` solo aparece en el RSS.
- **Un hueco por resultado, de uno de dos tipos**, ya presente en el HTML que la app
  descarga hoy: `local-thumbnail` (biblionumber) o `qlees-thumbnail` (ISBN normalizado por
  el servidor). En 55 resultados de tres búsquedas: 41 Qlees (75 %) y 14 locales (25 %).
  Leer el tipo y el identificador **no cuesta ninguna petición**.
- **La ficha también tiene hueco** (`div#bookcover`); en la ficha guardada, de tipo Qlees.
- **Cómo lo hace la web:**
  - Qlees: **una sola** `POST /cgi-bin/koha/opac-checkresources.pl` por página con todos los
    ISBN separados por comas; XML con la URL de cada imagen (o `0`). Ruta **vetada** en
    `robots.txt`. Las imágenes vienen de `https://dixirep.qlees.es/application/GetImage.php`
    con un token opaco (tercero, no el OPAC).
  - Local: **una** `GET /cgi-bin/koha/opac-checklocalresources.pl?biblionumber={id}` por
    hueco (JSON `image`) y, si hay imagen, `opac-image.pl?thumbnail=1&biblionumber={id}`.
    Ninguna de las dos rutas está vetada.
  - `opac-image.pl` devuelve una imagen genérica, sin error, si no hay portada: la URL
    directa no distingue "sin portada" de "portada".
  - Sin portada, los dos scripts usan un relleno de Qlees con el título en la URL, a veces
    por **http sin cifrar**.
  - Sin manejador de error: si algo falla, el hueco queda vacío.
- **Qlees** recoge cubiertas de Internet y las bibliotecas suben las que faltan desde Koha
  (documento de la Rede de 2020, leído solo a través del resumen de un buscador).
- **Aviso legal** del portal de la Rede: autoriza reutilizar la información del portal
  citando la fuente; no menciona el catálogo, las cubiertas, Qlees ni el acceso
  automatizado, ni da un contacto para pedir permisos.
- **Coil 3:** última versión 3.7.0, publicada el 2026-12-08 (Maven Central y GitHub). La
  guía oficial de Compose "Load an image from the internet" cita Coil y Glide.

### Hechos nuevos (2026-12-17; detalle en `koha-opac.md`, 6.9)
- **Vía por ISBN sin el OPAC ni Qlees** (hallazgo del usuario):
  `https://static.cegal.es/imagenes/marcadas/{7 primeros dígitos}/{12 primeros dígitos del ISBN-13}.gif`
  (ISBN-10: `978` + 9 dígitos). Es la ruta que usa todostuslibros.com (de CEGAL) para sus
  portadas; no está documentada; `robots.txt` del host: 404.
- **Cobertura medida en 43 ISBN** (dos muestras sesgadas): 77 % (intervalo 62-87 %); 100 %
  en prefijos posteriores a 2007 y 64 % en los anteriores; 53 % en libros en gallego de
  Galaxia. Estimación sobre **todos** los resultados (solo el 75 % tiene ISBN válido):
  **47-65 %**, en el límite del umbral del usuario.
- Sin portada responde con un relleno fijo y detectable (3.963 bytes, md5 conocido).
  Todas llevan la marca de agua "TODOS TUS LIBROS .COM". 1 de 29 portadas era de otro
  libro (ISBN mal catalogado, con dígito de control válido).
- **Condiciones de CEGAL:** sus avisos legales exigen "consentimiento expreso" para
  reproducir o comunicar sus imágenes; no hay API, afiliación ni servicio para bibliotecas;
  la única vía oficial para terceros es enlazar `https://www.todostuslibros.com/isbn/{ISBN}`.
  `robots.txt` de todostuslibros.com veta `/cubiertas` (otro host).
- **Privacidad:** cada imagen envía a CEGAL la IP y el ISBN (qué libros ve el usuario).

### No verificado
- **Cobertura real:** cuántos huecos tienen de verdad una imagen (Qlees o local). En el
  navegador "cada resultado tiene imagen" no lo prueba, por los rellenos. Se mide como
  indica `koha-opac.md`, 6.7.
- Quién opera Qlees, sus condiciones de uso, si el token `img=` es estable y si
  `dixirep.qlees.es` tiene `robots.txt`.
- Si `<image>` de Qlees siempre es https (solo se ha visto una URL, https).
- Si `image` del JSON local es una URL absoluta o relativa.
- Si la ficha de un registro sin ISBN tiene hueco local.
- Que las cubiertas se puedan reutilizar: sus derechos suelen ser de terceros (editoriales).
  Esto **no es asesoramiento legal**.
- Cuántas filas se ven a la vez (depende de la altura de la fila que fije el designer; se
  supone que unas 5 o 6) y cuántas compone de más la `LazyColumn` por adelantado
  (precarga de elementos de Compose; no comprobado para la versión del proyecto).

## Options considered

Coste en peticiones, con una página de 20 y el reparto medio (15 Qlees y 5 locales). "Hoy"
= 1 petición al OPAC por página y 1 por ficha. "Perezosa" = solo cuando la fila se
compone en pantalla.

| Opción | OPAC por página (además de la búsqueda) | Tercero por página | Ficha (además de `opac-detail.pl`) | Cobertura máxima (huecos) | `robots.txt` |
|--------|------------------------------------------|--------------------|-------------------------------------|---------------------------|--------------|
| A. Sin portadas | 0 | 0 | 0 | 0 % | — |
| B1. Local directa | hasta 5 imágenes (perezosa) | 0 | 0 (ISBN) o 1 (local) | 25 %, con la imagen genérica de Koha en las que no tienen | Permitido |
| B2. Local comprobada | 5 `checklocalresources` + hasta 5 imágenes | 0 | 0 (ISBN) o 2 (local) | 25 % | Permitido |
| C. Local + Qlees como la web | 1 `checkresources` + 5 `checklocalresources` + hasta 5 imágenes = hasta 11 | hasta 15 imágenes (perezosa) | 1 `checkresources` + 1 imagen de tercero (ISBN) o 2 al OPAC (local); 0 si ya se resolvió en la lista (caché en memoria) | 100 % de huecos (portadas reales sin medir) | `checkresources` **vetado** |
| D. Vía acordada con la Rede | Depende de lo que ofrezca | Depende | Depende | Depende | Con permiso |
| E. CEGAL por ISBN (añadida 2026-12-17) | **0** | hasta 15 imágenes (perezosa), 0 si están en caché | 0 al OPAC; 1 imagen o 0 si ya se cargó en la lista | ~47-65 % de los resultados (estimado, sesgado; 6.9.5) | Sin reglas en el host; `/cubiertas` vetado en otro host |
| E+L. E + local de la Rede para los sin ISBN | hasta 5 imágenes (B1) o 5 + 5 (B2) | como E | como E o como B | E + hasta 25 % (local sin medir) | Como B y E |

### Option A - Sin portadas (decisión vigente del 2026-12-07)
- Pros: cero peticiones nuevas; ninguna dependencia ni diseño nuevos; nada que cambiar.
- Contras: no cumple lo que el usuario pide ahora.
- Impacto: ninguno.

### Option B - Solo portada local por biblionumber
Dos variantes: **B1** pide directamente `opac-image.pl?thumbnail=1&biblionumber={id}` para
cada fila local visible; **B2** pregunta antes a `opac-checklocalresources.pl` (como la web)
y solo pide la imagen si existe.
- Pros:
  - No toca rutas vetadas: no necesita permiso.
  - Todo en el mismo servidor, por https.
  - B1 es una petición por fila local visible, sin parseo nuevo de respuestas.
- Contras:
  - **Cobertura máxima del 25 %** de los resultados, por debajo del umbral del usuario (al
    menos la mitad); la real puede ser menor (no medida).
  - B1 muestra la imagen genérica de Koha cuando no hay portada (no se distingue sin
    comparar bytes, frágil).
  - B2 depende de un script propio de la personalización (`checklocalresources.pl` no es
    de Koha), con un JSON sin documentar.
  - Paga casi todo el coste de la opción C (librería, diseño, contratos) para una cuarta
    parte de las filas.
- Impacto: ADR de librería de imágenes; cambio de contratos y de los diseños aprobados;
  ADR-001 se amplía con `opac-image.pl` (y `checklocalresources.pl` en B2).

### Option C - Local + Qlees, replicando la web
Por cada página cargada: la app lee los huecos del HTML que ya descarga; hace **una**
`POST` a `opac-checkresources.pl` con los ISBN de esa página (como la web) y las
`checklocalresources` de las filas locales; las imágenes se piden de forma perezosa, solo
para las filas visibles. La ficha hace lo mismo para su único hueco, salvo que la URL ya
esté resuelta desde la lista (caché en memoria de `:data`).
- Pros:
  - La única vía con cobertura potencial alta (75 % de huecos Qlees + 25 % locales).
  - El tráfico se parece al de un navegador en la misma página (supuesto: el servidor lo
    ve igual que a la web).
  - La `POST` de Qlees es una por página, del mismo orden que la búsqueda ya aceptada.
- Contras:
  - **Contraviene el veto de `opac-checkresources.pl`** en `robots.txt` sin permiso: un
    riesgo como el aceptado en ADR-001 para `opac-search.pl`, pero en otra ruta.
  - De 1 a hasta 12 peticiones al OPAC por página, en ráfaga, y hasta 15 a un tercero
    (`dixirep.qlees.es`) cuyas condiciones no se conocen.
  - Depende de dos scripts de la personalización y de un servicio de terceros: si cambian,
    las portadas desaparecen (sin romper la lista, ver "Consecuencias").
  - Resolver la página entera de golpe es "precargar" la URL de filas aún no visibles; las
    imágenes, en cambio, solo se piden para filas visibles. Hay que decidir si eso encaja
    en ADR-001 ("nunca precargadas").
  - Derechos de las cubiertas sin aclarar.
- Impacto: ADR-001 se amplía (rutas nuevas y, si se acepta, la resolución por página);
  ADR de librería; ADR de red de imágenes; contratos, `ui-models.md` y diseños.

### Option D - Pedir permiso a la Rede y usar la vía que indique
Antes de implementar, el usuario escribe a la Rede (borrador de preguntas abajo). Según la
respuesta: C con permiso explícito para `checkresources`, una vía más estable si existe
(por ejemplo, una URL de Qlees por ISBN, una API o una versión más moderna de Koha), o A si
la respuesta es negativa.
- Pros: la vía legítima; puede aclarar a la vez los derechos de las cubiertas y regularizar
  el uso de `opac-search.pl` (ADR-001 prevé revisarlo si la Rede responde).
- Contras: plazo incierto y sin garantía de respuesta; mientras tanto no hay portadas.
- Impacto: un ADR nuevo sobre ADR-001 si la Rede da permiso o una API.

### Option E - Portadas de CEGAL por ISBN (`static.cegal.es`), añadida 2026-12-17
El parser lee el ISBN que ya trae el HTML (atributo `class` del hueco Qlees en la lista;
hueco de `div#bookcover` o ISBN del detalle en la ficha), la app calcula la URL y pide la
imagen solo para las filas compuestas en pantalla. Si la respuesta es el relleno de CEGAL
(tamaño y hash), no es una imagen o falla, la fila muestra el relleno propio. Los resultados
sin ISBN muestran siempre el relleno propio.
- Pros:
  - **Cero peticiones nuevas al OPAC** y ninguna ruta vetada del OPAC: ADR-001 no cambia.
  - Sin paso de resolución: la URL sale del ISBN, estable y apta para caché (180 días).
  - Un solo host, un solo formato y HTTP/2; la ficha reutiliza la imagen de la lista.
  - Cobertura medida (no solo huecos): mejor que Open Library (~23 %) y que cualquier
    opción gratuita estudiada el 2026-12-07.
- Contras:
  - **Sin permiso:** las condiciones escritas de CEGAL exigen consentimiento expreso; ruta
    no documentada que pueden cambiar o proteger en cualquier momento.
  - Cobertura estimada en el límite del umbral del usuario, peor en libros antiguos y en
    gallego; muestras pequeñas y sesgadas.
  - Marca de agua visible sobre cada portada; ~3 % de portadas ajenas sin forma de
    detectarlas sin más peticiones.
  - Envía a un tercero la IP y los ISBN que ve el usuario (privacidad; ver 6.9.4).
- Impacto: no toca ADR-001; ADR de librería de imágenes y ADR de red de imágenes (caché en
  disco, cliente propio, concurrencia, detección del relleno); contratos, `ui-models.md` y
  diseños como en B y C; texto de privacidad si la app sale del uso personal.

### Option E+L - E y, para los resultados sin ISBN, la portada local de la Rede
- Pros: cubre también parte del 25 % sin ISBN.
- Contras: vuelve a pedir al OPAC (lo que el usuario quiso evitar el 2026-12-07); la
  cobertura local real no está medida y B1 muestra la imagen genérica de Koha sin poder
  distinguirla.
- Impacto: el de B más el de E.

### Borrador de preguntas para CEGAL (no enviado)
En `koha-opac.md`, 6.9.8, con el canal de contacto.

### Borrador de preguntas para la Rede (no enviado)
El canal de contacto no está verificado (el aviso legal no da ninguno); el usuario decide
cuánto se identifica y cómo describe la app.
1. ¿Autorizan que una app gratuita de uso personal consulte `opac-search.pl` y
   `opac-detail.pl`, solo cuando la persona busca o abre una ficha, nunca en segundo plano?
2. ¿Autorizan que muestre las portadas como la web: una petición a
   `opac-checkresources.pl` por página de 20 resultados (ruta vetada hoy en `robots.txt`),
   `opac-checklocalresources.pl` y `opac-image.pl`?
3. ¿Se pueden mostrar en la app las imágenes servidas por `dixirep.qlees.es`? ¿Quién opera
   Qlees y tiene condiciones de uso? ¿Quién tiene los derechos de las cubiertas?
4. ¿Hay una vía más estable o preferida (API de Koha, URL de imagen por ISBN, SRU u otra)?
   ¿Está prevista una actualización de Koha o de la plantilla?
5. ¿Es estable la dirección de cada imagen? ¿Se puede guardar la imagen en el dispositivo
   y durante cuánto tiempo?
6. ¿Tienen límites de ritmo, horario o requisitos de identificación (User-Agent, contacto)?
7. ¿Piden alguna atribución visible en la app (por ejemplo, "Portadas: Rede de Bibliotecas
   de Galicia")?

## Recomendación del architect (2026-12-17, sustituye a la del 2026-12-16)
**E, con relleno propio para los resultados sin ISBN (no E+L), condicionada a tres cosas:**
1. **Medir antes la cobertura en búsquedas reales del usuario** (`koha-opac.md`, 6.9.7,
   punto 1). Si baja claramente de la mitad de los resultados, A sigue siendo lo sensato:
   el coste (diseño, librería, contratos) no compensa.
2. **Uso personal y de grupo reducido**, como fija la spec. Si la app se va a publicar en
   una tienda, primero el permiso de CEGAL (no se recomienda E sin él).
3. **Escribir a CEGAL en paralelo** (borrador en 6.9.8) y retirar las portadas si responde
   que no: con la degradación prevista, retirarlas solo deja el relleno propio.

Además, reglas que el ADR de red de imágenes debería fijar: no recortar ni tapar la marca de
agua; no buscar versiones sin marca; nunca empaquetar ni servir portadas desde un servidor
propio; sin `Referer` ni cookies; concurrencia limitada; caché en disco con tope.

Por qué E y no C o D: E no añade ninguna petición al OPAC ni toca rutas vetadas (lo que el
usuario quería evitar el 2026-12-07), tiene cobertura medida y no depende de un tercero
desconocido (Qlees) ni de un script de la personalización. C sigue necesitando una ruta
vetada; D depende de una respuesta de la Rede sin canal conocido.

Incertidumbre: la cobertura real en el fondo de la biblioteca (muestras pequeñas y
sesgadas), la reacción de CEGAL al uso sin permiso, la estabilidad de una ruta no
documentada y la lectura legal (inferencia, no asesoramiento).

## Recomendación del architect del 2026-12-16 (sustituida por la anterior)
**D, manteniendo A mientras tanto, y medir antes la cobertura.**
1. Primero, el usuario mide en su navegador la cobertura real (`koha-opac.md`, 6.7): es
   barato y puede cerrar el debate (si Qlees da, por ejemplo, menos de la mitad de portadas
   reales, ninguna opción alcanza el umbral).
2. Si la cobertura compensa, pedir permiso (D). Con permiso, implementar C (o la vía que
   ofrezcan).
3. **B no se recomienda**: paga casi todo el coste para un máximo del 25 %.
4. Si la Rede no responde, la opción C sin permiso es una decisión de riesgo del usuario,
   comparable a la de ADR-001 (una petición vetada por página, como la búsqueda), con más
   tráfico total y un tercero de por medio.

Incertidumbre: la cobertura real (no medida), la reacción del operador a una ráfaga de
hasta 12 peticiones por página (no medible sin probarlo) y los derechos de las cubiertas.

### Diseño técnico común a B, C y D (boceto, no es contrato)
Se concretará en `contracts.md` y `ui-models.md` solo cuando este ADR y los que dependen
de él estén Accepted.
- **Parser:** el de la lista y el de la ficha leen el hueco y devuelven una referencia de
  portada (`Qlees(isbn)`, `Local(biblionumber)` o ninguna), sin peticiones.
- **Dominio:** `BookSummaryModel` y `BookDetailModel` ganan un campo de referencia de
  portada; un caso de uso nuevo resuelve las referencias de una página a URLs (una
  operación por página en C, en `:data`), con una caché en memoria de URLs resueltas para
  que abrir la ficha desde la lista no repita la petición.
- **Errores:** un fallo al resolver o cargar una portada nunca se muestra como error ni
  bloquea la lista o la ficha: la fila muestra el relleno propio. No entra en
  `CatalogError` y no se reintenta solo (ADR-007, punto 4).
- **UI:** `BookSummaryUIModel` y `BookDetailUIModel` ganan un estado de portada (pendiente,
  sin portada o URL). La imagen se carga en la fila de forma perezosa.
- **Relleno:** nunca se pide `GetImage.php?img=none` (manda el título a un tercero y a
  veces por http); la app dibuja su propio relleno, que diseña el designer.
- **http sin cifrar:** `app/src/main` no declara configuración de seguridad de red
  (verificado) y, con targetSdk 28 o superior, Android bloquea por defecto el tráfico sin
  cifrar (dato conocido, no consultado en esta sesión; el manifiesto fusionado no se ha
  revisado). Una URL `http://` se descarta o se pasa a https si el servidor lo
  admite (no verificado); no se abre el tráfico sin cifrar.
- **Fuera de alcance:** portadas en Favoritos (más peticiones en otra pestaña).

## Decision
**Opción E: portadas de `static.cegal.es` por ISBN, con relleno propio de la app para los
resultados sin ISBN o sin portada.** Accepted el 2026-12-17.

Palabras del usuario, transmitidas literalmente por la sesión principal (2026-12-17):
"Descartamos Dilve, no me compensa pagar. Quiero implementar CEGAL, lo de usar la url del
tipo https://static.cegal.es/imagenes/marcadas/9788496/978849687421.gif"

Respuestas del usuario a las tres dudas que dejaba abiertas la recomendación, transmitidas
literalmente por la sesión principal (2026-12-17): "1. Personal o, como mucho, a un amigo.
2. Haz una investigación para ver los requisitos legales, de uso, etc. 3. Cuando esté
implementado, antes de hacer merge, haré prueba".

- **DILVE: descartada.** Motivo del usuario: no le compensa pagar.
- **A, B, C, D y E+L: descartadas de momento.** Nada impide reabrirlas con un ADR nuevo (por
  ejemplo, D si la Rede o CEGAL responden, o E+L si la cobertura medida no basta).
- Ejemplo del usuario comprobado contra el HTML guardado: el hueco `qlees-thumbnail6` de
  `search-keyword-frank-miller.html` lleva `class="9788496874213"`; sus 12 primeros dígitos
  son `978849687421` y los 7 primeros `9788496`, la misma URL que cita el usuario.

### Condiciones de la decisión
| # | Condición | Respuesta del usuario | Qué implica |
|---|-----------|-----------------------|-------------|
| a | Alcance de la app | Uso personal "o, como mucho, a un amigo". Sin publicar en una tienda | Rige la lectura de `koha-opac.md`, 6.9.9 (alcance personal y una persona más). Si algún día se publica, hace falta antes un ADR nuevo y el permiso escrito de CEGAL (6.9.9, "Si algún día se publica") |
| b | Escribir a CEGAL | No por ahora: pide investigar en su lugar los requisitos legales y de uso | Investigación añadida en `koha-opac.md`, 6.9.9. **No hay permiso de CEGAL**: la app usa una ruta no documentada sin consentimiento expreso. El borrador de 6.9.8 se conserva por si el usuario cambia de idea |
| c | Medir la cobertura | La prueba el usuario con la funcionalidad ya implementada, antes de fusionar la rama | **Criterio de aceptación del bloque** (`ui-models.md`, 7.8): la rama de portadas no se fusiona hasta esa prueba. No es un paso previo a implementar. Si la cobertura no le convence, se decide entonces (retirar, mantener o reabrir otra opción) |

Sin contestar todavía (pregunta 4 de la entrada del 2026-12-17 de `docs/open-questions.md`):
si el usuario acepta el ~3 % de portadas de otro libro (ISBN mal catalogado, no detectable)
y la marca de agua visible. La decisión de adoptar E no se interpreta como respuesta; se
recoge como decisión pendiente para la prueba del bloque.

### Lo que este ADR deja a otros ADRs (ambos Proposed el 2026-12-17)
1. [ADR-047](ADR-047-libreria-de-imagenes-para-portadas.md): librería de imágenes (Coil 3
   frente a solución propia con `BitmapFactory`).
2. [ADR-048](ADR-048-politica-de-red-de-las-portadas.md): política de red de las portadas
   (host, User-Agent, concurrencia, carga perezosa, caché, relleno de CEGAL, ISBN,
   degradación).

Motivo: es la única vía con cobertura medida que no añade ninguna petición al OPAC ni toca
rutas vetadas (lo que el usuario quería evitar el 2026-12-07) y no tiene coste económico.
El riesgo aceptado es el de usar sin permiso una ruta no documentada de CEGAL, acotado al
uso personal y de una persona más, con degradación al relleno propio si deja de funcionar.

## Consequences
Con E (ADR-001 no se amplía; la política de red de imágenes fija además las reglas de la
recomendación del 2026-12-17). Texto anterior a la decisión, que se mantiene:
- **ADRs nuevos, en este orden, solo después de aceptar este:**
  1. **Librería de imágenes** (dependencia nueva, Important): Coil 3 (3.7.0,
     `coil-compose` y `coil-network-okhttp`; citada por la guía oficial de Compose, prueba
     de estándar de facto de ADR-013) frente a un cargador propio como el de ADR-043, que
     en una lista de red tendría que hacer caché, cancelación al desplazar, reducción al
     tamaño del hueco y deduplicación. Recomendación previa: Coil 3, porque ADR-043 lo
     descartó para 5 ficheros locales, no para una lista con red, y la guía oficial lo
     recomienda para imágenes de UI. Ese ADR verificará licencia, compatibilidad con
     Kotlin 2.4.21, Compose BOM 2026.12.00 y OkHttp 5.5.1, y en qué módulo se crea el
     cargador sin romper las capas (ADR-003; OkHttp vive en `:data`).
  2. **Política de red de las imágenes** (amplía o sustituye en parte ADR-007): el
     interceptor de `language=es-ES` solo para el OPAC; User-Agent hacia el tercero;
     redirecciones (el cliente actual no las sigue, ADR-030); sin http; caché de imágenes
     en memoria o también en disco (ADR-007 fija "sin caché" y la spec excluye la caché
     de búsquedas y fichas en la v1).
- **ADR-001:** se amplía con las rutas de portadas (y se sustituye en parte si la Rede da
  permiso o una API).
- **Documentos:** `contracts.md` (secciones 3 y 4), `ui-models.md` (lista y ficha, pasos
  nuevos de un bloque `feature/covers`), `conventions.md`, `modules.md`.
- **Fuera de `docs/architecture/`:** el usuario debe añadir las portadas a la spec; el
  designer debe rediseñar la fila de la lista y la ficha (tamaño del hueco, relleno,
  carga), y el usuario volver a aprobarlas. Hoy los diseños aprobados no reservan espacio
  (decisión del 2026-12-07).
- **Developer:** ninguna tarea hasta que estén Accepted este ADR, los dos ADRs anteriores y
  los diseños.

Si se elige A: no cambia nada; la entrada del 2026-12-07 sigue vigente.

Concreción tras la decisión (2026-12-17):
- **ADRs nuevos:** ADR-047 (librería) y ADR-048 (red de las portadas), Proposed. ADR-048
  depende de ADR-047 en la parte de caché (quién la hace); se debaten en ese orden.
- **Documentos actualizados como plan** (no vigente para el developer): `contracts.md`
  (sección 3d), `ui-models.md` (sección 5f y bloque 7.8), `modules.md` (sección
  "Portadas"), `conventions.md` (sección "Portadas") y `navigation.md` (sin cambios de
  rutas). Investigación legal del alcance concreto en `koha-opac.md`, 6.9.9.
- **Parser:** el actual **no** extrae el ISBN del hueco. `parseSearchResults` no lee
  `qlees-thumbnail`; `parseBookDetail` lee los ISBN del COinS (`rft.isbn`, texto sin
  normalizar) y no `div#bookcover`. Hace falta un paso de parser (7.8, P2).
- **La entrada del 2026-12-07 ("sin portadas en la v1")** queda sustituida por esta
  decisión; no se modifica (registro).
- **Fuera de `docs/architecture/`:** el usuario actualiza `docs/product/spec.md` (portadas
  en lista y ficha, tercero que recibe IP e ISBN, caché de imágenes, que la spec hoy no
  contempla) y el designer rediseña la fila y la ficha (preguntas en
  `docs/open-questions.md`, entrada del 2026-12-17 para el designer).
- **Bloque:** `feature/covers`; **no se fusiona** hasta la prueba de cobertura del usuario
  (condición c).

## Sources
| Fuente | Dato verificado | Fecha de consulta |
|--------|-----------------|-------------------|
| `data/src/test/resources/search-quijote.html`, `search-keyword-frank-miller.html`, `detail-1803751.html`, `no-results.html` | Huecos de portada por resultado y en la ficha; llamadas a los dos scripts; CSS | 2026-12-16 |
| Página `q=batman` guardada por el usuario (`koha-opac.md`, sección 6) | 12 Qlees y 5 locales de 17 | 2026-12-07 |
| https://catalogo-rbgalicia.xunta.gal/opac-tmpl/bootstrap/js/qlees.js | Una `POST` por página con los ISBN unidos por comas; XML; rellenos; sin manejador de error | 2026-12-16 |
| https://catalogo-rbgalicia.xunta.gal/opac-tmpl/bootstrap/js/localcovers_18.1103002037.js | Una `GET` por hueco local; JSON `image`; sin manejador de error | 2026-12-16 |
| https://git.koha-community.org/Koha-community/Koha/raw/branch/18.11.x/opac/opac-image.pl | Imagen genérica sin error si no hay portada; `Expires` 30 min | 2026-12-16 |
| https://git.koha-community.org/Koha-community/Koha/raw/branch/18.11.x/opac/opac-checklocalresources.pl | HTTP 404: no es un script de la comunidad | 2026-12-16 |
| https://catalogo-rbgalicia.xunta.gal/robots.txt (`koha-opac.md`, sección 2) | `Disallow: /cgi-bin/koha/opac-checkresources.pl` | 2026-12-04 |
| https://rbgalicia.xunta.gal/gl/aviso-legal | Reutilización de la información del portal; nada sobre catálogo, cubiertas ni acceso automatizado | 2026-12-16 |
| https://rbgalicia.xunta.gal/sites/default/files/media/document/2023-11/procedemento_subir_portadas_en_qlees_v._1.pdf | Qlees recoge cubiertas de Internet; subida manual desde Koha. **Solo a través del resumen del buscador web** (no se pudo extraer el texto) | 2026-12-16 |
| https://repo1.maven.org/maven2/io/coil-kt/coil3/coil-compose/maven-metadata.xml y https://github.com/coil-kt/coil/releases | Coil 3.7.0, 2026-12-08 | 2026-12-16 |
| https://developer.android.com/develop/ui/compose/graphics/images/loading | Imágenes de Internet: librerías de terceros, cita Coil y Glide | 2026-12-16 |
| `data/.../repository/DefaultCatalogRepository.kt`; `app/src/main` (sin `networkSecurityConfig`) | `PAGE_SIZE = 20`; sin configuración de seguridad de red | 2026-12-16 |
| Mediciones en `static.cegal.es` (41 GET de la sesión principal, 16 del architect) y páginas de todostuslibros.com, cegal.es y dilve.es; lista completa en `koha-opac.md`, "Fuentes" | Opción E: URL, cobertura, relleno, cabeceras, condiciones de uso, contacto | 2026-12-17 |
| Resúmenes de TJUE C-392/19 y LG München I 3 O 17493/20 (no las sentencias completas) | Enlace e inserción de obras; IP enviada a terceros | 2026-12-17 |
| `data/src/main/.../SearchResultsParser.kt`, `BookDetailParser.kt`; `data/src/test/resources/search-keyword-frank-miller.html` y `detail-1803751.html` | El parser no lee el hueco; ISBN del ejemplo del usuario en `qlees-thumbnail6`; `div#bookcover` en la ficha | 2026-12-17 |
| Fuentes legales del alcance personal (RGPD, AEPD, TJUE C-40/17, LPI art. 31): lista en `koha-opac.md`, 6.9.9 y "Fuentes" | Condición (b) | 2026-12-17 |
