# Escuchar guía

Revisión local del 23 de octubre de 2026 para Android y Windows.

Sí: el taller ya permitía que una persona dibujara y otra escuchara en directo. Ahora tiene un acceso explícito **Escuchar guía**, que agrupa los nuevos tramos para repetir sólo esa ruta, sin sustituir los trazos anteriores.

## Probarlo

1. Usa el mismo dispositivo para las dos personas. Abre **Taller** en Android o **Trazar y leer** en Windows. Puedes importar una imagen de fondo o empezar con el lienzo vacío.
2. Escucha las referencias de dirección o de centro/esquinas. Ajusta un volumen cómodo y el motor de Sonido: izquierda/derecha se expresan mediante posición espacial o el código mono elegido; arriba/abajo mediante tono. Los auriculares permiten probar HRTF.
3. Pulsa **Escuchar guía: iniciar ruta en directo**. El acompañante mantiene pulsado el botón izquierdo del ratón o desliza un dedo en el lienzo. El oyente escucha la posición mientras cambia. También pueden usarse las flechas del lienzo con teclado.
4. Levanta el puntero para terminar un tramo y hacer silencio. Otro contacto inicia otro tramo: la aplicación no dibuja ni reproduce una conexión entre esos extremos.
5. Pulsa **Terminar guía en directo**. Usa **Repetir última guía** o **Repetir guía más despacio**. Ambas repiten sólo los tramos de esa guía, aunque el proyecto contenga trabajo anterior.
6. Para explorar por tu cuenta, desactiva **Dibujar** y elige la capa de trazos. Puedes seleccionar cada trazo en la lista o recorrerlo con los controles existentes. El acompañante y el oyente se turnan para controlar el lienzo; no hay dos cursores independientes simultáneos.
7. **Guardar proyecto de trazos** conserva la ruta como `.formas.json`, con sus tiempos y etiquetas, compatible entre Android y Windows. La fotografía de fondo se comparte/importa por separado cuando corresponda.

Puedes escribir una etiqueta antes de señalar. Si la dejas vacía, los nuevos tramos de guía reciben «Guía acompañada». Iniciar otra guía conserva los trazos anteriores y cambia qué grupo repiten los botones de última guía. Tras abrir otro proyecto o reiniciar la app, usa la lista de trazos o Reproducir todos: la selección temporal de última guía no forma parte del formato de intercambio.

## Con lector de pantalla

Los botones y listas son controles nativos. La aplicación mantiene TalkBack y la salida por teclado. En Android, Escuchar guía acepta también los eventos hover que entrega la exploración táctil de TalkBack; fuera de ese modo sigue separando exploración y dibujo. Se sigue un único contacto y no se cambia automáticamente a otro dedo al levantar el primero.

Ese comportamiento está implementado y compilado, pero necesita comprobarse en un teléfono y con participantes. La prueba Windows crea el formulario real con salida silenciosa: verifica estados, guardado y selección de tramos, no que una persona pueda seguir la ruta de oído.

## Qué se conserva y qué significa la repetición

- Se añaden trazos; no se borra el dibujo anterior al comenzar la guía.
- Hay una copia local automática del proyecto al terminar un trazo y aproximadamente cada dos segundos durante la captura activa. El guardado usa un archivo temporal y un respaldo. Guardar proyecto sigue siendo la forma de llevarse una copia explícita.
- La repetición conserva el orden y las duraciones relativas registradas, con pausas individuales limitadas a dos segundos y señales opcionales de inicio/giro/final. La opción lenta alarga el movimiento sin cambiar las coordenadas.
- Cada reproducción está limitada a tres minutos. Un proyecto admite 128 trazos y 20.000 puntos. Guarda y prepara otro proyecto si se alcanza ese límite.
- Es una ruta sobre el lienzo o la imagen del mismo equipo. No transmite el puntero entre dispositivos ni proporciona indicaciones para desplazarse físicamente por un lugar.

El proyecto puede contener escritura, ubicaciones o anotaciones personales aunque no contenga la foto. La exportación de resultados se mantiene separada de la geometría.

## Conservación de sesiones y matemáticas

**Sesión → Ver sesiones guardadas** permite consultar y exportar una sesión anterior sin mezclarla con la actual. Iniciar otra sesión conserva la anterior. Un aviso separado del estado temporal informa de fallos de guardado y del límite de 20.000 registros; ese límite detiene el registro de resultados, no la exploración.

Matemáticas conserva un borrador local de la lección actual, las notas en edición, el punto y fragmento, el texto aún no preparado y un historial de hasta veinte expresiones. Recuperar una entrada incompleta no la evalúa ni sustituye el ejercicio preparado. Las anotaciones de todas las lecciones anteriores no forman una biblioteca automática: guarda cada FAO que quieras conservar y compartir.

La recuperación prueba primero el archivo principal, después un temporal completo y finalmente el respaldo, validando tamaño y contenido. Si todas las copias son inválidas, se intenta archivarlas en una carpeta privada `recovery` antes de iniciar contenido nuevo. Un cierre forzado puede perder cambios posteriores al último guardado completado; no se atribuye protección absoluta frente a fallos del dispositivo o del disco.
