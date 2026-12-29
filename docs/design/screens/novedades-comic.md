# Pantalla: Novedades de cómic (adultos)

Estado: **Approved (2026-12-29)**. Palabras del usuario, transmitidas literalmente por la sesión
principal: "M2, apruebo el diseño". La pregunta era cuál de las marcas elegía y si aprobaba el
diseño completo, avisando de que M2 tapa parte de la portada y obliga a cambiar la spec.
Mockup: [novedades-comic.html](../mockups/novedades-comic.html) (aproximación web; las portadas
son degradados).

Pendiente fuera del diseño: la spec (la cambia el usuario, sección 10) y la arquitectura.

## 0. Decisiones del usuario

Palabras literales, transmitidas por la sesión principal:
- Barra: "1. Vamos con B1, en un futuro ya pensaremos otra cosa."
- Aviso: "1. Etiqueta nuevo y puntito."
- Contenido: "No necesito la disponibilidad. El usuario que esté interesado, añadirá a favoritos
  o irá al detalle de la ficha. Tampoco necesito la sala y signatura. Esta pantalla es para
  mostrar las obras que están llegando a la biblioteca, simplemente."
- Cuadrícula: "1. 3 columnas" / "2. Con autor" / "3. la siguiente vez que abras la app después
  de haberlo visto".
- Marca y aprobación: "M2, apruebo el diseño".

## 1. Propósito
Mostrar las obras de cómic para adultos que están llegando a la Biblioteca González Garcés y
avisar de las que no se han visto. Disponibilidad, favoritos y el resto, en la ficha.

## 2. Datos
- **Título:** el texto anterior a " / " de la fila de la lista, con los espacios repetidos
  reducidos a uno.
- **Autor:** campo propio de la fila, tal como llega ("Apellido, Nombre"), solo el autor
  principal. Si falta, la línea no aparece.
- **Portada:** por el ISBN de la fila, con las reglas de [portadas.md](portadas.md). Las 20
  filas de la única página vista traen ISBN; no se sabe cuántas tienen portada.
- **RSS:** solo para detectar novedades. No se muestra nada de él porque recorta subtítulos.
- Orden: de la incorporación más reciente a la más antigua. No hay fecha.

## 3. Pantalla
De arriba abajo:
1. Barra superior "Novedades".
2. Cabecera "Cómic de adultos · 83 cómics · 2 nuevos" (se desplaza con la cuadrícula). Sin la
   parte de nuevos si no hay; solo "Cómic de adultos" si no se ha podido leer el RSS.
3. Cuadrícula de **3 columnas** a cualquier ancho; solo pasan a 2 con letra muy grande (fuente
   del sistema al 130 % o más). Decisión del usuario del 2026-12-29, respuesta literal a "¿Lo dejo
   así, con 3 columnas salvo con letra muy grande?": "sí, 3 columnas salvo con letra muy grande".
   Se elimina la condición de ancho menor de 340 dp: su móvil, de fábrica, mide 339 dp y veía 2
   columnas. En 339 dp cada columna mide unos 97 dp y la caja de portada unos 97 × 146 dp (cálculo a
   mano, sin verificar). La cabecera de la ficha no cambia (portadas.md).
4. Barra inferior.

Cada celda: portada entera en una caja 2:3 que llena la columna, con un máximo de 160 dp de
ancho (104 × 156 dp en 360 dp de ancho; el fondo, el borde y la esquina se ajustan a la imagen,
centrada; portadas.md, sección 5), título en 1 o 2 líneas (máximo 2, **sin
reservar la segunda**) y, justo debajo, autor en 1 línea, ambos con elipsis. Sin tarjeta de fondo,
corazón ni botones. Toda la celda abre la ficha. Márgenes de 16 dp; 8 dp entre columnas y 12 dp
entre filas.

Las celdas de una fila se alinean por arriba: las portadas quedan a la misma altura y la fila
siguiente empieza bajo la celda más alta. Dentro de una fila, los autores pueden quedar a distinta
altura; es el efecto buscado.

Con la caja 2:3, en 360 × 800 dp **ya no caben 9 obras enteras** (con la de 3:4 cabían muy
justas): se ven dos filas completas y la mayor parte de la tercera (cálculo a mano: unos 596 dp
disponibles y tres filas de unos 648 dp con títulos de 2 líneas, unos 600 con títulos de 1 línea).
Sin verificar en un dispositivo.

