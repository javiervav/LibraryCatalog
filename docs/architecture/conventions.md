# Convenciones para developer y reviewer

Derived from: [ADR-001](adr/ADR-001-fuente-de-datos-catalogo.md), [ADR-002](adr/ADR-002-versiones-base-toolchain.md), [ADR-003](adr/ADR-003-modulos-y-capas.md), [ADR-004](adr/ADR-004-gestion-de-estado-ui-mvi.md), [ADR-005](adr/ADR-005-cliente-http-y-parseo-html.md), [ADR-006](adr/ADR-006-version-kotlin-agp.md), [ADR-007](adr/ADR-007-politica-de-red.md), [ADR-008](adr/ADR-008-inyeccion-de-dependencias.md), [ADR-009](adr/ADR-009-anotaciones-inyeccion-en-domain.md), [ADR-010](adr/ADR-010-data-como-libreria-android.md), [ADR-011](adr/ADR-011-modelo-de-errores.md), [ADR-012](adr/ADR-012-librerias-de-tests-unitarios.md), [ADR-013](adr/ADR-013-criterio-de-seleccion-de-dependencias.md), [ADR-014](adr/ADR-014-paginacion-de-resultados.md), [ADR-015](adr/ADR-015-libreria-de-navegacion.md), [ADR-016](adr/ADR-016-politica-de-parches-de-version.md), [ADR-017](adr/ADR-017-flags-de-gradle-properties.md), [ADR-018](adr/ADR-018-comprobacion-de-reglas-de-capas.md), [ADR-019](adr/ADR-019-build-de-release.md), [ADR-020](adr/ADR-020-formato-y-analisis-estatico.md), [ADR-021](adr/ADR-021-implementacion-por-pasos.md), [ADR-022](adr/ADR-022-modelos-de-ui-propios.md), [ADR-023](adr/ADR-023-timeouts-por-defecto.md), [ADR-024](adr/ADR-024-texto-de-busqueda-en-la-ui.md), [ADR-025](adr/ADR-025-estado-tras-cierre-del-proceso.md), [ADR-026](adr/ADR-026-revision-por-bloques.md), [ADR-027](adr/ADR-027-compilesdk-37-1.md), [ADR-028](adr/ADR-028-paquete-raiz-de-app.md), [ADR-029](adr/ADR-029-memoria-del-daemon-de-gradle.md), [ADR-030](adr/ADR-030-busqueda-con-un-unico-resultado.md), [ADR-031](adr/ADR-031-ksp-sin-procesamiento-incremental.md), [ADR-032](adr/ADR-032-busqueda-por-palabra-clave.md)

Reglas de obligado cumplimiento derivadas de ADRs con estado Accepted. Si un ADR queda
sustituido, sus reglas se actualizan o se eliminan de aquí. Ante cualquier duda o
conflicto, se registra en `docs/open-questions.md`; no se improvisa.

## Lista de comprobación del reviewer

Reglas que no garantizan el compilador ni Gradle; el reviewer las comprueba en cada
revisión ([ADR-018](adr/ADR-018-comprobacion-de-reglas-de-capas.md)). El resto de reglas
de este documento también aplican; estas son las que más fácilmente se escapan.

| Comprobación | ADR |
|--------------|-----|
| Ningún `android.*` ni `androidx.*` en `:data` sin un ADR que lo autorice | [ADR-010](adr/ADR-010-data-como-libreria-android.md) |
| En `:domain`, solo `javax.inject.Inject` en constructores de casos de uso; ni `@Singleton`, ni `@Qualifier`, ni `Provider` | [ADR-009](adr/ADR-009-anotaciones-inyeccion-en-domain.md) |
| En `:app`, el único `@Module` es `AppInfoModule` y solo aporta `AppInfo`; sin `@Named` para las versiones del User-Agent | [ADR-008](adr/ADR-008-inyeccion-de-dependencias.md), [ADR-010](adr/ADR-010-data-como-libreria-android.md) |
| ViewModels con solo casos de uso en el constructor, salvo argumentos de navegación por inyección asistida | [ADR-003](adr/ADR-003-modulos-y-capas.md), [ADR-015](adr/ADR-015-libreria-de-navegacion.md) |
| Reducer puro y exhaustivo; sin canal de efectos; navegación por callbacks | [ADR-004](adr/ADR-004-gestion-de-estado-ui-mvi.md) |
| Excepciones convertidas a `Outcome` solo en los repositorios de `:data`; `CancellationException` relanzada; sin `runCatching` | [ADR-011](adr/ADR-011-modelo-de-errores.md) |
| Ninguna dependencia, versión o flag fuera de lo aprobado (parches solo según ADR-016) | [ADR-013](adr/ADR-013-criterio-de-seleccion-de-dependencias.md), [ADR-016](adr/ADR-016-politica-de-parches-de-version.md), [ADR-017](adr/ADR-017-flags-de-gradle-properties.md) |
| `OkHttpClient` con `followRedirects(false)`; en la fuente remota, solo la redirección de búsqueda a `opac-detail.pl` se trata, y con una petición de ficha que pasa por el `OkHttpClient` único (nunca se añade `language` a mano); cualquier otro 3xx es `SourceException` | [ADR-030](adr/ADR-030-busqueda-con-un-unico-resultado.md) |
| Tests: solo fakes, `kotlin.test`, sin librerías de test de terceros | [ADR-012](adr/ADR-012-librerias-de-tests-unitarios.md) |
| El informe del developer muestra `./gradlew lint` sin errores ni avisos; toda supresión o desactivación lleva comentario con el motivo (si no, bloqueo) | [ADR-020](adr/ADR-020-formato-y-analisis-estatico.md) |
| Formato según la guía de Kotlin para Android (desviaciones como sugerencia, no bloqueo) | [ADR-020](adr/ADR-020-formato-y-analisis-estatico.md) |
| Los cambios se limitan al paso encargado; nada de pasos posteriores | [ADR-021](adr/ADR-021-implementacion-por-pasos.md) |
| Iconos como ficheros Vector Drawable XML en `res/drawable/`; ni `ImageVector.Builder`, ni `addPathNodes`, ni `PathParser` con trazados escritos en código, ni `material-icons-extended`; sin comandos de arco (`A`/`a`) en `android:pathData` (ver "Recursos gráficos (iconos)") | Decisión del usuario, 2026-12-09; [ADR-013](adr/ADR-013-criterio-de-seleccion-de-dependencias.md) |
| Todo icono o recurso de terceros añadido, cambiado o borrado en el paso lleva, en el mismo commit, su comentario de origen y licencia en el XML y su entrada actualizada en `THIRD_PARTY_NOTICES.md` (ver "Recursos gráficos (iconos)") | Decisión del usuario, 2026-12-09 (`open-questions.md`, opción (a)) |

## Orden de implementación

| Regla | Motivo | ADR |
|-------|--------|-----|
| Cada pantalla se implementa en los pasos de `modules.md` ("Orden de implementación"): dominio, parser, datos, estado, ViewModel, pantalla y navegación. Los pasos concretos de cada pantalla están en `ui-models.md` | Revisiones pequeñas, cada una de una capa | [ADR-021](adr/ADR-021-implementacion-por-pasos.md) |
| Una tarea del developer es un solo paso. No adelanta trabajo de pasos posteriores | Cada paso se revisa por separado | [ADR-021](adr/ADR-021-implementacion-por-pasos.md), [ADR-026](adr/ADR-026-revision-por-bloques.md) |
| Los pasos se agrupan en bloques: base común, búsqueda y resultados, y ficha (una pantalla futura es un bloque nuevo). El usuario revisa al final de cada bloque: informes de cada paso, sugerencias acumuladas y commits | Menos intervenciones del usuario | [ADR-026](adr/ADR-026-revision-por-bloques.md) |
| Tras cada paso, el reviewer revisa sus commits. Solo los bloqueos vuelven al developer, como máximo dos vueltas por paso. Desviaciones menores y sugerencias no se devuelven: se acumulan para el usuario | Calidad de cada paso sin decisiones de la coordinación | [ADR-026](adr/ADR-026-revision-por-bloques.md) |
| Un paso empieza solo si el anterior está aprobado por el reviewer sin bloqueos y terminado | No construir sobre un paso defectuoso | [ADR-026](adr/ADR-026-revision-por-bloques.md) |
| La coordinación para y avisa al usuario si hay una pregunta para el architect o el designer (o una anotación en `docs/open-questions.md`), si quedan bloqueos tras dos vueltas o si un paso necesita algo no respaldado por un ADR aceptado o un diseño aprobado | Las decisiones son del usuario | [ADR-026](adr/ADR-026-revision-por-bloques.md) |
| Las copias del HTML del OPAC de una pantalla se guardan antes de empezar su bloque; si faltan, la coordinación para antes del paso 2 (parser) | No interrumpir el bloque a mitad | [ADR-026](adr/ADR-026-revision-por-bloques.md) |
| Un paso está terminado cuando compila con `./gradlew`, sus tests pasan y no toca nada de pasos posteriores | Cada paso es revisable por sí solo | [ADR-021](adr/ADR-021-implementacion-por-pasos.md) |
| Si una pantalla reutiliza dominio o datos de otra, el paso solo incluye lo nuevo o se omite | No repetir trabajo | [ADR-021](adr/ADR-021-implementacion-por-pasos.md) |
| Las tareas de base común de los ADRs aceptados se hacen antes de la primera pantalla, cada una como tarea separada | Base estable antes de las pantallas | [ADR-021](adr/ADR-021-implementacion-por-pasos.md) |

