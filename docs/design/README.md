# Diseño

Índice de documentos y pantallas. Estados posibles: Draft | Approved (y "Proposed" para una
propuesta pendiente de decisión del usuario). Una pantalla o
documento pasa a Approved solo cuando el usuario lo confirma de forma explícita.

## Documentos base

| Documento | Estado | Fecha |
|-----------|--------|-------|
| [experience.md](experience.md) | Approved (portadas integradas el 2026-12-17; palabras del usuario: "Recomendadas las tres, apruebo el diseño". Antes: navegación con pestañas y teclado, 2026-12-09; palabras del usuario: "Confirmo la recomendada, apruebo el diseño". Antes: mismo desvanecimiento al volver; palabras del usuario: "Confirmo los tres documentos de diseño"; aprobación anterior 2026-12-07) | 2026-12-09 |
| [visual-criteria.md](visual-criteria.md) | Approved (portadas integradas el 2026-12-17, sección 9; palabras del usuario: "Recomendadas las tres, apruebo el diseño". Antes: componentes y estados de Favoritos, 2026-12-09; palabras del usuario: "Confirmo la recomendada, apruebo el diseño". Antes: botón de buscar original primary/onPrimary, sección 5; palabras del usuario: "Perdón, me equivoqué de opción, déjalo de la forma original. El problema que había es que la lupa en mi dispositivo se veia negra, no blanca". Aprobaciones anteriores: 2026-12-09, "Confirmo los tres documentos de diseño"; 2026-12-08, ampliación de roles de la sección 1) | 2026-12-09 |

## Pantallas

