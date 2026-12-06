# ADR-008: Inyección de dependencias
- Status: Accepted
- Date: 2026-12-05
- Depends on: ADR-003, ADR-004, ADR-005, ADR-006

## Context
Hay que decidir cómo se construye y conecta el grafo de objetos de la app: ViewModels,
casos de uso, repositorios, fuentes de datos, el `OkHttpClient` único (ADR-005) y el
`CoroutineDispatcher` del parseo (ADR-005). ADR-003 asigna a `:app` la tarea de conectar
implementaciones con interfaces, pero no fija el mecanismo.

Objetivo declarado por el usuario (2026-12-05): este proyecto será la **base de futuros
proyectos**, algunos grandes. Debe **escalar sin refactors**, ser **solo Android** (sin
Kotlin Multiplatform) y priorizar **lo estándar** frente a lo más moderno.

Restricciones de ADRs aceptados:
- **ADR-003:** `:domain` no depende de nada salvo la stdlib y `kotlinx-coroutines-core`
  (sin anotaciones). `:data` y `:domain` son módulos Kotlin/JVM puros. Las fuentes de datos
  de `:data` son `internal`. Los ViewModels reciben solo casos de uso.
- **ADR-004:** ViewModels públicos que extienden `MviViewModel`; `Mutation` pública,
  reducer `internal`.
- **ADR-005:** un único `OkHttpClient` para toda la app; parseo en un `CoroutineDispatcher`
  recibido por constructor.
- **ADR-006:** Kotlin 2.4.21, AGP 9.3.3, Gradle 9.6.0, compileSdk 37, minSdk 26. Si se
  necesita KSP, su versión se declara en el `buildscript` raíz.

Hechos verificados (2026-12-05):
- **Dagger/Hilt:**
  - 2.61 (02-12) es la última. Cambios incompatibles: detección de claves duplicadas en
    multibinding de mapas activada por defecto, validación estricta de `@AssistedInject`
    activada por defecto y rechazo de clases y miembros `private` de Kotlin. El plugin de
    Gradle de Hilt admite proyectos Kotlin Multiplatform Android Library.
  - 2.60.1 (06-07): solo corrección de errores (regresión de 2.60 con opciones como
    `fastInit` en las tareas de agregación).
  - 2.60 (26-06): elimina multidex, sube el minSdk de Hilt a 23, actualiza a Kotlin 2.3.21
    y el plugin de Hilt da error si se fija un flag que controla él.
  - 2.59 añadió soporte de AGP 9; 2.59.1 exige AGP ≥ 9.0.0 para el plugin de Gradle de Hilt.
  - POM de `hilt-android` 2.60 y 2.61: `kotlin-stdlib` 2.3.21; 2.59.2: 2.2.20.
  - El KSP de Dagger es estable desde 2.60 con KSP ≥ 2.3.9.
  - `hilt-android` depende de `hilt-core` (POM). La documentación de Hilt **no** explica su
    uso en módulos JVM puros (no verificado).
- **KSP:** 2.3.15 (03-12) es la última. Exige KGP ≥ 2.2.10 y Gradle ≥ 8.13; desde 2.3.12,
  AGP ≥ 8.12.0 (no se repite en notas posteriores). 2.3.13 tenía una regresión en
  ejecuciones concurrentes, corregida en 2.3.14. Desde KSP 2.3.0 su versión no depende de
  la de Kotlin.
- **kapt:** no funciona con el Kotlin integrado de AGP 9 salvo con el plugin de
  compatibilidad `com.android.legacy-kapt`. Google recomienda KSP.
- **androidx.hilt:** 1.4.0 (01-07-2026) es la última estable; no hay alpha ni beta más
  recientes. Exige KGP ≥ 2.2.0 y, con Compose, AGP ≥ 9.2.0. `hiltViewModel()` está en
  `androidx.hilt:hilt-lifecycle-viewmodel-compose` (paquete
  `androidx.hilt.lifecycle.viewmodel.compose`) desde 1.3.0, sin depender de
  `androidx.navigation`. POM 1.4.0: stdlib 2.2.20, `hilt-android` 2.59,
  `lifecycle-viewmodel-compose` 2.11.0. 1.4.0 añade `rememberHiltViewModelFactory()`.
- **Navigation 3:** tiene una receta oficial para pasar argumentos a ViewModels con Hilt
  (`@AssistedInject` + `creationCallback` en `hiltViewModel`, con
  `rememberViewModelStoreNavEntryDecorator`).
