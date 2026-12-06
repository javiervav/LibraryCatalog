# ADR-005: Cliente HTTP y parseo HTML
- Status: Accepted (tipo de :data sustituido por ADR-010)
- Date: 2026-12-05
- Depends on: ADR-001, ADR-002, ADR-003

## Context
ADR-001 fija como fuente de datos el HTML del OPAC (`opac-search.pl` y `opac-detail.pl`)
y deja como seguimiento este ADR: qué cliente HTTP y qué librería de parseo HTML se usan.
ADR-003 declara `:data` como módulo Kotlin/JVM **de forma provisional** y pide que este ADR
lo confirme: si las librerías elegidas exigen Android, `:data` pasaría a ser una librería
Android.

Restricciones:
- **Compatibilidad (ADR-002):** toda librería nueva debe ser estable y compatible con
  Kotlin 2.2.10, AGP 9.5.3, compileSdk 37 y minSdk 26. Según JetBrains, un compilador lee
  "mostly" los binarios de la versión siguiente de Kotlin, sin garantía, y no los de
  versiones posteriores.
- **Aislamiento (ADR-001, ADR-003):** el cliente HTTP y el parseo son `internal` en la
  fuente de datos remota. Una estructura HTML inesperada debe traducirse en un error de
  dominio reintentable, nunca en un crash.
- **Tests (CLAUDE.md, ADR-003):** solo tests unitarios. El parseo se prueba con HTML de
  ejemplo y ningún test hace peticiones reales al OPAC.
- **Necesidades del parseo** (`koha-opac.md`): selectores CSS (`div.searchresults`,
  `a.title`, `table#holdingst tr[typeof="Offer"]`, `span.item-status.available`…) y lectura
  de atributos (`span.Z3988[title]`, `link[property="availability"]`).
- **Necesidades de red:** dos endpoints GET con HTML en UTF-8, peticiones solo a petición
  del usuario y cancelables (ADR-004: una búsqueda nueva cancela la anterior). La política
  de User-Agent, timeouts e idioma se decide en ADR-007, pero el cliente debe permitir
  configurarla en un único punto.

Subdecisiones (se debaten en este orden):
1. Cliente HTTP.
2. Librería de parseo HTML.
3. Tipo del módulo `:data` (consecuencia de las dos anteriores).

## Options considered

### Subdecisión 1 - Cliente HTTP

#### Option 1A - OkHttp 5.5.1
- Hechos verificados:
  - 5.5.1 es la última estable en Maven Central (actualizada el 22-10-2026).
  - Compilada con Kotlin 2.2.21. Su POM depende de `kotlin-stdlib` 2.1.21: el proyecto la
    fija a propósito "lower version than KGP version to maximize compatibility".
  - Librería JVM: funciona en `:data` sin Android.
- Pros:
  - Compatible con Kotlin 2.2.10 sin depender de la compatibilidad hacia delante.
  - Estándar de facto en Android. Es el motor de Retrofit, Coil y el motor OkHttp de Ktor.
  - Interceptores para aplicar en un único punto la política de ADR-007 (User-Agent,
    idioma, timeouts).
  - Cancelación real de la petición (`Call.cancel()`).
- Contras:
  - Su API básica no es `suspend`. Hay que envolver `Call` con
    `suspendCancellableCoroutine` (unas diez líneas) o usar su módulo de corrutinas, cuyo
    estado no se ha verificado.
- Impacto: `:data` puede seguir siendo JVM puro.

#### Option 1B - Ktor Client 3.6.2 (motor OkHttp o CIO)
- Hechos verificados:
  - 3.6.2 es la última estable (25-11-2026).
  - Compilada con Kotlin **2.3.21** y kotlinx-coroutines 1.11.0.
  - Motores para JVM y Android: CIO, OkHttp y Android.
- Pros:
  - API `suspend` nativa y cancelación integrada con corrutinas.
  - Multiplataforma, aunque este proyecto no lo necesita.
- Contras:
  - Compilada con Kotlin 2.3. Con Kotlin 2.2.10 la compatibilidad es "mostly", sin
    garantía. No se ha verificado qué versión de `kotlin-stdlib` exige su POM. Si fuera
    2.3, arrastraría una stdlib más nueva que el compilador del proyecto (riesgo, no
    verificado).
  - Más dependencias: ktor-client-core, el motor, ktor-io y, con el motor OkHttp, también
    OkHttp.
  - Las próximas versiones seguirán subiendo de Kotlin. Cada actualización de Ktor podría
    exigir revisar ADR-002.
