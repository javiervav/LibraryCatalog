# Pantalla: Tarjeta de socio

Estado: **Approved (2026-12-11)**; **implementada y probada por el usuario en el móvil
(bloque feature/member-card)**. Palabras del usuario al aprobar: "Apruebo el diseño. Quiero
que se haga en una nueva rama." Palabras del usuario tras probarla (relayadas por la sesión
principal): "Acabo de probar y está todo perfecto." Con ello, la **barra de la opción 3 (64 dp,
etiquetas de 11 sp, pastilla de 56 × 28 dp) queda CONFIRMADA**: ya no es provisional. Mockups:
[tarjeta-de-socio.html](../mockups/tarjeta-de-socio.html) (pantalla, estados y posición del
botón) y [barra-inferior-opciones.html](../mockups/barra-inferior-opciones.html) (opciones de
altura de la barra). Los valores de color son los de [../visual-criteria.md](../visual-criteria.md);
el contraste sigue sin verificarse con herramienta. La spec (`docs/product/spec.md`) no
menciona esta función: la actualiza el usuario (propuesta de viñetas en la sección 10).

## Decisiones del usuario (2026-12-11, relayadas por la sesión principal)

Palabras literales: "Quiero implementar otra funcionalidad: Añadir y ver la tarjeta de socio
de la biblioteca. Añadir en la barra inferior de navegación un nuevo botón, circular y
destacado. Sólo un icono, quizás un código de barras? Cuando se haga click debe abrir una
pantalla (no tiene por qué desaparecer la barra de navegación)…" y, sobre la propuesta:

"A) El botón debe de estar en el centro. Si se pulsa atrás debe ir a "Busqueda". La barra no
debe hacer nada, simplemente que quede marcado el icono. El borrar sí debe pedir
confirmación. Un máximo de 5 tarjetas. Se podrá cambiar de una tarjeta a otra haciendo
swipe. No hacer nada de subir el brillo."

**Segunda ronda (2026-12-11), palabras literales:** "1. El icono barcode está bien. 2. Opción
3: Compacta con etiquetas pequeñas. Antes de decidir, quiero probar y ver cómo se ve en el
móvil. 3. Sólo el botón central." Resultado: (1) icono `barcode` de Material Symbols;
(2) barra de la opción 3 (64 dp, etiquetas de 11 sp) como elección que entonces era
provisional (confirmada tras la prueba, ver abajo); (3) con la tarjeta abierta, solo el botón
central queda marcado y Búsqueda y Favoritos quedan sin marcar (confirma la lectura 2).

**Aprobación (2026-12-11):** "Apruebo el diseño. Quiero que se haga en una nueva rama."
**Confirmación tras la prueba (2026-12-11):** "Acabo de probar y está todo perfecto." La
altura de 64 dp y las etiquetas de 11 sp de la barra (visual-criteria.md, sección 5) pasan de
provisionales a **definitivas**; las opciones 0, 1 y 2 quedan solo como registro. Los detalles Minor del designer (última tarjeta vista,
nombre "Tarjeta N" obligatorio y editable de hasta 24 caracteres, "+" visible en el límite
con diálogo, imagen ampliable al tocar) quedan aprobados al no haber objeción del usuario.

Interpretación del designer (confirmada por el usuario en la segunda ronda):
1. Botón circular en el **centro** de la barra, entre Búsqueda y Favoritos.
2. "La barra no debe hacer nada, simplemente que quede marcado el icono": la barra sigue
   visible en la pantalla y no cambia de altura ni de contenido; solo el botón central se
   muestra **marcado como seleccionado**, y Búsqueda y Favoritos quedan sin marcar.
3. Atrás desde la tarjeta vuelve **siempre a Búsqueda** (también si se llegó desde
   Favoritos).
4. Borrar pide confirmación. Máximo 5 tarjetas. Swipe horizontal entre tarjetas.
5. Sin función de subir el brillo: queda **fuera del diseño**.

Descartado (solo registro): botón a la derecha o flotante sobre la barra; pestañas con el
nombre para cambiar de tarjeta; subir el brillo (automático o con interruptor); borrar sin
confirmación y borrar con "Deshacer".

