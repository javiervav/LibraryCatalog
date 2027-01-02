# Explorar (descubrir cómics por temática)

Estado: **Approved** (2026-12-30), con la **variante de color A**. Palabras del usuario,
transmitidas por la sesión principal: "Estoy entre A y B. De momento, que se implemente A y luego
ya probaré B, quiero ver cómo quedan en el dispositivo." La sesión principal lo tomó como
aprobación del diseño.

**Variante de color B (fondo suave por casilla): probada en el móvil y descartada** (2026-12-30).
Palabras del usuario, transmitidas por la sesión principal: "Me gusta la opción de antes, la A".
La A queda como está.

Mockup: [explorar.html](../mockups/explorar.html) (aproximación web; portadas y obras de ejemplo).

**Cambios Approved del 2027-01-01** ("Apruebo todo, incluido el filtro de los cómics"):

- Selector "Cómics / Infantil" sobre la cuadrícula; Explorar abre siempre en "Cómics" y desaparece
  la línea "Cómics por temática". Detalle y 12 casillas infantiles en
  [explorar-infantil.md](explorar-infantil.md).
- Botón "Filtrar" en la lista de una temática ([filtro-tematicas.md](filtro-tematicas.md)).

Lo que este documento dice de "solo cómics" vale para el lado "Cómics". explorar.html es anterior
y no dibuja ni el selector ni el filtro.

## 1. Decisiones del usuario

Recibidas a través de la sesión principal:

- Solo cómics.
- Casillas temáticas en cuadrícula de 2 columnas, como "Explorar juegos" de Google Play (icono y
  nombre).
- Sin "Europeo" ni "Americano": "Realmente creo que tiene más sentido temáticas tipo terror o
  fantasía".
- "Mete romántico y erótico también."
- 14 temáticas (sección 3).
- Un filtro vendrá más adelante: no se diseña aquí.

Decididas el 2026-12-30, las tres con la opción recomendada; respuesta literal del usuario,
transmitida por la sesión principal: "sí a las tres."

1. Explorar es la quinta entrada de la barra inferior.
2. Las etiquetas de la barra crecen como máximo hasta el 120 % de fuente.
3. Las tarjetas de la lista de una temática llevan el autor.

Ajuste del 2026-12-30, porque "Superhéroes" se partía a 339 dp con la letra al 115 %; respuesta
literal del usuario, transmitida por la sesión principal: "sí, junta el icono y el nombre y sin
vistas previas". En la casilla: 8 dp entre icono y nombre y 8 dp de relleno al final, en lugar de 12.

## 2. Propósito
Descubrir cómics de la Biblioteca González Garcés sin saber qué buscar: elegir una temática y
ojear sus obras, las más populares primero.

## 3. Pantalla "Explorar"