- Impacto: `:data` puede seguir siendo JVM puro, con el motor OkHttp o CIO.

#### Option 1C - Conexión integrada de jsoup (`Jsoup.connect`)
- Pros: sin dependencias adicionales, porque jsoup descarga y parsea en una sola llamada.
- Contras:
  - API bloqueante. Cancelar la corrutina no aborta la petición en curso.
  - Configuración de red limitada. La política de ADR-007 quedaría repartida en cada
    llamada.
  - Mezcla red y parseo en la misma pieza, cuando ADR-003 pide que la fuente remota se
    pueda sustituir por un *fake*.
- Impacto: solo tiene sentido si la subdecisión 2 elige jsoup.

#### Option 1D - `HttpURLConnection` del JDK (descartada)
Sin dependencias, pero bloqueante, verbosa y con peor control de timeouts y cancelación.
No aporta nada frente a OkHttp y no se debate.

Retrofit no se considera: está pensado para APIs REST con conversión de JSON. Con dos
GET que devuelven HTML solo añadiría una capa sobre OkHttp. No se ha verificado su versión.

### Subdecisión 2 - Librería de parseo HTML

#### Option 2A - jsoup 1.24.1
- Hechos verificados:
  - 1.24.1 es la última estable (03-11-2026). Las anteriores son 1.23.2 (26-08-2026) y
    1.23.1 (30-07-2026).
  - Java, sin dependencias en tiempo de ejecución. Funciona en JVM y Android.
  - Selectores CSS y acceso a atributos, que cubren todo lo que pide `koha-opac.md`.
  - Su página indica: "When used in Android projects, core library desugaring with the NIO
    specification must be enabled". Esto lleva a `desugar_jdk_libs_nio` en `:app`.
  - Las notas de 1.24.1 anuncian cambios de comportamiento: "Web mode will become the
    default in 1.25.1 and the only mode in 1.26.1".
- Pros:
  - La referencia en la JVM, con mantenimiento activo y publicaciones frecuentes.
  - Implementa el estándar WHATWG de parseo HTML5: tolera HTML mal formado, como el de una
    plantilla personalizada sobre Koha 18.11.
- Contras:
  - El requisito de desugaring NIO añade configuración en `:app`. **No se ha verificado** si
    es necesario con minSdk 26: `java.nio.file` existe en Android desde la API 26
    (conocimiento previo, no verificado en esta sesión), pero jsoup no hace excepciones.
  - Los cambios de modo anunciados para 1.25 y 1.26 obligarán a revisar el parseo al
    actualizar. Los tests con HTML de ejemplo detectarían las diferencias.
- Impacto: `:data` puede seguir siendo JVM puro.

#### Option 2B - Ksoup 0.2.6
Port a Kotlin Multiplatform de jsoup.
- Hechos verificados:
  - 0.2.6, del 19 de febrero; la página no muestra el año (se asume 2026).
  - Compilada con Kotlin **2.3.10**. Sigue a jsoup 1.22.1.
  - Un mantenedor principal y 570 estrellas. Licencia MIT.
- Pros: API casi idéntica a jsoup, en Kotlin y sin requisito de desugaring documentado.
- Contras:
  - Compilada con Kotlin 2.3: mismo riesgo de compatibilidad que Ktor.
  - Va por detrás de jsoup (1.22.1 frente a 1.24.1) y depende de un solo mantenedor.
  - Su ventaja, ser multiplataforma, no aporta nada a este proyecto.

#### Option 2C - Expresiones regulares o parseo manual (descartada)
Frágil ante cualquier cambio de espacios, atributos u orden en la plantilla, y difícil de
mantener. Contradice el objetivo de ADR-001 de contener la fragilidad. No se debate.

#### Si se elige jsoup: ¿se activa el desugaring NIO en `:app`?

##### Option D1 - No activarlo
- Pros:
  - Sin configuración ni dependencia adicional.
  - `java.nio.file` es nativo desde la API 26, que es nuestro minSdk.
  - La app no usa las APIs de fichero de jsoup.
- Contras: se aparta de la indicación literal de jsoup ("must be enabled"). Si alguna
  clase interna de jsoup usara una API posterior a la 26 (como `Path.of`, de la API 34),
  fallaría en ejecución en dispositivos antiguos. No se ha verificado que no lo haga.

