package org.formasaloido;

import java.util.*;

/** Categorized library of spatial observation scenes, graphs, 3D wireframes, heightmaps and real gallery metadata. */
public final class ObservationCatalog {
 public static final String[] CATEGORIES={
  "Ángulos, polígonos y esquinas cóncavas",
  "Rectas y circunferencias (tangencia y corte)",
  "Grafos de vértices y aristas (redes y árboles)",
  "Proyecciones 2D de cuerpos 3D en aristas",
  "Mapas de altura sintéticos (relieve sonoro)"
 };

 private static final String[][] SCENE_TITLES={
  {
   "Ángulo agudo (35°) frente a obtuso (135°)",
   "Rectas secantes: cuatro ángulos opuestos por el vértice",
   "Pentágono regular (5) frente a hexágono regular (6)",
   "Pieza en L con esquina entrante (cóncava)"
  },
  {
   "Recta tangente a circunferencia (toca en un punto)",
   "Recta secante a circunferencia (corta en dos puntos)",
   "Circunferencias concéntricas (corona circular)",
   "Dos circunferencias secantes (intersección central)"
  },
  {
   "Grafo en estrella: nodo central y cuatro aristas",
   "Árbol jerárquico: raíz, dos ramas y cuatro hojas",
   "Dos ciclos triangulares unidos por un puente",
   "Grafo desconectado: ciclo cerrado e isla aparte"
  },
  {
   "Ejes isométricos X, Y, Z a 120 grados",
   "Cubo en alambre (dos caras y cuatro aristas de unión)",
   "Pirámide de base cuadrada con ápice superior",
   "Cilindro proyectado (dos óvalos y dos lados)"
  },
  {
   "Volcán con cráter central (sube al anillo y baja al centro)",
   "Rampa continua ascendente de izquierda a derecha",
   "Escalera de cuatro escalones de abajo hacia arriba",
   "Cresta horizontal superior y valle inferior"
  }
 };

 private static final String[][] SCENE_DESCRIPTIONS={
  {
   "A la izquierda hay un ángulo cerrado de 35 grados; a la derecha uno abierto de 135 grados. Compara cuánto cambian de dirección los dos brazos al pasar por cada vértice.",
   "Dos rectas se cruzan en el centro formando cuatro ángulos: dos agudos opuestos horizontalmente y dos obtusos arriba y abajo.",
   "A la izquierda un pentágono de cinco lados iguales; a la derecha un hexágono de seis lados con giros más suaves.",
   "Polígono cerrado en forma de L con seis esquinas: cinco son salientes (convexas) y una esquina interior es entrante (cóncava)."
  },
  {
   "Una circunferencia central y una recta horizontal superior que la roza exactamente en un único punto de tangencia (300, 105).",
   "Una circunferencia central atravesada por una recta oblicua que entra por la izquierda y sale por la derecha cortándola en dos puntos.",
   "Dos circunferencias con el mismo centro (300, 225): una exterior grande y una interior más pequeña que delimitan un anillo.",
   "Dos circunferencias de igual radio desplazadas horizontalmente que se cortan en dos puntos y comparten una región central en forma de lente."
  },
  {
   "Grafo en estrella: un vértice central en (300, 225) del que salen cuatro aristas hacia las cuatro esquinas.",
   "Árbol jerárquico de tres niveles: raíz arriba en el centro, dos nodos hijos a media altura y cuatro hojas abajo.",
   "Dos triángulos cerrados (izquierda y derecha) conectados únicamente por una arista puente horizontal en el centro.",
   "Grafo en dos componentes sin conexión entre sí: un triángulo cerrado a la izquierda y un segmento vertical aislado a la derecha."
  },
  {
   "Tres semirrectas que parten del origen central (300, 225): eje vertical hacia arriba y dos ejes inclinados abajo a izquierda y derecha.",
   "Proyección 2D de un cubo: cuadrado frontal, cuadrado trasero desplazado arriba a la derecha y cuatro aristas diagonales que conectan cada vértice.",
   "Proyección de una pirámide: base en forma de paralelogramo abajo y cuatro aristas que suben hasta encontrarse en el ápice superior.",
   "Proyección de un cilindro: elipse superior, elipse inferior y dos segmentos verticales laterales que las unen."
  },
  {
   "Mapa de alturas: la intensidad sube desde los bordes hacia un anillo circular alto y desciende dentro del cráter central.",
   "Mapa de alturas: rampa plana que sube suavemente de menor altura a la izquierda a máxima altura a la derecha.",
   "Mapa de alturas: cuatro peldaños horizontales bien diferenciados que suben escalonadamente desde abajo hacia arriba.",
   "Mapa de alturas: una cresta brillante horizontal en la mitad superior y un valle oscuro en la mitad inferior."
  }
 };

 public static final String[] IMAGE_TRACE_DEMOS={
  "Círculo negro",
  "Cuadrado con hueco",
  "Silueta de casa",
  "Diana concéntrica (anillo doble)",
  "Arco o pórtico con hueco inferior",
  "Estrella de cinco puntas",
  "Rueda dentada de ocho dientes",
  "Tres islas (pequeña, mediana y grande)"
 };

