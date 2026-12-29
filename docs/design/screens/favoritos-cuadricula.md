# Favoritos: lista compacta

Estado: **Approved (2026-12-28).** Se preguntó: "1. Si la ficha no carga, ¿cómo quitas el
favorito? A (recomendada): mostrar el corazón también en la pantalla de error si el libro es
favorito; B: dejarlo como está. 2. ¿Apruebas el diseño de la lista compacta? Si es que sí, el
designer actualiza los diseños ya aprobados." Respuesta literal del usuario: "1. A
2. Apruebo." Es el diseño vigente de la lista de Favoritos; sustituye las secciones 3 a 7 de
[favoritos.md](favoritos.md).
**Actualizado y aprobado el 2026-12-29** tras probarlo en el móvil (botón sin círculo ni
contorno y línea de ayuda en la cabecera); palabras del usuario: "Perfecto, pues actualiza el
diseño y crea la PR".

Mockup: [favoritos-cuadricula.html](../mockups/favoritos-cuadricula.html) (aproximación web; el
nombre del fichero es histórico).

## 1. Decisiones del usuario (2026-12-28), literales
- "1. Apruebo C. Ya no hace falta icono en la cabecera": la lista compacta es la única vista.
- "2. Acepto rojo para no disponible."
- "No me gusta ninguna opción, mejor quitar el corazón y que para eliminar un favorito haya que
  ir al detalle, no es una acción que realice a menudo. La funcionalidad de "Mover" me gusta como
  está actualmente, no la hay que modificar. Actualiza diseños".
- Título cortado en la "/": [ADR-057](../../architecture/adr/ADR-057-titulo-corto-en-favoritos.md),
  Accepted.

Descartado: la cuadrícula (A y B) y las tres posiciones del corazón (V1, V2, V3).

Cambios del 2026-12-29, probados en el móvil, literales:
- "prueba a quitar el círculo y dejar el icono en gris"
- "quita también el contorno de los resultados"
- "prueba a añadir la línea de ayuda arriba"
- Sobre el interrogante como icono de "sin comprobar", probado y descartado: "Uf, no me gusta,
  deja flechas".

## 2. Propósito y contenido
Saber deprisa qué obras están disponibles y dónde.
- Barra superior "Favoritos", sin iconos. Cabecera. Barra de navegación.
- **Cabecera:** recuento y línea de ayuda en un mismo texto, "35 favoritos · Toca ⟳ para ver si
  está disponible", donde ⟳ es el icono de flecha circular del botón (16 sp, crece con la
  fuente). 14 sp, onSurfaceVariant; 20 dp a los lados, 4 dp arriba y 8 dp abajo. Si no cabe,
  pasa a 2 líneas. Queda fija encima de la lista. En el modo "Mover" solo se ve el recuento.
- **Fila** (tonal, esquina de 16 dp, separación de 4 dp): portada a la izquierda en una caja de
  43 × 64 dp, unos 2:3 (marco ajustado a la imagen, centrada; portadas.md, sección 5);
  título corto (14 sp, 2 líneas), signatura (14 sp, destacada) y sala (12 sp); botón de
  disponibilidad de 48 dp a la derecha. Sin corazón ni etiquetas "Signatura:" y "Sala:".
- Fila de unos 80 dp, **unas 7 obras** en 360 × 800 dp (6 si varias filas ocupan más líneas);
  hoy unas 3. Ancho de texto de unos 213 dp. Cálculo a mano.
- Nada se dibuja sobre la portada; sin portada, el relleno propio. La marca de agua no se lee a
  este tamaño.
- **Título:** lo anterior a la primera " / "; conserva ":" y marcas como "[ DVD]".
- **Signatura y sala:** nunca con elipsis; si no caben, pasan a 2 líneas y la fila crece. Sin
  dato: "Signatura no indicada" / "Sala no indicada" en cursiva. Sin ejemplares: "Sin ejemplares".
- **Varios ejemplares distintos:** primera signatura con su sala, "y {M} más" y "Ver ficha".

