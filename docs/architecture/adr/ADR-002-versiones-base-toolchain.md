# ADR-002: Versiones base de la toolchain y del SDK
- Status: Accepted (AGP y Kotlin sustituidos por ADR-006; revisión de versiones para parches sustituida por ADR-016; flags de gradle.properties sustituidos por ADR-017; compileSdk sustituido por ADR-027)
- Date: 2026-12-04
- Depends on: —

## Context
El proyecto se generó con una plantilla de Android Studio y ya se actualizó a AGP 9.5.3 y
Gradle 9.6.0. El resto de la configuración está desfasado o conserva comportamientos
heredados de AGP 8:

- Kotlin 2.2.10.
- Compose BOM 2024.09.00.
- core-ktx 1.10.1, lifecycle 2.6.1 y activity-compose 1.11.0.
- Java 11.
- El "Kotlin integrado" de AGP 9 está desactivado: `android.builtInKotlin=false` y
  `android.newDsl=false` en `gradle.properties`, y el plugin `org.jetbrains.kotlin.android`
  con `kotlinOptions` en `app/build.gradle.kts`.

Hay que fijar la base antes de decidir módulos y librerías (ADR-003 en adelante), porque
todas las demás decisiones deben ser compatibles con ella.

Configuración actual, leída del repositorio el 2026-12-04:

| Pieza | Valor actual |
|-------|--------------|
| AGP | 9.5.3 |
| Gradle (wrapper) | 9.6.0 |
| Kotlin (plugins `kotlin-android` y `kotlin-compose`) | 2.2.10 |
| Compose BOM | 2024.09.00 |
| compileSdk / targetSdk / minSdk | 36 / 36 / 24 |
| Java `source`/`targetCompatibility`, `jvmTarget` | 11 |
| androidx.core:core-ktx | 1.10.1 |
| androidx.lifecycle:lifecycle-runtime-ktx | 2.6.1 |
| androidx.activity:activity-compose | 1.11.0 |

## Options considered

### Punto 1 - AGP y Gradle
Hechos verificados:
- AGP 9.5.3 es la última versión estable. AGP 9.6 sigue en alpha.
- AGP 9.5 requiere Gradle 9.6.0 como mínimo (y lo usa por defecto), JDK 17 y SDK Build
  Tools 36.0.0, y admite hasta la API 37.

Sin alternativas reales: se mantienen **AGP 9.5.3 y Gradle 9.6.0**.

### Punto 2 - Versión de Kotlin
Requisito del usuario: la combinación de versiones debe estar certificada, no solo cada
versión por separado.

Hechos verificados:
- **Google:** AGP 9.0–9.5 trae KGP **2.2.10** como versión por defecto y mínima, y AGP 9.5
  exige Gradle 9.6.0. AGP 9.5.3 + Gradle 9.6.0 + KGP 2.2.10 es la combinación que Google
  distribuye y prueba.
- **JetBrains:** su tabla de compatibilidad no certifica ninguna versión de KGP con
  AGP 9.5.x:
  - KGP 2.2.0–2.2.10: Gradle ≤ 8.14, AGP ≤ 8.10.0.
  - KGP 2.4.20–2.4.21: Gradle ≤ 9.7.0, AGP ≤ 9.3.1.
  - KGP 2.5.0: Gradle ≤ 9.8.1, AGP ≤ 9.4.1.
  - JetBrains indica que versiones más nuevas de Gradle y AGP "pueden funcionar" con
    avisos.
- **Compose 1.13** (1.13.0-beta01): *"Libraries now target Kotlin 2.2 and require
  kotlinc 2.2"*. Compose exige además AGP ≥ 9.2.0 (desde 1.12.0-alpha01).

Opciones:

- **A. 2.2.10:** la versión de KGP que AGP 9.0–9.5 trae y prueba por defecto.
  - Pros:
    - Es la combinación por defecto de Google para AGP 9.5.
    - Cumple el requisito de Compose 1.13 (kotlinc 2.2).
    - Es la versión que ya tiene el repositorio.
  - Contras:
    - Es de 2025.
    - No aparece en la tabla de JetBrains para AGP 9.x.
    - Las librerías que se elijan después deben ser compatibles con Kotlin 2.2.
