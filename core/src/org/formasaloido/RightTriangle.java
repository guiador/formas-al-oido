package org.formasaloido;

import java.util.*;

/** Interactive right-triangle geometry and trigonometric ratios, independent of UI frameworks. */
public final class RightTriangle implements SpatialScene {
 public static final int MODE_LEGS=0,MODE_LEG_HYP=1,MODE_ANGLE_HYP=2,MODE_ANGLE_OPP=3,MODE_ANGLE_ADJ=4;
 public static final String[] MODES={
  "Dos catetos (a y b)",
  "Un cateto y la hipotenusa",
  "Ángulo alfa en grados e hipotenusa",
  "Ángulo alfa en grados y cateto opuesto",
  "Ángulo alfa en grados y cateto adyacente"
 };
 public static final String[] ORIENTATIONS={
  "Estándar: ángulo recto abajo izquierda",
  "Reflejado: ángulo recto abajo derecha",
  "Girado 90°: ángulo recto arriba izquierda",
  "Girado 180°: ángulo recto arriba derecha",
  "Apoyado sobre la hipotenusa (ángulo recto arriba)",
  "Hipotenusa arriba (ángulo recto abajo)"
 };
 public static final String[] PRESETS={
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
 };
 public static final String[] RATIOS={"Seno","Coseno","Tangente","Cosecante","Secante","Cotangente"};
 public final double legA,legB,hypotenuse,angleAlpha,angleBeta;
 public final int referenceAngle,orientation;
 public final Geometry.Point vertexC,vertexA,vertexB;

 private RightTriangle(double legA,double legB,double hypotenuse,int referenceAngle,int orientation){
  if(!Double.isFinite(legA)||!Double.isFinite(legB)||!Double.isFinite(hypotenuse)||legA<=0||legB<=0||hypotenuse<=0)
   throw new IllegalArgumentException("Las medidas del triángulo deben ser positivas y finitas.");
  if(Math.max(legA,legB)/Math.min(legA,legB)>50.0)
   throw new IllegalArgumentException("Proporción demasiado extrema para explorar en el lienzo; usa un ángulo entre 2 y 88 grados.");
  this.legA=legA;
  this.legB=legB;
  this.hypotenuse=hypotenuse;
  this.angleAlpha=Math.toDegrees(Math.atan2(legA,legB));
  this.angleBeta=90.0-this.angleAlpha;
  this.referenceAngle=referenceAngle==1?1:0;
  this.orientation=Math.floorMod(orientation,ORIENTATIONS.length);
  double[] rawC,rawA,rawB;
  if(this.orientation==0){rawC=new double[]{0,0};rawA=new double[]{legB,0};rawB=new double[]{0,-legA};}
  else if(this.orientation==1){rawC=new double[]{0,0};rawA=new double[]{-legB,0};rawB=new double[]{0,-legA};}
  else if(this.orientation==2){rawC=new double[]{0,0};rawA=new double[]{legB,0};rawB=new double[]{0,legA};}
  else if(this.orientation==3){rawC=new double[]{0,0};rawA=new double[]{-legB,0};rawB=new double[]{0,legA};}
  else if(this.orientation==4){
   double hx=legB*legB/hypotenuse,hy=legA*legB/hypotenuse;
   rawA=new double[]{0,0};rawB=new double[]{hypotenuse,0};rawC=new double[]{hx,-hy};
  }else{
   double hx=legB*legB/hypotenuse,hy=legA*legB/hypotenuse;
   rawA=new double[]{0,0};rawB=new double[]{hypotenuse,0};rawC=new double[]{hx,hy};
  }
  double minX=Math.min(rawC[0],Math.min(rawA[0],rawB[0]));
  double maxX=Math.max(rawC[0],Math.max(rawA[0],rawB[0]));
  double minY=Math.min(rawC[1],Math.min(rawA[1],rawB[1]));
  double maxY=Math.max(rawC[1],Math.max(rawA[1],rawB[1]));
  double w=Math.max(1e-6,maxX-minX),h=Math.max(1e-6,maxY-minY);
  double scale=Math.min(480.0/w,330.0/h),cx=(minX+maxX)/2.0,cy=(minY+maxY)/2.0;
  this.vertexC=new Geometry.Point(300.0+(rawC[0]-cx)*scale,225.0+(rawC[1]-cy)*scale);
  this.vertexA=new Geometry.Point(300.0+(rawA[0]-cx)*scale,225.0+(rawA[1]-cy)*scale);
  this.vertexB=new Geometry.Point(300.0+(rawB[0]-cx)*scale,225.0+(rawB[1]-cy)*scale);
 }

