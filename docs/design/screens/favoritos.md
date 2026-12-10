# Pantalla: Favoritos (y navegación Búsqueda / Favoritos)

Estado: **Approved (2026-12-09)**; reordenar (sección 12) **Approved (2026-12-10)** con las
palabras del usuario: "Apruebo el diseño de reordenar, pásaselo al designer". La tarjeta es la **B3** (sin autor ni año; signatura y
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

## Propósito
Tener a mano los libros que la persona ha guardado: ver de un vistazo dónde están en la
Biblioteca González Garcés (signatura y sala), también sin conexión, y comprobar a petición
si hay un ejemplar disponible, libro a libro.

## Qué dice la spec (resumen verificado)
- Se puede reordenar la lista con una pulsación larga y arrastrando; el orden se guarda y
  los nuevos entran arriba (añadido a la spec el 2026-12-10).
- Se marca y desmarca solo desde la ficha; se quita también desde Favoritos. **En la lista
  de resultados no hay icono** (la parte de la entrada 45 que pedía icono en la lista está
  obsoleta).
- Cada favorito: título y signatura y sala de cada ejemplar de la González Garcés (varios
  o ninguno). Autor y año se quitaron de la tarjeta el 2026-12-09 por decisión del usuario,
  que actualiza la spec (la spec original los incluía).
- La disponibilidad no se comprueba al abrir la pestaña: empieza en "no comprobado" y la
  acción "Comprobar disponibilidad" consulta solo ese libro. El resultado se mantiene hasta
  cerrar la app. Si el libro ya no está, se indica y no se borra solo.
- Los datos guardados se ven sin conexión.

---

## 1. Navegación Búsqueda / Favoritos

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
- El **teclado** de Búsqueda solo se muestra al abrir la app en el estado inicial, **no** al
  volver a la pestaña (evita que el teclado salte al cambiar de pestaña).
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
| Cargando la ficha, y errores de la ficha | **El icono no aparece** (no hay datos que guardar; ADR-033: solo se añade desde una ficha cargada) | - |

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

## 3. Pantalla Favoritos

### Contenido (de arriba abajo)
1. **Barra superior pequeña** con el título "Favoritos" (la pestaña de búsqueda no tiene
   barra superior porque su primer elemento es la barra de búsqueda).
2. **Recuento** (si hay favoritos): "3 favoritos" / "1 favorito", texto pequeño en color
   secundario, como el total de resultados.
3. **Lista de tarjetas** (tarjeta tonal de 16 dp, separación de 8 dp, relleno de 16 dp).
4. **Barra de navegación inferior.**

### Orden de la lista
Los favoritos nuevos entran **arriba**. La persona puede reordenarlos con una pulsación
larga y arrastrando (sección 12); el orden manual se guarda y se mantiene al cerrar la app.
Sin selector de orden ni botón de restablecer en la v1.

Registro de descartadas: más antiguo primero (el reciente queda abajo, fuera de vista con
muchos favoritos) y alfabético por título (exige ordenar con acentos y mayúsculas, y el
libro recién añadido "desaparece" entre los demás).

### Tarjeta de favorito
Versión B3 (Approved, 2026-12-09). **Sin autor ni año**: se ven en la ficha. Altura
aproximada con un ejemplar y título de una línea: unos 154 dp (cálculo a mano).

De arriba abajo, relleno de 16 dp:
1. **Fila de cabecera:** título (titleMedium, máximo 2 líneas con elipsis) y, a la derecha,
   el botón corazón relleno (primary) para **quitar de favoritos** (48 dp).
2. **Ejemplares guardados** (de la González Garcés; ver abajo).
3. **Línea de disponibilidad:** a la izquierda el estado (icono + texto) y, a la derecha,
   un **icono de actualizar** de 48 dp (sin texto) que comprueba la disponibilidad de ese
   libro. Sin botón de texto.

Tocar la tarjeta (fuera de los dos botones) **abre la ficha**; la ficha actualiza las
signaturas guardadas al cargar (ADR-033). El resultado de "Comprobar disponibilidad" de la
tarjeta no cambia por abrir la ficha (solo lo cambia su propia acción).

La **pulsación larga** sobre el cuerpo de la tarjeta (no sobre el corazón ni sobre el icono
de actualizar) inicia el reordenado (sección 12).

#### Ejemplares: varias signaturas o ninguna
- Un bloque por ejemplar distinto, en el orden guardado, con **dos líneas**:
  - "Signatura: **N RUSH qui**": "Signatura:" en 14 sp onSurfaceVariant y la signatura en
    18 sp, peso medio, sin partir (espacios no separables); línea de 24 dp.
  - "Sala: Sala préstamo": "Sala:" en 14 sp onSurfaceVariant y el valor en 14 sp onSurface;
    línea de 20 dp. Sin paréntesis.
  - 2 dp entre las dos líneas y 8 dp entre ejemplares distintos, sin divisores. Los valores
    no se alinean entre filas (una columna fija de etiquetas no aguanta fuentes grandes).
- **Ejemplares idénticos** (misma signatura y misma sala) se agrupan en un solo bloque con
  "· 3 ejemplares" al final de la línea de la sala: "Sala: Sala préstamo · 3 ejemplares".
  Ejemplares distintos se muestran por separado, sin límite. Con un solo ejemplar no se
  muestra recuento.
- **Signatura o sala ausentes:** "Signatura no indicada" / "Sala no indicada" en cursiva y
  onSurfaceVariant, cada una en su línea y sin dos puntos.
- **Sin ejemplares** (lista guardada vacía): "Sin ejemplares en la Biblioteca González
  Garcés" con icono de bloqueo y tono neutro (mismo texto que la ficha). No es un error.
- El texto de la tarjeta se muestra siempre desde lo guardado, sin conexión también.

#### Estados de la comprobación de disponibilidad
Cada tarjeta tiene su propio estado; varias pueden comprobarse a la vez; mientras una se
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
| 1 | Ideal | Recuento y tarjetas, cada una en su estado de comprobación. |
| 2 | Cargando | Esqueleto: 3 tarjetas fantasma con la forma de un favorito, con brillo suave (mismo estilo que búsqueda y ficha); anuncio "Cargando favoritos…". Lo guardado está en el dispositivo, así que dura un instante; el architect puede omitirlo si la primera carga es inmediata. |
| 3 | Vacío | Icono de corazón de contorno, "Sin favoritos" y "Los libros se añaden con el corazón de su ficha." Sin botón (decisión del usuario); la pestaña Búsqueda está en la barra inferior. |
| 4 | Sin conexión | **No es un estado de la pantalla**: lo guardado se ve. Solo falla la acción de cada tarjeta (estado 5 de la tabla de comprobación). Sin banner. |
| 5 | Error al leer los datos guardados | No se diseña: los fallos de la base de datos no son errores de negocio (contracts.md, sección 3b). |

---

## 4. Quitar un favorito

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

## 5. Textos (castellano, impersonal)

| Elemento | Texto |
|----------|-------|
| Pestaña 1 | Búsqueda |
| Pestaña 2 | Favoritos |
| Título de la barra superior | Favoritos |
| Recuento | 3 favoritos / 1 favorito |
| Línea de signatura | Signatura: {signatura} |
| Línea de sala | Sala: {sala} |
| Ejemplares iguales (al final de la línea de sala) | · 3 ejemplares |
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

## 6. Accesibilidad (decisiones propias, Minor)
- **Tarjeta:** el cuerpo se lee como una unidad: "Quichotte. Signatura N RUSH qui. Sala
  Sala préstamo. Disponibilidad sin comprobar." (sin los dos puntos; autor y año no están en
  la tarjeta y no se leen). Acción: "Abrir ficha". Con varios ejemplares: "Ejemplar 1: …; ejemplar 2: …"; agrupados: "3 ejemplares,
  signatura …, sala …".
