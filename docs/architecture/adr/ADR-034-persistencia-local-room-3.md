# ADR-034: Persistencia local de favoritos con Room 3
- Status: Accepted
- Date: 2026-12-09
- Depends on: ADR-003, ADR-006, ADR-008, ADR-010, ADR-012, ADR-013, ADR-016, ADR-031, ADR-033

## Context
ADR-033 (Proposed) guarda en el dispositivo una copia de cada favorito: título, autores,
año y, de cada ejemplar de la González Garcés, la signatura y la sala (sin estado ni
fechas). No hay
almacenamiento local en el proyecto: ni Room ni DataStore en `libs.versions.toml`, y
`data/.../datasource/local/` no existe (verificado 2026-12-09).

Restricciones de ADRs aceptados:
- **ADR-003:** la fuente local es `internal` en `:data` (`datasource/local/`), con
  interfaz más implementación, y sus modelos no salen de `:data`. Ya preveía Room o
  DataStore para esta funcionalidad.
- **ADR-010:** `:data` es librería Android "por Room", pero no importa `android.*` ni
  `androidx.*` salvo lo que autorice un ADR.
- **ADR-013:** preferencia por librerías oficiales (AndroidX).
- **ADR-016:** familias no listadas: todo cambio de versión, con ADR.
- **ADR-031 / pregunta 39 de `open-questions.md`:** error de KSP abierto; Room añade un
  procesador de KSP en `:data`, que ya ejecuta KSP para Hilt.
- **ADR-006:** Kotlin 2.4.21, KSP 2.3.15, AGP 9.3.3, minSdk 26.

Hechos verificados (2026-12-09):
- **Room 3** (`androidx.room3`): estable **3.0.3** (09-09-2026); 3.0.0 el 01-07-2026;
  3.1.0-alpha04 (18-11-2026). Solo KSP, solo genera Kotlin, operaciones con corrutinas
  (DAO `suspend` o `Flow`), exige un `SQLiteDriver`. La línea 3.1 "target Kotlin 2.2 and
  require kotlinc 2.2". Plugin de Gradle `androidx.room3` con `schemaDirectory`
  obligatorio si se aplica.
- **Room 2** (`androidx.room`): 2.8.5 (09-09-2026). Blog oficial: "the current Room 2.x
  version enters maintenance mode".
- **androidx.sqlite** 2.7.1 (09-09-2026): `AndroidSQLiteDriver` (SQLite del sistema) y
  `BundledSQLiteDriver` (SQLite compilado, librería nativa). La guía de Room para KMP
  llama "recomendado" al segundo; la guía de migración a Room 3 cita los dos sin
  preferencia para Android.
- **DataStore** 1.3.0 (21-10-2026). La guía oficial: "If you need to support large or
  complex datasets, partial updates, or referential integrity, consider using Room".
  Los objetos con tipo necesitan `kotlinx-serialization-json` (dependencia nueva).

Supuestos no verificados:
- Que KSP 2.3.15 procese Room 3.0.3 sin problemas (lo confirma la primera compilación).
- Qué artefacto del driver hay que declarar de forma explícita (`sqlite-framework` o si
  llega como transitiva de `room3-runtime`).
- Con qué versión de Kotlin se compila Room 3.0.3 (la línea 3.1 declara 2.2; se asume
  igual o anterior, compatible con 2.4.21).

## Options considered

### Option A - Room 3.0.3 con `AndroidSQLiteDriver`
- Pros: línea actual de Google, en desarrollo activo; `Flow` por consulta (base de
  ADR-035); modelo relacional (favorito y ejemplares) y migraciones con esquema
  exportado; previsto por ADR-003 y ADR-010; el driver del sistema no añade librerías
  nativas.
- Contras: otro procesador de KSP en `:data`; más piezas (base de datos, DAO, entidades);
  estable solo desde julio de 2026; ADR-010 necesita una excepción.
- Impacto: dependencias nuevas; excepción a ADR-010.

### Option B - Room 2.8.5
- Pros: muy madura y documentada.
- Contras: en modo mantenimiento; migración futura segura (el mismo motivo por el que
  ADR-015 descartó Navigation Compose).

### Option C - DataStore 1.3.0 con JSON
- Pros: la más simple; sin KSP.
- Contras: reescribe el fichero entero en cada cambio; evolución del esquema manual;
  añade `kotlinx-serialization-json`; Google la orienta a datos pequeños sin
  actualizaciones parciales.

### Estado del debate
- 2026-12-09: el architect recomienda A. Palabras del usuario: "Decisión 2: A".

## Decision
Se adopta la **Option A: Room 3.0.3 con `AndroidSQLiteDriver`**.

Motivo: es la línea actual y oficial de Room (Room 2 está en mantenimiento); da `Flow`
por consulta para sincronizar la UI (ADR-035) y migraciones verificables; ADR-003 y
ADR-010 ya la preveían; el driver del sistema no añade librerías nativas.

