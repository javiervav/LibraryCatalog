# Arquitectura

Índice de decisiones de arquitectura (ADR) y documentos de diseño técnico de la app.

El developer solo implementa ADRs con estado **Accepted**. Los ADRs **Proposed** están
en debate y no deben implementarse.

## Estados
- **Proposed**: en debate con el usuario. No implementar.
- **Accepted**: aprobado explícitamente por el usuario. Listo para implementar.
- **Rejected**: descartado.
- **Superseded by ADR-XXX**: sustituido por un ADR posterior.

## Índice de ADRs

| ADR | Título | Estado | Fecha | Depende de |
|-----|--------|--------|-------|------------|
| [ADR-001](adr/ADR-001-fuente-de-datos-catalogo.md) | Fuente de datos del catálogo | Accepted (búsqueda solo por título sustituida por ADR-032) | 2026-12-04 | — |
| [ADR-002](adr/ADR-002-versiones-base-toolchain.md) | Versiones base de la toolchain y del SDK | Accepted (AGP y Kotlin sustituidos por ADR-006; revisión de versiones para parches sustituida por ADR-016; flags de gradle.properties sustituidos por ADR-017; compileSdk sustituido por ADR-027) | 2026-12-04 | — |
| [ADR-003](adr/ADR-003-modulos-y-capas.md) | Estructura de módulos y capas | Accepted (dependencias de :domain sustituidas por ADR-009; tipo de :data sustituido por ADR-010; paquete de :app sustituido por ADR-028) | 2026-12-04 | ADR-001, ADR-002 |
| [ADR-004](adr/ADR-004-gestion-de-estado-ui-mvi.md) | Gestión del estado de la UI (MVI) | Accepted (estructura de ficheros por pantalla y nombres `UiState`/`UiEvent` sustituidos por ADR-022) | 2026-12-04 | ADR-003 |
| [ADR-005](adr/ADR-005-cliente-http-y-parseo-html.md) | Cliente HTTP y parseo HTML | Accepted (tipo de :data sustituido por ADR-010) | 2026-12-05 | ADR-001, ADR-002, ADR-003 |
| [ADR-006](adr/ADR-006-version-kotlin-agp.md) | Versión de Kotlin y de AGP | Accepted | 2026-12-05 | ADR-002 |
| [ADR-007](adr/ADR-007-politica-de-red.md) | Política de red con el OPAC | Accepted (timeouts sustituidos por ADR-023) | 2026-12-05 | ADR-001, ADR-004, ADR-005, ADR-008 |
| [ADR-008](adr/ADR-008-inyeccion-de-dependencias.md) | Inyección de dependencias | Accepted | 2026-12-05 | ADR-003, ADR-004, ADR-005, ADR-006 |
| [ADR-009](adr/ADR-009-anotaciones-inyeccion-en-domain.md) | Anotaciones de inyección en `:domain` | Accepted | 2026-12-05 | ADR-003, ADR-008 |
| [ADR-010](adr/ADR-010-data-como-libreria-android.md) | `:data` como librería Android | Accepted | 2026-12-05 | ADR-002, ADR-003, ADR-005, ADR-006, ADR-008 |
| [ADR-011](adr/ADR-011-modelo-de-errores.md) | Modelo de errores entre capas | Accepted | 2026-12-05 | ADR-001, ADR-003, ADR-004, ADR-005, ADR-007 |
| [ADR-012](adr/ADR-012-librerias-de-tests-unitarios.md) | Librerías y organización de los tests unitarios | Accepted | 2026-12-06 | ADR-002, ADR-003, ADR-004, ADR-006, ADR-008, ADR-009, ADR-010 |
| [ADR-013](adr/ADR-013-criterio-de-seleccion-de-dependencias.md) | Criterio de selección de dependencias | Accepted | 2026-12-06 | ADR-002, ADR-005, ADR-012 |
| [ADR-014](adr/ADR-014-paginacion-de-resultados.md) | Paginación de los resultados de búsqueda | Accepted | 2026-12-06 | ADR-004, ADR-007, ADR-009, ADR-011, ADR-012, ADR-013 |
| [ADR-015](adr/ADR-015-libreria-de-navegacion.md) | Librería de navegación | Accepted | 2026-12-06 | ADR-002, ADR-003, ADR-004, ADR-006, ADR-008, ADR-009, ADR-012, ADR-013 |
| [ADR-016](adr/ADR-016-politica-de-parches-de-version.md) | Política de parches de versión | Accepted | 2026-12-06 | ADR-002, ADR-006, ADR-008, ADR-012, ADR-013 |
| [ADR-017](adr/ADR-017-flags-de-gradle-properties.md) | Flags heredados de `gradle.properties` | Accepted (valor de `org.gradle.jvmargs` sustituido por ADR-029; lista cerrada de flags ampliada por ADR-031 con `ksp.incremental=false`, como prueba) | 2026-12-06 | ADR-002, ADR-006 |
| [ADR-018](adr/ADR-018-comprobacion-de-reglas-de-capas.md) | Comprobación de las reglas de capas | Accepted | 2026-12-06 | ADR-002, ADR-003, ADR-004, ADR-009, ADR-010, ADR-012, ADR-013 |
| [ADR-019](adr/ADR-019-build-de-release.md) | Build de release (optimización, firma y distribución) | Accepted | 2026-12-06 | ADR-002, ADR-005, ADR-006, ADR-007, ADR-008, ADR-015, ADR-017 |
| [ADR-020](adr/ADR-020-formato-y-analisis-estatico.md) | Formato del código y análisis estático | Accepted | 2026-12-06 | ADR-002, ADR-003, ADR-010, ADR-012, ADR-013, ADR-016, ADR-017, ADR-018 |
| [ADR-021](adr/ADR-021-implementacion-por-pasos.md) | Implementación de cada pantalla por pasos | Accepted (revisión del usuario entre pasos sustituida por ADR-026) | 2026-12-06 | ADR-003, ADR-004, ADR-005, ADR-008, ADR-012, ADR-015 |
| [ADR-022](adr/ADR-022-modelos-de-ui-propios.md) | Modelos propios por capa y sus nombres | Accepted | 2026-12-07 | ADR-003, ADR-004, ADR-011, ADR-012, ADR-015, ADR-021 |
| [ADR-023](adr/ADR-023-timeouts-por-defecto.md) | Timeouts de red por defecto de OkHttp | Accepted | 2026-12-07 | ADR-001, ADR-005, ADR-007 |
| [ADR-024](adr/ADR-024-texto-de-busqueda-en-la-ui.md) | Estado de los campos de texto en la UI | Accepted | 2026-12-07 | ADR-002, ADR-004, ADR-007 |
| [ADR-025](adr/ADR-025-estado-tras-cierre-del-proceso.md) | Estado de pantalla tras el cierre del proceso | Accepted | 2026-12-07 | ADR-001, ADR-004, ADR-007, ADR-015, ADR-024 |
| [ADR-026](adr/ADR-026-revision-por-bloques.md) | Revisión del usuario por bloques | Accepted | 2026-12-07 | ADR-018, ADR-020, ADR-021 |
| [ADR-027](adr/ADR-027-compilesdk-37-1.md) | compileSdk 37.1 (versión menor del SDK de Android 17) | Accepted | 2026-12-08 | ADR-002, ADR-006, ADR-010, ADR-016, ADR-020 |
| [ADR-028](adr/ADR-028-paquete-raiz-de-app.md) | Paquete raíz de `:app` | Accepted | 2026-12-08 | ADR-003 |
| [ADR-029](adr/ADR-029-memoria-del-daemon-de-gradle.md) | Memoria del daemon de Gradle (`org.gradle.jvmargs`) | Accepted | 2026-12-08 | ADR-017, ADR-019 |
| [ADR-030](adr/ADR-030-busqueda-con-un-unico-resultado.md) | Búsqueda con un único resultado | Accepted | 2026-12-09 | ADR-001, ADR-005, ADR-007, ADR-011, ADR-022 |
| [ADR-031](adr/ADR-031-ksp-sin-procesamiento-incremental.md) | KSP sin procesamiento incremental (`ksp.incremental=false`, prueba) | Accepted | 2026-12-09 | ADR-006, ADR-008, ADR-017 |
| [ADR-032](adr/ADR-032-busqueda-por-palabra-clave.md) | Búsqueda por palabra clave en lugar de solo por título | Accepted | 2026-12-09 | ADR-001, ADR-005, ADR-030 |