## Build y versiones

| Regla | Motivo | ADR |
|-------|--------|-----|
| Todas las versiones se declaran en `gradle/libs.versions.toml`. Ningún `build.gradle.kts` lleva versiones literales | Una sola fuente de verdad para las versiones | [ADR-002](adr/ADR-002-versiones-base-toolchain.md) |
| Las versiones base (AGP 9.3.3, Gradle 9.6.0, Kotlin 2.4.21 en KGP, plugin Compose y `org.jetbrains.kotlin.jvm`, Compose BOM 2026.12.00, SDK 37.1/37/26 con compileSdk `release(37) { minorApiLevel = 1 }`, Java 17) no se cambian sin un ADR nuevo, salvo parches según ADR-016 | AGP 9.3 + KGP 2.4.21 + Gradle 9.6.0 es una combinación certificada por JetBrains; Compose 1.13 exige compileSdk 37.1, que AGP 9.3.3 admite; el resto, versiones estables verificadas | [ADR-002](adr/ADR-002-versiones-base-toolchain.md), [ADR-006](adr/ADR-006-version-kotlin-agp.md), [ADR-027](adr/ADR-027-compilesdk-37-1.md) |
| Se usa el Kotlin integrado de AGP 9: no se aplica `org.jetbrains.kotlin.android` ni se usa `kotlinOptions` | El opt-out desaparece en AGP 10 | [ADR-002](adr/ADR-002-versiones-base-toolchain.md) |
| `gradle.properties` contiene solo `org.gradle.jvmargs=-Xmx4g -XX:MaxMetaspaceSize=1g -Dfile.encoding=UTF-8` (ADR-029), `android.useAndroidX=true`, `kotlin.code.style=official`, `android.nonTransitiveRClass=true` y, como prueba, `ksp.incremental=false` (ver la regla de KSP más abajo). Se usan los valores por defecto de AGP 9: sin flags de comportamiento antiguo (`uniquePackageNames`, `enableAppCompileTimeRClass`, `defaultTargetSdkToCompileSdkIfUnset`, `dependency.useConstraints`, `buildfeatures.resvalues`, `r8.strictFullModeForKeepRules`, `r8.optimizedResourceShrinking`, `usesSdkInManifest.disallowed`, `builtInKotlin`, `newDsl`) | Proyecto nuevo; configuración estándar de AGP 9; un build limpio con 2 GB de heap falla en `:app:mergeDexRelease`, y al fijar `org.gradle.jvmargs` hay que limitar también el metaspace | [ADR-017](adr/ADR-017-flags-de-gradle-properties.md), [ADR-029](adr/ADR-029-memoria-del-daemon-de-gradle.md), [ADR-031](adr/ADR-031-ksp-sin-procesamiento-incremental.md) |
| No se añade ningún flag a `gradle.properties` sin ADR (incluidos `android.experimental.*` y los de Gradle). Si un valor por defecto rompe la compilación, se registra en `docs/open-questions.md`; no se restaura el flag por iniciativa propia | Control de la configuración de build | [ADR-017](adr/ADR-017-flags-de-gradle-properties.md) |
| Los argumentos de `org.gradle.jvmargs` no se cambian sin ADR. Si un build vuelve a fallar por memoria (por ejemplo, R8 en B8), se registra en `docs/open-questions.md` sin tocar el valor | Control de la memoria del build | [ADR-029](adr/ADR-029-memoria-del-daemon-de-gradle.md) |
| **Prueba (2026-12-09):** `gradle.properties` lleva `ksp.incremental=false` (KSP procesa todo en cada build). No se quita ni se cambia por iniciativa propia. Si vuelve el error de KSP "Number of loaded files in snapshots differs" (`kspDebugKotlin`), el arreglo manual es `rm -rf */build/kspCaches` y la aparición se anota en la entrada de `docs/open-questions.md` del 2026-12-09. Se retira si el error persiste o si una actualización de KSP o AGP corrige la causa; se reevalúa cada vez que cambien las versiones de KSP o de Gradle | El error aparece al alternar builds del IDE y de la terminal; causa sin confirmar (por el log, caché incremental de KSP obsoleta en `*/build/kspCaches`; mismo JDK jbr-21 en ambos). Desactivar el incremental es la vía documentada por KSP para diagnosticar o forzar un build completo. Coste esperado bajo en un proyecto pequeño (no medido) | [ADR-031](adr/ADR-031-ksp-sin-procesamiento-incremental.md) (prueba; excepción a [ADR-017](adr/ADR-017-flags-de-gradle-properties.md)) |
| Toda librería nueva debe ser estable y compatible con Kotlin 2.4.21, AGP 9.3.3, compileSdk 37.1 y minSdk 26, y se introduce solo mediante un ADR aceptado. Una librería que exija compileSdk 37.2 o posterior requiere un ADR nuevo (37.2 exige AGP ≥ 9.4.0) | Requisito de combinación certificada | [ADR-002](adr/ADR-002-versiones-base-toolchain.md), [ADR-006](adr/ADR-006-version-kotlin-agp.md), [ADR-027](adr/ADR-027-compilesdk-37-1.md) |
| Si un ADR necesita KSP, su versión se declara en el `buildscript` raíz (AGP 9.0–9.5 imponen solo un mínimo, `2.2.10-2.0.2`) | Forma documentada por AGP 9.0 para usar un KSP superior | [ADR-006](adr/ADR-006-version-kotlin-agp.md) |
| Un parche de corrección se sube sin ADR si es estable, de la misma línea aprobada (tabla de familias de ADR-016), sus notas solo incluyen correcciones, y el proyecto compila y pasa los tests. Kotlin: solo versiones de corrección (`2.x.yz`), nunca `2.x.20`. Compose BOM, KSP y familias no listadas: siempre ADR | Proporcionalidad | [ADR-016](adr/ADR-016-politica-de-parches-de-version.md) |
| La versión de cada ADR es la línea aprobada; la versión exacta vigente es la de `gradle/libs.versions.toml` | No editar ADRs aceptados por un parche | [ADR-016](adr/ADR-016-politica-de-parches-de-version.md) |
| El developer solo sube un parche por encargo del usuario (o a propuesta del architect). El commit indica dependencia, versiones y "(ADR-016)". Si las notas incluyen cambios de comportamiento o de API, se trata como versión menor: requiere ADR y se registra en `docs/open-questions.md` | Trazabilidad | [ADR-016](adr/ADR-016-politica-de-parches-de-version.md) |
| No se declara `android:screenOrientation` ni se llama a `setRequestedOrientation()`. La UI funciona en cualquier orientación | Con targetSdk 37 el bloqueo se ignora en pantallas de más de 600 dp de ancho mínimo y Lint lo marca como aviso (`LockedOrientationActivity`), que es error (decidido el 2026-12-07, `open-questions.md`, pregunta 21) | [ADR-002](adr/ADR-002-versiones-base-toolchain.md), [ADR-020](adr/ADR-020-formato-y-analisis-estatico.md) |

## Formato y análisis estático

