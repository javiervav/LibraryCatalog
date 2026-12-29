# ADR-065: Portadas en cajas 2:3 con el marco ajustado a la imagen
- Status: Accepted
- Date: 2026-12-29
- Depends on: ADR-048, ADR-055, ADR-059, ADR-064

## Context
Con cajas 3:4 y el borde fijo en la caja, una portada 2:3 dejaba franjas a los lados, dentro del borde.
El usuario pidió ajustar el borde a la portada. El cambio está en el código de la rama
`feature/cover-border-fit`, sin commit, y el usuario lo ha probado: "Las portadas quedaron perfectas".
Esa frase aprueba el resultado visual; la aceptación de este ADR está en "Decision".

Dos ADR Accepted fijan lo contrario:

| ADR | Qué fija | Qué hace el código nuevo |
|-----|----------|--------------------------|
| ADR-059, "Decision" | `CoverSize.FAVORITE` de **48 × 64 dp** (3:4) | 43 × 64 dp (aprox. 2:3) |
| ADR-064, opción A | Caja de Novedades de **proporción 3:4**, ancho de columna y tope de 160 dp | 2:3, con el mismo ancho y el mismo tope |
| ADR-064, opción A | La etiqueta "Nuevo" la dibuja **la celda**, no el componente de portada | La celda la aporta y `CoverImage` la coloca en la esquina de la imagen |

Las cajas de la lista (72 × 96 dp) y de la ficha (90 × 120 dp) no las fija ningún ADR: vienen del diseño
y de `ui-models.md`, 5f.1.

## Options considered
### Option A - Cajas 2:3 y marco ajustado a la imagen (recomendada)
1. **Cajas:** lista 64 × 96 dp, Favoritos 43 × 64 dp, ficha 80 × 120 dp y Novedades 2:3 con el ancho de
   la columna, máximo 160 dp. Las alturas fijas no cambian.
2. **Marco:** fondo, borde de 1 dp y esquina de 4 dp siguen a la imagen pintada, no a la caja. La imagen
   va entera; alineada al inicio en la ficha y centrada en el resto. El relleno y el esqueleto ocupan la
   caja entera.
3. **Etiqueta "Nuevo":** a 4 dp de la esquina superior de inicio de la imagen, o de la caja si no hay
   imagen. `CoverImage` recibe un hueco opcional, `topStartLabel`, que solo usa Novedades.

- Pros: sin franjas dentro del borde; es lo que el usuario ha probado; el texto gana 8 dp de ancho en la
  lista, 5 dp en Favoritos y 10 dp en la ficha; el hueco no cambia mientras carga la imagen.
- Cons: una portada 3:4 se ve algo menor: en la lista, unos 62 × 83 dp de imagen en lugar de 70 × 93 dp
  (cálculo a mano). En la lista, los marcos de portadas de distinta proporción no miden igual. Las celdas
  de Novedades son más altas: 104 × 156 dp en lugar de 104 × 139 dp en una pantalla de 360 dp.
  `CoverImage` puede dibujar algo encima, así que la restricción pasa a ser una regla de revisión.
- Impact: sustituye en parte a ADR-059 (la medida) y a ADR-064 (la proporción y quién coloca la etiqueta).

### Option B - Cajas 3:4 con el marco ajustado
- Pros: ADR-059 y la proporción de ADR-064 no cambian; las portadas 3:4 se ven más grandes.
- Cons: las portadas 2:3 dejan más hueco alrededor del marco. Habría que rehacer lo ya probado.
- Impact: sustituiría en parte solo a ADR-064 (quién coloca la etiqueta).

### Option C - Volver a la caja 3:4 con borde fijo
- Pros: ningún ADR cambia.
- Cons: vuelven las franjas que el usuario pidió quitar.
- Impact: se descarta el cambio de la rama.

## Recomendación del architect
**Opción A.** Es la que el usuario ha probado. Incertidumbre: la proporción de las portadas reales varía
(entre 2:3 y 3:4 según `portadas.md`), y no se ha medido cuál es la más frecuente.

## Decision
**Opción A**, con sus tres puntos: cajas 2:3, marco ajustado a la imagen y etiqueta "Nuevo" colocada por
`CoverImage`. Motivo: quita las franjas dentro del borde y es lo que el usuario ha probado.

Aceptado el 2026-12-29. La sesión principal preguntó "¿Aceptas ADR-065?". Respuesta, transmitida
literalmente por la sesión principal: "acepto ADR-065".

## Consequences
- ADR-059 y ADR-064 quedan sustituidos **en parte**; solo cambia su línea de estado. Sigue vigente de
  ADR-059 que Favoritos tiene un tamaño propio, y de ADR-064 el ancho de columna, el tope de 160 dp, las
  peticiones y que la etiqueta es la única excepción, solo en Novedades.
- ADR-048, punto 9, no cambia: la imagen sigue entera y la marca de agua, sin tapar.
- ADR-055 no cambia: en la ficha, toda la caja sigue siendo el botón "Ampliar portada", también la parte
  sin imagen. El tope de 360 × 480 dp se mantiene.
- No hay peticiones, dependencias ni entradas de caché nuevas.
- Pasan a vigentes `ui-models.md`, 5f.6, y las filas de `conventions.md` que indica su nota de ADR-065.

## Sources
Consultadas el 2026-12-29, todas del repositorio; sin datos externos nuevos.

| Fuente | Dato |
|--------|------|
| `CoverDefaults.kt`, `CoverImage.kt`, `ComicNewsGrid.kt` (rama `feature/cover-border-fit`, sin commit) | Medidas, marco y etiqueta |
| ADR-048 (punto 9), ADR-055, ADR-059, ADR-064 | Reglas vigentes |
| [portadas.md](../../design/screens/portadas.md) | Proporción habitual de las portadas |
