# Pantalla: Ficha del libro

Estado: Approved (2026-12-09; palabras del usuario: "Confirmo los tres documentos de
diseño", sobre el mismo desvanecimiento al volver). Actualizada el 2026-12-09 por Favoritos
(corazón y estado 9); palabras del usuario: "Confirmo la recomendada, apruebo el diseño".
Aprobada originalmente el 2026-12-07. Revisada para retirar la espera larga y la carga con datos
del resultado (docs/open-questions.md, entradas 18 y 22-24) y para dejar el texto
seleccionable fuera de la v1 (entrada 25). Aprobada de nuevo por el usuario el 2026-12-07. Paleta azul profundo y fondo blanco.
Mockup: [ficha.html](../mockups/ficha.html)

Portadas (Approved, 2026-12-17): cambian el punto 1 de "Contenido" (cabecera con la portada de
90 × 120 dp a la izquierda del título) y el estado 2 (esqueleto con hueco de portada).
Palabras del usuario: "Recomendadas las tres, apruebo el diseño". Detalle en
[portadas.md](portadas.md) y mockup [portadas-ficha.html](../mockups/portadas-ficha.html).

Corazón en los errores (Approved, 2026-12-28): si el libro es favorito, los estados 5 y 6
muestran el corazón, para poder quitarlo aunque la ficha no cargue. Origen: la lista de
Favoritos ya no tiene corazón ([favoritos-cuadricula.md](favoritos-cuadricula.md), sección 4).
El usuario eligió la opción A ("1. A") a la pregunta de si mostrar el corazón en la pantalla de
error cuando el libro es favorito.

Cabecera y barra superior (Approved, 2026-12-30), tras probarlo en el móvil: portada junto a
título, autores y año salvo ancho menor de 320 dp o letra muy grande; título acortado antes de
" /"; y el título pasa a la barra cuando el de la ficha ha subido media barra. Palabras del
usuario, transmitidas por la sesión principal: "Me convence, actualiza el diseño y haz commit".

Autoría en "Datos" (Approved, 2026-12-30), tras probarlo: "Datos" empieza por "Autoría", con
la mención de responsabilidad del título, una línea por función. El usuario pidió "Quiero que en
vez de \",\", se muestre \":\"" y, al verlo, dijo (transmitido por la sesión principal): "Me
gusta, actualiza el diseño y haz commit".

Autores (Approved, 2026-12-29): nueva última sección, con una fila "Obras de {nombre}" por
autor. Palabras del usuario, transmitidas por la sesión principal: "sí, \"Autores\" y \"Obras de
Jeph Loeb\"". Detalle en [mas-de-este-autor.md](mas-de-este-autor.md), secciones 2 y 3, y mockup
[mas-de-este-autor.html](../mockups/mas-de-este-autor.html) (ficha.html no la dibuja). Integrado
aquí el 2026-12-30.

Temáticas (Approved, 2026-12-30): sección nueva después de los ejemplares, con una pill por cada
temática de Explorar que tenga la obra (posición C, estilo E2). Palabras del usuario, transmitidas
por la sesión principal: "En cuanto a las temáticas, acepto las recomendadas: E2 y C". Detalle en
[ficha-tematicas.md](ficha-tematicas.md) y mockup
[ficha-tematicas.html](../mockups/ficha-tematicas.html) (ficha.html no la dibuja).

Temáticas en libros infantiles (Approved, 2027-01-01): si el libro está en las salas infantiles de
la González Garcés, muestra las pills de cómic y las infantiles, sin repetir nombres, y abren listas
solo con libros infantiles. En esos libros nunca hay pill "Erótico" ("sí, quita Erótico del lado
infantil y sigue"). Palabras del usuario: "Hay alguna forma de mostrar todas las que
correspondan y, si se hace click, sólo se muestren las infantiles?" y "Apruebo todo, incluido el
filtro de los cómics". Detalle en [explorar-infantil.md](explorar-infantil.md), sección 7.

## Propósito
Mostrar los datos de un libro y, sobre todo, si hay ejemplares disponibles en la Biblioteca
González Garcés y dónde encontrarlos (estado, signatura y sala de cada uno).

## Decisión de estructura
El usuario eligió la **Dirección A: ejemplares primero** el 2026-12-07 (descartadas: orden
clásico y pestañas).

## Contenido

Barra superior pequeña con flecha de atrás y, a la derecha, el **corazón de favorito** (con la
ficha cargada y, solo si el libro es favorito, en los estados de error 5 y 6; ver
screens/favoritos.md, sección 2). Es el único sitio desde el que se quita un favorito (salvo el
botón del estado 9, que también está en la ficha). Al desplazar, muestra el título
del libro (ver "Título en la barra superior"). La barra de navegación inferior **no se ve** en la
ficha. El resto, de arriba abajo, en una sola columna con scroll:

1. **Cabecera:** a la izquierda, la **portada** en una caja fija de 80 × 120 dp (2:3), alineada
   arriba; a su derecha, a 16 dp, título (headlineSmall, sin límite de líneas, acortado antes
   de " /"; ver "Reglas de presentación de datos"), autores y año.
   La imagen se encaja entera, al inicio de la caja, con el fondo, el borde y la esquina de 4 dp
   ajustados a ella. Sin portada (o sin ISBN) se muestra el relleno propio del tamaño de la caja. Con ancho de menos
   de 320 dp o fuente del sistema de 130 % o más, la cabecera se apila: la portada, alineada
   a la izquierda, encima del texto, que ocupa todo el ancho. (El umbral era de 340 dp; el
   móvil del usuario mide 339 dp.) Con una imagen pintada, tocar la portada la amplía en
   una capa negra a pantalla completa (Approved 2026-12-23; sin indicador de pulsable ni zoom
   con gestos); el esqueleto y el relleno no responden al toque. Detalle en
   [portadas.md](portadas.md), sección 4, y [portada-ampliada.md](portada-ampliada.md).
2. **Dónde encontrarlo:**
   - Resumen de ejemplares, solo si hay más de uno: "1 de 3 ejemplares disponibles".
   - Una tarjeta por ejemplar, en el orden del OPAC (ver más abajo).
3. **Temáticas** (solo si la obra tiene alguna de Explorar: las 14 de cómics y, en libros
   infantiles, también las 12 infantiles): una pill por temática, con
   icono, nombre y fondo suave de su color. Todas, en el orden de Explorar, en las líneas que
   hagan falta. Detalle en [ficha-tematicas.md](ficha-tematicas.md) y, para el orden en libros
   infantiles, [explorar-infantil.md](explorar-infantil.md), sección 12.
4. **Datos** (solo si hay alguno): Autoría (ver "Reglas de presentación de datos"), editorial e
   ISBN (uno por línea si hay varios), en este orden.
5. **Resumen** (solo si existe): texto recortado a unas 6 líneas con la acción "Leer más".
6. **Autores** (solo si el catálogo enlaza alguno): siempre la última sección. Un grupo tonal
   con una fila "Obras de {nombre}" y cheurón por cada autor, sin máximo, en el orden del
   catálogo (incluye traductores, coloristas y otros colaboradores, sin distinguirlos). Un autor
   sin enlace no tiene fila. No se comprueba antes si tiene más obras. Al desplegar el resumen,
   la sección baja con él.

### Título en la barra superior
- El mismo texto que el título de la cabecera (acortado), titleMedium, una línea con elipsis,
  entre la flecha y el corazón.
- Aparece cuando el título de la ficha, al subir por detrás de la barra, ha llegado con su borde
  inferior a la mitad de ella (28 dp de los 56 dp). No espera a que desaparezca la portada.
- Aparece y desaparece con un fundido de 200 ms; con las animaciones del sistema desactivadas,
  sin fundido.

### Tarjeta de ejemplar
De arriba abajo:
1. **Estado**, con icono + texto + color:
   - Disponible: icono de check, verde, "Disponible".
   - Prestado: icono de bloqueo, tono neutro, "Prestado hasta {fecha}". Si el OPAC no da
     fecha: "Prestado".
   - Otro estado: icono de bloqueo, tono neutro y la etiqueta del OPAC tal cual ("En
     tránsito", "Excluido de préstamo"…).
2. **Signatura:** etiqueta pequeña "Signatura" y valor destacado (22 sp, peso medio), por
   ejemplo "N RUSH qui". Es el dato que la persona usa en la estantería.
3. **Sala:** etiqueta pequeña "Sala" y valor en tamaño normal, por ejemplo
   "Sala préstamo".

Los campos se apilan en vertical (no en columnas) para que aguanten fuentes grandes.

### Reglas de presentación de datos
- **Título:** en la cabecera y en la barra superior se muestra solo lo anterior a la primera
  "/" con espacio delante (la mención de responsabilidad no se ve en el título: "Azúcar negro",
  no "Azúcar negro / guion, …"; se muestra en "Datos" como "Autoría"). Sin esa barra, o sin
  texto antes de ella, el título se muestra entero y no hay "Autoría".
- **Autoría:** el texto que sigue a esa barra, una línea por cada parte separada por ";", con
  mayúscula inicial y sin punto final (el punto se conserva en iniciales y abreviaturas cortas,
  como "Jr."). Formato "Función: nombre", tanto si el catálogo escribe "función, nombre" como
  "nombre, función": "guion, Séverine Vidal" se ve "Guion: Séverine Vidal". La función se
  reconoce porque empieza en minúscula o es una sola palabra antes de la coma. Si no se
  distingue (por ejemplo, una lista de nombres) o no hay coma, la parte se muestra como viene.
- **Signatura o sala ausentes:** la línea no se oculta; se muestra en gris cursiva
  "Signatura no indicada" o "Sala no indicada", para que se vea que falta el dato.
- **Fecha de devolución:** se muestra tal como la da el OPAC, sin reformatear (su formato
  no está verificado).
- **Etiqueta de otro estado:** tal cual la da el OPAC, sin traducir ni reescribir.
- **Autores:** todos, uno por línea o separados por comas según el ancho; en la ficha no se
  abrevia con "y otros" (a diferencia de la lista).
- **Nombre en la sección "Autores":** "Nombre Apellido", sin fechas ("Loeb, Jeph (1958- )" es
  "Jeph Loeb"). Se quita el paréntesis final; si queda exactamente una coma, se intercambian las
  dos partes; en otro caso se muestra tal cual. La cabecera no cambia.
- **Año, editorial, ISBN y resumen ausentes:** no se muestra la etiqueta ni un hueco. Si no
  hay autoría, editorial ni ISBN, no aparece la sección "Datos". Si no hay resumen, no aparece
  "Resumen".
- **Temáticas:** una obra muestra las mismas temáticas en cuyas listas aparece, salvo que no tenga
  ejemplares en la González Garcés: entonces las muestra igual, aunque no esté en esas listas. Solo
  las de Explorar (las 14 de cómics, por su nombre en castellano; en libros infantiles, además las
  12 infantiles y nunca "Erótico"); sin ninguna, ni título ni hueco. La correspondencia técnica la decide el
  architect.
- **Varios ISBN:** uno por línea.
- **Resumen largo:** recortado a unas 6 líneas con "Leer más"; al pulsar, se amplía en la
  misma pantalla y la acción pasa a "Leer menos".
- **Resumen de ejemplares:** "N de M ejemplares disponibles", solo con 2 o más ejemplares.
  Con "0 de M" se mantiene ("0 de 2 ejemplares disponibles").
- **Ficha sin ejemplares en la González Garcés:** la sección "Dónde encontrarlo" muestra
  una tarjeta con "Sin ejemplares en la Biblioteca González Garcés". No es un error.

## Estados

| # | Estado | Qué ve la persona usuaria |
|---|--------|---------------------------|
| 1 | Ideal | Cabecera, ejemplares, temáticas, datos, resumen (mockup 1 y 2) y autores. Las secciones "Temáticas" y "Autores" no aparecen en los estados 2, 5, 6 ni 9. |
| 2 | Cargando | Esqueleto completo de la ficha: un bloque de 80 × 120 dp para la portada junto a las barras de título, autor y año, un título de sección y dos tarjetas de ejemplar fantasma, con brillo suave animado. Se mantiene hasta que llega la respuesta o el error. Sin texto visible; los lectores de pantalla oyen "Cargando ficha…". La barra superior con atrás sigue activa y cancela la petición. |
| 3 | (Retirado) | Antes: espera larga con aviso y "Cancelar". Eliminado el 2026-12-07 (open-questions.md, entradas 22-23). |
| 4 | (Descartado) | Antes: cargando con los datos del resultado (título, autores y año). Descartado el 2026-12-07 (open-questions.md, pregunta 18): a la ficha solo se le pasa el identificador del libro. Se podría retomar con un ADR nuevo si la carga resulta lenta en uso real. |
| 5 | Error sin conexión | Icono, "Sin conexión", texto y "Reintentar". Si el libro es favorito, corazón relleno en la barra superior. |
| 6 | Error del servicio | Icono, "El catálogo no responde", texto y "Reintentar". Si el libro es favorito, corazón relleno en la barra superior. Cubre también las respuestas del catálogo que no se reconocen como "no existe" (estado 9). |
| 7 | Sin ejemplares | Cabecera y datos con la tarjeta "Sin ejemplares en la Biblioteca González Garcés". Las secciones "Temáticas" y "Autores" se muestran igual (la obra no está en las listas que abren sus pills: ficha-tematicas.md, sección 7). |
| 8 | Datos incompletos | Se omite lo que falta, salvo la signatura y la sala del ejemplar (mockup 9). |
| 9 | Ya no está en el catálogo | Icono de información, "Ya no está en el catálogo" y "Este libro ya no se encuentra en el catálogo." Sin "Reintentar" y sin corazón. Si el libro es favorito, botón "Quitar de favoritos". Mockup: favoritos.html, B5. |

El estado 2 (cargando) no muestra el corazón. En el estado 1 el corazón es de contorno (sin
marcar) o relleno en primary (marcado), mockups B2 y B3 de favoritos.html. En los estados 5 y 6
solo aparece, relleno, si el libro es favorito (mockup: "Quitar desde la ficha" en
[favoritos-cuadricula.html](../mockups/favoritos-cuadricula.html)). Al tocarlo se quita y el
corazón desaparece, porque sin ficha cargada no se puede volver a añadir; la pantalla sigue en
su error, sin snackbar ni confirmación. Al pulsar "Reintentar" rige de nuevo el estado 2.

## Interacciones
- **Entrar:** al tocar un resultado de la lista (o una obra en otra lista de la app). La
  petición se lanza al entrar.
- **Tocar una fila de "Autores":** abre la lista de obras de ese autor
  ([mas-de-este-autor.md](mas-de-este-autor.md)); la petición se lanza entonces, nunca antes.
  Atrás vuelve a la ficha. Cada ficha o lista que se abre se carga de cero.
- **Tocar una pill de "Temáticas":** abre la lista de esa temática, la misma de Explorar
  ([explorar.md](explorar.md), sección 4); la petición se lanza entonces, nunca antes. Atrás
  vuelve a la ficha en el mismo punto. En un libro infantil la lista es solo de libros infantiles
  ([explorar-infantil.md](explorar-infantil.md), sección 7.3).
- **Atrás** (flecha o gesto del sistema): vuelve a la pantalla de origen; desde Búsqueda, a los
  resultados con la lista y la posición conservadas (viable según el architect, pregunta 17(c)).
  Si hay una petición en curso, se cancela. Al volver se aplica el mismo desvanecimiento con la flecha y con el
  gesto o botón del sistema (sin animación predictiva que reduce la pantalla). La ficha se abre con la transición por defecto del sistema de
  navegación, sin transición de contenedor propia.
- **Rotar la pantalla** conserva la ficha abierta.
- **Reintentar:** repite la petición de la ficha.
- **Leer más / Leer menos:** amplía o recorta el resumen.
- **Sin texto seleccionable en la v1:** el usuario no necesita copiar ningún dato
  (open-questions.md, entrada 25). Si se retoma, la opción preferida es hacer seleccionables
  solo la signatura, el ISBN y el título, cada uno por separado.
- **Ampliar la portada (2026-12-23):** tocar la portada, solo si hay una imagen pintada, abre
  la capa ampliada; se cierra tocando en cualquier punto, con la X o con atrás, y vuelve a la
  ficha. Si la imagen no se puede pintar, la capa se cierra sola, sin mensaje. Rotar con la
  capa abierta la mantiene. Ver [portada-ampliada.md](portada-ampliada.md).
- **Marcar o quitar favorito:** el corazón de la barra superior. Sin confirmación, sin
  snackbar; el icono refleja lo guardado y el lector de pantalla anuncia el cambio. Añadir
  guarda la copia de la ficha cargada sin hacer ninguna petición. Quitar también es posible en
  los estados de error 5 y 6 (sin petición); añadir, solo con la ficha cargada.
- No hay acciones de reserva ni de compartir (fuera de la v1).

## Textos (castellano, impersonal)

| Elemento | Texto |
|----------|-------|
| Atrás (descripción) | Volver |
| Sección ejemplares | Dónde encontrarlo |
| Resumen de ejemplares | {N} de {M} ejemplares disponibles |
| Disponible | Disponible |
| Prestado con fecha | Prestado hasta {fecha} |
| Prestado sin fecha | Prestado |
| Otro estado | {etiqueta del OPAC} |
| Etiqueta signatura | Signatura |
| Etiqueta sala | Sala |
| Signatura ausente | Signatura no indicada |
| Sala ausente | Sala no indicada |
| Sin ejemplares | Sin ejemplares en la Biblioteca González Garcés |
| Sección temáticas | Temáticas |
| Pill de temática | Nombre de la temática, como en Explorar |
| Pill de temática (descripción, solo voz) | Ver cómics de la temática {nombre}. En libros infantiles: Ver libros infantiles (o cómics infantiles) de la temática {nombre} |
| Sección datos | Datos |
| Etiquetas de datos | Autoría / Editorial / ISBN |
| Sección resumen | Resumen |
| Ampliar / recortar | Leer más / Leer menos |
| Sección autores | Autores |
| Fila de autor | Obras de {nombre} |
| Portada con imagen (descripción, solo voz) | Ampliar portada |
| Cargando (solo anuncio para lector de pantalla, no visible) | Cargando ficha… |
| Sin conexión, título | Sin conexión |
| Sin conexión, texto | No se pudo conectar con el catálogo. Comprobar la conexión e intentar de nuevo. |
| Servicio, título | El catálogo no responde |
| Servicio, texto | El servicio del catálogo ha fallado. Intentar de nuevo en unos minutos. |
| Reintentar | Reintentar |
| Corazón sin marcar (descripción) | Añadir a favoritos |
| Corazón marcado (descripción) | Quitar de favoritos |
| No está, título | Ya no está en el catálogo |
| No está, texto | Este libro ya no se encuentra en el catálogo. |
| No está, botón (solo si es favorito) | Quitar de favoritos |

## Accesibilidad
- **TalkBack:** el título es un encabezado. Cada ejemplar se lee como una unidad:
  "Ejemplar 1 de 3. Disponible. Signatura N RUSH qui. Sala Sala préstamo." Las secciones
  ("Dónde encontrarlo", "Datos", "Resumen") son encabezados para navegar entre ellas.
- "Leer más" anuncia su estado (contraído / expandido).
- "Temáticas" es encabezado; cada pill es un botón de 48 dp como mínimo (32 dp visibles) que se
  lee "Ver cómics de la temática {nombre}" (el icono no se lee). El nombre siempre está, así que
  la temática no depende del color. Con fuente grande las pills pasan a más líneas, sin elipsis.
- "Autores" es encabezado; cada fila es un botón de 56 dp como mínimo que se lee "Obras de
  {nombre}" (el cheurón no se lee). Con fuente grande la fila pasa a 2 o más líneas, sin elipsis.
- El corazón es un botón de 48 dp con descripción de acción ("Añadir a favoritos" / "Quitar
  de favoritos"); al cambiar, el lector de pantalla anuncia el nuevo estado. El estado 9 se
  anuncia con prioridad alta. La forma (contorno / relleno) distingue los estados además del
  color. Al quitar en un estado de error se anuncia "Quitado de favoritos" y el foco pasa a
  "Reintentar".
- La disponibilidad no depende solo del color: icono + texto.
- **Portada (2026-12-23):** con imagen pintada es un botón con descripción "Ampliar portada",
  en el orden normal de lectura (antes del título). El esqueleto y el relleno son decorativos,
  sin descripción y fuera del orden de foco; no se anuncia si carga, falla o falta. El título
  sigue siendo el encabezado. La capa ampliada se anuncia como panel "Portada de «{título}»",
  con el foco inicial en "Cerrar" (detalle en [portada-ampliada.md](portada-ampliada.md),
  sección 9).
- Los esqueletos se ocultan a TalkBack y en su lugar se anuncia el estado de carga. Con
  "reducir animaciones" activado, el esqueleto no brilla. Errores con prioridad alta.
- Áreas táctiles de 48 dp como mínimo (atrás, "Leer más" y "Reintentar").
- Con fuente al 200 %: los campos de cada ejemplar están apilados y el texto pasa a más
  líneas; el título no se limita. A verificar en el mockup.
- Contraste: estimación manual aproximada (pendiente de verificar con herramienta): verde
  "Disponible" sobre la tarjeta clara (#EBEFF5) ≈ 5,6:1. El resto de pares no está
  verificado.
- Rotación y pantallas anchas: sin diseño específico; solo el ancho máximo centrado de unos
  640 dp (visual-criteria.md, sección 8).

## Preguntas abiertas que cierra esta pantalla (cerradas con la aprobación del 2026-12-07)
- Cómo mostrar signatura y sala junto al estado de cada ejemplar: tarjeta con estado,
  signatura destacada y sala; aviso explícito si falta alguno.
