# Experiencia

Estado: Approved (2026-12-09). Revisado el principio 4 y la navegación
(docs/open-questions.md, entradas 17, 22-24) y aprobado de nuevo por el usuario el
2026-12-07. Aprobada el 2026-12-09 la unificación del efecto de volver (mismo
desvanecimiento con la flecha y con el atrás del sistema); palabras del usuario:
"Confirmo los tres documentos de diseño".

## Principios

1. **Llegar rápido al libro.** El campo de búsqueda es lo primero y lo más visible. Buscar
   y abrir una ficha debe costar pocos pasos (criterio de éxito de la spec).
2. **Lo importante, a la vista.** En la lista: título y disponibilidad. En la ficha: dónde
   está el ejemplar (estado, signatura y sala). El resto es secundario.
3. **Nunca solo color.** La disponibilidad se comunica siempre con icono y texto además de
   color.
4. **Honestidad con la espera.** El catálogo puede tardar. La app siempre muestra que
   trabaja y permite salir (lanzar otra búsqueda o volver atrás cancela la petición). No se
   queda en blanco ni bloquea. Las cargas iniciales (primera búsqueda y ficha) usan
   esqueletos que anticipan la forma del contenido, con brillo suave hasta que llega la
   respuesta o el error; al cargar más resultados se usa un indicador circular pequeño. No
   hay aviso de espera larga ni botón "Cancelar" en la v1; se puede reintroducir si en uso
   real hay esperas largas frecuentes.
5. **Los fallos no son culpa de la persona usuaria.** Los errores explican qué ha pasado
   en una frase y ofrecen una acción clara (reintentar).
6. **Moderna y tranquila.** Superficies suaves, formas redondeadas y mucho espacio, sin
   adornos. El contenido del catálogo es el protagonista.
7. **Datos incompletos sin ruido.** Si falta un dato menor (autor, año, editorial), no se
   muestra un hueco ni un "no disponible": simplemente no aparece.

## Tono

- Interfaz solo en castellano, en **tono impersonal** y breve: "Buscar", "Reintentar",
  "Sin conexión".
- Frases cortas, sin tecnicismos (nada de "HTML", "HTTP" o "timeout").
- Sin exclamaciones ni humor. Neutro y amable.
- El contenido del catálogo (títulos, resúmenes, estados del OPAC) se muestra tal como lo
  devuelve la fuente, sin traducir ni reescribir.

## Navegación

- Estructura de dos niveles: **Búsqueda y resultados** → **Ficha**. Sin barra de
  navegación inferior (solo hay un área en la v1).
- Volver desde la ficha regresa a los resultados en el mismo punto, con la lista ya
  cargada (viable según el architect). Si Android cierra la app en segundo plano, la
  búsqueda vuelve al estado inicial conservando el texto escrito; la lista se pierde.
- El gesto de atrás del sistema y el botón de atrás de la barra superior hacen lo mismo y
  con el mismo efecto visual: un desvanecimiento, sin la animación predictiva que reduce
  la pantalla. Volver cancela cualquier petición en curso.
- Una nueva búsqueda sustituye a la anterior y cancela la que estuviera en curso.
- Las peticiones solo se lanzan por una acción de la persona usuaria (buscar, abrir una
  ficha, cargar más, reintentar).

## Sensación de uso

- Respuesta inmediata al toque (estados pulsado y foco visibles).
- Transición entre resultados y ficha: la del sistema de navegación por defecto, sin
  movimiento propio (ver visual-criteria.md, movimiento).
- El teclado se muestra al entrar en la búsqueda y se oculta al lanzarla o al desplazar la
  lista.
