using System;
using System.Drawing;
using System.Drawing.Imaging;
using System.IO;
using System.Windows.Forms;

sealed partial class FormasForm {
 static readonly string[] ObsCategories={
  "Ángulos, polígonos y esquinas cóncavas",
  "Rectas y circunferencias (tangencia y corte)",
  "Grafos de vértices y aristas (redes y árboles)",
  "Proyecciones 2D de cuerpos 3D en aristas"
 };
 static readonly string[][] ObsItems={
  new string[]{
   "Ángulo agudo (35°) frente a obtuso (135°)",
   "Rectas secantes: cuatro ángulos opuestos por el vértice",
   "Pentágono regular (5) frente a hexágono regular (6)",
   "Pieza en L con esquina entrante (cóncava)"
  },
  new string[]{
   "Recta tangente a circunferencia (toca en un punto)",
   "Recta secante a circunferencia (corta en dos puntos)",
   "Circunferencias concéntricas (corona circular)",
   "Dos circunferencias secantes (intersección central)"
  },
  new string[]{
   "Grafo en estrella: nodo central y cuatro aristas",
   "Árbol jerárquico: raíz, dos ramas y cuatro hojas",
   "Dos ciclos triangulares unidos por un puente",
   "Grafo desconectado: ciclo cerrado e isla aparte"
  },
  new string[]{
   "Ejes isométricos X, Y, Z a 120 grados",
   "Cubo en alambre (dos caras y cuatro aristas de unión)",
   "Pirámide de base cuadrada con ápice superior",
   "Cilindro proyectado (dos óvalos y dos lados)"
  }
 };
 static readonly string[] ContrastDemoNames={
  "Círculo negro",
  "Cuadrado con hueco",
  "Silueta de casa",
  "Diana concéntrica (anillo doble)",
  "Arco o pórtico con hueco inferior",
  "Estrella de cinco puntas",
  "Rueda dentada de ocho dientes",
  "Tres islas (pequeña, mediana y grande)"
 };
 static readonly string[] GalleryFiles={
  "taza-mesa.jpg",
  "silla-aislada.jpg",
  "bicicleta-perfil.jpg",
  "estudio-escritorio.jpg",
  "pagina-informe.jpg",
  "periodico-columnas.jpg"
 };
 static readonly string[] GalleryNames={
  "Foto real (CC0): Taza sobre mesa moderna",
  "Foto real (CC0): Silla tallada sobre fondo claro",
  "Foto real (CC0): Bicicleta de perfil",
  "Foto real (CC0): Escritorio y silla en estudio",
  "Documento real (DP): Página de informe técnico",
  "Documento real (DP): Periódico antiguo en columnas"
 };
 static readonly string[] StudioTraceNames={
  "Cara esquemática con rasgos",
  "Ruta con cuatro giros",
  "Gesto cursivo sintético",
  "Recorrido en L: entrada, pasillo y puerta",
  "Constelación: Osa Mayor (7 estrellas)",
  "Perfil de escalera de tres peldaños",
  "Letra A mayúscula en tres trazos",
  "Onda amortiguada"
 };
 static readonly string[] HeightDemoNames={
  "Volcán con cráter central (sube al anillo y baja al centro)",
  "Rampa continua ascendente de izquierda a derecha",
  "Escalera de cuatro escalones de abajo hacia arriba",
  "Cresta horizontal superior y valle inferior"
 };

 readonly ComboBox obsCategoryBox=new ComboBox(),obsSceneBox=new ComboBox();
 readonly ComboBox contrastDemoBox=new ComboBox(),realGalleryBox=new ComboBox();
 readonly ComboBox studioTraceBox=new ComboBox(),studioHeightBox=new ComboBox();

 void BuildCatalogControls(FlowLayoutPanel p){
  Paragraph(p,"Laboratorio de observación por categorías: ángulos, tangencias, grafos de vértices/aristas y cuerpos 3D proyectados.");
  Select(p,"Categoría de observación",obsCategoryBox,ObsCategories,0,()=>{
   RefreshObsSceneItems();
   LoadCatalogScene();
  });
  Select(p,"Escena para observar",obsSceneBox,ObsItems[0],0,LoadCatalogScene);
  Button(p,"Escuchar y cargar escena de observación",()=>{
   LoadCatalogScene();
   Send("CONTOUR");
  });
 }

 void RefreshObsSceneItems(){
  int cat=Math.Max(0,Math.Min(ObsItems.Length-1,obsCategoryBox.SelectedIndex));
  bool prev=loading;
  loading=true;
  obsSceneBox.Items.Clear();
  obsSceneBox.Items.AddRange(ObsItems[cat]);
  obsSceneBox.SelectedIndex=0;
  loading=prev;
 }

