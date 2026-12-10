# ADR-040: Comprobación de disponibilidad solo en los favoritos de un bloque
- Status: Accepted
- Date: 2026-12-10
- Depends on: ADR-004, ADR-022, ADR-033, ADR-035, ADR-039

## Context
El diseño de Favoritos aprobado el 2026-12-10 (`docs/design/screens/favoritos.md`,
secciones 3 y 14) introduce dos clases de tarjeta. Palabras del usuario: "Recomendadas las
tres, apruebo el diseño". Antes había respondido: "1. Sólo las de varios ejemplares. 2.
Una cualquiera, da igual. 3. No". La petición original era: "Quiero que sólo aparezca una
signatura. Además no tiene sentido el botón de comprobar disponibilidad, ya que no lo
comprueba individualmente para cada signatura."

- **Un bloque** es un grupo de ejemplares con la misma signatura y la misma sala.
- **Tarjeta de un solo bloque** (un ejemplar, varios idénticos agrupados o ninguno): la
  tarjeta B3 actual, con su comprobación de disponibilidad.
- **Tarjeta de varios bloques** (dos o más bloques distintos): el primer bloque, "y {M}
  ejemplares más" y el pie "Ver disponibilidad en la ficha". **Sin comprobación**: sin
  icono de actualizar, sin estados de disponibilidad y sin "Ya no está en el catálogo".
- **Cambio de clase:** cuando cambian los ejemplares guardados, al pasar a varios bloques
  se descarta el resultado de comprobación y se ignora una comprobación en curso; al
  volver a un bloque aparece "Disponibilidad sin comprobar".

Esto contradice dos frases de la decisión de ADR-033 (Accepted):
1. Option D: "Cada elemento tiene una acción 'Comprobar disponibilidad'". Ahora solo la
   tienen los favoritos de un bloque.
2. Subpunto 3a: los resultados "vuelven todos a 'no comprobado' al cerrar la app" y se
   mantienen hasta entonces. Ahora un resultado también se pierde cuando su favorito pasa
   a varios bloques. ADR-035 cita esa regla al describir el ViewModel de Favoritos.

El resto de ADR-033 no cambia: qué se guarda (todos los ejemplares, con signatura y sala),
una petición por pulsación, ninguna petición automática, `NotFound` y la actualización de
signaturas al cargar la ficha y al comprobar. El cambio no añade peticiones: las reduce.

Un hecho verificado en el código añade un caso que el diseño no nombra. La comprobación
también reescribe las signaturas guardadas (`DefaultFavoritesRepository.checkAvailability`,
`contracts.md` 4b; ADR-033: "la petición actualiza las signaturas y salas guardadas"). Así
que una comprobación de una tarjeta de un bloque puede descubrir más ejemplares y convertir
la tarjeta en una de varios bloques. El orden entre el resultado (`CheckFinished`) y la
emisión del `Flow` de Room no está garantizado (`ui-models.md`, 5c.5).

Hay que decidir ahora porque el bloque de tareas de la tarjeta híbrida
(`ui-models.md`, 7.5) depende de cómo se modela y dónde se descarta el resultado.

## Options considered

### Option A - Clase de tarjeta en el modelo de UI, con la comprobación solo dentro de la clase de un bloque (recomendada)
- `FavoriteUIModel` sustituye `shelfMarks` y `check` por `copies: FavoriteCopiesUIModel`,
  una jerarquía sellada con dos casos (ADR-022, modelos propios):
  - `SingleBlock(group, check)`;
  - `MultipleBlocks(first, moreCopies)`, que no tiene `check`.
- La clase y M se calculan en el mapper de `:presentation` (función pura con tests) a
  partir de `FavoriteModel.shelfMarks`. No cambian `:domain`, `:data`, los contratos ni el
  esquema.
- El reducer descarta el resultado al construir la tarjeta de cada emisión: solo se
  conserva el `check` anterior si la tarjeta era y sigue siendo de un bloque.
