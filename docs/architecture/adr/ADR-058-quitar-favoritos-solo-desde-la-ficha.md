# ADR-058: Quitar un favorito solo desde la ficha
- Status: Accepted
- Date: 2026-12-28
- Depends on: ADR-033, ADR-035, ADR-056

## Context
La decisión de ADR-033 (Accepted) dice: "**Quitar:** desde la ficha y desde la pestaña Favoritos. Sin
petición." El diseño de la lista compacta, Approved el 2026-12-28 ("1. A 2. Apruebo."), quita esa
acción de la pestaña. Palabras del usuario: "mejor quitar el corazón y que para eliminar un favorito
haya que ir al detalle, no es una acción que realice a menudo".

ADR-033 no se puede editar. Sin un ADR nuevo, el código y la decisión se contradirían.

Hechos comprobados en el código:
- `FavoritesUIEvent.Remove` y `RemoveFavoriteUseCase` solo se usan en Favoritos para esto; la ficha
  usa su propio evento y el mismo caso de uso.
- La ficha permite quitar con el contenido cargado y con "Ya no está en el catálogo". Con error de
  red o de servicio, lo añade el paso T2 (opción A del usuario), que no contradice ADR-033 y no
  depende de este ADR.

## Options considered
### Option A - Quitar solo desde la ficha (recomendada)
Se elimina de Favoritos el corazón, el evento `Remove`, el uso de `RemoveFavoriteUseCase` y el código
de foco y anuncio posterior a quitar.
- Pros: es el diseño aprobado; más sitio para el título, la signatura y la sala; nada se quita por
  error al recorrer la lista; menos código.
- Cons: quitar cuesta dos toques más y abre la ficha, que hace una petición. Mientras la ficha
  carga no se puede quitar: hay que esperar a la respuesta o al error.
- Impact: sustituye en parte a ADR-033 (solo "y desde la pestaña Favoritos"). `:domain`, `:data` y
  `contracts.md` no cambian.

### Option B - Mantener ADR-033
La fila compacta conserva el corazón.
- Pros: quitar sigue siendo un toque.
- Cons: contradice el diseño aprobado y quita unos 48 dp de ancho al texto.
- Impact: el designer tendría que rehacer la fila.

## Decision
**Opción A:** un favorito se quita solo desde la ficha. Motivo: es el diseño aprobado, deja sitio a la
signatura y la sala, y quitar es poco frecuente.

Aceptado el 2026-12-28. La sesión principal preguntó "¿Quitar el corazón de la lista? (ADR-058)...
Recomiendo sí" y después "¿Hago los dos, quitar el corazón (T5) y reducir la portada a 48 × 64 dp
(T6)?". Respuesta, transmitida literalmente por la sesión principal: "sí, quita el corazón y reduce
la portada".

## Consequences
- ADR-033 pasa a decir en su línea de estado que "quitar desde la pestaña Favoritos" queda
  sustituido por este ADR.
- El paso T5 (`ui-models.md`, 7.13) queda listo tras T4.
- El usuario actualiza `docs/product/spec.md`, línea 38: "También se quita desde la pestaña
  Favoritos".

## Sources
Consultadas el 2026-12-28, todas del repositorio: ADR-033 (Decision);
`docs/design/screens/favoritos-cuadricula.md`, secciones 1 y 4; `docs/design/screens/ficha.md`,
estados 5, 6 y 9; `FavoritesViewModel.kt`, `FavoritesScreen.kt`, `DetailViewModel.kt`;
`docs/product/spec.md`. Sin librerías ni versiones externas.
