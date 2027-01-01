# ADR-081: "Público: Infantil" de los cómics, sin la Comicteca
- Status: Accepted
- Date: 2027-01-01
- Depends on: ADR-071, ADR-078
- Supersedes: ADR-078, solo la fila "Público: Infantil"

## Context
[ADR-078](ADR-078-filtros-que-aplica-el-catalogo.md) (Accepted) pide "Público: Infantil" como `mc-ta.raw:b` y `mc-ta.raw:c`. El usuario
ha visto después que entre esos cómics salen algunos de adultos mal catalogados ("Crisis en tierras infinitas", "El Castigador"
de Ennis). Ha elegido quitar los de la Comicteca también aquí: "Sí, aplícala en las infantiles y en "Público:
Infantil"" (transmitido por la sesión principal). Falta decidir la forma: solo excluir, o además exigir la signatura COMIC,
que llevan cómics infantiles.

Pruebas del usuario, con b y c. Las dos primeras llevan además `itype.raw:LP`, que este filtro no usa:

| Consulta | Obras | Qué se ve |
|----------|-------|-----------|
| Superhéroes, `callnum` COMIC, sin excluir | 44 | Siguen "El Castigador" y "Kick-Ass" |
| Superhéroes, `callnum` COMIC, sin CE, CA, CM ni CU | 9 | Desaparecen los dos y Batman; queda una edición de "Crisis en tierras infinitas" |
| Superhéroes, sin CE, CA, CM ni CU, sin exigir COMIC | 13 | Lo mismo: sin los dos ni Batman, y queda esa edición de "Crisis" |
| Manga, ídem | 8 | Sin "Pokémon" |

En páginas de ficha guardadas:
- **COMIC no significa "infantil":** la Comicteca de Ferrol la usa para cómics de adultos ("COMIC ROC abi", "COMIC NEY hok").
- Otras bibliotecas usan también CE (Lugo) y signaturas propias (CEU, COME, BDE, C).
- En la González Garcés se han visto CE en un cómic europeo y CM en un manga: el código parece seguir el origen, no la edad.

## Options considered
### Option A - Solo excluir la Comicteca (recomendada)
- Pros: no pierde cómics infantiles por tener otra signatura; es la misma regla que en las listas infantiles (ADR-076).
- Cons: podrían quedar cómics de adultos que no lleven ninguno de los cuatro códigos.
- Impact: un cambio interno de `:data`. Ni dominio, ni pantalla, ni textos.

### Option B - Excluir y exigir COMIC
- Pros: probada con superhéroes.
- Cons: deja fuera cualquier cómic infantil sin esa signatura, sin que se note; no evita por sí sola los de adultos (44 con
  "El Castigador" dentro), y con la exclusión tampoco quita "Crisis en tierras infinitas". Se apoya en dos convenciones en lugar de una.

### Option C - Dejarlo como está
- Cons: contradice lo que ha elegido el usuario.

## Recomendación del architect
**Opción A**, confirmada por la prueba. Quien quita los cómics de adultos es la exclusión, no COMIC.

1. Solo con "Infantil". "Todos", "Adulto" y "Adolescente" siguen igual: una parte de esos cómics está en la Comicteca.
2. La consulta empieza por `idx=kw&q=*` y cuatro `op=not&idx=callnum&q=` con CE, CA, CM y CU. Los demás límites no cambian.
3. Sin `itype.raw:LP` ni `rtype:a`, como hasta ahora: son de las listas infantiles.

## Decision
**Opción A.** Aceptada por el usuario el 2027-01-01. Palabras literales, transmitidas por la sesión principal: "acepto ADR-076, ADR-077
y ADR-081".

## Consequences
Con la opción A:
- Paso nuevo y pequeño, L5 (`ui-models.md`, 7.21). L3 y L4 no dependen de él.
- **La lista infantil puede quedar muy corta.** Salen menos obras, y se pierden algunas válidas que también están en la Comicteca, como "One Piece".
- "Infantil" deja el manga en 8 obras, sin "Pokémon", por el código CM. Los otros orígenes también pueden quedar cortos.
- Queda algún cómic de adultos, como una edición de "Crisis en tierras infinitas".
- Si la signatura que busca la web es la de toda la Rede (sin comprobar), una obra puede faltar por el código de otra biblioteca.
- Si la biblioteca cambia sus signaturas, vuelven los cómics de adultos sin ningún error visible.

## Sources
Sin librerías que verificar. La web del catálogo no se consultó: bloquea las peticiones automáticas.

| Fuente | Dato | Fecha |
|--------|------|-------|
| `Superheroes-infantil.html` y `Superheroes-infantil2.html`, guardadas por el usuario | 44 y 9 obras; consulta interpretada por la web | 2027-01-01 |
| `AbismoDelOlvido1.html`, `AbismoDelOlvido2.html`, `European.html`, `Manga.html`, ídem | Signaturas y salas por biblioteca | 2027-01-01 |
| Pruebas del usuario, comunicadas por la sesión principal | Obras que salen y que desaparecen; COMIC como signatura de cómics infantiles | 2027-01-01 |
