# ADR-020: Formato del código y análisis estático
- Status: Accepted
- Date: 2026-12-06
- Depends on: ADR-002, ADR-003, ADR-010, ADR-012, ADR-013, ADR-016, ADR-017, ADR-018

## Context
Falta decidir cómo se mantiene un formato homogéneo y cómo se detectan errores probables
sin ejecutar la app. El developer es un agente que no usa Android Studio; el reviewer es
de solo lectura y no ejecuta Gradle (`.claude/agents/reviewer.md`). El developer ya
incluye `./gradlew lint` entre sus verificaciones (`.claude/agents/developer.md`).

Hechos verificados (2026-12-06):
- **Guías de estilo:** la guía de Kotlin para Android y las convenciones de Kotlin no
  exigen herramienta; las convenciones de Kotlin indican el formateador de IntelliJ IDEA y
  Android Studio con el estilo oficial. `kotlin.code.style=official` ya está en
  `gradle.properties` (ADR-017).
- **ktfmt** (Meta): 0.64, junio de 2026.
- **ktlint:** última estable 1.8.0 (noviembre de 2025); las notas de 2.0-alpha dicen "This
  project is no longer maintained by Pinterest", cambian las coordenadas Maven e incluyen
  cambios incompatibles.
- **Spotless:** 8.12.0, noviembre de 2026. Now in Android declara Spotless y ktlint.
- **Android Lint:** incluido en AGP; `./gradlew lint`; "Lint isn't automatically run as
  part of your build"; `abortOnError` es `true` por defecto; `warningsAsErrors`,
  `disable`, `baseline`; `checkDependencies = true` recomendado para una app con módulos
  de librería.
- **detekt:** estable 1.23.8 (febrero de 2025, más de 12 meses sin versión); 2.0.0-alpha.7
  (noviembre de 2026).

## Options considered

### Punto 1 - Formato
- **A. Formateador de Android Studio con el estilo oficial, sin herramienta en el
  build.** Pros: sin dependencias; lo que indican las convenciones de Kotlin. Contras: sin
  comprobación automática.
- **B. ktfmt con Spotless.** Contras: dos dependencias de terceros; no pasa ADR-013 (hay
  alternativa oficial y no consta en documentación ni ejemplos de Google).
- **C. ktlint con Spotless.** Pros: pasa ADR-013 por Now in Android. Contras: dos
  dependencias de terceros; ktlint en transición de mantenedores y hacia una 2.0
  incompatible.

### Punto 2 - Análisis estático
- **A. Android Lint** con `checkDependencies = true` en `:app`. Pros: oficial, sin
  dependencias.
- **B. Android Lint más detekt.** Contras: detekt no cumple ADR-013 (mantenimiento) ni
  ADR-002 (2.0 en alpha).
- **C. Ninguna.**

### Punto 3 - Avisos de Lint
- **A. Por defecto:** paran los errores; los avisos se informan.
- **B. Avisos como errores** (`warningsAsErrors = true`); cada desactivación justificada.
- **C. Avisos como errores con línea base.** Contras: un fichero más que mantener en un
  proyecto casi sin código.

### Estado del debate
- 2026-12-06: punto 1. El architect recomienda A y reevaluar C cuando ktlint 2.0 sea
  estable. El usuario elige **A, formateador de Android Studio**.
- 2026-12-06: punto 2. El architect recomienda A. El usuario elige **A, Android Lint**.
- 2026-12-06: punto 3. El architect recomienda B porque el proyecto parte casi de cero. El
  usuario elige **B, avisos como errores**.

### Propuesta resultante del debate con el usuario
| Punto | Elección |
|-------|----------|
| 1. Formato | **Formateador de Android Studio con el estilo oficial de Kotlin**; sin herramienta en el build |
| 2. Análisis estático | **Android Lint**, sin herramientas de terceros |
| 3. Avisos | **Avisos como errores** (`warningsAsErrors = true`) |

#### Detalles propuestos por el architect (sin debate específico; revisar al aceptar)
- **Formato:**
  - Se sigue la guía de Kotlin para Android (sangría de 4 espacios, límite de 100
    columnas, sin imports con comodín, imports ordenados).
  - El developer formatea a mano según la guía; el reviewer señala las desviaciones como
    sugerencias, no como bloqueos.
  - El usuario puede pasar Code > Reformat Code de Android Studio al revisar.
  - **Excepción ya decidida:** la guía de Android desaconseja nombres de función con
    espacios porque Android no los soporta del todo. Los tests unitarios se ejecutan en la
    JVM, así que se mantienen los nombres entre comillas invertidas de ADR-012. Los
    futuros tests en dispositivo no podrán usarlos; se decidirá en su ADR.
