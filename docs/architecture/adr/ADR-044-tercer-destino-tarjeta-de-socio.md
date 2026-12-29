# ADR-044: Tarjeta de socio como tercer destino de primer nivel (amplía ADR-036)
- Status: Accepted (tres destinos y posición central del botón sustituidos por ADR-063)
- Date: 2026-12-11
- Depends on: ADR-004, ADR-015, ADR-025, ADR-036, ADR-041, ADR-042

## Context
Diseño aprobado ([screens/tarjeta-de-socio.md](../../design/screens/tarjeta-de-socio.md),
secciones 1, 5, 6 y 8; Approved 2026-12-11). Palabras del usuario: "Cuando se haga click debe
abrir una pantalla (no tiene por qué desaparecer la barra de navegación)", "A) El botón debe
de estar en el centro. Si se pulsa atrás debe ir a "Busqueda". La barra no debe hacer nada,
simplemente que quede marcado el icono." y "3. Sólo el botón central." Requisitos:
1. Botón circular en el centro de la barra, entre Búsqueda y Favoritos. Abre la pantalla
   "Tarjeta de socio" **con la barra visible**; solo el botón central queda marcado.
2. Tocar el botón estando ya en la tarjeta **no hace nada** (no hay lista que subir).
3. **Atrás** desde la tarjeta vuelve **siempre a Búsqueda**, también si se llegó desde
   Favoritos ("es la misma regla que ya tiene Favoritos").
4. "Nueva tarjeta" y la imagen ampliada son de **segundo nivel**, sin barra (como la ficha);
   atrás desde ellas vuelve a la tarjeta, no a Búsqueda.
5. Al cambiar de pestaña, Búsqueda y Favoritos conservan su estado "como hoy".
6. Rotación y plegado: se conserva la tarjeta que se ve y el nombre que se está editando.

ADR-036 (Accepted) decidió **una pila por pestaña** con la receta oficial "Multiple back
stacks" de Navigation 3 y **la barra dentro de cada raíz** (`TopLevelScaffold`, P2), con dos
destinos. Su requisito 5 ("volver a tocar la pestaña activa lleva su lista al principio")
no aplica a la tarjeta.

### Hechos verificados
- Los de ADR-036 (receta "Multiple back stacks": las entradas de una pila inactiva conservan
  ViewModel y estado guardable mientras su clave siga en su pila; "exit through home";
  `NavDisplay` no intercepta el atrás con una sola entrada visible), verificados el
  2026-12-09 en Navigation 3 1.2.2. No se han vuelto a consultar: la versión del proyecto no
  ha cambiado (`navigation3 = "1.2.2"` en `libs.versions.toml`, 2026-12-11).
- Código actual (`presentation/.../navigation/`, leído 2026-12-11): `AppNavigation` con
  `searchStack` y `favoritesStack`, `currentTab` (`TopLevelTab`, `rememberSaveable`),
  `goBack()` que en la raíz de una pestaña distinta de Búsqueda cambia a Búsqueda, y
  `NavDisplay(entries = searchEntries [+ favoritesEntries])`.

## Options considered

### Option A - Tercer destino de primer nivel con su propia pila (recomendada)
`TopLevelTab.MEMBER_CARDS` con raíz `MemberCards` y su `rememberNavBackStack`, decorada con
sus propios decoradores, igual que las otras dos. `NavDisplay` recibe las entradas de
Búsqueda y, si la activa no es Búsqueda, las de la pestaña activa detrás. "Nueva tarjeta"
(`NewMemberCard(sourceUri)`) y la imagen ampliada (`MemberCardImage(imagePath)`) se apilan en
la pila de la tarjeta.
- Pros: cumple los requisitos 1 a 6 con el mismo código que ya funciona: el atrás en la raíz
  va a Búsqueda (requisito 3) sin regla nueva; la tarjeta conserva su ViewModel al cambiar de
  pestaña (no se relee la base de datos ni se pierde la tarjeta visible); segundo nivel sin
  barra por construcción (P2 de ADR-036); pilas y pestaña guardadas ante rotación y cierre
  del proceso.
- Contras: `AppNavigation` pasa de dos a tres pilas; el botón central es un destino de
  primer nivel que no se dibuja como pestaña (lo resuelve la barra, ADR-045).

