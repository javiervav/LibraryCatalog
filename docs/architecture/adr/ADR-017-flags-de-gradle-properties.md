# ADR-017: Flags heredados de `gradle.properties`
- Status: Accepted (valor de `org.gradle.jvmargs` sustituido por ADR-029; lista cerrada de flags ampliada por ADR-031 con `ksp.incremental=false`, como prueba)
- Date: 2026-12-06
- Depends on: ADR-002, ADR-006

## Context
Al actualizar la plantilla a AGP 9, el asistente añadió a `gradle.properties` flags que
conservan el comportamiento de AGP 8.13. ADR-002 los dejó sin verificar ("Seguimiento") y
prohibió al developer modificarlos, salvo `android.builtInKotlin` y `android.newDsl`
(migración al Kotlin integrado). El proyecto es nuevo y no tiene código heredado que
proteger. Se decide antes de que el developer aplique ADR-002 a ADR-016.

Estado actual de `gradle.properties` (leído el 2026-12-06): `org.gradle.jvmargs`,
`android.useAndroidX=true`, `kotlin.code.style=official`, `android.nonTransitiveRClass=true`,
y los flags de comportamiento antiguo de la tabla siguiente, más `android.builtInKotlin=false`
y `android.newDsl=false`.

Hechos verificados (notas de AGP 9.0, 2026-12-06):

| Flag | Valor actual | Por defecto en AGP 9 | Función |
|------|--------------|----------------------|---------|
| `android.uniquePackageNames` | `false` | `true` | Exige un paquete distinto por librería |
| `android.enableAppCompileTimeRClass` | `false` | `true` | La app compila contra una clase `R` no final; mejora la compilación incremental |
| `android.sdk.defaultTargetSdkToCompileSdkIfUnset` | `false` | `true` | Si no se declara `targetSdk`, usa `compileSdk` |
| `android.dependency.useConstraints` | `true` | `false` | Restricciones de dependencias solo en tests instrumentados; acelera la importación |
| `android.defaults.buildfeatures.resvalues` | `true` | `false` | `resValues` solo en los módulos que lo activen |
| `android.r8.strictFullModeForKeepRules` | `false` | `true` | `-keep class A` deja de conservar implícitamente el constructor por defecto |
| `android.r8.optimizedResourceShrinking` | `false` | `true` | R8 conserva menos recursos al analizar clases y recursos juntos |

- La guía de AGP 9.0 advierte que la opción de desactivar `android.newDsl` "will be
  removed in AGP 10.0".
- **No verificado:** `android.usesSdkInManifest.disallowed` no aparece en las notas de AGP
  9.0, 9.1 ni 9.5. Por su nombre se supone que prohíbe `<uses-sdk>` en el manifest.

Comprobado en el código actual (2026-12-06): los módulos tienen paquetes distintos; el
manifest de `:app` no contiene `<uses-sdk>`; no se usa `resValue`; `isMinifyEnabled = false`
en release; `targetSdk` se declara explícitamente.

## Options considered

### Option A - Adoptar todos los valores por defecto de AGP 9
Eliminar todos los flags de comportamiento antiguo.
- Pros: configuración estándar para un proyecto nuevo; mejor rendimiento de compilación y
  builds de release más pequeños; nada que migrar cuando AGP retire las opciones.
- Contras: el flag no verificado se elimina sin conocer su efecto exacto (riesgo bajo; lo
  confirma la compilación).

### Option B - Adoptar los valores por defecto salvo los de R8
Los dos flags de R8 se decidirían en el ADR de build de release.
- Pros: todo lo de R8 se decide junto.
- Contras: hoy no tienen efecto (no se minifica); posponer no aporta.

### Option C - Dejarlo como está
- Contras: arrastra comportamiento antiguo sin motivo.

### Estado del debate
- 2026-12-06: el architect revisa los flags contra las notas de AGP 9.0 y el código, y
  recomienda A. El usuario elige **A, adoptar todos los valores por defecto**.

### Propuesta resultante del debate con el usuario
1. **Se eliminan** de `gradle.properties`:
   - `android.uniquePackageNames`
   - `android.enableAppCompileTimeRClass`
   - `android.sdk.defaultTargetSdkToCompileSdkIfUnset`
   - `android.dependency.useConstraints`
   - `android.defaults.buildfeatures.resvalues`
   - `android.r8.strictFullModeForKeepRules`
   - `android.r8.optimizedResourceShrinking`
   - `android.usesSdkInManifest.disallowed`
   - `android.builtInKotlin` y `android.newDsl` (ya decidido en ADR-002)
2. **Se mantienen:** `org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8`,
   `android.useAndroidX=true`, `kotlin.code.style=official` y
   `android.nonTransitiveRClass=true`.

#### Detalles propuestos por el architect (sin debate específico; revisar al aceptar)
- **Ningún flag nuevo** se añade a `gradle.properties` sin ADR, incluidos los
  experimentales (`android.experimental.*`) y los de Gradle (`org.gradle.parallel`,
  caché de configuración…).
- **Si la compilación falla** por alguno de los valores por defecto, el developer no
  restaura el flag por su cuenta: lo registra en `docs/open-questions.md` con el error.
- **Keep rules:** el futuro ADR de build de release escribirá las reglas de R8 para el
  comportamiento estricto (`-keep class A { <init>(); }` cuando haga falta el
  constructor).

## Decision
Se adopta la **Option A, adoptar todos los valores por defecto de AGP 9**, según la
"Propuesta resultante del debate con el usuario", incluidos los detalles propuestos por
el architect.

Motivo:
- Proyecto nuevo sin código heredado: los valores por defecto de AGP 9 son lo estándar.
- Ninguno choca con el código actual (comprobado el 2026-12-06).
- Evita migrar cuando AGP retire las opciones de comportamiento antiguo.

Aprobado por el usuario el 2026-12-06.

## Consequences
- **Beneficios:** configuración estándar de AGP 9; compilación más rápida; release más
  pequeña cuando se active la minificación; sin opciones que AGP retirará.
- **Costes aceptados:** el efecto exacto de `android.usesSdkInManifest.disallowed` no se ha
  verificado; lo confirma la compilación.
- **Sustituye a ADR-002 solo en el "Seguimiento"** sobre los flags de `gradle.properties`.
  Al aceptar, cambia solo la línea de estado de ADR-002.
- **Documentos que se actualizarán al aceptar:** `conventions.md` (regla de flags en
  "Build y versiones").
- **Tarea para el developer:** junto con la aplicación de ADR-002 y ADR-006, dejar
  `gradle.properties` como indica la propuesta y comprobar que compila y pasan los tests.

## Sources
| Fuente | Dato verificado | Fecha de consulta |
|--------|-----------------|-------------------|
| https://developer.android.com/build/releases/agp-9-0-0-release-notes | Tabla de propiedades con valores por defecto cambiados de AGP 8.13 a 9.0; opción de `newDsl` retirada en AGP 10 | 2026-12-06 |
| https://developer.android.com/build/releases/agp-9-1-0-release-notes | Sin mención de `usesSdkInManifest` | 2026-12-06 |
| https://developer.android.com/build/releases/agp-9-5-0-release-notes | Sin mención de `usesSdkInManifest` | 2026-12-06 |
| `gradle.properties`, `app/build.gradle.kts` y manifest del repositorio | Flags actuales; sin `<uses-sdk>`, sin `resValue`, `isMinifyEnabled = false` | 2026-12-06 |
