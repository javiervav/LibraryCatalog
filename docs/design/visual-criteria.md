# Criterios visuales

Estado: Approved (2026-12-09). Tarjeta levantada y movimiento al reordenar favoritos
(secciones 5 y 6) añadidos el 2026-12-10 y **sustituidos el 2026-12-24 por el modo "Mover"**
(secciones 5 y 6); palabras del usuario: "Apruebo M1 con las otras dos recomendaciones"
(antes: "Apruebo el diseño de reordenar, pásaselo al designer"). Ampliado el 2026-12-09 con los componentes y estados de
Favoritos (secciones 1, 5 y 7); palabras del usuario: "Confirmo la recomendada, apruebo el
diseño". Botón de buscar (sección 5): se mantiene el original
(primary / onPrimary), aprobado con las palabras del usuario: "Perdón, me equivoqué de
opción, déjalo de la forma original. El problema que había es que la lupa en mi
dispositivo se veia negra, no blanca". Antes, el mismo día: "Confirmo los tres documentos
de diseño", sobre el mismo desvanecimiento al volver de la sección 6. Aprobada originalmente
el 2026-12-07. La subsección "Roles restantes de Material 3 (ampliación
2026-12-08)" de la sección 1 fue aprobada por el usuario el 2026-12-08. Revisadas la sección 6 (movimiento) y la 8
(docs/open-questions.md, entradas 17, 21 y 23-24) y aprobadas de nuevo por el usuario el
2026-12-07. Paleta azul profundo y fondo blanco. El contraste de los colores
no está verificado con herramienta: se comprobará al implementar. El HTML de los mockups
es una aproximación web, no una especificación nativa de Material 3.

Pills de temática en la ficha (secciones 1, 5 y 7) añadidas el 2026-12-30; palabras del usuario,
transmitidas por la sesión principal: "En cuanto a las temáticas, acepto las recomendadas: E2 y C".

Selector "Cómics / Infantil", casillas infantiles y filtro de las listas de temática (secciones 1,
5 y 7) añadidos el 2027-01-01; palabras del usuario, transmitidas por la sesión principal:
"Apruebo todo, incluido el filtro de los cómics".

## 1. Color

**Decidido por el usuario (2026-12-06):** paleta fija, sin color dinámico (Material You)
en la v1; podría reconsiderarse más adelante. Pidió una apariencia moderna.

**Elegido por el usuario (2026-12-07), entre cuatro opciones del mockup
`opciones-de-color.html`:** paleta **azul profundo con fondo blanco** en el tema claro.
Un único acento azul sobre neutros, con tema claro y oscuro según el sistema. Los valores
concretos de la tabla los propuso el designer. Descartadas: azul verdoso (la propuesta
inicial), verde bosque y terracota cálido.

### Roles (Material 3), valores provisionales

| Rol | Claro | Oscuro |
|-----|-------|--------|
| primary | #0061A4 | #9FCAFF |
| onPrimary | #FFFFFF | #003258 |
| primaryContainer | #D1E4FF | #00497D |
| onPrimaryContainer | #001D36 | #D1E4FF |
| surface (fondo) | #FFFFFF | #111418 |
| onSurface | #1A1C1E | #E1E2E8 |
| onSurfaceVariant | #42474E | #C2C7CF |
| surfaceContainer (tarjetas) | #EBEFF5 | #1C2025 |
| surfaceContainerHigh (barra de búsqueda) | #E4E8EF | #272A30 |
| outline | #73777F | #8C9199 |
| error | #BA1A1A | #FFB4AB |

El fondo del tema claro es blanco puro. Las tarjetas y la barra de búsqueda mantienen un
tono suave para separarse del fondo; el tema oscuro no es blanco y su fondo sigue teñido.

Estos valores siguen la lógica de tonos de Material 3 (pares con diferencia de tono
suficiente para 4,5:1), pero **el contraste no está verificado numéricamente todavía**.

### Roles restantes de Material 3 (ampliación 2026-12-08)

**Estado: Approved (2026-12-08).** El usuario aprobó la ampliación y eligió la opción A
para el botón tonal: en la implementación usa los valores estándar de secondaryContainer
y onSecondaryContainer de la tabla. Los 11 valores de la tabla anterior no
cambian. Esta ampliación responde a la entrada [developer] B7 de docs/open-questions.md:
sin ella, los roles no definidos quedarían con los valores por defecto de Material 3
(violeta en secondary y tertiary), en conflicto con "un único acento azul".

