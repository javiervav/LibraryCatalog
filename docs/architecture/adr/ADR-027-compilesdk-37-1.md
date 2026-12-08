# ADR-027: compileSdk 37.1 (versión menor del SDK de Android 17)
- Status: Accepted (2026-12-08)
- Date: 2026-12-08
- Depends on: ADR-002, ADR-006, ADR-010, ADR-016, ADR-020

## Context
ADR-002 fija compileSdk / targetSdk / minSdk = 37 / 37 / 26 y Compose BOM 2026.12.00
(Compose 1.13.1, Material3 1.5.0). ADR-006 fija AGP 9.3.3.

Al implementar la tarea B1 (`modules.md`), el developer registró el 2026-12-08 en
`docs/open-questions.md` que `:app:checkDebugAarMetadata` falla: los artefactos
`animation`, `foundation`, `foundation-layout`, `ui`, `ui-tooling` y `ui-tooling-data`
1.13.1 exigen compilar contra la API 37.1 o posterior, y `:app` compila contra
`android-37.0`. Las versiones aceptadas en ADR-002 son incompatibles entre sí. B1 está
detenida, con su trabajo sin commit en `feature/base`.

Hay que decidirlo ahora porque bloquea toda la base común (B1 a B8) y afecta a todos los
módulos Android (`:app`, `:presentation` y `:data`, librería Android según ADR-010).
`:domain` es un módulo JVM puro y no está afectado.

Este ADR sustituiría a ADR-002 **solo en el valor de compileSdk**. targetSdk 37 y
minSdk 26 no cambian.

### Hechos verificados (2026-12-08, fuentes oficiales)
- **Origen del requisito:** las notas de Compose UI 1.13.0-alpha03 (09-09-2026) dicen:
  *"`compileSdk` for Compose libraries updated to 37.1. This will require transitively
  updating `compileSdk` for all apps and libraries using Compose."* Compose UI 1.13.1
  (02-12-2026) es la versión estable más reciente.
- **AGP 9.3.3 admite 37.1:** la tabla oficial "Minimum versions of tools for Android API
  level" indica para la API 37.1 AGP mínimo **9.3.1** y Android Studio mínimo
  **Quail 4 (2026.1.4)**. Para la API 37.2, AGP 9.4.0.
