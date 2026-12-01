# Primer vistazo visual (`VisualGist`)

Análisis geométrico inmediato ("entrecerrar los ojos") para explorar cualquier plano, documento maquetado, tabla o diagrama esquemático sin lectura automática de texto (sin OCR ni IA generativa).

## Qué percibe de un vistazo

1. **Agrupación por escala visual (`SQUINT_LEVELS`):**
   - `Fino`: conserva trazos, espacios cortos y huecos pequeños.
   - `Bloques`: aplica cierre morfológico horizontal y vertical para fundir líneas de texto en bloques de párrafo, nodos o cajas.
   - `Macro`: agrupa columnas y grandes masas del plano.
2. **Masas positivas y espacios negativos:**
   - Extrae las masas agrupadas (`positiveShapes`) y las clasifica geométricamente (`circunferencia`, `óvalo`, `rectángulo o bloque alineado`, `triángulo`, polígono o `forma irregular o deforme`).
   - Extrae los huecos encerrados y espacios interiores entre masas (`negativeShapes`), así como canales blancos verticales y horizontales que separan columnas o bandas.
3. **Simetría, ortogonalidad y anomalías:**
   - Calcula simetría horizontal y vertical (`0..100 %`), centro de masa visual, distribución por cuadrantes, ortogonalidad de bordes y alineación respecto a ejes dominantes de columna.
   - Señala contornos deformes o inclinados, bloques desalineados, desbalance lateral/vertical y márgenes desiguales.
4. **Capas y programas sonoros:**
   - Tres capas intercambiables para tacto y flechas: `Masas agrupadas`, `Espacios negativos` y `Anomalías y desalineaciones`.
   - `programQuickGlance`: centro de masa, cuatro cuadrantes en sentido horario con altura/duración proporcional al peso, contorno principal, hueco negativo y aviso grave de anomalía si existe.
   - `programSymmetry`: comparación sonora izquierda-derecha y arriba-abajo alrededor del centro.

## Planos sintéticos de prueba (`VisualGist.DEMOS`)

0. Documento de dos columnas con imagen circular y pie.
1. Diagrama de flujo con nodo central desalineado e inclinado.
2. Tabla de 3 columnas con celda desplazada y borde irregular.
3. Composición simétrica con hueco circular central.

## Límites declarados

- No lee letras ni cifras (no ejecuta OCR).
- Agrupa por contraste luminoso binarizado con umbral de Otsu y polaridad automática por borde; imágenes con contraste muy bajo o iluminación muy desigual requieren primero ajustar iluminación o recorte en la pestaña Imagen.

## Archivos principales

- Núcleo: `core/src/org/formasaloido/VisualGist.java` y `core/tests/GistChecks.java`
- Android: `android/src/org/formasaloido/GistActivity.java` (pestaña `Vistazo` y acceso desde `Imagen`)
- Windows: `windows/src/WindowsGist.cs`, comandos `GIST_*` en `windows/src/DesktopEngine.java` y comprobaciones en `windows/tests/engine-checks.cjs`
