# ADR-049: Artefacto `coil` en `:app` para registrar el `ImageLoader` único
- Status: Accepted
- Date: 2026-12-17
- Depends on: ADR-047, ADR-048

## Context
ADR-047 (Accepted, 2026-12-17) da a `:app` el artefacto `io.coil-kt.coil3:coil-core` 3.6.3 para
que `LibraryCatalogApplication` implemente `SingletonImageLoader.Factory`. Al implementar el paso
C5 (`ui-models.md`, 7.8) el developer comprobó que no compila
(`e: LibraryCatalogApplication.kt:6:14 Unresolved reference 'SingletonImageLoader'`) y lo anotó
en `docs/open-questions.md`: `SingletonImageLoader` y su `Factory` no están en `coil-core`, sino
en `io.coil-kt.coil3:coil`. `:app` depende de `:presentation` como `implementation`, así que el
`coil` que trae `coil-compose` no está en el classpath de compilación de `:app`.

Este ADR **sustituye en parte a ADR-047**: solo el artefacto Coil que declara `:app`. El resto
de ADR-047 (Coil 3.6.3, `coil-compose` en `:presentation`, `coil-core` y `coil-network-okhttp`
en `:data`, `ImageLoader` en `:data`, `CoverImageKey`, sin `coil-gif` ni `coil-svg`) no cambia.

### Hechos verificados (2026-12-17)
- Documentación oficial de Coil ("Getting started", artefactos): `coil` es "the default artifact
  which depends on `io.coil-kt.coil3:coil-core`. It includes a singleton `ImageLoader` and
  related extension functions"; `coil-core` es "a subset of `io.coil-kt.coil3:coil` which
  **does not** include the singleton `ImageLoader`". Para apps Android recomienda implementar
  `SingletonImageLoader.Factory` en la `Application` (lo que ya fija ADR-047).
- Metadatos de Gradle de `coil-android` 3.6.3 (`.module`): la variante
  `androidApiElements-published` depende de `io.coil-kt.coil3:coil-core` 3.6.3 y de
  `kotlin-stdlib` 2.4.10. Es decir, `coil` expone `coil-core` como **`api`**: quien declara
  `coil` compila también contra `ImageLoader`, `PlatformContext` y el resto de `coil-core`. El
  POM (`coil-android-3.6.3.pom`) lo confirma: `coil-core-android` 3.6.3, ámbito `compile`.
- POM de `coil-compose-android` 3.6.3: depende de `coil-android` 3.6.3 (ámbito `compile`), así
  que `coil` ya está en el APK en tiempo de ejecución a través de `:presentation`.
- Repositorio (lectura): `gradle/libs.versions.toml` tiene la versión `coil = "3.6.3"` y los
  alias `coil-compose`, `coil-core` y `coil-network-okhttp`; `app/build.gradle.kts` declara hoy
  `implementation(libs.coil.core)` (paso C1).

### No verificado
- Que el build y `./gradlew lint` queden sin avisos con el cambio: lo comprueba el developer al
  compilar en C5.

## Options considered
### Option A - `:app` declara `coil` en lugar de `coil-core`
- Pros: una sola línea en `:app`; el artefacto que la documentación asocia al singleton;
  `coil-core` llega como `api` (verificado en los metadatos), así que `ImageLoader` y
  `PlatformContext` siguen resolviéndose.
- Contras: ninguno conocido; depende de que Gradle respete la variante `api` (verificado en
  los metadatos, no compilado por el architect).

### Option B - `:app` declara `coil` además de `coil-core`
- Pros: declara de forma explícita todo lo que `:app` usa directamente.
- Contras: una línea redundante (`coil` ya expone `coil-core`).

### Option C - Otra forma de registrar el cargador sin `coil`
- Descartada: `SingletonImageLoader.setSafe` y `setSingletonImageLoaderFactory` también están en
  `coil` (dato del developer y de la documentación); no hay alternativa en `coil-core`.

## Recomendación del architect
**Opción A**, con la opción B como respaldo sin nueva decisión: si al compilar falta algún
símbolo de `coil-core` en `:app`, el developer conserva también `libs.coil.core`. Las dos caben
en lo que el usuario aceptó ("añadir `io.coil-kt.coil3:coil` 3.6.3 a `:app`").

## Decision
Aceptada el 2026-12-17. Palabras del usuario, transmitidas literalmente por la sesión
principal: "Acepto ambas" (la primera de las dos decisiones era añadir
`io.coil-kt.coil3:coil` 3.6.3 a `:app`).

- Catálogo: alias nuevo `coil = { group = "io.coil-kt.coil3", name = "coil", version.ref = "coil" }`
  (versión `coil`, 3.6.3; mismo grupo y versión que el resto de Coil). En el código Gradle es
  `libs.coil`.
- `:app`: `implementation(libs.coil)` **en lugar de** `implementation(libs.coil.core)` (opción
  A). Si no compila sin `coil-core`, se mantienen las dos (opción B), y el developer lo indica en
  su informe como decisión Minor.
- El alias `coil-core` sigue en el catálogo para `:data`.
- Por qué: `SingletonImageLoader` y `SingletonImageLoader.Factory` solo existen en `coil`.

## Consequences
- **APK:** no entra código nuevo; `coil` ya llegaba en ejecución por `coil-compose`
  (`:presentation`). Sin permisos nuevos (C1 ya comprobó el manifiesto fusionado; el developer
  lo vuelve a mirar en C5).
- **Licencia:** Apache 2.0, como el resto de Coil (ADR-047).
- **Documentos actualizados:** `modules.md` ("Portadas"), `contracts.md` 3d, `ui-models.md` 7.8
  (C1 y C5) y `conventions.md` ("Portadas").
- **Developer:** lo aplica dentro del paso C5, que está en curso (sin commit). C1 ya está
  hecho y no se rehace.
- ADR-047 pasa a "Accepted (artefacto de `:app` sustituido en parte por ADR-049)"; su texto no
  se toca.

## Sources
| Fuente | Dato verificado | Fecha de consulta |
|--------|-----------------|-------------------|
| https://coil-kt.github.io/coil/getting_started/ | `coil` depende de `coil-core` e incluye el `ImageLoader` singleton; `coil-core` no lo incluye; `SingletonImageLoader.Factory` en la `Application` para Android | 2026-12-17 |
| https://repo1.maven.org/maven2/io/coil-kt/coil3/coil-android/3.6.3/coil-android-3.6.3.module | `androidApiElements-published`: `coil-core` 3.6.3 y `kotlin-stdlib` 2.4.10 (`coil-core` como `api`) | 2026-12-17 |
| https://repo1.maven.org/maven2/io/coil-kt/coil3/coil-android/3.6.3/coil-android-3.6.3.pom | `coil-core-android` 3.6.3, ámbito `compile`; `kotlin-stdlib` 2.4.10 | 2026-12-17 |
| https://repo1.maven.org/maven2/io/coil-kt/coil3/coil-compose-android/3.6.3/coil-compose-android-3.6.3.pom | `coil-android` 3.6.3 y `coil-compose-core-android` 3.6.3, ámbito `compile` | 2026-12-17 |
| `docs/open-questions.md`, entrada del developer del 2026-12-17 | Error exacto y comprobación en los `.aar` de 3.6.3 (hecha por el developer, no repetida por el architect) | 2026-12-17 |
| `gradle/libs.versions.toml`, `app/build.gradle.kts` | Versión `coil = "3.6.3"`, alias actuales, `implementation(libs.coil.core)` en `:app` | 2026-12-17 |
