# Obras de un autor

**Cambio de textos (2026-12-29)**, palabras del usuario, transmitidas por la sesión principal:
"sí, \"Autores\" y \"Obras de Jeph Loeb\"" (título de la sección y filas) y "acepto ADR-068 y las
recomendadas" (texto de la lista vacía). El fichero conserva su nombre.

Estado: **Approved** (2026-12-29). Palabras del usuario, transmitidas por la sesión principal:
"apruebo el diseño sin número de obras", corregido acto seguido con "Quiero el número de obras" y,
sobre qué número mostrar, "sí, usa el número real". Queda pendiente integrarlo en
[ficha.md](ficha.md), experience.md y visual-criteria.md (sección 9).

**Cambio del 2026-12-29 tras probarlo** (palabras del usuario, transmitidas por la sesión
principal): "Quiero cambiar una cosa: Que cuando hago click sobre ver las obras de algún autor, que
aparezcan todas, incluída la actual." La lista incluye la obra de origen y el número la cuenta.

Mockup: [mas-de-este-autor.html](../mockups/mas-de-este-autor.html)

Palabras del usuario, transmitidas por la sesión principal: "Vamos con la funcionalidad que
comentabas de \"Más de este autor\"" y, tras la propuesta, "sí, pásaselo al designer y que me
enseñe un boceto".

## Decisiones del usuario (2026-12-29)

Decisiones sobre puntos concretos; la aprobación del conjunto está en la cabecera.

| Punto | Palabras del usuario | Qué queda |
|---|---|---|
| Cómo se entra | "F2, pero quiero situarlo bajo el apartado de Datos." | Sección de filas en la ficha |
| Posición | "Ese apartado tiene que ir al final de la ficha (también después del resumen)." | Última sección de la ficha |
| Cuántos autores | "Quiero que se muestren todos." | Una fila por autor, sin máximo ni "Ver más autores" |
| Nombre | "sí, \"Autores\" y \"Obras de Jeph Loeb\"" (sustituye a "\"Más de Jeph Loeb\"") | Sección "Autores"; las filas dicen "Obras de {Nombre Apellido}", sin fechas |
| La obra de la que se viene | "que aparezcan todas, incluída la actual." (sustituye a "quítala de la lista.") | Se muestra en la lista como una más |
| Autor sin más obras | Preguntó "Es posible saber si tiene más obras? Si no tiene más, ya no se mostraría el link"; al ver el coste (una búsqueda por autor), "sí, sin comprobación" | Las filas salen siempre y el catálogo solo se consulta al tocar. Si el autor no tiene más, la lista muestra solo la obra de origen |
| Número de obras | "Quiero el número de obras"; "sí, usa el número real" | "{N} obras" sobre la lista (sección 4) |

Descartadas, solo como registro: F1, filas entre la cabecera y los ejemplares (baja la signatura y
la sala), y F3, el nombre de la cabecera como enlace (área táctil menor de 48 dp y cuesta
descubrirlo).

## 1. Propósito
Desde la ficha, ver las obras de un mismo autor en la Biblioteca González Garcés, sin
escribir nada, y abrir la ficha de cualquiera.

## 2. Posición en la ficha

Orden: cabecera, "Dónde encontrarlo", "Datos", "Resumen", **"Autores"**.

- Es siempre la última sección, falten o no "Datos" y "Resumen".
- Para ver las filas hay que desplazar cuando la ficha no cabe en pantalla.
- Al desplegar el resumen con "Leer más", la sección baja con él.

## 3. Ficha: filas de autor

- Título de sección "Autores" y un grupo tonal (`surfaceContainer`, esquina de 16 dp)
  con una fila por autor, separadas por un divisor `outlineVariant`. Fila: "Obras de {nombre}"
  (bodyLarge, `onSurface`) y cheurón a la derecha (decorativo, `onSurfaceVariant`). Alto mínimo
  56 dp; toda la fila se toca.
- **Autores:** en el orden en que los da el catálogo. Incluye traductores, coloristas y otros
  colaboradores, sin distinguirlos (no está comprobado que la ficha permita saber el papel).
- **Se muestran todos** (decisión del usuario), sin máximo ni plegado.
- **Sin autor, o autor sin enlace en el catálogo:** no hay fila ni hueco (principio 7). Sin
  ninguno, no aparece la sección.
- **Sin comprobación previa** (decisión del usuario): la fila está siempre, tenga o no el autor
  otras obras.
- La sección se muestra también si la obra no tiene ejemplares en la biblioteca. No aparece en
  los errores de la ficha ni en "Ya no está en el catálogo". El esqueleto de la ficha no la
  reserva.

### Nombre del autor
El catálogo lo da como "Apellido, Nombre (año- )". En las filas y en el título de la lista se
muestra "Nombre Apellido", sin fechas ("Loeb, Jeph (1958- )" es "Jeph Loeb"). Regla: se quita el
paréntesis final; si queda exactamente una coma, se intercambian las dos partes; en cualquier
otro caso se muestra tal cual (entidades, seudónimos). La cabecera de la ficha no cambia. Es una
excepción a "el contenido del catálogo se muestra tal como lo devuelve la fuente". Riesgo: dos
autores con el mismo nombre quedan iguales a la vista, y en nombres de algunas culturas el
intercambio puede dar un orden raro.

## 4. Lista de obras del autor

Pantalla de segundo nivel: sin barra inferior, como la ficha.

De arriba abajo:
1. Barra superior con atrás y el título **"{nombre}"** (1 línea, elipsis).
2. Número de obras, "{N} obras" ("1 obra"), en bodyMedium y `onSurfaceVariant`. Se desplaza con
   la lista.