##### Option D2 - Activarlo (`desugar_jdk_libs_nio`)
- Pros: sigue la indicación de jsoup al pie de la letra y cubre cualquier API de Java que
  jsoup use internamente.
- Contras:
  - Una dependencia más y configuración en `:app` (`isCoreLibraryDesugaringEnabled`).
  - Algo más de tamaño y de tiempo de compilación. No se ha medido.
  - La versión de `desugar_jdk_libs_nio` no se ha verificado; la issue #2270 cita la 2.1.4
    en 2025.

### Subdecisión 3 - Tipo del módulo `:data`
Se decidirá según las dos anteriores. Con OkHttp o Ktor y jsoup o Ksoup, todas las
combinaciones funcionan en JVM, así que `:data` puede seguir siendo JVM puro. El
desugaring de jsoup, si hace falta, se configura en `:app`, que es donde se empaqueta la
aplicación, y no cambia el tipo de `:data`.

### Estado del debate
Registro de lo acordado durante el debate. No es la decisión final hasta que el ADR pase
a Accepted.

- 2026-12-05: se abre el ADR. Recomendación del architect: OkHttp 5.5.1 (1A) y jsoup
  1.24.1 (2A), con `:data` como JVM puro.
- 2026-12-05, subdecisión 1: el usuario elige la **Option 1A, OkHttp 5.5.1**.
- 2026-12-05, subdecisión 2: en debate. Verificación adicional sobre el desugaring de jsoup:
  - `java.nio.file` (incluido `Path`) está disponible de forma nativa desde la API 26. Solo
    `Path.of(...)` es de la API 34.
  - En la issue #2270 de jsoup, el mantenedor da el desugaring NIO como solución para usar
    `Path` en Android con API inferior a 26.
  - La app solo parsea `String` recibidos de OkHttp. No usa las APIs de jsoup basadas en
    ficheros o `Path`.
- 2026-12-05, subdecisión 2: el usuario elige la **Option 2A, jsoup 1.24.1**.
- 2026-12-05, desugaring NIO: el architect se inclina primero por D1. El usuario pregunta
  si activarlo es malo. El architect detalla los costes (configuración en `:app`, tamaño
  y tiempo de compilación no medidos, una dependencia más) y corrige su inclinación hacia
  D2, por ser un coste pequeño y seguro frente a un riesgo incierto que solo aparecería en
  ejecución. El usuario elige la **Option D2**: activar el desugaring NIO en `:app` con
  `desugar_jdk_libs_nio` 2.1.5 (verificado: última versión, 14-02-2025, requiere
  AGP ≥ 8.0.0).
- 2026-12-05, subdecisión 3: el usuario confirma **`:data` como módulo Kotlin/JVM puro**.
- 2026-12-05: todas las subdecisiones están cerradas. Se redacta la propuesta consolidada.
- 2026-12-05: el usuario acepta el ADR, incluidos los detalles propuestos por el architect.

### Propuesta resultante del debate con el usuario (2026-12-05)

#### Librerías

| Librería | Versión | Módulo | Uso |
|----------|---------|--------|-----|
| `com.squareup.okhttp3:okhttp` | 5.5.1 | `:data` | Cliente HTTP |
| `org.jsoup:jsoup` | 1.24.1 | `:data` | Parseo HTML |
| `com.android.tools:desugar_jdk_libs_nio` | 2.1.5 | `:app` (`coreLibraryDesugaring`) | Desugaring NIO que exige jsoup en Android |

- `:data` es definitivamente un módulo Kotlin/JVM. Se cierra la condición provisional de
  ADR-003.
- `:app` activa `isCoreLibraryDesugaringEnabled = true` en `compileOptions`.

#### Detalles propuestos por el architect (sin debate específico; revisar al aceptar)

- **Un único `OkHttpClient` por aplicación**, compartido por todas las peticiones, como
  recomienda OkHttp para reutilizar conexiones (conocimiento previo, no verificado en esta
  sesión). Dónde se construye y cómo se inyecta lo decide el ADR de inyección de
  dependencias. Los ajustes de red (User-Agent, idioma, timeouts) se aplican en ese
  cliente, con interceptores, según ADR-007.
- **Integración con corrutinas:** una función `internal suspend fun Call.await(): Response`
  en `datasource/remote/`, basada en `suspendCancellableCoroutine` y `Call.enqueue`. Al
  cancelar la corrutina se llama a `Call.cancel()`. No se usa el módulo de corrutinas de
  OkHttp, cuyo estado no se ha verificado.
