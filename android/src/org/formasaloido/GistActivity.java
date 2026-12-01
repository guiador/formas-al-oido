package org.formasaloido;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.media.*;
import android.net.Uri;
import android.os.*;
import android.speech.tts.TextToSpeech;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;

/** First-glance visual layout inspector for Android ("Vistazo"). */
public final class GistActivity extends Activity {
 private static final int BG=0xFF0B0E14,CARD=0xFF151C26,ACCENT=0xFF38BDF8,CYAN=0xFF22D3EE,AMBER=0xFFF59E0B,CORAL=0xFFFB7185,INK=0xFFF8FAFC,MUTED=0xFF94A3B8;
 private static final int REQ_OPEN_IMAGE=401;

 private final Sound.Settings sound=new Sound.Settings();
 private final TouchMap map=new TouchMap();
 private AudioEngine audio;
 private GennySpeech genny;
 private TextToSpeech tts;
 private boolean ttsReady=false;
 private boolean speechEnabled=true,fullscreen=false;
 private float voiceRate=1.05f;
 private int squint=1,layer=0,demoIndex=0;
 private int[] currentPixels;
 private int currentW=0,currentH=0;
 private Bitmap previewBitmap;
 private VisualGist.Result result;
 private Geometry activeGeometry=new Geometry(0,Collections.<Geometry.Shape>emptyList());
 private Geometry.Point cursor=new Geometry.Point(300,225);
 private String lastHapticTag="";
 private long lastSpeakMs=0;
 private String lastSpokenHover="";

 private TextView status,summaryBox;
 private GistCanvas canvas;
 private ScrollView scroll;
 private Button fullBtn;
 private Spinner squintSpin,layerSpin,demoSpin;
 private final ExecutorService worker=Executors.newSingleThreadExecutor();
 private final Handler handler=new Handler(Looper.getMainLooper());
 private volatile boolean destroyed=false;

