# Especificación del producto

## Propósito
App Android nativa para consultar el catálogo de la Rede de Bibliotecas de Galicia
(Koha OPAC): buscar un libro y ver su ficha y su disponibilidad.

## Usuarios objetivo
Uso personal y de un grupo reducido. Si el alcance pasa a público general, revisar:
biblioteca, idioma, accesibilidad, condiciones de uso del servicio y mantenimiento.

## Alcance de la v1
Incluido:
- Búsqueda por palabras clave (título, autor, ISBN u otros datos), sin selector de campo.
- Lista de resultados: portada, título, autor, año y disponibilidad en la Biblioteca
  González Garcés. Número total de resultados cuando el catálogo lo proporcione.
- Detalle: portada, título, autor, año, editorial, ISBN, resumen y disponibilidad en la
  Biblioteca González Garcés. Para cada ejemplar de esa biblioteca: estado (disponible,
  prestado hasta una fecha u otro motivo), signatura y sala. El título va sin la mención de
  autoría (lo que va antes de " /"); la mención se muestra en «Datos» como «Autoría», una
  persona o función por línea, como «Función: nombre» cuando se puede distinguir (ADR-070).
- Obras de un autor (ADR-066 a ADR-069):
  - Al final de la ficha, la sección «Autores» tiene una fila «Obras de {nombre}» por cada
    autor que el catálogo enlaza, incluidos traductores, coloristas y similares. Si el
    catálogo no enlaza un autor, no tiene fila.
  - La fila abre la lista de sus obras en la Biblioteca González Garcés, también la de la
    ficha de la que se viene, con portada, título, año, disponibilidad y número de obras.
  - Se ordenan por año, de más recientes a más antiguas, y se puede invertir el orden. La
    elección no se recuerda.
  - La app no comprueba de antemano si el autor tiene más obras.
- Explorar cómics por temática (ADR-071 a ADR-073):
  - Catorce temáticas fijas: Aventuras, Fantástico, Ciencia ficción, Terror, Intriga y
    misterio, Humor, Histórico, Biográfico, Vida cotidiana, Social y político, Superhéroes,
    Manga, Romántico y Erótico.
  - Cada una abre la lista de sus cómics en la Biblioteca González Garcés, con portada, título,
    autor, año, disponibilidad y número de obras.
  - Se ordenan por popularidad (por defecto) o por año, ascendente o descendente. La elección
    no se recuerda.
  - Salen las obras que el catálogo marca con ese género en castellano; las marcadas de otra
    forma no aparecen.
  - Las listas de cómics incluyen también los infantiles con esa temática.
  - Las listas se pueden filtrar (botón «Filtrar», panel inferior), combinando:
    - Origen: europeo, americano o manga (no existe dentro de Manga).
    - Año: cualquiera, los 2 o los 5 últimos (incluido el actual) o un intervalo escrito a
      mano; basta con uno de los dos años.
    - Público: Adulto, Adolescente o Infantil.
    - Solo disponibles en la Biblioteca González Garcés.
  - Cada filtro activo se ve como una etiqueta que se puede quitar. No se recuerdan al salir de
    la temática.
  - Con «Solo disponibles» se indican las disponibles y el total, y la app puede pedir varias
    partes seguidas hasta llenar la pantalla.
  - El resultado depende de la catalogación. Las obras sin origen marcado no salen al filtrar por
    origen, y las de público general o sin marcar solo salen con «Todos». «Adulto» incluye las
    marcadas de 0 a 5 años. «Infantil» (6 a 13) deja fuera la Comicteca de adultos.
  - «Obras de {nombre}» no tiene filtro.
- Explorar libros infantiles (ADR-076, ADR-077, ADR-081 y ADR-082):
  - Explorar tiene un selector «Cómics / Infantil» y abre siempre en «Cómics».
  - Doce temáticas fijas: Cuentos, Animales, Aventuras, Fantasía, Humor, Misterio, Miedo, Vida
    real, El mundo que me rodea, Poesía y canciones, Libros con sorpresa y Cómic.
  - Solo salen libros de 0 a 13 años que se pueden llevar en préstamo, sin vídeos ni Comicteca
    de adultos. En «Cómic», solo de 6 a 13.
  - Se ordenan como las de cómics y se filtran por edad (0 a 5, 6 a 8, 9 a 13), año y «Solo
    disponibles».
  - Depende de la catalogación: un libro sin esas temáticas no sale en ninguna casilla, y puede
    colarse algún libro de adultos mal catalogado.
