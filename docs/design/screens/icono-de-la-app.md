# Icono de la app (icono de lanzador)

Estado: **Approved** (2026-12-11), **opción 1 (libro abierto)**. Palabras del usuario:
"escojo la opción 1". Las opciones 2, 3, 4 y 5 quedan **descartadas** (se conservan como registro
en la sección 4). Mockup de las cinco opciones:
[mockups/icono-app-opciones.html](../mockups/icono-app-opciones.html) (ábrelo en el navegador;
la casilla de arriba muestra las guías de zona segura). La opción elegida está en la sección
`#opcion-1` del mockup.

## 1. Qué hay ahora

El icono actual es la plantilla por defecto de Android Studio: el robot de Android en blanco
sobre un fondo verde #3DDC84 con cuadrícula (`app/src/main/res/drawable/ic_launcher_foreground.xml`
y `ic_launcher_background.xml`, más los `.webp` de `mipmap-*`). Es adaptativo y declara la capa
monocroma, pero esta reutiliza el mismo robot. No dice nada de la app y no usa la paleta.

## 2. Alcance del criterio "sin arcos"

El criterio de no usar arcos SVG (`A`) viene de `docs/architecture/conventions.md` y se aplicó a
los **iconos de la interfaz** de Compose, donde un icono se veía mal por la interpretación de las
banderas de los arcos. **No consta como regla para el icono del lanzador**, que es un
VectorDrawable XML interpretado por el sistema. Aun así, por prudencia y para que la conversión
sea sin pérdidas, las cinco opciones se dibujaron **sin arcos**: rectángulos, líneas y curvas
cúbicas. Si el architect prefiere otra norma para el lanzador, que la fije él.

## 3. Reglas comunes de las cinco opciones (registro)

- Lienzo de 108 × 108 dp; motivo dentro del círculo central de 66 dp (centro 54,54, radio 33).
  Comprobado a mano contra las esquinas más alejadas de cada dibujo; **no medido con herramienta**.
- Sin texto pequeño. Solo formas simples, sin filtros, máscaras SVG ni degradados.
- Sin logotipos ni marcas de la Xunta, la Rede de Bibliotecas ni Koha, ni símbolos regionales.
- Monocroma: silueta de una sola tinta, hecha aparte.
- Los azules y neutros salen del tema de la app (`visual-criteria.md`, sección 1).

## 4. Las cinco opciones

### Opción 1. Libro abierto — **ELEGIDA (Approved, 2026-12-11)**
- **Concepto:** libro abierto, páginas blancas y azul claro con tapa azul pálido.
- **Paleta:** fondo #0061A4; páginas #FFFFFF y #D1E4FF; tapa #9FCAFF.
- **Por qué:** es la más coherente con la app (mismo azul que `primary`) y la más fácil de
  reconocer como "biblioteca" a 48 dp.
- **Riesgos conocidos (aceptados al elegirla):** es el motivo más habitual en apps de lectura;
  poco distintiva. Sobre un lanzador azul se mezcla.

### Opción 2. Lupa sobre libro — descartada
- **Concepto:** libro de pie con lomo y una lupa al lado.
- **Paleta:** fondo #001D36; libro #D1E4FF; lomo #9FCAFF; lupa #FFFFFF; cristal #0061A4.
- **Por qué:** cuenta qué hace la app (buscar libros); el fondo marino destaca sobre lanzadores
  claros y es sobrio.
- **Riesgos:** más detalle; las líneas de página desaparecen a 48 dp y en la monocroma. La lupa
  recuerda al botón de buscar de la app y a muchos buscadores.

### Opción 3. Estantería de lomos — descartada
- **Concepto:** cinco lomos de alturas distintas sobre una balda.
- **Paleta:** fondo #F5B642 (ámbar); lomos #0B2A4A, #0061A4 y #FFF6E0; balda #0B2A4A.
- **Por qué:** remite a la signatura y a la estantería; el ámbar la distingue de las apps azules.
- **Riesgos:** se aparta del azul de la app (acento nuevo); a 48 dp los lomos son franjas; en la
  monocroma los huecos entre lomos son finos.

### Opción 4. Carné con código de barras — descartada
- **Concepto:** carné blanco con foto, líneas de nombre y código de barras.
- **Paleta:** fondo #0B6E69 (verde azulado); carné #FFFFFF; foto y nombre #0B6E69; barras #06403D.
- **Por qué:** enlaza con la tarjeta de socio y con el icono de código de barras del botón
  central de la barra inferior; es distinto de un libro.
- **Riesgos:** puede leerse como "tarjeta de crédito"; el código se vuelve una trama a 48 dp; no
  habla de buscar libros. Acento nuevo.

### Opción 5. La inicial G — descartada
- **Concepto:** una G grande y geométrica (Biblioteca González Garcés).
- **Paleta:** fondo #D1E4FF; letra #0061A4; remate #001D36.
- **Por qué:** la más simple y limpia; muy legible a cualquier tamaño.
- **Riesgos:** una letra no dice "catálogo" ni "libros"; parece genérica. Fondo claro: sobre un
  lanzador blanco el borde se aprecia poco.

## 5. Recomendación del designer (registro; el usuario eligió otra opción)

