import org.formasaloido.*;
import java.util.*;

public final class TrigChecks {
 static int checks=0;
 static void check(boolean ok,String message){checks++;if(!ok)throw new AssertionError(message);}
 static void approx(double a,double b,double eps,String message){check(Math.abs(a-b)<=eps,message+" ("+a+" vs "+b+")");}
 interface Bad{void run();}
 static void rejects(Bad action,String message){boolean failed=false;try{action.run();}catch(IllegalArgumentException e){failed=true;}check(failed,message);}

 public static void main(String[] args){
  RightTriangle[] modes={
   RightTriangle.fromInputs(RightTriangle.MODE_LEGS,3,4,0,0),
   RightTriangle.fromInputs(RightTriangle.MODE_LEG_HYP,3,5,0,0),
   RightTriangle.fromInputs(RightTriangle.MODE_ANGLE_HYP,36.8698976458,5,0,0),
   RightTriangle.fromInputs(RightTriangle.MODE_ANGLE_OPP,36.8698976458,3,0,0),
   RightTriangle.fromInputs(RightTriangle.MODE_ANGLE_ADJ,36.8698976458,4,0,0)
  };
  for(RightTriangle t:modes){
   approx(t.legA,3,1e-4,"legA");
   approx(t.legB,4,1e-4,"legB");
   approx(t.hypotenuse,5,1e-4,"hypotenuse");
   approx(t.angleAlpha+t.angleBeta,90,1e-9,"complementary angles");
   double s=t.ratioValue(0),c=t.ratioValue(1),tg=t.ratioValue(2),csc=t.ratioValue(3),sec=t.ratioValue(4),cot=t.ratioValue(5);
   approx(s*s+c*c,1,1e-6,"sin^2+cos^2=1");
   approx(tg,s/c,1e-6,"tan=sin/cos");
   approx(csc,1/s,1e-6,"csc=1/sin");
   approx(sec,1/c,1e-6,"sec=1/cos");
   approx(cot,1/tg,1e-6,"cot=1/tan");
  }

  RightTriangle base=RightTriangle.preset(0,0,0);
  RightTriangle swapped=base.withReference(1);
  approx(base.oppositeLength(),swapped.adjacentLength(),1e-9,"swap ref exchanges opposite and adjacent");
  approx(base.adjacentLength(),swapped.oppositeLength(),1e-9,"swap ref exchanges adjacent and opposite");
  approx(base.hypotenuse,swapped.hypotenuse,1e-9,"hypotenuse stays constant");
  approx(base.ratioValue(0),swapped.ratioValue(1),1e-9,"sin(alpha)=cos(beta)");

  for(int p=0;p<RightTriangle.PRESETS.length;p++){
   for(int o=0;o<RightTriangle.ORIENTATIONS.length;o++){
    RightTriangle t=RightTriangle.preset(p,p%2,o);
    for(Geometry.Point q:Arrays.asList(t.vertexC,t.vertexA,t.vertexB)){
     check(q.x>=0&&q.x<=600&&q.y>=0&&q.y<=450,"vertex inside canvas p="+p+" o="+o);
    }
    for(Geometry.Point q:t.rightAngleMark()){
     check(q.x>=0&&q.x<=600&&q.y>=0&&q.y<=450,"right angle mark inside canvas");
    }
    double ux=t.vertexA.x-t.vertexC.x,uy=t.vertexA.y-t.vertexC.y;
    double vx=t.vertexB.x-t.vertexC.x,vy=t.vertexB.y-t.vertexC.y;
    approx(ux*vx+uy*vy,0,1e-6,"screen vectors perpendicular p="+p+" o="+o);
    check(t.geometry().shapes.size()==4,"geometry has 3 sides and right mark");
    check(t.closedGeometry().shapes.get(0).closed,"closed geometry for fill/negative");
   }
  }

  check(base.describeAt(base.vertexC,18).contains("90 grados"),"right angle vertex description");
  check(base.describeAt(base.referenceVertex(),18).contains("alfa"),"reference vertex description");
  Geometry.Point[] opp=base.sideEndpoints(0),adj=base.sideEndpoints(1),hyp=base.sideEndpoints(2);
  check(base.describeAt(new Geometry.Point((opp[0].x+opp[1].x)/2,(opp[0].y+opp[1].y)/2),18).contains("opuesto"),"opposite side hit");
  check(base.describeAt(new Geometry.Point((adj[0].x+adj[1].x)/2,(adj[0].y+adj[1].y)/2),18).contains("adyacente"),"adjacent side hit");
  check(base.describeAt(new Geometry.Point((hyp[0].x+hyp[1].x)/2,(hyp[0].y+hyp[1].y)/2),18).contains("Hipotenusa"),"hypotenuse hit");
  Geometry.Point centroid=new Geometry.Point((base.vertexC.x+base.vertexA.x+base.vertexB.x)/3,(base.vertexC.y+base.vertexA.y+base.vertexB.y)/3);
  check(base.describeAt(centroid,18).contains("Interior"),"interior description");
  check(base.describeAt(new Geometry.Point(5,225),18).contains("Marco"),"frame description");

  Sound.Settings settings=new Sound.Settings();
  Sound.Program pOpp=base.programSide(0,settings),pAdj=base.programSide(1,settings),pHyp=base.programSide(2,settings);
  check(pHyp.duration>pAdj.duration&&pAdj.duration>pOpp.duration,"longer side produces longer audio");
  check(base.programFull(settings).duration>0&&base.programCompareSides(settings).duration>pHyp.duration,"full and compare programs valid");
  check(base.programRightAngle(settings).duration>0&&base.programRatio(0,settings).duration>0,"right angle and ratio programs valid");
  check(base.isQuizCorrect(0,2)&&base.isQuizCorrect(1,0)&&base.isQuizCorrect(2,1),"quiz answers");
  check(base.evaluateQuiz(0,2).contains("Correcto")&&base.evaluateQuiz(0,0).contains("No corresponde"),"quiz feedback");
  check(base.json().contains("\"hypotenuse\":5")&&base.pythagorasText().contains("25"),"json and pythagoras");

  rejects(()->RightTriangle.fromInputs(RightTriangle.MODE_LEG_HYP,10,5,0,0),"cateto >= hipotenusa rejected");
  rejects(()->RightTriangle.fromInputs(RightTriangle.MODE_ANGLE_HYP,0,10,0,0),"angle <= 0 rejected");
  rejects(()->RightTriangle.fromInputs(RightTriangle.MODE_ANGLE_HYP,90,10,0,0),"angle >= 90 rejected");
  rejects(()->RightTriangle.fromInputs(RightTriangle.MODE_LEGS,-3,4,0,0),"negative side rejected");
  rejects(()->RightTriangle.fromInputs(RightTriangle.MODE_LEGS,1,100,0,0),"extreme aspect rejected");

  String spoken=MathSpeech.normalize("sin(30°) = 1/2, α + β = 90°, csc(30°)");
  check(spoken.contains("seno de")&&spoken.contains("alfa")&&spoken.contains("beta")&&spoken.contains("cosecante de"),"trig speech normalized: "+spoken);
  System.out.println("PASS "+checks+" trig checks: 5 construction modes, 6 ratios, 6 orientations, reference swap, proportional audio, touch descriptions and speech.");
 }
}