| Regla | Motivo | ADR |
|-------|--------|-----|
| Formato según la guía de Kotlin para Android (4 espacios, 100 columnas, sin imports con comodín, imports ordenados) y el estilo oficial de Kotlin de Android Studio. Sin herramientas de formato en el build (ni ktlint, ni ktfmt, ni Spotless) | Sin dependencias de terceros; estilo oficial | [ADR-020](adr/ADR-020-formato-y-analisis-estatico.md) |
| Los tests unitarios mantienen los nombres entre comillas invertidas aunque la guía de Android los desaconseja: se ejecutan en la JVM | Excepción justificada | [ADR-012](adr/ADR-012-librerias-de-tests-unitarios.md), [ADR-020](adr/ADR-020-formato-y-analisis-estatico.md) |
| Análisis estático solo con Android Lint (sin detekt ni otras herramientas). `:app` configura `lint { checkDependencies = true; warningsAsErrors = true }` con `abortOnError` por defecto; `:domain` aplica el plugin `com.android.lint`. Sin línea base | Oficial; cero avisos desde el principio | [ADR-020](adr/ADR-020-formato-y-analisis-estatico.md) |
| Se desactivan `GradleDependency`, `NewerVersionAvailable` y `AndroidGradlePluginVersion` en el bloque `lint {}` de `:app` | Las actualizaciones las decide ADR-016, no Lint | [ADR-016](adr/ADR-016-politica-de-parches-de-version.md), [ADR-020](adr/ADR-020-formato-y-analisis-estatico.md) |
| Otras desactivaciones globales solo en el bloque `lint {}` de `:app`, con comentario del motivo. Supresiones locales (`@SuppressLint("Id")`, `tools:ignore`) con comentario del motivo; nunca `"all"` | Supresiones justificadas y revisables | [ADR-020](adr/ADR-020-formato-y-analisis-estatico.md) |
| El developer ejecuta `./gradlew lint` en cada tarea y lo incluye en su informe. Si una actualización de AGP trae avisos nuevos, se corrigen o desactivan con motivo en la misma tarea | El reviewer no ejecuta Gradle | [ADR-020](adr/ADR-020-formato-y-analisis-estatico.md) |

## Build de release

| Regla | Motivo | ADR |
|-------|--------|-----|
| La release de `:app` se optimiza con `optimization { enable = true }` (DSL de AGP 9.3); debug no se optimiza. No se usan `isMinifyEnabled`, `isShrinkResources` ni `proguardFiles`, y no existe `app/proguard-rules.pro` (las reglas propias van solo en `keepRules/`) | Recomendación oficial; configuración mínima | [ADR-019](adr/ADR-019-build-de-release.md) |
| Reglas de conservación propias solo si la release falla, en `:app/src/main/keepRules/*.keep`, cada una con un comentario del motivo. Con el modo estricto, `-keep class A { <init>(); }` si hace falta el constructor | Máxima optimización; reglas justificadas | [ADR-017](adr/ADR-017-flags-de-gradle-properties.md), [ADR-019](adr/ADR-019-build-de-release.md) |
| Formato APK; sin distribución de momento. Distribuir requiere un ADR nuevo (canal y verificación de desarrolladores) | Sin Google Play; verificación obligatoria en 2027 | [ADR-019](adr/ADR-019-build-de-release.md) |
| La firma de release lee `keystore.properties` de la raíz si existe; si no existe, debug y tests funcionan y la release sale sin firmar | Credenciales fuera del build | [ADR-019](adr/ADR-019-build-de-release.md) |
| `.gitignore` excluye `keystore.properties`, `*.jks` y `*.keystore`. Ninguna clave ni contraseña entra en el repositorio. El developer nunca crea, lee ni sube claves | Seguridad de la clave | [ADR-019](adr/ADR-019-build-de-release.md) |
| `versionCode` sube en 1 por cada APK que salga del ordenador del usuario; `versionName` es la versión visible (la usa el User-Agent) | Actualizaciones instalables; trazabilidad | [ADR-007](adr/ADR-007-politica-de-red.md), [ADR-019](adr/ADR-019-build-de-release.md) |

## Selección de dependencias

| Regla | Motivo | ADR |
|-------|--------|-----|
| Se aplica a toda dependencia directa (librerías y plugins de Gradle), además de la regla de compatibilidad de "Build y versiones" | Alcance del criterio | [ADR-013](adr/ADR-013-criterio-de-seleccion-de-dependencias.md) |
| Preferencia: stdlib de Kotlin, Android SDK, AndroidX, Google, JetBrains y especificaciones estándar de Java | Evitar terceros (criterio del usuario) | [ADR-013](adr/ADR-013-criterio-de-seleccion-de-dependencias.md) |
| Una librería de terceros solo entra si se necesita para un caso real **y** no hay alternativa oficial razonable o es estándar de facto (la cita la documentación oficial de Android o la usan los ejemplos oficiales de Google) | Nada "por si acaso"; nada poco contrastado | [ADR-013](adr/ADR-013-criterio-de-seleccion-de-dependencias.md) |
| Mantenimiento: versión o actividad en los últimos 12 meses, salvo librerías estables que la documentación oficial siga usando (JUnit 4, `javax.inject`) | Evitar dependencias abandonadas | [ADR-013](adr/ADR-013-criterio-de-seleccion-de-dependencias.md) |
| Licencia: lo que llega a la app (`implementation`, `api`), solo permisiva (Apache 2.0, MIT, BSD); lo de tests o compilación, código abierto | Reutilización de la base en empresas | [ADR-013](adr/ADR-013-criterio-de-seleccion-de-dependencias.md) |

## Módulos y dependencias

| Regla | Motivo | ADR |
|-------|--------|-----|
| Solo existen los módulos `:app`, `:presentation`, `:domain` y `:data`. No se crean módulos nuevos sin un ADR | Estructura acordada | [ADR-003](adr/ADR-003-modulos-y-capas.md) |
| `:domain` no depende de Android, de otros módulos del proyecto ni de librerías de red o HTML. Solo de la stdlib, `kotlinx-coroutines-core` y `javax.inject:javax.inject:1` | Dominio puro y testeable en JVM | [ADR-003](adr/ADR-003-modulos-y-capas.md), [ADR-009](adr/ADR-009-anotaciones-inyeccion-en-domain.md) |
| En `:domain` la única anotación de inyección permitida es `javax.inject.Inject`, en constructores de casos de uso. Nada de `@Singleton`, `@Qualifier`, `Provider`, ni anotaciones de Dagger o Hilt. `:domain` no aplica KSP ni compilador de Dagger/Hilt | Dependencia mínima y estándar; el ámbito y la configuración viven en los `@Module` | [ADR-009](adr/ADR-009-anotaciones-inyeccion-en-domain.md) |
| `:presentation` depende solo de `:domain` | La UI no puede acceder a red ni parseo | [ADR-003](adr/ADR-003-modulos-y-capas.md) |
| `:data` depende solo de `:domain` | Sin dependencias hacia arriba | [ADR-003](adr/ADR-003-modulos-y-capas.md) |
| `:data` es una librería Android (`com.android.library`, Kotlin integrado). `:domain` es el único módulo Kotlin/JVM | Hilt estándar y Room futuro en `:data`; dominio puro | [ADR-010](adr/ADR-010-data-como-libreria-android.md), [ADR-003](adr/ADR-003-modulos-y-capas.md) |
| En `:data` no se importa nada de `android.*` ni de `androidx.*`, salvo lo que autorice un ADR aceptado. Se permiten `dagger.*` y `javax.inject.*` (Hilt) | Repositorios y parsers probables en la JVM sin dobles de Android | [ADR-010](adr/ADR-010-data-como-libreria-android.md), [ADR-008](adr/ADR-008-inyeccion-de-dependencias.md) |
| `:app` es el punto de entrada y la raíz del grafo de Hilt. No contiene pantallas, lógica de negocio, parseo ni `@Module` de red o datos (cada módulo declara sus conexiones). Única excepción: `AppInfoModule` (`com.javiervav.librarycatalog.di`), que solo aporta `AppInfo` (datos de plataforma que `:data` no puede leer; `contracts.md`, sección 4) | Punto de entrada limpio | [ADR-003](adr/ADR-003-modulos-y-capas.md), [ADR-008](adr/ADR-008-inyeccion-de-dependencias.md), [ADR-010](adr/ADR-010-data-como-libreria-android.md) |
| Dependencias entre módulos con `implementation`. `api` solo con justificación | Exponer lo mínimo | [ADR-003](adr/ADR-003-modulos-y-capas.md) |
| Paquetes: `:app` en la raíz `com.javiervav.librarycatalog`, con `namespace` igual a su `applicationId`: `LibraryCatalogApplication` (la clase `Application`, `@HiltAndroidApp`) y `MainActivity` en la raíz, y sus subpaquetes colgando de ella (`di`). El tema está en `:presentation` (`presentation.theme`), no en `:app`. `:presentation`, `:domain` y `:data` en `com.javiervav.librarycatalog.{presentation,domain,data}`, con `namespace` igual al paquete en los módulos Android | Coherencia; recomendación oficial de Android (`namespace` = `applicationId` = paquete base) | [ADR-003](adr/ADR-003-modulos-y-capas.md), [ADR-028](adr/ADR-028-paquete-raiz-de-app.md) |

