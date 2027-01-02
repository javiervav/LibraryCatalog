# Módulos y capas

Derived from: [ADR-001](adr/ADR-001-fuente-de-datos-catalogo.md), [ADR-002](adr/ADR-002-versiones-base-toolchain.md), [ADR-003](adr/ADR-003-modulos-y-capas.md), [ADR-004](adr/ADR-004-gestion-de-estado-ui-mvi.md), [ADR-005](adr/ADR-005-cliente-http-y-parseo-html.md), [ADR-006](adr/ADR-006-version-kotlin-agp.md), [ADR-007](adr/ADR-007-politica-de-red.md), [ADR-008](adr/ADR-008-inyeccion-de-dependencias.md), [ADR-009](adr/ADR-009-anotaciones-inyeccion-en-domain.md), [ADR-010](adr/ADR-010-data-como-libreria-android.md), [ADR-011](adr/ADR-011-modelo-de-errores.md), [ADR-012](adr/ADR-012-librerias-de-tests-unitarios.md), [ADR-013](adr/ADR-013-criterio-de-seleccion-de-dependencias.md), [ADR-015](adr/ADR-015-libreria-de-navegacion.md), [ADR-016](adr/ADR-016-politica-de-parches-de-version.md), [ADR-017](adr/ADR-017-flags-de-gradle-properties.md), [ADR-019](adr/ADR-019-build-de-release.md), [ADR-020](adr/ADR-020-formato-y-analisis-estatico.md), [ADR-021](adr/ADR-021-implementacion-por-pasos.md), [ADR-022](adr/ADR-022-modelos-de-ui-propios.md), [ADR-023](adr/ADR-023-timeouts-por-defecto.md), [ADR-026](adr/ADR-026-revision-por-bloques.md), [ADR-027](adr/ADR-027-compilesdk-37-1.md), [ADR-028](adr/ADR-028-paquete-raiz-de-app.md), [ADR-029](adr/ADR-029-memoria-del-daemon-de-gradle.md), [ADR-030](adr/ADR-030-busqueda-con-un-unico-resultado.md), [ADR-034](adr/ADR-034-persistencia-local-room-3.md), [ADR-035](adr/ADR-035-fuente-unica-de-verdad-de-favoritos.md); [ADR-036](adr/ADR-036-navegacion-con-pestanas.md); [ADR-037](adr/ADR-037-orden-manual-de-favoritos.md) a [ADR-039](adr/ADR-039-orden-provisional-en-la-pantalla.md) (solo la lista de bloques); [ADR-041](adr/ADR-041-almacenamiento-de-tarjetas-de-socio.md) a [ADR-045](adr/ADR-045-barra-inferior-propia.md) (tarjeta de socio); [ADR-046](adr/ADR-046-portadas-en-lista-y-ficha.md) a [ADR-050](adr/ADR-050-isbn-de-la-obra-para-la-portada.md), [ADR-051](adr/ADR-051-portada-local-de-la-rede-por-biblionumber.md), [ADR-052](adr/ADR-052-abebooks-como-respaldo-de-cegal.md) (sección "Portadas", Accepted; vigente desde el diseño Approved del 2026-12-17); [ADR-053](adr/ADR-053-limpiar-gif-de-cegal-antes-de-decodificar.md) y [ADR-054](adr/ADR-054-portadas-en-favoritos-clave-guardada.md) (portadas en Favoritos, Accepted el 2026-12-22); [ADR-055](adr/ADR-055-portada-ampliada-en-la-ficha.md) (portada ampliada en la ficha, Accepted el 2026-12-23); [ADR-056](adr/ADR-056-modo-mover-para-reordenar-favoritos.md) (modo "Mover" de Favoritos, Accepted el 2026-12-24; solo la lista de bloques). Paquetes y contratos: [contracts.md](contracts.md)

## Módulos

| Módulo | Tipo | Responsabilidad | Depende de |
|--------|------|-----------------|------------|
| `:app` | Android application | Punto de entrada (`LibraryCatalogApplication`, la clase `Application`, con `@HiltAndroidApp`; `MainActivity` con `@AndroidEntryPoint`; ambas en el paquete raíz). Es la raíz del grafo de Hilt; las conexiones viven en el `@Module` de cada módulo (ADR-008). Activa el desugaring NIO (`desugar_jdk_libs_nio` 2.1.5). Release optimizada con `optimization { enable = true }` y firmada con `keystore.properties` si existe; reglas propias en `src/main/keepRules/` (ADR-019). Bloque `lint {}` con `checkDependencies = true` y `warningsAsErrors = true`, que revisa todos los módulos (ADR-020). Aporta `AppInfo` a `:data` (versión de la app y de Android para el User-Agent; `contracts.md`, sección 4). No contiene pantallas, lógica de negocio ni parseo | `:presentation`, `:domain`, `:data` |
| `:presentation` | Android library (Compose) | Capa de UI: pantallas Compose, ViewModels, `UIState`/`UIEvent`, modelos de UI propios (`UIModel`, ADR-022), tema | `:domain` |
| `:domain` | Kotlin/JVM | Modelos de dominio, interfaces de repositorio, errores de dominio, casos de uso | Stdlib de Kotlin, `kotlinx-coroutines-core` y `javax.inject` (solo `@Inject`, ADR-009). Aplica el plugin `com.android.lint` de AGP para que Lint lo revise (ADR-020) |
| `:data` | Android library (ADR-010) | Implementaciones de repositorio y fuentes de datos: remota (OkHttp 5.5.1 + parseo HTML con jsoup 1.24.1) y local de favoritos (Room 3.0.3 con `AndroidSQLiteDriver`, ADR-034; se crea en el bloque de favoritos) y de tarjetas de socio (base de datos propia, ficheros de imagen y preparador; ADR-041, ADR-043; sección "Tarjeta de socio"). `@Module` de Hilt `internal` | `:domain` |

`:data` es una librería Android (ADR-010), pero no importa nada de `android.*` ni de
`androidx.*` salvo lo que autorice un ADR (lo comprueba el reviewer). Dagger/Hilt sí se
permite (ADR-008). ADR-034 autoriza `androidx.room3.*` y `androidx.sqlite.*` en
`datasource/local/` y en el `@Module`, y `android.content.Context` solo en el
`@Provides` que crea la base de datos. Dependencias de Room en `:data`:
`androidx.room3:room3-runtime` 3.0.3, `room3-compiler` 3.0.3 con `ksp`, plugin
`androidx.room3` 3.0.3 (`schemaDirectory("$projectDir/schemas")`) y
`androidx.sqlite:sqlite-framework` 2.7.1 si no llega como transitiva. ADR-041 y ADR-043
amplían la excepción para la tarjeta de socio: `Context` también en los `@Provides` de los
directorios y del `ContentResolver`, y `android.content.ContentResolver`,
`android.net.Uri`, `android.graphics.Bitmap` y `android.graphics.BitmapFactory` solo en
`datasource/local/AndroidMemberCardImagePreparer.kt`.

