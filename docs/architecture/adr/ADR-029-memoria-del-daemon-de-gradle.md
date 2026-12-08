# ADR-029: Memoria del daemon de Gradle (`org.gradle.jvmargs`)
- Status: Accepted
- Date: 2026-12-08 (aceptado por el usuario el 2026-12-08)
- Depends on: ADR-017, ADR-019

## Context
ADR-017 (Accepted) mantuvo `org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8` heredado
de la plantilla, sin evaluarlo, y prohibió añadir flags a `gradle.properties` sin ADR.

En la revisión de B6 (rama `feature/base`), el reviewer ejecutó
`./gradlew clean build lint testDebugUnitTest --rerun-tasks` y la tarea
`:app:mergeDexRelease` falló con `Java heap space`. Con `-Xmx4g` el mismo comando terminó
en BUILD SUCCESSFUL (311 tareas). Los builds del developer, sin `clean`, pasaban: la caché
pudo ocultar el problema. Dato del informe del reviewer, no reproducido por el architect.

El usuario indicó (a través de la sesión principal) que quiere subir la memoria a 4 GB.
Como el valor `-Xmx2048m` está fijado literalmente en un ADR aceptado, cambiarlo requiere
un ADR nuevo que sustituya a ADR-017 solo en ese punto.

Hechos verificados (2026-12-08):
- **Guía oficial de Android ("Optimize your build speed"):** el valor por defecto de
  `org.gradle.jvmargs` es `-Xmx512m "-XX:MaxMetaspaceSize=384m"`. Recomienda
  `org.gradle.jvmargs=-Xmx4g -XX:MaxMetaspaceSize=1g -Dfile.encoding=UTF-8 -XX:+HeapDumpOnOutOfMemoryError`.
  Nota literal: "If you explicitly set a value for `org.gradle.jvmargs`, then you should
  also set max heap space and max metaspace, due to Gradle issue #19750. The values you set
  aren't additive to the defaults; they replace the defaults." Indica también que estos
  argumentos se añaden a `kotlin.daemon.jvmargs` (el daemon de Kotlin los hereda) y que
  subir demasiado el heap puede empeorar el rendimiento.
- **Gradle, issue #19750 (abierta):** al fijar `org.gradle.jvmargs` se pierden los valores
  por defecto de Gradle, incluido el límite de metaspace, que en la JVM no tiene límite por
  defecto; el daemon puede consumir memoria nativa hasta caerse ("Daemon disappeared").
  Consecuencia: la configuración actual (`-Xmx2048m` sin `MaxMetaspaceSize`) ya tiene hoy
  el metaspace sin límite.
- **Documentación de Gradle 9.9.3 (Build Environment):** `org.gradle.jvmargs` fija los
  argumentos de la JVM del daemon; no afecta a la JVM del cliente. Por defecto
  `-Xmx512m "-XX:MaxMetaspaceSize=384m"`.

No verificado:
- La memoria física del ordenador del usuario. Con la herencia al daemon de Kotlin, el
  consumo máximo puede rondar el doble del heap más el metaspace de cada daemon.
- Si B8 (R8 en release, ADR-019) necesitará más de 4 GB. La guía oficial usa 4 GB como
  punto de partida; el proyecto es pequeño.

## Options considered

