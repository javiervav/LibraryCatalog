# Pantalla: Favoritos (y navegación Búsqueda / Favoritos)

Estado: **Approved (2026-12-09)**; tarjeta híbrida (sección 14, integrada en las secciones 3,
5, 6, 7 y 12) **Approved (2026-12-10)** con las palabras del usuario: "Recomendadas las tres,
apruebo el diseño"; reordenar (sección 12) sustituido el **2026-12-24** por el modo "Mover"
(**Approved**, palabras del usuario: "Apruebo M1 con las otras dos recomendaciones"; el
arrastre aprobado el 2026-12-10 queda retirado). La tarjeta es la **B3** (sin autor ni año; signatura y
sala en dos líneas), aprobada el 2026-12-09 con las palabras del usuario: "Apruebo B3,
actualiza el spec. No va a haber ejemplares con el mismo título. Actualiza tú las specs"
(la sesión principal actualiza `docs/product/spec.md`). Las variantes A, B2 y B quedan solo
como registro de lo descartado (sección 11). Palabras del usuario sobre la aprobación del
resto de la pantalla: "Confirmo la recomendada, apruebo el diseño". La aprobación cubre esta pantalla, el mockup y los cambios de la sección 10 sobre
los diseños ya aprobados (aplicados el mismo día). Es la respuesta del designer a la entrada 45 de [../../open-questions.md](../../open-questions.md),
actualizada con la spec vigente (`docs/product/spec.md`, líneas 19-28) y con ADR-033,
ADR-034 y ADR-035 (Accepted). Los valores de color son los de
[../visual-criteria.md](../visual-criteria.md); el contraste sigue sin verificarse con
herramienta.
Mockup: [favoritos.html](../mockups/favoritos.html)

**Decisiones del usuario sobre esta propuesta (2026-12-09, relayadas por la sesión
principal).** Palabras
literales: "1. A. Icono de corazón. 2. C 3. Un icono de actualizar. Cuando se pulsa que
aparezca un loader y luego el resultado (otro icono). No hace falta botón de buscar un
libro." Aplicadas así: (1) barra inferior, oculta en la ficha, corazón; (2) quitar al
instante, sin confirmación ni "Deshacer"; (3) la comprobación es un icono de actualizar sin
texto, que pasa a indicador de carga y luego al icono de resultado; (4) el estado vacío no
tiene botón.

La sección 10 lista los cambios en los diseños que ya estaban aprobados (experiencia,
criterios visuales, búsqueda, ficha). Con la aprobación del usuario, esos cambios se
aplicaron el 2026-12-09 en cada documento.

> **Lista compacta (Approved, 2026-12-28).** Respuesta literal del usuario: "1. A 2. Apruebo."
> La pantalla vigente está en [favoritos-cuadricula.md](favoritos-cuadricula.md) (mockup
> favoritos-cuadricula.html): **sustituye las secciones 3 a 7** de este documento, que quedan
> como registro, y la tarjeta B3 e híbrida. Siguen vigentes las secciones 1 (navegación), 2
> (corazón de la ficha, ampliado a sus errores) y 12 (modo "Mover", con las precisiones de esa
> sección). El mockup favoritos.html queda como registro de la tarjeta; sus pantallas de ficha
> siguen valiendo.

## Propósito
Saber deprisa cuáles de los libros guardados están disponibles en la Biblioteca González Garcés
y dónde están (signatura y sala), también sin conexión; la comprobación es a petición, libro a
libro.

## Qué dice la spec (resumen verificado)
- Se puede reordenar la lista; el orden se guarda y los nuevos entran arriba. La spec dice hoy
  "con una pulsación larga y arrastrando" (2026-12-10); el diseño vigente es el modo "Mover"
  (sección 12) y la viñeta de la spec la reescribe el usuario.
- Se marca y desmarca solo desde la ficha. Desde el 2026-12-28 **ya no se quita desde
  Favoritos** (la spec aún dice que sí; la reescribe el usuario). **En la lista
  de resultados no hay icono** (la parte de la entrada 45 que pedía icono en la lista está
  obsoleta).
- Cada favorito: título y signatura y sala de sus ejemplares de la González Garcés; con
  varios ejemplares distintos, solo la primera signatura con su sala y el recuento del resto
  (aprobado el 2026-12-10, sección 14; el texto de la spec lo actualiza el usuario). Autor y año se quitaron de la tarjeta el 2026-12-09 por decisión del usuario,
  que actualiza la spec (la spec original los incluía).
- La disponibilidad no se comprueba al abrir la pestaña: empieza en "no comprobado" y la
  acción "Comprobar disponibilidad" consulta solo ese libro. El resultado se mantiene hasta
  cerrar la app. Si el libro ya no está, se indica y no se borra solo. Esto vale para las
  tarjetas de un solo bloque de ejemplar; en las de varios bloques la disponibilidad se mira
  en la ficha y "Ya no está" se ve al abrirla (sección 3).
- Los datos guardados se ven sin conexión.

---

## 1. Navegación Búsqueda / Favoritos

> **Cambio (Approved 2026-12-29).** La barra tiene ahora Búsqueda, Novedades, el botón de la
> tarjeta de socio y Favoritos. Ver [novedades-comic.md](novedades-comic.md), sección 6.

### Alternativas
| | Qué es | Pros | Contras |
|---|--------|------|---------|
| **A (recomendada)** | Barra de navegación inferior de Material 3 con dos destinos, **solo en las dos pantallas principales**; se oculta en la ficha | Patrón estándar para 2-5 destinos de primer nivel; un toque; la ficha gana alto y mantiene su estructura aprobada (atrás, corazón) | Quita unos 80 dp de alto a las dos pantallas; con el teclado abierto la barra queda tapada |
| B | Igual que A, pero la barra **también se ve en la ficha** | La persona puede saltar a la otra pestaña sin volver | La ficha es un nivel más profundo: la barra mezcla "dónde estoy" con "volver"; qué pestaña queda marcada si se abrió desde Favoritos; roba alto justo donde hay más contenido (tarjetas de ejemplar) |
| C | Pestañas superiores (Primary tabs) bajo la barra de búsqueda | No quita alto abajo | Hay que alcanzar la parte alta con una mano; compite con la barra de búsqueda, que es lo primero y más visible (principio 1) |

**Elegida por el usuario: A** (con corazón; ver arriba). **Recomendación: A.** Es lo que propone el usuario y lo que recomienda Material 3 para
destinos de primer nivel; ocultarla en la ficha respeta que la ficha es un destino de
segundo nivel (se entra y se vuelve), igual que hoy.

### Comportamiento propuesto
- Dos destinos: **Búsqueda** (icono lupa) y **Favoritos** (icono corazón; relleno cuando
  está seleccionado, contorno si no). Siempre con etiqueta de texto. Indicador del destino
  activo con los roles estándar de M3 (secondaryContainer / onSecondaryContainer); contenedor
  de la barra en surfaceContainer. Etiqueta: `onSurface` si el destino está seleccionado y
  `onSurfaceVariant` si no (fijado el 2026-12-10; contrastes en visual-criteria.md, sección 5).
- Se abre en **Búsqueda** (la tarea principal; principio 1).
- Cambiar de pestaña **conserva el estado de cada una**: la búsqueda (texto, lista y
  posición) y los resultados de "Comprobar disponibilidad" de Favoritos (ADR-033, 3a). Viabilidad
  pendiente del architect (open-questions.md, entrada del designer sobre Favoritos).
- Abrir una ficha desde cualquiera de las dos pestañas oculta la barra; **atrás** vuelve a la
  pestaña de origen con su estado (mismo desvanecimiento aprobado, sin animación predictiva).
- Volver a tocar la pestaña activa lleva la lista al principio (convención de M3).
- **Atrás del sistema** en Favoritos: vuelve a Búsqueda; en Búsqueda, sale de la app
  (convención de Android para el destino de inicio). A confirmar con el architect.
- El **teclado** de Búsqueda **no se abre solo nunca** (cambio del 2026-12-11: tampoco al abrir
  la app, para llegar a Favoritos sin cerrarlo antes); se abre al tocar el campo. Tampoco salta
  al volver a la pestaña.
- Transición entre pestañas: la del sistema, sin movimiento propio (coherente con
  visual-criteria.md, sección 6).
- Con teclado abierto en Búsqueda la barra queda tapada por el teclado (comportamiento
  normal de Android).

---

## 2. Icono de favorito en la ficha

### Alternativas de posición
| | Posición | Pros | Contras |
|---|----------|------|---------|
| **A (recomendada)** | Acción a la derecha de la barra superior, frente a la flecha de atrás | Posición fija y conocida, sin tocar la cabecera aprobada; 48 dp; se ve también con la ficha desplazada | Puede pasar desapercibido para quien no lo busca |
| B | Junto al título, en la cabecera | Muy visible | Título largo sin límite de líneas: el icono se desplaza o roba ancho al título; desaparece al desplazar |
| C | Botón con texto "Añadir a favoritos" bajo los ejemplares | Explícito | Ocupa alto, compite con las tarjetas de ejemplar (lo importante, principio 2); inconsistente con el icono de la pestaña |

### Corazón o estrella
**Elegido por el usuario: corazón.** (Recomendación: corazón, el mismo icono que la pestaña Favoritos, para que se relacione).
La estrella suele leerse como "valoración" o "destacado" y no como "guardar". Alternativa
válida: estrella.

### Estados del icono (ficha)
| Estado | Aspecto | Descripción accesible |
|--------|---------|----------------------|
| Sin marcar | Corazón de contorno, onSurfaceVariant | "Añadir a favoritos" |
| Marcado | Corazón relleno, primary | "Quitar de favoritos" |
| Pulsado / foco | Capa de estado estándar de M3 (círculo de 48 dp) | igual que arriba |
| Cargando la ficha | **El icono no aparece** (no hay datos que guardar; ADR-033: solo se añade desde una ficha cargada) | - |
| Error de la ficha (2026-12-28) | Si el libro es favorito, corazón relleno para quitarlo; si no, no aparece | "Quitar de favoritos" |

Notas:
- La forma (contorno / relleno) distingue los dos estados además del color (nunca solo
  color).
- El icono muestra lo que dice la base de datos (ADR-035), sin estado optimista: el cambio
  puede tardar un instante.
- **Sin snackbar ni confirmación en la ficha.** Marcar y desmarcar es un toque reversible
  con otro toque; el cambio del icono y el anuncio del lector de pantalla bastan. No se
  pide petición de red ni aparece diálogo.
- El rojo no se usa: el corazón es azul (único acento; el rojo se reserva para fallos).

### Ficha: libro que ya no está en el catálogo (`NotFound`, nuevo)
Estado nuevo de la ficha (estado 9 de ficha.md): icono de información, título "Ya no está
en el catálogo", texto "Este libro ya no se encuentra en el catálogo." Sin "Reintentar" (no
serviría). Si el libro es favorito, botón "Quitar de favoritos". Sin corazón en la barra.

---

## 3. Pantalla Favoritos (registro: sustituida el 2026-12-28 por la lista compacta)

Las secciones 3 a 7 describen la tarjeta anterior y **no están vigentes**; ver
[favoritos-cuadricula.md](favoritos-cuadricula.md).

### Contenido (de arriba abajo)
1. **Barra superior pequeña** con el título "Favoritos" (la pestaña de búsqueda no tiene
   barra superior porque su primer elemento es la barra de búsqueda). Sin icono de orden. Con el
   modo "Mover" (sección 12) activo es una barra contextual (X "Cancelar", "Mover favorito",
   "Listo") y la barra de navegación inferior (punto 4) se sustituye por la de cuatro botones.
