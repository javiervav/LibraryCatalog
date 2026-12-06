# Convenciones para developer y reviewer

Derived from: [ADR-001](adr/ADR-001-fuente-de-datos-catalogo.md), [ADR-002](adr/ADR-002-versiones-base-toolchain.md), [ADR-003](adr/ADR-003-modulos-y-capas.md), [ADR-004](adr/ADR-004-gestion-de-estado-ui-mvi.md), [ADR-005](adr/ADR-005-cliente-http-y-parseo-html.md), [ADR-006](adr/ADR-006-version-kotlin-agp.md), [ADR-007](adr/ADR-007-politica-de-red.md), [ADR-008](adr/ADR-008-inyeccion-de-dependencias.md), [ADR-009](adr/ADR-009-anotaciones-inyeccion-en-domain.md), [ADR-010](adr/ADR-010-data-como-libreria-android.md), [ADR-011](adr/ADR-011-modelo-de-errores.md)

Reglas de obligado cumplimiento derivadas de ADRs con estado Accepted. Si un ADR queda
sustituido, sus reglas se actualizan o se eliminan de aquí. Ante cualquier duda o
conflicto, se registra en `docs/open-questions.md`; no se improvisa.

## Build y versiones

| Regla | Motivo | ADR |
|-------|--------|-----|
| Todas las versiones se declaran en `gradle/libs.versions.toml`. Ningún `build.gradle.kts` lleva versiones literales | Una sola fuente de verdad para las versiones | [ADR-002](adr/ADR-002-versiones-base-toolchain.md) |
| Las versiones base (AGP 9.3.3, Gradle 9.6.0, Kotlin 2.4.21 en KGP, plugin Compose y `org.jetbrains.kotlin.jvm`, Compose BOM 2026.12.00, SDK 37/37/26, Java 17) no se cambian sin un ADR nuevo | AGP 9.3 + KGP 2.4.21 + Gradle 9.6.0 es una combinación certificada por JetBrains; el resto, versiones estables verificadas | [ADR-002](adr/ADR-002-versiones-base-toolchain.md), [ADR-006](adr/ADR-006-version-kotlin-agp.md) |
| Se usa el Kotlin integrado de AGP 9: no se aplica `org.jetbrains.kotlin.android` ni se usa `kotlinOptions` | El opt-out desaparece en AGP 10 | [ADR-002](adr/ADR-002-versiones-base-toolchain.md) |
| No se modifican los flags heredados de `gradle.properties` (salvo `android.builtInKotlin` y `android.newDsl`) sin un ADR | No están verificados uno a uno | [ADR-002](adr/ADR-002-versiones-base-toolchain.md) |
| Toda librería nueva debe ser estable y compatible con Kotlin 2.4.21, AGP 9.3.3, compileSdk 37 y minSdk 26, y se introduce solo mediante un ADR aceptado | Requisito de combinación certificada | [ADR-002](adr/ADR-002-versiones-base-toolchain.md), [ADR-006](adr/ADR-006-version-kotlin-agp.md) |
| Si un ADR necesita KSP, su versión se declara en el `buildscript` raíz (AGP 9.0–9.5 imponen solo un mínimo, `2.2.10-2.0.2`) | Forma documentada por AGP 9.0 para usar un KSP superior | [ADR-006](adr/ADR-006-version-kotlin-agp.md) |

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
| `:app` es el punto de entrada y la raíz del grafo de Hilt. No contiene pantallas, lógica de negocio, parseo ni `@Module` de red o datos (cada módulo declara sus conexiones) | Punto de entrada limpio | [ADR-003](adr/ADR-003-modulos-y-capas.md), [ADR-008](adr/ADR-008-inyeccion-de-dependencias.md) |
| Dependencias entre módulos con `implementation`. `api` solo con justificación | Exponer lo mínimo | [ADR-003](adr/ADR-003-modulos-y-capas.md) |
| Paquetes `com.javiervav.librarycatalog.{app,presentation,domain,data}` según el módulo | Coherencia | [ADR-003](adr/ADR-003-modulos-y-capas.md) |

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
| Lo que envía la UI es `<Pantalla>UiEvent` (`sealed interface`). Lo que recibe el reducer es `<Pantalla>Mutation` (`sealed interface`). Solo el ViewModel de su pantalla crea `Mutation` | Separar la intención del usuario de los cambios de estado | [ADR-004](adr/ADR-004-gestion-de-estado-ui-mvi.md) |
| El reducer es `internal fun reduce(state, mutation): <Pantalla>UiState`, puro y exhaustivo (`when` sin `else`): sin corrutinas, E/S, casos de uso, reloj ni aleatoriedad | Lógica de estado determinista y testeable en JVM | [ADR-004](adr/ADR-004-gestion-de-estado-ui-mvi.md) |
| Todo cambio de estado pasa por `mutate`. La API pública del ViewModel se limita a `state` y `onEvent` | Una única vía de cambio de estado | [ADR-004](adr/ADR-004-gestion-de-estado-ui-mvi.md) |
| No hay canal de efectos (`Channel`, `SharedFlow` de efectos). Los mensajes transitorios son campos del `UiState` y se limpian con un `UiEvent` de confirmación | Guía de Google: los eventos del ViewModel son estado | [ADR-004](adr/ADR-004-gestion-de-estado-ui-mvi.md) |
| La navegación iniciada por el usuario son callbacks de la pantalla (`onBookClick`), no `UiEvent` | La navegación es lógica de UI | [ADR-004](adr/ADR-004-gestion-de-estado-ui-mvi.md) |
| Cada pantalla tiene un composable con estado (obtiene el ViewModel y recoge `state` con `collectAsStateWithLifecycle()`) y uno sin estado (`state`, `onEvent` y callbacks de navegación) | Pantallas previsualizables y sin acoplamiento al ViewModel | [ADR-004](adr/ADR-004-gestion-de-estado-ui-mvi.md) |
| El ViewModel no se pasa a composables hijos. Solo el composable sin estado de nivel de pantalla recibe `onEvent`. Los hijos reciben lambdas individuales `on` + verbo + objetivo y no conocen el `UiEvent` | Componentes reutilizables (guía de Google) | [ADR-004](adr/ADR-004-gestion-de-estado-ui-mvi.md) |
| El ViewModel decide en `onEvent`, leyendo `state.value`, si una petición procede (por ejemplo, ignora `LoadNextPage` si ya hay una carga en curso o no quedan páginas). Una operación que sustituye a otra cancela el `Job` anterior | Evitar peticiones duplicadas o resultados obsoletos | [ADR-004](adr/ADR-004-gestion-de-estado-ui-mvi.md) |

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
| Cliente HTTP: OkHttp 5.5.1. Parseo: jsoup 1.24.1. No se usan otras librerías de red o HTML (Ktor, Retrofit, Ksoup, `Jsoup.connect`, `HttpURLConnection`) | Compatibilidad verificada con la base de Kotlin (revisada con 2.4.21 en ADR-006); red y parseo separados | [ADR-005](adr/ADR-005-cliente-http-y-parseo-html.md), [ADR-006](adr/ADR-006-version-kotlin-agp.md) |
| `:app` activa `isCoreLibraryDesugaringEnabled` con `desugar_jdk_libs_nio` 2.1.5 | Requisito de jsoup en Android | [ADR-005](adr/ADR-005-cliente-http-y-parseo-html.md) |
| Un único `OkHttpClient` para toda la app, creado con `@Provides @Singleton` en el `@Module` de `:data`. User-Agent, idioma y timeouts se configuran solo en él, con interceptores (ADR-007) | Reutilizar conexiones y aplicar la política de red en un único punto | [ADR-005](adr/ADR-005-cliente-http-y-parseo-html.md), [ADR-008](adr/ADR-008-inyeccion-de-dependencias.md) |
| Las peticiones se hacen con el envoltorio `internal suspend fun Call.await()` (`suspendCancellableCoroutine`). Al cancelar la corrutina se cancela la `Call` | Cancelación real, por ejemplo cuando una búsqueda nueva sustituye a otra | [ADR-005](adr/ADR-005-cliente-http-y-parseo-html.md) |
| Los parsers son funciones `internal` puras de `String` (HTML) a modelos de `model/`. No hacen red, y la descarga no parsea | Probar la parte frágil sin red | [ADR-005](adr/ADR-005-cliente-http-y-parseo-html.md) |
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
| Timeouts: `connectTimeout`, `readTimeout` y `writeTimeout` 10 s; `callTimeout` 15 s. Se declaran explícitamente en el cliente | Errores en un tiempo razonable sin errores falsos | [ADR-007](adr/ADR-007-politica-de-red.md) |
| La app no reintenta peticiones por su cuenta (ni bucles ni librerías de reintento). Se mantiene `retryOnConnectionFailure` de OkHttp. Reintentar es siempre una acción del usuario | Una acción del usuario, una petición útil (ADR-001) | [ADR-007](adr/ADR-007-politica-de-red.md) |
| Sin cookies (`CookieJar.NO_COOKIES`) ni caché HTTP | Peticiones independientes; la spec excluye la caché | [ADR-007](adr/ADR-007-politica-de-red.md) |
| La búsqueda solo se lanza cuando el usuario la envía, nunca mientras escribe. Una búsqueda vacía o solo con espacios no llega a `:data` | Ninguna petición sin intención explícita del usuario | [ADR-007](adr/ADR-007-politica-de-red.md) |
| Los interceptores se prueban con tests unitarios sobre una cadena de OkHttp simulada, sin servidor ni peticiones reales | Probar la política sin red | [ADR-007](adr/ADR-007-politica-de-red.md) |

