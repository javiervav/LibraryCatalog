# ADR-076: De dónde salen los libros infantiles de una temática
- Status: Accepted (cómics de una temática: todas menos "Erótico", sustituido en parte por ADR-082, 2027-01-01)
- Date: 2027-01-01
- Depends on: ADR-001, ADR-007, ADR-014, ADR-030, ADR-071

## Context
El diseño [explorar-infantil.md](../../design/screens/explorar-infantil.md) (Approved) añade 12 casillas infantiles. Cada
una abre una lista de libros de 0 a 13 años prestables de la González Garcés, sin libros de adultos. "Cómic" es solo de 6
a 13. Además, una pill de la ficha puede abrir los cómics de una de las 14 temáticas, también de 6 a 13. Hay que decidir
qué se le pide al catálogo.

Comprobado en páginas guardadas por el usuario o por él en su navegador, siempre con `branch:BC`:

| Consulta | Resultado |
|----------|-----------|
| `itype.raw:LP` y `mc-ta.raw:` a, b y c | 39227 obras de 0 a 13 |
| Lo anterior y el género "Aventuras" | 1963 |
| Lo anterior y el género "Humor" | 1025 |
| Lo anterior y el género "Cuentos" | 3602 |
| Lo anterior y los géneros "Cuentos" y "Cuentos para contar" a la vez | 1718 |
| `ta.raw:a`, sin LP y con LP | 8090 y 7076; con LP, el usuario no ve obras de adultos |
| "Cómic de superhéroes", LP, b y c | **Salen cómics de adultos** ("Crisis en tierras infinitas", "El Castigador" de Ennis) |
| "Cuentos de animales", LP, `rtype:a`, a, b y c: sin y con exclusión | 935 y 927; "Antón Piñón" sigue |
| "Aventuras", ídem | 1948 y 1853; sin "Vagabond", pero también sin "One Piece" |

- **Exclusión:** la González Garcés guarda los cómics de adultos en la Comicteca, con signaturas que empiezan por CE, CA, CM o CU.
  Se quitan con un término de búsqueda avanzada por código (`op=not&idx=callnum&q=CE`). `NOT (...)` dentro de `q` no excluye.
- Los valores de `mc-ta.raw` se suman entre sí y se combinan con "y" con los demás límites.
- El filtro de géneros guardado contiene los 12 nombres de la tabla de abajo.
- "Antón Piñón detective en acción" sale con "Cuentos de animales" y no sale con "Humor".
- **"Cuentos" parece incluir "Cuentos para contar":** en el filtro, ese género tiene 1718 obras, las mismas que comparten.
- Deducción: un género corto encuentra también los que lo contienen. Las 225 obras de "Cómic de aventuras" y las 222 de "Novela
  de aventuras" del filtro infantil están todas en la lista de "Aventuras", y las 222 de "Cómic de humor", en la de "Humor".

## Options considered
### Option A - Un género por casilla, prestables, edades sumadas y sin la Comicteca (recomendada)
La forma de ADR-071 más `itype.raw:LP`, las edades y las cuatro exclusiones.
- Pros: una petición por página; mismo parser; quita casi todos los cómics de adultos.
- Cons: pierde obras válidas que también están en la Comicteca, y depende de que la biblioteca catalogue bien la edad.
- Impact: una operación nueva en `CatalogRepository`.

### Option B - Por la sala ("Infantil e Xuvenil")
- Pros: es lo que la biblioteca llama infantil.
- Cons: incluye juvenil; no hay ninguna consulta probada; no sirve para el filtro de edad.

### Option C - Varios géneros por casilla, una petición por género
- Cons: descartada en ADR-071 (opción D). Además ya no hace falta para "Cuentos".

### Detalle: qué género es "Cuentos"
- **"Cuentos"** (recomendado tras las pruebas): 3602 obras, con las de "Cuentos para contar" dentro. No se pierde ninguna de las
  dos. Contrapartida: lista larga, que puede repetir obras de "Animales".
- **"Cuentos para contar"** (recomendación inicial): 1718, menos de la mitad.

## Recomendación del architect
**Opción A, con "Cuentos".**

