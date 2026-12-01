package org.formasaloido;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/** Local snapshots, with bounded validation and recovery from an interrupted replacement. */
public final class LocalStore {
 public interface Validator { void check(String text) throws Exception; }
 public static final class Loaded {
  public final String text;public final boolean recovered;
  Loaded(String text,boolean recovered){this.text=text;this.recovered=recovered;}
 }
 private LocalStore(){}
 public static boolean exists(File file){return file.exists()||new File(file+".tmp").exists()||new File(file+".bak").exists();}
 public static void preserve(File file)throws IOException{File folder=new File(file.getAbsoluteFile().getParentFile(),"recovery/"+UUID.randomUUID());if(!folder.mkdirs())throw new IOException("No se pudieron conservar las copias dañadas");for(String suffix:new String[]{"",".tmp",".bak"}){File source=new File(file+suffix);if(source.isFile())Files.copy(source.toPath(),new File(folder,file.getName()+suffix).toPath());}}
 public static Loaded read(File file,int maximum,Validator validator)throws IOException{
  Exception failure=null;
  for(String suffix:new String[]{"",".tmp",".bak"}){
   File candidate=new File(file+suffix);if(!candidate.isFile())continue;
   try{
    if(candidate.length()>maximum)throw new IOException("Archivo local demasiado grande");
    ByteArrayOutputStream bytes=new ByteArrayOutputStream();
    try(InputStream in=new FileInputStream(candidate)){byte[] block=new byte[8192];int n;while((n=in.read(block))!=-1){if(bytes.size()+n>maximum)throw new IOException("Archivo local demasiado grande");bytes.write(block,0,n);}}
    String text=StandardCharsets.UTF_8.newDecoder().decode(java.nio.ByteBuffer.wrap(bytes.toByteArray())).toString();
    validator.check(text);return new Loaded(text,!suffix.isEmpty());
   }catch(Exception e){failure=e;}
  }
  throw new IOException("No hay una copia local válida",failure);
 }
 public static void write(File file,String text)throws IOException{
  File parent=file.getAbsoluteFile().getParentFile();if(!parent.isDirectory()&&!parent.mkdirs())throw new IOException("No se pudo crear el directorio local");
  File temp=new File(file+".tmp");
  try(FileOutputStream out=new FileOutputStream(temp)){out.write(text.getBytes(StandardCharsets.UTF_8));out.getFD().sync();}
  // A complete temporary snapshot remains recoverable if backup or replacement fails.
  if(file.isFile())Files.copy(file.toPath(),new File(file+".bak").toPath(),StandardCopyOption.REPLACE_EXISTING);
  Files.move(temp.toPath(),file.toPath(),StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
 }
 /** One worker, newest immutable snapshot per path; no disk work on the caller's thread. */
 public static final class Writer implements AutoCloseable {
  public interface Listener {void complete(File file,Exception failure);}
  private final Map<File,String> pending=new LinkedHashMap<>();private final Listener listener;
  private boolean busy,closed;private Thread worker;
  public Writer(Listener listener){this.listener=listener;}
  public synchronized void submit(File file,String text){
   if(closed)throw new IllegalStateException("Guardado cerrado");pending.put(file,text);
   if(worker==null){worker=new Thread(this::run,"FormasLocalStore");worker.setDaemon(true);worker.start();}notifyAll();
  }
  private void run(){while(true){File file;String text;
   synchronized(this){while(pending.isEmpty()&&!closed)try{wait();}catch(InterruptedException e){Thread.currentThread().interrupt();return;}if(pending.isEmpty())return;file=pending.keySet().iterator().next();text=pending.remove(file);busy=true;}
   Exception failure=null;try{write(file,text);}catch(Exception e){failure=e;}
   try{if(listener!=null)listener.complete(file,failure);}catch(RuntimeException ignored){}
   synchronized(this){busy=false;notifyAll();}
  }}
  public synchronized boolean flush(long milliseconds){long end=System.nanoTime()+milliseconds*1000000L;while(busy||!pending.isEmpty()){long left=end-System.nanoTime();if(left<=0)return false;try{wait(Math.max(1,left/1000000L));}catch(InterruptedException e){Thread.currentThread().interrupt();return false;}}return true;}
  public synchronized void close(){closed=true;notifyAll();}
 }
}
