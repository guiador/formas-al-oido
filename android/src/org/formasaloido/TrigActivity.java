package org.formasaloido;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.media.AudioManager;
import android.os.*;
import android.speech.tts.*;
import android.view.*;
import android.view.accessibility.*;
import android.widget.*;
import java.util.*;

/** Interactive right-triangle and trigonometric ratios workshop for Android. */
public final class TrigActivity extends Activity {
 private final Sound.Settings sound=new Sound.Settings();
 private final TouchMap touchMap=new TouchMap();
 private TouchMap.Feedback previousFeedback;
 private AudioEngine audio;
 private GennySpeech genny;
 private TextToSpeech voice;
 private final Handler main=new Handler(Looper.getMainLooper());
 private boolean ready,closed,narration=true,air=true,haptics=true;
 private boolean presetsReady,modesReady,orientReady;
 private int voiceEpoch,touchSurface=0,inputMode=0,ratioIndex=0,quizQuestion=0;
 private double tolerance=18;
 private float speechRate=.9f;
 private String engineId="genny",lastFeature="";
 private long lastHaptic,lastAnnouncement;

 private RightTriangle triangle=RightTriangle.preset(0,0,0);
 private Geometry.Point pointer=new Geometry.Point(300,225);

 private LinearLayout body;
 private TextView status,readout,firstLabel,secondLabel,quizPrompt,summaryView;
 private EditText firstField,secondField;
 private Spinner orientSpinner,surfaceSpinner;
 private CheckBox narrationBox,announceBox,airBox,hapticsBox;
 private TrigCanvas canvas;