 public static RightTriangle fromInputs(int mode,double first,double second,int referenceAngle,int orientation){
  if(!Double.isFinite(first)||!Double.isFinite(second)||first<=0||second<=0||first>100000||second>100000)
   throw new IllegalArgumentException("Introduce dos valores positivos menores o iguales a cien mil.");
  double a,b,c;
  switch(mode){
   case MODE_LEGS:
    a=first;b=second;c=Math.hypot(a,b);
    break;
   case MODE_LEG_HYP:
    if(first>=second)throw new IllegalArgumentException("El cateto debe ser estrictamente menor que la hipotenusa.");
    a=first;c=second;b=Math.sqrt(c*c-a*a);
    break;
   case MODE_ANGLE_HYP:
    if(first<1||first>89)throw new IllegalArgumentException("El ángulo agudo debe estar entre 1 y 89 grados.");
    c=second;a=c*Math.sin(Math.toRadians(first));b=c*Math.cos(Math.toRadians(first));
    break;
   case MODE_ANGLE_OPP:
    if(first<1||first>89)throw new IllegalArgumentException("El ángulo agudo debe estar entre 1 y 89 grados.");
    a=second;b=a/Math.tan(Math.toRadians(first));c=a/Math.sin(Math.toRadians(first));
    break;
   case MODE_ANGLE_ADJ:
    if(first<1||first>89)throw new IllegalArgumentException("El ángulo agudo debe estar entre 1 y 89 grados.");
    b=second;a=b*Math.tan(Math.toRadians(first));c=b/Math.cos(Math.toRadians(first));
    break;
   default:
    throw new IllegalArgumentException("Modo de construcción no válido.");
  }
  return new RightTriangle(a,b,c,referenceAngle,orientation);
 }

 public static RightTriangle preset(int index,int referenceAngle,int orientation){
  switch(Math.floorMod(index,PRESETS.length)){
   case 0:return fromInputs(MODE_LEGS,3,4,referenceAngle,orientation);
   case 1:return fromInputs(MODE_ANGLE_HYP,30,10,referenceAngle,orientation);
   case 2:return fromInputs(MODE_LEGS,5,5,referenceAngle,orientation);
   case 3:return fromInputs(MODE_LEGS,6,8,referenceAngle,orientation);
   case 4:return fromInputs(MODE_LEGS,5,12,referenceAngle,orientation);
   case 5:return fromInputs(MODE_ANGLE_HYP,60,8,referenceAngle,orientation);
   case 6:return fromInputs(MODE_LEGS,8,15,referenceAngle,orientation);
   case 7:return fromInputs(MODE_LEGS,7,24,referenceAngle,orientation);
   case 8:return fromInputs(MODE_ANGLE_HYP,15,10,referenceAngle,orientation);
   default:return fromInputs(MODE_ANGLE_HYP,75,10,referenceAngle,orientation);
  }
 }

 public RightTriangle withReference(int nextRef){return new RightTriangle(legA,legB,hypotenuse,nextRef,orientation);}
 public RightTriangle withOrientation(int nextOrientation){return new RightTriangle(legA,legB,hypotenuse,referenceAngle,nextOrientation);}