## 3. Disponibilidad
Área táctil de 48 dp (la onda al pulsar es circular). En reposo, solo el icono: **sin círculo de
fondo ni contorno** en ningún estado.

| Estado | Qué se ve | Toque |
|--------|-----------|-------|
| Sin comprobar | Flecha circular de 24 dp, onSurfaceVariant | Comprueba |
| Comprobando | Indicador de carga de 24 dp | Nada |
| Disponible | Disco macizo verde con marca, 28 dp | Vuelve a comprobar |
| No disponible | Aro rojo con barra diagonal, 28 dp | Vuelve a comprobar |
| Error | Triángulo gris, 24 dp | Reintenta |
| Ya no está en el catálogo | Texto "Ya no está" | Abre la ficha, donde se quita |
| Varios ejemplares distintos | Texto "Ver ficha" | Abre la ficha |

Las formas se distinguen sin color. Contraste (a mano, claro / oscuro): rojo sobre la fila 5,60 /
9,64; verde unos 5,6 / 9,6; gris unos 8 / 9,6. Sin círculo, que es pulsable lo explica la línea de
ayuda de la cabecera.

## 4. Quitar un favorito
Solo desde la ficha, con su corazón. La lista no tiene acción de quitar. Al volver, la obra ya no
está y el recuento se actualiza.
- **Libro que ya no está en el catálogo:** la ficha muestra su estado 9 con "Quitar de
  favoritos". Comprobado en ficha.md y en el código (`DetailViewModel` admite quitar en ese
  estado). No probado contra el catálogo real.
- **Ficha que no carga (sin conexión o fallo del servicio), opción A elegida:** si el libro es
  favorito, la ficha muestra el corazón relleno también en esos errores, para quitarlo
  ([ficha.md](ficha.md), estados 5 y 6). El código actual aún no lo permite: es tarea del
  architect y del developer.

### Reglas que se conservan de la tarjeta anterior
- Orden manual; los nuevos entran arriba.
- Un *bloque* es un grupo de ejemplares con la misma signatura y sala. Un bloque (o ninguno):
  con comprobación. Dos o más: sin ella.
- Los resultados se mantienen hasta cerrar la app; varias obras pueden comprobarse a la vez; no
  hay "comprobar todos" ni gesto de recargar.
- Si la ficha actualiza los ejemplares y una obra pasa de un bloque a varios (o al revés), se
  descarta su resultado y se ignora la comprobación en curso.
- Un libro que ya no está no se borra solo.
- Portadas: origen, caché, estados y fundido como en
  [favoritos-portadas.md](favoritos-portadas.md), sección 4; solo cambia el tamaño.

### Decisiones Minor del designer
1. El botón de disponibilidad oculto en el modo "Mover" conserva su hueco.
2. Error con triángulo de aviso gris (icono nuevo "warning" de Material Icons, a acreditar en
   THIRD_PARTY_NOTICES.md); "Disponible" y "No disponible" con los iconos actuales.
3. Dato ausente en cursiva; con varios bloques, "y {M} más" tras la sala.
4. Al quitar en la ficha con error, el corazón desaparece y la pantalla sigue en el error.
5. Fila con relleno de 8 dp y mínimo de 80 dp.
6. Portada pequeña (hoy 43 × 64 dp) aunque la marca de agua no se lea.
7. Los mockups favoritos.html, favoritos-portadas.html y ficha.html no se rehacen: quedan como
   registro en lo que toca a la lista; la ficha con error y corazón está en el mockup de este
   documento.

### Comportamiento de la línea de ayuda (según el código probado)
Se muestra siempre que hay lista (salvo en "Mover"), aunque ninguna fila tenga botón de
disponibilidad. No se ha preguntado al usuario por ese caso. El lector de pantalla oye "Toca
actualizar para ver si está disponible".

