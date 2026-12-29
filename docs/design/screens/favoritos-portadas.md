# Portadas en Favoritos

Estado: **Approved (2026-12-22), alternativa A**, con una excepción. Palabras del usuario,
transmitidas literalmente por la sesión principal: "Apruebo el diseño A." Las alternativas B y C
quedan **descartadas** (solo registro). Cambios aplicados el mismo día en
[favoritos.md](favoritos.md) (secciones 3 y 12), [portadas.md](portadas.md) (sección 1),
[visual-criteria.md](../visual-criteria.md) (secciones 4, 5 y 9) y
[experience.md](../experience.md) ("Portadas").

**Decisión 2 de la sección 9: CERRADA (2026-12-23).** Sin conexión y sin la imagen en caché, se
ve el relleno propio, sin error visible y sin prometer portada sin conexión. Palabras del usuario,
transmitidas literalmente por la sesión principal: "Acepto ADR-054 con la opción A" y "Acepto
tus recomendaciones para las dos". ADR-054 (Accepted, opción A): el favorito guarda solo la clave
de portada y la imagen sale de las cachés existentes; guardar la imagen (B) queda descartada por
ahora. Además, Favoritos pide las portadas de las tarjetas visibles que no estén en caché, con la
misma regla y fuentes que la lista (también la Rede), y la clave de los favoritos antiguos se
rellena al abrir su ficha y al comprobar su disponibilidad.
Mockup: [favoritos-portadas.html](../mockups/favoritos-portadas.html) (alternativa A aprobada;
B y C descartadas).

Petición del usuario, palabras literales (transmitidas por la sesión principal): "Quiero que en
la pantalla de favoritos también se muestre la imagen. Se podría ya obtener de la caché (o de
donde la tengamos almacenada) para no pedirla de nuevo?"

**Cambio por la lista compacta (Approved, 2026-12-28; respuesta literal: "1. A 2. Apruebo.").**
La disposición A y la caja de 72 × 96 dp de Favoritos quedan **sustituidas**: la fila compacta
lleva una caja de **48 × 64 dp** a la izquierda ([favoritos-cuadricula.md](favoritos-cuadricula.md)).
Siguen vigentes los estados de la portada (sección 4), la decisión de relleno propio sin
conexión, el origen de la imagen y la accesibilidad (decorativa). Las secciones 2, 3 y las
menciones al corazón y a la escala al arrastrar quedan como registro.

**Caja 2:3 (Approved, 2026-12-29; "Las portadas quedaron perfectas").** La caja de Favoritos mide
hoy **43 × 64 dp**, con el marco ajustado a la imagen ([portadas.md](portadas.md), sección 5). Las
medidas de 72 × 96 y 48 × 64 dp de este documento son registro.

## 1. Qué se propone (resumen)

Reutilizar **exactamente** la caja de portada de la lista de resultados (72 × 96 dp, esquina de
4 dp, fondo, borde, relleno propio, esqueleto y fundido de 150 ms de portadas.md, secciones 5 a
8) en la tarjeta de favorito. Sin tratamiento nuevo. La caja va a la **izquierda**, junto a la
cabecera (título y corazón) y los ejemplares; la **línea de comprobación** (o el pie de la
tarjeta de varios bloques) pasa **debajo, a todo el ancho de la tarjeta**.

## 2. Alternativas

| | **A (recomendada)** | B | C |
|---|---|---|---|
| Qué es | Caja de 72 × 96 dp a la izquierda de cabecera y ejemplares; estado/pie a todo el ancho debajo | Caja de 72 × 96 dp a la izquierda de **toda** la tarjeta (como en la lista), también del estado | Caja de 56 × 75 dp, esquema de A |
| Ancho del título (360 dp, con corazón) | unos 164 dp; la línea de estado conserva el ancho completo (unos 296 dp) | unos 164 dp; el estado también a unos 212 dp, con el icono de actualizar de 48 dp, unos 164 dp de texto | unos 180 dp |
| Altura de la tarjeta (cálculo a mano, 360 dp, fuente normal, título de una línea) | un bloque: unos 176 dp (hoy 154; corregido el 2026-12-23, antes decía 164); varios bloques: unos 166 dp (sin cambio) | de unos 150 a unos 200 dp según el estado ("No se pudo comprobar: el catálogo no responde" en 3 líneas) | sin cambio |
| Coherencia con la lista | Mismo tamaño y misma regla; la portada queda a la izquierda, arriba | Más parecida a la fila de la lista | Tamaño nuevo, distinto del de la lista |
| Textos de comprobación | Sin cambios | Se partirían en 2-3 líneas; "Disponibilidad sin comprobar" habría que acortarlo (cambia un texto aprobado) | Sin cambios |
| Reconocer la portada | Aceptable (igual que en la lista) | Aceptable | Peor; marca de agua ilegible |