## Propósito
Tener a mano la tarjeta de socio de la biblioteca (una captura de pantalla que la persona ya
hizo) para enseñarla en el mostrador y que el lector de códigos la escanee. Hasta 5
tarjetas, cada una con su nombre. Todo es local y privado: sin red.

## 1. Botón de la barra inferior

> **Cambio (Approved 2026-12-29, "M2, apruebo el diseño"; barra: "Vamos con B1, en un futuro ya
> pensaremos otra cosa.").** La barra pasa a cuatro elementos (Búsqueda, Novedades, este botón y
> Favoritos) en huecos iguales, así que el botón **ya no está en el centro**. Lo demás (forma,
> estados, atrás a Búsqueda) no cambia. Ver [novedades-comic.md](novedades-comic.md).

- **Forma:** círculo de 48 dp, relleno `primary` con icono `onPrimary` (los mismos roles
  que el botón de buscar; el icono se fija de forma explícita a `onPrimary`, regla de
  visual-criteria.md, sección 5). Sin etiqueta: solo icono. En el centro de la barra, con
  Búsqueda a la izquierda y Favoritos a la derecha, los tres en tercios iguales.
- **Encaje en la barra de 64 dp (confirmado):** el círculo mide 48 dp y queda centrado en
  vertical, con 8 dp arriba y abajo; no sobresale de la barra. Búsqueda y Favoritos llevan
  icono y etiqueta de 11 sp; el círculo no lleva etiqueta, así que bajo él queda un hueco
  (a propósito). Su centro coincide con el centro del bloque icono + etiqueta de las
  pestañas. (La opción 1, de 56 dp y solo iconos, quedó descartada tras la
  prueba.)
- **No es una pestaña normal:** no lleva pastilla indicadora. Su estado seleccionado se
  marca con un **anillo interior** (2 dp de `primary`, 2 dp de `onPrimary`, ambos dentro del
  círculo), así que se distingue sin depender solo del color y sin crecer. Estados: normal,
  pulsado (capa del 10 % de `onPrimary`, como el botón de buscar), seleccionado, foco.
- **Al estar la tarjeta abierta:** el botón central está marcado; Búsqueda y Favoritos, sin
  marcar. Tocar el botón estando ya en la tarjeta no hace nada. Tocar Búsqueda o Favoritos
  lleva a esa pestaña (como hoy).
- **Atrás:** desde la tarjeta vuelve a Búsqueda (decisión del usuario), también si se llegó
  desde Favoritos; es la misma regla que ya tiene Favoritos. Desde Búsqueda, atrás sale de la
  app. Detalles de navegación: del architect (sección 11).
- **Dónde se ve la barra:** en Búsqueda, Favoritos y Tarjeta de socio. No en la ficha, ni en
  "Nueva tarjeta", ni en la imagen ampliada (segundo nivel, como la ficha).
- **Con el teclado abierto** (Búsqueda): la barra queda tapada, como ahora.
- Descripción del icono para el lector de pantalla: "Tarjeta de socio" (decisión Minor del
  designer; el usuario pidió no diseñar para TalkBack más allá de lo mínimo).
- Mockup: parte C de tarjeta-de-socio.html (P1, elegida; P2 y P3, registro).

## 2. Icono (elegido: `barcode`)

**Elegido por el usuario el 2026-12-11:** "El icono barcode está bien." Es el de Material
Symbols (Apache 2.0). El developer lo añade como Vector Drawable XML con comentario de
origen y **una entrada nueva en `THIRD_PARTY_NOTICES.md`** (hoy solo acredita Material
Icons), en el mismo commit, y adapta su lienzo de 960. La tabla siguiente queda como
registro de las alternativas descartadas.

Reglas del proyecto (conventions.md, "Recursos gráficos"): fichero XML Vector Drawable,
**sin comandos de arco**, con origen y licencia en `THIRD_PARTY_NOTICES.md` en el mismo
commit. Comprobación hecha el 2026-12-11 sobre los SVG oficiales de
`google/material-design-icons` (rama master; lectura del código con una herramienta de
descarga, no ejecutado):