- **Koin:** 4.2.2 es la última estable (compilada con Kotlin 2.3.20; POM stdlib 2.3.20).
  4.1.1 usa stdlib 2.1.21. 4.3.0-Beta1 en Maven (2026-11-04). Resuelve el grafo en
  ejecución. Multiplataforma.
- **Metro:** 1.6.0 (16-11-2026; fuente klibs.io, **no oficial**) exige Kotlin ≥ 2.3.0, con
  2.5.0 entre las versiones probadas. Es un plugin del compilador. Multiplataforma.
- **Inyección manual:** Google la documenta (`AppContainer` +
  `viewModelFactory { initializer { } }` + `viewModel(factory = ...)`), pero recomienda Hilt
  "cuando sea posible".

Compatibilidad de Hilt con la base de ADR-006 (verificada salvo donde se indica):
Dagger 2.61 (stdlib 2.3.21) se lee sin riesgo con Kotlin 2.4.21; KSP 2.3.15 exige
KGP ≥ 2.2.10, Gradle ≥ 8.13 y AGP ≥ 8.12; el plugin de Hilt exige AGP ≥ 9.0.0; minSdk de
Hilt 23 ≤ 26; androidx.hilt 1.4.0 exige AGP ≥ 9.2.0 con Compose. Todo encaja con
AGP 9.3.3, Gradle 9.6.0 y minSdk 26.

## Options considered

### Option A - Inyección manual
- Pros: sin dependencias ni procesamiento de anotaciones; build más simple; encaja con
  ADR-003 sin cambios.
- Contras: un contenedor central que crece con cada clase; en un proyecto grande obliga a
  migrar a una librería (contrario a "escalar sin refactors"). Google recomienda Hilt
  cuando sea posible.

### Option B - Hilt con KSP
- Pros:
  1. Estándar de Google: documentación e integración oficial con ViewModel, WorkManager y
     Navigation 3.
  2. El grafo se comprueba en compilación.
  3. Escala sin un punto central: `@Inject constructor` y un `@Module @InstallIn` por
     módulo.
  4. Ámbitos estándar con ciclo de vida gestionado (`@Singleton`,
     `@ActivityRetainedScoped`, `@ViewModelScoped`), con `SavedStateHandle` inyectado.
  5. Sin reflexión en ejecución.
  6. `@TestInstallIn` para los tests de UI futuros. Los tests unitarios siguen con fakes
     por constructor.
- Contras:
  1. Depende del ritmo de Dagger y de Google para AGP y Kotlin nuevos (el soporte de AGP 9
     no llegó hasta 2.59).
  2. Compilación más compleja: plugin KSP y plugin de Hilt (transformación de bytecode y
     tarea de agregación). Más lenta; no se ha medido.
  3. No es multiplataforma (no importa: solo Android).
  4. Choques con ADRs aceptados:
     a) ADR-003 prohíbe anotaciones en `:domain`. Salidas: `@Provides` en `:app` por cada
        caso de uso, o un ADR que sustituya a ADR-003 en ese punto para permitir solo
        `javax.inject` en `:domain` y `:data`.
     b) Fuentes de datos `internal` en `:data`: el `@Module` de Hilt tendría que vivir en
        `:data`, con Dagger y `hilt-core` como dependencias. Que funcione con `internal`
        es una suposición por verificar.
  5. Las anotaciones se extienden por el código: cambiar de librería obligaría a tocar
     casi todas las clases.
  6. Curva de aprendizaje y mensajes de error de Dagger poco claros.

### Option C - Koin
- Pros: DSL simple, sin generación de código, multiplataforma.
- Contras: el grafo se resuelve en ejecución (errores en ejecución, no en compilación);
  no es el estándar de Google.

### Option D - Metro
- Pros: plugin del compilador, comprobación en compilación, multiplataforma, rápido.
- Contras: no es el estándar de Google; versión verificada solo en fuente no oficial;
  exige seguir de cerca las versiones de Kotlin.

### Estado del debate
- 2026-12-05: el usuario fija el objetivo: base reutilizable para proyectos futuros,
  escalable sin refactors. Responde a las preguntas clave: (1) Kotlin Multiplatform en el
  futuro: **no**, solo Android; (2) prioridad: **lo estándar**; (3) acepta subir de
  Kotlin 2.2.10.