- **B. 2.4.21:** el último parche de la rama 2.4 (08-10-2026).
  - Pros: madura. AGP 9.6 adopta 2.4.20 como KGP por defecto, señal de que Google ha
    probado la combinación.
  - Contras: su compatibilidad con AGP 9.5.3 no está certificada formalmente.
- **C. 2.5.0:** publicada el 02-12-2026.
  - Pros: la más reciente.
  - Contras: tiene dos días. Las librerías de terceros, como la inyección de dependencias
    o la serialización, pueden tardar en ser compatibles.
- **D. Bajar AGP a 9.4.x y usar KGP 2.5.0**, una combinación certificada por JetBrains.
  - Contras:
    - KGP 2.5.0 tiene dos días.
    - Se pierden las correcciones de AGP 9.5.
    - No se ha verificado qué Gradle exige AGP 9.4.

El usuario inicialmente eligió B y luego cambió a A al pedir una combinación certificada.
Se adopta como criterio de "certificada" la combinación por defecto de Google para el AGP
en uso.

Impacto: el plugin `org.jetbrains.kotlin.plugin.compose` se versiona junto con Kotlin.
Las librerías que se elijan en ADRs posteriores deben ser compatibles con esta versión.

### Punto 3 - Kotlin integrado de AGP 9
- **A. Migrar ahora.**
  - Activar el Kotlin integrado, eliminando `android.builtInKotlin=false` y
    `android.newDsl=false`.
  - Quitar el plugin `org.jetbrains.kotlin.android` del catálogo y de los builds.
  - Eliminar `kotlinOptions`. Con el Kotlin integrado, `jvmTarget` toma por defecto el
    valor de `targetCompatibility`.
  - Pros: no será posible desactivarlo en AGP 10. El proyecto está vacío, así que el coste
    es mínimo.
  - Contras: ninguno relevante.
- **B. Mantener la desactivación.**
  - Contras: es una deuda técnica que habrá que pagar igualmente, con más código.

### Punto 4 - compileSdk y targetSdk
Hechos:
- AGP 9.5 admite la API 37 (Android 17), que tiene página oficial como versión publicada.
- Google Play exige targetSdk ≥ 36 desde el 31-08-2026.

- **A. 37 / 37.** Al día. Los cambios de comportamiento revisados no afectan a esta app:
  acceso a la red local, reflexión sobre `static final`, SMS y bloqueo de orientación en
  pantallas grandes. Este último exige que la UI se adapte a tablets y plegables.
- **B. 37 / 36.** Compila con el SDK más reciente y mantiene el comportamiento de
  Android 16.
- **C. 36 / 36.** Lo más conservador. Puede chocar con librerías que pidan compileSdk 37
  (no verificado).

### Punto 5 - minSdk
El minSdk por defecto de AndroidX es 24, aunque algunas librerías pueden exigir más.

- **A. 24.** La máxima compatibilidad.
- **B. 26.** Pierde muy pocos dispositivos. `java.time` está disponible sin desugaring.
- **C. 29–31.** Menos variabilidad entre versiones, pero excluye móviles más antiguos.

El criterio es el de los dispositivos del grupo de usuarios (uso personal o de un grupo
pequeño).

### Punto 6 - Versión de Java
- **A. Java 11.** Es lo que muestran los ejemplos oficiales de Compose.
- **B. Java 17 con toolchain 17.**
  - Pros: el mismo JDK que exige AGP 9.5 y un build reproducible. La documentación oficial
    recomienda fijar la toolchain.
  - Contras: la documentación avisa de que subir `targetCompatibility` *puede* exigir un
    minSdk mayor para algunas funciones. No se espera impacto con minSdk 26.

