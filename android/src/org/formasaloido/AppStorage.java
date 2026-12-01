package org.formasaloido;

import android.content.Context;
import android.os.*;
import java.io.*;
import java.util.*;

/** Activity-local asynchronous snapshots. Error messages remain separate from transient status. */
final class AppStorage implements AutoCloseable {
 private final File root;private final LocalStore.Writer writer;private final Handler main=new Handler(Looper.getMainLooper());
 private final Map<String,String> failures=new LinkedHashMap<>();private final java.util.function.Consumer<String> notice;
 private boolean closed;
 AppStorage(Context context,java.util.function.Consumer<String> notice){root=context.getFilesDir();this.notice=notice;writer=new LocalStore.Writer((file,error)->main.post(()->{if(closed)return;if(error==null)failures.remove(file.getPath());else failures.put(file.getPath(),"No se pudo guardar "+file.getName()+". Conserva una exportación antes de cerrar.");notice.accept(String.join(" ",failures.values()));}));}
 void save(String name,String text){writer.submit(new File(root,name),text);}
 LocalStore.Loaded read(String name,int max,LocalStore.Validator validator)throws IOException{return LocalStore.read(new File(root,name),max,validator);}
 LocalStore.Loaded readWithLegacy(String name,String legacy,int max,LocalStore.Validator validator)throws IOException{try{return read(name,max,validator);}catch(IOException e){if(!exists(legacy))throw e;LocalStore.Loaded old=read(legacy,max,validator);return new LocalStore.Loaded(old.text,true);}}
 boolean exists(String name){return LocalStore.exists(new File(root,name));}
 void preserve(String name)throws IOException{LocalStore.preserve(new File(root,name));}
 void flush(){if(!writer.flush(1500))notice.accept("Guardado pendiente. Espera antes de cerrar la aplicación.");}
 public void close(){writer.close();closed=true;}
}
