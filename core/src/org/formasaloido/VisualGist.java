package org.formasaloido;

import java.util.*;

/** First-glance ("entrecerrar los ojos") visual structure analyzer without OCR or AI. */
public final class VisualGist {
 public static final String[] SQUINT_LEVELS={
  "Fino (detalles y huecos pequeños)",
  "Bloques (párrafos, nodos y cajas)",
  "Macro (columnas y grandes masas)"
 };
 public static final String[] LAYERS={
  "Masas agrupadas",
  "Espacios negativos",
  "Anomalías y desalineaciones"
 };
 public static final String[] DEMOS={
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
 };

 public static final class ShapeInfo {
  public final boolean negative;
  public final boolean anomaly;
  public final String kind;
  public final String detail;
  public final double cx,cy,minX,minY,maxX,maxY;
  public final double areaFraction,fillRatio,circularity,orthogonality;
  public final int vertexCount;
  public final List<Geometry.Point> contour;

  ShapeInfo(boolean negative,boolean anomaly,String kind,String detail,double cx,double cy,double minX,double minY,double maxX,double maxY,double areaFraction,double fillRatio,double circularity,double orthogonality,int vertexCount,List<Geometry.Point> contour){
   this.negative=negative;
   this.anomaly=anomaly;
   this.kind=kind;
   this.detail=detail;
   this.cx=cx;
   this.cy=cy;
   this.minX=minX;
   this.minY=minY;
   this.maxX=maxX;
   this.maxY=maxY;
   this.areaFraction=areaFraction;
   this.fillRatio=fillRatio;
   this.circularity=circularity;
   this.orthogonality=orthogonality;
   this.vertexCount=vertexCount;
   this.contour=Collections.unmodifiableList(new ArrayList<>(contour));
  }

  public Geometry.Shape toGeometryShape(){
   boolean curve=kind.contains("circunferencia")||kind.contains("óvalo")||kind.contains("circular")||kind.contains("ovalado");
   return new Geometry.Shape(contour,true,curve,anomaly?4:3,negative);
  }

  public Map<String,Object> toMap(){
   List<Map<String,Object>> pts=new ArrayList<>();
   for(Geometry.Point p:contour)pts.add(pt(p));
   Map<String,Object> m=new LinkedHashMap<>();
   m.put("negative",negative);
   m.put("anomaly",anomaly);
   m.put("kind",kind);
   m.put("detail",detail);
   m.put("cx",round1(cx));
   m.put("cy",round1(cy));
   m.put("minX",round1(minX));
   m.put("minY",round1(minY));
   m.put("maxX",round1(maxX));
   m.put("maxY",round1(maxY));
   m.put("areaPercent",round1(areaFraction*100.0));
   m.put("fillRatio",round2(fillRatio));
   m.put("circularity",round2(circularity));
   m.put("orthogonality",round1(orthogonality*100.0));
   m.put("vertexCount",vertexCount);
   m.put("contour",pts);
   return m;
  }
 }

 public static final class Result implements SpatialScene {
  public final int sourceWidth,sourceHeight,squintLevel;
  public final double squintRadiusPx;
  public final boolean darkOnLight,uniform;
  public final double positiveCoverage;
  public final double horizontalSymmetry,verticalSymmetry;
  public final double orthogonalityScore,alignmentScore;
  public final double centerMassX,centerMassY;
  public final double[] quadrants;
  public final int verticalChannels,horizontalChannels;
  public final double[] verticalChannelPositions,horizontalChannelPositions;
  public final List<ShapeInfo> positiveShapes,negativeShapes,anomalies;
  public final List<String> layoutAlerts;
  public final String overview,layoutStructure,anomaliesSummary;

  Result(int sourceWidth,int sourceHeight,int squintLevel,double squintRadiusPx,boolean darkOnLight,boolean uniform,double positiveCoverage,double horizontalSymmetry,double verticalSymmetry,double orthogonalityScore,double alignmentScore,double centerMassX,double centerMassY,double[] quadrants,int verticalChannels,int horizontalChannels,double[] verticalChannelPositions,double[] horizontalChannelPositions,List<ShapeInfo> positiveShapes,List<ShapeInfo> negativeShapes,List<ShapeInfo> anomalies,List<String> layoutAlerts,String overview,String layoutStructure,String anomaliesSummary){
   this.sourceWidth=sourceWidth;
   this.sourceHeight=sourceHeight;
   this.squintLevel=squintLevel;
   this.squintRadiusPx=squintRadiusPx;
   this.darkOnLight=darkOnLight;
   this.uniform=uniform;
   this.positiveCoverage=positiveCoverage;
   this.horizontalSymmetry=horizontalSymmetry;
   this.verticalSymmetry=verticalSymmetry;
   this.orthogonalityScore=orthogonalityScore;
   this.alignmentScore=alignmentScore;
   this.centerMassX=centerMassX;
   this.centerMassY=centerMassY;
   this.quadrants=quadrants.clone();
   this.verticalChannels=verticalChannels;
   this.horizontalChannels=horizontalChannels;
   this.verticalChannelPositions=verticalChannelPositions.clone();
   this.horizontalChannelPositions=horizontalChannelPositions.clone();
   this.positiveShapes=Collections.unmodifiableList(new ArrayList<>(positiveShapes));
   this.negativeShapes=Collections.unmodifiableList(new ArrayList<>(negativeShapes));
   this.anomalies=Collections.unmodifiableList(new ArrayList<>(anomalies));
   this.layoutAlerts=Collections.unmodifiableList(new ArrayList<>(layoutAlerts));
   this.overview=overview;
   this.layoutStructure=layoutStructure;
   this.anomaliesSummary=anomaliesSummary;
  }

  public List<ShapeInfo> shapesForLayer(int layer){
   if(layer==1)return negativeShapes;
   if(layer==2)return anomalies;
   return positiveShapes;
  }

  public Geometry layerGeometry(int layer){
   List<Geometry.Shape> shapes=new ArrayList<>();
   if(layer==0){
    for(ShapeInfo s:positiveShapes)shapes.add(s.toGeometryShape());
   }else if(layer==1){
    for(ShapeInfo s:negativeShapes)shapes.add(s.toGeometryShape());
   }else{
    for(ShapeInfo s:anomalies)shapes.add(s.toGeometryShape());
    if(shapes.isEmpty()){
     for(ShapeInfo s:positiveShapes)shapes.add(s.toGeometryShape());
    }
   }
   return new Geometry(0,shapes);
  }

  public String describeAt(Geometry.Point p,double tolerance){
   if(!Double.isFinite(p.x)||!Double.isFinite(p.y))throw new IllegalArgumentException("Posición no válida.");
   if(p.x<0||p.x>600||p.y<0||p.y>450)return "Fuera del lienzo.";
   if(p.x<14||p.x>586||p.y<14||p.y>436)return "Marco del lienzo.";
   if(uniform)return "Lienzo uniforme sin masas ni contrastes detectables.";
   double tol=Math.max(10.0,tolerance);
   ShapeInfo borderHit=nearestBoundary(p,anomalies,tol);
   if(borderHit!=null)return "Borde de anomalía: "+borderHit.detail;
   ShapeInfo posBorder=nearestBoundary(p,positiveShapes,tol);
   if(posBorder!=null)return "Borde de masa: "+posBorder.detail;
   ShapeInfo negBorder=nearestBoundary(p,negativeShapes,tol);
   if(negBorder!=null)return "Borde de espacio negativo: "+negBorder.detail;
   ShapeInfo negInside=containingShape(p,negativeShapes);
   if(negInside!=null)return "Interior de espacio negativo: "+negInside.detail;
   ShapeInfo anomInside=containingShape(p,anomalies);
   if(anomInside!=null)return "Interior de zona anómala: "+anomInside.detail;
   ShapeInfo posInside=containingShape(p,positiveShapes);
   if(posInside!=null)return "Interior de masa: "+posInside.detail;
   for(double vx:verticalChannelPositions){
    if(Math.abs(p.x-vx)<=16.0)return "Canal vertical blanco "+Geometry.position(new Geometry.Point(vx,p.y))+": separa bloques o columnas.";
   }
   for(double hy:horizontalChannelPositions){
    if(Math.abs(p.y-hy)<=16.0)return "Canal horizontal blanco "+Geometry.position(new Geometry.Point(p.x,hy))+": separa bandas o filas.";
   }
   if(p.distance(new Geometry.Point(centerMassX,centerMassY))<=22.0)
    return "Centro de masa visual del plano, "+Geometry.position(new Geometry.Point(centerMassX,centerMassY))+".";
   int q=(p.y<225?0:2)+(p.x<300?0:1);
   String[] qNames={"cuadrante superior izquierdo","cuadrante superior derecho","cuadrante inferior izquierdo","cuadrante inferior derecho"};
   return "Espacio libre en "+qNames[q]+" ("+Math.round(quadrants[q])+" % de la masa visual en este cuadrante).";
  }