- **Icono de actualizar (sin texto, Minor):** área táctil de 48 × 48 dp; descripción de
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
- Los dos iconos de la tarjeta (actualizar y corazón) son elementos propios con foco, orden:
  cuerpo, actualizar, quitar. El corazón dice "Quitar de favoritos, Quichotte".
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

## 7. Interacciones (resumen)
- **Cambiar de pestaña:** barra inferior; conserva el estado de cada pestaña.
- **Tocar la tarjeta:** abre la ficha; atrás vuelve a Favoritos con la lista y los
  resultados de comprobación conservados.
- **Icono de actualizar** (comprobar, volver a comprobar, reintentar): una petición solo de
  ese libro por pulsación; ninguna automática (ADR-001, ADR-007). Al pulsarlo se
  convierte en indicador de carga y luego aparece el resultado.
- **Pulsación larga y arrastrar:** reordena el favorito; se guarda al soltar; sin deshacer
  (sección 12).
- **Corazón de la tarjeta:** quita el favorito al instante, sin confirmación ni deshacer.
- **"Quitar de favoritos" (libro que ya no está):** igual que el corazón.
- **Rotar:** conserva lista, posición y resultados de comprobación.

## 8. Qué se ha dejado fuera
- Icono de favorito en la lista de resultados (la spec lo excluye).
- Fecha de la última comprobación (decisión del usuario, ADR-033).
- Comprobar todos los favoritos a la vez; gesto de recargar.
- Buscar o filtrar dentro de favoritos; compartir. (Reordenar entró el 2026-12-10, sección 12.)