- `CheckStarted` solo se aplica a una tarjeta de un bloque.
- `CheckFinished` solo se aplica a una tarjeta de un bloque **cuyo `check` es `Checking`**.
  Una comprobación que se quedó en vuelo cuando la tarjeta cambió de clase se ignora,
  también si la tarjeta ya volvió a un bloque (entonces está en `NotChecked`, no en
  `Checking`).
- El ViewModel ignora `CheckAvailability` sobre una tarjeta de varios bloques.
- Pros:
  - el estado imposible "varios bloques con resultado" no se puede representar
    (`ui-models.md`, sección 2; ADR-004);
  - el descarte es puro, en el reducer, y se prueba con secuencias de `Mutation`;
  - no hace falta cancelar corrutinas ni guardar `Job`.
- Contras:
  - cambia la forma de `FavoriteUIModel`, así que hay que adaptar la tarjeta, el
    ViewModel y los tests que construyen el modelo;
  - un caso límite raro: la tarjeta pasa a varios y vuelve a un bloque con la primera
    comprobación todavía en vuelo, y el usuario pulsa otra vez. El primer resultado se
    aplicaría al estado `Checking` de la segunda y la segunda lo sustituiría al llegar.
    Los dos resultados son de una consulta recién hecha a una tarjeta de un bloque, así
    que no engaña.
- Impacto: sustituye en parte ADR-033 (las dos frases del contexto). ADR-035 no cambia
  su decisión (la base de datos sigue siendo la única fuente de verdad). ADR-039 no
  cambia: los modelos siguen saliendo del `UIState` por id.

### Option B - Modelo plano con la clase derivada
- `FavoriteUIModel` conserva `shelfMarks` y `check` y añade campos derivados (por ejemplo
  `moreCopies`). El reducer pone `NotChecked` cuando la tarjeta es de varios bloques y la
  UI no muestra el `check`.
- Pros: menos cambios en los tests y en la tarjeta.
- Contras:
  - el estado imposible se puede representar y depende de una regla del reducer que nada
    obliga a respetar;
  - la UI tendría que decidir la clase por su cuenta o fiarse de un campo redundante.
- Impacto: igual que A en los ADRs.

### Option C - Como A, con un identificador de comprobación en `CheckStarted` y `CheckFinished`
- Cada comprobación lleva un número que el ViewModel incrementa, y el reducer solo aplica
  el resultado si el número coincide con el de la comprobación vigente.
- Pros: cierra también el caso límite de A.
- Contras: más estado y más tests para un caso que no engaña al usuario. Cambia las dos
  `Mutation`.
- Impacto: igual que A.

### Sobre no hacer ADR
El cambio solo afecta a la presentación, pero contradice dos frases de la decisión de un
ADR aceptado. Las reglas del proyecto no permiten editar ADR-033, así que hace falta este
ADR para que la documentación y el código no se contradigan.

## Decision
Se adopta la **Option A**, que era la recomendada. La clase de tarjeta se modela en el
`UIModel` y la comprobación solo existe dentro de la clase de un bloque:
- `FavoriteUIModel.copies` es `SingleBlock(group, check)` o
  `MultipleBlocks(first, moreCopies)`, calculado en el mapper de `:presentation`.
- El reducer conserva el `check` solo si la tarjeta era y sigue siendo de un bloque.
- `CheckStarted` solo se aplica a una tarjeta de un bloque.
- `CheckFinished` solo se aplica a una tarjeta de un bloque en `Checking`.
- El ViewModel ignora `CheckAvailability` sobre una tarjeta de varios bloques.
- No se cancelan comprobaciones en curso.

Incluye el caso de una comprobación que descubre más bloques. La tarjeta termina en
varios bloques sin resultado; según el orden de llegada, puede verse un instante
"Disponible" o "No disponible" antes del cambio.

Motivo: el estado "varios bloques con resultado" no se puede representar, y el descarte
es puro y se prueba con secuencias de `Mutation`. No cambia `:domain`, `:data`, los
contratos, el esquema ni las peticiones.