| Pantalla | Estado | Fecha | Documento | Mockup |
|----------|--------|-------|-----------|--------|
| Búsqueda y resultados | Approved (2026-12-29: la X de borrar vuelve además al estado inicial "Buscar un libro"; palabras del usuario: "Cuando se hace click sobre la X en el input field de la búsqueda, además de borrar lo escrito, quiero que se borren las obras mostradas, es decir, que se vuelva a mostrar la pantalla de \"Busca un libro\"." Antes: portadas integradas el 2026-12-17; palabras del usuario: "Recomendadas las tres, apruebo el diseño". Antes: barra inferior y teclado, 2026-12-09; palabras del usuario: "Confirmo la recomendada, apruebo el diseño". Antes: botón de buscar original primary/onPrimary; palabras del usuario: "Perdón, me equivoqué de opción, déjalo de la forma original. El problema que había es que la lupa en mi dispositivo se veia negra, no blanca". Aprobación anterior: 2026-12-09, textos de ADR-032, "Apruebo los tres textos, pásalo al designer") | 2026-12-29 | [screens/busqueda-y-resultados.md](screens/busqueda-y-resultados.md) | [mockups/busqueda-y-resultados.html](mockups/busqueda-y-resultados.html) |
| Ficha del libro | Approved (2026-12-30: sección "Temáticas" después de los ejemplares, ver la fila "Temáticas en la ficha"; palabras del usuario: "En cuanto a las temáticas, acepto las recomendadas: E2 y C". El mismo día: "Autoría" al principio de "Datos", una línea "Función: nombre" por función; palabras del usuario: "Me gusta, actualiza el diseño y haz commit". El mismo día: portada junto a título, autor y año salvo menos de 320 dp o letra muy grande; título acortado antes de " /"; título en la barra al subir media barra, con fundido de 200 ms; palabras del usuario: "Me convence, actualiza el diseño y haz commit". Antes: portada en la cabecera integrada el 2026-12-17; palabras del usuario: "Recomendadas las tres, apruebo el diseño". Antes: corazón de favorito y estado 9 "Ya no está en el catálogo" añadidos el 2026-12-09; palabras del usuario: "Confirmo la recomendada, apruebo el diseño". Aprobaciones anteriores: 2026-12-09, "Confirmo los tres documentos de diseño"; 2026-12-07) | 2026-12-30 | [screens/ficha.md](screens/ficha.md) | [mockups/ficha.html](mockups/ficha.html) |
| Favoritos (y navegación Búsqueda / Favoritos) | Approved (palabras del usuario: "Confirmo la recomendada, apruebo el diseño"), **con la tarjeta B3 aprobada el 2026-12-09**: sin autor ni año y con signatura y sala en dos líneas (screens/favoritos.md, sección 3). Palabras del usuario: "Apruebo B3, actualiza el spec. No va a haber ejemplares con el mismo título. Actualiza tú las specs" (la sesión principal actualiza `docs/product/spec.md`). Antes había pedido: "Escojo la opción C3, pero quiero probar con Signatura y Sala en dos líneas. De la siguiente manera: Signatura: N RUSH qui / Sala: Sala Préstamo". Las variantes A, B2 y B quedan descartadas, como registro en la sección 11 y en el anexo C del mockup | 2026-12-09 | [screens/favoritos.md](screens/favoritos.md) | [mockups/favoritos.html](mockups/favoritos.html) |
| Tarjeta de socio | **Approved** (2026-12-11); palabras del usuario: "Apruebo el diseño. Quiero que se haga en una nueva rama." **Implementada y probada por el usuario en el móvil** (bloque feature/member-card); palabras del usuario tras probarla: "Acabo de probar y está todo perfecto." Incluye las pantallas "Nueva tarjeta" y "Imagen ampliada" (segundo nivel, sección 5 y 6 del documento). Decisiones recogidas: botón central, icono `barcode`, atrás a Búsqueda, solo el botón central queda marcado, borrar con confirmación, máximo 5, swipe, sin brillo. Barra de la opción 3 (64 dp, etiquetas de 11 sp) **CONFIRMADA** tras la prueba. Detalles Minor aprobados sin objeción: última tarjeta vista, nombre "Tarjeta N" obligatorio y editable (máx. 24; al pegar más se recorta; contador n/24; sin teclado automático), "+" visible en el límite con diálogo, imagen ampliable (fondo negro, pellizco 1x-4x, doble toque, barras del sistema visibles) | 2026-12-11 | [screens/tarjeta-de-socio.md](screens/tarjeta-de-socio.md) | [mockups/tarjeta-de-socio.html](mockups/tarjeta-de-socio.html) |
| Icono de la app (lanzador) | **Approved** (2026-12-11), **opción 1, libro abierto** (páginas #FFFFFF y #D1E4FF sobre el azul #0061A4, tapa #9FCAFF); palabras del usuario: "escojo la opción 1". Las opciones 2, 3, 4 y 5 quedan descartadas, conservadas como registro. Criterios de implementación con coordenadas exactas en la sección 6 del documento | 2026-12-11 | [screens/icono-de-la-app.md](screens/icono-de-la-app.md) | [mockups/icono-app-opciones.html](mockups/icono-app-opciones.html) |
| Portadas en la lista de resultados y en la ficha | **Approved** (2026-12-17); palabras del usuario: "Recomendadas las tres, apruebo el diseño". Decisiones: lista con la miniatura A de 72 × 96 dp (la B de 90 × 120 dp queda descartada, solo registro); ficha con la portada de 90 × 120 dp junto al título (no grande y centrada); hueco siempre presente con relleno propio aunque no haya ISBN (excepción al principio 7 de experience.md); sin atribución. Integrada en Búsqueda y resultados, Ficha, experience.md y visual-criteria.md (tabla de la sección 1 del documento). Origen: ADR-046, ADR-047 y ADR-048 (Accepted). A confirmar en la prueba del usuario: esquina de 4 dp frente a la marca de agua, altura real, fuente al 200 %, umbrales de 340 dp y 130 %, contrastes | 2026-12-17 | [screens/portadas.md](screens/portadas.md) | [mockups/portadas-lista.html](mockups/portadas-lista.html), [mockups/portadas-ficha.html](mockups/portadas-ficha.html) |
| Portadas en Favoritos | **Approved** (2026-12-22), alternativa A; palabras del usuario, transmitidas por la sesión principal: "Apruebo el diseño A." B y C descartadas. Integrado en favoritos.md (3 y 12), portadas.md (1), visual-criteria.md y experience.md. **Decisión 2 CERRADA (2026-12-23):** sin conexión y sin la imagen en caché, relleno propio, sin error visible (ADR-054, opción A, Accepted; palabras del usuario, transmitidas por la sesión principal: "Acepto ADR-054 con la opción A" y "Acepto tus recomendaciones para las dos"). El favorito guarda solo la clave de portada; Favoritos pide las portadas visibles que no estén en caché con la misma regla y fuentes que la lista; la clave de los favoritos antiguos se rellena al abrir su ficha y al comprobar su disponibilidad. Diseño A: caja de 72 × 96 dp de la lista a la izquierda de cabecera y ejemplares; línea de comprobación y pie a todo el ancho; relleno propio sin conexión o sin clave de portada. Las tres decisiones del usuario están en la sección 9 | 2026-12-22 | [screens/favoritos-portadas.md](screens/favoritos-portadas.md) | [mockups/favoritos-portadas.html](mockups/favoritos-portadas.html) |
| Portada ampliada en la ficha | **Approved** (2026-12-23); palabras del usuario, transmitidas literalmente por la sesión principal: "Apruebo el diseño con las tres recomendaciones". Petición original: "Quiero otra funcionalidad: En la pantalla de detalle, cuando se haga click sobre la imagen, se muestre en grande". Decisiones cerradas (opción A de cada una): sin indicador de pulsable; sin zoom con gestos; tamaño encajado en pantalla con 16 dp de margen y tope de 360 × 480 dp. Capa negra a pantalla completa con la X y las barras del sistema de la imagen ampliada de la tarjeta de socio, tocar en cualquier punto cierra. Integrada en portadas.md (4.3, 9, 11 y 12), ficha.md, experience.md y visual-criteria.md (6, 7 y 9), que siguen Approved. A confirmar en la prueba del usuario: nitidez a 3,6x (CEGAL) y a unos 7x (Rede), tamaño real, fundido de 200 ms (sección 13 del documento) | 2026-12-23 | [screens/portada-ampliada.md](screens/portada-ampliada.md) | [mockups/portada-ampliada.html](mockups/portada-ampliada.html) |
| Favoritos: modo "Mover" para ordenar (sustituye al arrastre) | **Approved** (2026-12-24), variante **M1**; palabras del usuario, transmitidas literalmente por la sesión principal: "Apruebo M1 con las otras dos recomendaciones". Petición original: "Quiero modificar la funcionalidad de ordenar la lista de favoritos, no funciona bien. Dame otras opciones" y "Arrastrar es incómodo". Diseño: pulsación larga abre un modo con barra superior contextual (X, "Mover favorito", "Listo"), tarjeta marcada y barra inferior de 64 dp con Al principio, Subir, Bajar y Al final; mantener Subir o Bajar repite. Decisiones: (1) M1; (2) sin selector automático por ahora (ni Título ni Signatura); (3) atrás = Listo (guarda una vez) y la X cancela. **Sustituye** al reordenado por arrastre (favoritos.md, sección 12, antes Approved el 2026-12-10); integrado en favoritos.md (3, 7, 8, 12 y barra), experience.md y visual-criteria.md (5 y 6), que siguen Approved. Descartadas, solo registro: M2 marcar y colocar, M3 saltos fijos, A con hoja inferior ("Me gusta la opción A, pero no con un bottom sheet. Si quiero bajar un elemento 5 posiciones, es muy lento. Dame otra alternativa similar"), B asas, C selector, D = A + C. Recogido en spec.md y ADR-056. El 2026-12-28 el usuario dijo: "La funcionalidad de \"Mover\" me gusta como está actualmente, no la hay que modificar" | 2026-12-24 | [screens/favoritos-orden.md](screens/favoritos-orden.md) | [mockups/favoritos-orden-alternativas.html](mockups/favoritos-orden-alternativas.html) (M1a y M1b vigentes) |
| Favoritos: lista compacta | **Approved** (2026-12-28); respuesta literal del usuario: "1. A 2. Apruebo." (A: corazón también en la ficha con error si el libro es favorito). Vista única, sin corazón en la lista, rojo para "No disponible", "Mover" sin cambios, unas 7 obras. Sustituye las secciones 3 a 7 de favoritos.md; integrado en favoritos.md, favoritos-orden.md, favoritos-portadas.md, portadas.md, ficha.md, visual-criteria.md y experience.md, que siguen Approved. Recogido en spec.md y en ADR-057 a ADR-059. **Actualizado el 2026-12-29** tras probarlo en el móvil (botón en gris sin círculo, resultados y error sin contorno, línea de ayuda "Toca ⟳ para ver si está disponible" junto al recuento; interrogante descartado); palabras del usuario: "Perfecto, pues actualiza el diseño y crea la PR" | 2026-12-29 | [screens/favoritos-cuadricula.md](screens/favoritos-cuadricula.md) | [mockups/favoritos-cuadricula.html](mockups/favoritos-cuadricula.html) |
| Novedades de cómic (adultos) | **Approved** (2026-12-29); palabras del usuario, transmitidas literalmente por la sesión principal: "M2, apruebo el diseño". Barra de cuatro (Búsqueda, Novedades, tarjeta, Favoritos), icono `auto_awesome`, puntito rojo (`error`) de 10 dp separado del icono (cambio tras probarlo: "prueba en rojo, más grande y separado de la estrella"; "Me convence, actualiza el diseño y haz commit"), cuadrícula de 3 columnas con autor, etiqueta "Nuevo" sobre la portada (arriba a la izquierda) hasta la siguiente apertura tras verla, sin disponibilidad, sala ni signatura. Cambio del 2026-12-29 tras probarlo: título de 1 o 2 líneas sin reservar la segunda, autor justo debajo ("No quiero ese espacio"); 2 columnas solo con fuente al 130 % o más, sin condición de ancho ("sí, 3 columnas salvo con letra muy grande"). Integrado en experience.md, visual-criteria.md, portadas.md, tarjeta-de-socio.md, favoritos.md y busqueda-y-resultados.md, que siguen Approved. Recogido en spec.md y ADR-060 a ADR-064 | 2026-12-29 | [screens/novedades-comic.md](screens/novedades-comic.md) | [mockups/novedades-comic.html](mockups/novedades-comic.html) |
| Obras de un autor | **Approved** (2026-12-29); palabras del usuario, transmitidas por la sesión principal: "apruebo el diseño sin número de obras", corregido con "Quiero el número de obras" y "sí, usa el número real". Sección "Autores" con filas "Obras de {nombre}" ("sí, \"Autores\" y \"Obras de Jeph Loeb\""), al final de la ficha (después de "Resumen"), todos los autores, sin comprobar antes si hay más obras; lista con "{N} obras" reales (si llega por partes, el anunciado hasta el final). **Cambio del 2026-12-29 tras probarlo:** la lista incluye la obra de origen y el número la cuenta; "Quiero cambiar una cosa: Que cuando hago click sobre ver las obras de algún autor, que aparezcan todas, incluída la actual." Lista vacía "No hay obras de {nombre} en la biblioteca" ("acepto ADR-068 y las recomendadas"). Integrado en ficha.md, experience.md y visual-criteria.md (2026-12-30). Recogido en spec.md y ADR-066 a ADR-069 | 2026-12-29 | [screens/mas-de-este-autor.md](screens/mas-de-este-autor.md) | [mockups/mas-de-este-autor.html](mockups/mas-de-este-autor.html) |
| Explorar (cómics por temática) | **Approved** (2026-12-30), variante de color A; palabras del usuario, transmitidas por la sesión principal: "Estoy entre A y B. De momento, que se implemente A y luego ya probaré B, quiero ver cómo quedan en el dispositivo." Cuadrícula de 14 temáticas, lista por temática y quinta entrada en la barra (antes: "sí a las tres.": quinta entrada, etiquetas con tope del 120 % y autor en las tarjetas). **Color B probado en el móvil y descartado** (2026-12-30): "Me gusta la opción de antes, la A". Integrado en experience.md y visual-criteria.md. Recogido en spec.md y ADR-071 a ADR-073 | 2026-12-30 | [screens/explorar.md](screens/explorar.md) | [mockups/explorar.html](mockups/explorar.html) |
| Temáticas en la ficha | **Approved** (2026-12-30), posición C y estilo E2; palabras del usuario, transmitidas literalmente por la sesión principal: "En cuanto a las temáticas, acepto las recomendadas: E2 y C". Sección "Temáticas" después de los ejemplares, con pills de fondo suave del color de cada temática, con icono; al tocar una se abre su lista. Una obra muestra las mismas temáticas en cuyas listas aparece, salvo que no tenga ejemplares en la González Garcés: entonces las muestra igual, aunque no esté en esas listas (palabras del usuario: "sí, muéstralas igual"). Solo las 14 de Explorar, por su nombre en castellano; sin ninguna no se muestra nada. La excepción de color de Explorar pasa a incluir la ficha. Integrado en ficha.md, experience.md y visual-criteria.md. Correspondencia técnica pendiente del architect (sección 11) | 2026-12-30 | [screens/ficha-tematicas.md](screens/ficha-tematicas.md) | [mockups/ficha-tematicas.html](mockups/ficha-tematicas.html) |
| Explorar: selector Cómics / Infantil | **Approved** (2027-01-01); palabras del usuario, transmitidas literalmente por la sesión principal: "1. La app no tiene que recordar. Que abra siempre el primer elemento (cómics). 2. Apruebo 3. Hay alguna forma de mostrar todas las que correspondan y, si se hace click, sólo se muestren las infantiles?" y "Apruebo todo, incluido el filtro de los cómics". Explorar abre siempre en "Cómics"; 12 casillas infantiles (prestables, 0 a 13; "Cómic" de 6 a 13); filtro Edad, Año y Solo disponibles; en la ficha de un libro infantil, todas las pills sin repetir nombres, que abren listas solo infantiles (sin "Erótico": "sí, quita Erótico del lado infantil y sigue"). Modifica Explorar, Temáticas en la ficha y Ficha. Detalles fijados por el designer sin confirmar: sección 12. Viabilidad pendiente del architect | 2027-01-01 | [screens/explorar-infantil.md](screens/explorar-infantil.md) | [mockups/explorar-infantil.html](mockups/explorar-infantil.html) |
| Filtro en las listas de temática de cómic | **Approved** (2027-01-01); palabras del usuario, transmitidas literalmente por la sesión principal: "Apruebo todo, incluido el filtro de los cómics". Panel inferior con Origen, Año, Público (Adulto = "Adulto" y "0 a 5"; Adolescente = 14 a 17; Infantil = 6 a 13) y Solo disponibles; chips y carga al bajar. Viabilidad pendiente del architect | 2027-01-01 | [screens/filtro-tematicas.md](screens/filtro-tematicas.md) | [mockups/filtro-tematicas.html](mockups/filtro-tematicas.html) |

**Obras de un autor: ordenar por fecha: Approved (2026-12-29), opción A;** palabras del usuario,
transmitidas por la sesión principal: "Acepto la A". Botón con texto junto al número, con menú;
por defecto "Más recientes"; la elección no se recuerda. B, C y D descartadas. Detalle en
screens/mas-de-este-autor.md, sección 10; mockup
[mockups/obras-autor-orden.html](mockups/obras-autor-orden.html). Arquitectura: ADR-069.

**Documentación puesta al día (2026-12-30), sin aprobaciones nuevas ni cambios de
comportamiento:** "Autores" y "Obras de {nombre}" integradas en ficha.md, experience.md y
visual-criteria.md; descripción del modo "Mover" alineada con lo implementado (ADR-056) en
visual-criteria.md, favoritos-orden.md y sus mockups (botones tonales de 52 dp con etiqueta de
12 sp, cambio de barras sin fundido y recolocación de 100 ms).

**Portadas: caja 2:3 y borde ajustado a la imagen (Approved, 2026-12-29).** Palabras del usuario,
transmitidas literalmente por la sesión principal: "prueba a ajustar el borde a la portada", "No
me gusta que haya tanto padding, queda raro", "Las portadas quedaron perfectas" y "sí, actualiza
el diseño, haz commit y abre el PR". Cajas: lista 64 × 96, Favoritos 43 × 64, ficha 80 × 120,
Novedades ancho de columna (máximo 160 dp). Fondo, borde y esquina de 4 dp abrazan la imagen
(nunca se recorta), centrada salvo en la ficha (al inicio). **Sustituye las medidas y la
proporción 3:4 que citan las filas de la tabla y los párrafos anteriores a esta fecha.** Detalle:
screens/portadas.md, sección 5.

**Esqueleto de una línea para las cabeceras: DESCARTADO (2026-12-29),** probado en Búsqueda,
Favoritos y Novedades; "No me convence nada, queda raro un skeleton de una línea. Deshaz todo".
El pequeño salto al aparecer la cabecera se acepta.

**Portadas (Approved, 2026-12-17).** Palabras del usuario: "Recomendadas las tres, apruebo el
diseño". Los cuatro documentos afectados (experience.md, visual-criteria.md,
screens/busqueda-y-resultados.md y screens/ficha.md) se reescribieron para describir el diseño
final y siguen Approved; ya no llevan la nota "Propuesta pendiente". Decisiones Minor tomadas
por el designer (relleno de libro abierto sin texto, caja con fondo y borde de 1 dp, esqueleto
y fundido de 150 ms, sin distinguir "sin ISBN" de "falló", portada de la ficha no ampliable
(sustituido el 2026-12-23: ahora se amplía, ver portada-ampliada.md), portada decorativa para
TalkBack (salvo el botón "Ampliar portada" de la ficha), sin atribución, ficha apilada con ancho menor de 340 dp
(320 dp desde el 2026-12-30) o fuente de 130 % o más): sección 12 de screens/portadas.md.

