# Favoritos: modo "Mover" para ordenar (sustituye al arrastre)

Estado: **Approved (2026-12-24)**. Variante **M1**, modo "Mover" con botones que se repiten al
mantener pulsados. Palabras del usuario, transmitidas literalmente por la sesión principal:
"Apruebo M1 con las otras dos recomendaciones". Es decir, se aprueban las tres decisiones de la
sección 2 con la recomendación del designer. Este documento es el **diseño vigente** del orden de
la lista de Favoritos; sustituye al reordenado por pulsación larga y arrastre
([favoritos.md](favoritos.md), antigua sección 12). Mockup:
[favoritos-orden-alternativas.html](../mockups/favoritos-orden-alternativas.html) (M1a y M1b son
las pantallas vigentes; el resto del mockup es registro de lo descartado).

Origen, palabras del usuario transmitidas por la sesión principal: "Quiero modificar la
funcionalidad de ordenar la lista de favoritos, no funciona bien. Dame otras opciones". Al
preguntarle qué falla: "Arrastrar es incómodo". Tras la primera propuesta: "Me gusta la opción A,
pero no con un bottom sheet. Si quiero bajar un elemento 5 posiciones, es muy lento. Dame otra
alternativa similar".

Qué es vigente y qué no:
- **Vigente:** M1 (sección 1), las decisiones de la sección 2 y los textos de la sección 3.
- **Descartado (solo registro, sección 5):** M2 (marcar y colocar), M3 (saltos fijos), la A con
  hoja inferior, B (modo "Ordenar" con asas), C (selector automático) y D (A + C). No hay selector
  de orden por Título ni por Signatura.

**Lista compacta (Approved, 2026-12-28; [favoritos-cuadricula.md](favoritos-cuadricula.md)).**
El usuario pidió no cambiar "Mover": el comportamiento es el mismo. Solo cambia el aspecto: la
"tarjeta" de este documento es ahora una fila de unos 80 dp, sin corazón; el botón de
disponibilidad se oculta en el modo y conserva su hueco; se ven unas 7 filas. Las menciones al
corazón, a la altura de 176 dp y a "unas 2 o 3 tarjetas" quedan sin efecto.

## 1. Diseño vigente: modo "Mover" (M1)

### 1.1 Entrada y estructura
- **Entrada:** pulsación larga sobre el **cuerpo de la tarjeta** (la misma zona que tenía el
  arrastre: fuera del corazón y del icono de actualizar; la portada cuenta como cuerpo). Sin
  arrastre, sin asas y sin icono nuevo en la barra superior de la lista.
- **Barra superior contextual** (sustituye a la de "Favoritos" mientras dura el modo): X "Cancelar"
  a la izquierda, título "Mover favorito" y acción de texto "Listo" a la derecha.
- **Tarjeta marcada:** fondo `secondaryContainer` y contorno de 3 dp `primary` (no se usa solo el
  color: el contorno la distingue). Es la tarjeta que se mueve; las demás no cambian.
- **Barra inferior fija de 64 dp** con cuatro botones tonales: Al principio, Subir, Bajar, Al
  final (icono y etiqueta). Sustituye a la barra de navegación mientras dura el modo (que mide lo
  mismo); la barra de navegación se oculta.
  Los botones miden 52 dp de alto dentro de la barra (esquina de 16 dp, 8 dp entre ellos),
  `secondaryContainer` / `onSecondaryContainer`, etiqueta labelMedium (12 sp).
- **Entrar y salir:** el cambio de barras es instantáneo, sin fundido (ADR-056).
- **Lista:** se desplaza sola para que la tarjeta marcada no salga de la vista tras cada
  movimiento; las demás se recolocan en unos 100 ms. Cada movimiento es visual hasta que se sale
  (ver 1.3).
- **Durante el modo:** el corazón, el icono de actualizar y abrir la ficha no responden (los iconos
  se quitan de las tarjetas para que no se pulsen por error). No se pide nada a la red. Cambiar de
  pestaña no es posible (la barra de navegación no se ve). Los favoritos nuevos siguen entrando
  arriba (no se pueden añadir desde esta pantalla). Rotar conserva el modo (estado de la UI;
  Minor).
- **Alto de la tarjeta** de ejemplo: unos 176 dp (cálculo a mano, sin medir). Con la barra
  contextual y la inferior se ven unas 2 o 3 tarjetas (sin medir).

### 1.2 Mantener pulsado
Un toque en Subir o Bajar mueve 1 posición. Al mantener: a los 0,4 s empieza a repetir (unas 3
posiciones por segundo) y a 1 s acelera (unas 8). Se detiene al soltar o al llegar al extremo.
Cifras propuestas, **sin probar en el dispositivo**; se ajustan al probar (Minor). "Al principio"
y "Al final" mueven de una vez y no se repiten.

Pasos para el usuario: 1 posición: pulsación larga, Subir, Listo (3). 5 posiciones: pulsación
larga, mantener Bajar unos 2 s, Listo (3; con 5 toques, 7). 20 posiciones: mantener unos 4 s
(hay que parar a tiempo; si el destino es un extremo, Al principio o Al final: 3 pasos). Si te
pasas, el botón contrario lo corrige.

