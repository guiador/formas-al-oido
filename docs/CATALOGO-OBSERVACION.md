# Catálogo ampliado de observación y galería incluida (`ObservationCatalog`)

Batería organizada por modos y categorías para practicar la observación espacial por sonido y tacto sin conexión, combinando geometría con verdad exacta (*ground truth*) y seis fotografías/escaneos reales en dominio público o `CC0`.

## 1. Aprender (`ObservationCatalog`, 16 escenas geométricas nuevas + 29 de `Curriculum`)

Organizadas en cuatro categorías de cuatro escenas:
1. **Ángulos, polígonos y esquinas cóncavas:** agudo ($35^\circ$) frente a obtuso ($135^\circ$), rectas secantes con ángulos opuestos por el vértice, pentágono frente a hexágono y pieza en L con esquina entrante.
2. **Rectas y circunferencias:** tangente en un único punto, secante en dos puntos, circunferencias concéntricas (corona) y circunferencias secantes (intersección central).
3. **Grafos de vértices y aristas:** estrella (1 nodo central y 4 periféricos), árbol jerárquico de 3 niveles, dos ciclos triangulares unidos por puente y grafo desconectado en dos islas.
4. **Proyecciones 2D de cuerpos 3D en aristas:** ejes isométricos $X, Y, Z$ a $120^\circ$, cubo en alambre, pirámide de base cuadrada y cilindro proyectado.

## 2. Estudio Visual

- **Dibujos sintéticos de alto contraste (`ImageTrace.demo`, 8 formas):** círculo, cuadrado con hueco, casa, diana concéntrica, pórtico con arco, estrella de 5 puntas, rueda dentada de 8 dientes y tres islas de distinto tamaño.
- **Galería real sin conexión (`core/assets/gallery/`, 6 imágenes CC0 / Dominio público):**
  - Fotografías para objetos e IA (`SSD-MobileNet` COCO) y siluetas: `taza-mesa.jpg`, `silla-aislada.jpg`, `bicicleta-perfil.jpg`, `estudio-escritorio.jpg`.
  - Documentos reales escaneados/estructurados: `pagina-informe.jpg`, `periodico-columnas.jpg`.
  - Procedencia, licencias y hashes SHA256 en `core/assets/gallery/GALLERY-NOTICE.md` y `THIRD-PARTY-NOTICES.md`.
- **Primer vistazo (`VisualGist.DEMOS`, 12 planos comparativos):** incluye pares A/B (*limpio* frente a *defectuoso*) de carta formal y diapositiva, figura-fondo de cruz blanca central, triángulo inducido estilo Kanizsa, gráfico de barras con pico inclinado y planta de habitación con puerta y ventana.
- **Trazar y guía (`TraceDrawing.DEMO_TITLES`, 8 recorridos + 4 mapas de altura):** añade recorrido en L con puerta, constelación Osa Mayor, escalera de tres peldaños, letra A en tres trazos y onda amortiguada, más 4 mapas de alturas sintéticos (`volcán con cráter`, `rampa continua`, `escalera de cuatro escalones`, `cresta y valle`).

## 3. Matemáticas y Trigonometría

- **Plano cartesiano (`MathLesson.PLANES`, 13 dibujos):** suma valor absoluto $|x|-2$ (vértice en pico), cúbica $x^3/4$ (inflexión), hipérbola $1/x$ (dos ramas separadas), exponencial $2^x-2$ y sistema $2\times 2$ de dos rectas que se cortan en $(1, 2)$.
- **Lecciones anotadas (`.fao`, 6 archivos):** añade `binomios-y-valor-absoluto.fao` y `division-y-sistema-de-rectas.fao`.
- **Trigonometría (`RightTriangle.PRESETS`, 10 triángulos):** añade ternas `8-15-17` y `7-24-25` y ángulos extremos de `15°` y `75°`.
