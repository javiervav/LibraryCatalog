# ADR-033: Favoritos: qué se guarda y cuándo se consulta el OPAC
- Status: Accepted (comprobación por elemento y subpunto 3a sustituidos en parte por ADR-040; "qué se guarda al añadir" ampliado por ADR-054 con la clave de portada; "quitar desde la pestaña Favoritos" sustituido por ADR-058)
- Date: 2026-12-09
- Depends on: ADR-001, ADR-003, ADR-005, ADR-007, ADR-011, ADR-030

## Context
El usuario quiere una sección de favoritos (2026-12-09). Requisitos de partida:
1. La pantalla principal alterna entre Búsqueda y Favoritos (patrón: designer).
2. Un icono marca o desmarca un libro como favorito.
3. Cada favorito muestra los mismos datos que un resultado (título, autores, año,
   disponibilidad), el icono para quitarlo y la **signatura** para localizar el ejemplar.

La spec excluye hoy favoritos, caché y uso sin conexión (`docs/product/spec.md`, línea 21).
El usuario la está actualizando.

Hechos verificados en el repositorio (2026-12-09):
- `BookSummaryModel` (lista) tiene `id`, `title`, `authors`, `year` e `isAvailable`. **No
  tiene signatura**: ni `search-quijote.html` ni `search-keyword-frank-miller.html`
  contienen `call_no` (`koha-opac.md`, sección 4).
- La signatura y la sala solo están en la ficha, por ejemplar
  (`BookCopyModel.callNumber`, `location`).
- `detail-1803751.html` tiene 13 ejemplares, **uno por biblioteca**. En la González Garcés
  hay uno ("N RUSH qui", "Sala préstamo"). La app ya filtra los de esa biblioteca
  (`contracts.md`, sección 4). Que la González Garcés tenga varios ejemplares de un libro
  con signaturas distintas es posible, pero no se ha observado. Entre bibliotecas la
  signatura sí varía ("N RUS qui", "82-3 RUS qui", "821.1 RUS/qui").
- Un registro inexistente hace que `opac-detail.pl` redirija a
  `/cgi-bin/koha/errors/404.pl` (código de Koha 18.11, `koha-opac.md`, sección 5). Hoy el
  cliente no sigue redirecciones y la trata como `CatalogError.Source` (ADR-030).

Restricciones de ADRs aceptados:
- **ADR-001 y ADR-007:** peticiones solo a petición del usuario; nunca en segundo plano,
  precargadas ni masivas; una acción del usuario equivale a una petición útil.
  `opac-detail.pl` no está vetado en `robots.txt`.
- **ADR-003:** la combinación de fuentes (local y remota) vive en `:data`, no en los
  casos de uso.

La signatura casi nunca cambia; la disponibilidad cambia a diario. Por eso se tratan por
separado: la signatura se puede guardar y la disponibilidad hay que consultarla.

## Options considered

### Option A - Marcar desde la lista y pedir la ficha en segundo plano para guardar la signatura
- Pros: se puede marcar desde la lista; la signatura queda guardada.
- Contras: contradice "nunca en segundo plano" (ADR-001); la disponibilidad guardada
  envejece.
- Impacto: exigiría sustituir en parte ADR-001.

