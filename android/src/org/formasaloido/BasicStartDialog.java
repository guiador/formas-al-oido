package org.formasaloido;

import android.app.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import org.json.*;

/** Brief four-step onboarding calibration wizard backed by BasicStart. */
final class BasicStartDialog {
 interface Callback {
  void cancelPlayback();
  void speak(String text,Runnable then);
  void playProgram(Sound.Program program,Runnable onDone);
  void record(String type,JSONObject detail);
  void onStatus(String message);
 }
 private BasicStartDialog(){}
 static void show(Activity activity,Sound.Settings sound,boolean narration,Callback cb){
  int[] step={0};
  boolean[] completed={false};
  float density=activity.getResources().getDisplayMetrics().density;
  int pad=Math.round(16*density);
  LinearLayout layout=new LinearLayout(activity);
  layout.setOrientation(LinearLayout.VERTICAL);
  layout.setPadding(pad,pad,pad,pad);
  TextView heading=new TextView(activity);
  heading.setTextSize(20);
  if(Build.VERSION.SDK_INT>=28)heading.setAccessibilityHeading(true);
  TextView body=new TextView(activity);
  body.setTextSize(16);
  body.setPadding(0,pad/2,0,pad/2);
  TextView feedback=new TextView(activity);
  feedback.setTextSize(16);
  feedback.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
  feedback.setPadding(0,pad/2,0,pad/2);
  layout.addView(heading);
  layout.addView(body);
  Button play=new Button(activity);
  play.setText("Escuchar este paso");
  play.setMinHeight(Math.round(52*density));
  layout.addView(play);
  LinearLayout nav=new LinearLayout(activity);
  Button prev=new Button(activity);
  prev.setText("Paso anterior");
  prev.setMinHeight(Math.round(52*density));
  Button next=new Button(activity);
  next.setText("Paso siguiente");
  next.setMinHeight(Math.round(52*density));
  nav.addView(prev,new LinearLayout.LayoutParams(0,-2,1));
  nav.addView(next,new LinearLayout.LayoutParams(0,-2,1));
  layout.addView(nav);
  LinearLayout quiz=new LinearLayout(activity);
  quiz.setOrientation(LinearLayout.VERTICAL);
  Button closed=new Button(activity);
  closed.setText("Responder: el círculo es cerrado");
  closed.setMinHeight(Math.round(52*density));
  Button open=new Button(activity);
  open.setText("Responder: el círculo es abierto");
  open.setMinHeight(Math.round(52*density));
  quiz.addView(closed);
  quiz.addView(open);
  layout.addView(quiz);
  layout.addView(feedback);
  Runnable refresh=()->{
   heading.setText(BasicStart.title(step[0]));
   body.setText(BasicStart.instruction(step[0]));
   prev.setEnabled(step[0]>0);
   next.setEnabled(step[0]<BasicStart.STEP_COUNT-1);
   quiz.setVisibility(step[0]==BasicStart.STEP_COUNT-1?View.VISIBLE:View.GONE);
   feedback.setText("");
  };
  Runnable listen=()->{
   cb.cancelPlayback();
   try{cb.record("basic_start_step",new JSONObject().put("step",step[0]));}catch(JSONException ignored){}
   Sound.Program p=BasicStart.program(step[0],sound);
   Runnable run=()->cb.playProgram(p,()->{feedback.setText("Señal del paso "+(step[0]+1)+" terminada.");cb.onStatus(feedback.getText().toString());});
   if(narration)cb.speak(BasicStart.title(step[0])+". "+BasicStart.instruction(step[0]),run);
   else run.run();
  };
  java.util.function.Consumer<Boolean> answer=isClosed->{
   cb.cancelPlayback();
   String msg=BasicStart.evaluateStep4(isClosed);
   feedback.setText(msg);
   cb.onStatus(msg);
   if(!completed[0]){
    completed[0]=true;
    try{cb.record("basic_start_completed",new JSONObject().put("correct",isClosed));}catch(JSONException ignored){}
   }
   if(narration)cb.speak(msg,null);
  };
  play.setOnClickListener(v->listen.run());
  prev.setOnClickListener(v->{if(step[0]>0){cb.cancelPlayback();step[0]--;refresh.run();}});
  next.setOnClickListener(v->{if(step[0]<BasicStart.STEP_COUNT-1){cb.cancelPlayback();step[0]++;refresh.run();}});
  closed.setOnClickListener(v->answer.accept(true));
  open.setOnClickListener(v->answer.accept(false));
  refresh.run();
  ScrollView scroll=new ScrollView(activity);
  scroll.addView(layout);
  AlertDialog dialog=new AlertDialog.Builder(activity).setTitle("Inicio básico y calibración").setView(scroll).setNegativeButton("Cerrar",(d,w)->cb.cancelPlayback()).create();
  dialog.setOnDismissListener(d->cb.cancelPlayback());
  dialog.show();
 }
}
