# ADR-061: Consulta automática de novedades al abrir la app, una vez al día
- Status: Accepted
- Date: 2026-12-29
- Depends on: ADR-001, ADR-007, ADR-025, ADR-060

## Context
ADR-001 y ADR-007 (Accepted) dicen que las peticiones al OPAC se hacen **solo a petición del
usuario**. El usuario ha elegido un aviso ("Etiqueta nuevo y puntito"), ofrecido como: la app pide el
RSS al abrirse, como mucho una vez al día, nunca en segundo plano. Es la primera petición que no nace
de una acción concreta sobre el catálogo, así que exige sustituir en parte esa regla.

El diseño Approved concreta:
- "abrir la app" es un arranque nuevo; volver de segundo plano no cuenta;
- si la consulta falla, no se ve nada "y se reintenta en la siguiente apertura".

Entrar en Novedades y pasar de página sí son acciones del usuario: no necesitan excepción.

`robots.txt` no veta la ruta, pero pide `Crawl-Delay: 300` y `Visit-time: 0200-0745`. Una consulta
automática se parece más a un rastreador que una búsqueda. Con uno o dos móviles, son una o dos
peticiones al día.

## Options considered
### Punto 1 - Cuándo se pregunta
- **A (recomendada): al crearse la actividad, como mucho una vez por día natural.** Cumple el diseño y
  no necesita permisos ni tareas programadas. Límite: si Android mantiene la app viva varios días, el
  puntito no se actualiza hasta el siguiente arranque.
- B: también al volver de segundo plano, con el mismo tope diario. El aviso llega antes, pero cambia el
  diseño aprobado.
- C: solo al entrar en Novedades. ADR-001 queda intacto, pero no hay puntito. Contradice lo elegido.
- D: en segundo plano (WorkManager). Descartada por el usuario.

### Punto 2 - Qué pasa si falla
El tope de "una vez al día" y "se reintenta en la siguiente apertura" chocan cuando el servidor
responde con un error: cada apertura sería otra petición a un servidor que está rechazando la app.
- **A (recomendada): depende de si la petición salió del móvil.** Sin conexión (no se encuentra o no se
  alcanza el servidor), se reintenta en la siguiente apertura. Si el servidor respondió con un error, se
  agotó el tiempo o la respuesta no es válida, se espera al día siguiente.
- B: reintentar siempre en la siguiente apertura, como dice el diseño. Puede superar una petición al
  día y repetirla contra un filtro.
- C: contar siempre el intento. Abrir la app sin cobertura dejaría sin aviso ese día.

## Recomendación del architect
**A en los dos puntos.** El punto 2 matiza una frase del diseño para cumplir las palabras del usuario
("como mucho una vez al día"); si lo acepta, el designer ajusta esa frase. Incertidumbre: cuántos días
seguidos puede seguir viva la app en su móvil.

Reglas que acompañan a la opción A:
1. Una sola petición por consulta. Nunca se piden portadas, fichas ni más páginas al abrir.
2. No retrasa ni bloquea el arranque. Un fallo no se muestra.
3. Sin permisos, notificaciones, alarmas ni WorkManager.
4. El tope diario se aplica en `:data`, no en la pantalla.
5. Un interruptor en `:data` apaga la consulta con una línea si la Rede lo pide o hay señales de bloqueo.

## Decision
**Opción A en los dos puntos**, con las cinco reglas de la recomendación. Al abrir la app se pide **solo
el RSS**, nunca la lista ni otra página.

Palabras del usuario, transmitidas literalmente por la sesión principal: "acepto consultar el RSS al abrir
la app y aplica la spec" (2026-12-29). El punto 2 (esperar al día siguiente si el servidor responde con
error) no lo comentó por separado; se acepta como parte del ADR recomendado.

## Consequences
- **Sustituye en parte a ADR-001** ("solo a petición del usuario") y **a ADR-007, punto 5**, con esta
  única excepción. Todo lo demás sigue igual: nada en segundo plano, precargado ni masivo.
- Al aceptar: líneas de estado de ADR-001 y ADR-007, y la regla de peticiones de `conventions.md`.
- Coste aceptado: algo más de riesgo de bloqueo del operador, y el servidor ve una conexión diaria de
  la app aunque no se busque nada.

## Sources
| Fuente | Dato | Fecha |
|--------|------|-------|
| ADR-001 y ADR-007 | Reglas que se sustituyen en parte | 2026-12-29 |
| [novedades-comic.md](../../design/screens/novedades-comic.md), secciones 0 y 5 | Palabras del usuario y comportamiento aprobado | 2026-12-29 |
| https://catalogo-rbgalicia.xunta.gal/robots.txt | Ruta no vetada; `Crawl-Delay` y `Visit-time` | 2026-12-29 |