### Option A - Solo `-Xmx4g`
`org.gradle.jvmargs=-Xmx4g -Dfile.encoding=UTF-8`
- Pros: el cambio mínimo; resuelve el fallo comprobado por el reviewer.
- Contras: mantiene el metaspace sin límite, contra la nota de la guía oficial (issue
  #19750).

### Option B - `-Xmx4g` y `-XX:MaxMetaspaceSize=1g` (recomendada)
`org.gradle.jvmargs=-Xmx4g -XX:MaxMetaspaceSize=1g -Dfile.encoding=UTF-8`
- Pros: valores de la línea recomendada por la guía oficial; restaura un límite de
  metaspace, como pide la guía al fijar `org.gradle.jvmargs`; un solo argumento más.
- Contras: un argumento de JVM nuevo que hay que mantener.

### Option C - La línea completa de la guía oficial
Option B más `-XX:+HeapDumpOnOutOfMemoryError`.
- Pros: copia literal de la guía.
- Contras: ante un fallo de memoria escribe un volcado del tamaño del heap (hasta 4 GB) en
  el directorio de trabajo; no hace falta para diagnosticar este proyecto.

### Option D - Mantener 2 GB y no exigir builds limpios
- Contras: el fallo reaparece en cualquier build limpio (otro ordenador, caché borrada);
  incompatible con la definición de terminado (compila con `./gradlew`).

### Estado del debate
- 2026-12-08: el reviewer informa del fallo; el usuario indica, a través de la sesión
  principal, que se suba a 4 GB. El architect recomienda la Option B. Pendiente de que el
  usuario elija opción y confirme directamente.
- 2026-12-08: el usuario elige directamente la Option B y confirma de forma explícita que
  pase a Accepted.

## Decision
Option B. `gradle.properties` fija exactamente:

```properties
org.gradle.jvmargs=-Xmx4g -XX:MaxMetaspaceSize=1g -Dfile.encoding=UTF-8
```

- Heap máximo del daemon de Gradle: 4 GB (`-Xmx4g`).
- Metaspace limitado a 1 GB (`-XX:MaxMetaspaceSize=1g`), como pide la guía oficial al fijar
  `org.gradle.jvmargs` (issue #19750 de Gradle).
- Se mantiene `-Dfile.encoding=UTF-8`.
- Sin `-XX:+HeapDumpOnOutOfMemoryError` ni ningún otro argumento.
- Ningún otro flag de `gradle.properties` cambia.

## Consequences
- **Sustituye a ADR-017 solo** en el valor de `org.gradle.jvmargs`. El resto de ADR-017
  (flags eliminados, ningún flag nuevo sin ADR) no cambia. Al aceptar, cambia solo la
  línea de estado de ADR-017.
- **Coste aceptado:** más memoria del ordenador durante los builds (daemon de Gradle y, por
  herencia, daemon de Kotlin).
- **Seguimiento:** si B8 (R8) vuelve a fallar por memoria, el developer lo registra en
  `docs/open-questions.md` sin cambiar el valor por su cuenta.
- **Documentos que se actualizarán al aceptar:** `README.md` (índice y estado de ADR-017),
  `conventions.md` (regla de `gradle.properties` en "Build y versiones") y `modules.md`
  (B1: `gradle.properties` según ADR-017 y ADR-029).
- **Tarea para el developer (corrección de B6, un commit):** cambiar solo la línea
  `org.gradle.jvmargs` de `gradle.properties` al valor de la opción elegida y comprobar
  `./gradlew clean build lint testDebugUnitTest --rerun-tasks`.

## Sources
| Fuente | Dato verificado | Fecha de consulta |
|--------|-----------------|-------------------|
| https://developer.android.com/build/optimize-your-build | Valor por defecto de `org.gradle.jvmargs`; línea recomendada (`-Xmx4g -XX:MaxMetaspaceSize=1g …`); nota sobre fijar heap y metaspace por la issue #19750; herencia a `kotlin.daemon.jvmargs`; subir de más puede empeorar | 2026-12-08 |
| https://github.com/gradle/gradle/issues/19750 | Issue abierta; al fijar `org.gradle.jvmargs` se pierden los valores por defecto y el metaspace queda sin límite | 2026-12-08 |
| https://docs.gradle.org/current/userguide/build_environment.html (Gradle 9.9.3) | `org.gradle.jvmargs` afecta al daemon, no al cliente; valor por defecto | 2026-12-08 |
| `gradle.properties` del repositorio | Valor actual `-Xmx2048m -Dfile.encoding=UTF-8` | 2026-12-08 |
| Informe del reviewer de B6 (no reproducido) | `:app:mergeDexRelease` falla con `Java heap space` en build limpio con 2 GB; pasa con 4 GB | 2026-12-08 |