  public String shapesReport(boolean negative){
   List<ShapeInfo> list=negative?negativeShapes:positiveShapes;
   if(list.isEmpty())return negative?"No se detectaron huecos ni espacios negativos significativos entre masas.":"No se detectaron masas visuales agrupadas.";
   StringBuilder sb=new StringBuilder();
   sb.append(negative?"Espacios negativos detectados (":"Masas agrupadas detectadas (").append(list.size()).append("): ");
   int limit=Math.min(8,list.size());
   for(int i=0;i<limit;i++){
    if(i>0)sb.append(" | ");
    sb.append(i+1).append(". ").append(list.get(i).detail);
   }
   if(list.size()>limit)sb.append(" | y ").append(list.size()-limit).append(" más.");
   return sb.toString();
  }

  public String anomaliesReport(){
   if(layoutAlerts.isEmpty()&&anomalies.isEmpty())
    return "Sin anomalías geométricas fuertes: alineación y contornos estables.";
   StringBuilder sb=new StringBuilder();
   for(int i=0;i<layoutAlerts.size();i++){
    if(i>0)sb.append(' ');
    sb.append(layoutAlerts.get(i));
   }
   if(!anomalies.isEmpty()){
    if(sb.length()>0)sb.append(' ');
    sb.append("Zonas irregulares o desalineadas (").append(anomalies.size()).append("): ");
    int limit=Math.min(6,anomalies.size());
    for(int i=0;i<limit;i++){
     if(i>0)sb.append(" | ");
     sb.append(anomalies.get(i).detail);
    }
   }
   return sb.toString();
  }

  public Sound.Program programSymmetry(Sound.Settings s){
   Sound.Program p=new Sound.Program(s);
   double leftMass=quadrants[0]+quadrants[2];
   double rightMass=quadrants[1]+quadrants[3];
   double topMass=quadrants[0]+quadrants[1];
   double bottomMass=quadrants[2]+quadrants[3];
   double lDur=Math.max(0.08,0.08+0.26*(leftMass/100.0));
   double rDur=Math.max(0.08,0.08+0.26*(rightMass/100.0));
   double tDur=Math.max(0.08,0.08+0.24*(topMass/100.0));
   double bDur=Math.max(0.08,0.08+0.24*(bottomMass/100.0));
   Geometry.Point leftPt=new Geometry.Point(130,225),rightPt=new Geometry.Point(470,225);
   Geometry.Point topPt=new Geometry.Point(300,90),bottomPt=new Geometry.Point(300,360);
   Geometry.Point cmPt=new Geometry.Point(centerMassX,centerMassY);
   p.pulse(cmPt,660,0.12,"center").silence(0.14);
   p.pulse(leftPt,520,lDur,"left").silence(0.10).pulse(rightPt,horizontalSymmetry>=70?520:415,rDur,"right").silence(0.24);
   p.pulse(topPt,784,tDur,"top").silence(0.10).pulse(bottomPt,verticalSymmetry>=70?784:587,bDur,"bottom");
   return p;
  }

  public Sound.Program programQuickGlance(Sound.Settings s){
   Sound.Program p=new Sound.Program(s);
   if(uniform){
    p.pulse(new Geometry.Point(300,225),330,0.18,"empty");
    return p;
   }
   Geometry.Point cm=new Geometry.Point(centerMassX,centerMassY);
   p.pulse(cm,660,0.14,"center").silence(0.14);
   Geometry.Point[] qPts={new Geometry.Point(150,115),new Geometry.Point(450,115),new Geometry.Point(450,335),new Geometry.Point(150,335)};
   int[] qOrder={0,1,3,2};
   for(int idx:qOrder){
    double qVal=quadrants[idx];
    double f=280+Math.min(540,qVal*8.0);
    double d=Math.max(0.06,0.06+0.18*(qVal/100.0));
    p.pulse(qPts[idx],f,d,"quadrant").silence(0.06);
   }
   p.silence(0.18);
   if(!positiveShapes.isEmpty()){
    ShapeInfo main=positiveShapes.get(0);
    p.path(subsampledContour(main.contour,24),true,main.kind.contains("circunferencia")||main.kind.contains("óvalo")).silence(0.20);
   }
   if(!negativeShapes.isEmpty()){
    ShapeInfo hole=negativeShapes.get(0);
    p.pulse(new Geometry.Point(hole.cx,hole.cy),988,0.10,"void").silence(0.06).pulse(new Geometry.Point(hole.cx,hole.cy),740,0.10,"void").silence(0.16);
   }
   if(!anomalies.isEmpty()){
    ShapeInfo anom=anomalies.get(0);
    p.pulse(new Geometry.Point(anom.cx,anom.cy),311,0.12,"anomaly").silence(0.05).pulse(new Geometry.Point(anom.cx,anom.cy),466,0.14,"anomaly");
   }
   return p;
  }

  public Sound.Program programLayer(int layer,Sound.Settings s){
   List<ShapeInfo> list=shapesForLayer(layer);
   Sound.Program p=new Sound.Program(s);
   if(list.isEmpty()){
    p.pulse(new Geometry.Point(centerMassX,centerMassY),330,0.16,"empty");
    return p;
   }
   int count=Math.min(5,list.size());
   for(int i=0;i<count;i++){
    ShapeInfo sh=list.get(i);
    if(i>0)p.silence(0.28);
    if(sh.anomaly)p.pulse(new Geometry.Point(sh.cx,sh.cy),311,0.10,"anomaly").silence(0.05);
    else if(sh.negative)p.pulse(new Geometry.Point(sh.cx,sh.cy),988,0.08,"void").silence(0.05);
    boolean curve=sh.kind.contains("circunferencia")||sh.kind.contains("óvalo")||sh.kind.contains("circular")||sh.kind.contains("ovalado");
    p.path(subsampledContour(sh.contour,26),true,curve);
   }
   return p;
  }

