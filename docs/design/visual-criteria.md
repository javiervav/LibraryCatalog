# Criterios visuales

Estado: Approved (2026-12-07). Revisadas la sección 6 (movimiento) y la 8
(docs/open-questions.md, entradas 17, 21 y 23-24) y aprobadas de nuevo por el usuario el
2026-12-07. Paleta azul profundo y fondo blanco. El contraste de los colores
no está verificado con herramienta: se comprobará al implementar. El HTML de los mockups
es una aproximación web, no una especificación nativa de Material 3.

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

### Disponibilidad

- **Disponible:** verde (provisional #1B6D2F claro / #7FDA8E oscuro) + icono de check
  + texto "Disponible".
- **No disponible:** tono neutro (onSurfaceVariant) + icono de círculo con raya
  + texto "No disponible". No se usa rojo: no es un error, es un estado normal.
- **Prestado hasta una fecha / otro motivo (ficha):** mismo estilo que "No disponible",
  con el motivo en texto.
- El rojo (`error`) se reserva para fallos de la app.

## 2. Tipografía

- Fuente del sistema (sin fuentes añadidas, sin dependencias nuevas).
- Escala de Material 3:
  - Título de la ficha: headlineSmall.
  - Título del resultado: titleMedium, máximo 2 líneas con elipsis.
  - Autor y año: bodyMedium en onSurfaceVariant.
  - Etiquetas de estado y signatura: labelLarge.
  - Resumen: bodyLarge, interlineado cómodo.
- Debe verse bien hasta el 200 % de tamaño de fuente: nada se corta, el texto pasa a más
  líneas.
- La signatura (ej. "N RUSH qui") se muestra en un estilo destacado y sin partir si es
  posible, porque la persona la copia o la memoriza para buscar en la estantería.

## 3. Forma

- Esquinas muy redondeadas (aspecto moderno): campo de búsqueda en forma de píldora
  (totalmente redondeado); tarjetas y contenedores de 16 dp; botones y chips de 12 dp
  o totalmente redondeados según componente M3.
- Sin bordes salvo `outline` donde sea necesario para distinguir un campo.
- Superficies tonales en lugar de sombras.

## 4. Espaciado

- Cuadrícula de 8 dp (4 dp para ajustes finos).
- Margen lateral de pantalla: 16 dp en móvil.
- Separación entre resultados: 8 dp; relleno interior de tarjeta: 16 dp.
- Áreas táctiles de al menos 48 × 48 dp.

## 5. Componentes Material 3 previstos

- Barra de búsqueda (SearchBar / campo de texto con forma de píldora).
- Top app bar pequeña en la ficha, con atrás y el título al desplazar (el título del libro
  puede ser largo y va en el cuerpo, no en una barra grande).
- Tarjetas tonales para resultados y para cada ejemplar.
- Esqueletos de carga (primera búsqueda y ficha): bloques de esquina redondeada en un tono
  ligeramente más oscuro que la tarjeta (claro #D6DCE6, oscuro #2C323A, provisionales), con
  brillo suave (#E3E8EF / #383F48). Reproducen la forma real de tarjetas y cabecera.
- Indicador de progreso circular pequeño al cargar más resultados.
- Snackbar y botones tonales o de texto para "Reintentar".
- Chips o etiquetas pequeñas para la disponibilidad.

## 6. Movimiento

- Transición entre resultado y ficha: la que ofrece por defecto la navegación (Navigation 3),
  sin transición de contenedor propia (decidido el 2026-12-07, pregunta 17(b)). No se
  diseña movimiento propio para ella.
- Atrás predictivo de Android cuando el sistema lo ofrezca.
- Respetar "reducir animaciones" del sistema: esqueletos sin brillo. Si la transición por
  defecto lo respeta no está verificado; el architect lo comprobará al implementar.
- Esqueletos: brillo de unos 1,4 s en bucle, sin parada, hasta que llega la respuesta o el
  error. Los esqueletos se ocultan a los lectores de pantalla y se anuncia el estado de
  carga en su lugar.

## 7. Accesibilidad

- Contraste mínimo 4,5:1 para texto y 3:1 para iconos y bordes, en claro y oscuro (por
  verificar).
- Nunca información solo por color.
- Todos los elementos interactivos con descripción para TalkBack; los resultados se leen
  como una unidad (título, autor, año, disponibilidad).
- Orden de foco lógico: búsqueda, resultados, cargar más.
- Mensajes de carga y error anunciados al lector de pantalla.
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
