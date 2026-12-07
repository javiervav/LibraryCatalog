# ADR-026: Revisión del usuario por bloques
- Status: Accepted
- Date: 2026-12-07
- Depends on: ADR-018, ADR-020, ADR-021

## Context
ADR-021 (Accepted, 2026-12-06) trocea cada pantalla en 7 pasos por capas y fija, en el
punto 3 de su propuesta, que "al developer se le encarga un paso por tarea; el usuario
revisa entre pasos". Su motivo era que el usuario quería revisar el código poco a poco.

El 2026-12-07, al planificar la implementación, el usuario indica que el número de
intervenciones le resulta excesivo. Con ADR-021 serían unas 20 revisiones (base común,
búsqueda y ficha), más 20 a 40 intervenciones para pasar informes entre developer y
reviewer, porque no se comunican entre sí.

Hechos del proceso:
- El developer y el reviewer son subagentes (`CLAUDE.md`, "How roles run"). Según la
  documentación de Claude Code (verificada el 2026-12-07), cada subagente trabaja con su
  propio contexto y devuelve su resultado a la conversación que lo lanzó. Para flujos de
  varios pasos, la documentación indica pedir a la conversación principal que use los
  subagentes en secuencia y pase a cada uno el contexto del anterior.
- Un subagente solo puede lanzar a otro o enviarle mensajes si tiene las herramientas
  para ello. `developer.md` y `reviewer.md` no las incluyen, así que la coordinación pasa
  por la conversación principal.
- El developer trabaja en una rama `feature/<nombre>` y hace commits locales pequeños
  (`developer.md`). El reviewer revisa con `git diff` y `git log` y devuelve bloqueos,
  desviaciones, sugerencias, preguntas y un veredicto (`reviewer.md`, ADR-018).
- `CLAUDE.md` exige aprobación explícita del usuario para decisiones de arquitectura y
  diseños. No fija con qué frecuencia revisa el usuario el código: eso lo fija ADR-021.

Este ADR solo cambia **con qué frecuencia revisa el usuario**. El troceado en pasos, su
orden, la definición de paso terminado y la omisión de pasos vacíos de ADR-021 no
cambian.

## Options considered

### Option A - Mantener ADR-021 y automatizar el paso de informes
- Pros: revisiones pequeñas, de una capa.
- Contras: unas 20 intervenciones del usuario, que es lo que se quiere reducir.

### Option B - Revisión por bloque, con revisión automática de cada paso
Los pasos se encadenan dentro de un bloque (base común, búsqueda y ficha). Tras cada
paso, el reviewer lo revisa; los bloqueos vuelven al developer. El usuario revisa una
vez por bloque.
- Pros: unas 3 intervenciones, más las paradas por dudas; cada paso sigue revisado y con
  su commit, lo que permite revisar el bloque commit a commit.
- Contras: revisiones del usuario grandes (una pantalla); un error de concepto en un paso
  temprano que el reviewer no detecte puede obligar a rehacer pasos posteriores.
- Impacto: cambia las reglas de proceso de `conventions.md` y `modules.md` que dicen que
  el usuario revisa entre pasos.

### Option C - Todo de una vez
Base común y las dos pantallas en una sola ejecución; el usuario revisa al final.
- Pros: 1 intervención.
- Contras: revisión enorme; los errores se acumulan durante más tiempo; cualquier duda
  la detiene igualmente.

### Estado del debate
- 2026-12-07: el architect presenta A, B y C y recomienda B, con encadenamiento solo si
  el reviewer aprueba, parada automática ante dudas de arquitectura o diseño y HTML del
  OPAC preparado antes de empezar. Incertidumbre señalada: cómo funciona el ciclo
  developer-reviewer sin supervisión durante 7 pasos; se propone usar la base común como
  prueba. El usuario elige **B**.

### Propuesta (Option B)
1. **Bloques:** base común, búsqueda y resultados, y ficha. Un bloque nuevo (por ejemplo,
   una pantalla futura) sigue la misma regla.
2. **Una tarea = un paso**, como en ADR-021: cada paso es un encargo separado al
   developer, que no adelanta trabajo de pasos posteriores y lo deja en sus commits.
3. **Revisión automática de cada paso:** al terminar un paso, el reviewer revisa sus
   commits. Si hay bloqueos, se devuelven al developer y se revisa de nuevo, como máximo
   **dos vueltas** por paso.