  public Map<String,Object> data(){
   List<Map<String,Object>> posList=new ArrayList<>();
   for(ShapeInfo s:positiveShapes)posList.add(s.toMap());
   List<Map<String,Object>> negList=new ArrayList<>();
   for(ShapeInfo s:negativeShapes)negList.add(s.toMap());
   List<Map<String,Object>> anomList=new ArrayList<>();
   for(ShapeInfo s:anomalies)anomList.add(s.toMap());
   List<Double> qList=new ArrayList<>();
   for(double q:quadrants)qList.add(round1(q));
   List<Double> vPos=new ArrayList<>();
   for(double v:verticalChannelPositions)vPos.add(round1(v));
   List<Double> hPos=new ArrayList<>();
   for(double h:horizontalChannelPositions)hPos.add(round1(h));
   Map<String,Object> out=new LinkedHashMap<>();
   out.put("sourceWidth",sourceWidth);
   out.put("sourceHeight",sourceHeight);
   out.put("squintLevel",squintLevel);
   out.put("squintName",SQUINT_LEVELS[squintLevel]);
   out.put("squintRadiusPx",round1(squintRadiusPx));
   out.put("darkOnLight",darkOnLight);
   out.put("uniform",uniform);
   out.put("positiveCoverage",round1(positiveCoverage*100.0));
   out.put("horizontalSymmetry",round1(horizontalSymmetry));
   out.put("verticalSymmetry",round1(verticalSymmetry));
   out.put("orthogonality",round1(orthogonalityScore));
   out.put("alignment",round1(alignmentScore));
   out.put("centerMass",Json.object("x",round1(centerMassX),"y",round1(centerMassY)));
   out.put("quadrants",qList);
   out.put("verticalChannels",verticalChannels);
   out.put("horizontalChannels",horizontalChannels);
   out.put("verticalChannelPositions",vPos);
   out.put("horizontalChannelPositions",hPos);
   out.put("positiveShapes",posList);
   out.put("negativeShapes",negList);
   out.put("anomalies",anomList);
   out.put("layoutAlerts",layoutAlerts);
   out.put("overview",overview);
   out.put("layoutStructure",layoutStructure);
   out.put("anomaliesSummary",anomaliesSummary);
   return out;
  }

  @Override public String sceneId(){return "gist";}
  @Override public String title(){return "Primer vistazo ("+SQUINT_LEVELS[squintLevel]+")";}
  @Override public Geometry geometry(){return layerGeometry(0);}
  @Override public String overview(){return overview;}
  @Override public List<SpatialScene.Overlay> overlays(){
   List<SpatialScene.Overlay> list=new ArrayList<>();
   for(ShapeInfo s:positiveShapes)list.add(new SpatialScene.Overlay("mass",s.kind,"mass",true,false,s.contour));
   for(ShapeInfo s:negativeShapes)list.add(new SpatialScene.Overlay("negative",s.kind,"negative",true,true,s.contour));
   for(ShapeInfo s:anomalies)list.add(new SpatialScene.Overlay("anomaly",s.kind,"anomaly",true,false,s.contour));
   for(double vx:verticalChannelPositions)list.add(new SpatialScene.Overlay("channel_v","Canal vertical blanco","channel_v",false,true,Arrays.asList(new Geometry.Point(vx,14),new Geometry.Point(vx,436))));
   for(double hy:horizontalChannelPositions)list.add(new SpatialScene.Overlay("channel_h","Canal horizontal blanco","channel_h",false,true,Arrays.asList(new Geometry.Point(14,hy),new Geometry.Point(586,hy))));
   list.add(new SpatialScene.Overlay("point","Centro de masa","center_mass",false,false,Collections.singletonList(new Geometry.Point(centerMassX,centerMassY))));
   return Collections.unmodifiableList(list);
  }

  public String json(){return Json.write(data());}
 }

 public static Result analyze(int[] pixels,int width,int height,int squintLevel){
  if(pixels==null||width<=0||height<=0||pixels.length<width*height)
   throw new IllegalArgumentException("Imagen o dimensiones no válidas para analizar.");
  int squint=Math.max(0,Math.min(SQUINT_LEVELS.length-1,squintLevel));
  double scale=Math.min(568.0/width,418.0/height);
  double drawW=width*scale,drawH=height*scale;
  double left=(600.0-drawW)/2.0,top=(450.0-drawH)/2.0;

  int maxGrid=180;
  double gScale=Math.min(1.0,(double)maxGrid/Math.max(width,height));
  int gw=Math.max(24,(int)Math.round(width*gScale));
  int gh=Math.max(20,(int)Math.round(height*gScale));
  int[] luma=new int[gw*gh];
  int[] hist=new int[256];
  int minLuma=255,maxLuma=0;
  for(int gy=0;gy<gh;gy++){
   int y0=gy*height/gh,y1=Math.max(y0+1,(gy+1)*height/gh);
   for(int gx=0;gx<gw;gx++){
    int x0=gx*width/gw,x1=Math.max(x0+1,(gx+1)*width/gw);
    long sum=0;int count=0,bMin=255,bMax=0;
    for(int y=y0;y<y1;y++){
     int row=y*width;
     for(int x=x0;x<x1;x++){
      int argb=pixels[row+x];
      int a=(argb>>>24)&0xff;
      int lum=a<64?255:(299*((argb>>16)&0xff)+587*((argb>>8)&0xff)+114*(argb&0xff))/1000;
      sum+=lum;
      if(lum<bMin)bMin=lum;
      if(lum>bMax)bMax=lum;
      count++;
     }
    }
    int avg=(int)(sum/Math.max(1,count));
    int v=(bMax-bMin>48&&avg<215)?(int)Math.round(0.65*avg+0.35*bMin):avg;
    v=Math.max(0,Math.min(255,v));
    luma[gy*gw+gx]=v;
    hist[v]++;
    if(v<minLuma)minLuma=v;
    if(v>maxLuma)maxLuma=v;
   }
  }

  if(maxLuma-minLuma<14){
   double[] eq={25,25,25,25};
   return new Result(width,height,squint,0,true,true,0,100,100,100,100,300,225,eq,0,0,new double[0],new double[0],Collections.<ShapeInfo>emptyList(),Collections.<ShapeInfo>emptyList(),Collections.<ShapeInfo>emptyList(),Collections.<String>emptyList(),"Plano uniforme sin figuras ni bloques contrastados.","Sin estructura detectable por falta de contraste.","Sin anomalías.");
  }

  int threshold=ImageTrace.otsu(hist,gw*gh);
  long borderSum=0;int borderCount=0;
  for(int gx=0;gx<gw;gx++){
   borderSum+=luma[gx]+luma[(gh-1)*gw+gx];borderCount+=2;
  }
  for(int gy=1;gy<gh-1;gy++){
   borderSum+=luma[gy*gw]+luma[gy*gw+gw-1];borderCount+=2;
  }
  double borderMean=(double)borderSum/Math.max(1,borderCount);
  boolean darkOnLight=borderMean>threshold;

  boolean[] rawFg=new boolean[gw*gh];
  int rawCount=0;
  for(int i=0;i<rawFg.length;i++){
   boolean fg=darkOnLight?(luma[i]<=threshold):(luma[i]>threshold);
   rawFg[i]=fg;
   if(fg)rawCount++;
  }
  if(rawCount>gw*gh*0.92){
   darkOnLight=!darkOnLight;
   rawCount=0;
   for(int i=0;i<rawFg.length;i++){rawFg[i]=!rawFg[i];if(rawFg[i])rawCount++;}
  }

  int rx,ry;
  if(squint==0){rx=Math.max(1,gw/110);ry=Math.max(1,gh/110);}
  else if(squint==1){rx=Math.max(2,gw/42);ry=Math.max(1,gh/58);}
  else{rx=Math.max(4,gw/22);ry=Math.max(3,gh/26);}

  boolean[] closed=morphClose(rawFg,gw,gh,rx,ry);
  double squintPx=((rx+ry)/2.0)*(drawW/gw);

  int fgTotal=0;
  double sumX=0,sumY=0;
  long[] qRaw=new long[4];
  for(int gy=0;gy<gh;gy++){
   int qy=gy<gh/2?0:2;
   for(int gx=0;gx<gw;gx++){
    if(closed[gy*gw+gx]){
     fgTotal++;
     sumX+=gx+0.5;
     sumY+=gy+0.5;
     int qx=gx<gw/2?0:1;
     qRaw[qy+qx]++;
    }
   }
  }
  double positiveCoverage=(double)fgTotal/(gw*gh);
  double cmCanvasX=fgTotal>0?left+(sumX/fgTotal)*(drawW/gw):300.0;
  double cmCanvasY=fgTotal>0?top+(sumY/fgTotal)*(drawH/gh):225.0;
  double[] quadrants=new double[4];
  if(fgTotal>0){
   for(int i=0;i<4;i++)quadrants[i]=qRaw[i]*100.0/fgTotal;
  }else{
   Arrays.fill(quadrants,25.0);
  }

  double hSym=symmetryScore(closed,gw,gh,true);
  double vSym=symmetryScore(closed,gw,gh,false);

  double[] vChannelPos=findChannels(closed,gw,gh,true,left,top,drawW,drawH);
  double[] hChannelPos=findChannels(closed,gw,gh,false,left,top,drawW,drawH);

  int minPosPx=Math.max(8,(gw*gh)/550);
  int minNegPx=Math.max(12,(gw*gh)/420);

  List<RawComponent> posComps=extractConnected(closed,gw,gh,true,minPosPx,left,top,drawW,drawH);
  boolean[] enclosedOrInteriorVoid=interiorNegativeMask(closed,gw,gh);
  List<RawComponent> negComps=extractConnected(enclosedOrInteriorVoid,gw,gh,true,minNegPx,left,top,drawW,drawH);

  List<Double> anchors=collectAlignmentAnchors(posComps);
  List<ShapeInfo> posShapes=classifyComponents(posComps,false,gw,gh,drawW,drawH,left,top,anchors,hSym);
  List<ShapeInfo> negShapes=classifyComponents(negComps,true,gw,gh,drawW,drawH,left,top,anchors,hSym);

  double orthoWeighted=0,orthoWeight=0,alignedCount=0;
  List<ShapeInfo> anomalies=new ArrayList<>();
  for(ShapeInfo s:posShapes){
   double w=Math.max(0.01,s.areaFraction);
   orthoWeighted+=s.orthogonality*w;
   orthoWeight+=w;
   if(!s.anomaly)alignedCount++;
   else anomalies.add(s);
  }
  for(ShapeInfo s:negShapes){
   if(s.anomaly)anomalies.add(s);
  }
  double orthogonalityScore=orthoWeight>0?(orthoWeighted/orthoWeight)*100.0:100.0;
  double alignmentScore=posShapes.isEmpty()?100.0:(alignedCount*100.0/posShapes.size());

  List<String> alerts=buildLayoutAlerts(closed,gw,gh,drawW,drawH,quadrants,hSym,vSym,orthogonalityScore,posShapes,negShapes,anomalies);
  String overview=buildOverview(squint,positiveCoverage,hSym,vSym,orthogonalityScore,alignmentScore,cmCanvasX,cmCanvasY,quadrants,vChannelPos,hChannelPos,posShapes,negShapes,anomalies);
  String layoutStructure=buildLayoutStructure(vChannelPos,hChannelPos,posShapes,negShapes,quadrants);
  String anomaliesSummary=alerts.isEmpty()&&anomalies.isEmpty()?"Sin anomalías visuales destacables en alineación o simetría.":joinAlerts(alerts,anomalies);

  return new Result(width,height,squint,squintPx,darkOnLight,false,positiveCoverage,hSym,vSym,orthogonalityScore,alignmentScore,cmCanvasX,cmCanvasY,quadrants,vChannelPos.length,hChannelPos.length,vChannelPos,hChannelPos,posShapes,negShapes,anomalies,alerts,overview,layoutStructure,anomaliesSummary);
 }

