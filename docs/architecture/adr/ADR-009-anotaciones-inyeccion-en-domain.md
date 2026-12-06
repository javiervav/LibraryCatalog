# ADR-009: Anotaciones de inyección en `:domain`
- Status: Accepted
- Date: 2026-12-05
- Depends on: ADR-003, ADR-008

## Context
ADR-008 adopta Hilt y decide que los casos de uso se crean con `@Inject constructor`. Pero
ADR-003 fija que `:domain` depende **solo de la stdlib de Kotlin y de
`kotlinx-coroutines-core`** (tabla de módulos), así que hoy no puede llevar anotaciones de
inyección.

Al debatir ADR-008 (2026-12-05), el usuario eligió permitir la anotación estándar `@Inject`
(`javax.inject`) en `:domain` y `:data`, en lugar de mantener `:domain` sin anotaciones y
escribir en `:app` un `@Provides` por cada caso de uso. Motivo: escalar sin refactors y sin
código repetitivo, limitando la dependencia de Hilt a una anotación estándar (JSR-330) que
no es de Hilt.

Alcance: ADR-003 no restringe las librerías externas de `:data` (solo sus dependencias entre
módulos del proyecto), y con ADR-010 `:data` usará `hilt-android`, que ya trae
`javax.inject`. Por tanto, **este ADR solo cambia la regla de `:domain`**. Sustituye a
ADR-003 únicamente en la lista de dependencias permitidas de `:domain`; el resto de
ADR-003 sigue vigente. `:domain` sigue siendo Kotlin/JVM puro, sin Android.

Hechos verificados (2026-12-05):
- `javax.inject:javax.inject:1` se publica como JAR (sin AAR), así que un módulo Kotlin/JVM
  puede usarlo.
- `com.google.dagger:dagger` 2.61 depende de `javax.inject` 1, `jakarta.inject-api` 2.0.1 y
  `jspecify` 1.0.0.
- Dagger acepta `jakarta.inject` (`Inject`, `Scope`, `Qualifier`, `Singleton`) desde 2.41,
  pero entonces su código generado seguía usando `javax.inject`, y `jakarta.inject.Provider`
  tuvo problemas de soporte que se fueron corrigiendo después. Las notas de 2.41 son
  oficiales; el estado actual de `jakarta.inject` con Hilt **no se ha verificado** en la
  documentación de Hilt.
- Dagger genera las fábricas (`_Factory`) que faltan de clases con `@Inject constructor`
  de librerías que no ejecutaron su procesador. Según el PR oficial #5283 de Dagger, es un
  comportamiento "only intended for standard `@Inject` constructors"; para
  `@AssistedInject` es un error (validación estricta activada por defecto en 2.61). La
  documentación de Dagger no lo describe de forma explícita.

## Options considered
(Las opciones de fondo, A "permitir `@Inject` en `:domain`" frente a B "`:domain` sin
anotaciones y `@Provides` en `:app`", se debatieron en ADR-008. Quedan por decidir los
detalles siguientes.)

### Punto 1 - Paquete de anotaciones
- **A. `javax.inject`.** Es el que usan la documentación de Hilt y el código que genera
  Dagger. Paquete "deprecated" en el mundo Jakarta EE, pero sin efecto en Android.
- **B. `jakarta.inject`.** El sucesor oficial de JSR-330. Soporte en Dagger desde 2.41 con
  problemas que se han ido corrigiendo; su soporte en Hilt no está verificado.

### Punto 2 - Qué anotaciones se permiten en `:domain`
- **A. Solo `@Inject`.** Los casos de uso no tienen estado ni ámbito. Lo mínimo.
- **B. Todo `javax.inject`** (`@Inject`, `@Qualifier`, `@Singleton`, `Provider`). Más
  flexible, pero mete ámbitos y calificadores en el dominio.

### Punto 3 - Compilador de Dagger en `:domain`
- **A. No se ejecuta.** `:domain` solo depende de `javax.inject`; Dagger genera las fábricas
  en los módulos que sí lo ejecutan. Supuesto apoyado en el PR oficial #5283, no en la
  documentación.
- **B. Se ejecuta KSP con `dagger-compiler` en `:domain`.** Es la configuración documentada
  por Dagger, pero `:domain` pasa a depender también de `dagger` en ejecución (el código
  generado usa sus clases).

### Estado del debate
- 2026-12-05 (en ADR-008): el usuario elige permitir `@Inject` (`javax.inject`) en
  `:domain` y `:data`, en vez de `@Provides` en `:app` por cada caso de uso.
- 2026-12-05: el usuario pregunta si eso obliga a convertir los módulos en Android.
  Respuesta verificada: no, `javax.inject` es un JAR.
- 2026-12-05: se constata que ADR-003 solo restringe las librerías de `:domain`; el
  alcance de este ADR se limita a `:domain`.
- 2026-12-05: punto 1. El architect recomienda `javax.inject` (lo usan la documentación de
  Hilt y el código generado por Dagger; `jakarta.inject` tiene soporte en Hilt no
  verificado). El usuario elige **A, `javax.inject`**.
- 2026-12-05: punto 2. El architect recomienda permitir solo `@Inject`: los casos de uso no
  tienen estado ni necesitan ámbito ni calificadores, y esas decisiones viven en los
  `@Module` (ADR-008). Riesgo aceptado: un caso de uso futuro que necesite `Provider` o un
  `@Qualifier` requerirá un ADR. El usuario elige **A, solo `@Inject`**.
