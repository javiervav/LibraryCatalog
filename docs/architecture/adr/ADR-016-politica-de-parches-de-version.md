# ADR-016: Política de parches de versión
- Status: Accepted
- Date: 2026-12-06
- Depends on: ADR-002, ADR-006, ADR-008, ADR-012, ADR-013

## Context
ADR-002 exige un ADR nuevo para cualquier cambio de versión ("Revisión periódica").
Al debatir ADR-008, el usuario preguntó si un parche (por ejemplo, Dagger 2.61 → 2.61.1)
podía subirse sin ADR; se dejó para un ADR general (`docs/open-questions.md`).

Problemas de la regla actual:
- Un ADR completo para una corrección de errores es desproporcionado.
- Un ADR aceptado no se edita: las versiones escritas en los ADR quedan desfasadas en
  cuanto se sube un parche, sin una regla que diga cuál es la versión vigente.

Hechos verificados (2026-12-06):
- **AndroidX** sigue "strict semantic versioning" para compatibilidad binaria: tres
  números (mayor, menor, corrección). Las versiones menores pueden romper la
  compatibilidad de código fuente ("encouraged, but not required, to preserve source
  compatibility across minor versions").
- **Kotlin** publica tres tipos de versiones: de lenguaje (`2.x.0`), de herramientas
  (`2.x.20`, con mejoras) y de corrección (`2.x.yz`, por ejemplo 2.4.21). El tercer
  número no indica por sí solo un parche.
- **Navigation 3** cambió su API entre 1.0 y 1.2 y bajó su `compileSdk` en 1.2.1
  (ADR-015): las versiones menores pueden traer cambios relevantes.

No verificado de nuevo en este ADR (de sesiones anteriores): Dagger sube el segundo número
en cada versión (2.60, 2.61) y publica parches con tres números (2.59.2); el Compose BOM
se numera por fecha y cada BOM mueve muchas librerías.

## Options considered

### Option A - Todo cambio de versión requiere ADR (situación actual)
- Pros: máximo control.
- Contras: trámite desproporcionado para correcciones; versiones de los ADR desfasadas sin
  regla.

### Option B - Parches de corrección sin ADR, con condiciones
- Pros: proporcionado; correcciones de errores y seguridad sin trámite; resuelve qué
  versión es la vigente.
- Contras: hay que conocer qué es un parche en cada familia de librerías.

### Option C - Parches y versiones menores sin ADR
- Pros: muy ágil.
- Contras: las menores cambian API, `minSdk` o `compileSdk` (AndroidX, Navigation 3);
  riesgo de sorpresas.

### Estado del debate
- 2026-12-06: el architect verifica la numeración de AndroidX y Kotlin, muestra que el
  tercer número de Kotlin no siempre es un parche y recomienda B. El usuario elige **B**.

### Propuesta resultante del debate con el usuario
1. **Un parche de corrección se sube sin ADR** si cumple todo:
   - Es una versión estable (ni alfa, ni beta, ni RC).
   - Está en la misma línea que la versión aprobada en el ADR (ver tabla).
   - Sus notas de versión solo incluyen correcciones.
   - El proyecto compila con `./gradlew` y los tests unitarios pasan.
2. **Qué es un parche, por familia:**

   | Familia | Parche (sin ADR) | Requiere ADR |
   |---------|------------------|--------------|
   | AndroidX (Lifecycle, Navigation 3, Hilt de AndroidX, Activity…) | Tercer número: 2.11.1 → 2.11.2 | Segundo o primer número |
   | AGP y Gradle | Tercer número: 9.3.3 → 9.3.4 | Segundo o primer número |
   | Kotlin (KGP, plugins de Kotlin, `kotlin-test-junit`) | Versión de corrección de la misma serie: 2.4.21 → 2.4.22 | `2.x.0` o `2.x.20` |
   | Dagger/Hilt | Tercer número: 2.61 → 2.61.1 | Segundo número: 2.61 → 2.62 |
   | kotlinx (coroutines, serialization), OkHttp, jsoup, `desugar_jdk_libs_nio` | Tercer número | Segundo o primer número |
   | Compose BOM | Nunca | Siempre |
   | KSP y cualquier familia no listada | Nunca, hasta que un ADR la clasifique | Siempre |

3. **Versión vigente:** la versión de cada ADR es la **línea aprobada**;
   `gradle/libs.versions.toml` es la fuente de verdad de la versión exacta (ADR-002).
   Un ADR con "Navigation 3 1.2.2" admite 1.2.3 sin cambiar el ADR.
4. **Requieren ADR, como hasta ahora:** versiones menores y mayores, el BOM, versiones no
   estables, y todo cambio de AGP, Gradle o Kotlin que salga de la tabla de compatibilidad
   de JetBrains (ADR-006).

#### Detalles propuestos por el architect (sin debate específico; revisar al aceptar)
- **Quién lo inicia:** el usuario encarga al developer la subida del parche (o el
  architect la propone en una sesión). El developer no sube versiones por iniciativa
  propia.
- **Registro:** el commit indica la dependencia, las versiones de origen y destino y la
  referencia a este ADR (por ejemplo, "Parche: OkHttp 5.5.1 → 5.5.2 (ADR-016)"). No se
  actualiza ningún documento de arquitectura.
- **Reviewer:** comprueba que el cambio es un parche según la tabla y que las notas de
  versión solo incluyen correcciones.
- **Duda:** si las notas de versión de un parche incluyen cambios de comportamiento o de
  API, se trata como versión menor (requiere ADR) y se registra en
  `docs/open-questions.md`.

## Decision
Se adopta la **Option B, parches de corrección sin ADR, con condiciones**, según la
"Propuesta resultante del debate con el usuario", incluidos los detalles propuestos por
el architect.

Motivo:
- Proporcionado: solo se elimina el trámite donde no aporta control.
- Distingue por familia qué es realmente un parche (AndroidX frente a Kotlin).
- Fija la versión vigente sin editar ADRs aceptados.

Aprobado por el usuario el 2026-12-06.

## Consequences
- **Beneficios:**
  - Correcciones de errores y seguridad sin trámite.
  - Regla clara sobre qué versión es la vigente, sin editar ADRs aceptados.
- **Costes aceptados:**
  - Conocer la tabla de familias.
  - Un parche podría introducir un fallo; la red de seguridad es la compilación y los
    tests unitarios.
- **Sustituye a ADR-002 solo en la regla "Revisión periódica"** para los parches de la
  tabla. Al aceptar, cambia solo la línea de estado de ADR-002.
- **Resuelve** la pregunta abierta de 2026-12-05 sobre parches de versión.
- **Documentos que se actualizarán al aceptar:** `conventions.md` (sección "Build y
  versiones").
- **Sin tarea inmediata para el developer.**

## Sources
| Fuente | Dato verificado | Fecha de consulta |
|--------|-----------------|-------------------|
| https://developer.android.com/jetpack/androidx/versions | AndroidX: semantic versioning estricto (mayor, menor, corrección); compatibilidad de código fuente no exigida entre menores | 2026-12-06 |
| https://kotlinlang.org/docs/releases.html | Kotlin: versiones de lenguaje `2.x.0`, de herramientas `2.x.20` y de corrección `2.x.yz` | 2026-12-06 |
| https://developer.android.com/jetpack/androidx/releases/navigation3 | Cambios de API entre 1.0 y 1.2; `compileSdk` bajado en 1.2.1 | 2026-12-06 |
