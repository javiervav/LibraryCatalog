# Filtro en la lista de una temática

Estado: **Approved** (2027-01-01). Palabras del usuario, transmitidas literalmente por la sesión
principal: "Apruebo todo, incluido el filtro de los cómics". Se aplica a las listas de cómics;
las infantiles usan su variante ([explorar-infantil.md](explorar-infantil.md), sección 6).

Mockup: [filtro-tematicas.html](../mockups/filtro-tematicas.html) (aproximación web; obras y
cifras inventadas).

## 1. Lo que ha dicho el usuario
Transmitido por la sesión principal:

- "Vale, vamos a centrarnos en el filtro" y "Quiero un filtro más completo que sólo
  disponibilidad".
- "El de idioma no lo utilices, no es necesario".
- "Por qué el año va por rangos fijos? No se puede poner una fecha a mano?"
- A las preguntas sobre variante, año y carga con "Solo disponibles": **"sí, combínalos, con panel
  inferior y cargando al bajar"**. Recogido así: rangos fijos y años a mano juntos, panel inferior
  (variante A) y carga automática al bajar. Son elecciones, no la aprobación del diseño.
- Sobre el público: "El filtro Público, no me gusta que ponga números. Se puede poner Adulto,
  Adolescente, Infantil? (O algo así)".

## 2. Propósito y alcance
Acotar la lista de una temática de cómic de Explorar (a la que también se llega desde las pills de
la ficha de un libro de adultos). **No aparece en "Obras de {nombre}"**, aunque comparten el resto
de la lista.

## 3. Criterios
Una opción por criterio; se combinan entre sí.

| Criterio | Opciones | Quién filtra |
|---|---|---|
| Origen (no existe en Manga) | Todos, Europeo, Americano, Manga | La web (sin probar) |
| Año | Cualquiera, Últimos 2, Últimos 5, Elegir años | La web |
| Público | Todos, Adulto, Adolescente, Infantil | La web |
| Solo disponibles | Sí / no | La app |

"Público" agrupa las casillas de la web, sin mostrar edades en pantalla:

| Opción | Casillas de la web que incluye |
|---|---|
| Adulto | "Adulto" y "0 a 5" |
| Adolescente | 14 a 17 |
| Infantil | 6 a 13 |

Las obras de público "General" o sin marcar solo salen con "Todos". "0 a 5" va con "Adulto" porque,
según la sesión principal, en los cómics ahí hay obras de adultos mal catalogadas; un cómic de
verdad para 0 a 5 saldrá como "Adulto".

## 4. Forma: botón y panel inferior
Botón "Filtrar" junto al del orden; abre un panel inferior. Pide al catálogo una sola vez, al
aplicar, y los filtros activos quedan a la vista como chips.

Descartadas, solo como registro: B, fila de chips desplegables (una petición por cambio y a 339 dp
los activos quedaban fuera de la vista), y C, pantalla completa (perdía de vista la lista y
obligaba a desplazar).

## 5. Comportamiento
- Si "Filtrar" y el orden no caben junto al número, pasan a otra línea.
- El panel abre con lo que está activo. "Aplicar" cierra y pide la lista desde arriba; sin cambios
  no pide nada. Cerrar arrastrando, tocando fuera o con atrás descarta los cambios.
- "Quitar filtros" (panel) deja todo en su valor inicial y vacía los años; surte efecto al aplicar.
- Cada filtro activo es un chip con X; tocarlo lo quita y actualiza la lista.
- Cambiar solo "Solo disponibles" no vuelve a pedir lo ya cargado (y quitarlo no cancela la
  petición en curso, sección 7).
- Los filtros se conservan al cambiar el orden, al volver de una ficha y al rotar. No se recuerdan
  al salir de la temática, igual que el orden.
- El botón no dice cuántas obras saldrán antes de aplicar: exigiría una petición por elección.

## 6. Año
- Cuatro chips de selección única. "Últimos N" incluye el año en curso y el panel lo dice:
  "Publicados desde {año}" (en 2027: 2026 y 2023).
- "Elegir años" muestra debajo dos campos, "Desde" y "Hasta", con teclado numérico y la ayuda
  "Basta con uno de los dos". Ambos extremos se incluyen.
- Solo entran cifras, 4 como máximo (al pegar, se quedan las 4 primeras cifras).
- En el teclado, "Siguiente" pasa de "Desde" a "Hasta" y "Listo" lo cierra, sin aplicar. El campo
  activo y "Aplicar" quedan visibles sobre el teclado.
