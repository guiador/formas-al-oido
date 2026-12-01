# Continuidad — blind visualizer

Actualizado el 1 de diciembre de 2026. Formas al oído: exploración geométrica, matemática, imágenes y voz local en Android y Windows.

## Actualización del 1 de diciembre de 2026 (compilado, unificado y verificado)

- **Taller de triángulos rectángulos y razones trigonométricas:** Añadido `core/src/org/formasaloido/RightTriangle.java` (5 modos de construcción, 6 plantillas notables, 6 orientaciones incluida hipotenusa horizontal, intercambio de ángulo de referencia $\alpha \leftrightarrow \beta$, marca de $90^\circ$, 6 razones trigonométricas con pares sonoros numerador/denominador, teorema de Pitágoras, `describeAt` y práctica de identificación) junto con `MathSpeech.normalize` ampliado (`csc`/`sec`/`cot`, `α`/`β`/`θ`), pruebas en `core/tests/TrigChecks.java` (`core/test.ps1`), interfaz Android (`android/src/org/formasaloido/TrigActivity.java`, `AndroidManifest.xml`, `MainActivity.java`, `MathActivity.java`), interfaz y puente Windows (`windows/src/WindowsTrig.cs`, `DesktopEngine.java`, `FormasWindows.cs`, `windows/build.ps1`, `windows/tests/engine-checks.cjs`) y documentación en `docs/TRIGONOMETRIA.md`.
- **Primer vistazo visual (`VisualGist`):** Añadido `core/src/org/formasaloido/VisualGist.java` (cierre morfológico en tres escalas `SQUINT_LEVELS`, masas agrupadas, espacios negativos interiores y canales blancos, simetría horizontal/vertical, ortogonalidad, alineación y anomalías de contorno o margen, 4 planos de demostración `DEMOS` y programas sonoros `programQuickGlance`/`programSymmetry`/`programLayer`), pruebas en `core/tests/GistChecks.java` (`core/test.ps1`), interfaz Android (`android/src/org/formasaloido/GistActivity.java`, `AndroidManifest.xml`, `MainActivity.java`), interfaz y puente Windows (`windows/src/WindowsGist.cs`, comandos `GIST_*` en `DesktopEngine.java`, `FormasWindows.cs`, `windows/build.ps1`, `windows/tests/engine-checks.cjs`) y documentación en `docs/PRIMER-VISTAZO.md`.
- **Unificación arquitectónica y de interfaz (`SpatialScene` y 5 espacios):** Creado el contrato común `core/src/org/formasaloido/SpatialScene.java` (implementado por `RightTriangle`, `VisualGist.Result` y `ObservationCatalog.Scene`, verificado en `core/tests/SpatialSceneChecks.java`), extraído `android/src/org/formasaloido/AndroidShell.java` (ajustes de audio compartidos, vibración, viewport `600×450`, galería real e imagen activa) y agrupada la navegación principal en **5 espacios** en Android y Windows (`Aprender`, `Estudio Visual`, `Matemáticas`, `Orientación`, `Ajustes`), conservando la imagen activa entre lentes (`Imagen y cámara`, `Primer vistazo`, `Trazar y guía`, `Objetos e IA`).
- **Catálogo ampliado de observación y galería real (`ObservationCatalog` + `core/assets/gallery/`):** Añadido `core/src/org/formasaloido/ObservationCatalog.java` y `core/tests/CatalogChecks.java` con 16 escenas de ángulos, tangencias, grafos y proyecciones 3D, 4 mapas de alturas sintéticos (`HEIGHT_DEMO`), ampliación de `ImageTrace.demo` a 8 dibujos, `VisualGist.DEMOS` a 12 planos (pares limpio/roto, cruz figura-fondo, Kanizsa, barras y planta de habitación; corregido umbral inclusivo `<= threshold` de Otsu en `VisualGist.analyze`), `TraceDrawing.demo` a 8 trazos, `MathLesson.PLANES` a 13 gráficas (`|x|-2`, `x^3/4`, `1/x`, `2^x-2` y sistema `2×2`), `RightTriangle.PRESETS` a 10 triángulos, 6 archivos `.fao` y 6 imágenes reales `CC0`/Dominio público verificadas con SHA256 en `core/assets/gallery/GALLERY-NOTICE.md` y `THIRD-PARTY-NOTICES.md` (`docs/CATALOGO-OBSERVACION.md`).
- **Estado de verificación:** Corregidos `findChannels` en `VisualGist.java` (detección de canales entre columnas en documentos con cabecera o pie completos), lambdas Java 8 en `TrigActivity.java` y delegado `Converter<PointF,PointF>` en `WindowsGist.cs`. Compilados y verificados en verde: `core/test.ps1` (incluidos `TrigChecks`, `GistChecks` y `SpatialSceneChecks`), `windows/build.ps1` (x86/x64), `windows/test.ps1` (`test-storage.ps1`, `engine-checks.cjs` con `node` y `--smoke-test` en x86/x64) y `android/build.ps1` (APK `Formas-al-oido-0.13.0.apk` firmado y verificado). Sigue pendiente la validación humana con TalkBack, NVDA, Narrador, audio físico y hardware real.

