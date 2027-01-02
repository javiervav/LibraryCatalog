# Experiencia

Estado: Approved (2026-12-09). Reordenar favoritos añadido el 2026-12-10 (arrastre; palabras
del usuario: "Apruebo el diseño de reordenar, pásaselo al designer") y **sustituido el
2026-12-24 por el modo "Mover"**; palabras del usuario, transmitidas por la sesión principal:
"Apruebo M1 con las otras dos recomendaciones" ("Sensación de uso", screens/favoritos-orden.md).
Navegación y teclado actualizados el 2026-12-09 por la
pantalla de Favoritos; palabras del usuario: "Confirmo la recomendada, apruebo el diseño"
(screens/favoritos.md, sección 10). Revisado el principio 4 y la navegación
(docs/open-questions.md, entradas 17, 22-24) y aprobado de nuevo por el usuario el
2026-12-07. Aprobada el 2026-12-09 la unificación del efecto de volver (mismo
desvanecimiento con la flecha y con el atrás del sistema); palabras del usuario:
"Confirmo los tres documentos de diseño".

Cambio del 2026-12-11 (teclado al abrir la app, "Sensación de uso"); palabras del usuario:
"Cuando abro la app, el input field del buscador tiene el foco, así que se abre directamente
el teclado. No quiero que haga eso, porque si quiero abrir la app e ir a favoritos, tengo
que cerrar primero el teclado y es un paso innecesario. Quiero que los cambios se hagan
directamente en main."

