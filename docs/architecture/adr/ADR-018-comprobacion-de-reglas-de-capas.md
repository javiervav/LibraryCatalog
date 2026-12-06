# ADR-018: Comprobación de las reglas de capas
- Status: Accepted
- Date: 2026-12-06
- Depends on: ADR-002, ADR-003, ADR-004, ADR-009, ADR-010, ADR-012, ADR-013

## Context
ADR-003 y ADR-010 dejaron la vigilancia de las reglas de capas en manos del reviewer, con
la automatización pendiente de un ADR futuro. Este ADR cierra ese seguimiento.

Cómo se cumplen hoy las reglas (análisis del architect, 2026-12-06):

| Regla | Garantía |
|-------|----------|
| `:presentation` y `:data` no se ven entre sí | Gradle: sin dependencia declarada no compila |
| `:domain` sin Android | Compilador: módulo Kotlin/JVM |
| Fuentes de datos, DTO y parsers invisibles fuera de `:data` | Compilador: `internal` |
| Todo cambio de estado pasa por el reducer | Compilador: clase base `MviViewModel` (ADR-004) |
| `:data` no importa `android.*` ni `androidx.*` sin ADR (ADR-010) | Solo el reviewer |
| `:domain` solo usa `javax.inject.Inject` (ADR-009) | Solo el reviewer |
| ViewModels con solo casos de uso, reducer puro, sin canal de efectos… | Solo el reviewer |

Hechos verificados (2026-12-06):
- **Konsist:** última versión `1.0.0-beta.1` (04-11-2026); no estable.
- **Reglas de Lint propias:** la guía oficial advierte "Lint's APIs are not stable" y que
  las reglas "may need to be updated periodically"; requieren un módulo propio.

## Options considered

### Option A - Seguir con el reviewer
- Pros: sin herramientas ni código nuevos.
- Contras: depende de que el reviewer lo vigile en cada revisión.

### Option B - Test unitario propio de reglas de arquitectura
Un test JUnit que lee los fuentes de `:data` y `:domain` y falla ante imports prohibidos.
- Pros: sin dependencias; se ejecuta con `./gradlew test`.
- Contras: comprobación de texto; supuesto no verificado sobre el directorio de trabajo
  de los tests.

### Option C - Regla de Lint propia
- Pros: herramienta oficial; integración completa.
- Contras: API inestable; módulo nuevo; mantenimiento con cada AGP. Desproporcionado para
  dos reglas.

### Option D - Konsist
- Contras: no estable (ADR-002); de terceros sin justificar (ADR-013).

### Estado del debate
- 2026-12-06: el architect muestra que la mayoría de las reglas ya las garantizan el
  compilador y Gradle, y recomienda B para las dos reglas de imports. El usuario elige
  **A, seguir con el reviewer**.

### Propuesta resultante del debate con el usuario
Las reglas de capas que no garantizan el compilador ni Gradle las comprueba el reviewer.
No se añade ninguna herramienta ni test de arquitectura.

#### Detalles propuestos por el architect (sin debate específico; revisar al aceptar)
- `conventions.md` incluye una **lista de comprobación del reviewer** con las reglas que
  no garantiza el compilador, para que la revisión sea sistemática:
  - Ningún `android.*` ni `androidx.*` en `:data` sin ADR (ADR-010).
  - En `:domain`, solo `javax.inject.Inject`; ni `@Singleton`, ni `@Qualifier`, ni
    `Provider` (ADR-009).
  - ViewModels con solo casos de uso en el constructor (ADR-003), salvo argumentos de
    navegación asistidos (ADR-015).
  - Reducer puro y exhaustivo; sin canal de efectos; la navegación por callbacks
    (ADR-004).
  - Ninguna dependencia, flag o versión fuera de lo aprobado (ADR-013, ADR-016,
    ADR-017).
- **Reevaluación:** si el número de reglas crece o el reviewer detecta incumplimientos
  repetidos, se abre un ADR para automatizarlas (B o Konsist cuando sea estable).

## Decision
Se adopta la **Option A, seguir con el reviewer**, con la lista de comprobación propuesta
por el architect en `conventions.md`.

Motivo:
- La mayoría de las reglas ya las garantizan el compilador y Gradle.
- Las restantes son pocas y se comprueban de forma sistemática con la lista.
- Ninguna pieza nueva que mantener.

Aprobado por el usuario el 2026-12-06.

## Consequences
- **Beneficios:** ninguna pieza nueva que mantener; la mayoría de las reglas ya las
  garantiza el compilador.
- **Costes aceptados:** las reglas de imports de `:data` y `:domain` y las de diseño
  dependen de la revisión.
- **Cierra** el seguimiento de automatización de ADR-003 y ADR-010 (sin sustituirlos:
  ambos ya asignaban la regla al reviewer).
- **Documentos que se actualizarán al aceptar:** `conventions.md` (lista de comprobación
  del reviewer).
- **Sin tarea para el developer.**

## Sources
| Fuente | Dato verificado | Fecha de consulta |
|--------|-----------------|-------------------|
| https://repo1.maven.org/maven2/com/lemonappdev/konsist/maven-metadata.xml | Konsist `1.0.0-beta.1` (2026-11-04) | 2026-12-06 |
| https://googlesamples.github.io/android-custom-lint-rules/api-guide.html | API de Lint no estable; estructura de un módulo de reglas | 2026-12-06 |
