# ADR-070: Título corto también en la ficha
- Status: Accepted
- Date: 2026-12-30
- Depends on: ADR-022, ADR-057

## Context
ADR-057 (Accepted) recorta el título en la primera " / " solo en Favoritos; su punto 2 dice
"Búsqueda y ficha no cambian". El usuario ha probado en el móvil la ficha con el título corto,
en la cabecera y en la barra superior, y pidió que ambas muestren lo mismo ("Quiero que en la
cabecera ponga lo mismo que a la derecha de la imagen"). Eso contradice el punto 2 para la ficha,
y un ADR Accepted no se edita.

Después pidió "aumentar la información en la ficha y decir qué hizo cada persona": lo que el corte
quita del título se muestra en "Datos", con la etiqueta "Autoría" y una línea por mención.

Hoy, en el código sin commitear, todo se calcula en los composables (`DetailContent.kt` y
`DetailScreen.kt`), no en el mapper.

## Options considered
### Option A - Título corto en la ficha, calculado en el `UIMapper` (recomendada)
`BookDetailUIModel` gana `shortTitle`, como `FavoriteUIModel`; cabecera y barra lo leen. La mención
de responsabilidad pasa a "Datos" (`credits`, `ui-models.md`, 5j), también desde el mapper.
- Pros: lo que el usuario probó, con un solo cálculo que no puede divergir; misma regla que en
  Favoritos; se prueba en el mapper; no se pierde la mención de responsabilidad.
- Cons: la mención se reparte en líneas con una regla sobre texto, que puede equivocarse (ver
  Consequences). Pide un ajuste pequeño del código.
- Impact: sustituye en parte a ADR-057 (punto 2, solo la ficha). Sin cambios en `:domain`,
  `:data` ni `contracts.md`.

### Option B - Igual para el usuario, calculado en los composables
- Pros: el código ya está así.
- Cons: la misma transformación en dos sitios, fuera del mapper y sin tests, contra la convención
  de ADR-057.
- Impact: el mismo que A sobre ADR-057, más una excepción a la convención.

### Option C - Mantener ADR-057: título completo en la ficha
- Pros: se ve todo el texto del catálogo.
- Cons: deshace lo que el usuario probó; títulos largos junto a la portada.
- Impact: ninguno.

## Decision
**Opción A**, la recomendada: título corto en la cabecera y en la barra de la ficha, y la mención de
responsabilidad en "Datos" como "Autoría", todo calculado en el `UIMapper`.

Motivo: es lo que el usuario probó, con un solo cálculo y con tests, sin perder la mención.

Aceptado el 2026-12-30. Palabras del usuario, transmitidas literalmente por la sesión principal: tras
la prueba, "Me gusta, actualiza el diseño y haz commit"; y a la pregunta "¿Aceptas ADR-070?",
**"acepto ADR-070"**.

## Consequences
- ADR-057 queda sustituido en parte (punto 2, solo la ficha). La búsqueda sigue mostrando el
  título completo.
- Se implementa en el paso X1 (`ui-models.md`, 5j y 7.17).
- El título completo sigue en el `UIModel` y en la descripción de la portada ampliada.
- Límite conocido de "Autoría": en una lista de nombres cuyo primer nombre es una sola palabra, esa
  palabra se toma por función ("Hergé, Bob de Moor" daría "Hergé: Bob de Moor").

## Sources
Solo el repositorio, consultado el 2026-12-30: ADR-057, `DetailContent.kt`, `DetailScreen.kt`,
`DetailUIMapper.kt`, `common/ShortTitle.kt`, `FavoritesUIMapper.kt`, `ComicNewsUIMapper.kt`. Sin
hechos externos.
