# ADR-012: Librerías y organización de los tests unitarios
- Status: Accepted
- Date: 2026-12-06
- Depends on: ADR-002, ADR-003, ADR-004, ADR-006, ADR-008, ADR-009, ADR-010

## Context
CLAUDE.md exige tests unitarios para dar una tarea por terminada ("compila con ./gradlew
y los tests unitarios pasan"); los tests de UI son una fase posterior. Ningún ADR fija con
qué se escriben: solo ADR-004 fija `kotlinx-coroutines-test` 1.11.0. Sin esta decisión el
developer tendría que improvisar, lo que su rol prohíbe.

Restricciones de ADRs aceptados:
- **ADR-003 y ADR-004:** las dependencias se sustituyen en los tests por *fakes*; los
  ViewModels se prueban con casos de uso reales sobre repositorios fake, sustituyendo
  `Dispatchers.Main`.
- **ADR-006:** Kotlin 2.4.21; Java 17.
- **ADR-008:** los tests unitarios no usan Hilt; las clases se construyen a mano.
- **ADR-009:** `:domain` es un módulo Kotlin/JVM.
- **ADR-007:** los interceptores se prueban con una cadena fake de OkHttp.

Criterios del usuario expresados en el debate: preferir lo estándar; **evitar librerías de
terceros** (fuera de Google, JetBrains y AndroidX), salvo estándares de facto muy
extendidos; estructura escalable para futuros proyectos.

Hechos verificados (2026-12-06):
- **JUnit 4:** última versión 4.13.2 (13-02-2021); sin versiones posteriores. La página
  del proyecto no declara su estado de mantenimiento (se asume congelado).
- **JUnit 6 (Jupiter):** 6.1.3 estable (6.2.0-M1 publicada el 27-11-2026); requiere Java
  17; el motor Vintage (JUnit 4 dentro de JUnit 6) está declarado obsoleto. 6.0 permite
  métodos de test `suspend` y exige Kotlin 2.2 como mínimo.
- **Guía oficial de tests locales de Android:** JUnit 4 como "Required"; no menciona JUnit
  5 ni 6. Recomienda "an assertions library such as junit.Assert, Hamcrest, or Truth".
  Mockito, mockito-kotlin y MockK figuran como opcionales. "Complex mocks should be
  avoided."
- **Guía de tests de corrutinas:** `runTest` y `MainDispatcherRule` como regla de JUnit 4
  (`TestWatcher`).
- **Guía de test doubles:** "Fakes don't require a mocking framework and are lightweight.
  They are preferred."
- **Guía de tests de Flow:** Turbine es "third-party"; para `StateFlow`, "we generally
  recommend treating StateFlow as a data holder and asserting on its value property".
- **`kotlin-test-junit`:** existe en 2.4.21 (versión = Kotlin). Conecta las aserciones de
  `kotlin.test` con JUnit 4.
- **Truth** 1.4.5 (septiembre de 2025). **AssertK** 0.28.1 (abril de 2024). **Turbine**
  1.2.1 (junio de 2025). **MockK** 1.14.13 (01-12-2026). **mockito-kotlin** 6.4.0
  (23-09-2026).
- **Now in Android** declara JUnit 4.13.2, `kotlin-test`, Truth y Turbine; MockK no
  aparece.
- **Gradle test fixtures:** plugin `java-test-fixtures` del núcleo de Gradle; crea
  `src/testFixtures/`; otro módulo lo consume con
  `testImplementation(testFixtures(project(":lib")))`. En módulos Android, la API
  `testFixtures` de AGP está marcada `@Incubating`.

## Options considered
El ADR agrupa cinco puntos de una misma decisión (cómo se escriben los tests unitarios).
Cada uno se debatió por separado.

### Punto 1 - Framework
- **A. JUnit 4.13.2.** Pros: lo documenta Android y lo trae la plantilla; sin
  configuración; `MainDispatcherRule` oficial tal cual; los futuros tests de UI de Compose
  (`compose-ui-test-junit4`) y Robolectric son JUnit 4. Contras: no evoluciona desde 2021.
- **B. JUnit 6 (Jupiter 6.1.3).** Pros: activo; tests parametrizados (útiles en los
  parsers), anidados, extensiones. Contras: no lo documenta Android; requiere configurar
  Gradle (no verificado en fuentes oficiales); `MainDispatcherRule` habría que reescribirlo;
  en la fase de UI convivirían dos frameworks con un puente obsoleto. Los métodos `suspend`
  no sustituyen a `runTest`.

### Punto 2 - Aserciones
- **A. `org.junit.Assert`.** Sin dependencias; API de Java; obliga a convertir tipos a mano.
- **B. `kotlin.test` (`kotlin-test-junit`).** Oficial de Kotlin; versión ligada a Kotlin;
  `assertIs<T>()` comprueba y convierte el tipo (encaja con `Outcome` y los `sealed`);
  `assertFailsWith<T>`. No la cita por nombre la guía de Android.
- **C. Truth 1.4.5.** De Google y citada por la guía; mejores mensajes de fallo. Una
  dependencia más con versión propia; pensada para Java.
- AssertK descartada: sin versiones desde abril de 2024.

### Punto 3 - Tests de `Flow`
- **A. Sin Turbine:** `state.value` y `kotlinx-coroutines-test`, como recomienda la guía
  para `StateFlow`. Los ViewModels usan `MutableStateFlow` (no `stateIn`) y los
  repositorios son `suspend`.
- **B. Turbine 1.2.1:** más cómodo para secuencias de estados; de terceros.

### Punto 4 - Dobles de test
- **A. Solo fakes escritos a mano.** Preferidos por Google; previstos en ADR-003 y
  ADR-004; sin dependencias; prueban comportamiento. Hoy todo lo que se sustituye es una
  interfaz propia o de OkHttp.
- **B. MockK 1.14.13.** Muy extendida y pensada para Kotlin; de terceros; facilita tests
  acoplados a la implementación.
- **C. Mockito + mockito-kotlin 6.4.0.** El más extendido en Java/Android; mismos
  contras que B y adaptador para Kotlin.
- **D. Fakes como norma y MockK permitida** con regla del reviewer. Adecuado para equipos
  grandes; hoy añadiría una dependencia sin uso.

### Punto 5 - Fakes y datos de prueba compartidos entre módulos
- **A. Test fixtures de Gradle en `:domain`.** Oficial de Gradle; un solo fake; sin
  módulos nuevos ni cambios en las dependencias de ADR-003. Compilación de Kotlin en
  `testFixtures` pendiente de confirmar.
- **B. Duplicar el fake** en cada módulo. Sin configuración; dos copias que mantener.
- **C. Módulo `:testing`.** Centraliza; cambia ADR-003; excesivo para un solo fake.

### Propuesta resultante del debate con el usuario
| Punto | Elección | Motivo principal |
|-------|----------|------------------|
| 1. Framework | **A. JUnit 4.13.2** | Estándar de Android; encaja con la futura fase de UI |
| 2. Aserciones | **B. `kotlin.test`** (`kotlin-test-junit`, versión = Kotlin) | `assertIs` con conversión de tipo sobre `Outcome`; sin versión propia |
| 3. `Flow` | **A. Sin Turbine** | Recomendación oficial para `StateFlow`; evitar terceros |
| 4. Dobles | **A. Solo fakes** | Preferidos por Google; ningún caso actual necesita mocks; evitar terceros |
| 5. Compartir | **A. Test fixtures de Gradle en `:domain`** | Solución estándar de Gradle; un solo fake |

#### Detalles propuestos por el architect (sin debate específico; revisar al aceptar)
- **Dependencias de test** (todas `testImplementation`):
  - `junit:junit:4.13.2` (ya en el catálogo de la plantilla).
  - `org.jetbrains.kotlin:kotlin-test-junit`, con la versión de Kotlin del catálogo
    (2.4.21, ADR-006). Se declara el artefacto explícito, sin depender de la inferencia
    automática del plugin de Kotlin.
  - `kotlinx-coroutines-test` 1.11.0 (ADR-004), en los módulos con corrutinas.
- **Uso:** anotaciones de JUnit 4 (`org.junit.Test`, `Rule`, `Before`); aserciones de
  `kotlin.test` (`assertEquals`, `assertIs`, `assertFailsWith`…). No se mezclan con
  `org.junit.Assert`.
- **Nombres de test** con comillas invertidas que describen el comportamiento
  (``fun `skips a result without title`()``).
- **Fakes:** nombre `Fake<Interfaz>` (por ejemplo, `FakeCatalogRepository`). Exponen
  propiedades para fijar la respuesta y, si un test lo necesita, registran lo recibido.
- **Datos de prueba:** funciones con parámetros por defecto, con prefijo `a`/`an`
  (por ejemplo, `aBookSummary(title = …)`), junto a los fakes de su módulo.
- **Ubicación:**
  - `:domain/src/testFixtures/kotlin/`: fakes de las interfaces de `:domain`
    (`FakeCatalogRepository`) y datos de prueba de los modelos de dominio. `:domain`
    aplica `java-test-fixtures`; `:presentation` y `:data` los consumen con
    `testImplementation(testFixtures(project(":domain")))` si los necesitan.
  - `:data/src/test/`: fakes de las fuentes de datos `internal`
    (`FakeCatalogRemoteDataSource`), la cadena fake de OkHttp (ADR-007) y los HTML de
    ejemplo del OPAC en `src/test/resources/`.
  - `:presentation/src/test/`: `MainDispatcherRule` (copiada de la guía oficial) y los
    tests de reducer y ViewModel.
- **Sin `returnDefaultValues`** (ya fijado en ADR-010).

### Estado del debate
- 2026-12-06: el architect abre el ADR porque CLAUDE.md exige tests unitarios y ningún
  ADR fija sus librerías.
- Punto 1: el usuario pregunta qué aporta JUnit 6; el architect enumera tests
  parametrizados, anidados, extensiones, `suspend` (que no sustituye a `runTest`) y
  JSpecify, y mantiene su recomendación. El usuario elige **A, JUnit 4**.
- Punto 2: a petición del usuario, el architect compara el mismo test con las tres
  opciones y verifica que Now in Android usa `kotlin-test` y Truth. El usuario elige
  **B, `kotlin.test`**.
- Punto 3: el usuario declara que **evitar librerías de terceros es importante** y
  confirma **A, sin Turbine**.
- Punto 4: el usuario observa que Mockito y MockK están mucho más extendidas que Turbine.
  El architect muestra un fake con los contratos reales, distingue datos de prueba de
  dobles de dependencias, explica por qué los mocks están extendidos (historia, código
  sin interfaces, casos de interacción) y cómo se aislaría `Context` si apareciera
  (ADR-010 exige ADR; quedaría en una sola fuente de datos). Ante la pregunta de qué
  elegiría en una empresa grande, propone la opción D. El usuario elige **A, solo fakes**.
- Punto 5: el usuario pregunta si con mocks desaparece el problema; el architect aclara
  que los datos de prueba seguirían necesitando compartirse. El usuario elige **A, test
  fixtures**.
- El alcance general del criterio "evitar terceros" queda para un ADR aparte.
- Nombres de los datos de prueba: el usuario plantea `getBookSummary`; el architect lo
  desaconseja (se confunde con `getBookDetail` del código real, que obtiene datos) y
  propone `fakeBookSummary`. El usuario decide **mantener `aBookSummary`**.

## Decision
Se adopta la "Propuesta resultante del debate con el usuario", incluidos los detalles
propuestos por el architect:

- **JUnit 4.13.2** como framework.
- **`kotlin.test`** (`kotlin-test-junit`, versión = Kotlin) para las aserciones.
- **Sin Turbine:** los `StateFlow` se comprueban por su `value`, con
  `kotlinx-coroutines-test`.
- **Solo fakes escritos a mano**; sin librería de mocks.
- **Test fixtures de Gradle en `:domain`** para compartir fakes y datos de prueba.

Motivo:
- Herramientas oficiales de Android, Kotlin y Gradle, sin librerías de terceros
  (criterio del usuario).
- Sigue las guías oficiales de Android (JUnit 4, fakes preferidos, aserciones sobre
  `StateFlow.value`).
- Aserciones tipadas sobre `Outcome` y los tipos `sealed`.
- Encaja con la futura fase de tests de UI, también en JUnit 4.

Aprobado por el usuario el 2026-12-06.

## Consequences
- **Beneficios:**
  - Tests con herramientas oficiales (JUnit, Kotlin, Gradle, kotlinx), sin librerías de
    terceros.
  - Aserciones tipadas sobre `Outcome` y los `sealed` de dominio.
  - Tests que comprueban comportamiento y no se rompen al reorganizar el código interno.
  - La fase de UI (Compose, Robolectric) usará el mismo framework.
- **Costes aceptados:**
  - Escribir y mantener los fakes a mano.
  - JUnit 4 sin evolución; tests parametrizados más verbosos.
  - Una pieza de configuración de Gradle (test fixtures) en `:domain`.
- **Riesgos y supuestos no verificados:**
  - Compilación de Kotlin en `src/testFixtures/kotlin` de un módulo Kotlin/JVM con
    `java-test-fixtures`: se asume que funciona; lo confirmará la primera compilación.
    Si falla, el developer lo anota en `open-questions.md` y se duplica el fake como
    solución temporal.
  - Que Google mantenga JUnit 4 en su documentación a medio plazo.
- **HTML de ejemplo para los tests de parsers:** robots.txt veta `opac-search.pl` a
  agentes automáticos (ADR-001), así que ni el architect ni el developer lo descargan con
  herramientas. El usuario guarda desde su navegador una página de resultados y una ficha
  y las entrega al developer para `:data/src/test/resources/`.
- **Revisión futura:** si aparece un caso que los fakes no cubran (por ejemplo, una clase
  de Android o de terceros sin interfaz), se abre un ADR para añadir una librería de
  mocks con ese caso como justificación. Si aparecen repositorios que devuelvan `Flow`
  (por ejemplo, Room), se usan las herramientas de la guía oficial; Turbine requeriría
  ADR.
- **Documentos que se actualizarán al aceptar:** `conventions.md` (sección de tests) y
  `modules.md` (test fixtures de `:domain` y dependencias de test).
- **Tarea para el developer:** añadir las dependencias de test, aplicar
  `java-test-fixtures` en `:domain` y crear `FakeCatalogRepository` y los datos de prueba
  junto con la implementación de `contracts.md`.

## Sources
| Fuente | Dato verificado | Fecha de consulta |
|--------|-----------------|-------------------|
| https://developer.android.com/training/testing/local-tests | JUnit 4 "Required"; librerías de aserciones citadas; Mockito/MockK opcionales; "Complex mocks should be avoided" | 2026-12-06 |
| https://developer.android.com/kotlin/coroutines/test | `runTest`; `MainDispatcherRule` como regla de JUnit 4 | 2026-12-06 |
| https://developer.android.com/kotlin/flow/test | Turbine "third-party"; aserciones sobre `StateFlow.value` | 2026-12-06 |
| https://developer.android.com/training/testing/fundamentals/test-doubles | Fakes preferidos frente a mocks y stubs | 2026-12-06 |
| https://repo1.maven.org/maven2/junit/junit/maven-metadata.xml y https://github.com/junit-team/junit4/releases | JUnit 4.13.2, última versión (2021) | 2026-12-06 |
| https://repo1.maven.org/maven2/org/junit/jupiter/junit-jupiter/maven-metadata.xml y https://docs.junit.org/current/user-guide/ | JUnit 6.1.3 estable; Java 17; Vintage obsoleto | 2026-12-06 |
| https://docs.junit.org/6.0.0/release-notes/ | Tests `suspend`; Kotlin 2.2 mínimo; JSpecify | 2026-12-06 |
| https://kotlinlang.org/api/core/kotlin-test/ y https://repo1.maven.org/maven2/org/jetbrains/kotlin/kotlin-test-junit/maven-metadata.xml | `kotlin-test-junit` conecta con JUnit 4; versión 2.4.21 disponible | 2026-12-06 |
| https://github.com/google/truth/releases | Truth 1.4.5 | 2026-12-06 |
| https://repo1.maven.org/maven2/com/willowtreeapps/assertk/assertk/maven-metadata.xml | AssertK 0.28.1 (2024-04-17) | 2026-12-06 |
| https://repo1.maven.org/maven2/app/cash/turbine/turbine/maven-metadata.xml | Turbine 1.2.1 (2025-06-11) | 2026-12-06 |
| https://repo1.maven.org/maven2/io/mockk/mockk/maven-metadata.xml | MockK 1.14.13 (2026-12-01) | 2026-12-06 |
| https://repo1.maven.org/maven2/org/mockito/kotlin/mockito-kotlin/maven-metadata.xml | mockito-kotlin 6.4.0 (2026-09-23) | 2026-12-06 |
| https://raw.githubusercontent.com/android/nowinandroid/main/gradle/libs.versions.toml | Now in Android: JUnit 4.13.2, kotlin-test, Truth, Turbine; sin MockK | 2026-12-06 |
| https://docs.gradle.org/current/userguide/java_testing.html | Plugin `java-test-fixtures`; `testFixtures(project(...))` | 2026-12-06 |
| https://developer.android.com/reference/tools/gradle-api/com/android/build/api/dsl/TestedExtension | `testFixtures` de AGP marcado `@Incubating` | 2026-12-06 |
| https://github.com/midasvo/ephyra/issues/699 y https://www.lordcodes.com/articles/testing-on-android-using-junit-5/ | (Terceros, no verificado) configuración de JUnit 5/6 en Android con Gradle 9 | 2026-12-06 |