## Actualización del 23 de noviembre de 2026

- **Actualización integral del motor Genny (`13258e8` · `genny-tts` 0.2.0 sin NumPy/SciPy):** `tools/Build-Genny-Voice.py` y `tools/tests/check_genny_fork.py` operan directamente sobre el motor unificado `genny_engine.py` acelerado en C (`genny_dsp_x64.dll`) sin requerir NumPy ni SciPy. El banco `core/assets/voice/genny-es.bin` y `genny-es.json` se actualiza a la revisión upstream `13258e8` con **2.526 entradas** (`2.439` palabras que cubren interfaz, detector de visión, unidades y las 4 lecciones `.fao`, `27` letras y `60` frases continuas `#...` con prosodia de frase completa y timbre docente `crisp_reader` para notas y pistas).
- **Prosodia por frases y normalización contextual en el núcleo Java:** `GennyVoice` resuelve de forma greedy locuciones continuas de varias palabras (`#igual a`, `#elevado a`, `#raíz cuadrada de`, `#abre paréntesis`, `#punto de partida`, `#nota`, `#pista`, etc.) antes de recurrir a palabras sueltas, morfología o deletreo. `MathSpeech.normalize` incorpora expansión contextual española de abreviaturas (`pág.`, `núm.`, `etc.`, `aprox.`), unidades (`km`, `cm`, `mm`, `kg`, `Hz`, `kHz`, `MB`, `GB`) y monedas (`€`, `$`) con concordancia singular (`1 km` → `un kilómetro`).
- **Síntesis acústica de marcadores y perfiles inspirada en Genny (`Sound.java` y `web/app.js`):** Se reemplazan los tonos sinusoidales simples de los marcadores y vértices por modelos físicos/FM/inarmónicos inspirados en `genny/osc.py`: timbre de madera/marimba inarmónica (`1 : 2.76 : 5.40`) en esquinas (`corner`), campana FM de dos operadores en giros de curva (`turn`/`bend`), armónicos de campana (`1 : 2 : 3.01`) en figura cerrada (`closed`), transitorio percusivo tipo *mallet* en vértices (`vertex`) e inarmonicidad de cuerda real en el perfil Cuerda (`profile == 1`).

## Actualización del 18 de noviembre de 2026

- **Inicio básico y paridad Android/Windows:** `BasicStart` (asistente de 4 pasos y modo básico persistido), `WindowsBasicStart.cs`, `BasicStartDialog.java`, `WindowsQuestions.cs` (cuestionarios de cierre/vértice y valoración de esfuerzo en Windows), `SessionSummary` (análisis unificado de sesiones Android y Windows), `TraceEvaluation` (comparación geométrica de trazos frente a la figura objetivo en el Taller de Android, Windows y el prototipo web) y `WindowsCamera.cs` (captura estática desde webcam vía `avicap32.dll`).
- **Voz y lecciones:** `GennyVoice` añade resolución en tiempo de ejecución de palabras sin tilde, plurales españoles y compuestos sin alterar `tools/Build-Genny-Voice.py`, `genny-es.bin` ni `genny-es.json` (se conservan exactamente las 2.228 entradas y sus hashes). Se amplía la biblioteca a 4 lecciones `.fao` anotadas (`potencias-y-jerarquia.fao` y `trigonometria-y-circunferencia.fao`), verificadas por `TeachingChecks` y empaquetadas en `Formas-al-oido-Prueba-docente-0.8.0.zip`.
- **Construcción y verificación:** `tools/Build-Helpers.ps1` autodetecta JDK, Android SDK, NDK y CMake en `Codex/Soporte/Herramientas` y protege `Prepare-OpenAL.ps1` y `Prepare-Vision.ps1` con mutex de compilación y copia condicional (`Copy-FileIfChanged`) para evitar bloqueos concurrentes; `tools/test.ps1` elimina junctions de forma no interactiva en Windows PowerShell 5.1 y PowerShell 7; `tools/Verify-All.ps1` y `.github/workflows/ci.yml` unifican las comprobaciones.
- **Límite vigente:** Todas las pruebas automatizadas describen únicamente las comprobaciones de software y formularios en modo silencioso; la validación humana con TalkBack, Jieshuo, NVDA, Narrador, audio físico, cámara real y eficacia pedagógica sigue pendiente.