 public static Result demo(int index,int squintLevel){
  int idx=Math.floorMod(index,DEMOS.length);
  int w=360,h=270;
  int[] px=new int[w*h];
  Arrays.fill(px,0xFFFFFFFF);
  if(idx==0){
   fillRect(px,w,h,26,18,308,26,0xFF1A2230);
   for(int row=0;row<6;row++)fillRect(px,w,h,28,62+row*18,128,8,0xFF202838);
   for(int row=0;row<4;row++)fillRect(px,w,h,28,184+row*14,122,7,0xFF202838);
   fillCircle(px,w,h,258,108,42,0xFF1A2230);
   for(int row=0;row<4;row++)fillRect(px,w,h,196,170+row*15,126,8,0xFF202838);
   fillRect(px,w,h,26,244,308,10,0xFF2A3446);
  }else if(idx==1){
   fillRect(px,w,h,132,20,96,40,0xFF1A2230);
   fillRect(px,w,h,176,60,8,24,0xFF1A2230);
   fillPoly(px,w,h,new double[]{176,92, 294,84, 284,138, 162,146},0xFF1A2230);
   fillRect(px,w,h,176,144,8,26,0xFF1A2230);
   fillRect(px,w,h,126,170,108,44,0xFF1A2230);
   fillCircle(px,w,h,72,118,22,0xFF1A2230);
  }else if(idx==2){
   for(int c=0;c<3;c++)fillRect(px,w,h,26+c*108,22,92,34,0xFF1A2230);
   for(int r=1;r<=2;r++){
    for(int c=0;c<3;c++){
     if(r==1&&c==2){
      fillPoly(px,w,h,new double[]{262,80, 350,80, 344,104, 354,126, 266,128},0xFF1A2230);
     }else{
      fillRect(px,w,h,26+c*108,22+r*58,92,40,0xFF1A2230);
     }
    }
   }
  }else if(idx==3){
   fillRect(px,w,h,26,32,48,206,0xFF1A2230);
   fillRect(px,w,h,286,32,48,206,0xFF1A2230);
   fillCircle(px,w,h,180,135,74,0xFF1A2230);
   fillCircle(px,w,h,180,135,38,0xFFFFFFFF);
   fillRect(px,w,h,114,22,132,18,0xFF1A2230);
   fillRect(px,w,h,114,230,132,18,0xFF1A2230);
  }else if(idx==4){
   fillRect(px,w,h,40,24,140,18,0xFF1A2230);
   for(int p=0;p<3;p++)for(int r=0;r<3;r++)fillRect(px,w,h,40,62+p*62+r*14,r==2?210:280,8,0xFF202838);
  }else if(idx==5){
   fillRect(px,w,h,40,24,140,18,0xFF1A2230);
   for(int r=0;r<3;r++)fillRect(px,w,h,40,62+r*14,270,8,0xFF202838);
   fillPoly(px,w,h,new double[]{96,120, 352,114, 344,164, 88,170},0xFF1A2230);
   for(int r=0;r<3;r++)fillRect(px,w,h,40,188+r*14,260,8,0xFF202838);
   fillPoly(px,w,h,new double[]{210,242, 354,234, 350,256, 206,260},0xFF2A3446);
  }else if(idx==6){
   fillRect(px,w,h,32,22,296,24,0xFF1A2230);
   for(int b=0;b<3;b++){
    fillCircle(px,w,h,44,84+b*48,6,0xFF1A2230);
    fillRect(px,w,h,60,78+b*48,108,12,0xFF202838);
    fillRect(px,w,h,60,96+b*48,88,8,0xFF202838);
   }
   fillCircle(px,w,h,266,148,54,0xFF1A2230);
   fillCircle(px,w,h,266,148,22,0xFFFFFFFF);
  }else if(idx==7){
   fillRect(px,w,h,18,16,324,34,0xFF1A2230);
   fillRect(px,w,h,22,64,148,88,0xFF202838);
   fillPoly(px,w,h,new double[]{184,58, 344,74, 330,178, 174,162},0xFF1A2230);
   fillRect(px,w,h,24,176,296,54,0xFF202838);
  }else if(idx==8){
   fillRect(px,w,h,26,24,130,92,0xFF1A2230);
   fillRect(px,w,h,204,24,130,92,0xFF1A2230);
   fillRect(px,w,h,26,154,130,92,0xFF1A2230);
   fillRect(px,w,h,204,154,130,92,0xFF1A2230);
  }else if(idx==9){
   fillCircle(px,w,h,180,68,46,0xFF1A2230);
   fillCircle(px,w,h,98,204,46,0xFF1A2230);
   fillCircle(px,w,h,262,204,46,0xFF1A2230);
   fillPoly(px,w,h,new double[]{180,68, 98,204, 262,204},0xFFFFFFFF);
  }else if(idx==10){
   fillRect(px,w,h,28,236,304,8,0xFF1A2230);
   int[] heights={76,104,88,68};
   int[] xs={42,98,154,274};
   for(int i=0;i<4;i++)fillRect(px,w,h,xs[i],236-heights[i],36,heights[i],0xFF202838);
   fillPoly(px,w,h,new double[]{206,236, 224,26, 264,34, 246,236},0xFF1A2230);
  }else{
   fillRect(px,w,h,40,28,280,214,0xFF1A2230);
   fillRect(px,w,h,64,52,232,166,0xFFFFFFFF);
   fillRect(px,w,h,154,214,52,32,0xFFFFFFFF);
   fillRect(px,w,h,292,106,32,56,0xFFFFFFFF);
  }
  return analyze(px,w,h,squintLevel);
 }

