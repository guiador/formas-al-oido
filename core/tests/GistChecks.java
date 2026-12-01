import org.formasaloido.*;
import java.util.*;

public final class GistChecks {
 static int checks=0;
 static void check(boolean ok,String message){checks++;if(!ok)throw new AssertionError(message);}
 static void approx(double a,double b,double eps,String message){check(Math.abs(a-b)<=eps,message+" ("+a+" vs "+b+")");}
 interface Bad{void run();}
 static void rejects(Bad action,String message){boolean failed=false;try{action.run();}catch(IllegalArgumentException e){failed=true;}check(failed,message);}

 public static void main(String[] args){
  Sound.Settings settings=new Sound.Settings();
  for(int d=0;d<VisualGist.DEMOS.length;d++){
   for(int sq=0;sq<VisualGist.SQUINT_LEVELS.length;sq++){
    VisualGist.Result r=VisualGist.demo(d,sq);
    check(!r.uniform,"demo "+d+" squint "+sq+" not uniform");
    check(r.positiveCoverage>0.03&&r.positiveCoverage<0.9,"demo "+d+" coverage reasonable");
    check(r.horizontalSymmetry>=0&&r.horizontalSymmetry<=100,"hsym bounds");
    check(r.verticalSymmetry>=0&&r.verticalSymmetry<=100,"vsym bounds");
    check(r.orthogonalityScore>=0&&r.orthogonalityScore<=100,"ortho bounds");
    check(r.alignmentScore>=0&&r.alignmentScore<=100,"align bounds");
    double qSum=r.quadrants[0]+r.quadrants[1]+r.quadrants[2]+r.quadrants[3];
    approx(qSum,100.0,0.5,"quadrants sum to 100");
    check(!r.positiveShapes.isEmpty(),"positive shapes present for demo "+d+" sq="+sq);
    check(r.centerMassX>=0&&r.centerMassX<=600&&r.centerMassY>=0&&r.centerMassY<=450,"center of mass inside canvas");
    check(!r.layerGeometry(0).shapes.isEmpty(),"layer 0 geometry has shapes");
    check(r.programQuickGlance(settings).duration>0,"quick glance audio valid");
    check(r.programSymmetry(settings).duration>0,"symmetry audio valid");
    check(r.programLayer(0,settings).duration>0,"layer 0 audio valid");
    check(r.programLayer(1,settings).duration>0,"layer 1 audio valid");
    check(r.programLayer(2,settings).duration>0,"layer 2 audio valid");
   }
  }

  VisualGist.Result colFine=VisualGist.demo(0,0);
  VisualGist.Result colBlock=VisualGist.demo(0,1);
  check(colBlock.positiveShapes.size()<=colFine.positiveShapes.size(),"squint grouping merges lines or keeps bounded blocks ("+colBlock.positiveShapes.size()+" vs "+colFine.positiveShapes.size()+")");
  check(colBlock.verticalChannels>=1,"two-column layout detects vertical channel");
  boolean foundCircle=false;
  for(VisualGist.ShapeInfo s:colBlock.positiveShapes){
   if(s.kind.contains("circunferencia")||s.kind.contains("óvalo"))foundCircle=true;
  }
  check(foundCircle,"demo 0 detects circular figure alongside text blocks");

  VisualGist.Result flowAnom=VisualGist.demo(1,1);
  check(!flowAnom.anomalies.isEmpty(),"demo 1 flowchart anomaly detected");
  check(flowAnom.anomaliesReport().toLowerCase(Locale.ROOT).contains("anomal")||flowAnom.anomaliesReport().toLowerCase(Locale.ROOT).contains("irregular")||flowAnom.anomaliesReport().toLowerCase(Locale.ROOT).contains("desaline"),"anomalies report describes irregularity");

  VisualGist.Result tableAnom=VisualGist.demo(2,1);
  check(!tableAnom.anomalies.isEmpty(),"demo 2 table cell anomaly detected");

  VisualGist.Result sym=VisualGist.demo(3,1);
  check(sym.horizontalSymmetry>=78.0,"demo 3 high horizontal symmetry: "+sym.horizontalSymmetry);
  check(sym.verticalSymmetry>=70.0,"demo 3 high vertical symmetry: "+sym.verticalSymmetry);
  check(!sym.negativeShapes.isEmpty(),"demo 3 detects negative space");
  boolean foundNegCircle=false;
  for(VisualGist.ShapeInfo s:sym.negativeShapes){
   if(s.kind.contains("circular")||s.kind.contains("oval"))foundNegCircle=true;
  }
  check(foundNegCircle,"demo 3 detects central circular negative space");

  check(sym.describeAt(new Geometry.Point(-5,10),14).contains("Fuera"),"outside canvas check");
  check(sym.describeAt(new Geometry.Point(5,225),14).contains("Marco"),"frame check");
  check(sym.describeAt(new Geometry.Point(300,225),14).toLowerCase(Locale.ROOT).contains("espacio")||sym.describeAt(new Geometry.Point(300,225),14).toLowerCase(Locale.ROOT).contains("hueco"),"central hole described at center");

  String json=colBlock.json();
  check(json.contains("\"horizontalSymmetry\"")&&json.contains("\"positiveShapes\"")&&json.contains("\"negativeShapes\"")&&json.contains("\"quadrants\""),"json payload complete");
  check(colBlock.shapesReport(false).contains("Masas agrupadas"),"positive report formatted");
  check(sym.shapesReport(true).contains("Espacios negativos"),"negative report formatted");

  int[] white=new int[64*48];
  Arrays.fill(white,0xFFFFFFFF);
  VisualGist.Result empty=VisualGist.analyze(white,64,48,1);
  check(empty.uniform,"uniform image detected");
  check(empty.describeAt(new Geometry.Point(300,225),14).contains("uniforme"),"uniform touch message");

  rejects(()->VisualGist.analyze(null,10,10,0),"null pixels rejected");
  rejects(()->VisualGist.analyze(new int[10],0,10,0),"zero width rejected");
  rejects(()->VisualGist.analyze(new int[5],10,10,0),"short buffer rejected");

  System.out.println("PASS "+checks+" visual gist checks: 4 demos, 3 squint scales, symmetry, negative voids, anomalies, channels, touch and audio.");
 }
}
