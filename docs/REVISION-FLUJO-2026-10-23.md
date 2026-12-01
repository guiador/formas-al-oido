# Revisión del flujo de Formas al oído

23 de octubre de 2026. Revisión de las fuentes locales de Android, Windows, núcleo, audio, prototipo web, documentación y scripts. La revisión separa comportamiento comprobado automáticamente, inspección de código y validación humana pendiente.

## Resultado

La arquitectura compartida permite mantener las reglas geométricas y sonoras en Java y verificar muchos casos sin dispositivos. El principal problema del flujo era la conservación del contexto: ciertas acciones de navegación borraban un recorrido, conservaban una fotografía anterior o cambiaban el tratamiento de un ejemplo al recuperarlo. También había instrucciones de uso que correspondían a versiones anteriores.

El recorrido que conviene consolidar es: elegir salida y volumen → escuchar referencias → una actividad → explorar o repetir → responder o registrar impresión → conservar y exportar. Taller, imágenes y matemáticas son recorridos adicionales con necesidades propias; ofrecerlos todos al comienzo aumenta la carga de aprendizaje.

## Flujos revisados

| Flujo | Comportamiento y límite |
| --- | --- |
| Inicio y ajustes | Android comienza en Guía; Windows abre su formulario y conecta el proceso Java incluido. Genny proporciona voz local; las voces instaladas son alternativas. Elegir Genny en Windows ahora se conserva. Falta comprobar instalación y primera sesión con lectores reales. |
| Guía y exploración | 29 actividades, variantes, referencias y cambios de granularidad. La impresión «Lo encontré» no equivale a una respuesta correcta. Android dispone de tareas de identificación que Windows todavía no ofrece con equivalencia. |
| Pausa y orientación | Se distingue pausar de detener. Consultar o leer una posición conserva el recorrido; continuar interrumpe la lectura anterior. Detener y cambiar de escena invalidan el marcador. La navegación al panel de orientación Windows ya permite completar este recorrido. |
| Cambio de fuente | Una figura libre Windows restaura fondo, capa, estado de dibujo y selección semántica; evita explorar trazos mientras se muestra una figura nueva. Los ejemplos Android conservan su condición de dibujo cuando se recupera una copia creada tras esta corrección. |
| Imágenes y cámara | Los ejemplos geométricos usan contornos; fotografías y capturas usan nodos reconocidos, con umbral 0.60 y máximo seis. Las cajas son zonas de contacto. Android cierra la cámara al salir/pausar y permite congelar; Windows importa capturas. La inferencia Android y la cámara requieren pruebas físicas. |
| Imagen inteligente | Selección, ampliación, retorno al conjunto y correcciones temporales. Se conservan los índices al volver al conjunto Android. El botón de API envía la captura completa; los motores locales no la envían. La prueba de protocolos usa servicios simulados. |
| Taller | Captura, final de trazo, capas, deshacer por trazo, lectura y proyectos compartidos. El archivo de proyecto contiene geometría y etiquetas; el archivo de resultados tiene otro alcance. No equivale a colaboración remota. |
| Matemáticas y docencia | Preparar expresión → elegir lectura → avanzar manualmente → notas/etapas → guardar FAO. Los cálculos se resuelven localmente. Cambiar el texto exige preparar de nuevo. El historial de ejercicios es temporal y las notas necesitan guardado explícito. |
| Sesiones | Android restaura su sesión actual; Windows conserva archivos separados por apertura. Exportar no equivale a disponer de un navegador de historial. Los esquemas y tareas de las plataformas aún no permiten comparar resultados automáticamente. |
| Web | Demostración independiente con generación, audio, tareas y almacenamiento local. Sus 2.500 figuras de prueba no demuestran equivalencia con las aplicaciones nativas ni validan interacción completa con el navegador. |
| Construcción y mantenimiento | JDK, SDK, dependencias de visión/audio y JRE Windows fijados; firma local Android y formatos existentes conservados. Se refuerza la limpieza y se impide crear una identidad de firma nueva sin pedirla explícitamente mediante un parámetro. |

## Inconsistencias corregidas