## Punto de partida

Repositorio de trabajo: https://github.com/guiador/formas-al-oido (public). Se conserva el historial y la procedencia; esta organización no convierte los componentes de terceros en código propio.

core: geometría, audio, MathSpeech, GennyVoice y SceneMap; audio: OpenAL; android y windows: interfaces; web: prototipo separado.

## Construcción y comprobación

core/test.ps1, android/build.ps1 y windows/build.ps1. Windows requiere los JRE fijados por sus JSON de herramientas; SDK/JDK se pueden indicar explícitamente.

core/test.ps1; windows/test.ps1 cuando los paquetes estén construidos. tools/tests/check_genny_fork.py comprueba el banco frente a Genny.

Comprobaciones ejecutadas durante la preparación de continuidad:

- APROBADA: `pwsh.EXE -NoProfile -File core/test.ps1` (21.14 s).
  Resultado: PASS 15548 math checks: exact arithmetic, precedence, carry/borrow, division, linear equations, polynomials, trig units, rejected domains, serialization, progressive development and Cartesian geometry.; PASS 23 teaching checks: authored stages, coordinate/fragment anchors, feedback, inert text, cursor, bounds and portable FAO roundtrip.; PASS 27709 math exploration checks: frame, air, contact, fill, negative, filters and identical shared image scans.

Las comprobaciones automáticas describen sólo lo ejecutado. No certifican accesibilidad humana, funcionamiento de todos los dispositivos ni equivalencia entre un paquete anterior y el código actual. La evidencia histórica conserva su fecha y versión.

## Entrega y entorno local

Revisión de flujo del 23 de octubre: [hallazgos, correcciones, verificación y prioridades](docs/REVISION-FLUJO-2026-10-23.md). Windows conserva el recorrido al entrar en orientación y leer con Genny, recuerda la voz elegida y limpia el contexto al generar una figura libre. Android interrumpe Genny desde los transportes, mantiene el origen de ejemplos cacheados y los índices del mapa al restaurarlo, y registra el contexto guiado real. La limpieza comprueba enlaces intermedios y anidados sin descender en ellos. Si falta la clave Android, ahora se exige `-CreateTestKey` para crear una identidad nueva; recuperar la clave existente sigue siendo obligatorio para actualizar instalaciones previas.

Pasaron el núcleo completo, herramientas, web, construcción/pruebas Windows x86/x64, los dos modelos de visión en ambas arquitecturas, OpenAL con backend null y la coincidencia de las 2.228 entradas Genny con el entorno original. Para esta última usar `../genny-tts/.cache/python-portable/python/python.exe` con `PYTHONPATH=../genny-tts/.cache/host-deps`; NumPy/SciPy de otro entorno hacen fallar correctamente la procedencia. El informe conserva el fallo inicial y sus versiones. Tras la limpieza, las muestras y JSON de Genny se conservan en `Codex/Entregas/Administracion/Limpieza-Formas-al-oido-2026-10-23/evidencia/core/tests/out/`.

También pasó la construcción Android universal, firma v2/v3 y alineación. El APK de comprobación está en `Formas al oído/Android` dentro del proyecto; los ZIP Windows finales están en `Formas al oído/Windows`. Las carpetas intermedias de `windows/build` se enviaron después a la Papelera. No se publicaron versiones. OpenAL ARM32 se recompiló; las otras ABI se recuperaron del APK conservado, verificado con su SHA-256. La validación Android de esta revisión corresponde a construcción, no a ejecución en un teléfono.