| Alternativa | Origen | Arcos | Notas |
|-------------|--------|-------|-------|
| **Código de barras `barcode` (recomendada)** | Material Symbols, `symbols/web/barcode/materialsymbolsoutlined/barcode_24px.svg`, Apache 2.0 | **No**: siete rectángulos, solo rectas | Lo que sugirió el usuario y lo que se escanea. Es del juego Material Symbols, no del Material Icons que hoy acredita `THIRD_PARTY_NOTICES.md`: hará falta su propia entrada (misma licencia) y el SVG usa viewBox de 960 con origen en y = -960 (el developer lo adapta al lienzo de 24). Solo trazo recto, el más limpio de dibujar |
| Tarjeta de crédito `credit_card` | Material Icons, `src/action/credit_card/materialicons/24px.svg`, Apache 2.0 | No (rectas y curvas `c`) | Mismo juego ya acreditado. Se asocia a pagos, no a la biblioteca |
| Página de contacto `contact_page` | Material Icons, `src/action/contact_page/materialicons/24px.svg`, Apache 2.0 | No (rectas y curvas `c`) | Documento con silueta de persona: sugiere "ficha de contacto" |
| QR `qr_code_2` | Material Icons, `src/communication/qr_code_2/materialicons/24px.svg`, Apache 2.0 | No | Sugiere escanear un QR; las tarjetas de biblioteca suelen ser de barras (no verificado para esta biblioteca) |
| Identificación `id_card` | Material Symbols, `symbols/web/id_card/materialsymbolsoutlined/id_card_24px.svg`, Apache 2.0 | No (`Z`, `q` y rectas) | Tarjeta con persona y líneas; más literal, más detalle para 24 dp |

No encontré el icono `badge` en la ruta del repositorio donde esperaba (error 404), así que
no lo evalúo. Motivos de `barcode`: el más simple, el que sugirió el usuario y el que mejor
se reconoce sobre un círculo de color. Mockup del círculo: barra-inferior-opciones.html,
parte C. Los iconos `add`, `delete`, `edit` y `close` de las acciones no están comprobados
(arcos y origen): los verifica el developer.

## 3. Pantalla (de arriba abajo)

1. **Barra superior pequeña** con el título "Tarjeta de socio" y, si hay al menos una
   tarjeta, una acción "+" de 48 dp con la descripción "Añadir tarjeta".
2. **Nombre de la tarjeta** que se ve (16 sp, peso medio, centrado, máximo 1 línea con
   elipsis; el nombre completo cabe porque el máximo son 24 caracteres).
3. **Imagen** en un contenedor `surfaceContainer` de 16 dp de esquina, con 8 dp de relleno:
   la imagen se ve **entera, sin recortar ni deformar** (se ajusta al hueco que quede, sin
   desplazamiento), centrada. La captura mantiene sus colores (no se invierte en el tema
   oscuro). Tocar la imagen la **amplía** (sección 5, opcional).
4. **Puntos de posición** (solo si hay 2 o más): un punto por tarjeta; el de la tarjeta visible
   es más intenso y relleno (6 dp, `primary`); los demás en `outline` al 45 %. La
   posición no se comunica solo con el color: el actual también se distingue por opacidad
   y el nombre cambia al deslizar.
5. **Dos botones de texto** debajo: "Cambiar nombre" (icono de lápiz) y "Borrar" (icono de
   papelera), de 48 dp de alto, en `primary`. No se usa el rojo (`error` se reserva para
   fallos de la app); la gravedad del borrado la expresa la confirmación.
6. **Barra inferior** con el botón central marcado.

Orden de las tarjetas: **el de alta**; la primera añadida a la izquierda y la nueva, a la
derecha, sin reordenar manualmente (para cambiarlo, se borra y se vuelve a añadir). Al abrir
la pantalla se ve **la última tarjeta que se mostró** (propuesta del designer; si resulta
difícil, la primera). Swipe a la izquierda: la siguiente; a la derecha: la anterior. En los
extremos no da la vuelta (se detiene).