### Option B - Pantalla apilada sobre la pestaña actual (como la ficha), con barra
- Contras: atrás volvería a la pestaña de origen (Favoritos), contra el requisito 3; la barra
  tendría que aparecer en una entrada que no es raíz, contra P2 de ADR-036; la marca de
  seleccionado dependería de la pantalla de arriba.

### Option C - Capa fuera de la navegación (un indicador en `AppNavigation` que tapa el contenido)
- Contras: el atrás, la restauración tras el cierre del proceso y el segundo nivel ("Nueva
  tarjeta") habría que escribirlos a mano; se sale de Navigation 3.

## Recomendación del architect
**Opción A.** Es la extensión natural de ADR-036 (misma receta, mismas reglas) y cumple el
diseño sin código de navegación nuevo más allá de la tercera pila. Incertidumbre baja: la
receta ya se probó en el dispositivo con dos pestañas (paso F11).

Especificación: `navigation.md`, sección 6b.

## Decision
Opción A (Accepted, 2026-12-11). Palabras del usuario, transmitidas literalmente por la
sesión principal: "Recomendadas." y "Voy a salir y no voy a estar en media hora, desarrolla
todo para que pueda probar a la vuelta, no quiero que haya bloqueos".

"Tarjeta de socio" es el tercer destino de nivel superior (`TopLevelTab.MEMBER_CARDS`, en el
centro), con su propia pila y las claves `MemberCards`, `NewMemberCard(sourceUri)` y
`MemberCardImage(imagePath)`. Atrás en su raíz va a Búsqueda; el botón central no hace nada
si ya está activo; "Nueva tarjeta" y la imagen ampliada van sin barra. Amplía ADR-036 sin
sustituir su decisión (una pila por pestaña, barra en cada raíz); el fichero de ADR-036 no
se modifica.

## Consequences
- **Amplía ADR-036 sin sustituir su decisión** (una pila por pestaña; barra dentro de cada
  raíz). Cambia solo dos supuestos de su contexto: los destinos de primer nivel pasan de dos
  a tres, y volver a tocar el destino activo **no hace nada** en la tarjeta (en Búsqueda y
  Favoritos sigue llevando la lista al principio). Al aceptar, el índice indica "tercer
  destino añadido por ADR-044" en ADR-036 (como ADR-015 "ampliado por ADR-036"); el fichero
  de ADR-036 no se toca.
- **Claves nuevas:** `MemberCards` (raíz), `NewMemberCard(sourceUri: String)` y
  `MemberCardImage(imagePath: String)`. Argumentos de tipo simple (`String`), como `Detail`.
- **Atrás:** en `NewMemberCard` y `MemberCardImage`, quita la entrada (vuelve a la tarjeta);
  en la raíz `MemberCards`, la pestaña activa pasa a Búsqueda sin vaciar la pila de la
  tarjeta; en la raíz de Búsqueda, sale de la app (sin cambios).
- **Tras el cierre del proceso:** se restauran las tres pilas y la pestaña activa. La
  tarjeta lee de nuevo la última vista (ADR-041); "Nueva tarjeta" vuelve a preparar la
  imagen desde el URI de su clave (ADR-042); el nombre escrito se conserva
  (`rememberTextFieldState`, ADR-024).
- **Sin cambios en:** versiones y dependencias de navegación, transiciones (fundido por
  defecto y el mismo en el atrás predictivo), ADR-025 (sin `SavedStateHandle`).
- **Documentos al aceptar:** `navigation.md` (6b pasa a vigente), `conventions.md`
  (Navegación), `modules.md` (paquete `navigation`), `README.md`.
- **Developer:** paso M13 (y M14, imagen ampliada) de `ui-models.md`, 7.7.

## Sources
| Fuente | Dato verificado | Fecha de consulta |
|--------|-----------------|-------------------|
| [ADR-036](ADR-036-navegacion-con-pestanas.md), sección "Hechos verificados" | Receta "Multiple back stacks", `onPop`, atrás con una entrada (Navigation 3 1.2.2) | 2026-12-09 (no se repite) |
| Repositorio: `presentation/.../navigation/AppNavigation.kt`, `TopLevelTab.kt`, `AppNavKey.kt`, `gradle/libs.versions.toml` | Dos pilas, `goBack()`, `NavDisplay(entries = …)`; Navigation 3 1.2.2 | 2026-12-11 |
| [docs/design/screens/tarjeta-de-socio.md](../../design/screens/tarjeta-de-socio.md) | Requisitos 1 a 6 | 2026-12-11 |