### 1.3 Salir y cancelar (decisión 3)
- **"Listo" y atrás** (botón o gesto del sistema) hacen lo mismo: conservan lo hecho y **guardan
  una sola vez**, al salir. La barra de navegación vuelve y la lista conserva su posición.
- **La X** descarta todo lo hecho dentro del modo y deja el orden de antes de entrar.
- Si no se ha movido nada, salir de cualquier forma no cambia ni guarda nada.
- Un atrás accidental no pierde trabajo (por eso atrás es "Listo" y no "Cancelar").
- Sin deshacer global: la X del modo es la vía de cancelar (decisión vigente de la sección 12
  anterior, sin deshacer).

### 1.4 Estados
| Estado | Qué se ve |
|--------|-----------|
| Ideal (M1a) | Modo con la tarjeta marcada en medio; cuatro botones activos |
| Primera tarjeta (M1b) | Al principio y Subir al 38 % de opacidad y sin respuesta; Bajar y Al final activos |
| Última tarjeta | Bajar y Al final al 38 % y sin respuesta |
| Cargando (esqueleto) | Sin entrada al modo (la pulsación larga no hace nada) |
| Vacío | Sin entrada al modo |
| Un solo favorito | La pulsación larga no hace nada (sin marca ni háptico) |
| Error | No hay petición, no hay error propio; los fallos de la base de datos no se diseñan (contracts.md, 3b) |
| Comprobación en curso (un bloque) | No impide entrar; el resultado viaja con su tarjeta |
| Movimiento reducido | La tarjeta salta a su sitio sin desplazamiento animado |

Si se mantiene un botón hasta el extremo, la repetición se para sola y los botones imposibles pasan
al 38 %. Respuesta háptica breve al entrar en el modo y al llegar a un extremo (Minor; su soporte
no está verificado).

### 1.5 Accesibilidad (Minor, decisión del designer)
- La tarjeta mantiene **cuatro acciones personalizadas** (Mover al principio / Subir / Bajar /
  Mover al final) que mueven y guardan sin entrar en el modo, así que con TalkBack no hace falta
  mantener pulsado. La tarjeta declara la etiqueta de pulsación larga "Mover favorito".
- Dentro del modo los botones son botones normales: cada doble toque mueve 1, sin repetición al
  mantener. Foco en la tarjeta marcada al entrar y al salir.
- Anuncio cortés al mover, sin repetirse durante la repetición: solo al soltar o cada 1 s,
  "{título}, posición 6 de 12". La X se lee "Cancelar".
- Botones de 52 dp de alto dentro de la barra de 64 dp (mínimo 48). Con fuente al 200 % las
  etiquetas pueden pasar a dos líneas y la barra crece; nada se corta.
- Contraste (aproximación a mano, sin herramienta): los pares son los de visual-criteria.md; el
  contorno `primary` sobre `surface` ronda los 5,6:1 (aproximación). Sin colores nuevos.

### 1.6 Coste visual
Barra inferior de 64 dp y barra superior contextual, solo mientras dura el modo. Cero en la lista
normal.

## 2. Decisiones del usuario (2026-12-24)

Palabras del usuario: "Apruebo M1 con las otras dos recomendaciones".

| # | Decisión | Resultado |
|---|----------|-----------|
| 1 | Qué variante sustituye al arrastre | **M1**, modo "Mover" con botones repetibles. M2, M3 y A con hoja, descartadas |
| 2 | Selector automático (Mi orden, Título, Signatura) | **No por ahora**: sin icono nuevo en la barra superior y sin ajuste que guardar. Se puede añadir después sin tocar M1 |
| 3 | Qué hace atrás dentro del modo | **Atrás = Listo** (conserva y guarda); la **X cancela** |

## 3. Textos

| Elemento | Texto |
|----------|-------|
| Título del modo | Mover favorito |
| X (descripción) | Cancelar |
| Acción de la barra superior | Listo |
| Botones | Al principio / Subir / Bajar / Al final |
| Etiqueta de la pulsación larga (no visible) | Mover favorito |
| Acciones personalizadas de la tarjeta (no visibles) | Mover al principio / Subir / Bajar / Mover al final |
| Anuncio (no visible) | {título}, posición {n} de {m} |

Sin pistas visibles del gesto (se sigue sin descubrir solo, consecuencia asumida como antes).

## 4. Cambios en otros documentos (aplicados el 2026-12-24)

Aprobados con las palabras del usuario de arriba y aplicados en cada documento, que siguen
Approved.