## Capas y responsabilidades

| Regla | Motivo | ADR |
|-------|--------|-----|
| Los ViewModels viven en `:presentation` y reciben **solo casos de uso** en su constructor | Regla estricta acordada; homogeneidad | [ADR-003](adr/ADR-003-modulos-y-capas.md) |
| Un caso de uso por operación de negocio, en `:domain` | Patrón homogéneo desde la v1 | [ADR-003](adr/ADR-003-modulos-y-capas.md) |
| Los casos de uso dependen de interfaces de repositorio, nunca de implementaciones | Inversión de dependencias | [ADR-003](adr/ADR-003-modulos-y-capas.md) |
| Caché, combinación de fuentes y limitación de peticiones viven en `:data`, no en casos de uso ni ViewModels | Responsabilidad de la capa de datos | [ADR-003](adr/ADR-003-modulos-y-capas.md) |

## Capa de UI (MVI)

| Regla | Motivo | ADR |
|-------|--------|-----|
| Todo ViewModel de pantalla extiende `MviViewModel<State, Event, Mutation>` (`presentation/mvi/`) | Forma homogénea; el compilador obliga a pasar por el reducer | [ADR-004](adr/ADR-004-gestion-de-estado-ui-mvi.md) |
| Lo que envía la UI es `<Pantalla>UIEvent` (`sealed interface`). Lo que recibe el reducer es `<Pantalla>Mutation` (`sealed interface`). Solo el ViewModel de su pantalla crea `Mutation` | Separar la intención del usuario de los cambios de estado | [ADR-004](adr/ADR-004-gestion-de-estado-ui-mvi.md), [ADR-022](adr/ADR-022-modelos-de-ui-propios.md) |
| El reducer es `internal fun reduce(state, mutation): <Pantalla>UIState`, puro y exhaustivo (`when` sin `else`): sin corrutinas, E/S, casos de uso, reloj ni aleatoriedad | Lógica de estado determinista y testeable en JVM | [ADR-004](adr/ADR-004-gestion-de-estado-ui-mvi.md) |
| Ningún tipo de `:domain` aparece en `UIState`, `UIModel` ni callbacks de pantalla (tampoco `BookId` ni `CatalogError`; los identificadores van como `String`). La `Mutation` lleva datos de dominio y el reducer los convierte con `toUIModel()`. Los `UIModel` llevan datos estructurados, no textos: los textos salen de `strings.xml` en los composables. Un `UIModel` que usan dos o más pantallas vive en `presentation/common/` | Modelos propios por capa; reglas de presentación probadas como funciones puras | [ADR-022](adr/ADR-022-modelos-de-ui-propios.md) |
| Cada `UIMapper` tiene su test unitario (una prueba por regla); los tests del reducer comprueban transiciones, no reglas de formato | Separación de responsabilidades en los tests | [ADR-012](adr/ADR-012-librerias-de-tests-unitarios.md), [ADR-022](adr/ADR-022-modelos-de-ui-propios.md) |
| Todo cambio de estado pasa por `mutate`. La API pública del ViewModel se limita a `state` y `onEvent` | Una única vía de cambio de estado | [ADR-004](adr/ADR-004-gestion-de-estado-ui-mvi.md) |
| No hay canal de efectos (`Channel`, `SharedFlow` de efectos). Los mensajes transitorios son campos del `UIState` y se limpian con un `UIEvent` de confirmación | Guía de Google: los eventos del ViewModel son estado | [ADR-004](adr/ADR-004-gestion-de-estado-ui-mvi.md) |
| La navegación iniciada por el usuario son callbacks de la pantalla (`onBookClick`), no `UIEvent` | La navegación es lógica de UI | [ADR-004](adr/ADR-004-gestion-de-estado-ui-mvi.md) |
| Cada pantalla tiene un composable con estado (obtiene el ViewModel y recoge `state` con `collectAsStateWithLifecycle()`) y uno sin estado (`state`, `onEvent` y callbacks de navegación) | Pantallas previsualizables y sin acoplamiento al ViewModel | [ADR-004](adr/ADR-004-gestion-de-estado-ui-mvi.md) |
| El ViewModel no se pasa a composables hijos. Solo el composable sin estado de nivel de pantalla recibe `onEvent`. Los hijos reciben lambdas individuales `on` + verbo + objetivo y no conocen el `UIEvent` | Componentes reutilizables (guía de Google) | [ADR-004](adr/ADR-004-gestion-de-estado-ui-mvi.md) |
| El ViewModel decide en `onEvent`, leyendo `state.value`, si una petición procede (por ejemplo, ignora `LoadNextPage` si ya hay una carga en curso o no quedan páginas). Una operación que sustituye a otra cancela el `Job` anterior | Evitar peticiones duplicadas o resultados obsoletos | [ADR-004](adr/ADR-004-gestion-de-estado-ui-mvi.md) |
| Sin aviso de espera larga ni botón "Cancelar" en la v1: mientras se carga se muestra el esqueleto hasta la respuesta o el error de red. Una petición en curso se cancela al lanzar otra búsqueda o al salir de la pantalla (la entrada sale de la pila y se elimina su ViewModel). No se añaden temporizadores en ViewModels ni en la UI | Simplicidad en una app personal (decidido el 2026-12-07, `open-questions.md`) | [ADR-004](adr/ADR-004-gestion-de-estado-ui-mvi.md), [ADR-007](adr/ADR-007-politica-de-red.md), [ADR-015](adr/ADR-015-libreria-de-navegacion.md) |
| Los campos de texto usan `TextFieldState` creado en la UI con `rememberTextFieldState()`; no se usan campos basados en `String` (`value`/`onValueChange`) ni se guarda `TextFieldState` en el ViewModel. El ViewModel recibe el texto en el `UIEvent` que lo envía (`Search(query)`) y vuelve a validarlo. Un campo que necesite lógica de negocio mientras se escribe requiere un ADR nuevo | API `state` + `onEvent` intacta; el texto sobrevive a rotación y cierre del proceso. Desde Compose 1.13, el `BasicTextField` basado en valor y el `TextField` de Material 2 están obsoletos | [ADR-024](adr/ADR-024-texto-de-busqueda-en-la-ui.md), [ADR-004](adr/ADR-004-gestion-de-estado-ui-mvi.md), [ADR-002](adr/ADR-002-versiones-base-toolchain.md) |

## Recursos gráficos (iconos)

