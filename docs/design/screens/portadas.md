# Portadas en la lista de resultados y en la ficha

Estado: **Approved (2026-12-17)**. Palabras del usuario, transmitidas literalmente por la
sesión principal: "Recomendadas las tres, apruebo el diseño". Las tres decisiones Important,
todas con la recomendación del designer: (1) fila de la lista con la miniatura A de
72 × 96 dp; (2) portada de la ficha de 90 × 120 dp junto al título, no grande y centrada;
(3) hueco siempre presente con relleno propio, aunque no haya ISBN (excepción asumida al
principio 7 de experience.md). Este diseño sustituye a la decisión del 2026-12-07 de no
reservar espacio para portada (sustituida por ADR-046) y ya está integrado en
[busqueda-y-resultados.md](busqueda-y-resultados.md), [ficha.md](ficha.md),
[experience.md](../experience.md) y [visual-criteria.md](../visual-criteria.md).

**Caja 2:3 y borde ajustado a la imagen (Approved, 2026-12-29),** tras probarlo en el móvil.
Palabras del usuario, transmitidas literalmente por la sesión principal: "prueba a ajustar el
borde a la portada"; "No me gusta que haya tanto padding, queda raro"; "Las portadas quedaron
perfectas"; y "sí, actualiza el diseño, haz commit y abre el PR". Sustituye a las cajas de 3:4 y
a las franjas laterales; las medidas vigentes son las de la sección 5.

Mockups (Approved): [portadas-lista.html](../mockups/portadas-lista.html) (la alternativa B
queda descartada, solo como registro) y [portadas-ficha.html](../mockups/portadas-ficha.html).

Palabras del usuario, transmitidas por la sesión principal: "Quiero mostrar una imagen en
cada una de las obras de la lista de resultados, además de la pantalla de detalle."
(2026-12-16); "Quiero implementar CEGAL, lo de usar la url del tipo
https://static.cegal.es/imagenes/marcadas/9788496/978849687421.gif" (2026-12-17); "No hay
problema por la marca de agua. Si hay errores en los isbn, no podemos hacer nada."
(2026-12-17). Uso personal o, como mucho, con un amigo.

## 1. Qué cambia en lo Approved (integrado el 2026-12-17)

| Documento | Sección afectada | Cambio |
|-----------|------------------|------------------|
| screens/busqueda-y-resultados.md | Contenido, punto 3 (tarjetas) | La tarjeta gana una caja de portada a la izquierda |
| screens/busqueda-y-resultados.md | Estados, 2 (cargando) | Las cinco tarjetas fantasma reservan la caja de la portada |
| screens/busqueda-y-resultados.md | Accesibilidad | La portada es decorativa; la tarjeta se lee igual que hoy |
| screens/ficha.md | Contenido, punto 1 (cabecera) | La cabecera lleva la portada a la izquierda del título |
| screens/ficha.md | Estados, 2 (cargando) | El esqueleto reserva el hueco de la portada |
| screens/favoritos.md | Secciones 3 y 12 (2026-12-22) | Favoritos pasa a tener portadas: antes "fuera de alcance, ADR-046"; ahora la misma caja de 72 × 96 dp a la izquierda de la cabecera y los ejemplares (palabras del usuario: "Apruebo el diseño A."; ver [favoritos-portadas.md](favoritos-portadas.md)) |
| experience.md | Principio 7 ("Datos incompletos sin ruido") | Excepción: sin portada se muestra el relleno propio, no se omite el hueco |
| experience.md | Principio 4 ("Honestidad con la espera") | La portada que tarda se anuncia con un esqueleto; si falla no hay error visible |
| experience.md | Sensación de uso | Una línea sobre las portadas (carga perezosa, sin errores) |
| visual-criteria.md | Sección 1 (color) | Dos roles que "no tenían uso previsto" pasan a usarse: surfaceContainerLowest y surfaceContainerHighest. Ningún valor nuevo |
| visual-criteria.md | Sección 3 (forma) | Caja de portada con esquina de 4 dp (excepción a los 16 dp de las tarjetas, ver 5) |
| visual-criteria.md | Sección 4 (espaciado) | Medidas de la caja (72 × 96 dp en la lista, 90 × 120 dp en la ficha) y separación de 12 dp |
| visual-criteria.md | Sección 5 (componentes) | Tarjeta de resultado con portada; esqueletos con hueco de portada |
| visual-criteria.md | Sección 6 (movimiento) | Fundido de 150 ms al aparecer la imagen; sin él con "reducir animaciones" |
| visual-criteria.md | Sección 7 (accesibilidad) | Portada decorativa, sin foco ni texto hablado |
| portadas.md (4.3, 9, 11, 12), ficha.md, experience.md, visual-criteria.md (6 y 7) | Cambio del 2026-12-23 | En la ficha, con imagen pintada, tocar la portada la amplía (botón "Ampliar portada"); fundido de 200 ms de la capa. Ver [portada-ampliada.md](portada-ampliada.md) |