De arriba abajo:
1. Barra superior "Explorar".
2. Selector "Cómics / Infantil", fijo (sustituye desde el 2027-01-01 a la línea "Cómics por
   temática"; [explorar-infantil.md](explorar-infantil.md), sección 3).
3. Cuadrícula de 2 columnas, con 14 casillas en "Cómics". Márgenes de 16 dp, 8 dp entre casillas.
4. Barra inferior.

**Casilla (dirección A, aprobada):** fondo `surfaceContainer`, esquina de 16 dp, alto mínimo
64 dp, relleno de 12 dp salvo al final, de 8 dp; icono de 24 dp en su color (ver "Color en las casillas") a la izquierda, 8 dp y el nombre (14 sp
medio, `onSurface`, sin límite de líneas ni elipsis: la casilla crece, como las infantiles). Toda
la casilla se toca. Sin contadores (evita peticiones), sin portadas y sin fondos de color. Las dos
casillas de una fila tienen el mismo alto.

Cambio del 2027-01-02: antes decía "hasta 2 líneas". A "¿Corrijo el diseño para quitar el límite
de 2 líneas en las casillas de cómics?", el usuario respondió: "sí, corrige el diseño".

Orden fijo, de izquierda a derecha y de arriba abajo:

| Temática | Icono (Material Symbols Outlined) |
|---|---|
| Aventuras | `hiking` |
| Fantástico | `castle` |
| Ciencia ficción | `rocket_launch` |
| Terror | `skull` |
| Intriga y misterio | `fingerprint` |
| Humor | `sentiment_very_satisfied` |
| Histórico | `history_edu` |
| Biográfico | `person` |
| Vida cotidiana | `local_cafe` |
| Social y político | `campaign` |
| Superhéroes | `bolt` |
| Manga | `auto_stories` |
| Romántico | `local_florist` (no un corazón: ya significa Favoritos) |
| Erótico | `local_fire_department` |

Destino de la barra: `explore` (brújula). Los 15 nombres existen en el repositorio
`google/material-design-icons` (comprobado el 2026-12-30), con licencia Apache 2.0.

**Medidas a 339 dp de ancho** (cálculo a mano, sin verificar en dispositivo): columnas de unos
149 dp y unos 97,5 dp para el texto. "Intriga y misterio" y "Social y político" pasan a 2 líneas;
"Ciencia ficción" y "Vida cotidiana" quedan al límite. Las 7 filas ocupan unos 500 dp, así que con
letra normal deberían verse las 14 sin desplazar en un móvil de unos 800 dp de alto.

**Letra grande:** con la fuente al 130 % o más, 1 columna y la pantalla se desplaza (misma regla
que Novedades). En 2 columnas se partirían palabras como "Superhéroes".

**Límite estimado:** a 339 dp, "Superhéroes" solo cabe entero hasta el 120 % de fuente, y con muy
poco margen (necesita unos 97 dp de los 97,5); entre el 121 % y el 129 % se espera que se parta.
Extrapolado de la prueba del developer en emulador al 115 %; las medidas nuevas no se han
comprobado.

### Direcciones consideradas

| Dirección | Qué es | A favor | En contra |
|---|---|---|---|
| A (aprobada) | Icono a la izquierda del nombre | Como la referencia; baja; las 14 a la vista | Nombres largos en 2 líneas |
| B | Icono arriba, nombre centrado (88 dp) | Nombres más holgados, icono con más presencia | Unos 660 dp: hay que desplazar; densidad menor |
| C | Lista de 1 columna | Nada se parte; la mejor con letra grande | No es la cuadrícula pedida; unos 800 dp |

### Color en las casillas (Approved: variante A)

El usuario preguntó: "qué opinas de meter algo de color en la pantalla? No te parece un poco
sosa?" y, tras compararlas en el mockup (sección "Color"), eligió implementar la A y probar la B
más adelante; probada la B en el móvil, se quedó con la A. El color se limita a Explorar.
(Ampliado el 2026-12-30: las temáticas llevan color también en las pills de la ficha, con los
fondos suaves de la B; las casillas no cambian. Ver [ficha-tematicas.md](ficha-tematicas.md).)

| Opción | Qué es | A favor | En contra |
|---|---|---|---|
| A (aprobada) | Fondo `surfaceContainer`; solo el icono en color, como Google Play | Alegra sin competir con el resto de la app; el texto no cambia | La menos vistosa |
| B (probada y descartada) | Fondo suave de color por casilla e icono del mismo tono | Más viva; el texto sigue en `onSurface` | 14 fondos pesan más y se separa más del resto |
| C | Fondo de color intenso, texto e icono blancos | La más llamativa | Rompe el tono sobrio; en oscuro deslumbra más y el borde de la casilla contrasta poco con el fondo |

- Sin verde ni rojo, que indican disponibilidad. Ocho tonos (azul, índigo, violeta, magenta,
  naranja, ocre, cian y gris azulado), que se repiten entre las 14.
- El color es decorativo: cada temática se sigue identificando por nombre e icono.
- Contraste estimado a mano, sin herramienta: icono sobre fondo y blanco sobre color intenso por
  encima de 4,5:1. A verificar.
- Es una excepción al "único acento azul"; los valores (provisionales) están en
  [visual-criteria.md](../visual-criteria.md), sección 1.

### Estados de la pantalla "Explorar"
Las casillas son fijas, dentro de la app: **no tiene carga, vacío ni error**, no hace peticiones
y se ve igual sin conexión. El fallo, si lo hay, aparece al abrir una temática.

## 4. Lista de una temática

Sigue el patrón de [Obras de un autor](mas-de-este-autor.md). Segundo nivel, sin barra inferior.

1. Barra superior con atrás y el nombre de la temática (1 línea).
2. Fila con "{N} obras" y, a la derecha, el botón de orden con menú. Se desplaza con la lista.
3. Tarjetas como las de la lista de un autor más el autor: portada de 64 × 96 dp, título
   (2 líneas), autor (1 línea con elipsis; si no hay, se omite), año y disponibilidad.
4. Pie: carga de más resultados (de 20 en 20) o error con "Reintentar".

- **Orden:** "Más populares" (por defecto), "Más recientes", "Más antiguas". Cambiarlo vuelve a
  pedir la lista y la muestra desde arriba. No se recuerda al salir.
- **Número:** la misma regla que en la lista de un autor. Con más de 20 se muestra el que anuncia
  el catálogo y se corrige al llegar al final (casi nunca, en temáticas de cientos de obras).
- **Autor en la tarjeta:** sí (decisión 3).

### Estados

| # | Estado | Qué ve la persona | Mockup |
|---|---|---|---|
| 1 | Ideal | Número, orden y tarjetas | L1, L2 |
| 2 | Cargando | Título y tarjetas fantasma, con brillo (sin él con "reducir animaciones") | L3 |
| 3 | Pidiendo otro orden | Número y botón (orden nuevo) y tarjetas fantasma | |
| 4 | Cargando más | Indicador circular bajo la última tarjeta | |
| 5 | Error al cargar más | Lo cargado se conserva; "No se pudieron cargar más resultados" y "Reintentar" | |
| 6 | Sin conexión | "Sin conexión", texto y "Reintentar" | L4 |
| 7 | Error del servicio | "El catálogo no responde", texto y "Reintentar" | |
| 8 | Vacía | "No hay cómics de esta temática en la biblioteca". Sin botón | L5 |

Si falla el primer pedido de otro orden, el botón se mantiene sobre el error para poder volver al
anterior. Sin control de orden en la carga inicial, el error inicial, la lista vacía y con una
sola obra.

## 5. Barra inferior

**Búsqueda, Explorar, Tarjeta de socio (botón redondo), Novedades, Favoritos**, en cinco huecos
iguales: el botón vuelve a quedar en el centro. A 339 dp cada hueco mide unos 68 dp.

- "Novedades", la etiqueta más larga, mide unos 55 dp a 11 sp: cabe hasta un 120 % de fuente y
  no cabe al 130 % (cálculo a mano, sin verificar).
- **Decidido:** las etiquetas de la barra crecen como máximo hasta el 120 % (L7 del mockup).
  Cambia la regla anterior de que crecen con la fuente (visual-criteria.md, sección 5, ya
  actualizada). Descartadas: sin etiquetas al 130 % o más, o
  etiquetas con elipsis.
- El puntito de Novedades no cambia y cabe en el hueco.
- Atrás desde Explorar vuelve a Búsqueda; volver a tocar "Explorar" lleva arriba; cambiar de
  pestaña conserva la posición.
- **La barra queda llena** (Material 3 admite como máximo 5 destinos): préstamos y renovación
  necesitarán otro sitio. No se diseña aquí.

## 6. Filtro
Approved el 2027-01-01: botón "Filtrar" junto al orden, panel inferior y chips
([filtro-tematicas.md](filtro-tematicas.md); en las listas infantiles,
[explorar-infantil.md](explorar-infantil.md), sección 6).

## 7. Interacciones
- Tocar una casilla abre su lista y la pide en ese momento, nunca antes.
- Tocar una tarjeta abre la ficha. Atrás vuelve a la lista en la misma posición, sin pedirla de
  nuevo; otro atrás vuelve a Explorar.
- Atrás con la petición en curso la cancela.
- Transiciones de la navegación por defecto; el mismo desvanecimiento al volver.
- Rotar conserva la lista, la posición y el orden.

## 8. Textos

| Elemento | Texto |
|---|---|
| Barra y título | Explorar |
| Selector | Cómics / Infantil |
| Temáticas | Las 14 de la sección 3 (las infantiles, en explorar-infantil.md) |
| Número | {N} obras / 1 obra |
| Orden | Más populares / Más recientes / Más antiguas |
| Cargando (solo lector de pantalla) | Buscando… |
| Vacía | No hay cómics de esta temática en la biblioteca |
| Sin conexión | Sin conexión / No se pudo conectar con el catálogo. Comprobar la conexión e intentar de nuevo. |
| Servicio | El catálogo no responde / El servicio del catálogo ha fallado. Intentar de nuevo en unos minutos. |
| Error al cargar más | No se pudieron cargar más resultados |
| Botón | Reintentar |

## 9. Accesibilidad
- Cada casilla es un botón de al menos 64 dp que se lee con su nombre; el icono es decorativo.
  Ninguna temática se distingue solo por icono o color.
- Orden de foco: por filas, de izquierda a derecha.
- El título de la lista es encabezado. El selector es un grupo de selección única.
- Orden: botón de 48 dp como mínimo, se lee "Ordenar: más populares"; menú de selección única
  con marca en la opción activa; con letra grande el botón baja de línea.
- Iconos de color sobre `surfaceContainer`: por encima de 4,5:1 (estimado a mano, sin
  herramienta; a verificar); texto `onSurface` sobre el mismo fondo, 14,8:1 (visual-criteria.md).
- Al 200 % de fuente: 1 columna, nombres sin elipsis, las casillas crecen.

## 10. Para el architect
Resuelto después en ADR-071: se consulta por nombre de género, no por código. Lo que sigue es lo
que se preguntó.

Información recibida de la sesión principal, no comprobada por el designer: la web filtra por
código de materia (castellano `OR` gallego), ordena por `popularity_dsc` y devuelve de 12 a 1500
obras por temática, en páginas de 20.

1. ¿Existen códigos fiables para las 14, en particular Romántico, Erótico y Manga?
2. ¿Qué garantiza que la consulta devuelva **solo cómics**?
3. ¿`popularity_dsc` y el orden por año funcionan con códigos unidos por `OR`, el filtro de
   biblioteca y la paginación?
4. Los códigos irían fijos en la app: ¿qué pasa si el catálogo los cambia?
5. Quinta entrada de la barra y etiquetas con tope de escala: ¿qué exige en la navegación?

## 11. Cambios que necesitaría la spec (la cambia el usuario)
- Función nueva "Explorar": cómics por temática, ordenados por popularidad o año.
- Barra: Búsqueda, Explorar, tarjeta, Novedades y Favoritos.
- Fuentes de datos: la consulta por nombre de género (ADR-071).