3. Tarjetas iguales que las de búsqueda: portada de 64 × 96 dp, título (2 líneas), año y
   disponibilidad. **Sin línea de autor** (es el de la pantalla; si el título del catálogo trae
   " / autores", se ve igual que en la búsqueda). Sin icono de favorito.
4. Pie de lista: carga de más resultados o error con "Reintentar", como en la búsqueda.

- Obras de la Biblioteca González Garcés, de cualquier tipo (libro, cómic, película).
- **La obra de la que se viene se muestra** (decisión del usuario), en el lugar que le toque por
  el orden del catálogo, con la misma tarjeta y sin marca que la distinga. Otras ediciones de la
  misma obra aparecen como fichas distintas.
- Si la obra de origen no tiene ejemplares en la Biblioteca González Garcés, no está en la lista
  (la lista es de obras de esa biblioteca).
- **Número real** (decisión del usuario): las obras que hay en la lista, incluida la de origen.
  No es el total que anuncia la web (en la prueba con un autor, 16 anunciados y 13 en la página,
  sin página siguiente).
- **Si la lista llega por partes** (más de 20): mientras quedan partes por cargar se muestra el que
  anuncia la web y se corrige al número real al llegar al final. Si falla la carga de una parte,
  se mantiene el anunciado.
- Sin número mientras carga, en los errores a pantalla completa y con la lista vacía (no hay
  "0 obras").
- Orden: el que dé el catálogo; no se promete ordenar por año (pendiente del architect).

## 5. Estados de la lista

| # | Estado | Qué ve la persona | Mockup |
|---|--------|-------------------|--------|
| 1 | Ideal | Título y tarjetas | Pantalla 2 de arriba, L7 |
| 2 | Cargando | Título y 5 tarjetas fantasma como las de búsqueda, con brillo (sin él con "reducir animaciones") | L2 |
| 3 | Cargando más | Indicador circular bajo la última tarjeta | |
| 4 | Error al cargar más | Lo cargado se conserva; aviso y "Reintentar" al final | L6 |
| 5 | Sin conexión | "Sin conexión", texto y "Reintentar" | L3 |
| 6 | Error del servicio | "El catálogo no responde", texto y "Reintentar" | L4 |
| 7 | Lista vacía | Icono de libro y "No hay obras de {nombre} en la biblioteca". Sin botón: se vuelve con atrás | L5 |

Si el autor solo tiene la obra de origen, no hay estado vacío: se ve la lista con esa tarjeta y
"1 obra" (L8). El estado 7 queda para cuando la consulta no devuelve nada, por ejemplo si la obra
de origen no tiene ejemplares en la biblioteca y el autor no tiene otras allí.

## 6. Interacciones
- **Tocar una fila de autor:** abre la lista y lanza la petición en ese momento (nunca antes).
- **Tocar una tarjeta:** abre su ficha. **Atrás** vuelve a la lista, en la misma posición y sin
  volver a pedirla. Otro atrás vuelve a la ficha de origen.
- Tocar la tarjeta de la obra de origen hace lo mismo que cualquier otra. Una ficha o lista
  abierta otra vez se carga de cero y aparece arriba (ADR-067).
- Desde esa ficha se puede entrar en otra lista; atrás deshace el camino paso a paso.
- **Atrás con la petición en curso** la cancela.
- Funciona igual en las fichas abiertas desde Búsqueda, Novedades o Favoritos.
- Transiciones: las de la navegación por defecto y el mismo desvanecimiento al volver.
- Rotar conserva la lista y la posición.
- Scroll infinito como en la búsqueda.

## 7. Textos

| Elemento | Texto |
|----------|-------|
| Título de sección | Autores |
| Fila | Obras de {nombre} |
| Título de la lista | {nombre} |
| Número de obras | {N} obras / 1 obra |
| Cargando (solo lector de pantalla) | Buscando… |
| Lista vacía | No hay obras de {nombre} en la biblioteca |
| Sin conexión | Sin conexión / No se pudo conectar con el catálogo. Comprobar la conexión e intentar de nuevo. |
| Servicio | El catálogo no responde / El servicio del catálogo ha fallado. Intentar de nuevo en unos minutos. |
| Error al cargar más | No se pudieron cargar más resultados |
| Reintentar | Reintentar |

## 8. Accesibilidad
- Cada fila es un botón de 56 dp como mínimo y se lee "Obras de {nombre}". El nombre ya ordenado
  también se lee mejor que "apellido coma nombre fechas". El cheurón no se lee.
- "Autores" es encabezado, como las demás secciones de la ficha.
- En la lista el título es encabezado; "Volver" en la flecha. Cada tarjeta se lee como una
  unidad ("{título}. {año}. Disponible.", acción "Abrir ficha"). La portada es decorativa.
- El número de obras se lee como texto, antes de la primera tarjeta.
- Esqueletos ocultos a TalkBack, con "Buscando…". Errores y la lista vacía se anuncian.
- Con fuente al 200 %: las filas pasan a 2 o más líneas sin elipsis y crecen; el título de la
  barra se corta con elipsis y TalkBack lo lee entero.
- Ninguna información solo por color. Sin colores nuevos; contraste sin verificar con
  herramienta.

## 9. Datos comprobados y dependencias
- Comunicado por la sesión principal: la consulta `an:109788` funciona desde la app; para ese
  autor la web anuncia 16 resultados y la página trae 13, sin página siguiente; los títulos
  colaborativos aparecen.
- Preguntas técnicas en [../../open-questions.md](../../open-questions.md) (2026-12-29).
- Pendiente tras la aprobación: cambian ficha.md, experience.md y visual-criteria.md; `docs/product/spec.md`
  lo actualiza el usuario; icono nuevo `chevron_right` (lo acredita el developer).