- Al pasar a otro chip los campos se ocultan y no cuentan; lo escrito se conserva mientras el panel
  siga abierto.

### Casos válidos

| Desde / Hasta | Qué filtra | Chip en la lista |
|---|---|---|
| Vacíos los dos | Nada: igual que "Cualquiera", sin error | Ninguno |
| 2015 / vacío | De 2015 en adelante | "Desde 2015" |
| Vacío / 2010 | Hasta 2010 | "Hasta 2010" |
| 2015 / 2020 | De 2015 a 2020 | "2015–2020" |
| 2019 / 2019 | Solo 2019 | "Año 2019" |

### Errores

| Caso | Texto bajo el campo |
|---|---|
| Menos de 4 cifras | "Año de 4 cifras" |
| Menor que 1900 o mayor que el año en curso | "Entre 1900 y {año actual}" |
| "Desde" mayor que "Hasta" | Bajo "Hasta": "No puede ser anterior a «Desde»" |

- El error sale al salir del campo o al tocar "Aplicar", no mientras se escribe, y se quita en
  cuanto se corrige. "Desde mayor que hasta" solo se evalúa con dos años válidos.
- Con un error, "Aplicar" no pide nada ni cierra el panel: lleva el foco al primer campo erróneo.
- Los años no se intercambian ni se corrigen solos: la app no cambia lo escrito.
- El límite de 1900 lo fijó el designer.

## 7. "Solo disponibles": carga al bajar
La app oculta las no disponibles de lo cargado y pide más como ahora, al acercarse al final. Como
las ocultas no ocupan sitio, **puede pedir varias partes seguidas sin que la persona toque nada**,
hasta llenar la pantalla o terminar la lista. Siempre de una en una.

