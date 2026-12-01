import org.formasaloido.*;import java.util.*;
public final class DraftChecks {
 static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
 public static void main(String[] args){MathTeaching book=new MathTeaching(new MathLesson("2x+3=11"));String target=book.fragment(5,0);book.put(target,"Equilibrio","Conservar igualdad","Pista","Pregunta docente");book.title="Mi lección";book.position=1;
  MathDraft original=new MathDraft(book,"(1+",Arrays.asList("28+17","2x+3=11"),2,target),restored=MathDraft.load(original.json());check(restored.book.lesson.result.equals("x = 4"),"prepared lesson retained");check(restored.input.equals("(1+"),"unprepared invalid input retained without evaluation");check(restored.book.note(target,3).equals("Pregunta docente"),"unfinished note editor captured");check(restored.history.size()==2&&restored.book.position==1&&restored.listening==2,"history and cursor restored");check(MathTeaching.load(restored.book.json()).title.equals("Mi lección"),"portable FAO unchanged");
  for(String invalid:new String[]{original.json().replace("formas-math-draft-v1","bad"),original.json().replace("\"listening\":2","\"listening\":2.5"),original.json().replace("28+17","bad-function(3)"),original.json().replace("fragment:5:0","fragment:5:999")}){boolean rejected=false;try{MathDraft.load(invalid);}catch(IllegalArgumentException e){rejected=true;}check(rejected,"invalid draft rejected");}
  System.out.println("PASS math drafts: prepared/pending input, notes, history, cursor, unchanged FAO and rejected invalid state.");
 }
}
