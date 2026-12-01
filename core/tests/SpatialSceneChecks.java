import org.formasaloido.*;
import java.util.*;

public final class SpatialSceneChecks {
 static int checks=0;
 static void check(boolean ok,String message){checks++;if(!ok)throw new AssertionError(message);}

 public static void main(String[] args){
  SpatialScene trigScene=RightTriangle.preset(0,0,0);
  check("trig".equals(trigScene.sceneId()),"trig sceneId");
  check(trigScene.title().contains("Triángulo"),"trig title");
  check(!trigScene.geometry().shapes.isEmpty(),"trig geometry");
  check(trigScene.overview().contains("Triángulo rectángulo"),"trig overview");
  check(trigScene.describeAt(new Geometry.Point(5,225),18).contains("Marco"),"trig describeAt");
  List<SpatialScene.Overlay> trigOv=trigScene.overlays();
  check(trigOv.size()==5,"trig 5 overlays");
  check("opposite".equals(trigOv.get(0).colorRole)&&"reference".equals(trigOv.get(4).colorRole),"trig overlay color roles");
  check(trigOv.get(0).toMap().containsKey("points"),"trig overlay toMap");

  SpatialScene gistScene=VisualGist.demo(0,1);
  check("gist".equals(gistScene.sceneId()),"gist sceneId");
  check(gistScene.title().contains("Primer vistazo"),"gist title");
  check(!gistScene.geometry().shapes.isEmpty(),"gist geometry");
  check(gistScene.overview().contains("Primer vistazo"),"gist overview");
  check(gistScene.describeAt(new Geometry.Point(5,225),18).contains("Marco"),"gist describeAt");
  List<SpatialScene.Overlay> gistOv=gistScene.overlays();
  boolean hasMass=false,hasCh=false,hasCm=false;
  for(SpatialScene.Overlay o:gistOv){
   if("mass".equals(o.colorRole))hasMass=true;
   if("channel_v".equals(o.colorRole))hasCh=true;
   if("center_mass".equals(o.colorRole))hasCm=true;
  }
  check(hasMass&&hasCh&&hasCm,"gist overlays cover mass, vertical channel and center of mass");
  System.out.println("PASS "+checks+" spatial scene checks: unified contract verified for RightTriangle and VisualGist.");
 }
}
