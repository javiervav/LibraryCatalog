# Pantalla: Búsqueda y resultados

Estado: Approved (2026-12-09). Cambio del 2026-12-29: la X de borrar vuelve además al estado
inicial (ver "Interacciones"); palabras del usuario: "Cuando se hace click sobre la X en el
input field de la búsqueda, además de borrar lo escrito, quiero que se borren las obras
mostradas, es decir, que se vuelva a mostrar la pantalla de \"Busca un libro\"." Cambio del
2026-12-11: al abrir la app el campo no tiene el
foco y el teclado no se abre; palabras del usuario: "Cuando abro la app, el input field del
buscador tiene el foco, así que se abre directamente el teclado. No quiero que haga eso,
porque si quiero abrir la app e ir a favoritos, tengo que cerrar primero el teclado y es un
paso innecesario. Quiero que los cambios se hagan directamente en main." Actualizada el
2026-12-09 por Favoritos (barra inferior; entonces: teclado solo al abrir la app, ya
sustituido); palabras del usuario: "Confirmo la recomendada, apruebo el diseño". Botón de buscar: se mantiene el original (primary /
onPrimary), con las palabras del usuario: "Perdón, me equivoqué de opción, déjalo de la
forma original. El problema que había es que la lupa en mi dispositivo se veia negra, no
blanca". Aprobada el 2026-12-07 (revisada para retirar la espera
larga y recoger la conservación de la lista, open-questions.md, entradas 22-24) y
actualizada el 2026-12-09 por ADR-032 (búsqueda por palabra clave): el usuario aprobó los
tres textos nuevos con sus palabras: "Apruebo los tres textos, pásalo al designer". Se
acepta que el marcador pueda truncarse con elipsis en pantallas estrechas o con fuente
grande (fallback no necesario: "Buscar en el catálogo"). Paleta azul profundo y fondo
blanco.
Mockup: [busqueda-y-resultados.html](../mockups/busqueda-y-resultados.html)

Portadas (Approved, 2026-12-17): cambian el punto 3 de "Contenido" (portada a la izquierda de
la tarjeta), el estado 2 (esqueletos con hueco de portada) y la accesibilidad (portada
decorativa). Palabras del usuario: "Recomendadas las tres, apruebo el diseño". Detalle en
[portadas.md](portadas.md) y mockup [portadas-lista.html](../mockups/portadas-lista.html).

## Propósito
Buscar un libro por palabras clave (título, autor, ISBN u otros datos; sin selector de
campo) en los fondos de la Biblioteca González Garcés y elegir un
resultado para ver su ficha.

## Decisión: comportamiento de la barra de búsqueda
**El usuario eligió la barra siempre visible (Dirección 1) el 2026-12-07.** La alternativa
descartada era ocultar la barra al bajar y mostrarla al subir; ya no figura en el mockup.
Motivo de la elección: es más
simple y predecible, y corregir la consulta cuesta un solo toque.

## Contenido

