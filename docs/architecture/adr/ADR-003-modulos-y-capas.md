# ADR-003: Estructura de módulos y capas
- Status: Accepted (dependencias de :domain sustituidas por ADR-009; tipo de :data sustituido por ADR-010; paquete de :app sustituido por ADR-028)
- Date: 2026-12-04
- Depends on: ADR-001, ADR-002

## Context
El proyecto tiene un único módulo `:app`, generado por la plantilla. Hay que decidir:

- Cómo se reparte el código en módulos Gradle.
- Qué capas existen.
- Qué puede depender de qué.

Se decide ahora porque condiciona los contratos (`contracts.md`), la inyección de
dependencias, el cliente HTTP y el parseo (ADR-004 en adelante).

Factores del proyecto:

- **ADR-001** exige que el parseo HTML quede aislado en la capa de datos, detrás de
  contratos de dominio.
- **ADR-002** fija Kotlin 2.2.10, AGP 9.5.3, compileSdk 37 y minSdk 26.
- **El developer es un agente.** Las reglas que impone el compilador son más fiables que las
  que dependen de que el reviewer las detecte.
- **App pequeña:** búsqueda, resultados y ficha en la v1. El usuario prevé a corto plazo
  una pestaña "Buscados" (obras seleccionadas con su disponibilidad), que combinará datos
  locales y remotos.
- Solo tests unitarios por ahora (CLAUDE.md).

Recomendaciones oficiales verificadas (2026-12-04):

- Capa de UI y capa de datos bien definidas, y repositorios aunque haya una sola fuente:
  *Strongly recommended*.
- Capa de dominio con casos de uso: *Recommended in big apps*, o cuando se reutiliza lógica
  entre ViewModels.
- Modularización: advierte contra la granularidad excesiva, destaca el control de
  visibilidad como beneficio clave y recomienda módulos Kotlin/JVM puros cuando sea
  posible.
- La caché y la combinación de fuentes de datos pertenecen a la capa de datos
  (repositorio o fuente de datos), no a los casos de uso.

## Options considered

### Decisión 1 - Granularidad de módulos

#### Option A - Un solo módulo `:app` con paquetes por capa
- Pros: lo más simple, sin configuración adicional.
- Contras:
  - Nada impide que la UI use el parser HTML. Solo lo detectaría el reviewer.
  - Todo el código depende de Android.

#### Option B - Tres módulos: `:app`, `:domain`, `:data`
- Pros:
  - El compilador hace cumplir las fronteras.
  - Dominio y datos en Kotlin/JVM puro.
- Contras: la UI vive en `:app`, que depende de `:data` para conectar las piezas. Una
  pantalla podría importar por error clases públicas de `:data`.

#### Option B' - Cuatro módulos: `:app`, `:presentation`, `:domain`, `:data` (propuesta del usuario)
- Pros:
  - Todo lo de B, más que `:presentation` solo ve `:domain`, así que la UI no puede usar
    el parser ni el cliente HTTP.
  - `:app` queda como punto de entrada y conexión de dependencias, que es el patrón de
    "app module" de Google.
- Contras: dos módulos Android, por lo que la configuración de Compose se repite en dos
  `build.gradle.kts`.

#### Option C - Por funcionalidad y núcleo (`:feature:*`, `:core:*`, `build-logic`)
- Pros: escala bien.
- Contras: granularidad excesiva para dos o tres pantallas, que es el problema contra el que
  advierte Google.

### Decisión 2 - Casos de uso en la capa de dominio

#### Option A - Sin casos de uso en la v1
Se introducirían cuando una lógica se repita en dos ViewModels o un ViewModel combine
varios repositorios.
- Pros: menos clases. Sigue la recomendación de Google para apps pequeñas.
- Contras: el patrón no es homogéneo. Al llegar "Buscados", unas pantallas usarían casos de
  uso y otras no.

#### Option B - Casos de uso desde la v1
- Pros:
  - Patrón homogéneo desde el principio.
  - La pestaña "Buscados", prevista a corto plazo, encajará sin cambiar el estilo.
- Contras: en la v1, `SearchBooksUseCase` y `GetBookDetailUseCase` solo reenvían la llamada
  al repositorio.

### Decisión 3 - Cómo de estricta es la regla para los ViewModels

#### Option A - Estricta: los ViewModels solo dependen de casos de uso
- Pros: una regla sin excepciones y fácil de verificar.
- Contras: toda operación nueva necesita su caso de uso.

#### Option B - Flexible: repositorios directamente en los casos triviales
- Pros: menos clases.
- Contras: hay que decidir caso por caso qué es "trivial".

### Propuesta resultante del debate con el usuario (2026-12-04)
- Decisión 1: **Option B'** (cuatro módulos).
- Decisión 2: **Option B** (casos de uso desde la v1).
- Decisión 3: **Option A** (regla estricta).