| Problema | Corrección | Evidencia disponible |
| --- | --- | --- |
| Entrar en Orientación Windows llamaba a Detener; perder el foco del lienzo también cancelaba el recorrido. | Pausa explícita, sin borrar programa o marcador; interrupción de voces y vibración. | Prueba del formulario real en modo silencioso: iniciar, marcar, mover foco/cambiar pestaña y volver al marcador. |
| La orden VOICE del motor Windows borraba el programa antes de leer el estado. | La voz pausa el sonido. CONTROL interrumpe Genny antes de continuar. El modo de pruebas silencioso cubre también VOICE. | Prueba de protocolo: marcar → pausar → lectura simulada → volver al marcador → continuar. No mide reproducción física de voz. |
| Los transportes Android detenían TTS del sistema, pero podían dejar activa Genny y su continuación pendiente. | Se cancela Genny en Guía, Matemáticas e Imagen inteligente; se invalida también la continuación de voz de esta última. | Inspección del flujo y compilación Android; interacción física pendiente. |
| Generar una figura libre Windows podía mantener la foto, las regiones y una capa de trazos de la exploración anterior. | Se limpia ese contexto antes de enviar RANDOM y se restablece la capa de fondo. | Regresión del formulario con un fondo sintético y capa de trazos. |
| Windows no guardaba la elección de Genny. | Se persiste y restaura gennyVoice, también al cambiar la casilla. | Regresión de guardado/restauración en la carpeta aislada del formulario de pruebas. |
| El caché PNG Android perdía el origen de los ejemplos y los enviaba al detector al reabrirlos. | Se conserva el origen del caché en preferencias al completar su escritura; eliminar la copia elimina ese dato. | Inspección y compilación. Un caché antiguo sin ese dato mantiene el comportamiento anterior hasta volver a cargar el ejemplo. |
| Restaurar el conjunto Android reconstruía SceneMap y volvía a filtrar etiquetas corregidas. | Se recupera el mapa raíz existente, con sus índices estables. | Inspección y compilación; las pruebas compartidas verifican las reglas de SceneMap, no esta interacción Android. |
| Una figura libre podía heredar guided y el nombre de pantalla anterior al registrarse; una figura guiada se registraba antes de restablecer el nivel. | Se usa el estado real guided y se establece el contexto guiado antes de registrar la figura. | Inspección y compilación. No se modifica retrospectivamente el historial existente. |
| La limpieza sólo comprobaba el enlace del destino; una ruta intermedia o un enlace anidado podía quedar fuera del control. La raíz con separador final podía eludir la comparación. | Se normaliza la ruta y se comprueban ancestros y descendientes por niveles, antes de cualquier eliminación recursiva. Se rechazan enlaces y repositorios anidados. | Pruebas con una junction real, un destino preservado, rutas fuera del límite, raíz con variantes y repositorio anidado. |
| Android generaba automáticamente otra clave cuando faltaba la habitual, aunque se estaba intentando construir una actualización. | Fallo temprano si falta la clave. Sólo -CreateTestKey autoriza crear una identidad de pruebas nueva. | Sintaxis, construcción con la clave existente y ejecución de una copia del script en una carpeta de prueba sin clave: rechazada antes de preparar dependencias, sin crear otra. No se borra ni sustituye la clave real. |
| Manuales y mensajes negaban la voz incluida, el reconocimiento o las conexiones opcionales. | Se actualizan mensajes de imagen/matemáticas, README de plataformas, manuales matemático/de orientación y LEEME Windows. | Contraste con manifiesto y código actual. Los avisos de terceros se conservan. |

## Verificación de esta revisión

- Núcleo: aprobadas todas las suites de core/test.ps1. Incluyen 11.377.776 aserciones de geometría/audio, 803 comprobaciones de imagen, 33.037 de trazos/barridos, 36 de orientación, 31 de regiones/protocolos simulados, 23 de nodos/contacto, 59 de voz, 15.548 matemáticas, 23 docentes y 27.709 de exploración matemática.
- Web: aprobadas las 2.500 figuras reproducibles y sus límites geométricos con node web/test.cjs. El ensayo no ejecuta todo el DOM ni un lector de pantalla.
- Herramientas: aprobadas tools/test.ps1 y la comprobación de sintaxis de los scripts modificados. No se ejecutó una limpieza general del proyecto.
- Windows: compilación x86/x64 y pruebas del motor/formulario. Incluyen sesiones anteriores preservadas, último trazo, FAO y regresiones nuevas de navegación/contexto. Las pruebas del formulario usan salida silenciosa.
- Visión Windows: las variantes compacta y estándar devolvieron las categorías esperadas sobre una fotografía de prueba, en x86 y x64. No mide exactitud general ni reconocimiento en Android.
- OpenAL Windows: aprobadas pruebas x86/x64 de contexto, orientación, vaciado y cola con dispositivo null. No equivalen a una escucha humana con auriculares.
- Genny: las 2.228 entradas coinciden exactamente con el fork y su procedencia. La primera ejecución falló al usar NumPy 2.5.3/SciPy 1.18.1 frente a 1.23.3/1.8.1 registrados; con Python portátil y host-deps del laboratorio pasó sin regenerar el banco. No se relajó la comparación de procedencia. La medición C/SciPy corresponde sólo al equipo de desarrollo.
- Android: aprobada la construcción final del APK universal, verificación de firma v2/v3 y alineación de cuatro bytes. SHA-256 del APK: `a74dc18e59a8d7475d8954453e38a2c9c02c27f6c715da21c2d0dbb94b4b6f56`. Se comparó también el SHA-256 del certificado con el APK conservado: misma identidad de firma. OpenAL ARM32 se recompila; las otras tres bibliotecas OpenAL se reutilizan de la entrega local cuyo APK se verificó contra su manifiesto SHA-256. No se afirma haber recompilado esas tres bibliotecas desde fuente durante esta revisión.