**Barra inferior más baja: Approved (2026-12-11) con la opción 3 (64 dp, etiquetas de 11 sp, pastilla de 56 × 28 dp) CONFIRMADA tras la prueba en el móvil.** Aprobación con las palabras "Apruebo el diseño. Quiero que se haga en una nueva rama."; confirmación tras probarla: "Acabo de probar y está todo perfecto." Texto integrado en visual-criteria.md (sección 5) y experience.md, que siguen Approved con este cambio.
Palabras del usuario: "Opción 3: Compacta con etiquetas pequeñas. Antes de decidir, quiero
probar y ver cómo se ve en el móvil." (64 dp, etiquetas de 11 sp, frente a los 80 dp
actuales). Las opciones 0, 1 (solo iconos 56 dp) y 2 (etiqueta solo del activo 56 dp) quedan
como registro (descartadas tras la prueba). Con el botón central de la tarjeta de socio. Mockup:
[mockups/barra-inferior-opciones.html](mockups/barra-inferior-opciones.html).

**Teclado al abrir la app: cambio aprobado (2026-12-11).** Al abrir la app el campo de
búsqueda no tiene el foco y el teclado no se abre; se abre al tocar el campo. Palabras del
usuario: "Cuando abro la app, el input field del buscador tiene el foco, así que se abre
directamente el teclado. No quiero que haga eso, porque si quiero abrir la app e ir a
favoritos, tengo que cerrar primero el teclado y es un paso innecesario. Quiero que los
cambios se hagan directamente en main." Actualizados experience.md ("Sensación de uso"),
screens/busqueda-y-resultados.md (interacciones) y screens/favoritos.md (sección 1 y tabla
de cambios); los tres siguen Approved. El mockup de búsqueda no cambia (su estado inicial ya
se dibuja sin teclado). Sustituye lo aprobado el 2026-12-09 ("teclado solo al abrir la app").
Minor del designer: sin cambios en la X de borrar (devuelve el foco con teclado), en volver
a la pestaña, volver de la ficha, tras buscar ni al recuperar la app. (El 2026-12-29 la X pasó
a volver además al estado inicial; el foco y el teclado no cambian.)

