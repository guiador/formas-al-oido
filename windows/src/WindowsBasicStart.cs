using System;
using System.Collections.Generic;
using System.Drawing;
using System.Windows.Forms;

sealed partial class FormasForm {
 readonly CheckBox basicMode=new CheckBox();
 readonly List<Control> advancedGuideControls=new List<Control>();
 void ApplyBasicMode(){
  bool showAdvanced=!basicMode.Checked;
  foreach(Control c in advancedGuideControls)c.Visible=showAdvanced;
 }
 void ShowBasicStart(){
  string[] titles={
   "Paso 1 de 4: Izquierda, centro y derecha",
   "Paso 2 de 4: Arriba, centro y abajo",
   "Paso 3 de 4: Encuentra el punto central",
   "Paso 4 de 4: Recorre un círculo y responde"
  };
  string[] instructions={
   "Escucharás tres señales seguidas: izquierda, centro y derecha, a media altura. Ajusta el volumen hasta que te resulte cómodo.",
   "Escucharás tres señales verticales: arriba con tono agudo, centro y abajo con tono grave.",
   "Hay un punto en el centro del lienzo. Escucha la referencia y búscalo en el área de trabajo o con las flechas.",
   "Escucha el recorrido completo de un círculo. Presta atención a la señal final para responder si el contorno es cerrado o abierto."
  };
  int step=0;
  bool completed=false;
  using(var dialog=new Form()){
   dialog.Text="Asistente de inicio básico y calibración breve";
   dialog.Width=760;
   dialog.Height=480;
   dialog.StartPosition=FormStartPosition.CenterParent;
   var panel=new FlowLayoutPanel{Dock=DockStyle.Fill,FlowDirection=FlowDirection.TopDown,WrapContents=false,AutoScroll=true,Padding=new Padding(16)};
   dialog.Controls.Add(panel);
   var heading=new Label{AutoSize=true,MaximumSize=new Size(680,0),Font=new Font("Segoe UI",13,FontStyle.Bold)};
   var body=new Label{AutoSize=true,MaximumSize=new Size(680,0),Margin=new Padding(3,8,3,12)};
   var feedback=new Label{AutoSize=true,MaximumSize=new Size(680,0),Margin=new Padding(3,10,3,8)};
   panel.Controls.Add(heading);
   panel.Controls.Add(body);
   var playBtn=new Button{Text="Escuchar este paso",AutoSize=true,MinimumSize=new Size(260,38)};
   var prevBtn=new Button{Text="Paso anterior",AutoSize=true,MinimumSize=new Size(200,38)};
   var nextBtn=new Button{Text="Paso siguiente",AutoSize=true,MinimumSize=new Size(200,38)};
   var navRow=new FlowLayoutPanel{AutoSize=true,FlowDirection=FlowDirection.LeftToRight};
   navRow.Controls.Add(prevBtn);
   navRow.Controls.Add(nextBtn);
   var closedBtn=new Button{Text="Responder: el círculo es cerrado",AutoSize=true,MinimumSize=new Size(280,38)};
   var openBtn=new Button{Text="Responder: el círculo es abierto",AutoSize=true,MinimumSize=new Size(280,38)};
   var closeBtn=new Button{Text="Cerrar asistente",AutoSize=true,MinimumSize=new Size(200,38)};
   panel.Controls.Add(playBtn);
   panel.Controls.Add(navRow);
   panel.Controls.Add(closedBtn);
   panel.Controls.Add(openBtn);
   panel.Controls.Add(feedback);
   panel.Controls.Add(closeBtn);
   Action refresh=()=>{
    heading.Text=titles[step];
    body.Text=instructions[step];
    prevBtn.Enabled=step>0;
    nextBtn.Enabled=step<titles.Length-1;
    closedBtn.Visible=step==titles.Length-1;
    openBtn.Visible=step==titles.Length-1;
    feedback.Text="";
   };
   playBtn.Click+=(s,e)=>{
    Stop();
    Send("BASIC_STEP|"+step);
    Log("basic_start_step");
   };
   prevBtn.Click+=(s,e)=>{if(step>0){Stop();step--;refresh();}};
   nextBtn.Click+=(s,e)=>{if(step<titles.Length-1){Stop();step++;refresh();}};
   Action<bool> answer=isClosed=>{
    Stop();
    string msg=isClosed
     ?"Correcto. Las tres notas finales indican que el círculo es una figura cerrada. Ya puedes usar Guía o activar las demás pestañas."
     :"El círculo es una figura cerrada: al terminar el recorrido suenan tres notas de cierre. Escúchalo otra vez para distinguir esa señal.";
    feedback.Text=msg;
    if(!completed){completed=true;Log("basic_start_completed");}
    Speak(msg);
   };
   closedBtn.Click+=(s,e)=>answer(true);
   openBtn.Click+=(s,e)=>answer(false);
   closeBtn.Click+=(s,e)=>{Stop();dialog.Close();};
   dialog.FormClosing+=(s,e)=>Stop();
   refresh();
   dialog.ShowDialog(this);
  }
 }
}