- 2026-12-05: el usuario descarta la inyección manual (Option A) por el objetivo de
  escalar sin refactors, y Metro (Option D) porque no hay Kotlin Multiplatform y prefiere
  lo estándar.
- 2026-12-05: dirección acordada: **Hilt con KSP y la última versión de Dagger**. Para
  ello había que subir Kotlin: ADR-006 (AGP 9.3.3 + Kotlin 2.4.21), Accepted el
  2026-12-05.
- 2026-12-05: propuesta del architect, **pendiente de debate**:
  - Hilt con KSP y la última versión de Dagger (2.61 a fecha de hoy).
  - Un ADR aparte que sustituya a ADR-003 en ese punto para permitir solo las anotaciones
    estándar `javax.inject` (JSR-330, no de Hilt) en `:domain` y `:data`. Así se limita la
    dependencia de Hilt: las clases de dominio y datos no se tocarían al cambiar de
    librería.
- 2026-12-05: re-verificadas las versiones (Dagger 2.61, KSP 2.3.15, androidx.hilt 1.4.0):
  sin cambios respecto a la sesión anterior.
- 2026-12-05: el usuario pregunta si la salida A (permitir `@Inject` en `:domain` y `:data`)
  obliga a convertir esos módulos en módulos Android. Verificado: `javax.inject:javax.inject:1`,
  `com.google.dagger:dagger` 2.61 y `com.google.dagger:hilt-core` 2.61 se publican como JAR
  (no AAR), así que no hacen falta módulos Android. `dagger` 2.61 depende de `javax.inject`,
  `jakarta.inject-api` 2.0.1 y `jspecify`. **No verificado:** la documentación oficial de
  Hilt (dagger.dev/hilt/gradle-setup) solo describe módulos Android; que un `@Module
  @InstallIn` en un módulo Kotlin/JVM puro funcione con la agregación de Hilt es una
  suposición pendiente de verificar.
- 2026-12-05: el usuario elige la **salida A** al choque con ADR-003: permitir la anotación
  estándar `@Inject` (`javax.inject`) en `:domain` y `:data`. Se formalizará en ADR-009,
  que sustituirá a ADR-003 solo en ese punto y se abrirá cuando este ADR esté Accepted.
  Si `:data` necesita además `dagger` y `hilt-core` para su `@Module` se decide en la
  subdecisión 2. Pendiente de verificar si `:domain` y `:data` necesitan ejecutar el
  compilador de Dagger (KSP) o si basta con que lo ejecute `:app`.
- 2026-12-05: subdecisión 1. Opciones: Dagger 2.61 (la última, tres días, con cambios
  incompatibles que no afectan a un proyecto vacío y validaciones más estrictas) o 2.60.1
  (cinco meses sin fallos conocidos; obligaría a migrar más tarde con código ya escrito).
  El architect recomienda 2.61. El usuario elige **Dagger 2.61** (Hilt 2.61). Pendiente de
  confirmar con el usuario si un parche (2.61.x) puede subirse sin ADR nuevo.
- 2026-12-05: subdecisión 4. Opciones: `hiltViewModel()` de
  `androidx.hilt:hilt-lifecycle-viewmodel-compose` 1.4.0 (forma actual, sin dependencia de
  navegación) o del artefacto antiguo `hilt-navigation-compose` (ata `:presentation` a la
  navegación clásica). El usuario elige **`hiltViewModel()` de
  `hilt-lifecycle-viewmodel-compose` 1.4.0**, llamado desde el composable con estado
  (ADR-004). Los ViewModels llevan `@HiltViewModel` y `@Inject constructor`. El paso de
  argumentos de navegación a los ViewModels queda fuera de este ADR y se decidirá en el
  ADR de navegación (hay receta oficial para Navigation 3 con `@AssistedInject`).
- 2026-12-05: el architect une las subdecisiones 2 y 5: dónde se construye el
  `OkHttpClient` depende de dónde vive el `@Module` de `:data`. No depende de ADR-009, así
  que se debate en este ADR. Investigación: el uso de `hilt-core` + KSP con
  `hilt-compiler` en un módulo Kotlin/JVM puro solo aparece en fuentes de la comunidad
  (artículo y repositorio de ejemplo de un particular, que lo presenta como
  experimental). **Sin confirmación oficial.**