**Reordenar favoritos arrastrando: Approved (2026-12-10); SUSTITUIDO el 2026-12-24 por el modo
"Mover" (M1, ver la fila de Favoritos: modo "Mover" en la tabla de pantallas), palabras del
usuario: "Apruebo M1 con las otras dos recomendaciones". El arrastre queda retirado; el mockup
favoritos-reordenar.html y lo que sigue son solo registro.** Palabras del usuario: "Apruebo el
diseño de reordenar, pásaselo al designer". Se aplicaron los cambios de
screens/favoritos.md, sección 12.7, en favoritos.md (orden de la lista, tarjeta,
interacciones, fuera de la v1), experience.md ("Sensación de uso") y visual-criteria.md
(secciones 5 y 6); los tres siguen Approved. busqueda-y-resultados.md y ficha.md no cambian.
Diseño en
[screens/favoritos.md](screens/favoritos.md), sección 12, con mockup
[mockups/favoritos-reordenar.html](mockups/favoritos-reordenar.html). Historia: palabras del usuario: "Quiero otra funcionalidad sobre los favoritos, que se
puedan reordenar. Quiero decir, que pueda hacer long click sobre un elemento y deslizarlo
arriba o abajo." y "No tengas en cuenta Talkback" (la propuesta no diseña nada para
TalkBack). Decisiones del usuario del 2026-12-10: "Quiero que si reordeno algo, ese
reordenado se mantenga aunque cierre la app" y "A y sin deshacer, prepara tú la viñeta del
spec" (pulsación larga sin asa ni modo; orden guardado; los nuevos entran arriba; sin
deshacer; la spec ya está actualizada).

