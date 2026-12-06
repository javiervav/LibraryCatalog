# Especificación del producto

## Propósito
App Android nativa para consultar el catálogo de la Rede de Bibliotecas de Galicia
(Koha OPAC): buscar un libro y ver su ficha y su disponibilidad.

## Usuarios objetivo
Uso personal y de un grupo reducido. Si el alcance pasa a público general, revisar:
biblioteca, idioma, accesibilidad, condiciones de uso del servicio y mantenimiento.

## Alcance de la v1
Incluido:
- Búsqueda por título.
- Lista de resultados: título, autor, año y disponibilidad en la Biblioteca González Garcés.
- Detalle: título, autor, año, editorial, ISBN, resumen y disponibilidad en la
  Biblioteca González Garcés.
- Estados de carga, vacío (sin resultados) y error (sin conexión o fallo del servicio).

Excluido de la v1: favoritos, historial de búsquedas, caché y uso sin conexión,
selección de biblioteca, búsqueda por autor, ISBN u otros campos.

## Restricciones
- Funciona siempre en línea. Sin conexión, muestra un error claro y permite reintentar.
- La búsqueda se limita a los fondos de la Biblioteca González Garcés y la
  disponibilidad se muestra para esa biblioteca.
- Interfaz solo en castellano. El contenido del catálogo se muestra tal como lo
  devuelve la fuente.
- App nativa Android (Kotlin, Jetpack Compose). Las decisiones técnicas corresponden
  al architect.

## Fuentes de datos (a validar por el architect)
- Búsqueda por título: opac-search.pl (idx=ti, q={query}, branch_group_limit=branch:BC).
- Detalle: opac-detail.pl (biblionumber={id}).
- Hoy devuelven HTML. Si existen formatos alternativos es una investigación pendiente.

## Criterios de éxito
- Un usuario busca un título y llega al detalle de un libro en pocos pasos.
- Los fallos de red o de la fuente se comunican sin bloquear la app.

## Riesgos
- La disponibilidad depende del HTML de la fuente; puede ser frágil si cambia la plantilla.

## Preguntas abiertas (a investigar por el architect)
- Qué identificador usa el catálogo para la Biblioteca González Garcés (¿es branch:BC?).
- Dónde aparece la disponibilidad: ¿en la lista de resultados, en el detalle o en ambos?
- Paginación de resultados.
- Condiciones de uso del servicio y límites razonables de peticiones.