## Inyección de dependencias

| Regla | Motivo | ADR |
|-------|--------|-----|
| La inyección se hace con Hilt 2.61 y KSP 2.3.15 (versión de KSP en el `buildscript` raíz). No se usa kapt, ni inyección manual, ni otra librería de DI | Estándar de Google; grafo comprobado en compilación | [ADR-008](adr/ADR-008-inyeccion-de-dependencias.md), [ADR-006](adr/ADR-006-version-kotlin-agp.md) |
| `Application` con `@HiltAndroidApp` y `MainActivity` con `@AndroidEntryPoint`, en `:app`. `:app` no contiene `@Module` de red ni de datos | `:app` es la raíz del grafo, no el sitio de las conexiones | [ADR-008](adr/ADR-008-inyeccion-de-dependencias.md) |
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
| Dobles de test: prefijo `Fake`, por ejemplo `FakeCatalogRemoteDataSource` | Preferir fakes a mocks | [ADR-003](adr/ADR-003-modulos-y-capas.md) |
| Por pantalla, un paquete `presentation/<pantalla>/` con seis ficheros: `<Pantalla>Screen.kt`, `<Pantalla>ViewModel.kt`, `<Pantalla>UiState.kt`, `<Pantalla>UiEvent.kt`, `<Pantalla>Mutation.kt` y `<Pantalla>Reducer.kt` | Un fichero por pieza, según la convención de nombres de Kotlin | [ADR-004](adr/ADR-004-gestion-de-estado-ui-mvi.md) |
| Visibilidad: `UiState`, `UiEvent`, `Mutation` y ViewModel públicos; el reducer `internal` | `Mutation` pública por la restricción de Kotlin con supertipos genéricos | [ADR-004](adr/ADR-004-gestion-de-estado-ui-mvi.md) |