No cambian: paleta (ningún color nuevo), tipografía, navegación, barra inferior (64 dp), la
tarjeta de Favoritos, la tarjeta de socio y el icono de la app. Los cuatro documentos
afectados se reescribieron el 2026-12-17 para describir el diseño final y ya no llevan la
nota "Propuesta pendiente".

**Favoritos, lista compacta (Approved, 2026-12-28).** La fila de Favoritos usa una caja de
**43 × 64 dp** (unos 2:3; era de 48 × 64 dp hasta el 2026-12-29), no la de la lista. Mismas reglas de
caja, relleno, carga, error y accesibilidad (secciones 5 a 9): imagen entera, sin recortar y sin
nada encima. La marca de agua no se lee a este tamaño (Minor, a confirmar en la prueba). La
lista de resultados y la ficha no cambian. Ver [favoritos-cuadricula.md](favoritos-cuadricula.md).

## 2. Hechos que fijan el diseño (Accepted, no se discuten)

- Imagen GIF de unos 270 px de ancho y 200-405 px de alto; normalmente entre 2:3 y 3:4
  (alguna de 120 × 190). Marca de agua "TODOS TUS LIBROS .COM" en la esquina inferior
  derecha, que se ve y **no se recorta ni se tapa**. La imagen se muestra **entera**
  (escala "encajar").
- Sin ISBN válido, sin portada (relleno gris de CEGAL, que la app detecta) o con fallo:
  relleno propio, sin error visible ni reintento. Un ~3 % de ISBN mal catalogados muestra
  otra portada: aceptado por el usuario.
- Carga perezosa solo de las filas en pantalla, caché en memoria y en disco (ADR-048).
- Sin atribución visible.
- Las tarjetas de resultado **no llevan favorito** (diseño Approved): en la lista no hay
  ningún elemento que pueda ir sobre la esquina inferior derecha de la portada. En la
  ficha el corazón está en la barra superior, lejos de la portada.

## 3. Fila de la lista

### 3.1 Posición y disposición

La caja va a la **izquierda**, alineada arriba con el título (el relleno interior de 16 dp se
mantiene; la imagen va centrada dentro de la caja, sección 5).
A su derecha, con 12 dp de separación, la columna de texto de hoy: título (máximo 2 líneas),
autor y año, disponibilidad. La disponibilidad queda a la izquierda de la esquina inferior
derecha de la portada: nada se superpone a la imagen. Toda la tarjeta es un único destino
táctil (sección 9).

Razón de la izquierda: es el patrón habitual en listas de libros, la mirada llega primero a
la portada y después al título, y el texto de la derecha empieza siempre en el mismo punto
(buena alineación al recorrer la lista). A la derecha chocaría con el borde de lectura y
con futuros elementos de la esquina.

### 3.2 Alternativas (elegida la A el 2026-12-17; la B queda descartada, solo registro)

Las medidas de esta comparación son las de entonces (3:4). Desde el 2026-12-29 la caja de la
lista mide **64 × 96 dp** y el texto, unos 220 dp a 360 dp; la altura de la tarjeta no cambia.