 public double oppositeLength(){return referenceAngle==0?legA:legB;}
 public double adjacentLength(){return referenceAngle==0?legB:legA;}
 public double referenceDegrees(){return referenceAngle==0?angleAlpha:angleBeta;}
 public double otherDegrees(){return referenceAngle==0?angleBeta:angleAlpha;}
 public String referenceName(){return referenceAngle==0?"alfa":"beta";}
 public String otherName(){return referenceAngle==0?"beta":"alfa";}
 public Geometry.Point referenceVertex(){return referenceAngle==0?vertexA:vertexB;}
 public Geometry.Point otherVertex(){return referenceAngle==0?vertexB:vertexA;}

 public Geometry.Point[] sideEndpoints(int role){
  if(role==0)return referenceAngle==0?new Geometry.Point[]{vertexC,vertexB}:new Geometry.Point[]{vertexC,vertexA};
  if(role==1)return referenceAngle==0?new Geometry.Point[]{vertexC,vertexA}:new Geometry.Point[]{vertexC,vertexB};
  if(role==2)return new Geometry.Point[]{vertexA,vertexB};
  throw new IllegalArgumentException("Lado no válido.");
 }

 public List<Geometry.Point> rightAngleMark(){
  double dA=vertexC.distance(vertexA),dB=vertexC.distance(vertexB);
  double size=Math.min(26.0,0.22*Math.min(dA,dB));
  double uxA=(vertexA.x-vertexC.x)/dA,uyA=(vertexA.y-vertexC.y)/dA;
  double uxB=(vertexB.x-vertexC.x)/dB,uyB=(vertexB.y-vertexC.y)/dB;
  Geometry.Point p1=new Geometry.Point(vertexC.x+uxA*size,vertexC.y+uyA*size);
  Geometry.Point p2=new Geometry.Point(vertexC.x+uxA*size+uxB*size,vertexC.y+uyA*size+uyB*size);
  Geometry.Point p3=new Geometry.Point(vertexC.x+uxB*size,vertexC.y+uyB*size);
  return Arrays.asList(p1,p2,p3);
 }

 public Geometry geometry(){
  Geometry.Point[] opp=sideEndpoints(0),adj=sideEndpoints(1),hyp=sideEndpoints(2);
  List<Geometry.Shape> shapes=new ArrayList<>();
  shapes.add(new Geometry.Shape(Arrays.asList(opp[0],opp[1]),false,false,4));
  shapes.add(new Geometry.Shape(Arrays.asList(adj[0],adj[1]),false,false,4));
  shapes.add(new Geometry.Shape(Arrays.asList(hyp[0],hyp[1]),false,false,4));
  shapes.add(new Geometry.Shape(rightAngleMark(),false,false,2));
  return new Geometry(0,shapes);
 }

 public Geometry closedGeometry(){
  List<Geometry.Shape> shapes=new ArrayList<>();
  shapes.add(new Geometry.Shape(Arrays.asList(vertexC,vertexA,vertexB),true,false,4));
  shapes.add(new Geometry.Shape(rightAngleMark(),false,false,2));
  return new Geometry(0,shapes);
 }

 public double ratioValue(int ratio){
  switch(ratio){
   case 0:return oppositeLength()/hypotenuse;
   case 1:return adjacentLength()/hypotenuse;
   case 2:return oppositeLength()/adjacentLength();
   case 3:return hypotenuse/oppositeLength();
   case 4:return hypotenuse/adjacentLength();
   case 5:return adjacentLength()/oppositeLength();
   default:throw new IllegalArgumentException("Razón trigonométrica no válida.");
  }
 }

 public int[] ratioSides(int ratio){
  switch(ratio){
   case 0:return new int[]{0,2};
   case 1:return new int[]{1,2};
   case 2:return new int[]{0,1};
   case 3:return new int[]{2,0};
   case 4:return new int[]{2,1};
   case 5:return new int[]{1,0};
   default:throw new IllegalArgumentException("Razón trigonométrica no válida.");
  }
 }

 private static String fmt(double v){
  double rounded=Math.round(v*10000.0)/10000.0;
  if(Math.abs(rounded-Math.rint(rounded))<1e-6)return Long.toString(Math.round(rounded));
  String s=String.format(Locale.ROOT,"%.4f",rounded).replaceAll("0+$","").replaceAll("\\.$","");
  return s.replace('.',',');
 }

