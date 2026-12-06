# ADR-006: Versión de Kotlin y de AGP
- Status: Accepted
- Date: 2026-12-05
- Depends on: ADR-002

## Context
ADR-002 fijó AGP 9.5.3 + Kotlin (KGP) 2.2.10, con el criterio de "combinación certificada"
entendido como la combinación por defecto que Google distribuye con el AGP en uso.

Al debatir la inyección de dependencias, el usuario redefine el objetivo del proyecto: debe
servir de **base para futuros proyectos** y **escalar sin refactors**. Con ese objetivo,
Kotlin 2.2.10 es un freno:
- Dagger/Hilt solo tiene KSP estable desde 2.60 (con KSP ≥ 2.3.9), y Dagger 2.60 y 2.61
  dependen de `kotlin-stdlib` 2.3.21. Un compilador 2.2 lee binarios 2.3 solo "mostly", sin
  garantía (mismo riesgo descartado para Ktor en ADR-005).
- Koin 4.2.x (stdlib 2.3.20) y Metro 1.6.0 (Kotlin ≥ 2.3.0) tampoco encajan con 2.2.10.

Este ADR sustituye a ADR-002 **solo en las filas de AGP y Kotlin**. El resto de ADR-002 sigue
vigente.

Hechos verificados (2026-12-05):
- AGP 9.5.3 es la última estable; AGP 9.6 sigue en alpha y usará KGP 2.4.20 por defecto.
- AGP 9.0–9.5 dependen en ejecución de KGP 2.2.10 como versión por defecto y mínima. Se
  puede declarar un KGP superior (Gradle alinea KGP con la versión del plugin
  `org.jetbrains.kotlin.plugin.compose`).
- Tabla de JetBrains: KGP 2.4.20–2.4.21 → Gradle 7.6.3–9.7.0, AGP 8.5.2–9.3.1.
  KGP 2.5.0 → Gradle 8.14–9.8.1, AGP 8.8.2–9.4.1. Ninguna versión de KGP cubre AGP 9.5.
- Kotlin 2.5.0 publicada el 02-12; 2.4.21 el 08-10 (año no visible en la página; se asume 2026).
- AGP 9.3: Gradle mínimo 9.5.0, API máxima 37, JDK 17, Build Tools 36.0.0. Último parche
  publicado: 9.3.3.
- AGP 9.4: Gradle mínimo 9.6.0, API máxima 37, JDK 17.
- KSP: AGP 9.0–9.5 imponen como **mínimo** `2.2.10-2.0.2` (suben versiones inferiores). Una
  versión superior se declara en el `buildscript` raíz. AGP 9.6 elimina la restricción.

## Options considered

### Option A - AGP 9.5.3 + Kotlin 2.2.10 (sin cambios)
- Pros: combinación por defecto de Google; sin cambios.
- Contras: Hilt solo con concesiones (Dagger 2.59.2 con kapt heredado, o Dagger ≥ 2.60 con
  stdlib 2.3 sin garantía); Koin 4.2, Metro y Ktor quedan fuera.

### Option B - AGP 9.5.3 + Kotlin 2.4.21
- Pros: AGP más reciente; rama de Kotlin que Google adoptará en AGP 9.6.
- Contras: combinación no certificada por nadie (JetBrains certifica 2.4.21 hasta AGP 9.3.1),
  en contra del criterio de ADR-002.

### Option C - AGP 9.4.x + Kotlin 2.5.0
- Pros: certificada por JetBrains; Kotlin más reciente.
- Contras: Kotlin 2.5.0 tiene tres días; las librerías y herramientas (KSP, Compose)
  pueden tardar en adaptarse; se baja una versión menor de AGP.

### Option D - AGP 9.3.3 + Kotlin 2.4.21
- Pros:
  - Certificada por JetBrains (AGP ≤ 9.3.1; se asume que el parche 9.3.3 no cambia la
    compatibilidad).
  - Rama de Kotlin madura. Lee sin riesgo librerías compiladas con 2.3 (Hilt 2.61,
    Koin 4.2).
  - Camino natural de actualización: AGP 9.6 usará Kotlin 2.4.20 por defecto, así que al
    subir AGP se mantiene la rama de Kotlin.
  - Gradle 9.6.0 sirve (AGP 9.3 pide ≥ 9.5.0; KGP 2.4.21 admite ≤ 9.7.0).
- Contras:
  - Se bajan dos versiones menores de AGP. Las notas de 9.4 y 9.5 muestran sobre todo
    funciones experimentales y correcciones menores; no se ha revisado al detalle.

### Estado del debate
- 2026-12-05: al debatir la DI, el usuario fija como objetivo una base reutilizable,
  solo Android, que priorice lo estándar y escale sin refactors. Acepta subir de Kotlin.
- 2026-12-05: el architect recomienda D. El usuario elige la **Option D**.
- 2026-12-05: verificado que la restricción de KSP en AGP ≤ 9.5 es un mínimo, no un máximo.

## Decision
Se adopta la **Option D: AGP 9.3.3 + Kotlin 2.4.21**, con Gradle 9.6.0 sin cambios.

| Pieza | Valor |
|-------|-------|
| AGP | 9.3.3 |
| Gradle | 9.6.0 |
| Kotlin (KGP, plugin Compose y `org.jetbrains.kotlin.jvm`) | 2.4.21 |