## Tests

| Regla | Motivo | ADR |
|-------|--------|-----|
| Tests unitarios en el `src/test` de cada módulo. Los de `:domain` y `:data` son tests locales en la JVM; los de `:data` no usan dobles del framework de Android ni `unitTests.returnDefaultValues` | Rapidez y aislamiento | [ADR-003](adr/ADR-003-modulos-y-capas.md), [ADR-010](adr/ADR-010-data-como-libreria-android.md) |
| Ningún test hace peticiones reales al OPAC. El parseo se prueba con HTML de ejemplo | Determinismo y respeto a la fuente | [ADR-001](adr/ADR-001-fuente-de-datos-catalogo.md), [ADR-003](adr/ADR-003-modulos-y-capas.md) |
| Cada reducer se prueba transición a transición como función pura, sin corrutinas | Es donde vive la lógica de estado | [ADR-004](adr/ADR-004-gestion-de-estado-ui-mvi.md) |
| Cada ViewModel se prueba con el flujo de `UiEvent` a `state`, con casos de uso reales sobre repositorios *fake* y `kotlinx-coroutines-test` (sustituyendo `Dispatchers.Main`). El reducer no se sustituye | Probar el comportamiento completo, no la secuencia interna de `Mutation` | [ADR-004](adr/ADR-004-gestion-de-estado-ui-mvi.md) |
| Los parsers se prueban con copias de páginas reales del OPAC en `:data/src/test/resources` y con casos de HTML incompleto o vacío. No se usa un servidor HTTP simulado | Detectar cambios de plantilla o de versión de jsoup | [ADR-005](adr/ADR-005-cliente-http-y-parseo-html.md) |
