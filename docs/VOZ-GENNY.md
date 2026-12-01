# Voz local Genny y lectura matemática

La aplicación incorpora un banco de palabras españolas sintetizadas con [Genny de ogomez92](https://github.com/ogomez92/genny), reproducido con código Java compartido. Android usa AudioTrack y Windows Java Sound. No se necesita SAPI, un TTS instalado, Python ni Internet para reproducirlo.

Es una voz sintética de respaldo que combina **60 frases frecuentes pre-renderizadas con prosodia continua** (locuciones matemáticas, orientación espacial y etiquetas docentes con timbre `crisp_reader`) y **2.439 palabras españolas** del vocabulario de la aplicación y de las lecciones `.fao`, además de resolución en tiempo de ejecución de palabras sin tilde, plurales, adverbios en `-mente` y compuestos. Las palabras desconocidas que no puedan resolverse se anuncian mediante deletreo. No se presenta como un port completo del sintetizador Python en tiempo de ejecución ni como una voz neuronal. Su inteligibilidad requiere una prueba auditiva con usuarios.

En Windows, **Usar voz local Genny incluida, sin SAPI** está en Sonido y mando. Se usa también como respaldo si no hay voz SAPI disponible. En Android, la opción está en Sonido y en Imagen inteligente; en Matemáticas aparece como el primer motor de la lista, incluso si Android no tiene ningún TTS instalado. Las opciones de voz instalada siguen disponibles.

La capa `MathSpeech` convierte los símbolos, unidades de medida/frecuencia/datos (`km`, `cm`, `mm`, `kg`, `Hz`, `kHz`, `MB`, `GB`), monedas (`€`, `$`) y abreviaturas españolas (`pág.`, `núm.`, `etc.`, `aprox.`) a texto antes de enviarlos a cualquier voz: `x^2 = 1/2` se pronuncia «equis elevado a dos igual a uno sobre dos» (usando las frases continuas `#elevado a` e `#igual a` en `GennyVoice`). Los decimales mantienen sus cifras después de la coma. También se convierten operadores Unicode, comparaciones, porcentajes, paréntesis, raíces y nombres de funciones. El texto visual, los cálculos y las anotaciones guardadas conservan su contenido original.

El reproductor permite cancelar una frase al detener o cambiar de pantalla. La exploración matemática espera a que termine la voz para volver a producir tonos de contacto. En el mapa de objetos, mantener el contacto dentro de la misma zona no vuelve a iniciar la etiqueta.

## Banco y reproducción

`core/assets/voice/genny-es.bin` contiene audio PCM mono de 16 kHz con claves de vocabulario. Incluye el vocabulario de los controles, las categorías del detector, los términos matemáticos y las letras españolas para deletreo. `genny-es.json` registra revisión de Genny, parámetros y SHA256 del banco. Ambos se incluyen en el APK y en los paquetes Windows.

`core/test.ps1` comprueba la lectura del banco, los términos matemáticos, el deletreo, los límites del PCM y la salida sin dependencias de voz del sistema. Produce `core/tests/out/genny-matematicas.wav` con el mismo banco que usan las aplicaciones. Las pruebas automáticas no verifican comprensión humana ni los altavoces de un teléfono real.

## Regenerar

La generación con la bifurcación local `genny-tts` (0.2.0+, revisión upstream `13258e8` de `ogomez92/genny`) utiliza su motor unificado `genny_engine.py` acelerado en C (`genny_dsp.c`), **sin requerir NumPy ni SciPy**. También sigue aceptando un checkout original de Genny si se dispone de NumPy/SciPy. El banco actual (`2.526` entradas: `2.439` palabras, `27` letras y `60` frases continuas con voz `female` y timbre docente `crisp_reader`) se genera con `genny-tts`. Las aplicaciones siguen reproduciendo PCM sin cargar Python ni la biblioteca C de Genny. Ejecuta:

```
python tools/Build-Genny-Voice.py RUTA_AL_CHECKOUT_DE_GENNY
# O bien, desde este proyecto:
python tools/Build-Genny-Voice.py ../genny-tts
```

La caché se guarda en `tools/tts-cache/`, excluida de Git. Se separa automáticamente por hashes del motor Python, adaptador, articulación española, diccionario CMUdict, biblioteca nativa cargada, generador y parámetros de voz. `genny-es.json` registra esos datos además de la revisión original `13258e8`. El código Python de Genny y sus dependencias no se incorporan a las aplicaciones.

Con Python estándar, `python tools/tests/check_genny_fork.py ../genny-tts` verifica procedencia, hash y coincidencia exacta del banco en palabras con R, letras, la conjunción «y» y frases continuas (`#igual a`, `#elevado a`, `#raíz cuadrada de`, `#nota`). También compara la síntesis C DSP frente al respaldo en Python puro, mide tiempos en el equipo y genera dos WAV de R/RR en `core/tests/out/`. Estos tiempos no miden latencia Android ni comprensión auditiva. Véase [la revisión técnica](REVISION-GENNY-C.md).