 private static boolean[] morphClose(boolean[] mask,int w,int h,int rx,int ry){
  boolean[] dil=boxMorph(mask,w,h,rx,ry,true);
  return boxMorph(dil,w,h,rx,ry,false);
 }

 private static boolean[] boxMorph(boolean[] mask,int w,int h,int rx,int ry,boolean dilate){
  boolean[] horiz=new boolean[w*h];
  int[] pref=new int[w+1];
  for(int y=0;y<h;y++){
   int row=y*w;
   pref[0]=0;
   for(int x=0;x<w;x++)pref[x+1]=pref[x]+(mask[row+x]?1:0);
   for(int x=0;x<w;x++){
    int a=Math.max(0,x-rx),b=Math.min(w-1,x+rx);
    int ones=pref[b+1]-pref[a];
    horiz[row+x]=dilate?(ones>0):(ones==(b-a+1));
   }
  }
  boolean[] out=new boolean[w*h];
  int[] cpref=new int[h+1];
  for(int x=0;x<w;x++){
   cpref[0]=0;
   for(int y=0;y<h;y++)cpref[y+1]=cpref[y]+(horiz[y*w+x]?1:0);
   for(int y=0;y<h;y++){
    int a=Math.max(0,y-ry),b=Math.min(h-1,y+ry);
    int ones=cpref[b+1]-cpref[a];
    out[y*w+x]=dilate?(ones>0):(ones==(b-a+1));
   }
  }
  return out;
 }

 private static double symmetryScore(boolean[] mask,int w,int h,boolean horizontal){
  int total=0,matched=0;
  for(int y=0;y<h;y++){
   for(int x=0;x<w;x++){
    if(!mask[y*w+x])continue;
    total++;
    int mx=horizontal?(w-1-x):x;
    int my=horizontal?y:(h-1-y);
    boolean ok=false;
    for(int dy=-1;dy<=1&&!ok;dy++){
     int ny=my+dy;
     if(ny<0||ny>=h)continue;
     for(int dx=-1;dx<=1;dx++){
      int nx=mx+dx;
      if(nx>=0&&nx<w&&mask[ny*w+nx]){ok=true;break;}
     }
    }
    if(ok)matched++;
   }
  }
  return total==0?100.0:(matched*100.0/total);
 }

 private static double[] findChannels(boolean[] mask,int w,int h,boolean vertical,double left,double top,double drawW,double drawH){
  int primary=vertical?w:h;
  int cross=vertical?h:w;
  int margin=Math.max(2,primary/18);
  int c0=Math.max(0,cross/20),c1=Math.min(cross,cross-c0);
  int minWidth=Math.max(2,primary/45);
  int minRun=Math.max(8,(int)Math.floor((c1-c0)*0.45));
  boolean[] open=new boolean[primary];
  int[] runS=new int[primary],runE=new int[primary];
  for(int p=margin;p<primary-margin;p++){
   int bestS=0,bestE=-1,curS=-1;
   for(int c=c0;c<c1;c++){
    boolean val=vertical?mask[c*w+p]:mask[p*w+c];
    if(!val){
     if(curS<0)curS=c;
    }else if(curS>=0){
     if(c-1-curS>bestE-bestS){bestS=curS;bestE=c-1;}
     curS=-1;
    }
   }
   if(curS>=0&&c1-1-curS>bestE-bestS){bestS=curS;bestE=c1-1;}
   if(bestE-bestS+1>=minRun){
    open[p]=true;
    runS[p]=bestS;
    runE[p]=bestE;
   }
  }
  List<Double> centers=new ArrayList<>();
  int start=-1;
  for(int p=0;p<primary;p++){
   if(open[p]){
    if(start<0)start=p;
   }else if(start>=0){
    if(p-start>=minWidth){
     long sumS=0,sumE=0;
     for(int k=start;k<p;k++){sumS+=runS[k];sumE+=runE[k];}
     int bandS=(int)(sumS/(p-start)),bandE=(int)(sumE/(p-start));
     if(bandE>=bandS&&hasInkInRange(mask,w,h,vertical,0,start,bandS,bandE)&&hasInkInRange(mask,w,h,vertical,p,primary,bandS,bandE)){
      double mid=(start+p)/2.0;
      centers.add(vertical?(left+mid*(drawW/w)):(top+mid*(drawH/h)));
     }
    }
    start=-1;
   }
  }
  double[] out=new double[centers.size()];
  for(int i=0;i<centers.size();i++)out[i]=centers.get(i);
  return out;
 }

 private static boolean hasInkInRange(boolean[] mask,int w,int h,boolean vertical,int p0,int p1,int c0,int c1){
  int hits=0;
  for(int p=Math.max(0,p0);p<p1;p++){
   for(int c=Math.max(0,c0);c<=c1;c++){
    if(vertical?mask[c*w+p]:mask[p*w+c]){
     hits++;
     if(hits>=4)return true;
    }
   }
  }
  return false;
 }

 private static boolean[] interiorNegativeMask(boolean[] fg,int w,int h){
  boolean[] bg=new boolean[w*h];
  for(int i=0;i<bg.length;i++)bg[i]=!fg[i];
  // First mark enclosed holes (not touching image border)
  boolean[] borderBg=new boolean[w*h];
  int[] queue=new int[w*h];
  int qh=0,qt=0;
  for(int x=0;x<w;x++){
   if(bg[x]&&!borderBg[x]){borderBg[x]=true;queue[qt++]=x;}
   int b=(h-1)*w+x;
   if(bg[b]&&!borderBg[b]){borderBg[b]=true;queue[qt++]=b;}
  }
  for(int y=1;y<h-1;y++){
   int l=y*w,r=y*w+w-1;
   if(bg[l]&&!borderBg[l]){borderBg[l]=true;queue[qt++]=l;}
   if(bg[r]&&!borderBg[r]){borderBg[r]=true;queue[qt++]=r;}
  }
  while(qh<qt){
   int cur=queue[qh++],cx=cur%w,cy=cur/w;
   int[] nbs={cx>0?cur-1:-1,cx+1<w?cur+1:-1,cy>0?cur-w:-1,cy+1<h?cur+w:-1};
   for(int nb:nbs){
    if(nb>=0&&bg[nb]&&!borderBg[nb]){borderBg[nb]=true;queue[qt++]=nb;}
   }
  }
  // Also bridge nearby masses macro-wise so interior pockets/gutters between columns/nodes appear as negative shapes
  boolean[] envelope=morphClose(fg,w,h,Math.max(4,w/8),Math.max(4,h/8));
  boolean[] out=new boolean[w*h];
  for(int i=0;i<out.length;i++){
   boolean enclosedHole=bg[i]&&!borderBg[i];
   boolean pocket=bg[i]&&envelope[i];
   out[i]=enclosedHole||pocket;
  }
  return out;
 }

