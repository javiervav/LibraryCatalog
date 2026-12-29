# Portada ampliada en la ficha

Estado: **Approved (2026-12-23)**. Palabras del usuario, transmitidas literalmente por la
sesión principal: "Apruebo el diseño con las tres recomendaciones". Las tres decisiones de la
sección 8 quedan cerradas con la opción A (recomendada): (1) sin indicador de pulsable,
(2) sin zoom con gestos, (3) tamaño máximo: encajar en pantalla con 16 dp de margen y tope de
360 × 480 dp. Los cambios de la sección 1 se han integrado en portadas.md, ficha.md,
experience.md y visual-criteria.md (siguen Approved). Mockup:
[portada-ampliada.html](../mockups/portada-ampliada.html).

Nota del 2026-12-29: la caja de la ficha pasa de 90 × 120 a **80 × 120 dp** (2:3), con el marco
ajustado a la imagen y sin franjas ([portadas.md](portadas.md), sección 5). Las menciones
anteriores a 90 × 120 y a franjas de la caja son registro; el comportamiento de la capa no cambia.

Palabras del usuario que originaron la función, transmitidas por la sesión principal: "Quiero
otra funcionalidad: En la pantalla de detalle, cuando se haga click sobre la imagen, se muestre
en grande".

Parte de lo Approved: [portadas.md](portadas.md) (caja de 90 × 120 dp, relleno propio,
esqueleto, fundido, franjas de la Rede, borde de 1 dp, esquina de 4 dp), [ficha.md](ficha.md),
[visual-criteria.md](../visual-criteria.md), [experience.md](../experience.md) y, como patrón
reutilizado, la **imagen ampliada de la tarjeta de socio**
([tarjeta-de-socio.md](tarjeta-de-socio.md), sección 5: aprobada, implementada y probada por el
usuario, "Acabo de probar y está todo perfecto."). No se inventa ningún tratamiento nuevo:
mismo fondo, misma X, mismas barras del sistema, mismo cierre con atrás y misma regla de
"si no se puede abrir, se cierra sola". Lo único distinto, y por una razón de datos, es que
**no hay pellizco ni doble toque** (sección 3).

## 1. Qué cambia en lo Approved (integrado el 2026-12-23; la columna "Hoy" es el texto anterior)

| Documento | Sección | Hoy | Cambio propuesto |
|-----------|---------|-----|------------------|
| portadas.md | 4.3 "Ampliar: no" y 12.5 | Tocar la portada de la ficha no hace nada | Tocarla (si hay imagen pintada) abre la capa ampliada; se reabre como el propio 4.3 preveía ("con un diseño nuevo, como la imagen ampliada de la tarjeta de socio") |
| portadas.md | 9 (Interacción y accesibilidad) y 12.6 | Portada decorativa, sin foco | En la ficha, con imagen pintada: botón "Ampliar portada" con foco. El relleno y el esqueleto siguen decorativos. En la lista y en Favoritos no cambia nada |
| ficha.md | Contenido 1, Interacciones, Accesibilidad | "La portada no se amplía: tocarla no hace nada"; "La portada es decorativa" | Se sustituyen por la sección 5 y la 9 de este documento |
| experience.md | Portadas, "Sensación de uso" | "en la ficha no se amplía" | Una línea: en la ficha, tocar la portada la amplía |
| visual-criteria.md | 6 (movimiento) y 7 (accesibilidad) | Solo fundido de 150 ms; portada decorativa | Fundido de 200 ms de la capa; portada de la ficha con imagen = botón |

No cambian: paleta (ningún color nuevo: negro y blanco puros como en la tarjeta de socio),
tipografía (no hay texto visible), caja, borde, esqueleto, relleno, lista, Favoritos (ahí tocar
la portada sigue siendo tocar la tarjeta; el usuario pidió solo la ficha) ni navegación.

## 2. Qué se pulsa y cómo se abre

- **Qué:** toda la caja de la portada de la ficha (80 × 120 dp; también el hueco que la imagen
  no ocupa), un **toque simple**. Sin pulsación larga. Área táctil de 80 × 120 dp, superior a
  48 dp.
- **Solo si hay una imagen pintada.** El **esqueleto** (aún cargando), el **relleno propio**
  (sin ISBN, sin portada o fallo) no responden: sin velo, sin foco, sin texto hablado. No hay
  nada que ampliar y un toque que "no hace nada" en un relleno se queda como hoy.
- **Respuesta al toque:** velo de pulsado sobre la caja (el estado "pulsado" estándar, solo
  mientras se mantiene el dedo). Es transitorio y no es "nada sobre la imagen" en reposo: la
  regla de portadas.md 5 se mantiene.
