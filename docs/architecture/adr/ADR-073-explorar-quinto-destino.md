# ADR-073: Explorar como quinto destino y tope de letra en la barra
- Status: Accepted
- Date: 2026-12-30
- Depends on: ADR-036, ADR-045, ADR-063, ADR-067

## Context
El usuario decidió ("sí a las tres.") que Explorar sea la quinta entrada de la barra y que sus etiquetas crezcan
como máximo hasta el 120 % de fuente. Las dos cosas van juntas: con cinco huecos de unos 68 dp, "Novedades" no cabe
con letra más grande (cálculo a mano del designer).

Choca con dos ADR Accepted: ADR-063 fija cuatro destinos, con Novedades en segundo lugar, y ADR-045 dice que las
etiquetas crecen con la fuente. No se pueden editar.

En el código (2026-12-30), la barra reparte el ancho entre los elementos de `TopLevelTab`, y las reglas de atrás, de
toque y de conservación ya valen para cualquier pestaña nueva. La etiqueta mide 11 sp, sin tope.

## Options considered
### Option A - Quinto destino con su pila, y tope aplicado dentro de la barra (recomendada)
`TopLevelTab.EXPLORE`, segundo en la barra, con su propia pila. `AppBottomBar` limita la escala de fuente de su
contenido a 1,2 con una constante de `BottomBarDefaults.kt`.
- Pros: misma receta que Novedades; las pantallas no se enteran; el tope no afecta al resto de la app.
- Cons: cinco pilas; la barra queda llena; quien usa letra muy grande verá estas etiquetas más pequeñas.
- Impact: sustituye en parte a ADR-063 (número y posición) y a ADR-045 (crecimiento de las etiquetas).

### Option B - Quinto destino, con las etiquetas en dp
- Pros: siempre caben.
- Cons: dejan de crecer del todo, también hasta el 120 % que pide el diseño.

### Option C - Explorar dentro de Búsqueda
- Pros: no toca la barra.
- Cons: contradice la decisión del usuario.

## Recomendación del architect
**Opción A.** Incertidumbre baja en la navegación. Falta ver en el móvil si las cinco etiquetas caben con la letra al
120 % o más.

## Decision
**Opción A.** Aceptada por el usuario el 2026-12-30: "acepto ADR-071, ADR-072 y ADR-073", respuesta literal a la
pregunta de la sesión principal, que la transmite.

## Consequences
- Orden: Búsqueda, Explorar, Tarjeta de socio, Novedades y Favoritos. El botón redondo vuelve al centro.
- ADR-036 no cambia: una pila por pestaña y la barra dentro de cada raíz.
- La barra del modo "Mover" de Favoritos no cambia: el tope es solo de la barra de navegación.
- **No cabe un sexto destino.** Préstamos y renovación necesitarán otro sitio.
- Se actualizan las líneas de estado de ADR-045 y ADR-063; `navigation.md`, 6e, queda vigente.
- Sin dependencias ni versiones nuevas. Paso E5 de `ui-models.md`, 7.18.

## Sources
| Fuente | Dato | Fecha |
|--------|------|-------|
| `AppNavigation.kt`, `AppBottomBar.kt`, `TabNavigation.kt`, `BottomBarDefaults.kt` | Pilas, huecos iguales, reglas de atrás y toque, etiqueta de 11 sp | 2026-12-30 |
| [explorar.md](../../design/screens/explorar.md), sección 5 | Orden, tope del 120 % y medidas. El máximo de cinco destinos de Material 3 lo aporta el designer; la página oficial no se pudo leer | 2026-12-30 |
| https://developer.android.com/reference/kotlin/androidx/compose/ui/unit/Density | `fontScale` forma parte de `Density`. Que se pueda sustituir `LocalDensity` solo para la barra es conocimiento previo; lo confirma la compilación de E5 | 2026-12-30 |
