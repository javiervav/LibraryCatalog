# Temáticas en la ficha

Estado: **Approved** (2026-12-30): **posición C y estilo E2**. Respuesta literal del usuario,
transmitida por la sesión principal: "En cuanto a las temáticas, acepto las recomendadas: E2 y C".
Integrado en [ficha.md](ficha.md), [experience.md](../experience.md) y
[visual-criteria.md](../visual-criteria.md).

Mockup: [ficha-tematicas.html](../mockups/ficha-tematicas.html) (aproximación web, 339 dp). Las
demás posiciones y estilos que dibuja quedan descartados, solo como registro.

**Libros infantiles (Approved, 2027-01-01):** un libro de las salas infantiles de la González
Garcés muestra las pills de cómic y las infantiles que le correspondan, sin repetir nombres, y cada
una abre una lista solo con libros infantiles. **Nunca "Erótico"** en esos libros (usuario: "sí,
quita Erótico del lado infantil y sigue"). Las reglas de las secciones 2, 6 y 8 siguen iguales
para los libros de adultos; las de los infantiles están en
[explorar-infantil.md](explorar-infantil.md), sección 7, y su mockup
[explorar-infantil.html](../mockups/explorar-infantil.html). La sección 2 ya no limita a "solo las
14" en esos libros.

Petición, transmitida por la sesión principal. A "¿Pido al designer un boceto de la temática en la
ficha, con la opción A?" (solo las 14 temáticas de Explorar; al tocar una se abre su lista), el
usuario respondió: "sí, pide el boceto al designer. Que proponga varias, pero en mente tengo algo
como unas pills con el mismo color que aparece en Explorar."

## 1. Propósito
Saber de un vistazo de qué trata un cómic y, desde ahí, ojear otros de la misma temática.

## 2. Qué se muestra

**Regla:** una obra muestra las mismas temáticas en cuyas listas aparece, con una excepción: sin
ejemplares en la González Garcés las muestra igual, aunque no esté en esas listas (sección 7). Al
presentar la opción se había explicado al usuario así: "Una obra mostraría las mismas temáticas en
cuyas listas aparece".

- Solo las 14 temáticas de [Explorar](explorar.md), reconocidas por su nombre en castellano, con
  su nombre, icono y color. La correspondencia técnica la decide el architect.
- Cada obra tiene de 0 a varias. Se muestran **todas**, sin "y N más", en el orden de Explorar y
  sin repetidas.
- Sin ninguna (las novelas y algunos cómics) no aparece nada: ni título ni hueco.
- Las pills aparecen a la vez que la ficha, sin carga propia.

Lo comunicado por la sesión principal y no comprobado por el designer: las materias vienen en la
ficha ya descargada; en 5 cómics mirados había 1 o 2 temáticas (podría haber 3 o más); las novelas
no tienen ninguna; y los ejemplos son "El abismo del olvido" (Histórico, Social y político), "Hoka
Hey!" (Aventuras, Vida cotidiana) y "Batman: caballero maldito" (Superhéroes).

## 3. Posición (elegida: C)

**Después de los ejemplares y antes de "Datos", con el título de sección "Temáticas".** Respeta el
principio 2 de [experience.md](../experience.md): en la ficha, lo primero es dónde está el
ejemplar.

Cifras calculadas a mano con medidas nominales (pill de 32 dp en un área táctil de 48 dp, ancho de
339 dp, alto supuesto de 752 dp). Sin verificar en dispositivo ni en navegador; el mockup calcula
las suyas al abrirlo.

**Cuánto baja la disponibilidad, con letra normal:**

| Posición | 1 temática | 2 temáticas | 3 de nombre largo | Se ven al entrar |
|---|---|---|---|---|
| A. Bajo el año, junto a la portada (descartada) | 10 a 42 dp | 58 a 90 dp | hasta 138 dp | Sí |
| B. Fila bajo la cabecera (descartada) | 48 dp | 48 dp (96 si no caben juntas) | 144 dp | Sí |
| **C. Después de los ejemplares (elegida)** | **0** | **0** | **0** | Con 1 o 2 ejemplares |
| D. Al final, antes de "Autores" (descartada) | 0 | 0 | 0 | No, hay que desplazar |

| Posición | A favor | En contra |
|---|---|---|
| A | Parte de la identidad de la obra; con título corto y una temática casi no cuesta | La columna mide 211 dp: con dos pills es la que más empuja; la altura varía mucho |
| B | La más visible; como una etiqueta de género bajo el título | Baja la signatura y la sala; con letra grande, mucho |
| C | No toca la disponibilidad con ninguna cantidad ni tamaño de letra; visible sin desplazar en el caso corriente | Con 3 o más ejemplares, o letra grande, hay que desplazar; "Datos" baja unos 96 dp |
| D | Junto a "Autores", las dos puertas para seguir explorando | Fácil no llegar a verlas |

También se consideró meterlas dentro de "Datos": quedan casi tan lejos como en D y unas pills se
leen mal entre pares de etiqueta y valor. No se dibujó.

## 4. Estilo (elegido: E2)

**Fondo suave del color de la temática, icono en el color y nombre en `onSurface`.** Forma de
píldora, 32 dp de alto visible y área táctil de 48 dp, texto labelLarge (14 sp medio), icono de
18 dp, 8 dp delante y 16 dp detrás, 8 dp entre pills.

| Estilo | Qué es | A favor | En contra |
|---|---|---|---|
| E1 (descartado) | Fondo `surfaceContainer`, icono en color, texto `onSurface` | Idéntico a las casillas de Explorar; sin valores nuevos; sobrio | Poco color: se ve una pill gris con un icono |
| **E2 (elegido)** | Fondo suave del color, icono en el color, texto `onSurface` | Se lee como "pill de ese color"; el icono mantiene el vínculo con Explorar | Usa los fondos de la variante B, descartada en Explorar |
| E3 (descartado) | Fondo suave, sin icono, texto en el color | Más estrecha: caben más por línea | Menos reconocible; se pierde el icono |
| E4 (descartado) | Relleno del color intenso (en oscuro, tono claro con texto oscuro) | La más llamativa | Compite con la disponibilidad y con los botones |

El usuario prefirió la variante A frente a la B en las 14 casillas de Explorar, que no cambian.
Aquí son una o dos pills pequeñas, así que el fondo suave no pesa igual.

### Color

Los tonos de cada temática y sus fondos suaves están en
[visual-criteria.md](../visual-criteria.md), sección 1. Valores provisionales.

Contraste calculado a mano (WCAG 2.x, sin herramienta):

| Par | Claro | Oscuro | Umbral |
|---|---|---|---|
| Icono en el color de la temática sobre su fondo suave | 5,7 a 6,1 | 7,0 a 7,7 | 3 |
| Nombre (`onSurface`) sobre el fondo suave | más de 13 | más de 8,8 | 4,5 |

El fondo suave apenas contrasta con la pantalla: la pill se reconoce por el icono y el nombre, no
por su borde. Sin verde ni rojo, como en Explorar.

## 5. Nombres largos, tres o más y letra grande

- Las pills pasan a las líneas que hagan falta; cada línea ocupa 48 dp. El nombre nunca lleva
  elipsis: si no cabe en una línea, se parte dentro de la pill.
- Estimación a 339 dp: "Histórico" con "Social y político", y "Aventuras" con "Vida cotidiana",
  caben en una línea con letra normal y en dos al 150 %. Tres nombres largos con icono pueden
  ocupar tres líneas.
- La disponibilidad no cambia a ningún tamaño de letra, porque la sección va debajo.
- Descartada: una sola fila con desplazamiento lateral, que deja temáticas fuera de la vista.

## 6. Interacciones
- Tocar una pill abre la lista de esa temática, la misma de Explorar (título con su nombre, "{N}
  obras", orden "Más populares" por defecto). Se pide al tocar, nunca antes.
- La lista es de segundo nivel, sin barra inferior. Atrás vuelve a la ficha en el mismo punto.
- Se puede encadenar ficha, lista y ficha, como con "Autores".
- La obra de la que se viene no recibe trato especial en la lista.

## 7. Estados

| Estado | Qué ve la persona |
|---|---|
| Ideal | Título "Temáticas" y una o varias pills |
| Cargando la ficha | El esqueleto actual, sin hueco para temáticas |
| Sin ninguna temática | Nada: ni título ni hueco |
| Errores de la ficha y "Ya no está en el catálogo" | Sin pills |
| Sin ejemplares en la biblioteca | Las pills se muestran igual; la obra no está en las listas que abren |
| Lista abierta desde una pill | Sus estados de [explorar.md](explorar.md), sección 4: cargando, sin conexión, fallo del servicio, vacía y error al cargar más |

Las listas reúnen solo obras de la González Garcés (ADR-071), así que una obra sin ejemplares allí
muestra pills y no aparece en esas listas. Es la única excepción prevista a la regla de la sección 2
(sección 10).

## 8. Textos

| Elemento | Texto |
|---|---|
| Título de sección | Temáticas |
| Pill | Nombre de la temática, como en Explorar |
| Pill (descripción, solo voz) | Ver cómics de la temática {nombre} |

El título es "Temáticas" también con una sola, igual que "Autores".

## 9. Accesibilidad
- "Temáticas" es encabezado.
- Cada pill es un botón de 48 dp como mínimo que se lee "Ver cómics de la temática {nombre}"; el
  icono no se lee.
- La temática no se identifica solo por color: siempre lleva el nombre.
- Orden de foco: de izquierda a derecha y de arriba abajo.

## 10. Decisiones del usuario (2026-12-30)
"En cuanto a las temáticas, acepto las recomendadas: E2 y C".

1. **Posición:** C. Descartadas A, B y D.
2. **Estilo:** E2. Descartados E1, E3 y E4.
3. **Obras sin ejemplares en la González Garcés:** muestran sus pills. A "¿Muestro las pills
   también en las obras sin ejemplares en la González Garcés?" (recomendado mostrarlas;
   consecuencia: esa obra no estará en la lista que abre su pill), respuesta literal: "sí,
   muéstralas igual".

## 11. Para el architect (antes de implementar)
Sin anotar en `docs/open-questions.md`: el encargo se limitaba a `docs/design/`.

1. ¿Qué materias de la ficha corresponden a cada una de las 14 para que se cumpla la frase de la
   sección 2? El catálogo repite la misma temática en castellano, en gallego y con grafías
   distintas, y la lista se pide solo por el nombre en castellano (ADR-071).
2. ¿Cómo se garantiza que una materia parecida de un libro que no es cómic (por ejemplo, de novela
   histórica) no genere una pill?
3. La ficha necesitaría las temáticas en sus datos y poder abrir la lista de una temática: cambia
   contratos y navegación.
4. El diseño cuenta con que las pills aparecen con la ficha, sin petición ni carga propias. Si no
   es posible, vuelve a diseño.

La spec la actualiza el usuario.