## Documentos

| Documento | Contenido | Estado |
|-----------|-----------|--------|
| [koha-opac.md](koha-opac.md) | Referencia de la fuente externa: estructura del OPAC, selectores y fragilidad | Vigente (2026-12-04; sección 6, portadas, 2026-12-07; búsqueda sin resultados, 2026-12-09; búsqueda con un único resultado y redirecciones de la ficha, ADR-030, 2026-12-09; regla provisional de ejemplar disponible (Y de las dos señales), 2026-12-09; reparto provisional de ejemplares no disponibles (`checkedout` / otro estado, "No disponible" de reserva), 2026-12-09; búsqueda por palabra clave, `idx=` vacío (ADR-032), 2026-12-09) |
| [modules.md](modules.md) | Módulos, capas y reglas de dependencia | Vigente (ADR-001 a 013, 015 a 017, 019 a 023, 026 a 029); corrección de coherencia, 2026-12-07; revisión por bloques, 2026-12-07; tareas de la base común (B1 a B8), 2026-12-07; compileSdk 37.1 (ADR-027), 2026-12-08; fichero provisional de `:domain` en B2, 2026-12-08; `AppInfo` para el User-Agent (B6), 2026-12-08; paquete `data.network`, 2026-12-08; paquete raíz de `:app` (ADR-028), 2026-12-08; `gradle.properties` según ADR-029 (B1), 2026-12-08; `LibraryCatalogApplication` documentada, 2026-12-08; sin `app/proguard-rules.pro` y `build/` ignorado en todos los módulos (corrección de B8), 2026-12-08; cliente sin seguir redirecciones (ADR-030), 2026-12-09 |
| [contracts.md](contracts.md) | Contratos de dominio (interfaces, modelos, errores) | Vigente (ADR-001, 003, 004, 005, 007, 008, 009, 010, 011, 014, 015, 022, 023), 2026-12-06; `BookId` como `data class` y nombres de ADR-022, 2026-12-07; corrección de coherencia, 2026-12-07; contrato `AppInfo` entre `:app` y `:data`, 2026-12-08; paquete `data.network`, 2026-12-08; paquetes de `:app` (ADR-028), 2026-12-08; retirado `ui.theme` de `:app` tras B7, 2026-12-08; búsqueda con un único resultado (contratos internos de `:data` y casos límite, ADR-030), 2026-12-09; regla "ejemplar disponible" explícita (Y de `InStock` y `available`, provisional) y ficha sin `biblionumber` como `SourceException` (decisión del usuario, sin ADR), 2026-12-09; `idx=` vacío en la URL de búsqueda (ADR-032), 2026-12-09; ejemplares no disponibles: `CheckedOut` si y solo si `checkedout`, el resto `Unavailable` con "No disponible" de reserva (provisional, decisión del usuario, sin ADR), 2026-12-09 |
| [ui-models.md](ui-models.md) | `UIState`, `UIEvent`, `Mutation` y `UIModel` por pantalla | Vigente (ADR-003, 004, 007, 008, 011, 012, 014, 015, 021, 022, 023, 024, 025, 026), 2026-12-07; texto de la ficha no seleccionable en la v1, 2026-12-07; corrección de coherencia, 2026-12-07; borrado del fichero provisional de `:domain` en 7.1, 2026-12-08; pasos 8 y 9 de 7.1 y ajuste de 7.2 (ADR-030), 2026-12-09; 7.2, paso 3, reutiliza la regla "ejemplar disponible", 2026-12-09; paso 10 de 7.1 (palabra clave, ADR-032), 2026-12-09; paso 11 de 7.1 (textos aprobados de la búsqueda, ADR-032), 2026-12-09; 7.2, paso 3 y tabla 5.4: reparto de ejemplares no disponibles y "No disponible" de reserva, 2026-12-09; paso 8 de 7.2 (atrás predictivo con el mismo fundido que la flecha, decisión del usuario, sin ADR), 2026-12-09; paso 12 de 7.1 (botón de buscar en secondary/onSecondary, diseño Approved, sin ADR), 2026-12-09; paso 12 de 7.1 redefinido: el botón vuelve a primary/onPrimary con colores y `tint` explícitos (decisión del usuario, sin ADR; causa del icono negro: `filledIconButtonColors` sin `containerColor`), 2026-12-09 |
| [navigation.md](navigation.md) | Flujos de navegación entre pantallas | Vigente (ADR-002, 004, 008, 015, 022, 025), 2026-12-07; atrás predictivo con el mismo fundido que la flecha y animaciones por defecto verificadas en Navigation 3 1.2.2 (decisión del usuario, sin ADR), 2026-12-09 |
| [conventions.md](conventions.md) | Reglas para developer y reviewer derivadas de ADRs aceptados | Vigente (ADR-001 a ADR-032); transiciones de `NavDisplay`: atrás predictivo con el fundido de la flecha (decisión del usuario, sin ADR), 2026-12-09; búsqueda con `idx=` vacío (ADR-032), 2026-12-09; `ksp.incremental=false` en `gradle.properties` como prueba contra el error de instantáneas de KSP (ADR-031), 2026-12-09; ADR-031 aceptado, 2026-12-09; redirecciones y reglas de disponibilidad compartidas (ADR-030), 2026-12-09; regla "ejemplar disponible" como Y de las dos señales (provisional) y ficha sin `biblionumber` como error de la fuente (decisión del usuario, sin ADR), 2026-12-09; ejemplares no disponibles (`CheckedOut` / `Unavailable`, "No disponible" de reserva; provisional, decisión del usuario, sin ADR), 2026-12-09; corrección de coherencia (timeouts y clave de lista), 2026-12-07; compileSdk 37.1 (ADR-027), 2026-12-08; `AppInfoModule` de `:app` y `AppInfo` para el User-Agent, 2026-12-08; paquete `data.network`, 2026-12-08; paquete raíz de `:app` (ADR-028), 2026-12-08; memoria del daemon de Gradle (ADR-029), 2026-12-08; retirada la mención a `ui.theme` en `:app` tras B7, 2026-12-08; `LibraryCatalogApplication` documentada, 2026-12-08; sin `app/proguard-rules.pro`, 2026-12-08; iconos como recursos Vector Drawable XML, sin arcos y sin librerías de iconos (decisión del usuario, sin ADR), 2026-12-09; acreditación de recursos de terceros en `THIRD_PARTY_NOTICES.md` y comentario de origen y licencia en cada icono (decisión del usuario, sin ADR), 2026-12-09 |

Cada ADR está en [adr/](adr/) con el formato `ADR-NNN-titulo-corto.md`.