## 4. Estados

| # | Estado | Qué ve la persona usuaria |
|---|--------|---------------------------|
| 1 | Cargando | Esqueleto: bloque de nombre, bloque grande de imagen y dos bloques de botones; barra inferior visible. Evita el parpadeo del estado vacío. Sin brillo con "reducir animaciones" |
| 2 | Sin tarjetas (vacío) | Centrado: icono de código de barras de 48 dp en `primary`, título "Añade tu tarjeta de socio", texto "Elige una captura de pantalla de tu tarjeta de la biblioteca para tenerla a mano. Se guarda solo en este dispositivo.", botón relleno "Elegir una imagen" con icono "+". Sin "+" en la barra superior |
| 3 | Una tarjeta (ideal) | Nombre, imagen, botones; sin puntos |
| 4 | Varias tarjetas | Como 3, con puntos y swipe. Con 5, igual |
| 5 | Error al abrir la imagen guardada | En el hueco de la imagen: icono de error (tono neutro, no rojo), "No se pudo abrir la imagen", "La imagen guardada no se puede leer. Elige otra o borra esta tarjeta." y botón tonal "Elegir otra imagen" (sustituye la imagen conservando nombre y posición). "Cambiar nombre" y "Borrar" siguen disponibles |
| 6 | Imagen cargando (una tarjeta grande) | Bloque de esqueleto en el hueco de la imagen; el nombre y los botones ya se ven |
| 7 | Límite alcanzado (5) | "+" sigue visible; al tocarlo, diálogo "Máximo de tarjetas": "Ya hay 5 tarjetas. Borra una para poder añadir otra." con "Entendido". No se desactiva en silencio (un botón apagado sin explicación no dice por qué) |
| 8 | Borrando (confirmación) | Diálogo: sección 7 |
| 9 | Tras borrar | Si quedan tarjetas, se ve la contigua (la de la derecha; si era la última, la de la izquierda). Si era la última de todas, estado 2. Sin mensaje ni "Deshacer" |

## 5. Imagen ampliada (implementada y probada por el usuario, 2026-12-11)

Tocar la imagen abre una vista a pantalla completa, **sin barra superior ni inferior de la
app**. Lo implementado y aceptado:

- **Fondo negro** en tema claro y oscuro. **X blanca** arriba a la izquierda (descripción
  "Cerrar"), respetando los márgenes del sistema.
- **Imagen entera ajustada** a la pantalla (1×), sin recortar ni deformar, centrada.
- **Pellizco** con dos dedos de 1× a 4× (4× es valor del designer, no un requisito técnico).
- **Doble toque:** desde la imagen ajustada, acerca a 2× alrededor del punto tocado; con la
  imagen ya ampliada, vuelve al ajuste.
- **Arrastre solo con zoom:** con la imagen ajustada no hay desplazamiento; ampliada, se
  arrastra sin salirse de los bordes de la imagen.
- **Barras del sistema visibles** (estado y navegación), **sin modo inmersivo**, con los
  **iconos claros** para que se vean sobre el negro; al salir se restaura el aspecto anterior.
- Rotación: se conservan el zoom y la posición.
- **Si la imagen no se puede abrir** (por ejemplo, el fichero ya no existe), la pantalla se
  **cierra sola** y vuelve a la tarjeta, sin mensaje.
- Cierra con la X o con atrás (vuelve a la tarjeta, no a Búsqueda).

Motivo: una captura de pantalla completa tiene el código pequeño
dentro de una imagen alta, y en el hueco de la pantalla normal la imagen sale de unos 150 dp
de ancho (cálculo a mano, captura 9:19,5 en un móvil de 640 dp de alto); ampliada llega a
unos 295 dp. Si el usuario recorta la captura a la tarjeta antes de añadirla (o si la app
ofreciera recortar, que no se propone ahora), la imagen en la pantalla normal ya se lee
mejor. **Aviso honesto:** la legibilidad del código depende de cómo sea la captura; el
diseño no puede garantizar que cualquier lector la escanee. Sin brillo propio (descartado).