| Casilla | Género | | Casilla | Género |
|---|---|---|---|---|
| Cuentos | Cuentos | | Miedo | Miedo |
| Animales | Cuentos de animales | | Vida real | Vida real |
| Aventuras | Aventuras | | El mundo que me rodea | El mundo que me rodea |
| Fantasía | Fantasía | | Poesía y canciones | Poesía rimas y canciones |
| Humor | Humor | | Libros con sorpresa | Libros con sorpresa |
| Misterio | Misterio | | Cómic | Cómic |

1. **Edades:** con más de una, `mc-ta.raw:` repetido; con una sola, `ta.raw:`. "Cómic" y los cómics de una temática piden
   solo b y c.
2. **Cómics de 6 a 13 de una temática:** el nombre de género de ADR-071, con LP, b y c.
3. **Nunca otro grupo `mc-`** en la misma consulta: se suman todos entre sí y entran libros de adultos (118353 en lugar de
   39227).
4. **Sin la Comicteca, en todas las listas infantiles**, también en los cómics de una temática: la consulta empieza por
   `idx=kw&q=*` y cuatro `op=not&idx=callnum&q=` con CE, CA, CM y CU. No se exige la signatura COMIC: los libros no la llevan
   (el motivo para los cómics, en [ADR-081](ADR-081-publico-infantil-sin-la-comicteca.md)).
5. Orden, paginación, único resultado y codificación, como en ADR-071.

La exclusión responde al usuario, que eligió aplicarla ("Sí, aplícala en las infantiles y en "Público: Infantil"", transmitido
por la sesión principal).

Probada la combinación completa antes de aceptar: "Aventuras" con exclusión, `limit-yr=2015-2026`, orden por año descendente y
`offset=20` da 495 obras y la página 2, todas de 2025, sin "Vagabond".

## Decision
**Opción A**, con "Cuentos" y el detalle de la sección anterior. Aceptada por el usuario el 2027-01-01. Palabras literales,
transmitidas por la sesión principal: "acepto ADR-076, ADR-077 y ADR-081".

## Consequences
Con la opción A:
- Contratos públicos nuevos: `contracts.md`, 3j, 4j y 4k.
- **Se pierden obras válidas.** "One Piece" no sale en "Aventuras". En la prueba, la exclusión quita 95 de 1948 obras de "Aventuras" y 8 de
  935 de "Cuentos de animales"; no se sabe cuántas eran válidas.
- **No es perfecta:** una edición de "Crisis en tierras infinitas" sigue saliendo entre los superhéroes de 6 a 13.
- La signatura puede ser la de cualquier biblioteca de la Rede (sin comprobar): un libro infantil podría faltar porque otra usa el
  mismo código. Lugo usa CE en su Comicteca.
- Si la biblioteca cambia sus signaturas, vuelven los cómics de adultos sin ningún error visible.
- "Animales" son cuentos de animales: los libros informativos con el género "Animales" no salen.
- Si el catálogo renombra un género, la casilla pierde obras sin error (como en ADR-071).
- Los vídeos que se cuelan son otra decisión: [ADR-077](ADR-077-solo-libros-en-las-listas-infantiles.md).

## Sources
Sin librerías que verificar. La web del catálogo no se consultó: bloquea las peticiones automáticas.

| Fuente | Dato | Fecha |
|--------|------|-------|
| `Generos-infantil2.html`, `Infantil-aventuras.html`, `Infantil-humor.html`, `Edad05.html`, guardadas por el usuario | Límites aplicados, totales, nombres y recuentos del filtro (aproximados) | 2027-01-01 |
| `Generos-infantil.html`, ídem | Dos grupos `mc-` unidos con "o": 118353 | 2027-01-01 |
| `Superheroes-infantil2.html`, ídem | La web interpreta los términos como `NOT (local-classification:CE)`, uno por código | 2027-01-01 |
| `AbismoDelOlvido2.html`, `European.html`, ídem | Signaturas de la Comicteca en la González Garcés y en Lugo | 2027-01-01 |
| Pruebas 1, 2 y 3 del usuario en su navegador, comunicadas por la sesión principal | 3602; 1718; cómics de adultos entre los de 6 a 13 | 2027-01-01 |
| Pruebas de la exclusión, ídem | 935 y 927; 1948 y 1853; 495 con años, orden y segunda página; obras que salen y que faltan | 2027-01-01 |
| Pruebas anteriores del usuario, ídem | 8090 sin LP; Antón Piñón; 0 a 5 con LP | 2027-01-01 |