- **Configuración de Lint:**
  - Bloque `lint {}` en `:app` con `checkDependencies = true` y
    `warningsAsErrors = true`; `abortOnError` queda en su valor por defecto (`true`).
  - `:domain` (Kotlin/JVM) aplica el plugin `com.android.lint`, que forma parte de AGP (no
    es una dependencia nueva), para que Lint también lo revise. Supuesto no verificado:
    que sin él `checkDependencies` no cubre un módulo JVM.
  - Se desactivan de entrada los avisos de versiones nuevas de dependencias
    (`GradleDependency`, `NewerVersionAvailable` y `AndroidGradlePluginVersion`), porque
    las actualizaciones las decide ADR-016, no Lint. El developer comprueba que los
    identificadores existen en la versión de AGP.
  - Sin línea base.
- **Desactivar o suprimir un aviso:**
  - Global: solo en el bloque `lint {}` de `:app`, con un comentario del motivo.
  - Local: `@SuppressLint("Id")` o `tools:ignore`, con un comentario del motivo en la
    misma línea o la anterior. Nunca `"all"`.
  - El reviewer bloquea cualquier supresión sin motivo.
- **Ejecución:** el developer ejecuta `./gradlew lint` en cada tarea e incluye el resultado
  en su informe; el reviewer lo comprueba en el informe.
- **Reevaluación:** cuando ktlint 2.0 sea estable con sus nuevos mantenedores, o si el
  formato diverge de forma repetida, se abre un ADR para reconsiderar el punto 1 (C).

## Decision
Se adopta la "Propuesta resultante del debate con el usuario", incluidos los detalles
propuestos por el architect: **formateador de Android Studio con el estilo oficial**,
**Android Lint** como único análisis estático y **avisos como errores**.

Motivo:
- Ninguna dependencia de terceros (ADR-013); ktlint está en transición y detekt no
  cumple los criterios de mantenimiento y estabilidad.
- Lint es oficial, viene con AGP y revisa todos los módulos.
- El proyecto parte casi de cero: es el momento más barato de exigir cero avisos.

Aprobado por el usuario el 2026-12-06.

## Consequences
- **Beneficios:** ninguna dependencia nueva; análisis oficial que revisa todos los
  módulos; ningún aviso acumulado desde el principio.
- **Costes aceptados:**
  - El formato no se comprueba automáticamente.
  - Cada aviso que no aplique exige una desactivación justificada.
  - Una actualización de AGP puede traer avisos nuevos que paren Lint; se corrigen o se
    desactivan con motivo en la misma tarea de actualización.
- **Riesgos y supuestos no verificados:**
  - Que `com.android.lint` sea necesario para revisar `:domain`.
  - Los identificadores exactos de los avisos de versiones en AGP 9.3.
  - Cuántos avisos da hoy la plantilla.
- **Gobierno (decisión del usuario):** la definición de "Done" de CLAUDE.md es "compila y
  pasan los tests unitarios". Si Lint debe formar parte de "Done", el usuario actualiza
  CLAUDE.md; el architect no puede editarlo.
- **Documentos que se actualizarán al aceptar:** `conventions.md` (formato, Lint y lista
  del reviewer) y `modules.md` (plugin de Lint en `:domain` y bloque `lint {}` en `:app`).
- **Tarea del developer:** configurar el bloque `lint {}` en `:app`, aplicar
  `com.android.lint` en `:domain` y dejar `./gradlew lint` sin avisos.

## Sources
| Fuente | Dato verificado | Fecha de consulta |
|--------|-----------------|-------------------|
| https://developer.android.com/kotlin/style-guide | Reglas de formato; nombres de función sin espacios en Android | 2026-12-06 |
| https://kotlinlang.org/docs/coding-conventions.html | Formateador de IntelliJ/Android Studio con el estilo oficial | 2026-12-06 |
| https://developer.android.com/studio/write/lint | Lint incluido en AGP; ejecución explícita; `abortOnError`, `warningsAsErrors`, `disable`, `baseline`, `checkDependencies` | 2026-12-06 |
| https://repo1.maven.org/maven2/com/facebook/ktfmt/maven-metadata.xml | ktfmt 0.64 (2026-06) | 2026-12-06 |
| https://github.com/pinterest/ktlint/releases | ktlint 1.8.0; 2.0-alpha; "no longer maintained by Pinterest" | 2026-12-06 |
| https://plugins.gradle.org/m2/com/diffplug/spotless/com.diffplug.spotless.gradle.plugin/maven-metadata.xml | Spotless 8.12.0 (2026-11) | 2026-12-06 |
| https://github.com/android/nowinandroid/blob/main/gradle/libs.versions.toml | Now in Android: Spotless, ktlint y plugin `com.android.lint` | 2026-12-06 |
| https://repo1.maven.org/maven2/io/gitlab/arturbosch/detekt/detekt-cli/maven-metadata.xml | detekt 1.23.8 (2025-02) | 2026-12-06 |
| https://repo1.maven.org/maven2/dev/detekt/detekt-cli/maven-metadata.xml | detekt 2.0.0-alpha.7 (2026-11) | 2026-12-06 |
