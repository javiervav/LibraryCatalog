# ADR-031: KSP sin procesamiento incremental (`ksp.incremental=false`, prueba)
- Status: Accepted
- Date: 2026-12-09
- Depends on: ADR-006, ADR-008, ADR-017

## Context
El build falla de forma repetida con el error de KSP "Number of loaded files in
snapshots differs" en `kspDebugKotlin` de `:data`, `:presentation` y `:app`. Ocurre
cuando se alternan builds desde el IDE (el usuario lanza la app) y desde la terminal
(los agentes ejecutan `./gradlew assembleDebug`, `test`, `lint` o `assembleRelease`).
Hasta ahora se resolvía a mano con `rm -rf */build/kspCaches`.

Datos del proyecto (leídos por la coordinación, 2026-12-09): KSP 2.3.15, declarado en el
`buildscript` raíz (ADR-006, ADR-008); Kotlin 2.4.21; el mismo JDK (jbr-21) en el IDE y
en la terminal.

**Causa no confirmada.** Es una interpretación del log: el fichero que cambia es un
`output.bin` de las transformaciones de Gradle que está en la instantánea anterior y no
en la actual, lo que apunta a una caché incremental de KSP obsoleta
(`*/build/kspCaches`). La hipótesis de JDK distintos no se sostiene (mismo JDK).

ADR-017 (Accepted) fija que no se añade ningún flag a `gradle.properties` sin ADR. Este
ADR formaliza la excepción. No añade dependencias ni cambia versiones.

Hecho verificado (documentación oficial de KSP, 2026-12-09): el procesamiento
incremental está activado por defecto y se puede desactivar "when troubleshooting or to
force a full rebuild" con `ksp.incremental=false` en `gradle.properties`. La página no
documenta efectos secundarios de desactivarlo.

## Options considered

### Option A - `ksp.incremental=false` en `gradle.properties` (prueba)
- Pros: forma documentada por KSP; una línea; reversible; no cambia versiones ni
  dependencias; evita depender de la caché incremental que se queda obsoleta.
- Contras: KSP procesa siempre todo (coste esperado bajo en un proyecto pequeño, no
  medido); no corrige la causa; si la causa no es la caché incremental, el error puede
  seguir.
- Impacto: excepción a la lista cerrada de `gradle.properties` (ADR-017, ADR-029).

### Option B - Actualizar KSP
- Pros: podría corregir la causa si es un fallo de KSP.
- Contras: no hay constancia de una versión que lo corrija; KSP siempre exige ADR
  (ADR-016); más coste que A.

### Option C - Separar los builds del IDE y de la terminal
Directorios de build o `GRADLE_USER_HOME` distintos.
- Pros: elimina la interferencia entre los dos entornos si esa es la causa.
- Contras: más configuración, doble espacio en disco y builds en frío; no verificado
  que resuelva el error.

### Option D - Seguir borrando la caché a mano
- Contras: interrumpe el flujo de los agentes y del usuario en cada aparición.

### Estado del debate
- 2026-12-09: la coordinación presenta A como prueba. Palabras del usuario, transmitidas
  por la coordinación: "Sí, hazlo con la opción A". Esa respuesta elige la opción; la
  aceptación de este ADR requiere confirmación explícita aparte.
- 2026-12-09: aceptación. Palabras del usuario, transmitidas por la coordinación:
  "Sí, acepta ADR-031".

### Propuesta resultante del debate con el usuario
1. `gradle.properties` añade `ksp.incremental=false`, como **prueba**.
2. Se retira (nuevo ADR que sustituya a este) si el error sigue apareciendo, o si una
   actualización de KSP o AGP corrige la causa. Se reevalúa cada vez que cambien las
   versiones de KSP o de Gradle.
3. Si el error vuelve, el arreglo manual sigue siendo `rm -rf */build/kspCaches`, y se
   registra en `docs/open-questions.md`.
4. Seguimiento en `docs/open-questions.md` (entrada del 2026-12-09): se cierra cuando el
   usuario haya compilado varias sesiones sin el error.

## Decision
Se adopta la **opción A como prueba**: `gradle.properties` añade `ksp.incremental=false`,
como excepción a la lista cerrada de flags de ADR-017 (y ADR-029). Es la vía documentada
por KSP para diagnosticar o forzar un build completo, cuesta una línea, es reversible y no
cambia versiones ni dependencias. Se descartan B (no hay constancia de una versión de KSP
que lo corrija y exige ADR), C (más configuración y no verificado que resuelva el error) y
D (interrumpe el flujo en cada aparición).

Condiciones de la prueba:
1. El flag no se quita ni se cambia por iniciativa propia.
2. Si el error vuelve, el arreglo manual sigue siendo `rm -rf */build/kspCaches` y la
   aparición se anota en la entrada de `docs/open-questions.md` del 2026-12-09.
3. **Se retira** (con un ADR nuevo que sustituya a este) si el error sigue apareciendo, o
   si una actualización de KSP o AGP corrige la causa. Si persiste, se reabre con otra vía
   (actualizar KSP mediante ADR, según ADR-016, o separar los builds del IDE y de la
   terminal, opción C).
4. Se reevalúa cada vez que cambien las versiones de KSP o de Gradle.
5. La entrada de `docs/open-questions.md` se cierra cuando el usuario haya compilado
   varias sesiones sin el error; entonces el ajuste se mantiene como convención.

Aceptado por el usuario el 2026-12-09 ("Sí, acepta ADR-031").

## Consequences
- **Beneficios:** builds sin el error de instantáneas, si la hipótesis es correcta.
- **Costes aceptados:** KSP sin incrementalidad (procesa todo en cada build); causa sin
  confirmar.
- **Sustituye a ADR-017 solo** en la lista cerrada de `gradle.properties`, que gana
  `ksp.incremental=false`. Al aceptar, cambia solo la línea de estado de ADR-017.
- **Documentos afectados:** `conventions.md` ("Build y versiones"), ya actualizado con la
  decisión del usuario; `modules.md` no cita la lista de `gradle.properties` salvo por
  ADR-029 (sin cambios).
- **Developer:** el cambio de una línea en `gradle.properties` ya lo está haciendo por
  encargo de la coordinación (2026-12-09).

## Sources
| Fuente | Dato verificado | Fecha de consulta |
|--------|-----------------|-------------------|
| https://kotlinlang.org/docs/ksp-incremental.html | Incremental activado por defecto; `ksp.incremental=false` en `gradle.properties` para desactivarlo; `ksp.incremental.log=true` para registrar; sin efectos secundarios documentados | 2026-12-09 |
| Informe de la coordinación (no verificado por el architect) | KSP 2.3.15, Kotlin 2.4.21, jbr-21 en IDE y terminal; texto del error y `output.bin` en el log | 2026-12-09 |
