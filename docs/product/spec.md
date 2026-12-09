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
- Estados de carga, vacío (sin resultados) y error (sin conexión o fallo del servicio).

Excluido de la v1: favoritos, historial de búsquedas, caché y uso sin conexión,
selección de biblioteca, selector de campo de búsqueda (título, autor, ISBN).

## Restricciones
- Funciona siempre en línea. Sin conexión, muestra un error claro y permite reintentar.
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