2. **Recuento** (si hay favoritos): "3 favoritos" / "1 favorito", texto pequeño en color
   secundario, como el total de resultados.
3. **Lista de tarjetas** (tarjeta tonal de 16 dp, separación de 8 dp, relleno de 16 dp).
4. **Barra de navegación inferior.**

### Orden de la lista
Los favoritos nuevos entran **arriba**. La persona puede reordenarlos con una pulsación larga que
abre el modo "Mover", con botones para subir, bajar, llevar al principio o al final (sección 12);
el orden manual se guarda y se mantiene al cerrar la app. Sin selector de orden (ni por título ni
por signatura, decisión del usuario del 2026-12-24) ni botón de restablecer en la v1.

Registro de descartadas: más antiguo primero (el reciente queda abajo, fuera de vista con
muchos favoritos) y alfabético por título (exige ordenar con acentos y mayúsculas, y el
libro recién añadido "desaparece" entre los demás).

### Portada en la tarjeta (Approved, 2026-12-22)
Origen: [favoritos-portadas.md](favoritos-portadas.md), alternativa A; palabras del usuario,
transmitidas por la sesión principal: "Apruebo el diseño A." *(Registro: la fila vigente es la
compacta, con caja de 43 × 64 dp; favoritos-cuadricula.md.)* Las dos clases de tarjeta llevan la
**caja de portada de la lista** (72 × 96 dp, 12 dp de separación, relleno propio, esqueleto y
fundido de [portadas.md](portadas.md)) a la **izquierda** de la cabecera (título y corazón) y de
los ejemplares. La **línea de disponibilidad** con el icono de actualizar (un bloque) o el
**pie** (varios bloques) va debajo, a todo el ancho, bajo la portada. Alturas aproximadas (a
mano, corregido el 2026-12-23 tras la revisión de P3; ver favoritos-portadas.md 3.2): un bloque
unos 176 dp (antes 154), varios bloques unos 166 dp. El esqueleto mide unos 128 dp por tarjeta. Tocar la portada abre la
ficha; no tiene foco ni texto hablado; la tarjeta se lee igual. El esqueleto de la pantalla
(estado 2) reserva la caja. Sin portada o sin clave: relleno propio al instante. **Decidido
(2026-12-23; ADR-054, opción A; palabras del usuario: "Acepto ADR-054 con la opción A" y "Acepto
tus recomendaciones para las dos"):** sin conexión y sin la imagen en caché se ve el relleno
propio, sin error visible; Favoritos pide las portadas visibles que no estén en caché, con la
misma regla y fuentes que la lista. Las alternativas B y C
quedan descartadas.

### Tarjeta de favorito
Versión B3 (Approved, 2026-12-09). **Sin autor ni año**: se ven en la ficha. Altura
aproximada con un ejemplar y título de una línea: unos 154 dp (cálculo a mano).

**Dos clases de tarjeta (Approved, 2026-12-10, sección 14).** Un *bloque* es un grupo de
ejemplares con la misma signatura y la misma sala.
- **Un solo bloque** (un ejemplar, varios idénticos agrupados, o ninguno): la tarjeta completa
  que describe esta sección, con su comprobación de disponibilidad.
- **Varios bloques** (dos o más bloques distintos tras agrupar los idénticos): solo el primero
  en el orden guardado, "y {M} ejemplares más" y un pie que lleva a la ficha, sin icono de
  actualizar ni estados de disponibilidad (apartado "Tarjeta de varios bloques", más abajo).

De arriba abajo, relleno de 16 dp:
1. **Fila de cabecera:** título (titleMedium, máximo 2 líneas con elipsis) y, a la derecha,
   el botón corazón relleno (primary) para **quitar de favoritos** (48 dp).
2. **Ejemplares guardados** (de la González Garcés; ver abajo).
3. **Línea de disponibilidad** (solo en la tarjeta de un solo bloque): a la izquierda el estado (icono + texto) y, a la derecha,
   un **icono de actualizar** de 48 dp (sin texto) que comprueba la disponibilidad de ese
   libro. Sin botón de texto.

Tocar la tarjeta (fuera de los dos botones) **abre la ficha**; la ficha actualiza las
signaturas guardadas al cargar (ADR-033). El resultado de "Comprobar disponibilidad" de la
tarjeta no cambia por abrir la ficha (solo lo cambia su propia acción).

La **pulsación larga** sobre el cuerpo de la tarjeta (no sobre el corazón ni, en la tarjeta
de un solo bloque, sobre el icono de actualizar) entra en el modo "Mover" (sección 12).

#### Ejemplares: varias signaturas o ninguna
- Un bloque (el único en la tarjeta de un solo bloque; el primero del orden guardado en la de
  varios bloques) con **dos líneas**:
  - "Signatura: **N RUSH qui**": "Signatura:" en 14 sp onSurfaceVariant y la signatura en
    18 sp, peso medio, sin partir (espacios no separables); línea de 24 dp.
  - "Sala: Sala préstamo": "Sala:" en 14 sp onSurfaceVariant y el valor en 14 sp onSurface;
    línea de 20 dp. Sin paréntesis.
  - 2 dp entre las dos líneas, sin divisores. Los valores
    no se alinean entre filas (una columna fija de etiquetas no aguanta fuentes grandes).
- **Ejemplares idénticos** (misma signatura y misma sala) se agrupan en un solo bloque con
  "· 3 ejemplares" al final de la línea de la sala: "Sala: Sala préstamo · 3 ejemplares".
  Con ejemplares distintos solo se muestra el primer bloque (apartado siguiente). Con un solo ejemplar no se
  muestra recuento.
- **Signatura o sala ausentes:** "Signatura no indicada" / "Sala no indicada" en cursiva y
  onSurfaceVariant, cada una en su línea y sin dos puntos.
- **Sin ejemplares** (lista guardada vacía): "Sin ejemplares en la Biblioteca González
  Garcés" con icono de bloqueo y tono neutro (mismo texto que la ficha). No es un error.
- El texto de la tarjeta se muestra siempre desde lo guardado, sin conexión también.

#### Tarjeta de varios bloques (Approved, 2026-12-10)
Cabecera y corazón como en la de un solo bloque. Después, de arriba abajo:
1. **Primer bloque** en el orden guardado (el del OPAC y el de la ficha), con el formato de
   arriba ("Signatura: **N RUSH qui**" / "Sala: Sala préstamo", con "· 2 ejemplares" si ese
   bloque tiene más de uno). Si le falta la signatura o la sala, "Signatura no indicada" /
   "Sala no indicada" (cursiva), sin buscar "el primero con signatura". Qué signatura se ve es
   indiferente para el usuario: se usa la primera (decisión Minor).
2. **Línea de resto:** "y {M} ejemplares más" ("y 1 ejemplar más" con M = 1), 14 sp
   `onSurfaceVariant`, línea de 20 dp, 2 dp bajo la sala. M = ejemplares guardados que no están
   en el primer bloque. Sin icono ni área táctil. Siempre aparece (por definición hay otro
   bloque).
3. **Pie:** "Ver disponibilidad en la ficha" + flecha de 20 dp, 14 sp peso medio,
   `onSurfaceVariant`, una línea de 20 dp. **No es un botón**: sin área táctil ni foco propios;
   toda la tarjeta (salvo el corazón) abre la ficha. Sin icono de actualizar, sin estados de
   disponibilidad y sin "Ya no está" en la tarjeta (se ve al abrir la ficha, estado 9).
- Altura: unos 166 dp (cálculo a mano, 360 dp, título de una línea); no crece con el número de
  ejemplares.
- **Cambio de clase:** cuando la ficha actualiza los ejemplares guardados y un favorito pasa de
  un bloque a varios (o al revés), se descarta el resultado de comprobación que tuviera y se
  ignora una comprobación en curso; al volver a un bloque aparece "Disponibilidad sin
  comprobar" (decisión Minor aceptada por el usuario).

#### Estados de la comprobación de disponibilidad
**Solo en la tarjeta de un solo bloque.** Cada tarjeta tiene su propio estado; varias pueden comprobarse a la vez; mientras una se
comprueba, su acción no está disponible (ADR-033).

Secuencia pedida por el usuario: icono de actualizar, al pulsarlo un indicador de carga y
después el resultado con otro icono. El resultado **siempre lleva también texto** (nunca
solo icono ni solo color).

| # | Estado | Icono de estado + texto (izquierda) | Icono de la derecha (48 dp) |
|---|--------|--------------------------------------|-----------------------------|
| 1 | No comprobado (inicial) | Interrogación en círculo, tono neutro: "Disponibilidad sin comprobar" | Actualizar (onSurfaceVariant), "Comprobar disponibilidad" |
| 2 | Comprobando | Sin icono propio: "Comprobando…" | **Indicador circular** de 24 dp en el mismo hueco de 48 dp (no es pulsable) |
| 3 | Disponible | Check, verde: "Disponible" | Actualizar, "Volver a comprobar disponibilidad" |
| 4 | No disponible | Bloqueo, onSurfaceVariant: "No disponible" (no rojo, como en los resultados) | Actualizar, "Volver a comprobar disponibilidad" |
| 5 | Error de red | Icono de error, color error: "No se pudo comprobar: sin conexión" | Actualizar **en color error**, "Reintentar comprobar disponibilidad" |
| 6 | Error del servicio | Icono de error, color error: "No se pudo comprobar: el catálogo no responde" | Actualizar en color error, "Reintentar comprobar disponibilidad" |
| 7 | Ya no está en el catálogo | Información, tono neutro (no es un fallo de la app): "Ya no está en el catálogo". Apoyo: "Se puede quitar de favoritos." | **Sin icono de actualizar** (no serviría). Botón de texto "Quitar de favoritos"; el corazón de la cabecera sigue ahí |
| 8 | No disponible, sin ejemplares | Como el 4; el bloque de ejemplares muestra "Sin ejemplares en la Biblioteca González Garcés" (se deduce de la lista guardada vacía tras comprobar; sin estado propio) | Actualizar |

Confirmado por el usuario ("Confirmo la recomendada"): el icono de resultado (check, bloqueo, error)
aparece a la izquierda junto al texto, y el icono de actualizar **permanece** a la derecha
para poder repetir la comprobación sin botón con texto. Alternativa: que el resultado ocupe
el hueco del icono de actualizar y que tocarlo repita la comprobación (más compacto, pero
la repetición no se ve como acción).

**Cómo se distingue el error y cómo se reintenta sin texto:** el error se distingue por
tres cosas a la vez: icono de error, texto "No se pudo comprobar: …" y color error; el
reintento es el mismo icono de actualizar, teñido de error y con la descripción "Reintentar
comprobar disponibilidad". El error se anuncia con prioridad alta.

Reglas:
- Los resultados se mantienen mientras viva la pantalla (rotar, cambiar de pestaña y volver,
  abrir una ficha y volver) y vuelven todos a "no comprobado" al cerrar la app (ADR-033, 3a).
  No hay gesto ni botón de recargar. No hay fecha de comprobación.
- Pulsar el icono de actualizar tras un resultado lanza otra petición para ese libro; es una acción del usuario.
- **No hay "Comprobar todos".** Sería muchas peticiones por una acción, que el usuario
  descartó (ADR-033).
- Con "Ya no está en el catálogo" se mantienen visibles los datos guardados, sin atenuar. El
  favorito no se borra solo.
- Al terminar una comprobación, el estado se anuncia al lector de pantalla.

#### Acción "Comprobar disponibilidad": elegida por el usuario, icono de actualizar
Alternativas que se presentaron: A, botón de texto en la tarjeta (recomendada); **B, icono
de actualizar sin texto (elegida por el usuario)**; C, la línea de estado como botón.
Consecuencias de B, asumidas: tarjetas más compactas; un icono sin texto no dice por sí
solo qué hace ni que consulta la red, y "actualizar" puede sugerir refrescar toda la lista.
Se mitiga con: la línea de estado "Disponibilidad sin comprobar" justo a su izquierda,
descripción accesible con el título del libro, área de 48 dp y el indicador de carga que
aparece en su sitio al pulsarlo.

### Estados de la pantalla
| # | Estado | Qué ve la persona usuaria |
|---|--------|---------------------------|
| 1 | Ideal | Recuento y tarjetas; las de un solo bloque, cada una en su estado de comprobación. |
| 2 | Cargando | Esqueleto: 3 tarjetas fantasma con la forma de un favorito, con brillo suave (mismo estilo que búsqueda y ficha); anuncio "Cargando favoritos…". Lo guardado está en el dispositivo, así que dura un instante; el architect puede omitirlo si la primera carga es inmediata. |
| 3 | Vacío | Icono de corazón de contorno, "Sin favoritos" y "Los libros se añaden con el corazón de su ficha." Sin botón (decisión del usuario); la pestaña Búsqueda está en la barra inferior. |
| 4 | Sin conexión | **No es un estado de la pantalla**: lo guardado se ve. Solo falla la acción de cada tarjeta de un solo bloque (estado 5 de la tabla de comprobación). Sin banner. |
| 5 | Error al leer los datos guardados | No se diseña: los fallos de la base de datos no son errores de negocio (contracts.md, sección 3b). |

---

## 4. Quitar un favorito (registro)

**Vigente desde el 2026-12-28:** solo desde la ficha, sin confirmación ni deshacer
(favoritos-cuadricula.md, sección 4). Lo que sigue es registro.

**Elegida por el usuario: C** ("2. C"): se quita al instante, sin confirmación y sin
"Deshacer". Alternativas que se presentaron: A, diálogo de confirmación; B, snackbar con
"Deshacer" (recomendada). Consecuencia asumida: un toque accidental en el corazón pierde el
favorito y volver a añadirlo exige buscar el libro y abrir su ficha. Mitigación de diseño:
el corazón de la tarjeta queda en la esquina superior derecha, lejos del icono de
actualizar (esquina inferior derecha), y ambos tienen 48 dp.

- Sin snackbar, sin diálogo y sin mensaje transitorio.
- La tarjeta desaparece de la lista al instante; el recuento se actualiza.
- Quitar desde la tarjeta "Ya no está en el catálogo" (corazón o "Quitar de favoritos")
  funciona igual.
- Quitar el último favorito muestra el estado vacío.
- Accesibilidad: al quitar, el lector de pantalla anuncia "Quitado de favoritos" y el foco
  pasa a la tarjeta siguiente (o a la anterior si era la última; o al título de la
  pantalla si no queda ninguna), para no perder el foco.

---

## 5. Textos (registro; vigentes en favoritos-cuadricula.md, sección 8)

| Elemento | Texto |
|----------|-------|
| Pestaña 1 | Búsqueda |
| Pestaña 2 | Favoritos |
| Título de la barra superior | Favoritos |
| Recuento | 3 favoritos / 1 favorito |
| Línea de signatura | Signatura: {signatura} |
| Línea de sala | Sala: {sala} |
| Ejemplares iguales (al final de la línea de sala) | · 3 ejemplares |
| Resto de ejemplares (tarjeta de varios bloques) | y {M} ejemplares más / y 1 ejemplar más |
| Pie (tarjeta de varios bloques) | Ver disponibilidad en la ficha |
| Signatura ausente | Signatura no indicada |
| Sala ausente | Sala no indicada |
| Sin ejemplares | Sin ejemplares en la Biblioteca González Garcés |
| Sin comprobar | Disponibilidad sin comprobar |
| Icono de actualizar, sin comprobar (descripción, no visible) | Comprobar disponibilidad, {título} |
| Indicador de carga (descripción, no visible) | Comprobando disponibilidad |
| Icono de actualizar, con resultado (descripción) | Volver a comprobar disponibilidad, {título} |
| Icono de actualizar, tras error (descripción) | Reintentar comprobar disponibilidad, {título} |
| Comprobando | Comprobando… |
| Disponible | Disponible |
| No disponible | No disponible |
| Error de red | No se pudo comprobar: sin conexión |
| Error del servicio | No se pudo comprobar: el catálogo no responde |
| Ya no está | Ya no está en el catálogo |
| Ya no está, apoyo | Se puede quitar de favoritos. |
| Quitar (botón con texto, solo si ya no está) | Quitar de favoritos |
| Quitar (descripción del corazón en la tarjeta) | Quitar de favoritos, {título} |
| Anuncio al quitar (no visible) | Quitado de favoritos |
| Añadir (descripción del corazón en la ficha) | Añadir a favoritos |
| Vacío, título | Sin favoritos |
| Vacío, texto | Los libros se añaden con el corazón de su ficha. |
| Cargando (solo anuncio) | Cargando favoritos… |
| Ficha, no está, título | Ya no está en el catálogo |
| Ficha, no está, texto | Este libro ya no se encuentra en el catálogo. |

## 6. Accesibilidad (registro; vigente en favoritos-cuadricula.md, sección 9)
- **Tarjeta:** el cuerpo se lee como una unidad: "Quichotte. Signatura N RUSH qui. Sala
  Sala préstamo. Disponibilidad sin comprobar." (sin los dos puntos; autor y año no están en
  la tarjeta y no se leen). Acción: "Abrir ficha". Tarjeta de varios bloques: "Mortadelo. Signatura COM IBA mor 29, sala Infantil e Xuvenil. Y 37 ejemplares más. Ver disponibilidad en la ficha."; agrupados: "3 ejemplares,
  signatura …, sala …".
