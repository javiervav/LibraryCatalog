# ADR-076: De dónde salen los libros infantiles de una temática
- Status: Proposed
- Date: 2027-01-01
- Depends on: ADR-001, ADR-007, ADR-014, ADR-030, ADR-071

## Context
El diseño [explorar-infantil.md](../../design/screens/explorar-infantil.md) (Approved) añade 12 casillas infantiles. Cada
una abre una lista de libros de 0 a 13 años prestables de la González Garcés, sin libros de adultos. "Cómic" es solo de 6
a 13. Además, una pill de la ficha puede abrir los cómics de una de las 14 temáticas, también de 6 a 13. Hay que decidir
qué se le pide al catálogo.

Comprobado en páginas guardadas por el usuario o por él en su navegador:

| Límites añadidos a `q=*` y `branch:BC` | Resultado |
|----------------------------------------|-----------|
| `itype.raw:LP` y `mc-ta.raw:` a, b y c | 39227 obras de 0 a 13 |
| Lo anterior y el género "Aventuras" | 1963 |
| Lo anterior y el género "Humor" | 1025 |
| Lo anterior y el género "Cuentos" | 3602 |
| Lo anterior y los géneros "Cuentos" y "Cuentos para contar" a la vez | 1718 |
| `ta.raw:a`, sin LP y con LP | 8090 y 7076; con LP, el usuario no ve obras de adultos |
| "Cómic de superhéroes", LP, b y c | **Salen cómics de adultos** ("Crisis en tierras infinitas", "El Castigador" de Ennis) |

- Los valores de `mc-ta.raw` se suman entre sí y se combinan con "y" con los demás límites.
- El filtro de géneros guardado contiene los 12 nombres de la tabla de abajo.
- "Antón Piñón detective en acción" sale con "Cuentos de animales" y no sale con "Humor".
- **"Cuentos" parece incluir "Cuentos para contar":** en el filtro, ese género tiene 1718 obras, las mismas que comparten.
- Deducción: un género corto encuentra también los que lo contienen. Las 225 obras de "Cómic de aventuras" y las 222 de "Novela
  de aventuras" del filtro infantil están todas en la lista de "Aventuras", y las 222 de "Cómic de humor", en la de "Humor".

## Options considered
### Option A - Un género por casilla, prestables y edades sumadas (recomendada)
La forma de ADR-071 más `itype.raw:LP` y las edades.
- Pros: probada; una petición por página; mismo parser.
- Cons: depende de que la biblioteca catalogue bien la edad, y en los cómics hay errores.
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
**Opción A, con "Cuentos".** No se debe aceptar hasta resolver el punto abierto de abajo.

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
4. Orden, paginación, único resultado y codificación, como en ADR-071.

**Punto abierto: cómics de adultos catalogados como de 6 a 13.** La consulta actual no cumple "sin libros de adultos" en los cómics. Como
los géneros cortos incluyen los de cómic, también pueden salir en "Cómic", "Aventuras", "Humor" y otras casillas. La sesión
principal va a probar otra consulta; hasta entonces no se decide nada.

## Decision
Pendiente del usuario.

## Consequences
Con la opción A:
- Contratos públicos nuevos: `contracts.md`, 3j y 4j.
- "Animales" son cuentos de animales: los libros informativos con el género "Animales" no salen.
- Si el catálogo renombra un género, la casilla pierde obras sin error (como en ADR-071).
- Los vídeos que se cuelan son otra decisión: [ADR-077](ADR-077-solo-libros-en-las-listas-infantiles.md).

## Sources
Sin librerías que verificar. La web del catálogo no se consultó: bloquea las peticiones automáticas.

| Fuente | Dato | Fecha |
|--------|------|-------|
| `Generos-infantil2.html`, `Infantil-aventuras.html`, `Infantil-humor.html`, `Edad05.html`, guardadas por el usuario | Límites aplicados, totales, nombres y recuentos del filtro (aproximados) | 2027-01-01 |
| `Generos-infantil.html`, ídem | Dos grupos `mc-` unidos con "o": 118353 | 2027-01-01 |
| Pruebas 1, 2 y 3 del usuario en su navegador, comunicadas por la sesión principal | 3602; 1718; cómics de adultos entre los de 6 a 13 | 2027-01-01 |
| Pruebas anteriores del usuario, ídem | 8090 sin LP; Antón Piñón; 0 a 5 con LP | 2027-01-01 |
