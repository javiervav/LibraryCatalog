# Explorar: selector "Cómics / Infantil"

Estado: **Approved** (2027-01-01). Palabras del usuario, transmitidas literalmente por la sesión
principal: "1. La app no tiene que recordar. Que abra siempre el primer elemento (cómics). 2.
Apruebo 3. Hay alguna forma de mostrar todas las que correspondan y, si se hace click, sólo se
muestren las infantiles?" y, a la propuesta siguiente, "Apruebo todo, incluido el filtro de los
cómics". Los detalles que el usuario no fijó están en la sección 12.

Cambia [explorar.md](explorar.md), [ficha-tematicas.md](ficha-tematicas.md) y
[ficha.md](ficha.md) en lo que aquí se dice.

Mockup: [explorar-infantil.html](../mockups/explorar-infantil.html) (aproximación web; obras y
cifras inventadas).

## 1. Lo que había dicho el usuario antes
Transmitido por la sesión principal:

- "No, me he equivocado, no es lo que quiero. Las categorías en el Explorador deben ser temáticas
  como estaba antes: Drama, Humor, Terror, etc."
- "Me interesa que libros como Antón Piñón aparezcan, es algo que utilizaré. Pero no quiero que
  aparezcan libros de adultos".
- Eligió el selector "Cómics / Infantil".
- "Me valen esas 12 casillas".

El bloque por edades de la primera versión quedó rechazado.

## 2. Propósito y límites
Ojear libros infantiles por temática sin saber qué buscar.

- Solo libros infantiles (0 a 13) que se puedan llevar en préstamo. Prestable no es lo mismo que
  disponible: un libro prestable puede estar prestado.
- Solo entra lo que el catálogo marque como infantil **y** con esa temática. Un libro infantil sin
  ninguna de las 12 no sale en ninguna casilla, aunque el buscador lo encuentre. El designer no ha
  comprobado en qué casillas sale Antón Piñón.
- "Sin libros de adultos" depende de que el catálogo los marque bien (sección 5.2).

## 3. Pantalla "Explorar"
De arriba abajo:

1. Barra superior "Explorar".
2. **Selector** de dos opciones, "Cómics" y "Infantil" (botones segmentados de Material 3,
   selección única): 40 dp visibles en 48 dp táctiles, ancho completo, márgenes de 16 dp y 8 dp
   por debajo. Fijo: no se desplaza con las casillas.
3. Cuadrícula de 2 columnas: las 14 de cómics o las 12 infantiles.
4. Barra inferior, sin cambios.

**Cómics:** las mismas casillas, orden, colores y listas de antes. Desaparece la línea "Cómics por
temática", que repetiría lo que ya dice el selector.

**Casillas infantiles:** la misma casilla de los cómics (fondo `surfaceContainer`, esquina de
16 dp, alto mínimo 64 dp, icono de 24 dp en color, nombre 14 sp medio en `onSurface`, sin
contadores ni portadas). Donde la temática coincide con una de cómic, mismo icono y tono.

| Casilla | Icono (Material Symbols Outlined) | Tono | Equivale en Cómics a |
|---|---|---|---|
| Cuentos | `menu_book` | Azul | |
| Animales | `pets` | Ocre | |
| Aventuras | `hiking` | Naranja | Aventuras |
| Fantasía | `castle` | Violeta | Fantástico |
| Humor | `sentiment_very_satisfied` | Ocre | Humor |
| Misterio | `fingerprint` | Índigo | Intriga y misterio |
| Miedo | `skull` | Gris azulado | Terror |
| Vida real | `home` | Cian | Vida cotidiana (casa en vez de taza) |
| El mundo que me rodea | `public` | Azul | |
| Poesía y canciones | `music_note` | Magenta | |
| Libros con sorpresa | `redeem` | Naranja | |
| Cómic | `comic_bubble` | Violeta | |

Orden fijo, por filas, como en la tabla. Sin colores nuevos (los ocho tonos de
[visual-criteria.md](../visual-criteria.md), sección 1); sin verde ni rojo. Los iconos nuevos
existen en `google/material-design-icons` (comprobado el 2027-01-01).

**Medidas a 339 dp** (cálculo a mano, sin verificar en dispositivo; alto supuesto de 752 dp):

- Infantil: unos 480 dp de 576 disponibles; se ven las 12 sin desplazar.
- Cómics: unos 552 dp; se ven las 14.
- "El mundo que me rodea", "Poesía y canciones" y "Libros con sorpresa" ocupan 2 líneas. Con la
  fuente ampliada pueden llegar a 3: la casilla crece, sin elipsis.

**Letra grande:** con 130 % o más, 1 columna en los dos lados. El selector sigue fijo y las
casillas se desplazan.

**Estados:** casillas fijas; sin carga, vacío ni error, y sin peticiones al abrir ni al cambiar de
lado.

## 4. El lado del selector no se recuerda
Explorar abre **siempre en "Cómics"**: "La app no tiene que recordar. Que abra siempre el primer
elemento (cómics)."

