using System;
using System.Collections;
using System.Collections.Generic;
using System.Drawing;
using System.Globalization;
using System.Windows.Forms;

sealed partial class SoundCanvas {
 public bool TrigPlane,HasTrig;
 public PointF TrigC,TrigA,TrigB,TrigRefPt,TrigOppMid,TrigAdjMid,TrigHypMid;
 public PointF[] TrigRightMark;
 public string TrigOppLabel="",TrigAdjLabel="",TrigHypLabel="",TrigRefText="";
 void PaintTrigPlane(Graphics g,RectangleF v){
  if(!TrigPlane||!HasTrig||HideDrawing)return;
  Func<PointF,PointF> map=p=>new PointF(v.X+p.X*v.Width/600f,v.Y+p.Y*v.Height/450f);
  PointF vc=map(TrigC),va=map(TrigA),vb=map(TrigB),vr=map(TrigRefPt);
  PointF oppEnd=TrigRefText=="α"?vb:va;
  PointF adjEnd=TrigRefText=="α"?va:vb;
  using(var oppPen=new Pen(Color.FromArgb(255,200,87),4))
  using(var adjPen=new Pen(Color.FromArgb(86,207,225),4))
  using(var hypPen=new Pen(Color.FromArgb(158,240,26),4))
  using(var markPen=new Pen(Color.White,2))
  using(var font=new Font("Segoe UI",10,FontStyle.Bold))
  using(var oppBrush=new SolidBrush(Color.FromArgb(255,200,87)))
  using(var adjBrush=new SolidBrush(Color.FromArgb(86,207,225)))
  using(var hypBrush=new SolidBrush(Color.FromArgb(158,240,26)))
  using(var whiteBrush=new SolidBrush(Color.White))
  using(var refBrush=new SolidBrush(Color.FromArgb(255,107,107))){
   g.DrawLine(oppPen,vc,oppEnd);
   g.DrawLine(adjPen,vc,adjEnd);
   g.DrawLine(hypPen,va,vb);
   if(TrigRightMark!=null&&TrigRightMark.Length==3){
    PointF m0=map(TrigRightMark[0]),m1=map(TrigRightMark[1]),m2=map(TrigRightMark[2]);
    g.DrawLine(markPen,m0,m1);
    g.DrawLine(markPen,m1,m2);
   }
   g.FillEllipse(whiteBrush,vc.X-5,vc.Y-5,10,10);
   g.FillEllipse(refBrush,vr.X-6,vr.Y-6,12,12);
   PointF om=map(TrigOppMid),am=map(TrigAdjMid),hm=map(TrigHypMid);
   g.DrawString("Op: "+TrigOppLabel,font,oppBrush,om.X+4,om.Y-16);
   g.DrawString("Ady: "+TrigAdjLabel,font,adjBrush,am.X+4,am.Y+4);
   g.DrawString("Hip: "+TrigHypLabel,font,hypBrush,hm.X+4,hm.Y-16);
   g.DrawString("90°",font,whiteBrush,vc.X+6,vc.Y-18);
   g.DrawString(TrigRefText,font,refBrush,vr.X+8,vr.Y-18);
  }
 }
}

sealed partial class FormasForm {
 readonly SoundCanvas trigCanvas=new SoundCanvas{TrigPlane=true};
 TabPage trigTab;
 readonly ComboBox trigPresets=new ComboBox(),trigMode=new ComboBox(),trigOrient=new ComboBox(),trigRatio=new ComboBox();
 readonly TextBox trigFirst=new TextBox(),trigSecond=new TextBox(),trigReadout=new TextBox();
 readonly Label trigFirstLabel=new Label{AutoSize=true,MaximumSize=new Size(900,0)},trigSecondLabel=new Label{AutoSize=true,MaximumSize=new Size(900,0)},trigSummaryLabel=new Label{AutoSize=true,MaximumSize=new Size(900,0),Margin=new Padding(3,5,3,9)},trigQuizLabel=new Label{AutoSize=true,MaximumSize=new Size(900,0),Margin=new Padding(3,5,3,9)};
 readonly CheckBox trigAnnounce=new CheckBox();
 Dictionary<string,object> trigData;
 int trigRefAngle=0,trigQuizQuestion=0;
 long trigLastTouch=0;
 string trigLastFeature="";
 bool trigSpeakUpdate=false;

