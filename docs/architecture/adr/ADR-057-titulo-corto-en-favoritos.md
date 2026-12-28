# ADR-057: Título corto en Favoritos: cortar la mención de responsabilidad en la primera " / "
- Status: Accepted
- Date: 2026-12-28
- Depends on: ADR-003, ADR-022, ADR-033

## Context
El usuario estudia una vista en cuadrícula de Favoritos, con poco sitio para el texto, y
propone usar la "/" para quedarse solo con el título ("Sería lo que está antes de "/"").

**De dónde sale el texto.** `a.title` (resultados) y `h1.title` (ficha) contienen el campo 245
de MARC entero. Los parsers leen `text()` sin cortar nada. El favorito guarda en Room el de la
**ficha**, y la tarjeta lo pinta a 2 líneas con elipsis.

**Por qué hay una "/".** Es puntuación ISBD: separa el título (245 $a, $b, $h…) de la mención de
responsabilidad ($c: autor, guion, traducción…). Según la Library of Congress, $c contiene todo
lo que sigue a la **primera** barra.

**El HTML no los separa.** El Koha 18.11 de serie envuelve $c en `span.title_resp_stmt`, pero en
las páginas guardadas de este OPAC no aparece ni una vez: el título es texto plano.

**Medición** (búsqueda de texto y lectura de los HTML de `data/src/test/resources`; no se ha
ejecutado código):

| Comprobación | Resultado |
|---|---|
| Resultados con exactamente una "/" rodeada de espacios | 55 de 55 (17 + 20 + 18) |
| Fichas (dos, de obras que también están en las listas) | 2 de 2 |
| Sin "/", con varias, o con "/" dentro del título | 0 |
| Con subtítulo (":") antes de la "/" | 21 de 55 |
| Con tipo de material entre corchetes antes de la "/" (`[ DVD]`, `[ Cómic]`, `[ Vídeo]`, `[ Recurso electrónico]`) | 6 de 55 |

La muestra es pequeña y sesgada (tres búsquedas: "quijote", "batman", "frank miller"). **No
comprobado:** los favoritos reales del usuario, registros antiguos o mal puntuados, revistas y
música, y títulos paralelos ("=").

## Options considered
### Option A - Cortar al mostrar, en el `UIMapper` de Favoritos (recomendada)
El favorito sigue guardando el texto completo. El mapper añade al `UIModel` un `shortTitle`:

```kotlin
/**
 * Text before the first "/" that has whitespace before it and whitespace or the end after it.
 * If there is no such slash, or nothing precedes it, returns [title] unchanged.
 */
internal fun shortTitleOf(title: String): String
// Reference: Regex("""\s/(?:\s|$)"""), first match only, result trimmed.
```

| Entrada | Resultado | Origen |
|---|---|---|
| `Quijote / Salman Rushdie ; traducción del inglés por Javier Calvo` | `Quijote` | real |
| `Batman : caballero maldito / Jeph Loeb, Tim Sale ; Gregory Wright color` | `Batman : caballero maldito` | real |
| `Mataría por ella / [Frank Miller].` | `Mataría por ella` | real |
| `Batman, año uno [ Cómic] / Frank Miller, guión ; …` | `Batman, año uno [ Cómic]` | real |
| `Quijote : [liberado] / Miguel de Cervantes ; …` | `Quijote : [liberado]` | real |
| `24/7 / Jonathan Crary` | `24/7` | supuesto |
| `Obra uno / Autor A. Obra dos / Autor B` | `Obra uno` | supuesto |
| `Título = Title / Autor` | `Título = Title` | supuesto |
| `Título sin barra`; `Título/Autor`; `Título/ Autor` | sin cambios | supuesto |
| `Título /` | `Título` | supuesto |
| `/ Autor` | sin cambios | supuesto |

- Pros: sirve para los favoritos ya guardados, sin migración ni peticiones; reversible; función
  pura con test; si falta la barra se ve lo mismo que hoy.