Mientras la app sigue abierta, el lado elegido se mantiene al cambiar de pestaña, al volver de una
lista y al rotar, y cada lado conserva su posición (sección 12). Volver a tocar "Explorar" lleva
arriba sin cambiar de lado. Atrás va a Búsqueda desde cualquiera de los dos. No se cambia de lado
deslizando.

Descartadas, solo como registro: recordar el lado siempre (propuesta del designer).

## 5. Lista de una temática infantil

### 5.1 Pantalla
La [lista de una temática](explorar.md) de siempre: barra con atrás y el nombre de la casilla,
número de obras, orden ("Más populares" por defecto, "Más recientes", "Más antiguas"), tarjetas con
portada, título, autor, año y disponibilidad, de 20 en 20.

- **Título:** el nombre tal cual ("Humor").
- **Tamaño:** "Humor" ronda las 1000 obras y "Aventuras" las 2000 (cifras recibidas, sin comprobar
  por el designer). "Más populares" da el punto de entrada, al volver se conserva la posición y
  acotar por edad es lo que de verdad reduce (sección 6).

### 5.2 "Cómic": solo de 6 a 13
La casilla "Cómic" reúne **solo de 6 a 13**. Según la sesión principal, en 0 a 5 hay cómics de
adultos mal catalogados.

- Coste: los cómics de verdad para 0 a 5 no salen en "Cómic".
- No cierra del todo el problema: si esos mismos registros llevan además otra temática, podrían
  salir en esa casilla. Sin comprobar. Si ocurre, vuelve a diseño y al usuario.
- Un cómic infantil con la materia "Erótico", si existiera, podría salir aquí; lo que no hay es
  pill ni lista "Erótico" (sección 7.2).

## 6. Filtro en las listas infantiles
Usa la forma de [filtro-tematicas.md](filtro-tematicas.md): botón "Filtrar" junto al orden, panel
inferior, una opción por criterio, "Aplicar", "Quitar filtros" y chips con X.

| Criterio | Opciones |
|---|---|
| Edad | Todas, 0 a 5, 6 a 8, 9 a 13 |
| Año | Cualquiera, Últimos 2, Últimos 5, Elegir años |
| Solo disponibles | Sí / no |

- Sin "Origen" ni "Público": "Edad" ocupa el lugar de este último.
- En "Cómic", "Edad" solo ofrece Todas, 6 a 8 y 9 a 13, con la ayuda "En Cómic no salen los de 0 a
  5 años".
- Años a mano, errores, "Solo disponibles" con carga al bajar, cuándo se ve el botón y qué se
  conserva: como en filtro-tematicas.md, secciones 5 a 8. Los filtros no se recuerdan al salir de
  la lista.

## 7. "Temáticas" en la ficha de un libro infantil

### 7.1 Cuándo es infantil
La app lo sabe por la **sala de la González Garcés**: "Infantil e Xuvenil" o "Depósito infantil"
(nombres recibidos de la sesión principal, no comprobados por el designer). Un libro juvenil de
esas salas se comporta igual. Los libros de adultos no cambian.

### 7.2 Qué pills se ven
- **Todas las que correspondan**, de cómic y de infantil (las 12), **salvo "Erótico"**: de las 14
  de cómic valen 13.
- **"Erótico" no existe en el lado infantil:** ni pill ni lista, aunque la ficha tenga esa materia.
  A "¿Quito la etiqueta y la lista \"Erótico\" del lado infantil y sigo con el paso 2?", el
  usuario respondió: "sí, quita Erótico del lado infantil y sigue". Se le avisó de que, si hubiera
  algún cómic así, aún podría salir en la casilla "Cómic". El lado de adultos no cambia.
- Dos con el mismo nombre ("Aventuras", "Humor") salen **una sola vez**. Nombres distintos se
  muestran los dos, aunque se parezcan ("Terror" y "Miedo", "Fantástico" y "Fantasía").
- Misma sección, posición (después de los ejemplares) y estilo E2 que ya hay, con el icono y el
  color de su casilla. Sin ninguna, no aparece nada.
