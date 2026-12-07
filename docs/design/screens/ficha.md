# Pantalla: Ficha del libro

Estado: Approved (2026-12-07), con la paleta azul profundo y fondo blanco.
Mockup: [ficha.html](../mockups/ficha.html)

## Propósito
Mostrar los datos de un libro y, sobre todo, si hay ejemplares disponibles en la Biblioteca
González Garcés y dónde encontrarlos (estado, signatura y sala de cada uno).

## Decisión de estructura
El usuario eligió la **Dirección A: ejemplares primero** el 2026-12-07 (descartadas: orden
clásico y pestañas). Pantalla aprobada por el usuario el 2026-12-07.

## Contenido

Barra superior pequeña con flecha de atrás. Al desplazar, muestra el título del libro. El
resto, de arriba abajo, en una sola columna con scroll:

1. **Cabecera:** título (headlineSmall, sin límite de líneas), autores y año.
2. **Dónde encontrarlo:**
   - Resumen de ejemplares, solo si hay más de uno: "1 de 3 ejemplares disponibles".
   - Una tarjeta por ejemplar, en el orden del OPAC (ver más abajo).
3. **Datos** (solo si hay alguno): editorial e ISBN (uno por línea si hay varios).
4. **Resumen** (solo si existe): texto recortado a unas 6 líneas con la acción "Leer más".