| | **A (ELEGIDA): 72 × 96 dp** | B (descartada): 90 × 120 dp |
|---|---|---|
| Proporción de la caja | 3:4 | 3:4 |
| Altura de la tarjeta (cálculo a mano) | unos 128-130 dp, casi constante | unos 152 dp, constante |
| Cambio respecto a hoy (108-130 dp) | de -2 a +20 dp | de +22 a +44 dp |
| Ancho del texto a 360 dp | unos 212 dp | unos 194 dp |
| Filas completas en pantalla (suposición de 780 dp de alto, unos 560-590 dp de lista) | unas 4 (hoy unas 4,4-4,7) | unas 3,5 |
| Altura de una página de 20 filas | unos 2.760 dp | unos 3.200 dp |
| Nitidez (GIF de 270 px) | Sobra: 216 px a 3x, 288 px a 4x | Justa: 270 px a 3x; ampliada 1,3x a 4x |
| Marca de agua | Diminuta, apenas legible | Algo mayor, también apenas legible |
| Reconocer la portada | Aceptable | Mejor |

**Razón de la A (recomendación del designer, aprobada por el usuario).** La fila casi no crece porque el bloque de texto de dos líneas de
título ya mide unos 98 dp y la caja de 96 dp lo iguala; entran más filas, el texto tiene más
ancho (importa con fuente grande) y la imagen siempre se ve nítida. B se ve mejor pero cada
tarjeta pierde un 20 % de altura útil y recorrer 20 resultados exige más desplazamiento.
Las cifras de filas visibles dependen de la altura del móvil, que no está medida.

### 3.3 Altura de la fila: fija o variable

La **caja** es de tamaño fijo, en dp, aunque la imagen sea de otra proporción (sección 5): la
fila no cambia de altura cuando llega la imagen ni salta la lista. La **tarjeta** crece solo
si el texto es más alto que la caja (títulos de 2 líneas con fuente grande, disponibilidad
en dos líneas): altura mínima = 96 + 32 = 128 dp. No hay una altura de tarjeta fija:
descartada porque con fuente grande cortaría texto.

### 3.4 Casos pedidos

- **20 filas:** unas 2.760 dp por página con A. El ritmo es regular porque casi todas las
  tarjetas miden lo mismo (128-130 dp), con las variaciones del texto solo con fuente grande.
  Las filas sin ISBN (~25 %) usan el mismo hueco, así que la columna de portadas no tiene
  "agujeros" y el texto no baila.
- **Títulos largos:** el límite de 2 líneas con elipsis se mantiene. A 360 dp el texto
  mide unos 220 dp: un título largo ocupa 2 líneas igual que hoy.
- **Fuentes grandes (hasta 200 %):** la caja no escala con la fuente (es una imagen) y queda
  arriba, alineada con el título. La columna de texto crece hacia abajo. A 200 % el texto
  de unos 220 dp es muy estrecho (unos 11 caracteres de título por línea; quinto mockup de la alternativa A); es el
  coste de la propuesta y se acepta, porque el título completo está en la ficha y se lee
  entero con TalkBack. Alternativa **no adoptada** por ahora: bajar la caja a 56 × 75 dp con
  fuente de 150 % o más; se decidirá al probar en el móvil (a confirmar en la prueba del
  usuario).
- **Claro y oscuro:** la caja usa los roles ya definidos (sección 5); los dos temas están en
  el mockup.
- **Barra inferior de 64 dp:** sin cambios. La lista termina con el mismo relleno inferior;
  la portada no interactúa con la barra. La altura útil de la lista no cambia; solo caben
  algo menos de filas a la vez (ver 3.2).
- **Ancho de más de 640 dp:** igual que hoy (contenido centrado, ancho máximo); la caja no
  se ensancha.

## 4. Ficha

### 4.1 Posición y tamaño