### Punto 7 - Librerías AndroidX de la plantilla
Sin alternativas: se actualizan a la última versión estable verificada (ver Sources).
Las librerías de test instrumentado (`androidx.test.ext:junit`, `espresso-core`,
`compose-ui-test-junit4`) quedan fuera de este ADR, porque los tests de UI son una fase
posterior según CLAUDE.md.

### Propuesta resultante del debate con el usuario (2026-12-04)

| Pieza | Valor propuesto |
|-------|-----------------|
| AGP | 9.5.3 |
| Gradle | 9.6.0 |
| JDK para ejecutar Gradle | 17 |
| Kotlin (KGP y plugin Compose) | 2.2.10 (opción A: la combinación por defecto de Google para AGP 9.5) |
| Kotlin integrado de AGP 9 | Activado; sin plugin `kotlin-android` ni `kotlinOptions` (opción A) |
| Compose BOM | 2026.12.00 (Compose 1.13.1, Material3 1.5.0) |
| compileSdk / targetSdk | 37 / 37 (opción A) |
| minSdk | 26 (opción B) |
| Java `source`/`targetCompatibility` y toolchain | 17 (opción B) |
| androidx.core:core-ktx | 1.19.1 |
| androidx.lifecycle (artefactos usados) | 2.11.1 |
| androidx.activity:activity-compose | 1.13.0 |

## Decision
Se adopta la tabla "Propuesta resultante del debate con el usuario" como base del
proyecto:

| Pieza | Valor |
|-------|-------|
| AGP | 9.5.3 |
| Gradle | 9.6.0 |
| JDK para ejecutar Gradle | 17 |
| Kotlin (KGP y plugin Compose) | 2.2.10 |
| Kotlin integrado de AGP 9 | Activado; sin plugin `kotlin-android` ni `kotlinOptions` |
| Compose BOM | 2026.12.00 |
| compileSdk / targetSdk / minSdk | 37 / 37 / 26 |
| Java `source`/`targetCompatibility` y toolchain | 17 |
| androidx.core:core-ktx | 1.19.1 |
| androidx.lifecycle (artefactos usados) | 2.11.1 |
| androidx.activity:activity-compose | 1.13.0 |

Motivo:
- Todas las versiones son estables.
- Kotlin 2.2.10 + AGP 9.5.3 + Gradle 9.6.0 es la combinación por defecto que Google
  distribuye y prueba, y cumple el requisito del usuario de una combinación certificada.
- Compose 1.13 cumple sus requisitos (kotlinc 2.2, AGP ≥ 9.2).
- Migrar ahora al Kotlin integrado evita una deuda que AGP 10 hará obligatoria.

Aprobado por el usuario el 2026-12-04.

## Consequences

- **Tarea para el developer:** actualizar `gradle/libs.versions.toml`, los
  `build.gradle.kts` y `gradle.properties` con los valores de la tabla, migrar al Kotlin
  integrado según la guía oficial y comprobar que `./gradlew build` y los tests unitarios
  pasan.
- **Criterio de compatibilidad:** "combinación certificada" significa la combinación por
  defecto que Google distribuye con el AGP en uso. Las librerías que se elijan en ADRs
  posteriores deben ser compatibles con Kotlin 2.2.10, AGP 9.5.3, compileSdk 37 y minSdk 26.
  Esto se verifica en cada ADR.
- **Riesgo residual:** la tabla de JetBrains no incluye AGP 9.x para KGP 2.2.10. Si el
  build falla por una incompatibilidad, el developer lo registra en
  `docs/open-questions.md` y se abre un ADR que sustituya a este.
- **Declaración del KGP:** el plugin `org.jetbrains.kotlin.plugin.compose` se declara con la
  versión 2.2.10, y Gradle alinea con ella el KGP del Kotlin integrado.
- **Para el designer:** con targetSdk 37, Android ignora en pantallas grandes las
  restricciones de orientación y tamaño. Las pantallas deben adaptarse al ancho
  disponible.
