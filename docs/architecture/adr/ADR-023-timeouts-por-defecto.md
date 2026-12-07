# ADR-023: Timeouts de red por defecto de OkHttp
- Status: Accepted
- Date: 2026-12-07
- Depends on: ADR-001, ADR-005, ADR-007

## Context
ADR-007 (Accepted, 2026-12-05), punto 3, fija `connectTimeout`, `readTimeout` y
`writeTimeout` de 10 s declarados explícitamente y un límite total `callTimeout` de 15 s.
El motivo fue garantizar que el error llega en un tiempo acotado aunque el servidor
responda a trozos muy despacio, porque los valores por defecto de OkHttp no tienen límite
total. Se eligió 15 s como término medio entre la atención del usuario y evitar errores
falsos (y reintentos) con un catálogo lento.

Desde entonces ha cambiado el contexto:
- El 2026-12-07 el usuario elimina el aviso de espera larga y el botón "Cancelar"
  (`docs/open-questions.md`): ya no hay nada en la UI ligado a ese límite.
- El usuario puede interrumpir cualquier espera saliendo de la ficha o lanzando otra
  búsqueda (ADR-004, ADR-015); la petición se cancela de verdad (ADR-005).
- El usuario fija como criterio la simplicidad: es una app personal y para amigos.

El `callTimeout` solo cubre ya el caso raro de un servidor que envía datos sin pararse
nunca durante mucho tiempo. El tiempo de respuesta del OPAC sigue sin medirse.

Hechos verificados (2026-12-07), código fuente de `OkHttpClient.Builder` en OkHttp 5.5.1
(versión del proyecto, ADR-005): `callTimeout = 0` ("imposes no timeout"),
`connectTimeout`, `readTimeout` y `writeTimeout` = 10 000 ms. Confirma el supuesto de
ADR-007, que los había verificado en 5.3.0.

## Options considered

### Option A - Mantener ADR-007
`callTimeout` 15 s y los tres de 10 s declarados.
- Pros: error garantizado en 15 s como máximo.
- Contras: configuración que ya no aporta nada visible al usuario.

### Option B - Valores por defecto de OkHttp sin declarar ningún timeout
- Pros: ninguna línea de configuración de timeouts; comportamiento igual al actual salvo
  en el caso raro de un servidor lento que nunca se para (sin conexión o sin datos: error
  a los 10 s, como ahora).
- Contras: en ese caso raro, la espera no tiene tope hasta que el usuario sale o busca
  otra cosa. Si una versión futura de OkHttp cambiara sus valores por defecto, la app los
  heredaría sin aviso (poco probable; las subidas de versión pasan por ADR-016).

### Option C - Valores por defecto declarados explícitamente, sin `callTimeout`
- Pros: valores visibles en el código; inmunes a cambios de OkHttp.
- Contras: tres líneas que no cambian el comportamiento.

### Estado del debate
- 2026-12-07: el usuario pregunta si los 15 s son de OkHttp o propios y considera
  innecesaria una constante propia en una app personal. El architect explica el motivo
  de ADR-007 y que, sin el aviso de espera larga, el límite solo cubre un caso raro.
  Presenta A, B y C y recomienda B. El usuario elige **B**.

## Decision
Se adopta la **Option B**: no se configura ningún timeout en el `OkHttpClient`; rigen
los valores por defecto de OkHttp (10 s para conectar, leer y escribir; sin límite
total).

Motivo:
- Sin el aviso de espera larga, el límite total solo cubre un caso raro, y el usuario
  puede interrumpir cualquier espera.
- Simplicidad en una app personal: menos configuración que mantener.

Aprobado por el usuario el 2026-12-07.

## Consequences
- **Sustituye:** el punto 3 (Timeouts) de ADR-007. Al aceptar, el estado de ADR-007 pasa a
  "Accepted (timeouts sustituidos por ADR-023)". El resto de ADR-007 sigue vigente.
- **Errores:** sin cambios en el modelo. Un timeout de conexión o de lectura sigue siendo
  `IOException` → `CatalogError.Network`, visible y reintentable (ADR-005, ADR-011).
- **Documentos que se actualizarán al aceptar:**
  - `conventions.md`: la regla de timeouts pasa a "no se configuran timeouts; rigen los
    de OkHttp".
  - `contracts.md`: casos límite ("sin conexión o timeout de 15 s" → "sin conexión o
    timeout de conexión o lectura").
  - `modules.md`: descripción del `OkHttpClient`.
  - `README.md`: índice.
- **Riesgo aceptado:** espera sin tope si el OPAC envía datos muy despacio sin pararse.
  Si ocurre en uso real, se revisará con un ADR nuevo.
- **Tarea para el developer:** ninguna sobre código existente (el `OkHttpClient` aún no
  está implementado); al crearlo, no declarar timeouts.

## Sources
| Fuente | Dato verificado | Fecha de consulta |
|--------|-----------------|-------------------|
| https://raw.githubusercontent.com/square/okhttp/parent-5.5.1/okhttp/src/commonJvmAndroid/kotlin/okhttp3/OkHttpClient.kt | En `OkHttpClient.Builder` 5.5.1: `callTimeout = 0` ("The default value is 0 which imposes no timeout"); `connectTimeout`, `readTimeout` y `writeTimeout` = 10 000 ms | 2026-12-07 |