Aceptado por el usuario el 2026-12-10, palabras transmitidas literalmente por la sesión
principal: "Recomendadas las dos". La misma respuesta fija la rama del bloque:
`feature/favorites-copies`, apilada sobre `feature/favorites-reorder`.

Detalle de implementación: `ui-models.md`, secciones 5c.1 y 5c.4 a 5c.8, y bloque 7.5
(U1 y U2).

## Consequences
- **Sustituye en parte a ADR-033**, solo en dos puntos:
  - la acción "Comprobar disponibilidad" existe solo en los favoritos de un bloque;
  - el resultado se descarta también cuando el favorito pasa a varios bloques.

  La línea de estado de ADR-033 dice "Accepted (comprobación por elemento y subpunto 3a
  sustituidos en parte por ADR-040)". Las reglas de `conventions.md` sobre la
  comprobación están actualizadas.
- **Comportamiento visible que sigue de la regla aprobada** (el diseño solo nombra la
  ficha):
  - si una comprobación descubre más bloques, la tarjeta pasa a varios bloques y el
    resultado no se muestra;
  - según el orden de llegada, puede verse un instante el resultado antes del cambio de
    clase.
- **Sin cambios** en `:domain`, `:data`, `contracts.md` (firmas), el esquema de Room, las
  peticiones, la navegación ni las dependencias.
- **Orden de los ejemplares** (qué bloque es "el primero"):
  - en la app es estable y está verificado: columna `position` y lectura ordenada por
    ella;
  - entre cargas depende del OPAC. Lo da el SQL de Koha 18.11, verificado en el código de
    la comunidad pero no en la instancia, que tiene una plantilla propia.

  El usuario ya dijo que la signatura mostrada da igual ("Una cualquiera, da igual"), así
  que no se añade ninguna regla de orden.
- **Tareas del developer:** bloque nuevo, `ui-models.md` 7.5 (U1 y U2). Afecta a código
  ya implementado en `feature/favorites` y `feature/favorites-reorder`: `FavoritesUIState`,
  `FavoritesUIMapper`, `FavoritesReducer`, `FavoritesViewModel`, `FavoriteCard`,
  `FavoritesScreen` y sus tests.

## Sources
| Fuente | Dato | Fecha de consulta |
|--------|------|-------------------|
| `docs/design/screens/favoritos.md`, secciones 3, 5, 6, 7, 12 y 14 (Approved 2026-12-10) | Dos clases de tarjeta, M, pie, cambio de clase y zonas al reordenar | 2026-12-10 |
| `data/.../local/FavoriteEntities.kt`, `FavoriteConversions.kt` y `FavoritesDao.kt` (repositorio, rama `feature/favorites-reorder`) | `favorite_shelf_marks` con clave (`biblionumber`, `position`); `position` = índice en `BookDetailModel.copies`; lectura con `sortedBy { it.position }`; `replaceShelfMarksIfFavorite` borra e inserta la lista entera | 2026-12-10 |
| `data/.../remote/BookDetailParser.kt` (repositorio) | Ejemplares en el orden del documento (`table#holdingst tr[typeof=Offer]`); filtro por biblioteca de origen | 2026-12-10 |
| https://git.koha-community.org/Koha-community/Koha/raw/branch/18.11.x/C4/Items.pm | `GetItemsInfo`: `ORDER BY home.branchname, items.enumchron, LPAD( items.copynumber, 8, '0' ), items.dateaccessioned DESC`; sin más orden para monografías | 2026-12-10 |
| https://git.koha-community.org/Koha-community/Koha/raw/branch/18.11.x/opac/opac-detail.pl | `@all_items = GetItemsInfo($biblionumber)`; no reordena salvo `HighlightOwnItemsOnOPAC` (agrupa los de la biblioteca del usuario identificado, conservando el orden relativo) | 2026-12-10 |
| `presentation/.../favorites/FavoritesReducer.kt` y `FavoritesViewModel.kt` (repositorio) | Hoy `CheckFinished` se aplica a cualquier tarjeta presente; el `check` se conserva por id en cada emisión | 2026-12-10 |
