# Continuación de la revisión de flujo

23 de octubre de 2026. Esta revisión continúa [el análisis anterior](REVISION-FLUJO-2026-10-23.md) y atiende la petición de corregir problemas pendientes e incorporar la guía de una ruta señalada por otra persona.

## Cambios

| Área | Implementación |
| --- | --- |
| Escuchar guía | Acceso directo en Taller Android y Trazar y leer Windows; captura con sonido en directo, varios tramos separados al levantar, terminar, repetir sólo la guía y repetir más despacio. Se conserva el trabajo anterior. En Windows el motor fija el intervalo de trazos para que las respuestas de interfaz retrasadas no seleccionen otra ruta. |
| Guardado | Utilidades Java y C# con temporal completo, sincronización del archivo, reemplazo y respaldo. Un trabajador por interfaz procesa snapshots inmutables y agrupa los pendientes por destino. Las escrituras de eventos ya no se hacen directamente en el hilo de interacción. La serialización del estado todavía se realiza en la interfaz. |
| Recuperación | Tamaños acotados y validación antes de usar principal/temporal/respaldo. Se admite también el nombre de temporal de Android anterior a esta revisión. Las copias inválidas se intentan archivar por separado antes de comenzar contenido nuevo. |
| Sesiones | Historial de consulta/exportación en ambas plataformas. Android archiva la sesión actual por identificador y conserva el punto de entrada anterior; Windows permite comenzar otra sesión sin reiniciar su reloj de interacción. No se fusionan los archivos consultados. |
| Límites y fallos | Aviso persistente separado del estado momentáneo. Windows y Android hacen explícito el límite de 20.000 eventos; no afirman haber registrado lo que se omite después. El límite de puntos/trazos no se elimina. |
| Matemáticas | Borrador local con validación compartida: FAO actual, notas en edición, cursor, texto pendiente, modalidad de escucha e historial de veinte expresiones. Recuperar texto inválido pendiente no lo evalúa. Los formatos portátiles FAO, plano y trazos mantienen sus esquemas. |
| Captura prolongada | Snapshots periódicos del proyecto durante la captura, sin terminar el trazo. Android finaliza el contacto al pausar y permite hover de TalkBack específicamente para la guía activa. No se adopta un segundo dedo como si fuera la continuación del primero. |

## Verificación

- Núcleo completo: mantiene las suites anteriores y añade 14 comprobaciones de almacenamiento, 16 de guía y pruebas de borrador. Cubren temporal truncado, principal corrupto, esquema inválido, respaldo, conservación separada de copias, escrituras agrupadas, fallos, drenaje, separación de tramos, exclusión del trabajo anterior, límites y texto matemático pendiente.
- Windows: pruebas independientes de almacenamiento en .NET, protocolo x86/x64 y formulario real en modo silencioso. La regresión crea una guía sobre trazos previos, conserva ambos tramos al cerrar, recupera notas y una expresión incompleta desde un respaldo, comprueba el aviso del límite y preserva la sesión anterior al iniciar otra.
- El protocolo comprueba que un snapshot no termina la captura, que la guía excluye trabajo añadido después y que el borrador se valida en Java antes de restaurarlo en Windows.
- Android: construcción universal, firma y alineación. No hay ejecución física del nuevo modo en esta revisión.
- Herramientas y web: comprobaciones existentes. El banco Genny sigue coincidiendo exactamente con las 2.228 entradas del fork usando su entorno original.

Al ampliar las regresiones Windows fue necesario actualizar el número esperado de trazos de seis a ocho y el número de sesiones nuevas de una a dos: la prueba ahora añade dos tramos de guía e inicia expresamente otra sesión. El fallo intermedio quedó identificado como una expectativa antigua de la prueba, no como pérdida de trazos. Las comprobaciones finales deben corresponder a la compilación posterior a estos cambios.

Un intento de construir Android y Windows a la vez falló al copiar `core/assets/openal/openal-source.zip`, compartido por ambas preparaciones. Las compilaciones completas se verifican en secuencia; los scripts actuales no aíslan sus cachés y assets entre procesos concurrentes. Ese intento fallido no se cuenta como una construcción aprobada.

La repetición final pasó en Windows x86/x64 (almacenamiento, protocolo y formulario silencioso) y Android (APK universal, firma v2/v3 y alineación). Se comparó el certificado Android con el APK conservado: misma identidad. SHA-256 del APK de esta continuación: `f00c1e3a04981faf2cefea05ea7c94916669bc4c6bf7c80811fa2699d7bbe101`. El núcleo completo, herramientas, web y comprobación de Genny también pasaron. Las advertencias sobre Java 8 y APIs Android obsoletas siguen presentes.

También pasaron `windows/package.ps1` y `tools/Verify-Packages.ps1`: ZIP Windows x86/x64, APK de cuatro ABI, banco Genny, ambos modelos y sus hashes, fuentes/avisos de audio, licencias, rutas portables, `resources.arsc` sin compresión, alineación y manifiesto SHA-256. Los paquetes locales están en `Formas al oído` dentro del proyecto. Se comprobó durante la limpieza posterior que `Codex/Entregas/Formas al oído` es un enlace a esa misma carpeta; la descripción anterior de un índice histórico separado era incorrecta.

## Alcance y trabajo que sigue pendiente

El nuevo modo ya permite la guía auditiva local solicitada. [Su manual](ESCUCHAR-GUIA.md) explica qué hacer, qué se guarda y cómo repetir o explorar después. No se ha implementado transmisión entre dos dispositivos ni seguimiento con dos cursores independientes.

La experiencia con lectores, la comprensión de la ruta, las interrupciones de audio, cámara y tacto requieren pruebas reales. No se elimina esa necesidad con simulaciones. El guardado tiene un intervalo y una espera de cierre acotados; un cierre forzado puede perder cambios posteriores al último snapshot completado.

Siguen pendientes una progresión pedagógica evaluada, cuestionarios equivalentes en Windows/Android, el esquema común de resultados entre plataformas y una biblioteca completa de lecciones anotadas. El borrador recupera la lección actual y las expresiones del historial; los FAO anteriores que deban conservar todas sus notas siguen guardándose explícitamente.

Las herramientas, datos privados, archivos de prueba y binarios quedan fuera de Git. No se publica una versión. Los avisos y licencias de terceros se conservan. La limpieza posterior solicitada envió los builds y residuos a la Papelera, conservó los paquetes finales verificados y archivó la evidencia en `Codex/Entregas/Administracion/Limpieza-Formas-al-oido-2026-10-23/`.