- Cons: es una regla sobre texto, no sobre estructura. Un título con " / " propio se cortaría
  de más, y un registro mal puntuado no se cortaría.
- Impact: `FavoriteUIModel` gana un campo. Sin cambios en `contracts.md`, `:domain` ni `:data`.

No se corta en ":": dejaría 15 de los 17 resultados de la búsqueda "batman" en "Batman".

### Option B - Cortar en el parser o en el dominio
- Pros: un solo título corto para toda la app.
- Cons: cambia el contrato o la ficha (diseño Approved). Si el parser descarta el resto, se
  pierde. Los favoritos guardados tienen el texto largo y `refreshFromDetailIfFavorite` no
  actualiza el título: harían falta una migración o cortar también al leer.
- Impact: `contracts.md`, parsers y sus tests, quizá Room.

### Option C - Leer el título del COinS (`rft.btitle`)
Está en las 55 filas y en las 2 fichas, sin la mención de responsabilidad.
- Pros: no confunde una "/" propia del título con el separador.
- Cons: también hay que limpiarlo: a veces acaba en "/" y, en las 6 obras con tipo de material,
  en un corchete suelto (`Batman [`). Pide una columna nueva, y los favoritos antiguos no la
  tendrían hasta abrir su ficha o comprobarlos. No comprobado en revistas ni en otros materiales.
- Impact: `contracts.md`, los dos DTO y el esquema 3 de Room.

## Decision
**Opción A**, con la regla y la tabla de arriba:
1. El título se corta al mostrar, en el `UIMapper` de Favoritos. Se sigue guardando completo.
2. Alcance: Favoritos entero, en la lista y en la cuadrícula (cuando su diseño se apruebe).
   Búsqueda y ficha no cambian.
3. El tipo de material (`[ DVD]`, `[ Cómic]`) se conserva.

Motivo: funciona con los favoritos ya guardados, sin migración ni peticiones, y si falta la barra
se ve lo mismo que hoy.

Aceptado por el usuario el 2026-12-28. La sesión principal le preguntó: "¿Recortamos el título en
la "/"? Recomiendo sí, en lista y cuadrícula, conservando marcas como "[ DVD]" o "[ Cómic]" para
distinguir una película de un cómic. Es aceptar el ADR-057." Respuesta literal: "Quiero recortar
el título en la "/"." El usuario no comentó por separado el alcance ni las marcas: se aplican
como se le presentaron en la pregunta.

## Consequences
- El autor deja de verse en la tarjeta (sigue en la ficha). Dos obras con el mismo título
  quedan iguales salvo por la portada. Caso real: `Quijote`, de Glass (697722) y de Rushdie
  (1803751).
- Excepción a "el contenido del catálogo se muestra tal como lo devuelve la fuente"
  (`spec.md`, del usuario; `experience.md`, del designer). La ficha no cambia.
- `title` completo se mantiene en el `UIModel` para los lectores de pantalla (Minor).
- Se implementa en el paso T1 (`ui-models.md`, 5c.12 y 7.12), que no depende de la cuadrícula.

## Sources
Consultadas el 2026-12-28.
- Repositorio: `search-quijote.html`, `search-batman-caballero-maldito.html`,
  `search-keyword-frank-miller.html`, `detail-1803751.html`, `detail-9788415628071.html`
  (`generator`: Koha 18.1103002037); parsers, `FavoriteConversions.kt`, `FavoritesUIMapper.kt`.
- Library of Congress, MARC 21, campo 245: https://www.loc.gov/marc/bibliographic/bd245.html
- Koha v18.11.00, `MARC21slim2OPACResults.xsl` y `MARC21slim2OPACDetail.xsl` (leídos con la
  herramienta web, que resume): https://raw.githubusercontent.com/Koha-Community/Koha/v18.11.00/koha-tmpl/opac-tmpl/bootstrap/en/xslt/MARC21slim2OPACResults.xsl