 @Override protected void onCreate(Bundle savedState){
  super.onCreate(savedState);
  setVolumeControlStream(AudioManager.STREAM_MUSIC);
  loadPreferences();
  audio=new AudioEngine(this,sound);
  genny=new GennySpeech(this);
  tts=new TextToSpeech(this,statusCode->{
   if(statusCode==TextToSpeech.SUCCESS){
    tts.setLanguage(new Locale("es","ES"));
    ttsReady=true;
   }
  });

  LinearLayout root=new LinearLayout(this);
  root.setOrientation(LinearLayout.VERTICAL);
  root.setBackgroundColor(BG);
  root.setPadding(dp(14),dp(10),dp(14),dp(10));

  TextView title=new TextView(this);
  title.setText("PRIMER VISTAZO · Estructura, simetría y espacios negativos");
  title.setTextSize(15);
  title.setTextColor(ACCENT);
  root.addView(title);

  status=new TextView(this);
  status.setTextSize(16);
  status.setTextColor(INK);
  status.setPadding(0,dp(4),0,dp(4));
  status.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
  root.addView(status);

  fullBtn=new Button(this);
  fullBtn.setText("Pantalla completa en lienzo");
  fullBtn.setMinHeight(dp(46));
  fullBtn.setOnClickListener(v->toggleFullscreen());
  root.addView(fullBtn);

  canvas=new GistCanvas(this);
  root.addView(canvas,new LinearLayout.LayoutParams(-1,0,1.1f));

  scroll=new ScrollView(this);
  LinearLayout controls=new LinearLayout(this);
  controls.setOrientation(LinearLayout.VERTICAL);
  controls.setPadding(0,dp(6),0,dp(12));
  scroll.addView(controls);
  root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1.3f));
  setContentView(root);

  summaryBox=addLabel(controls,"Cargando primer vistazo…",15,CYAN);
  addButton(controls,"Escuchar primer vistazo (resumen y barrido)",()->{
   stopAudioAndVoice();
   if(result==null)return;
   audio.play(result.programQuickGlance(sound),null);
   say(result.overview);
  });
  addButton(controls,"Escuchar simetría horizontal y vertical",()->{
   stopAudioAndVoice();
   if(result==null)return;
   audio.play(result.programSymmetry(sound),null);
   say("Simetría horizontal "+Math.round(result.horizontalSymmetry)+" %, vertical "+Math.round(result.verticalSymmetry)+" %. Ortogonalidad "+Math.round(result.orthogonalityScore)+" %.");
  });
  addButton(controls,"Reproducir capa activa ("+VisualGist.LAYERS[layer]+")",()->{
   stopAudioAndVoice();
   if(result==null)return;
   audio.play(result.programLayer(layer,sound),null);
   say("Reproduciendo "+VisualGist.LAYERS[layer]+": "+result.shapesForLayer(layer).size()+" elementos.");
  });
  addButton(controls,"Dónde está el puntero",()->{
   if(result!=null)say(result.describeAt(cursor,18));
  });
  addButton(controls,"Detener sonido y voz",this::stopAudioAndVoice);

  demoSpin=addSelect(controls,"Plano sintético de prueba",VisualGist.DEMOS,demoIndex,n->{
   demoIndex=n;
   loadDemo(n,false);
  });
  addButton(controls,"Recargar ejemplo seleccionado",()->loadDemo(demoIndex,true));
  addButton(controls,"Importar imagen o captura de esquema",()->{
   stopAudioAndVoice();
   Intent intent=new Intent(Intent.ACTION_OPEN_DOCUMENT);
   intent.setType("image/*");
   intent.addCategory(Intent.CATEGORY_OPENABLE);
   startActivityForResult(intent,REQ_OPEN_IMAGE);
  });
  addButton(controls,"Usar última imagen de la pestaña Imagen",()->{
   File f=AndroidShell.activeImageFile(this);
   if(f.isFile())loadImageUri(Uri.fromFile(f));
   else say("Todavía no hay una imagen guardada desde la pestaña Imagen.");
  });
  addButton(controls,"Abrir foto o documento real incluido (galería sin conexión)",()->AndroidShell.showGalleryDialog(this,n->{
   stopAudioAndVoice();
   say("Analizando imagen de galería…");
   worker.execute(()->{
    try{
     Bitmap bmp=AndroidShell.decodeGalleryAsset(this,n);
     int w=bmp.getWidth(),h=bmp.getHeight();
     int[] px=new int[w*h];
     bmp.getPixels(px,0,w,0,0,w,h);
     VisualGist.Result r=VisualGist.analyze(px,w,h,squint);
     handler.post(()->{
      if(destroyed){bmp.recycle();return;}
      if(previewBitmap!=null)previewBitmap.recycle();
      previewBitmap=bmp;
      currentPixels=px;currentW=w;currentH=h;
      applyResult(r,ObservationCatalog.GALLERY_TITLES[n]+". "+r.overview);
     });
    }catch(Exception e){
     handler.post(()->{if(!destroyed)say("No se pudo abrir la galería: "+e.getMessage());});
    }
   });
  }));

  squintSpin=addSelect(controls,"Escala visual (entrecerrar los ojos)",VisualGist.SQUINT_LEVELS,squint,n->{
   if(squint==n)return;
   squint=n;
   reanalyzeCurrent();
  });
  layerSpin=addSelect(controls,"Capa para explorar en el lienzo",VisualGist.LAYERS,layer,n->{
   layer=n;
   refreshActiveGeometry();
   canvas.invalidate();
   if(result!=null)say("Capa activa: "+VisualGist.LAYERS[layer]+" ("+result.shapesForLayer(layer).size()+" elementos).");
  });

  addButton(controls,"Resumen de estructura y canales blancos",()->{
   if(result!=null)say(result.layoutStructure);
  });
  addButton(controls,"Listar masas agrupadas",()->{
   if(result!=null)say(result.shapesReport(false));
  });
  addButton(controls,"Listar espacios negativos y huecos",()->{
   if(result!=null)say(result.shapesReport(true));
  });
  addButton(controls,"Listar anomalías, deformaciones y márgenes",()->{
   if(result!=null)say(result.anomaliesReport());
  });
  addLabel(controls,"Exploración estructural sin reconocimiento de texto (sin OCR): agrupa bloques por contraste, huecos internos, simetría y desalineaciones.",14,MUTED);
  addButton(controls,"Volver al menú principal",this::finish);

  File cached=AndroidShell.activeImageFile(this);
  if(getIntent().getBooleanExtra("useActiveImage",false)&&cached.isFile()){
   loadDemo(0,false);
   loadImageUri(Uri.fromFile(cached));
  }else{
   loadDemo(0,true);
  }
 }

 private void loadPreferences(){
  AndroidShell.loadSoundSettings(this,sound);
  SharedPreferences p=getSharedPreferences("preferences",MODE_PRIVATE);
  speechEnabled=p.getBoolean("speech",true);
  voiceRate=p.getFloat("voiceRate",1.05f);
 }

 private void loadDemo(int idx,boolean announce){
  stopAudioAndVoice();
  currentPixels=null;
  currentW=0;currentH=0;
  if(previewBitmap!=null){previewBitmap.recycle();previewBitmap=null;}
  VisualGist.Result r=VisualGist.demo(idx,squint);
  applyResult(r,announce?(VisualGist.DEMOS[idx]+". "+r.overview):null);
 }

 private void reanalyzeCurrent(){
  stopAudioAndVoice();
  if(currentPixels!=null&&currentW>0&&currentH>0){
   final int[] px=currentPixels;
   final int w=currentW,h=currentH,sq=squint;
   say("Reagrupando plano…");
   worker.execute(()->{
    VisualGist.Result r=VisualGist.analyze(px,w,h,sq);
    handler.post(()->{
     if(!destroyed)applyResult(r,r.overview);
    });
   });
  }else{
   loadDemo(demoIndex,true);
  }
 }

 private void loadImageUri(Uri uri){
  stopAudioAndVoice();
  say("Analizando estructura visual…");
  worker.execute(()->{
   try{
    Bitmap bmp=ImageImport.decode(getContentResolver(),uri);
    int w=bmp.getWidth(),h=bmp.getHeight();
    int[] px=new int[w*h];
    bmp.getPixels(px,0,w,0,0,w,h);
    VisualGist.Result r=VisualGist.analyze(px,w,h,squint);
    handler.post(()->{
     if(destroyed){bmp.recycle();return;}
     if(previewBitmap!=null)previewBitmap.recycle();
     previewBitmap=bmp;
     currentPixels=px;
     currentW=w;currentH=h;
     applyResult(r,r.overview);
    });
   }catch(Exception e){
    handler.post(()->{
     if(!destroyed)say("No se pudo analizar la imagen: "+(e.getMessage()==null?e.getClass().getSimpleName():e.getMessage()));
    });
   }
  });
 }

 private void applyResult(VisualGist.Result r,String spoken){
  this.result=r;
  refreshActiveGeometry();
  summaryBox.setText(r.overview+"\n"+r.anomaliesSummary);
  canvas.invalidate();
  if(spoken!=null)say(spoken);
 }

 private void refreshActiveGeometry(){
  activeGeometry=result==null?new Geometry(0,Collections.<Geometry.Shape>emptyList()):result.layerGeometry(layer);
  map.reset();
 }

 private void toggleFullscreen(){
  fullscreen=!fullscreen;
  scroll.setVisibility(fullscreen?View.GONE:View.VISIBLE);
  fullBtn.setText(fullscreen?"Mostrar controles":"Pantalla completa en lienzo");
  say(fullscreen?"Lienzo ampliado en pantalla completa.":"Controles visibles.");
 }

 private void stopAudioAndVoice(){
  if(audio!=null)audio.stop();
  if(genny!=null)genny.stop();
  if(tts!=null)tts.stop();
  map.reset();
 }

 private void say(String msg){
  status.setText(msg);
  status.announceForAccessibility(msg);
  if(!speechEnabled||msg==null||msg.trim().isEmpty())return;
  if(genny!=null)genny.speak(msg,voiceRate,null,()->handler.post(()->{
   if(!destroyed&&ttsReady&&tts!=null){
    tts.setSpeechRate(voiceRate);
    tts.speak(msg,TextToSpeech.QUEUE_FLUSH,null,"gist-"+SystemClock.uptimeMillis());
   }
  }));
 }

 private void handleTouchAt(double x,double y,boolean speakFeature){
  if(result==null)return;
  if(x<0||x>600||y<0||y>450){
   audio.stop();
   return;
  }
  cursor=new Geometry.Point(Math.max(0,Math.min(600,x)),Math.max(0,Math.min(450,y)));
  TouchMap.Feedback fb=map.sample(activeGeometry,cursor,0,0,18,true);
  if("silent".equals(fb.kind))audio.stop();
  else audio.touch(fb.position,fb.kind);
  String desc=result.describeAt(cursor,16);
  String tag=desc.startsWith("Borde de anomal")?"anom":desc.startsWith("Borde de espacio")?"neg":desc.startsWith("Borde de masa")?"pos":"";
  if(!tag.isEmpty()&&!tag.equals(lastHapticTag)){
   AndroidShell.vibrate(this,tag.equals("anom")?45:22);
  }
  lastHapticTag=tag;
  long now=SystemClock.uptimeMillis();
  if(speakFeature||(now-lastSpeakMs>1100&&!desc.equals(lastSpokenHover))){
   lastSpeakMs=now;
   lastSpokenHover=desc;
   say(desc);
  }else{
   status.setText(desc);
  }
  canvas.invalidate();
 }

 @Override protected void onActivityResult(int req,int res,Intent data){
  super.onActivityResult(req,res,data);
  if(req==REQ_OPEN_IMAGE&&res==RESULT_OK&&data!=null&&data.getData()!=null){
   loadImageUri(data.getData());
  }
 }

 @Override protected void onDestroy(){
  destroyed=true;
  worker.shutdownNow();
  if(audio!=null)audio.close();
  if(genny!=null)genny.close();
  if(tts!=null){tts.stop();tts.shutdown();}
  if(previewBitmap!=null){previewBitmap.recycle();previewBitmap=null;}
  super.onDestroy();
 }

 private int dp(int d){return Math.round(d*getResources().getDisplayMetrics().density);}

 private TextView addLabel(LinearLayout parent,String txt,int sp,int color){
  TextView v=new TextView(this);
  v.setText(txt);
  v.setTextSize(sp);
  v.setTextColor(color);
  v.setPadding(0,dp(6),0,dp(6));
  parent.addView(v);
  return v;
 }

 private void addButton(LinearLayout parent,String label,Runnable action){
  Button b=new Button(this);
  b.setText(label);
  b.setMinHeight(dp(50));
  b.setOnClickListener(v->{
   try{action.run();}catch(Exception e){say("No se pudo completar: "+e.getMessage());}
  });
  parent.addView(b);
 }

 private Spinner addSelect(LinearLayout parent,String name,String[] values,int selected,final java.util.function.IntConsumer onSelect){
  addLabel(parent,name,15,INK);
  Spinner sp=new Spinner(this);
  sp.setContentDescription(name);
  ArrayAdapter<String> ad=new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,values);
  sp.setAdapter(ad);
  sp.setSelection(selected);
  sp.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){
   boolean first=true;
   @Override public void onItemSelected(AdapterView<?> p,View v,int pos,long id){
    if(first){first=false;return;}
    onSelect.accept(pos);
   }
   @Override public void onNothingSelected(AdapterView<?> p){}
  });
  parent.addView(sp);
  return sp;
 }

 private final class GistCanvas extends View {
  private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
  private final DashPathEffect dash=new DashPathEffect(new float[]{10,8},0);

  GistCanvas(Context c){
   super(c);
   setFocusable(true);
   setFocusableInTouchMode(true);
   setBackgroundColor(CARD);
   setContentDescription("Lienzo táctil de primer vistazo. Desliza para escuchar bloques agrupados, espacios negativos y anomalías; usa flechas para mover el puntero.");
  }

  private RectF viewport(){
   return AndroidShell.viewport(getWidth(),getHeight(),dp(6));
  }

  private float sx(RectF v,double x){return v.left+(float)(x*v.width()/600.0);}
  private float sy(RectF v,double y){return v.top+(float)(y*v.height()/450.0);}

  @Override protected void onDraw(Canvas c){
   super.onDraw(c);
   RectF v=viewport();
   if(previewBitmap!=null&&!previewBitmap.isRecycled()){
    double scale=Math.min(568.0/previewBitmap.getWidth(),418.0/previewBitmap.getHeight());
    float bw=(float)(previewBitmap.getWidth()*scale*v.width()/600.0);
    float bh=(float)(previewBitmap.getHeight()*scale*v.height()/450.0);
    float bl=v.left+(v.width()-bw)/2f,bt=v.top+(v.height()-bh)/2f;
    paint.setAlpha(70);
    c.drawBitmap(previewBitmap,null,new RectF(bl,bt,bl+bw,bt+bh),paint);
    paint.setAlpha(255);
   }
   paint.setStyle(Paint.Style.STROKE);
   paint.setStrokeWidth(2.5f);
   paint.setColor(0xFF475569);
   paint.setPathEffect(null);
   c.drawRect(v,paint);

   if(result!=null){
    paint.setColor(0x6622D3EE);
    paint.setPathEffect(dash);
    for(double vx:result.verticalChannelPositions){
     float px=sx(v,vx);
     c.drawLine(px,v.top,px,v.bottom,paint);
    }
    for(double hy:result.horizontalChannelPositions){
     float py=sy(v,hy);
     c.drawLine(v.left,py,v.right,py,paint);
    }
    paint.setPathEffect(null);

    drawShapeList(c,v,result.positiveShapes,CYAN,layer==0?4.5f:2.0f,false);
    drawShapeList(c,v,result.negativeShapes,AMBER,layer==1?4.5f:2.2f,true);
    drawShapeList(c,v,result.anomalies,CORAL,5.0f,false);

    float cmx=sx(v,result.centerMassX),cmy=sy(v,result.centerMassY);
    paint.setColor(0xFFE2E8F0);
    paint.setStrokeWidth(3f);
    c.drawCircle(cmx,cmy,9f,paint);
   }

   float cx=sx(v,cursor.x),cy=sy(v,cursor.y);
   paint.setColor(Color.WHITE);
   paint.setStrokeWidth(3f);
   paint.setPathEffect(null);
   c.drawLine(cx-12,cy,cx+12,cy,paint);
   c.drawLine(cx,cy-12,cx,cy+12,paint);
  }

  private void drawShapeList(Canvas c,RectF v,List<VisualGist.ShapeInfo> list,int color,float stroke,boolean dashed){
   paint.setStyle(Paint.Style.STROKE);
   paint.setColor(color);
   paint.setStrokeWidth(stroke);
   paint.setPathEffect(dashed?dash:null);
   for(VisualGist.ShapeInfo sh:list){
    List<Geometry.Point> pts=sh.contour;
    if(pts.size()<2)continue;
    Path path=new Path();
    path.moveTo(sx(v,pts.get(0).x),sy(v,pts.get(0).y));
    for(int i=1;i<pts.size();i++)path.lineTo(sx(v,pts.get(i).x),sy(v,pts.get(i).y));
    path.close();
    c.drawPath(path,paint);
   }
   paint.setPathEffect(null);
  }

  @Override public boolean onTouchEvent(MotionEvent e){
   int a=e.getActionMasked();
   if(a==MotionEvent.ACTION_DOWN||a==MotionEvent.ACTION_MOVE){
    getParent().requestDisallowInterceptTouchEvent(true);
    RectF v=viewport();
    double gx=(e.getX()-v.left)*600.0/Math.max(1f,v.width());
    double gy=(e.getY()-v.top)*450.0/Math.max(1f,v.height());
    handleTouchAt(gx,gy,a==MotionEvent.ACTION_DOWN);
    return true;
   }
   if(a==MotionEvent.ACTION_UP||a==MotionEvent.ACTION_CANCEL){
    if(audio!=null)audio.stop();
    map.reset();
    lastHapticTag="";
    return true;
   }
   return super.onTouchEvent(e);
  }

  @Override public boolean onHoverEvent(MotionEvent e){
   int a=e.getActionMasked();
   if(a==MotionEvent.ACTION_HOVER_ENTER||a==MotionEvent.ACTION_HOVER_MOVE){
    RectF v=viewport();
    double gx=(e.getX()-v.left)*600.0/Math.max(1f,v.width());
    double gy=(e.getY()-v.top)*450.0/Math.max(1f,v.height());
    handleTouchAt(gx,gy,a==MotionEvent.ACTION_HOVER_ENTER);
    return true;
   }
   if(a==MotionEvent.ACTION_HOVER_EXIT){
    if(audio!=null)audio.stop();
    map.reset();
    return true;
   }
   return super.onHoverEvent(e);
  }

  @Override public boolean onKeyDown(int keyCode,KeyEvent e){
   double step=18.0;
   if(keyCode==KeyEvent.KEYCODE_DPAD_LEFT){handleTouchAt(Math.max(0,cursor.x-step),cursor.y,true);return true;}
   if(keyCode==KeyEvent.KEYCODE_DPAD_RIGHT){handleTouchAt(Math.min(600,cursor.x+step),cursor.y,true);return true;}
   if(keyCode==KeyEvent.KEYCODE_DPAD_UP){handleTouchAt(cursor.x,Math.max(0,cursor.y-step),true);return true;}
   if(keyCode==KeyEvent.KEYCODE_DPAD_DOWN){handleTouchAt(cursor.x,Math.min(450,cursor.y+step),true);return true;}
   if(keyCode==KeyEvent.KEYCODE_ENTER||keyCode==KeyEvent.KEYCODE_DPAD_CENTER||keyCode==KeyEvent.KEYCODE_SPACE){
    handleTouchAt(cursor.x,cursor.y,true);
    return true;
   }
   return super.onKeyDown(keyCode,e);
  }
 }
}