 @Override public void onCreate(Bundle state){
  super.onCreate(state);
  setVolumeControlStream(AudioManager.STREAM_MUSIC);
  SharedPreferences p=getSharedPreferences("preferences",MODE_PRIVATE);
  AndroidShell.loadSoundSettings(this,sound);
  touchSurface=p.getInt("surface",0);air=p.getBoolean("air",true);
  haptics=p.getBoolean("haptics",true);tolerance=p.getFloat("tolerance",18);
  narration=p.getBoolean("mathVoice",true);speechRate=p.getFloat("mathRate",.9f);
  engineId=p.getString("mathEngine","genny");
  audio=new AudioEngine(this,sound);
  genny=new GennySpeech(this);

  if(state!=null){
   try{
    int m=state.getInt("mode",0);
    double v1=state.getDouble("legA",3),v2=state.getDouble("legB",4);
    int ref=state.getInt("ref",0),ori=state.getInt("ori",0);
    triangle=RightTriangle.fromInputs(RightTriangle.MODE_LEGS,v1,v2,ref,ori);
    inputMode=m;quizQuestion=state.getInt("quiz",0);
   }catch(Exception ignored){}
  }

  LinearLayout root=new LinearLayout(this);
  root.setOrientation(LinearLayout.VERTICAL);
  root.setPadding(16,16,16,16);
  root.setOnApplyWindowInsetsListener((v,insets)->{
   v.setPadding(16,16+insets.getSystemWindowInsetTop(),16,16+insets.getSystemWindowInsetBottom());
   return insets;
  });
  ScrollView scroll=new ScrollView(this);
  body=new LinearLayout(this);
  body.setOrientation(LinearLayout.VERTICAL);
  scroll.addView(body);
  root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));

  status=new TextView(this);
  status.setTextSize(16);
  status.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
  root.addView(status);
  setContentView(root);

  text("Taller de triángulos rectángulos y razones trigonométricas. Cada lado suena en su posición real con duración proporcional a su medida.");
  summaryView=new TextView(this);
  summaryView.setTextSize(16);
  summaryView.setPadding(0,8,0,8);
  body.addView(summaryView);

  canvas=new TrigCanvas();
  body.addView(canvas,new LinearLayout.LayoutParams(-1,dp(290)));

  spinner("Ejemplos notables",RightTriangle.PRESETS,0,n->{
   if(!presetsReady){presetsReady=true;return;}
   stopAll();
   triangle=RightTriangle.preset(n,triangle.referenceAngle,triangle.orientation);
   updateSummary();
   speak(triangle.overviewText());
  });

  spinner("Cómo construir el triángulo de tu tarea",RightTriangle.MODES,inputMode,n->{
   if(!modesReady){modesReady=true;return;}
   inputMode=n;
   updateInputLabels();
  });
  firstLabel=text("Cateto a (vertical en estándar)");
  firstField=edit("3");
  secondLabel=text("Cateto b (horizontal en estándar)");
  secondField=edit("4");
  updateInputLabels();
  button("Construir triángulo con estos datos",this::buildCustomTriangle);

  button("Cambiar ángulo de referencia (alfa / beta)",()->{
   stopAll();
   triangle=triangle.withReference(triangle.referenceAngle==0?1:0);
   updateSummary();
   refreshQuizPrompt();
   speak("Referencia cambiada a "+triangle.referenceName()+" ("+Math.round(triangle.referenceDegrees()*10.0)/10.0+" grados). El cateto opuesto y el adyacente se intercambiaron; la hipotenusa permanece igual. "+triangle.overviewText());
  });

  orientSpinner=spinner("Orientación del triángulo en el lienzo",RightTriangle.ORIENTATIONS,triangle.orientation,n->{
   if(!orientReady){orientReady=true;return;}
   stopAll();
   triangle=triangle.withOrientation(n);
   updateSummary();
   speak("Orientación cambiada: "+RightTriangle.ORIENTATIONS[n]+". El ángulo recto está ahora "+Geometry.position(triangle.vertexC)+".");
  });

  button("Vista general del triángulo",()->speak(triangle.overviewText()));
  button("Recorrer triángulo completo (con marca de 90 grados)",()->playProgram(triangle.programFull(sound),"Recorriendo triángulo completo. Doble pulso en el ángulo de 90 grados."));
  button("Localizar ángulo recto (90 grados)",()->playProgram(triangle.programRightAngle(sound),"Ángulo recto de 90 grados "+Geometry.position(triangle.vertexC)+"."));
  button("Escuchar cateto opuesto",()->playProgram(triangle.programSide(0,sound),triangle.sideDescription(0)));
  button("Escuchar cateto adyacente",()->playProgram(triangle.programSide(1,sound),triangle.sideDescription(1)));
  button("Escuchar hipotenusa",()->playProgram(triangle.programSide(2,sound),triangle.sideDescription(2)));
  button("Comparar longitudes: opuesto, adyacente e hipotenusa",()->playProgram(triangle.programCompareSides(sound),"Escucha en orden: primero cateto opuesto, luego cateto adyacente y por último hipotenusa."));

  spinner("Razón trigonométrica",RightTriangle.RATIOS,ratioIndex,n->{ratioIndex=n;});
  button("Escuchar lados de la razón y su explicación",()->playProgram(triangle.programRatio(ratioIndex,sound),triangle.ratioText(ratioIndex)));
  button("Leer las seis razones trigonométricas",()->speak(triangle.allRatiosText()));
  button("Explicar teorema de Pitágoras",()->speak(triangle.pythagorasText()));

  text("Práctica guiada de identificación de lados");
  quizPrompt=new TextView(this);
  quizPrompt.setTextSize(17);
  quizPrompt.setPadding(0,6,0,6);
  body.addView(quizPrompt);
  button("Nueva pregunta de práctica",()->{
   quizQuestion=(quizQuestion+1)%3;
   refreshQuizPrompt();
   speak(RightTriangle.quizQuestion(quizQuestion,triangle.referenceName()));
  });
  button("Responder: es el cateto opuesto",()->answerQuiz(0));
  button("Responder: es el cateto adyacente",()->answerQuiz(1));
  button("Responder: es la hipotenusa",()->answerQuiz(2));

  readout=new TextView(this);
  readout.setTextSize(16);
  readout.setTextIsSelectable(true);
  readout.setPadding(0,8,0,8);
  readout.setContentDescription("Explicación trigonométrica");
  body.addView(readout);

  surfaceSpinner=spinner("Respuesta táctil en el lienzo",new String[]{"Contorno de lados y marca de 90 grados","Relleno del triángulo","Negativo: exterior sonoro"},touchSurface,n->{touchSurface=n;touchMap.reset();});
  narrationBox=check("Voz propia del taller",narration,on->{narration=on;if(!on)stopVoice();});
  announceBox=check("Anunciar lado o vértice al explorar el lienzo",true,on->{});
  airBox=check("Aire espacial en el vacío",air,on->{air=on;});
  hapticsBox=check("Vibración en bordes y ángulo recto",haptics,on->{haptics=on;});
  button("Detener voz y sonido",this::stopAll);
  button("Volver",this::finish);

  updateSummary();
  refreshQuizPrompt();
  initVoice();
  say("Taller trigonométrico listo. Explora el triángulo en el lienzo o escucha la vista general.");
 }

 private void initVoice(){
  if(engineId.equals("genny"))return;
  int generation=++voiceEpoch;
  voice=new TextToSpeech(this,code->main.post(()->{
   if(closed||generation!=voiceEpoch)return;
   ready=code==TextToSpeech.SUCCESS;
   if(ready){ready=voice.setLanguage(new Locale("es"))>=0;voice.setSpeechRate(speechRate);}
  }),engineId.isEmpty()?null:engineId);
 }

 private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 private TextView text(String s){TextView t=new TextView(this);t.setText(s);t.setTextSize(16);t.setPadding(0,6,0,6);body.addView(t);return t;}
 private EditText edit(String initial){EditText e=new EditText(this);e.setText(initial);e.setSingleLine(true);e.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);body.addView(e);return e;}
 private Button button(String s,Runnable action){Button b=new Button(this);b.setText(s);b.setMinHeight(dp(52));b.setOnClickListener(v->{try{action.run();}catch(Exception e){say("No se pudo completar: "+e.getMessage());}});body.addView(b);return b;}
 private CheckBox check(String s,boolean initial,java.util.function.Consumer<Boolean> onChange){CheckBox b=new CheckBox(this);b.setText(s);b.setChecked(initial);b.setMinHeight(dp(48));b.setOnCheckedChangeListener((v,on)->onChange.accept(on));body.addView(b);return b;}
 private Spinner spinner(String label,String[] values,int initial,java.util.function.IntConsumer onChange){
  text(label);
  Spinner s=new Spinner(this);
  s.setContentDescription(label);
  s.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,values));
  s.setSelection(Math.max(0,Math.min(values.length-1,initial)));
  s.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){
   public void onNothingSelected(AdapterView<?> p){}
   public void onItemSelected(AdapterView<?> p,View v,int pos,long id){s.setContentDescription(label+": "+p.getItemAtPosition(pos));onChange.accept(pos);}
  });
  body.addView(s);
  return s;
 }

 private void updateInputLabels(){
  String l1,l2;
  switch(inputMode){
   case RightTriangle.MODE_LEGS:l1="Primer dato: cateto a";l2="Segundo dato: cateto b";break;
   case RightTriangle.MODE_LEG_HYP:l1="Primer dato: cateto conocido";l2="Segundo dato: hipotenusa (mayor que el cateto)";break;
   case RightTriangle.MODE_ANGLE_HYP:l1="Primer dato: ángulo alfa en grados (1 a 89)";l2="Segundo dato: hipotenusa";break;
   case RightTriangle.MODE_ANGLE_OPP:l1="Primer dato: ángulo alfa en grados (1 a 89)";l2="Segundo dato: cateto opuesto";break;
   default:l1="Primer dato: ángulo alfa en grados (1 a 89)";l2="Segundo dato: cateto adyacente";break;
  }
  firstLabel.setText(l1);firstField.setContentDescription(l1);
  secondLabel.setText(l2);secondField.setContentDescription(l2);
 }

 private void buildCustomTriangle(){
  try{
   double v1=Double.parseDouble(firstField.getText().toString().trim().replace(',','.'));
   double v2=Double.parseDouble(secondField.getText().toString().trim().replace(',','.'));
   stopAll();
   triangle=RightTriangle.fromInputs(inputMode,v1,v2,triangle.referenceAngle,triangle.orientation);
   updateSummary();
   speak("Triángulo construido. "+triangle.overviewText());
  }catch(NumberFormatException e){
   say("Escribe dos números válidos mayores que cero.");
  }catch(Exception e){
   say(e.getMessage());
  }
 }

 private void updateSummary(){
  touchMap.reset();
  previousFeedback=null;
  lastFeature="";
  if(summaryView!=null)summaryView.setText(triangle.overviewText());
  if(readout!=null)readout.setText(triangle.allRatiosText());
  if(canvas!=null)canvas.invalidate();
 }

 private void refreshQuizPrompt(){
  if(quizPrompt!=null)quizPrompt.setText("Pregunta: "+RightTriangle.quizQuestion(quizQuestion,triangle.referenceName()));
 }

 private void answerQuiz(int chosenSide){
  speak(triangle.evaluateQuiz(quizQuestion,chosenSide));
 }

 private void playProgram(Sound.Program program,String description){
  stopAll();
  say(description);
  if(readout!=null)readout.setText(description);
  audio.play(program,()->main.post(()->{if(!closed)say("Recorrido terminado.");}));
 }

 private void say(String s){
  if(status!=null)status.setText(s);
 }

 private void stopVoice(){
  if(genny!=null)genny.stop();
  if(voice!=null)voice.stop();
 }

 private void stopAll(){
  stopVoice();
  touchMap.reset();
  previousFeedback=null;
  if(audio!=null)audio.stop();
 }

 private void speak(String text){
  stopVoice();
  if(audio!=null)audio.stop();
  say(text);
  if(readout!=null)readout.setText(text);
  if(!narration)return;
  String normalized=MathSpeech.normalize(text);
  if(engineId.equals("genny")||!ready){
   genny.speak(normalized,speechRate,null,()->say("No se pudo reproducir Genny. La explicación queda disponible en pantalla."));
   return;
  }
  for(int start=0;start<normalized.length();start+=2800){
   voice.speak(normalized.substring(start,Math.min(normalized.length(),start+2800)),start==0?TextToSpeech.QUEUE_FLUSH:TextToSpeech.QUEUE_ADD,null,"trig-"+voiceEpoch+"-"+start);
  }
 }

 private void hapticFor(TouchMap.Feedback current,Geometry.Point p){
  if(!haptics||SystemClock.elapsedRealtime()-lastHaptic<220)return;
  boolean now=current.frame||current.kind.equals("line")||current.kind.equals("vertex")||current.kind.equals("region");
  boolean before=previousFeedback!=null&&(previousFeedback.frame||previousFeedback.kind.equals("line")||previousFeedback.kind.equals("vertex")||previousFeedback.kind.equals("region"));
  boolean atRight=p.distance(triangle.vertexC)<=Math.max(14.0,tolerance);
  if(now!=before||atRight){
   Vibrator vibrator=(Vibrator)getSystemService(VIBRATOR_SERVICE);
   if(vibrator!=null&&vibrator.hasVibrator()){
    lastHaptic=SystemClock.elapsedRealtime();
    if(atRight)vibrator.vibrate(VibrationEffect.createWaveform(new long[]{0,24,60,24},-1));
    else vibrator.vibrate(VibrationEffect.createOneShot(24,VibrationEffect.DEFAULT_AMPLITUDE));
   }
  }
  previousFeedback=current;
 }

 private final class TrigCanvas extends View {
  final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
  float downX,downY;boolean dragged;
  TrigCanvas(){
   super(TrigActivity.this);
   setFocusable(true);setFocusableInTouchMode(true);
   setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
   setContentDescription("Lienzo del triángulo rectángulo. Desliza para explorar lados, ángulo recto y vértices.");
   setOnClickListener(v->speak(triangle.describeAt(pointer,tolerance)));
  }
  float scale(){return Math.min(getWidth()/600f,getHeight()/450f);}
  @Override protected void onDraw(Canvas c){
   super.onDraw(c);
   c.drawColor(Color.rgb(16,26,32));
   float s=scale();if(s<=0)return;
   c.save();c.translate((getWidth()-600*s)/2,(getHeight()-450*s)/2);c.scale(s,s);
   paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(2);paint.setColor(Color.GRAY);
   c.drawRect(1,1,599,449,paint);

   if(touchSurface==1){
    Path fill=new Path();
    fill.moveTo((float)triangle.vertexC.x,(float)triangle.vertexC.y);
    fill.lineTo((float)triangle.vertexA.x,(float)triangle.vertexA.y);
    fill.lineTo((float)triangle.vertexB.x,(float)triangle.vertexB.y);
    fill.close();
    paint.setStyle(Paint.Style.FILL);paint.setColor(0x444c6647);
    c.drawPath(fill,paint);
   }

   int[] colors={0xffffc857,0xff56cfe1,0xff9ef01a};
   paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(5);
   for(int role=0;role<3;role++){
    Geometry.Point[] ep=triangle.sideEndpoints(role);
    paint.setColor(colors[role]);
    c.drawLine((float)ep[0].x,(float)ep[0].y,(float)ep[1].x,(float)ep[1].y,paint);
   }

   List<Geometry.Point> mark=triangle.rightAngleMark();
   paint.setColor(Color.WHITE);paint.setStrokeWidth(2.5f);
   c.drawLine((float)mark.get(0).x,(float)mark.get(0).y,(float)mark.get(1).x,(float)mark.get(1).y,paint);
   c.drawLine((float)mark.get(1).x,(float)mark.get(1).y,(float)mark.get(2).x,(float)mark.get(2).y,paint);

   paint.setStyle(Paint.Style.FILL);
   paint.setColor(Color.WHITE);c.drawCircle((float)triangle.vertexC.x,(float)triangle.vertexC.y,7,paint);
   paint.setColor(0xffff6b6b);c.drawCircle((float)triangle.referenceVertex().x,(float)triangle.referenceVertex().y,7,paint);
   paint.setColor(Color.LTGRAY);c.drawCircle((float)triangle.otherVertex().x,(float)triangle.otherVertex().y,6,paint);

   paint.setTextSize(16);paint.setColor(Color.WHITE);
   c.drawText("90°",(float)triangle.vertexC.x+8,(float)triangle.vertexC.y-8,paint);
   c.drawText(triangle.referenceAngle==0?"α":"β",(float)triangle.referenceVertex().x+8,(float)triangle.referenceVertex().y-8,paint);

   Geometry.Point[] opp=triangle.sideEndpoints(0),adj=triangle.sideEndpoints(1),hyp=triangle.sideEndpoints(2);
   paint.setColor(colors[0]);c.drawText("Op.",(float)(opp[0].x+opp[1].x)/2,(float)(opp[0].y+opp[1].y)/2-6,paint);
   paint.setColor(colors[1]);c.drawText("Ady.",(float)(adj[0].x+adj[1].x)/2,(float)(adj[0].y+adj[1].y)/2-6,paint);
   paint.setColor(colors[2]);c.drawText("Hip.",(float)(hyp[0].x+hyp[1].x)/2,(float)(hyp[0].y+hyp[1].y)/2-6,paint);

   paint.setColor(Color.CYAN);
   c.drawCircle((float)pointer.x,(float)pointer.y,7,paint);
   c.restore();
  }
  private void sample(float px,float py){
   float s=scale();if(s<=0)return;
   Geometry.Point p=new Geometry.Point((px-(getWidth()-600*s)/2)/s,(py-(getHeight()-450*s)/2)/s);
   if(p.x<0||p.x>600||p.y<0||p.y>450){audio.stop();touchMap.reset();previousFeedback=null;return;}
   pointer=p;
   Geometry contactGeom=touchSurface==0?triangle.geometry():triangle.closedGeometry();
   TouchMap.Feedback f=touchMap.sample("trig:"+triangle.referenceAngle+":"+triangle.orientation,contactGeom,p,touchSurface,0,tolerance,air);
   hapticFor(f,p);
   boolean voiceBusy=(genny!=null&&genny.isSpeaking())||(voice!=null&&voice.isSpeaking());
   if(!voiceBusy){
    if(f.kind.equals("silent"))audio.stop();
    else audio.touch(f.position,f.kind);
   }
   String desc=triangle.describeAt(p,tolerance);
   long now=SystemClock.elapsedRealtime();
   if(announceBox!=null&&announceBox.isChecked()&&!desc.equals(lastFeature)&&now-lastAnnouncement>900){
    lastFeature=desc;lastAnnouncement=now;
    say(desc);
    if(narration&&!f.kind.equals("air"))speak(desc);
   }
   invalidate();
  }
  @Override public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info){
   super.onInitializeAccessibilityNodeInfo(info);
   info.setClassName("android.view.View");
   info.setContentDescription("Lienzo trigonométrico. "+triangle.describeAt(pointer,tolerance));
  }
  @Override public boolean onTouchEvent(MotionEvent e){
   int action=e.getActionMasked();
   if(action==MotionEvent.ACTION_DOWN){stopAll();downX=e.getX();downY=e.getY();dragged=false;getParent().requestDisallowInterceptTouchEvent(true);sample(e.getX(),e.getY());}
   else if(action==MotionEvent.ACTION_MOVE){dragged|=Math.hypot(e.getX()-downX,e.getY()-downY)>dp(8);sample(e.getX(),e.getY());}
   else{audio.stop();touchMap.reset();previousFeedback=null;getParent().requestDisallowInterceptTouchEvent(false);if(action==MotionEvent.ACTION_UP&&!dragged)performClick();}
   return true;
  }
  @Override public boolean onHoverEvent(MotionEvent e){
   int action=e.getActionMasked();
   if(action==MotionEvent.ACTION_HOVER_ENTER){touchMap.reset();previousFeedback=null;}
   if(action==MotionEvent.ACTION_HOVER_ENTER||action==MotionEvent.ACTION_HOVER_MOVE)sample(e.getX(),e.getY());
   else if(action==MotionEvent.ACTION_HOVER_EXIT){audio.stop();touchMap.reset();previousFeedback=null;}
   return super.onHoverEvent(e);
  }
  @Override public boolean onKeyDown(int code,KeyEvent e){
   double px=pointer.x,py=pointer.y,step=e.isShiftPressed()?2:10;
   switch(code){
    case KeyEvent.KEYCODE_DPAD_LEFT:px-=step;break;
    case KeyEvent.KEYCODE_DPAD_RIGHT:px+=step;break;
    case KeyEvent.KEYCODE_DPAD_UP:py-=step;break;
    case KeyEvent.KEYCODE_DPAD_DOWN:py+=step;break;
    case KeyEvent.KEYCODE_MOVE_HOME:px=300;py=225;break;
    case KeyEvent.KEYCODE_SPACE:case KeyEvent.KEYCODE_DPAD_CENTER:performClick();return true;
    default:return super.onKeyDown(code,e);
   }
   float s=scale();
   sample((float)(Math.max(0,Math.min(600,px))*s+(getWidth()-600*s)/2),(float)(Math.max(0,Math.min(450,py))*s+(getHeight()-450*s)/2));
   return true;
  }
  @Override public boolean onKeyUp(int code,KeyEvent e){
   if(code>=KeyEvent.KEYCODE_DPAD_UP&&code<=KeyEvent.KEYCODE_DPAD_RIGHT){audio.stop();return true;}
   return super.onKeyUp(code,e);
  }
 }

 @Override protected void onSaveInstanceState(Bundle out){
  super.onSaveInstanceState(out);
  out.putInt("mode",inputMode);
  out.putDouble("legA",triangle.legA);
  out.putDouble("legB",triangle.legB);
  out.putInt("ref",triangle.referenceAngle);
  out.putInt("ori",triangle.orientation);
  out.putInt("quiz",quizQuestion);
 }

 @Override protected void onPause(){stopAll();super.onPause();}
 @Override protected void onDestroy(){
  closed=true;voiceEpoch++;stopAll();
  if(genny!=null)genny.close();
  if(voice!=null)voice.shutdown();
  if(audio!=null)audio.close();
  super.onDestroy();
 }
}
