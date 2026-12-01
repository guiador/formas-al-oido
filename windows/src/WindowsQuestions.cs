using System;
using System.Collections.Generic;
using System.Drawing;
using System.Globalization;
using System.IO;
using System.Text;
using System.Windows.Forms;

sealed partial class FormasForm {
 readonly ComboBox quizModeSelect=new ComboBox(),effortSelect=new ComboBox();
 TextBox sessionAnalysisBox;
 void BuildQuizControls(FlowLayoutPanel p){
  Select(p,"Modo de práctica y evaluación",quizModeSelect,new string[]{"Exploración libre","Entrenamiento con audiodescripción","Prueba: abierta o cerrada","Juego: encontrar vértice"},0,StartQuizFigure);
  Button(p,"Responder: todos los contornos están cerrados",()=>{if(!ready)return;Send("QUIZ_ANSWER|closed|true");});
  Button(p,"Responder: hay un contorno abierto",()=>{if(!ready)return;Send("QUIZ_ANSWER|closed|false");});
  Button(p,"Escuchar vértice objetivo",()=>{if(!ready)return;Send("QUIZ_TARGET");});
  Button(p,"Elegir vértice actual como respuesta",()=>{if(!ready)return;Send("QUIZ_ANSWER|vertex|"+element);});
  Select(p,"Esfuerzo de la figura actual (1 a 5)",effortSelect,new string[]{"Sin valorar","1 · Muy fácil","2 · Fácil","3 · Intermedio","4 · Difícil","5 · Muy difícil"},0,RecordEffort);
 }
 void StartQuizFigure(){
  if(!ready)return;
  ResetGuidance();
  if(recordTrace!=null)recordTrace.Checked=false;
  if(layerSelection.Items.Count>0)layerSelection.SelectedIndex=0;
  heightDeclared.Checked=false;
  canvas.ClearBackground();
  Stop();
  imageScene=false;
  sourceId="";
  element=0;
  seed=DateTime.UtcNow.Ticks.ToString(CultureInfo.InvariantCulture);
  loading=true;
  effortSelect.SelectedIndex=0;
  loading=false;
  Send("QUIZ_MODE|"+quizModeSelect.SelectedIndex+"|"+family.SelectedIndex+"|"+seed);
  Log("quiz_mode");
 }
 void ReceiveQuizResult(string[] a){
  bool correct=a[1]=="1";
  long elapsedMs=long.Parse(a[2],CultureInfo.InvariantCulture);
  string expected=Decode(a[3]);
  string feedback=Decode(a[4]);
  if(events.Count>=SessionLimit){
   StorageProblem("limit","La sesión alcanzó 20.000 registros. El registro está detenido: exporta o inicia otra sesión; la anterior se conserva.");
  }else{
   string modeName=quizModeSelect.SelectedIndex==2?"quiz":quizModeSelect.SelectedIndex==3?"hunt":"free";
   events.Add(new Dictionary<string,object>{
    {"type","answer"},
    {"audioVersion","0.10.0"},
    {"t",elapsed.ElapsedMilliseconds-sessionOrigin},
    {"mode",modeName},
    {"correct",correct},
    {"expected",expected},
    {"elapsed",elapsedMs},
    {"seed",seed},
    {"settings",AudioSettings()}
   });
   SaveSession();
  }
  Speak(feedback);
 }
 void RecordEffort(){
  if(effortSelect.SelectedIndex<=0)return;
  if(events.Count>=SessionLimit){
   StorageProblem("limit","La sesión alcanzó 20.000 registros. El registro está detenido: exporta o inicia otra sesión; la anterior se conserva.");
   return;
  }
  events.Add(new Dictionary<string,object>{
   {"type","rating"},
   {"audioVersion","0.10.0"},
   {"t",elapsed.ElapsedMilliseconds-sessionOrigin},
   {"effort",effortSelect.SelectedIndex},
   {"settings",AudioSettings()}
  });
  SaveSession();
  Say("Valoración de esfuerzo guardada.");
 }
 void BuildSessionAnalysisControls(FlowLayoutPanel p){
  Paragraph(p,"Resumen unificado (compatible con sesiones de Android y Windows)");
  sessionAnalysisBox=new TextBox{Width=900,Height=120,Multiline=true,ReadOnly=true,ScrollBars=ScrollBars.Vertical,AccessibleName="Resumen estadístico de la sesión"};
  p.Controls.Add(sessionAnalysisBox);
  Button(p,"Analizar resumen de la sesión actual",()=>{if(ready)Send("SESSION_SUMMARY|"+B64(json.Serialize(Session())));});
  Button(p,"Abrir archivo de sesión JSON para analizar",()=>{
   if(!ready)return;
   using(var dialog=new OpenFileDialog{Filter="Sesiones JSON|*.json|Todos los archivos|*.*"}){
    if(dialog.ShowDialog(this)!=DialogResult.OK)return;
    try{
     if(new FileInfo(dialog.FileName).Length>SessionBytes)throw new InvalidDataException("El archivo supera 32 MB.");
     Send("SESSION_SUMMARY|"+B64(File.ReadAllText(dialog.FileName,Encoding.UTF8)));
    }catch(Exception e){
     Say("No se pudo abrir la sesión: "+e.Message);
    }
   }
  });
 }
 void ReceiveSessionSummary(string text){
  if(sessionAnalysisBox!=null)sessionAnalysisBox.Text=text.Replace("\n",Environment.NewLine);
  Say(text);
 }
}