4. **Encadenamiento:** el paso siguiente solo empieza si el reviewer aprueba el anterior
   sin bloqueos y el paso cumple la definición de terminado (compila, tests y `./gradlew
   lint` sin errores ni avisos; ADR-020, ADR-021).
5. **Se devuelven al developer solo los bloqueos.** Las desviaciones menores y las
   sugerencias se acumulan para el usuario; no las decide la coordinación.
6. **Parada inmediata** (se avisa al usuario y no se sigue) si:
   - el developer o el reviewer plantean una pregunta para el architect o el designer,
     o el developer anota algo en `docs/open-questions.md`;
   - quedan bloqueos tras dos vueltas;
   - un paso necesita algo que no está en un ADR aceptado o un diseño aprobado.
7. **Revisión del usuario al final del bloque:** recibe un resumen con los informes de
   cada paso (developer y reviewer), las sugerencias acumuladas y la lista de commits.
   Lo que pida cambiar se encarga como tarea nueva antes de empezar el bloque siguiente.
8. **Datos previos:** las copias del HTML del OPAC de una pantalla se guardan antes de
   empezar su bloque (`conventions.md`, Tests). Si faltan, la coordinación para antes del
   paso 2 (parser).
9. **Prueba con la base común:** el primer bloque sirve para comprobar que el ciclo
   funciona. Si no da buen resultado, el usuario puede volver a una cadencia más fina con
   un ADR nuevo.

## Decision
Se adopta la **Option B**, según la "Propuesta (Option B)" de este ADR (puntos 1 a 9):
pasos encadenados dentro de cada bloque, revisión automática de cada paso por el
reviewer, devolución al developer solo de los bloqueos (máximo dos vueltas), parada
inmediata ante dudas o bloqueos persistentes, y revisión del usuario al final de cada
bloque.

Motivo:
- Reduce las intervenciones del usuario de unas 20 a unas 3, más las paradas.
- Cada paso sigue revisado por el reviewer y con sus commits.
- Las decisiones de arquitectura y diseño siguen pasando por el usuario (parada
  inmediata).

Aprobado por el usuario el 2026-12-07.

## Consequences
- **Beneficios:** unas 3 revisiones del usuario en lugar de unas 20; cada paso sigue
  revisado por el reviewer y con sus commits.
- **Costes aceptados:** revisiones del usuario más grandes; riesgo de rehacer pasos si un
  error temprano pasa la revisión automática.
- **Sustituye:** en ADR-021, la parte "el usuario revisa entre pasos" del punto 3 de su
  propuesta. Al aceptar, el estado de ADR-021 pasa a "Accepted (revisión del usuario entre
  pasos sustituida por ADR-026)". El resto de ADR-021 sigue vigente.
- **Documentos que se actualizarán al aceptar:**
  - `modules.md`, "Orden de implementación": "el usuario revisa entre pasos" pasa a la
    regla de bloques.
  - `conventions.md`, "Orden de implementación": reglas de bloque, revisión automática,
    encadenamiento y parada.
  - `ui-models.md`, sección 7: cada pantalla es un bloque.
  - `README.md`: índice.
- **Seguimiento para el usuario (fuera de arquitectura):** la coordinación la hace la
  conversación principal de Claude Code, no el architect. Para no repetirla en cada
  encargo, el usuario puede añadirla a `CLAUDE.md` (el architect puede proponer el texto).
  La organización de ramas (por ejemplo, una rama `feature/` por bloque) también es
  gobernanza de `CLAUDE.md`.
- **Tarea para el developer:** ninguna sobre código existente.

## Sources
| Fuente | Dato verificado | Fecha de consulta |
|--------|-----------------|-------------------|
| https://code.claude.com/docs/en/sub-agents | Cada subagente trabaja en su propio contexto y devuelve el resultado a la conversación principal; para flujos de varios pasos, "ask Claude to use subagents in sequence", y la conversación principal pasa el contexto al siguiente; un subagente puede lanzar otros o enviar mensajes (`SendMessage`) solo si tiene esas herramientas | 2026-12-07 |
| `.claude/agents/developer.md`, `.claude/agents/reviewer.md` | Herramientas de cada rol (sin herramientas para lanzar agentes ni enviar mensajes); rama `feature/<nombre>` y commits locales del developer; formato del informe del reviewer | 2026-12-07 |
| `CLAUDE.md` | Aprobación del usuario para decisiones de arquitectura y diseños; developer y reviewer como subagentes | 2026-12-07 |