- 2026-12-05: opciones presentadas para la ubicación del `@Module` de `:data`: A) `:data`
  JVM puro con `hilt-core` + KSP, validado con una prueba mínima del developer; B)
  convertir `:data` en librería Android con `hilt-android` (configuración documentada;
  requiere un ADR que cambie lo acordado en ADR-003 y ADR-005); C) `@Module` en `:app`
  (rompe dos reglas de ADR-003). El architect recomendó A con red de seguridad.
- 2026-12-05: el usuario indica que **lo estándar es importante** y pregunta si añadir Room
  en el futuro obligaría a convertir `:data` en módulo Android. Verificado: Room 2.8.5
  (09-09-2026) es la última estable; desde 2.7.0 es multiplataforma (Android, iOS, JVM de
  escritorio…), pero en Android la base de datos se crea con un `Context`
  (`Room.databaseBuilder(context, …)`, `Context.getDatabasePath`); la variante JVM es para
  escritorio. En la práctica, el módulo que cree la base de datos Room en una app Android
  debe ser un módulo Android: `:data` convertido o un módulo de persistencia propio, como
  ya preveía ADR-003. Existe además Room 3 (`androidx.room3`) en alpha (3.1.0-alpha04).
  Con esto el architect cambia su recomendación a **B**.
- 2026-12-05: subdecisión 2. El usuario elige la **opción B**: `:data` pasa a ser librería
  Android con `hilt-android`, y su `@Module` vive en `:data`, donde las fuentes de datos
  siguen siendo `internal`. `:domain` sigue siendo Kotlin/JVM puro. El cambio de tipo de
  `:data` se formalizará en su propio ADR (ADR-010), que sustituirá en ese punto a ADR-003
  y ADR-005; se abrirá cuando este ADR esté Accepted.
- 2026-12-05: subdecisión 5, consecuencia de la 2: el `OkHttpClient` único se crea con
  `@Provides @Singleton` en el `@Module` de `:data`. `:app` no depende de OkHttp. Su
  configuración (User-Agent, idioma, timeouts) la fija ADR-007.
- 2026-12-05: subdecisión 6 presentada. Google recomienda inyectar los dispatchers y no
  usarlos fijos en el código (guía oficial de buenas prácticas de corrutinas), pero no
  dice cómo distinguirlos con Hilt. Opciones: A) un calificador `@Qualifier`
  (`javax.inject`) por dispatcher, con `@Provides`; es el patrón habitual con Hilt y el que
  usa la app de ejemplo de Google Now in Android (`@Dispatcher` con enum), dato visto solo
  en una réplica no oficial de un PR, **no verificado en el repositorio oficial**; B) una
  interfaz envoltorio (`DispatcherProvider`) con una propiedad por dispatcher. El
  architect recomienda A, con `Dispatchers.Default` para el parseo (trabajo de CPU).
- 2026-12-05: subdecisión 6. El usuario elige la **opción A**: un calificador
  `@Qualifier` (`javax.inject`) por dispatcher, provisto con `@Provides`; el parseo usa
  `Dispatchers.Default`.
- 2026-12-05: subdecisión 7 (visibilidad), analizada sin alternativas reales:
  - ADR-004 ya fija ViewModels públicos, así que `@HiltViewModel` no cambia nada.
  - Dagger 2.61 rechaza clases y miembros `private` de Kotlin: los constructores con
    `@Inject` y lo que Hilt inyecte no pueden ser `private`.
  - Oficial (dagger.dev/hilt/modules): el ejemplo de `@InstallIn` usa un
    `internal object FooModule`, y restringir la visibilidad de los módulos de Hilt es
    una buena práctica ("restricting visibility of Hilt modules is a best practice").
    Por tanto, el `@Module` de `:data` puede ser `internal` y enlazar implementaciones
    `internal`.
  - Comunidad (no oficial): un módulo `public` no puede exponer en sus funciones tipos
    `internal` (error del compilador de Kotlin); un `@Module` `internal` con `@Binds` de
    clases `internal` compila y funciona.
- 2026-12-05: ubicación del calificador del dispatcher. Opciones: A) en `:data`, su único
  usuario (Google recomienda que la capa de datos sea responsable de los hilos); B) en
  `:domain`, para uso futuro de cualquier capa. El usuario elige **A, en `:data`**. Si otro
  módulo lo necesita más adelante, moverlo solo cambia los `import`.
