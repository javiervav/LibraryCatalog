# ADR-035: Fuente única de verdad de los favoritos
- Status: Accepted
- Date: 2026-12-09
- Depends on: ADR-003, ADR-004, ADR-009, ADR-011, ADR-022, ADR-025, ADR-033, ADR-034

## Context
Con ADR-033 (Proposed), se añade y se quita un favorito desde la ficha y se quita también
desde la pestaña Favoritos. "Comprobar disponibilidad" y la carga de la ficha actualizan
la copia guardada. Si el usuario quita un favorito en una pantalla, la otra tiene que
reflejarlo sin recargar, también tras rotar o tras el cierre del proceso.

Restricciones de ADRs aceptados:
- **ADR-004:** un ViewModel por pantalla; todo cambio de estado pasa por `Mutation` y el
  reducer; no hay canal de efectos ni estado compartido entre ViewModels.
- **ADR-003:** los ViewModels solo reciben casos de uso; la combinación de fuentes vive en
  `:data`.
- **ADR-009:** `:domain` solo depende de la stdlib, `kotlinx-coroutines-core` (incluye
  `Flow`) y `javax.inject`.
- **ADR-025:** tras el cierre del proceso, cada pantalla recupera su estado por sus
  propios medios.

Room 3 (ADR-034, Proposed) da un `Flow` por consulta que emite de nuevo al cambiar las
tablas consultadas (notas de versión de Room 3).

## Options considered

### Option A - La base de datos es la fuente única, vista como `Flow`
El repositorio expone `Flow` que salen de Room. Cada ViewModel los recoge en su
`viewModelScope` y emite una `Mutation` con cada valor; las escrituras van a la base de
datos y los `Flow` las propagan a todas las pantallas.
- Pros: una sola verdad; encaja con ADR-004 (los resultados del `Flow` son `Mutation`,
  como los de una petición); sobrevive a la rotación y al cierre del proceso sin código
  propio; patrón de la guía oficial de la capa de datos.
- Contras: cada ViewModel que muestra favoritos mantiene una suscripción.

### Option B - `StateFlow` en memoria en un singleton, copiado a la base de datos
- Pros: lecturas inmediatas.
- Contras: dos estados que mantener iguales; tras el cierre del proceso hay que
  recargarlo; sin ventaja real con pocos datos.

### Option C - Cada ViewModel guarda su propio "es favorito"
- Contras: la ficha y la pestaña pueden mostrar cosas distintas. Descartada.

### Estado del debate
- 2026-12-09: el architect recomienda A. Palabras del usuario: "Decisión 3: A".
- 2026-12-09: ajuste por ADR-033, subpunto 2 (sin fecha de comprobación; la
  disponibilidad es estado de la pantalla): se quitan `addedAt`, `lastCheckedAt` y la
  fuente de tiempo; `FavoriteModel` guarda solo signatura y sala por ejemplar;
  `checkAvailability` devuelve si está disponible.

## Decision
Se adopta la **Option A: la base de datos es la fuente única, vista como `Flow`**.

Motivo: una sola verdad para la ficha y la pestaña Favoritos, sin código de
sincronización; encaja con ADR-004 (cada valor del `Flow` es una `Mutation`) y sobrevive
a la rotación y al cierre del proceso.

Aceptado por el usuario el 2026-12-09, palabras: "Sí, marca ADR-035 como Accepted".

Contratos propuestos por el architect e incluidos en la aceptación (especificación en
Kotlin, no código; completos en `contracts.md`):