 private static final class RawComponent {
  final int pixelCount,minX,minY,maxX,maxY;
  final List<Geometry.Point> contourCanvas;
  final List<Geometry.Point> contourGrid;
  RawComponent(int pixelCount,int minX,int minY,int maxX,int maxY,List<Geometry.Point> contourCanvas,List<Geometry.Point> contourGrid){
   this.pixelCount=pixelCount;
   this.minX=minX;this.minY=minY;this.maxX=maxX;this.maxY=maxY;
   this.contourCanvas=contourCanvas;
   this.contourGrid=contourGrid;
  }
 }

 private static List<RawComponent> extractConnected(boolean[] mask,int w,int h,boolean targetVal,int minPixels,double left,double top,double drawW,double drawH){
  boolean[] visited=new boolean[w*h];
  int[] queue=new int[w*h];
  List<RawComponent> out=new ArrayList<>();
  for(int i=0;i<mask.length;i++){
   if(visited[i]||mask[i]!=targetVal)continue;
   int qh=0,qt=0;
   visited[i]=true;
   queue[qt++]=i;
   int minX=w,minY=h,maxX=-1,maxY=-1;
   while(qh<qt){
    int cur=queue[qh++],cx=cur%w,cy=cur/w;
    if(cx<minX)minX=cx;if(cx>maxX)maxX=cx;
    if(cy<minY)minY=cy;if(cy>maxY)maxY=cy;
    int[] nbs={cx>0?cur-1:-1,cx+1<w?cur+1:-1,cy>0?cur-w:-1,cy+1<h?cur+w:-1};
    for(int nb:nbs){
     if(nb>=0&&!visited[nb]&&mask[nb]==targetVal){visited[nb]=true;queue[qt++]=nb;}
    }
   }
   if(qt<minPixels)continue;
   int cw=maxX-minX+1,ch=maxY-minY+1;
   boolean[] local=new boolean[cw*ch];
   for(int k=0;k<qt;k++){
    int cur=queue[k],lx=(cur%w)-minX,ly=(cur/w)-minY;
    local[ly*cw+lx]=true;
   }
   List<Geometry.Point> loop=traceOuterBoundary(local,cw,ch,minX,minY);
   if(loop.size()<3)continue;
   List<Geometry.Point> simplifiedGrid=ImageTrace.simplify(loop,1.5);
   if(simplifiedGrid.size()<3)simplifiedGrid=loop;
   List<Geometry.Point> canvasPts=new ArrayList<>(simplifiedGrid.size());
   for(Geometry.Point gp:simplifiedGrid){
    canvasPts.add(new Geometry.Point(left+gp.x*(drawW/w),top+gp.y*(drawH/h)));
   }
   out.add(new RawComponent(qt,minX,minY,maxX,maxY,canvasPts,simplifiedGrid));
  }
  Collections.sort(out,new Comparator<RawComponent>(){
   @Override public int compare(RawComponent a,RawComponent b){return Integer.compare(b.pixelCount,a.pixelCount);}
  });
  return out.size()>16?out.subList(0,16):out;
 }

 private static List<Geometry.Point> traceOuterBoundary(boolean[] local,int cw,int ch,int offX,int offY){
  int vw=cw+1,vh=ch+1;
  int maxEdges=local.length*4+4;
  int[] head=new int[vw*vh];
  Arrays.fill(head,-1);
  int[] to=new int[maxEdges];
  int[] dir=new int[maxEdges];
  int[] next=new int[maxEdges];
  boolean[] used=new boolean[maxEdges];
  int eCount=0;
  for(int y=0;y<ch;y++){
   for(int x=0;x<cw;x++){
    if(!local[y*cw+x])continue;
    if(y==0||!local[(y-1)*cw+x]){eCount=addEdge(x,y,x+1,y,0,vw,eCount,head,to,dir,next);}
    if(x+1==cw||!local[y*cw+x+1]){eCount=addEdge(x+1,y,x+1,y+1,1,vw,eCount,head,to,dir,next);}
    if(y+1==ch||!local[(y+1)*cw+x]){eCount=addEdge(x+1,y+1,x,y+1,2,vw,eCount,head,to,dir,next);}
    if(x==0||!local[y*cw+x-1]){eCount=addEdge(x,y+1,x,y,3,vw,eCount,head,to,dir,next);}
   }
  }
  List<Geometry.Point> bestLoop=Collections.emptyList();
  double bestArea=-1;
  for(int startEdge=0;startEdge<eCount;startEdge++){
   if(used[startEdge])continue;
   List<Geometry.Point> pts=new ArrayList<>();
   int cur=startEdge,inDir=dir[startEdge],startVertex=-1;
   for(int guard=0;guard<=eCount+2;guard++){
    if(used[cur])break;
    used[cur]=true;
    int v=to[cur];
    if(startVertex<0)startVertex=(startEdge>=0)?to[cur]:v;
    int vx=v%vw,vy=v/vw;
    pts.add(new Geometry.Point(offX+vx,offY+vy));
    inDir=dir[cur];
    int bestNext=-1;
    // Prefer turning right (relative order: (inDir+1)%4, inDir, (inDir+3)%4, (inDir+2)%4)
    int[] pref={(inDir+1)&3,inDir,(inDir+3)&3,(inDir+2)&3};
    for(int d:pref){
     for(int e=head[v];e!=-1;e=next[e]){
      if(!used[e]&&dir[e]==d){bestNext=e;break;}
     }
     if(bestNext!=-1)break;
    }
    if(bestNext==-1)break;
    cur=bestNext;
   }
   if(pts.size()>=3){
    double area=Math.abs(ImageTrace.signedArea(pts));
    if(area>bestArea){bestArea=area;bestLoop=pts;}
   }
  }
  return bestLoop;
 }

 private static int addEdge(int x0,int y0,int x1,int y1,int d,int vw,int idx,int[] head,int[] to,int[] dir,int[] next){
  int a=y0*vw+x0,b=y1*vw+x1;
  to[idx]=b;dir[idx]=d;next[idx]=head[a];head[a]=idx;
  return idx+1;
 }

 private static List<Double> collectAlignmentAnchors(List<RawComponent> pos){
  List<Double> anchors=new ArrayList<>();
  if(pos.size()<2)return anchors;
  List<Double> lefts=new ArrayList<>();
  for(RawComponent c:pos){
   double[] mm=bounds(c.contourCanvas);
   lefts.add(mm[0]);
   lefts.add((mm[0]+mm[2])/2.0);
  }
  for(double cand:lefts){
   int hits=0;
   for(double other:lefts)if(Math.abs(cand-other)<=9.0)hits++;
   if(hits>=2){
    boolean dup=false;
    for(double a:anchors)if(Math.abs(a-cand)<=12.0){dup=true;break;}
    if(!dup)anchors.add(cand);
   }
  }
  return anchors;
 }