 private static String sideName(int role){
  return role==0?"cateto opuesto":role==1?"cateto adyacente":"hipotenusa";
 }

 private double sideLength(int role){
  return role==0?oppositeLength():role==1?adjacentLength():hypotenuse;
 }

 public String ratioText(int ratio){
  int[] sides=ratioSides(ratio);
  String numName=sideName(sides[0]),denName=sideName(sides[1]);
  double num=sideLength(sides[0]),den=sideLength(sides[1]),val=ratioValue(ratio);
  return RATIOS[ratio]+" de "+referenceName()+" ("+fmt(referenceDegrees())+" grados): "
   +numName+" sobre "+denName+", es decir "+fmt(num)+" sobre "+fmt(den)
   +", aproximadamente "+fmt(val)+".";
 }

 public String allRatiosText(){
  StringBuilder sb=new StringBuilder();
  for(int i=0;i<RATIOS.length;i++){
   if(i>0)sb.append('\n');
   sb.append(ratioText(i));
  }
  return sb.toString();
 }

 public String pythagorasText(){
  double a=oppositeLength(),b=adjacentLength(),c=hypotenuse;
  return "Teorema de Pitágoras: cateto opuesto al cuadrado más cateto adyacente al cuadrado es igual a hipotenusa al cuadrado. "
   +fmt(a)+" al cuadrado ("+fmt(a*a)+") más "+fmt(b)+" al cuadrado ("+fmt(b*b)+") es "+fmt(a*a+b*b)
   +", y la hipotenusa "+fmt(c)+" al cuadrado es "+fmt(c*c)+".";
 }

 public String sideDescription(int role){
  Geometry.Point[] ep=sideEndpoints(role);
  if(role==0)return "Cateto opuesto a "+referenceName()+": mide "+fmt(oppositeLength())+". Está frente al ángulo "+referenceName()+", entre el ángulo recto ("+Geometry.position(ep[0])+") y "+otherName()+" ("+Geometry.position(ep[1])+").";
  if(role==1)return "Cateto adyacente a "+referenceName()+": mide "+fmt(adjacentLength())+". Toca al ángulo "+referenceName()+", entre el ángulo recto ("+Geometry.position(ep[0])+") y "+referenceName()+" ("+Geometry.position(ep[1])+").";
  if(role==2)return "Hipotenusa: mide "+fmt(hypotenuse)+". Es el lado más largo y está siempre frente al ángulo de 90 grados, entre "+referenceName()+" ("+Geometry.position(referenceVertex())+") y "+otherName()+" ("+Geometry.position(otherVertex())+").";
  throw new IllegalArgumentException("Lado no válido.");
 }

 public String overviewText(){
  return "Triángulo rectángulo en orientación "+ORIENTATIONS[orientation]+". "
   +"Ángulo recto de 90 grados "+Geometry.position(vertexC)+". "
   +"Ángulo de referencia "+referenceName()+" de "+fmt(referenceDegrees())+" grados "+Geometry.position(referenceVertex())+"; "
   +"el otro ángulo agudo "+otherName()+" mide "+fmt(otherDegrees())+" grados "+Geometry.position(otherVertex())+". "
   +"Cateto opuesto a "+referenceName()+": "+fmt(oppositeLength())+". "
   +"Cateto adyacente a "+referenceName()+": "+fmt(adjacentLength())+". "
   +"Hipotenusa: "+fmt(hypotenuse)+". "
   +"Cambiar entre alfa y beta intercambia los catetos sin cambiar la hipotenusa.";
 }

