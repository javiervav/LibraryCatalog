# ADR-013: Criterio de selección de dependencias
- Status: Accepted
- Date: 2026-12-06
- Depends on: ADR-002, ADR-005, ADR-012

## Context
Al debatir ADR-012, el usuario declaró que **evitar librerías de terceros es importante**,
pero que algunas (Mockito, MockK) están mucho más extendidas que otras (Turbine). Sin un
criterio escrito, cada ADR futuro repetiría el debate y el reviewer no tendría una regla
que comprobar. El proyecto debe servir de base para futuros proyectos (prioridad del
usuario), así que el criterio también.

Este ADR no cambia ninguna dependencia aceptada; fija cómo se eligen las futuras.

Dependencias directas aceptadas hoy, por origen:

| Origen | Librerías |
|--------|-----------|
| Oficiales (Google, AndroidX, JetBrains, Kotlin) | Hilt/Dagger, AndroidX, Compose, kotlinx-coroutines, `kotlin-test-junit`, `desugar_jdk_libs_nio`, KSP |
| Especificación estándar de Java | `javax.inject:javax.inject:1` |
| Terceros | OkHttp (Square), jsoup, JUnit 4 |

Hechos verificados (2026-12-06):
- Licencias declaradas en Maven Central: OkHttp 5.5.1, Apache 2.0; jsoup 1.24.1, MIT;
  `javax.inject` 1, Apache 2.0; JUnit 4.13.2, Eclipse Public License 1.0.
- JUnit 4.13.2 es de 2021 y `javax.inject` 1 de 2009: estables, sin versiones recientes, y
  la documentación oficial sigue usándolas (JUnit 4 "Required" en la guía de tests
  locales; `javax.inject` en el módulo de dominio de Now in Android, verificado en
  ADR-009).
- La documentación oficial de Android cita librerías de terceros: Mockito, mockito-kotlin y
  MockK (guía de tests locales, opcionales); Turbine (guía de tests de Flow, como
  "third-party"). Now in Android usa Truth y Turbine (ADR-012).

## Options considered

### Option A - Criterio solo para tests
Se queda en ADR-012; cada ADR futuro decide sin regla general.
- Pros: no añade nada.
- Contras: el debate se repite; decisiones posiblemente incoherentes entre ADRs.

### Option B - Criterio general con orden de preferencia y excepciones justificadas
Primero lo oficial; terceros solo si se necesitan y cumplen condiciones verificables.
- Pros: coherente con todo lo decidido (OkHttp, jsoup y JUnit 4 entran; MockK y Turbine
  quedan fuera hoy por no necesitarse); regla clara para el reviewer y para futuros
  proyectos.
- Contras: requiere criterio en los casos frontera, aunque con pruebas objetivas.

### Option C - Criterio estricto: solo oficial
Ninguna librería de terceros nueva, salvo las ya aceptadas.
- Pros: lo más simple de aplicar.
- Contras: bloquearía necesidades reales sin alternativa oficial (como el parseo HTML).

### Detalles debatidos dentro de la Option B
- **Prueba de "estándar de facto":**
  - A) amplia: la cita la documentación oficial de Android o la usan los ejemplos oficiales
    de Google;
  - B) estricta: la recomienda expresamente la documentación oficial;
  - C) sin prueba fija.
- **Mantenimiento y licencia:**
  - A) actividad reciente con excepción para lo estable y recomendado; licencia permisiva
    solo para lo que llega a la app;
  - B) reglas iguales para todo, con JUnit 4 y `javax.inject` como excepciones anotadas;
  - C) sin reglas fijas.

### Propuesta resultante del debate con el usuario
1. **Orden de preferencia:**
   1. Plataforma y oficial: stdlib de Kotlin, Android SDK, AndroidX, librerías de Google
      y de JetBrains, y especificaciones estándar de Java.
   2. Terceros, solo con las condiciones del punto 2.
2. **Una librería de terceros se admite solo si cumple las dos condiciones:**
   - **Necesidad:** resuelve un caso real del proyecto, recogido en un ADR o contrato.
     Nunca "por si acaso".
   - **Sin alternativa oficial razonable, o estándar de facto.** Estándar de facto
     significa que la cita la documentación oficial de Android o la usan los ejemplos
     oficiales de Google (por ejemplo, Now in Android).
3. **Mantenimiento** (toda dependencia directa):
   - Actividad reciente: una versión en los últimos 12 meses o actividad visible en su
     repositorio.
   - Excepción: librerías o especificaciones estables y terminadas que la documentación
     oficial siga usando (hoy, JUnit 4 y `javax.inject`).
4. **Licencia:**
   - Lo que llega a la app (`implementation`, `api`): solo licencias permisivas (Apache
     2.0, MIT, BSD). Nada de licencias tipo GPL.
   - Lo que solo se usa en tests o en compilación (`testImplementation`, plugins,
     procesadores): basta con que sea de código abierto.
