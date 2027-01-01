# ADR-077: Cómo se quitan los vídeos de las listas infantiles
- Status: Accepted
- Date: 2027-01-01
- Depends on: ADR-071, ADR-076

## Context
Con la consulta de ADR-076 se cuelan vídeos: en la primera página de "Aventuras" hay un DVD de Harry Potter entre 20
obras. El usuario pidió libros.

- El límite de libro de la búsqueda avanzada (`mc-rtype:(a) AND bib-level:(c OR d OR m)`) no sirve junto a varias edades: los dos
  son grupos `mc-` y se suman (ADR-076).
- **Probado por el usuario el 2027-01-01:** `limit=rtype:a`, sin `mc-`, en "Aventuras" con prestables y las tres edades, da 1948 obras en
  lugar de 1963, y el DVD ya no aparece.
- Cada fila dice su tipo de material con un icono: `BK.png` ("Monografía") o `VM.png` ("Audiovisuais…").

## Options considered
### Option A - Ocultarlos en la app por el tipo de material de la fila
Era la recomendación inicial, antes de la prueba.
- Pros: no depende de la consulta.
- Cons: el número anunciado los cuenta hasta el final de la lista; páginas con menos de 20 obras; otro dato que leer del HTML.

### Option B - `limit=rtype:a` en la consulta (recomendada)
- Pros: probado; número exacto y páginas completas; un parámetro más y ningún cambio en el parser.
- Cons: no se ha mirado cuáles son las 15 obras que quita; se supone que son vídeos y similares.
- Impact: solo la dirección, en `:data`.

### Option C - Una petición por edad, con el límite de la búsqueda avanzada
- Cons: el triple de peticiones y mezclar órdenes en la app.

## Recomendación del architect
**Opción B**, en todas las listas infantiles y solo en ellas, con cualquier edad. La búsqueda, los autores y las temáticas de
cómic no cambian.

Incertidumbre: baja. Falta verlo con una sola edad; se comprueba en el móvil.

## Decision
**Opción B.** Aceptada por el usuario el 2027-01-01. Palabras literales, transmitidas por la sesión principal: "acepto ADR-076,
ADR-077 y ADR-081".

## Consequences
Con la opción B:
- Ningún contrato público cambia por esto.
- Si la web dejara de admitir el límite, la lista fallaría o volverían los vídeos; se corrige en un solo sitio.

## Sources
| Fuente | Dato | Fecha |
|--------|------|-------|
| Prueba 8 del usuario en su navegador, comunicada por la sesión principal | `rtype:a`: 1948. "El dvd de harry potter no lo veo." | 2027-01-01 |
| `Infantil-aventuras.html`, guardada por el usuario | 1963 obras, con el DVD; iconos `BK.png` y `VM.png` | 2027-01-01 |
| `Generos-infantil.html`, ídem | El límite de la búsqueda avanzada, sumado a las edades | 2027-01-01 |