**Favoritos: tarjeta con muchos ejemplares: DESCARTADA (2026-12-10), sustituida por la tarjeta
híbrida aprobada (párrafo siguiente); solo registro.** Opciones
A (tope de 3 y "y M ejemplares más", recomendada), B (solo recuento) y C (plegable) en
[screens/favoritos.md](screens/favoritos.md), sección 13, con mockup
[mockups/favoritos-ejemplares.html](mockups/favoritos-ejemplares.html). Estados posibles de este
índice: Draft | Approved; "Proposed" marca una propuesta pendiente de decisión sobre un
diseño ya Approved, que no cambia su estado.

**Favoritos: tarjeta híbrida (un solo bloque de ejemplar como la B3; varios ejemplares distintos
con una sola signatura y sin comprobar en la tarjeta): Approved (2026-12-10).** Palabras del
usuario: "Recomendadas las tres, apruebo el diseño" (tras pedir antes: "1. Sólo las de varios
ejemplares. 2. Una cualquiera, da igual. 3. No"). Aprobado con: la línea "y {M} ejemplares
más"; "varios" = dos o más bloques distintos tras agrupar los idénticos; aceptadas las
incoherencias del híbrido (descartar el resultado de comprobación si la tarjeta cambia de
clase; "Ya no está" en las de varios solo al abrir la ficha). El pie "Ver disponibilidad en la
ficha" es decisión Minor del designer. Integrada en el cuerpo de
[screens/favoritos.md](screens/favoritos.md) (secciones 3, 5, 6, 7 y 12; razonamiento en la
14), en experience.md ("Sensación de uso") y en visual-criteria.md (sección 5); los tres
siguen Approved. Mockup: [mockups/favoritos-una-signatura.html](mockups/favoritos-una-signatura.html)
(Approved; favoritos.html sigue mostrando la tarjeta de un solo bloque, vigente). **La sección
13 (mockup favoritos-ejemplares.html) y la versión «para todas las tarjetas» (sección 15) quedan
descartadas, solo como registro.**

Precisión del 2026-12-10 (barra de navegación inferior; visual-criteria.md, sección 5, y
screens/favoritos.md, sección 3): la etiqueta del destino seleccionado usa `onSurface` y la
del no seleccionado `onSurfaceVariant`, ambas sobre `surfaceContainer`. Es lo que ya hacen
los mockups y el código; no cambia el aspecto. Palabras del usuario: "Las decisiones
important aprueba lo recomendado..". Los documentos siguen Approved.

Aclaración del 2026-12-10 (Búsqueda y resultados, Favoritos y visual-criteria.md siguen
Approved; no cambia el comportamiento, el código ya lo hace): el título de la tarjeta se
limita a 2 líneas con elipsis también con fuente grande; el completo está en la ficha y
TalkBack lo lee entero. Palabras del usuario: "A, y sigue con F8 mientras tanto".

El 2026-12-09, con la aprobación de Favoritos ("Confirmo la recomendada, apruebo el
diseño"), se aplicaron los cambios de screens/favoritos.md, sección 10, en experience.md
(navegación con pestañas, teclado), visual-criteria.md (barra inferior, corazón, icono de
actualizar, estados de comprobación), screens/busqueda-y-resultados.md (barra inferior,
teclado) y screens/ficha.md (corazón, estado 9). Los cuatro siguen Approved y los dos
mockups (búsqueda y ficha) se actualizaron.

Exploración (no es una pantalla): [mockups/opciones-de-color.html](mockups/opciones-de-color.html),
cuatro paletas alternativas. Estado: Archivado (2026-12-07). El usuario eligió la 2 (azul
profundo) con fondo blanco el 2026-12-07. Se conserva como registro de la decisión; no
es una referencia vigente (la vigente es visual-criteria.md).

Exploración (no es una pantalla): [mockups/opciones-boton-busqueda.html](mockups/opciones-boton-busqueda.html),
opciones A-D de color del botón de buscar. Estado: Archivado (2026-12-09). El usuario
eligió la B y la revirtió el mismo día (se mantiene el original primary/onPrimary); se
conserva como registro, no es una referencia vigente.

Pantallas previstas (sin empezar): ninguna. Revisión de Favoritos (2026-12-09): el usuario descartó "Deshacer", la confirmación al quitar y el botón "Buscar un libro" del vacío. Pantallas anchas y horizontal: sin diseño
específico por decisión del usuario (2026-12-07); solo un ancho máximo centrado (ver
visual-criteria.md, sección 8).

## Decisiones de diseño pendientes

Las preguntas abiertas para el designer están en [../open-questions.md](../open-questions.md).
Base visual: el usuario eligió paleta fija, sin color dinámico (2026-12-06). Aprobada el
2026-12-07 junto con las dos pantallas. Los valores de color son la referencia aprobada,
pero su contraste no está verificado con herramienta: se comprobará al implementar.

**Revisión aprobada de nuevo por el usuario (2026-12-07).** Los documentos base y las dos
pantallas se actualizaron con las decisiones del architect y del usuario del mismo día
(open-questions.md, entradas 17, 18 y 22-24): sin espera larga ni "Cancelar", sin estado
de carga con datos del resultado, sin transición de contenedor propia, lista conservada al
volver y orientación libre.
Ver [../open-questions.md](../open-questions.md).