- **Icono de actualizar (sin texto, Minor; solo en la tarjeta de un solo bloque):** área táctil de 48 × 48 dp; descripción de
  contenido con el verbo y el título del libro, que cambia con el estado ("Comprobar
  disponibilidad, Quichotte" / "Volver a comprobar disponibilidad, Quichotte" / "Reintentar
  comprobar disponibilidad, Quichotte"), para que no haya varios iguales en la lista. Su
  forma no cambia entre estados; solo el color en el error (el error no depende del color:
  también icono y texto de error).
- **Mientras comprueba:** el icono se sustituye en su mismo hueco de 48 dp por el indicador
  circular, con descripción "Comprobando disponibilidad", sin acción. El foco queda en ese
  elemento y no se pierde. Con "reducir animaciones", el indicador sigue girando (es
  información de progreso, no decoración).
- **Al terminar:** el texto de estado ("Disponible", "No disponible", "No se pudo
  comprobar: …") se anuncia como región activa (cortés; los errores con prioridad alta) y el
  foco vuelve al icono de actualizar, ya con su descripción nueva.
- Los dos iconos de la tarjeta de un solo bloque (actualizar y corazón) son elementos propios con foco, orden:
  cuerpo, actualizar, quitar (en la de varios bloques: cuerpo y quitar; el pie no tiene foco propio). El corazón dice "Quitar de favoritos, Quichotte".
- Barra inferior: cada destino con rol de pestaña y su estado seleccionado.
- Corazón de la ficha: con descripción de acción ("Añadir..." / "Quitar de favoritos").
- Disponibilidad: nunca solo color (icono + texto en todos los estados).
- Áreas táctiles de 48 dp mínimo (corazón, icono de actualizar, "Quitar de favoritos" cuando aparece, pestañas).
- **Fuente al 200 %:** el título de la tarjeta se limita a 2 líneas con elipsis **también con
  fuente grande**; el título completo está en la ficha y TalkBack lo lee entero (aclaración
  del 2026-12-10, no un cambio de comportamiento: el código ya lo hace; palabras del
  usuario: "A, y sigue con F8 mientras tanto"). El texto de estado pasa a más líneas junto al icono de actualizar, que mantiene sus 48 dp;
  los bloques de ejemplar ya están apilados. Barra inferior: etiquetas en una línea
  (dos destinos). Verificar en un dispositivo; el mockup lo aproxima con un zoom.
- **Modo oscuro:** mismos roles que visual-criteria.md (verde #7FDA8E, error #FFB4AB, tarjeta
  #1C2025, primary #9FCAFF para el corazón y el icono de actualizar; el icono de actualizar en error, #FFB4AB).
- **Contraste** (estimación a mano, sin herramienta): error sobre tarjeta, 5,60:1 claro y
  9,64:1 oscuro (ya calculado en visual-criteria.md); verde "Disponible" sobre tarjeta clara
  ≈ 5,6:1; primary sobre tarjeta clara, unos 5,6:1 (aproximación); el resto sin verificar.
- Movimiento: el cambio de corazón y de estado es un fundido breve de M3 (sin movimiento
  propio); "reducir animaciones" lo deja instantáneo y sin brillo en los esqueletos.

## 7. Interacciones (registro; vigentes en favoritos-cuadricula.md, sección 7)
- **Cambiar de pestaña:** barra inferior; conserva el estado de cada pestaña.
- **Tocar la tarjeta:** abre la ficha; atrás vuelve a Favoritos con la lista y los
  resultados de comprobación conservados.
- **Icono de actualizar** (solo en la tarjeta de un solo bloque; comprobar, volver a comprobar, reintentar): una petición solo de
  ese libro por pulsación; ninguna automática (ADR-001, ADR-007). Al pulsarlo se
  convierte en indicador de carga y luego aparece el resultado.
- **Pulsación larga:** entra en el modo "Mover" (botones Al principio, Subir, Bajar, Al final;
  mantener Subir o Bajar repite); "Listo" y atrás guardan una vez, la X cancela; sin deshacer
  (sección 12).
- **Corazón de la tarjeta:** quita el favorito al instante, sin confirmación ni deshacer.
- **"Quitar de favoritos" (libro que ya no está):** igual que el corazón.
- **Rotar:** conserva lista, posición y resultados de comprobación.
- **Tarjeta de varios bloques:** tocarla (salvo el corazón) abre la ficha, donde se ve la
  disponibilidad; no hay comprobación ni resultado en la tarjeta.

## 8. Qué se ha dejado fuera
- Icono de favorito en la lista de resultados (la spec lo excluye).
- Fecha de la última comprobación (decisión del usuario, ADR-033).
- Comprobar todos los favoritos a la vez; gesto de recargar.
- Buscar o filtrar dentro de favoritos; compartir. Selector de orden automático (título o
  signatura): descartado por ahora el 2026-12-24 (favoritos-orden.md, sección 5). (Reordenar
  entró el 2026-12-10 y se rehízo como modo "Mover" el 2026-12-24, sección 12.)

## 9. Preguntas para el architect
Ver [../../open-questions.md](../../open-questions.md), entrada del designer del 2026-12-09
sobre Favoritos.

## 10. Cambios en los diseños aprobados (aplicados el 2026-12-09)

Aprobados por el usuario junto con esta pantalla ("Confirmo la recomendada, apruebo el
diseño") y aplicados en cada documento, que sigue Approved.

| Documento (Approved) | Cambio |
|----------------------|--------|
| experience.md, "Navegación" | "Estructura de dos niveles... Sin barra de navegación inferior (solo hay un área en la v1)" pasa a: dos pestañas de primer nivel (Búsqueda, Favoritos) con barra inferior, y la ficha como segundo nivel sin barra. Atrás desde Favoritos vuelve a Búsqueda. Cambiar de pestaña conserva el estado. |
| experience.md, "Sensación de uso" | El teclado se mostraba al abrir la app; **sustituido el 2026-12-11**: no se abre solo nunca, solo al tocar el campo. |
| experience.md, principio 7 | Sin cambios; se aplica a Favoritos. Se añade al tono el estado "no comprobado" como estado neutro, no como error. |
| visual-criteria.md, secciones 1 y 5 | Nuevos componentes: barra de navegación inferior (secondaryContainer para el indicador, surfaceContainer para el contenedor), botón de icono de actualizar (también con el color error en el reintento) e indicador circular en su hueco, corazón relleno en primary. Disponibilidad: se añade "No comprobado" (icono de interrogación, onSurfaceVariant) y "Comprobando…". Sin colores nuevos. |
| visual-criteria.md, sección 7 | Orden de foco y anuncios de las pestañas y de la tarjeta de favorito. |
| screens/busqueda-y-resultados.md | La pantalla se ve con la barra inferior. Estado inicial: el teclado solo al abrir la app (sustituido el 2026-12-11: sin teclado al abrir). La pantalla pasa a ser una pestaña (propósito sin cambios). Sin icono de favorito en las tarjetas. Textos y estados sin cambios. |
| screens/ficha.md, "Contenido" | Barra superior: flecha de atrás y, a la derecha, el corazón (solo con la ficha cargada). |
| screens/ficha.md, "Estados" | Nuevo estado 9: "Ya no está en el catálogo" (`NotFound`). Estados 2 (cargando) y 5-6 (errores): sin corazón. |
| screens/ficha.md, "Interacciones" | Se quita "No hay acciones de reserva, favoritos ni compartir": favoritos pasa a ser un icono de la ficha; reserva y compartir siguen fuera. Nueva interacción: marcar y desmarcar. |
| screens/ficha.md, "Textos" y "Accesibilidad" | Textos nuevos del corazón y del estado 9; anuncio del estado del corazón. |
| mockups/busqueda-y-resultados.html y ficha.html | El de búsqueda se mostraría con la barra inferior; el de ficha, con el corazón. En esta propuesta se ilustran en favoritos.html sin tocar los aprobados. |

**Cambios del 2026-12-24 (modo "Mover", sección 12; palabras del usuario: "Apruebo M1 con las otras dos recomendaciones"):**

| Dónde | Cambio |
|-------|--------|
| favoritos.md, encabezado | Reordenar pasa de "arrastre, Approved 2026-12-10" a "modo Mover, Approved 2026-12-24" |
| favoritos.md, "Qué dice la spec" | La spec aún dice "arrastrando"; la reescribe el usuario |
| favoritos.md, 3 (contenido, barra superior) | Barra contextual del modo; barra de navegación sustituida mientras dura |
| favoritos.md, 3 (orden y tarjeta) | Pulsación larga entra en el modo; sin selector de orden |
| favoritos.md, 7 y 8 | Interacción de pulsación larga; selector de orden fuera de la v1 |
| favoritos.md, 12 | Sustituida entera; el arrastre queda como registro (12.8) |
| experience.md, "Sensación de uso" | La línea de reordenar describe el modo Mover |
| visual-criteria.md, 5 y 6 | Componentes y movimiento del modo; fuera tarjeta levantada y hueco |
| Colores | Ninguno nuevo |

---

## 11. Registro de la tarjeta más baja: B3 aprobada; A, B2 y B descartadas

**Resultado (2026-12-09):** el usuario aprobó la variante B3. Palabras: "Apruebo B3,
actualiza el spec. No va a haber ejemplares con el mismo título. Actualiza tú las specs".
La definición vigente de la tarjeta está en la sección 3. Esta sección conserva el análisis
y las variantes descartadas (A, B2 y B) como registro; ya no son propuestas. La nota sobre
dos libros con el mismo título queda superada por la respuesta del usuario (no habrá
ejemplares con el mismo título), así que ese riesgo no se mitiga.

Origen: petición del usuario (2026-12-09), palabras literales: "Quiero reducir la altura de
cada elemento, por lo que supongo que debería quitar información. Autor y año no son
necesarios, se podrán ver si el usuario va al detalle. La sala puede combinar con la
sinatura? Algo como Signatura: N RUSH qui (Sala Préstamo)." Mockup:
[favoritos.html](../mockups/favoritos.html), anexo C (A, B2, B y B3 comparadas).

### Opinión del designer
- **(a) Quitar autor y año: razonable, con un riesgo pequeño.** Ahorra unos 28 dp por
  tarjeta (línea de 20 dp más 8 dp de separación). Las personas eligen sus favoritos desde
  la ficha, el título y la signatura bastan casi siempre para reconocerlos, y el detalle
  está a un toque. Riesgos reales: (1) dos libros con el mismo título (ediciones, o títulos
  genéricos como "Antología") ya no se distinguen por autor o año; la signatura los separa
  solo si son obras distintas, porque la de dos ediciones de la misma obra suele coincidir;
  (2) un libro sin ejemplares guardados no tiene signatura, así que solo queda el título.
  Es reversible en una línea. Si el usuario quiere un punto medio, la variante B2 conserva
  solo el primer autor (unos 28 dp más que B).
- **(b) Combinar signatura y sala en una línea: buena idea, con reglas.** Es donde más se
  gana (unos 52 dp con un ejemplar, y unos 56 dp más por cada ejemplar distinto, porque
  desaparecen las dos etiquetas apiladas y el divisor). Riesgos y cómo se cubren:
  - *Signatura sin partir* (visual-criteria.md, sección 2): la signatura se escribe con
    espacios que no se parten, así que si no cabe todo, baja a la línea siguiente el
    paréntesis de la sala, nunca la mitad de la signatura.
  - *Fuente al 200 %:* la línea pasa a 2 o 3 líneas; sigue siendo más baja que las dos
    etiquetas apiladas de la versión A. Nada se corta.
  - *Ancho a 360 dp:* con "Signatura: N RUSH qui (Sala préstamo)" cabe en una línea (unos
    265 dp de unos 296 útiles). Con una signatura larga o una sala larga baja a dos líneas.
    No es un fallo.
  - *Jerarquía:* la signatura sigue siendo lo destacado (18 sp, peso medio); "Signatura:" y
    la sala van en 14 sp, onSurfaceVariant. Contraste de onSurfaceVariant sobre la tarjeta
    clara: alto (estimación a mano unos 7:1; sin verificar con herramienta).
  - *Sala sin etiqueta propia:* los nombres de sala del OPAC suelen empezar por "Sala"
    ("Sala préstamo"); si una sala no lo hiciera, el paréntesis sigue entendiéndose junto a
    "Signatura:". No está verificado con datos reales (solo se ha visto "Sala préstamo").
  - *TalkBack:* no se lee la puntuación; se lee "Signatura N RUSH qui, sala Sala préstamo".
- **No ocultar a TalkBack lo que se quita:** el autor y el año no se leen si no se ven, para
  que lo que se oye sea lo que se ve.

### Otras formas de ahorrar altura (no recomendadas salvo la 1)
1. **Compactar la línea de estado:** ya es una sola fila de 48 dp (el icono de actualizar
   fija el alto; la tarjeta usa un margen negativo de 12 dp para no gastar relleno). No hay
   más que ganar sin bajar de 48 dp. Se mantiene.
2. **Mostrar el estado solo tras la primera comprobación** (antes, solo el icono de
   actualizar junto a la signatura): ahorraría unos 36 dp en las tarjetas "sin comprobar",
   que son la mayoría. No se recomienda: el estado neutro "Disponibilidad sin comprobar"
   explica qué hace el icono, y la tarjeta crecería al comprobar (la lista se movería).
3. **Poner actualizar junto al corazón en la cabecera:** ahorra unos 16 dp, pero deja dos
   iconos de 48 dp pegados y, como quitar no se puede deshacer, aumenta el riesgo de quitar
   un favorito sin querer. No se recomienda.
4. **Reducir el relleno de 16 dp a 12 dp:** ahorra 8 dp, pero rompe la regla de relleno de
   visual-criteria.md (sección 4). No se recomienda.

### Alturas aproximadas (360 dp de ancho, fuente normal, un ejemplar, título de una línea)
| Versión | Contenido | Alto aprox. |
|---------|-----------|-------------|
| A (vigente) | Título, autor y año, signatura y sala en bloques apilados, estado | unos 216 dp |
| B2 (solo combinar) | Como A, con signatura y sala en una línea (se conserva el primer autor, sin año) | unos 160 dp |
| **B (propuesta)** | Título, una línea "Signatura: … (Sala …)", estado | unos 132 dp |

Son cálculos a mano a partir de los tamaños del mockup, no medidas de un dispositivo.
Ganancia de B sobre A: unos 84 dp (cerca del 40 %); cada ejemplar distinto añade unos 28 dp
en B frente a unos 84 dp en A.

### Tarjeta B (propuesta)
De arriba abajo, relleno de 16 dp:
1. **Cabecera:** título (titleMedium, hasta 2 líneas con elipsis) y corazón de quitar, como
   en A. **Sin autor ni año.**
2. **Ejemplares, una fila por ejemplar distinto:** "Signatura: **N RUSH qui** (Sala
   préstamo)". "Signatura:" en 14 sp onSurfaceVariant; la signatura en 18 sp, peso medio, sin
   partir; "(Sala préstamo)" en 14 sp onSurfaceVariant. Sin divisores ni etiquetas apiladas;
   8 dp entre filas.
   - *Ejemplares idénticos:* una sola fila con "· 3 ejemplares" al final: "Signatura: N
     PARD paz (Sala préstamo) · 3 ejemplares". Con un ejemplar no se muestra recuento.
   - *Signatura ausente:* "Signatura no indicada" en cursiva y color secundario, seguida de
     la sala si la hay. *Sala ausente:* "(Sala no indicada)" en cursiva. Ambas ausentes:
     "Signatura no indicada (Sala no indicada)".
   - *Sin ejemplares:* igual que en A: icono de bloqueo y "Sin ejemplares en la Biblioteca
     González Garcés".
3. **Línea de estado** con el icono de actualizar: sin cambios respecto a A (mismos
   estados, textos y colores).

Distinguir dos libros con el mismo título: solo por la signatura, y si coinciden, abriendo
la ficha. Es el coste asumido de (a).

### Textos nuevos o cambiados (solo B)
| Elemento | Texto |
|----------|-------|
| Fila de ejemplar | Signatura: {signatura} ({sala}) |
| Sala ausente en la fila | (Sala no indicada) |
| Ejemplares iguales | · 3 ejemplares |
| Lectura para TalkBack de la tarjeta | {título}. Signatura {signatura}, sala {sala}. {estado} |

Se quitan de la tarjeta: autor, año y las etiquetas "Signatura" y "Sala" apiladas. El resto
de textos de la sección 5 no cambia.

### Variante B3 (Approved, 2026-12-09): B con signatura y sala en dos líneas

Palabras literales del usuario sobre la propuesta: "Escojo la opción C3, pero quiero probar
con Signatura y Sala en dos líneas. De la siguiente manera: Signatura: N RUSH qui / Sala:
Sala Préstamo". "C3" es la tercera tarjeta de la sección C del mockup, que es B (sin autor
ni año): coincide. B3 es B con dos líneas por ejemplar. Mockup: favoritos.html, C3b y C8 a
C10.

**Definición.** Sin autor ni año. Por cada ejemplar distinto, dos líneas:
- "Signatura: **N RUSH qui**": "Signatura:" en 14 sp onSurfaceVariant y la signatura en 18 sp,
  peso medio, sin partir (altura de línea de 24 dp).
- "Sala: Sala préstamo": "Sala:" en 14 sp onSurfaceVariant y el valor en 14 sp onSurface
  (altura de línea de 20 dp).
- Entre las dos líneas, 2 dp; entre ejemplares distintos, 8 dp, sin divisores.
- Ejemplares iguales agrupados: "Sala: Sala préstamo · 3 ejemplares".
- Faltas: "Signatura no indicada" y "Sala no indicada" en cursiva y onSurfaceVariant, cada una en
  su línea (sin los dos puntos). "Sin ejemplares…" como en A y B.
- Resto de la tarjeta (cabecera, corazón, línea de estado con el icono de actualizar): igual
  que en B.

**Altura aproximada** (360 dp, fuente normal, un ejemplar, título de una línea; cálculo a
mano): A unos 216 dp, B unos 132 dp, B3 unos 154 dp.
- Ahorro de B3 frente a A: unos 62 dp (cerca del 29 %).
- Coste de B3 frente a B: unos 22 dp (cerca de un 17 % más alta que B).
- Cada ejemplar distinto: unos 54 dp en B3, unos 32 en B y unos 88 en A.

**Opinión del designer.**
- **Etiquetas en línea, no sobre el valor.** Las etiquetas pequeñas apiladas de A cuestan 16
  dp por campo; en línea, "Signatura:" y "Sala:" se leen a la vez que el valor y no gastan
  altura. Es lo que escribió el usuario.
- **La signatura sigue a 18 sp en peso medio.** Es el dato que se usa en la estantería y la
  jerarquía necesita un único elemento dominante; la sala, a 14 sp, queda en segundo plano.
- **Valor de la sala en onSurface, etiqueta en onSurfaceVariant:** el dato se lee mejor que
  el rótulo. Contraste a mano, sin herramienta: onSurface sobre la tarjeta clara más de 12:1
  y onSurfaceVariant unos 7:1.
- **Redundancia "Sala: Sala préstamo".** Es literal, tal como la dio el OPAC y la escribió el
  usuario; se acepta. Si molesta, se puede quitar la etiqueta "Sala:" (queda "Sala préstamo")
  y ganar ancho, pero se pierde la simetría con "Signatura:". No lo cambio sin que lo pida.
- **Los valores no quedan alineados** (las etiquetas miden distinto). Alinearlos con una
  columna fija de etiquetas no aguanta fuentes grandes, así que no se hace.
- **200 %:** cada línea se parte por palabras y la signatura no se parte; sigue ocupando
  menos que las etiquetas apiladas de A. **Dos libros con el mismo título** siguen
  indistinguibles, igual que en B.
- **TalkBack:** "Signatura N RUSH qui. Sala Sala préstamo." Autor y año no se leen.
- **Frente a B:** B3 respeta el texto exacto del usuario y se escanea mejor (la signatura
  tiene su propia línea y no depende del ancho de la sala); B es más baja y más densa. Con
  una signatura larga y una sala larga, B ya ocupa dos líneas y se acerca a B3.

### Qué afecta a otros documentos (aprobada B3)- **Spec (propiedad del usuario):** la sesión principal actualiza `docs/product/spec.md`
  (la línea sobre lo que muestra cada favorito). El designer no la toca.
- **Architect:** la tarjeta no necesita autores ni año en su UiModel (ui-models.md, pantalla
  de Favoritos, 5c). Signatura y sala en dos líneas con el texto de B3, sala sin paréntesis,
  signatura sin partir y agrupado de ejemplares iguales. `FavoriteModel` (contracts.md, 3b)
  sigue guardando autores y año (ADR-033); decide el architect si se dejan de guardar. Ver
  open-questions.md.

---

## 12. Reordenar favoritos con el modo "Mover"

Estado: **Approved (2026-12-24)**. Palabras del usuario, transmitidas literalmente por la sesión
principal: "Apruebo M1 con las otras dos recomendaciones". **Sustituye** al reordenado por
pulsación larga y arrastre (Approved el 2026-12-10, "Apruebo el diseño de reordenar, pásaselo al
designer"), que queda retirado. El diseño completo, los estados, los textos y el registro de lo
descartado están en [favoritos-orden.md](favoritos-orden.md); esta sección es su resumen en el
contexto de la pantalla. Mockup: [favoritos-orden-alternativas.html](../mockups/favoritos-orden-alternativas.html)
(M1a y M1b). Origen: "Quiero modificar la funcionalidad de ordenar la lista de favoritos, no
funciona bien. Dame otras opciones" y "Arrastrar es incómodo".

**Con la lista compacta (2026-12-28)** el comportamiento del modo no cambia. Léase "fila" donde
dice "tarjeta": no hay corazón; el único botón es el de disponibilidad, que se oculta en el modo
conservando su hueco; la portada es de 43 × 64 dp (2026-12-29) y las filas miden unos 80 dp. Las menciones de
abajo al corazón, a la tarjeta B3 y a sus alturas quedan sin efecto.

### 12.1 Gesto: cómo se entra
**Pulsación larga sobre el cuerpo de la tarjeta** (también sobre la portada; fuera del corazón y
del icono de actualizar). No hay arrastre, ni asas, ni icono nuevo en la barra superior ni pista
visible; la tarjeta B3 no cambia en la lista normal. Consecuencia asumida: el gesto no se
descubre solo. Con un solo favorito, cargando o vacío, la pulsación larga no hace nada.

### 12.2 El modo
- **Barra superior contextual** (sustituye a la de "Favoritos" mientras dura): X "Cancelar",
  título "Mover favorito" y acción "Listo".
- **Tarjeta marcada:** fondo `secondaryContainer` y contorno de 3 dp `primary`. Las demás no
  cambian, pero sin corazón ni icono de actualizar, que no responden durante el modo.
- **Barra inferior fija de 64 dp** (sustituye a la de navegación, que se oculta): Al principio,
  Subir, Bajar, Al final. Los imposibles (en la primera o última tarjeta) al 38 % y sin respuesta.
- **Mantener pulsado:** Subir o Bajar mueven 1 con un toque; al mantener, a los 0,4 s repiten
  (unas 3 posiciones por segundo) y a 1 s aceleran (unas 8); se paran al soltar o al llegar al
  extremo. Cifras sin probar en el dispositivo (Minor).
- **La lista se desplaza** para que la tarjeta marcada no salga de la vista. Cada movimiento es
  visual hasta salir.
- **Salir:** "Listo" y atrás (botón o gesto) conservan lo hecho y guardan **una sola vez**; la
  **X** descarta todo y deja el orden de antes de entrar. Sin deshacer global.
- Rotar conserva el modo. No se pide nada a la red. Movimiento reducido: la tarjeta salta a su
  sitio sin desplazamiento animado.

### 12.3 Convivencia con la tarjeta actual
- **Tocar** (pulsación corta) fuera del modo sigue abriendo la ficha; el corazón y el icono de
  actualizar conservan su toque. La pulsación larga solo se reconoce fuera de los iconos de 48 dp
  (dos en la tarjeta de un solo bloque; solo el corazón en la de varios bloques; el pie no es un
  botón).
- **Portada (Approved 2026-12-22):** es parte del cuerpo de la tarjeta; la pulsación larga sobre
  ella entra en el modo y la portada viaja con la tarjeta marcada.
- **Comprobaciones en curso** (un solo bloque): no impiden entrar ni mover; el resultado viaja
  con su tarjeta. Las tarjetas de varios bloques (unos 166 dp como máximo) se mueven enteras.
- **Quitar y cambiar de pestaña** no son posibles durante el modo.

### 12.4 Orden y persistencia (decidido, sin cambios)
Palabras del usuario (2026-12-10): "Quiero que si reordeno algo, ese reordenado se mantenga
aunque cierre la app". Por tanto:
- El orden manual **se guarda** y se mantiene al cerrar y abrir la app.
- Un favorito nuevo entra **arriba** y el resto conserva su orden; uno que se quita y se vuelve a
  añadir entra arriba.
- **Sin botón "Restablecer orden"** y **sin selector de orden** en la v1 (decisión 2 del usuario,
  2026-12-24: sin selector automático por ahora).
- Cómo se guarda (solo al salir o cada paso) lo decide el architect (open-questions.md).

### 12.5 Accesibilidad (Minor)
Cuatro acciones personalizadas en la tarjeta (Mover al principio / Subir / Bajar / Mover al
final) que mueven y guardan sin entrar en el modo; en el modo, botones normales (sin repetición
con TalkBack), foco en la tarjeta marcada y anuncio "{título}, posición {n} de {m}" al soltar o
cada 1 s. Detalle en favoritos-orden.md, 1.5. **Sustituye a "No tengas en cuenta Talkback"** del
2026-12-10 para esta función.

### 12.6 Textos
Mover favorito (título) / Cancelar (X) / Listo / Al principio / Subir / Bajar / Al final. Tabla
completa en favoritos-orden.md, sección 3.

### 12.7 Cambios en los diseños aprobados (aplicados el 2026-12-24)
Aprobados con las palabras del usuario de arriba y ya aplicados:
- **favoritos.md:** sección 3 ("Orden de la lista" y el párrafo de la tarjeta), 7 (interacciones),
  8 (fuera de la v1), la barra superior (sección 3, contenido) y esta sección 12.
- **experience.md, "Sensación de uso":** la línea de reordenar.
- **visual-criteria.md, secciones 5 y 6:** componentes y movimiento del modo; fuera la tarjeta
  levantada y el hueco discontinuo.
- **Spec:** la viñeta de reordenar (docs/product/spec.md, línea 54) la reescribe el usuario.
- **busqueda-y-resultados.md y ficha.md:** sin cambios. Ningún color nuevo.

### 12.8 Registro: el arrastre retirado (2026-12-24)
El reordenado por pulsación larga y arrastre (levantar la tarjeta con escala 103 % y sombra, hueco
discontinuo, autodesplazamiento de bordes, soltar para guardar) queda retirado: "Arrastrar es
incómodo". Las alternativas B (asas), C (selector) y D (A + C), la A con hoja inferior, M2 y M3
están descartadas (favoritos-orden.md, sección 5). Del arrastre se conservan el orden guardado, la
entrada arriba y la ausencia de deshacer y de restablecer. El mockup
[favoritos-reordenar.html](../mockups/favoritos-reordenar.html) es solo registro.

---

## 13. Registro: tarjeta con muchos ejemplares (descartada, 2026-12-10)

> **Descartada: sustituida por la sección 14 (Approved).** El usuario no eligió A, B ni C:
> pidió una cuarta cosa y aprobó la sección 14. Se conserva solo como registro.

Estado: **descartada** (antes Proposed). Nada de esta sección está vigente; la sección 3 (tarjeta B3) sigue
vigente hasta que el usuario decida. Mockup:
[favoritos-ejemplares.html](../mockups/favoritos-ejemplares.html).

Origen: petición del usuario, palabras literales: "He encontrado una cosa que quiero
cambiar. Busco por "mortadelo" y añado a favoritos "Mortadelo / [Francisco Ibañez]" (Es el
que aparece en segundo lugar). Como esa obra es una colección de muchos títulos, en la
pantalla de favoritos me aparecen muchas signaturas. No quiero ver todas las signaturas,
queda mal."

### 13.1 Qué dice hoy el diseño
La sección 3 ("Ejemplares: varios o ninguna") dice: "Ejemplares distintos se muestran por
separado, **sin límite**". Solo hay una regla de agrupado de ejemplares idénticos. No hay
tope: cada ejemplar distinto añade unos 54 dp, así que una obra con 38 volúmenes mide unos
2.150 dp (más de tres pantallas) y empuja al resto de favoritos fuera de vista. El diseño
no previó colecciones; la respuesta del usuario "No va a haber ejemplares con el mismo
título" cubría libros distintos con el mismo título, no una obra con muchos volúmenes.

### 13.2 Para qué sirve la signatura aquí
La signatura sirve para encontrar el ejemplar en la estantería. En una colección, las
signaturas solo se diferencian en el número de volumen ("COM IBA mor 29", "mor 28"…) y la
sala es la misma: con decenas de volúmenes, la persona no necesita las 38 a la vez; le
basta con saber dónde está la colección (signatura base y sala) y, cuando quiera un
volumen concreto, ir a la ficha. No se propone derivar la signatura base recortando el
número (no es un dato verificado ni se puede fiar de su formato).

### 13.3 Opciones

| | Qué se ve | Altura de la tarjeta (38 ejemplares) | Pros | Contras |
|---|-----------|------------------------------------|------|---------|
| **A (recomendada)** | Los 3 primeros ejemplares distintos y, debajo, "y 35 ejemplares más en la ficha" | unos 290 dp | Sigue sirviendo para localizar la colección sin conexión; sin interacción nueva; los casos de 1 a 4 ejemplares no cambian; la altura queda acotada, también para arrastrar | Hay que elegir el orden y el número (N); la persona no ve qué volúmenes faltan hasta abrir la ficha |
| B | Solo "38 ejemplares · signaturas en la ficha", sin ninguna signatura | unos 132 dp | La más baja y limpia | La tarjeta deja de servir para localizar el libro sin conexión (la ficha necesita red); salto brusco en el umbral (con 4 ejemplares hay signaturas y con 5 no) |
| C | Como A, con un botón "Ver los 38 ejemplares" que despliega el resto en la tarjeta | plegada unos 318 dp; desplegada unos 2.200 dp | Todo está al alcance sin salir de la lista | Vuelve el problema al desplegar; tres zonas con acción en una tarjeta (tocar abre la ficha, el botón despliega, el icono comprueba); el estado desplegado hay que conservarlo al rotar y al cambiar de pestaña; con una tarjeta desplegada el arrastre (sección 12) se vuelve impracticable (autodesplazamiento largo) o exige plegar al levantar; el botón de 48 dp añade unos 28 dp más |

Descartadas sin mockup:
- **Agrupar por sala:** en el caso real todos los volúmenes están en la misma sala, así que
  no reduce nada y además pierde la signatura.
- **Solo las disponibles:** la disponibilidad no se guarda ni se comprueba al abrir la
  pestaña (ADR-033), así que no hay dato para filtrar; sería un cambio de producto.
- **Elegir qué signaturas se ven:** exige una acción de configuración por favorito; fuera de
  alcance.

### 13.4 Opinión del designer
- **Recomiendo A con N = 3.** Resuelve la queja con el cambio más pequeño y mantiene la
  utilidad principal de la tarjeta (dónde está, también sin conexión). N = 3 deja intactos
  los casos de 1 a 3 ejemplares, que son los normales según el usuario. Con N = 2 una
  tarjeta de 3 ejemplares ya llevaría línea de resto (mockup A4): se cambia el caso normal
  para ahorrar 54 dp.
- **Orden: el guardado**, que es el del OPAC y el de la ficha. Es el único criterio sin
  inventar datos. El inconveniente es que no se puede garantizar que los tres primeros sean
  los "más útiles"; en la captura aparecen de mayor a menor número de volumen, pero no es un
  dato verificado que el OPAC lo devuelva siempre así.
- **Umbral:** el tope solo actúa a partir de 5 ejemplares distintos. Con 4 se ven los 4: una
  línea "y 1 ejemplar más" ocuparía casi lo mismo que el ejemplar que oculta y obliga a abrir
  la ficha por una sola signatura. Con 3 o menos, no hay línea.
- **El tope se aplica después de agrupar** los ejemplares idénticos (un bloque "· 3
  ejemplares" cuenta como un solo bloque), y la línea de resto cuenta **ejemplares**, no
  bloques ("y 35 ejemplares más en la ficha").
- **B** es defendible si el usuario prioriza la limpieza sobre la utilidad sin conexión.
- **C** no se recomienda: la interacción extra no compensa y choca con reordenar.
- La línea de resto **no es un botón**: tocar la tarjeta ya abre la ficha. Así se evita una
  segunda acción en la tarjeta y el conflicto con la pulsación larga de reordenar.

### 13.5 Definición de la opción A (si se aprueba)
- **Cuándo:** ejemplares distintos (tras agrupar) > 4. Se ven los 3 primeros, en el orden
  guardado, con el mismo formato de dos líneas de la sección 3.
- **Línea de resto:** texto de 14 sp en `onSurfaceVariant`, línea de 20 dp, 8 dp bajo el
  último bloque. Sin icono, sin chevron, sin color de acento, sin área táctil propia.
- **Texto:** "y {M} ejemplares más en la ficha", con M = ejemplares totales menos los de los
  bloques visibles (cuentan los repetidos de los bloques agrupados). Con M = 1 no se llega
  nunca (el umbral exige al menos 5 bloques, así que M ≥ 2).
- **Altura aproximada:** 3 bloques (162 dp) + línea (28 dp) sobre la base de la tarjeta:
  unos 290 dp en el peor caso; antes crecía sin límite.
- **Resto de la tarjeta sin cambios:** cabecera, corazón, línea de estado, icono de
  actualizar, estados de comprobación, "Ya no está en el catálogo", sin ejemplares,
  reordenar (la tarjeta levantada y su hueco miden unos 290 dp como máximo; mockup A6).
- **Fuente al 200 %:** la línea pasa a varias líneas; nada se corta.
- **Lectura hablada (Minor, sin consultar):** "…ejemplar 3: …; y 35 ejemplares más."

### 13.6 Qué afecta a otros documentos (si se aprueba A)
- **ficha.md:** sin cambios en esta propuesta. La ficha ya muestra una tarjeta por ejemplar
  y el resumen "N de M ejemplares disponibles", así que con 38 ejemplares mide más de dos
  pantallas. No se cambia sin que el usuario lo pida (decisión 3 abajo).
- **Datos guardados:** con A y con C se siguen guardando todos los ejemplares (ADR-033
  guarda signatura y sala de cada uno): el tope es solo de presentación y la ficha los
  actualiza al cargar. Con B bastaría un recuento, pero seguirían guardándose las
  signaturas para no perder nada; no hace falta cambiar el esquema.
- **Architect (ui-models.md 5c y contracts.md):** la presentación de `FavoriteUIModel` debe
  recibir el tope y un recuento de ejemplares ocultos (A) o solo el recuento (B); el cálculo
  se haría después del agrupado de ejemplares idénticos que ya existe. El tope es una
  constante (en A, 3 visibles y umbral de 5 bloques). Para C además haría falta un estado
  "desplegado" por favorito en el estado de la pantalla, conservado al rotar. Ver
  open-questions.md (entrada del designer del 2026-12-10).
- **Spec (propiedad del usuario):** la línea "para cada ejemplar de la Biblioteca González
  Garcés, la signatura y la sala" tendría que matizar que, con muchos ejemplares, la
  tarjeta muestra solo los primeros y el recuento del resto. No la toca el designer.

---

## 14. Tarjeta híbrida: un ejemplar como hoy, varios con una sola signatura (Approved, 2026-12-10)

Estado: **Approved (2026-12-10)**. Palabras del usuario: "Recomendadas las tres, apruebo el
diseño". Ya está integrada en el cuerpo de las secciones 3, 5, 6, 7 y 12, que describen el
comportamiento vigente; esta sección queda como razonamiento y registro de decisiones.
**Sustituye a la sección 13** (descartada).
Mockup: [favoritos-una-signatura.html](../mockups/favoritos-una-signatura.html).

Origen, palabras literales del usuario. Petición: "Quiero que sólo aparezca una signatura.
Además no tiene sentido el botón de comprobar disponibilidad, ya que no lo comprueba
individualmente para cada signatura. Que ponga algo como "Ir al detalle para comprobar
disponibilidad", o lo que proponga el designer y tú." Respuestas a las tres decisiones de la
propuesta anterior (registro en la sección 15): "1. Sólo las de varios ejemplares. 2. Una
cualquiera, da igual. 3. No".

### 14.1 Interpretación (confirmada por el usuario al aprobar)
- (1) Modelo **híbrido**: la tarjeta con un solo ejemplar se queda como la B3 aprobada
  (signatura, sala, icono de actualizar, estados de disponibilidad, "Ya no está en el
  catálogo"); la de varios ejemplares usa la propuesta nueva.
- (2) La signatura de las de varios es indiferente para el usuario: se usa **la primera del orden
  guardado** (decisión Minor del designer: es lo único que no inventa datos).
- (3) No se conserva ningún resultado de disponibilidad en las tarjetas de varios: solo se
  comprueba en la ficha.
- **Lo que el usuario no había dicho** (la línea "y {M} ejemplares más" y la definición de
  "varios") lo aprobó con "Recomendadas las tres" (14.5).

### 14.2 Qué cuenta como "varios ejemplares"
Regla propuesta y más conservadora: **varios = dos o más bloques distintos tras agrupar los
idénticos** (misma signatura y misma sala = un bloque; ya es la regla de la sección 3). Todo lo
demás es "un solo bloque": un ejemplar, varios ejemplares idénticos agrupados, y sin
ejemplares.
- **Por qué esta y no "más de un ejemplar guardado sin agrupar":** es el menor cambio sobre lo
  aprobado y la queja del usuario no se aplica a ese caso. Con ejemplares idénticos la
  signatura mostrada sí vale para todos ("Sala: Sala préstamo · 2 ejemplares"), así que la
  comprobación por libro es exacta y la tarjeta es la B3 de hoy.
- **El agrupado "· 3 ejemplares" sigue** en las tarjetas de un solo bloque, y también en el
  primer bloque de una tarjeta de varios (ver 14.3).
- **Alternativa (a):** varios = más de un ejemplar guardado, aunque sean idénticos. Regla
  más simple de explicar ("más de un ejemplar"), pero quita la comprobación a libros cuya
  tarjeta no tiene el defecto que motivó el cambio. No la recomiendo.
- **Sin ejemplares** (lista guardada vacía): un solo bloque, conserva la comprobación.

### 14.3 La tarjeta de varios bloques
De arriba abajo, relleno de 16 dp (cabecera y corazón sin cambios):
1. **Primer bloque** en el orden guardado, con el formato de la sección 3: "Signatura:
   **N RUSH qui**" y "Sala: Sala préstamo" (con "· 2 ejemplares" si ese bloque tiene más de
   uno). Si le falta la signatura o la sala: "Signatura no indicada" / "Sala no indicada"
   (cursiva), sin buscar "el primero con signatura".
2. **Línea de resto** (aprobada): "y {M} ejemplares más" ("y 1 ejemplar
   más" con M = 1), 14 sp `onSurfaceVariant`, línea de 20 dp, 2 dp bajo la sala. M = ejemplares
   guardados que no están en el primer bloque. Siempre aparece en una tarjeta de varios (por
   definición hay al menos un bloque más). Sin icono ni área táctil. Motivo: la signatura
   sirve para localizar el libro, y en una colección una sola, sin más, parece "el libro".
   Alternativa: sin línea (más limpia; riesgo de error).
3. **Pie:** "Ver disponibilidad en la ficha" + flecha de 20 dp, 14 sp peso medio,
   `onSurfaceVariant`, una línea de 20 dp. **No es un botón:** sin área táctil ni foco propios.
   El texto del usuario ("Ir al detalle para comprobar disponibilidad", 44 caracteres)
   pasaría casi seguro a dos líneas a 360 dp (estimación) y usa "detalle" (la app dice
   "ficha"); se cambia sin más efecto si lo prefiere. Estilo discreto (mockup B2); en color
   primary (B3) no se recomienda.
4. **Sin icono de actualizar, sin estado de disponibilidad, sin "Ya no está".**

Toda la tarjeta (salvo el corazón) abre la ficha, como hoy. La pulsación larga entra en el
modo "Mover". Altura (cálculo a mano, 360 dp, título de una línea): unos 166 dp
(antes: más de 2.000 dp con 38 ejemplares). La tarjeta de un solo bloque no cambia (unos 154 dp).

### 14.4 Incoherencias del modelo híbrido (el usuario debe conocerlas)
1. **"Ya no está en el catálogo" depende de la clase de tarjeta.** En un solo bloque se ve en la
   tarjeta tras comprobar; en varios, solo al abrir la ficha (estado 9, ya aprobado). Tampoco
   hay error de red ni resultado de disponibilidad en las de varios. Propuesta (Minor): se
   acepta; el pie dice dónde se mira.
2. **Un favorito puede cambiar de clase** cuando la ficha actualiza sus ejemplares (ADR-033):
   de un bloque a varios, o al revés. Propuesta (Minor, conservadora): al pasar a varios se
   **descarta** el resultado de comprobación que tuviera, y si vuelve a un bloque aparece "sin
   comprobar". Es lo único que no engaña (el "Disponible" anterior no diría a qué ejemplar se
   refiere). Revertible con una línea; lo decide el architect cómo se implementa. Una
   comprobación en curso cuando la tarjeta cambia de clase: su resultado se ignora.
3. **Reordenar:** el icono atenuado depende de la clase. Un solo bloque: corazón e icono de
   actualizar (como la sección 12). Varios: solo el corazón. Regla común: se atenúan los
   botones de la tarjeta. Propuesta (Minor).
4. **Aspecto desigual en la lista:** unas tarjetas con línea de estado de 48 dp y otras con un
   pie de una línea; dos alturas características. Se acepta; es el coste del híbrido.
5. **Una persona puede no saber que en las de varios no hay comprobación en la lista.** El
   pie lo dice ("Ver disponibilidad en la ficha"). Sin más pista.
6. **Reglas del texto de ejemplares con dos formas** ("· 2 ejemplares" dentro del bloque y "y M
   ejemplares más" debajo) en la misma tarjeta, p. ej. un primer bloque con 2 copias idénticas y
   otro bloque con 1: "Sala: X · 2 ejemplares" y "y 1 ejemplar más". Es correcto, pero algo
   denso. Si molesta, es la razón para preferir una regla única (decisión 2).

### 14.5 Decisiones del usuario (resueltas: "Recomendadas las tres, apruebo el diseño")
1. **Línea "y {M} ejemplares más"** (no la mencionó). Recomendación: **sí**. Consecuencia:
   unos 22 dp más por tarjeta de varios; sin ella, una signatura suelta en una colección
   puede inducir a error.
2. **Qué cuenta como "varios".** Recomendación: **bloques distintos tras agrupar** (14.2).
   Consecuencia: dos ejemplares idénticos mantienen la comprobación. Alternativa: más de un
   ejemplar guardado aunque sean idénticos (todas esas tarjetas pierden la comprobación).
3. **Incoherencias 14.4.2 y 14.4.1** (descartar el resultado al cambiar de clase; "Ya no está"
   solo en la ficha en las de varios). Recomendación: **aceptarlas como están**. Consecuencia:
   un favorito puede perder su "Disponible" tras abrir la ficha si cambia de clase.
Texto exacto del pie, estilo del pie y regla de atenuado al reordenar: Minor del designer.

### 14.6 Qué cambia en los documentos aprobados (aplicado el 2026-12-10)
Mucho menos que con "todas las tarjetas": la comprobación por tarjeta y sus estados se quedan
(solo para un bloque).
- **favoritos.md:** sección 3, "Tarjeta de favorito" (añadir la tarjeta de varios bloques y la
  regla de 14.2); "Ejemplares: varias signaturas o ninguna" (el "sin límite" y "ejemplares
  distintos se muestran por separado" pasan a: con varios bloques, solo el primero y la línea de
  resto); "Estados de la comprobación" y la acción (precisar "solo tarjetas de un bloque");
  sección 5 (textos nuevos: "y {M} ejemplares más", "Ver disponibilidad en la ficha");
  sección 6 (lectura de la tarjeta: "Ejemplar 1: …; ejemplar 2" pasa a signatura del primero,
  "y M ejemplares más"); sección 7 (la tarjeta de varios no tiene icono de actualizar);
  sección 12.2 y 12.3 (el icono atenuado y las zonas excluidas de la pulsación larga dependen
  de la clase); sección 13 (descartada).
- **experience.md:** "Sensación de uso", Favoritos: "se consulta solo cuando la persona lo
  pide, libro a libro" pasa a "...desde la lista para los libros con un solo ejemplar; con varios,
  en la ficha". Principio 7 y navegación: sin cambios.
- **visual-criteria.md:** sección 5 (nuevo: pie con flecha y línea de resto; el icono de
  actualizar se queda). Secciones 1 y 7: sin cambios. Sin colores nuevos.
- **ficha.md:** sin cambios. Pasa a ser el único sitio para comprobar la disponibilidad de los
  libros con varios ejemplares y para descubrir allí "Ya no está".
- **Spec (propiedad del usuario; propuesta de texto, el designer no toca el fichero).**
  Sustituir las líneas 23-24 y 25-28 por:
  > - Cada favorito muestra el título y la signatura y la sala de sus ejemplares en la
  >   Biblioteca González Garcés. Si tiene varios ejemplares distintos, solo se muestra la
  >   primera signatura con su sala y cuántos ejemplares más hay. El autor y el año se ven en
  >   la ficha.
  > - La disponibilidad no se comprueba al abrir la pestaña. En los favoritos con un solo
  >   ejemplar (o varios iguales) empieza en "no comprobado" y tiene una acción "Comprobar
  >   disponibilidad" que consulta solo ese libro. El resultado se mantiene hasta cerrar la
  >   app. En los favoritos con varios ejemplares distintos no hay esa acción: la tarjeta lleva
  >   a la ficha, donde se ve la disponibilidad de cada ejemplar.
  > - Si un libro ya no está en el catálogo, se indica al comprobarlo (un ejemplar) o al
  >   abrir su ficha; el favorito no se borra solo.
  (La viñeta de la línea 25-28 mantiene su significado para los favoritos de un solo
  ejemplar.)

### 14.7 Para el architect (sin decidir)
Se queda: la comprobación por tarjeta, `CheckFinished`, `Checking`/`Available` y demás
estados, el evento de refrescar y sus iconos, para las tarjetas de un solo bloque. Cambia o
es nuevo: (1) decidir la clase de la tarjeta (bloques distintos tras agrupar) y presentar solo
el primer bloque y el recuento M de los demás; (2) el estado de comprobación de una tarjeta
debe descartarse o ignorarse cuando cambia de clase (y una comprobación en curso); (3) reordenar
(ui-models.md 5c.8): zonas ignoradas y atenuadas según la clase; (4) el orden guardado de los
ejemplares define qué signatura se ve: no está verificado que sea estable. Ver open-questions.md.

---

## 15. Registro: propuesta «para todas las tarjetas» (descartada por el usuario, 2026-12-10)

Esta es la versión anterior de la sección 14, que aplicaba una sola signatura y quitaba la
comprobación en **todas** las tarjetas. El usuario respondió "1. Sólo las de varios
ejemplares", así que ya no es una propuesta. Se conserva como registro; los apartados «14.x»
de abajo conservan su numeración original y **no** se refieren a la sección 14 vigente.

Origen: respuesta del usuario a la sección 13, palabras literales: "Quiero que sólo aparezca
una signatura. Además no tiene sentido el botón de comprobar disponibilidad, ya que no lo
comprueba individualmente para cada signatura. Que ponga algo como "Ir al detalle para
comprobar disponibilidad", o lo que proponga el designer y tú."

### 14.1 Cómo interpreto la petición (y qué queda ambiguo)
- (a) La tarjeta muestra **una** signatura con su sala, nunca varias.
- (b) Se quita el icono de actualizar y, en su lugar, un texto lleva a la ficha para comprobar.
- **Ambiguo, no decidido por el designer:** (1) si esto vale para **todas** las tarjetas o solo
  para las de varios ejemplares (decisión 1 de 14.7); (2) cuál es "la" signatura (14.3);
  (3) si se indica que hay más ejemplares (14.3); (4) qué pasa con el último resultado de
  disponibilidad, que el usuario no menciona (14.5). La propuesta supone, mientras no
  responda, la lectura más amplia (todas las tarjetas), marcada como recomendación.

### 14.2 La tarjeta (propuesta)
De arriba abajo, relleno de 16 dp, sin cambios en cabecera ni en el corazón:
1. **Cabecera:** título (titleMedium, máximo 2 líneas con elipsis) y corazón de quitar (48 dp).
2. **Un ejemplar:** "Signatura: **N RUSH qui**" (14 sp onSurfaceVariant + 18 sp peso medio, sin
   partir) y "Sala: Sala préstamo" (14 sp), como en B3.
3. **Línea de resto** (solo si hay más ejemplares; 14.3): "y 37 ejemplares más", 14 sp,
   onSurfaceVariant, línea de 20 dp, 2 dp bajo la sala. Sin icono ni área táctil.
4. **Pie:** "Ver disponibilidad en la ficha" + flecha (chevron) de 20 dp, 14 sp peso medio, en
   `onSurfaceVariant`, 4 dp sobre el relleno inferior, una línea de 20 dp.

**Toda la tarjeta (salvo el corazón) abre la ficha**, como hoy. El pie **no es un botón**: no
tiene área táctil propia, no recibe foco aparte y no cambia de color al pulsar distinto del
resto de la tarjeta. Solo dice adónde lleva y qué se encuentra allí. La pulsación larga sigue
entrando en el modo "Mover" y solo se excluye sobre el corazón.

**Texto del pie.** Recomendado: **"Ver disponibilidad en la ficha"** (30 caracteres; cabe en
una línea a 360 dp). El texto del usuario, "Ir al detalle para comprobar disponibilidad" (44),
pasa casi seguro a dos líneas a 360 dp (estimación, no medido) y usa "detalle", palabra que
la app no usa en sus textos (usa "ficha": "el corazón de su ficha"). Si el usuario prefiere
su texto o "Comprobar disponibilidad en la ficha", se cambia sin más efecto. Estilo:
secundario y discreto (mockup B2); alternativa en color primary (B3), no recomendada: llena
la lista de líneas azules, compite con el corazón y parece un botón aparte.

**Alturas** (cálculo a mano, 360 dp, fuente normal, título de una línea): un ejemplar, unos
140 dp (antes 154 dp con el icono de actualizar de 48 dp); con línea de resto, unos 166 dp
(Mortadelo: antes más de 2.000 dp). El máximo ya no depende del número de ejemplares.

### 14.3 Qué signatura se muestra y qué se dice del resto

**Qué signatura.** Opciones:
| | Criterio | Pros | Contras |
|---|----------|------|---------|
| **A (recomendada)** | La **primera en el orden guardado** (el del OPAC y el de la ficha) | Único criterio sin inventar datos ni interpretar el formato; coincide con lo que verá arriba en la ficha; estable mientras la ficha no actualice lo guardado | Es arbitraria para la persona: en Mortadelo sale "mor 29 [amarelo]", no la más baja; no hay garantía de que el OPAC devuelva siempre el mismo orden (dato no verificado) |
| B | La de menor número de volumen | Predecible para colecciones | Exige leer el número al final de la signatura: formato no verificado y distinto entre obras ("[amarelo]", sin número…). Inventaría una regla frágil. No se recomienda |
| C | La primera del orden guardado **solo si todas coinciden**; si no, ninguna | Nunca enseña una signatura que no sirve para todos | Es la opción B de la sección 13: la tarjeta deja de servir para localizar el libro sin conexión |

**Qué se dice del resto: recomiendo indicar siempre que hay más.** La signatura sirve para
localizar el libro en la estantería. En una colección, una sola signatura sin más contexto
induce a error: parece que el libro es ese volumen. Una línea "y 37 ejemplares más" lo evita
a un coste de unos 22 dp. Alternativas: (i) **nada** (la tarjeta más limpia; riesgo de error en
colecciones y en obras con signaturas distintas por edición), (ii) **"+37"** más corto pero
menos claro para un lector de pantalla y para quien no lo entiende de un vistazo.

**Regla de la línea de resto (propuesta):** M = ejemplares guardados menos 1; si M ≥ 1, se
muestra "y {M} ejemplares más" ("y 1 ejemplar más" con M = 1). No se agrupan ya los
ejemplares idénticos ("· 3 ejemplares" de la sección 3 queda sin uso): con una sola signatura
visible, una sola regla es más simple y no distingue entre "otro ejemplar igual" y "otro
ejemplar distinto". Coste: con dos ejemplares iguales, "y 1 ejemplar más" dice menos que "· 2
ejemplares"; no se pierde ningún dato (están en la ficha). Si el usuario prefiere conservar el
agrupado, se puede: "Sala: X · 3 ejemplares" y "y {M} más" solo para los distintos (más
reglas, mismo resultado visual en la mayoría de casos).

**Ausentes:** "Signatura no indicada" y "Sala no indicada" en cursiva, como en B3; si falta la
signatura del primero, se muestra eso aunque otros ejemplares la tengan (no se busca "el
primero con signatura": sería otra regla, aquí no se asume). **Sin ejemplares:** igual que hoy,
sin línea de resto.

### 14.4 Estados de la tarjeta
Sin comprobación por tarjeta, la tarjeta tiene **un solo aspecto**: no hay "sin comprobar",
"Comprobando…", "Disponible", "No disponible", errores ni "Ya no está". Solo cambia el
contenido guardado (con o sin línea de resto, sin ejemplares, datos ausentes).
- **Sin conexión:** la tarjeta se ve igual (lo guardado). El fallo aparece al abrir la ficha,
  que ya tiene su error de red con "Reintentar" (ficha.md).
- **Pantalla:** estados 2 (cargando), 3 (vacío) y 5 sin cambios; el estado 1 pierde "cada una en
  su estado de comprobación" y el 4 ("sin conexión: solo falla la acción de cada tarjeta")
  desaparece: ya no hay acción que falle.

### 14.5 Qué pasa con la disponibilidad
- **Dónde se comprueba:** solo en la ficha, que ya la carga al abrir y muestra "N de M
  ejemplares disponibles" y el estado de cada ejemplar. Es una petición por apertura de ficha
  (la persona la pide al tocar); no hay peticiones desde la lista.
- **¿Se muestra el último resultado conocido en la tarjeta?** **Recomiendo que no.** Al
  volver de la ficha la tarjeta mostraría "Disponible" o "No disponible" de un momento
  anterior, sin decir de cuándo (el usuario descartó la fecha, ADR-033) y sin saber a cuál de
  las signaturas se refiere. Es el mismo problema que el usuario señala: un estado por libro
  junto a una sola signatura. También exigiría que la ficha escriba su resultado en el estado
  de Favoritos (acoplamiento nuevo entre pantallas). Si el usuario lo quiere, es una propuesta
  nueva, no esta.
- **"Ya no está en el catálogo":** deja de poder mostrarse en la tarjeta, porque nadie lo
  detecta. Se descubre al abrir la ficha, que ya tiene ese estado (ficha.md, estado 9, con
  "Quitar de favoritos"). El favorito sigue sin borrarse solo. Variante no recomendada (mockup
  C2): que la ficha anote el hecho en lo guardado y la tarjeta lo muestre; exige un dato y un
  estado nuevos para un caso raro.
- **Error de red al comprobar:** deja de existir en la tarjeta; lo cubre el error de la ficha.

### 14.6 Reordenar (sección 12) con la nueva tarjeta
- (Redactado para el arrastre, retirado el 2026-12-24; ver sección 12.) En el modo "Mover" la
  tarjeta de varios bloques se mueve entera (unos 140 a 166 dp), sin corazón mientras dura el
  modo, y la flecha del pie no es un botón. Las comprobaciones en curso solo existen en las de
  un solo bloque.

### 14.7 Decisiones que necesita el usuario (máximo 3)
1. **¿Vale para todas las tarjetas o solo para las de varios ejemplares?** Recomendación:
   **todas.** A favor: una sola tarjeta y una sola interacción en toda la lista (la lista
   mezcla casos; tener dos pies distintos según el número de ejemplares confunde); lo que
   dijo el usuario ("no lo comprueba para cada signatura") se aplica a cualquier tarjeta si
   se muestra una sola signatura; y es lo que simplifica el flujo de verdad (si se conserva
   para un ejemplar, la comprobación por tarjeta sigue existiendo entera). En contra: **se
   pierde una función útil en el caso simple**: con un ejemplar, la comprobación desde la lista
   sí es exacta y ahorra abrir la ficha y esperar. Alternativa (híbrida): con **un solo**
   ejemplar, tarjeta B3 actual con icono de actualizar; con más, la de la 14. Coste: dos
   tipos de pie, y ausencia de estado en unas tarjetas que en otras sí lo tienen.
2. **Qué signatura y si se indica el resto.** Recomendación: la **primera en el orden
   guardado** más la línea "y {M} ejemplares más" (14.3). Alternativas: sin línea; o el
   agrupado de idénticos que ya existía.
3. **Qué hacer con el último resultado de disponibilidad.** Recomendación: **no mostrarlo**
   (14.5); la disponibilidad se mira solo en la ficha. Alternativa: que la ficha deje su
   último resultado en la tarjeta hasta cerrar la app.
Los demás matices (texto exacto del pie, estilo secundario, "Ya no está" solo en la ficha) los
decide el designer como Minor y se ajustan en la revisión si el usuario lo pide.

### 14.8 Qué quedaría obsoleto si se aprueba (con decisión del usuario implícita)
Todo esto lo aprobó el usuario antes, así que cambiarlo exige su aprobación explícita.
- **favoritos.md:** el encabezado y la decisión 3 del usuario ("Un icono de actualizar...");
  "Propósito" y "Qué dice la spec" (comprobar a petición); sección 1 (conservar los
  resultados de comprobación al cambiar de pestaña); sección 3: tarjeta (línea de
  disponibilidad), "Ejemplares: varias signaturas o ninguna" (varios bloques y agrupado),
  "Estados de la comprobación" y "Acción Comprobar disponibilidad" enteros, estados de la
  pantalla 1 y 4; sección 4 (mitigación del corazón lejos del icono de actualizar); sección 5
  (casi todos los textos de comprobación y el de ejemplares iguales); sección 6 (icono de
  actualizar, "mientras comprueba", "al terminar", contrastes del verde y del error en
  la tarjeta); sección 7 (icono de actualizar, tocar la tarjeta y resultados conservados);
  sección 8 (fecha y "comprobar todos", sin objeto); sección 10 (cambios ya aplicados en
  otros documentos); sección 11 (alturas y línea de estado); sección 12.3 (comprobaciones en
  curso, icono de actualizar) y 12.2 ("sus iconos se atenúan": solo el corazón); sección 13
  (descartada entera).
- **experience.md** (aprobado): "Sensación de uso", Favoritos, y la navegación ("conserva el
  estado de cada una, incluidos los resultados de comprobación"): la disponibilidad "empieza
  sin comprobar... libro a libro" deja de existir en la lista. El principio 7 (el estado
  "no comprobado" como neutro) pierde ese caso.
- **visual-criteria.md** (aprobado): sección 1 ("Sin comprobar", "Comprobando", "Error al
  comprobar" de Favoritos; "Ya no está" queda solo en la ficha); sección 5 (icono de actualizar
  y su indicador circular; nuevo: pie con flecha); sección 7 (orden de foco: cuerpo, corazón;
  anuncios de las comprobaciones). Sin colores nuevos.
- **ficha.md** (aprobado): **sin cambios obligatorios.** La ficha pasa a ser el único lugar para
  comprobar la disponibilidad y para descubrir "Ya no está en el catálogo" (estado 9, ya
  diseñado), así que se vuelve más importante que no falle; no se toca su diseño.
- **Spec** (propiedad del usuario, docs/product/spec.md): los bullets de las líneas 23-28
  cambian: (1) "para cada ejemplar... la signatura y la sala" pasa a una signatura (la
  primera) y, si se aprueba, un recuento del resto; (2) se elimina "empieza en 'no
  comprobado' y tiene una acción 'Comprobar disponibilidad'... El resultado se mantiene hasta
  cerrar la app"; (3) "Si un libro ya no está en el catálogo, se indica" pasa a
  indicarse en la ficha, no en la lista (el designer no la edita).

### 14.9 Consecuencias para el flujo (para que el architect las valore; no se decide aquí)
Posible código y diseño técnico que quedaría sobrante o cambiaría, sin asumir que está así
(los nombres salen de las propias notas de la arquitectura y de esta sección 12; el designer
no ha leído el código):
- Comprobación de disponibilidad **por tarjeta** y su caso de uso, con la petición de red
  asociada, el estado "Comprobando" y `CheckFinished`; los estados `Checking` y `Available`
  (y el equivalente de "No disponible", "error de red", "error del servicio" y "ya no está")
  del modelo de la tarjeta.
- El **refresco de signaturas guardadas al comprobar** (ADR-033 lo prevé al cargar la ficha;
  habría que ver si también se hace al comprobar desde la tarjeta).
- El **evento de la pantalla** para refrescar una tarjeta (`FavoritesUIEvent`) y los
  resultados conservados al cambiar de pestaña, al rotar y al abrir una ficha (ADR-033, 3a).
- Los **iconos** de actualizar, su indicador de progreso y los de resultado en la tarjeta.
- **Reordenar** (ui-models.md, 5c.8): "ignorar el icono de actualizar" y la reconciliación
  con una comprobación en curso; el resultado "viaja con su tarjeta" deja de existir.
- **Nuevo:** presentar solo el primer ejemplar y el recuento del resto (M); y retirar el
  agrupado de ejemplares idénticos si se aprueba la regla de 14.3. El recorte es de
  presentación; lo guardado (todos los ejemplares) no cambia.
- **Preguntas para el architect** (ver open-questions.md): si la ficha puede dejar el
  resultado en la tarjeta (solo si el usuario lo pide); si hay que anotar "ya no está" (solo
  variante C2); si el orden de ejemplares guardado es estable.