- **Parseo separado de la red:**
  - Los parsers son funciones `internal` y puras, de `String` (HTML) a modelos de
    `model/`. Por ejemplo, `parseSearchResults(html: String): SearchPageDto` y
    `parseBookDetail(html: String): BookDetailDto`. Los nombres exactos se fijan en
    `contracts.md`.
  - La implementación de la fuente remota solo descarga (OkHttp) y llama al parser.
  - El parseo se ejecuta fuera del hilo principal con un `CoroutineDispatcher` recibido por
    constructor, para poder sustituirlo en los tests.
- **Errores, según ADR-001** (los tipos concretos se definen en `contracts.md`):
  - `IOException` de OkHttp: error de red (sin conexión, timeout).
  - Respuesta HTTP que no es 2xx: error de la fuente.
  - Estructura HTML inesperada (faltan los elementos esperados o los datos no tienen el
    formato previsto): error de la fuente. Nunca una excepción no capturada.
  - `CancellationException` se relanza siempre, nunca se convierte en error.
- **Selectores:** se priorizan clases CSS, atributos `schema.org` y COinS antes que textos
  visibles, que dependen del idioma (`koha-opac.md`, sección 6).
- **Tests unitarios** (en `:data/src/test`, JVM):
  - Parsers: con copias de páginas reales guardadas en `src/test/resources`, como las de
    `quijote` y `biblionumber=1803751`, más casos de HTML incompleto o vacío.
  - Repositorio: con una fuente remota *fake* (ADR-003).
  - No se usa un servidor HTTP simulado: el envoltorio `await` es pequeño y su
    comportamiento lo garantiza OkHttp. Se podría revisar si la capa de red crece.

## Decision
Se adopta la "Propuesta resultante del debate con el usuario", incluidos los detalles
propuestos por el architect:

- **Cliente HTTP: OkHttp 5.5.1** en `:data`, con un envoltorio propio `Call.await()` para
  corrutinas.
- **Parseo HTML: jsoup 1.24.1** en `:data`. Los parsers son funciones puras de HTML a
  modelos internos, separadas de la red.
- **Desugaring NIO activado en `:app`** con `desugar_jdk_libs_nio` 2.1.5, como exige
  jsoup en Android.
- **`:data` es un módulo Kotlin/JVM puro.** Se cierra la condición provisional de
  ADR-003.

Motivo:
- OkHttp es la única opción de cliente con compatibilidad verificada con Kotlin 2.2.10.
- jsoup es la referencia en la JVM, Java puro y tolerante con HTML irregular.
- El desugaring es un coste pequeño y seguro frente a un riesgo que solo aparecería en
  ejecución.
- La red y el parseo, la parte frágil, se prueban en JVM sin Android.

Aprobado por el usuario el 2026-12-05.

## Consequences

- **Beneficios:**
  - Todas las librerías tienen la compatibilidad con Kotlin 2.2.10 verificada o son Java
    puro.
  - `:data` sigue siendo JVM puro: el parseo y el repositorio se prueban sin Android.
  - La red y el parseo quedan separados. Los parsers, que son la parte frágil, se prueban
    como funciones puras con HTML real.
- **Costes aceptados:**
  - Un envoltorio propio de OkHttp para corrutinas.
  - El desugaring NIO en `:app`: una dependencia más y algo de tamaño y tiempo de
    compilación, sin medir.
  - Al actualizar jsoup a 1.25 o 1.26 habrá que revisar el parseo, por el cambio de modo
    anunciado.
- **Riesgos y supuestos no verificados:**
  - Que el desugaring en `:app` cubra el código de jsoup, que llega como dependencia
    transitiva de un módulo JVM. Se espera que sí y lo confirmará la primera compilación.
  - Las copias de páginas del OPAC guardadas como datos de test proceden de un servicio
    de terceros. Se usan solo para tests de una app personal.
- **Documentos que se actualizarán al aceptar:**
  - `modules.md`: `:data` deja de ser provisional; dependencias de `:data` y `:app`.
  - `conventions.md`: reglas de red, parseo, errores y tests de este ADR.
  - `contracts.md` (pendiente): modelos de `model/` y errores de dominio.