Criterio: ningún rol queda con el valor por defecto de Material 3, salvo la excepción de los
roles "Fixed" (ver más abajo). Todos se derivan del
mismo tono azul (matiz de #0061A4) y de los neutros ya aprobados. Secondary y tertiary son
grises azulados de croma bajo, no un segundo acento. Los valores los propone el designer;
los de errorContainer, inverse* y los pares de secondary son los tonos estándar de la
escala de Material 3 para este matiz (no verificado con la herramienta oficial; sí
calculado su contraste, ver abajo).

| Rol | Claro | Oscuro | Uso en las pantallas aprobadas |
|-----|-------|--------|-------------------------------|
| secondary | #535F70 | #BBC7DB | Texto o icono secundario de componentes M3 |
| onSecondary | #FFFFFF | #253140 | Sobre secondary |
| secondaryContainer | #D7E3F8 | #3B4858 | Botón tonal de M3 ("Reintentar" tonal), chips |
| onSecondaryContainer | #101C2B | #D7E3F8 | Texto sobre secondaryContainer |
| tertiary | #565E71 | #BFC6DC | Sin uso previsto; gris azulado, no violeta |
| onTertiary | #FFFFFF | #293041 | Sobre tertiary |
| tertiaryContainer | #DDE3F4 | #3F4759 | Sin uso previsto |
| onTertiaryContainer | #131B2A | #DBE2F9 | Sobre tertiaryContainer |
| onError | #FFFFFF | #690005 | Sobre error (botón o icono relleno de error) |
| errorContainer | #FFDAD6 | #93000A | Banda o contenedor de error si se usa |
| onErrorContainer | #410002 | #FFDAD6 | Sobre errorContainer |
| surfaceVariant | #DFE2EB | #42474E | Campos o componentes M3 que lo usan por defecto |
| outlineVariant | #C3C7CF | #42474E | Divisores y bordes decorativos |
| inverseSurface | #2F3033 | #E1E2E8 | Snackbar |
| inverseOnSurface | #F1F0F4 | #2E3135 | Texto del snackbar |
| inversePrimary | #9FCAFF | #0061A4 | Acción del snackbar |
| scrim | #000000 | #000000 | Velo de diálogos y hojas |
| surfaceTint | #0061A4 | #9FCAFF | Igual que primary |
| surfaceDim | #D6DBE2 | #111418 | Sin uso previsto |
| surfaceBright | #FFFFFF | #36393F | Sin uso previsto |
| surfaceContainerLowest | #FFFFFF | #0C0F13 | Fondo de la caja de portada (2026-12-17) |
| surfaceContainerLow | #F4F7FB | #181B1F | Sin uso previsto |
| surfaceContainerHighest | #DDE2E9 | #32353B | Fondo del relleno propio de la portada (2026-12-17) |

Notas:
- surfaceContainer y surfaceContainerHigh siguen siendo los de la tabla aprobada; los
  nuevos surfaceContainer* mantienen el orden de luminosidad (Lowest < Low < Container <
  High < Highest en oscuro; al revés en claro).
- El botón tonal del mockup usa primaryContainer como aproximación web. En Material 3
  nativo el botón tonal usa secondaryContainer: en claro es casi idéntico (#D7E3F8 frente
  a #D1E4FF); en oscuro es más gris (#3B4858 frente a #00497D). **Decidido (2026-12-08):
  opción A**, se mantienen los valores de secondaryContainer de la tabla. La alternativa
  (copiar los de primaryContainer) queda descartada.
- Los tonos de esqueleto y los estados deshabilitados no son roles de Material 3 y siguen
  como están definidos en la sección 5 y en los mockups.

#### Excepción: roles "Fixed" (aceptada por el usuario el 2026-12-08)

Roles afectados (12): primaryFixed, primaryFixedDim, onPrimaryFixed, onPrimaryFixedVariant
y los equivalentes de secondary y tertiary (secondaryFixed, secondaryFixedDim,
onSecondaryFixed, onSecondaryFixedVariant, tertiaryFixed, tertiaryFixedDim,
onTertiaryFixed, onTertiaryFixedVariant).

- **Decisión del usuario:** estos 12 roles quedan con el valor por defecto de Material 3,
  como excepción al criterio "ningún rol queda por defecto". Motivo: ninguna pantalla
  aprobada los usa. No se les asigna valor en esta ampliación y no figuran en la tabla.
- **Si una pantalla futura los usa**, habrá que definirlos (derivados del mismo matiz azul
  y de los neutros, con su contraste calculado) y que el usuario los apruebe en ese
  momento. Hasta entonces, ningún diseño debe depender de ellos.
- **Comprobación hecha (2026-12-08), con las fuentes y límites siguientes:**
  - Existen en `androidx.compose.material3`: la referencia de `ColorScheme` los lista
    (los 12) y el constructor completo con roles Fixed figura como añadido en 1.4.0.
  - Las notas de versión indican que el constructor sin roles Fixed está obsoleto desde
    1.4.0-alpha15, y la última versión estable que vi publicada es la 1.5.0.
  - **Verificado por el architect (2026-12-08, docs/open-questions.md):** la Compose BOM
    2026.12.00 del proyecto resuelve `material3` 1.5.0 (POM oficial de Google Maven), así
    que los roles Fixed existen en el `ColorScheme` del proyecto.
  - **Verificado por el architect (2026-12-08):** el tema construye el esquema con
    `lightColorScheme(...)` y `darkColorScheme(...)` sin pasar ningún rol Fixed. En esas
    funciones los 12 roles tienen valor por defecto, así que no hace falta valor
    explícito. Son los tonos de la paleta base de Material 3 (violeta y rosa), iguales en
    claro y en oscuro, tomados del código fuente de androidx (rama `androidx-main`, no la
    etiqueta exacta de 1.5.0). No está comprobado que la etiqueta 1.5.0 tenga los mismos
    valores; no importa mientras ninguna pantalla use estos roles.

#### Contraste calculado (WCAG 2.x, luminancia relativa de sRGB)

Calculado a mano para este documento (sin herramienta automática): redondeo a 2 decimales,
posible error de ±0,02. Umbrales: texto 4,5:1; iconos y bordes informativos 3:1.

| Par | Claro | Oscuro | Umbral |
|-----|-------|--------|--------|
| onSecondary sobre secondary | 6,49 | 7,73 | 4,5 |
| onSecondaryContainer sobre secondaryContainer | 13,28 | 7,21 | 4,5 |
| onTertiary sobre tertiary | 6,49 | 7,73 | 4,5 |
| onTertiaryContainer sobre tertiaryContainer | 13,44 | 7,21 | 4,5 |
| onError sobre error | 6,46 | 7,72 | 4,5 |
| onErrorContainer sobre errorContainer | 13,26 | 7,23 | 4,5 |
| onSurfaceVariant sobre surfaceVariant | 7,23 | 5,51 | 4,5 |
| inverseOnSurface sobre inverseSurface | 11,63 | 10,12 | 4,5 |
| inversePrimary sobre inverseSurface (acción del snackbar) | 7,77 | 5,01 | 4,5 |
| secondary sobre surface (texto) | 6,49 | 10,82 | 4,5 |
| secondary sobre el peor fondo (surfaceDim claro / surfaceContainerHighest oscuro) | 4,66 | 7,20 | 4,5 |
| tertiary sobre surface (texto) | 6,49 | 10,84 | 4,5 |
| primary sobre surfaceContainerHighest | 4,97 | 7,24 | 4,5 |
| primary sobre surfaceDim (claro) | 4,65 | - | 4,5 |
| onSurface sobre surfaceContainerHighest | 13,13 | 9,52 | 4,5 |
| onSurfaceVariant sobre surfaceContainerHighest | 7,19 | 7,24 | 4,5 |
| error sobre surfaceContainer (tarjeta) | 5,60 | 9,64 | 4,5 |
| outline sobre surface | 4,49 | 5,83 | 3 |
| outline sobre surfaceContainerHigh | 3,66 | 4,54 | 3 |
| outline sobre surfaceContainerHighest | 3,45 | 3,88 | 3 |

Casos que no se miden como texto o icono informativo:
- outlineVariant (claro #C3C7CF sobre blanco: 1,70; oscuro #42474E sobre surface: 1,97) es
  decorativo (divisores). No debe transmitir información ni delimitar un campo editable;
  para eso se usa outline.
- scrim es un velo, sin texto propio.
- surfaceTint, surfaceBright y surfaceContainerLowest/Low no llevan texto propio; el texto
  sobre ellos usa onSurface y onSurfaceVariant, que superan con holgura el umbral porque
  estos fondos son más claros (claro) o igual de oscuros (oscuro) que los ya medidos.
  Esta última afirmación es por comparación de luminancia, no un cálculo par por par.

Resultado: todos los pares calculados cumplen 4,5:1 (texto) y 3:1 (iconos y bordes). El
margen más ajustado es primary sobre surfaceDim claro (4,65) y secondary sobre surfaceDim
claro (4,66); surfaceDim no se usa en las pantallas aprobadas.

### Color de las temáticas: Explorar y pills de la ficha (Approved 2026-12-30)

**Excepción al único acento azul, solo para las temáticas,** en dos sitios. Color decorativo, sin
verde ni rojo. Valores provisionales.

- **Casillas de Explorar (variante A).** Palabras del usuario: "Estoy entre A y B. De momento, que
  se implemente A y luego ya probaré B, quiero ver cómo quedan en el dispositivo." El icono lleva
  color; fondo (`surfaceContainer`) y texto (`onSurface`) no cambian. Contraste sobre la casilla
  estimado a mano por encima de 4,5:1, sin verificar con herramienta.
- **Pills de la ficha (estilo E2).** Palabras del usuario: "En cuanto a las temáticas, acepto las
  recomendadas: E2 y C". Fondo suave del color, icono en el color y nombre en `onSurface`.
  Contraste a mano, sin herramienta: icono sobre el fondo suave, 5,7 a 6,1 en claro y 7,0 a 7,7
  en oscuro (umbral 3); `onSurface` sobre el fondo suave, más de 13 y de 8,8 (umbral 4,5).

| Tono | Claro | Oscuro | Fondo suave claro (pill) | Fondo suave oscuro (pill) | Temáticas |
|---|---|---|---|---|---|
| Azul | #0B57A4 | #9FCAFF | #DCEBFF | #16324F | Biográfico, Superhéroes |
| Índigo | #3F4AA8 | #BDC2FF | #E3E5FF | #2A2F5C | Intriga y misterio |
| Violeta | #6B3FA0 | #D7BAFF | #EFE3FF | #3D2A57 | Fantástico, Manga |
| Magenta | #97267A | #FFACE0 | #FFE0F2 | #52213F | Social y político, Romántico |
| Naranja | #8F4600 | #FFB876 | #FFE6CC | #4A2D12 | Aventuras, Histórico, Erótico |
| Ocre | #705500 | #E5C54A | #F8EDB8 | #3C3310 | Humor |
| Cian | #00627A | #7FD3EC | #D2F1FA | #0F3842 | Ciencia ficción, Vida cotidiana |
| Gris azulado | #4A5568 | #C2CADB | #E4E8F0 | #333A47 | Terror |

Variante B (fondo suave por casilla en Explorar): probada en el móvil y descartada (2026-12-30),
ver [screens/explorar.md](screens/explorar.md). Sus fondos suaves solo se usan en las pills de la
ficha; las casillas no cambian.

**Casillas y pills infantiles (2027-01-01):** los mismos ocho tonos, sin valores nuevos. Azul:
Cuentos, El mundo que me rodea. Violeta: Fantasía, Cómic. Magenta: Poesía y canciones. Naranja:
Aventuras, Libros con sorpresa. Ocre: Animales, Humor. Cian: Vida real. Índigo: Misterio. Gris
azulado: Miedo.

### Disponibilidad

- **Disponible:** verde (provisional #1B6D2F claro / #7FDA8E oscuro) + icono de check
  + texto "Disponible".
- **No disponible (búsqueda y ficha):** tono neutro (onSurfaceVariant) + icono de círculo con
  raya + texto "No disponible". No se usa rojo: no es un error, es un estado normal.
- **Prestado hasta una fecha / otro motivo (ficha):** mismo estilo que "No disponible",
  con el motivo en texto.
- El rojo (`error`) se reserva para fallos de la app, con **dos excepciones**: "No disponible"
  en Favoritos (2026-12-28; el usuario: "Acepto rojo para no disponible.") y el puntito de
  novedades de la barra inferior (2026-12-29; "prueba en rojo, más grande y separado de la
  estrella" y "Me convence, actualiza el diseño y haz commit").
- **Favoritos, lista compacta (Approved 2026-12-28):** iconos sin texto, distinguibles por la
  forma y sin círculo de fondo ni contorno (2026-12-29; "prueba a quitar el círculo y dejar el
  icono en gris", "quita también el contorno de los resultados"). Sin comprobar: flecha
  circular, **onSurfaceVariant**. Comprobando: indicador
  de 24 dp (primary). Disponible: disco macizo con marca, verde. No disponible: aro con barra
  diagonal, color **error**. Error al comprobar: triángulo de aviso, **onSurfaceVariant**. "Ya
  no está" y "Ver ficha": solo texto en onSurfaceVariant. Contraste sobre la fila
  (a mano, claro / oscuro): error 5,60 / 9,64; verde unos 5,6 / 9,6; onSurfaceVariant unos
  8 / 9,6.
- **Ya no está en el catálogo (ficha):** onSurfaceVariant + icono de información + texto; no es
  un fallo de la app, así que no usa error.
- Sin colores nuevos: todos son roles ya definidos.

## 2. Tipografía

- Fuente del sistema (sin fuentes añadidas, sin dependencias nuevas).
- Escala de Material 3:
  - Título de la ficha: headlineSmall.
  - Título del resultado: titleMedium, máximo 2 líneas con elipsis.
  - Autor y año: bodyMedium en onSurfaceVariant.
  - Etiquetas de estado y signatura: labelLarge.
  - Resumen: bodyLarge, interlineado cómodo.
- Debe verse bien hasta el 200 % de tamaño de fuente: nada se corta, el texto pasa a más
  líneas. Única excepción: el título de las tarjetas de la lista de resultados y de
  Favoritos, que se limita a 2 líneas con elipsis a cualquier tamaño de fuente (el completo
  está en la ficha y TalkBack lo lee entero). Aclaración del 2026-12-10, no un cambio de
  comportamiento.
- La signatura (ej. "N RUSH qui") se muestra en un estilo destacado y sin partir si es
  posible, porque la persona la copia o la memoriza para buscar en la estantería.
- **Fila de Favoritos (2026-12-28):** título 14 sp medio (lo anterior a la primera " / ",
  ADR-057; 2 líneas), signatura 14 sp en negrita, sala 12 sp onSurfaceVariant. Signatura y
  sala nunca con elipsis: pasan a 2 líneas si no caben.

## 3. Forma

- Esquinas muy redondeadas (aspecto moderno): campo de búsqueda en forma de píldora
  (totalmente redondeado); tarjetas y contenedores de 16 dp; botones y chips de 12 dp
  o totalmente redondeados según componente M3.
- Sin bordes salvo `outline` donde sea necesario para distinguir un campo. Excepción
  (portadas, 2026-12-17): la portada lleva esquina de 4 dp y borde decorativo de 1 dp
  `outlineVariant`, ajustados a la imagen pintada y no a la caja (2026-12-29).
- Superficies tonales en lugar de sombras.

## 4. Espaciado

- Cuadrícula de 8 dp (4 dp para ajustes finos).
- Margen lateral de pantalla: 16 dp en móvil.
- Separación entre resultados: 8 dp; relleno interior de tarjeta: 16 dp.
- Portada (cajas 2:3, Approved 2026-12-29): 64 × 96 dp en la lista (12 dp hasta el texto),
  80 × 120 dp en la ficha (16 dp hasta el texto), 43 × 64 dp en Favoritos y, en Novedades, el
  ancho de la columna (máximo 160 dp).
- Fila compacta de Favoritos (2026-12-28): relleno de 8 dp (4 dp a la derecha; excepción al
  relleno de 16 dp), 8 dp entre elementos, 4 dp entre filas, fila de 80 dp como mínimo.
- Áreas táctiles de al menos 48 × 48 dp.

## 5. Componentes Material 3 previstos

- Barra de búsqueda (SearchBar / campo de texto con forma de píldora).
- Top app bar pequeña en la ficha, con atrás y el título al desplazar (el título del libro
  puede ser largo y va en el cuerpo, no en una barra grande). El título entra en la barra cuando
  el del cuerpo ha subido media barra, con fundido de 200 ms (screens/ficha.md).
- Tarjetas tonales para resultados y para cada ejemplar. La de resultado lleva la portada a la
  izquierda (2026-12-17; ver la sección 9).
- Esqueletos de carga (primera búsqueda y ficha): bloques de esquina redondeada en un tono
  ligeramente más oscuro que la tarjeta (claro #D6DCE6, oscuro #2C323A, provisionales), con
  brillo suave (#E3E8EF / #383F48). Reproducen la forma real de tarjetas y cabecera.
- Indicador de progreso circular pequeño al cargar más resultados.
- Snackbar y botones tonales o de texto para "Reintentar".
- Chips o etiquetas pequeñas para la disponibilidad.
- **Actualizado el 2026-12-11: la barra pasa a tres elementos y 64 dp (confirmado); ver la
  subsección "Barra inferior de tres elementos…" más abajo, que prevalece sobre la descripción
  siguiente en número de destinos, altura y tamaño de etiqueta.**
- Barra de navegación inferior de Material 3 (2026-12-09): dos destinos, Búsqueda y
  Favoritos, siempre con etiqueta. Contenedor surfaceContainer; indicador del destino activo
  con secondaryContainer y icono onSecondaryContainer; el resto, onSurfaceVariant. Icono de
  Favoritos relleno si está seleccionado y de contorno si no. Solo en las dos pantallas
  principales, no en la ficha.
  **Color de la etiqueta (fijado 2026-12-10):** destino seleccionado, `onSurface`; destino
  no seleccionado, `onSurfaceVariant` (icono y etiqueta). La etiqueta va debajo del
  indicador, no encima, así que su fondo es el contenedor `surfaceContainer`. Contraste
  (cálculo a mano, ±0,02): onSurface sobre surfaceContainer 14,81 claro / 12,67 oscuro;
  onSurfaceVariant sobre surfaceContainer 8,11 claro / 9,64 oscuro; umbral 4,5. Sobre el
  indicador la etiqueta no se superpone nunca; solo como referencia, onSurface sobre
  secondaryContainer da 13,21 / 7,21. Etiqueta de 12 sp, peso medio.
- Corazón de favorito (2026-12-09): botón de icono de 48 dp. Sin marcar, contorno en
  onSurfaceVariant; marcado, relleno en primary. Nunca rojo. En la ficha va a la derecha de
  la barra superior. **Favoritos ya no lleva corazón** (2026-12-28). En la ficha aparece también
  en sus estados de error si el libro es favorito.
- **Fila compacta de Favoritos (2026-12-28; sustituye al icono de actualizar suelto y a la
  tarjeta de varios bloques):** fila tonal de 16 dp de esquina con portada, texto y, a la
  derecha, el botón de disponibilidad: área de 48 dp, solo el icono (sin círculo ni contorno,
  2026-12-29; 24 dp sin comprobar y error, 28 dp resultado). Encima de la lista, recuento y
  línea de ayuda con el icono en el texto (bodyMedium, onSurfaceVariant). Varios bloques: "y N
  más" tras la sala y "Ver ficha" como texto (no es un botón). Detalle en
  [screens/favoritos-cuadricula.md](screens/favoritos-cuadricula.md).

- Modo "Mover" de Favoritos (2026-12-24, sustituye a la tarjeta levantada y al hueco
  discontinuo del arrastre, retirado; palabras del usuario: "Apruebo M1 con las otras dos
  recomendaciones"): barra superior contextual (X de 48 dp, título "Mover favorito" y acción de
  texto "Listo" en primary) con el fondo de la barra superior habitual; tarjeta marcada con
  fondo secondaryContainer y contorno de 3 dp primary (el contorno evita depender solo del
  color); barra inferior fija de 64 dp, mismo contenedor surfaceContainer que la de
  navegación, con cuatro botones tonales de igual ancho: 52 dp de alto dentro de la barra
  (6 dp arriba y abajo), esquina de 16 dp, 8 dp entre ellos y a los lados, secondaryContainer /
  onSecondaryContainer, icono de 24 dp y etiqueta labelMedium (12 sp); los imposibles al 38 %
  de opacidad. Con fuente grande la barra crece. (Descripción alineada el 2026-12-30 con lo
  implementado, ADR-056.) Las filas, sin botón de disponibilidad durante el modo, conservando
  su hueco (2026-12-28). Sin colores nuevos. Detalle: screens/favoritos-orden.md.

- **Sección "Temáticas" de la ficha (Approved 2026-12-30):** título de sección y pills totalmente
  redondeadas, después de los ejemplares. 32 dp de alto visible en un área táctil de 48 dp, icono
  de 18 dp (el de su casilla de Explorar), labelLarge, 8 dp delante del icono, 8 dp hasta el
  nombre, 16 dp detrás y 8 dp entre pills. Pasan a las líneas que hagan falta; el nombre sin
  elipsis. Sin borde ni sombra. Colores en la sección 1. Detalle: screens/ficha-tematicas.md.
- **Sección "Autores" de la ficha (Approved 2026-12-29):** título de sección y un grupo tonal
  (`surfaceContainer`, esquina de 16 dp) con una fila por autor, separadas por divisor
  `outlineVariant`. Fila de 56 dp como mínimo, toda ella pulsable: "Obras de {nombre}"
  (bodyLarge, `onSurface`) y cheurón de 24 dp (`onSurfaceVariant`, decorativo).
- **Lista de obras de un autor (Approved 2026-12-29);** la de una temática de Explorar usa la
  misma (2026-12-30): barra superior pequeña con atrás y título (titleLarge, 1 línea con
  elipsis); fila con "{N} obras" (bodyMedium, `onSurfaceVariant`) a un lado y el botón de texto
  del orden, con icono `swap_vert` de 18 dp y 48 dp de alto como mínimo, al otro; menú de
  selección única con marca de verificación y fondo `secondaryContainer` en la opción activa.
  Debajo, las tarjetas de resultado de la búsqueda (portada de 64 × 96 dp): sin línea de autor
  en la lista de un autor y con ella en la de una temática. Sin barra inferior y sin colores
  nuevos. Detalle: screens/mas-de-este-autor.md.

- **Selector "Cómics / Infantil" de Explorar (Approved 2027-01-01):** botones segmentados de
  selección única, 40 dp visibles en 48 dp táctiles, ancho completo con márgenes de 16 dp y 8 dp
  por debajo, fijo. Opción activa con fondo `secondaryContainer` y marca de verificación de 18 dp;
  borde `outline`. Icono y texto centrados juntos en su mitad. Detalle:
  screens/explorar-infantil.md.
- **Filtro de las listas de temática (Approved 2027-01-01):** botón de texto "Filtrar" con icono
  `tune` de 18 dp junto al del orden (pasan a otra línea si no caben). Panel inferior
  (`surfaceContainerLow`) con chips de selección única, interruptor, campos de año con contorno,
  "Quitar filtros" (texto) y "Aplicar" (relleno), fijos abajo. En la lista, chips activos de 32 dp
  (48 dp táctiles) con X, fondo `secondaryContainer`. Errores de año en `error` y con texto. Sin
  colores nuevos. Detalle: screens/filtro-tematicas.md.

### Barra inferior de cinco elementos (Approved 2026-12-30)

Aprobada con Explorar ("sí a las tres." y la aprobación de la sección 1). **Sustituye a las dos
subsecciones siguientes solo en el número de elementos, su posición y el crecimiento de las
etiquetas:** Búsqueda, Explorar, botón redondo de la tarjeta, Novedades y Favoritos, en cinco
huecos iguales (el botón vuelve al centro). Icono de "Explorar": `explore`. Las etiquetas crecen
como máximo hasta el 120 % de fuente. Altura, pastilla, círculo, colores y puntito no cambian.

### Barra inferior de cuatro elementos (Approved 2026-12-29)

Palabras del usuario: "Vamos con B1, en un futuro ya pensaremos otra cosa." y "M2, apruebo el
diseño". **Sustituye a la subsección siguiente solo en el número de elementos y su posición:**
Búsqueda, Novedades, botón redondo de la tarjeta y Favoritos, en cuatro huecos iguales (el botón
queda a la derecha del centro). Altura, etiquetas, pastilla, círculo y colores no cambian.
Icono del destino "Novedades": `auto_awesome`. Puntito de novedades (2026-12-29, tras probarlo):
círculo de 10 dp, color `error`, sin número ni halo, con el centro 18 dp hacia el final y 11 dp
hacia arriba del centro del icono; separado de él y sin recortar (sobresale 2 dp de la
pastilla). No es el badge estándar de Material 3. Contraste de `error` sobre `surfaceContainer`
(cálculo a mano): 5,60 claro / 9,64 oscuro, umbral 3; sin verificar con herramienta. Detalle en
screens/novedades-comic.md, sección 6.

### Novedades de cómic: cuadrícula y etiqueta "Nuevo" (Approved 2026-12-29)

Palabras del usuario: "M2, apruebo el diseño". Cuadrícula de 3 columnas (2 solo con fuente de
130 % o más; "sí, 3 columnas salvo con letra muy grande", 2026-12-29), caja de portada 2:3 de
104 × 156 dp en 360 dp de ancho (máximo 160 dp de ancho), 8 dp entre columnas y 12 dp entre
filas; título 12 sp en máximo 2 líneas sin reservar la segunda, autor 12 sp en 1 línea (`onSurfaceVariant`). Etiqueta "Nuevo"
sobre la portada, arriba a la izquierda de la imagen (de la caja si no hay imagen), a 4 dp:
`primaryContainer` / `onPrimaryContainer`, borde
de 1 dp `primary`, esquina de 8 dp, 11 sp en negrita. Sin colores nuevos; contraste sin
verificar con herramienta.

### Barra inferior de tres elementos y botón de la tarjeta de socio (Approved 2026-12-11; altura CONFIRMADA)

**Aprobado el 2026-12-11** con las palabras del usuario: "Apruebo el diseño. Quiero que se
haga en una nueva rama." **Esta subsección sustituye a lo anterior de la barra** (la
descripción de "dos destinos", 80 dp y 12 sp de la lista de componentes), salvo los colores
y las reglas de selección, que siguen. Elegido por el usuario el 2026-12-11 (palabras:
"Opción 3: Compacta con etiquetas pequeñas. Antes de decidir, quiero probar y ver cómo se ve
en el móvil"). **Confirmada tras la prueba (2026-12-11)**; palabras del usuario: "Acabo de
probar y está todo perfecto." **Definitivo**: la **opción 3** (64 dp, etiquetas de 11 sp,
pastilla de 56 × 28 dp), el botón central (círculo de 48 dp, `barcode`, anillo al estar
seleccionado) y que la barra tiene tres elementos. Las opciones 0, 1 y 2 quedan solo como
registro. Mockups:
[barra-inferior-opciones.html](mockups/barra-inferior-opciones.html) y
[tarjeta-de-socio.html](mockups/tarjeta-de-socio.html); pantalla en
[screens/tarjeta-de-socio.md](screens/tarjeta-de-socio.md). La barra actual mide 80 dp (con
icono y etiqueta); el margen del sistema (gestos o tres botones) va aparte y no cambia.

Botón nuevo (decidido por el usuario el 2026-12-11: en el centro): círculo de 48 dp,
`primary` con icono `onPrimary` fijado de forma explícita, sin etiqueta, sin pastilla.
Seleccionado: anillo interior de 2 dp `primary` y 2 dp `onPrimary`. Con el botón, la barra
lleva tres elementos en tercios iguales.

| Opción | Altura | Qué cambia | Recupera | Pros | Contras |
|--------|--------|------------|----------|------|---------|
| 0 (actual) | 80 dp | Icono y etiqueta de 12 sp | 0 | Estándar, etiquetas siempre | Alta |
| 1 (registro: recomendada por el designer, no elegida) | 56 dp | Solo iconos; pastilla de 64 × 32 dp; círculo de 48 dp con 4 dp de margen | 24 dp (30 %) | Lo que sugirió el usuario; no crece con la fuente grande; área táctil de 56 dp de alto | Sin etiquetas: la lupa y el corazón se reconocen, el botón central depende del icono; descripción de cada icono para el lector de pantalla (Minor) |
| 2 | 56 dp | El destino activo muestra icono y etiqueta en fila; los otros, solo icono | 24 dp | Dice dónde estás | Pastilla que se ensancha al cambiar de pestaña (movimiento nuevo); la etiqueta con fuente al 200 % puede no caber; probable componente propio |
| **3 (ELEGIDA y confirmada)** | 64 dp | Icono y etiqueta de 11 sp apilados; pastilla de 56 × 28 dp | 16 dp (20 %) | Conserva etiquetas | Etiqueta menor que los 12 sp aprobados; crece con la fuente grande; el círculo no tiene etiqueta |

Encaje del círculo en la opción 3: 48 dp dentro de 64 dp, centrado en vertical (8 dp arriba y
abajo), sin sobresalir; su centro coincide con el del bloque icono + etiqueta de las
pestañas. Búsqueda y Favoritos llevan etiqueta de 11 sp (color de etiqueta de esta sección
sin cambios: `onSurface` si está marcado, `onSurfaceVariant` si no); el círculo no lleva
etiqueta y bajo él queda un hueco. Con la tarjeta abierta solo el círculo está marcado (anillo
interior) y las dos pestañas, sin pastilla. Con fuente grande las etiquetas de las pestañas
crecen y la barra con ellas; el círculo mantiene 48 dp. Contraste de la etiqueta de 11 sp: los
mismos pares de la sección 5 (14,81 / 8,11 claro); el tamaño menor no se compensa con color.

Espacio recuperado en la práctica (cálculo a mano): una tarjeta de resultado mide unos
110-130 dp con su separación y una de Favoritos de un solo ejemplar unos 154 dp, así que 24 dp
equivalen a algo menos de un cuarto de tarjeta de resultados y a un 15 % de una de Favoritos;
16 dp, a un 10 %. Es una mejora real pero modesta en una pantalla de unos 780 dp
(suposición): la barra se sigue viendo en las dos pantallas principales y se oculta en la
ficha. Opción extra no dibujada: ocultar la barra al desplazar la lista hacia abajo
(recupera los 80 dp, pero complica el arrastre de Favoritos y la lista que ya baja con el
dedo); queda descartada salvo que el usuario la pida.

Reglas comunes: área táctil de cada destino de al menos 48 dp (en las opciones 1 y 2, un tercio
del ancho por 56 dp de alto). Opciones 1 y 2: sin etiqueta visible, descripción accesible
"Búsqueda", "Favoritos" y "Tarjeta de socio" (decisión Minor). El contraste de la pastilla y
del texto son los de la sección 5 ya aprobada. No verificado: si el `NavigationBar` estándar
de Material 3 admite menos de 80 dp (pregunta para el architect en open-questions.md).

### Botón circular de buscar (original restaurado, 2026-12-09)

**Decisión del usuario (2026-12-09), palabras: "Perdón, me equivoqué de opción, déjalo de
la forma original. El problema que había es que la lupa en mi dispositivo se veia negra,
no blanca".** Nota de historia: ese mismo día se había elegido la opción B (secondary
gris azulado, "Opción B") y se revirtió a petición del usuario porque fue un error de
elección; el problema real era el icono oscuro, no el azul. La comparación de opciones
queda archivada en [opciones-boton-busqueda.html](mockups/opciones-boton-busqueda.html).
Rige el botón original: relleno primary con icono onPrimary.

| Estado | Fondo, claro | Icono, claro | Fondo, oscuro | Icono, oscuro |
|--------|--------------|--------------|---------------|---------------|
| Activado | primary #0061A4 | onPrimary #FFFFFF | primary #9FCAFF | onPrimary #003258 |
| Pulsado | primary con capa del 10 % de onPrimary | onPrimary #FFFFFF | primary con capa del 10 % de onPrimary | onPrimary #003258 |
| Desactivado | #DDE1E8 | #8B9199 | #2F343A | #6F757D |

Contraste del icono sobre el fondo activado, a mano (sin herramienta): unos 6,47 en claro
y unos 7,75 en oscuro. El desactivado está exento de contraste (2,42 en claro). El área
táctil es de 48 dp.

**Regla explícita:** el color del icono debe fijarse de forma explícita a onPrimary (claro
#FFFFFF, oscuro #003258) y nunca dejarse al color de contenido por defecto. En una captura
del 2026-12-09 la lupa se veía negra sobre el azul en lugar de blanca (un icono #1A1C1E
sobre #0061A4 daría 2,66). Pendiente para el developer en docs/open-questions.md.

## 6. Movimiento

- Transición entre resultado y ficha: la que ofrece por defecto la navegación (Navigation 3),
  sin transición de contenedor propia (decidido el 2026-12-07, pregunta 17(b)). No se
  diseña movimiento propio para ella.
- Volver desde la ficha usa siempre el mismo desvanecimiento (fundido de la pantalla), tanto
  con la flecha de la barra superior como con el botón o gesto de atrás del sistema. No se
  usa la animación predictiva de Android que reduce la pantalla (decidido el 2026-12-09, a
  petición del usuario).
- Respetar "reducir animaciones" del sistema: esqueletos sin brillo. Si la transición por
  defecto lo respeta no está verificado; el architect lo comprobará al implementar.
- Esqueletos: brillo de unos 1,4 s en bucle, sin parada, hasta que llega la respuesta o el
  error. Los esqueletos se ocultan a los lectores de pantalla y se anuncia el estado de
  carga en su lugar.
- Portadas (2026-12-17): fundido de 150 ms del esqueleto a la imagen o al relleno; sin fundido
  si la imagen ya está en la caché de memoria y con "reducir animaciones" (esqueleto sin
  brillo). Su soporte en la librería de imágenes no está verificado (lo comprobará el
  architect).
- Portada ampliada de la ficha (2026-12-23): fundido de 200 ms de toda la capa al abrir y al
  cerrar (también con atrás, sin animación predictiva); sin fundido con "reducir animaciones".
  Sin movimiento ni escala.
- Obras de un autor (2026-12-29): sin movimiento propio. Se abre con la transición por defecto
  de la navegación y se vuelve con el mismo desvanecimiento que desde la ficha; esqueletos como
  los de la búsqueda.
- Modo "Mover" de Favoritos (2026-12-24, sustituye al movimiento del arrastre): la tarjeta
  marcada cambia de sitio con un desplazamiento corto (unos 100 ms) y la lista se desplaza para
  mantenerla a la vista; mantener Subir o Bajar repite a unas 3 posiciones por segundo tras 0,4
  s y a unas 8 tras 1 s (cifras sin probar en el dispositivo; se ajustan al probar). Respuesta
  háptica breve al entrar y al llegar a un extremo. Con "reducir animaciones" la tarjeta salta
  a su sitio sin desplazamiento animado. La entrada y salida del modo, y el cambio de barras,
  son instantáneos, sin fundido (ADR-056; alineado el 2026-12-30). No consta que el háptico ni
  "reducir animaciones" se hayan comprobado en el dispositivo.

## 7. Accesibilidad

- Contraste mínimo 4,5:1 para texto y 3:1 para iconos y bordes, en claro y oscuro (por
  verificar).
- Nunca información solo por color.
- Todos los elementos interactivos con descripción para TalkBack; los resultados se leen
  como una unidad (título, autor, año, disponibilidad).
- Orden de foco lógico: búsqueda, resultados, cargar más. En una fila de favorito: cuerpo y
  botón de disponibilidad. La barra inferior son pestañas con su estado seleccionado.
- Los cambios de estado de una comprobación y el quitar un favorito (en la ficha) se anuncian
  al lector de pantalla; el foco no se pierde al cambiar el icono por el indicador
  (screens/favoritos-cuadricula.md, sección 9).
- Mensajes de carga y error anunciados al lector de pantalla.
- Temáticas en la ficha (2026-12-30): "Temáticas" es encabezado y cada pill es un botón que se
  lee "Ver cómics de la temática {nombre}" (el icono no se lee). La temática siempre lleva el
  nombre, nunca solo color. En libros infantiles, "Ver libros infantiles (o cómics infantiles) de
  la temática {nombre}" (2027-01-01).
- Selector y filtro (2027-01-01): selección única con marca, no solo color; chips activos leídos
  "Quitar filtro: {nombre}"; errores de año unidos a su campo y anunciados
  (screens/filtro-tematicas.md, sección 10).
- Obras de un autor (2026-12-29): en la ficha, "Autores" es encabezado y cada fila es un botón
  que se lee "Obras de {nombre}" (el cheurón no se lee). En la lista, el título es encabezado,
  "{N} obras" se anuncia al cambiar, el botón del orden se lee "Ordenar: {orden}" y la opción
  activa del menú se anuncia como seleccionada. Con fuente grande las filas de autor crecen sin
  elipsis y el botón del orden pasa a una segunda línea.
- Portadas (2026-12-17): decorativas, sin foco ni texto hablado; no se anuncia su carga ni su
  fallo. Excepción (2026-12-23): en la ficha, con imagen pintada, la caja es un botón
  "Ampliar portada"; la capa ampliada es un panel "Portada de «{título}»" con foco inicial en
  la X ("Cerrar"), X blanca de 48 dp sobre negro (21:1).
- Compatible con tamaño de fuente y de pantalla ampliados.

## 8. Pantallas anchas y horizontal

Decidido por el usuario (2026-12-07): el móvil en horizontal y las tablets no son un
escenario de uso. No se diseña ninguna disposición específica para ellos.

- El diseño y los mockups son para móvil en vertical (referencia de unos 360 dp de ancho).
- **Mínimo de seguridad:** como Android ignora el bloqueo de orientación en pantallas
  grandes (targetSdk 37), en anchos superiores a unos 640 dp el contenido de las dos
  pantallas se centra con un ancho máximo de unos 640 dp, sobre el fondo de la superficie.
  La barra de búsqueda y la barra superior ocupan ese mismo ancho.
- Sin lista y detalle a la vez, sin cuadrícula y sin comportamientos especiales de la barra
  de búsqueda en horizontal.
- Rotación y plegado: no deben perder la búsqueda, la lista cargada, la posición ni la
  ficha abierta. El architect confirmó que se conservan, con la orientación libre
  (docs/open-questions.md, preguntas 17(c) y 21).

## 9. Portadas (Approved 2026-12-17)

**Aprobado el 2026-12-17**; palabras del usuario: "Recomendadas las tres, apruebo el diseño".
Detalle en [screens/portadas.md](screens/portadas.md). Efecto en este documento:

- **Sección 1 (color):** ningún valor nuevo. Dos roles de la tabla ampliada que figuraban como
  "sin uso previsto" pasan a usarse: `surfaceContainerLowest` (fondo de la caja de portada) y
  `surfaceContainerHighest` (fondo del relleno propio, con icono `onSurfaceVariant`;
  contraste 7,19 claro y 7,24 oscuro, cálculo a mano ya recogido arriba).
- **Sección 3 (forma):** portada con esquina de 4 dp y borde de 1 dp `outlineVariant`
  (decorativo), ajustados a la imagen pintada; excepción a las esquinas de 16 dp y a "sin bordes". La esquina de 4 dp frente
  a la marca de agua no está verificada: a confirmar en la prueba del usuario (si se ve
  tocada, 0 dp).
- **Sección 4 (espaciado):** caja de 2:3 fija en dp (64 × 96 en la lista; 80 × 120 en la
  ficha; 2026-12-29) y 12 dp (lista) o 16 dp (ficha) entre la portada y el texto.
- **Sección 5 (componentes):** tarjeta de resultado con portada a la izquierda (altura mínima
  128 dp); esqueletos de la lista y de la ficha con hueco de portada.
- **Sección 6 (movimiento):** fundido de 150 ms del esqueleto a la imagen; sin fundido desde la
  caché de memoria ni con "reducir animaciones" (esqueleto sin brillo).
- **Sección 7 (accesibilidad):** portada decorativa, sin foco ni texto hablado (salvo la
  ficha con imagen pintada, 2026-12-23: botón "Ampliar portada").
- **Sección 8:** sin cambios (horizontal y pantallas anchas siguen sin diseño propio).

**Portadas en Favoritos (Approved 2026-12-22).** Palabras del usuario, transmitidas por la
sesión principal: "Apruebo el diseño A." Detalle en
[screens/favoritos-portadas.md](screens/favoritos-portadas.md). Sección 4: la misma caja de
72 × 96 dp con 12 dp hasta el texto en la tarjeta de favorito. Sección 5: tarjeta de favorito con
la caja a la izquierda de la cabecera y los ejemplares, y la línea de comprobación o el pie a
todo el ancho debajo; el esqueleto de la pantalla de Favoritos reserva la caja. Sin colores
nuevos. **Sustituido el 2026-12-28** (lista compacta) y el 2026-12-29: caja de 43 × 64 dp y botón
a la derecha; el esqueleto reserva la caja nueva.

**Portada ampliada en la ficha (Approved 2026-12-23).** Palabras del usuario, transmitidas por
la sesión principal: "Apruebo el diseño con las tres recomendaciones". Detalle en
[screens/portada-ampliada.md](screens/portada-ampliada.md). Sección 1 (color): ningún valor
nuevo (negro #000000 y blanco puros, como la imagen ampliada de la tarjeta de socio). Sección 6:
fundido de 200 ms de la capa. Sección 7: botón "Ampliar portada" y capa con panel titulado.

A confirmar en la prueba del usuario (no verificado): la esquina de 4 dp frente a la marca de
agua, la altura real de la tarjeta, la fila con fuente al 200 %, los umbrales de 320 dp
(340 dp hasta el 2026-12-30) y 130 % de la ficha apilada y los contrastes (calculados a mano,
sin herramienta).