El designer recomendó la opción 2 (lupa sobre libro), con la 3 como segunda. El usuario escogió
la 1, que el designer había descrito como "la opción segura". La decisión es del usuario y queda
cerrada.

## 6. Criterios de aceptación para la implementación (solo opción 1)

Los comprobará el reviewer. Fuente de las formas: el SVG de la opción 1 en
`mockups/icono-app-opciones.html` (símbolos `bg1`, `fg1`, `mn1`). Las coordenadas de abajo son
las de ese SVG sin cambios, salvo lo indicado en 6.5.

### 6.1 Estructura

1. Icono adaptativo con tres capas: fondo, primer plano y monocroma. Cada una es un
   VectorDrawable de **108 dp × 108 dp con viewport 108 × 108** (`width/height="108dp"`,
   `viewportWidth/viewportHeight="108"`). Sin recursos externos, sin degradados, sin arcos.
2. El icono redondo usa las mismas capas.
3. Sustitución: el robot por defecto (primer plano, fondo, cuadrícula y los `.webp` de
   `mipmap-*`) deja de usarse.
4. Los colores de este documento son solo del icono; no se añaden al tema de la interfaz.

### 6.2 Capa de fondo (opaca, a todo el lienzo)

Un solo path, relleno `#0061A4`:

- `M0,0 L108,0 L108,108 L0,108 Z`

### 6.3 Capa de primer plano (color)

Tres paths, **en este orden** (el primero queda debajo), todos solo relleno (sin trazo), con
`fillType` por defecto. Solo comandos `M`, `L`, `C`, `Z` en mayúscula (coordenadas absolutas):

| # | Elemento | Relleno | pathData |
|---|----------|---------|----------|
| 1 | Tapa (base curva bajo las páginas) | `#9FCAFF` | `M31,70 C38,68 46,69 54,73 C62,69 70,68 77,70 L77,72.5 C70,70.5 62,71.5 54,75.5 C46,71.5 38,70.5 31,72.5 Z` |
| 2 | Página izquierda | `#FFFFFF` | `M52,45 C46,41 38,40 31,42 L31,67 C38,65 46,66 52,70 Z` |
| 3 | Página derecha | `#D1E4FF` | `M56,45 C62,41 70,40 77,42 L77,67 C70,65 62,66 56,70 Z` |

Geometría de referencia: el motivo ocupa x 31–77 e y 40–75,5 aproximadamente; entre las dos
páginas hay un hueco de fondo de 4 dp en el centro (x 52 a 56), que es el lomo.

### 6.4 Capa monocroma (silueta de una tinta)

Propia, no se reutiliza el primer plano en color. Mismos tres paths que arriba, mismas
coordenadas, **todos con el mismo relleno opaco** (p. ej. `#FF000000`; el sistema la tiñe y solo
usa el canal alfa) y sin trazos:

1. `M31,70 C38,68 46,69 54,73 C62,69 70,68 77,70 L77,72.5 C70,70.5 62,71.5 54,75.5 C46,71.5 38,70.5 31,72.5 Z`
2. `M52,45 C46,41 38,40 31,42 L31,67 C38,65 46,66 52,70 Z`
3. `M56,45 C62,41 70,40 77,42 L77,67 C70,65 62,66 56,70 Z`

Se lee como libro abierto: dos páginas, un hueco central de 4 dp y la tapa bajo ellas. Las
páginas y la tapa quedan separadas por un hueco de unos 3 dp (a 48 dp es fino; se comprobará en
el dispositivo, ver 6.7). Declarada como `<monochrome>` en el XML del icono adaptativo
(Android 13+).

### 6.5 Corrección respecto al SVG

El SVG del mockup usa un `<rect>` para el fondo y `fill="currentColor"` en la monocroma. Un
VectorDrawable **no admite `<rect>`** ni `currentColor`: por eso el fondo se escribe como path
(6.2) y la monocroma lleva un color opaco fijo (6.4). Los tres paths del libro **no usan nada no
admitido** (ni arcos, ni trazos, ni máscaras, ni transformaciones) y pasan tal cual.

### 6.6 Zona segura y tamaños

- Todo el motivo cabe en el círculo central de 66 dp (centro 54,54, radio 33). Punto más
  alejado: esquinas inferiores de la tapa (31 y 77, y 75,5), a unos 31,5 dp del centro; margen de
  unos 1,5 dp. Comprobado a mano, **no medido con herramienta**. La máscara circular y la de
  cuadrado redondeado no recortan el dibujo.
- Reconocible a 48 dp y a 72 dp, sobre fondo claro y oscuro del lanzador.

### 6.7 Comprobaciones

- Sin texto y sin marcas de terceros.
- Contraste de los colores del icono: **no verificado con herramienta**; se comprobará al
  implementar.
- En dispositivo, el usuario lo mira en su móvil (círculo o la forma que use su lanzador) y con
  iconos temáticos activados, y confirma.

## 7. Estado y siguientes pasos

- Aprobado: opción 1, 2026-12-11. Palabras del usuario: "escojo la opción 1".
- Siguiente: el developer implementa los tres VectorDrawable y el XML adaptativo según la
  sección 6. Si el architect quiere un ADR para el icono del lanzador, lo decide él.
- No se ha modificado código ni `res/` al escribir este documento.