## 5. Modo "Mover"
Sin cambios de comportamiento ([favoritos-orden.md](favoritos-orden.md)): pulsación larga sobre
la fila, barra contextual (X, "Mover favorito", "Listo"), fila marcada (secondaryContainer y
contorno primary de 3 dp) y barra inferior con Al principio, Subir, Bajar y Al final; mantener
Subir o Bajar repite; "Listo" y atrás guardan una vez, la X cancela. Solo cambia el aspecto de la
fila: el botón de disponibilidad se oculta y conserva su hueco (Minor). La cabecera oculta la
línea de ayuda y deja el recuento.

## 6. Estados de la pantalla
| Estado | Qué se ve |
|--------|-----------|
| Ideal | Cabecera (recuento y ayuda) y filas, cada una en su estado |
| Cargando | Filas fantasma con portada, tres líneas y botón; "Cargando favoritos…" |
| Vacío | El actual, sin cambios |
| Sin conexión | No es estado de la pantalla: lo guardado se ve; falla cada comprobación |
| Error | Solo por fila |

La cabecera no tiene esqueleto y el pequeño salto al aparecer **se acepta**: un esqueleto de una
línea se probó y se **descartó** el 2026-12-29 ("No me convence nada, queda raro un skeleton de
una línea. Deshaz todo").

## 7. Interacciones
Tocar la fila (fuera del botón) abre la ficha. Rotar, cambiar de pestaña y volver de la ficha
conservan posición y resultados. Con fuente grande la portada y el botón no crecen; el texto
pasa a más líneas y se ven menos obras (a probar al 200 %).

## 8. Textos
- Visibles: Favoritos; {n} favoritos / 1 favorito; "Toca {icono} para ver si está disponible"
  (tras el recuento y " · "; el icono se lee "actualizar"); Ver ficha; Ya no está; y {M} más / y 1 más;
  Sin ejemplares; Signatura no indicada; Sala no indicada; los del modo y del vacío, sin cambios.
- No visibles: Comprobar disponibilidad, {título}; Comprobando disponibilidad; Disponible. Volver
  a comprobar, {título}; No disponible. Volver a comprobar, {título}; No se pudo comprobar: {sin
  conexión / el catálogo no responde}. Reintentar, {título}.

## 9. Accesibilidad
- Áreas táctiles de 48 dp como mínimo.
- La fila se lee "{título completo}. Signatura {x}, sala {y}. {estado}", acción "Abrir ficha".
  Orden de foco: fila y botón. Acciones personalizadas de mover, como hoy.
- El resultado se anuncia al terminar. Estado por forma además del color.

Al no haber tarjeta con detalle, dejan de verse: el recuento de ejemplares iguales, la causa del
error (la oye TalkBack), "Se puede quitar de favoritos.", el botón "Quitar de favoritos" de la
lista, el texto largo de "sin ejemplares" y el autor.

## 10. Diseños Approved afectados (actualizados el 2026-12-28)
| Documento | Cambio |
|-----------|--------|
| screens/favoritos.md | Secciones 3 a 7 y 12: fila compacta, iconos, textos, título; sin quitar en la lista |
| screens/favoritos-orden.md | Fila compacta en el modo; ya no hay corazón que ocultar. Comportamiento igual |
| screens/favoritos-portadas.md y portadas.md | En Favoritos, caja de 48 × 64 dp en lugar de 72 × 96 dp |
| screens/ficha.md | Corazón en los estados de error si es favorito; único sitio para quitar |
| visual-criteria.md | 1 (rojo para "No disponible" en Favoritos, error gris), 2, 4 y 5 |
| experience.md | Principio 3 (icono sin texto con forma distinta), título recortado, "Sensación de uso" |

Búsqueda no cambia.

**docs/product/spec.md (del usuario; el designer no lo toca):** quitar "También se quita desde la
pestaña Favoritos"; el título se muestra sin la mención de responsabilidad (excepción a "El
contenido del catálogo se muestra tal como lo devuelve la fuente"). La viñeta de reordenar sigue
pendiente (aún dice arrastrar).

## 11. No verificado
Alturas, obras visibles (la cabecera en 2 líneas resta unos 20 dp), fuente grande y el mockup
renderizado. Ejemplos ilustrativos. Preguntas
técnicas en [../../open-questions.md](../../open-questions.md).
