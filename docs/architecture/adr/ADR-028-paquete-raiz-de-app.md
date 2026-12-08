# ADR-028: Paquete raíz de `:app`
- Status: Accepted (2026-12-08)
- Date: 2026-12-08
- Depends on: ADR-003

## Context
ADR-003 (Accepted) fija, entre los "detalles propuestos por el architect (sin debate
específico)", los paquetes `com.javiervav.librarycatalog.{app,presentation,domain,data}`,
uno por módulo y con el `namespace` coherente en los módulos Android.

El código de B1 a B6 cumple ese detalle en `:presentation`, `:domain` y `:data`, pero no
en `:app`:
- `app/build.gradle.kts`: `namespace = "com.javiervav.librarycatalog"` y
  `applicationId = "com.javiervav.librarycatalog"`, los valores de la plantilla de
  Android Studio.
- `MainActivity` y `LibraryCatalogApplication` están en `com.javiervav.librarycatalog`,
  `AppInfoModule` en `com.javiervav.librarycatalog.di` y el tema de la plantilla en
  `com.javiervav.librarycatalog.ui.theme` (provisional hasta B7, que lo mueve a
  `:presentation`).

El usuario pidió documentar los paquetes actuales en lugar de mover las clases
(`docs/open-questions.md`, 2026-12-08). Como contradice un ADR aceptado, hace falta este
ADR. Conviene decidirlo ahora: B7 mueve el tema y la corrección de B6 toca
`AppInfoModule`, así que cualquier traslado de clases de `:app` es más barato antes.

Hechos verificados (2026-12-08, documentación oficial "Configure the app module"):
- El `namespace` es el paquete de las clases generadas `R` y `BuildConfig` del módulo, y
  *"should always match your project's base package name, where you keep your activities
  and other app code"*.
- Al crear un proyecto, el `namespace` y el `applicationId` toman el paquete elegido.
  Recomendación oficial: *"Keep the application ID the same as the namespace"* y *"In
  most cases, you should keep the namespace and application ID the same, as they are by
  default"*.
- Se pueden separar: con el `applicationId` explícito, cambiar el `namespace` no lo
  cambia.

No verificado: que ninguna herramienta del proyecto (Hilt, Lint, R8) dependa del paquete
`.app`. No se espera ninguna dependencia: Hilt genera código en el paquete de cada clase
anotada y las reglas de conservación de ADR-019 aún no existen.

## Options considered

### Option A - Paquete raíz para `:app` (documentar el código actual)
`:app` usa `com.javiervav.librarycatalog` como `namespace` y paquete base, igual que su
`applicationId`. Los demás módulos siguen en `.presentation`, `.domain` y `.data`.
- Pros:
  - Sigue la recomendación oficial (`namespace` = `applicationId` = paquete base).
  - Es el valor por defecto de la plantilla; no se mueve código.
  - No hay colisión de `namespace`: cada librería tiene el suyo (`.presentation`,
    `.data`).
- Contras:
  - Los paquetes de los módulos ya no siguen el patrón uniforme `.{módulo}`. El paquete de
    `:app` es prefijo de los demás; solo el módulo Gradle distingue a qué módulo
    pertenece una clase (el reviewer lo ve en la ruta del fichero).
- Impacto: sustituye a ADR-003 solo en el paquete de `:app`.

### Option B - Mantener ADR-003: mover `:app` a `.app`
`namespace = "com.javiervav.librarycatalog.app"`; las clases de `:app` pasan a
`com.javiervav.librarycatalog.app` y sus subpaquetes; el `applicationId` no cambia.
- Pros:
  - Patrón uniforme `com.javiervav.librarycatalog.{módulo}`; no hace falta ADR.
- Contras:
  - `namespace` distinto del `applicationId`, en contra de la recomendación oficial
    ("keep them the same").
  - Tarea de developer para mover clases, el manifiesto y los imports de `R`.

### Recomendación del architect
Option A. Sigue la guía oficial y evita mover código; la uniformidad de la opción B era
un detalle que el architect añadió en ADR-003 sin debate específico. La incertidumbre es
pequeña: que alguna herramienta dependa del paquete `.app` (no se espera).

### Estado del debate
- 2026-12-08: al documentar los paquetes actuales, el architect detecta el conflicto con
  ADR-003 y presenta las opciones A (ADR nuevo) y B (mover clases). Recomienda A. El
  usuario elige **A**.
- 2026-12-08: el usuario acepta el ADR.

## Decision
Opción A. El `namespace` de `:app` es igual a su `applicationId`,
`com.javiervav.librarycatalog`, y es su paquete base; sus subpaquetes cuelgan de él.
`:presentation`, `:domain` y `:data` siguen en `com.javiervav.librarycatalog.presentation`,
`.domain` y `.data`. Motivo: sigue la recomendación oficial de Android (`namespace` =
`applicationId` = paquete base) y no obliga a mover código. Sustituye a ADR-003 solo en el
paquete de `:app`.

## Consequences
- **Sustituye a ADR-003 solo en el paquete de `:app`.** Al aceptar, la línea de estado
  de ADR-003 añade "paquete de :app sustituido por ADR-028".
- **Regla:** el `namespace` de `:app` es igual a su `applicationId`,
  `com.javiervav.librarycatalog`, y es su paquete base (`MainActivity`, la clase
  `Application`); los subpaquetes de `:app` cuelgan de él (`di`, y `ui.theme` hasta B7).
  `:presentation`, `:domain` y `:data` siguen en `.presentation`, `.domain` y `.data`,
  con su `namespace` igual al paquete.
- **Código:** sin cambios; el código actual ya cumple.
- **Documentos que se actualizarán al aceptar:**
  - `conventions.md` ("Módulos y dependencias"): regla de paquetes.
  - `modules.md`: línea "Paquetes".
  - `contracts.md` (sección 1): quitar la nota de pendiente y documentar los paquetes de
    `:app`; subpaquete `di` de `AppInfoModule`.
  - `README.md`: índice y línea de estado de ADR-003.
  - `docs/open-questions.md`: cerrar la pregunta del 2026-12-08 sobre el paquete de
    `:app`.
- **Tarea para el developer:** ninguna.

## Sources
| Fuente | Dato verificado | Fecha de consulta |
|--------|-----------------|-------------------|
| https://developer.android.com/build/configure-app-module | `namespace` = paquete de `R`/`BuildConfig` y del código base; `namespace` y `applicationId` iguales por defecto y recomendados iguales; se pueden separar con `applicationId` explícito | 2026-12-08 |
| `app/build.gradle.kts`, `data/build.gradle.kts`, `presentation/build.gradle.kts` (repositorio, rama `feature/base`) | `namespace` y `applicationId` actuales | 2026-12-08 |
| `app/src/main/java/com/javiervav/librarycatalog/` (repositorio) | Paquetes actuales de `:app` | 2026-12-08 |