 public String describeAt(Geometry.Point p,double tolerance){
  if(!Double.isFinite(p.x)||!Double.isFinite(p.y))throw new IllegalArgumentException("Posición no válida.");
  if(p.x<0||p.x>600||p.y<0||p.y>450)return "Fuera del lienzo.";
  if(p.x<12||p.x>588||p.y<12||p.y>438)return "Marco del lienzo.";
  double vTol=Math.max(14.0,tolerance);
  if(p.distance(vertexC)<=vTol)return "Vértice del ángulo recto, 90 grados, "+Geometry.position(vertexC)+". De aquí salen ambos catetos; la hipotenusa está enfrente.";
  if(p.distance(referenceVertex())<=vTol)return "Vértice del ángulo de referencia "+referenceName()+", "+fmt(referenceDegrees())+" grados, "+Geometry.position(referenceVertex())+". Aquí se juntan el cateto adyacente y la hipotenusa.";
  if(p.distance(otherVertex())<=vTol)return "Vértice del ángulo agudo "+otherName()+", "+fmt(otherDegrees())+" grados, "+Geometry.position(otherVertex())+". Aquí se juntan el cateto opuesto y la hipotenusa.";
  double best=Double.POSITIVE_INFINITY;int bestRole=-1;
  for(int role=0;role<3;role++){
   Geometry.Point[] ep=sideEndpoints(role);
   double d=Geometry.segmentDistance(p,ep[0],ep[1]);
   if(d<best){best=d;bestRole=role;}
  }
  if(best<=tolerance&&bestRole>=0)return sideDescription(bestRole);
  List<Geometry.Point> mark=rightAngleMark();
  if(Geometry.segmentDistance(p,mark.get(0),mark.get(1))<=tolerance||Geometry.segmentDistance(p,mark.get(1),mark.get(2))<=tolerance)
   return "Marca interior del ángulo recto de 90 grados, junto a "+Geometry.position(vertexC)+".";
  if(Geometry.inside(p,closedGeometry().shapes.get(0)))return "Interior del triángulo rectángulo.";
  return "Espacio exterior alrededor del triángulo.";
 }

 public Sound.Program programRightAngle(Sound.Settings s){
  return new Sound.Program(s).pulse(vertexC,880,.14,"corner").silence(.05).pulse(vertexC,1175,.14,"corner").silence(.12).path(rightAngleMark(),false,false);
 }

 public Sound.Program programSide(int role,Sound.Settings s){
  Geometry.Point[] ep=sideEndpoints(role);
  return new Sound.Program(s).path(Arrays.asList(ep[0],ep[1]),false,false);
 }

 public Sound.Program programFull(Sound.Settings s){
  Geometry.Point adjEnd=referenceVertex(),oppEnd=otherVertex();
  Sound.Program p=new Sound.Program(s);
  p.pulse(vertexC,880,.12,"start").silence(.04).pulse(vertexC,1175,.12,"corner").silence(.1);
  p.move(vertexC,adjEnd).marker(adjEnd,"corner").silence(s.pause);
  p.move(adjEnd,oppEnd).marker(oppEnd,"corner").silence(s.pause);
  p.move(oppEnd,vertexC).silence(.04).marker(vertexC,"closed");
  return p;
 }

 public Sound.Program programCompareSides(Sound.Settings s){
  Sound.Program p=new Sound.Program(s);
  p.append(programSide(0,s)).silence(.55).append(programSide(1,s)).silence(.55).append(programSide(2,s));
  return p;
 }

 public Sound.Program programRatio(int ratio,Sound.Settings s){
  int[] sides=ratioSides(ratio);
  return new Sound.Program(s).append(programSide(sides[0],s)).silence(.6).append(programSide(sides[1],s));
 }

 public static String quizQuestion(int questionIndex,String refName){
  switch(Math.floorMod(questionIndex,3)){
   case 0:return "¿Cuál de los tres lados es la hipotenusa (opuesta al ángulo de 90 grados)?";
   case 1:return "¿Cuál de los tres lados es el cateto opuesto al ángulo "+refName+"?";
   default:return "¿Cuál de los tres lados es el cateto adyacente al ángulo "+refName+"?";
  }
 }

 public boolean isQuizCorrect(int questionIndex,int chosenSide){
  int expected=Math.floorMod(questionIndex,3)==0?2:Math.floorMod(questionIndex,3)==1?0:1;
  return chosenSide==expected;
 }

