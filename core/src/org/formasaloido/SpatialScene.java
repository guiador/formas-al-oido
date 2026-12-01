package org.formasaloido;

import java.util.*;

/** Unified contract for spatial visual scenes explored by touch, keyboard, speech and audio. */
public interface SpatialScene {
 String sceneId();
 String title();
 Geometry geometry();
 String overview();
 String describeAt(Geometry.Point p,double tolerance);
 List<Overlay> overlays();

 final class Overlay {
  public final String kind;
  public final String label;
  public final String colorRole;
  public final boolean closed;
  public final boolean dashed;
  public final List<Geometry.Point> points;

  public Overlay(String kind,String label,String colorRole,boolean closed,boolean dashed,List<Geometry.Point> points){
   this.kind=kind;
   this.label=label;
   this.colorRole=colorRole;
   this.closed=closed;
   this.dashed=dashed;
   this.points=Collections.unmodifiableList(new ArrayList<>(points));
  }

  public Map<String,Object> toMap(){
   List<Map<String,Object>> pts=new ArrayList<>(points.size());
   for(Geometry.Point p:points){
    pts.add(Json.object("x",Math.round(p.x*10.0)/10.0,"y",Math.round(p.y*10.0)/10.0));
   }
   Map<String,Object> out=new LinkedHashMap<>();
   out.put("kind",kind);
   out.put("label",label);
   out.put("colorRole",colorRole);
   out.put("closed",closed);
   out.put("dashed",dashed);
   out.put("points",pts);
   return out;
  }
 }
}
