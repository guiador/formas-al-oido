package org.formasaloido;

import java.util.*;

/** Objective geometric comparison between drawn traces and a reference geometry on the 600x450 canvas. */
public final class TraceEvaluation {
 public static final double DEFAULT_TOLERANCE=24.0;
 public static final class Result {
  public final int targetShapes,drawnStrokes;
  public final double coverage,precision,score,meanDistance,maxDistance;
  public final boolean topologyMatch;
  public final String summary;
  Result(int targetShapes,int drawnStrokes,double coverage,double precision,double score,double meanDistance,double maxDistance,boolean topologyMatch,String summary){
   this.targetShapes=targetShapes;this.drawnStrokes=drawnStrokes;this.coverage=coverage;this.precision=precision;this.score=score;this.meanDistance=meanDistance;this.maxDistance=maxDistance;this.topologyMatch=topologyMatch;this.summary=summary;
  }
  public Map<String,Object> data(){
   return Json.object("targetShapes",targetShapes,"drawnStrokes",drawnStrokes,"coverage",round1(coverage),"precision",round1(precision),"score",round1(score),"meanDistance",round1(meanDistance),"maxDistance",round1(maxDistance),"topologyMatch",topologyMatch,"summary",summary);
  }
  public String json(){return Json.write(data());}
 }
 private TraceEvaluation(){}
 private static double round1(double v){return Math.round(v*10.0)/10.0;}
 private static List<Geometry.Point> sampleGeometry(Geometry g){
  List<Geometry.Point> out=new ArrayList<>();
  for(Geometry.Shape s:g.shapes){
   if(s.points.isEmpty())continue;
   if(s.points.size()==1){out.add(s.points.get(0));continue;}
   int segments=s.points.size()-(s.closed?0:1);
   for(int i=0;i<segments;i++){
    Geometry.Point a=s.points.get(i),b=s.points.get((i+1)%s.points.size());
    double len=a.distance(b);
    int steps=Math.max(1,(int)Math.ceil(len/4.0));
    int start=i==0?0:1;
    for(int k=start;k<=steps;k++){
     double t=k/(double)steps;
     out.add(new Geometry.Point(a.x+(b.x-a.x)*t,a.y+(b.y-a.y)*t));
    }
   }
  }
  return out;
 }
 private static double minDistance(Geometry.Point p,Geometry g){
  double best=Double.POSITIVE_INFINITY;
  for(Geometry.Shape s:g.shapes){
   if(s.points.isEmpty())continue;
   if(s.points.size()==1){best=Math.min(best,p.distance(s.points.get(0)));continue;}
   int segments=s.points.size()-(s.closed?0:1);
   for(int i=0;i<segments;i++){
    Geometry.Point a=s.points.get(i),b=s.points.get((i+1)%s.points.size());
    best=Math.min(best,Geometry.segmentDistance(p,a,b));
   }
  }
  return best;
 }
 private static boolean hasClosedShape(Geometry g){
  for(Geometry.Shape s:g.shapes)if(s.closed)return true;
  return false;
 }
 public static Result compare(Geometry target,TraceDrawing drawing,double tolerance){
  if(!Double.isFinite(tolerance)||tolerance<4||tolerance>120)throw new IllegalArgumentException("La tolerancia debe estar entre 4 y 120 unidades.");
  int tShapes=target==null?0:target.shapes.size();
  int dStrokes=drawing==null?0:drawing.strokes().size();
  if(tShapes==0||dStrokes==0){
   return new Result(tShapes,dStrokes,0,0,0,0,0,false,"Se necesita una figura de fondo y al menos un trazo dibujado para comparar.");
  }
  Geometry drawn=drawing.geometry();
  List<Geometry.Point> targetSamples=sampleGeometry(target),drawnSamples=sampleGeometry(drawn);
  if(targetSamples.isEmpty()||drawnSamples.isEmpty()){
   return new Result(tShapes,dStrokes,0,0,0,0,0,false,"Se necesita una figura de fondo y al menos un trazo dibujado para comparar.");
  }
  int covered=0,accurate=0;double sumDist=0,maxDist=0;
  for(Geometry.Point p:targetSamples){
   double d=minDistance(p,drawn);
   if(d<=tolerance)covered++;
   sumDist+=d;maxDist=Math.max(maxDist,d);
  }
  for(Geometry.Point p:drawnSamples){
   double d=minDistance(p,target);
   if(d<=tolerance)accurate++;
   sumDist+=d;maxDist=Math.max(maxDist,d);
  }
  double coverage=100.0*covered/targetSamples.size();
  double precision=100.0*accurate/drawnSamples.size();
  double score=(coverage+precision)<=0?0:(2.0*coverage*precision/(coverage+precision));
  double meanDist=sumDist/(targetSamples.size()+drawnSamples.size());
  boolean topology=hasClosedShape(target)==hasClosedShape(drawn);
  String summary=String.format(Locale.ROOT,"Comparación geométrica sobre el lienzo: similitud %.1f por ciento; cobertura del objetivo %.1f por ciento; precisión del trazo %.1f por ciento; distancia media %.1f unidades y máxima %.1f unidades. Cierre de figuras: %s. Es una referencia geométrica, no una calificación clínica.",score,coverage,precision,meanDist,maxDist,topology?"coincide":"diferente");
  return new Result(tShapes,dStrokes,coverage,precision,score,meanDist,maxDist,topology,summary);
 }
}