 void BuildTrig(FlowLayoutPanel p){
  trigTab=(TabPage)p.Parent;
  Paragraph(p,"Taller de triángulos rectángulos y razones trigonométricas. Cada lado suena en su posición real con duración proporcional a su medida.");
  p.Controls.Add(trigSummaryLabel);
  Select(p,"Ejemplos notables",trigPresets,new string[]{
   "Pitagórico 3, 4 y 5",
   "Notable 30°, 60° y 90° (hipotenusa 10)",
   "Isósceles 45°, 45° y 90° (catetos 5)",
   "Notable 37°, 53° y 90° (6, 8 y 10)",
   "Pitagórico 5, 12 y 13",
   "Notable 60°, 30° y 90° (hipotenusa 8)",
   "Pitagórico 8, 15 y 17",
   "Pitagórico 7, 24 y 25",
   "Agudo estrecho 15°, 75° y 90° (hipotenusa 10)",
   "Empinado 75°, 15° y 90° (hipotenusa 10)"
  },0,()=>{if(ready){trigSpeakUpdate=true;Send("TRIG_PRESET|"+trigPresets.SelectedIndex+"|"+trigRefAngle+"|"+trigOrient.SelectedIndex);}});
  Select(p,"Cómo construir el triángulo de tu tarea",trigMode,new string[]{
   "Dos catetos (a y b)",
   "Un cateto y la hipotenusa",
   "Ángulo alfa en grados e hipotenusa",
   "Ángulo alfa en grados y cateto opuesto",
   "Ángulo alfa en grados y cateto adyacente"
  },0,UpdateTrigInputLabels);
  p.Controls.Add(trigFirstLabel);
  trigFirst.Text="3";trigFirst.Width=220;p.Controls.Add(trigFirst);
  p.Controls.Add(trigSecondLabel);
  trigSecond.Text="4";trigSecond.Width=220;p.Controls.Add(trigSecond);
  UpdateTrigInputLabels();
  Button(p,"Construir triángulo con estos datos",BuildCustomTrig);
  Button(p,"Cambiar ángulo de referencia (alfa / beta)",()=>{
   if(!ready)return;
   trigRefAngle=trigRefAngle==0?1:0;
   trigSpeakUpdate=true;
   Send("TRIG_REF|"+trigRefAngle);
   UpdateTrigQuizPrompt();
  });
  Select(p,"Orientación del triángulo en el lienzo",trigOrient,new string[]{
   "Estándar: ángulo recto abajo izquierda",
   "Reflejado: ángulo recto abajo derecha",
   "Girado 90°: ángulo recto arriba izquierda",
   "Girado 180°: ángulo recto arriba derecha",
   "Apoyado sobre la hipotenusa (ángulo recto arriba)",
   "Hipotenusa arriba (ángulo recto abajo)"
  },0,()=>{if(ready){trigSpeakUpdate=true;Send("TRIG_ORIENT|"+trigOrient.SelectedIndex);}});
  Button(p,"Explorar lienzo trigonométrico",()=>{trigCanvas.Focus();Say("Lienzo trigonométrico. Flechas: explorar lados, ángulo recto y vértices. Tab: salir.");});
  Button(p,"Vista general del triángulo",()=>{if(ready)Send("TRIG_INFO|overview");});
  Button(p,"Recorrer triángulo completo (con marca de 90°)",()=>{if(ready){Stop();Send("TRIG_PLAY|full");}});
  Button(p,"Localizar ángulo recto (90°)",()=>{if(ready){Stop();Send("TRIG_PLAY|right_angle");}});
  Button(p,"Escuchar cateto opuesto",()=>{if(ready){Stop();Send("TRIG_PLAY|side|0");}});
  Button(p,"Escuchar cateto adyacente",()=>{if(ready){Stop();Send("TRIG_PLAY|side|1");}});
  Button(p,"Escuchar hipotenusa",()=>{if(ready){Stop();Send("TRIG_PLAY|side|2");}});
  Button(p,"Comparar longitudes: opuesto, adyacente e hipotenusa",()=>{if(ready){Stop();Send("TRIG_PLAY|compare");}});
  Select(p,"Razón trigonométrica",trigRatio,new string[]{"Seno","Coseno","Tangente","Cosecante","Secante","Cotangente"},0,()=>{});
  Button(p,"Escuchar lados de la razón y su explicación",()=>{if(ready){Stop();Send("TRIG_PLAY|ratio|"+trigRatio.SelectedIndex);}});
  Button(p,"Leer las seis razones trigonométricas",()=>{if(ready)Send("TRIG_INFO|ratios");});
  Button(p,"Explicar teorema de Pitágoras",()=>{if(ready)Send("TRIG_INFO|pythagoras");});
  Paragraph(p,"Práctica guiada de identificación de lados");
  p.Controls.Add(trigQuizLabel);
  Button(p,"Nueva pregunta de práctica",()=>{
   trigQuizQuestion=(trigQuizQuestion+1)%3;
   UpdateTrigQuizPrompt();
   Speak(trigQuizLabel.Text);
  });
  Button(p,"Responder: es el cateto opuesto",()=>{if(ready)Send("TRIG_QUIZ|"+trigQuizQuestion+"|0");});
  Button(p,"Responder: es el cateto adyacente",()=>{if(ready)Send("TRIG_QUIZ|"+trigQuizQuestion+"|1");});
  Button(p,"Responder: es la hipotenusa",()=>{if(ready)Send("TRIG_QUIZ|"+trigQuizQuestion+"|2");});
  trigReadout.Multiline=true;trigReadout.ReadOnly=true;trigReadout.Width=900;trigReadout.Height=120;trigReadout.ScrollBars=ScrollBars.Vertical;
  trigReadout.AccessibleName="Explicación trigonométrica";
  p.Controls.Add(trigReadout);
  Check(p,trigAnnounce,"Anunciar lado o vértice al explorar el lienzo",true,()=>{});
  Button(p,"&Detener",Stop);
  UpdateTrigQuizPrompt();
  trigCanvas.AccessibleName="Lienzo trigonométrico";
  trigCanvas.AccessibleDescription="Flechas recorren catetos, hipotenusa, ángulo recto y vértices. Tab sale.";
  trigCanvas.Explore=(sx,sy)=>{
   if(!ready)return;
   long now=elapsed.ElapsedMilliseconds;
   if(now-trigLastTouch<35)return;
   trigLastTouch=now;
   Send("TRIG_TOUCH|"+sx.ToString(CultureInfo.InvariantCulture)+"|"+sy.ToString(CultureInfo.InvariantCulture)+"|"+trigAnnounce.Checked.ToString().ToLowerInvariant());
  };
  trigCanvas.Release=Stop;
  trigCanvas.KeyRelease=Stop;
 }