- **Tarea para el developer**, tras la de ADR-003:
  - Añadir OkHttp y jsoup a `:data`, y el desugaring NIO a `:app`, con las versiones en
    `libs.versions.toml`.
  - Crear el envoltorio `Call.await()` con un test mínimo.
  - Los parsers y la fuente remota esperan a `contracts.md` y a ADR-007.
- **Pendiente para otros ADRs:**
  - Construcción e inyección del `OkHttpClient` (DI).
  - User-Agent, timeouts, idioma de la interfaz y límites de peticiones (ADR-007).

## Sources
| Fuente | Dato verificado | Fecha de consulta |
|--------|-----------------|-------------------|
| https://repo1.maven.org/maven2/com/squareup/okhttp3/okhttp/maven-metadata.xml | OkHttp: última versión 5.5.1, actualizada el 22-10-2026; versiones anteriores 5.5.0, 5.4.0, 5.3.2 | 2026-12-05 |
| https://repo1.maven.org/maven2/com/squareup/okhttp3/okhttp/5.5.1/okhttp-5.5.1.pom | OkHttp 5.5.1 depende de `kotlin-stdlib` 2.1.21 y `okio` 3.18.1 | 2026-12-05 |
| https://raw.githubusercontent.com/square/okhttp/parent-5.5.1/gradle/libs.versions.toml | OkHttp 5.5.1 compilada con Kotlin 2.2.21; `kotlinCoreLibrariesVersion = "2.1.21"` "to maximize compatibility" | 2026-12-05 |
| https://github.com/ktorio/ktor/releases | Ktor 3.6.2 (25-11-2026), 3.6.1 (29-10-2026), 3.6.0 (16-09-2026) | 2026-12-05 |
| https://raw.githubusercontent.com/ktorio/ktor/3.6.2/gradle/libs.versions.toml | Ktor 3.6.2 compilada con Kotlin 2.3.21 y coroutines 1.11.0 | 2026-12-05 |
| https://ktor.io/docs/client-engines.html | Motores para JVM y Android: CIO, OkHttp y Android; requisitos de versión de Android y Java por motor | 2026-12-05 |
| https://jsoup.org/download | jsoup 1.24.1 versión actual; Java 8+, sin dependencias; Android requiere "core library desugaring with the NIO specification" | 2026-12-05 |
| https://jsoup.org/news/ y https://github.com/jhy/jsoup/releases | jsoup 1.24.1 (03-11-2026), 1.23.2 (26-08-2026), 1.23.1 (30-07-2026); "Web mode will become the default in 1.25.1 and the only mode in 1.26.1" | 2026-12-05 |
| https://developer.android.com/studio/write/java11-nio-support-table | La especificación NIO de desugaring (`desugar_jdk_libs_nio` 2.0.1) incluye `java.nio` | 2026-12-05 |
| https://github.com/fleeksoft/ksoup/releases y README | Ksoup 0.2.6 (19 de febrero, año no visible), Kotlin 2.3.10, basada en jsoup 1.22.1; 570 estrellas; MIT; módulo de red opcional basado en Ktor 3 | 2026-12-05 |
| https://kotlinlang.org/docs/kotlin-evolution-principles.html (consultada el 2026-12-04 para ADR-004) | Compatibilidad binaria "mostly" con la siguiente versión de Kotlin, sin garantía | 2026-12-04 |
| https://developer.android.com/reference/java/nio/file/package-summary y https://developer.android.com/reference/java/nio/file/Path | `java.nio.file` y `Path` disponibles desde la API 26; `Path.of(...)` desde la API 34 | 2026-12-05 |
| https://github.com/jhy/jsoup/issues/2270 | `Path` requiere API 26; el mantenedor indica el desugaring NIO como solución por debajo de ella | 2026-12-05 |
| https://dl.google.com/android/maven2/com/android/tools/desugar_jdk_libs_nio/maven-metadata.xml | `desugar_jdk_libs_nio` 2.1.5, la última versión (metadatos actualizados el 25-02-2025) | 2026-12-05 |
| https://github.com/google/desugar_jdk_libs/blob/master/CHANGELOG.md | 2.1.5 del 14-02-2025; la rama 2.1.x "Requires AGP version 8.0.0 or later" | 2026-12-05 |
| https://developer.android.com/studio/write/java8-support#library-desugaring | Configuración: `isCoreLibraryDesugaringEnabled = true` y `coreLibraryDesugaring(...)` en el módulo de la app | 2026-12-05 |
| [koha-opac.md](../koha-opac.md) | Selectores y atributos que necesita el parseo | 2026-12-04 |