- 2026-12-05: el usuario pregunta si un parche (2.61.x) puede subirse sin ADR nuevo. Como
  afecta a todas las librerías y ADR-002 exige un ADR para cambiar las versiones base, se
  decide **dejarlo fuera de este ADR** y tratarlo en un ADR general aparte (registrado en
  `docs/open-questions.md`). Mientras tanto, cualquier cambio de versión requiere un ADR.

Subdecisiones (todas resueltas el 2026-12-05; ver las entradas del debate. La 3 queda
resuelta por la elección de `@Inject` en `:domain`, a formalizar en ADR-009):
1. Versión de Dagger: 2.61 (tres días, con cambios incompatibles) o 2.60.1.
2. Dónde viven los `@Module` y cómo se resuelven las fuentes de datos `internal` de
   `:data`.
3. Casos de uso: `@Inject constructor` (requiere el ADR que sustituye a ADR-003) o
   `@Provides` en `:app`.
4. Obtención del ViewModel en Compose: `hiltViewModel()` de
   `hilt-lifecycle-viewmodel-compose`, y argumentos de navegación con `@AssistedInject`
   (receta de Navigation 3).
5. Construcción del `OkHttpClient` único (ADR-005) como `@Singleton`.
6. Inyección del `CoroutineDispatcher` del parseo (ADR-005), con calificador.
7. Impacto en la visibilidad de los ViewModels (ADR-004: ViewModels públicos, `Mutation`
   pública, reducer `internal`) y en la regla de Dagger 2.61 que rechaza miembros
   `private`.

## Decision
Se adopta la **Option B: Hilt con KSP**, con estas subdecisiones:

| Punto | Decisión |
|-------|----------|
| Librería y procesamiento | Hilt con KSP; no se usa kapt |
| Versiones | Dagger/Hilt 2.61; KSP 2.3.15, declarado en el `buildscript` raíz; `androidx.hilt:hilt-lifecycle-viewmodel-compose` 1.4.0 |
| ViewModels | `@HiltViewModel` + `@Inject constructor`; el composable con estado los obtiene con `hiltViewModel()` de `hilt-lifecycle-viewmodel-compose` (ADR-004) |
| Configuración de `:data` | Un `@Module` `internal` con `@InstallIn(SingletonComponent::class)` en `:data`, que enlaza las fuentes de datos `internal` y los repositorios. `:data` pasa a ser librería Android (ADR-010) |
| `OkHttpClient` | Único, con `@Provides @Singleton` en el `@Module` de `:data`; `:app` no depende de OkHttp. Su configuración la fija ADR-007 |
| Dispatchers | Se inyectan con un calificador `@Qualifier` (`javax.inject`) por dispatcher, definido en `:data`; el parseo usa `Dispatchers.Default` |
| Visibilidad | Nada `private` en clases con `@Inject` ni en lo que Hilt inyecta (Dagger 2.61); los `@Module` son `internal` |
| Tests unitarios | Sin Hilt: construcción por constructor con fakes |
| Casos de uso | `@Inject constructor` con `javax.inject` en `:domain` (ADR-009) |

Motivo:
- Es el estándar de Google para Android, con integración oficial con ViewModel, Compose y
  Navigation 3, y encaja con el objetivo del usuario: base reutilizable, solo Android,
  estándar y escalable sin refactors.
- El grafo se comprueba en compilación y no usa reflexión en ejecución.
- Escala sin un punto central: cada módulo declara sus propias conexiones.
- Las versiones son compatibles con la base de ADR-006.

Fuera de este ADR: paso de argumentos de navegación a los ViewModels (ADR de navegación),
configuración del `OkHttpClient` (ADR-007) y política de parches de versión (ADR general
aparte).

Aprobado por el usuario el 2026-12-05.

## Consequences
- **Versiones:**

  | Pieza | Versión |
  |-------|---------|
  | Dagger / Hilt (`hilt-android`, `hilt-compiler`, plugin `com.google.dagger.hilt.android`) | 2.61 |
  | KSP (`com.google.devtools.ksp`), declarado en el `buildscript` raíz (ADR-006) | 2.3.15 |
  | `androidx.hilt:hilt-lifecycle-viewmodel-compose` | 1.4.0 |

  Compatibles con Kotlin 2.4.21, AGP 9.3.3, Gradle 9.6.0 y minSdk 26 (ver Context). No se
  usa kapt.
