# ADR-074: Pedir la ficha solo con los ejemplares de la González Garcés
- Status: Accepted
- Date: 2026-12-30
- Depends on: ADR-001, ADR-007, ADR-030, ADR-033

## Context
La web reparte los ejemplares de una obra en páginas de 25, los de alta más reciente primero. La app solo lee la
primera. Si el ejemplar de la Biblioteca González Garcés está en la segunda, la app dice que no hay ejemplares.

El usuario lo encontró con "El abismo del olvido" (`biblionumber=2118251`): 30 ejemplares, el de la biblioteca en la
página 2 y disponible. El error afecta a la ficha, a la búsqueda con un único resultado, que lee la ficha
(ADR-030), y a la comprobación de Favoritos (ADR-033). Los tres usan la misma petición.

La web tiene un selector de biblioteca que recarga la ficha con `viewallitems=1` y `homebranch={código}`. El usuario
lo probó en su navegador con `homebranch=BC`. En las tres páginas que guardó se comprueba:

| Página | Filas | Ejemplares de la biblioteca | Paginación |
|--------|-------|-----------------------------|------------|
| 1, sin filtro | 25 | 0 | Sí |
| 2, sin filtro | 5 | 1 | Sí |
| Con `homebranch=BC` | 1 | 1, disponible, "CE ROC abi", Comicteca | No |

Con el filtro, la tabla y las filas tienen la misma estructura. Solo falta la columna "Notas", que la app no lee. La
pestaña sigue diciendo "Exemplares ( 30 )", dato que la app tampoco lee.

**Sin ejemplares en la biblioteca.** El usuario pidió la misma ficha con un código que no existe (`homebranch=ZZZ`) para
simularlo. No hay redirección ni error. La web avisa ("A túa biblioteca non ten exemplares, amosaremos os exemplares
existentes noutras bibliotecas"), pasa el selector a todas las bibliotecas y lista los 30 ejemplares de 25 en 25. No se
ha probado con una obra real sin ejemplares en la González Garcés (`BC`); se supone que responde igual.

## Options considered
### Option A - Pedir la ficha filtrada por la biblioteca
- Pros: un solo cambio corrige los tres sitios; las mismas peticiones que hoy; mismo parser; no se pierde nada a la
  vista, porque la app no muestra otras bibliotecas.
- Cons: depende de un filtro propio de esta web; si la biblioteca tuviera más de 25 ejemplares de una obra, es
  posible que solo lleguen los 25 más recientes.
- Impact: solo la dirección de la ficha en `:data`. No cambia ningún contrato público.

### Option B - Pedir todas las páginas de ejemplares
- Pros: no depende del filtro; sin límite de ejemplares.
- Cons: más peticiones y más espera, hasta unas 50 en una obra muy repartida; más código, y hay que decidir qué
  pasa si falla una página. Choca con el espíritu de ADR-001 y ADR-007.

### Option C - No cambiar nada
- Cons: la app sigue diciendo que no hay ejemplares cuando sí los hay.

## Decision
**Opción A**: corrige los tres sitios con un solo cambio y sin peticiones nuevas.

Pregunta de la sesión principal, tras explicar la prueba sin ejemplares: "¿Aceptas el ADR-074: pedir la ficha solo con
los ejemplares de la González Garcés, sabiendo que si tuviera más de 25 ejemplares de una misma obra no se verían
todos?". Respuesta literal del usuario, transmitida por la sesión principal: "acepto el ADR-074".

Detalle de la opción A:
1. **Dirección:** `opac-detail.pl?biblionumber={id}&viewallitems=1&homebranch=BC`, la que probó el usuario. El idioma
   lo sigue añadiendo el interceptor (ADR-007).
2. **Siempre filtrada:** no hay ninguna petición de ficha sin filtro, tampoco tras la redirección de ADR-030.
3. **La app sigue filtrando por biblioteca** lo que recibe. Es imprescindible: sin ejemplares propios, la web manda
   los de otras bibliotecas.
4. **Más de 25 ejemplares propios:** no se piden más páginas. Se acepta el límite.

## Consequences
- La ficha, la búsqueda con un único resultado y Favoritos dan el mismo dato, sin peticiones nuevas.
- Un favorito guardado sin ejemplares por este error se corrige al abrir su ficha o al comprobarlo.
- Una obra sin ejemplares en la biblioteca sale como "sin ejemplares", porque la app descarta los de otras. Probado
  solo con un código inexistente; el caso real se comprueba en el móvil si aparece (`ui-models.md`, 7.19).
- **Riesgo aceptado:** con más de 25 ejemplares propios podrían faltar los más antiguos, e incluso verse "No
  disponible" si el único disponible fuera uno de ellos. No se conoce ningún caso.
- **Riesgo aceptado:** si la web deja de aplicar el filtro, vuelve el error actual, sin aviso.
- El usuario actualiza la fuente "Detalle" de `spec.md`.
- Sin dependencias, versiones ni permisos nuevos. Paso Y1 de `ui-models.md`, 7.19.

## Sources
| Fuente | Dato | Fecha |
|--------|------|-------|
| `AbismoDelOlvido1.html`, `AbismoDelOlvido2.html` y `AbismoDelOlvidoBC.html`, guardadas por el usuario (carpeta Descargas) | La tabla de Context, los parámetros del selector y el orden (`ob=dateaccessioned`, `sb=DESC`) | 2026-12-30 |
| `AbismoDelOlvidoVacio.html`, guardada por el usuario (`homebranch=ZZZ`) | Aviso, selector en `ALL`, 25 filas y paginación; ninguna fila de la González Garcés | 2026-12-30 |
| Prueba del usuario en el navegador, comunicada por la sesión principal | Dirección exacta con el filtro | 2026-12-30 |
| `OpacCatalogRemoteDataSource.kt`, `BookDetailParser.kt` y `CopyRules.kt` (repositorio) | Una sola petición de ficha para los tres usos; filtro local por biblioteca de origen | 2026-12-30 |

No se consultó la web del catálogo: el cortafuegos bloquea las peticiones automáticas desde esta máquina.