 public String evaluateQuiz(int questionIndex,int chosenSide){
  int q=Math.floorMod(questionIndex,3);
  int expected=q==0?2:q==1?0:1;
  if(chosenSide==expected)return "Correcto. "+sideDescription(expected);
  return "No corresponde a ese papel. Elegiste "+sideName(chosenSide)+", pero se pedía "+sideName(expected)+". "+sideDescription(expected);
 }

 private static Map<String,Object> pt(Geometry.Point p){
  return Json.object("x",Math.round(p.x*10.0)/10.0,"y",Math.round(p.y*10.0)/10.0);
 }

 public Map<String,Object> data(){
  List<String> ratioList=new ArrayList<>();
  for(int i=0;i<RATIOS.length;i++)ratioList.add(ratioText(i));
  List<String> sideList=Arrays.asList(sideDescription(0),sideDescription(1),sideDescription(2));
  List<Map<String,Object>> markPts=new ArrayList<>();
  for(Geometry.Point p:rightAngleMark())markPts.add(pt(p));
  Geometry.Point[] opp=sideEndpoints(0),adj=sideEndpoints(1),hyp=sideEndpoints(2);
  Map<String,Object> out=new LinkedHashMap<>();
  out.put("legA",legA);out.put("legB",legB);out.put("hypotenuse",hypotenuse);
  out.put("opposite",oppositeLength());out.put("adjacent",adjacentLength());
  out.put("oppositeLabel",fmt(oppositeLength()));out.put("adjacentLabel",fmt(adjacentLength()));out.put("hypotenuseLabel",fmt(hypotenuse));
  out.put("angleAlpha",angleAlpha);out.put("angleBeta",angleBeta);
  out.put("referenceAngle",referenceAngle);out.put("referenceName",referenceName());
  out.put("otherName",otherName());
  out.put("referenceDegrees",fmt(referenceDegrees()));out.put("otherDegrees",fmt(otherDegrees()));
  out.put("orientation",orientation);
  out.put("overview",overviewText());
  out.put("pythagoras",pythagorasText());
  out.put("ratios",ratioList);
  out.put("sides",sideList);
  out.put("vertexC",pt(vertexC));out.put("vertexA",pt(vertexA));out.put("vertexB",pt(vertexB));
  out.put("refVertex",pt(referenceVertex()));out.put("otherVertex",pt(otherVertex()));
  out.put("oppMid",pt(new Geometry.Point((opp[0].x+opp[1].x)/2.0,(opp[0].y+opp[1].y)/2.0)));
  out.put("adjMid",pt(new Geometry.Point((adj[0].x+adj[1].x)/2.0,(adj[0].y+adj[1].y)/2.0)));
  out.put("hypMid",pt(new Geometry.Point((hyp[0].x+hyp[1].x)/2.0,(hyp[0].y+hyp[1].y)/2.0)));
  out.put("rightMark",markPts);
  return out;
 }

 @Override public String sceneId(){return "trig";}
 @Override public String title(){return "Triángulo rectángulo ("+ORIENTATIONS[orientation]+")";}
 @Override public String overview(){return overviewText();}
 @Override public List<SpatialScene.Overlay> overlays(){
  Geometry.Point[] opp=sideEndpoints(0),adj=sideEndpoints(1),hyp=sideEndpoints(2);
  List<SpatialScene.Overlay> list=new ArrayList<>();
  list.add(new SpatialScene.Overlay("segment","Cateto opuesto","opposite",false,false,Arrays.asList(opp[0],opp[1])));
  list.add(new SpatialScene.Overlay("segment","Cateto adyacente","adjacent",false,false,Arrays.asList(adj[0],adj[1])));
  list.add(new SpatialScene.Overlay("segment","Hipotenusa","hypotenuse",false,false,Arrays.asList(hyp[0],hyp[1])));
  list.add(new SpatialScene.Overlay("marker","Ángulo recto 90°","right_angle",false,false,rightAngleMark()));
  list.add(new SpatialScene.Overlay("point",referenceName(),"reference",false,false,Collections.singletonList(referenceVertex())));
  return Collections.unmodifiableList(list);
 }

 public String json(){return Json.write(data());}
}