- **Sintaxis:** `CompileSdkSpec.release(version: Int, action: CompileSdkReleaseSpec.() -> Unit)`
  y la propiedad `CompileSdkReleaseSpec.minorApiLevel: Int?` existen desde AGP 8.13.0 y
  están en la referencia de AGP 9.3 (*"When using a released API level, you can also set
  minor API level and SDK extension level"*). La página oficial "Gradle build overview"
  muestra el mismo patrón con `release(36) { minorApiLevel = 1 }`.
- **targetSdk no admite versión menor:** en AGP 9.3, `TargetSdkSpec` solo ofrece
  `release(version: Int)` y `preview(codeName)`, sin bloque de versión menor. targetSdk
  sigue siendo 37.
- **Google Play:** el requisito de target API se expresa en niveles mayores (desde el
  31-08-2026, targetSdk ≥ 36). No menciona versiones menores. compileSdk no interviene en
  ese requisito.
- **Android 17 QPR1 = SDK 37.1:** alcanzó la estabilidad de plataforma en la Beta 6
  (01-07-2026): *"The API surface is locked"*, con informe de diferencias de API
  publicado (`sdk/api_diff/37.1`).

### No verificado
- **Texto exacto del error:** el architect no ha visto la salida real de
  `checkDebugAarMetadata`; se usa el resumen del developer en `open-questions.md`, que
  coincide con la nota oficial de Compose.
- **Nombre del paquete del SDK Platform:** `platforms;android-37.1`. Solo consta en
  informes de terceros (GitHub); no se ha encontrado en una página oficial.
- **Lint:** no se ha comprobado si `./gradlew lint` emite algún aviso nuevo con
  compileSdk 37.1 y targetSdk 37 (por ejemplo `OldTargetApi` o avisos de versión del
  SDK). ADR-020 trata los avisos como errores.
- **Aviso de AGP "tested up to":** por la tabla oficial (AGP ≥ 9.3.1 para 37.1) no se
  espera el aviso de compileSdk no probado. No se ha comprobado en un build.
- **Otras librerías:** no se ha verificado qué compileSdk exigen las demás dependencias
  aceptadas (Activity, Lifecycle, Navigation 3, Hilt). Con 37.1 se cubre cualquier
  exigencia de 37.0 o 37.1; una exigencia de 37.2 volvería a fallar.

## Options considered

### Option A - compileSdk 37.1 con `minorApiLevel = 1`, targetSdk 37
En cada módulo Android:

```kotlin
android {
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }
    defaultConfig {
        minSdk = 26
        targetSdk = 37 // sin cambios
    }
}
```

- Pros:
  - Es la salida que pide la nota oficial de Compose.
  - No cambia ninguna otra versión aceptada (AGP, Kotlin, BOM, Material3).
  - AGP 9.3.3 lo admite según la tabla oficial; sin subir AGP.
  - compileSdk no cambia el comportamiento de la app en ejecución; ese lo marca
    targetSdk, que sigue en 37. Sin cambios para el designer ni para Play.
- Contras:
  - Hay que instalar el SDK Platform de 37.1 en cada entorno de build.
  - Android Studio debe ser Quail 4 (2026.1.4) o posterior.
  - Sintaxis nueva (bloque `compileSdk { }`) distinta de la forma `compileSdk = 37` que
    hoy usa la plantilla.
- Impacto: el criterio de compatibilidad de ADR-002 y ADR-006 ("compatibles con
  compileSdk 37") pasa a "compileSdk 37.1".

### Option B - Bajar la BOM a 2026.09.00 (Compose UI 1.12.1, Material3 1.4.0)
- Pros: mantiene compileSdk 37 (Compose 1.12 exige API 37 y AGP ≥ 9.2).
- Contras:
  - Baja también Material3 de 1.5.0 a 1.4.0; no se ha revisado si los diseños aprobados
    usan algo de 1.5.
  - Se queda una versión menor de Compose por detrás, en contra del objetivo de base
    reutilizable de ADR-006; la próxima subida de BOM vuelve a toparse con 37.1.
  - Cambio de BOM: requiere ADR (ADR-016) igual que la opción A.

### Option C - Suprimir la comprobación de metadatos AAR
- Contras: compila Compose contra un SDK más antiguo que el que exige su autor; riesgo
  de errores de compilación o de ejecución por APIs ausentes. Contradice la indicación
  oficial de Compose y el objetivo de un build sin avisos (ADR-020).
- Descartada.

### Option D - compileSdk 37.2
- Contras: exige AGP ≥ 9.4.0 (tabla oficial), lo que obliga a reabrir ADR-006 y su
  combinación certificada AGP–Kotlin. Ninguna librería aceptada lo necesita hoy.
- Descartada.

### Recomendación del architect
Option A. Es el cambio mínimo que resuelve el conflicto sin tocar otras decisiones, y
cada pieza (sintaxis, soporte en AGP 9.3.3, targetSdk solo mayor) está en fuentes
oficiales. La incertidumbre está en lo no verificado: el nombre del paquete del SDK y si
lint emite algún aviso nuevo; ambos se comprueban en el primer build de B1.

### Estado del debate
- 2026-12-08: el usuario quiere explorar la opción A (compileSdk 37.1 manteniendo
  targetSdk 37 y minSdk 26). El architect la verifica en fuentes oficiales y la
  recomienda.
- 2026-12-08: el usuario acepta la opción A.

## Decision
Opción A. Los módulos Android (`:app`, `:presentation` y `:data`) compilan contra la
API 37.1 con `compileSdk { version = release(37) { minorApiLevel = 1 } }`. targetSdk
sigue en 37 y minSdk en 26. AGP 9.3.3, Kotlin 2.4.21 y Compose BOM 2026.12.00 no
cambian. Sustituye a ADR-002 solo en el valor de compileSdk.

## Consequences
- **Sustituye a ADR-002 solo en compileSdk** (37 → 37.1). Al aceptar, la línea de
  estado de ADR-002 añade "compileSdk sustituido por ADR-027". targetSdk 37, minSdk 26 y
  el resto siguen vigentes.
- **Criterio de compatibilidad** (ADR-002, ADR-006): las librerías deben ser compatibles
  con compileSdk 37.1. Una librería que exija 37.2 o posterior requerirá un ADR nuevo
  (y AGP ≥ 9.4.0).
- **Entorno:** instalar el SDK Platform de Android 17 QPR1 (API 37.1) y usar Android
  Studio Quail 4 (2026.1.4) o posterior.
- **Comportamiento de la app:** sin cambios; targetSdk sigue en 37. No se usan APIs
  nuevas de 37.1 (con minSdk 26, lint `NewApi` obliga a protegerlas si algún día se
  usan).
- **Documentos que se actualizarán al aceptar:**
  - `modules.md`: "Módulos Android con compileSdk 37, targetSdk 37 y minSdk 26" →
    compileSdk 37.1, con la sintaxis del bloque `compileSdk { }`.
  - `conventions.md` ("Build y versiones"): versiones base (SDK 37.1/37/26) y requisito
    de compatibilidad de librerías nuevas (compileSdk 37.1).
  - `README.md`: índice y línea de estado de ADR-002.
- **Tarea para el developer:** retomar B1 aplicando compileSdk 37.1 en `:app`,
  `:presentation` y `:data`. Si `./gradlew lint` emite algún aviso nuevo por la versión
  del SDK, o el paquete del SDK tiene otro nombre, registrarlo en
  `docs/open-questions.md` sin suprimirlo.
- **Resuelve** la pregunta del 2026-12-08 (developer) en `open-questions.md`.

## Sources
| Fuente | Dato verificado | Fecha de consulta |
|--------|-----------------|-------------------|
| https://developer.android.com/jetpack/androidx/releases/compose-ui | 1.13.0-alpha03 (09-09-2026): `compileSdk` de Compose sube a 37.1 y obliga a subirlo en apps y librerías; 1.13.1 estable (02-12-2026); 1.12.0-alpha01: compileSdk 37 y AGP ≥ 9.2.0 | 2026-12-08 |
| https://developer.android.com/build/releases/about-agp (sección "Minimum versions of tools for Android API level") | API 37.1: AGP ≥ 9.3.1 y Android Studio Quail 4 (2026.1.4); API 37.2: AGP ≥ 9.4.0; API 37.0: AGP ≥ 9.1.1 | 2026-12-08 |
| https://developer.android.com/build/releases/agp-9-3-0-release-notes | AGP 9.3: API máxima 37, Gradle ≥ 9.5.0, JDK 17; último parche 9.3.3 | 2026-12-08 |
| https://developer.android.com/reference/tools/gradle-api/9.3/com/android/build/api/dsl/CompileSdkSpec | `release(version: Int, action: CompileSdkReleaseSpec.() -> Unit)` desde 8.13.0, con versión menor y extensión de SDK | 2026-12-08 |
| https://developer.android.com/reference/tools/gradle-api/9.6/com/android/build/api/dsl/CompileSdkReleaseSpec | `var minorApiLevel: Int?` desde 8.13.0: *"This should be used with the main API version to specify a full SDK version"* | 2026-12-08 |
| https://developer.android.com/reference/tools/gradle-api/9.3/com/android/build/api/dsl/TargetSdkSpec | targetSdk solo admite `release(version: Int)` o `preview(codeName)`; sin versión menor | 2026-12-08 |
| https://developer.android.com/build/gradle-build-overview | Ejemplo oficial `compileSdk { version = release(36) { minorApiLevel = 1 } }` con `targetSdk { version = release(36) }` | 2026-12-08 |
| https://developer.android.com/google/play/requirements/target-sdk | Requisito de Play en niveles mayores: targetSdk ≥ 36 desde el 31-08-2026; sin mención a versiones menores | 2026-12-08 |
| https://developer.android.com/about/versions/17/qpr1/release-notes | Android 17 QPR1: estabilidad de plataforma en la Beta 6 (01-07-2026), API cerrada, informe `api_diff/37.1` | 2026-12-08 |
| https://dl.google.com/dl/android/maven2/androidx/compose/compose-bom/2026.11.01/compose-bom-2026.11.01.pom | BOM 2026.11.01: Compose UI 1.13.0, Material3 1.5.0 (también exige 37.1) | 2026-12-08 |
| https://dl.google.com/dl/android/maven2/androidx/compose/compose-bom/2026.09.00/compose-bom-2026.09.00.pom | BOM 2026.09.00: Compose UI 1.12.1, Material3 1.4.0 | 2026-12-08 |
| Terceros: https://github.com/aunger/gallery-button-for-pixel-camera/pull/1261, https://github.com/Pavelya/dots/issues/382 | Paquete `platforms;android-37.1`; mismo error con Compose 1.13 y misma propuesta. **No verificado en fuente oficial** | 2026-12-08 |