- Número: **"{d} disponibles de {M} obras"**. {M} es el total con los demás filtros (la misma regla
  que hoy: el anunciado, corregido al llegar al final). {d} son las disponibles encontradas hasta
  ese momento. Con una sola obra en total: "1 disponible de 1 obra" (2027-01-01; a "¿Lo cambio a
  "1 disponible de 1 obra"?", el usuario respondió: "si").
- Mientras quedan obras por revisar, debajo: **"Revisadas {r} de {M}"**, para que {d} no parezca el
  total. Al terminar desaparece y {d} es exacto. Al final de la lista, el indicador circular.
- Si aún no ha aparecido ninguna, no se muestra "0 disponibles": indicador en el centro, "Buscando
  disponibles…" y "Revisadas {r} de {M}". Los chips siguen arriba para poder salir.
- Todo revisado y ninguna: "Ninguna de las {M} obras está disponible" (con una sola, "La única obra
  no está disponible") y "Ver todas", que quita solo ese filtro.
- Si falla una parte, se detiene: se conserva lo cargado, con "No se pudieron cargar más
  resultados" y "Reintentar". Sin reintento automático.
- Quitar un filtro de origen, año o público, cambiar el orden o salir cancela la petición en curso
  y las siguientes.
- Quitar **solo "Solo disponibles"** (su chip, "Ver todas" o el panel) **no cancela la petición en
  curso**: se deja terminar y, a partir de ahí, se carga como siempre, al acercarse al final. A
  "¿Dejamos la app como está en ese caso y corregimos el diseño?", el usuario respondió: "Sí"
  (2027-01-01).
- Las tarjetas no cambian: siguen diciendo "Disponible".

## 8. Estados

| Estado | Qué se ve | Mockup |
|---|---|---|
| Sin filtros | "{M} obras", "Filtrar" y orden | A1 |
| Con filtros | Lo mismo más los chips; {M} es el de la lista filtrada | A3, Y5 |
| Cargando | Chips y tarjetas fantasma | S1 |
| Vacía por los filtros | "Ningún cómic con estos filtros" y "Quitar filtros" | S2 |
| Vacía sin filtros | El texto actual, sin "Filtrar" | explorar, L5 |
| Error o sin conexión | Chips, mensaje actual y "Reintentar" | S3 |
| Solo disponibles, cargando más | Número, "Revisadas" e indicador | D1 |
| Solo disponibles, ninguna aún | "Buscando disponibles…" | D2 |
| Solo disponibles, todo revisado | Número exacto | D3 |
| Solo disponibles, ninguna | Mensaje y "Ver todas" | D4 |
| Solo disponibles, falla una parte | Aviso y "Reintentar" | D5 |

Sin filtros activos, "Filtrar" sigue la regla del orden (no sale en la carga inicial, el error
inicial, la lista vacía ni con una sola obra). **Con filtros activos, "Filtrar" y los chips se ven
siempre**, para poder salir; el botón de orden se mantiene en la carga y el error.

## 9. Textos

| Dónde | Texto |
|---|---|
| Botón y panel | "Filtrar", "Quitar filtros", "Aplicar" |
| Origen | "Origen": "Todos", "Europeo", "Americano", "Manga" |
| Año | "Año": "Cualquiera", "Últimos 2", "Últimos 5", "Elegir años", "Publicados desde {año}", "Desde", "Hasta", "Basta con uno de los dos" |
| Errores de año | "Año de 4 cifras", "Entre 1900 y {año actual}", "No puede ser anterior a «Desde»" |
| Público | "Público": "Todos", "Adulto", "Adolescente", "Infantil" |
| Disponibilidad | "Solo disponibles", "Oculta las no disponibles en la González Garcés" |
| Chips de la lista | "Europeo", "Americano", "Manga", "Últimos 2 años", "Últimos 5 años", "Desde {a}", "Hasta {a}", "{a}–{b}", "Año {a}", "Adulto", "Adolescente", "Infantil", "Solo disponibles" |
| Número | "{M} obras" / "1 obra"; "{d} disponibles de {M} obras" / "1 disponible de {M} obras" / "1 disponible de 1 obra" (con una sola obra); "Revisadas {r} de {M}" |
| Carga y vacíos | "Buscando disponibles…", "Ningún cómic con estos filtros", "Ninguna de las {M} obras está disponible", "La única obra no está disponible", "Ver todas" |

## 10. Accesibilidad
- Botones y chips con área de 48 dp; el chip se ve de 32 dp.
- "Filtrar" se lee con el número de filtros activos; cada chip, "Quitar filtro: {nombre}" (un rango,
  "de 2015 a 2020").
- En el panel cada grupo es un encabezado con selección única; la opción elegida lleva marca, no
  solo color. Foco inicial en el título y, al cerrar, vuelve a "Filtrar".
- Los errores de año se anuncian y quedan unidos a su campo; llevan texto, no solo color rojo.
- Tras aplicar o quitar se anuncia el nuevo recuento o el estado vacío. Durante la carga seguida se
  anuncia "Buscando disponibles" una vez y el número al terminar, no en cada parte.
- Letra grande: botones, chips y campos pasan de línea sin elipsis; el panel se desplaza y
  "Aplicar" queda fijo.
- El indicador no gira con "reducir animaciones" (su soporte, sin verificar).
- Sin colores nuevos (panel `surfaceContainerLow`, errores `error`). Contraste sin verificar con
  herramienta.

## 11. Datos y dependencias (para el architect)
Comunicado por la sesión principal, no comprobado por el designer:
- `limit-yr=2022-2026` funciona.
- Filtrar el público por `ta.raw` funciona, y se pueden juntar varios grupos (probado en la web).
  El designer no tiene los nombres exactos de los valores; cada opción de la sección 3 puede
  necesitar más de uno.
- El filtro de disponibilidad de la web no sirve: filtra la app.

Por comprobar:
1. Año con un solo extremo o un solo año. Si la web no lo admite, se puede completar el otro (1900
   o el año en curso) sin cambiar nada de lo que se ve.
2. Año y público combinados con género, biblioteca, orden y paginación, y si el total anunciado
   sigue siendo fiable.
3. Origen: nombres de género de europeo, americano y manga como segundo límite. No se sabe cuántas
   obras no tienen origen marcado.
4. **Varias peticiones seguidas** con "Solo disponibles": ADR-007 parte de que una acción equivale
   a una petición útil. Con pocas disponibles, una lista larga puede pedirse entera (124 obras son
   7 partes de 20). Si hiciera falta un tope o una pausa, vuelve al usuario porque cambia lo que
   eligió. Partes más grandes acortarían la cadena (`count`, no verificado en HTML).

## 12. Pendiente
- La spec la cambia el usuario.
- Integrado en [explorar.md](explorar.md), [experience.md](../experience.md) (la carga seguida) y
  [visual-criteria.md](../visual-criteria.md).