Cambio del 2026-12-29 tras probarlo en el móvil, palabras del usuario: "en el segundo item (y
varios más) hay un espacio entre el título y el autor. No quiero ese espacio". Antes el título
reservaba siempre las 2 líneas.

## 4. Marca "Nuevo" (M2)
- Etiqueta con la palabra **"Nuevo"** **sobre la portada, arriba a la izquierda**, a 4 dp de los
  dos bordes **de la imagen pintada**. Sin imagen (cargando o relleno propio), en la esquina de
  la caja.
- Fondo `primaryContainer`, texto `onPrimaryContainer`, borde de 1 dp `primary` (para separarla
  de cualquier portada), esquina de 8 dp, texto de 11 sp en negrita, unos 18 dp de alto.
- Opaca, sin velo ni degradado sobre la imagen. No toca la esquina inferior derecha, donde está
  la marca de agua de CEGAL.
- Se ve igual sobre el esqueleto de la portada y sobre el relleno propio.
- Las celdas con y sin marca miden lo mismo.
- Es la **única excepción** a "nada sobre la imagen" (portadas.md, sección 5) y solo en esta
  pantalla. Coste asumido: tapa una parte del arte y a veces del título impreso.

## 5. Puntito y cuándo es "Nuevo"
- **Comprobación:** al abrir la app, como mucho una vez al día (día natural), se pide el RSS.
  Nunca en segundo plano ni con notificaciones. Si falla, no se ve nada. Solo si no había
  conexión se reintenta en la siguiente apertura; si el servidor responde con error, se espera al
  día siguiente (ADR-061, punto 2).
- **Es nueva** una obra cuyo identificador la app no había visto nunca. No depende de su
  posición ni de cuántas páginas se hayan cargado.
- **La primera vez** se toman todas como vistas: ni puntito ni etiquetas.
- **Puntito:** aparece si hay al menos una obra nueva y se mantiene, también entre aperturas,
  hasta que se entra en Novedades y la lista carga.
- **"Nuevo" desaparece la siguiente vez que se abre la app después de haberlo visto.** "Visto"
  es haber entrado en Novedades con la lista cargada. "Abrir la app" es un arranque nuevo;
  volver desde segundo plano no cuenta (Minor del designer).
- Límite: "Nuevo" es "no lo habías visto", no cuándo se añadió.

## 6. Barra inferior
**Búsqueda, Novedades, Tarjeta de socio (botón redondo), Favoritos**, en cuatro huecos iguales;
el botón redondo queda a la derecha del centro (asimetría aceptada). Misma altura (64 dp),
etiquetas y colores. Atrás vuelve a Búsqueda; volver a tocar "Novedades" lleva al principio;
cambiar de pestaña conserva el estado; la app abre en Búsqueda; la ficha no muestra la barra.

**Puntito** (Approved 2026-12-29, tras probarlo en el móvil):
- Círculo sin número ni halo, de **10 dp**, color **`error`** (`colorScheme.error`).
- Su centro queda **18 dp hacia el final y 11 dp hacia arriba** del centro del icono de
  "Novedades": separado del icono y de su estrella pequeña, y sobresale 2 dp por encima de la
  pastilla. No se recorta. Nunca entre el icono y la etiqueta.
- Palabras del usuario, transmitidas literalmente por la sesión principal: "prueba en rojo, más
  grande y separado de la estrella" y, tras verlo, "Me convence, actualiza el diseño y haz
  commit". Sustituye al badge pequeño estándar de Material 3 en `primary`.
- El rojo aquí avisa de novedades, no de un fallo (excepción en visual-criteria.md, sección 5).

Icono del destino: `auto_awesome` de Material Icons, **confirmado por el usuario** ("3. Sí.";
ADR-063). El mockup dibuja un destello como aproximación.

## 7. Estados

