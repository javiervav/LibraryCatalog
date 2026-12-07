# Pantalla: Búsqueda y resultados

Estado: Approved (2026-12-07), con la paleta azul profundo y fondo blanco.
Mockup: [busqueda-y-resultados.html](../mockups/busqueda-y-resultados.html)

## Propósito
Buscar un libro por título en los fondos de la Biblioteca González Garcés y elegir un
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
   - Campo de texto con marcador "Buscar por título".
   - Botón de borrar (X), visible solo si hay texto.
   - Botón de buscar a la derecha, relleno de color primario.
2. **Total de resultados** (solo si se conoce): "124 resultados" o "1 resultado". Texto
   pequeño en color secundario, sobre la lista. Si el total falta, la línea no aparece.
3. **Lista de resultados** (tarjetas tonales, 16 dp de esquina), cada una con:
   - Título (máximo 2 líneas, con elipsis).
   - Autor y año en una línea: "Autor · 2019".
   - Disponibilidad en la Biblioteca González Garcés: "Disponible" o "No disponible", con
     icono.
4. **Pie de lista** (solo con scroll infinito): indicador de carga o error con reintento.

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
| 1 | Inicial | Barra vacía y botón de buscar desactivado. Centrado: icono, "Buscar un libro" y "Búsqueda por título en los fondos de la Biblioteca González Garcés." |
| 2 | Cargando (primera búsqueda) | Esqueleto: 5 tarjetas fantasma con la forma de un resultado (barras para título, autor y disponibilidad) y un brillo suave animado. Sin texto visible; los lectores de pantalla oyen "Buscando…". Los controles de la barra siguen activos. |
| 3 | Cargando, espera larga | A los 5 s (propuesta) el brillo se detiene (los bloques quedan quietos) y aparece, entre la barra y el esqueleto, una banda con "Está tardando más de lo normal…" y el botón "Cancelar". A los 15 s la petición termina con el error reintentable. |
| 4 | Resultados | Total (si existe) y lista de tarjetas. |
| 5 | Resultados sin total | Igual que 4, sin la línea del total ni hueco. |
| 6 | Cargando más | Al acercarse al final, indicador circular pequeño centrado debajo de la última tarjeta. |
| 7 | Error al cargar más | Tras la última tarjeta: icono de error, "No se pudieron cargar más resultados" y botón "Reintentar". La lista cargada se conserva. La carga automática se detiene hasta pulsar "Reintentar". |
| 8 | Sin resultados | Icono, "Sin resultados" y "No se ha encontrado ningún libro con «texto». Probar con otro título o con menos palabras." |
| 9 | Error sin conexión | Icono de error, "Sin conexión", "No se pudo conectar con el catálogo. Comprobar la conexión e intentar de nuevo." y botón "Reintentar". |
| 10 | Error del servicio | Icono de error, "El catálogo no responde", "El servicio del catálogo ha fallado. Intentar de nuevo en unos minutos." y botón "Reintentar". |

Notas:
- Los errores 9 y 10 corresponden a `CatalogError.Network` y `CatalogError.Source`
  (docs/architecture/contracts.md). No se muestra ningún detalle técnico.
- Si la primera búsqueda falla, la barra conserva el texto escrito.
- "Cancelar" (estado 3) vuelve al estado anterior a la búsqueda: el inicial si no había
  resultados previos; la lista anterior si la había. Ese comportamiento exacto debe
  confirmarlo el architect (ver docs/open-questions.md).

## Interacciones
- **Buscar:** botón de la barra o tecla "Buscar" del teclado. Se ignora con el campo vacío
  o con solo espacios.
- **Campo vacío:** el botón de buscar está desactivado (visualmente apagado y no
  pulsable) mientras el campo esté vacío o solo tenga espacios. Sin mensaje de error. La
  tecla "Buscar" del teclado no hace nada en ese caso.
- **Borrar (X):** vacía el campo y devuelve el foco con el teclado visible. No borra los
  resultados mostrados hasta lanzar otra búsqueda.
- **Nueva búsqueda:** sustituye a la anterior y cancela la que estuviera en curso.
- **Tocar un resultado:** abre la ficha. Al volver, la lista y la posición se mantienen
  (comportamiento deseado; viabilidad pendiente del architect).
- **Scroll infinito:** al acercarse al final se carga la siguiente página de 20. No hay
  botón de "cargar más" salvo el reintento tras un error.
- **Teclado:** se muestra al entrar en la pantalla en el estado inicial. Se oculta al
  buscar y al desplazar la lista.
- **Hay petición solo por acción de la persona usuaria** (buscar, cargar más al
  desplazarse, reintentar).

## Textos (castellano, impersonal)

| Elemento | Texto |
|----------|-------|
| Marcador del campo | Buscar por título |
| Botón de buscar (descripción) | Buscar |
| Botón de borrar (descripción) | Borrar texto |
| Total | 124 resultados / 1 resultado |
| Disponible | Disponible |
| No disponible | No disponible |
| Autores (varios) | {Primer autor} y otros |
| Inicial, título | Buscar un libro |
| Inicial, texto | Búsqueda por título en los fondos de la Biblioteca González Garcés. |
| Cargando (solo anuncio para lector de pantalla, no visible) | Buscando… |
| Espera larga | Está tardando más de lo normal… |
| Cancelar | Cancelar |
| Vacío, título | Sin resultados |
| Vacío, texto | No se ha encontrado ningún libro con «{texto}». Probar con otro título o con menos palabras. |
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
- Áreas táctiles de 48 dp como mínimo: botones de la barra, tarjetas, "Reintentar",
  "Cancelar".
- Con fuente al 200 %: títulos y textos pasan a más líneas, nada se corta; el título puede
  superar las 2 líneas si el sistema lo exige (a verificar en el mockup).
- Contraste, estimación manual aproximada (pendiente de verificar con herramienta):
  color primario (#0061A4) sobre blanco ≈ 6,5:1; verde "Disponible" sobre la tarjeta clara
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
- Espera larga: aviso a los 5 s y botón "Cancelar" (el umbral de 5 s es una propuesta,
  no un dato verificado).