 private static List<ShapeInfo> classifyComponents(List<RawComponent> comps,boolean negative,int gw,int gh,double drawW,double drawH,double left,double top,List<Double> anchors,double hSym){
  List<ShapeInfo> out=new ArrayList<>();
  double totalGridArea=gw*gh;
  for(RawComponent rc:comps){
   List<Geometry.Point> pts=rc.contourCanvas;
   double[] bb=bounds(pts);
   double minX=bb[0],minY=bb[1],maxX=bb[2],maxY=bb[3];
   double w=Math.max(1.0,maxX-minX),h=Math.max(1.0,maxY-minY);
   double cx=(minX+maxX)/2.0,cy=(minY+maxY)/2.0;
   double areaFrac=rc.pixelCount/totalGridArea;
   double canvasPerim=contourPerimeter(pts);
   double polyArea=Math.abs(ImageTrace.signedArea(pts));
   double circularity=canvasPerim>1e-3?Math.min(1.0,(4.0*Math.PI*polyArea)/(canvasPerim*canvasPerim)):0.0;
   double boxCanvasArea=(w/drawW*gw)*(h/drawH*gh);
   double fillRatio=boxCanvasArea>1.0?Math.min(1.0,rc.pixelCount/boxCanvasArea):1.0;
   double ortho=orthogonalityRatio(pts);
   double cornerEps=Math.max(3.5,0.035*Math.hypot(w,h));
   List<Geometry.Point> cornerPoly=ImageTrace.simplify(pts,cornerEps);
   int corners=countSharpCorners(cornerPoly,28.0);
   double aspect=Math.max(w,h)/Math.max(1.0,Math.min(w,h));

   String kind;
   boolean deformed=false;
   if(aspect>=6.0&&Math.min(w,h)<=20.0&&ortho>=0.75){
    kind=negative?(w>h?"canal horizontal estrecho":"canal vertical estrecho"):(w>h?"banda o regla horizontal":"barra o columna estrecha");
   }else if(circularity>=0.72&&corners>=6||circularity>=0.80){
    boolean round=aspect<=1.28;
    kind=negative?(round?"hueco circular":"hueco ovalado"):(round?"circunferencia":"óvalo");
   }else if(ortho>=0.80&&fillRatio>=0.74&&corners>=3&&corners<=6){
    kind=negative?"canal o espacio rectangular":"rectángulo o bloque alineado";
   }else if(corners==3&&fillRatio>=0.32&&fillRatio<=0.70){
    kind=negative?"hueco triangular":"triángulo";
   }else if(corners>=4&&corners<=8&&circularity>=0.46&&ortho>=0.45){
    kind=negative?("hueco poligonal de "+corners+" vértices"):(corners==4?"cuadrilátero inclinado o trapecio":"polígono de "+corners+" vértices");
    if(corners==4&&ortho<0.75)deformed=true;
   }else{
    kind=negative?"espacio irregular":"forma irregular o deforme";
    deformed=true;
   }

   String anomalyReason=null;
   if(!negative){
    if(deformed)anomalyReason="contorno irregular o inclinado";
    else if(ortho<0.62&&!kind.contains("circunferencia")&&!kind.contains("óvalo")&&!kind.contains("triángulo"))anomalyReason="bordes desviados de la ortogonalidad";
    else if(!anchors.isEmpty()){
     double bestShift=Double.POSITIVE_INFINITY;
     for(double a:anchors){
      bestShift=Math.min(bestShift,Math.min(Math.abs(minX-a),Math.abs(cx-a)));
     }
     if(bestShift>16.0&&bestShift<90.0)anomalyReason="desalineado respecto al eje de la columna";
    }
   }else{
    if(deformed&&areaFrac>=0.025)anomalyReason="espacio vacío asimétrico o recortado";
   }

   boolean isAnom=anomalyReason!=null;
   String posDesc=Geometry.position(new Geometry.Point(cx,cy));
   String sizeDesc=Math.max(1,Math.round(areaFrac*100.0))+" % del plano";
   String shapeDesc=kind+" "+posDesc+" ("+Math.round(w)+"×"+Math.round(h)+" u., ~"+sizeDesc+")";
   if(isAnom)shapeDesc+=" — anomalía: "+anomalyReason;
   out.add(new ShapeInfo(negative,isAnom,kind,shapeDesc,cx,cy,minX,minY,maxX,maxY,areaFrac,fillRatio,circularity,ortho,corners,pts));
  }
  return out;
 }

 private static List<String> buildLayoutAlerts(boolean[] closed,int w,int h,double drawW,double drawH,double[] quadrants,double hSym,double vSym,double ortho,List<ShapeInfo> pos,List<ShapeInfo> neg,List<ShapeInfo> anoms){
  List<String> alerts=new ArrayList<>();
  double leftW=quadrants[0]+quadrants[2],rightW=quadrants[1]+quadrants[3];
  double topW=quadrants[0]+quadrants[1],bottomW=quadrants[2]+quadrants[3];
  if(Math.abs(leftW-rightW)>=24.0){
   alerts.add("Peso visual desbalanceado hacia la "+(leftW>rightW?"izquierda":"derecha")+" ("+Math.round(leftW)+" % izquierda frente a "+Math.round(rightW)+" % derecha).");
  }
  if(Math.abs(topW-bottomW)>=28.0){
   alerts.add("Densidad cargada en la mitad "+(topW>bottomW?"superior":"inferior")+" ("+Math.round(topW)+" % arriba frente a "+Math.round(bottomW)+" % abajo).");
  }
  int minX=w,maxX=-1,minY=h,maxY=-1;
  for(int y=0;y<h;y++)for(int x=0;x<w;x++)if(closed[y*w+x]){
   if(x<minX)minX=x;if(x>maxX)maxX=x;if(y<minY)minY=y;if(y>maxY)maxY=y;
  }
  if(maxX>=minX){
   double lm=minX*(drawW/w),rm=(w-1-maxX)*(drawW/w);
   double tm=minY*(drawH/h),bm=(h-1-maxY)*(drawH/h);
   if(Math.abs(lm-rm)>=34.0)alerts.add("Márgenes laterales desiguales: margen izquierdo ~"+Math.round(lm)+" u. frente a derecho ~"+Math.round(rm)+" u.");
   if(Math.abs(tm-bm)>=34.0)alerts.add("Márgenes verticales desiguales: superior ~"+Math.round(tm)+" u. frente a inferior ~"+Math.round(bm)+" u.");
  }
  if(!anoms.isEmpty())alerts.add("Detectadas "+anoms.size()+" zonas deformes o fuera de alineación.");
  if(hSym<55.0&&pos.size()>=2)alerts.add("Baja simetría izquierda-derecha ("+Math.round(hSym)+" %).");
  return alerts;
 }

 private static String buildOverview(int squint,double cov,double hSym,double vSym,double ortho,double align,double cmX,double cmY,double[] q,double[] vCh,double[] hCh,List<ShapeInfo> pos,List<ShapeInfo> neg,List<ShapeInfo> anoms){
  StringBuilder sb=new StringBuilder();
  sb.append("Primer vistazo (escala ").append(SQUINT_LEVELS[squint]).append("): ");
  sb.append(pos.size()).append(pos.size()==1?" masa principal":" masas agrupadas");
  sb.append(" y ").append(neg.size()).append(neg.size()==1?" espacio negativo":" espacios negativos");
  sb.append(". Cobertura visual ").append(Math.round(cov*100.0)).append(" %. ");
  sb.append("Simetría horizontal ").append(Math.round(hSym)).append(" %, vertical ").append(Math.round(vSym)).append(" %. ");
  sb.append("Ortogonalidad ").append(Math.round(ortho)).append(" %, alineación ").append(Math.round(align)).append(" %. ");
  sb.append("Centro de masa ").append(Geometry.position(new Geometry.Point(cmX,cmY))).append(". ");
  if(vCh.length>0||hCh.length>0){
   sb.append("Canales blancos: ").append(vCh.length).append(" verticales y ").append(hCh.length).append(" horizontales. ");
  }
  if(!anoms.isEmpty())sb.append("Atención: ").append(anoms.size()).append(anoms.size()==1?" anomalía geométrica o de margen.":" anomalías geométricas o de margen.");
  else sb.append("Sin deformaciones ni bloques desalineados graves.");
  return sb.toString();
 }