- **¿Se indica que es pulsable?** No hay icono, insignia ni etiqueta (decisión 1 de la
  sección 8). La ficha se ve exactamente igual que hoy.
- **Ficha apilada** (ancho menor de 340 dp o fuente de 130 % o más) y horizontal: la misma
  caja con el mismo comportamiento.
- **Desde Favoritos o sin conexión:** igual. La imagen de la ficha, si está pintada, sale de la
  caché; si no hay imagen (relleno) no hay nada que pulsar.

## 3. Cómo se ve ampliada

Capa a **pantalla completa por encima de la ficha**, sin barra superior ni inferior de la app
(la ficha ya no tiene barra inferior), con la misma construcción que la imagen ampliada de la
tarjeta de socio:

| Aspecto | Decisión |
|---------|----------|
| Fondo | **Negro opaco** (#000000) en tema claro y oscuro. No se atenúa la ficha por detrás: fondo opaco, como la tarjeta de socio. Una portada clara sobre negro destaca y el negro no compite con ninguna portada |
| Imagen | **Entera, centrada y encajada**, nunca recortada ni deformada. Proporción real de la imagen: sin caja, sin franjas, sin borde, sin esquina redondeada (con 4 dp se podría tocar la marca de agua) |
| Tamaño | Encaja en el área libre con **16 dp de margen** y un **tope de 360 × 480 dp**. En un móvil de 360 dp de ancho: unos 328 × 437 dp (3:4) o 320 × 480 dp (2:3), unas 4 veces la imagen de la ficha (caja de 80 × 120 dp). El tope solo actúa en pantallas muy anchas |
| Suavizado | Ampliación **suavizada**, nunca con píxeles duplicados a la vista (aspecto de escalera). Intención de diseño; la técnica es del architect |
| Zoom con gestos | **No**: sin pellizco, sin doble toque y sin arrastre (decisión 2 de la sección 8) |
| Marca de agua de CEGAL | Se ve entera, porque la imagen no se recorta. Mide unas 3,6 veces más que en la ficha (apenas legible allí, legible aquí). Sin retoque ni tapado |
| Portada de la Rede | Se ve entera con su proporción, más blanda y sin marca de agua. Aceptado (portadas.md, decisión del 2026-12-17: se mantiene el diseño) |
| Portada de AbeBooks | Entera, sin marca de agua |
| Barras del sistema | **Visibles** (estado y navegación), sin modo inmersivo, con los **iconos claros** sobre el negro; al cerrar se restaura el aspecto anterior (igual que la tarjeta de socio) |
| X de cerrar | Blanca, de 48 dp, arriba a la izquierda, respetando los márgenes del sistema; contraste blanco sobre negro 21:1 |
| Texto visible | **Ninguno** (ni título, ni leyenda, ni "toca para cerrar"): la capa es la imagen |
| Horizontal | Sin diseño específico: la imagen se encaja en la altura libre (unos 288 dp en un móvil de 360 dp de alto) con la X en el mismo sitio |
| Fuente grande | No afecta: no hay texto. La X y su área táctil no escalan |
| Ancho > 640 dp | Misma capa, imagen centrada con el tope de 360 × 480 dp |

**Razón de no ofrecer zoom con gestos.** La tarjeta de socio lo necesita porque es una captura
de pantalla con un código pequeño. Aquí, una portada de CEGAL de unos 270 px de ancho (o de la
Rede, de 140 px) ya se ve ampliada unas 3,6 veces al encajar en pantalla en un móvil de 3x; un
pellizco hasta 4x llevaría la imagen a más de 14 veces su resolución: una mancha, sin ningún dato
nuevo. Ver más detalle no es posible; lo que sí se obtiene es **ver la portada completa y la
marca de agua**, y eso lo da el encaje. Sin gestos además se eliminan los conflictos con el
gesto de atrás desde el borde y la rama de código de zoom. Alternativa descartada: pellizco de
1x a 2x y doble toque (sección 8, decisión 2).

**Aviso honesto sobre la nitidez (no verificado en dispositivo):** una imagen de unos 270 px a
3,6x se ve blanda pero reconocible; la de la Rede (140 px), a unas 7x, se verá claramente blanda.
Es la limitación de las fuentes, no del diseño; el usuario ya aceptó la blandura de la Rede. Se
valora en la prueba del dispositivo; si no convence, el remedio de diseño es bajar el tope
(sección 8, decisión 3), no añadir zoom.

## 4. Transición de apertura y cierre

- **Abrir y cerrar:** fundido de **200 ms** de toda la capa (fondo e imagen juntos) sobre la
  ficha, sin movimiento ni escala. Es el mismo lenguaje que el desvanecimiento aprobado al volver
  de la ficha (visual-criteria.md, sección 6) y el fundido de 150 ms de las portadas, sin
  inventar un movimiento nuevo.
- **Cerrar con el atrás del sistema** (botón o gesto) y con la X: **el mismo fundido**, sin la
  animación predictiva que reduce la pantalla (misma decisión del 2026-12-09, para evitar el
  efecto raro).
- **"Reducir animaciones" del sistema:** la capa aparece y desaparece al instante, sin fundido
  (como el fundido de portadas). La respuesta de pulsado de la caja se mantiene (no es
  movimiento).
- **Alternativa no adoptada:** transición de contenedor (la portada de la ficha crece hasta su
  tamaño ampliado). Es más vistosa pero igual que la que ya se descartó para lista y ficha el
  2026-12-07: coste y riesgo (la imagen cambia de proporción respecto a la caja con franjas) no
  compensan en la v1. Se puede retomar con un diseño nuevo.

## 5. Cómo se cierra

| Gesto | Efecto |
|-------|--------|
| Tocar **en cualquier punto** (la imagen o el negro) | Cierra |
| X de la esquina | Cierra |
| Atrás del sistema (botón o gesto) | Cierra y vuelve a la ficha, no a Búsqueda ni a Favoritos |
| Deslizar hacia abajo | **No cierra** (descartado: añade un gesto y un movimiento nuevos que la tarjeta de socio no tiene; se puede añadir luego) |

Razón de "tocar en cualquier punto": sin zoom, el toque no tiene otro significado sobre la
imagen, así que cualquier toque cierra; es la salida más barata y la más descubrible. Tocar el
negro cierra, como "pulsar fuera" en cualquier superficie superpuesta.

Qué recibe el foco al cerrar: la caja de la portada de la ficha (el elemento que abrió la capa)
recupera el foco de TalkBack y del teclado.

## 6. Estados

| # | Estado | Qué ve la persona usuaria |
|---|--------|---------------------------|
| 1 | Ficha con portada pintada | Como hoy; la caja responde al toque y es un botón para TalkBack. Mockup 1 |
| 2 | Ficha con esqueleto de portada | Sin respuesta al toque. Si llega la imagen, pasa al estado 1 con el fundido de siempre |
| 3 | Ficha sin ISBN, sin portada o con fallo (relleno propio) | Sin respuesta al toque, sin foco. Mockup 6 |
| 4 | Capa ampliada, ideal | Mockups 2 a 4 y 7 |
| 5 | Capa ampliada, la versión grande aún no está pintada (cargando) | Se ve la imagen que ya estaba en la ficha, ampliada, desde el primer fotograma, y se sustituye sin parpadeo por una mejor si la hay. **Nunca** un negro vacío con indicador de carga ni esqueleto. Mockup 5 |
| 6 | Capa ampliada, la imagen no se puede pintar (error, caché vaciada sin red, fallo de decodificación) | La capa **se cierra sola y vuelve a la ficha, sin mensaje** (misma regla que la imagen ampliada de la tarjeta de socio). Tras cerrarse, si la imagen ya no es válida, la caja de la ficha muestra el relleno propio por la regla de siempre |
| 7 | Sin conexión | Igual que 1 y 4: todo sale de la caché, sin peticiones propias. Sin mensaje |
| 8 | Rotar con la capa abierta | La capa **sigue abierta** y la imagen se vuelve a encajar. Se conserva que está abierta; al no haber zoom no hay otra cosa que conservar |
| 9 | Volver de segundo plano | La capa sigue abierta tal cual (estado 8). Si Android cierra la app en segundo plano, al volver se ve la **ficha** (no se recupera la capa): es un estado transitorio y barato de repetir; es Minor |
| 10 | Ficha en error, "Sin ejemplares" o "Ya no está en el catálogo" | Las dos primeras: la cabecera es la de siempre y vale lo del estado 1 o 3. En "Ya no está" y en los errores no hay portada: no hay nada que pulsar |

## 7. Interacciones

- Tocar la portada pintada abre la capa; tocar el esqueleto o el relleno no hace nada.
- La capa no pide nada a la red por sí misma: usa lo que la ficha ya tiene. Qué versión de la
  imagen se usa y si hace falta algo más es del architect (sección 11).
- Dentro de la capa no hay ninguna otra acción: ni compartir, ni guardar, ni favorito, ni
  descripción.
- Con la capa abierta, la ficha de debajo no recibe toques ni cambia de posición.
- Con la capa abierta, el atrás cierra primero la capa; solo un segundo atrás vuelve a la
  lista o a Favoritos.

## 8. Alternativas y decisiones del usuario (Important, máximo 3)

### Alternativas de forma (resueltas por el designer; la elegida reutiliza lo aprobado)

| | **A (elegida): capa negra a pantalla completa, como la tarjeta de socio** | B: tarjeta flotante sobre la ficha con velo del 60 % | C: pantalla nueva con barra superior |
|---|---|---|---|
| Consistencia | Idéntica a la imagen ampliada de la tarjeta de socio, ya probada | Patrón nuevo: velo y esquinas | Tercer patrón; la ficha ya tiene barra y atrás |
| Tamaño de la imagen | Máximo | Menor (la tarjeta necesita márgenes) | Menor (la barra ocupa espacio) |
| Foco en la imagen | Total | Se ve la ficha detrás | La barra distrae |
| Cierre | X, atrás, tocar | Tocar fuera, atrás | Flecha, atrás |
| Coste | El más bajo (patrón existente) | Medio | Medio |

Razón de A: es "mostrar en grande" con el menor número de elementos y el patrón que el usuario
ya conoce y aprobó. B y C quedan descartadas.

### Decisiones del usuario (CERRADAS el 2026-12-23)

Palabras del usuario, transmitidas por la sesión principal: "Apruebo el diseño con las tres
recomendaciones". Resultado: **1 = A (sin indicador), 2 = A (sin zoom con gestos), 3 = A
(encajar en pantalla, 16 dp de margen, tope de 360 × 480 dp)**. Las opciones B de cada una
quedan descartadas, como registro. Se conserva el razonamiento original:

1. **¿Se indica que la portada es pulsable?**
   - **A (recomendada): sin indicador.** La ficha se ve como hoy; solo hay respuesta al toque y
     texto hablado "Ampliar portada". Consecuencias: no se estropea la regla aprobada de "nada
     sobre la imagen" ni la marca de agua; el descubrimiento depende de que el usuario lo
     pruebe (se pidió la función expresamente, uso personal).
   - B: icono pequeño de lupa con "+" en una esquina de la caja (la inferior izquierda, la
     derecha es de la marca de agua). Consecuencias: se descubre sin probar, pero tapa parte de
     la portada y rompe "nada sobre la imagen" (portadas.md, sección 5), y hay que dibujarlo
     para claro y oscuro sobre una imagen cualquiera.
2. **¿Zoom con gestos?**
   - **A (recomendada): no.** Encaje en pantalla, sin pellizco ni doble toque; ver la razón en
     la sección 3. Consecuencias: menos código y sin conflicto con los gestos del sistema; se ve
     la portada entera pero no se puede acercar un detalle (que de todas formas no existe a esa
     resolución).
   - B: pellizco de 1x a 2x y doble toque como la tarjeta de socio. Consecuencias: consistente
     con la tarjeta, pero a 2x extra la imagen supera las 7x de su resolución (CEGAL) o las 14x
     (Rede) y solo da una imagen peor; más código (gestos, límites, estado que conservar al
     rotar).
3. **¿Tamaño máximo de la imagen ampliada?**
   - **A (recomendada): encajar en la pantalla con 16 dp de margen y tope de 360 × 480 dp**
     (unos 328 × 437 dp en un móvil de 360 dp). Consecuencias: es lo más "en grande" que se
     puede, que es lo que se pidió; la imagen de CEGAL se ve a 3,6x y la de la Rede a 7x:
     blandas pero reconocibles (no verificado, a ver en el dispositivo).
   - B: tope de 270 × 360 dp (3 veces la caja de la ficha). Consecuencias: más nítida (CEGAL
     a 3x, la Rede a 5,8x), pero el negro rodea más una imagen algo menor, y la diferencia con la
     ficha (90 × 120 dp) pasa de 3,6x a 3x: ganancia pequeña en nitidez, pérdida de tamaño.
   Si al ver la A en el dispositivo no convence, el ajuste es una constante.

La aprobación de este documento aprobó también los cambios de la sección 1.

## 9. Accesibilidad

Decisiones Minor del designer (conforme a la pauta "no preguntar sobre TalkBack"):

- **Caja de la ficha con imagen pintada:** un botón con descripción "Ampliar portada", con el
  foco en el orden normal de lectura: antes del título, porque la portada está a su izquierda
  (o encima, si la cabecera se apila). Acción por doble toque estándar.
- **Esqueleto y relleno:** decorativos y fuera del foco (sin cambios).
- **Capa ampliada:** al abrirse se anuncia como un panel con el título "Portada de «{título}»".
  El **foco inicial va a la X ("Cerrar")**, el primer elemento en el orden de lectura y la salida
  inmediata. El siguiente es la imagen, con la descripción "Portada de «{título}»" (en la ficha
  es decorativa, aquí es el contenido). No se describe su aspecto (nadie lo conoce sin verla).
  Con el teclado o un interruptor, Intro/Espacio sobre la X o Escape cierran.
- **Al cerrar:** el foco vuelve a la caja de la portada de la ficha.
- Contraste: X blanca sobre negro, 21:1. La imagen es contenido gráfico sin umbral.
- Áreas táctiles: X de 48 dp; la imagen y el negro cierran de un toque (área completa).
- Fuente grande, orientación y rotación: sin texto, sin impacto salvo el reajuste de la
  imagen (sección 3).
- Con "reducir animaciones": sin fundido (sección 4).

## 10. Textos

Ningún texto visible. Texto hablado:

| Dónde | Texto |
|-------|-------|
| Caja de la ficha con imagen pintada | Ampliar portada |
| Capa ampliada, título del panel | Portada de «{título}» |
| Capa ampliada, imagen | Portada de «{título}» |
| X | Cerrar |

El título es el de la ficha cargada, completo y sin abreviar.

## 11. Para el architect (sin decidirlo; entrada en docs/open-questions.md)

- **Qué imagen se usa al ampliar.** La caja de la ficha (90 × 120 dp) ya tiene la imagen
  decodificada a su tamaño, y la capa necesita unas 3,6 veces más. Si el tamaño más pequeño es
  lo único que hay en la caché de memoria, ¿hay que volver a decodificar desde la caché de disco
  (sin red) y se ve el estado 5 mientras tanto? ¿Puede el estado 5 mostrar al instante la
  imagen pequeña? El diseño exige: sin negro vacío ni esqueleto, sin petición nueva si la imagen
  está en alguna caché, y cierre sin mensaje si no se puede pintar.
- **Suavizado de la ampliación** (sin aspecto de píxeles), con la calidad de filtro que el
  architect elija.
- **Capa:** diálogo a pantalla completa o destino de navegación (el patrón de la tarjeta de
  socio ya existe en el proyecto), con atrás que cierra la capa y no la ficha, barras del
  sistema visibles con iconos claros y restauración al cerrar.
- **Estado:** que la capa siga abierta al rotar y al volver de segundo plano; no hace falta
  recuperarla si Android mata el proceso (Minor).
- **Fundido de 200 ms** y "reducir animaciones", como el fundido de portadas.
- **Accesibilidad:** el panel con título, el foco inicial en la X y el retorno del foco a la
  caja.
- La imagen ampliada no pide nada nuevo a CEGAL, AbeBooks ni la Rede salvo lo que el architect
  decida.

## 12. Decisiones Minor tomadas (las toma el designer; la opción más conservadora; el usuario no las ha revisado una a una)

1. Toda la caja es el área táctil, con toque simple.
2. Solo con imagen pintada; esqueleto y relleno no responden.
3. Velo de pulsado estándar sobre la caja.
4. Capa negra opaca en claro y oscuro, X blanca arriba a la izquierda, barras del sistema
   visibles con iconos claros (como la tarjeta de socio).
5. Imagen entera, sin borde ni esquina redondeada, marca de agua visible, sin franjas.
6. Tocar en cualquier punto cierra; no se cierra deslizando.
7. Fundido de 200 ms; sin fundido con "reducir animaciones"; mismo efecto con atrás y con X.
8. Estado 5 (la mejor imagen disponible mientras llega la grande) y estado 6 (se cierra sola,
   sin mensaje).
9. Sigue abierta al rotar y al volver de segundo plano; no se recupera tras la muerte del
   proceso.
10. TalkBack: "Ampliar portada" en la caja; foco inicial en "Cerrar"; panel "Portada de
    «{título}»"; foco devuelto a la caja.
11. Favoritos y lista no cambian (tocar la portada sigue siendo tocar la fila o tarjeta).

## 13. No verificado (a confirmar en la prueba del usuario)

- La nitidez real a 3,6x (CEGAL, AbeBooks) y a unos 7x (Rede) en un dispositivo concreto
  (cálculo a mano; las fuentes y el escalado pueden dar otra cosa).
- Que los 328 × 437 dp (cálculo para 360 dp de ancho) coincidan con el área libre real
  (barras del sistema y recortes de pantalla).
- Que el fundido de 200 ms sea el adecuado y "reducir animaciones" se detecte (lo comprueba el
  architect).
- Que el estado 5 sea implementable sin parpadeo (pregunta para el architect).
- Que el desenfoque del mockup represente la blandura real.