 void LoadCatalogScene(){
  if(!ready)return;
  ResetGuidance();
  if(recordTrace!=null)recordTrace.Checked=false;
  if(layerSelection.Items.Count>0)layerSelection.SelectedIndex=0;
  heightDeclared.Checked=false;
  canvas.ClearBackground();
  Stop();
  imageScene=false;
  sourceId="";
  seed="";
  element=0;
  int cat=Math.Max(0,obsCategoryBox.SelectedIndex);
  int idx=Math.Max(0,obsSceneBox.SelectedIndex);
  Send("CATALOG_SCENE|"+cat+"|"+idx);
  Log("catalog_scene");
 }

 void BuildGalleryControls(FlowLayoutPanel p){
  Select(p,"Dibujos sintéticos de alto contraste (8 formas)",contrastDemoBox,ContrastDemoNames,0,()=>{Demo(contrastDemoBox.SelectedIndex);});
  Button(p,"Cargar dibujo de contraste seleccionado",()=>Demo(contrastDemoBox.SelectedIndex));
  Select(p,"Galería incluida de fotografías y documentos reales (CC0 / Dominio público, sin red)",realGalleryBox,GalleryNames,0,()=>{});
  Button(p,"Abrir foto o documento real incluido",()=>LoadBundledGallery(realGalleryBox.SelectedIndex));
 }

 void LoadBundledGallery(int index){
  if(!ready)return;
  int idx=Math.Max(0,Math.Min(GalleryFiles.Length-1,index));
  string path=Path.Combine(Path.Combine(home,"gallery"),GalleryFiles[idx]);
  if(!File.Exists(path)){
   Say("No se encontró el archivo de galería "+GalleryFiles[idx]+".");
   return;
  }
  try{
   ResetGuidance();
   recordTrace.Checked=false;
   layerSelection.SelectedIndex=0;
   heightDeclared.Checked=false;
   Stop();
   string temp=Path.Combine(storage,"import-"+Guid.NewGuid().ToString("N")+".png");
   using(Image original=Image.FromFile(path)){
    using(Bitmap small=new Bitmap(original.Width,original.Height)){
     using(Graphics g=Graphics.FromImage(small)){
      g.Clear(Color.White);
      g.DrawImage(original,0,0,small.Width,small.Height);
     }
     small.Save(temp,ImageFormat.Png);
     canvas.SetBackground(small);
    }
   }
   temporary.Add(temp);
   imageScene=true;
   sourceId=Guid.NewGuid().ToString("N");
   Send("IMAGE|"+B64(temp)+"|0|192|0");
   Log("gallery_load_"+idx);
   ResetVisionForImage();
   RunLocalVision();
  }catch(Exception e){
   Say("No se pudo cargar la imagen de galería: "+e.Message);
  }
 }

 void BuildStudioCatalogControls(FlowLayoutPanel p){
  Select(p,"Catálogo ampliado de trazos de ejemplo (8 recorridos)",studioTraceBox,StudioTraceNames,0,()=>{});
  Button(p,"Cargar trazo de ejemplo elegido",()=>DrawingDemo(studioTraceBox.SelectedIndex));
  Select(p,"Mapas de altura sintéticos incluidos (relieve sonoro)",studioHeightBox,HeightDemoNames,0,()=>{});
  Button(p,"Cargar mapa de alturas para explorar relieve",()=>LoadHeightDemo(studioHeightBox.SelectedIndex));
 }

 void LoadHeightDemo(int index){
  if(!ready)return;
  int idx=Math.Max(0,Math.Min(HeightDemoNames.Length-1,index));
  recordTrace.Checked=false;
  EndCapture();
  Stop();
  bool prev=loading;
  loading=true;
  layerSelection.SelectedIndex=0;
  heightDeclared.Checked=true;
  loading=prev;
  int w=240,h=180;
  using(Bitmap bmp=new Bitmap(w,h)){
   for(int y=0;y<h;y++){
    double ny=(y+0.5)/h;
    for(int x=0;x<w;x++){
     double nx=(x+0.5)/w,val;
     if(idx==0){
      double d=Math.Sqrt((nx-0.5)*(nx-0.5)+(ny-0.5)*(ny-0.5))/0.45;
      val=d>=1.0?0.05:(d>=0.38?0.15+0.85*(1.0-(d-0.38)/0.62):0.25+0.75*(d/0.38));
     }else if(idx==1){
      val=0.08+0.88*nx;
     }else if(idx==2){
      int st=Math.Min(3,(int)((1.0-ny)*4.0));
      val=0.15+st*0.26;
     }else{
      double ridge=Math.Exp(-Math.Pow((ny-0.28)/0.12,2));
      double valley=Math.Exp(-Math.Pow((ny-0.72)/0.12,2));
      val=0.45+0.50*ridge-0.38*valley;
     }
     int lum=Math.Max(0,Math.Min(255,(int)Math.Round(val*255.0)));
     bmp.SetPixel(x,y,Color.FromArgb(255,lum,lum,lum));
    }
   }
   canvas.SetBackground(bmp);
  }
  imageScene=true;
  sourceId="";
  Send("HEIGHT_DEMO|"+idx);
  Log("height_demo_"+idx);
 }
}
