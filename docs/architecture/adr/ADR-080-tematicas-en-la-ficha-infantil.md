# ADR-080: Temáticas en la ficha de un libro infantil
- Status: Accepted (un libro infantil no muestra "Erótico", sustituido en parte por ADR-082, 2027-01-01)
- Date: 2027-01-01
- Depends on: ADR-001, ADR-071, ADR-074, ADR-075, ADR-076

## Context
El diseño [explorar-infantil.md](../../design/screens/explorar-infantil.md), sección 7 (Approved), muestra en la ficha de un
libro infantil sus temáticas de las dos familias. Al tocarlas solo se ven libros infantiles. Hay que decidir de qué datos
sale y qué pasa cuando la ficha no basta.

Comprobado en páginas guardadas:

- La ficha trae la sala de cada ejemplar. En "Antón Piñón detective en acción", "Infantil e Xuvenil". "Depósito infantil" lo
  ha visto el usuario.
- **La ficha no dice el público ni la edad.** Solo está en la vista MARC, otra página.
- **Las materias de la ficha no siempre son los géneros de las listas.** Las de Antón Piñón son "Literatura infantil", "Humor",
  "Contos de animais" y "Cuentos de animales", pero el género "Humor" no lo encuentra. ADR-075 daba por hecho que
  coincidían, y avisaba de que no estaba comprobado. En la página, los dos casos se escriben igual.

Chocan con el diseño dos puntos: "un cómic de 0 a 5 no muestra la pill «Cómic»" (7.2) no se puede cumplir, y una pill puede
abrir una lista en la que no está el libro.

## Options considered
### Option A - Con la ficha ya descargada, aceptando pills de más (recomendada)
Una temática se muestra si su nombre está entre las materias, aunque el libro pueda faltar en la lista.
- Pros: ninguna petición más; se ven todas las temáticas que dice la ficha, como pidió el usuario.
- Cons: desde Antón Piñón, "Humor" abre una lista en la que no está ("Animales" sí lo incluye). Un cómic de 0 a 5 muestra
  "Cómic", y tampoco está en esa lista.
- Impact: dos datos más en `BookDetailModel`. El diseño 7.2 pierde su última línea.

### Option B - Pedir también la vista MARC
- Pros: daría el público y quizá el género exacto.
- Cons: una petición más por ficha, a una ruta vetada en `robots.txt` y que ADR-001 no permite; un parser nuevo.

### Option C - No mostrar "Cómic" en ningún libro infantil
- Pros: nunca habría un cómic de 0 a 5 con esa pill.
- Cons: la pierden también los de 6 a 13, que son el caso normal. No arregla "Humor".

## Recomendación del architect
**Opción A.**

1. **Infantil:** algún ejemplar de la González Garcés está en la sala "Infantil e Xuvenil" o "Depósito infantil", con
   comparación exacta. Los nombres viven en `:data`.
2. **Temáticas infantiles:** materia idéntica al género de ADR-076, como en ADR-075. Solo se usan si el libro es infantil: una
   novela de adultos con la materia "Humor" no cambia.
3. **Destino:** el del diseño, 7.3. Un nombre de las 12 casillas abre su lista infantil; uno que solo está en Cómics, los cómics
   de esa temática de 6 a 13. "Aventuras" y "Humor" salen una vez y abren la infantil, aunque el libro solo tenga la
   materia de cómic.
4. En los libros de adultos nada cambia (ADR-075).

Incertidumbre: no se sabe a cuántos libros les pasa lo de "Humor".

## Decision
**Opción A**, con el detalle de la sección anterior. Aceptada por el usuario el 2027-01-01. Palabras literales, transmitidas por la
sesión principal: "acepto ADR-078, ADR-079 y ADR-080".

Las listas que abren las pills dependen de ADR-076, que sigue Proposed: no se implementa hasta que se acepte.

## Consequences
Con la opción A:
- Amplía ADR-075 y el contrato de la ficha (`contracts.md`, 3i y 4i).
- El designer ajusta `explorar-infantil.md`, 7.2.
- Sin ejemplares en la biblioteca no hay sala: la ficha se comporta como la de un adulto (diseño, sección 12, punto 7).
- Favoritos no cambia.

## Sources
| Fuente | Dato | Fecha |
|--------|------|-------|
| `AntonPiñon.html`, guardada por el usuario | Sala y cuatro materias; sin etiqueta de público ni de género aparte | 2027-01-01 |
| Pruebas del usuario, comunicadas por la sesión principal | "Humor" no encuentra la obra y "Cuentos de animales" sí; público solo en MARC; "Depósito infantil" | 2027-01-01 |
| ADR-030 y ADR-075 | `opac-MARCdetail.pl`, vetada en `robots.txt`; supuesto sobre las materias | 2027-01-01 |