### Tarjeta de ejemplar
De arriba abajo:
1. **Estado**, con icono + texto + color:
   - Disponible: icono de check, verde, "Disponible".
   - Prestado: icono de bloqueo, tono neutro, "Prestado hasta {fecha}". Si el OPAC no da
     fecha: "Prestado".
   - Otro estado: icono de bloqueo, tono neutro y la etiqueta del OPAC tal cual ("En
     tránsito", "Excluido de préstamo"…).
2. **Signatura:** etiqueta pequeña "Signatura" y valor destacado (22 sp, peso medio), por
   ejemplo "N RUSH qui". Es el dato que la persona usa en la estantería.
3. **Sala:** etiqueta pequeña "Sala" y valor en tamaño normal, por ejemplo
   "Sala préstamo".

Los campos se apilan en vertical (no en columnas) para que aguanten fuentes grandes.

### Reglas de presentación de datos
- **Signatura o sala ausentes:** la línea no se oculta; se muestra en gris cursiva
  "Signatura no indicada" o "Sala no indicada", para que se vea que falta el dato.
- **Fecha de devolución:** se muestra tal como la da el OPAC, sin reformatear (su formato
  no está verificado).
- **Etiqueta de otro estado:** tal cual la da el OPAC, sin traducir ni reescribir.
- **Autores:** todos, uno por línea o separados por comas según el ancho; en la ficha no se
  abrevia con "y otros" (a diferencia de la lista).
- **Año, editorial, ISBN y resumen ausentes:** no se muestra la etiqueta ni un hueco. Si no
  hay editorial ni ISBN, no aparece la sección "Datos". Si no hay resumen, no aparece
  "Resumen".
- **Varios ISBN:** uno por línea.
- **Resumen largo:** recortado a unas 6 líneas con "Leer más"; al pulsar, se amplía en la
  misma pantalla y la acción pasa a "Leer menos".
- **Resumen de ejemplares:** "N de M ejemplares disponibles", solo con 2 o más ejemplares.
  Con "0 de M" se mantiene ("0 de 2 ejemplares disponibles").
- **Ficha sin ejemplares en la González Garcés:** la sección "Dónde encontrarlo" muestra
  una tarjeta con "Sin ejemplares en la Biblioteca González Garcés". No es un error.

## Estados

| # | Estado | Qué ve la persona usuaria |
|---|--------|---------------------------|
| 1 | Ideal | Cabecera, ejemplares, datos y resumen (mockup 1 y 2). |
| 2 | Cargando | Esqueleto de la ficha: barras para título, autor y año, un título de sección y dos tarjetas de ejemplar fantasma, con brillo suave animado. Sin texto visible; los lectores de pantalla oyen "Cargando ficha…". La barra superior con atrás sigue activa. |
| 3 | Cargando, espera larga | A los 5 s (propuesta) el brillo se detiene y aparece, bajo la barra superior, una banda con "Está tardando más de lo normal…" y el botón "Cancelar", que vuelve a los resultados. A los 15 s termina con el error reintentable. |
| 4 | Cargando con datos del resultado (mejora opcional) | Cabecera real ya visible (título, autores, año), el título "Dónde encontrarlo" y debajo dos tarjetas de ejemplar fantasma. Anuncio para lectores de pantalla: "Cargando ejemplares…". Depende del architect (docs/open-questions.md, 2026-12-07); si no es viable, se usa el estado 2. |
| 5 | Error sin conexión | Icono, "Sin conexión", texto y "Reintentar". |
| 6 | Error del servicio | Icono, "El catálogo no responde", texto y "Reintentar". Incluye una ficha que no existe (el OPAC no la devuelve; comportamiento no verificado). |
| 7 | Sin ejemplares | Cabecera y datos con la tarjeta "Sin ejemplares en la Biblioteca González Garcés". |
| 8 | Datos incompletos | Se omite lo que falta, salvo la signatura y la sala del ejemplar (mockup 9). |

## Interacciones
- **Entrar:** al tocar un resultado de la lista. La petición se lanza al entrar.
- **Atrás** (flecha o gesto del sistema): vuelve a los resultados con la lista y la
  posición conservadas (comportamiento deseado, viabilidad pendiente del architect). Si hay
  una petición en curso, se cancela.
- **Reintentar:** repite la petición de la ficha.
- **Leer más / Leer menos:** amplía o recorta el resumen.
- Los textos de la ficha (signatura incluida) deben poder seleccionarse y copiarse
  (propuesta; su coste técnico no está evaluado y no es imprescindible).
- No hay acciones de reserva, favoritos ni compartir (fuera de la v1).

## Textos (castellano, impersonal)

| Elemento | Texto |
|----------|-------|
| Atrás (descripción) | Volver |
| Sección ejemplares | Dónde encontrarlo |
| Resumen de ejemplares | {N} de {M} ejemplares disponibles |
| Disponible | Disponible |
| Prestado con fecha | Prestado hasta {fecha} |
| Prestado sin fecha | Prestado |
| Otro estado | {etiqueta del OPAC} |
| Etiqueta signatura | Signatura |
| Etiqueta sala | Sala |
| Signatura ausente | Signatura no indicada |
| Sala ausente | Sala no indicada |
| Sin ejemplares | Sin ejemplares en la Biblioteca González Garcés |
| Sección datos | Datos |
| Etiquetas de datos | Editorial / ISBN |
| Sección resumen | Resumen |
| Ampliar / recortar | Leer más / Leer menos |
| Cargando (solo anuncio para lector de pantalla, no visible) | Cargando ficha… |
| Cargando ejemplares, mejora opcional (solo anuncio, no visible) | Cargando ejemplares… |
| Espera larga | Está tardando más de lo normal… |
| Cancelar | Cancelar |
| Sin conexión, título | Sin conexión |
| Sin conexión, texto | No se pudo conectar con el catálogo. Comprobar la conexión e intentar de nuevo. |
| Servicio, título | El catálogo no responde |
| Servicio, texto | El servicio del catálogo ha fallado. Intentar de nuevo en unos minutos. |
| Reintentar | Reintentar |

## Accesibilidad
- **TalkBack:** el título es un encabezado. Cada ejemplar se lee como una unidad:
  "Ejemplar 1 de 3. Disponible. Signatura N RUSH qui. Sala Sala préstamo." Las secciones
  ("Dónde encontrarlo", "Datos", "Resumen") son encabezados para navegar entre ellas.
- "Leer más" anuncia su estado (contraído / expandido).
- La disponibilidad no depende solo del color: icono + texto.
- Los esqueletos se ocultan a TalkBack y en su lugar se anuncia el estado de carga. Con
  "reducir animaciones" activado, el esqueleto no brilla. Errores con prioridad alta.
- Áreas táctiles de 48 dp como mínimo (atrás, "Leer más", "Reintentar", "Cancelar").
- Con fuente al 200 %: los campos de cada ejemplar están apilados y el texto pasa a más
  líneas; el título no se limita. A verificar en el mockup.
- Contraste: estimación manual aproximada (pendiente de verificar con herramienta): verde
  "Disponible" sobre la tarjeta clara (#EBEFF5) ≈ 5,6:1. El resto de pares no está
  verificado.
- Rotación y pantallas anchas: sin diseño específico; solo el ancho máximo centrado de unos
  640 dp (visual-criteria.md, sección 8).

## Preguntas abiertas que cierra esta pantalla (cerradas con la aprobación del 2026-12-07)
- Cómo mostrar signatura y sala junto al estado de cada ejemplar: tarjeta con estado,
  signatura destacada y sala; aviso explícito si falta alguno.
