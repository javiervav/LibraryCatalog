# ADR-011: Modelo de errores entre capas
- Status: Accepted
- Date: 2026-12-05
- Depends on: ADR-001, ADR-003, ADR-004, ADR-005, ADR-007

## Context
`contracts.md` necesita fijar cómo llega un error desde `:data` hasta el ViewModel. La
decisión afecta a todas las firmas de repositorios y casos de uso, y se repetirá en cada
funcionalidad futura, así que se toma aparte.

Restricciones de ADRs aceptados:
- **ADR-001:** un HTML inesperado es un error de la fuente, visible y reintentable, nunca
  un fallo de la app.
- **ADR-005:** `IOException` es error de red (incluido el timeout de ADR-007); una
  respuesta no 2xx o un HTML inesperado es error de la fuente; `CancellationException` se
  relanza siempre.
- **ADR-004:** el ViewModel traduce el resultado de los casos de uso a `Mutation`; el
  reducer es puro y exhaustivo.
- **ADR-009:** `:domain` solo depende de la stdlib, `kotlinx-coroutines-core` y
  `javax.inject`.
- La spec distingue dos errores para el usuario: sin conexión y fallo del servicio.

Hechos verificados (2026-12-05):
- **Guía oficial de la capa de datos ("Expose errors"):** los repositorios "can either
  succeed or throw an exception"; con corrutinas se usa el mecanismo de errores de Kotlin
  (`try/catch`), y la capa de datos puede exponer excepciones propias (por ejemplo,
  `UserNotAuthenticatedException`). Como alternativa, menciona devolver un `Result<T>` que
  hace a la UI "aware of *known* errors".
- **Guía de buenas prácticas de corrutinas:** no consumir `CancellationException`;
  capturar tipos concretos (`IOException`) antes que `Exception` o `Throwable`.
- **Guía de la capa de dominio:** casos de uso con `operator fun invoke`, que se
  comunican con la UI "the same way repositories do".

## Options considered

### Option A - Excepciones de dominio
`:domain` define una jerarquía `sealed` de excepciones (por ejemplo,
`CatalogException.Network` y `CatalogException.Source`). El repositorio traduce las
excepciones de OkHttp y del parseo a ellas y las lanza. El ViewModel las captura con
`try/catch`.
- Pros:
  - Es la recomendación principal de Google.
  - Firmas limpias: `suspend fun search(...): SearchPage`.
- Contras:
  - El error no aparece en la firma: si un ViewModel olvida el `try/catch`, la app se
    cierra (contra ADR-001), y el compilador no avisa.
  - Hay que recordar en cada `catch` no capturar `CancellationException`.

### Option B - `kotlin.Result<T>`
- Pros: estándar de la librería de Kotlin, sin tipos propios.
- Contras:
  - El error es un `Throwable` sin tipo: el `when` sobre los errores no es exhaustivo.
  - `runCatching` captura también `CancellationException`, un fallo habitual con
    corrutinas.

### Option C - Resultado tipado propio
`:domain` define un tipo resultado `sealed` con éxito o un error de dominio `sealed`:

```kotlin
sealed interface Outcome<out T> {
    data class Success<T>(val value: T) : Outcome<T>
    data class Failure(val error: CatalogError) : Outcome<Nothing>
}

sealed interface CatalogError {
    data object Network : CatalogError
    data object Source : CatalogError
}
```

- Pros:
  - El error forma parte de la firma: el compilador obliga a tratarlo, y el `when` es
    exhaustivo (encaja con el reducer de ADR-004).
  - Las excepciones se convierten en un único punto (`:data`), donde se relanza
    `CancellationException`.
  - Google lo menciona como alternativa válida.
- Contras:
  - Un tipo propio que envuelve cada resultado.
  - No es la opción principal de la guía de Google.

### Estado del debate
- 2026-12-05: el architect abre el ADR antes de redactar `contracts.md` y recomienda C:
  aunque A es la opción principal de Google, con el objetivo de escalar sin refactors
  pesa más que el compilador impida olvidar un error. A sería válida si el reviewer vigila
  los `try/catch`.
- 2026-12-05: a petición del usuario, el architect muestra un ejemplo de C en las cuatro
  capas (tipo en `:domain`, conversión de excepciones en el repositorio, caso de uso que
  reenvía y `when` exhaustivo en el ViewModel) y lo compara con A.
- 2026-12-05: nombre. `Result` es el nombre más habitual (`kotlin.Result`, la librería
  kotlin-result, la guía de Google), pero choca con `kotlin.Result`, que se importa
  automáticamente en todos los ficheros; ADR-004 ya descartó `Result` por ese choque.
  `Outcome` es menos habitual pero sin choque; un nombre por dominio (`CatalogResult`) no
  sirve como base reutilizable. El usuario elige **C con el nombre `Outcome`**.
- 2026-12-05: genericidad del error. Opciones: A) `Outcome<T>` atado a `CatalogError`
  (cambiar `Outcome` al llegar otro dominio); B) `Outcome<T, E>` con un error `sealed`
  por dominio; C) `Outcome<T>` con un error base común (pierde el `when` exhaustivo). El
  architect recomienda B.