### Option B - Guardar solo los datos de la lista y pedir las N fichas al abrir Favoritos
- Pros: disponibilidad al día al abrir la pestaña.
- Contras: N peticiones por una sola acción (choca con "masivas" y con "una acción, una
  petición", ADR-007); sin red no hay signatura, justo en la biblioteca.
- Impacto: exigiría sustituir en parte ADR-001 y ADR-007.

### Option C - Copia guardada al marcar desde la ficha y actualización automática al entrar en Favoritos
- Pros: signatura disponible sin red; disponibilidad al día.
- Contras: sigue haciendo N peticiones por acción (descartada por el usuario por el
  volumen con muchos favoritos).

### Option D - Copia guardada al marcar desde la ficha y comprobación por elemento (propuesta del usuario)
- Solo se añade a favoritos **desde la ficha** cargada. En ese momento la app ya tiene
  todos los datos, signaturas incluidas, así que se guardan **sin petición extra**.
- La pestaña Favoritos **no hace peticiones**: muestra la copia guardada, con cada
  elemento en "no comprobado" (versión inicial: con la fecha de la última comprobación;
  cambiado por el subpunto 2).
- Cada elemento tiene una acción **"Comprobar disponibilidad"** (texto e icono: designer)
  que pide **esa** ficha (`opac-detail.pl`, 1 petición), muestra si está disponible y
  actualiza las signaturas y salas guardadas.
- Pros: una acción del usuario equivale a una petición, sin peticiones automáticas, así
  que cumple ADR-001 y ADR-007 sin sustituirlos; la signatura se ve sin red; no hace
  falta pedir nada en segundo plano.
- Contras: no se puede añadir desde la lista (un toque más: abrir la ficha); la
  disponibilidad solo se ve tras comprobar cada elemento; cada elemento necesita su
  propio estado (comprobando, error).
- Impacto: cambia el requisito 2 del usuario (spec y diseño); no sustituye ningún ADR.

### Estado del debate
- 2026-12-09: el architect presenta A, B, una copia guardada sin ninguna consulta
  posterior (cero peticiones, disponibilidad siempre antigua) y C, y recomienda C. El
  usuario pregunta si se simplifica permitiendo añadir solo desde la ficha. El architect
  confirma que elimina las peticiones en segundo plano y los favoritos sin signatura, y
  plantea dos opciones para la disponibilidad: 1, solo la copia guardada; 2, actualizar
  al entrar (Option C).
- 2026-12-09: palabras del usuario: "Solo desde la ficha. Descarto la opción 2, porque si
  hay muchos favoritos, son muchas llamadas. Quiero proponer un icono o mensaje de
  "Comprobar disponibilidad" para cada elemento, y que ahí sí haga la llamada." Queda
  **Option D**.
- 2026-12-09, subpunto 1: palabras del usuario: "Un nuevo error que lo distinga." Queda
  **1a**.
- 2026-12-09, subpunto 2 (disponibilidad mostrada): palabras del usuario: "No hace falta
  la fecha de la última comprobación. Quiero que, al hacer click para comprobar su
  disponibilidad, ponga disponible (verde) o no, y que quede así hasta recargar la lista,
  que se pondrán todos en el estado inicial de no comprobado". Consecuencia: la
  disponibilidad **no se guarda ni se muestra desde la copia**; es estado de la pantalla.
  Sin fecha de comprobación ni fuente de tiempo.
- 2026-12-09, subpunto 3: palabras del usuario: "3a, sin gesto de recargar". Queda
  **3a**, sin 3c.

### Subpunto 1 - Libro que ya no está en el catálogo
Al comprobar un favorito, `opac-detail.pl` puede redirigir a `errors/404.pl`.
- **1a. Error nuevo `CatalogError.NotFound`** (recomendado). La fuente remota reconoce
  el 3xx hacia `/cgi-bin/koha/errors/404.pl` y lanza una excepción propia; el
  repositorio la convierte en `NotFound`. El favorito **no se borra solo**: se marca
  "ya no está en el catálogo" y el usuario lo quita. La ficha también lo mostraría así.
  - Pros: el usuario sabe que debe quitarlo, en lugar de reintentar sin fin.
  - Contras: cambia un contrato público (`CatalogError`, `contracts.md`); un caso más en
    la ficha y en `ficha.md` (designer). `opac-blocked.pl` (registro suprimido) seguiría
    siendo `Source` salvo que se añada también.
- **1b. Sin distinguir.** Sigue siendo `CatalogError.Source` ("no se pudo comprobar",
  reintentable).
  - Pros: sin cambio de contratos.
  - Contras: un favorito borrado del catálogo falla siempre sin explicar por qué.

Elegida **1a** (ver Estado del debate).

### Subpunto 3 - Qué es "recargar la lista" (elegida 3a, sin 3c)
El resultado de cada comprobación vive en el estado de la pantalla de Favoritos (su
ViewModel), no en la base de datos. Hay que fijar cuándo vuelven todos a "no comprobado":
- **3a. Solo al crear de nuevo la pantalla** (recomendado): el resultado se mantiene al
  rotar, al ir a Búsqueda y volver, y al abrir una ficha y volver; se pierde al cerrar la
  app o si Android cierra el proceso (ADR-025). Sin código propio: es la vida del
  ViewModel de la pestaña.
- **3b. Cada vez que se entra en la pestaña**: cambiar a Búsqueda y volver lo reinicia.
  Exige un evento de "pestaña visible" y descarta resultados que el usuario acaba de ver.
- **3c. Además, un gesto o botón "recargar"** (deslizar para refrescar) que reinicia
  todos a "no comprobado" sin hacer peticiones. Combinable con 3a o 3b.

## Decision
Se adopta la **Option D**, con **1a** (error `NotFound`), sin
fecha de comprobación (subpunto 2) y **3a** sin gesto de recargar (subpunto 3): los
resultados de las comprobaciones viven mientras vive la pantalla de Favoritos (rotación,
cambio de pestaña y vuelta desde una ficha incluidos) y vuelven todos a "no comprobado"
al cerrar la app o si Android cierra el proceso. No hay gesto ni botón de recargar.

Motivo: cada acción del usuario hace una sola petición y ninguna es automática, así que
se cumplen ADR-001 y ADR-007 sin sustituirlos; la signatura, que casi no cambia, se ve
sin red; la disponibilidad, que cambia a diario, solo se muestra recién consultada.

Spec actualizada por el usuario antes de aceptar (`docs/product/spec.md`, líneas 19-37,
verificada por el architect el 2026-12-09). Aceptado por el usuario el 2026-12-09,
palabras: "Sí, marca ADR-033 como Accepted".

Detalle propuesto por el architect e incluido en la aceptación:
- **Qué se guarda al añadir** (desde una ficha cargada con éxito): `id`, `title`,
  `authors`, `year` y, de cada ejemplar de la González Garcés, **solo la signatura y la
  sala**. No se guarda el estado de los ejemplares ni ninguna fecha de comprobación: la
  disponibilidad no se muestra desde la copia (subpunto 2). El orden de la lista
  (pregunta al designer) se resuelve con el orden de inserción, sin reloj.
- **Estado inicial de cada elemento:** "no comprobado".
- **"Comprobar disponibilidad":** una petición a `opac-detail.pl` por pulsación. El
  resultado es "disponible" si algún ejemplar de la González Garcés cumple la regla
  "ejemplar disponible" (`contracts.md`, sección 4) y "no disponible" en otro caso. Se
  mantiene hasta "recargar la lista" (subpunto 3). Colores y textos: designer (el
  usuario pide verde para disponible). Además, la petición actualiza las signaturas y
  salas guardadas. Mientras un elemento se comprueba, otra pulsación sobre ese elemento
  se ignora; elementos distintos se pueden comprobar a la vez.
- **Ficha sin ejemplares de la González Garcés** al comprobar: se guarda la lista vacía y
  el resultado es "no disponible" (cómo se distingue en pantalla: designer).
- **Errores al comprobar** (ADR-011): `Network` y `Source` se muestran en ese elemento y
  se puede reintentar; la copia guardada no cambia. `NotFound` (nuevo, subpunto 1a): el
  elemento se marca "ya no está en el catálogo"; el favorito **no se borra solo**.
- **`CatalogError.NotFound`:** la fuente remota reconoce un 3xx cuyo `Location`, resuelto
  contra la URL pedida, tiene la ruta `/cgi-bin/koha/errors/404.pl` y lanza una excepción
  propia `internal`; el repositorio la convierte en `NotFound`. Cualquier otro 3xx sigue
  siendo `Source` (ADR-030), incluido `opac-blocked.pl`. Afecta también a la ficha
  (`getBookDetail`), que hoy muestra "fallo del servicio" en ese caso: el designer decide
  qué ve el usuario allí.
- **Quitar:** desde la ficha y desde la pestaña Favoritos. Sin petición.
- **Abrir la ficha de un favorito** (si el diseño lo prevé) actualiza sus signaturas y
  salas guardadas con la ficha recién cargada, sin petición extra.
- **Sin conexión:** la pestaña muestra lo guardado (título, autores, año, signaturas y
  salas). Es **uso sin conexión parcial**, excluido hoy por la spec: el usuario debe
  recogerlo al actualizarla.

## Consequences
- **Beneficios:** cero peticiones automáticas; ADR-001 y ADR-007 se cumplen sin cambios;
  la signatura se ve en la biblioteca aunque no haya red; sin reloj ni fechas.
- **Costes aceptados:** no se añade desde la lista; la disponibilidad solo se ve tras
  comprobar cada elemento; un estado por elemento en la pantalla de Favoritos.
- **Contrato público que cambia:** `CatalogError` gana `NotFound`. El `when` exhaustivo
  sobre `CatalogError` en `:presentation` (mappers de búsqueda y ficha) deberá tratarlo:
  tarea del developer.
- **Spec (usuario):** incluir favoritos; añadir solo desde la ficha (cambia el requisito
  2); ver lo guardado sin conexión.
- **Designer:** icono de favorito solo en la ficha; acción "Comprobar disponibilidad"
  por elemento; estados del elemento (no comprobado, comprobando, disponible, no
  disponible, sin ejemplares, error reintentable, "ya no está en el catálogo"); varias
  signaturas o ninguna; qué ve la ficha con `NotFound`. Registrado en
  `docs/open-questions.md`.
- **Relacionados:** persistencia en ADR-034; fuente única de verdad y contratos en
  ADR-035; navegación con pestañas en un ADR posterior, tras el diseño.
- **Documentos al aceptar:** `contracts.md` (modelos, `CatalogError.NotFound` y casos
  límite), `koha-opac.md` (sección 5), `conventions.md` y `ui-models.md` (pantalla de
  Favoritos, cuando haya diseño aprobado; ajuste de búsqueda y ficha por `NotFound`).

## Sources
| Fuente | Dato | Fecha de consulta |
|--------|------|-------------------|
| `data/src/test/resources/search-quijote.html` y `search-keyword-frank-miller.html` (repositorio) | Sin `call_no`: la lista no trae signatura | 2026-12-09 |
| `data/src/test/resources/detail-1803751.html` (repositorio) | 13 ejemplares en 13 bibliotecas; en la González Garcés, uno ("N RUSH qui", "Sala préstamo") | 2026-12-09 |
| `domain/src/main/kotlin/.../model/BookSummaryModel.kt` y `BookCopyModel.kt` (repositorio) | Campos de la lista y de cada ejemplar | 2026-12-09 |
| https://git.koha-community.org/Koha-community/Koha/raw/branch/18.11.x/opac/opac-detail.pl (vía `koha-opac.md`, sección 5) | Registro inexistente: redirección a `errors/404.pl` | 2026-12-09 |
| https://catalogo-rbgalicia.xunta.gal/robots.txt (vía `koha-opac.md`, sección 2) | `opac-detail.pl` no está vetado | 2026-12-04 |
