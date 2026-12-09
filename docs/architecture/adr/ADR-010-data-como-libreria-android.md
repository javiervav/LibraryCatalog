# ADR-010: `:data` como librería Android
- Status: Accepted (imports permitidos en `:data` ampliados por ADR-034)
- Date: 2026-12-05
- Depends on: ADR-002, ADR-003, ADR-005, ADR-006, ADR-008

## Context
ADR-003 declaró `:data` como módulo Kotlin/JVM de forma provisional, y ADR-005 lo confirmó
como **Kotlin/JVM puro** (subdecisión 3, 2026-12-05).

Al debatir ADR-008 (inyección de dependencias con Hilt), el usuario eligió convertir `:data`
en **librería Android** (opción B de la subdecisión 2), por estos motivos:
- **Lo estándar es importante** para el usuario. La configuración de Hilt documentada
  oficialmente es para módulos Android (`hilt-android`). Usar `hilt-core` en un módulo
  Kotlin/JVM solo aparece en fuentes de la comunidad, como experimental.
- **Room en el futuro:** en Android, la base de datos Room se crea con un `Context`
  (`Room.databaseBuilder(context, …)`). El módulo que la cree debe ser Android, y un módulo
  JVM no puede depender de un módulo Android. Por tanto, en cuanto los repositorios usen
  Room, `:data` tendría que ser Android de todos modos. Hacerlo ahora, con el proyecto
  vacío, no cuesta nada.
- **Se pierde poco:** los tests unitarios siguen ejecutándose en la JVM local. Solo se
  pierde la garantía de compilación de que en `:data` no entra código de Android.

Este ADR sustituye a ADR-003 y ADR-005 **solo en el tipo de módulo de `:data`**. El resto de
ambos ADRs sigue vigente: dependencias entre módulos, estructura interna de `:data`,
fuentes `internal`, OkHttp 5.5.1, jsoup 1.24.1 y desugaring NIO en `:app`.

Hechos verificados (2026-12-05):
- **Tests unitarios en librerías Android:** los tests de `src/test` son locales y se
  ejecutan en la JVM del ordenador. AGP añade una versión de `android.jar` sin
  implementación: llamar a cualquier método del framework lanza
  `Method ... not mocked`. `unitTests.returnDefaultValues = true` lo evita, pero la guía
  oficial lo desaconseja salvo como último recurso. OkHttp y jsoup son librerías Java y no
  usan el framework, así que sus tests no se ven afectados.
- **Desugaring:** la guía oficial exige activar `isCoreLibraryDesugaringEnabled` en el
  módulo **app**. En un módulo de librería solo hace falta si tiene tests instrumentados que
  usen esas APIs o si se ejecuta lint sobre la librería de forma aislada. ADR-005 ya lo
  activa en `:app`.
- Con ADR-002, los módulos Android usan el Kotlin integrado de AGP 9 (sin
  `org.jetbrains.kotlin.android` ni `kotlinOptions`), compileSdk 37, minSdk 26 y Java 17.

## Options considered
(La opción de fondo, `:data` como librería Android, se eligió en el debate de ADR-008.
Queda por decidir el punto siguiente.)

### Punto 1 - Cómo evitar que entre código de Android en `:data` sin motivo
Al dejar de ser JVM puro, el compilador ya no impide usar APIs de Android en `:data`.

- **A. Regla del reviewer.** En `:data` no se importa nada de `android.*` ni de
  `androidx.*`, salvo lo que autorice un ADR (por ejemplo, Room y `Context` cuando se
  decida la persistencia). Hilt (`dagger.*`) sí se permite (ADR-008).
  - Pros: sin herramientas nuevas; fácil de comprobar en una revisión.
  - Contras: depende de que el reviewer lo vigile.
- **B. Regla automática** (lint personalizado o test de arquitectura).
  - Pros: no depende de la revisión.
  - Contras: herramienta nueva sin evaluar; ADR-003 ya dejó la automatización de reglas de
    capas para más adelante.
- **C. Sin regla.** `:data` usa Android libremente.
  - Contras: los repositorios y parsers podrían acabar dependiendo del framework y dejar de
    probarse en la JVM sin dobles de Android.

### Estado del debate
- 2026-12-05 (en ADR-008): el architect recomendó primero mantener `:data` JVM con
  `hilt-core` (A). El usuario indicó que lo estándar es importante y preguntó por Room. Tras
  verificar que Room necesita un módulo Android, el architect cambió su recomendación y el
  usuario eligió **convertir `:data` en librería Android**.