Base técnica común (ADR-002, con AGP y Kotlin según ADR-006):
- AGP 9.3.3 y Gradle 9.6.0 (ADR-006).
- Kotlin 2.4.21, con el Kotlin integrado de AGP 9 en los módulos Android (`:app`,
  `:presentation`, `:data`) y el plugin `org.jetbrains.kotlin.jvm` 2.4.21 en el único
  módulo JVM, `:domain` (ADR-006, ADR-010).
- Java 17 (toolchain).
- Módulos Android con compileSdk 37.1, targetSdk 37 y minSdk 26 (compileSdk según
  ADR-027). compileSdk se declara con el bloque
  `compileSdk { version = release(37) { minorApiLevel = 1 } }`; targetSdk no admite
  versión menor.

Paquetes: `:app` en la raíz `com.javiervav.librarycatalog`, igual que su `namespace` y su
`applicationId` (ADR-028), con `LibraryCatalogApplication` y `MainActivity` en la raíz y
`AppInfoModule` en `di`; `:presentation`, `:domain` y `:data` en
`com.javiervav.librarycatalog.presentation`, `.domain` y `.data`.

## Grafo de dependencias

```mermaid
graph TD
    app[":app<br/>Android application<br/>entrada + raíz de Hilt"]
    presentation[":presentation<br/>Android library<br/>Compose + ViewModels"]
    domain[":domain<br/>Kotlin/JVM<br/>modelos, contratos, casos de uso"]
    data[":data<br/>Android library<br/>repositorios + fuentes de datos"]
    app --> presentation
    app --> domain
    app --> data
    presentation --> domain
    data --> domain
```

## Flujo entre capas

```mermaid
graph LR
    subgraph presentation[":presentation"]
        Screen["Pantalla Compose"] --> VM["ViewModel"]
    end
    subgraph domain[":domain"]
        UC["Caso de uso"] --> RepoI["Interfaz de repositorio"]
    end
    subgraph data[":data"]
        RepoImpl["Implementación de repositorio"] --> Remote["Fuente remota<br/>(HTTP + parseo)"]
        RepoImpl --> Local["Fuente local<br/>(Room 3, favoritos; ADR-034)"]
    end
    VM --> UC
    RepoImpl -. implementa .-> RepoI
    Remote --> OPAC[("OPAC Koha")]
```

## Reglas de dependencia entre módulos
Las impone Gradle.

1. `:domain` no depende de ningún otro módulo del proyecto, ni de Android, ni de librerías
   de red o HTML. Sus únicas dependencias externas son la stdlib, `kotlinx-coroutines-core`
   y `javax.inject:javax.inject:1` (ADR-009).
2. `:presentation` depende solo de `:domain`.
3. `:data` depende solo de `:domain`.
4. `:app` es el único módulo que depende de todos, y solo para conectarlos.
5. No hay ciclos.
6. Las dependencias se declaran con `implementation`. `api` solo si un tipo forma parte de
   la API pública de otro módulo y está justificado.
7. Única `api` hoy: `:domain` declara `api(libs.kotlinx.coroutines.core)`, porque su API
   pública (`FavoritesRepository` y los casos de uso `Observe…`) expone `Flow`. Así
   `:presentation` y `:data` compilan contra la versión del catálogo (1.11.0) y no
   contra la que llegue por transitividad de AndroidX. `:presentation` no declara
   `kotlinx-coroutines-core` (sí `kotlinx-coroutines-test` en test); `:data` puede seguir
   declarándolo con `implementation`, porque lo usa directamente. Decisión del usuario,
   2026-12-10 ("Opción B, es la que recomiendas, no?"), sin ADR: no añade dependencias
   ni versiones. Tarea F6b (`ui-models.md`, 7.3).

## Reglas de capas
Las comprueba el reviewer.

1. Los ViewModels reciben **solo casos de uso** en su constructor. Nunca interfaces de
   repositorio ni clases de `:data`.
2. Hay un caso de uso por operación de negocio, en `:domain`. En la v1 son
   `SearchBooksUseCase` y `GetBookDetailUseCase`, más los de favoritos (ADR-035, ADR-037)
   y los ocho de tarjetas de socio (ADR-041) (firmas en `contracts.md`, secciones 3, 3b y
   3c).
3. Los casos de uso dependen de interfaces de repositorio. No conocen implementaciones.
4. La caché, la combinación de fuentes y la limitación de peticiones viven en `:data`, no
   en los casos de uso.

## Estructura interna de `:presentation`
Patrón MVI propio (ADR-004).

```
:presentation  (com.javiervav.librarycatalog.presentation)
├── mvi/
│   └── MviViewModel.kt          clase base de todos los ViewModels de pantalla
├── navigation/                  Navigation 3 (ADR-015)
│   ├── AppNavKey.kt             sealed interface AppNavKey : NavKey; una clave @Serializable por destino
│   ├── AppNavigation.kt         una pila por pestaña (rememberNavBackStack) + NavDisplay + entradas (ADR-036); :app solo llama a AppNavigation()
│   ├── TopLevelTab.kt           (ADR-036, paso F11; ADR-044, paso M13) enum de los destinos Búsqueda, Tarjeta de socio y Favoritos
│   ├── TopLevelScaffold.kt      (ADR-036, paso F11) Scaffold de una raíz de pestaña con la barra inferior
│   ├── TabNavigation.kt         (ADR-036, ADR-044, paso M13) funciones puras de la barra y del atrás (navigation.md, 6b.3)
│   ├── AppBottomBar.kt          (ADR-045, paso M9) barra inferior propia
│   └── BottomBarDefaults.kt     (ADR-045, paso M9) constantes de altura, etiquetas, pastilla y botón central
├── common/                      UIModel usados por dos o más pantallas (ADR-022)
│   ├── <Concepto>UIModel.kt     p. ej. ErrorUIModel (público)
│   └── <Concepto>UIMapper.kt    internal fun <Model>.toUIModel(), puras
├── <pantalla>/                  un paquete por pantalla, siete ficheros (ADR-022)
│   ├── <Pantalla>Screen.kt      composable con estado + composable sin estado
│   ├── <Pantalla>ViewModel.kt   extiende MviViewModel; solo recibe casos de uso
│   ├── <Pantalla>UIState.kt     estado inmutable y UIModel de la pantalla (públicos)
│   ├── <Pantalla>UIEvent.kt     lo que pide el usuario (público)
│   ├── <Pantalla>Mutation.kt    cambios de estado; lleva datos de dominio (público)
│   ├── <Pantalla>Reducer.kt     internal fun reduce(state, mutation), pura; llama a toUIModel()
│   └── <Pantalla>UIMapper.kt    internal fun <Model>.toUIModel(), puras
└── theme/                       tema Compose
```