Una caja de **80 × 120 dp (2:3)**, a la **izquierda de la cabecera**, alineada arriba, con el
título (headlineSmall), los autores y el año a su derecha, separados 16 dp. La imagen se pinta
**al inicio** de la caja (no centrada en horizontal), para que su borde izquierdo coincida con el
margen de la pantalla (sección 5). A 3x son 240 px de ancho, por debajo de los 270 px de la
imagen; a 4x se amplía unas 1,2 veces. Todo va dentro del contenido que se desplaza (la barra
superior no cambia).

Razón: la ficha existe para decir dónde está el ejemplar (principio 2 y "Dirección A:
ejemplares primero", aprobada). Con la portada al lado del título, la cabecera mide unos
128 dp y "Dónde encontrarlo" sigue en la primera pantalla. Alternativa **descartada**: portada
centrada y grande sobre el título (160 × 213 dp o más): empuja los ejemplares unos 200 dp
hacia abajo y obliga a ampliar la imagen por encima de su resolución (borrosa).

### 4.2 Pantallas estrechas, fuente grande y horizontal

- **Ancho de menos de 320 dp o fuente del sistema de 130 % o más** (cambiado el 2026-12-30; antes
  340 dp, y el móvil del usuario mide 339)**:** la cabecera se apila, con
  la portada (caja de 80 × 120 dp) alineada a la izquierda encima del texto, que ocupa todo el ancho
  (si no, el título quedaría en columnas de menos de 200 dp y, con fuente grande, de unos
  5 caracteres). Coste: "Dónde encontrarlo" baja de la primera pantalla (mockup 5). Aprobado el
  2026-12-30 tras la prueba en el móvil: "Me convence, actualiza el diseño y haz commit".
- **Horizontal:** sin diseño específico (decisión del 2026-12-07; ancho máximo de 640 dp). La
  portada va dentro del contenido que se desplaza, con el mismo tamaño y la misma disposición
  lateral (mockup 6). No se fija ni se oculta.
- **Rotar** conserva la ficha y la portada (la imagen sale de la caché de memoria).

### 4.3 Ampliar: sí, solo en la ficha y con imagen pintada (cambiado el 2026-12-23)

Tocar la portada de la ficha, **si hay una imagen pintada**, abre la capa de portada ampliada:
negra, a pantalla completa, sin zoom con gestos y sin indicador de que es pulsable (palabras del
usuario: "Apruebo el diseño con las tres recomendaciones"). Detalle en
[portada-ampliada.md](portada-ampliada.md). El esqueleto y el relleno propio no responden al
toque. En la lista y en Favoritos no cambia nada: tocar la portada sigue siendo tocar la fila o la
tarjeta.

*Historia:* el 2026-12-17 se decidió (Minor) que tocarla no hacía nada, porque el hueco ya está a
la resolución útil de la imagen; la propia sección preveía reabrirlo "con un diseño nuevo, como la
imagen ampliada de la tarjeta de socio". El usuario pidió la función el 2026-12-23.

### 4.4 Estados de la ficha

| # | Estado | Con portada |
|---|--------|-------------|
| 1 | Ideal | Portada (o relleno propio) en la cabecera |
| 2 | Cargando | Esqueleto con un bloque de 80 × 120 dp junto a las barras de título, autor y año; el resto igual que hoy |
| 5, 6 | Errores de la ficha | Sin portada (pantalla de error centrada, como hoy) |
| 7 | Sin ejemplares | Cabecera con portada como el estado 1 |
| 8 | Datos incompletos | Sin ISBN: relleno propio |
| 9 | Ya no está en el catálogo | Sin portada, como hoy |

El ISBN de la portada llega con los datos de la ficha; durante el esqueleto de la ficha no
se pide ninguna imagen. Al llegar los datos, la portada sale de la caché de memoria si ya se
vio en la lista (aparece sin esqueleto ni fundido); si no, sigue la carga de la sección 7.

## 5. La caja (hueco) de la portada

Misma regla en todas las pantallas con portada, con distinto tamaño. La **caja** es el sitio que
se reserva; el **marco** (fondo, borde y esquina) es lo que se ve alrededor de la imagen.

| Dónde | Caja (2:3) | Posición de la imagen en la caja |
|-------|------------|----------------------------------|
| Lista de resultados | 64 × 96 dp | Centrada |
| Favoritos | 43 × 64 dp (unos 2:3) | Centrada |
| Ficha | 80 × 120 dp | Al inicio en horizontal, centrada en vertical |
| Novedades de cómic | Ancho de la columna, máximo 160 dp; alto en 2:3 (104 × 156 dp a 360 dp) | Centrada |

- **La caja tiene tamaño fijo** (en Novedades, el que da la columna): no cambia cuando llega la
  imagen, así que ni el texto ni la lista se mueven.
- **La imagen se encaja entera** y con su proporción real: **nunca se recorta ni se deforma**. La
  marca de agua es parte de la imagen y se ve siempre.
- **El marco se ajusta a la imagen pintada,** no a la caja: no hay franjas de fondo. Lo que la
  imagen no ocupa de la caja queda transparente (se ve la tarjeta o el fondo de pantalla). Una
  imagen más ancha que 2:3 (por ejemplo 3:4) ocupa todo el ancho y deja hueco arriba y abajo; una
  más estrecha ocupa todo el alto y deja hueco a los lados. Consecuencia asumida: el borde
  superior de una imagen más ancha no queda a ras del título.
- **Fondo:** `surfaceContainerLowest` (claro #FFFFFF, oscuro #0C0F13). Ya no forma franjas.
- **Borde:** 1 dp `outlineVariant` (claro #C3C7CF, oscuro #42474E), pegado a la imagen: evita que
  una portada clara se funda con la tarjeta, es decorativo y no transmite información (el
  contraste de 3:1 no se exige). Excepción acotada a "sin bordes" de la sección 3 de
  visual-criteria.md.
- **Esqueleto y relleno propio:** ocupan **la caja entera** (todavía no hay, o no hay, imagen).
  Cuando llega una imagen de otra proporción, el fundido pasa de la caja a su marco.
- **Esquina de 4 dp** (no los 16 dp de la tarjeta): una esquina más redonda puede recortar
  los últimos píxeles de la marca de agua. Dónde exactamente cae la marca dentro de la
  imagen no está verificado; si en una prueba con portadas reales se ve tocada, bajar a 0 dp
  (Minor, una línea; a confirmar en la prueba del usuario con portadas reales).
- **Nada sobre la imagen:** ni favorito, ni etiqueta, ni insignia, ni icono de estado, ni
  degradado ni velo. En particular, la esquina inferior derecha queda libre. Cualquier
  elemento futuro (por ejemplo "nuevo") va fuera de la caja.
  **Excepción (Approved 2026-12-29, solo en Novedades de cómic;** palabras del usuario: "M2,
  apruebo el diseño"**):** la etiqueta "Nuevo" va sobre la portada, arriba a la izquierda **de la
  imagen pintada** (sin imagen, de la caja: esqueleto o relleno). La esquina inferior derecha y la
  marca de agua siguen libres, y la imagen sigue entera, sin recortar. Sustituye, solo ahí, la
  frase anterior sobre "nuevo". Ver [novedades-comic.md](novedades-comic.md). La spec la cambia el
  usuario.

## 6. Relleno propio

Cuando no hay ISBN válido, no hay portada, la imagen falla o no se puede decodificar, la
caja del mismo tamaño muestra:

- **Fondo:** `surfaceContainerHighest` (claro #DDE2E9, oscuro #32353B), sin borde.
- **Icono:** un libro abierto, de dos páginas separadas por un hueco (mismo motivo que el
  icono de la app, ver [icono-de-la-app.md](icono-de-la-app.md)), en `onSurfaceVariant`, de
  unos 32 dp en la lista, 24 dp en Favoritos, 40 dp en la ficha y 48 dp en Novedades, centrado
  en la caja.
- **Sin texto**, sin el título y sin color de acento: es un hueco tranquilo, no un elemento
  que pida atención. El libro abierto es una silueta de una sola tinta; no copia el degradado
  azul del icono para que no parezca una portada real.
- Contraste del icono sobre su fondo (cálculo ya hecho en visual-criteria.md,
  onSurfaceVariant sobre surfaceContainerHighest): 7,19 claro y 7,24 oscuro. Es decorativo, así
  que no está sujeto a umbral.
- El icono de libro es un recurso nuevo para el developer (el estilo exacto del trazo se
  dibuja a partir del mockup; no se ha definido un fichero vectorial).

## 7. Carga y transición

1. **Con ISBN, imagen pendiente:** la caja muestra el esqueleto existente (tonos #D6DCE6 /
   #2C323A con brillo #E3E8EF / #383F48, 1,4 s en bucle), sin borde. El resto de la fila se ve
   completo desde el primer momento: el texto no espera a la imagen.
2. **Sin ISBN:** relleno propio al instante, sin esqueleto (no hay nada que esperar).
3. **Llega la imagen:** fundido de **150 ms** del esqueleto (la caja entera) a la imagen con su
   marco ajustado.
4. **Falla o es relleno de CEGAL:** el mismo fundido de 150 ms del esqueleto al relleno propio.
   Un ISBN que ya falló en esta ejecución muestra el relleno al instante (ADR-048, punto 8).
5. **Imagen ya en la caché de memoria al componer la fila** (volver a la lista, abrir la
   ficha): aparece directamente, sin esqueleto ni fundido, para que desplazarse hacia atrás
   no parpadee.
6. **"Reducir animaciones" del sistema:** el esqueleto no brilla (tono fijo) y la imagen o el
   relleno sustituyen al esqueleto sin fundido, igual que con el resto de esqueletos
   aprobados. No hay animación de escala, desplazamiento ni "aparición" aparte.
7. **Primera búsqueda (esqueleto de lista):** cada tarjeta fantasma incluye un bloque de la
   caja (64 × 96 dp) con el brillo; al llegar los resultados la altura de la tarjeta no cambia.
8. Si la red es lenta, el esqueleto de una portada dura hasta que responde o vence el tiempo
   de espera del cliente (valor por defecto de OkHttp, ADR-048; no se muestra ninguna cifra).
   Durante ese tiempo la fila es plenamente utilizable.

## 8. Error

**Siempre el relleno propio, sin error, sin reintento y sin mensaje.** No se distingue "sin
ISBN" de "falló" ni "sin portada": para la persona usuaria es lo mismo (no hay portada), no
puede hacer nada y distinguirlos solo añadiría ruido (principio 7). Coincide con la
recomendación del architect. Desaparece el esqueleto y no queda rastro. Si CEGAL cambia su
ruta, toda la app muestra el relleno sin romper nada. Es Minor.

## 9. Interacción y accesibilidad

- **Tocar la portada = tocar la fila:** la tarjeta es un único destino (como hoy), sin foco,
  sin ripple ni respuesta propia sobre la caja; abre la ficha. En la ficha, con imagen
  pintada, la caja es un botón que abre la portada ampliada (sección 4.3); el esqueleto y el
  relleno no responden al toque.
- **TalkBack (decisión Minor del designer, conforme a la pauta "no preguntar sobre
  TalkBack"):** en la lista y en Favoritos la portada, el esqueleto y el relleno son
  **decorativos**: sin descripción de contenido y fuera del orden de foco. La tarjeta se lee
  exactamente igual que hoy ("Quichotte. Salman Rushdie, 2019. Disponible.") y no se anuncia que
  cargue, falle o falte una portada. En la ficha, con imagen pintada, la caja es un botón
  "Ampliar portada" (cambiado el 2026-12-23; ver [portada-ampliada.md](portada-ampliada.md),
  sección 9); el esqueleto y el relleno siguen decorativos. El título es el encabezado. El
  anuncio de carga de la lista ("Buscando…") y de la ficha ("Cargando ficha…") no cambia.
- **La portada no transmite información que no esté ya en el texto** (título, autor): no hay
  nada que perder si no se ve. Nunca se usa la portada como único indicador de nada.
- **Contraste:** el relleno es decorativo; el borde de la caja es decorativo; el texto sigue
  sobre `surfaceContainer`, sin cambios.
- **Área táctil:** la tarjeta completa, como hoy (más de 48 dp).
- **Fuente grande:** ver 3.4 y 4.2.

## 10. Atribución

**No hay atribución visible** en este alcance (uso personal; recomendación del architect y
decisión ya recogida en `docs/open-questions.md`). No se propone ni se dibuja. Si la app se
publicara alguna vez, habría que reabrirlo junto con el permiso de CEGAL.

## 11. Textos

La propuesta **no añade ningún texto visible** (el relleno no lleva texto). No cambian los
textos de las dos pantallas ni de los esqueletos. Sin texto hablado nuevo salvo el de la
portada ampliada de la ficha (2026-12-23): "Ampliar portada", en [portada-ampliada.md](portada-ampliada.md),
sección 10.

## 12. Decisiones

### Decisiones Minor tomadas (las toma el designer; la opción más conservadora; el usuario no las ha revisado una a una)

1. Relleno propio: libro abierto de una tinta sobre `surfaceContainerHighest`, sin texto.
2. Fondo `surfaceContainerLowest` y borde de 1 dp `outlineVariant`; esquina de 4 dp. (Desde el
   2026-12-29, ajustados a la imagen pintada; sección 5.)
3. Esqueleto de la portada con el brillo existente; fundido de 150 ms; sin fundido desde la
   caché de memoria y con "reducir animaciones".
4. Sin distinguir "sin ISBN", "sin portada" y "falló".
5. ~~Portada de la ficha no ampliable; tocarla no hace nada.~~ **Sustituida el 2026-12-23:**
   en la ficha, con imagen pintada, tocarla abre la portada ampliada (4.3).
6. Portada decorativa para el lector de pantalla (sin texto hablado), salvo en la ficha con
   imagen pintada, donde es el botón "Ampliar portada" (2026-12-23). Lista, Favoritos,
   esqueleto y relleno siguen decorativos.
7. Sin atribución.
8. Portada alineada arriba, a la izquierda, con 12 dp (lista) y 16 dp (ficha) de separación.
9. Ficha apilada con ancho menor de 320 dp o fuente de 130 % o más (340 dp hasta el 2026-12-30).
10. Cabecera de la ficha sin cambios en sus estados de error y "Ya no está".

### Important (decididas por el usuario el 2026-12-17)

Palabras del usuario: "Recomendadas las tres, apruebo el diseño". (1) Miniatura A de
72 × 96 dp en la lista; (2) portada de 90 × 120 dp junto al título en la ficha; (3) hueco
siempre presente con relleno propio, aunque no haya ISBN (excepción asumida al principio 7
de experience.md), con los cambios que afectan a diseños Approved (sección 1).

## 13. No verificado (a confirmar en la prueba del usuario)

El usuario probó las portadas con la caja 2:3 y el marco ajustado ("Las portadas quedaron
perfectas", 2026-12-29). No consta que se comprobara cada punto de esta lista.

- Si la marca de agua toca realmente la esquina de la imagen y la esquina de 4 dp la recorta
  (las portadas del mockup son simuladas).
- Cuántos píxeles medirá la caja en un móvil concreto, y el alto real de la lista (780 dp es
  una suposición).
- Que el fundido y la detección de "reducir animaciones" funcionen con la librería de
  imágenes elegida (ADR-047): lo comprobará el architect al implementar.
- La altura de la fila con fuente grande y los umbrales de la ficha apilada: se verán en un
  dispositivo.
- Ninguno de los valores de contraste se ha medido con herramienta.
- Fuente al 200 % (texto de unos 212 dp, muy estrecho), umbrales de 320 dp y 130 % de la ficha
  apilada y altura real de la tarjeta: todo es cálculo a mano, no una medida en dispositivo.