- **Por módulo:**
  - `:app`: plugin de Hilt, KSP con `hilt-compiler`, `hilt-android`. `Application` con
    `@HiltAndroidApp` y `MainActivity` con `@AndroidEntryPoint`. No contiene `@Module` de
    red ni de datos.
  - `:presentation`: plugin de Hilt, KSP con `hilt-compiler`, `hilt-android` y
    `hilt-lifecycle-viewmodel-compose`. ViewModels con `@HiltViewModel` y
    `@Inject constructor`; el composable con estado los obtiene con `hiltViewModel()`.
  - `:data`: librería Android (ADR-010) con plugin de Hilt, KSP con `hilt-compiler` y
    `hilt-android`. Un `@Module` `internal` con `@InstallIn(SingletonComponent::class)`
    que provee el `OkHttpClient` (`@Provides @Singleton`), el dispatcher del parseo
    (`@Provides` con su calificador) y enlaza interfaces con implementaciones (`@Binds`).
    El calificador del dispatcher se define en `:data`.
  - `:domain`: Kotlin/JVM puro; solo `@Inject` de `javax.inject` en los casos de uso
    (ADR-009).
- **Reglas nuevas para `conventions.md`:**
  - Las clases con `@Inject` y lo que Hilt inyecta no son `private` (Dagger 2.61).
  - Los `@Module` son `internal` y viven en el módulo cuyas clases conectan.
  - Los dispatchers no se fijan en el código: se inyectan con un calificador por
    dispatcher.
  - Los tests unitarios no usan Hilt: construyen las clases por constructor con fakes.
- **Dependencias:** la implementación requiere que ADR-009 (`@Inject` en `:domain` y
  `:data`) y ADR-010 (`:data` como librería Android) estén Accepted.
- **Fuera de este ADR:**
  - Paso de argumentos de navegación a los ViewModels: ADR de navegación.
  - Configuración del `OkHttpClient`: ADR-007.
  - Política de parches de versión: ADR general aparte.
- **Riesgos:** Dagger 2.61 tiene tres días; si aparece un fallo, el developer lo registra
  en `docs/open-questions.md`. Que `:domain` no necesite ejecutar el compilador de Dagger
  está pendiente de verificar en ADR-009.
- **Documentos que se actualizarán al aceptar:** `modules.md` (dependencias y ubicación de
  los `@Module`) y `conventions.md` (reglas de inyección).
- **Tarea para el developer**, tras las de ADR-002/ADR-006, ADR-003, ADR-009 y ADR-010:
  configurar Hilt según la tabla anterior y comprobar que `./gradlew build` y los tests
  unitarios pasan.

