# ADR-053: Quitar las extensiones de aplicación de los GIF de CEGAL antes de decodificarlos
- Status: Accepted (opción A con los puntos de detalle recomendados; punto 6, GIF sintéticos; "Acepto ADR-053 con GIFs sintéticos")
- Date: 2026-12-22
- Depends on: ADR-047, ADR-048, ADR-052

## Context
Palabras del usuario, transmitidas literalmente por la sesión principal (2026-12-22): "Sí,
pásaselo al architect con la opción 1".

La obra *Los reinos silenciosos* (ISBN `9788410287433`, `biblionumber` 2181928) no muestra
portada en la app, aunque CEGAL la tiene. La sesión principal presentó al usuario dos opciones:
(1) limpiar el GIF de CEGAL en `CoverResponseInterceptor` antes de entregarlo a Coil; (2) pasar a
AbeBooks también cuando Coil no consigue decodificar la imagen. El usuario eligió la **1**; la 2
queda descartada por ahora (posible mejora futura).

**Por qué hace falta un ADR nuevo y no una nota en ADR-052:** ADR-052 está Accepted y no se edita
(solo su línea de estado si se sustituye). Además, la decisión es distinta: hasta hoy
`CoverResponseInterceptor` solo **filtra** (devuelve la respuesta aceptada intacta, `contracts.md`,
3d, paso 5); con esta decisión, para CEGAL, también **transforma** el cuerpo. Es un comportamiento
nuevo del cliente de imágenes, no una aclaración del respaldo de AbeBooks. No sustituye ningún
punto de ADR-047, ADR-048 ni ADR-052: los amplía.

### Hechos medidos (2026-12-22)
Leyenda: **[V]** verificado, **[I]** inferencia, **[NV]** no verificado. Mediciones de la sesión
principal (el architect no tiene Bash ni emulador); el architect no ha hecho ninguna petición a
CEGAL ni al OPAC para este ADR.

1. **Respuesta de CEGAL** [V]: `https://static.cegal.es/imagenes/marcadas/9788410/978841028743.gif`
   → 200, `image/gif`, 74.442 bytes, GIF89a de 266 × 405 px, un fotograma, sin entrelazado, con
   trailer `0x3B` correcto. No es el relleno (3.963 bytes). `CoverResponseInterceptor` la acepta
   (traza temporal `accepted=true`) y Coil la recibe.
2. **Fallo** [V]: Coil 3.6.3 falla al decodificar: `IllegalStateException: BitmapFactory returned a
   null bitmap` (`BitmapFactoryDecoder`). Como ocurre después del interceptor, el respaldo de
   AbeBooks (ADR-052, punto 5: solo por contenido) no se activa y la UI pinta el relleno propio.
3. **Estructura** [V]: el GIF lleva unos 9 KB de **extensiones de aplicación** (bloques `0x21 0xFF`)
   antes de la imagen: la de ImageMagick (gamma), un bloque Photoshop 8BIM/IPTC y un perfil ICC de
   Adobe (identificadores tipo `MGK8BIM`, `MGKIPTC`, ICC). Otros GIF reales de CEGAL de la caché
   (52-67 KB) traen entre 0 y 3 extensiones y se ven bien.
4. **Otro decodificador sí lo abre** [V]: el visor de imágenes del emulador abre el mismo fichero;
   solo `BitmapFactory` lo rechaza.
5. **Experimento** [V] (sesión principal, en el emulador, código fuera del repositorio): quitar
   **todas** las extensiones de aplicación del GIF en el interceptor (74.442 → 65.896 bytes) hace que
   Coil lo decodifique ("Successful") y la portada se ve en la lista.
6. **Causa exacta en `BitmapFactory`** [NV]: no se ha leído el código del decodificador GIF de
   Android (Skia) ni se sabe qué extensión concreta lo hace fallar, ni si pasa en todas las
   versiones de Android. El nivel de API del emulador no consta en el diagnóstico. Se comprueba en
   el dispositivo del usuario (`ui-models.md`, 7.8.3, comprobación 19).
7. **Formato GIF89a** [V] (especificación W3C): cabecera de 6 bytes y descriptor de pantalla de 7;
   tabla global de colores de `3 × 2^(n+1)` bytes si el bit alto del byte 10 está a 1; extensión de
   aplicación = `0x21 0xFF`, tamaño fijo 11 (identificador de 8 bytes y código de 3), subbloques de
   datos y terminador `0x00`; descriptor de imagen `0x2C` de 10 bytes con tabla local opcional;
   trailer `0x3B`. Las extensiones de aplicación son bloques "de propósito especial", "transparent to
   the decoding process": no hacen falta para pintar la imagen. La extensión de control gráfico
   (`0xF9`, transparencia y retardo) sí afecta a cómo se pinta y se conserva.