Aceptado por el usuario el 2026-12-09, palabras: "Sí, marca ADR-034 como Accepted".

Detalle propuesto por el architect e incluido en la aceptación:
- **Dependencias** (en `:data`; versiones en el catálogo): `androidx.room3:room3-runtime`
  3.0.3, `androidx.room3:room3-compiler` 3.0.3 con `ksp`, y el driver
  `androidx.sqlite:sqlite-framework` 2.7.1 si no llega como transitiva (lo comprueba el
  developer y lo anota). Todas AndroidX (ADR-013).
- **Esquema:** plugin `androidx.room3` 3.0.3 en `:data` con
  `schemaDirectory("$projectDir/schemas")`; los JSON del esquema se suben al repositorio
  para validar migraciones. Versión 1 de la base de datos; sin migraciones destructivas.
- **Excepción a ADR-010:** en `:data` se permiten `androidx.room3.*` y `androidx.sqlite.*`
  en `datasource/local/` y en el `@Module`, y `android.content.Context` solo en el
  `@Provides` que crea la base de datos (con `@ApplicationContext`). Nada más de
  `android.*`. Lo comprueba el reviewer.
- **Ubicación (ADR-003):** base de datos, DAO, entidades y `FavoritesLocalDataSource`
  (interfaz e implementación) `internal` en `data.datasource.local`; las entidades no
  salen de `:data` y se convierten a modelos de `:domain` con `toModel()` (ADR-022).
- **Inyección (ADR-008):** la base de datos con `@Provides @Singleton` en el `@Module` de
  `:data`, con `setDriver(AndroidSQLiteDriver())`; el DAO, con `@Provides`.
- **Tests (ADR-012):** el repositorio se prueba con un `FakeFavoritesLocalDataSource`.
  El DAO no tiene tests unitarios: `AndroidSQLiteDriver` necesita el framework de
  Android y los tests instrumentados son de una fase posterior.
- **Versiones (ADR-016):** Room 3 y androidx.sqlite son familias no listadas: todo
  cambio de versión, con ADR.

## Consequences
- **Beneficios:** persistencia oficial y actual; `Flow` para sincronizar la UI
  (ADR-035); migraciones verificables con el esquema exportado.
- **Costes aceptados:** tres dependencias y un plugin; otro procesador de KSP (si
  reaparece el error de la pregunta 39, se anota allí); el DAO queda sin tests hasta la
  fase de tests instrumentados.
- **ADR-010:** al aceptar, su línea de estado pasa a "Accepted (imports permitidos en
  `:data` ampliados por ADR-034)".
- **Documentos al aceptar:** `modules.md` (dependencias de `:data` y `datasource/local/`),
  `contracts.md` (fuente local) y `conventions.md` (excepción de ADR-010).
- **Developer:** paso "Datos" del bloque de favoritos (en `ui-models.md`, cuando haya
  diseño aprobado).

## Sources
| Fuente | Dato | Fecha de consulta |
|--------|------|-------------------|
| https://developer.android.com/jetpack/androidx/releases/room3 | Room 3.0.3 estable (09-09-2026), 3.1.0-alpha04 (18-11-2026); paquete `androidx.room3`; solo KSP y Kotlin; corrutinas; `SQLiteDriver` obligatorio; plugin `androidx.room3` y `schemaDirectory`; línea 3.1 con Kotlin 2.2 | 2026-12-09 |
| https://developer.android.com/jetpack/androidx/releases/room | Room 2.8.5 (09-09-2026); minSdk 23 desde 2.8.0 | 2026-12-09 |
| https://android-developers.googleblog.com/2026/03/room-30-modernizing-room.html | Room 2.x entra en modo mantenimiento | 2026-12-09 |
| https://developer.android.com/training/data-storage/room/migration-2-to-3 | `setDriver` con `BundledSQLiteDriver` o `AndroidSQLiteDriver`; `databaseBuilder(context, ...)` | 2026-12-09 |
| https://developer.android.com/kotlin/multiplatform/room (resumen de búsqueda) | `BundledSQLiteDriver` como driver recomendado en KMP | 2026-12-09 |
| https://developer.android.com/jetpack/androidx/releases/sqlite | androidx.sqlite 2.7.1 (09-09-2026); `sqlite-framework` y `sqlite-bundled` | 2026-12-09 |
| https://developer.android.com/jetpack/androidx/releases/datastore | DataStore 1.3.0 (21-10-2026) | 2026-12-09 |
| https://developer.android.com/topic/libraries/architecture/datastore | DataStore para datos pequeños; Room para datos complejos o actualizaciones parciales; JSON con `kotlinx-serialization-json` | 2026-12-09 |
| `gradle/libs.versions.toml` (repositorio) | Sin Room ni DataStore; Kotlin 2.4.21 | 2026-12-09 |