 public static final String[] GALLERY_FILES={
  "taza-mesa.jpg",
  "silla-aislada.jpg",
  "bicicleta-perfil.jpg",
  "estudio-escritorio.jpg",
  "pagina-informe.jpg",
  "periodico-columnas.jpg"
 };

 public static final String[] GALLERY_TITLES={
  "Foto real (CC0): Taza sobre mesa moderna",
  "Foto real (CC0): Silla tallada sobre fondo claro",
  "Foto real (CC0): Bicicleta de perfil",
  "Foto real (CC0): Escritorio y silla en estudio",
  "Documento real (DP): Página de informe técnico",
  "Documento real (DP): Periódico antiguo en columnas"
 };

 public static final String[] GALLERY_DESCRIPTIONS={
  "Fotografía real CC0 de una taza de café sobre una mesa; útil para probar Objetos e IA (taza/mesa) y contraste.",
  "Fotografía CC0 de museo con una silla aislada sobre fondo neutro; útil para silueta, simetría y detección de objetos.",
  "Fotografía CC0 de una bicicleta vista de lado; útil para probar detección de bicicleta y formas circulares de las ruedas.",
  "Fotografía CC0 de una sala de estudio con escritorio, silla y estanterías; escena interior compleja con múltiples regiones.",
  "Página real de dominio público con bloques de texto y márgenes limpios; ideal para Primer vistazo.",
  "Escaneo real de dominio público de un periódico en columnas con textura de papel; ideal para probar canales verticales y ruido real."
 };

 public static final class Scene implements SpatialScene {
  public final int category;
  public final int index;
  private final String title;
  private final String description;
  private final Geometry geometry;

  Scene(int category,int index,String title,String description,Geometry geometry){
   this.category=category;
   this.index=index;
   this.title=title;
   this.description=description;
   this.geometry=geometry;
  }

  @Override public String sceneId(){return "catalog:"+category+":"+index;}
  @Override public String title(){return title;}
  @Override public Geometry geometry(){return geometry;}
  @Override public String overview(){return title+". "+description;}

  @Override public String describeAt(Geometry.Point p,double tolerance){
   if(!Double.isFinite(p.x)||!Double.isFinite(p.y))throw new IllegalArgumentException("Posición no válida.");
   if(p.x<0||p.x>600||p.y<0||p.y>450)return "Fuera del lienzo.";
   if(p.x<12||p.x>588||p.y<12||p.y>438)return "Marco del lienzo.";
   return Orientation.at(geometry,p);
  }

  @Override public List<SpatialScene.Overlay> overlays(){
   List<SpatialScene.Overlay> list=new ArrayList<>();
   for(int i=0;i<geometry.shapes.size();i++){
    Geometry.Shape sh=geometry.shapes.get(i);
    String kind=sh.points.size()==1?"point":sh.closed?"polygon":"segment";
    list.add(new SpatialScene.Overlay(kind,"Componente "+(i+1),sh.hole?"negative":"primary",sh.closed,sh.hole,sh.points));
   }
   return Collections.unmodifiableList(list);
  }
 }

 private ObservationCatalog(){}

 public static String[] itemsForCategory(int category){
  int c=Math.floorMod(category,CATEGORIES.length);
  return SCENE_TITLES[c].clone();
 }

 public static String description(int category,int index){
  int c=Math.floorMod(category,CATEGORIES.length);
  int idx=Math.floorMod(index,SCENE_TITLES[c].length);
  return SCENE_TITLES[c][idx]+". "+SCENE_DESCRIPTIONS[c][idx];
 }