| # | Estado | Qué ve la persona usuaria |
|---|--------|---------------------------|
| 1 | Cargando | Celdas fantasma (portada y dos barras) con el brillo existente; sin brillo con "reducir animaciones" |
| 2 | Cuadrícula | Cabecera y celdas |
| 3 | Portada cargando | Esqueleto en su caja, con el título ya visible |
| 4 | Sin portada | Relleno propio (libro abierto) del mismo tamaño. Sin mensaje |
| 5 | Cargando más | Indicador circular bajo la última fila, que puede quedar incompleta hasta que llega |
| 6 | Error al cargar más | "No se pudieron cargar más novedades" y "Reintentar", a todo el ancho |
| 7 | Sin conexión | "Sin conexión" / "No se pudo conectar con el catálogo. Comprobar la conexión e intentar de nuevo." / "Reintentar" |
| 8 | Error del servicio | "El catálogo no responde" / "El servicio del catálogo ha fallado. Intentar de nuevo en unos minutos." / "Reintentar" |
| 9 | Lista vacía | "Sin novedades" / "La biblioteca no tiene ahora cómics en su lista de novedades." |
| 10 | Lista retirada o ya no pública | "Lista no disponible" / "La biblioteca ha retirado o cambiado esta lista de novedades." Si no se puede distinguir del 8, se muestra como 8 |
| 11 | Fuente grande (130 % o más) | Las 3 columnas pasan a 2; el título sigue con un máximo de 2 líneas y el texto y la etiqueta crecen |

Las celdas fantasma y el relleno propio ocupan la caja entera. La cabecera no tiene esqueleto y el
pequeño salto al aparecer **se acepta**: un esqueleto de una línea se probó y se **descartó** el
2026-12-29 ("No me convence nada, queda raro un skeleton de una línea. Deshaz todo").

La lista se pide al entrar por primera vez, se conserva hasta cerrar la app y se carga de 20 en
20. Sin caché sin conexión ni gesto de actualizar.

## 8. Textos
"Novedades" (barra y título), "Cómic de adultos", "{n} cómics", "{n} nuevos" / "1 nuevo",
"Nuevo", y los de los estados.

## 9. Accesibilidad
Cada celda se lee como una unidad: "Nuevo" si toca, título, autor y la acción "Abrir ficha".
Portada decorativa. El destino con puntito se lee "Novedades, hay obras nuevas". "Nuevo" es
texto, no solo color. La celda supera los 48 dp. Con 200 % de fuente el título queda muy cortado
(el completo está en la ficha); las etiquetas de la barra con cuatro elementos y el tamaño de la
etiqueta "Nuevo" sobre la portada hay que probarlos. Contrastes no verificados con herramienta.

## 10. Cambios que necesita la spec (la cambia el usuario)
1. Alcance, función nueva: "Novedades de cómic: cómics de adultos incorporados por la Biblioteca
   González Garcés, del más reciente al más antiguo, en cuadrícula con portada, título y autor, y
   acceso a la ficha. Las obras no vistas se marcan como nuevas y un punto en la barra avisa."
2. Portadas: añadir Novedades a las pantallas con portada, y cambiar "sin recortarla ni taparla"
   por "sin recortarla ni taparla, salvo la etiqueta «Nuevo» en la esquina superior izquierda en
   Novedades".
3. Pantalla principal: la barra tiene Búsqueda, Novedades, la tarjeta de socio (botón redondo,
   ya no en el centro) y Favoritos.
4. Restricciones: "salvo el título en Favoritos, que se acorta" pasa a incluir Novedades.
5. Restricciones: "Al abrir la app, como mucho una vez al día y nunca en segundo plano, se
   consulta el RSS de la lista de novedades."
6. Fuentes de datos: la lista
   (`opac-shelves.pl?op=view&shelfnumber=681&sortfield=dateadded&direction=desc`) y su RSS
   (`opac-shelves.pl?rss=1&op=view&shelfnumber=681`).

## 11. Para el architect
Preguntas en [../../open-questions.md](../../open-questions.md), entrada del 2026-12-29.

## 12. Descartado (solo registro)
- Marcas M1 (etiqueta en el título, recomendada por el designer), M3 (marco), M4 (punto), M5
  (secciones) y M6 (hueco reservado), y la línea bajo la portada solo en las nuevas.
- 2 columnas y 3 columnas sin autor; listas con signatura y sala; opciones con disponibilidad.
- Pestañas en Búsqueda, cinco destinos, tarjeta en el inicio de Búsqueda, menú lateral y
  separar por meses.