Nombres por capa (ADR-022): `Dto` en `:data`, `Model` en los tipos de datos de `:domain`
y `UIModel` en `:presentation`; conversiones `toModel()` y `toUIModel()`. Ningún tipo de
`:domain` aparece en `UIState`, `UIModel` ni callbacks de pantalla.

```mermaid
graph LR
    Screen["Pantalla sin estado"] -- "UIEvent" --> VM["ViewModel.onEvent"]
    VM -- "casos de uso" --> UC[":domain"]
    VM -- "mutate(Mutation)" --> R["reduce(state, mutation)"]
    R -- "toUIModel()" --> M["UIMapper"]
    R --> S[("StateFlow&lt;UIState&gt;")]
    S -- "collectAsStateWithLifecycle" --> Screen
```

1. Todo cambio de estado pasa por `mutate` y el reducer. La clase base lo impone.
2. No hay canal de efectos. Los mensajes transitorios son estado y la navegación son
   callbacks de la pantalla.
3. Solo el composable sin estado de nivel de pantalla recibe `onEvent`. Los componentes
   hijos reciben lambdas individuales.

4. Un ViewModel con argumentos de navegación los recibe por constructor con inyección
   asistida de Hilt (ADR-015).

Dependencias de navegación en `:presentation` (ADR-015): `navigation3-runtime` y
`navigation3-ui` 1.2.2, `lifecycle-viewmodel-navigation3` 2.11.1,
`kotlinx-serialization-core` 1.13.0 y el plugin `org.jetbrains.kotlin.plugin.serialization`
(versión de Kotlin). Desde el paso M10, `androidx.activity:activity-compose` (entrada
existente del catálogo, 1.13.0) para el selector de imagen (ADR-042).

Las reglas completas están en `conventions.md`. Los `UIState`, `UIEvent` y `UIModel`
concretos están en `ui-models.md`, y las rutas en `navigation.md`.

## Estructura interna de `:data`

```
:data
├── repository/        implementaciones de las interfaces de repositorio de :domain
├── datasource/
│   ├── remote/        acceso al OPAC: peticiones HTTP + parseo HTML
│   └── local/         persistencia en el dispositivo: Room 3 para favoritos (ADR-034) y
│                      para tarjetas de socio, ficheros de imagen y preparador (ADR-041, ADR-043)
├── model/             modelos internos de las fuentes de datos
├── network/           infraestructura de OkHttp común: interceptores y Call.await()
│                      (internal; no conoce fuentes, parsers ni DTO; contracts.md, sección 1)
└── di/                @Module de Hilt, calificador del dispatcher (ADR-008) y AppInfo
                       (público, lo aporta :app; contracts.md, sección 4)
```

## Estructura interna de `:domain`
Por tipo de pieza, con la misma lógica que `:data` (`contracts.md`, sección 1):

```
:domain
├── common/            Outcome (ADR-011)
├── model/             modelos de dominio
├── error/             errores de dominio (<Dominio>Error)
├── repository/        interfaces de repositorio
└── usecase/           casos de uso (uno por operación; los comparten varias pantallas)
```

1. Las fuentes de datos son `internal`. Solo las usan los repositorios del módulo.
2. Cada fuente trabaja con un único origen: la remota con el OPAC y la local con el
   almacenamiento del dispositivo.
3. Cada fuente se define como una interfaz `internal` más una implementación, para poder
   usar *fakes* en los tests.
4. Los repositorios reciben sus fuentes por constructor.
5. Los modelos de `model/` no salen de `:data`. El repositorio los convierte a modelos de
   `:domain`.
6. El parseo HTML queda aislado en la fuente remota. Una estructura HTML inesperada se
   traduce en un error de dominio que el usuario puede ver y reintentar, nunca en un fallo
   de la app (ADR-001).

### Fuente remota (ADR-005)

```
datasource/remote/
├── CatalogRemoteDataSource       interfaz internal
├── <implementación>              descarga con OkHttp (Call.await() de network/) y llama al parser
└── parsers                       funciones internal puras: HTML (String) -> modelos de model/

network/
├── LanguageInterceptor           añade language=es-ES (ADR-007)
├── UserAgentInterceptor          fija el User-Agent (ADR-007)
└── Call.await()                  envoltorio suspend y cancelable de OkHttp (ADR-005)
```

```mermaid
graph LR
    Repo["Repositorio"] --> DS["Fuente remota"]
    DS -- "Call.await()" --> OkHttp["OkHttpClient único<br/>interceptores: idioma, User-Agent<br/>timeouts por defecto (ADR-023)<br/>sin seguir redirecciones (ADR-030)"]
    OkHttp --> OPAC[("OPAC")]
    DS -- "HTML (String)" --> P["Parser jsoup<br/>(función pura)"]
    P -- "modelo de model/" --> DS
```

1. Un único `OkHttpClient` para toda la app, creado con `@Provides @Singleton` en el
   `@Module` de Hilt de `:data` (ADR-008). Configuración (ADR-007): interceptores de idioma
   (`language=es-ES`) y User-Agent propio; sin timeouts configurados (rigen los de
   OkHttp, ADR-023); sin reintentos propios, sin cookies y sin caché. No sigue
   redirecciones (`followRedirects(false)`, ADR-030): la fuente remota trata a mano la de
   una búsqueda con un único resultado y cualquier otra es error de la fuente. El
   `@Provides` del cliente recibe `AppInfo` (aportado por `:app`) y compone el User-Agent.
2. Los parsers no hacen red, y la descarga no parsea.
3. El parseo se ejecuta en un `CoroutineDispatcher` recibido por constructor, inyectado con
   su calificador (`Dispatchers.Default`, ADR-008).

## Tarjeta de socio (ADR-041 a ADR-045)

> **Vigente (2026-12-11).** ADR-041 a ADR-045 Accepted. Esta sección detalla lo que la
> tarjeta de socio añade a cada módulo; las secciones de arriba remiten aquí.

Sin módulos nuevos ni dependencias o versiones nuevas en el catálogo. Cambios:

| Módulo | Cambio | ADR |
|--------|--------|-----|
| `:domain` | Modelos, error, repositorio y 8 casos de uso de tarjetas (`contracts.md`, 3c). Regla de capas 2: los casos de uso pasan a ser los de búsqueda, ficha, favoritos y tarjetas | 041 |
| `:data` | Segunda base de datos Room 3 `member_cards.db` (independiente de `favorites.db`), almacén de ficheros en `noBackupFilesDir` (`java.io`) y preparador de imágenes (`contracts.md`, 4c). Amplía la excepción de ADR-010/ADR-034: `android.content.Context` también en los `@Provides` de directorios y `ContentResolver`; `android.content.ContentResolver`, `android.net.Uri`, `android.graphics.Bitmap` y `android.graphics.BitmapFactory` **solo** en `datasource/local/AndroidMemberCardImagePreparer.kt`. Calificador nuevo `@IoDispatcher` en `di/` | 041, 043 |
| `:presentation` | `implementation(libs.androidx.activity.compose)` (entrada del catálogo existente, 1.13.0, la que ya usa `:app`) para `rememberLauncherForActivityResult`. Paquetes `membercards/` y `newmembercard/` (los siete ficheros de cada pantalla más ficheros auxiliares de UI y de funciones puras, como en Búsqueda y Favoritos: p. ej. `MemberCardsPager.kt`, `MemberCardNameRules.kt`, `MemberCardsDialogs.kt`, `NewMemberCardScreenLogic.kt`), `membercardimage/` (solo `MemberCardImageScreen.kt`, M14), `common/StoredImage.kt`, `navigation/AppBottomBar.kt`, `navigation/BottomBarDefaults.kt` y `navigation/TabNavigation.kt` | 042, 043, 044, 045 |
| `:app` | `res/xml/backup_rules.xml` y `res/xml/data_extraction_rules.xml`: exclusión de `member_cards.db` y sus ficheros auxiliares (`contracts.md`, 4c). Sin código | 041 |

```mermaid
graph LR
    subgraph data[":data"]
        Repo["DefaultMemberCardRepository"] --> LocalDb["MemberCardsLocalDataSource<br/>(Room 3, member_cards.db)"]
        Repo --> Store["MemberCardImageStore<br/>(java.io, noBackupFilesDir)"]
        Repo --> Prep["MemberCardImagePreparer<br/>(ContentResolver + BitmapFactory)"]
    end
    Picker["Selector del sistema<br/>(OpenDocument)"] -- "content URI (String)" --> Screen["MemberCardsScreen /<br/>NewMemberCardScreen"]
    Screen --> VM["ViewModels"] --> UC["Casos de uso (:domain)"] --> Repo
    Screen -- "imagePath" --> Img["common/StoredImage<br/>(BitmapFactory.decodeFile)"]
```

## Portadas (ADR-046 a ADR-048) — vigente (2026-12-17)

