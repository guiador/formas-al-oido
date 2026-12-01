package org.formasaloido;

import java.util.*;

/** Cross-platform session JSON analyzer separating objective hits from self-reports. */
public final class SessionSummary {
 private SessionSummary(){}
 public static Map<String,Object> analyze(String jsonText){
  if(jsonText==null||jsonText.trim().isEmpty())throw new IllegalArgumentException("Sesión vacía.");
  Object parsed=Json.parse(jsonText);
  if(!(parsed instanceof Map))throw new IllegalArgumentException("Formato de sesión no válido.");
  Map<?,?> root=(Map<?,?>)parsed;
  Object rawEvents=root.get("events");
  if(!(rawEvents instanceof List))throw new IllegalArgumentException("La sesión no contiene lista de eventos.");
  List<?> events=(List<?>)rawEvents;
  if(events.size()>100000)throw new IllegalArgumentException("La sesión supera el máximo de eventos analizables.");
  int figures=0,answers=0,correct=0,hints=0,ratings=0,guidedFound=0,guidedLost=0,imageAnalyses=0,cameraAnalyses=0,imageClear=0,imageComplex=0,imageLost=0,traceComparisons=0,basicStartCompleted=0,elapsedCount=0;
  double totalElapsedMs=0,totalEffort=0;
  int[] profileCounts=new int[3],profileHits=new int[3];
  for(Object item:events){
   if(!(item instanceof Map))throw new IllegalArgumentException("Evento de sesión no válido.");
   Map<?,?> e=(Map<?,?>)item;
   Object rawType=e.get("type");
   if(!(rawType instanceof String))continue;
   String type=(String)rawType;
   if("figure".equals(type)||"guided_activity".equals(type)||"random".equals(type))figures++;
   else if("hint".equals(type))hints++;
   else if("guided_self_report_found".equals(type))guidedFound++;
   else if("guided_self_report_lost".equals(type))guidedLost++;
   else if("guided_feedback".equals(type)){
    Object resp=e.get("response");
    if("found".equals(resp))guidedFound++;
    else if("lost".equals(resp))guidedLost++;
   }else if("image_analysis".equals(type)||"image_import".equals(type))imageAnalyses++;
   else if("camera_analysis".equals(type)||"camera_static".equals(type))cameraAnalyses++;
   else if("image_feedback_clear".equals(type))imageClear++;
   else if("image_feedback_complex".equals(type))imageComplex++;
   else if("image_feedback_lost".equals(type))imageLost++;
   else if("image_feedback".equals(type)){
    Object resp=e.get("response");
    if("distinguishable".equals(resp))imageClear++;
    else if("too_complex".equals(resp))imageComplex++;
    else if("lost".equals(resp))imageLost++;
   }else if("trace_compare".equals(type))traceComparisons++;
   else if("basic_start_completed".equals(type))basicStartCompleted++;
   else if("rating".equals(type)){
    Object eff=e.get("effort");
    if(eff instanceof Number){
     double n=((Number)eff).doubleValue();
     if(Double.isFinite(n)&&n>=1&&n<=5){ratings++;totalEffort+=n;}
    }
   }else if("answer".equals(type)){
    answers++;
    boolean hit=Boolean.TRUE.equals(e.get("correct"));
    if(hit)correct++;
    Object elapsed=e.get("elapsed");
    if(elapsed instanceof Number){
     double ms=((Number)elapsed).doubleValue();
     if(Double.isFinite(ms)&&ms>=0){totalElapsedMs+=ms;elapsedCount++;}
    }
    int pi=profileIndex(e);
    if(pi>=0&&pi<3){profileCounts[pi]++;if(hit)profileHits[pi]++;}
   }
  }
  double meanElapsedMs=elapsedCount==0?0.0:totalElapsedMs/elapsedCount;
  double meanEffort=ratings==0?0.0:totalEffort/ratings;
  StringBuilder text=new StringBuilder();
  text.append(figures).append(" figuras. ").append(answers).append(" respuestas evaluadas; ").append(correct).append(" correctas.");
  if(elapsedCount>0)text.append(" Tiempo medio: ").append(Math.round(meanElapsedMs/1000.0)).append(" segundos.");
  if(hints>0)text.append(" Pistas usadas: ").append(hints).append(".");
  if(ratings>0)text.append(" Esfuerzo medio: ").append(String.format(Locale.ROOT,"%.1f",meanEffort)).append(" de 5.");
  String[] labels={"Suave","Cuerda","Retro"};
  for(int i=0;i<3;i++)if(profileCounts[i]>0)text.append("\n").append(labels[i]).append(": ").append(profileHits[i]).append(" de ").append(profileCounts[i]).append(" correctas.");
  text.append("\nImágenes: ").append(imageAnalyses).append(" análisis o importaciones y ").append(cameraAnalyses).append(" capturas de cámara. Impresiones: ").append(imageClear).append(" contornos distinguibles, ").append(imageComplex).append(" demasiado detalle y ").append(imageLost).append(" pérdidas de orientación.");
  text.append("\nGuía: ").append(guidedFound).append(" impresiones de hallazgo y ").append(guidedLost).append(" pedidos de referencia.");
  if(traceComparisons>0)text.append(" Comparaciones geométricas de trazos: ").append(traceComparisons).append(".");
  if(basicStartCompleted>0)text.append(" Asistente de inicio básico completado: ").append(basicStartCompleted).append(".");
  text.append("\nLas impresiones son autoinformes y no equivalen a aciertos evaluados ni demuestran eficacia general.");
  Map<String,Object> out=new LinkedHashMap<>();
  out.put("figures",figures);
  out.put("answers",answers);
  out.put("correct",correct);
  out.put("meanElapsedMs",Math.round(meanElapsedMs));
  out.put("hints",hints);
  out.put("ratings",ratings);
  out.put("meanEffort",Math.round(meanEffort*10.0)/10.0);
  out.put("guidedFound",guidedFound);
  out.put("guidedLost",guidedLost);
  out.put("imageAnalyses",imageAnalyses);
  out.put("cameraAnalyses",cameraAnalyses);
  out.put("traceComparisons",traceComparisons);
  out.put("basicStartCompleted",basicStartCompleted);
  out.put("summary",text.toString());
  return out;
 }
 private static int profileIndex(Map<?,?> e){
  Object p=e.get("profile");
  if(p==null&&e.get("settings") instanceof Map)p=((Map<?,?>)e.get("settings")).get("profile");
  if(p instanceof Number)return ((Number)p).intValue();
  if("soft".equals(p))return 0;
  if("string".equals(p))return 1;
  if("retro".equals(p))return 2;
  return 0;
 }
 public static String describe(String jsonText){return (String)analyze(jsonText).get("summary");}
}