- **Seguimiento:** `gradle.properties` contiene otros flags que parecen mantener
  comportamientos de versiones anteriores de AGP (`android.uniquePackageNames=false`,
  `android.r8.strictFullModeForKeepRules=false`, `android.r8.optimizedResourceShrinking=false`,
  `android.enableAppCompileTimeRClass=false`, `android.usesSdkInManifest.disallowed=false`,
  `android.defaults.buildfeatures.resvalues=true`, entre otros). No se han verificado uno a
  uno y quedan fuera de este ADR. El developer **no** debe modificarlos salvo los dos del
  Kotlin integrado.
- **Revisión periódica:** las versiones se revisan con un ADR nuevo cuando haya un motivo
  (nueva versión mayor, incompatibilidad o requisito de Google Play), no de forma
  automática.

## Sources
| Fuente | Dato verificado | Fecha de consulta |
|--------|-----------------|-------------------|
| Repositorio: `gradle/libs.versions.toml`, `app/build.gradle.kts`, `build.gradle.kts`, `gradle.properties`, `gradle/wrapper/gradle-wrapper.properties` | Configuración actual | 2026-12-04 |
| https://developer.android.com/build/releases/gradle-plugin | AGP 9.5.3 último parche estable; Gradle 9.6.0, JDK 17, Build Tools 36.0.0, API máx. 37 | 2026-12-04 |
| https://developer.android.com/build/releases/agp-9-6-0-release-notes | AGP 9.6 en alpha; KGP por defecto 2.4.20 en AGP 9.6 | 2026-12-04 |
| https://developer.android.com/build/migrate-to-built-in-kotlin | Kotlin integrado en AGP 9; el opt-out desaparece en AGP 10; KGP 2.2.10 por defecto en AGP 9.0–9.5; `jvmTarget` toma el valor de `targetCompatibility` | 2026-12-04 |
| https://github.com/JetBrains/kotlin/releases | Kotlin 2.5.0 (02-12-2026, Latest); 2.4.21 (08-10-2026) | 2026-12-04 |
| https://kotlinlang.org/docs/releases.html | Historial de versiones de Kotlin | 2026-12-04 |
| https://kotlinlang.org/docs/gradle-configure-project.html | Compatibilidad KGP–Gradle–AGP (2.4.20–2.4.21: AGP ≤ 9.3.1, Gradle ≤ 9.7.0; 2.5.0: AGP ≤ 9.4.1) | 2026-12-04 |
| https://developer.android.com/jetpack/androidx/releases/compose | Compose 1.13.1 y Material3 1.5.0 estables (02-12-2026) | 2026-12-04 |
| https://developer.android.com/develop/ui/compose/bom/bom-mapping | Compose BOM 2026.12.00 la más reciente | 2026-12-04 |
| https://developer.android.com/jetpack/androidx/versions | core 1.19.1, lifecycle 2.11.1, activity 1.13.0 estables; minSdk por defecto de AndroidX = 24 | 2026-12-04 |
| https://developer.android.com/google/play/requirements/target-sdk | targetSdk ≥ 36 exigido por Google Play desde el 31-08-2026 | 2026-12-04 |
| https://developer.android.com/about/versions/17 | Android 17 (API 37) publicado | 2026-12-04 |
| https://developer.android.com/jetpack/androidx/releases/compose-runtime | Compose 1.13 requiere kotlinc 2.2; Compose ≥ 1.12 requiere AGP ≥ 9.2.0 | 2026-12-04 |
| https://kotlinlang.org/docs/gradle-configure-project.html (filas 2.2.x y 2.3.x) | KGP 2.2.0–2.2.10: Gradle ≤ 8.14, AGP ≤ 8.10.0 | 2026-12-04 |
| https://developer.android.com/build/jdks | Recomendación de fijar la toolchain de Java; relación entre `targetCompatibility` y minSdk | 2026-12-04 |
| Fuente de terceros (issoh.co.jp, vía búsqueda) | Android 17 estable el 16-06-2026; API 37 exigida por Google Play en agosto de 2027. **No verificado en fuente oficial** | 2026-12-04 |
