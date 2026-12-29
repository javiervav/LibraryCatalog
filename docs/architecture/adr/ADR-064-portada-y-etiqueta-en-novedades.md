# ADR-064: Portada de Novedades: ancho de columna y etiqueta "Nuevo" encima
- Status: Accepted (proporción 3:4 y "la etiqueta la dibuja la celda" sustituidas por ADR-065: 2:3, y la coloca `CoverImage`)
- Date: 2026-12-29
- Depends on: ADR-047, ADR-048, ADR-059, ADR-060

## Context
El diseño Approved (marca M2) pone la palabra "Nuevo" **sobre** la portada, arriba a la izquierda, en
una cuadrícula de 3 columnas con cajas de 104 × 139 dp en una pantalla de 360 dp.

- ADR-048 (Accepted), punto 9, prohíbe recortar o tapar la **marca de agua**. La regla que derivamos de
  él en `conventions.md` es más amplia: "nada se dibuja encima".
- Hoy la caja de portada solo admite tres tamaños fijos (lista, favorito y ficha).
- ADR-048, punto 4, limita las peticiones a las filas en pantalla de búsqueda y ficha (y Favoritos,
  ADR-054). Novedades sería una pantalla más.

La marca de agua de CEGAL está abajo a la derecha según el diseño; la etiqueta no la toca.

## Options considered
### Option A - Caja que ocupa la columna y etiqueta dibujada por la celda (recomendada)
Un tamaño nuevo de proporción 3:4 que llena el ancho de su columna. La etiqueta la dibuja la celda de
Novedades por encima, no el componente de portada.
- Pros: es el diseño aprobado; `CoverImage` sigue sin dibujar nada sobre la imagen y ninguna otra
  pantalla puede hacerlo por accidente; se adapta a anchos distintos de 360 dp.
- Cons: en pantallas muy anchas las portadas crecen y se ven borrosas (la imagen de CEGAL mide
  270 × 360 px). Se limita con un ancho máximo de 160 dp por caja.
- Impact: amplía ADR-048, puntos 4 y 9, solo para Novedades.

### Option B - Caja fija de 104 × 139 dp
- Pros: igual que los demás tamaños.
- Cons: deja huecos desiguales en móviles de más de 360 dp de ancho.

### Option C - Etiqueta fuera de la imagen (M1)
- Pros: no hace falta excepción.
- Cons: el usuario eligió M2.

## Recomendación del architect
**Opción A.** El diseño da la medida para 360 dp y no dice qué pasa en otros anchos: llenar la columna y
el tope de 160 dp son la propuesta, a confirmar por el designer (Minor).

## Decision
**Opción A.** Palabras del usuario, transmitidas literalmente por la sesión principal: "Apruebo todo."
(respuesta a "¿El resto del diseño técnico? (ADR-062 a 064)", 2026-12-29).

## Consequences
- Excepción única: solo la etiqueta "Nuevo", solo en Novedades y solo arriba a la izquierda. La marca de
  agua sigue sin poder taparse.
- Novedades pide portadas con las mismas fuentes, cachés y reglas que la lista: solo celdas en pantalla.
  La misma obra vista en la búsqueda no se vuelve a pedir si sigue en caché.
- **Privacidad:** al abrir Novedades, CEGAL (y AbeBooks si hace falta) reciben la IP y los ISBN de las
  celdas visibles, unas 9 al entrar.
- Al aceptar: línea de estado de ADR-048 y reglas de "Portadas" en `conventions.md`. Paso N8
  (`ui-models.md`, 7.14).
- La spec dice "sin recortarla ni taparla": la cambia el usuario.

## Sources
| Fuente | Dato | Fecha |
|--------|------|-------|
| ADR-048 (puntos 4 y 9), ADR-054 y ADR-059 | Reglas vigentes y precedente de tamaño propio | 2026-12-29 |
| `CoverImage.kt`, `CoverDefaults.kt` | Tres tamaños fijos | 2026-12-29 |
| [novedades-comic.md](../../design/screens/novedades-comic.md), secciones 3 y 4 | Medidas y posición de la etiqueta | 2026-12-29 |
