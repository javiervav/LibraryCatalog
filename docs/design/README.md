# Diseño

Índice de documentos y pantallas. Estados posibles: Draft | Approved. Una pantalla o
documento pasa a Approved solo cuando el usuario lo confirma de forma explícita.

## Documentos base

| Documento | Estado | Fecha |
|-----------|--------|-------|
| [experience.md](experience.md) | Approved (mismo desvanecimiento al volver; palabras del usuario: "Confirmo los tres documentos de diseño"; aprobación anterior 2026-12-07) | 2026-12-09 |
| [visual-criteria.md](visual-criteria.md) | Approved (botón de buscar original primary/onPrimary, sección 5; palabras del usuario: "Perdón, me equivoqué de opción, déjalo de la forma original. El problema que había es que la lupa en mi dispositivo se veia negra, no blanca". Aprobaciones anteriores: 2026-12-09, "Confirmo los tres documentos de diseño"; 2026-12-08, ampliación de roles de la sección 1) | 2026-12-09 |

## Pantallas

| Pantalla | Estado | Fecha | Documento | Mockup |
|----------|--------|-------|-----------|--------|
| Búsqueda y resultados | Approved (botón de buscar original primary/onPrimary; palabras del usuario: "Perdón, me equivoqué de opción, déjalo de la forma original. El problema que había es que la lupa en mi dispositivo se veia negra, no blanca". Aprobación anterior: 2026-12-09, textos de ADR-032, "Apruebo los tres textos, pásalo al designer") | 2026-12-09 | [screens/busqueda-y-resultados.md](screens/busqueda-y-resultados.md) | [mockups/busqueda-y-resultados.html](mockups/busqueda-y-resultados.html) |
| Ficha del libro | Approved (mismo desvanecimiento al volver; palabras del usuario: "Confirmo los tres documentos de diseño"; aprobación anterior 2026-12-07) | 2026-12-09 | [screens/ficha.md](screens/ficha.md) | [mockups/ficha.html](mockups/ficha.html) |

Exploración (no es una pantalla): [mockups/opciones-de-color.html](mockups/opciones-de-color.html),
cuatro paletas alternativas. Estado: Archivado (2026-12-07). El usuario eligió la 2 (azul
profundo) con fondo blanco el 2026-12-07. Se conserva como registro de la decisión; no
es una referencia vigente (la vigente es visual-criteria.md).

Exploración (no es una pantalla): [mockups/opciones-boton-busqueda.html](mockups/opciones-boton-busqueda.html),
opciones A-D de color del botón de buscar. Estado: Archivado (2026-12-09). El usuario
eligió la B y la revirtió el mismo día (se mantiene el original primary/onPrimary); se
conserva como registro, no es una referencia vigente.

Pantallas previstas (sin empezar): ninguna. Pantallas anchas y horizontal: sin diseño
específico por decisión del usuario (2026-12-07); solo un ancho máximo centrado (ver
visual-criteria.md, sección 8).

## Decisiones de diseño pendientes

Las preguntas abiertas para el designer están en [../open-questions.md](../open-questions.md).
Base visual: el usuario eligió paleta fija, sin color dinámico (2026-12-06). Aprobada el
2026-12-07 junto con las dos pantallas. Los valores de color son la referencia aprobada,
pero su contraste no está verificado con herramienta: se comprobará al implementar.

**Revisión aprobada de nuevo por el usuario (2026-12-07).** Los documentos base y las dos
pantallas se actualizaron con las decisiones del architect y del usuario del mismo día
(open-questions.md, entradas 17, 18 y 22-24): sin espera larga ni "Cancelar", sin estado
de carga con datos del resultado, sin transición de contenedor propia, lista conservada al
volver y orientación libre.
Ver [../open-questions.md](../open-questions.md).
