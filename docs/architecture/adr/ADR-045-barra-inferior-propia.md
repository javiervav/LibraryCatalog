# ADR-045: Barra inferior de tres elementos con componente propio
- Status: Accepted (tres elementos sustituidos por cuatro en ADR-063 y por cinco en ADR-073, que además limita el crecimiento de las etiquetas al 120 %)
- Date: 2026-12-11
- Depends on: ADR-002, ADR-004, ADR-013, ADR-036, ADR-044

## Context
Diseño aprobado ([visual-criteria.md](../../design/visual-criteria.md), sección 5, "Barra
inferior de tres elementos y botón de la tarjeta de socio"; Approved 2026-12-11) con la
altura **provisional**. Palabras del usuario: "2. Opción 3: Compacta con etiquetas pequeñas.
Antes de decidir, quiero probar y ver cómo se ve en el móvil". Requisitos:
1. Tres elementos en tercios iguales: Búsqueda, botón central, Favoritos.
2. **Opción 3 (provisional):** 64 dp de alto (sin contar el margen del sistema), icono y
   etiqueta de **11 sp** apilados, pastilla de **56 × 28 dp**. Tras probarla, el usuario
   puede pasar a la opción 1 (56 dp, solo iconos, pastilla de 64 × 32 dp) o a la 2 (56 dp,
   etiqueta solo en el destino activo, en fila) "sin tocar el resto". El diseño pide "la
   altura (64 dp) y el tamaño de la etiqueta (11 sp) como constantes fáciles de cambiar".
3. **Botón central:** círculo de 48 dp, `primary` con icono `barcode` en `onPrimary`, sin
   etiqueta ni pastilla; seleccionado con **anillo interior** (2 dp `primary` + 2 dp
   `onPrimary`); pulsado con capa del 10 % de `onPrimary`; no sobresale (8 dp arriba y abajo
   en 64 dp).
4. Colores sin cambios (contenedor `surfaceContainer`, pastilla `secondaryContainer`, icono
   `onSecondaryContainer`, etiqueta `onSurface` / `onSurfaceVariant`); área táctil ≥ 48 dp;
   con fuente grande las etiquetas y la barra crecen.
5. Descripción hablada mínima del botón central: "Tarjeta de socio" (Minor; el usuario pidió
   no diseñar para TalkBack).

Hoy `TopLevelScaffold` usa `NavigationBar` + `NavigationBarItem` de Material 3 (80 dp).

### Hechos verificados (2026-12-11)
- **Versión de Material 3 del proyecto:** la BOM `2026.12.00` fija `material3` **1.5.0** y
  `foundation` y `ui` 1.13.1 (POM de la BOM en el Maven de Google). 1.5.0 es la estable más
  reciente (18-11-2026; notas de versión).
- **`NavigationBar`** (código de `androidx-main`): altura con
  `.defaultMinSize(minHeight = NavigationBarHeight)`, que es
  `NavigationBarTokens.TallContainerHeight` (80 dp según el diseño; el valor numérico no se
  leyó en el código). Es un mínimo: no se puede bajar a 64 dp sin forzar un alto menor que
  el que esperan sus elementos.
- **`ShortNavigationBar` y `ShortNavigationBarItem`** (código de `androidx-main`): sin
  anotación experimental; altura con `.defaultMinSize(minHeight =
  NavigationBarTokens.ContainerHeight)`, y `ContainerHeight` = **64 dp** (tokens, "VERSION:
  41.1.19"); disposición por defecto `EqualWeight` (cada hijo, ancho / número de hijos); el
  contenido es `@Composable () -> Unit` sin restricción de tipo (se puede poner un
  composable propio en medio); `ShortNavigationBarItem(selected, onClick, icon, label, …,
  iconPosition, colors, …)`. Notas de versión: "Graduate experimental `WideNavigationRail`,
  `ShortNavigationBar` and `NavigationItem` APIs" en 1.4.0-alpha18 (estables desde 1.4.0).

### No verificado
- Que el código leído en `androidx-main` coincida con la etiqueta 1.5.0 (se asume: sin
  cambios en las notas de 1.5.0 sobre esta barra salvo colores de etiquetas horizontales).
- El tamaño de la pastilla de `ShortNavigationBarItem` (se asume 56 × 32 dp por los tokens
  de Material 3 Expressive; el diseño pide 56 × 28 dp).

## Options considered

### Option A - Componente propio en el paquete `navigation` (recomendada)
`AppBottomBar` (`internal`): `Surface` con `surfaceContainer`, una `Row` con
`windowInsetsPadding(NavigationBarDefaults.windowInsets)`, `heightIn(min = BottomBarHeight)` y
`selectableGroup()`, y tres huecos con `weight(1f)`. Cada pestaña: pastilla (`Box` de
`BottomBarIndicatorSize`, `secondaryContainer` si está seleccionada) con el icono de 24 dp, y
debajo la etiqueta (`Text` de `BottomBarLabelSize`, peso medio) si `BottomBarShowLabels`; el
hueco entero es `selectable(selected, role = Role.Tab, onClick)` con ondulación de Material 3
(`ripple()`). Botón central: `Surface(onClick, shape = CircleShape)` de 48 dp con el anillo
(`border` interior) si está seleccionado, `contentDescription` y `selected` en la semántica.
Constantes en un único fichero (`navigation/BottomBarDefaults.kt`, `internal`):

| Constante | Opción 3 (provisional) | Opción 1 |
|-----------|------------------------|----------|
| `BottomBarHeight` | 64.dp | 56.dp |
| `BottomBarShowLabels` | true | false |
| `BottomBarLabelSize` | 11.sp | (sin uso) |
| `BottomBarIndicatorSize` | 56 × 28 dp | 64 × 32 dp |
| `BottomBarCenterButtonSize` | 48.dp | 48.dp |

La `Row` usa `heightIn(min = …)` y no `height` para crecer con la etiqueta cuando la fuente
es grande (requisito 4).
- Pros: cumple el diseño al dp (pastilla de 28 dp); pasar a la opción 1 es cambiar
  constantes en un fichero; la opción 2 sería un cambio pequeño en el mismo fichero; sin
  dependencias nuevas (Foundation y Material 3 ya están).
- Contras: unas 100 líneas propias; hay que replicar lo que hace el componente estándar
  (semántica de pestaña, ondulación, márgenes del sistema); la pastilla no tendrá la
  animación de expansión de Material 3 (el diseño no la pide).

### Option B - `ShortNavigationBar` de Material 3 1.5.0 + botón central propio
Dos `ShortNavigationBarItem` (etiqueta con estilo de 11 sp propio) y el círculo propio como
hijo central.
- Pros: componente estándar y estable; 64 dp es justo su altura (la opción 3 coincide con la
  barra corta de Material 3 Expressive); semántica, ondulación y animación de serie.
- Contras: **altura mínima fija de 64 dp** (tokens): las opciones 1 y 2 (56 dp) exigirían
  sustituirla por un componente propio; la pastilla sería de 32 dp, no de 28 (desviación del
  diseño aprobado a confirmar con el designer); la altura no queda como constante.

### Option C - `NavigationBar` actual con la altura forzada
- Contras: su altura mínima es 80 dp y sus elementos se colocan para esa altura; forzarla
  es un uso no previsto (recortes o desplazamientos no verificados). Descartable.

## Recomendación del architect
**Opción A**, porque es la única que deja la altura y la etiqueta como constantes y permite
probar la opción 3 y cambiar a la 1 sin rehacer la barra, que es lo que pidió el usuario
("quiero probar"). La incertidumbre es visual: que la barra propia se vea y responda igual
que la estándar (ondulación, márgenes, lectura de pestañas); se comprueba en el
dispositivo (paso M9). Si el usuario prefiere lo estándar y da por buena la opción 3, la B es
razonable, aceptando la pastilla de 32 dp y que volver a 56 dp obligaría a cambiar de
componente.

Recomendación de tareas: la barra va en **su propio paso** (M9), antes de la navegación
(M13), para que su revisión sea aislada y un cambio posterior de altura sea un commit de
constantes en un fichero.

## Decision
Opción A (Accepted, 2026-12-11). Palabras del usuario, transmitidas literalmente por la
sesión principal: "Recomendadas." y "Voy a salir y no voy a estar en media hora, desarrolla
todo para que pueda probar a la vuelta, no quiero que haya bloqueos".

Componente propio `AppBottomBar` (`internal`, paquete `navigation`), con altura, etiquetas,
tamaño de etiqueta, pastilla y botón central en constantes de
`navigation/BottomBarDefaults.kt` (valores de la opción 3 del diseño, provisionales: 64 dp,
11 sp, 56 × 28 dp, 48 dp). La barra va en su propio paso (M9). Un cambio posterior de altura
tras la prueba del usuario es un commit de constantes, sin ADR nuevo, salvo que cambie de
componente.

## Consequences
- `TopLevelScaffold` deja de usar `NavigationBar`/`NavigationBarItem` y usa `AppBottomBar`.
  ADR-036 no cambia (la barra sigue dentro de cada raíz); cambia `navigation.md` (6.3) y la
  regla de `conventions.md` que cita el componente.
- **Sin dependencias ni versiones nuevas.**
- **Cambio de altura tras la prueba del usuario:** un commit que solo cambia los valores de
  `BottomBarDefaults.kt` (opción 1) o ese fichero y `AppBottomBar` (opción 2). Es un cambio de
  diseño (decisión del usuario), no de arquitectura: no necesita ADR.
- **Documentos al aceptar:** `navigation.md` (6.3 y 6b), `conventions.md` (Navegación),
  `ui-models.md` (7.7, M9 y M13).

## Sources
| Fuente | Dato verificado | Fecha de consulta |
|--------|-----------------|-------------------|
| https://dl.google.com/android/maven2/androidx/compose/compose-bom/2026.12.00/compose-bom-2026.12.00.pom | `material3` 1.5.0; `foundation` y `ui` 1.13.1 | 2026-12-11 |
| https://developer.android.com/jetpack/androidx/releases/compose-material3 | 1.5.0 estable (18-11-2026); `ShortNavigationBar` graduada en 1.4.0-alpha18 | 2026-12-11 |
| https://github.com/androidx/androidx, `compose/material3/material3/src/commonMain/kotlin/androidx/compose/material3/ShortNavigationBar.kt` (rama `androidx-main`) | Firmas, `defaultMinSize(minHeight = ContainerHeight)`, `EqualWeight`, contenido libre, sin anotación experimental | 2026-12-11 |
| https://github.com/androidx/androidx, `…/material3/tokens/NavigationBarTokens.kt` (rama `androidx-main`) | `ContainerHeight` = 64 dp; `ItemIconSize` = 24 dp | 2026-12-11 |
| https://github.com/androidx/androidx, `…/material3/NavigationBar.kt` (rama `androidx-main`) | `NavigationBar` con `defaultMinSize(minHeight = NavigationBarHeight)` = `TallContainerHeight`; no está obsoleto | 2026-12-11 |
| Repositorio: `presentation/.../navigation/TopLevelScaffold.kt` | Barra actual con `NavigationBar` y colores del diseño | 2026-12-11 |