#### Módulos

| Módulo | Tipo | Responsabilidad | Depende de |
|--------|------|-----------------|------------|
| `:app` | Android application | `Application`, `MainActivity`, conexión de implementaciones con interfaces (DI), punto de entrada | `:presentation`, `:domain`, `:data` |
| `:presentation` | Android library (Compose) | Pantallas Compose, ViewModels, modelos UiState/UiEvent, tema | `:domain` |
| `:domain` | Kotlin/JVM | Modelos de dominio, interfaces de repositorio, errores de dominio, casos de uso | Solo stdlib de Kotlin y `kotlinx-coroutines-core` |
| `:data` | Kotlin/JVM (provisional, ver Consequences) | Implementaciones de repositorio y fuentes de datos (remota: HTTP y parseo HTML; local: persistencia, no hay en la v1) | `:domain` |

```mermaid
graph TD
    app[":app<br/>(Android application)"]
    presentation[":presentation<br/>(Android library, Compose)"]
    domain[":domain<br/>(Kotlin/JVM)"]
    data[":data<br/>(Kotlin/JVM)"]
    app --> presentation
    app --> domain
    app --> data
    presentation --> domain
    data --> domain
```

#### Reglas de dependencia
1. `:domain` no depende de ningún otro módulo del proyecto, ni de Android, ni de librerías de
   red o HTML.
2. `:presentation` depende solo de `:domain`. Nunca de `:data`.
3. `:data` depende solo de `:domain`. Nunca de `:presentation` ni de `:app`.
4. `:app` es el único módulo que conoce a todos y solo los conecta. No contiene pantallas,
   lógica de negocio ni parseo.
5. Ningún ciclo de dependencias.

#### Reglas de capas
1. Los ViewModels (en `:presentation`) **solo** reciben casos de uso en su constructor.
   Nunca interfaces de repositorio ni clases de `:data`.
2. Hay un caso de uso por operación de negocio, en `:domain`. En la v1 son
   `SearchBooksUseCase` y `GetBookDetailUseCase`. Las firmas concretas se definirán en
   `contracts.md`.
3. Los casos de uso dependen de interfaces de repositorio de `:domain`. No conocen
   implementaciones.
4. La caché, la combinación de fuentes de datos y la limitación de peticiones viven en
   `:data` (repositorio o fuente de datos), no en los casos de uso.
5. El parseo HTML y el cliente HTTP son `internal` en `:data`. Su API pública se limita a lo
   que `:app` necesita para conectar las implementaciones.

#### Estructura interna de `:data` (añadida a petición del usuario)

```
:data
├── repository/        implementaciones de las interfaces de repositorio de :domain
├── datasource/
│   ├── remote/        acceso al OPAC: peticiones HTTP + parseo HTML
│   └── local/         persistencia en el dispositivo (vacío en la v1)
└── model/             modelos internos de las fuentes de datos
```

1. **Las fuentes de datos son `internal` en `:data`.** Solo las usan los repositorios del
   propio módulo. Ni los casos de uso ni `:presentation` pueden acceder a ellas.
2. **Cada fuente de datos trabaja con un único origen.** La remota trabaja con el OPAC y la
   local con el almacenamiento del dispositivo.
3. **Cada fuente de datos se define como una interfaz `internal` con su implementación**,
   para que los tests unitarios del repositorio usen fuentes falsas (*fakes*) en lugar de
   peticiones reales.
4. **Los repositorios reciben sus fuentes de datos por constructor** y deciden de cuál sale
   cada dato. La caché, si se añade, vive en el repositorio o en una fuente local.
5. **Los modelos de las fuentes de datos (`model/`) no salen de `:data`.** El repositorio
   los convierte a modelos de `:domain`.
6. **Nombres:**
   - Fuentes de datos: `<Dato><Remote|Local>DataSource`, por ejemplo
     `CatalogRemoteDataSource`.
   - Implementaciones: prefijo descriptivo o `Default`, por ejemplo
     `DefaultCatalogRepository`.
   - Fakes de test: prefijo `Fake`.

#### Detalles propuestos por el architect (sin debate específico; revisar al aceptar)
- **Plugins de convención (`build-logic`): no.** Con dos módulos Android y dos JVM basta el
  version catalog (`gradle/libs.versions.toml`). Se reconsiderará si el número de módulos
  crece.
- **Paquetes:** `com.javiervav.librarycatalog.{app,presentation,domain,data}`, uno por
  módulo, con el `namespace` coherente en los módulos Android.
- **Dependencias entre módulos:** `implementation` por defecto. `api` solo si un tipo de un
  módulo aparece en la API pública de otro y está justificado.
- **Tests unitarios:** en el `src/test` de cada módulo. Los de `:domain` y `:data` corren en
  JVM pura.