## 9. Preguntas para el architect
Ver [../../open-questions.md](../../open-questions.md), entrada del designer del 2026-12-09
sobre Favoritos.

## 10. Cambios en los diseños aprobados (aplicados el 2026-12-09)

Aprobados por el usuario junto con esta pantalla ("Confirmo la recomendada, apruebo el
diseño") y aplicados en cada documento, que sigue Approved.

| Documento (Approved) | Cambio |
|----------------------|--------|
| experience.md, "Navegación" | "Estructura de dos niveles... Sin barra de navegación inferior (solo hay un área en la v1)" pasa a: dos pestañas de primer nivel (Búsqueda, Favoritos) con barra inferior, y la ficha como segundo nivel sin barra. Atrás desde Favoritos vuelve a Búsqueda. Cambiar de pestaña conserva el estado. |
| experience.md, "Sensación de uso" | El teclado se muestra al abrir la app en el estado inicial, **no** al volver a la pestaña Búsqueda. |
| experience.md, principio 7 | Sin cambios; se aplica a Favoritos. Se añade al tono el estado "no comprobado" como estado neutro, no como error. |
| visual-criteria.md, secciones 1 y 5 | Nuevos componentes: barra de navegación inferior (secondaryContainer para el indicador, surfaceContainer para el contenedor), botón de icono de actualizar (también con el color error en el reintento) e indicador circular en su hueco, corazón relleno en primary. Disponibilidad: se añade "No comprobado" (icono de interrogación, onSurfaceVariant) y "Comprobando…". Sin colores nuevos. |
| visual-criteria.md, sección 7 | Orden de foco y anuncios de las pestañas y de la tarjeta de favorito. |
| screens/busqueda-y-resultados.md | La pantalla se ve con la barra inferior. Estado inicial: el teclado solo al abrir la app. La pantalla pasa a ser una pestaña (propósito sin cambios). Sin icono de favorito en las tarjetas. Textos y estados sin cambios. |
| screens/ficha.md, "Contenido" | Barra superior: flecha de atrás y, a la derecha, el corazón (solo con la ficha cargada). |
| screens/ficha.md, "Estados" | Nuevo estado 9: "Ya no está en el catálogo" (`NotFound`). Estados 2 (cargando) y 5-6 (errores): sin corazón. |
| screens/ficha.md, "Interacciones" | Se quita "No hay acciones de reserva, favoritos ni compartir": favoritos pasa a ser un icono de la ficha; reserva y compartir siguen fuera. Nueva interacción: marcar y desmarcar. |
| screens/ficha.md, "Textos" y "Accesibilidad" | Textos nuevos del corazón y del estado 9; anuncio del estado del corazón. |
| mockups/busqueda-y-resultados.html y ficha.html | El de búsqueda se mostraría con la barra inferior; el de ficha, con el corazón. En esta propuesta se ilustran en favoritos.html sin tocar los aprobados. |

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

## 12. Reordenar favoritos arrastrando

Estado: **Approved (2026-12-10)**. Palabras del usuario: "Apruebo el diseño de reordenar,
pásaselo al designer". La aprobación incluye los cambios de 12.7, ya aplicados el mismo día
en este documento, en experience.md y en visual-criteria.md. Origen: petición del usuario, palabras
literales: "Quiero otra funcionalidad sobre los favoritos, que se puedan reordenar. Quiero
decir, que pueda hacer long click sobre un elemento y deslizarlo arriba o abajo." Indicación
posterior del usuario: "No tengas en cuenta Talkback", así que esta propuesta **no diseña
nada para TalkBack** (ni alternativa de acciones ni anuncios hablados). Mockup:
[favoritos-reordenar.html](../mockups/favoritos-reordenar.html).

Decisiones del usuario sobre el diseño (2026-12-10, palabras literales): "Quiero que
si reordeno algo, ese reordenado se mantenga aunque cierre la app" y "A y sin deshacer,
prepara tú la viñeta del spec". La sesión principal ya actualizó `docs/product/spec.md` con
la viñeta. El usuario aprobó después el diseño completo de la sección 12.

### 12.1 Gesto: cómo se activa (decidido)
**Pulsación larga sobre el cuerpo de la tarjeta y arrastrar** (opción A del usuario). Sin
asa de arrastre, sin modo "Reordenar" y sin ninguna pista en pantalla; la tarjeta B3 no
cambia. Consecuencia asumida: el gesto no se descubre solo.

### 12.2 Comportamiento del arrastre
- **Levantar:** al mantener pulsado (el tiempo de pulsación larga del sistema) sobre el
  cuerpo de la tarjeta, esta se levanta con respuesta háptica. Si el dedo se mueve antes de
  que se cumpla ese tiempo, es un desplazamiento normal de la lista, no un arrastre.
- **Qué se levanta:** la tarjeta pasa a un fondo un escalón más claro (surfaceContainerHigh,
  coherente con "superficies tonales en lugar de sombras"), escala 103 % y una sombra suave;
  sus iconos se atenúan y no responden al toque mientras se arrastra.
- **Arrastrar:** la tarjeta sigue al dedo **solo en vertical**. Las demás se apartan con un
  movimiento corto (unos 150-200 ms) y se deja un **hueco con borde discontinuo** (outline,
  16 dp de esquina) del alto de la tarjeta arrastrada, que marca el destino. La tarjeta
  cambia de sitio cuando su centro pasa por el de la vecina.
- **Autodesplazamiento:** si el borde de la tarjeta entra en una franja de unos 72 dp en la
  parte superior o inferior de la lista, esta se desplaza, más rápido cuanto más cerca del
  borde. Se detiene al salir de la franja o al soltar. La franja inferior termina sobre la
  barra de navegación, nunca debajo.
- **Soltar:** la tarjeta baja a su hueco (unos 150 ms), pierde la elevación y hay un toque
  háptico breve. El orden se guarda en ese momento. Sin snackbar ni confirmación.
- **Cancelar (decidido):** soltar en el hueco original deja el orden como estaba. Si el
  sistema interrumpe el gesto (llamada, etc.), la tarjeta vuelve a su posición anterior y
  no se guarda ningún cambio.
- **Sin deshacer (decidido):** no hay snackbar ni "Deshacer" tras reordenar.
- **Movimiento reducido:** con "reducir animaciones", las tarjetas saltan a su sitio sin
  desplazamiento animado y sin escala; el háptico y el hueco se mantienen.

### 12.3 Convivencia con la tarjeta actual
- **Tocar** (pulsación corta) sigue abriendo la ficha; el icono de actualizar y el corazón
  conservan su toque. La pulsación larga solo se reconoce fuera de esos dos iconos de 48 dp.
- **Tarjeta con varios ejemplares:** es una sola tarjeta de más alto; el hueco usa su alto
  real y se mueve entera.
- **Comprobaciones en curso:** se puede arrastrar una tarjeta que está "Comprobando…" y se
  pueden arrastrar otras mientras alguna comprueba. El resultado de cada comprobación
  (disponible, no disponible, error) viaja con su tarjeta; si llega durante el arrastre, la
  línea de estado cambia en su sitio (la tarjeta puede variar de alto; es poco frecuente y
  se acepta).
- **Quitar durante un arrastre:** no es posible (el corazón no responde mientras se arrastra).
- **Cambiar de pestaña** no es posible durante un arrastre (el dedo está ocupado).

### 12.4 Orden y persistencia (decidido)
Palabras del usuario: "Quiero que si reordeno algo, ese reordenado se mantenga aunque
cierre la app". Por tanto:
- El orden manual **se guarda** y se mantiene al cerrar y abrir la app.
- Un favorito nuevo entra **arriba** (como hoy) y el resto conserva su orden.
- **Sin botón "Restablecer orden"** en la v1.
- Un favorito que se quita y se vuelve a añadir entra arriba.
- Cambia el esquema de datos y el contrato: lo decide el architect (open-questions.md).
- Al reordenar no se hace ninguna petición de red.

### 12.5 Estados límite
- **Un solo favorito:** la pulsación larga no hace nada (sin elevación ni háptico).
- **Cargando (esqueleto) y vacío:** sin arrastre.
- **Fuente al 200 %:** caben una o dos tarjetas por pantalla, así que el arrastre largo
  depende del autodesplazamiento; el comportamiento es el mismo y nada se corta (el título
  sigue limitado a 2 líneas con elipsis).
- **Modo oscuro:** la sombra se ve poco; el escalón de color de la tarjeta levantada
  (surfaceContainerHigh oscuro #272A30) y el borde discontinuo del hueco (outline #8C9199) la
  distinguen. Sin colores nuevos.
- **Contraste** (estimación a mano, sin herramienta): el borde discontinuo con outline sobre
  surface, 4,49:1 claro y 5,83:1 oscuro (calculado en visual-criteria.md).

### 12.6 Textos
No hay textos nuevos visibles: el gesto no tiene etiquetas ni pistas. (Ninguna descripción
hablada: fuera de esta propuesta por indicación del usuario.)

### 12.7 Cambios en los diseños aprobados (aplicados el 2026-12-10)
- **Spec:** ya actualizada por la sesión principal (no la toca el designer).
- **favoritos.md, sección 3, "Orden de la lista":** sustituir el párrafo actual
  ("**Recomendación: el último añadido, primero** (lo que el contrato ya prevé, ADR-035).
  Alternativas: ... Sin selector de orden en la v1.") por: "Los favoritos nuevos entran
  **arriba**. La persona puede reordenarlos con una pulsación larga y arrastrando (sección
  12); el orden manual se guarda y se mantiene al cerrar la app. Sin selector de orden ni
  botón de restablecer en la v1." Dejar las alternativas de orden (más antiguo primero,
  alfabético) en un registro de descartadas.
- **favoritos.md, sección 3, "Tarjeta de favorito":** añadir una frase: "La pulsación larga
  sobre el cuerpo de la tarjeta (no sobre el corazón ni el icono de actualizar) inicia el
  reordenado (sección 12)." Y en "Qué dice la spec": añadir el reordenado.
- **favoritos.md, sección 7 (Interacciones):** añadir "**Pulsación larga y arrastrar:**
  reordena el favorito; se guarda al soltar; sin deshacer."
- **favoritos.md, sección 8 (Qué se ha dejado fuera):** quitar "Reordenar" de "Reordenar,
  buscar o filtrar dentro de favoritos; compartir" (quedaría "Buscar o filtrar ...").
- **favoritos.md, encabezado:** la sección 12 pasa de Draft a Approved, con las palabras del
  usuario y la fecha.
- **experience.md, "Sensación de uso":** añadir: "Favoritos: una pulsación larga sobre una
  tarjeta la levanta (con un toque háptico) y se puede arrastrar arriba o abajo para
  reordenar; el orden se guarda al soltar y se conserva al cerrar la app. Sin asas, sin modo
  de edición y sin deshacer."
- **visual-criteria.md, sección 5 (componentes):** añadir "Tarjeta levantada al reordenar
  (Favoritos): fondo surfaceContainerHigh, escala 103 %, sombra suave; las demás se apartan y
  queda un hueco con borde discontinuo outline de 16 dp de esquina." **Sección 6
  (movimiento):** añadir "Reordenar: las tarjetas se apartan y se asientan en unos 150-200
  ms; con 'reducir animaciones' saltan sin desplazamiento ni escala. Háptico al levantar y
  al soltar."
- **busqueda-y-resultados.md y ficha.md:** sin cambios. Ningún cambio de colores.

### 12.8 Registro de alternativas descartadas
- Activación: asa de arrastre siempre visible (B) y modo "Reordenar" con botón en la barra
  superior (C). Descartadas por el usuario ("A").
- Persistencia: orden solo de la sesión (B) y orden guardado con "Restablecer orden" (C).
  Descartadas por el usuario (orden guardado, sin restablecer).
- Deshacer: snackbar "Deshacer" tras reordenar. Descartado por el usuario ("sin deshacer").
- TalkBack y alternativa de teclado o switch: no se diseñan (indicación del usuario: "No
  tengas en cuenta Talkback").