En el equipo de trabajo, el índice único es `Codex/Entregas/Formas al oído`. `Codex/Entregas/LEEME.md` y sus manifiestos identifican los paquetes conservados y sus SHA-256. Las entregas anteriores a esta revisión no deben presentarse como compilaciones de este commit. Los paquetes y entornos no forman parte del código fuente.

Las herramientas locales se reúnen en `Codex/Soporte/Herramientas`; los enlaces de compatibilidad conservan las rutas de los scripts. En otro equipo se deben preparar las dependencias indicadas por este proyecto. No copiar ciegamente rutas de Guillermo ni tratar un entorno virtual Windows como un instalador portable.

Las claves de firma y configuraciones privadas se conservan localmente y se excluyen de Git. No se sustituyen para crear una actualización; usar las claves existentes o documentar una nueva identidad de paquete. No incorporar cuentas, bases, fotos ni documentos de usuarios a las pruebas.

## Próximo trabajo útil

La [continuación de la revisión](docs/CONTINUACION-FLUJO-2026-10-23.md) implementa guardado con temporal/respaldo y trabajador de escrituras, historial de sesiones en ambas plataformas y borrador matemático privado. [Escuchar guía](docs/ESCUCHAR-GUIA.md) permite señalar una ruta en directo, terminarla y repetir sólo sus tramos, también más despacio. La selección de última guía es temporal; el proyecto conserva los trazos en el formato anterior. Los límites se anuncian y no se incrementan silenciosamente.

`core/test.ps1` incluye ahora StorageChecks, GuideChecks y DraftChecks; `windows/test.ps1` ejecuta también `windows/test-storage.ps1`. La prueba del formulario crea dos tramos de guía y dos sesiones separadas, por eso comprueba ocho trazos finales y dos archivos nuevos de sesión. Los borradores y snapshots se guardan fuera de Git. La validación de TalkBack/hover, NVDA/Narrador y seguimiento perceptivo sigue pendiente en equipos reales.

Pasaron la construcción final de esta continuación, las pruebas Windows x86/x64 y las suites nuevas del núcleo (14 de almacenamiento, 16 de guía y las de borrador), además de las anteriores. Android verificó firma/alineación y conserva el certificado de la entrega previa. Construir Android y Windows en secuencia: ambos preparan los mismos assets/cachés OpenAL y un intento concurrente encontró un archivo bloqueado. El informe conserva ese fallo intermedio.

La verificación local de paquetes con el banco R/RR actual ya pasó: `windows/package.ps1` y `tools/Verify-Packages.ps1`. Los APK/ZIP nuevos están en `Formas al oído` dentro del proyecto; `Codex/Entregas/Formas al oído` es un enlace a esa misma carpeta, no una copia histórica independiente. El siguiente paso es probar voz, guía, contacto y lectores en dispositivos. Revisar docs/REVISION-GENNY-C.md antes de portar más DSP. La voz concatenada deletrea vocabulario nuevo.

Limpieza solicitada el 23 de octubre: 8 destinos, 1.211 archivos y 1.168.761.105 bytes enviados a la Papelera (sin vaciarla). Se conservaron las últimas entregas, herramientas reutilizables, fuentes, clave y el repositorio independiente `prototipo`. Se archivaron 23 archivos de evidencia antes de retirar builds, salidas de pruebas, caché Python y ZIP de JRE ya extraídos. La comparación SHA-256 de 144 fuentes/clave y 7 archivos de entrega pasó. Plan, acciones, hashes y resultado están en `Codex/Entregas/Administracion/Limpieza-Formas-al-oido-2026-10-23/`. Para repetir las pruebas de Windows primero reconstruir `windows/build`.

Antes de editar, leer el alcance vigente y revisar `git status`. Mantener separados cambios de producto, construcción y limpieza. Conservar las APIs, formatos y licencias salvo que la tarea requiera cambiarlos y se pueda verificar la migración. Las instrucciones posteriores del usuario prevalecen sobre esta nota.

## Referencias

- [README.md](README.md)
- [docs/VOZ-GENNY.md](docs/VOZ-GENNY.md)
- [docs/REVISION-GENNY-C.md](docs/REVISION-GENNY-C.md)
- [docs/EVALUACION.md](docs/EVALUACION.md)
