# ADR-075: De dónde salen las temáticas de la ficha
- Status: Accepted
- Date: 2026-12-30
- Depends on: ADR-001, ADR-022, ADR-071, ADR-072, ADR-074

## Context
El diseño [ficha-tematicas.md](../../design/screens/ficha-tematicas.md) (Approved) muestra en la ficha de un cómic sus
temáticas, solo entre las 14 de Explorar. Tocar una abre su lista. El usuario aprobó la regla: "una obra mostraría las
mismas temáticas en cuyas listas aparece".

La página de la ficha, que la app ya descarga, trae las materias de la obra. Mezcla nombres en castellano y en gallego,
a veces repetidos. Las listas de Explorar se piden por un solo nombre en castellano por temática (ADR-071). Hay que
decidir qué materias cuentan como una temática.

Comprobado en páginas guardadas:

| Obra | Materias en la página | Temáticas con la opción A |
|------|-----------------------|---------------------------|
| "El abismo del olvido" (2118251) | Cómic histórico; Banda deseñada histórica; Banda deseñada social e política; Cómic social y político; Cómic español e hispanoamericano; Banda deseñada española e hispanoamericana | Histórico; Social y político |
| Cómic de Jeph Loeb y Tim Sale (1567555) | Banda deseñada de superheroes; Cómic americano (dos veces); Cómic de superhéroes | Superhéroes |
| Novela de Salman Rushdie (1803751) | Novela de aventuras (dos veces); Novela fantástica (dos veces) | Ninguna |

En la primera, las materias son las mismas en la página filtrada por la biblioteca (ADR-074) y en la que simula una obra
sin ejemplares allí. El filtro de géneros guardado contiene, además de los 14 nombres, variantes como "Cómic de
superheroes" (sin tilde), "Cómic de fantasía" o "Cómic da vida cotiá".

## Options considered
### Option A - Solo el nombre exacto con el que se pide la lista (recomendada)
Una materia cuenta si es idéntica al nombre de género de ADR-071: "Cómic histórico" sí; "Banda deseñada histórica" y
"Novela histórica" no.
- Pros: cumple la regla aprobada; los nombres ya están en la app, una sola vez; las novelas quedan fuera, porque
  todos empiezan por "Cómic"; sin peticiones.
- Cons: un cómic etiquetado solo en gallego o con otra grafía no muestra esa temática. Tampoco sale en su lista.
- Impact: el modelo público de la ficha gana un campo.

### Option B - Aceptar también los nombres en gallego y las otras grafías
- Pros: algún cómic más mostraría su temática.
- Cons: rompe la regla: se vería la temática de una obra que falta en la lista que abre. Hay que mantener una tabla de
  variantes a mano.

### Option C - Por el código de la materia
- Pros: no depende de cómo esté escrito el nombre.
- Cons: solo se conocen los códigos de 5 temáticas, y las listas se piden por nombre, así que podrían no coincidir.

## Recomendación del architect
**Opción A.** Incertidumbre baja:
- Se supone que las materias de la ficha y el filtro de géneros de las listas salen de los mismos datos. Se ha visto que
  los nombres coinciden, no que coincidan siempre. Un libro *sobre* cómics podría llevar uno de los 14 nombres como tema
  y mostrar la temática. Se comprueba en el móvil (`ui-models.md`, 7.20).
- No se sabe cuántos cómics llevan solo nombres en gallego.

Detalle de la opción A:
1. **Comparación** del texto completo de cada materia, sin espacios en los extremos, con tildes y mayúsculas. Sin
   repetidas.
2. **Sin peticiones** para mostrarlas. La lista se pide al tocar una, como desde Explorar (ADR-071).
3. **Siempre que existan**, también en obras sin ejemplares en la González Garcés. Palabras del usuario, transmitidas por
   la sesión principal: "sí, muéstralas igual". La obra no estará en la lista que abre: es la única excepción aceptada.
4. **Favoritos** no las guarda ni las muestra. La base de datos no cambia.

## Decision
**Opción A**, con el detalle de la sección anterior: la ficha muestra las mismas temáticas en cuyas listas aparece la obra.

Pregunta de la sesión principal, tras explicar la recomendación, la contrapartida y la alternativa: "¿Aceptas ADR-075:
mostrar en la ficha solo las temáticas que coinciden exactamente con las de Explorar?". Respuesta literal del usuario,
transmitida por la sesión principal el 2026-12-30: "acepto ADR-075".

## Consequences
Con la opción A:
- Amplía un contrato público: `BookDetailModel.themes` (`contracts.md`, 3h y 4h).
- Si el catálogo renombra un género, desaparecen a la vez su lista y su temática en la ficha, sin error. Se corrige
  actualizando la app, en un solo sitio.
- La lista de una temática se abre desde la ficha en cualquier pestaña (`navigation.md`, 6f), con la clave que ya existe.
- ADR-071, ADR-072 y ADR-074 no cambian.
- El usuario actualiza `spec.md`: la ficha muestra las temáticas.
- Sin dependencias, versiones ni permisos nuevos. Pasos G1 a G3 de `ui-models.md`, 7.20.

## Sources
| Fuente | Dato | Fecha |
|--------|------|-------|
| `AbismoDelOlvidoBC.html` y `AbismoDelOlvidoVacio.html`, guardadas por el usuario (carpeta Descargas) | Materias de 2118251, en `span.results_summary.subjects`; "Cómic histórico" y "Cómic social y político" en las dos | 2026-12-30 |
| `detail-9788415628071.html` y `detail-1803751.html` (repositorio) | Materias del cómic y de la novela | 2026-12-30 |
| `genre-facet.html` (repositorio) | Los 14 nombres y las variantes | 2026-12-30 |
| `ComicGenres.kt`, `BookDetailParser.kt`, `DefaultCatalogRepository.kt` y `DefaultFavoritesRepository.kt` (repositorio) | Nombres en uso; la ficha y la comprobación de Favoritos leen la misma página y el mismo modelo | 2026-12-30 |

No se consultó la web del catálogo, por indicación del encargo. No hay librerías ni versiones que verificar.
