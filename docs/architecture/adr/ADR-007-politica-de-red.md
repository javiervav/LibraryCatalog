# ADR-007: Política de red con el OPAC
- Status: Accepted (timeouts sustituidos por ADR-023; punto 5 sustituido en parte por ADR-061: consulta diaria del RSS al abrir la app; "una acción equivale a una petición" sustituido en parte por ADR-079: páginas seguidas con "Solo disponibles")
- Date: 2026-12-05
- Depends on: ADR-001, ADR-004, ADR-005, ADR-008

## Context
ADR-001 decidió usar el HTML del OPAC (`opac-search.pl` y `opac-detail.pl`) solo a petición
del usuario, aceptando el riesgo del `Disallow` de `opac-search.pl`, y dejó para un ADR
aparte la política de peticiones: User-Agent, ausencia de tráfico en segundo plano,
debounce, timeouts e idioma de la interfaz. ADR-005 y ADR-008 fijan que esa política se
aplica en un único `OkHttpClient`, creado con `@Provides @Singleton` en el `@Module` de
`:data`, mediante interceptores.

Ya decidido en otros ADRs (no se reabre aquí):
- Peticiones solo como respuesta a una acción del usuario: nunca en segundo plano,
  precargadas ni masivas (ADR-001).
- Una operación que sustituye a otra cancela la anterior; `LoadNextPage` se ignora si hay
  una carga en curso o no quedan páginas (ADR-004).
- Cancelación real de la `Call` al cancelar la corrutina (ADR-005).

Hechos verificados (2026-12-05):
- **Idioma del OPAC (código de Koha 18.11, `C4::Languages::getlanguage`):** Koha elige el
  idioma en este orden: 1) parámetro de URL `language`, si está entre los idiomas
  habilitados; 2) cookie `KohaOpacLanguage`; 3) cabecera `Accept-Language`; 4) el primer
  idioma habilitado. El servidor anuncia Galego (por defecto), `es-ES` y `en`
  (`opac-changelanguage.pl?language=…`).
- **Prueba puntual (una petición a `opac-detail.pl`, ruta no vetada):**
  `opac-detail.pl?biblionumber=1803751&language=es-ES` devuelve la interfaz en castellano
  ("Disponible", "Prestado", "Fecha de vencimiento", "Existencias", "Editor:"). Los datos
  del catálogo (resumen, nombres de localización como "Sala xeral") siguen en gallego,
  porque son contenido, no interfaz.
- **No verificado:** que la cabecera `Accept-Language` funcione en este servidor (la
  herramienta de consulta no permite enviar cabeceras), y que la plantilla de Xercode no
  altere el orden de Koha.
- **Valores por defecto de OkHttp** (código fuente de `OkHttpClient.Builder`, etiqueta
  `parent-5.3.0`; se asume igual en 5.5.1): `callTimeout` 0 (sin límite),
  `connectTimeout`, `readTimeout` y `writeTimeout` 10 s, `retryOnConnectionFailure` true,
  `followRedirects` true, `cookieJar` `NO_COOKIES` y sin caché.

## Options considered
Puntos a decidir, uno a uno:

### Punto 1 - Idioma de la interfaz del OPAC
- **Idioma:** castellano (`es-ES`), coherente con la interfaz de la app (spec), o gallego,
  el idioma por defecto del servidor.
- **Mecanismo:**
  - A. Parámetro `language` en cada URL. Verificado en este servidor; sin estado.
  - B. Cabecera `Accept-Language`. Sin estado y limpio, pero no verificado aquí, y tiene
    menos prioridad que la cookie.
  - C. Cookie `KohaOpacLanguage`. Exige un `CookieJar`, con estado.

### Punto 2 - User-Agent
A) propio que identifique la app; B) el de OkHttp por defecto; C) imitar a un navegador.
Subpunto: contacto (sin contacto, URL o correo).

### Punto 3 - Timeouts
A) valores por defecto de OkHttp (sin límite total); B) por defecto + límite total; C)
límites más amplios.

### Punto 4 - Reintentos
A) sin reintentos propios, con la recuperación de conexión de OkHttp; B) reintentos
automáticos de la app; C) desactivar también la recuperación de OkHttp.

### Punto 5 - Ritmo y límites de peticiones
A) búsqueda solo al enviarla; B) A + intervalo mínimo entre peticiones; C) búsqueda
mientras se escribe con debounce.

### Punto 6 - Cookies y caché HTTP
A) sin cookies ni caché; B) cookies en memoria; C) caché HTTP en disco.

(Pros y contras de cada opción, en el Estado del debate.)

### Estado del debate
- 2026-12-05: el architect investiga el mecanismo de idioma de Koha (código fuente de
  18.11) y lo verifica con una única petición a `opac-detail.pl`.
