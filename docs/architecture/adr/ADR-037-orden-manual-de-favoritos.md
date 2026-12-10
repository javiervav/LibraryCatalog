# ADR-037: Orden manual de favoritos: persistencia y contrato
- Status: Accepted
- Date: 2026-12-10
- Depends on: ADR-003, ADR-011, ADR-033, ADR-034, ADR-035

## Context
El usuario pide reordenar los favoritos con una pulsación larga y arrastrando. Palabras
literales: "Quiero otra funcionalidad sobre los favoritos, que se puedan reordenar.
Quiero decir, que pueda hacer long click sobre un elemento y deslizarlo arriba o abajo" y
"Quiero que si reordeno algo, ese reordenado se mantenga aunque cierre la app". El diseño
está aprobado ([favoritos.md](../../design/screens/favoritos.md), sección 12, Approved
2026-12-10: "Apruebo el diseño de reordenar, pásaselo al designer"). Lo que fija para los
datos (12.4):
- el orden manual se guarda y se mantiene al cerrar la app;
- un favorito nuevo entra **arriba** y el resto conserva su orden; uno que se quita y se
  vuelve a añadir entra arriba;
- sin "Restablecer orden"; reordenar no hace peticiones de red.

Hay que decidir ahora cómo se guarda el orden y qué operación nueva expone
`FavoritesRepository` (contrato público de `:domain`), porque los pasos de datos y de
estado del bloque dependen de ello.

Código actual (rama `feature/favorites`, sin fusionar en `main`; leído el 2026-12-10):
- `FavoriteEntity` tiene `addedOrder: Long`, con el KDoc "grows on insert and never
  changes afterwards".
- `FavoritesDao.insert` es una transacción: si ya existe no hace nada; si no, inserta con
  `addedOrder = MAX(addedOrder) + 1` (`COALESCE(..., 0)`).
- `observeAll()` ordena por `addedOrder DESC`.
- `FavoritesDatabase` está en la versión 1 con `exportSchema = true` (ADR-034: sin
  migraciones destructivas).
- `contracts.md` 4b describe la columna como "un orden de inserción que no cambia al
  actualizar".

Restricciones:
- **ADR-035:** la base de datos es la única fuente de verdad y la UI la ve con un `Flow`.
- **ADR-034:** Room 3.0.3; esquema exportado; el DAO no tiene tests unitarios.
- **ADR-011:** las operaciones locales no devuelven `Outcome`.
- **ADR-003:** una operación de repositorio, un caso de uso.

Hechos verificados (2026-12-10):
- SQLite solo admite un escritor a la vez: "there can only be one writer at a time"
  (sqlite.org, modo WAL). Dos transacciones de escritura (por ejemplo, reordenar y añadir)
  no se mezclan.
- Room 3 tiene `@RenameColumn` para `AutoMigration` desde 3.0.0, y `room3-testing` 3.0.3
  para probar migraciones.

Supuestos no verificados:
- Que el identificador del esquema de Room dependa de los nombres de columna y no de los
  nombres de las propiedades Kotlin. Solo afecta a la opción de renombrar la propiedad con
  `@ColumnInfo` (ver Decisión, detalle 2). Se comprueba en el paso R1: el JSON del esquema
  no debe cambiar.

## Options considered

### Option A - Reutilizar la columna `addedOrder` como clave de posición (sin cambio de esquema)
Al reordenar, una transacción reescribe la columna de todos los favoritos con valores
decrecientes desde arriba (n, n-1, …, 1). Añadir sigue usando `MAX + 1`, así que lo nuevo
entra arriba y el resto conserva su orden. La consulta no cambia (`ORDER BY addedOrder DESC`).
- Pros: sin migración ni versión 2; el esquema exportado no cambia; los datos que ya haya
  en un dispositivo (por ejemplo, una build de `feature/favorites`) se conservan sin
  riesgo; "nuevo arriba" sale gratis de la regla actual de `insert`.