- 2026-12-05: verificado que el desugaring solo es obligatorio en `:app` y que los tests
  unitarios de una librería Android siguen ejecutándose en la JVM local.
- 2026-12-05: punto 1. El architect recomienda A, por coherencia con cómo se vigilan las
  reglas de capas en ADR-003; la automatización queda para un ADR futuro. El usuario elige
  **A, regla del reviewer**.

## Decision
`:data` pasa a ser una **librería Android** (`com.android.library`), con la configuración
común de ADR-002/ADR-006 y la de Hilt de ADR-008. Sustituye a ADR-003 y ADR-005 solo en el
tipo de módulo de `:data`.

Para que `:data` no dependa de Android sin motivo, se adopta el **punto 1, opción A**: en
`:data` no se importa nada de `android.*` ni de `androidx.*`, salvo lo que autorice un ADR
aceptado; lo comprueba el reviewer. Dagger/Hilt (`dagger.*`, `javax.inject.*`) sí se
permite (ADR-008).

Motivo:
- Hilt se configura en `:data` como lo documenta Google, sin apoyarse en fuentes no
  oficiales (el usuario prioriza lo estándar).
- Room, si llega, exige un módulo Android; hacerlo ahora no cuesta nada y evita un cambio
  futuro.
- Los tests unitarios de `:data` siguen ejecutándose en la JVM local.

Aprobado por el usuario el 2026-12-05.

## Consequences
- **Configuración de `:data`:** aplica `com.android.library`, con namespace
  `com.javiervav.librarycatalog.data`, el Kotlin integrado de AGP 9, compileSdk 37,
  minSdk 26 y Java 17 (ADR-002, ADR-006), y la configuración de Hilt de ADR-008. Deja de
  aplicar `org.jetbrains.kotlin.jvm`. No activa `unitTests.returnDefaultValues`.
- **Sin cambios:** OkHttp 5.5.1 y jsoup 1.24.1 en `:data`; desugaring NIO solo en `:app`
  (ADR-005); dependencias entre módulos y estructura interna de `:data` (ADR-003).
- **Regla nueva (la comprueba el reviewer):** en `:data` no se importa nada de `android.*`
  ni de `androidx.*`, salvo lo que autorice un ADR aceptado. Se permiten las anotaciones y
  tipos de Dagger/Hilt (`dagger.*`, `javax.inject.*`) según ADR-008.
- **Tests:** los de `:data` siguen siendo tests unitarios locales en la JVM, con HTML de
  ejemplo y fakes (ADR-005). No usan dobles del framework de Android.
- **Beneficio:** Hilt se configura en `:data` como lo documenta Google, y Room podrá
  añadirse sin cambiar el tipo de módulo.
- **Coste aceptado:** el compilador ya no impide usar Android en `:data`; lo vigila el
  reviewer. La automatización se valorará en un ADR futuro.
- **ADR-003 y ADR-005:** al aceptar este ADR, solo cambian sus líneas de estado para
  indicar que el tipo de `:data` queda sustituido por ADR-010.
- **Documentos que se actualizarán al aceptar:** `modules.md` y `conventions.md`. Se
  levanta el bloqueo de implementación de ADR-008 y ADR-009.
- **Tarea para el developer**, tras las de ADR-002/ADR-006 y ADR-003: crear o convertir
  `:data` como librería Android según esta configuración, aplicar ADR-008 y ADR-009, y
  comprobar que `./gradlew build` y los tests unitarios pasan.

## Sources
| Fuente | Dato verificado | Fecha de consulta |
|--------|-----------------|-------------------|
| docs/architecture/adr/ADR-005-cliente-http-y-parseo-html.md | `:data` confirmado como Kotlin/JVM puro; desugaring NIO en `:app` | 2026-12-05 |
| docs/architecture/adr/ADR-008-inyeccion-de-dependencias.md | Elección del usuario (subdecisión 2, opción B) y sus motivos | 2026-12-05 |
| https://developer.android.com/kotlin/multiplatform/room | Room en Android se crea con `Context` | 2026-12-05 |
| https://developer.android.com/training/testing/local-tests | Tests locales en la JVM; `android.jar` sin implementación; `Method ... not mocked`; `returnDefaultValues` desaconsejado | 2026-12-05 |
| https://developer.android.com/studio/write/java8-support | Desugaring de APIs obligatorio en el módulo app; en librerías solo para tests instrumentados o lint aislado | 2026-12-05 |
| https://dagger.dev/hilt/gradle-setup | Configuración de Hilt documentada solo para módulos Android | 2026-12-05 |