5. **Justificación en el ADR:** toda dependencia de terceros nueva incluye en su ADR el
   caso que la necesita, la prueba de estándar de facto o la falta de alternativa
   oficial, su mantenimiento, su licencia y su compatibilidad con el stack (ADR-006).

#### Detalles propuestos por el architect (sin debate específico; revisar al aceptar)
- **Alcance:** se aplica a las dependencias directas declaradas en el proyecto, incluidos
  los plugins de Gradle. Las dependencias transitivas no se evalúan una a una.
- **Comprobación de lo aceptado:** las dependencias actuales cumplen el criterio:
  - OkHttp: se necesita (ADR-005); estándar de facto; Apache 2.0.
  - jsoup: se necesita (ADR-005); sin alternativa oficial para parsear HTML; MIT.
  - JUnit 4: se necesita (ADR-012); la guía oficial lo marca "Required"; estable; EPL
    1.0, solo en tests.
  - `javax.inject`: especificación estándar de Java; estable; Apache 2.0.
- Las licencias de las librerías oficiales se dan por permisivas (Apache 2.0 en
  AndroidX, Google y JetBrains); se comprueban en su ADR si hay duda.

### Estado del debate
- 2026-12-06: el architect abre el ADR tras ADR-012 para fijar el alcance del criterio
  del usuario. El usuario elige **B, criterio general con excepciones justificadas**.
- 2026-12-06: prueba de estándar de facto. El architect muestra que con la prueba amplia
  MockK, Mockito, Turbine y Truth pasarían, y que hoy las excluye la condición de
  necesidad. El usuario elige **A, prueba amplia**.
- 2026-12-06: el architect corrige su tabla inicial (JUnit 4 también es de terceros) y
  muestra que reglas simples de mantenimiento ("versión en 12 meses") y de licencia
  ("solo permisivas") excluirían a JUnit 4 y `javax.inject`. El usuario elige **A,
  reglas de mantenimiento y licencia** con excepción para lo estable y licencia
  permisiva solo para lo que llega a la app.

## Decision
Se adopta la **Option B, criterio general con excepciones justificadas**, según la
"Propuesta resultante del debate con el usuario", incluidos los detalles propuestos por
el architect: prueba amplia de estándar de facto, reglas de mantenimiento con excepción
para lo estable y recomendado, y licencia permisiva para lo que llega a la app.

Motivo:
- Recoge cómo ha decidido el usuario hasta ahora: preferencia por lo oficial, apertura a
  estándares muy extendidos y nada que no se necesite.
- Es verificable por el reviewer con pruebas objetivas.
- Sirve de criterio para futuros proyectos (prioridad del usuario).

Aprobado por el usuario el 2026-12-06.

## Consequences
- **Beneficios:**
  - Criterio único, verificable por el reviewer y reutilizable en futuros proyectos.
  - Explica por qué OkHttp, jsoup y JUnit 4 están y por qué MockK o Turbine no, sin
    cerrarles la puerta si aparece un caso real.
  - Protege la reutilización de la base en entornos de empresa (licencias de lo que se
    distribuye).
- **Costes aceptados:**
  - Cada librería de terceros nueva necesita un ADR con su justificación completa.
  - El juicio sobre "alternativa oficial razonable" sigue requiriendo debate.
- **Advertencia:** el criterio de licencias es técnico, no asesoramiento legal.
- **Documentos que se actualizarán al aceptar:** `conventions.md` (sección nueva
  "Dependencias") y ADR-012 no cambia (su exclusión de librerías de terceros de test es
  coherente con este criterio).
- **Sin tarea para el developer:** no cambia ninguna dependencia.

## Sources
| Fuente | Dato verificado | Fecha de consulta |
|--------|-----------------|-------------------|
| https://repo1.maven.org/maven2/com/squareup/okhttp3/okhttp/5.5.1/okhttp-5.5.1.pom | OkHttp 5.5.1: Apache 2.0 | 2026-12-06 |
| https://repo1.maven.org/maven2/org/jsoup/jsoup/1.24.1/jsoup-1.24.1.pom | jsoup 1.24.1: MIT | 2026-12-06 |
| https://repo1.maven.org/maven2/junit/junit/4.13.2/junit-4.13.2.pom | JUnit 4.13.2: EPL 1.0 | 2026-12-06 |
| https://repo1.maven.org/maven2/javax/inject/javax.inject/1/javax.inject-1.pom | `javax.inject` 1: Apache 2.0 | 2026-12-06 |
| https://developer.android.com/training/testing/local-tests | JUnit 4 "Required"; Mockito, mockito-kotlin y MockK opcionales | 2026-12-06 |
| https://developer.android.com/kotlin/flow/test | Turbine citada como "third-party" | 2026-12-06 |
| https://raw.githubusercontent.com/android/nowinandroid/main/gradle/libs.versions.toml | Now in Android: Truth, Turbine, kotlin-test, JUnit 4 | 2026-12-06 |