- 2026-12-05: el usuario observa que casi todos los errores serán `Network` y `Source` y
  pregunta por una sola clase. El architect propone `Outcome<T, E>` con un único
  `DataError` compartido. El usuario reitera su prioridad: **estructura lo más escalable
  posible, para este y para futuros proyectos**.
- 2026-12-05: el usuario señala que añadir un caso a un `DataError` compartido rompería
  todos los `when`. El architect lo confirma: errores nuevos son probables (`NotFound`
  para una ficha eliminada, `Blocked` ante un bloqueo del operador con HTTP 403/429,
  sesión caducada o errores de base de datos en proyectos futuros), y con un error
  compartido un caso que solo importa a una pantalla obliga a cambiar todas. El architect
  retira la propuesta de `DataError` y vuelve a recomendar B. El usuario elige **B: un
  error `sealed` por dominio** (hoy `CatalogError`), aceptando repetir `Network` y
  `Source` en cada dominio.

## Decision
Se adopta la **Option C, resultado tipado propio**, con el nombre **`Outcome`** y
**genérico también en el error** (`Outcome<T, E>`), con **un error `sealed` por dominio**.
Hoy existe un dominio, el catálogo, con `CatalogError` (`Network`, `Source`). Las
excepciones se convierten en `Outcome` solo en los repositorios de `:data`.

Motivo:
- El compilador obliga a tratar cada error y el `when` es exhaustivo, lo que encaja con el
  reducer de ADR-004 y con la regla de ADR-001 de no cerrar la app ante un fallo.
- Escalable para este y futuros proyectos (prioridad del usuario): `Outcome` no cambia
  nunca, y un error nuevo solo afecta a las pantallas de su dominio.
- `Outcome` evita el choque con `kotlin.Result`, como ya se hizo en ADR-004.
- Google contempla un tipo resultado como alternativa a las excepciones.

Aprobado por el usuario el 2026-12-05.

## Consequences
- **Tipos en `:domain`** (especificación; firmas finales en `contracts.md`):

  ```kotlin
  sealed interface Outcome<out T, out E> {
      data class Success<out T>(val value: T) : Outcome<T, Nothing>
      data class Failure<out E>(val error: E) : Outcome<Nothing, E>
  }

  sealed interface CatalogError {
      data object Network : CatalogError   // no connection, timeout (IOException)
      data object Source : CatalogError    // HTTP not 2xx, unexpected HTML
  }
  ```

- **Reglas:**
  - Los repositorios y los casos de uso devuelven `Outcome<T, <Dominio>Error>` en toda
    operación que pueda fallar. No lanzan excepciones esperadas.
  - Cada dominio define su error como `sealed interface <Dominio>Error` con
    `data object` o `data class`; nunca un `Throwable`. `Outcome` no conoce errores
    concretos.
  - Las excepciones se convierten en `Outcome` en un único punto: el repositorio de
    `:data`, con una función auxiliar `internal`. `CancellationException` se relanza
    siempre. Se capturan tipos concretos (`IOException` y una excepción `internal` de
    `:data` para HTTP no 2xx y HTML inesperado), nunca `Exception` ni `Throwable`.
  - Las fuentes de datos (`internal`) sí lanzan excepciones; no salen de `:data`.
  - No se usan `kotlin.Result` ni `runCatching` en `:domain` ni en `:data`.
  - El ViewModel trata `Outcome` con un `when` exhaustivo y convierte el error en una
    `Mutation` (ADR-004). Sin ramas `else` sobre errores.
- **Beneficios:** el compilador obliga a tratar cada error; un error nuevo solo afecta a
  las pantallas de su dominio, y el compilador las señala.
- **Costes aceptados:** un tipo envoltorio propio; firmas más largas; `Network` y
  `Source` se repiten en cada dominio.
- **Fuera de este ADR:** funciones auxiliares sobre `Outcome` (`map`, `fold`…) se añadirán
  cuando haya una necesidad real; compartir `Outcome` entre proyectos (librería o módulo
  común) sería un ADR de estructura aparte.
- **Documentos que se actualizarán al aceptar:** `contracts.md` (se crea) y
  `conventions.md` (reglas de errores).

## Sources
| Fuente | Dato verificado | Fecha de consulta |
|--------|-----------------|-------------------|
| https://developer.android.com/topic/architecture/data-layer | "Expose errors": excepciones con `try/catch`, excepciones propias; `Result<T>` como alternativa; convenciones de nombres; funciones `suspend` para operaciones puntuales | 2026-12-05 |
| https://developer.android.com/topic/architecture/domain-layer | Nombres `<Verbo><Qué>UseCase`; `operator fun invoke`; casos de uso main-safe que se comunican como los repositorios | 2026-12-05 |
| https://www.Github.com/michaelbull/kotlin-result y https://discuss.kotlinlang.org/t/state-of-kotlin-result-vs-kotlin-result/21103/4 | `Result<V, E>` con errores de cualquier tipo; `kotlin.Result` exige `Throwable` | 2026-12-05 |
| https://developer.android.com/kotlin/coroutines/coroutines-best-practices | No consumir `CancellationException`; capturar tipos concretos | 2026-12-05 |