- Temáticas en la ficha (ADR-075, ADR-080 y ADR-082):
  - Si la obra tiene alguna temática de Explorar, la ficha las muestra como etiquetas de color
    bajo «Dónde encontrarlo». Al tocar una se abre su lista.
  - En un libro de la sala infantil salen también las temáticas infantiles, y cada etiqueta abre
    solo libros infantiles. No hay «Erótico». La lista que se abre puede no incluir ese libro.
  - Solo cuenta el nombre en castellano que usan esas listas. Sin ninguna temática, no se
    muestra nada.
  - Una obra sin ejemplares en la biblioteca las muestra igual, aunque no aparezca en la
    lista.
- Novedades de cómic (ADR-060 a ADR-064): cómics de adultos incorporados por la Biblioteca
  González Garcés, del más reciente al más antiguo, en cuadrícula con portada, título y autor,
  y acceso a la ficha. Las obras no vistas se marcan como nuevas y un punto en la barra avisa.
  La app guarda en el dispositivo qué cómics se han visto.
- Portadas (ADR-046 a ADR-055, ADR-059 y ADR-064):
  - Se muestra la portada de cada obra en la lista de resultados, en el detalle, en
    Favoritos y en Novedades. En el detalle se puede tocar para verla ampliada. Con ISBN válido se pide a
    static.cegal.es y, si no la tiene, a AbeBooks. Sin ISBN válido se pide al propio
    catálogo de la Rede, cuando este ofrece portada. La imagen se muestra entera, sin
    recortarla ni taparla, salvo la etiqueta «Nuevo» en la esquina superior izquierda en
    Novedades.
  - Si ninguna fuente tiene la portada o la petición falla, se muestra una imagen de relleno
    propia de la app, sin mensaje de error. Algunos ISBN mal catalogados pueden mostrar la
    portada de otro libro: se acepta como limitación conocida.
  - Las portadas solo se piden para lo que está en pantalla y a petición del usuario
    (nunca en segundo plano). Se guardan en una caché de imágenes en el dispositivo, de 20 MB
    como máximo, que la app y el sistema pueden vaciar sin perder favoritos ni tarjetas.
  - Privacidad: cada portada pedida por ISBN envía a CEGAL, y si hace falta a AbeBooks
    (Amazon), la IP del dispositivo y el ISBN, es decir, qué libros mira el usuario.
  - No hay permiso de CEGAL ni de AbeBooks. Por eso la función es solo para uso personal o,
    como mucho, con una persona más, sin publicar la app en ninguna tienda, y se retira o se
    sustituye si un servicio cierra, bloquea o cambia la ruta. Si el alcance pasa a público
    general, hace falta permiso o quitar las portadas.
- Favoritos:
  - Se añade o quita un libro desde su ficha, también cuando la ficha no se puede cargar y
    el libro ya es favorito. Ni la lista de resultados ni la de Favoritos tienen icono de
    favorito.
  - La barra de la pantalla principal tiene Búsqueda, Explorar, un botón redondo que abre la
    tarjeta de socio, Novedades y Favoritos.
  - Los favoritos se muestran en una lista compacta. Cada uno tiene la portada, el título
    sin la mención de autoría (lo que va antes de " /"), y la signatura y la sala en la
    Biblioteca González Garcés. Si tiene varios ejemplares distintos, solo se muestra la
    primera signatura con su sala y cuántos ejemplares más hay. El autor y el año se ven
    en la ficha.
  - La disponibilidad no se comprueba al abrir la pestaña. En los favoritos con un solo
    ejemplar (o varios iguales) hay un botón que consulta solo ese libro, y un icono indica
    si está disponible (verde) o no (rojo). El
    resultado se mantiene hasta cerrar la app. En los favoritos con varios ejemplares
    distintos no hay esa acción: la tarjeta lleva a la ficha, donde se ve la disponibilidad
    de cada ejemplar.
  - Si un libro ya no está en el catálogo, se indica al comprobarlo (favoritos con un solo
    ejemplar) o al abrir su ficha; el favorito no se borra solo.
  - Se pueden reordenar los favoritos: una pulsación larga sobre uno abre el modo "Mover",
    con botones para subirlo, bajarlo o llevarlo al principio o al final. El orden se guarda
    y se mantiene al cerrar la app. Los favoritos nuevos se añaden arriba.
