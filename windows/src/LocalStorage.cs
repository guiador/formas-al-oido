using System;using System.IO;using System.Text;using System.Collections.Generic;using System.Threading;

static class LocalTextStore {
 public static bool Exists(string path){return File.Exists(path)||File.Exists(path+".tmp")||File.Exists(path+".bak");}
 public static void Preserve(string path){string folder=Path.Combine(Path.GetDirectoryName(path),"recovery",Guid.NewGuid().ToString("N"));Directory.CreateDirectory(folder);foreach(string suffix in new[]{"",".tmp",".bak"})if(File.Exists(path+suffix))File.Copy(path+suffix,Path.Combine(folder,Path.GetFileName(path)+suffix));}
 public static string Read(string path,int max,Action<string> validate,out bool recovered){
  Exception failure=null;foreach(string suffix in new[]{"",".tmp",".bak"})try{string candidate=path+suffix;if(!File.Exists(candidate))continue;if(new FileInfo(candidate).Length>max)throw new InvalidDataException("Archivo demasiado grande");string text=File.ReadAllText(candidate,new UTF8Encoding(false,true));validate(text);recovered=suffix.Length>0;return text;}catch(Exception e){failure=e;}
  throw new IOException("No hay una copia local válida.",failure);
 }
 public static void Write(string path,string text){
  Directory.CreateDirectory(Path.GetDirectoryName(Path.GetFullPath(path)));string temp=path+".tmp";byte[] bytes=new UTF8Encoding(false).GetBytes(text);
  using(var output=new FileStream(temp,FileMode.Create,FileAccess.Write,FileShare.None)){output.Write(bytes,0,bytes.Length);output.Flush(true);}
  if(File.Exists(path))File.Replace(temp,path,path+".bak");else File.Move(temp,path);
 }
}

sealed class SnapshotWriter : IDisposable {
 readonly object gate=new object();readonly Dictionary<string,string> pending=new Dictionary<string,string>();readonly Action<string,Exception> complete;bool running,closed;
 public SnapshotWriter(Action<string,Exception> complete){this.complete=complete;}
 public void Submit(string path,string text){lock(gate){if(closed)throw new ObjectDisposedException("SnapshotWriter");pending[path]=text;if(!running){running=true;ThreadPool.QueueUserWorkItem(Drain);}}}
 void Drain(object ignored){while(true){string path=null,text=null;lock(gate){if(pending.Count==0){running=false;Monitor.PulseAll(gate);return;}foreach(var item in pending){path=item.Key;text=item.Value;break;}pending.Remove(path);}Exception error=null;try{LocalTextStore.Write(path,text);}catch(Exception e){error=e;}try{if(complete!=null)complete(path,error);}catch{} }}
 public bool Flush(int milliseconds){var timer=System.Diagnostics.Stopwatch.StartNew();lock(gate){while(running||pending.Count>0){int left=milliseconds-(int)timer.ElapsedMilliseconds;if(left<=0)return false;Monitor.Wait(gate,left);}return true;}}
 public void Dispose(){lock(gate){closed=true;}}
}
