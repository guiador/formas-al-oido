using System;
using System.Collections;
using System.Collections.Generic;
using System.Drawing;
using System.Drawing.Drawing2D;
using System.Globalization;
using System.Text;
using System.Windows.Forms;

sealed partial class SoundCanvas {
 public bool GistPlane,HasGist;
 public readonly List<PointF[]> GistPositive=new List<PointF[]>();
 public readonly List<PointF[]> GistNegative=new List<PointF[]>();
 public readonly List<PointF[]> GistAnomalies=new List<PointF[]>();
 public readonly List<float> GistVChannels=new List<float>();
 public readonly List<float> GistHChannels=new List<float>();
 public PointF GistCenterMass=new PointF(300,225);

 void PaintGistPlane(Graphics g,RectangleF v){
  if(!GistPlane||!HasGist||HideDrawing)return;
  Converter<PointF,PointF> map=p=>new PointF(v.X+p.X*v.Width/600f,v.Y+p.Y*v.Height/450f);
  using(var chPen=new Pen(Color.FromArgb(110,86,207,225),1.5f)){
   chPen.DashStyle=DashStyle.Dash;
   foreach(float vx in GistVChannels){
    float px=v.X+vx*v.Width/600f;
    g.DrawLine(chPen,px,v.Y,px,v.Y+v.Height);
   }
   foreach(float hy in GistHChannels){
    float py=v.Y+hy*v.Height/450f;
    g.DrawLine(chPen,v.X,py,v.X+v.Width,py);
   }
  }
  using(var posPen=new Pen(Color.FromArgb(86,207,225),3f)){
   foreach(PointF[] poly in GistPositive){
    if(poly.Length<2)continue;
    PointF[] pts=Array.ConvertAll(poly,map);
    g.DrawPolygon(posPen,pts);
   }
  }
  using(var negPen=new Pen(Color.FromArgb(255,183,77),2.5f)){
   negPen.DashStyle=DashStyle.Dash;
   foreach(PointF[] poly in GistNegative){
    if(poly.Length<2)continue;
    PointF[] pts=Array.ConvertAll(poly,map);
    g.DrawPolygon(negPen,pts);
   }
  }
  using(var anomPen=new Pen(Color.FromArgb(255,92,122),4f)){
   foreach(PointF[] poly in GistAnomalies){
    if(poly.Length<2)continue;
    PointF[] pts=Array.ConvertAll(poly,map);
    g.DrawPolygon(anomPen,pts);
   }
  }
  PointF cm=map(GistCenterMass);
  using(var cmPen=new Pen(Color.White,2.5f)){
   g.DrawEllipse(cmPen,cm.X-7,cm.Y-7,14,14);
  }
 }
}

sealed partial class FormasForm {
 readonly SoundCanvas gistCanvas=new SoundCanvas{GistPlane=true};
 TabPage gistTab;
 readonly ComboBox gistDemo=new ComboBox(),gistSquint=new ComboBox(),gistLayer=new ComboBox();
 readonly Label gistSummaryLabel=new Label{AutoSize=true,MaximumSize=new Size(900,0),Margin=new Padding(3,5,3,9)};
 readonly TextBox gistReadout=new TextBox();
 readonly CheckBox gistAnnounce=new CheckBox();
 Dictionary<string,object> gistData;
 long gistLastTouch=0;
 string gistLastFeature="",gistSyncedSource="";
 bool gistSpeakUpdate=false;