 void InitTrig(){
  if(!ready)return;
  trigSpeakUpdate=false;
  Send("TRIG_PRESET|0|0|0");
 }

 void UpdateTrigInputLabels(){
  string l1,l2;
  switch(trigMode.SelectedIndex){
   case 0:l1="Primer dato: cateto a";l2="Segundo dato: cateto b";break;
   case 1:l1="Primer dato: cateto conocido";l2="Segundo dato: hipotenusa (mayor que el cateto)";break;
   case 2:l1="Primer dato: ángulo alfa en grados (1 a 89)";l2="Segundo dato: hipotenusa";break;
   case 3:l1="Primer dato: ángulo alfa en grados (1 a 89)";l2="Segundo dato: cateto opuesto";break;
   default:l1="Primer dato: ángulo alfa en grados (1 a 89)";l2="Segundo dato: cateto adyacente";break;
  }
  trigFirstLabel.Text=l1;trigFirst.AccessibleName=l1;
  trigSecondLabel.Text=l2;trigSecond.AccessibleName=l2;
 }

 void BuildCustomTrig(){
  if(!ready)return;
  double v1,v2;
  string s1=trigFirst.Text.Trim().Replace(',','.');
  string s2=trigSecond.Text.Trim().Replace(',','.');
  if(!double.TryParse(s1,NumberStyles.Float,CultureInfo.InvariantCulture,out v1)||!double.TryParse(s2,NumberStyles.Float,CultureInfo.InvariantCulture,out v2)){
   Say("Escribe dos números válidos mayores que cero.");
   return;
  }
  Stop();
  trigSpeakUpdate=true;
  Send("TRIG_BUILD|"+trigMode.SelectedIndex+"|"+v1.ToString(CultureInfo.InvariantCulture)+"|"+v2.ToString(CultureInfo.InvariantCulture)+"|"+trigRefAngle+"|"+trigOrient.SelectedIndex);
 }