- Contras: el nombre de la columna deja de describir lo que guarda (ya no es "orden de
  inserción"). Hay que cambiar el KDoc de la entidad y la nota del contrato 4b.
- Impacto: ninguno en ADR-034. Cambia una nota de `contracts.md` 4b, que hoy dice que el
  valor "no cambia al actualizar".

### Option B - Columna nueva o renombrada con migración a la versión 2
Por ejemplo, `position` con `AutoMigration(from = 1, to = 2)` y `@RenameColumn`, o una
columna nueva rellenada desde `addedOrder`.
- Pros: nombre exacto en el esquema.
- Contras: primera migración del proyecto: versión 2, JSON nuevo, `room3-testing`
  (dependencia nueva, solo de test). Su test es instrumentado y en este proyecto solo hay
  tests unitarios. Más riesgo para un dato que ya cabe en la columna actual.
- Impacto: añadir `room3-testing` exige un ADR (ADR-013/016); dejar la migración sin probar
  va en contra de ADR-034 ("migraciones verificables").

### Option C - Tabla aparte con el orden
- Contras: dos fuentes para el orden de la lista; también necesita migración. Descartada.

### Contrato del repositorio (va con la opción elegida)
- **C1, orden completo (recomendada):** `reorderFavorites(orderedIds: List<BookId>)` recibe
  la lista entera tal como se ve, de arriba abajo. Es idempotente: repetirla no cambia
  nada. Tiene reglas para lo que cambie mientras tanto (ver Decisión).
- **C2, mover por índice:** `moveFavorite(id, toIndex)`. Es frágil si la lista cambia entre
  el gesto y la escritura (por ejemplo, un favorito añadido en otro sitio).
- **C3, mover respecto a un vecino:** `moveFavorite(id, below: BookId?)`. Es robusto, pero
  más difícil de explicar y de probar, y la UI ya tiene el orden completo al soltar.

### Estado del debate
- 2026-12-10: el architect recomienda **A + C1**. Palabras del usuario, transmitidas
  literalmente por la sesión principal: "Recomendaciones".

## Decision
Se adopta la **Option A + contrato C1**: se reutiliza `addedOrder` como clave de
posición, sin cambio de esquema ni migración, y se añade
`reorderFavorites(orderedIds)` con su caso de uso.

Motivo: el orden se guarda sin migración ni dependencias, "nuevo arriba" sale de la regla
actual de `insert` y la regla de mezcla es una función pura con tests.

Aceptado por el usuario el 2026-12-10, palabras: "Recomendaciones". El cambio del
contrato público queda aprobado con esta aceptación.

Detalle incluido en la aceptación:
1. **Contrato público** (`:domain`, `contracts.md` 3b):

   ```kotlin
   interface FavoritesRepository {
       /** Emits the full list again on every change. Saved order: manual order, new favorites on top. */
       fun observeFavorites(): Flow<List<FavoriteModel>>
       // ... existing operations unchanged ...
       /**
        * Saves the manual order (ADR-037). [orderedIds] is the full list as shown, top first.
        * Ids that are not saved are ignored. Saved favorites missing from [orderedIds]
        * (added meanwhile) stay on top, in their current order. One transaction; no request.
        * If the resulting order equals the stored one, nothing is written.
        */
       suspend fun reorderFavorites(orderedIds: List<BookId>)
   }

   class ReorderFavoritesUseCase @Inject constructor(private val repository: FavoritesRepository) {
       suspend operator fun invoke(orderedIds: List<BookId>)
   }
   ```

2. **Esquema sin cambios:** versión 1; la columna sigue llamándose `addedOrder` en la base
   de datos. Cambia su significado: es la **clave de posición**; cuanto mayor, más
   arriba; `insert` le da `MAX + 1` y `reorder` la reescribe. El KDoc de la entidad cambia.
   Renombrar solo la propiedad Kotlin con `@ColumnInfo(name = "addedOrder")` queda a
   criterio del developer (Minor), con una condición: el JSON del esquema no puede
   cambiar.
3. **Fuente local** (`:data`, `internal`): `FavoritesLocalDataSource.reorder(orderedIds:
   List<String>)`. En el DAO, una `@Transaction` hace tres cosas:
   - lee los ids en el orden guardado;
   - calcula el orden final con la función pura `mergeOrder(current, requested)`;
   - si el orden cambia, reescribe la clave de posición (n…1); si no cambia, no escribe
     nada y el `Flow` no emite.
4. **Regla de `mergeOrder`** (pura, `internal`, con tests). Resultado: primero los
   guardados que no están en `requested`, en su orden actual; después los de
   `requested` que siguen guardados, en el orden pedido. Se ignoran los ids de
   `requested` que no están guardados y los repetidos (cuenta la primera aparición).
5. **Concurrencia:**
   - **Añadir mientras se reordena:** las transacciones no se mezclan (un solo escritor
     en SQLite). Si el favorito entra antes, `mergeOrder` lo deja arriba; si entra
     después, recibe `MAX + 1` y queda arriba.
   - **Quitar mientras se reordena:** su id se ignora.
   - **Actualizar signaturas** (`replaceShelfMarksIfFavorite`): solo toca
     `favorite_shelf_marks`, no el orden.

## Consequences
- **Beneficios:** el orden se guarda sin migración ni dependencias nuevas; "nuevo arriba"
  sale de la regla actual; la regla de mezcla es una función pura y se prueba en JVM
  aunque el DAO siga sin tests (ADR-034).
- **Costes aceptados:**
  - el nombre de la columna no describe su uso (KDoc y `contracts.md` lo aclaran);
  - un método y un caso de uso públicos nuevos;
  - `FakeFavoritesRepository` y `FakeFavoritesLocalDataSource` ganan `reorder…`.
- **Contrato público cambiado:** `FavoritesRepository` (método nuevo y KDoc del orden de
  `observeFavorites`). Hay que cambiar `contracts.md` 3b, 4b y los casos límite.
- **ADR-035:** no cambia; reordenar es otra escritura en la base de datos, y la lista
  cambia cuando el `Flow` emite. Lo que la pantalla muestra durante el gesto lo decide
  ADR-039.
- **Developer:** pasos R1 (fuente local) y R2 (dominio y repositorio) de `ui-models.md`,
  sección 7.4. Rama `feature/favorites-reorder`, apilada sobre `feature/favorites`
  (palabras del usuario: "Apila el bloque sobre feature/favorites"; ver 7.4).

## Sources
| Fuente | Dato | Fecha de consulta |
|--------|------|-------------------|
| https://www.sqlite.org/wal.html | "there can only be one writer at a time" | 2026-12-10 |
| https://developer.android.com/reference/androidx/room3/RenameColumn (resumen de búsqueda) | `@RenameColumn` para `AutoMigration`, añadido en Room 3.0.0 | 2026-12-10 |
| https://developer.android.com/training/data-storage/room/migrating-db-versions (resumen de búsqueda) | Migraciones automáticas y manuales; `room3-testing` 3.0.3 para probarlas, con el esquema exportado | 2026-12-10 |
| Repositorio, rama `feature/favorites` (`FavoriteEntities.kt`, `FavoritesDao.kt`, `FavoritesDatabase.kt`, `DefaultFavoritesRepository.kt`, `FavoritesRepository.kt`) | `addedOrder` con `MAX + 1` en `insert`; `ORDER BY addedOrder DESC`; versión 1 con esquema exportado | 2026-12-10 |