- **Módulos Kotlin/JVM:** plugin `org.jetbrains.kotlin.jvm` 2.2.10 (ADR-002) y toolchain de
  Java 17.

## Decision
Se adopta la "Propuesta resultante del debate con el usuario", incluidos los detalles
propuestos por el architect y la estructura interna de `:data`:

- **Cuatro módulos.**
  - `:app`: Android application, punto de entrada y conexión de dependencias.
  - `:presentation`: Android library con Compose, ViewModels y UiState/UiEvent.
  - `:domain`: Kotlin/JVM, con modelos, interfaces de repositorio, errores y casos de uso.
  - `:data`: Kotlin/JVM provisional, con repositorios y fuentes de datos remota y local.
- **Casos de uso desde la v1**, uno por operación.
- **Regla estricta:** los ViewModels solo dependen de casos de uso.
- **Fuentes de datos `internal` en `:data`**, definidas como interfaz más implementación y
  ocultas tras los repositorios.

Motivo:
- El compilador impide que la UI acceda a la red o al parseo, lo que hace cumplir el
  aislamiento exigido por ADR-001.
- El patrón es homogéneo y está preparado para la pestaña "Buscados" prevista a corto
  plazo.
- El dominio y los datos se prueban en JVM pura.
- El coste es moderado para el tamaño de la app.

Aprobado por el usuario el 2026-12-04.

## Consequences

- **Tarea para el developer:** crear los módulos `:presentation`, `:domain` y `:data`.
  Mover a `:presentation` el tema y las pantallas que hoy están en `:app`. Configurar las
  dependencias según las reglas y comprobar que `./gradlew build` y los tests unitarios
  pasan. Depende de que la tarea del ADR-002 esté hecha.
- **`:data` es JVM puro de forma provisional.** Se confirmará en el ADR del cliente HTTP y el
  parseo HTML, verificando que las librerías elegidas funcionan en JVM. Si no, `:data` pasará
  a ser una librería Android sin cambiar las reglas de dependencia.
- **Fuente de datos local:** no existe en la v1, porque la spec excluye caché y
  almacenamiento. Cuando se añada (por ejemplo, para "Buscados" o una caché persistente),
  probablemente use una librería de Android como Room o DataStore (no verificado). En ese
  caso habrá que elegir entre convertir `:data` en librería Android o separar la
  persistencia en un módulo propio. Se decidirá en el ADR de esa funcionalidad.
- **Coste aceptado:**
  - Dos clases de caso de uso que en la v1 solo reenvían la llamada.
  - La configuración de Compose se repite en `:app` y `:presentation`.
- **Cumplimiento:** las reglas de dependencia entre módulos las impone Gradle. Las reglas de
  capas (por ejemplo, "ViewModels solo con casos de uso") las comprueba el reviewer. Más
  adelante se podría automatizar con una herramienta de tests de arquitectura (no evaluada).
- **Futuro, "Buscados":** encaja sin cambiar la estructura. La combinación de favoritos
  locales con la disponibilidad remota se ubicará en un caso de uso o en un repositorio
  compuesto de `:data`, según su propio ADR. Requerirá además revisar la política de
  peticiones (ADR-001 y ADR-007) y elegir la persistencia local.
- **Documentos que se crearán al aceptar:** `modules.md` (estructura y reglas) y las
  primeras entradas de `conventions.md`.

## Sources
| Fuente | Dato verificado | Fecha de consulta |
|--------|-----------------|-------------------|
| https://developer.android.com/topic/architecture/recommendations | Prioridades: capas de UI y datos *Strongly recommended*; capa de dominio *Recommended in big apps*; ViewModels en la capa de UI; DI recomendada | 2026-12-04 |
| https://developer.android.com/topic/modularization | Beneficios (control de visibilidad) y riesgos (granularidad excesiva) de la modularización | 2026-12-04 |
| https://developer.android.com/topic/modularization/patterns | Tipos de módulo (app, feature, data, common); `implementation` frente a `api`; preferir módulos Kotlin/JVM; version catalog y plugins de convención | 2026-12-04 |
| https://developer.android.com/topic/architecture/data-layer | Responsabilidades del repositorio; fuentes de datos ocultas tras el repositorio, una por origen, recibidas por constructor; caché en repositorio o fuente de datos; nombres `<Dato><Remote/Local>DataSource`; modelos separados cuando el origen no coincide con lo que espera la app | 2026-12-04 |
| https://developer.android.com/topic/architecture/recommendations | Preferir fakes a mocks; prefijo `Default` / `Fake` en implementaciones | 2026-12-04 |
| https://github.com/Kotlin/kotlinx.coroutines/releases | kotlinx-coroutines 1.11.0 (última estable, compilada con Kotlin 2.2.20). El año de publicación (mayo) no figura en la página y se asume 2026 | 2026-12-04 |