Sustituye a ADR-002 solo en las filas de AGP y Kotlin. El resto de ADR-002 sigue vigente
(JDK 17, Kotlin integrado, Compose BOM 2026.12.00, SDK 37/37/26, Java 17 y librerías
AndroidX).

Motivo:
- Es una combinación certificada por JetBrains (KGP 2.4.20–2.4.21 con AGP ≤ 9.3.1 y
  Gradle ≤ 9.7.0). Se asume que el parche 9.3.3 no cambia la compatibilidad.
- Kotlin 2.4 es una rama madura que lee sin riesgo las librerías compiladas con Kotlin 2.3,
  necesarias para una DI estándar y actual (Dagger/Hilt ≥ 2.60 con KSP).
- Encaja con el objetivo de base reutilizable que escale sin refactors: AGP 9.6 usará
  Kotlin 2.4.20 por defecto, así que la próxima subida de AGP no obliga a cambiar de rama
  de Kotlin.
- Coste aceptado: se bajan dos versiones menores de AGP (9.5.3 → 9.3.3).

Criterio de "combinación certificada" actualizado: una combinación KGP–AGP–Gradle que
aparece en la tabla de compatibilidad de JetBrains o que Google distribuye por defecto con
el AGP en uso.

Aprobado por el usuario el 2026-12-05.

## Consequences
- **Tabla resultante (sustituye las filas de ADR-002):**

  | Pieza | Valor |
  |-------|-------|
  | AGP | 9.3.3 |
  | Gradle | 9.6.0 (sin cambios) |
  | Kotlin (KGP, plugin Compose y `org.jetbrains.kotlin.jvm`) | 2.4.21 |

- **Criterio de compatibilidad actualizado:** las librerías de ADRs posteriores deben ser
  compatibles con Kotlin 2.4.21, AGP 9.3.3, compileSdk 37 y minSdk 26.
- **ADRs aceptados revisados con la nueva base:**
  - ADR-004: kotlinx-coroutines 1.11.0 (compilada con 2.2.20), compatible.
  - ADR-005: OkHttp 5.5.1 (stdlib 2.1.21), jsoup (Java) y `desugar_jdk_libs_nio` 2.1.5
    (AGP ≥ 8.0.0), compatibles. Su texto de contexto cita Kotlin 2.2.10; queda
    actualizado por este ADR.
  - Compose BOM 2026.12.00 exige AGP ≥ 9.2: compatible.
- **KSP:** cuando un ADR posterior lo necesite (DI), se declara su versión en el
  `buildscript` raíz, como documenta AGP 9.0.
- **ADR-002:** al aceptar este ADR, solo cambia su línea de estado para indicar que las
  filas de AGP y Kotlin están sustituidas por ADR-006.
- **Seguimiento:** cuando AGP 9.6 sea estable, valorar subir con un ADR nuevo.
- **Tarea para el developer:** aplicar ADR-002 con estos valores de AGP y Kotlin. Aún no
  se había implementado, así que no hay retrabajo.
- **Numeración:** la política de red sigue siendo ADR-007; la DI pasa a ADR-008.

## Sources
| Fuente | Dato verificado | Fecha de consulta |
|--------|-----------------|-------------------|
| https://developer.android.com/build/releases/gradle-plugin | AGP 9.5.3 última estable; Gradle 9.6.0, JDK 17, API 37 | 2026-12-05 |
| https://developer.android.com/build/releases/agp-9-6-0-release-notes | AGP 9.6 en alpha; KGP por defecto 2.4.20, mínimo 2.2.10; AGP 9.0–9.5 restringían KSP a `2.2.10-2.0.2`; Gradle 9.8.2 | 2026-12-05 |
| https://developer.android.com/build/releases/agp-9-4-0-release-notes | AGP 9.4: Gradle ≥ 9.6.0, API 37, JDK 17 | 2026-12-05 |
| https://developer.android.com/build/releases/agp-9-3-0-release-notes | AGP 9.3: Gradle ≥ 9.5.0, API 37, JDK 17; parche 9.3.3 | 2026-12-05 |
| https://developer.android.com/build/releases/agp-9-0-0-release-notes | Una versión de KSP inferior a `2.2.10-2.0.2` se sube a esa; una superior se declara en el `buildscript` raíz | 2026-12-05 |
| https://developer.android.com/build/migrate-to-built-in-kotlin | KGP 2.2.10 por defecto y mínimo en AGP 9.0–9.5; alineación de KGP con otros plugins de Kotlin | 2026-12-05 |
| https://kotlinlang.org/docs/gradle-configure-project.html | Tabla KGP–Gradle–AGP (filas 2.3.x, 2.4.x y 2.5.0) | 2026-12-05 |
| https://github.com/JetBrains/kotlin/releases | Kotlin 2.5.0 (02-12), 2.4.21 (08-10) | 2026-12-05 |
| https://dagger.dev/dev-guide/ksp | KSP de Dagger estable desde 2.60 con KSP ≥ 2.3.9 | 2026-12-05 |
| https://repo1.maven.org/maven2/com/google/dagger/hilt-android/2.60/hilt-android-2.60.pom y .../2.61/... | `kotlin-stdlib` 2.3.21 | 2026-12-05 |
| https://kotlinlang.org/docs/kotlin-evolution-principles.html | Compatibilidad hacia delante "mostly", sin garantía | 2026-12-05 |