 public static Scene scene(int category,int index){
  int c=Math.floorMod(category,4);
  int idx=Math.floorMod(index,SCENE_TITLES[c].length);
  List<Geometry.Shape> s=new ArrayList<>();
  if(c==0){
   if(idx==0){
    s.add(poly(false,false,230,170,90,225,230,260));
    s.add(poly(false,false,350,150,430,225,530,225));
   }else if(idx==1){
    s.add(poly(false,false,90,110,510,340));
    s.add(poly(false,false,90,340,510,110));
    s.add(pointShape(300,225));
   }else if(idx==2){
    s.add(regularPolygon(175,225,95,5,-Math.PI/2));
    s.add(regularPolygon(425,225,95,6,-Math.PI/2));
   }else{
    s.add(poly(true,false,120,80,280,80,280,230,460,230,460,370,120,370));
   }
  }else if(c==1){
   if(idx==0){
    s.add(circle(300,235,130));
    s.add(poly(false,false,70,105,530,105));
    s.add(pointShape(300,105));
   }else if(idx==1){
    s.add(circle(300,225,130));
    s.add(poly(false,false,70,310,530,140));
   }else if(idx==2){
    s.add(circle(300,225,150));
    s.add(circle(300,225,75));
   }else{
    s.add(circle(235,225,120));
    s.add(circle(365,225,120));
   }
  }else if(c==2){
   if(idx==0){
    double[][] leaves={{130,95},{470,95},{470,355},{130,355}};
    s.add(pointShape(300,225));
    for(double[] lf:leaves){
     s.add(poly(false,false,300,225,lf[0],lf[1]));
     s.add(pointShape(lf[0],lf[1]));
    }
   }else if(idx==1){
    s.add(pointShape(300,65));
    s.add(poly(false,false,300,65,180,195));
    s.add(poly(false,false,300,65,420,195));
    s.add(pointShape(180,195));s.add(pointShape(420,195));
    s.add(poly(false,false,180,195,105,345));
    s.add(poly(false,false,180,195,245,345));
    s.add(poly(false,false,420,195,355,345));
    s.add(poly(false,false,420,195,495,345));
   }else if(idx==2){
    s.add(poly(true,false,80,130,220,225,80,320));
    s.add(poly(false,false,220,225,380,225));
    s.add(poly(true,false,380,225,520,130,520,320));
   }else{
    s.add(poly(true,false,90,120,260,225,90,330));
    s.add(poly(false,false,460,100,460,350));
   }
  }else{
   if(idx==0){
    s.add(poly(false,false,300,225,300,65));
    s.add(poly(false,false,300,225,145,335));
    s.add(poly(false,false,300,225,455,335));
   }else if(idx==1){
    s.add(poly(true,false,140,160,340,160,340,360,140,360));
    s.add(poly(true,false,240,80,440,80,440,280,240,280));
    s.add(poly(false,false,140,160,240,80));
    s.add(poly(false,false,340,160,440,80));
    s.add(poly(false,false,340,360,440,280));
    s.add(poly(false,false,140,360,240,280));
   }else if(idx==2){
    s.add(poly(true,false,140,340,380,340,460,250,220,250));
    s.add(poly(false,false,140,340,300,80));
    s.add(poly(false,false,380,340,300,80));
    s.add(poly(false,false,460,250,300,80));
    s.add(poly(false,false,220,250,300,80));
   }else{
    s.add(ellipse(300,115,130,42));
    s.add(ellipse(300,335,130,42));
    s.add(poly(false,false,170,115,170,335));
    s.add(poly(false,false,430,115,430,335));
   }
  }
  return new Scene(c,idx,SCENE_TITLES[c][idx],SCENE_DESCRIPTIONS[c][idx],new Geometry(c*31L+idx,s));
 }

 public static int[] heightMapPixels(int index,int w,int h){
  if(w<=0||h<=0)throw new IllegalArgumentException("Dimensiones no válidas.");
  int idx=Math.floorMod(index,SCENE_TITLES[4].length);
  int[] px=new int[w*h];
  for(int y=0;y<h;y++){
   double ny=(y+0.5)/h;
   for(int x=0;x<w;x++){
    double nx=(x+0.5)/w;
    double val;
    if(idx==0){
     double d=Math.hypot(nx-0.5,ny-0.5)/0.45;
     if(d>=1.0)val=0.05;
     else if(d>=0.38)val=0.15+0.85*(1.0-(d-0.38)/0.62);
     else val=0.25+0.75*(d/0.38);
    }else if(idx==1){
     val=0.08+0.88*nx;
    }else if(idx==2){
     int step=Math.min(3,(int)((1.0-ny)*4.0));
     val=0.15+step*0.26;
    }else{
     double ridge=Math.exp(-Math.pow((ny-0.28)/0.12,2));
     double valley=Math.exp(-Math.pow((ny-0.72)/0.12,2));
     val=0.45+0.50*ridge-0.38*valley;
    }
    int lum=Math.max(0,Math.min(255,(int)Math.round(val*255.0)));
    px[y*w+x]=0xFF000000|(lum<<16)|(lum<<8)|lum;
   }
  }
  return px;
 }

 private static Geometry.Shape pointShape(double x,double y){
  return new Geometry.Shape(Collections.singletonList(new Geometry.Point(x,y)),false,false);
 }

 private static Geometry.Shape poly(boolean closed,boolean curve,double... xy){
  return new Geometry.Shape(Curriculum.points(xy),closed,curve);
 }

 private static Geometry.Shape regularPolygon(double cx,double cy,double r,int sides,double phase){
  List<Geometry.Point> pts=new ArrayList<>(sides);
  for(int i=0;i<sides;i++){
   double a=phase+i*Math.PI*2.0/sides;
   pts.add(new Geometry.Point(cx+r*Math.cos(a),cy+r*Math.sin(a)));
  }
  return new Geometry.Shape(pts,true,false);
 }

 private static Geometry.Shape circle(double cx,double cy,double r){
  return ellipse(cx,cy,r,r);
 }

 private static Geometry.Shape ellipse(double cx,double cy,double rx,double ry){
  List<Geometry.Point> pts=new ArrayList<>(64);
  for(int i=0;i<64;i++){
   double a=i*Math.PI*2.0/64.0;
   pts.add(new Geometry.Point(cx+rx*Math.cos(a),cy+ry*Math.sin(a)));
  }
  return new Geometry.Shape(pts,true,true);
 }
}
