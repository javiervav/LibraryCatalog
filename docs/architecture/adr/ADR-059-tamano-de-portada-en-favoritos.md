# ADR-059: Tamaño propio de la portada en Favoritos (48 × 64 dp)
- Status: Accepted (medida de 48 × 64 dp sustituida por ADR-065: 43 × 64 dp)
- Date: 2026-12-28
- Depends on: ADR-047, ADR-048, ADR-054

## Context
ADR-054 (Accepted), punto 7, dice: "**Caja:** la de la lista (`CoverImage` con `CoverSize.LIST`), sin
tamaños nuevos", es decir, 72 × 96 dp. La lista compacta, Approved el 2026-12-28 ("1. A
2. Apruebo."), usa una caja de 48 × 64 dp en Favoritos. ADR-054 no se puede editar.

Hechos ya verificados en ADR-054 y ADR-055 (código de Coil 3.6.3; no se han vuelto a consultar):
- la clave de la caché en memoria no incluye el tamaño;
- la portada se carga a su tamaño original, así que una caja menor usa la misma imagen.

Por tanto, el cambio no añade peticiones, ni decodificaciones, ni entradas de caché.

## Options considered
### Option A - Tercer tamaño, `CoverSize.FAVORITE`, de 48 × 64 dp (recomendada)
Las medidas van en `CoverDefaults`, como las demás.
- Pros: es el diseño aprobado; filas de unos 80 dp y unas 7 obras a la vista (cálculo del designer).
- Cons: un tamaño más que mantener. La marca de agua no se lee a ese tamaño. La imagen sigue entera y
  sin nada encima, como pide ADR-048, y se lee al abrir la ficha o ampliar la portada.
- Impact: sustituye en parte a ADR-054, punto 7 (solo la caja). El resto del punto no cambia.

### Option B - Mantener 72 × 96 dp
- Pros: nada que cambiar en ADR-054.
- Cons: la fila mide al menos 112 dp y caben unas 5 obras (616 / 116, cálculo a mano), no 7. Es
  menos texto por fila y no es el diseño aprobado.
- Impact: el designer tendría que ajustar la fila.

## Decision
**Opción A:** `CoverSize.FAVORITE`, de 48 × 64 dp, con sus medidas en `CoverDefaults`. Motivo: es el
diseño aprobado, caben más obras y no añade peticiones.

Aceptado el 2026-12-28. La sesión principal preguntó "¿Portada pequeña, de 48 × 64 dp? (ADR-059)...
Recomiendo sí... A ese tamaño no se lee la marca de agua" y después "¿Hago los dos, quitar el corazón
(T5) y reducir la portada a 48 × 64 dp (T6)?". Respuesta, transmitida literalmente por la sesión
principal: "sí, quita el corazón y reduce la portada".

## Consequences
- ADR-054 pasa a decir en su línea de estado que la caja del punto 7 queda sustituida por este ADR.
- El paso T6 (`ui-models.md`, 7.13) queda listo tras T5.
- Por comprobar en el dispositivo: si las portadas se ven bien tan reducidas.

## Sources
Consultadas el 2026-12-28, todas del repositorio: ADR-054 (punto 7 y hechos 1 y 2), ADR-055,
ADR-048 (punto 9), `docs/design/screens/favoritos-cuadricula.md` (secciones 2 y 4, Minor 6),
`docs/design/visual-criteria.md` (sección 4), `CoverDefaults.kt` y `CoverImage.kt`. Coil 3.6.3:
verificado en ADR-054 y ADR-055 (2026-12-22 y 2026-12-23).