```kotlin
// :domain, domain.model
data class FavoriteModel(
    val id: BookId,
    val title: String,
    val authors: List<String>,
    val year: String?,
    /** González Garcés copies: call number and room only, no status (ADR-033). */
    val shelfMarks: List<ShelfMarkModel>,
)

data class ShelfMarkModel(
    val callNumber: String?,
    val location: String?,
)

// :domain, domain.repository
interface FavoritesRepository {
    /** Emits again on every change. Insertion order (designer to confirm). */
    fun observeFavorites(): Flow<List<FavoriteModel>>
    fun observeIsFavorite(id: BookId): Flow<Boolean>
    /** Saves a copy of a loaded detail (ADR-033). Idempotent. */
    suspend fun addFavorite(book: BookDetailModel)
    /** Idempotent. */
    suspend fun removeFavorite(id: BookId)
    /**
     * One request to opac-detail.pl (ADR-033). On success updates the stored shelf marks
     * and returns true if any González Garcés copy is available ("copy is available"
     * rule, contracts.md section 4). Failure: Network, Source or NotFound.
     */
    suspend fun checkAvailability(id: BookId): Outcome<Boolean, CatalogError>
}
```

Nombres (`ShelfMarkModel`, `shelfMarks`) provisionales; se fijan en `contracts.md`.

- **Casos de uso** (uno por operación, ADR-003): `ObserveFavoritesUseCase`,
  `ObserveIsFavoriteUseCase`, `AddFavoriteUseCase`, `RemoveFavoriteUseCase` y
  `CheckFavoriteAvailabilityUseCase`. Añadir y quitar son operaciones separadas e
  idempotentes, no un "alternar", para que dos pulsaciones seguidas no se anulen por
  carrera.
- **`:data`:** `DefaultFavoritesRepository` recibe `FavoritesLocalDataSource` y
  `CatalogRemoteDataSource` (combinación de fuentes en `:data`, ADR-003).
  `DefaultCatalogRepository` recibe además `FavoritesLocalDataSource` y, al cargar con
  éxito una ficha que es favorito, actualiza su copia (ADR-033), sin petición extra.
- **ViewModels:**
  - Ficha: recoge `ObserveIsFavoriteUseCase(bookId)`; los `UIEvent` de añadir y quitar
    llaman a los casos de uso. El icono refleja lo que emite el `Flow`, no un estado
    optimista.
  - Favoritos: recoge `ObserveFavoritesUseCase()`. El resultado de cada comprobación
    (no comprobado, comprobando, disponible, no disponible, error) **no viene de la
    base de datos**: vive solo en su `UIState`, indexado por id, y se pierde al
    "recargar la lista" (ADR-033, subpunto 3). Cuando el `Flow` emite (por ejemplo, al
    quitar otro favorito), los resultados de los elementos que siguen en la lista se
    conservan.
  - Búsqueda: sin cambios (no se añade desde la lista, ADR-033), salvo que el diseño
    pida marcar en la lista los libros que ya son favoritos.
- **Sin hora:** no se guarda ninguna fecha (ADR-033, subpunto 2), así que no hace falta
  fuente de tiempo.

## Consequences
- **Beneficios:** la ficha y la pestaña siempre coinciden; sin código de sincronización;
  probable con repositorios fake que emiten por `MutableStateFlow`.
- **Costes aceptados:** cinco casos de uso nuevos (algunos solo reenvían, como en
  ADR-003); `DefaultCatalogRepository` gana una dependencia.
- **Contratos públicos nuevos** en `:domain` (`FavoriteModel`, `FavoritesRepository`,
  casos de uso): `contracts.md` al aceptar.
- **Test fixtures (ADR-012):** `FakeFavoritesRepository` y `aFavoriteModel()` en
  `:domain/src/testFixtures`.
- **Documentos al aceptar:** `contracts.md`, `modules.md` (casos de uso), `conventions.md`
  (recoger `Flow` de casos de uso en el ViewModel y emitir `Mutation`).

## Sources
| Fuente | Dato | Fecha de consulta |
|--------|------|-------------------|
| https://developer.android.com/jetpack/androidx/releases/room3 | DAO `suspend` o `Flow`; `InvalidationTracker` basado en `Flow` | 2026-12-09 |
| https://developer.android.com/topic/architecture/data-layer (vía ADR-003) | El repositorio es la fuente de verdad y expone los datos como flujos | 2026-12-04 |