 void BuildGist(FlowLayoutPanel p){
  gistTab=(TabPage)p.Parent;
  Paragraph(p,"Primer vistazo visual sin lectura de texto (sin OCR): entrecierra el contraste en tres escalas para percibir bloques agrupados, espacios negativos, canales blancos, simetría y anomalías.");
  p.Controls.Add(gistSummaryLabel);
  Button(p,"Escuchar primer vistazo (resumen y barrido sonoro)",()=>{
   if(!ready)return;
   Stop();
   Send("GIST_PLAY|quick");
  });
  Button(p,"Escuchar simetría horizontal y vertical",()=>{
   if(!ready)return;
   Stop();
   Send("GIST_PLAY|symmetry");
  });
  Button(p,"Reproducir elementos de la capa activa",()=>{
   if(!ready)return;
   Stop();
   Send("GIST_PLAY|layer");
  });
  Button(p,"Explorar lienzo de primer vistazo",()=>{
   gistCanvas.Focus();
   Say("Lienzo de primer vistazo. Flechas: recorrer masas, huecos y anomalías. Tab: salir.");
  });
  Select(p,"Plano de ejemplo",gistDemo,new string[]{
   "Documento de dos columnas con imagen y pie",
   "Diagrama de flujo con nodo desalineado",
   "Tabla de 3 columnas con celda desplazada",
   "Composición simétrica con hueco central",
   "Par A (limpio): Carta formal bien alineada",
   "Par B (defecto): Carta con párrafo corrido y margen roto",
   "Par A (limpio): Diapositiva equilibrada (lista y gráfico)",
   "Par B (defecto): Diapositiva saturada y desalineada",
   "Figura-fondo: Cruz blanca central entre cuatro bloques",
   "Figura-fondo (Kanizsa): Triángulo inducido por recortes",
   "Gráfico de 5 barras con pico anómalo inclinado",
   "Planta de habitación con hueco de puerta y ventana"
  },0,()=>{
   if(ready){
    gistSyncedSource=sourceId;
    gistSpeakUpdate=true;
    Send("GIST_DEMO|"+gistDemo.SelectedIndex+"|"+gistSquint.SelectedIndex);
   }
  });
  Button(p,"Analizar imagen abierta en Estudio Visual",()=>{
   if(!ready)return;
   Stop();
   gistSyncedSource=sourceId;
   gistSpeakUpdate=true;
   Send("GIST_CURRENT|"+gistSquint.SelectedIndex);
  });
  Button(p,"Elegir imagen o captura para primer vistazo…",()=>{
   if(!ready)return;
   using(var dlg=new OpenFileDialog{Filter="Imágenes|*.png;*.jpg;*.jpeg;*.bmp;*.gif"}){
    if(dlg.ShowDialog()==DialogResult.OK){
     Stop();
     gistSyncedSource=sourceId;
     gistSpeakUpdate=true;
     string b64=Convert.ToBase64String(Encoding.UTF8.GetBytes(dlg.FileName));
     Send("GIST_FILE|"+gistSquint.SelectedIndex+"|"+b64);
    }
   }
  });
  Select(p,"Escala visual (entrecerrar los ojos)",gistSquint,new string[]{
   "Fino (detalles y huecos pequeños)",
   "Bloques (párrafos, nodos y cajas)",
   "Macro (columnas y grandes masas)"
  },1,()=>{
   if(ready){
    gistSpeakUpdate=true;
    Send("GIST_SQUINT|"+gistSquint.SelectedIndex);
   }
  });
  Select(p,"Capa para explorar con tacto o flechas",gistLayer,new string[]{
   "Masas agrupadas",
   "Espacios negativos",
   "Anomalías y desalineaciones"
  },0,()=>{
   if(ready)Send("GIST_LAYER|"+gistLayer.SelectedIndex);
  });
  Button(p,"Resumen de estructura y canales blancos",()=>{if(ready)Send("GIST_INFO|structure");});
  Button(p,"Listar masas agrupadas",()=>{if(ready)Send("GIST_INFO|positive");});
  Button(p,"Listar espacios negativos y huecos",()=>{if(ready)Send("GIST_INFO|negative");});
  Button(p,"Listar anomalías y desalineaciones",()=>{if(ready)Send("GIST_INFO|anomalies");});
  gistReadout.Multiline=true;gistReadout.ReadOnly=true;gistReadout.Width=900;gistReadout.Height=120;gistReadout.ScrollBars=ScrollBars.Vertical;
  gistReadout.AccessibleName="Informe de primer vistazo";
  p.Controls.Add(gistReadout);
  Check(p,gistAnnounce,"Anunciar bloque, hueco o anomalía al mover el puntero",true,()=>{});
  Button(p,"&Detener",Stop);

  gistCanvas.AccessibleName="Lienzo de primer vistazo";
  gistCanvas.AccessibleDescription="Flechas recorren bloques agrupados, espacios negativos y anomalías. Tab sale.";
  gistCanvas.Explore=(sx,sy)=>{
   if(!ready)return;
   long now=elapsed.ElapsedMilliseconds;
   if(now-gistLastTouch<35)return;
   gistLastTouch=now;
   Send("GIST_TOUCH|"+sx.ToString(CultureInfo.InvariantCulture)+"|"+sy.ToString(CultureInfo.InvariantCulture)+"|"+gistAnnounce.Checked.ToString().ToLowerInvariant());
  };
  gistCanvas.Release=Stop;
  gistCanvas.KeyRelease=Stop;
 }

