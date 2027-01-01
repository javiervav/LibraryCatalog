# ADR-078: Origen, año y público los filtra el catálogo
- Status: Accepted (fila "Público: Infantil" sustituida por ADR-081: los mismos límites, sin la Comicteca)
- Date: 2027-01-01
- Depends on: ADR-001, ADR-007, ADR-014, ADR-071, ADR-072

## Context
El diseño [filtro-tematicas.md](../../design/screens/filtro-tematicas.md) (Approved) acota la lista de una temática por
origen, año, público y "Solo disponibles"; las infantiles, por edad, año y "Solo disponibles". Aquí se decide quién aplica
los tres primeros y con qué consulta. La disponibilidad va en [ADR-079](ADR-079-solo-disponibles-en-la-app.md).

ADR-071 (Accepted) fija **un** límite de género por consulta, porque varios se combinan con "y". Para el origen eso es
justo lo que se busca.

Comprobado en páginas guardadas por el usuario:

| Consulta | Resultado |
|----------|-----------|
| "Cómic histórico" + "Cómic europeo" + `ta.raw:e` + `limit-yr=2022-2026`, por popularidad | 38 obras y dos páginas; el enlace a la segunda conserva todos los límites |
| "Cómic manga" con `mc-ta.raw:` b, c y d | 16 |
| "Cómic europeo" con `mc-ta.raw:` b y c | 91 |

"Cómic americano" y "Cómic manga" existen como géneros. No están probados como segundo género, ni un año solo.

## Options considered
### Option A - El catálogo, con límites en la consulta (recomendada)
- Pros: número, orden y páginas correctos desde la primera; una petición por aplicar o quitar; combinación completa ya
  probada.
- Cons: depende de cómo esté catalogada cada obra; las que no llevan origen o público solo salen con "Todos".
- Impact: amplía ADR-071 con un segundo género y cambia la firma de `getComicsByTheme`.

### Option B - La app, sobre lo cargado
- Pros: sin consultas nuevas.
- Cons: la lista no trae público ni origen; obligaría a descargar listas enteras.

## Recomendación del architect
**Opción A.** Incertidumbre baja.

| Filtro | Límite añadido |
|--------|----------------|
| Origen | Segundo `index-term-genre.raw:` con "Cómic europeo", "Cómic americano" o "Cómic manga" |
| Año | `limit-yr={desde}-{hasta}`, siempre con los dos extremos: si falta uno, 1900 o el año en curso |
| Público: Adulto | `mc-ta.raw:e` y `mc-ta.raw:a` |
| Público: Adolescente | `ta.raw:d` |
| Público: Infantil | `mc-ta.raw:b` y `mc-ta.raw:c` |
| Edad (listas infantiles) | `ta.raw:` a, b o c, en lugar de las de ADR-076 |

1. Un solo año se pide como `2019-2019`.
2. El dominio habla de origen, público, edad y años. Los códigos de Koha no salen de `:data`.
3. Cada petición lleva todos los filtros y el orden. Cambiar uno cancela la carga en curso y pide la página 0, como al cambiar
   el orden (ADR-069).
4. Los filtros viven en el `UIState`: no se guardan ni van en la clave de navegación.
5. Solo puede haber un segundo género, y solo para el origen.

## Decision
**Opción A**, con el detalle de la sección anterior. Aceptada por el usuario el 2027-01-01. Palabras literales, transmitidas por
la sesión principal: "acepto ADR-078, ADR-079 y ADR-080".

Con la aceptación, el usuario dio el resultado de las pruebas que faltaban: "Cómic de superhéroes" con "Cómic americano", 274 obras;
"Cómic de terror" con "Cómic manga", 5; un año solo (`2019-2019`), correcto.

## Consequences
Con la opción A:
- Sustituye en parte a ADR-071, solo en "un `limit` de género". El resto sigue igual.
- "Desde 2015" no incluye obras fechadas después del año en curso.
- El año por el que filtra la web puede no ser el que muestra la tarjeta (la misma duda que en ADR-069).
- Sin dependencias ni permisos nuevos. `contracts.md`, 3i y 4i; `ui-models.md`, 5m.

## Sources
| Fuente | Dato | Fecha |
|--------|------|-------|
| `FiltroCombinado.html`, guardada por el usuario | Combinación completa, 38 obras y enlaces de paginación | 2027-01-01 |
| `Prueba1.html`, `Prueba4.html`, `Juvenil.html`, `AudienciaAdulto.html`, ídem | Público con género | 2027-01-01 |
| `Generos.html`, ídem | Los nombres de origen | 2027-01-01 |
| Pruebas del usuario, comunicadas por la sesión principal | `limit-yr=2022-2026` y significado de los códigos de público | 2027-01-01 |