Reglas decididas por el usuario el 2026-12-09, sin ADR propio: no cambian versiones,
dependencias, contratos ni ADRs aceptados (CLAUDE.md, "Single channel and decision
classes"). Palabras del usuario: "no tiene sentido hacer los iconos 'a mano', quiero
meter un svg o lo que corresponda dentro del proyecto". Origen: en el bloque de búsqueda
y resultados, la lupa dibujada en código con `ImageVector.Builder` + `addPathNodes` se
veía mal en un dispositivo porque las banderas de los arcos SVG se interpretaban mal; el
commit `26848e7` la sustituyó por ficheros XML. La acreditación de los iconos de terceros
la decidió el usuario el mismo día, opción (a) de `open-questions.md` (entrada del
2026-12-09 sobre la licencia de los iconos), con sus palabras: "Opción (a), y que el
developer commitee los documentos". Tampoco tiene ADR propio: no añade dependencias ni
cambia contratos. La pantalla de licencias dentro de la app queda aplazada al ADR de
distribución que exige [ADR-019](adr/ADR-019-build-de-release.md).

Nombre del fichero: `THIRD_PARTY_NOTICES.md`, no `NOTICE`. En la licencia Apache 2.0
(sección 4(d)) un fichero `NOTICE` tiene un significado concreto: es el aviso propio de
una obra, que quien la redistribuya debe conservar. El repositorio no publica un `NOTICE`
propio y el de origen (`google/material-design-icons`) no tiene ninguno, así que usar ese
nombre confundiría. `THIRD_PARTY_NOTICES` dice lo que contiene (solo avisos de terceros)
y `.md` hace que GitHub lo muestre con formato.

| Regla | Motivo | ADR |
|-------|--------|-----|
| Todo icono es un fichero de recurso Vector Drawable XML (`res/drawable/ic_<nombre>.xml`) del módulo que lo usa (hoy `:presentation`). Nunca se dibuja en código: ni `ImageVector.Builder`, ni `addPathNodes`, ni `PathParser` ni `Canvas` con trazados escritos a mano | Decisión del usuario (2026-12-09): un icono dibujado a mano en código se veía mal en un dispositivo; un recurso se revisa como fichero y se pinta con el motor estándar | [ADR-003](adr/ADR-003-modulos-y-capas.md) (recursos en el módulo de la UI) |
| En Compose se cargan con `ImageVector.vectorResource(R.drawable.ic_<nombre>)` o `painterResource(R.drawable.ic_<nombre>)` y se colorean desde Compose (`tint` de `Icon`, con colores del tema). El color del XML no decide el color visible | Los colores salen del tema (diseño aprobado), no del recurso | [ADR-004](adr/ADR-004-gestion-de-estado-ui-mvi.md) (composables sin estado) |
| No se añade `androidx.compose.material:material-icons-extended`, `material-icons-core` ni ninguna otra librería o plugin de iconos sin un ADR aceptado. Los iconos de un juego externo (por ejemplo, Material Icons, Apache 2.0) se copian como ficheros XML | Sin dependencias nuevas sin ADR; el juego extendido es grande y no hace falta para cinco iconos | [ADR-013](adr/ADR-013-criterio-de-seleccion-de-dependencias.md) |
| El `android:pathData` de un icono procedente de SVG no usa comandos de arco (`A`/`a`): los arcos se convierten a curvas Bézier cúbicas (`C`/`c`) y la geometría se comprueba contra el original (el mockup aprobado o el SVG de origen). Un icono que traiga arcos se convierte antes de añadirlo | Las banderas de arco (`large-arc`, `sweep`), que el SVG permite escribir juntas y sin separadores, causaron el fallo de dibujo. Precaución: no se ha verificado que el analizador de los XML de Android falle con ellas, pero evitarlas elimina el riesgo | Decisión del usuario, 2026-12-09 |
| Todo recurso de terceros copiado en el repositorio (hoy, los iconos de Material Icons) tiene una entrada en `THIRD_PARTY_NOTICES.md`, en la raíz del repositorio. Cada entrada indica: recurso (ruta del fichero en el repositorio), origen (proyecto, autor y nombre y estilo del recurso de origen), licencia, enlace (al fichero de origen y a la licencia) y si está modificado (`no` o `sí: <qué se cambió>`). El fichero incluye al final el texto completo de cada licencia citada, copiado sin cambios de su fuente oficial (Apache 2.0: `https://www.apache.org/licenses/LICENSE-2.0.txt`) | Apache 2.0, sección 4(a): quien redistribuye la obra o un derivado entrega una copia de la licencia; publicar el repositorio cuenta como redistribución (supuesto, no asesoramiento legal) | Decisión del usuario, 2026-12-09 (`open-questions.md`, opción (a)) |
| Cada XML de icono de terceros empieza, antes de `<vector>`, con un comentario en inglés que indica origen (proyecto, nombre y estilo del icono, ruta del SVG de origen), licencia (`Apache License 2.0` y su enlace), cambios (`Modified: converted from SVG to Android Vector Drawable; geometry unchanged.` y, si se convirtieron arcos, `Arcs converted to cubic Bezier curves.`) y una remisión a `THIRD_PARTY_NOTICES.md`. Sin `--` dentro del comentario (no es XML válido) | Apache 2.0, sección 4(b): los ficheros modificados indican de forma visible que se cambiaron; el origen queda junto al recurso | Decisión del usuario, 2026-12-09 (`open-questions.md`, opción (a)) |
| Al añadir, sustituir, modificar o borrar un icono u otro recurso de terceros, el mismo commit actualiza su comentario de origen y su entrada en `THIRD_PARTY_NOTICES.md` (y añade el texto de una licencia nueva si aparece). Un recurso propio, no copiado de terceros, no lleva entrada | Que el aviso no se quede atrás respecto a los recursos | Decisión del usuario, 2026-12-09 (`open-questions.md`, opción (a)) |
| No hay pantalla de licencias en la app mientras no se distribuya. Se decidirá en el ADR de distribución que exige ADR-019; una librería para esa pantalla (por ejemplo, AboutLibraries o la de Google Play services) requiere ADR | Hoy no hay distribución del APK; sin dependencias nuevas sin ADR | [ADR-019](adr/ADR-019-build-de-release.md), [ADR-013](adr/ADR-013-criterio-de-seleccion-de-dependencias.md) |

## Navegación

| Regla | Motivo | ADR |
|-------|--------|-----|
| Navegación con Navigation 3 (`navigation3-runtime`, `navigation3-ui`). No se usa Navigation Compose | Navigation Compose en modo mantenimiento | [ADR-015](adr/ADR-015-libreria-de-navegacion.md) |
| Todo el código de navegación vive en `:presentation`, paquete `navigation`: `AppNavKey` (`sealed interface AppNavKey : NavKey`, una clave `@Serializable` por destino) y `AppNavigation` (pila, `NavDisplay` y entradas). `:app` solo llama a `AppNavigation()` | Un único punto de navegación | [ADR-015](adr/ADR-015-libreria-de-navegacion.md) |
| La pila se crea con `rememberNavBackStack`; `NavDisplay` usa `rememberSaveableStateHolderNavEntryDecorator()` y `rememberViewModelStoreNavEntryDecorator()` | Pila que sobrevive al cierre del proceso; un ViewModel por entrada | [ADR-015](adr/ADR-015-libreria-de-navegacion.md) |
| Las claves llevan identificadores de tipo simple (`String`); la entrada los convierte a tipos de dominio (`BookId(key.bookId)`). `:domain` no usa `kotlinx-serialization` | `:domain` puro | [ADR-009](adr/ADR-009-anotaciones-inyeccion-en-domain.md), [ADR-015](adr/ADR-015-libreria-de-navegacion.md) |
| Las pantallas no reciben la pila: reciben callbacks (`onBookClick`, `onBack`) y `AppNavigation` añade o quita claves. Ningún ViewModel navega ni recibe la pila | Navegación por callbacks | [ADR-004](adr/ADR-004-gestion-de-estado-ui-mvi.md), [ADR-015](adr/ADR-015-libreria-de-navegacion.md) |
| Un ViewModel que necesita un argumento de navegación lo recibe por constructor con inyección asistida: `@HiltViewModel(assistedFactory = <VM>.Factory::class)`, `@AssistedInject constructor(@Assisted …)` y una interfaz `@AssistedFactory` anidada `Factory`. La entrada lo obtiene con `hiltViewModel<VM, VM.Factory> { it.create(…) }` | Receta oficial; no existe un ViewModel sin su argumento | [ADR-008](adr/ADR-008-inyeccion-de-dependencias.md), [ADR-015](adr/ADR-015-libreria-de-navegacion.md) |
| Transiciones de `NavDisplay`: `transitionSpec` y `popTransitionSpec` por defecto; `predictivePopTransitionSpec` devuelve lo mismo que `defaultPopTransitionSpec()` (mismo fundido con la flecha y con el atrás del sistema, sin la reducción por defecto). Sin escribir el fundido a mano, sin metadatos de transición por entrada y sin `SharedTransitionLayout` | Decisión del usuario, sin ADR (`open-questions.md`, 2026-12-09; `navigation.md`, sección 4) | [ADR-015](adr/ADR-015-libreria-de-navegacion.md) |
| No se usa `SavedStateHandle` para leer argumentos de navegación | Argumentos tipados y comprobados al compilar | [ADR-015](adr/ADR-015-libreria-de-navegacion.md) |
| La posición de una lista se guarda con `rememberLazyListState()` dentro de la entrada de su pantalla, nunca fuera de `NavDisplay` | Conservar la posición al volver desde otra pantalla y al rotar, mediante el decorador de estado guardable de la entrada (decidido el 2026-12-07, `open-questions.md`, pregunta 17(c)) | [ADR-015](adr/ADR-015-libreria-de-navegacion.md) |
| Los elementos de una `LazyColumn` llevan una clave estable (`key = { it.id }`, con el `id` de tipo `String` del `UIModel`) | Compose recoloca la posición correctamente al recuperar el estado | [ADR-004](adr/ADR-004-gestion-de-estado-ui-mvi.md), [ADR-015](adr/ADR-015-libreria-de-navegacion.md), [ADR-022](adr/ADR-022-modelos-de-ui-propios.md) |
| El `UIState` de las pantallas no se guarda para el cierre del proceso (sin `SavedStateHandle`): tras un cierre en segundo plano, la búsqueda vuelve al estado inicial; solo se conserva el estado guardable de la UI (texto del campo, posición). Si la ficha estaba abierta, se vuelve a cargar. Guardar estado de pantalla para el cierre del proceso requiere un ADR nuevo | Ninguna petición automática a `opac-search.pl`; simplicidad; sin caché | [ADR-025](adr/ADR-025-estado-tras-cierre-del-proceso.md), [ADR-004](adr/ADR-004-gestion-de-estado-ui-mvi.md), [ADR-007](adr/ADR-007-politica-de-red.md) |

## Paginación

| Regla | Motivo | ADR |
|-------|--------|-----|
| Paginación manual; no se usa Paging 3. Añadirla requiere un ADR | Coherencia con MVI, `Outcome` y `:domain` puro | [ADR-014](adr/ADR-014-paginacion-de-resultados.md) |
| Las páginas empiezan en 0; `:data` calcula `offset = page * 20` | Contrato de `contracts.md` | [ADR-014](adr/ADR-014-paginacion-de-resultados.md) |
| La lista acumulada, la página, `hasMore`, `totalCount`, la carga de la página siguiente y su error viven en el `UIState`. El reducer añade cada página al final, sin reordenar | Todo es estado (ADR-004) | [ADR-004](adr/ADR-004-gestion-de-estado-ui-mvi.md), [ADR-014](adr/ADR-014-paginacion-de-resultados.md) |
| La UI solo detecta el final: envía `LoadNextPage` cuando el último elemento visible está a 5 o menos del final | La decisión de cargar es del ViewModel | [ADR-014](adr/ADR-014-paginacion-de-resultados.md) |
| El ViewModel ignora `LoadNextPage` si hay una carga en curso, si `hasMore` es `false` o si la última carga falló; tras un fallo solo se reintenta con un evento explícito | Evitar cargas duplicadas y bucles de error | [ADR-004](adr/ADR-004-gestion-de-estado-ui-mvi.md), [ADR-014](adr/ADR-014-paginacion-de-resultados.md) |
| Un error al cargar la página siguiente conserva los resultados ya cargados | No perder lo que el usuario ya ve | [ADR-014](adr/ADR-014-paginacion-de-resultados.md) |
| Una búsqueda nueva cancela la carga en curso y reinicia lista, página, `hasMore`, `totalCount` y errores | Estado coherente con la consulta actual | [ADR-004](adr/ADR-004-gestion-de-estado-ui-mvi.md), [ADR-014](adr/ADR-014-paginacion-de-resultados.md) |

## Capa de datos

| Regla | Motivo | ADR |
|-------|--------|-----|
| Las fuentes de datos son `internal` en `:data` y solo las usan los repositorios del módulo | Ocultar detalles de implementación | [ADR-003](adr/ADR-003-modulos-y-capas.md) |
| Cada fuente de datos trabaja con un único origen y se define como interfaz `internal` más implementación | Responsabilidad única; tests con fakes | [ADR-003](adr/ADR-003-modulos-y-capas.md) |
| Los repositorios reciben sus fuentes de datos por constructor | Inyección y testabilidad | [ADR-003](adr/ADR-003-modulos-y-capas.md) |
| Los modelos internos de las fuentes de datos no salen de `:data`. El repositorio los convierte a modelos de `:domain` | El formato del OPAC no se filtra al resto de la app | [ADR-003](adr/ADR-003-modulos-y-capas.md) |
| El parseo HTML vive solo en la fuente de datos remota | Un cambio de plantilla del OPAC afecta a un solo punto | [ADR-001](adr/ADR-001-fuente-de-datos-catalogo.md) |
| Un HTML con estructura inesperada se traduce en un error de dominio visible y reintentable, nunca en un crash | Robustez ante cambios de la fuente | [ADR-001](adr/ADR-001-fuente-de-datos-catalogo.md) |
| Las peticiones al OPAC se hacen solo como respuesta a una acción del usuario: nunca en segundo plano, precargadas ni masivas | Riesgo aceptado del `Disallow` de `opac-search.pl` | [ADR-001](adr/ADR-001-fuente-de-datos-catalogo.md) |
| La búsqueda se pide con `idx=` vacío (palabra clave), como la web; no se envía `idx=ti` ni se omite `idx` | La app encuentra lo mismo que la web con el mismo texto; el HTML de resultados no depende de `idx` | [ADR-032](adr/ADR-032-busqueda-por-palabra-clave.md) |
| Cliente HTTP: OkHttp 5.5.1. Parseo: jsoup 1.24.1. No se usan otras librerías de red o HTML (Ktor, Retrofit, Ksoup, `Jsoup.connect`, `HttpURLConnection`) | Compatibilidad verificada con la base de Kotlin (revisada con 2.4.21 en ADR-006); red y parseo separados | [ADR-005](adr/ADR-005-cliente-http-y-parseo-html.md), [ADR-006](adr/ADR-006-version-kotlin-agp.md) |
| `:app` activa `isCoreLibraryDesugaringEnabled` con `desugar_jdk_libs_nio` 2.1.5 | Requisito de jsoup en Android | [ADR-005](adr/ADR-005-cliente-http-y-parseo-html.md) |
| Un único `OkHttpClient` para toda la app, creado con `@Provides @Singleton` en el `@Module` de `:data`. User-Agent e idioma se configuran solo en él, con interceptores (ADR-007); los timeouts son los de OkHttp por defecto (ADR-023) | Reutilizar conexiones y aplicar la política de red en un único punto | [ADR-005](adr/ADR-005-cliente-http-y-parseo-html.md), [ADR-007](adr/ADR-007-politica-de-red.md), [ADR-008](adr/ADR-008-inyeccion-de-dependencias.md), [ADR-023](adr/ADR-023-timeouts-por-defecto.md) |
| Las peticiones se hacen con el envoltorio `internal suspend fun Call.await()` (`suspendCancellableCoroutine`). Al cancelar la corrutina se cancela la `Call` | Cancelación real, por ejemplo cuando una búsqueda nueva sustituye a otra | [ADR-005](adr/ADR-005-cliente-http-y-parseo-html.md) |
| La infraestructura de OkHttp común a todas las fuentes remotas (interceptores del `OkHttpClient` único y `Call.await()`) vive en `data.network`, toda `internal`. `data.network` no conoce fuentes de datos, parsers ni DTO; las fuentes remotas (`data.datasource.remote`) la usan, nunca al revés (decidido el 2026-12-08, `contracts.md`, sección 1) | Un único sitio para la política de red, separado de cada fuente | [ADR-003](adr/ADR-003-modulos-y-capas.md), [ADR-005](adr/ADR-005-cliente-http-y-parseo-html.md), [ADR-007](adr/ADR-007-politica-de-red.md) |
| Los parsers son funciones `internal` puras de `String` (HTML) a modelos de `model/`. No hacen red, y la descarga no parsea | Probar la parte frágil sin red | [ADR-005](adr/ADR-005-cliente-http-y-parseo-html.md) |
| Una ficha se parsea siempre con `parseBookDetail`, también cuando llega desde una búsqueda con un único resultado; no hay parser parcial de ficha. La pertenencia a la biblioteca objetivo (nombre en una única constante `internal`) y la regla "ejemplar disponible" se definen una sola vez y las usan `BookDetailDto.toModel()`, `ItemDto.toModel()` y `BookDetailDto.toSearchResultDto()`. "Ejemplar disponible" (`ItemDto.isAvailable()`) es `InStock` **y** `available` a la vez; `ItemDto.toModel()` da `CopyStatusModel.Available` solo a través de ella, sin repetir la condición (regla provisional, decidida por el usuario el 2026-12-09, `contracts.md`, sección 4). Un ejemplar no disponible es `CheckedOut(dueDate)` si y solo si `statusClass == "checkedout"` (`dueDate` en blanco = `null`); el resto es `Unavailable(statusLabel)`, con el texto de reserva "No disponible" (una única constante `internal` de `data.model`) si `statusLabel` falta o está en blanco (provisional, decidido por el usuario el 2026-12-09, `contracts.md`, sección 4). Una ficha sin `biblionumber` es `SourceException` aunque tenga título | La lista y la ficha no pueden discrepar sobre la disponibilidad | [ADR-030](adr/ADR-030-busqueda-con-un-unico-resultado.md) |
| El parseo se ejecuta en un `CoroutineDispatcher` recibido por constructor, nunca en el hilo principal | Rendimiento y testabilidad | [ADR-005](adr/ADR-005-cliente-http-y-parseo-html.md) |
| `IOException` es un error de red. Una respuesta HTTP que no sea 2xx o un HTML inesperado es un error de la fuente. `CancellationException` se relanza siempre | Errores visibles y reintentables; cancelación correcta | [ADR-005](adr/ADR-005-cliente-http-y-parseo-html.md), [ADR-001](adr/ADR-001-fuente-de-datos-catalogo.md) |

## Errores

| Regla | Motivo | ADR |
|-------|--------|-----|
| Repositorios y casos de uso devuelven `Outcome<T, <Dominio>Error>` en toda operación que pueda fallar; no lanzan excepciones esperadas | El compilador obliga a tratar el error | [ADR-011](adr/ADR-011-modelo-de-errores.md) |
| Cada dominio define su error como `sealed interface <Dominio>Error` (`data object` / `data class`), nunca un `Throwable`. `Outcome` no conoce errores concretos. No se crea un error compartido entre dominios | Un error nuevo solo afecta a su dominio | [ADR-011](adr/ADR-011-modelo-de-errores.md) |
| Las excepciones se convierten en `Outcome` solo en los repositorios de `:data`, con una función auxiliar `internal`. Se relanza `CancellationException`; se capturan tipos concretos (`IOException` y la excepción `internal` de `:data` para HTTP no 2xx y HTML inesperado), nunca `Exception` ni `Throwable` | Un único punto de conversión; cancelación correcta | [ADR-011](adr/ADR-011-modelo-de-errores.md), [ADR-005](adr/ADR-005-cliente-http-y-parseo-html.md) |
| Las fuentes de datos pueden lanzar excepciones, pero no salen de `:data` | El resto de la app solo ve `Outcome` | [ADR-011](adr/ADR-011-modelo-de-errores.md) |
| No se usan `kotlin.Result` ni `runCatching` en `:domain` ni en `:data` | Error sin tipo; `runCatching` captura la cancelación | [ADR-011](adr/ADR-011-modelo-de-errores.md) |
| El ViewModel trata `Outcome` y los errores con `when` exhaustivo, sin `else`, y los convierte en `Mutation` | El compilador señala cada pantalla afectada por un error nuevo | [ADR-011](adr/ADR-011-modelo-de-errores.md), [ADR-004](adr/ADR-004-gestion-de-estado-ui-mvi.md) |
| Los selectores se basan en clases CSS, atributos `schema.org` y COinS antes que en textos visibles | Los textos dependen del idioma de la interfaz | [ADR-005](adr/ADR-005-cliente-http-y-parseo-html.md) |

## Política de red

| Regla | Motivo | ADR |
|-------|--------|-----|
| Todas las peticiones al OPAC llevan `language=es-ES`, añadido por un interceptor del `OkHttpClient` único. Nadie lo añade a mano en las URL | Textos de la interfaz del OPAC estables y en castellano | [ADR-007](adr/ADR-007-politica-de-red.md) |
| Todas las peticiones llevan el User-Agent `LibraryCatalog/{versionName} (Android {versión})`, sin contacto, fijado por un interceptor. No se imita a un navegador | Identificación honesta de la app ante el OPAC | [ADR-007](adr/ADR-007-politica-de-red.md) |
| Las dos versiones del User-Agent llegan a `:data` en `AppInfo` (`data class` pública de `data.di`), que aporta `:app`. El `@Provides` del `OkHttpClient` recibe `AppInfo` y compone la cadena en `:data`; ninguna otra clase de `:data` recibe `AppInfo`. No se usan `@Named` ni `String` sueltos para estos datos (decidido el 2026-12-08, `open-questions.md`, pregunta 29) | Contrato tipado entre módulos; `:data` sin `android.*`; el formato del User-Agent junto a la política de red | [ADR-007](adr/ADR-007-politica-de-red.md), [ADR-008](adr/ADR-008-inyeccion-de-dependencias.md), [ADR-010](adr/ADR-010-data-como-libreria-android.md) |
| El `OkHttpClient` no sigue redirecciones (`followRedirects(false)`). Toda respuesta 3xx es error de la fuente (`SourceException`), salvo en `search`: un 3xx cuyo `Location`, resuelto contra la URL pedida, apunta a `/cgi-bin/koha/opac-detail.pl` con `biblionumber` no vacío se trata pidiendo esa ficha por el camino normal de `getBookDetail` (con `language`) y devolviendo una página de un resultado (`hasNextPage = false`, `totalCount = 1`). El `biblionumber` es el de `Location` | La búsqueda siempre muestra una lista; cada petición lleva `language=es-ES` (los interceptores de aplicación no ven redirecciones) | [ADR-030](adr/ADR-030-busqueda-con-un-unico-resultado.md), [ADR-007](adr/ADR-007-politica-de-red.md) |
| No se configura ningún timeout en el `OkHttpClient` (ni `callTimeout` ni los de conexión, lectura y escritura): rigen los valores por defecto de OkHttp (10 s por fase, sin límite total) | Simplicidad; el usuario puede interrumpir cualquier espera | [ADR-023](adr/ADR-023-timeouts-por-defecto.md) |
| La app no reintenta peticiones por su cuenta (ni bucles ni librerías de reintento). Se mantiene `retryOnConnectionFailure` de OkHttp. Reintentar es siempre una acción del usuario | Una acción del usuario, una petición útil (ADR-001) | [ADR-007](adr/ADR-007-politica-de-red.md) |
| Sin cookies (`CookieJar.NO_COOKIES`) ni caché HTTP | Peticiones independientes; la spec excluye la caché | [ADR-007](adr/ADR-007-politica-de-red.md) |
| La búsqueda solo se lanza cuando el usuario la envía, nunca mientras escribe. Una búsqueda vacía o solo con espacios no llega a `:data` | Ninguna petición sin intención explícita del usuario | [ADR-007](adr/ADR-007-politica-de-red.md) |
| Los interceptores se prueban con tests unitarios sobre una cadena de OkHttp simulada, sin servidor ni peticiones reales | Probar la política sin red | [ADR-007](adr/ADR-007-politica-de-red.md) |

## Inyección de dependencias

| Regla | Motivo | ADR |
|-------|--------|-----|
| La inyección se hace con Hilt 2.61 y KSP 2.3.15 (versión de KSP en el `buildscript` raíz). No se usa kapt, ni inyección manual, ni otra librería de DI | Estándar de Google; grafo comprobado en compilación | [ADR-008](adr/ADR-008-inyeccion-de-dependencias.md), [ADR-006](adr/ADR-006-version-kotlin-agp.md) |
| `Application` con `@HiltAndroidApp` y `MainActivity` con `@AndroidEntryPoint`, en `:app`. `:app` no contiene `@Module` de red ni de datos. Su único `@Module` es `AppInfoModule` (`internal`, `@InstallIn(SingletonComponent::class)`, en `com.javiervav.librarycatalog.di`, ADR-028), con un solo `@Provides` de `AppInfo` (`versionName` de `PackageManager` y `Build.VERSION.RELEASE`), sin `@Singleton` y sin nada de red | `:app` es la raíz del grafo, no el sitio de las conexiones; aporta solo lo que exige `android.*` | [ADR-008](adr/ADR-008-inyeccion-de-dependencias.md), [ADR-010](adr/ADR-010-data-como-libreria-android.md) |
| Los ViewModels llevan `@HiltViewModel` y `@Inject constructor`, y el composable con estado los obtiene con `hiltViewModel()` de `androidx.hilt:hilt-lifecycle-viewmodel-compose`. No se usa `hilt-navigation-compose` | Forma actual, sin dependencia de la navegación | [ADR-008](adr/ADR-008-inyeccion-de-dependencias.md), [ADR-004](adr/ADR-004-gestion-de-estado-ui-mvi.md) |
| Cada `@Module` es `internal`, lleva `@InstallIn` y vive en el módulo Gradle cuyas clases conecta. Las interfaces se enlazan con `@Binds`; `@Provides` solo para tipos que no se pueden anotar (por ejemplo, `OkHttpClient` o dispatchers) | Buena práctica de visibilidad de Dagger; las clases `internal` siguen ocultas | [ADR-008](adr/ADR-008-inyeccion-de-dependencias.md) |
| Ni las clases con `@Inject` ni sus constructores ni lo que Hilt inyecta son `private` | Dagger 2.61 rechaza clases y miembros `private` de Kotlin | [ADR-008](adr/ADR-008-inyeccion-de-dependencias.md) |
| Los dispatchers no se fijan en el código: se inyectan con un calificador `@Qualifier` (`javax.inject`) por dispatcher, definido en `:data`. El parseo usa `Dispatchers.Default` | Guía de Google (inyectar dispatchers); tests deterministas | [ADR-008](adr/ADR-008-inyeccion-de-dependencias.md) |
| Los tests unitarios no usan Hilt: construyen las clases por constructor con fakes | Tests rápidos y en JVM | [ADR-008](adr/ADR-008-inyeccion-de-dependencias.md) |

## Nombres

| Regla | Motivo | ADR |
|-------|--------|-----|
| Fuentes de datos: `<Dato><Remote\|Local>DataSource`, por ejemplo `CatalogRemoteDataSource` | Convención de Google | [ADR-003](adr/ADR-003-modulos-y-capas.md) |
| Implementaciones de interfaces: prefijo descriptivo o `Default`, por ejemplo `DefaultCatalogRepository` | Convención de Google | [ADR-003](adr/ADR-003-modulos-y-capas.md) |
| Dobles de test: `Fake<Interfaz>`, por ejemplo `FakeCatalogRemoteDataSource` | Preferir fakes a mocks | [ADR-003](adr/ADR-003-modulos-y-capas.md), [ADR-012](adr/ADR-012-librerias-de-tests-unitarios.md) |
| Datos de prueba: funciones con parámetros por defecto y prefijo `a`/`an`, con el nombre del tipo, por ejemplo `aBookSummaryModel(title = …)` | Escenarios legibles; no se confunden con funciones `get…` del código real | [ADR-012](adr/ADR-012-librerias-de-tests-unitarios.md), [ADR-022](adr/ADR-022-modelos-de-ui-propios.md) |
| Nombres de test con comillas invertidas que describen el comportamiento, por ejemplo ``fun `skips a result without title`()`` | Legibilidad del informe de tests | [ADR-012](adr/ADR-012-librerias-de-tests-unitarios.md) |
| Por pantalla, un paquete `presentation/<pantalla>/` con siete ficheros: `<Pantalla>Screen.kt`, `<Pantalla>ViewModel.kt`, `<Pantalla>UIState.kt` (estado y `UIModel` de la pantalla), `<Pantalla>UIEvent.kt`, `<Pantalla>Mutation.kt`, `<Pantalla>Reducer.kt` y `<Pantalla>UIMapper.kt` | Un fichero por pieza, según la convención de nombres de Kotlin | [ADR-004](adr/ADR-004-gestion-de-estado-ui-mvi.md), [ADR-022](adr/ADR-022-modelos-de-ui-propios.md) |
| Visibilidad: `UIState`, `UIModel`, `UIEvent`, `Mutation` y ViewModel públicos; el reducer y los `UIMapper` `internal` | `Mutation` pública por la restricción de Kotlin con supertipos genéricos; `UIModel` público por formar parte de `UIState` | [ADR-004](adr/ADR-004-gestion-de-estado-ui-mvi.md), [ADR-022](adr/ADR-022-modelos-de-ui-propios.md) |
| Nombres de modelos por capa: `<Fuente>Dto` en `:data` (`internal`); `<Concepto>Model` en los tipos de datos de `:domain` (`BookSummaryModel`), sin sufijo en `BookId`, `CatalogError`, `Outcome`, repositorios y casos de uso; `<Concepto>UIModel` en `:presentation` | Uniformidad entre capas | [ADR-022](adr/ADR-022-modelos-de-ui-propios.md) |
| "UI" va en mayúsculas en todos los nombres del proyecto (`SearchUIState`, `SearchUIEvent`, `BookSummaryUIModel`, `SearchUIMapper`), según la guía de Kotlin para acrónimos de dos letras. Las APIs externas conservan sus nombres (`collectAsStateWithLifecycle`, `androidx.compose.ui`) | Un solo estilo en el proyecto | [ADR-022](adr/ADR-022-modelos-de-ui-propios.md) |
| Funciones de conversión: extensiones `internal` y puras con el nombre del sufijo de destino: `toModel()` en `:data` (paquete `data.model`) y `toUIModel()` en `:presentation` (`<Pantalla>UIMapper.kt` o `common/`) | El nombre de la función se lee igual que el tipo que devuelve | [ADR-022](adr/ADR-022-modelos-de-ui-propios.md) |
| Los composables se nombran por lo que pintan, sin sufijo `UI` (`BookCard`, `CopyCard`, `ErrorContent`) | No confundirlos con los `UIModel` | [ADR-022](adr/ADR-022-modelos-de-ui-propios.md) |

## Tests

| Regla | Motivo | ADR |
|-------|--------|-----|
| Tests unitarios en el `src/test` de cada módulo. Los de `:domain` y `:data` son tests locales en la JVM; los de `:data` no usan dobles del framework de Android ni `unitTests.returnDefaultValues` | Rapidez y aislamiento | [ADR-003](adr/ADR-003-modulos-y-capas.md), [ADR-010](adr/ADR-010-data-como-libreria-android.md) |
| Ningún test hace peticiones reales al OPAC. El parseo se prueba con HTML de ejemplo | Determinismo y respeto a la fuente | [ADR-001](adr/ADR-001-fuente-de-datos-catalogo.md), [ADR-003](adr/ADR-003-modulos-y-capas.md) |
| Cada reducer se prueba transición a transición como función pura, sin corrutinas | Es donde vive la lógica de estado | [ADR-004](adr/ADR-004-gestion-de-estado-ui-mvi.md) |
| Cada ViewModel se prueba con el flujo de `UIEvent` a `state`, con casos de uso reales sobre repositorios *fake* y `kotlinx-coroutines-test` (sustituyendo `Dispatchers.Main`). El reducer no se sustituye | Probar el comportamiento completo, no la secuencia interna de `Mutation` | [ADR-004](adr/ADR-004-gestion-de-estado-ui-mvi.md) |
| Los parsers se prueban con copias de páginas reales del OPAC en `:data/src/test/resources` y con casos de HTML incompleto o vacío. No se usa un servidor HTTP simulado | Detectar cambios de plantilla o de versión de jsoup | [ADR-005](adr/ADR-005-cliente-http-y-parseo-html.md) |
| Las copias de páginas del OPAC las guarda el usuario desde su navegador; ni el developer ni el architect las descargan con herramientas | robots.txt veta `opac-search.pl` a agentes automáticos | [ADR-001](adr/ADR-001-fuente-de-datos-catalogo.md), [ADR-012](adr/ADR-012-librerias-de-tests-unitarios.md) |
| Framework: JUnit 4 (`junit:junit:4.13.2`). Anotaciones de `org.junit` (`Test`, `Rule`, `Before`…) | Estándar de Android; encaja con la futura fase de UI | [ADR-012](adr/ADR-012-librerias-de-tests-unitarios.md) |
| Aserciones: solo `kotlin.test` (`org.jetbrains.kotlin:kotlin-test-junit`, versión = Kotlin del catálogo). `assertIs<T>()` para comprobar `Outcome` y tipos `sealed`. No se usa `org.junit.Assert` | Aserciones tipadas; sin versión propia | [ADR-012](adr/ADR-012-librerias-de-tests-unitarios.md) |
| Sin librerías de terceros de test: ni Turbine, ni MockK, ni Mockito, ni Truth. Añadir una requiere ADR | Criterio del usuario; guías oficiales | [ADR-012](adr/ADR-012-librerias-de-tests-unitarios.md) |
| Los dobles de test son fakes escritos a mano que implementan la interfaz; no se usan mocks | Guía de Google: fakes preferidos; tests de comportamiento | [ADR-012](adr/ADR-012-librerias-de-tests-unitarios.md) |
| Los `StateFlow` se comprueban leyendo `state.value`; las corrutinas con `runTest` de `kotlinx-coroutines-test` | Guía oficial de tests de Flow | [ADR-004](adr/ADR-004-gestion-de-estado-ui-mvi.md), [ADR-012](adr/ADR-012-librerias-de-tests-unitarios.md) |
| `Dispatchers.Main` se sustituye con `MainDispatcherRule` (copiada de la guía oficial) en `:presentation/src/test` | Guía oficial de tests de corrutinas | [ADR-012](adr/ADR-012-librerias-de-tests-unitarios.md) |
| Fakes de las interfaces de `:domain` y datos de prueba de sus modelos: en `:domain/src/testFixtures/kotlin` (plugin `java-test-fixtures`). Se consumen con `testImplementation(testFixtures(project(":domain")))`. Los fakes de interfaces `internal` de `:data` van en `:data/src/test` | Un solo fake compartido; solución estándar de Gradle | [ADR-012](adr/ADR-012-librerias-de-tests-unitarios.md) |