Cambio del 2026-12-17 (portadas en la lista y en la ficha; principios 2, 4 y 7 y "Sensación
de uso"); palabras del usuario: "Recomendadas las tres, apruebo el diseño".

Obras de un autor (diseño Approved el 2026-12-29), integrado el 2026-12-30 en el principio 4,
"Tono", "Navegación" y su propia sección.

Temáticas en la ficha (diseño Approved el 2026-12-30), integrado en "Explorar" y en su propia
sección; palabras del usuario, transmitidas por la sesión principal: "En cuanto a las temáticas,
acepto las recomendadas: E2 y C".

Selector "Cómics / Infantil", filtro de las listas de temática y temáticas de libros infantiles
(diseños Approved el 2027-01-01), integrados en "Navegación", "Explorar", "Temáticas en la ficha" y
"Filtro en las listas de temática"; palabras del usuario, transmitidas por la sesión principal:
"Apruebo todo, incluido el filtro de los cómics".

## Principios

1. **Llegar rápido al libro.** El campo de búsqueda es lo primero y lo más visible. Buscar
   y abrir una ficha debe costar pocos pasos (criterio de éxito de la spec).
2. **Lo importante, a la vista.** En la lista: título y disponibilidad. En la ficha: dónde
   está el ejemplar (estado, signatura y sala). El resto es secundario.
3. **Nunca solo color.** La disponibilidad se comunica siempre con icono y texto además de
   color. **Excepción (lista de Favoritos, 2026-12-28):** solo icono, con formas distintas para
   cada estado, y texto para el lector de pantalla. Desde el 2026-12-29 los iconos van sin
   círculo ni contorno, y una línea bajo la barra explica cómo comprobar.
4. **Honestidad con la espera.** El catálogo puede tardar. La app siempre muestra que
   trabaja y permite salir (lanzar otra búsqueda o volver atrás cancela la petición). No se
   queda en blanco ni bloquea. Las cargas iniciales (primera búsqueda, ficha y listas de
   obras) usan esqueletos que anticipan la forma del contenido, con brillo suave hasta que llega la
   respuesta o el error; al cargar más resultados se usa un indicador circular pequeño. No
   hay aviso de espera larga ni botón "Cancelar" en la v1; se puede reintroducir si en uso
   real hay esperas largas frecuentes.
5. **Los fallos no son culpa de la persona usuaria.** Los errores explican qué ha pasado
   en una frase y ofrecen una acción clara (reintentar).
6. **Moderna y tranquila.** Superficies suaves, formas redondeadas y mucho espacio, sin
   adornos. El contenido del catálogo es el protagonista.
7. **Datos incompletos sin ruido.** Si falta un dato menor (autor, año, editorial), no se
   muestra un hueco ni un "no disponible": simplemente no aparece. **Excepción (portada,
   2026-12-17):** el hueco de la portada siempre está, con un relleno propio si falta.

## Tono

- Interfaz solo en castellano, en **tono impersonal** y breve: "Buscar", "Reintentar",
  "Sin conexión".
- Frases cortas, sin tecnicismos (nada de "HTML", "HTTP" o "timeout").
- Sin exclamaciones ni humor. Neutro y amable.
- El contenido del catálogo (títulos, resúmenes, estados del OPAC) se muestra tal como lo
  devuelve la fuente, sin traducir ni reescribir. **Excepción (Favoritos, ADR-057; Ficha,
  cabecera y barra superior, desde el 2026-12-30):** el título se muestra sin la mención de
  responsabilidad (solo lo anterior a la primera " / "). En la Ficha, esa mención se muestra en
  "Datos" como "Autoría", reformateada a "Función: nombre" (2026-12-30; reglas en
  [screens/ficha.md](screens/ficha.md)). **Excepción (nombre del autor, 2026-12-29):** en las
  filas "Obras de {nombre}" y en el título de su lista se muestra "Nombre Apellido", sin fechas.

## Navegación

- Dos niveles. Primer nivel: **Búsqueda** y **Favoritos** (pestañas) y, desde el 2026-12-11,
  el botón central **Tarjeta de socio** (ver la sección "Tarjeta de socio y barra más baja"),
  con una barra de navegación inferior (se abre en Búsqueda). Segundo nivel: la **Ficha**, que se abre desde
  cualquiera de las dos y **no muestra la barra**. Las listas de obras (de un autor o de una
  temática) son también de segundo nivel, sin barra. (Los destinos vigentes de la barra están
  en "Explorar".)
- Cambiar de pestaña conserva el estado de cada una (la búsqueda con su lista y posición;
  Favoritos con los resultados de comprobación). Volver a tocar la pestaña activa lleva la
  lista al principio. Atrás en Favoritos vuelve a Búsqueda; atrás en Búsqueda sale de la
  app. Viabilidad técnica y detalles: pendientes del architect (open-questions.md).
- Volver desde la ficha regresa a la pestaña de origen en el mismo punto, con la lista ya
  cargada (viable según el architect). Si Android cierra la app en segundo plano, la
  búsqueda vuelve al estado inicial conservando el texto escrito; la lista se pierde.
- El gesto de atrás del sistema y el botón de atrás de la barra superior hacen lo mismo y
  con el mismo efecto visual: un desvanecimiento, sin la animación predictiva que reduce
  la pantalla. Volver cancela cualquier petición en curso.
- Una nueva búsqueda sustituye a la anterior y cancela la que estuviera en curso.
- Las peticiones solo se lanzan por una acción de la persona usuaria (buscar, abrir una
  ficha o una lista de obras, cambiar su orden, cargar más, reintentar, comprobar
  disponibilidad). **Única excepción (Approved 2026-12-29):** al abrir la app,
  como mucho una vez al día, se consulta si hay novedades de cómic (sección siguiente). Con el
  filtro "Solo disponibles" (2027-01-01), una sola elección puede encadenar varias peticiones
  ("Filtro en las listas de temática").

## Explorar (Approved 2026-12-30)

Palabras del usuario: "Estoy entre A y B. De momento, que se implemente A y luego ya probaré B,
quiero ver cómo quedan en el dispositivo." Pantalla en
[screens/explorar.md](screens/explorar.md). Amplía y, donde choca, sustituye a las secciones de
navegación:

- Destinos de primer nivel: **Búsqueda, Explorar, Tarjeta de socio (botón redondo, de nuevo en el
  centro), Novedades y Favoritos**. Atrás desde Explorar vuelve a Búsqueda.
- Para descubrir sin saber qué buscar, con un selector de dos lados (Approved 2027-01-01):
  "Cómics", con 14 temáticas, e "Infantil", con 12 (solo libros infantiles prestables). La lista de
  cada una es de segundo nivel, sin barra inferior, y solo se pide al tocar la casilla.
- Explorar abre siempre en "Cómics": la app no recuerda el lado ("La app no tiene que recordar.
  Que abra siempre el primer elemento (cómics)."). Detalle en
  [screens/explorar-infantil.md](screens/explorar-infantil.md).
- El color de las temáticas es decorativo y exclusivo de ellas: las casillas de esta pantalla y
  las pills de la ficha (sección siguiente). En las casillas, la variante B de color se probó en
  el móvil y se descartó (2026-12-30): "Me gusta la opción de antes, la A".

## Temáticas en la ficha (Approved 2026-12-30)

Pantalla en [screens/ficha-tematicas.md](screens/ficha-tematicas.md).

- Para saber de qué trata un libro y seguir por ahí: la sección "Temáticas", después de los
  ejemplares, para no mover la disponibilidad (principio 2). Con pills del color de cada temática.
- Una obra muestra las mismas temáticas en cuyas listas aparece; sin ejemplares en la González
  Garcés las muestra igual, aunque no esté en esas listas. Solo las de Explorar; sin ninguna no
  se muestra nada (principio 7).
- Un libro infantil (por su sala en la González Garcés) muestra las de cómic y las infantiles, sin
  repetir nombres, y desde él solo se llega a listas de libros infantiles (Approved 2027-01-01).
  En el lado infantil no existe "Erótico", ni pill ni lista ("sí, quita Erótico del lado infantil y
  sigue").
- Tocar una pill abre la lista de esa temática, de segundo nivel; atrás vuelve a la ficha. Se
  puede encadenar ficha, lista y ficha, como con "Autores".

## Filtro en las listas de temática (Approved 2027-01-01)

Pantallas en [screens/filtro-tematicas.md](screens/filtro-tematicas.md) (cómics) y
[screens/explorar-infantil.md](screens/explorar-infantil.md), sección 6 (infantiles).

- Un botón "Filtrar" abre un panel inferior; nada se pide hasta "Aplicar". Lo activo queda a la
  vista como chips que se quitan con un toque. No se recuerda al salir de la lista.
- "Solo disponibles" oculta las no disponibles y sigue cargando al bajar. La app dice cuántas
  lleva revisadas y deja salir en cualquier momento (principio 4).
- No aparece en "Obras de {nombre}".

## Obras de un autor (Approved 2026-12-29)

Palabras del usuario, transmitidas por la sesión principal: "sí, \"Autores\" y \"Obras de Jeph
Loeb\"" y "que aparezcan todas, incluída la actual." Pantalla en
[screens/mas-de-este-autor.md](screens/mas-de-este-autor.md).

- Para seguir leyendo a un autor sin escribir nada: al final de la ficha, la sección "Autores"
  tiene una fila "Obras de {nombre}" por autor. No se comprueba antes si tiene más obras; el
  catálogo se consulta solo al tocar.
- La lista reúne sus obras en la Biblioteca González Garcés, también la de origen, con el número
  de obras. Se ordena por año ("Más recientes" por defecto o "Más antiguas", "Acepto la A"); la
  elección no se recuerda. Las tarjetas son las de la búsqueda, sin línea de autor.
- Se puede encadenar ficha, lista y ficha. Atrás deshace el camino paso a paso y vuelve a lo ya
  cargado; lo que se abre de nuevo se carga de cero. Funciona igual desde una ficha abierta en
  cualquier parte de la app.
- Las listas de temática de Explorar siguen el mismo patrón.

## Novedades de cómic (Approved 2026-12-29)

Palabras del usuario, transmitidas por la sesión principal: "M2, apruebo el diseño". Pantalla en
[screens/novedades-comic.md](screens/novedades-comic.md). Amplía y, donde choca, sustituye a
"Navegación" y a "Tarjeta de socio y barra más baja":

- Destinos de primer nivel: **Búsqueda, Novedades, Tarjeta de socio (botón redondo) y
  Favoritos**. El botón redondo ya no está en el centro. Atrás desde Novedades vuelve a Búsqueda;
  desde la ficha se vuelve a Novedades en el mismo punto.
- Pantalla para ojear: cuadrícula de 3 columnas con portada, título y autor; sin disponibilidad,
  signatura ni sala.
- El usuario se entera por un puntito en la barra y una etiqueta "Nuevo". Sin notificaciones ni
  consultas en segundo plano; si la consulta falla no se muestra nada.
- El título se muestra sin la mención de responsabilidad, como en Favoritos (amplía la excepción
  de "Tono").

## Tarjeta de socio y barra más baja (Approved 2026-12-11; barra confirmada tras la prueba)

**Aprobado el 2026-12-11**; palabras del usuario: "Apruebo el diseño. Quiero que se haga en
una nueva rama." Esta sección **amplía y, donde choca, sustituye** a "Navegación" (dos
pestañas, barra de dos destinos): ahora hay **tres destinos de primer nivel** (Búsqueda,
Tarjeta de socio en el centro, Favoritos) más la Ficha de segundo nivel; atrás desde la
tarjeta va a Búsqueda; las demás reglas de "Navegación" siguen. Respuestas del usuario (2026-12-11): icono
`barcode`; barra de la opción 3 (64 dp, etiquetas de 11 sp) como elección que **el usuario
confirmó tras probarla en el móvil** ("Acabo de probar y está todo perfecto."); con la tarjeta abierta solo queda marcado el botón
central. Pantalla en
[screens/tarjeta-de-socio.md](screens/tarjeta-de-socio.md). Decisiones del usuario del
2026-12-11 ya recogidas: botón circular y destacado en el **centro** de la barra, que abre la
pantalla Tarjeta de socio; la barra sigue visible y solo queda marcado ese botón; **atrás
desde la tarjeta vuelve a Búsqueda**; borrar con confirmación; hasta 5 tarjetas con swipe
entre ellas; sin subir el brillo. La navegación pasa a tres destinos de
primer nivel (Búsqueda, Tarjeta de socio, Favoritos) más la ficha de segundo nivel, y el
principio 3 se cumple con un anillo (forma) además del color. Tono: la pantalla no usa
rojo (el rojo sigue reservado para fallos de la app). La altura de la barra (64 dp) está confirmada
tras la prueba del usuario (visual-criteria.md, sección 5).

## Sensación de uso

- Respuesta inmediata al toque (estados pulsado y foco visibles).
- Transición entre resultados y ficha: la del sistema de navegación por defecto, sin
  movimiento propio (ver visual-criteria.md, movimiento).
- Al abrir la app el campo de búsqueda **no tiene el foco y el teclado no se abre**: se abre
  solo cuando la persona toca el campo (cambio del 2026-12-11; antes se abría solo al abrir
  la app). Tampoco se abre al volver a la pestaña Búsqueda, al volver de la ficha ni tras
  recuperar la app cerrada en segundo plano. Se oculta al lanzar la búsqueda o al desplazar la lista.
- Favoritos: lo guardado se ve siempre, también sin conexión. La disponibilidad empieza
  "sin comprobar" (estado neutro, no un error) y solo se consulta cuando la persona lo pide,
  libro a libro, desde la lista en los favoritos con un solo bloque de ejemplar (uno, o
  varios idénticos). Con varios ejemplares distintos la fila muestra solo la primera
  signatura, cuántos ejemplares más hay y "Ver ficha": se mira en la ficha. La lista es
  compacta para ver muchas obras a la vez (Approved 2026-12-28) y no tiene acción de quitar:
  se quita desde la ficha, también si no carga, sin confirmación ni deshacer.
- Favoritos, reordenar (sustituido el 2026-12-24 por el modo "Mover"; el arrastre queda
  retirado porque "arrastrar es incómodo"): una pulsación larga sobre una tarjeta abre un
  modo con cuatro botones (Al principio, Subir, Bajar, Al final); mantener pulsado Subir o
  Bajar repite el movimiento, así que mover varias posiciones es un gesto continuo y no
  exige precisión. "Listo" y atrás guardan una sola vez; la X cancela y deja el orden de
  antes. El orden se conserva al cerrar la app y los favoritos nuevos entran arriba. Sin
  arrastre, sin hoja inferior, sin selector de orden y sin deshacer. Dentro del modo la
  persona solo mueve: no abre fichas ni quita favoritos hasta salir.

## Portadas (Approved 2026-12-17)

**Aprobado el 2026-12-17**; palabras del usuario: "Recomendadas las tres, apruebo el diseño".
Detalle en [screens/portadas.md](screens/portadas.md). Efecto en los principios:

- **Principio 7 ("Datos incompletos sin ruido"), excepción para la portada:** sin portada (o
  sin ISBN) se muestra siempre un relleno tranquilo del mismo tamaño en lugar de omitir el
  hueco, para que las filas queden alineadas y la lista no salte.
- **Principio 4 ("Honestidad con la espera"):** una portada que tarda se ve como un esqueleto
  dentro de su hueco, mientras el texto de la fila ya está completo; si falla, pasa al relleno
  sin mensaje de error, sin reintento y sin culpar a nadie (principio 5).
- **Principio 2 ("Lo importante, a la vista"):** la portada es decorativa; título y
  disponibilidad siguen siendo lo importante en la lista y el ejemplar en la ficha.
- **Sensación de uso:** las portadas se piden solo para lo que se ve y nunca bloquean la fila;
  abrir una ficha no repite una portada ya vista. Tocar la portada es tocar la fila; en la
  ficha, tocar una portada pintada la amplía (Approved 2026-12-23; palabras del usuario:
  "Apruebo el diseño con las tres recomendaciones"): capa negra a pantalla completa, sin
  indicador de pulsable ni zoom con gestos, que se cierra tocando en cualquier punto. Detalle
  en [screens/portada-ampliada.md](screens/portada-ampliada.md).
- Sin cambios en la navegación ni en el tono; sin textos nuevos.
- **Desde el 2026-12-28** la portada de Favoritos es pequeña (lista compacta).
- **Desde el 2026-12-29** las cajas son 2:3 y el borde abraza la imagen, sin franjas y sin
  recortarla nunca ("Las portadas quedaron perfectas"). Las medidas están en portadas.md,
  sección 5.
- Las cabeceras de una línea (total de resultados, recuento) no tienen esqueleto: el pequeño
  salto al aparecer se acepta ("No me convence nada, queda raro un skeleton de una línea.
  Deshaz todo", 2026-12-29).
- **Favoritos con portada (Approved 2026-12-22;** palabras del usuario, transmitidas por la
  sesión principal: "Apruebo el diseño A."**):** la tarjeta de favorito lleva la misma portada
  que la lista, a la izquierda; se muestra desde lo ya guardado o en caché, sin pedirla de nuevo
  cuando es posible. Sin portada se ve el relleno propio. Sin conexión y sin la
  imagen en caché se ve el relleno propio, sin error visible (decidido el 2026-12-23, ADR-054,
  opción A; palabras del usuario: "Acepto ADR-054 con la opción A" y "Acepto tus recomendaciones
  para las dos"). Detalle en
  [screens/favoritos-portadas.md](screens/favoritos-portadas.md).