**Recomendación: A.** Es el menor cambio sobre dos diseños aprobados: reutiliza la caja de la
lista sin tamaños nuevos, no toca ningún texto aprobado, el estado de disponibilidad y su icono
de actualizar conservan el ancho de hoy (importa con fuente grande) y las tarjetas quedan casi
igual de altas (la de un bloque +22 dp, corregido el 2026-12-23: antes decía +10; la de varios
bloques igual). La caja de 96 dp queda alineada con el bloque de cabecera + ejemplares (unos 86 dp
en un bloque; unos 108 dp en varios bloques); la caja es mayor que ese bloque solo en el caso de
un bloque, así que la tarjeta crece unos 22 dp, y unos 46 dp en la tarjeta sin ejemplares.
B se parece más a la fila de la lista, pero la altura de la tarjeta depende del estado de la
comprobación (la lista "baila" al comprobar) y se parte el texto de estado. C ahorra poco: el
texto ya cabe y añade un tamaño que solo existe aquí.

## 3. La tarjeta con portada (A)

### 3.1 Disposición

De arriba abajo, relleno de 16 dp (sin cambios):

1. **Bloque superior**, en una fila: a la izquierda la **caja de portada** (72 × 96 dp, alineada
   arriba); a su derecha, con **12 dp** de separación (igual que en la lista), la columna con la
   cabecera (título de máximo 2 líneas con elipsis y el corazón de 48 dp en la esquina superior
   derecha) y el bloque de ejemplares (signatura y sala; con varios bloques, también la línea
   "y {M} ejemplares más").
2. **Fila inferior a todo el ancho de la tarjeta**, debajo del bloque superior: la línea de
   disponibilidad con el icono de actualizar (tarjeta de un solo bloque) o el pie "Ver
   disponibilidad en la ficha" (tarjeta de varios bloques). Empieza en el borde izquierdo del
   relleno, es decir, **bajo la portada**.
3. La altura del bloque superior es el mayor de 96 dp y el contenido de texto. La caja nunca se
   recorta ni se encoge; si el texto es más alto (título de 2 líneas, fuente grande), crece la
   tarjeta y la caja queda arriba.