| Documento | Cambio |
|-----------|--------|
| favoritos.md, sección 12 | Sustituida: "Reordenar favoritos con el modo Mover" (la sección de arrastre queda retirada) |
| favoritos.md, sección 3 | "Orden de la lista" y el párrafo de la pulsación larga de la tarjeta apuntan al modo Mover |
| favoritos.md, secciones 7 y 8 | Interacción "Pulsación larga": entra en el modo; "Selector de orden" fuera de la v1 |
| favoritos.md, barra superior | Barra contextual del modo; barra de navegación oculta mientras dura |
| experience.md, "Sensación de uso" | La línea de reordenar describe el modo Mover |
| visual-criteria.md, 5 y 6 | Componentes del modo (barra contextual, tarjeta marcada, barra inferior) y movimiento (sin levantar ni hueco discontinuo) |
| README.md y mockups | Estado Approved |
| Spec (docs/product/spec.md, línea 54) | **No la toca el designer** (propiedad del usuario). Texto propuesto: "Se puede mover un favorito con una pulsación larga, que abre un modo con botones para subirlo, bajarlo, llevarlo al principio o al final; el orden se guarda y los nuevos entran arriba." |

Iconos de Material Icons (Apache 2.0) que habría que acreditar en `THIRD_PARTY_NOTICES.md`:
vertical_align_top, vertical_align_bottom, arrow_upward, arrow_downward, close. Preguntas para el
architect en [../../open-questions.md](../../open-questions.md).

## 5. Registro de lo descartado (histórico)

Conservado para saber por qué no se eligió. Nada de esto está vigente. El mockup lo sigue
mostrando con sus etiquetas originales.

### Segunda ronda (2026-12-24)
Criterio del usuario: sin hoja y pocos toques para mover 5 posiciones.

| Criterio | **M1 repetibles (elegida)** | M2 marcar y colocar (descartada) | M3 saltos fijos (descartada) |
|----------|-----------------------------|----------------------------------|------------------------------|
| Qué es | Modo con barra de 4 botones; mantener repite | Pulsación larga marca; botones "Colocar aquí" entre tarjetas | Como M1 con seis botones (Subir 5, Subir 1, Bajar 5, Bajar 1, principio, final), barra de 112 dp |
| Mover 1 | 3 pasos | 3 pasos | 3 pasos |
| Mover 5 | 3 pasos (7 con toques) | 4 pasos | 3 pasos |
| Mover 20 | Mantener ~4 s, exige parar a tiempo | 6 a 10 pasos, sin precisión | 6 pasos |
| Coste en pantalla en el modo | Barra 64 dp | Aviso y botones entre tarjetas | Barra 112 dp |

M2 es mejor para distancias largas (se ve el hueco antes de tocar) pero peor para mover 1 y pierde
de vista la tarjeta marcada; M3 es la más simple de leer con TalkBack pero ocupa 48 dp más y cuesta
más toques en 20. El 5 de M3 era una elección del designer a partir del ejemplo del usuario, no un
dato. **Si M1 resultara impreciso al probarlo en el dispositivo, M3 es el respaldo** (comparten
pantalla y se puede cambiar un botón por otro sin rehacer el modo); decidirlo sería un cambio de
diseño y lo aprobaría el usuario.

### Primera ronda (2026-12-24)
Hipótesis del designer, sin verificar, de por qué arrastrar es incómodo: tarjeta alta (unas 3 en
pantalla, dependencia del autodesplazamiento), pulsación larga no descubrible que compite con el
desplazamiento, y dedo apoyado todo el recorrido.

- **A. Menú "Mover" en una hoja inferior** (cuatro acciones de 56 dp). **Descartada por el usuario:**
  "no con un bottom sheet; si quiero bajar un elemento 5 posiciones, es muy lento" (hay que reabrir
  la hoja cada vez). M1 es su sucesora.
- **B. Modo "Ordenar" con filas compactas y asas.** No elegida: sigue siendo arrastrar y añade una
  disposición nueva.
- **C. Selector de orden automático** (Mi orden, Título, Signatura). No elegida (decisión 2: no por
  ahora). Reglas propuestas entonces, solo como registro: título por orden alfabético del
  idioma sin distinguir mayúsculas ni acentos; signatura como texto del primer bloque, sin
  signatura al final. Podría añadirse más adelante; llevaría un icono en la barra superior, un
  ajuste que guardar y su diseño aprobado aparte.
- **D. A + C.** No elegida, por lo anterior.

### Ideas descartadas sin mockup
- Botones de subir y bajar en cada tarjeta: más alto, más toques accidentales, mueven solo 1.
- "Mover a la posición número…" con un diálogo: exige teclear y recordar la posición.
- "Mover después de…" con una lista de títulos: añade una pantalla de selección.
- Mantener el arrastre como complemento: dobla el mantenimiento y vuelve el conflicto de la
  pulsación larga.

## 6. Qué no está verificado
- Los tiempos de repetición (0,4 s, 3 y 8 por segundo, 1 s) y la altura real de las tarjetas.
- Que se pueda mover y desplazar la lista unas 8 veces por segundo sin saltos (pregunta para el
  architect).
- Háptico y "reducir animaciones" (lo comprobará el architect al implementar).
- Contrastes (a mano, sin herramienta).
- Guardar solo al salir frente a guardar cada paso con la X que restaura el orden inicial: lo
  decide el architect (open-questions.md); el diseño exige que la X deje el orden de antes y que
  el guardado final sea uno solo.