- 2026-12-05: punto 3, investigación. La app de ejemplo oficial de Google, Now in Android,
  declara en `core/domain/build.gradle.kts` solo `implementation(libs.javax.inject)`, sin
  `dagger-compiler` ni `hilt-compiler` (aplica el plugin de KSP, pero sin ningún
  procesador declarado). Es decir, Google usa la opción A en su ejemplo de referencia.
  Diferencia: allí `:domain` es librería Android; aquí es Kotlin/JVM, lo que no afecta a
  `javax.inject` (es un JAR). El architect recomienda A.
- 2026-12-05: punto 3. El usuario elige **A: `:domain` no ejecuta el compilador de
  Dagger**. Si la primera compilación falla, el developer lo registra en
  `docs/open-questions.md`.

## Decision
Se permite en `:domain` la anotación `javax.inject.Inject`, y solo esa:

| Punto | Decisión |
|-------|----------|
| Paquete | `javax.inject` (`javax.inject:javax.inject:1`) |
| Anotaciones permitidas | Solo `@Inject`, en constructores de casos de uso |
| Compilador de Dagger en `:domain` | No se ejecuta (sin KSP ni `dagger-compiler`); las fábricas se generan en los módulos que lo consumen |

Dependencias permitidas de `:domain` desde este ADR: stdlib de Kotlin,
`kotlinx-coroutines-core` y `javax.inject:javax.inject:1`. Sustituye a ADR-003 solo en esa
lista; el resto de ADR-003 sigue vigente.

Motivo:
- Los casos de uso se conectan solos con Hilt (ADR-008), sin código repetitivo en `:app`.
- La dependencia es mínima y estándar (JSR-330), no de Hilt: cambiar de librería de DI no
  obliga a tocar el dominio.
- Es la configuración del módulo de dominio en Now in Android, la app de ejemplo de Google.

Aprobado por el usuario el 2026-12-05.

## Consequences
- **Regla resultante para `:domain`** (sustituye la de ADR-003): depende solo de la stdlib
  de Kotlin, `kotlinx-coroutines-core` y `javax.inject:javax.inject:1`. De ese paquete solo
  se usa `javax.inject.Inject`, en constructores de casos de uso. Sin plugin de KSP, sin
  compilador de Dagger o Hilt y sin dependencia de `dagger` ni `hilt-*`. Sigue siendo
  Kotlin/JVM puro, sin Android.
- **Beneficio:** los casos de uso se conectan solos (`@Inject constructor`), sin un
  `@Provides` en `:app` por cada uno. Cambiar de librería de DI no obliga a tocar `:domain`
  mientras la nueva acepte JSR-330.
- **Coste aceptado:** el dominio deja de estar libre de anotaciones. Un caso de uso que
  necesite `Provider`, `@Qualifier` o un ámbito requerirá un ADR.
- **Riesgo:** que Dagger genere las fábricas de `:domain` en los módulos que lo consumen se
  apoya en el ejemplo oficial Now in Android y en el PR #5283 de Dagger, no en su
  documentación. La primera compilación lo confirmará.
- **ADR-003:** al aceptar este ADR, solo cambia su línea de estado para indicar que las
  dependencias permitidas de `:domain` están sustituidas por ADR-009.
- **Documentos que se actualizarán al aceptar:** `modules.md` y `conventions.md`
  (dependencias permitidas de `:domain`).
- **Tarea para el developer:** añadir `javax.inject:javax.inject:1` a `:domain` y
  `@Inject constructor` a los casos de uso, como parte de la tarea de ADR-008 (que espera
  también a ADR-010).

## Sources
| Fuente | Dato verificado | Fecha de consulta |
|--------|-----------------|-------------------|
| docs/architecture/adr/ADR-003-modulos-y-capas.md | `:domain`: "Solo stdlib de Kotlin y `kotlinx-coroutines-core`"; sin restricción de librerías externas para `:data` | 2026-12-05 |
| https://repo1.maven.org/maven2/javax/inject/javax.inject/1/ | `javax.inject` 1 publicado como JAR | 2026-12-05 |
| https://repo1.maven.org/maven2/com/google/dagger/dagger/2.61/dagger-2.61.pom | Dependencias de `dagger` 2.61: `javax.inject` 1, `jakarta.inject-api` 2.0.1, `jspecify` 1.0.0 | 2026-12-05 |
| https://github.com/google/dagger/releases/tag/dagger-2.41 | Soporte de `jakarta.inject` (`Inject`, `Scope`, `Qualifier`, `Singleton`); sin `jakarta.inject.Provider`; código generado con `javax.inject` | 2026-12-05 |
| https://redirect.github.com/google/dagger/issues/4572 | Corrección posterior de `Map<K, Provider<V>>` con `jakarta.inject.Provider` | 2026-12-05 |
| https://github.com/google/dagger/pull/5283 | La generación de `_Factory` que faltan en librerías no procesadas está pensada solo para `@Inject` estándar; `strictAssistedInjectValidation` | 2026-12-05 |
| https://github.com/android/nowinandroid/blob/main/core/domain/build.gradle.kts | El módulo de dominio de Now in Android (ejemplo oficial de Google) solo declara `javax.inject`, sin compilador de Dagger/Hilt | 2026-12-05 |
| https://dagger.dev/dev-guide/compiler-options | No documenta la generación de fábricas para librerías no procesadas | 2026-12-05 |
