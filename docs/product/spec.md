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
- Lista de resultados: título, autor, año y disponibilidad en la Biblioteca González
  Garcés. Número total de resultados cuando el catálogo lo proporcione.
- Detalle: título, autor, año, editorial, ISBN, resumen y disponibilidad en la
  Biblioteca González Garcés. Para cada ejemplar de esa biblioteca: estado (disponible,
  prestado hasta una fecha u otro motivo), signatura y sala.
- Favoritos:
  - Se añade o quita un libro desde su ficha. También se quita desde la pestaña Favoritos.
    En la lista de resultados no hay icono de favorito.
  - La pantalla principal alterna entre Búsqueda y Favoritos; el botón central de la barra
    abre la tarjeta de socio.
  - Cada favorito muestra el título y la signatura y la sala de sus ejemplares en la
    Biblioteca González Garcés. Si tiene varios ejemplares distintos, solo se muestra la
    primera signatura con su sala y cuántos ejemplares más hay. El autor y el año se ven
    en la ficha.
  - La disponibilidad no se comprueba al abrir la pestaña. En los favoritos con un solo
    ejemplar (o varios iguales) empieza en "no comprobado" y tiene una acción "Comprobar
    disponibilidad" que consulta solo ese libro y muestra si está disponible o no. El
    resultado se mantiene hasta cerrar la app. En los favoritos con varios ejemplares
    distintos no hay esa acción: la tarjeta lleva a la ficha, donde se ve la disponibilidad
    de cada ejemplar.
  - Si un libro ya no está en el catálogo, se indica al comprobarlo (favoritos con un solo
    ejemplar) o al abrir su ficha; el favorito no se borra solo.
  - Se pueden reordenar los favoritos: con una pulsación larga sobre uno y arrastrándolo
    arriba o abajo. El orden se guarda y se mantiene al cerrar la app. Los favoritos
    nuevos se añaden arriba. No hay acción de deshacer el reordenado.
- Tarjeta de socio: se pueden añadir hasta 5 tarjetas de socio de la biblioteca, cada una
  con un nombre, eligiendo una imagen del dispositivo (normalmente una captura de pantalla de
  la tarjeta). Se abren desde un botón circular situado en el centro de la barra inferior y
  se cambia de una a otra deslizando. Se puede cambiar el nombre de una tarjeta y borrarla
  (con confirmación). La imagen y el nombre se guardan solo en el dispositivo y no se envían
  a ningún servidor.
- Estados de carga, vacío (sin resultados) y error (sin conexión o fallo del servicio).

Excluido de la v1: historial de búsquedas, caché de búsquedas y fichas, uso sin conexión
(salvo ver los datos guardados de los favoritos y las tarjetas de socio), selección de biblioteca, selector de
campo de búsqueda (título, autor, ISBN).

## Restricciones
- Funciona en línea. Sin conexión, muestra un error claro y permite reintentar; solo los
  datos guardados de los favoritos y las tarjetas de socio se ven sin conexión.
- La búsqueda se limita a los fondos de la Biblioteca González Garcés y la
  disponibilidad se muestra para esa biblioteca.
- Interfaz solo en castellano. El contenido del catálogo se muestra tal como lo
  devuelve la fuente.
- App nativa Android (Kotlin, Jetpack Compose). Las decisiones técnicas corresponden
  al architect.

## Fuentes de datos (a validar por el architect)
- Búsqueda por palabras clave: opac-search.pl (idx= vacío, q={query}, branch_group_limit=branch:BC).
- Detalle: opac-detail.pl (biblionumber={id}).
- Hoy devuelven HTML. Si existen formatos alternativos es una investigación pendiente.

## Criterios de éxito
- Un usuario busca un libro (por título, autor u otros datos) y llega al detalle de un libro en pocos pasos.
- Los fallos de red o de la fuente se comunican sin bloquear la app.

## Riesgos
- La disponibilidad depende del HTML de la fuente; puede ser frágil si cambia la plantilla.

## Preguntas abiertas (resueltas por el architect)
- Identificador de la Biblioteca González Garcés: `branch:BC`, verificado en la faceta de biblioteca del OPAC (ver docs/architecture/koha-opac.md). Resuelta 2026-12-04.
- Disponibilidad: en la lista solo "disponible / no disponible"; el motivo, en la ficha. Resuelta 2026-12-04.
- Paginación: 20 resultados por página, con scroll infinito. Resuelta 2026-12-04.
- Condiciones de uso y límites de peticiones: la portada del OPAC no enlaza condiciones de uso (no se ha revisado el resto del sitio); peticiones solo a petición del usuario (ADR-001) y política de red de ADR-007. Resuelta 2026-12-05.