> **2026-12-17.** ADR-046, ADR-047 (opción A, Coil 3.6.3) y ADR-048 (opción A, caché en
> disco de 20 MB) **Accepted**; diseño [portadas.md](../design/screens/portadas.md)
> **Approved**. Se implementa en el bloque `feature/covers` (pasos C1 a C8 de `ui-models.md`,
> 7.8), listo para el developer.
>
> **2026-12-17.** [ADR-050](adr/ADR-050-isbn-de-la-obra-para-la-portada.md) **Accepted**: el
> ISBN de portada es el de la obra (COinS en la lista, `isbns` en la ficha), no el hueco Qlees;
> paso C9 (`ui-models.md`, 7.8.1). Sin módulos ni dependencias nuevas.
>
> **2026-12-17.** [ADR-051](adr/ADR-051-portada-local-de-la-rede-por-biblionumber.md) **Accepted**
> (opción A en los doce puntos): portada local de la Rede por `biblionumber` (`opac-image.pl`) para
> los resultados sin ISBN válido y con hueco local, con el mismo cliente de imágenes. Pasos C10 a
> C12 listos (`:domain` y `:data`, sin cambio visible); C13 (`:presentation`) listo tras C12 (el
> usuario mantiene el diseño Approved, 2026-12-17). Sin módulos ni dependencias nuevas.
>
> **2026-12-21.** [ADR-052](adr/ADR-052-abebooks-como-respaldo-de-cegal.md) **Accepted** (opción A
> en los diez puntos): AbeBooks (`pictures.abebooks.com`) como respaldo de CEGAL para las claves
> `Isbn`, dentro de `CoverResponseInterceptor`. Paso C14 (`ui-models.md`, 7.8.2), solo `:data`.
> Sin módulos, dependencias ni contratos públicos nuevos.
>
> **2026-12-22.** [ADR-053](adr/ADR-053-limpiar-gif-de-cegal-antes-de-decodificar.md) **Accepted**
> ("Acepto ADR-053 con GIFs sintéticos"): `stripGifApplicationExtensions`, función pura nueva de
> `data.cover`, y su uso en `CoverResponseInterceptor` para las respuestas de CEGAL (`contracts.md`,
> 3d.3). Paso C15 (`ui-models.md`, 7.8.3), solo `:data`, **listo** tras C14 (aprobado). Tests con
> GIF sintéticos. Sin módulos, dependencias ni contratos públicos nuevos.
>
> **2026-12-22.** [ADR-054](adr/ADR-054-portadas-en-favoritos-clave-guardada.md) **Accepted** (opción
> A: "Acepto ADR-054 con la opción A"; puntos 3 y 5: "Acepto tus recomendaciones para las dos"):
> portadas en Favoritos. El favorito guarda la clave de portada (esquema 2) y la imagen sale de las
> cachés existentes. Bloque `feature/favorites-covers`, tres tareas del developer en este orden,
> todas **LISTAS** (`ui-models.md`, 7.9):
> - **P1:** `:domain` y `:data`, esquema 2 y clave al añadir;
> - **P2:** `:data`, la clave se rellena con la ficha y la comprobación; tras P1 aprobado;
> - **P3:** `:presentation`, tarjeta y esqueleto; tras P2 aprobado.
>
> Sin módulos, dependencias ni versiones nuevas; el cliente de imágenes no cambia.
>
> **2026-12-23.** [ADR-055](adr/ADR-055-portada-ampliada-en-la-ficha.md) **Accepted** ("Acepto
> ADR-055 con las dos recomendaciones"): portada ampliada en la ficha, capa dentro de `DetailScreen`
> con `BackHandler` y la imagen de la misma petición que la ficha, desde memoria. Solo cambia `:presentation`
> (en `common/`: `EnlargedCover.kt` y `LightSystemBarIcons.kt`, movida desde `membercardimage/`;
> constantes nuevas en `CoverDefaults.kt`; `onEnlarge` en `CoverImage`; en `detail/`, la capa y su
> regla en `DetailScreen`). Sin módulos, paquetes, dependencias ni versiones nuevas; `:domain`,
> `:data` y el cliente de imágenes no cambian. Bloque `feature/detail-cover-zoom`, pasos Z1 → Z2
> (`ui-models.md`, 7.10): Z1 **LISTO**; Z2 tras Z1 aprobado. Contingencia: si falla la comprobación
> 4 de 7.10 (atrás), un ADR nuevo con un destino de navegación propio (opción B del punto 1); tampoco
> añadiría módulos ni dependencias.

Sin módulos nuevos. Cambios:

| Módulo | Cambio | ADR |
|--------|--------|-----|
| `:domain` | `coverIsbn` y, desde C10, `localCoverId` en `BookSummaryModel` y `BookDetailModel`; `CoverImageKey` en `domain.model`, interfaz sellada (`Isbn`, `LocalRecord`) desde C10 (`contracts.md`, 3d y 3d.1). Con ADR-054 (P1): `coverIsbn` y `localCoverId` en `FavoriteModel` (3b.1) | 046, 047, 051, 054 |
| `:data` | El parser de la lista guarda los `rft.isbn` del COinS en `SearchResultDto.isbns` (la ficha ya tenía `isbns`); el hueco Qlees no se lee (ADR-050, paso C9); `normalizeCoverIsbn`, `firstIsbnCandidate`, `COVERS_ENABLED` y `coverIsbnFrom` en `data.model` (`CoverRules.kt`); paquete nuevo **`data.cover`** con `cegalCoverUrl`, `FailedCoverUrls`, `CoverResponseInterceptor` y `CoverImageKeyMapper`; `data.di.CoverImageModule` con el `ImageLoader`, que construye dentro el **segundo `OkHttpClient`, solo para imágenes** (excepción a "un único cliente"; no es un binding de Hilt) con la caché HTTP en `cacheDir/covers/`. Amplía la excepción de ADR-010: `coil3.*` solo en `CoverImageKeyMapper.kt` y `CoverImageModule.kt`; `android.content.Context` solo en el `@Provides` de `CoverImageModule`. Con ADR-051: el parser anota el hueco local (`hasLocalCoverSlot`, C11); `LOCAL_COVERS_ENABLED` y `localCoverIdFor` en `CoverRules.kt` (C11); en `data.cover`, `REDE_LOCAL_COVER_PREFIX` y `redeLocalCoverUrl` (C10), `REDE_MIN_COVER_BYTES`, `REDE_COVER_MAX_AGE_SECONDS` y `LocalCoverCacheInterceptor` (C12); el mismo cliente de imágenes admite un segundo prefijo (`opac-image.pl` del OPAC) y registra ese interceptor de red (C12). Con ADR-052 (C14): `ABEBOOKS_COVERS_ENABLED` en `CoverRules.kt`; en `data.cover`, `ABEBOOKS_COVER_PREFIX`, `abeBooksCoverUrl`, `isbn13FromCegalCoverUrl` y `ABEBOOKS_MIN_COVER_BYTES`; `CoverResponseInterceptor` pide AbeBooks como respaldo cuando CEGAL no tiene portada (`contracts.md`, 3d.2); `CoverImageModule` no cambia. Con ADR-053 (C15): en `data.cover`, `stripGifApplicationExtensions` (pura); `CoverResponseInterceptor` devuelve el GIF de CEGAL aceptado sin extensiones de aplicación (`contracts.md`, 3d.3). Con ADR-054: `FavoriteEntity` con `coverIsbn` y `localCoverId`, `FavoritesDatabase` versión 2 con `AutoMigration(1, 2)` y `data/schemas/.../2.json`, `storedFavoriteCoverKey` en `CoverRules.kt` (P1); `refreshFromDetailIfFavorite` sustituye a `replaceShelfMarksIfFavorite` en la fuente local, el DAO y los dos repositorios (P2) (`contracts.md`, 4b.1). Sin imports nuevos fuera de los ya autorizados | 047, 048, 050, 051, 052, 053, 054 |
| `:presentation` | `coil-compose`; en `common/`: `CoverDefaults.kt` (todas las medidas), `CoverImage.kt`, `AnimationsEnabled.kt`; `res/drawable/ic_open_book.xml` (recurso propio); `detail/DetailHeaderLayout.kt`; `coverIsbn` en los `UIModel` de búsqueda y ficha; fila, cabecera y esqueletos con el hueco (`ui-models.md`, 5f). Con ADR-051: en C10, `CoverImage` construye `CoverImageKey.Isbn`; en C13 (listo tras C12), `localCoverId` en los `UIModel` y `coverImageKeyFor` (5f.5). Con ADR-054 (P3): clave en `FavoriteUIModel`, caja en `FavoriteCard` y `FavoritesSkeleton`, y el estado "clave que llega después" en `CoverImage` (5c.10) | 047, 051, 054 |
| `:app` | `io.coil-kt.coil3:coil` (alias `coil`; expone `coil-core` como `api`) en lugar de `coil-core`, porque `SingletonImageLoader` no está en `coil-core`; si no compila, los dos. `LibraryCatalogApplication` implementa `SingletonImageLoader.Factory` con un `dagger.Lazy<ImageLoader>` inyectado. Sin `@Module` nuevo ni permisos nuevos; el APK no gana código (`coil` ya llegaba por `coil-compose`) | 047, 049 |

```mermaid
graph LR
    subgraph presentation[":presentation"]
        Row["Fila / ficha"] --> CI["common/CoverImage<br/>(rememberAsyncImagePainter)"]
    end
    subgraph data[":data"]
        IL["ImageLoader (Coil)<br/>Mapper CoverImageKey -> URL<br/>(Isbn / LocalRecord)"] --> IC["OkHttpClient de imágenes<br/>UA, 4 a la vez por host, sin redirecciones,<br/>caché HTTP 20 MB, filtro de relleno y de menos de 1 KB,<br/>respaldo CEGAL -> AbeBooks (ADR-052),<br/>interceptor de red: 30 días para la Rede"]
    end
    CI -. "SingletonImageLoader<br/>(registrado en :app)" .-> IL
    IC -->|"Isbn (1.º)"| CEGAL[("static.cegal.es")]
    IC -->|"Isbn, si CEGAL no tiene portada (2.º)"| ABE[("pictures.abebooks.com")]
    IC -->|"LocalRecord (ADR-051)"| OPAC[("catalogo-rbgalicia.xunta.gal<br/>opac-image.pl")]
```

## Inyección de dependencias (ADR-008)

Hilt 2.61 con KSP 2.3.15 (declarado en el `buildscript` raíz). Sin kapt.

| Módulo | Configuración de Hilt | Qué contiene |
|--------|-----------------------|--------------|
| `:app` | Plugin de Hilt, KSP con `hilt-compiler`, `hilt-android` | `LibraryCatalogApplication` (`Application`) con `@HiltAndroidApp`; `MainActivity` con `@AndroidEntryPoint`. Sin `@Module` de red ni de datos. Único `@Module`: `AppInfoModule` (`internal`, paquete `di`), con un `@Provides` de `AppInfo` y nada más |
| `:presentation` | Plugin de Hilt, KSP con `hilt-compiler`, `hilt-android`, `androidx.hilt:hilt-lifecycle-viewmodel-compose` 1.4.0 | ViewModels con `@HiltViewModel` + `@Inject constructor`; obtenidos con `hiltViewModel()` en el composable con estado |
| `:data` | Plugin de Hilt, KSP con `hilt-compiler`, `hilt-android` (librería Android, ADR-010) | `@Module` `internal` con `@InstallIn(SingletonComponent::class)`: `OkHttpClient` (`@Provides @Singleton`, recibe `AppInfo`), dispatcher del parseo (`@Provides` + calificador definido en `:data`) y `@Binds` de interfaces a implementaciones |
| `:domain` | Solo `javax.inject:javax.inject:1`; sin KSP ni compilador de Dagger/Hilt (ADR-009) | Casos de uso con `@Inject constructor`. Sus fábricas las genera Dagger en los módulos que lo consumen |

```mermaid
graph LR
    subgraph app[":app"]
        HA["@HiltAndroidApp<br/>(raíz del grafo)"]
        AI["AppInfoModule<br/>(solo AppInfo)"]
    end
    subgraph presentation[":presentation"]
        VM["@HiltViewModel"]
    end
    subgraph domain[":domain"]
        UC["Caso de uso<br/>@Inject constructor"]
    end
    subgraph data[":data"]
        M["@Module internal<br/>OkHttpClient, dispatcher, @Binds"]
        Repo["Repositorio"]
    end
    HA -. agrega .-> M
    HA -. agrega .-> VM
    VM --> UC
    UC --> Repo
    M -. provee .-> Repo
    AI -. "AppInfo" .-> M
```

## Tests unitarios
- En el `src/test` de cada módulo.
- Los de `:domain` y `:data` son tests locales en la JVM, sin emulador. Los de `:data` no
  usan dobles del framework de Android ni `unitTests.returnDefaultValues` (ADR-010).
- Los repositorios se prueban con fuentes de datos *fake*, y los ViewModels con casos de
  uso sobre repositorios *fake*. No se hacen peticiones reales al OPAC en los tests.
- Los tests unitarios no usan Hilt: construyen las clases por constructor (ADR-008).
- Los reducers se prueban como funciones puras, sin corrutinas (ADR-004).
- Los parsers se prueban con copias de páginas reales del OPAC en `:data/src/test/resources`
  y con casos de HTML incompleto (ADR-005).
- Librerías (ADR-012): JUnit 4.13.2, `kotlin-test-junit` (versión = Kotlin) y
  `kotlinx-coroutines-test` 1.11.0. Sin librerías de terceros de test.
- Código de test compartido (ADR-012):

| Ubicación | Contenido | Quién lo usa |
|-----------|-----------|--------------|
| `:domain/src/testFixtures/kotlin` (plugin `java-test-fixtures`) | `FakeCatalogRepository`, `FakeFavoritesRepository` (ADR-035); datos de prueba de los modelos de dominio (`aBookSummaryModel()`, `aFavoriteModel()`…) | Tests de `:domain` y, con `testImplementation(testFixtures(project(":domain")))`, de `:presentation` y `:data` |
| `:data/src/test` | `FakeCatalogRemoteDataSource`, `FakeFavoritesLocalDataSource` (ADR-034), cadena fake de OkHttp, HTML de ejemplo en `resources/` | Solo `:data` |
| `:presentation/src/test` | `MainDispatcherRule`, tests de reducer y ViewModel | Solo `:presentation` |

- El consumo de los test fixtures no añade dependencias nuevas entre módulos: `:presentation`
  y `:data` ya dependen de `:domain` (ADR-003).

## Orden de implementación (ADR-021)

Cada pantalla se implementa por pasos, de la capa más baja a la más alta, para que cada
paso compile sin depender de los siguientes. Al developer se le encarga **un paso por
tarea**. El reviewer revisa cada paso y el usuario revisa al final de cada **bloque**
(base común, cada pantalla) (ADR-026). Los pasos concretos de cada pantalla (clases y
funciones) están en `ui-models.md`, en la sección de la pantalla.

| Paso | Contenido | Módulo | Tests |
|------|-----------|--------|-------|
| 1. Dominio | Modelos, errores, interfaz de repositorio y caso de uso; fake del repositorio y datos de prueba en `testFixtures` | `:domain` | Caso de uso con el fake |
| 2. Parser | Función pura HTML → modelo de `model/`; copias de páginas reales en `src/test/resources` | `:data` | Parser con HTML real e incompleto |
| 3. Datos | Fuente remota, repositorio (conversión a dominio y errores) y `@Binds` en el `@Module` de `:data` | `:data` | Repositorio con fuente fake |
| 4. Estado | `UIModel`, `UIState`, `UIEvent`, `Mutation`, `UIMapper` y reducer (ADR-022) | `:presentation` | Mappers y reducer como funciones puras |
| 5. ViewModel | ViewModel sobre `MviViewModel` | `:presentation` | ViewModel con casos de uso sobre repositorio fake |
| 6. Pantalla | Composable con estado y sin estado, según el diseño aprobado | `:presentation` | Ninguno (los tests de UI son una fase posterior) |
| 7. Navegación | Clave en `AppNavKey` y entrada en `AppNavigation`; conexión con las otras pantallas | `:presentation` | Ninguno |

```mermaid
graph LR
    P1["1. Dominio"] --> P2["2. Parser"] --> P3["3. Datos"] --> P4["4. Estado"] --> P5["5. ViewModel"] --> P6["6. Pantalla"] --> P7["7. Navegación"]
```

1. **Paso terminado:** compila con `./gradlew`, sus tests pasan y no toca nada de pasos
   posteriores.
2. **Pasos vacíos se omiten.** Si una pantalla reutiliza dominio o datos de otra, ese paso
   solo incluye lo nuevo o desaparece.
3. **Base común previa:** las tareas fijadas en los ADRs aceptados se hacen antes de la
   primera pantalla, cada una como tarea separada, según la lista siguiente.

### Base común: tareas

Primer bloque (ADR-026). Una fila = una tarea = un paso (ADR-021), en este orden. Cada
tarea se rige por la definición de paso terminado (compila, tests y `./gradlew lint` sin
errores ni avisos) y no adelanta nada de las siguientes. Versiones: las de los ADRs
citados; la vigente es la de `libs.versions.toml` (ADR-016).

| # | Tarea | Contenido | Tests | ADRs |
|---|-------|-----------|-------|------|
| B1 | Módulos y toolchain | Versiones base en `libs.versions.toml` (AGP 9.3.3, Gradle 9.6.0, Kotlin 2.4.21, Compose BOM 2026.12.00, AndroidX de la plantilla actualizadas, SDK 37.1/37/26 con compileSdk según ADR-027, Java 17); Kotlin integrado de AGP 9; `gradle.properties` según ADR-017, con `org.gradle.jvmargs` según ADR-029. Crear `:domain` (Kotlin/JVM, con `kotlinx-coroutines-core`), `:data` y `:presentation` (librerías Android) con sus paquetes y las dependencias entre módulos de la tabla "Módulos". Quitar de la plantilla lo que ningún ADR aprueba: dependencias de test instrumentado (`androidx.test.ext:junit`, `espresso-core`, `compose-ui-test-junit4`, `ui-test-manifest`) y los tests de ejemplo | Ninguno (compila) | 002, 003, 006, 010, 013, 017, 027, 029 |
| B2 | Lint y formato | Bloque `lint {}` en `:app` (`checkDependencies`, `warningsAsErrors`, comprobaciones desactivadas de ADR-016/020); plugin `com.android.lint` en `:domain`; fichero provisional `domain/.../domain/DomainPlaceholder.kt` (ver nota) en lugar del `.gitkeep` de ese paquete | Ninguno (`./gradlew lint` limpio) | 016, 020 |
| B3 | Infraestructura de tests | JUnit 4.13.2, `kotlin-test-junit` y `kotlinx-coroutines-test` 1.11.0 donde se usen; plugin `java-test-fixtures` en `:domain` y su consumo en `:presentation` y `:data`; `MainDispatcherRule` en `:presentation/src/test` | Un test mínimo por módulo que demuestre que la infraestructura funciona | 012 |
| B4 | Inyección de dependencias | Hilt 2.61 + KSP 2.3.15 (en el `buildscript` raíz) en `:app`, `:presentation` y `:data`; `hilt-lifecycle-viewmodel-compose` 1.4.0 en `:presentation`; `Application` con `@HiltAndroidApp` y `MainActivity` con `@AndroidEntryPoint`; `javax.inject` en `:domain`; `@Module` `internal` de `:data` con el calificador y el `@Provides` del dispatcher del parseo | Ninguno (el grafo se comprueba al compilar) | 006, 008, 009 |
| B5 | `MviViewModel` | Clase base en `presentation/mvi/` (`state`, `onEvent`, `mutate`, reducer en el constructor); dependencias de `androidx.lifecycle` 2.11.1 (`lifecycle-viewmodel`, `lifecycle-runtime-compose`) | Con un ViewModel de prueba en `src/test`: el estado inicial y que `mutate` aplica el reducer | 004 |
| B6 | Red | OkHttp 5.5.1 y jsoup 1.24.1 en `:data`; desugaring NIO en `:app` (`desugar_jdk_libs_nio` 2.1.5); `OkHttpClient` único con `@Provides @Singleton` (interceptores de idioma y User-Agent, sin cookies ni caché, sin timeouts propios); `AppInfo` en `data.di` y `AppInfoModule` en `:app` que lo aporta (`contracts.md`, sección 4); `Call.await()` | Interceptores sobre una cadena de OkHttp simulada; `Call.await()` (resultado, error y cancelación) con una `Call` falsa | 005, 007, 008, 023 |
| B7 | Tema | Mover el tema de la plantilla (`app/.../ui/theme/`) a `:presentation/theme` con la paleta fija y la tipografía de `visual-criteria.md` (sin color dinámico); `MainActivity` aplica el tema | Ninguno (UI) | 003, 013; diseño `visual-criteria.md` (Approved) |
| B8 | Build de release | `optimization { enable = true }` en la release de `:app`; firma con `keystore.properties` si existe; carpeta `src/main/keepRules/`; `.gitignore` con `keystore.properties`, `*.jks` y `*.keystore` | Ninguno (`./gradlew assembleRelease` compila sin clave) | 017, 019 |

- **Fuera de la base común:** las dependencias de navegación (ADR-015) entran en el paso 7
  de la pantalla de búsqueda, junto con `AppNavKey` y `AppNavigation`. Las de Room 3
  (ADR-034) entran en el paso F3 del bloque de favoritos (`ui-models.md`, 7.3); la base
  común no cambia.
- **Hasta B7**, `MainActivity` puede seguir mostrando el contenido de la plantilla; no se
  crean pantallas en la base común.
- **Fichero provisional de `:domain` (B2):** Lint en `:domain` falla con `LintError`
  ("No .class files were found") mientras el módulo no tiene clases. B2 crea
  `domain/src/main/kotlin/com/javiervav/librarycatalog/domain/DomainPlaceholder.kt` con
  una única declaración `internal object DomainPlaceholder`, sin miembros ni lógica, sin
  referencias desde ningún sitio y con un comentario que diga por qué existe y cuándo se
  borra. Sustituye al `.gitkeep` de ese paquete. No se desactiva `LintError` ni se
  suprime nada. El paso 1 (Dominio) de búsqueda y resultados (`ui-models.md`, 7.1) lo
  borra en cuanto crea las primeras clases reales de `:domain`. Decidido por el usuario
  el 2026-12-08 (`docs/open-questions.md`, pregunta 27, opción b).
- **Versiones para el User-Agent (B6):** llegan a `:data` en `AppInfo`, aportado por
  `AppInfoModule` de `:app` (`contracts.md`, sección 4). Sustituye al mecanismo
  provisional de B6 con dos `String` con `@Named`. Decidido por el usuario el 2026-12-08
  (`docs/open-questions.md`, pregunta 29, opción B), sin ADR.
- **Sin `app/proguard-rules.pro` (corrección de B8):** el fichero de la plantilla solo
  tenía comentarios y nada lo referencia (sin `proguardFiles`; ADR-019). Se borra para que
  nadie escriba reglas en un fichero que no se aplica; las reglas propias van solo en
  `app/src/main/keepRules/*.keep`. Decidido por el usuario el 2026-12-08, sin ADR (aplica
  ADR-019).
- **`build/` ignorado en todos los módulos (corrección de B8):** el `.gitignore` raíz
  solo ignoraba `/build` (la raíz) y solo `:app` tenía su propio `.gitignore`; el `build/`
  de `:data`, `:domain` y `:presentation` no estaba ignorado en el repositorio. En el
  `.gitignore` raíz, `/build` pasa a `build/` (sin ancla: cubre la raíz y cualquier
  módulo, también los futuros; como la plantilla Android de github/gitignore) y se borra
  `app/.gitignore`, que queda redundante. No hay `.gitignore` por módulo. Decidido por el
  usuario el 2026-12-08, sin ADR (higiene del repositorio).
- **Tarea de corrección de B8 (un solo commit):** borrar `app/proguard-rules.pro`; en el
  `.gitignore` raíz, cambiar `/build` por `build/` sin tocar el resto de líneas; borrar
  `app/.gitignore`. Nada más; no tocar `.git/`. Comprobar con
  `git check-ignore -v app/build data/build domain/build presentation/build` que las
  cuatro rutas las ignora la regla `build/` del `.gitignore` raíz (no `.git/info/exclude`,
  que en el ordenador del usuario también las excluye y haría inútil mirar `git status`),
  y que pasan `./gradlew assembleRelease` (sin clave), los tests unitarios y `./gradlew lint`
  sin errores ni avisos.

### Revisión por bloques (ADR-026)

```mermaid
graph TD
    S["Paso N: developer<br/>(commits)"] --> R["reviewer revisa el paso"]
    R -- "bloqueos<br/>(máx. 2 vueltas)" --> S
    R -- "aprobado y paso terminado" --> N{"¿Último paso<br/>del bloque?"}
    N -- "no" --> S2["Paso N+1"]
    N -- "sí" --> U["Usuario revisa el bloque"]
    R -- "pregunta para architect/designer<br/>o bloqueos tras 2 vueltas" --> STOP["Parada: aviso al usuario"]
```

1. **Bloques:** base común, búsqueda y resultados, y ficha. Una pantalla futura es un
   bloque nuevo: favoritos (rama `feature/favorites`, pasos F1 a F11 de `ui-models.md`,
   sección 7.3; aprobado el 2026-12-09, sin decisiones pendientes) incluye también los cambios de la ficha y la
   navegación con pestañas. Reordenar favoritos (rama `feature/favorites-reorder`,
   apilada sobre `feature/favorites` por decisión del usuario; pasos R1 a R5 de
   `ui-models.md`, sección 7.4; ADR-037 a ADR-039, Accepted el 2026-12-10, sin decisiones
   pendientes). No añade módulos, paquetes ni dependencias. Tarjeta de favorito con varios
   ejemplares (rama `feature/favorites-copies`, apilada sobre `feature/favorites-reorder`
   por decisión del usuario; pasos U1 y U2 de `ui-models.md`, sección 7.5; ADR-040,
   Accepted el 2026-12-10, sin decisiones pendientes): solo `:presentation`, sin
   módulos, paquetes ni dependencias nuevos. Tarjeta de socio y barra de tres elementos
   (rama `feature/member-card` desde `main`; pasos M1 a M14 de `ui-models.md`, sección
   7.7; ADR-041 a ADR-045, Accepted el 2026-12-11, sin decisiones pendientes): cambios de
   módulos en la sección "Tarjeta de socio". Implementado y probado por el usuario en
   dispositivo el 2026-12-11 (`ui-models.md`, 7.7, "Estado del bloque").
   Portadas (rama `feature/covers` desde `main`; pasos C1 a C8 de `ui-models.md`, 7.8):
   **listo** (ADR-046 a ADR-048 Accepted; diseño Approved el 2026-12-17); la rama no se
   fusiona hasta la prueba de cobertura del usuario (ADR-046, condición c). Ampliación en la
   misma rama (`ui-models.md`, 7.8.1): C9 hecho (ADR-050); C10 a C12 listos (ADR-051, Accepted
   el 2026-12-17); C13 listo tras C12 (diseño Approved mantenido por el usuario, 2026-12-17).
   Portada ampliada en la ficha (rama `feature/detail-cover-zoom` desde `main`; pasos Z1 y Z2
   de `ui-models.md`, 7.10): **Z1 listo**, Z2 tras Z1 aprobado (ADR-055 Accepted, 2026-12-23;
   diseño aprobado).
   Reordenar con el modo "Mover" (rama `feature/favorites-move-mode` desde `main`; pasos O1 → O2 →
   O3 de `ui-models.md`, 7.11): **O1 listo**, O2 tras O1 aprobado y O3 tras O2 aprobado (ADR-056
   Accepted, 2026-12-24; diseño M1 aprobado).
   Solo `:presentation` (paquetes `favorites` y `navigation`). Sin módulos, paquetes ni
   dependencias nuevos, y ninguna dependencia que quitar: el arrastre que se retira usaba solo
   Compose Foundation.
   Lista compacta de Favoritos (rama `feature/favorites-compact-list` desde `main`; pasos T1 a T6 de
   `ui-models.md`, 7.12 y 7.13): **listos**, en orden (ADR-057, ADR-058 y ADR-059 Accepted y diseño
   Approved, 2026-12-28). Solo `:presentation` (paquetes
   `favorites`, `detail` y `common`), sin módulos ni dependencias nuevos.
   Novedades de cómic (rama `feature/comic-news` desde `main`; pasos N0 a N9 de `ui-models.md`, 7.14):
   N0 superado; **N1 a N9 listos**, en orden (ADR-060 a ADR-064 Accepted, 2026-12-29;
   diseño Approved). Paquete nuevo
   `comicnews` en `:presentation`, tercera base de datos en `:data` (`comic_news.db`) y piezas nuevas en
   los paquetes existentes de `:domain` y `:data`. Sin módulos, dependencias ni permisos nuevos; `:app`
   no cambia.
   Más de este autor (rama `feature/more-by-author` desde `main`; pasos W1 a W7 de `ui-models.md`, 7.16):
   **listos**, en orden (ADR-066 a ADR-068 Accepted, 2026-12-29; diseño Approved). Paquete nuevo
   `authorbooks` en `:presentation`; varias piezas de `search` pasan a `common`. Sin módulos, dependencias ni
   permisos nuevos; `:app` no cambia. W8 (ordenar por año): **listo** tras W7 (ADR-069 Accepted).
   Filtro de las temáticas (rama `feature/theme-filter`; pasos L1 a L5 de `ui-models.md`, 7.21): **listos**, en orden
   (ADR-078, ADR-079 y ADR-081 Accepted, 2027-01-01; diseño Approved). Después, Explorar infantil (rama `feature/explore-children`
   desde `main`; pasos I1 a I5 de 7.22): **listos**, en orden (ADR-076, ADR-077, ADR-080 y ADR-082 Accepted, 2027-01-01). Los dos, sin módulos, paquetes, dependencias ni permisos nuevos.
2. **Revisión automática de cada paso:** el reviewer revisa los commits del paso. Solo
   los bloqueos vuelven al developer, como máximo dos vueltas. Desviaciones menores y
   sugerencias se acumulan para el usuario.
3. **Encadenamiento:** un paso empieza solo si el anterior está aprobado sin bloqueos y
   terminado (compila, tests y `./gradlew lint` sin errores ni avisos).
4. **Parada inmediata:** pregunta para el architect o el designer (o anotación en
   `docs/open-questions.md`), bloqueos tras dos vueltas, o algo no respaldado por un ADR
   aceptado o un diseño aprobado.
5. **Revisión del usuario al final del bloque:** informes de cada paso, sugerencias
   acumuladas y lista de commits. Los cambios que pida se encargan antes del bloque
   siguiente.
6. **HTML del OPAC:** se guarda antes de empezar el bloque de cada pantalla; si falta, se
   para antes del paso 2 (parser).
7. La coordinación la hace la conversación principal de Claude Code, que lanza al
   developer y al reviewer en secuencia.
