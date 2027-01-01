# ADR-082: "Erótico" fuera del lado infantil
- Status: Accepted
- Date: 2027-01-01
- Depends on: ADR-071, ADR-076, ADR-080
- Supersedes: ADR-076 y ADR-080, solo en "las 14 temáticas de cómic": en lo infantil son 13

## Context
ADR-076 permite pedir los cómics de 6 a 13 de cualquiera de las 14 temáticas, y ADR-080 muestra en la ficha de un libro
infantil todas las que digan sus materias. Entre ellas está "Erótico". Al revisar el paso I1 (commit 67bc8e0), el reviewer vio que
esa lista es válida en el código y que una pill podría llevar a ella.

## Options considered
### Option A - Quitar la pill y la lista (recomendada)
- Pros: nada en el lado infantil ofrece "Erótico"; el código no permite pedirla.
- Cons: un libro infantil con esa materia, si lo hay, no muestra esa temática.
- Impact: una regla en `:domain`, que usan el modelo de la lista y el mapper de la ficha.

### Option B - Dejarlo como está
- Cons: una ficha infantil podría mostrar "Erótico", por una obra mal catalogada.

## Decision
**Opción A.** Decidida por el usuario el 2027-01-01. A "¿Quito la etiqueta y la lista "Erótico" del lado infantil y sigo con el paso
2?", respondió: "sí, quita Erótico del lado infantil y sigue" (transmitido literalmente por la sesión principal).

1. `hasChildrenList`, en `:domain`, es `false` solo para `EROTIC`. Crear `ChildrenListModel.Comics` con esa temática es un error de
   programación (`IllegalArgumentException`).
2. En la ficha de un libro infantil no se crea su pill. Las demás no cambian.
3. En la ficha de un libro que no es infantil y en el lado Cómics de Explorar, "Erótico" sigue igual.

## Consequences
- Los datos de la ficha (`BookDetailModel.themes`) no cambian: se filtra al crear las pills.
- **Aceptado por el usuario:** si existiera un cómic así catalogado como infantil, aún podría salir en la casilla "Cómic", cuya
  consulta no cambia.
- Fuera de esta decisión: en el lado Cómics, la lista "Erótico" sigue ofreciendo el filtro "Público: Infantil".
- Ajusta código ya hecho en I1. Va en el paso I2 (`ui-models.md`, 7.22); la pill, en I5.
- El designer ajusta `explorar-infantil.md`, 7.2 ("las 14").

## Sources
Sin datos externos. Código del paso I1 (`ChildrenListModel.kt`), leído el 2027-01-01.