De arriba abajo:
1. **Barra de búsqueda** (forma de píldora, 56 dp de alto):
   - Icono de búsqueda a la izquierda.
   - Campo de texto con marcador "Buscar por título, autor o ISBN" (antes "Buscar por
     título"; se admite elipsis si no cabe).
   - Botón de borrar (X), visible solo si hay texto.
   - Botón de buscar a la derecha, circular, relleno primary (azul) con icono onPrimary
     (blanco en claro, #003258 en oscuro), fijado de forma explícita. Valores por estado
     en visual-criteria.md, sección 5.
2. **Total de resultados** (solo si se conoce): "124 resultados" o "1 resultado". Texto
   pequeño en color secundario, sobre la lista. Si el total falta, la línea no aparece.
3. **Lista de resultados** (tarjetas tonales, 16 dp de esquina), cada una con:
   - **Portada** a la izquierda: caja fija de 64 × 96 dp (2:3), alineada arriba con el título,
     con 12 dp hasta el texto. La imagen se encaja entera y centrada, con el fondo, el borde y la
     esquina de 4 dp ajustados a ella; sin portada se muestra siempre el relleno propio (libro
     abierto) del tamaño de la caja, también sin ISBN. Altura mínima de la tarjeta:
     128 dp. Detalle en [portadas.md](portadas.md).
   - Título (máximo 2 líneas, con elipsis).
   - Autor y año en una línea: "Autor · 2019".
   - Disponibilidad en la Biblioteca González Garcés: "Disponible" o "No disponible", con
     icono. Queda a la izquierda de la esquina inferior derecha de la portada: nada se
     superpone a la imagen.
4. **Pie de lista** (solo con scroll infinito): indicador de carga o error con reintento.
5. **Barra de navegación inferior** (Búsqueda activa, Novedades, botón de la tarjeta y
   Favoritos; cambio Approved 2026-12-29, ver novedades-comic.md): esta pantalla es la
   pestaña Búsqueda. Ver screens/favoritos.md, sección 1. Las tarjetas **no llevan icono de
   favorito**: se marca solo desde la ficha.

### Reglas de presentación de datos
- **Autores** (lista): se muestra el primero. Si hay más de uno, "Primer autor y otros".
  Si hay un único autor, solo ese. Ejemplo: "Miguel de Cervantes Saavedra y otros".
- **Autor o año ausentes:** no se muestra ni el separador ni un hueco. Con autor y sin año:
  "Ana María Matute". Sin autor y con año: "2004". Sin ninguno: la línea desaparece.
- **Título:** siempre existe (los resultados sin título se omiten antes de llegar aquí).
- **Disponibilidad:** icono + texto + color; nunca solo color. "No disponible" usa un tono
  neutro, no rojo. En la lista no se da el motivo ni el número de ejemplares.
- El contenido del catálogo se muestra tal como llega, sin traducir.

## Estados

| # | Estado | Qué ve la persona usuaria |
|---|--------|---------------------------|
| 1 | Inicial | Barra vacía y botón de buscar desactivado. Centrado: icono, "Buscar un libro" y "Búsqueda por título, autor o ISBN en los fondos de la Biblioteca González Garcés." |
| 2 | Cargando (primera búsqueda) | Esqueleto: 5 tarjetas fantasma con la forma de un resultado (bloque de 64 × 96 dp para la portada y barras para título, autor y disponibilidad) y un brillo suave animado. Se mantiene, sin cambios, hasta que llega la respuesta o el error. Sin texto visible; los lectores de pantalla oyen "Buscando…". Los controles de la barra siguen activos: lanzar otra búsqueda cancela la que está en curso. |
| 3 | (Retirado) | Antes: espera larga con aviso y "Cancelar". Eliminado el 2026-12-07 (open-questions.md, entradas 22-23). Se conserva el número para no alterar las referencias. |
| 4 | Resultados | Total (si existe) y lista de tarjetas. |
| 5 | Resultados sin total | Igual que 4, sin la línea del total ni hueco. |
| 6 | Cargando más | Al acercarse al final, indicador circular pequeño centrado debajo de la última tarjeta. |
| 7 | Error al cargar más | Tras la última tarjeta: icono de error, "No se pudieron cargar más resultados" y botón "Reintentar". La lista cargada se conserva. La carga automática se detiene hasta pulsar "Reintentar". |
| 8 | Sin resultados | Icono, "Sin resultados" y "No se ha encontrado ningún libro con «texto». Probar con otras palabras o con menos." |
| 9 | Error sin conexión | Icono de error, "Sin conexión", "No se pudo conectar con el catálogo. Comprobar la conexión e intentar de nuevo." y botón "Reintentar". |
| 10 | Error del servicio | Icono de error, "El catálogo no responde", "El servicio del catálogo ha fallado. Intentar de nuevo en unos minutos." y botón "Reintentar". |

Notas:
- El esqueleto **no reserva la línea del total**: al llegar los resultados con total, la lista baja
  la altura de esa línea. **El salto se acepta.** Un esqueleto de una línea para la cabecera (aquí,
  en Favoritos y en Novedades) se probó y se **descartó** el 2026-12-29; palabras del usuario: "No
  me convence nada, queda raro un skeleton de una línea. Deshaz todo".
- Los errores 9 y 10 corresponden a `CatalogError.Network` y `CatalogError.Source`
  (docs/architecture/contracts.md). No se muestra ningún detalle técnico.
- Si la primera búsqueda falla, la barra conserva el texto escrito.
- No hay botón "Cancelar" ni aviso de espera. La espera termina con la respuesta o con el
  error de red (por los tiempos de espera del cliente; no se muestra ninguna cifra).
- Si Android cierra la app en segundo plano, al volver se ve el estado inicial (1) con el
  texto escrito conservado; la lista se pierde (open-questions.md, pregunta 17(c)).
- Rotar la pantalla conserva la búsqueda, la lista y la posición.

## Interacciones
- **Buscar:** botón de la barra o tecla "Buscar" del teclado. Se ignora con el campo vacío
  o con solo espacios.
- **Campo vacío:** el botón de buscar está desactivado (visualmente apagado y no
  pulsable) mientras el campo esté vacío o solo tenga espacios. Sin mensaje de error. La
  tecla "Buscar" del teclado no hace nada en ese caso.
- **Borrar (X):** vacía el campo, quita lo que haya de la búsqueda (total, lista, pie de
  lista, "Sin resultados" o error) y vuelve al estado inicial (1), con el foco en el campo y el
  teclado visible. (Cambio del 2026-12-29; antes los resultados se mantenían.)
  - Con una búsqueda o una carga de más resultados en curso, la cancela: una respuesta tardía
    no se muestra.
  - La búsqueda borrada no se recupera: tampoco al cambiar de pestaña, rotar o volver a la
    app. La siguiente lista empieza arriba.
  - Sin confirmación, "Deshacer" ni anuncio propio para TalkBack; la descripción sigue siendo
    "Borrar texto".
  - Solo la X hace esto: borrar el texto con el teclado no quita los resultados. (Los cuatro
    puntos son decisiones Minor del designer.)
- **Nueva búsqueda:** sustituye a la anterior y cancela la que estuviera en curso.
- **Tocar un resultado:** abre la ficha con la transición por defecto del sistema de
  navegación (sin transición de contenedor propia). Al volver, la lista y la posición se
  mantienen (viable según el architect, pregunta 17(c)).
- **Scroll infinito:** al acercarse al final se carga la siguiente página de 20. No hay
  botón de "cargar más" salvo el reintento tras un error.
- **Teclado:** al abrir la app el campo **no tiene el foco y el teclado no se abre** (estado
  inicial con la barra inferior visible); se abre solo cuando la persona toca el campo. No se
  abre solo en ningún caso: ni al volver a la pestaña desde Favoritos, ni al volver de la
  ficha, ni al recuperar la app tras cerrarla Android en segundo plano. Se oculta al buscar y
  al desplazar la lista. Con el teclado abierto, la barra inferior queda tapada por él.
  (Cambio del 2026-12-11; antes el teclado se abría al abrir la app.)
- **Cambiar de pestaña:** conserva el texto, la lista y la posición. Volver a tocar
  Búsqueda lleva la lista al principio.
- (Aparte de la consulta diaria de novedades al abrir la app, ver novedades-comic.md,
  Approved 2026-12-29.)
- **Hay petición solo por acción de la persona usuaria** (buscar, cargar más al
  desplazarse, reintentar).

## Textos (castellano, impersonal)

| Elemento | Texto |
|----------|-------|
| Marcador del campo | Buscar por título, autor o ISBN |
| Botón de buscar (descripción) | Buscar |
| Botón de borrar (descripción) | Borrar texto |
| Total | 124 resultados / 1 resultado |
| Disponible | Disponible |
| No disponible | No disponible |
| Autores (varios) | {Primer autor} y otros |
| Inicial, título | Buscar un libro |
| Inicial, texto | Búsqueda por título, autor o ISBN en los fondos de la Biblioteca González Garcés. |
| Cargando (solo anuncio para lector de pantalla, no visible) | Buscando… |
| Vacío, título | Sin resultados |
| Vacío, texto | No se ha encontrado ningún libro con «{texto}». Probar con otras palabras o con menos. |
| Sin conexión, título | Sin conexión |
| Sin conexión, texto | No se pudo conectar con el catálogo. Comprobar la conexión e intentar de nuevo. |
| Servicio, título | El catálogo no responde |
| Servicio, texto | El servicio del catálogo ha fallado. Intentar de nuevo en unos minutos. |
| Error al cargar más | No se pudieron cargar más resultados |
| Reintentar | Reintentar |

## Accesibilidad
- **TalkBack:** cada tarjeta se lee como una unidad: "Quichotte. Salman Rushdie, 2019.
  Disponible." Acción: "Abrir ficha".
- El botón de buscar desactivado se anuncia como desactivado.
- Los esqueletos se ocultan a TalkBack y en su lugar se anuncia "Buscando…". Con "reducir
  animaciones" activado, el esqueleto no brilla. Los errores se anuncian con prioridad
  alta (`alert`).
- La disponibilidad nunca depende solo del color: icono + texto.
- **La portada es decorativa:** sin descripción y fuera del orden de foco; la tarjeta se lee
  igual que sin ella y no se anuncia que la portada cargue, falle o falte. Tocar la portada
  es tocar la tarjeta.
- Áreas táctiles de 48 dp como mínimo: botones de la barra, tarjetas y
  "Reintentar".
- Con fuente al 200 %: los textos pasan a más líneas y nada se corta, salvo el título de la
  tarjeta, que se limita a 2 líneas con elipsis también con fuente grande. La caja de la
  portada no escala con la fuente; a 200 % el texto, de unos 212 dp, queda muy estrecho (a
  confirmar en la prueba del usuario). El título
  completo está en la ficha y TalkBack lo lee entero. (Aclaración del 2026-12-10, no un
  cambio de comportamiento: el código ya lo hace. Palabras del usuario: "A, y sigue con F8
  mientras tanto".)
- Contraste, estimación manual aproximada (pendiente de verificar con herramienta):
  color primario (#0061A4) sobre blanco ≈ 6,5:1; icono del botón de buscar sobre su fondo
  unos 6,47:1 en claro y unos 7,75:1 en oscuro; verde "Disponible" sobre la tarjeta clara
  (#EBEFF5) ≈ 5,6:1.
  El resto de pares no está verificado. El botón de buscar desactivado queda exento de
  contraste por ser un control desactivado, pero debe distinguirse del activo por forma
  y por el anuncio de TalkBack.
- Rotación y pantallas anchas: sin diseño específico; solo el ancho máximo centrado de unos
  640 dp (visual-criteria.md, sección 8).

## Preguntas abiertas que cierra esta pantalla (cerradas con la aprobación del 2026-12-07)
- Búsqueda vacía: botón desactivado sin mensaje.
- Total de resultados: línea discreta sobre la lista, ausente si no existe.
- Cargando más: indicador circular al final.
- Error al cargar más: elemento al final con "Reintentar".
- Espera larga: se elimina en la v1; solo esqueleto hasta la respuesta o el error. Se puede
  reintroducir si en uso real hay esperas largas frecuentes.
