package org.formasaloido;
import android.app.*;
import java.io.*;
import java.util.*;
import org.json.*;

/** Read-only history: exporting a previous session never merges it with the active one. */
final class SessionHistory {
 static final int MAX_BYTES=32*1024*1024,LIMIT=20000;
 static JSONObject parse(String text)throws Exception{
  JSONObject value=new JSONObject(text);if(!value.getString("id").matches("[a-fA-F0-9-]{16,64}"))throw new IOException("Identificador incompatible");
  JSONArray events=value.getJSONArray("events");if(events.length()>100000)throw new IOException("Demasiados registros");for(int i=0;i<events.length();i++)if(events.optJSONObject(i)==null)throw new IOException("Registro incompatible");return value;
 }
 static long modified(File file){long latest=0;for(String suffix:new String[]{"",".tmp",".bak"})latest=Math.max(latest,new File(file+suffix).lastModified());return latest;}
 static void show(Activity activity,File directory,java.util.function.Function<JSONArray,String> summary,java.util.function.Consumer<String> export,java.util.function.Consumer<String> status){
  File[] all=directory.listFiles();Map<String,File> unique=new TreeMap<>();if(all!=null)for(File file:all){String name=file.getName().replaceFirst("\\.(tmp|bak)$","");if(name.matches("session-[a-fA-F0-9-]+\\.json"))unique.put(name,new File(directory,name));}
  List<File> files=new ArrayList<>(unique.values());files.sort((a,b)->Long.compare(modified(b),modified(a)));
  if(files.isEmpty()){status.accept("Todavía no hay sesiones archivadas.");return;}String[] names=new String[files.size()];for(int i=0;i<names.length;i++)names[i]=new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm",Locale.getDefault()).format(new Date(modified(files.get(i))))+" · "+files.get(i).getName();
  new AlertDialog.Builder(activity).setTitle("Sesiones guardadas").setItems(names,(dialog,index)->{try{LocalStore.Loaded loaded=LocalStore.read(files.get(index),MAX_BYTES,SessionHistory::parse);JSONObject value=parse(loaded.text);new AlertDialog.Builder(activity).setTitle("Sesión anterior").setMessage((loaded.recovered?"Copia recuperada. ":"")+summary.apply(value.getJSONArray("events"))+"\nLa sesión actual no se modifica.").setPositiveButton("Exportar esta sesión",(d,w)->export.accept(files.get(index).getName())).setNegativeButton("Volver",null).show();}catch(Exception e){status.accept("No se pudo recuperar esta sesión.");}}).setNegativeButton("Cerrar",null).show();
 }
}
