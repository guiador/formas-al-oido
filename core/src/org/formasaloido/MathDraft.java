package org.formasaloido;
import java.util.*;import java.nio.charset.StandardCharsets;

/** A private recoverable draft; the portable lesson format stays unchanged. */
public final class MathDraft {
 public static final int MAX_BYTES=1048576;
 public final MathTeaching book;public final String input,editingKey;public final int listening;public final List<String> history;
 public MathDraft(MathTeaching book,String input,List<String> history,int listening,String editingKey){
  if(book==null||input==null||input.length()>160||history==null||history.size()>20||listening<0||listening>2||editingKey==null)throw new IllegalArgumentException("Borrador incompatible");
  book.json();if(!editingKey.isEmpty())book.describeTarget(editingKey);for(String expression:history)new MathLesson(expression);
  this.book=book;this.input=input;this.history=new ArrayList<>(history);this.listening=listening;this.editingKey=editingKey;
 }
 public Map<String,Object> document(){return Json.object("schema","formas-math-draft-v1","book",book.document(),"input",input,"history",history,"listening",listening,"editingKey",editingKey);}
 public String json(){String text=Json.write(document());if(text.getBytes(StandardCharsets.UTF_8).length>MAX_BYTES)throw new IllegalArgumentException("Borrador demasiado grande");return text;}
 public static MathDraft load(String text){
  if(text==null||text.getBytes(StandardCharsets.UTF_8).length>MAX_BYTES)throw new IllegalArgumentException("Borrador demasiado grande");Object raw=Json.parse(text);if(!(raw instanceof Map))throw new IllegalArgumentException("Borrador incompatible");Map<?,?> value=(Map<?,?>)raw;
  if(!"formas-math-draft-v1".equals(value.get("schema"))||!(value.get("input") instanceof String)||!(value.get("editingKey") instanceof String)||!(value.get("history") instanceof List)||!(value.get("listening") instanceof Number))throw new IllegalArgumentException("Borrador incompatible");
  List<String> history=new ArrayList<>();for(Object item:(List<?>)value.get("history")){if(!(item instanceof String))throw new IllegalArgumentException("Historial incompatible");history.add((String)item);}
  double listening=((Number)value.get("listening")).doubleValue();if(listening!=Math.rint(listening))throw new IllegalArgumentException("Modo incompatible");return new MathDraft(MathTeaching.load(Json.write(value.get("book"))),(String)value.get("input"),history,(int)listening,(String)value.get("editingKey"));
 }
}
