# ADR-055: Portada ampliada en la ficha: capa dentro de la pantalla y la imagen desde las cachés existentes
- Status: Accepted
- Date: 2026-12-23
- Depends on: ADR-004, ADR-015, ADR-022, ADR-025, ADR-036, ADR-043, ADR-047, ADR-048, ADR-051, ADR-052, ADR-054

## Context
Petición del usuario, transmitida por la sesión principal (2026-12-23): "Quiero otra
funcionalidad: En la pantalla de detalle, cuando se haga click sobre la imagen, se muestre en
grande". Diseño: [portada-ampliada.md](../../design/screens/portada-ampliada.md), aprobado por
el usuario con las palabras, transmitidas literalmente por la sesión principal: "Apruebo el
diseño con las tres recomendaciones" (sin indicador de pulsable, sin zoom con gestos, tope de
360 × 480 dp). El designer lo marca Approved e integra los cambios en `ficha.md`, `portadas.md`,
`experience.md` y `visual-criteria.md` en paralelo; este ADR no toca `docs/design/`.

Lo que el diseño pide a la arquitectura (`docs/open-questions.md`, entrada del designer del
2026-12-23, y sección 11 del diseño):
1. Al tocar la portada pintada de la ficha (90 × 120 dp), una capa negra a pantalla completa con
   la imagen entera, encajada con 16 dp de margen y un tope de 360 × 480 dp (unas 3,6 veces la
   caja), suavizada.
2. Sin negro vacío ni esqueleto; sin petición nueva si alguna caché tiene la imagen; si no se puede
   pintar, la capa se cierra sola sin mensaje.
3. ¿Diálogo a pantalla completa o destino de navegación?, con atrás que cierra la capa (no la
   ficha), barras del sistema visibles con iconos claros y restauradas al cerrar, sin la animación
   predictiva que reduce la pantalla.
4. Sigue abierta al rotar y al volver de segundo plano; no hace falta recuperarla si Android cierra
   el proceso.
5. Fundido de 200 ms; sin fundido con "reducir animaciones".
6. Accesibilidad (Minor del designer): caja como botón "Ampliar portada" solo con imagen pintada;
   panel "Portada de «{título}»"; foco inicial en "Cerrar"; foco devuelto a la caja al cerrar.
7. Reutilizar lo que ya hace la imagen ampliada de la tarjeta de socio (`ui-models.md`, 5e.7).

Por qué hace falta un ADR: la caja de la portada es hoy decorativa y sin clic por regla
(`conventions.md`, "Portadas"; diseño `portadas.md` 4.3), `CoverImage` es el único composable que
pide portadas y la capa es un segundo sitio que pide la imagen desde la ficha (ADR-048, punto 4).
La decisión amplía esas reglas; **no sustituye** ningún punto de ADR-046, ADR-048, ADR-050,
ADR-051, ADR-052, ADR-053 ni ADR-054.

### Hechos
Leyenda: **[V]** verificado (fuente en "Sources"), **[I]** inferencia del architect, **[NV]** no
verificado. El architect no ha hecho ninguna petición a CEGAL, AbeBooks ni al OPAC para este ADR.

1. **Cliente de imágenes del proyecto** [V] (código, `data/di/CoverImageModule.kt`): un único
   `ImageLoader` de Coil 3.6.3 con la caché en memoria por defecto, **caché en disco de Coil
   desactivada** (`diskCache(null)`) y caché HTTP de OkHttp de 20 MB en `cacheDir/covers/`, con
   `CoverResponseInterceptor` (aplicación) y `LocalCoverCacheInterceptor` (red). La "caché en
   disco" es la de OkHttp: volver a decodificar es una petición de Coil a OkHttp, que la sirve desde
   su caché sin red si la entrada está fresca (CEGAL unos 180 días, Rede 30, AbeBooks unos 20 años).