 private static String buildLayoutStructure(double[] vCh,double[] hCh,List<ShapeInfo> pos,List<ShapeInfo> neg,double[] q){
  StringBuilder sb=new StringBuilder();
  sb.append("Cuadrantes (sup-izq ").append(Math.round(q[0])).append(" %, sup-der ").append(Math.round(q[1]))
    .append(" %, inf-izq ").append(Math.round(q[2])).append(" %, inf-der ").append(Math.round(q[3])).append(" %). ");
  if(vCh.length>0){
   sb.append("Divisiones verticales blancas en ");
   for(int i=0;i<vCh.length;i++){
    if(i>0)sb.append(", ");
    sb.append(Geometry.position(new Geometry.Point(vCh[i],225)));
   }
   sb.append(". ");
  }
  if(hCh.length>0){
   sb.append("Bandas horizontales blancas en ");
   for(int i=0;i<hCh.length;i++){
    if(i>0)sb.append(", ");
    sb.append(Geometry.position(new Geometry.Point(300,hCh[i])));
   }
   sb.append(". ");
  }
  if(!pos.isEmpty()){
   sb.append("Masas destacadas: ");
   for(int i=0;i<Math.min(3,pos.size());i++){
    if(i>0)sb.append("; ");
    sb.append(pos.get(i).kind).append(" ").append(Geometry.position(new Geometry.Point(pos.get(i).cx,pos.get(i).cy)));
   }
   sb.append(". ");
  }
  if(!neg.isEmpty()){
   sb.append("Espacios negativos destacados: ");
   for(int i=0;i<Math.min(2,neg.size());i++){
    if(i>0)sb.append("; ");
    sb.append(neg.get(i).kind).append(" ").append(Geometry.position(new Geometry.Point(neg.get(i).cx,neg.get(i).cy)));
   }
   sb.append('.');
  }
  return sb.toString();
 }

 private static String joinAlerts(List<String> alerts,List<ShapeInfo> anomalies){
  StringBuilder sb=new StringBuilder();
  for(int i=0;i<alerts.size();i++){
   if(i>0)sb.append(' ');
   sb.append(alerts.get(i));
  }
  if(!anomalies.isEmpty()){
   if(sb.length()>0)sb.append(' ');
   sb.append("Primera anomalía: ").append(anomalies.get(0).detail);
  }
  return sb.toString();
 }

 private static ShapeInfo nearestBoundary(Geometry.Point p,List<ShapeInfo> list,double tol){
  ShapeInfo bestShape=null;
  double best=tol;
  for(ShapeInfo s:list){
   List<Geometry.Point> c=s.contour;
   for(int i=0;i<c.size();i++){
    Geometry.Point a=c.get(i),b=c.get((i+1)%c.size());
    double d=Geometry.segmentDistance(p,a,b);
    if(d<=best){best=d;bestShape=s;}
   }
  }
  return bestShape;
 }

 private static ShapeInfo containingShape(Geometry.Point p,List<ShapeInfo> list){
  for(ShapeInfo s:list){
   if(p.x>=s.minX&&p.x<=s.maxX&&p.y>=s.minY&&p.y<=s.maxY&&Geometry.inside(p,s.toGeometryShape()))return s;
  }
  return null;
 }

 private static List<Geometry.Point> subsampledContour(List<Geometry.Point> pts,int maxPts){
  if(pts.size()<=maxPts)return pts;
  List<Geometry.Point> out=new ArrayList<>(maxPts);
  for(int i=0;i<maxPts;i++)out.add(pts.get(i*pts.size()/maxPts));
  return out;
 }

 private static double[] bounds(List<Geometry.Point> pts){
  double minX=Double.POSITIVE_INFINITY,minY=Double.POSITIVE_INFINITY,maxX=Double.NEGATIVE_INFINITY,maxY=Double.NEGATIVE_INFINITY;
  for(Geometry.Point p:pts){
   if(p.x<minX)minX=p.x;if(p.x>maxX)maxX=p.x;
   if(p.y<minY)minY=p.y;if(p.y>maxY)maxY=p.y;
  }
  return new double[]{minX,minY,maxX,maxY};
 }

 private static double contourPerimeter(List<Geometry.Point> pts){
  double sum=0;
  for(int i=0;i<pts.size();i++)sum+=pts.get(i).distance(pts.get((i+1)%pts.size()));
  return sum;
 }

 private static double orthogonalityRatio(List<Geometry.Point> pts){
  double total=0,ortho=0;
  for(int i=0;i<pts.size();i++){
   Geometry.Point a=pts.get(i),b=pts.get((i+1)%pts.size());
   double dx=b.x-a.x,dy=b.y-a.y,len=Math.hypot(dx,dy);
   if(len<1e-3)continue;
   total+=len;
   double ang=Math.abs(Math.toDegrees(Math.atan2(dy,dx)))%90.0;
   double diff=Math.min(ang,90.0-ang);
   if(diff<=13.0)ortho+=len;
  }
  return total>0?ortho/total:1.0;
 }

 private static int countSharpCorners(List<Geometry.Point> pts,double minAngleDeg){
  int n=pts.size();
  if(n<3)return n;
  int count=0;
  for(int i=0;i<n;i++){
   Geometry.Point a=pts.get((i-1+n)%n),b=pts.get(i),c=pts.get((i+1)%n);
   double v1x=b.x-a.x,v1y=b.y-a.y,v2x=c.x-b.x,v2y=c.y-b.y;
   double l1=Math.hypot(v1x,v1y),l2=Math.hypot(v2x,v2y);
   if(l1<1e-3||l2<1e-3)continue;
   double cos=Math.max(-1.0,Math.min(1.0,(v1x*v2x+v1y*v2y)/(l1*l2)));
   double turn=Math.toDegrees(Math.acos(cos));
   if(turn>=minAngleDeg)count++;
  }
  return count;
 }

 private static void fillRect(int[] px,int w,int h,int x0,int y0,int rw,int rh,int argb){
  int x1=Math.min(w,x0+rw),y1=Math.min(h,y0+rh);
  for(int y=Math.max(0,y0);y<y1;y++)for(int x=Math.max(0,x0);x<x1;x++)px[y*w+x]=argb;
 }

 private static void fillCircle(int[] px,int w,int h,int cx,int cy,int r,int argb){
  int r2=r*r;
  for(int y=Math.max(0,cy-r);y<=Math.min(h-1,cy+r);y++){
   int dy=y-cy;
   for(int x=Math.max(0,cx-r);x<=Math.min(w-1,cx+r);x++){
    int dx=x-cx;
    if(dx*dx+dy*dy<=r2)px[y*w+x]=argb;
   }
  }
 }

 private static void fillPoly(int[] px,int w,int h,double[] xy,int argb){
  int n=xy.length/2;
  for(int y=0;y<h;y++){
   for(int x=0;x<w;x++){
    double py=y+0.5,px0=x+0.5;
    boolean in=false;
    for(int i=0,j=n-1;i<n;j=i++){
     double xi=xy[i*2],yi=xy[i*2+1],xj=xy[j*2],yj=xy[j*2+1];
     if(((yi>py)!=(yj>py))&&(px0<(xj-xi)*(py-yi)/(yj-yi)+xi))in=!in;
    }
    if(in)px[y*w+x]=argb;
   }
  }
 }

 private static Map<String,Object> pt(Geometry.Point p){
  return Json.object("x",round1(p.x),"y",round1(p.y));
 }

 private static double round1(double v){return Math.round(v*10.0)/10.0;}
 private static double round2(double v){return Math.round(v*100.0)/100.0;}
}