## 6. Añadir una tarjeta

**Pantalla de segundo nivel "Nueva tarjeta"** (sin barra inferior), con X para cancelar.

1. Desde el estado vacío ("Elegir una imagen") o desde "+": se abre el **selector de archivos
   del sistema** (permite navegar por carpetas, como pidió el usuario), filtrado a imágenes.
   Si la persona cancela el selector, no pasa nada y se queda donde estaba.
2. Al elegir una imagen se abre "Nueva tarjeta": vista previa de la imagen entera, campo
   "Nombre" y, abajo, botón relleno "Guardar". Debajo del campo: texto de ayuda "Por ejemplo:
   «Mi tarjeta» o «Hijo»" y contador "9/24". Botón de texto "Cambiar imagen" (vuelve a abrir
   el selector).
3. **Nombre:** viene **relleno por defecto** con "Tarjeta 1", "Tarjeta 2"… (el menor número
   libre) y se puede editar. Es **obligatorio**: si queda vacío o solo con espacios,
   "Guardar" se desactiva (sin mensaje; mismo criterio que el botón de buscar con el campo
   vacío). Máximo 24 caracteres. Se permiten nombres repetidos (Minor del designer). El
   campo no recibe el foco solo (el teclado no se abre al entrar; coherente con el cambio del
   2026-12-11). **Pegar un texto de más de 24 caracteres lo recorta a 24** (no se rechaza ni
   se muestra error). Lleva un **contador "n/24"** que cuenta lo escrito. Lo mismo vale para
   el campo del diálogo "Cambiar nombre" (punto 8).
4. **Guardar** guarda y vuelve a la pantalla Tarjeta de socio mostrando la nueva tarjeta.
   **X o atrás** descartan sin confirmación: todavía no se guardó nada.
5. **Preparando la imagen:** si leer o reducir la imagen tarda, indicador circular de 40 dp y
   "Preparando la imagen…" en la vista previa; "Guardar" desactivado.
6. **La imagen no se puede leer** (no es una imagen, está dañada o es demasiado grande):
   en la vista previa, icono de error neutro y "No se pudo abrir esa imagen. Prueba con otra,
   por ejemplo una captura de pantalla." con botón tonal "Elegir otra imagen"; "Guardar"
   desactivado. Un único mensaje, sin tecnicismos.
7. **Imagen enorme:** no se rechaza por tamaño por sí solo; si hace falta, la app la reduce
   sin que la persona lo note. El límite de reducción (que no destroce la legibilidad del
   código) y el de rechazo los fija el architect: se anota en open-questions.md.
8. **Cambiar nombre** (desde la pantalla): diálogo "Cambiar nombre" con el mismo campo, límite,
   recorte al pegar y contador "n/24", "Cancelar" y "Guardar" (desactivado si queda vacío).
   El teclado no se abre solo. El nombre se puede editar siempre.
9. Con 5 tarjetas, "+" muestra el diálogo del estado 7.

### Casos añadidos el 2026-12-11 (Minor, a confirmar en la revisión del bloque)

Tres huecos señalados por el architect (ADR-041 a 045). El diseño sigue Approved; el usuario
respondió "Recomendadas." y pidió no bloquear la implementación, así que el designer adopta
las propuestas del architect como decisiones Minor conservadoras, reversibles con un cambio
de texto o de flujo:

- **(a) Sin espacio para guardar la imagen** (al pulsar "Guardar" en Nueva tarjeta): se
  queda en la pantalla, con la imagen y el nombre intactos, y aparece el aviso (diálogo de
  una acción, como el del límite): título "No se pudo guardar", texto "No hay espacio para
  guardar la tarjeta. Libera espacio e inténtalo de nuevo.", botón "Entendido". "Guardar"
  vuelve a estar activo para reintentar.