8. **Caché** [V] (orden de la cadena de OkHttp, verificado en ADR-051): la caché HTTP está **por
   debajo** de los interceptores de aplicación. Lo que cambie `CoverResponseInterceptor` no llega a
   la caché: en disco queda el GIF original y la limpieza se repite en cada lectura (también desde
   la caché). La caché en memoria de Coil guarda el bitmap ya decodificado.

## Options considered

### Opción A - Quitar las extensiones de aplicación del GIF de CEGAL en el interceptor (elegida por el usuario como "opción 1")
Una función pura de `data.cover` recorre la estructura del GIF y devuelve los mismos bytes sin los
bloques `0x21 0xFF`. Se aplica solo a la respuesta de CEGAL ya aceptada (paso 3.1 de `contracts.md`,
3d.2), antes de devolverla. Ante cualquier cosa inesperada devuelve los bytes originales.
- Pro: arregla el caso medido con la portada de la editorial (CEGAL va primero, ADR-052, punto 2);
  sin dependencias, sin contratos públicos nuevos y sin tocar `:presentation`; probado en el
  emulador; función pura fácil de probar sin red; los GIF sin esas extensiones (la mayoría) salen
  intactos.
- Contra: la app pasa a reescribir bytes de un tercero (~40 líneas de análisis binario propio);
  si `BitmapFactory` falla por otro motivo en otro GIF, sigue el relleno; coste de una pasada por
  el fichero (≤ 1 MB) en cada carga que no esté en la caché de memoria.
- Impacto: amplía ADR-048 (el interceptor también transforma, solo CEGAL) y no cambia ADR-052 (el
  respaldo sigue siendo solo por contenido).

### Opción B - Pasar a AbeBooks cuando Coil no decodifica ("opción 2")
Detectar el fallo de decodificación (en `:presentation` o con un decodificador propio) y repetir con
AbeBooks. Descartada por el usuario por ahora: la cadena dejaría de vivir solo en el interceptor
(ADR-052, punto 4), haría falta código dependiente de Coil o un estado nuevo en la UI, y mostraría
la imagen de AbeBooks (sin marca de agua, a veces foto de un ejemplar) teniendo la de CEGAL.
Queda como posible mejora futura para fallos de decodificación que A no cubra.

### Opción C - Validar el GIF y tratarlo como "sin portada" si trae extensiones
Así se activaría el respaldo de AbeBooks sin tocar la UI. Descartada: tira una portada válida de
CEGAL; también la de los GIF con 1 a 3 extensiones que hoy se ven bien.

### Opción D - No hacer nada
La obra sigue con el relleno. Se desconoce cuántas portadas de CEGAL fallan así [NV].

(No se ha estudiado cambiar el decodificador de Coil, por ejemplo a `ImageDecoder` de Android desde
API 28; minSdk es 26, ADR-002. Sería otra decisión, con su investigación.)

### Puntos de detalle de la opción A (recomendación del architect)
1. **Qué se quita.** **A (recomendada):** solo las extensiones de aplicación (`0xFF`), que es lo
   medido en el experimento. Se conservan la cabecera, la tabla global, las extensiones de control
   gráfico (`0xF9`), de comentario (`0xFE`) y de texto (`0x01`), las imágenes y el trailer, en el
   mismo orden y sin cambiar ningún byte. B: quitar también comentarios; sin datos de que hagan
   falta.
2. **Cuándo.** **A (recomendada):** siempre que la respuesta de CEGAL esté aceptada y empiece por
   `GIF87a` o `GIF89a` (por firma, no por `Content-Type`). Si no tiene extensiones de aplicación, la
   función devuelve el **mismo** array y la respuesta sale intacta. B: solo si las extensiones
   superan un tamaño; un umbral sin datos.
3. **A qué fuentes.** Solo CEGAL. AbeBooks (JPEG) y la Rede (PNG, o el GIF de 43 bytes que ya es
   "sin portada") no se tocan, a petición del usuario.
4. **Fallo seguro.** Si el fichero no es GIF, está truncado, una longitud se sale del array, aparece
   un byte de bloque desconocido o no se llega al trailer: se devuelven los bytes originales. Nunca
   lanza excepción ni convierte la portada en "sin portada".
5. **Respuesta reconstruida.** Mismo código, mensaje, petición y cabeceras; cuerpo nuevo con el
   mismo `MediaType` (`image/gif`) y `Content-Length` sustituida por el tamaño nuevo. La original se
   cierra.
