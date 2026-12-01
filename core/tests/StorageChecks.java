import org.formasaloido.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public final class StorageChecks {
 static int checks;static void check(boolean b,String message){checks++;if(!b)throw new AssertionError(message);}
 static void raw(File file,String text)throws Exception{Files.write(file.toPath(),text.getBytes(StandardCharsets.UTF_8));}
 public static void main(String[] args)throws Exception{
  File root=new File(args[0]);root.mkdirs();File file=new File(root,"session.json");
  LocalStore.Validator valid=text->{Map<?,?> value=(Map<?,?>)Json.parse(text);if(!(value.get("events") instanceof List))throw new IOException("Not a session");};
  String first="{\"events\":[1]}",second="{\"events\":[1,2]}";
  LocalStore.write(file,first);LocalStore.write(file,second);check(LocalStore.read(file,1000,valid).text.equals(second),"latest complete snapshot");
  raw(file,"{broken");LocalStore.Loaded recovered=LocalStore.read(file,1000,valid);check(recovered.recovered&&recovered.text.equals(first),"corrupt primary recovers previous snapshot");
  raw(new File(file+".tmp"),second);check(LocalStore.read(file,1000,valid).text.equals(second),"complete interrupted temporary recovered before backup");
  raw(new File(file+".tmp"),"{\"events\":");check(LocalStore.read(file,1000,valid).text.equals(first),"partial temporary skipped");
  raw(file,"{\"wrong\":[]}");check(LocalStore.read(file,1000,valid).text.equals(first),"valid JSON with invalid schema skipped");
  LocalStore.preserve(file);File[] archived=new File(root,"recovery").listFiles();check(archived!=null&&archived.length==1,"unrecoverable evidence archived separately");check(new File(archived[0],"session.json.bak").isFile(),"backup preserved independently of later snapshots");
  boolean rejected=false;try{LocalStore.read(file,2,valid);}catch(IOException e){rejected=true;}check(rejected,"bounded recovery");
  File other=new File(root,"queued.json");List<Exception> errors=Collections.synchronizedList(new ArrayList<>());
  LocalStore.Writer writer=new LocalStore.Writer((path,error)->{if(error!=null)errors.add(error);});
  for(int i=0;i<2000;i++)writer.submit(other,"{\"events\":["+i+"]}");
  check(writer.flush(10000),"queue drained");check(LocalStore.read(other,1000,valid).text.contains("1999"),"latest snapshot never overtaken");
  File blocker=new File(root,"blocked");raw(blocker,"preserved");writer.submit(new File(blocker,"session.json"),second);check(writer.flush(10000),"failed write drains");check(errors.size()==1,"failure reported");check(new String(Files.readAllBytes(blocker.toPath()),StandardCharsets.UTF_8).equals("preserved"),"failed write preserves existing file");writer.close();
  rejected=false;try{writer.submit(other,first);}catch(IllegalStateException e){rejected=true;}check(rejected,"closed writer rejects data instead of losing it");
  System.out.println("PASS "+checks+" local storage checks: atomic replacement, bounded validated recovery, partial writes, coalescing, error reporting and drain.");
 }
}