- **(b) Sustituir la imagen (estado 5, "Elegir otra imagen")**: tras elegir la nueva imagen,
  el hueco de la imagen muestra el esqueleto (como el estado 6) mientras se prepara. Si va
  bien, se ve la imagen nueva con el mismo nombre y posición. Si falla, vuelve al estado 5
  tal cual, **sin texto nuevo** (el mensaje del estado 5 ya dice "Elige otra o borra esta
  tarjeta").
- **(c) Límite de 5 alcanzado al guardar** (por ejemplo, otra tarjeta llenó el cupo mientras
  se tenía abierta Nueva tarjeta): se muestra el mismo diálogo del límite del estado 7
  ("Máximo de tarjetas / Ya hay 5 tarjetas. Borra una para poder añadir otra.") y, al pulsar
  "Entendido", se cierra Nueva tarjeta y se vuelve a la pantalla Tarjeta de socio sin guardar.

## 7. Borrar (decidido: con confirmación)

- Botón "Borrar" de texto bajo la imagen. Al tocarlo: diálogo.
  - Título: "¿Borrar «{nombre}»?"
  - Texto: "Se borrará la imagen de esta aplicación. Para recuperarla tendrás que volver a
    elegirla desde el dispositivo."
  - Botones de texto: "Cancelar" y "Borrar" (ambos `primary`, sin rojo; foco inicial en
    "Cancelar").
- **Por qué confirmar (razón del usuario y del designer):** a diferencia de Favoritos, la
  tarjeta no se puede volver a obtener desde el catálogo: la app guarda su propia copia de
  la imagen (supuesto, lo decide el architect) y la captura original puede haber sido
  borrada ya de la galería. Un toque en "Borrar" junto a la imagen, en el mostrador, también
  podría ser accidental.
- Tras confirmar: estado 9 (sin mensaje ni "Deshacer").

## 8. Interacciones

- Tocar el botón central de la barra abre la pantalla (la pestaña activa pasa a ser la
  tarjeta; Búsqueda y Favoritos conservan su estado como hoy).
- Swipe horizontal en la imagen cambia de tarjeta. Tocar la imagen la amplía.
- Rotación y plegado: se conserva la tarjeta que se ve y el nombre que se está editando.
  Ancho máximo de 640 dp, centrado (visual-criteria.md, sección 8).
- Sin peticiones de red en ninguna acción de esta pantalla.

## 9. Textos (todos en castellano, impersonal)

| Dónde | Texto |
|-------|-------|
| Título de la pantalla | Tarjeta de socio |
| Descripción del botón central y de "Añadir tarjeta" | Tarjeta de socio; Añadir tarjeta |
| Vacío: título | Añade tu tarjeta de socio |
| Vacío: texto | Elige una captura de pantalla de tu tarjeta de la biblioteca para tenerla a mano. Se guarda solo en este dispositivo. |
| Vacío: botón | Elegir una imagen |
| Botones de la tarjeta | Cambiar nombre; Borrar |
| Nueva tarjeta: título, campo, ayuda, botones | Nueva tarjeta; Nombre; Por ejemplo: «Mi tarjeta» o «Hijo»; Guardar; Cambiar imagen |
| Valores por defecto del nombre | Tarjeta 1, Tarjeta 2, … |
| Preparando | Preparando la imagen… |
| Error al elegir | No se pudo abrir esa imagen. Prueba con otra, por ejemplo una captura de pantalla. |
| Error de la imagen guardada | No se pudo abrir la imagen / La imagen guardada no se puede leer. Elige otra o borra esta tarjeta. / Elegir otra imagen |
| Confirmar borrado | ¿Borrar «{nombre}»? / Se borrará la imagen de esta aplicación. Para recuperarla tendrás que volver a elegirla desde el dispositivo. / Cancelar, Borrar |
| Límite | Máximo de tarjetas / Ya hay 5 tarjetas. Borra una para poder añadir otra. / Entendido |
| Cambiar nombre | Cambiar nombre / Nombre / Cancelar, Guardar |
| Sin espacio al guardar (Minor, 2026-12-11) | No se pudo guardar / No hay espacio para guardar la tarjeta. Libera espacio e inténtalo de nuevo. / Entendido |
| Límite al guardar (Minor, 2026-12-11) | Los mismos textos que el límite del estado 7 |

## 10. Cambios propuestos en el producto (para que el usuario actualice la spec)

El designer no edita `docs/product/spec.md`. Texto propuesto, para pegar:

- En "Alcance de la v1", tras Favoritos:
  "- Tarjeta de socio: se pueden añadir hasta 5 tarjetas de socio de la biblioteca, cada una
  con un nombre, eligiendo una imagen del dispositivo (normalmente una captura de pantalla de
  la tarjeta). Se abren desde un botón circular situado en el centro de la barra inferior y
  se cambia de una a otra deslizando. Se puede cambiar el nombre de una tarjeta y borrarla
  (con confirmación). La imagen y el nombre se guardan solo en el dispositivo y no se envían
  a ningún servidor."
- Sustituir "La pantalla principal alterna entre Búsqueda y Favoritos." por "La pantalla
  principal alterna entre Búsqueda y Favoritos; el botón central de la barra abre la tarjeta
  de socio."
- En "Restricciones", añadir a la frase de sin conexión: "solo los datos guardados de los
  favoritos y las tarjetas de socio se ven sin conexión".

## 11. Para el architect (sin decidirlo; entradas en docs/open-questions.md)

- **Datos:** nombre, imagen (¿copia propia en almacenamiento privado, o solo la referencia al
  archivo elegido?), orden de alta y, si se acepta, la última tarjeta vista. Locales y
  privados, sin red. ¿Dónde se guardan (base de datos de ADR-034 o ficheros)? ¿Exclusión de
  copias de seguridad automáticas de Android? ¿Límite de 5 y reducción de imágenes enormes?
  ¿Hace falta una librería para mostrar la imagen?
- **Selector:** ¿selector de archivos del sistema sin permiso de almacenamiento? (El usuario
  pidió navegar por directorios.)
- **Navegación:** tercer destino de primer nivel (ADR-036 prevé dos); con marca de seleccionado
  propia; atrás → Búsqueda; sin barra en "Nueva tarjeta" y en la imagen ampliada.
- **Componente de la barra:** ¿puede la barra estándar de Material 3 reducirse de 80 dp y llevar un
  botón circular central? No lo he verificado; si no, la barra sería un componente propio.
- **Limites y estado:** el diálogo del límite y el de confirmar son estado de la UI; el
  arrastre y el zoom, locales a la pantalla.

## 12. Accesibilidad

- Áreas táctiles de 48 dp como mínimo (botón central de 48 dp; tercios de la barra de
  64 dp de alto, opción 3 confirmada).
- Contraste del botón central: `onPrimary` sobre `primary`, unos 6,47:1 en claro y 7,75:1 en
  oscuro (cálculo a mano de visual-criteria.md). El anillo de seleccionado (`primary` sobre
  `surfaceContainer`) da unos 5,5:1 en claro (cálculo a mano, sin herramienta).
- Nunca solo color: el botón seleccionado lleva anillo; los puntos de posición cambian de
  opacidad y tamaño visual; el error lleva icono y texto.
- Fuente grande: el **nombre sigue a una sola línea con puntos suspensivos** (sección 3; el
  nombre completo se ve en el diálogo "Cambiar nombre" y el lector de pantalla lo lee entero).
  Los **botones "Cambiar nombre" y "Borrar" sí pueden pasar a más líneas** (comparten la fila
  y su texto se ajusta sin cortarse); el hueco de la imagen se reduce y la imagen sigue
  entera.
- Sin diseño específico de TalkBack, por indicación del usuario; solo la descripción del
  icono sin etiqueta (Minor).

## 13. Pendiente de decisión del usuario

- (Hecho: diseño aprobado el 2026-12-11.)
- (Hecho: la barra de la opción 3, 64 dp y 11 sp, quedó confirmada tras la prueba en el
  móvil: "Acabo de probar y está todo perfecto.")
- Los detalles Minor del designer, sin objeción del usuario: abrir en la última tarjeta vista,
  nombre por defecto "Tarjeta N" obligatorio y editable (máx. 24 caracteres), "+" visible en el
  límite con diálogo, imagen ampliable al tocar.
