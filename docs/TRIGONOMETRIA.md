# Taller de triángulos rectángulos y razones trigonométricas

Módulo interactivo disponible en Android (`TrigActivity`, accesible desde la pestaña **Trigonometría** y desde **Matemáticas**) y en Windows (pestaña **Trigonometría**). Permite construir, rotar y explorar por sonido y tacto un triángulo rectángulo para comprender la relación entre sus lados, el ángulo recto y las seis razones trigonométricas.

## Qué problema resuelve

En trigonometría básica, la dificultad no suele estar solo en calcular `sin(30)`, sino en distinguir espacialmente qué lado actúa como **cateto opuesto**, cuál como **cateto adyacente** y cuál es la **hipotenusa**, y ver que los dos catetos intercambian papeles al cambiar el ángulo agudo de referencia ($\alpha \leftrightarrow \beta$) o al rotar el dibujo.

## Construir el triángulo de una tarea

Puedes elegir entre seis plantillas notables (`3-4-5`, `30°-60°-90°`, `45°-45°-90°`, `37°-53°-90°`, `5-12-13`, `60°-30°-90°`) o introducir dos datos conocidos según cinco modos:

1. **Dos catetos ($a$ y $b$):** calcula la hipotenusa con $c = \sqrt{a^2 + b^2}$ y ambos ángulos agudos.
2. **Un cateto y la hipotenusa:** exige que el cateto sea menor que la hipotenusa y calcula el otro cateto.
3. **Ángulo $\alpha$ (en grados, de $1$ a $89$) e hipotenusa:** calcula opuesto y adyacente.
4. **Ángulo $\alpha$ y cateto opuesto:** calcula adyacente e hipotenusa.
5. **Ángulo $\alpha$ y cateto adyacente:** calcula opuesto e hipotenusa.

Los triángulos conservan siempre su proporción real dentro del lienzo de $600 \times 450$ unidades. Como la velocidad de barrido de `Sound` es proporcional a la longitud del segmento, **la hipotenusa suena siempre más larga que cualquiera de los catetos**.

## Explorar lados, ángulo recto y rotaciones

* **Lienzo táctil / teclado:** al deslizar un dedo (Android) o mover las flechas/ratón (Windows), cada borde suena en su posición espacial real y anuncia si es *cateto opuesto*, *cateto adyacente*, *hipotenusa*, *vértice del ángulo recto ($90^\circ$)*, *vértice de referencia* ($\alpha$ o $\beta$), *marca interior de $90^\circ$* o interior del triángulo.
* **Localizar ángulo recto ($90^\circ$):** reproduce un doble pulso distintivo (`880 Hz` y `1175 Hz`) en el vértice recto y recorre la marca interior de escuadra.
* **Cambiar ángulo de referencia ($\alpha \leftrightarrow \beta$):** intercambia al instante el cateto opuesto y el cateto adyacente manteniendo fija la hipotenusa.
* **Orientaciones (6 posiciones):** estándar, reflejado, girado $90^\circ$, girado $180^\circ$, apoyado sobre la hipotenusa (ángulo recto arriba) e hipotenusa arriba (ángulo recto abajo), para evitar asociar la hipotenusa con una única inclinación fija.
* **Comparar longitudes:** reproduce en secuencia cateto opuesto, cateto adyacente e hipotenusa para percibir la diferencia de duración.

## Razones trigonométricas, Pitágoras y práctica

* **Escuchar lados de la razón y explicación:** para cualquiera de las 6 razones (`Seno`, `Coseno`, `Tangente`, `Cosecante`, `Secante`, `Cotangente`), reproduce primero el lado numerador, hace una breve pausa, reproduce el lado denominador y lee la razón exacta y aproximada.
* **Teorema de Pitágoras:** explica $a^2 + b^2 = c^2$ con las medidas reales del triángulo actual.
* **Práctica guiada:** alterna preguntas sobre cuál lado es la hipotenusa, el cateto opuesto o el cateto adyacente para el ángulo de referencia activo.

## Límites

El taller cubre triángulos rectángulos planos con proporciones explorables (relación entre catetos hasta $50:1$) y ángulos agudos entre $1^\circ$ y $89^\circ$. No resuelve triángulos oblicuángulos ni captura diagramas desde fotografías mediante OCR. Su eficacia pedagógica requiere validación con estudiantes y docentes en equipos reales.
