# ADR-019: Build de release (optimización, firma y distribución)
- Status: Accepted
- Date: 2026-12-06
- Depends on: ADR-002, ADR-005, ADR-006, ADR-007, ADR-008, ADR-015, ADR-017

## Context
El proyecto conserva la configuración de release de la plantilla (`isMinifyEnabled = false`,
sin firma de release). ADR-017 adoptó el modo estricto de R8 y dejó las reglas de
conservación para este ADR. El usuario indica que **de momento no publicará la app en
Google Play**; el público previsto es uso personal y un grupo reducido (spec).

Hechos verificados (2026-12-06):
- **Optimización (guía oficial):** "You should always enable optimization for your app's
  release build"; no en debug ni en tests. Desde AGP 9.3: `optimization { enable = true }`
  en el build type activa la optimización de código y de recursos, incluye las reglas por
  defecto de Android (equivalentes a `proguard-android-optimize.txt`) y las reglas propias
  van en `src/<variante>/keepRules/*.keep`. La forma antigua (`isMinifyEnabled`,
  `isShrinkResources`) sigue soportada.
- **AGP 9.3.3** corrige un fallo de la forma nueva ("does not set isMinifyEnabled in the
  ApplicationVariant object").
- **Firma (guía oficial):** toda APK debe estar firmada. Sin Play App Signing, si se pierde
  la clave, no se pueden publicar actualizaciones de la app original. Validez recomendada
  de 25 años o más. La guía recomienda sacar las credenciales de los ficheros de build a un
  `keystore.properties` y mantenerlo fuera del control de versiones.
- **Firebase App Distribution:** distribución de versiones de prueba por invitación de
  correo; no requiere SDK; admite APK y AAB.
- **Verificación de desarrolladores de Android:** las apps instaladas en dispositivos
  certificados deben pertenecer a un desarrollador verificado. Activa desde el 30-09-2026
  en Brasil, Indonesia, Singapur y Tailandia; global en 2027 ("2027 and beyond" según
  Google; enero de 2027 con aplicación plena el 01-03-2027 según Android Central, fuente
  de terceros). Cuenta gratuita de "distribución limitada" para estudiantes y aficionados,
  hasta 20 dispositivos. La instalación por ADB sigue permitida.

## Options considered
El ADR agrupa tres puntos del build de release, debatidos por separado.

### Punto 1 - Optimización
- **A. R8 en release con la forma nueva** (`optimization { enable = true }`). Pros:
  recomendación oficial; configuración mínima; coherente con ADR-017. Contras: forma
  reciente (fallo ya corregido en 9.3.3).
- **B. Forma antigua** (`isMinifyEnabled`, `isShrinkResources`,
  `proguard-android-optimize.txt`). Contras: más configuración para el mismo resultado.
- **C. Sin optimización.** Contras: contra la recomendación oficial.

### Punto 2 - Distribución
- **A. APK firmada compartida directamente**, registrada en la cuenta gratuita de
  distribución limitada antes de 2027.
- **B. Firebase App Distribution.** Contras: herramienta y cuenta adicionales; encaje con
  la verificación no comprobado.
- **C. De momento sin distribución:** solo instala el usuario desde Android Studio o por
  ADB; la firma de release se configura igualmente.

### Punto 3 - Ubicación de la clave y las credenciales
- **A. `keystore.properties` en la raíz del proyecto, excluido con `.gitignore`;** el
  fichero de clave fuera de la carpeta del proyecto. Forma de la guía oficial.
- **B. Credenciales en `~/.gradle/gradle.properties`.** Contras: fuera de lo que muestra la
  guía; configuración invisible.
- **C. Sin firma de release hasta distribuir.** Contras: contradice el punto 2 elegido.

### Estado del debate
- 2026-12-06: punto 1. El architect recomienda A. El usuario indica que de momento no
  publicará en Google Play; el architect explica que la optimización no depende del canal
  y que, sin Play, los errores ofuscados se traducen conservando `mapping.txt`. El usuario
  elige **A, R8 con la forma nueva**.
- 2026-12-06: punto 2. El architect informa de la verificación de desarrolladores y de la
  cuenta gratuita de distribución limitada, y recomienda C con A como camino futuro. El
  usuario pregunta si otra persona podría instalar la APK; el architect explica que hoy sí
  (permitiendo "instalar apps desconocidas") y que desde 2027 requerirá registrar la app.
  El usuario elige **C, de momento sin distribución**.
- 2026-12-06: punto 3. El usuario elige **A, `keystore.properties` con `.gitignore`**.

### Propuesta resultante del debate con el usuario
| Punto | Elección |
|-------|----------|
| 1. Optimización | **R8 en release con `optimization { enable = true }`**; debug sin optimizar |
| 2. Distribución | **Ninguna de momento**; el usuario instala desde Android Studio o por ADB |
| 3. Credenciales | **`keystore.properties` en la raíz, excluido con `.gitignore`**; clave fuera del proyecto |

#### Detalles propuestos por el architect (sin debate específico; revisar al aceptar)
- **Formato:** APK (no AAB, que solo tiene sentido con Google Play).
- **Reglas de conservación:** se confía en las reglas que incluyen las librerías; solo se
  añaden reglas propias en `:app/src/main/keepRules/*.keep` si la release falla, cada una
  con un comentario que explique el motivo. Con el modo estricto (ADR-017), si una clase
  necesita su constructor por defecto se escribe `-keep class A { <init>(); }`.
- **Clave de firma:** la crea el usuario (validez de 25 años o más) y la guarda fuera de la
  carpeta del proyecto, con al menos una copia de seguridad en otro lugar. El usuario
  escribe `keystore.properties`. El developer nunca crea, lee ni sube claves o
  contraseñas.
- **`.gitignore`:** incluye `keystore.properties`, `*.jks` y `*.keystore`.
- **Sin `keystore.properties`** (otro ordenador): debug y tests funcionan igual; la release
  se genera sin firmar.
- **Comprobación de la release:** hasta la fase de tests de UI, el usuario instala la
  release y prueba manualmente búsqueda, resultados con paginación, detalle y el error sin
  conexión.
- **`mapping.txt`:** cuando se comparta una APK, se conserva el `mapping.txt` de esa
  versión fuera del repositorio, para traducir errores.
- **Versiones de la app:** `versionCode` sube en 1 por cada APK que salga del ordenador
  del usuario; `versionName` es la versión visible y la usa el User-Agent (ADR-007).
- **Distribución futura:** antes de compartir la app (y en todo caso antes de la
  aplicación de la verificación en España en 2027) se abre un ADR nuevo con el canal (A o
  B) y el registro en la cuenta de distribución limitada.

## Decision
Se adopta la "Propuesta resultante del debate con el usuario", incluidos los detalles
propuestos por el architect: **R8 en release con `optimization { enable = true }`**,
**sin distribución de momento** y **firma con `keystore.properties` excluido del
repositorio**.

Motivo:
- La optimización de la release es la recomendación oficial y no depende del canal.
- Sin distribución prevista, no hay trámites que hacer hasta que el usuario quiera
  compartir la app (antes de 2027 por la verificación de desarrolladores).
- La firma queda lista sin secretos en el repositorio, como indica la guía oficial.

Aprobado por el usuario el 2026-12-06.

## Consequences
- **Beneficios:** release optimizada según la guía oficial; firma lista sin secretos en el
  repositorio; ninguna gestión de distribución hasta que haga falta.
- **Costes aceptados:**
  - Errores ofuscados en la release; se traducen con `mapping.txt`.
  - La comprobación de la release es manual hasta la fase de tests de UI.
  - La seguridad y la copia de la clave dependen del usuario.
- **Riesgos y supuestos no verificados:**
  - Que OkHttp, Hilt, `kotlinx-serialization` y Navigation 3 incluyan sus reglas de
    conservación y que jsoup no necesite reglas propias.
  - Las fechas exactas de la verificación de desarrolladores en España.
- **Seguimiento:** ADR de distribución cuando el usuario quiera compartir la app.
- **Documentos que se actualizarán al aceptar:** `conventions.md` (sección de release) y
  `modules.md` (configuración de `:app`).
- **Tareas:**
  - **Developer:** en `:app`, `optimization { enable = true }` en release y la
    `signingConfig` de release leída de `keystore.properties` si existe; añadir las
    exclusiones a `.gitignore`.
  - **Usuario:** crear la clave y `keystore.properties` cuando quiera generar una release
    firmada.

## Sources
| Fuente | Dato verificado | Fecha de consulta |
|--------|-----------------|-------------------|
| https://developer.android.com/topic/performance/app-optimization/enable-app-optimization | Recomendación de optimizar la release; DSL `optimization` de AGP 9.3; `keepRules`; forma antigua | 2026-12-06 |
| https://developer.android.com/build/releases/agp-9-3-0-release-notes | DSL de optimización y source set `keepRules`; corrección en 9.3.3 | 2026-12-06 |
| https://developer.android.com/studio/publish/app-signing | Firma obligatoria; pérdida de la clave; validez de 25 años; `keystore.properties` fuera del control de versiones | 2026-12-06 |
| https://firebase.google.com/docs/app-distribution | Distribución por invitación; sin SDK; APK y AAB | 2026-12-06 |
| https://developer.android.com/developer-verification/guides y https://support.google.com/android-developer-console/answer/16561738 | Verificación de desarrolladores; cuenta de distribución limitada; ADB permitido | 2026-12-06 |
| https://developer.android.com/blog/posts/android-developer-verification-rolling-out-to-all-developers-on-play-console-and-android-developer-console | Despliegue de la verificación | 2026-12-06 |
| https://www.androidcentral.com/apps-software/google-play-store/androids-sideloading-freedom-is-about-to-get-a-lot-more-complicated-worldwide | (Terceros) fechas de aplicación global en 2027 | 2026-12-06 |