- Un cómic de 0 a 5 **sí** muestra la pill "Cómic": la ficha no dice la edad (ADR-080, aceptado el
  2027-01-01; palabras del usuario, transmitidas literalmente por la sesión principal: "acepto
  ADR-078, ADR-079 y ADR-080").
- Una temática se muestra si su nombre está entre las materias de la ficha, aunque el libro pueda
  faltar en la lista que abre (ADR-080, opción A). En los libros infantiles esto sustituye a "las
  mismas temáticas en cuyas listas aparece".

### 7.3 Qué abre cada pill
Siempre una lista **solo con libros infantiles**:

| Pill | Lista que abre |
|---|---|
| Nombre de una de las 12 casillas (también "Aventuras" y "Humor") | La misma de Explorar, lado Infantil |
| Nombre que solo está en Cómics ("Superhéroes", "Terror"...; nunca "Erótico", sección 7.2) | Los cómics de esa temática de 6 a 13 |

La lista de cómics de 6 a 13 es como la de la sección 5: título con el nombre de la temática y el
filtro de la sección 6, con "Edad" en Todas, 6 a 8 y 9 a 13.

El libro puede no estar en la lista que abre: un juvenil (llega hasta los 13 años), un cómic de 0
a 5 desde la pill "Cómic", o una materia que el catálogo no recoge como género (en las pruebas,
"Humor" en un libro de Antón Piñón).

Descartadas, solo como registro: pills solo infantiles; las dos familias con "Humor infantil"
junto a "Humor"; y no mostrar pills.

## 8. Estados de la lista

| Estado | Qué ve la persona | Mockup |
|---|---|---|
| Ideal | Número, orden, "Filtrar" y tarjetas | L1, L2 |
| Cargando | Título y tarjetas fantasma | L3 |
| Vacía (improbable) | "No hay libros infantiles de esta temática en la biblioteca" | L4 |
| Sin conexión | "Sin conexión", texto y "Reintentar" | L5 |
| Error del servicio | "El catálogo no responde", texto y "Reintentar" | L6 |
| Error al cargar más | Lo cargado se conserva; aviso y "Reintentar" | L7 |
| Cargando más, pidiendo otro orden | Como en explorar.md, sección 4 | |
| Vacía por los filtros | "Ningún libro con estos filtros" y "Quitar filtros" | F5 |
| Solo disponibles, buscando | "Buscando disponibles…" y "Revisadas {r} de {M}" | F6 |
| Solo disponibles, ninguna | "Ninguna de las {M} obras está disponible" y "Ver todas" | F7 |

## 9. Textos

| Dónde | Texto |
|---|---|
| Selector | "Cómics", "Infantil" |
| Casillas y título de lista | Los 12 nombres de la sección 3 |
| Vacía | "No hay libros infantiles de esta temática en la biblioteca" |
| Filtro, edad | "Edad": "Todas", "0 a 5", "6 a 8", "9 a 13"; ayuda en "Cómic": "En Cómic no salen los de 0 a 5 años" |
| Chips de edad | "0 a 5 años", "6 a 8 años", "9 a 13 años" |
| Vacía por filtros | "Ningún libro con estos filtros" (en cómics se mantiene "Ningún cómic…") |
| Pill de un libro infantil (solo voz) | "Ver libros infantiles de la temática {nombre}"; si abre cómics, "Ver cómics infantiles de la temática {nombre}" |

El resto, como en explorar.md y filtro-tematicas.md.

## 10. Accesibilidad
- El selector es un grupo de selección única; la opción activa lleva marca de verificación además
  del fondo. Área táctil de 48 dp.
- Orden de foco: selector y casillas por filas. Cada casilla es un botón de 64 dp como mínimo, se
  lee con su nombre y el icono es decorativo.
- Nada se distingue solo por color.
- Iconos sobre `surfaceContainer` y pills: los mismos pares ya aprobados (contraste calculado a
  mano, sin herramienta).
- El chip de edad se quita con "Quitar filtro: 0 a 5 años".

## 11. Para el architect
Anotado también en [open-questions.md](../../open-questions.md). Nada comprobado por el designer.

1. ¿Qué consulta da cada una de las 12 casillas, con solo infantil, prestables y sin vídeos ni
   música? Si una necesita varios nombres de género, en los cómics no se pudieron sumar (ADR-071).
2. ¿Se puede dejar fuera 0 a 5 en "Cómic"? ¿Salen cómics de adultos en las otras 11?
3. Con listas de 1000 a 2000 obras: ¿popularidad, orden por año, paginación y número fiables?
4. Filtro: un tramo de edad, año y, con "Solo disponibles", varias peticiones seguidas.
5. Ficha: resuelto en ADR-080. Las temáticas salen de las materias de la ficha ya descargada; la
   edad no viene en ella.
6. Lista de cómics de una temática limitada a 6 a 13: ¿qué consulta?

## 12. Detalles no fijados al aprobar
Opción más conservadora en cada caso.

**Confirmados por el usuario (2027-01-01)**, con las palabras "Sí, las tres me valen", transmitidas
literalmente por la sesión principal:

1. Explorar abre en "Cómics" al arrancar la app y mantiene el lado mientras sigue abierta.
2. Sin ejemplares en la González Garcés no hay sala: las pills funcionan como hoy, así que un cómic
   infantil en ese caso abre listas con cómics de adultos.
3. Solo se juntan las pills de nombre idéntico (sección 7.2).

**Fijados por el designer, sin confirmación:**

4. "Aventuras" y "Humor", ya unidas, abren la lista infantil (libros y cómics), no solo cómics.
5. Orden de las pills: primero las de Cómics, como hoy, y después las infantiles que falten.
6. La lista abierta desde una pill no dice "infantil" en el título.
7. Los cómics de 6 a 13 usan el filtro infantil (sin "Origen") y sin línea de ayuda.
8. Una obra es infantil si **algún** ejemplar de la González Garcés está en esas dos salas.

Los puntos 4 y 8 están además recogidos en ADR-080, aceptado el 2027-01-01.

La spec la cambia el usuario.