 void InitGist(){
  if(!ready)return;
  gistSpeakUpdate=false;
  Send("GIST_DEMO|0|1");
 }

 void GistAutoSync(){
  if(!ready||!canvas.HasBackground||sourceId.Length==0||gistSyncedSource==sourceId)return;
  gistSyncedSource=sourceId;
  gistSpeakUpdate=true;
  Send("GIST_CURRENT|"+gistSquint.SelectedIndex);
 }

 static void FillGistPolys(object raw,List<PointF[]> target){
  target.Clear();
  if(raw==null)return;
  foreach(object item in (IEnumerable)raw){
   var m=(Dictionary<string,object>)item;
   var pts=new List<PointF>();
   foreach(object ptObj in (IEnumerable)m["contour"]){
    var p=(Dictionary<string,object>)ptObj;
    pts.Add(new PointF(Convert.ToSingle(p["x"],CultureInfo.InvariantCulture),Convert.ToSingle(p["y"],CultureInfo.InvariantCulture)));
   }
   if(pts.Count>1)target.Add(pts.ToArray());
  }
 }

 void ReceiveGist(string[] a){
  if(a[0]=="GISTDATA"){
   gistData=json.Deserialize<Dictionary<string,object>>(Decode(a[1]));
   FillGistPolys(gistData["positiveShapes"],gistCanvas.GistPositive);
   FillGistPolys(gistData["negativeShapes"],gistCanvas.GistNegative);
   FillGistPolys(gistData["anomalies"],gistCanvas.GistAnomalies);
   gistCanvas.GistVChannels.Clear();
   foreach(object x in (IEnumerable)gistData["verticalChannelPositions"])gistCanvas.GistVChannels.Add(Convert.ToSingle(x,CultureInfo.InvariantCulture));
   gistCanvas.GistHChannels.Clear();
   foreach(object y in (IEnumerable)gistData["horizontalChannelPositions"])gistCanvas.GistHChannels.Add(Convert.ToSingle(y,CultureInfo.InvariantCulture));
   var cm=(Dictionary<string,object>)gistData["centerMass"];
   gistCanvas.GistCenterMass=new PointF(Convert.ToSingle(cm["x"],CultureInfo.InvariantCulture),Convert.ToSingle(cm["y"],CultureInfo.InvariantCulture));
   gistCanvas.HasGist=true;
   gistCanvas.Invalidate();
   string overview=Convert.ToString(gistData["overview"]);
   string anoms=Convert.ToString(gistData["anomaliesSummary"]);
   gistSummaryLabel.Text=overview+Environment.NewLine+anoms;
   gistReadout.Text=overview+Environment.NewLine+Convert.ToString(gistData["layoutStructure"])+Environment.NewLine+anoms;
   gistLastFeature="";
   if(gistSpeakUpdate){gistSpeakUpdate=false;Speak(overview);}
   return;
  }
  if(a[0]=="GISTINFO"){
   string text=Decode(a[1]);
   bool manual=a.Length<3||a[2]=="manual";
   gistReadout.Text=text.Replace("\n",Environment.NewLine);
   if(manual||text!=gistLastFeature){
    gistLastFeature=text;
    Speak(text);
   }
   return;
  }
  if(a[0]=="GISTERROR"){
   string err=Decode(a[1]);
   gistReadout.Text=err;
   Say(err);
  }
 }
}