## Sources
| Fuente | Dato verificado | Fecha de consulta |
|--------|-----------------|-------------------|
| https://github.com/google/dagger/releases | Dagger 2.61 (02-12), 2.60.1 (06-07), 2.60 (26-06), cambios incompatibles; 2.59 soporte de AGP 9, 2.59.1 exige AGP ≥ 9.0.0. Años no visibles en la página; se asume 2026 | 2026-12-05 |
| https://repo1.maven.org/maven2/com/google/dagger/hilt-android/2.60/hilt-android-2.60.pom y .../2.61/... | `kotlin-stdlib` 2.3.21; dependencia de `hilt-core` | 2026-12-05 |
| https://repo1.maven.org/maven2/com/google/dagger/hilt-android/2.59.2/hilt-android-2.59.2.pom | `kotlin-stdlib` 2.2.20 | 2026-12-05 |
| Metadatos Maven del plugin de Gradle de Hilt | `lastUpdated` 2026-12-02 (2.61) | 2026-12-05 |
| https://dagger.dev/dev-guide/ksp | KSP de Dagger estable desde 2.60 con KSP ≥ 2.3.9 | 2026-12-05 |
| https://github.com/google/ksp/releases | KSP 2.3.15 (03-12): KGP ≥ 2.2.10, Gradle ≥ 8.13; 2.3.12: AGP ≥ 8.12.0; regresión en 2.3.13 corregida en 2.3.14; desde 2.3.0 versión independiente de Kotlin | 2026-12-05 |
| https://developer.android.com/jetpack/androidx/releases/hilt | androidx.hilt 1.4.0 (01-07-2026) última estable; KGP ≥ 2.2.0; AGP ≥ 9.2.0 con Compose; `hiltViewModel()` en `hilt-lifecycle-viewmodel-compose` desde 1.3.0; `rememberHiltViewModelFactory()` | 2026-12-05 |
| POM de `androidx.hilt:hilt-lifecycle-viewmodel-compose:1.4.0` | stdlib 2.2.20, `hilt-android` 2.59, `lifecycle-viewmodel-compose` 2.11.0 | 2026-12-05 |
| https://developer.android.com/guide/navigation/navigation-3/recipes/passingarguments | Receta oficial: `@AssistedInject` + `creationCallback` en `hiltViewModel`, con `rememberViewModelStoreNavEntryDecorator` | 2026-12-05 |
| https://developer.android.com/build/migrate-to-built-in-kotlin | kapt solo con `com.android.legacy-kapt` en el Kotlin integrado de AGP 9; se recomienda KSP | 2026-12-05 |
| Documentación de Android sobre inyección manual (developer.android.com/training/dependency-injection/manual) | `AppContainer` + `viewModelFactory`; recomendación de Hilt "cuando sea posible" | 2026-12-05 |
| Maven Central (Koin) | Koin 4.2.2 última estable (stdlib 2.3.20); 4.1.1 (stdlib 2.1.21); 4.3.0-Beta1 (2026-11-04) | 2026-12-05 |
| https://repo1.maven.org/maven2/javax/inject/javax.inject/1/ | `javax.inject` 1 publicado como JAR | 2026-12-05 |
| https://repo1.maven.org/maven2/com/google/dagger/hilt-core/2.61/ | `hilt-core` 2.61 publicado como JAR (sin AAR) | 2026-12-05 |
| https://repo1.maven.org/maven2/com/google/dagger/dagger/2.61/dagger-2.61.pom | `dagger` 2.61: packaging `jar`; depende de `javax.inject` 1, `jakarta.inject-api` 2.0.1 y `jspecify` 1.0.0 | 2026-12-05 |
| https://dagger.dev/hilt/gradle-setup | La configuración documentada solo cubre módulos Android; no menciona módulos JVM puros | 2026-12-05 |
| https://developer.android.com/training/dependency-injection/hilt-multi-module | La generación de código de Hilt necesita acceso desde `:app` a todos los módulos que usan Hilt | 2026-12-05 |
| https://medium.com/@rom.andrushchenko/how-to-use-hilt-in-pure-kotlin-modules-f1e0c3b470b5 y https://github.com/romychab/example-hilt-in-pure-kotlin (**fuentes de la comunidad, no oficiales**) | `hilt-core` + KSP con `hilt-compiler` en un módulo `kotlin("jvm")`; presentado como experimental | 2026-12-05 |
| https://dagger.dev/hilt/modules | Ejemplo con `internal object FooModule` en `@InstallIn`; restringir la visibilidad de los módulos de Hilt es una buena práctica | 2026-12-05 |
| https://slack-chats.kotlinlang.org/t/10489035/hello-to-this-day-i-m-using-a-api-impl-modules-system-for-al y https://herrbert74.github.io/posts/make-everything-internal (**fuentes de la comunidad**) | `@Module` `internal` con `@Binds` de clases `internal` funciona; un módulo `public` no puede exponer tipos `internal` | 2026-12-05 |
| https://dagger.dev/hilt/migration-guide.html | Todo `@Module` debe llevar `@InstallIn`; si no, Hilt no lo usa | 2026-12-05 |
| https://developer.android.com/jetpack/androidx/releases/room | Room 2.8.5 (09-09-2026) última estable; multiplataforma desde 2.7.0; minSdk 23 desde 2.8.0; KSP recomendado | 2026-12-05 |
| https://developer.android.com/kotlin/multiplatform/room | En Android la base de datos se crea con `Context`; la variante JVM es para escritorio; Room 3 (`androidx.room3`) 3.1.0-alpha04 | 2026-12-05 |
| https://developer.android.com/kotlin/coroutines/coroutines-best-practices | "Inject Dispatchers": no fijar `Dispatchers` en el código; inyectarlos para sustituirlos por `TestDispatcher` en los tests | 2026-12-05 |
| identichosting.duckdns.org/android/nowinandroid/pull/2114 (**réplica no oficial**) | Now in Android define un calificador `@Dispatcher` en `NiaDispatchers.kt` | 2026-12-05 |
| klibs.io (**fuente no oficial**) | Metro 1.6.0 (16-11-2026), Kotlin ≥ 2.3.0, probado con 2.5.0 | 2026-12-05 |