6. **Datos de prueba.** **A (recomendada):** GIF sintéticos construidos en el test (los mismos
   tipos de bloque e identificadores que el real), sin fichero de terceros en el repositorio. B: el
   GIF real de CEGAL en `data/src/test/resources` (portada con derechos y marca de agua de un
   tercero dentro del repositorio). Un test de JVM no puede reproducir el fallo de `BitmapFactory`
   en ninguno de los dos casos: eso solo se comprueba en el dispositivo.

## Recomendación del architect
A, con A en los seis puntos de detalle. Incertidumbre: la causa exacta del fallo de `BitmapFactory`
(punto 6 de los hechos) y si afecta a otras versiones de Android; cuántas portadas de CEGAL lo
sufren; y, como inferencia sin certeza, la lectura legal de quitar metadatos (abajo).

**Metadatos y lectura legal** [I]: el bloque IPTC/8BIM puede llevar datos de autoría o derechos
(su contenido en este fichero no se ha leído [NV]). La copia limpia solo existe en memoria para
decodificarla; la caché guarda el original; ningún fichero limpio se guarda ni se comparte; y
`BitmapFactory` descarta esos metadatos de todos modos al pintar. Los píxeles, y con ellos la marca
de agua, no cambian. La regla "nunca quitar la marca de agua" (ADR-048, `koha-opac.md`, 6.9.4) se
cumple. No es asesoramiento legal.

## Decision
**Accepted el 2026-12-22: opción A, con A en los seis puntos de detalle.**

Palabras del usuario, transmitidas literalmente por la sesión principal (2026-12-22): "Acepto
ADR-053 con GIFs sintéticos". La sesión principal lo concreta así: (1) opción A con los puntos de
detalle recomendados: solo extensiones `0xFF`, siempre sobre GIF de CEGAL aceptados, bytes
originales ante cualquier rareza, `Content-Length` sustituida, AbeBooks y la Rede intactas;
(2) datos de prueba: GIF sintéticos construidos en los tests, sin guardar ningún fichero de
terceros en el repositorio (punto 6, A).

## Consequences
Con A (aceptado el 2026-12-22):
- **Amplía ADR-048:** `CoverResponseInterceptor` deja de devolver siempre la respuesta aceptada
  intacta: para CEGAL, devuelve el GIF sin extensiones de aplicación. No sustituye ningún punto.
- **ADR-052 no cambia:** el respaldo sigue siendo solo por contenido; el GIF limpio de CEGAL no pasa
  a AbeBooks.
- **Visible:** las portadas de CEGAL que hoy fallan por estas extensiones se ven (con marca de agua).
- **Coste:** una función pura nueva y su test; una pasada por el GIF en cada carga desde red o caché
  en disco.
- **Developer:** un paso, **C15**, en `feature/covers`, solo `:data` (`ui-models.md`, 7.8.3;
  contrato en `contracts.md`, 3d.3). La copia de trabajo de la rama tiene cambios de diagnóstico
  sin commit (`println("COVERLOG ...")` en `CoverResponseInterceptor.kt` y `.logger(DebugLogger())`
  en `CoverImageModule.kt`, vistos el 2026-12-22) que se descartan antes de C15.
- **Seguimiento:** si aparecen portadas de CEGAL que siguen sin decodificar tras C15, se reabre la
  opción B o el cambio de decodificador con un ADR nuevo.

## Sources
| Fuente | Dato verificado | Fecha de consulta |
|--------|-----------------|-------------------|
| Diagnóstico de la sesión principal (emulador, `curl`, caché del emulador) | Respuesta de CEGAL de 74.442 bytes, error de `BitmapFactoryDecoder`, ~9 KB de extensiones `0xFF`, otros GIF con 0-3 extensiones, experimento 74.442 → 65.896 bytes con decodificación correcta | 2026-12-22 |
| Parche del experimento (fuera del repositorio, solo referencia) | Recorrido de cabecera, tabla global, bloques `0x21`, `0x2C` y `0x3B`; bytes originales si algo es inesperado | 2026-12-22 |
| https://www.w3.org/Graphics/GIF/spec-gif89a.txt | Estructura de cabecera, tablas de color, extensión de aplicación (tamaño 11, subbloques, terminador), descriptor de imagen, trailer `0x3B`; los bloques de propósito especial son "transparent to the decoding process" | 2026-12-22 |
| `data/src/main/kotlin/.../data/cover/CoverResponseInterceptor.kt` (rama `feature/covers`, con los cambios del experimento sin commit) | `fetch` acepta y devuelve la respuesta; `commonBody` lee con `peekBody(1 MB + 1)` | 2026-12-22 |
| ADR-051 (hechos) y ADR-052 (OkHttp 5.3.0, `RealInterceptorChain.kt`) | Orden de la cadena: interceptores de aplicación por encima de la caché | 2026-12-21 |
