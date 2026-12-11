# ADR-041: Almacenamiento local de las tarjetas de socio
- Status: Accepted
- Date: 2026-12-11
- Depends on: ADR-003, ADR-008, ADR-010, ADR-011, ADR-012, ADR-013, ADR-016, ADR-034, ADR-035

## Context
El diseño de la tarjeta de socio está aprobado
([screens/tarjeta-de-socio.md](../../design/screens/tarjeta-de-socio.md), Approved
2026-12-11; palabras del usuario: "Apruebo el diseño. Quiero que se haga en una nueva
rama."). Pide guardar en el dispositivo hasta **5 tarjetas**, cada una con un **nombre**
(obligatorio, hasta 24 caracteres, repetible) y una **imagen** (normalmente una captura de
pantalla de la tarjeta de la biblioteca), en **orden de alta**, y abrir la pantalla en **la
última tarjeta que se mostró**. Texto aprobado del estado vacío: "Se guarda solo en este
dispositivo." Propuesta de spec del designer (sección 10): "La imagen y el nombre se guardan
solo en el dispositivo y no se envían a ningún servidor." El borrado pide confirmación
porque "la tarjeta no se puede volver a obtener desde el catálogo: la app guarda su propia
copia de la imagen (supuesto, lo decide el architect)".

Pregunta del designer en `docs/open-questions.md` (entrada del 2026-12-11, punto 1): dónde se
guardan los datos, copia propia o referencia al archivo, copias de seguridad, límite de 5,
qué pasa si falla la escritura o el archivo desaparece.

Restricciones de ADRs aceptados:
- **ADR-034:** Room 3.0.3 con `AndroidSQLiteDriver` es la persistencia local del proyecto;
  fuentes `internal` en `data.datasource.local`; el DAO sin tests unitarios.
- **ADR-010 / ADR-034:** en `:data`, `android.content.Context` solo en el `@Provides` que
  crea la base de datos.
- **ADR-011:** errores de negocio como `Outcome<T, <Dominio>Error>`; cada dominio tiene su
  error.
- **ADR-035:** la base de datos es la fuente única de verdad de lo guardado; la UI observa un
  `Flow`.
- **ADR-013:** sin dependencias nuevas si hay alternativa oficial razonable.

Hechos del código (leído en `main` el 2026-12-11): `favorites.db` (`FavoritesDatabase`,
versión 1, esquema exportado en `data/schemas`); `app/src/main/AndroidManifest.xml` con
`android:allowBackup="true"`, `android:dataExtractionRules="@xml/data_extraction_rules"` y
`android:fullBackupContent="@xml/backup_rules"`; los dos XML son los de la plantilla, sin
reglas: **hoy toda la app (incluida `favorites.db`) entra en la copia de seguridad
automática**.

### Hechos verificados (2026-12-11)
- **Copia de seguridad automática** (guía oficial "Auto Backup"): por defecto incluye
  `getFilesDir()` y las bases de datos (`getDatabasePath()`); "Auto Backup excludes files in
  directories returned by `getCacheDir()`, `getCodeCacheDir()`, and `getNoBackupFilesDir()`",
  que "are always excluded even if you try to include them". Sin sección `<device-transfer>`,
  la transferencia entre dispositivos queda activa "for all content except for `no-backup`
  and `cache` directories". Hacen falta dos ficheros: `dataExtractionRules` (Android 12+) y
  `fullBackupContent` (Android 11 o anterior; minSdk 26). `path` no admite comodines. Cuota
  de 25 MB por app: si se supera, "doesn't back up data to the cloud".
- **Blobs en SQLite de Android:** el `CursorWindow` que lee cada fila mide "typically 2MB"
  (artículo de Google Developers en Medium, 2017; respuestas de la comunidad citan 2 MB en
  API 28 y 31 y hasta 4 MB en Android 12). **No es documentación oficial de Room.**
- **Permiso sobre el archivo elegido:** con el selector del sistema (SAF), el permiso de
  lectura "lasts until the user's device restarts", salvo `takePersistableUriPermission`;
  aun así se pierde "if the associated document is moved or deleted" (guía oficial de SAF).

### No verificado
- Que Room 3 admita varias bases de datos en el mismo módulo sin nada especial (se asume:
  cada `@Database` es una clase independiente con su propio fichero y su JSON de esquema).
- Nombres exactos de los ficheros auxiliares de SQLite que crea `AndroidSQLiteDriver` (se
  asume modo WAL por defecto: `-wal` y `-shm`; se excluye también `-journal` por si acaso).

## Options considered

### Punto 1 - Dónde se guardan nombre, orden y última tarjeta vista

#### Option A - Room 3, base de datos propia (`member_cards.db`)
`MemberCardsDatabase` versión 1, con esquema exportado, separada de `favorites.db`.
- Pros: misma librería y mismo patrón que favoritos (ADR-034, ADR-035: `Flow` por
  consulta); transacción para el límite de 5; se puede excluir de la copia de seguridad
  **sin excluir los favoritos** (punto 5); no toca el esquema ni las migraciones de
  favoritos.
- Contras: otra clase `@Database`, otro JSON de esquema y otro `@Provides`.

#### Option B - Room 3, tablas nuevas en `favorites.db` (versión 2)
- Pros: una sola base de datos.
- Contras: migración 1 → 2 de una base de datos ya en uso; las reglas de copia de seguridad
  van por fichero, así que no se podría excluir la tarjeta y conservar la copia de los
  favoritos; acopla dos funciones sin relación.

#### Option C - DataStore o `SharedPreferences`
- Contras: DataStore es dependencia nueva y añade `kotlinx-serialization-json` (ADR-034 ya
  lo descartó); `SharedPreferences` es `android.*` en `:data` sin `Flow` ni transacciones.

### Punto 2 - Cómo se guarda la imagen

#### Option A - Copia propia como fichero privado en `noBackupFilesDir`
Al elegir la imagen, `:data` la copia (reducida solo si hace falta, ADR-043) a
`noBackupFilesDir/member_cards/`, con un nombre único por versión del fichero. La tabla
guarda solo el nombre del fichero.
- Pros: no depende del archivo original (la persona puede borrar la captura de la galería,
  que es justo el motivo del diseño para confirmar el borrado); sin permisos persistentes;
  tamaño de fila pequeño; el directorio queda fuera de la copia de seguridad **siempre**
  (punto 5); privado de la app y borrado al desinstalar.
- Contras: dos almacenes que mantener coherentes (fila y fichero); hace falta limpiar
  ficheros huérfanos.

#### Option B - La imagen como blob dentro de Room
- Pros: un solo almacén, coherencia transaccional.
- Contras: una captura de pantalla PNG pesa del orden de 1 a 3 MB (supuesto) y el
  `CursorWindow` de Android lee filas de unos 2 MB (fuente no oficial, ver arriba): riesgo
  real de fallo al leer; la lista observada cargaría todas las imágenes en memoria en cada
  emisión; base de datos grande.

#### Option C - Solo la referencia (URI) al archivo elegido
- Pros: nada que copiar.
- Contras: la tarjeta deja de verse si la persona borra o mueve la captura, incluso con
  permiso persistente (guía de SAF); depende del proveedor de documentos; contradice la
  razón del diseño para confirmar el borrado ("la captura original puede haber sido borrada
  ya de la galería").

### Punto 3 - Dónde se garantiza el máximo de 5

#### Option A - En `:data`, dentro de la misma transacción que inserta (recomendada)
El DAO cuenta e inserta en una `@Transaction`; si ya hay 5, no inserta y el repositorio
devuelve `Failure(MemberCardError.LimitReached)` y borra la copia de la imagen. La constante
(5) vive en `:domain` (`MemberCardRules.MAX_CARDS`) y la UI la usa para anticipar el
diálogo del límite (`canAdd`). Carrera (dos guardados casi a la vez): SQLite admite un solo
escritor, así que la transacción se serializa y la sexta falla con `LimitReached`.

#### Option B - Solo en el caso de uso o en la UI
- Contras: comprobar y luego insertar en dos pasos deja una ventana de carrera; la UI ya lo
  anticipa, pero no es una garantía.

### Punto 4 - "Última tarjeta vista"

#### Option A - Persistida en `member_cards.db` (recomendada)
Una tabla de una sola fila con el id de la última tarjeta mostrada. La pantalla la **lee una
vez** al crearse su ViewModel y la **escribe** cada vez que se asienta una tarjeta en
pantalla (swipe, alta, borrado). No se observa como `Flow` (evita el bucle entre el
deslizamiento y el estado; ver `ui-models.md`, 5d). Un id que ya no existe se trata como
ausente (se muestra la primera).
- Pros: cumple el diseño también tras cerrar la app del todo; coste mínimo (una escritura
  por tarjeta mostrada, sin emisión de la lista).
- Contras: una tabla y dos operaciones más.

#### Option B - Solo en memoria (ViewModel y estado guardable de la pantalla)
- Pros: nada que guardar.
- Contras: al abrir la app de nuevo se ve siempre la primera; el diseño dice "la última
  tarjeta que se mostró" (aprobado como detalle Minor, "si resulta difícil, la primera").

### Punto 5 - Copias de seguridad de Android

#### Option A - Fuera de la copia en la nube y de la transferencia entre dispositivos (recomendada)
- Imágenes en `noBackupFilesDir` (excluidas siempre, sin reglas).
- `member_cards.db` y sus ficheros auxiliares (`member_cards.db-wal`, `-shm`, `-journal`)
  excluidos con `<exclude domain="database" path="…"/>` en `backup_rules.xml` (Android 11 o
  anterior) y en `<cloud-backup>` y `<device-transfer>` de `data_extraction_rules.xml`
  (Android 12+). El resto de la app (favoritos) sigue como hoy.
- Pros: cumple al pie de la letra "Se guarda solo en este dispositivo" y "no se envían a
  ningún servidor"; las imágenes no consumen la cuota de 25 MB, que si se superase dejaría
  **también los favoritos** sin copia; fila e imagen nunca se restauran por separado.
- Contras: al cambiar de móvil hay que volver a añadir las tarjetas (desde la captura).

#### Option B - Fuera de la nube, dentro de la transferencia entre dispositivos
- Pros: las tarjetas pasan a un móvil nuevo por cable o Wi-Fi directo.
- Contras: "solo en este dispositivo" deja de ser literal; las imágenes en
  `noBackupFilesDir` no se transfieren nunca, así que habría que moverlas a `filesDir` y
  escribir más reglas.

#### Option C - Sin cambios (todo en la copia)
- Contras: contradice el texto aprobado; riesgo de superar la cuota de 25 MB.

### Punto 6 - Fallos de escritura y fichero desaparecido (consecuencia de A en los puntos 1 y 2)
- **Orden al guardar:** la imagen ya preparada está en un directorio "pendiente"
  (`noBackupFilesDir/member_card_pending/`); al guardar se mueve al directorio de tarjetas con
  un nombre nuevo y **después** se inserta la fila en la transacción del límite. Si la
  inserción no se hace (límite), se borra el fichero movido. Si falla la escritura del
  fichero (por ejemplo, almacenamiento lleno: `IOException`), no se inserta nada y el
  resultado es `Failure(MemberCardError.StorageFailed)`.
- **Ficheros huérfanos** (cierre de la app entre mover e insertar, imagen preparada y no
  guardada): al preparar una imagen nueva se borran las pendientes anteriores; al añadir,
  sustituir o borrar se borran los ficheros del directorio de tarjetas que ninguna fila
  referencia. Una imagen preparada y cancelada queda, como mucho una, hasta la siguiente
  operación (privada y fuera de la copia de seguridad).
- **Fichero desaparecido o dañado al mostrar:** la pantalla no puede decodificarlo y muestra
  el estado 5 del diseño ("No se pudo abrir la imagen", con "Elegir otra imagen" o "Borrar").
- **Fallos de la base de datos** (corrupción, disco): no son errores de negocio y se
  propagan como excepción inesperada, igual que en favoritos (ADR-011, `contracts.md` 3b).

## Recomendación del architect
**Punto 1: A. Punto 2: A. Punto 3: A. Punto 4: A. Punto 5: A.** Es lo más simple que cumple
el diseño aprobado y su texto ("solo en este dispositivo"), reutiliza Room 3 (ADR-034) sin
tocar favoritos y no añade dependencias. La incertidumbre está en el punto 5 (si el usuario
prefiere poder pasar las tarjetas a un móvil nuevo, opción B) y en los nombres de los
ficheros auxiliares de SQLite (se comprueba a mano con `adb shell run-as … ls databases`
en el paso M2).

Especificación: `contracts.md`, secciones 3c y 4c; `ui-models.md`, 5d y 7.7.

## Decision
Opción A en los seis puntos (Accepted, 2026-12-11). Palabras del usuario, transmitidas
literalmente por la sesión principal: "Recomendadas." y "Voy a salir y no voy a estar en
media hora, desarrolla todo para que pueda probar a la vuelta, no quiero que haya
bloqueos".

1. Base de datos Room 3 propia, `member_cards.db` (`MemberCardsDatabase`, versión 1).
2. Copia propia de la imagen en `noBackupFilesDir/member_cards/`, con un nombre nuevo en
   cada escritura.
3. Límite de 5 comprobado en `:data` en la misma transacción que la inserción; constante
   `MemberCardRules.MAX_CARDS` en `:domain`.
4. Última tarjeta vista persistida en una tabla de una fila; se lee una vez al crear el
   ViewModel.
5. Fuera de la copia de seguridad en la nube **y** de la transferencia entre dispositivos
   (imágenes en `noBackupFilesDir`; `<exclude>` de `member_cards.db` y sus ficheros
   auxiliares en los dos XML).
6. Fallos: fichero pendiente, mover y después insertar; `StorageFailed` ante
   `IOException`; limpieza de huérfanos.

Motivo: datos personales, locales y privados, sin dependencias nuevas y sin tocar el esquema
de favoritos; el límite queda libre de carreras.

## Consequences
- **Beneficios:** datos locales y privados, sin red; sin dependencias nuevas; favoritos sin
  cambios de esquema.
- **Costes aceptados:** otra base de datos con su JSON de esquema; mantener coherentes fila
  y fichero (limpieza de huérfanos); el DAO sin tests unitarios (ADR-034); las tarjetas no
  pasan a un móvil nuevo (punto 5, A).
- **Excepción a ADR-010 (amplía la de ADR-034):** `android.content.Context` en los
  `@Provides` que crean `member_cards.db` y que dan los directorios
  (`context.noBackupFilesDir`). El almacén de ficheros usa solo `java.io` y se prueba en la
  JVM con carpetas temporales. La parte de imagen con `android.*` la decide ADR-043.
- **`:app`:** el developer edita `app/src/main/res/xml/backup_rules.xml` y
  `data_extraction_rules.xml` (solo reglas `<exclude>`; no se añade
  `<cross-platform-transfer>`). El manifiesto no cambia.
- **Documentos al aceptar:** `contracts.md` (3c, 4c, casos límite), `modules.md` (`:data`),
  `conventions.md` (Tarjeta de socio), `README.md`; la línea de estado de ADR-010 pasa a
  citar también este ADR.
- **Developer:** pasos M1, M2 y M4 de `ui-models.md`, 7.7.

## Sources
| Fuente | Dato verificado | Fecha de consulta |
|--------|-----------------|-------------------|
| https://developer.android.com/identity/data/autobackup | Qué incluye la copia; `getNoBackupFilesDir()` y caché excluidos siempre; sintaxis de `full-backup-content` y `data-extraction-rules` (`cloud-backup`, `device-transfer`, `domain="database"`); sin sección `device-transfer` se transfiere todo salvo `no-backup` y caché; `path` sin comodines; cuota de 25 MB | 2026-12-11 |
| https://developer.android.com/training/data-storage/shared/documents-files | Permiso de SAF hasta reiniciar el dispositivo; se pierde si el documento se mueve o se borra | 2026-12-11 |
| https://medium.com/google-developers/large-database-queries-on-android-cb043ae626e8 (Google Developers en Medium, 2017; **no es documentación oficial de Room**) | `CursorWindow` de unos 2 MB | 2026-12-11 |
| https://kaweah.freedombox.rocks/kiwix/stackoverflow.com_en_all_2023-11/questions/73520880 (copia de Stack Overflow; **comunidad**) | 2 MB en API 28 y 31; hasta 4 MB en Android 12 | 2026-12-11 |
| Repositorio: `app/src/main/AndroidManifest.xml`, `app/src/main/res/xml/*.xml`, `data/.../di/DataModule.kt`, `data/.../local/FavoritesDatabase.kt` | Copia de seguridad activa sin reglas; `favorites.db` versión 1 | 2026-12-11 |
| [docs/design/screens/tarjeta-de-socio.md](../../design/screens/tarjeta-de-socio.md) | Requisitos (5 tarjetas, nombre, orden de alta, última vista, "Se guarda solo en este dispositivo") | 2026-12-11 |