Razón de colocar la fila inferior a todo el ancho: el estado lleva textos largos ("No se pudo
comprobar: el catálogo no responde") y un icono de 48 dp; con la portada a la izquierda de toda
la tarjeta (B) el texto quedaría en unos 164 dp y la tarjeta cambiaría de altura entre estados.

### 3.2 Alturas aproximadas (cálculo a mano, no medidas)

**Corrección del 2026-12-23.** Origen: la revisión de P3 (commit 8438b79) halló que las cifras de
esta tabla no coincidían con el código. El código deja la portada a 16 dp del borde de la
tarjeta (alineada con el título y con la lista) y su borde inferior queda en y = 112 dp; el diseño
contaba con ~164 dp. Palabras del usuario, transmitidas literalmente por la sesión principal:
"Ya lo he probado y funciona" y, ante la pregunta de si se ajustan las alturas del diseño, "Sí,
ajusta las alturas y actualiza la PR". Cambian solo las cifras, no el comportamiento, los estados,
los textos ni los colores. Las cifras nuevas son **cálculo a mano del reviewer y del designer a
partir del código, no medidas** en un dispositivo.

| Tarjeta | Hoy | Con A (corregido) |
|---|---|---|
| Un bloque, un ejemplar, título de 1 línea | unos 154 dp | unos 176 dp (antes decía 164) |
| Un bloque, título de 2 líneas | unos 176 dp | unos 176 dp (el texto ya supera la caja o casi) |
| Varios bloques | unos 166 dp | unos 166 dp (lo fija el texto, no la caja) |
| Sin ejemplares (un bloque) | unos 130 dp | unos 176 dp (antes decía 164; la caja con su margen fija el alto) |

Resultado práctico: la tarjeta de un bloque queda unos 10 dp más alta que la de varios bloques
(176 frente a 166 dp), no "casi igual" como se dijo; la lista es algo menos regular de lo
previsto, pero más que con la diferencia de hoy entre 140-154 y 166 dp. La **imagen** no cambia
la altura al llegar (la caja es fija) ni tampoco al comprobar la disponibilidad (el estado ya
tenía 48 dp). La diferencia entre fuente normal y grande se ve en el móvil.

### 3.3 Ancho del texto

A 360 dp: tarjeta de 328 dp, relleno de 16 dp, caja de 72 dp, separación de 12 dp: la columna
de texto mide unos 212 dp y el título, con el corazón, unos 164 dp. "Signatura: N RUSH qui" (unos
160 dp) cabe; "Sala: Sala préstamo · 3 ejemplares" pasa a dos líneas si hace falta (sin partir
la signatura, regla vigente). Con fuente al 200 % la columna es muy estrecha (igual que en la
lista, portadas.md 3.4): se acepta y se decide en el móvil; la alternativa de bajar la caja a
56 × 75 dp con fuente grande sigue "no adoptada" y se vería para las dos pantallas a la vez.

## 4. Estados de la portada del favorito

La regla es la ya aprobada (portadas.md, secciones 5 a 8). Lo que cambia es **de dónde sale el
dato** (decisión del architect; aquí solo el efecto visible).

| # | Situación | Qué se ve |
|---|-----------|-----------|
| 1 | Portada disponible (en la caché de memoria) | La imagen en la caja, desde el primer fotograma: sin esqueleto ni fundido (portadas.md, 7.5), también al volver de la ficha o cambiar de pestaña |
| 2 | Portada disponible solo en la caché de disco, o que hay que pedir | Esqueleto en la caja mientras llega; después fundido de 150 ms a la imagen. El texto de la tarjeta ya está completo desde el primer momento |
| 3 | Portada sin conexión, no está en caché | La petición falla enseguida: esqueleto un instante y fundido de 150 ms al relleno propio (libro abierto). Sin banner, sin error, sin reintento |
| 4 | Sin clave de portada (favorito antiguo, o ISBN no válido) | **Relleno propio al instante, sin esqueleto**; igual que "sin ISBN" en la lista |
| 5 | Favorito antiguo cuya clave se rellena después | Primero el relleno propio (estado 4). Si la clave llega y la imagen se obtiene, fundido de 150 ms del relleno a la imagen (sin esqueleto: no hay "espera" que anunciar antes de saber si hay imagen). Sin banner, sin aviso |
| 6 | Relleno gris de CEGAL o imagen que falla | Relleno propio (portadas.md, 6 y 8) |
| 7 | "Reducir animaciones" | Sin brillo en el esqueleto y sin fundido, como en portadas.md 7.6 |

- **Pantalla cargando (estado 2 de la pantalla):** las tres tarjetas fantasma incluyen un bloque
  fantasma de la caja (72 × 96 dp) con el brillo existente. La caja de portada reserva su sitio
  y la imagen no hace saltar la tarjeta. Cada tarjeta fantasma mide unos 128 dp (96 + 32), más baja
  que la real (unos 166-176 dp), como ya ocurría antes: al llegar los datos la tarjeta crece
  (cálculo a mano, no medido). Corregido el 2026-12-23 (antes decía que la altura no cambiaba).
- **Pantalla vacía y errores:** sin portada (no hay tarjetas).
- **Ficha desde la tarjeta:** la portada ya vista aparece sin esqueleto (caché de memoria,
  portadas.md 4.4).
- **Sin conexión, honestidad:** la portada se ve solo si todavía está en la caché del
  dispositivo (en memoria o en disco, de 20 MB y LRU). Con muchos favoritos o muchas búsquedas
  nuevas, una portada vista hace semanas puede haberse descartado; entonces se ve el relleno
  propio. No se promete la portada sin conexión (decisión 2 abajo).
- **El relleno propio y el esqueleto no llevan texto ni anuncio**: no se avisa de que falte una
  portada.

## 5. Interacciones

- **Tocar la portada = tocar la tarjeta:** abre la ficha. La caja no tiene foco, ni ripple ni
  respuesta propia (como en la lista). El corazón y el icono de actualizar conservan su toque.
- **Pulsación larga sobre la portada:** forma parte del cuerpo de la tarjeta, así que **inicia el
  reordenado** igual que sobre el título o los ejemplares (favoritos.md, sección 12). Al levantarla,
  la portada viaja con la tarjeta (escala 103 %, fondo de la tarjeta en surfaceContainerHigh); la
  caja no cambia. Los botones atenuados son los de hoy (corazón e icono de actualizar; solo el
  corazón en la de varios bloques). El **hueco discontinuo** del destino no lleva portada.
- **Deslizar para borrar:** no existe en Favoritos (se quita con el corazón, sin confirmación; ver
  favoritos.md, sección 4). **No se añade**: la portada no cambia cómo se quita un favorito.
  Quitarlo quita la tarjeta entera, caja incluida, al instante.
- **Cambiar de clase de tarjeta** (de un bloque a varios, o al revés): la portada no cambia; solo
  el contenido de debajo.
- **Rotar, cambiar de pestaña y abrir la ficha:** la portada se conserva como en la lista (sale de
  la caché de memoria; sin esqueleto ni fundido).

## 6. Accesibilidad (decisión Minor del designer, no se pregunta al usuario)

- La portada, el esqueleto y el relleno son **decorativos**: sin descripción de contenido y fuera
  del orden de foco, como en la lista (portadas.md, sección 9).
- **La tarjeta se lee exactamente igual que hoy**: "Quichotte. Signatura N RUSH qui. Sala Sala
  préstamo. Disponibilidad sin comprobar." La tarjeta de varios bloques tampoco cambia. No se
  anuncia que cargue, falle o falte una portada. El orden de foco no cambia (cuerpo, actualizar,
  quitar).
- El anuncio "Cargando favoritos…" no cambia.
- La portada no transmite información que no esté ya en el texto: no se usa como único
  indicador de nada. La caja no responde al toque aparte de la tarjeta.
- Contraste: decorativo (igual que en portadas.md). El texto sigue sobre `surfaceContainer` sin
  cambios.
- Área táctil: la tarjeta completa, y 48 dp en el corazón y el icono de actualizar, sin cambios.
- Claro y oscuro: los mismos roles que la lista (la caja usa `surfaceContainerLowest` con borde
  `outlineVariant`; el relleno, `surfaceContainerHighest`). Sobre la tarjeta levantada
  (`surfaceContainerHigh`) la caja sigue siendo distinguible por su borde y su fondo. Sin colores
  nuevos.

## 7. Textos

**No se añade ningún texto visible ni hablado.** La tarjeta, los estados, el vacío y el esqueleto
conservan sus textos (favoritos.md, sección 5).

## 8. Qué cambia en los diseños aprobados (si el usuario aprueba)

| Documento (Approved) | Cambio |
|---|---|
| screens/favoritos.md, sección 3 ("Tarjeta de favorito", "Tarjeta de varios bloques" y estados de la pantalla) | La tarjeta gana la caja de portada a la izquierda del bloque superior; la línea de estado y el pie van a todo el ancho; el esqueleto de la pantalla (estado 2) reserva la caja. Alturas: unos 176 dp (un bloque; corregido el 2026-12-23) y unos 166 dp (varios) |
| screens/favoritos.md, sección 12 (reordenar) | Una frase: la portada viaja con la tarjeta; el hueco no lleva portada |
| screens/portadas.md, sección 1 | La fila de "screens/favoritos.md: Ninguna; Favoritos sigue sin portadas (fuera de alcance, ADR-046)" queda sustituida por esta propuesta; la caja, el relleno y los estados no cambian |
| visual-criteria.md, secciones 4 y 5 | Una línea: la caja de la lista también se usa en la tarjeta de favorito; la tarjeta de favorito con portada |
| experience.md, "Sensación de uso" | Una línea: Favoritos muestra las portadas desde lo ya guardado o en caché; sin conexión, el relleno propio |
| screens/busqueda-y-resultados.md, ficha.md y tarjeta-de-socio.md | Sin cambios |

No cambian: paleta, tipografía, textos, navegación, barra inferior ni el comportamiento de la
comprobación de disponibilidad. Ningún color ni texto nuevo. Sigue valiendo el principio 7 de
experience.md con la excepción ya aprobada (hueco siempre presente).

Los cuatro documentos **no se han editado** (siguen Approved); los cambios se integrarán solo
cuando el usuario apruebe esta propuesta.

## 9. Decisiones para el usuario (máximo 3)

1. **Disposición de la tarjeta: A, B o C (sección 2).** Recomendación: **A** (caja de 72 × 96 dp
   junto a cabecera y ejemplares; estado y pie a todo el ancho). Consecuencia: la tarjeta de un
   bloque crece unos 22 dp (corregido el 2026-12-23; decía 10); la de varios bloques no cambia; ningún texto aprobado cambia. B:
   tarjeta más parecida a la fila de la lista pero de altura variable según el estado y textos
   partidos; C: tamaño nuevo.
2. **(CERRADA el 2026-12-23: relleno propio; ADR-054, opción A.)** **Sin conexión y sin la imagen
   en caché, relleno propio (recomendado) o guardar las portadas
   de los favoritos en el dispositivo.** Recomendación: **relleno propio**, sin promesa de
   portada sin conexión. Consecuencia: depende de que la portada siga en la caché de 20 MB (LRU)
   que ya existe; una portada vista hace tiempo puede no estar y se verá el relleno (no pasa nada
   con el texto). Alternativa: que el architect valore guardar la portada de cada favorito en el
   dispositivo (más almacenamiento y un diseño técnico propio); es una decisión suya y del usuario,
   no del designer, y se deja como pregunta en open-questions.md.
3. **Aprobar los cambios en los cuatro documentos Approved de la sección 8** (favoritos.md,
   portadas.md, visual-criteria.md, experience.md). Recomendación: **sí, tal como se describen**.
   Consecuencia: ninguna visible aparte de la tarjeta; sin esto el developer no puede
   implementarlo (solo actúa sobre un diseño Approved).

## 10. Decisiones Minor tomadas por el designer

1. Misma caja que en la lista (72 × 96 dp, 12 dp de separación, esquina de 4 dp), sin variante
   propia para Favoritos.
2. Favorito sin clave de portada: relleno propio al instante, sin esqueleto; si la clave llega
   después, fundido de 150 ms del relleno a la imagen.
3. La portada es decorativa; la tarjeta se lee igual que hoy.
4. La pulsación larga sobre la portada inicia el reordenado; tocarla abre la ficha.
5. No hay deslizar para borrar; el hueco de reordenar sin portada.
6. Fuente grande: igual que la lista (caja fija, arriba; texto más estrecho); se decide en el
   móvil.
7. Portada sin conexión: sin aviso ni indicación de que sea una imagen antigua o inexistente.

## 11. No verificado

- Las alturas de las tarjetas son cálculos a mano (360 dp, fuente normal), no medidas del
  dispositivo. El bloque superior de 86 dp se ha derivado de las alturas ya aprobadas (154 dp,
  166 dp) y puede variar unos dp. Las cifras de 176 dp (corrección del 2026-12-23) salen del
  código (portada a 16 dp del borde, borde inferior en y = 112 dp) y tampoco están medidas.
- Si la portada de un favorito llega de la caché al abrir la pestaña sin esqueleto visible
  depende de cómo se obtenga (memoria o disco) y de qué guarde el favorito: lo decide el
  architect.
- No se ha medido cuántas portadas caben en la caché de 20 MB; con un favorito de portadas de
  unos 10-30 KB cada una, deberían caber cientos, pero no está verificado y la búsqueda diaria
  comparte la misma caché.
- Fuente al 200 %: texto de unos 164 dp, muy estrecho (no medido).