- 2026-12-05: punto 1. El architect recomienda castellano con el parámetro `language`
  (opción A). El usuario plantea poner la app entera en gallego por coherencia con el
  contenido. El architect advierte que es un cambio de producto (la spec fija la interfaz
  en castellano; la spec es del usuario y afecta al designer) y que el contenido del
  catálogo será mixto de todos modos (depende de cada registro; no verificado con más
  fichas). El usuario decide **mantener el castellano**; si al usar la app ve
  incoherencias, se revisará (sería un cambio de spec y un ADR nuevo).
- 2026-12-05: punto 1, mecanismo. El usuario elige **A: parámetro `language=es-ES` en cada
  petición**, añadido por un interceptor del `OkHttpClient`.
- 2026-12-05: punto 2. Opciones: A) User-Agent propio que identifique la app (nombre,
  versión, Android); B) el de OkHttp por defecto; C) imitar a un navegador (desaconsejado:
  disfraza la app ante un servidor que veta la búsqueda a clientes automáticos). El
  usuario elige **A**. Pendiente: si se añade un contacto.
- 2026-12-05: punto 2, contacto. Opciones: A) sin contacto; B) con una URL (no hay ninguna
  pública hoy); C) con un correo (quedaría en los registros del servidor). El usuario
  elige **A, sin contacto**. Si la app pasa a un grupo más amplio, se valorará con un ADR.
- 2026-12-05: punto 3. Opciones: A) valores por defecto de OkHttp (sin límite total);
  B) por defecto + límite total de 30 s; C) límites más amplios. El architect recomienda B.
  El usuario considera 30 s excesivo para un usuario mirando "Cargando…". El architect
  coincide con el límite de atención de unos 10 s (Nielsen Norman Group), pero matiza que
  el timeout marca cuándo la app declara el error, no cuánto espera el usuario (puede
  salir o lanzar otra búsqueda, que cancela la anterior, ADR-004); un timeout demasiado
  corto da errores falsos con un catálogo lento y provoca reintentos, es decir, más
  peticiones (contra la prudencia de ADR-001). Propone 15 s totales, manteniendo 10 s de
  conexión y de lectura. El usuario acepta **`callTimeout` 15 s, `connectTimeout` y
  `readTimeout` 10 s** (`writeTimeout` 10 s por defecto). Qué ve el usuario durante la
  espera se pasa al designer (`docs/open-questions.md`). Tiempo de respuesta del OPAC no
  medido.
- 2026-12-05: punto 4. Verificado en el código de OkHttp: `retryOnConnectionFailure`
  (activado por defecto) recupera en silencio IP inalcanzables, conexiones reutilizadas
  caducadas y proxies inalcanzables; `callTimeout` incluye redirecciones y reintentos.
  Opciones: A) sin reintentos propios de la app, manteniendo la recuperación de OkHttp;
  B) reintentos automáticos de la app; C) desactivar también la de OkHttp. El usuario
  elige **A**: si falla, el usuario ve el error y decide si reintenta.
- 2026-12-05: punto 5. Opciones: A) búsqueda solo al enviarla explícitamente, sin enviar
  textos vacíos o solo con espacios, sin más frenos; B) A + intervalo mínimo entre
  peticiones en `:data`; C) búsqueda mientras se escribe con debounce (desaconsejada: varias
  peticiones por búsqueda a la ruta vetada). El usuario elige **A**. Restricción para el
  designer: la pantalla de búsqueda tiene una forma explícita de enviar. B se podrá
  añadir con un ADR si la app se abre a más usuarios.
- 2026-12-05: punto 6. Opciones: A) sin cookies y sin caché (valores por defecto de
  OkHttp); B) cookies en memoria (sin indicios de que el OPAC exija sesión: la paginación va
  por `offset`); C) caché HTTP en disco (excluida por la spec en la v1). El usuario elige
  **A**.
- 2026-12-05: el architect añade tres detalles sin debate específico (formato del
  User-Agent, comprobación de búsqueda vacía antes de `:data`, tests de los interceptores
  con una cadena de OkHttp simulada) y los señala al usuario. El usuario acepta el ADR
  con ellos.

## Decision
Se adopta esta política de red, aplicada en el `OkHttpClient` único de `:data`:

| Punto | Decisión |
|-------|----------|
| 1. Idioma | Castellano: `language=es-ES` en cada petición, añadido por un interceptor |
| 2. User-Agent | Propio que identifica la app, `LibraryCatalog/{versionName} (Android {versión})`, sin contacto |
| 3. Timeouts | `connectTimeout`, `readTimeout` y `writeTimeout` 10 s; `callTimeout` 15 s |
| 4. Reintentos | Ninguno propio de la app; se mantiene `retryOnConnectionFailure` de OkHttp. El usuario decide si reintenta |
| 5. Ritmo | Búsqueda solo al enviarla explícitamente; nunca vacía o solo con espacios (comprobado antes de llegar a `:data`) |
| 6. Cookies y caché | Ninguna (`CookieJar.NO_COOKIES`, sin `Cache`) |

Los interceptores se prueban con tests unitarios sobre una cadena de OkHttp simulada, sin
servidor ni peticiones reales.

Motivo:
- Una acción del usuario equivale a una petición útil, lo más prudente con un servidor
  cuyo robots.txt veta la búsqueda (ADR-001).
