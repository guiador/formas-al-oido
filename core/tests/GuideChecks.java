import org.formasaloido.*;import java.util.*;
public final class GuideChecks {
 static int checks;static void check(boolean ok,String text){checks++;if(!ok)throw new AssertionError(text);}
 public static void main(String[] args)throws Exception{
  TraceDrawing drawing=new TraceDrawing();drawing.coordinate(500,400,true,"Older work");
  drawing.begin(40,300,0,"Guide");drawing.add(200,300,1000);drawing.finish(1200);drawing.begin(200,200,2000,"Guide second stroke");drawing.add(400,100,3000);drawing.finish(3200);
  Sound.Settings settings=new Sound.Settings();settings.markers=false;Sound.Program guide=drawing.playbackRange(settings,1,3);
  check(drawing.strokes().size()==3,"guide retains older work");check(guide.duration>3&&guide.duration<6,"recorded movement and bounded lift pause");
  for(Sound.Span span:guide.spans){check(span.a.x!=500&&span.b.x!=500,"old route excluded");if(span.kind.equals("line"))check(!(span.a.y==300&&span.b.y==200),"pen lift is not an invented line");}
  TraceDrawing loaded=TraceDrawing.decode(drawing.encode());check(loaded.playbackRange(settings,1,3).duration==guide.duration,"same portable format and replay timing");
  settings.speed=2;check(loaded.playbackRange(settings,1,3).duration>guide.duration,"guide can be slowed without moving points");
  for(int[] range:new int[][]{{-1,3},{1,1},{1,4}}){boolean rejected=false;try{drawing.playbackRange(settings,range[0],range[1]);}catch(IllegalArgumentException e){rejected=true;}check(rejected,"invalid or empty guide rejected");}
  drawing.undo();boolean rejected=false;try{drawing.playbackRange(settings,1,3);}catch(IllegalArgumentException e){rejected=true;}check(rejected,"changed drawing cannot silently replay another route");
  System.out.println("PASS "+checks+" guide checks: prior work, lift separation, timing, portable projects, speed and invalidated ranges.");
 }
}