2. **Tamaño al que se decodifica hoy la portada** [V]: `CoverImage` usa
   `rememberAsyncImagePainter(model = key, contentScale = ContentScale.Fit)` sin `ImageRequest` ni
   tamaño (código). La documentación de Coil dice que `rememberAsyncImagePainter` "always loads the
   image with its original dimensions", y en el código de 3.6.3 la petición sin tamaño recibe
   `size(SizeResolver.ORIGINAL)` y `precision(Precision.INEXACT)`. Es decir: **la lista, Favoritos y
   la ficha ya tienen en la caché en memoria la portada a su resolución original**, sin reducir. El
   comentario de `CoverImage.kt` "Coil waits for the draw size" no coincide con esto [I]; no cambia
   nada de lo aprobado.
3. **Reutilización de la caché en memoria** [V] (`MemoryCacheService`): sin transformaciones, la
   clave en memoria no lleva tamaño (ADR-054 ya lo usó). Un valor **no reducido**
   (`coil#is_sampled = false`) vale para cualquier petición con tamaño original o `INEXACT`.
   Consecuencia [I]: si la capa pide la **misma** `CoverImageKey` con las mismas opciones, acierta en
   memoria con la imagen original desde el primer fotograma (la documentación de Coil: una imagen en
   la caché en memoria "will be drawn in the first frame"). No hay versión mejor que esperar: la
   original es lo máximo que dan las fuentes (CEGAL ~270 × 360 px, Rede 140 × 215 px, AbeBooks
   ~255-360 × 385-500 px a ojo; `koha-opac.md`). El estado 5 del diseño ("la versión grande aún no
   está pintada") no llega a darse en la práctica.
4. **Si el valor ya no estuviera en memoria** [I]: la caja de la ficha, a la vista bajo la capa,
   mantiene una referencia a su imagen, y la caché en memoria de Coil conserva también valores con
   referencias débiles, así que es muy improbable. Si ocurriera, la petición seguiría el camino
   normal (caché de OkHttp, y red solo si la entrada no está o ha caducado) con las reglas de
   ADR-048, ADR-051, ADR-052 y ADR-053, y durante esos milisegundos la capa se vería negra, sin
   indicador.
5. **Decodificar ampliando** [V] (`BitmapFactoryDecoder`, `StaticImageDecoder`): con `INEXACT` Coil
   nunca amplía al decodificar (`scale.coerceAtMost(1.0)`); ampliar en la decodificación exige
   `Precision.EXACT` y un tamaño, y daría un mapa de bits de unos 1.000 × 1.300 px (unos 5 MB) sin
   información nueva.
6. **Forzar solo caché** [V] (`NetworkFetcher`): con `networkCachePolicy(DISABLED)` Coil envía a
   OkHttp `Cache-Control: only-if-cached, max-stale=…`; si no hay entrada, OkHttp responde 504. Como
   `CoverResponseInterceptor` es de aplicación, vería ese 504 como "no es portada" y **añadiría la
   URL a `FailedCoverUrls`** (código actual): la portada quedaría como fallida toda la ejecución.
7. **Suavizado** [V] (referencia de `FilterQuality`): `None` es vecino más próximo (aspecto de
   escalera); `Low` (el valor por defecto de Coil y de Compose), bilineal; `High`, "bicúbico o
   mejor". `rememberAsyncImagePainter` acepta `filterQuality`. [NV]: qué hace Android exactamente con
   `High` (la referencia dice "typically"); se valora en el dispositivo.
8. **Atrás dentro de una entrada de Navigation 3** [V]+[I]: `NavDisplay` (androidx-main) registra su
   `NavigationBackHandler` antes de componer la escena; desde activity 1.12, `BackHandler` está
   reescrito sobre NavigationEvent y sigue la regla "last composed wins" (notas de versión). Por
   tanto, un `BackHandler` habilitado dentro de la ficha gana al de `NavDisplay` [I]; se comprueba en
   el dispositivo. El proyecto usa activity-compose 1.13.0 (ya dependencia de `:presentation`) y
   Navigation 3 1.2.2 (`libs.versions.toml`).
9. **Tarjeta de socio** [V] (código, `membercardimage/MemberCardImageScreen.kt`): destino de
   navegación propio (`MemberCardImage`) con fondo negro, X blanca (`ic_close`) con
   `WindowInsets.safeDrawing` y 4 dp, `LightSystemBarIcons()` privada (iconos claros con
   `WindowCompat.getInsetsController` y restauración en `onDispose`), zoom con `rememberSaveable` y
   cierre solo si la imagen es ilegible. Pinta con `StoredImage` (sin Coil, ADR-043).
10. **"Reducir animaciones"** [V] (código, `common/AnimationsEnabled.kt`): `rememberAnimationsEnabled()`
    lee `ANIMATOR_DURATION_SCALE != 0f` una vez; lo usan el brillo del esqueleto y el fundido de
    portadas.
11. **Estado tras el cierre del proceso** [V] (ADR-025, `navigation.md`): ningún ViewModel guarda
    estado y la ficha se recarga desde su clave (vuelve en `Loading`); `rememberSaveable` dentro de
    una entrada sí sobrevive al cierre del proceso (`rememberSaveableStateHolderNavEntryDecorator`).

## Options considered

### Punto 1 - Dónde vive la capa ampliada (Important)

#### Opción A - Capa dentro de la pantalla de la ficha (recomendada)
Un composable a pantalla completa por encima del `Scaffold` de la ficha, en la misma entrada de
navegación, con su estado en la pantalla (`rememberSaveable`), `BackHandler` para cerrarla y
`AnimatedVisibility` para el fundido.
- **Pros:** la ficha sigue compuesta debajo (el diseño pide "por encima de la ficha", que no se
  mueva y que el foco vuelva a la caja); el fundido de 200 ms es local, sin tocar las transiciones
  de `NavDisplay`; el atrás predictivo de la navegación no se dispara (el `BackHandler` lo
  intercepta), así que no aparece la animación que reduce la pantalla; la caja de la ficha sigue
  sujetando la imagen en memoria (hecho 4); navegación, claves y `AppNavigation` sin cambios.
- **Contras:** la capa no es un destino, así que "atrás cierra primero la capa" depende del orden de
  los manejadores (hecho 8, a comprobar en el dispositivo); hay que sacar la ficha de TalkBack y de
  los toques mientras la capa está abierta (no lo hace solo, como un diálogo).
- **Impacto:** `navigation.md`, solo una nota; `conventions.md` ("Portadas") cambia las filas de
  "decorativa", "nada encima" y "único composable que pide portadas".

#### Opción B - Destino de navegación, como la tarjeta de socio
Clave nueva (por ejemplo `DetailCover(coverIsbn, localCoverId, title)`) apilada sobre la ficha.
- **Pros:** el mismo patrón que `MemberCardImage`; el atrás lo gestiona `NavDisplay`; rotación y
  segundo plano resueltos por la pila.
- **Contras:** `NavDisplay` es de un solo panel: la ficha deja de estar compuesta y el cambio es un
  fundido cruzado de 700 ms (el por defecto, `navigation.md`), no la capa de 200 ms sobre la ficha;
  conseguir 200 ms exige metadatos de transición por entrada (`TransitionKey`, `PopTransitionKey`,
  `PredictivePopTransitionKey`). La capa se restauraría tras el cierre del proceso (contra el estado
  9 del diseño). Hay que pasar en la clave el ISBN, el `biblionumber` y el título (contra la pauta de
  pasar lo mínimo, ADR-015 y pregunta 18). Devolver el foco a la caja al volver exige estado extra.
- **Impacto:** clave nueva en `AppNavKey`, entrada en `AppNavigation`, cambios en `navigation.md`.

#### Opción C - `Dialog` de Compose a pantalla completa
- **Pros:** ventana propia: aísla toques, foco y TalkBack sin código; atrás con `onDismissRequest`.
- **Contras:** la ventana del diálogo trae su animación de sistema y su atenuación (quitarlas y hacer
  el fundido de 200 ms exige tocar la ventana con `DialogWindowProvider` y retrasar el cierre); los
  iconos de las barras del sistema dependen de la ventana del diálogo, no de la de la actividad, así
  que `LightSystemBarIcons` no se reutiliza tal cual; dibujar detrás de las barras exige
  `decorFitsSystemWindows = false`. Más riesgo que A para el mismo resultado.
- **Impacto:** como A, más código específico de ventana.

### Punto 2 - De dónde sale la imagen ampliada (Important: toca cuándo se piden portadas, ADR-048)

#### Opción A - La misma petición que la ficha, desde la caché en memoria (recomendada)
La capa pide la misma `CoverImageKey` que la caja de la ficha, con `rememberAsyncImagePainter` y las
mismas opciones (sin tamaño, sin cambiar la política de caché), más
`filterQuality = FilterQuality.High`. Por los hechos 2 y 3, acierta en memoria con la imagen
**original** desde el primer fotograma, sin decodificar, sin leer disco y sin red; la ampliación de
unas 3,6 veces la hace el dibujo, suavizada.
- Si, contra lo previsto, no está en memoria (hecho 4): camino normal (caché de OkHttp; red solo sin
  entrada o caducada), por un toque del usuario y con las reglas de siempre.
- Si la petición termina en error sin haber pintado nada: la capa se cierra sola, sin mensaje
  (estado 6 del diseño).
- **Pros:** la mejor imagen disponible, sin código nuevo en `:data`; reglas de red sin cambios; el
  mismo mecanismo que ya usa Favoritos para reutilizar la portada de la ficha (ADR-054).
- **Contras:** en el caso improbable del hecho 4, unos milisegundos de negro sin indicador y,
  sin red con la caché caducada, la URL entra en `FailedCoverUrls` como hoy cualquier portada sin red.

#### Opción B - Como A, pero solo desde caché (`only-if-cached`)
- **Pros:** garantía de cero red desde la capa, también con la caché caducada (sirve lo caducado).
- **Contras:** por el hecho 6, exige cambiar `CoverResponseInterceptor` para no registrar como fallido
  el 504 de `only-if-cached` (cambio en `:data`, en `contracts.md`, 3d, y en sus tests) para un caso
  casi imposible.

#### Opción C - Decodificar de nuevo ampliando al tamaño de la capa
`Precision.EXACT` y tamaño de la caja de la capa (hecho 5).
- **Pros:** la ampliación la hace el decodificador una vez, no el dibujo.
- **Contras:** otra decodificación y otra entrada en memoria de unos 5 MB por portada, posible
  esqueleto o negro mientras tanto, y ninguna información nueva; el suavizado del dibujo con `High`
  da un resultado comparable [I].

### Puntos de detalle (Minor, los decide el architect; valen con la opción A de los dos puntos)
1. **Estado de apertura:** un `Boolean` con `rememberSaveable` en la pantalla de la ficha. La capa
   solo se muestra si está pedida, la ficha está en `Content` y el libro tiene clave de portada (regla
   pura). Si la ficha no está en `Content` (tras el cierre del proceso vuelve en `Loading`), el
   indicador vuelve a `false`. Así sigue abierta al rotar y al volver de segundo plano (el ViewModel
   vive) y no se recupera tras el cierre del proceso (estado 9 del diseño), sin `UIState`, `UIEvent`
   ni `Mutation` nuevos: es estado de elemento de UI, como la carga de la portada (5f) y el arrastre
   (ADR-039).
2. **Fundido:** `AnimatedVisibility` con `fadeIn`/`fadeOut` de `tween(200)` (constante en
   `CoverDefaults`); con `rememberAnimationsEnabled() == false`, `EnterTransition.None` y
   `ExitTransition.None`. El mismo fundido con la X, con el toque y con atrás; sin atrás predictivo
   propio (`BackHandler`, no `PredictiveBackHandler`).
3. **Reutilización de la tarjeta de socio:** el fondo `Color.Black`, la X (`ic_close`, blanca,
   `WindowInsets.safeDrawing` y 4 dp) y `LightSystemBarIcons`, que se mueve sin cambios de
   comportamiento a `common/` para usarla en las dos pantallas. No se reutilizan el zoom
   (`ImageTransform` y compañía) ni `StoredImage` (sin gestos por decisión del usuario; las portadas
   van con Coil, ADR-047). `fittedImageSize` tampoco hace falta: el encaje lo hace `ContentScale.Fit`.
4. **Accesibilidad y teclado:** la caja con imagen pintada es un nodo con rol botón y "Ampliar
   portada"; esqueleto y relleno siguen decorativos. La capa lleva `paneTitle` "Portada de
   «{título}»", foco inicial en la X y la imagen con esa misma descripción; mientras está abierta, el
   contenido de la ficha queda fuera de TalkBack (`clearAndSetSemantics { }`); al cerrar, el foco
   vuelve a la caja si está compuesta. Escape cierra.
5. **Toques:** tocar en cualquier punto cierra, con una detección de toque sin semántica propia (para
   no crear un segundo botón para TalkBack); la capa recibe todos los toques, así que la ficha no
   recibe ninguno ni se desplaza.

## Decision
Aceptado el 2026-12-23. Palabras del usuario, transmitidas literalmente por la sesión principal:
"Acepto ADR-055 con las dos recomendaciones".

Se adoptan las dos recomendaciones del architect, con los puntos de detalle 1 a 5 de arriba
(decisiones Minor del architect):
- **Punto 1, opción A:** la capa ampliada vive dentro de la pantalla de la ficha (`DetailScreen`),
  en la misma entrada de navegación, y se cierra con `BackHandler`. Sin clave de navegación nueva.
- **Punto 2, opción A:** la imagen sale de la misma petición que la caja de la ficha (misma
  `CoverImageKey`, mismas opciones, sin tamaño ni cambio de política de caché, con
  `filterQuality = FilterQuality.High`), servida desde la caché en memoria de Coil.

**Contingencia (no vigente):** si la comprobación manual 4 de `ui-models.md`, 7.10 (atrás cierra
la capa y no la ficha) falla en el dispositivo, la salida es la opción B del punto 1 (destino de
navegación propio, como la tarjeta de socio). Exige un ADR nuevo que sustituya el punto 1 de este;
no se implementa sin él.

Dónde está la incertidumbre (se mantiene, se resuelve con las comprobaciones de 7.10):
- Que el `BackHandler` de la ficha gane al de `NavDisplay` (hecho 8: inferencia sobre "last
  composed wins"). Si en el dispositivo no gana, la salida es la opción B del punto 1, con un ADR
  nuevo.
- Que la imagen salga de la memoria en el primer fotograma de la capa (hechos 2 y 3: documentación y
  código, no medido en el dispositivo).
- La nitidez real a unas 3,6 veces (7 en la Rede) con `FilterQuality.High` (cálculo a mano).

## Consequences
- **Beneficios:** la portada se amplía con la resolución original de la fuente, en la práctica sin
  decodificar ni pedir nada; sin dependencias ni versiones nuevas; sin cambios en `:domain`,
  `:data`, `contracts.md`, rutas de navegación, `UIState`, `UIEvent` ni `Mutation`.
- **Costes aceptados:** dos composables de `common/` piden portadas (`CoverImage` y el de la capa),
  así que la regla "único composable" pasa a "únicos dos, en `common/`"; la caja de la ficha deja de
  ser decorativa cuando hay imagen; un manejador de atrás propio en la ficha.
- **Seguimiento:** pasos Z1 y Z2 de `ui-models.md`, 7.10, con sus comprobaciones manuales en el
  dispositivo (atrás, primer fotograma, nitidez, "reducir animaciones", rotación, TalkBack). Si el
  usuario acepta este ADR, pasan a vigentes la sección 5g y el bloque 7.10 de `ui-models.md` y las
  filas "desde Z1"/"desde Z2" de `conventions.md` ("Portadas").
- **Fuera de alcance:** zoom con gestos, indicador de pulsable, ampliar desde la lista o desde
  Favoritos, compartir o guardar la imagen.

## Sources
| Fuente | Dato verificado | Fecha |
|--------|-----------------|-------|
| https://coil-kt.github.io/coil/compose/ | `rememberAsyncImagePainter` "always loads the image with its original dimensions"; con caché en memoria, estado `Empty` en la primera composición pero la imagen "will be drawn in the first frame" | 2026-12-23 |
| https://raw.githubusercontent.com/coil-kt/coil/3.6.3/coil-compose-core/src/commonMain/kotlin/coil3/compose/AsyncImagePainter.kt | Petición sin tamaño → `size(SizeResolver.ORIGINAL)`; `precision(INEXACT)` si no se fija; parámetro `filterQuality` | 2026-12-23 |
| https://raw.githubusercontent.com/coil-kt/coil/3.6.3/coil-compose-core/src/commonMain/kotlin/coil3/compose/internal/utils.kt | `requestOf(model)` construye la petición con `.data(model)` sin tamaño explícito | 2026-12-23 |
| https://raw.githubusercontent.com/coil-kt/coil/3.6.3/coil-core/src/commonMain/kotlin/coil3/memory/MemoryCacheService.kt | Clave sin tamaño salvo con transformaciones (`coil#size`); valor no reducido válido con tamaño original o `INEXACT`; reducido, solo si no es menor que el destino (1 px de tolerancia) | 2026-12-23 |
| https://raw.githubusercontent.com/coil-kt/coil/3.6.3/coil-core/src/androidMain/kotlin/coil3/decode/BitmapFactoryDecoder.kt | Con `INEXACT`, `scale.coerceAtMost(1.0)`; `isSampled = inSampleSize > 1 \|\| inScaled` | 2026-12-23 |
| https://raw.githubusercontent.com/coil-kt/coil/3.6.3/coil-core/src/androidMain/kotlin/coil3/decode/StaticImageDecoder.kt | API 29+; solo fija tamaño destino si reduce o con `EXACT` | 2026-12-23 |
| https://raw.githubusercontent.com/coil-kt/coil/3.6.3/coil-network-core/src/commonMain/kotlin/coil3/network/NetworkFetcher.kt | Con `networkCachePolicy` sin lectura: `only-if-cached, max-stale=…`; sin entrada, 504 | 2026-12-23 |
| https://raw.githubusercontent.com/coil-kt/coil/3.6.3/coil-core/src/commonMain/kotlin/coil3/request/ImageResult.kt | `SuccessResult` con `dataSource`, `memoryCacheKey` e `isSampled` | 2026-12-23 |
| https://developer.android.com/reference/kotlin/androidx/compose/ui/graphics/FilterQuality | `None` vecino más próximo, `Low` bilineal, `Medium` bilineal con mipmaps, `High` bicúbico o mejor ("typically") | 2026-12-23 |
| https://developer.android.com/jetpack/androidx/releases/activity | 1.12.0: `OnBackPressed` reescrito sobre NavigationEvent; `BackHandler` "last composed wins" (1.12.0-alpha06); 1.13.0 (2026-03-11) sin cambios en atrás | 2026-12-23 |
| https://raw.githubusercontent.com/androidx/androidx/androidx-main/navigation3/navigation3-ui/src/commonMain/kotlin/androidx/navigation3/ui/NavDisplay.kt | `NavigationBackHandler` registrado antes de componer la escena; metadatos `TransitionKey`, `PopTransitionKey`, `PredictivePopTransitionKey`. Rama `androidx-main`, no la etiqueta 1.2.2 | 2026-12-23 |
| https://slack-chats.kotlinlang.org/t/29836865 (comunidad, no oficial) | Un `NavigationBackHandler` compuesto después de `NavDisplay` toma precedencia | 2026-12-23 |
| https://developer.android.com/reference/kotlin/androidx/compose/ui/semantics/SemanticsPropertyReceiver | `paneTitle`, `isTraversalGroup`, `hideFromAccessibility()` (no dice si oculta descendientes; por eso se usa `clearAndSetSemantics`) | 2026-12-23 |
| Código del repositorio (`CoverImageModule.kt`, `CoverResponseInterceptor.kt`, `FailedCoverUrls.kt`, `CoverImage.kt`, `MemberCardImageScreen.kt`, `AppNavigation.kt`, `DetailScreen.kt`, `DetailContent.kt`, `AnimationsEnabled.kt`, `libs.versions.toml`) | Hechos 1, 2, 6, 9 y 10; Coil 3.6.3, activity-compose 1.13.0, Navigation 3 1.2.2 | 2026-12-23 |
| `docs/architecture/koha-opac.md` (6.10, 6.11) y ADR-053 | Tamaños de las fuentes: CEGAL ~270 × 360 px, Rede 140 × 215 px, AbeBooks ~255-360 × 385-500 px (a ojo) | 2026-12-23 |