- La app se identifica de forma honesta y su comportamiento es predecible.
- Idioma fijo y verificado para que los textos de la interfaz del OPAC no cambien sin
  aviso.
- Los errores llegan en un tiempo razonable (15 s) sin provocar errores falsos con un
  catálogo lento.

Aprobado por el usuario el 2026-12-05.

## Consequences
- **Configuración del `OkHttpClient` único** (`@Module` de `:data`, ADR-008):

  | Ajuste | Valor |
  |--------|-------|
  | Idioma | Interceptor que añade `language=es-ES` a la URL de cada petición |
  | User-Agent | Interceptor que fija `LibraryCatalog/{versionName} (Android {versión})`, sin contacto. El formato exacto lo fija el developer respetando ese contenido |
  | `connectTimeout` / `readTimeout` / `writeTimeout` | 10 s (valores por defecto, declarados explícitamente) |
  | `callTimeout` | 15 s |
  | `retryOnConnectionFailure` | `true` (por defecto) |
  | Reintentos propios de la app | Ninguno |
  | `cookieJar` | `CookieJar.NO_COOKIES` (por defecto) |
  | Caché HTTP | Ninguna (por defecto) |

- **Reglas de peticiones:**
  - La búsqueda solo se lanza cuando el usuario la envía explícitamente. Nunca mientras
    escribe.
  - No se envía una búsqueda vacía o solo con espacios; esa comprobación vive en el
    ViewModel o el caso de uso, antes de llamar a `:data` (detalle en `contracts.md`).
  - Se mantiene lo ya decidido: nada en segundo plano ni precargado (ADR-001); una carga
    de página cada vez y cancelación de la operación sustituida (ADR-004).
- **Errores:** un timeout es una `IOException` y se trata como error de red, visible y
  reintentable (ADR-005).
- **Para el designer:**
  - La pantalla de búsqueda necesita una forma explícita de enviar.
  - Qué ve el usuario durante la espera (pregunta abierta en `docs/open-questions.md`).
- **Riesgos y supuestos:**
  - Que `language=es-ES` funcione en `opac-search.pl` se deduce del código de Koha; solo
    se ha probado en `opac-detail.pl`.
  - Tiempo de respuesta del OPAC no medido: si hay búsquedas de más de 10-15 s, se
    revisará con un ADR nuevo.
  - Valores por defecto de OkHttp verificados en 5.3.0; se asumen iguales en 5.5.1.
  - Si el OPAC exigiera sesión para buscar o paginar, el developer lo registra en
    `docs/open-questions.md`.
- **Revisión futura:** idioma (si el usuario ve incoherencias al usar la app), contacto en
  el User-Agent e intervalo mínimo entre peticiones (si la app se abre a más usuarios).
- **Documentos que se actualizarán al aceptar:** `conventions.md` (reglas de red) y
  `modules.md` (configuración del cliente).
- **Tarea para el developer**, junto con la de ADR-005 y ADR-008: configurar el
  `OkHttpClient` según la tabla, con los interceptores probados en tests unitarios (sin
  peticiones reales al OPAC).

## Sources
| Fuente | Dato verificado | Fecha de consulta |
|--------|-----------------|-------------------|
| https://git.koha-community.org/Koha-community/Koha/raw/branch/18.11.x/C4/Languages.pm | Orden de selección del idioma: parámetro `language`, cookie `KohaOpacLanguage`, `Accept-Language`, primer idioma habilitado | 2026-12-05 |
| https://catalogo-rbgalicia.xunta.gal/ | Enlaces `opac-changelanguage.pl?language=es-ES` y `?language=en`; Galego por defecto | 2026-12-05 |
| https://catalogo-rbgalicia.xunta.gal/cgi-bin/koha/opac-detail.pl?biblionumber=1803751&language=es-ES | Interfaz en castellano con el parámetro `language`; contenido del catálogo en gallego | 2026-12-05 |
| https://wiki.koha-community.org/wiki/Use_of_Cookies | Cookie `KohaOpacLanguage` (3 años) | 2026-12-05 |
| https://raw.githubusercontent.com/square/okhttp/parent-5.3.0/okhttp/src/commonJvmAndroid/kotlin/okhttp3/OkHttpClient.kt | Valores por defecto de `OkHttpClient.Builder` (5.3.0; se asume igual en 5.5.1) | 2026-12-05 |
| https://raw.githubusercontent.com/square/okhttp/parent-5.3.0/okhttp/src/commonJvmAndroid/kotlin/okhttp3/OkHttpClient.kt (KDoc) | `callTimeout` abarca toda la llamada, redirecciones y reintentos incluidos; qué recupera `retryOnConnectionFailure` | 2026-12-05 |
| https://www.nngroup.com/articles/response-times-3-important-limits/ | Límite de atención de unos 10 s; más allá, indicar progreso y permitir interrumpir | 2026-12-05 |
| docs/architecture/koha-opac.md | Estructura del OPAC, robots.txt, paginación | 2026-12-04 |