Durante la ampliación de la prueba Windows apareció un fallo de la propia prueba: simular el cambio en memoria activaba el nuevo guardado inmediato. Se corrigió la preparación de la prueba para distinguir cambio en memoria de cambio del usuario; la repetición final pasó en ambas arquitecturas, incluidas las nuevas regresiones.

Las advertencias del compilador sobre Java 8 y APIs Android obsoletas siguen visibles. Las pruebas automáticas no certifican NVDA, Narrador, TalkBack, tacto, mando, inteligibilidad, utilidad pedagógica ni servicios de pago reales. No se publican versiones ni se sustituyen las entregas históricas conservadas.

## Características sugeridas, en orden

1. **Inicio básico y calibración breve.** Una figura, repetir, referencia, explorar y continuar. Un asistente opcional para salida, volumen cómodo, izquierda/derecha, arriba/abajo y silencio. Criterio: poder completar la primera actividad sin navegar por el laboratorio de ajustes.
2. **Cuaderno recuperable entre sesiones.** Lista accesible por fecha, reabrir/exportar, guardado atómico con copia recuperable y avisos persistentes de error o límite. Un formato común de eventos con unidades explícitas, motor solicitado y efectivo, versión sonora, tarea y ajustes del estímulo. Importar conserva compatibilidad con los JSON actuales y no mezcla datos sin indicarlo.
3. **Evaluación comparable y modo docente.** Las mismas preguntas breves en Android/Windows, registro separado de aciertos, pistas usadas, esfuerzo y duración, y resultado ocultable durante identificación. Seleccionar tareas y figuras equivalentes antes de comparar perfiles; una impresión abierta no se califica como acierto.
4. **Diagnóstico de audio accesible.** Consultar motor efectivo, respaldo aplicado, estado de voz, recorrido activo/pausado y prueba de canales. Recuperarse de cambios de salida o interrupciones sin perder la actividad. Medir latencia y cortes con hardware antes de ofrecer calibraciones automáticas.
5. **Recuperación del trabajo docente.** Guardado de borrador de FAO y del historial matemático, aviso de cambios sin guardar, restauración tras cierre y navegación accesible entre notas. Mantener separadas las etapas del autor y el cálculo generado.
6. **Reanálisis local explícito y estable.** Mostrar qué modelo produjo cada resultado, mantener la captura fija, conservar la selección cuando sea posible y explicar de forma breve ausencia de detecciones/fallo del motor. Medir coste de memoria y tiempos Android antes de aumentar la frecuencia de cámara.
7. **Una comprobación de proyecto y CI.** Un punto de entrada que compruebe requisitos, núcleo, web, herramientas y, cuando estén disponibles, compilaciones/pruebas nativas. Separar pruebas sin dispositivos, pruebas con backend null y ensayos humanos. Registrar commit/hash de las entregas para no confundirlas con código posterior.

## Pendientes y riesgos que no resuelve esta corrección

- Windows escribe la sesión completa directamente en su archivo y limita el registro a 20.000 eventos. Android también reescribe la sesión desde la interfaz. Falta recuperación común ante interrupciones, control de crecimiento y comunicación persistente del límite. Requiere una modificación específica de persistencia y sus pruebas de fallos.
- El historial matemático es temporal y las notas necesitan guardado manual. La corrección de voz no añade recuperación de lecciones ni historial.
- Cambios de orientación Android, permisos/cámara, interrupciones de audio y retorno desde selectores necesitan ensayos en teléfono. Compilar no verifica estos recorridos.
- Los formularios principales concentran muchas responsabilidades. Conviene extraer primero persistencia y transporte de audio, con pruebas del comportamiento, sin reorganizar rutas por motivos estéticos.
- Hay abundancia de opciones antes de contar con evidencia de comprensión y fatiga. Más perfiles, 3D inferido, nuevas arquitecturas u OCR no son la prioridad de este ciclo.

La primera validación humana debe recorrer instalación → calibración → actividad → pausa/continuación → respuesta → exportación con cada lector y equipo, anotando versiones y bloqueos concretos. Después conviene medir identificación de unas pocas figuras conocidas y confusiones repetidas, con ajustes constantes.