- Tarjeta de socio: se pueden añadir hasta 5 tarjetas de socio de la biblioteca, cada una
  con un nombre, eligiendo una imagen del dispositivo (normalmente una captura de pantalla de
  la tarjeta). Se abren desde un botón circular situado en la barra inferior y
  se cambia de una a otra deslizando. Se puede cambiar el nombre de una tarjeta y borrarla
  (con confirmación). La imagen y el nombre se guardan solo en el dispositivo y no se envían
  a ningún servidor.
- Estados de carga, vacío (sin resultados) y error (sin conexión o fallo del servicio).

Excluido de la v1: historial de búsquedas, caché de búsquedas y fichas (la caché de
portadas sí existe), uso sin conexión (salvo ver los datos guardados de los favoritos y las
tarjetas de socio), selección de biblioteca, selector de campo de búsqueda (título, autor,
ISBN).

## Restricciones
- Funciona en línea. Sin conexión, muestra un error claro y permite reintentar; solo los
  datos guardados de los favoritos y las tarjetas de socio se ven sin conexión.
- La búsqueda se limita a los fondos de la Biblioteca González Garcés y la
  disponibilidad se muestra para esa biblioteca.
- Interfaz solo en castellano. El contenido del catálogo se muestra tal como lo
  devuelve la fuente, salvo el título en la ficha, Favoritos y Novedades, que se acorta, la
  «Autoría» de la ficha, que se reordena, y el nombre del autor en «Obras de…», que se muestra
  como «Nombre Apellido» y sin fechas.
- Al abrir la app, como mucho una vez al día y nunca en segundo plano, se consulta el RSS de
  la lista de novedades. Es la única petición que no pide el usuario.
- App nativa Android (Kotlin, Jetpack Compose). Las decisiones técnicas corresponden
  al architect.

## Fuentes de datos (a validar por el architect)
- Búsqueda por palabras clave: opac-search.pl (idx= vacío, q={query}, branch_group_limit=branch:BC).
- Detalle: opac-detail.pl (biblionumber={id}, viewallitems=1, homebranch=BC: solo los
  ejemplares de la Biblioteca González Garcés).
- Obras de un autor: opac-search.pl (q=an:{número de autor}, branch_group_limit=branch:BC,
  sort_by=pubdate_dsc o pubdate_asc).
- Explorar: opac-search.pl (q=*, limit=branch:BC, limit=index-term-genre.raw:{género},
  sort_by=popularity_dsc, pubdate_dsc o pubdate_asc). El filtro añade limit-yr (año), ta.raw o
  mc-ta.raw (público) y un segundo género (origen). Con «Infantil», excluye con op=not las
  signaturas CE, CA, CM y CU.
- Explorar infantil: la misma búsqueda, sin las signaturas CE, CA, CM y CU, con itype.raw:LP
  (prestables), rtype:a (sin vídeos) y el público (ta.raw a, b y c).
- Novedades de cómic: opac-shelves.pl (op=view, shelfnumber=681, sortfield=dateadded,
  direction=desc) y su RSS (rss=1, op=view, shelfnumber=681).
- Hoy devuelven HTML. Si existen formatos alternativos es una investigación pendiente.

## Criterios de éxito
- Un usuario busca un libro (por título, autor u otros datos) y llega al detalle de un libro en pocos pasos.
- Los fallos de red o de la fuente se comunican sin bloquear la app.

## Riesgos
- La disponibilidad depende del HTML de la fuente; puede ser frágil si cambia la plantilla.
- Las portadas dependen de un servicio externo sin permiso ni garantías (ruta no documentada,
  condiciones de uso que piden consentimiento para reproducir las imágenes). Puede dejar de
  funcionar sin aviso; la app seguiría funcionando con la imagen de relleno.
- Novedades depende de que la biblioteca mantenga la lista 681: si la cambia o la retira, la
  función deja de servir hasta actualizar la app.
- «Solo disponibles» puede encadenar muchas peticiones en listas largas, y el catálogo podría
  bloquear la app.

## Preguntas abiertas (resueltas por el architect)
- Identificador de la Biblioteca González Garcés: `branch:BC`, verificado en la faceta de biblioteca del OPAC (ver docs/architecture/koha-opac.md). Resuelta 2026-12-04.
- Disponibilidad: en la lista solo "disponible / no disponible"; el motivo, en la ficha. Resuelta 2026-12-04.
- Paginación: 20 resultados por página, con scroll infinito. Resuelta 2026-12-04.
- Condiciones de uso y límites de peticiones: la portada del OPAC no enlaza condiciones de uso (no se ha revisado el resto del sitio); peticiones solo a petición del usuario (ADR-001) y política de red de ADR-007. Resuelta 2026-12-05.
