# ADR-062: Qué cómics ha visto el usuario: base de datos propia y marca "Nuevo" por sesión
- Status: Accepted
- Date: 2026-12-29
- Depends on: ADR-003, ADR-010, ADR-025, ADR-034, ADR-041, ADR-060, ADR-061

## Context
El catálogo no da fechas, así que "nuevo" significa "la app no lo había visto nunca". Hay que recordar
en el dispositivo los identificadores conocidos, cuáles siguen sin ver y el día de la última consulta.

Reglas del diseño Approved:
- la primera vez, todo cuenta como visto;
- el puntito dura, también entre aperturas, hasta entrar en Novedades con la lista cargada;
- "Nuevo" desaparece "la siguiente vez que abras la app después de haberlo visto"; volver de segundo
  plano no cuenta.

## Options considered
### Option A - Base de datos Room propia, `comic_news.db` (recomendada)
- Pros: no toca los favoritos ni su esquema; actualizaciones parciales en una transacción y avisos con
  `Flow`; mismo patrón que las tarjetas de socio (ADR-041); sin dependencias nuevas.
- Cons: tercera base de datos; su DAO no tiene tests unitarios, como los otros.
- Impact: extiende las autorizaciones de ADR-034 a los ficheros nuevos de `datasource/local/`.

### Option B - Tablas nuevas en `favorites.db`
- Pros: un fichero menos.
- Cons: obliga a migrar al esquema 3 la única base con datos que el usuario no puede recuperar, por
  unos datos que se pueden perder sin daño.

### Option C - Fichero de texto o DataStore
- Pros: más simple a primera vista.
- Cons: con un fichero hay que resolver a mano la atomicidad y los avisos de cambios; DataStore es una
  dependencia nueva, ya descartada en ADR-034.

## Recomendación del architect
**Opción A**, con estas reglas:
1. **Guardado:** una fila por obra conocida (identificador y si está vista) y una fila de estado (línea
   base hecha, día de la última consulta y último total leído).
2. **Primera vez:** la línea base la crea la primera consulta válida **con al menos una obra**, y todas
   quedan vistas. Antes de eso nada es nuevo, y cargar la pantalla no guarda nada. Un RSS sin obras no
   cambia la lista de conocidas: si no, al volver la lista saldrían todas como nuevas.
3. **Ver:** con la lista cargada, todas las pendientes pasan a vistas y el puntito se apaga.
4. **"Nuevo" en la sesión:** las que se acaban de ver se recuerdan **solo en memoria**, en el
   repositorio. Al arrancar de nuevo la app, esa memoria está vacía y la etiqueta desaparece. No hace
   falta contar aperturas.
5. **No se borran** identificadores que salen de la lista: si una obra vuelve, no es nueva. Son unas
   decenas de bytes por obra.
6. **Copia de seguridad:** se incluye, como los favoritos. Son identificadores de una lista pública, y
   restaurarla evita avisos falsos.

Límites aceptados: si Android cierra la app en segundo plano, volver a ella es un arranque nuevo y la
etiqueta desaparece (coherente con ADR-025). Si la app sigue viva varios días, la etiqueta dura lo mismo.

## Decision
**Opción A**, con las seis reglas de la recomendación. Palabras del usuario, transmitidas literalmente por
la sesión principal: "Apruebo todo." (respuesta a "¿El resto del diseño técnico? (ADR-062 a 064)",
2026-12-29).

## Consequences
- Beneficios: las reglas viven en funciones y en un repositorio probados en la JVM; perder el fichero
  solo hace que se tome una línea base nueva.
- Costes: un esquema más que versionar (`data/schemas/`).
- Contratos: `contracts.md`, secciones 3e y 4d. Pasos N1, N4 y N5 (`ui-models.md`, 7.14).

## Sources
| Fuente | Dato | Fecha |
|--------|------|-------|
| ADR-034 y ADR-041 | Room 3.0.3 ya en uso, patrón de base de datos propia. Versiones no consultadas de nuevo: no cambian | 2026-12-29 |
| `DataModule.kt`, `backup_rules.xml` | Dos bases de datos; solo `member_cards.db` se excluye de la copia | 2026-12-29 |
| [novedades-comic.md](../../design/screens/novedades-comic.md), sección 5 | Reglas del puntito y de "Nuevo" | 2026-12-29 |