 void UpdateTrigQuizPrompt(){
  string refName=trigRefAngle==0?"alfa":"beta";
  if(trigQuizQuestion==0)trigQuizLabel.Text="Pregunta: ¿Cuál de los tres lados es la hipotenusa (opuesta al ángulo de 90 grados)?";
  else if(trigQuizQuestion==1)trigQuizLabel.Text="Pregunta: ¿Cuál de los tres lados es el cateto opuesto al ángulo "+refName+"?";
  else trigQuizLabel.Text="Pregunta: ¿Cuál de los tres lados es el cateto adyacente al ángulo "+refName+"?";
 }

 static PointF TrigPt(object raw){
  var m=(Dictionary<string,object>)raw;
  return new PointF(Convert.ToSingle(m["x"],CultureInfo.InvariantCulture),Convert.ToSingle(m["y"],CultureInfo.InvariantCulture));
 }

 void ReceiveTrig(string[] a){
  if(a[0]=="TRIGDATA"){
   trigData=json.Deserialize<Dictionary<string,object>>(Decode(a[1]));
   trigCanvas.TrigC=TrigPt(trigData["vertexC"]);
   trigCanvas.TrigA=TrigPt(trigData["vertexA"]);
   trigCanvas.TrigB=TrigPt(trigData["vertexB"]);
   trigCanvas.TrigRefPt=TrigPt(trigData["refVertex"]);
   trigCanvas.TrigOppMid=TrigPt(trigData["oppMid"]);
   trigCanvas.TrigAdjMid=TrigPt(trigData["adjMid"]);
   trigCanvas.TrigHypMid=TrigPt(trigData["hypMid"]);
   trigCanvas.TrigOppLabel=Convert.ToString(trigData["oppositeLabel"]);
   trigCanvas.TrigAdjLabel=Convert.ToString(trigData["adjacentLabel"]);
   trigCanvas.TrigHypLabel=Convert.ToString(trigData["hypotenuseLabel"]);
   trigCanvas.TrigRefText=Convert.ToInt32(trigData["referenceAngle"])==0?"α":"β";
   var marks=new List<PointF>();
   foreach(object item in (IEnumerable)trigData["rightMark"])marks.Add(TrigPt(item));
   trigCanvas.TrigRightMark=marks.ToArray();
   trigCanvas.HasTrig=true;
   trigCanvas.Invalidate();
   string overview=Convert.ToString(trigData["overview"]);
   trigSummaryLabel.Text=overview;
   var ratioLines=new List<string>();
   foreach(object item in (IEnumerable)trigData["ratios"])ratioLines.Add(Convert.ToString(item));
   trigReadout.Text=string.Join(Environment.NewLine,ratioLines.ToArray());
   trigLastFeature="";
   UpdateTrigQuizPrompt();
   if(trigSpeakUpdate){trigSpeakUpdate=false;Speak(overview);}
   return;
  }
  if(a[0]=="TRIGINFO"){
   string text=Decode(a[1]);
   bool manual=a.Length<3||a[2]=="manual";
   trigReadout.Text=text.Replace("\n",Environment.NewLine);
   if(manual||text!=trigLastFeature){
    trigLastFeature=text;
    Speak(text);
   }
   return;
  }
  if(a[0]=="TRIGQUIZ"){
   string feedback=Decode(a[2]);
   trigReadout.Text=feedback;
   Speak(feedback);
   return;
  }
  if(a[0]=="TRIGERROR"){
   string err=Decode(a[1]);
   trigReadout.Text=err;
   Say(err);
  }
 }
}
