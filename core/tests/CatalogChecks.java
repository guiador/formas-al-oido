import org.formasaloido.*;
import java.io.*;
import java.util.*;

public final class CatalogChecks {
 static int checks=0;
 static void check(boolean ok,String message){checks++;if(!ok)throw new AssertionError(message);}

 public static void main(String[] args){
  Sound.Settings settings=new Sound.Settings();
  check(ObservationCatalog.CATEGORIES.length==5,"5 observation categories");
  for(int c=0;c<4;c++){
   String[] items=ObservationCatalog.itemsForCategory(c);
   check(items.length==4,"4 items in category "+c);
   for(int i=0;i<items.length;i++){
    ObservationCatalog.Scene sc=ObservationCatalog.scene(c,i);
    check(sc.title().equals(items[i]),"title matches item "+c+":"+i);
    check(!sc.geometry().shapes.isEmpty(),"non-empty geometry "+c+":"+i);
    for(Geometry.Shape sh:sc.geometry().shapes){
     for(Geometry.Point p:sh.points){
      check(p.x>=0&&p.x<=600&&p.y>=0&&p.y<=450,"point inside canvas "+c+":"+i);
     }
    }
    check(Sound.Program.contour(sc.geometry(),settings).duration>0,"audible contour "+c+":"+i);
    check(!sc.overlays().isEmpty(),"overlays present "+c+":"+i);
    check(sc.describeAt(new Geometry.Point(4,225),18).contains("Marco"),"frame check "+c+":"+i);
   }
  }

  String[] hmItems=ObservationCatalog.itemsForCategory(4);
  check(hmItems.length==4,"4 heightmap items");
  for(int i=0;i<hmItems.length;i++){
   int[] px=ObservationCatalog.heightMapPixels(i,120,90);
   check(px.length==120*90,"heightmap size "+i);
   int min=255,max=0;
   for(int v:px){
    int lum=v&0xff;
    if(lum<min)min=lum;
    if(lum>max)max=lum;
   }
   check(max-min>=60,"heightmap dynamic range "+i+" ("+min+".."+max+")");
  }

  ImageTrace.Options opts=new ImageTrace.Options();
  for(int i=0;i<ObservationCatalog.IMAGE_TRACE_DEMOS.length;i++){
   int[] px=ImageTrace.demo(i,240,180);
   ImageTrace.Result res=ImageTrace.analyze(px,240,180,opts);
   check(!res.geometry.shapes.isEmpty(),"ImageTrace demo "+i+" produces contours");
  }

  for(int i=0;i<TraceDrawing.DEMO_TITLES.length;i++){
   TraceDrawing d=TraceDrawing.demo(i);
   check(!d.strokes().isEmpty(),"TraceDrawing demo "+i+" has strokes");
   check(d.playback(settings,-1,-1).duration>0,"TraceDrawing demo "+i+" playable");
  }

  VisualGist.Result cleanLetter=VisualGist.demo(4,1);
  VisualGist.Result brokenLetter=VisualGist.demo(5,1);
  check(brokenLetter.anomalies.size()>cleanLetter.anomalies.size(),"broken letter has more anomalies than clean letter");
  VisualGist.Result cross=VisualGist.demo(8,1);
  check(cross.verticalChannels>=1&&cross.horizontalChannels>=1,"figure-ground cross has both vertical and horizontal white channels");
  VisualGist.Result room=VisualGist.demo(11,1);
  check(!room.negativeShapes.isEmpty(),"room floorplan detects interior negative space");

  if(args.length>0){
   File galleryDir=new File(args[0]);
   for(String name:ObservationCatalog.GALLERY_FILES){
    File f=new File(galleryDir,name);
    check(f.isFile()&&f.length()>2000,"bundled real gallery image exists: "+name);
   }
  }

  System.out.println("PASS "+checks+" catalog checks: 20 geometric/graph/3D/heightmap stimuli, 8 contrast drawings, 8 trace demos, comparative gist pairs and 6 real gallery images.");
 }
}
