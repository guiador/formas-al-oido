using System;
using System.Drawing;
using System.Drawing.Imaging;
using System.IO;
using System.Runtime.InteropServices;
using System.Windows.Forms;

sealed partial class FormasForm {
 const int WM_CAP_DRIVER_CONNECT=0x040a;
 const int WM_CAP_DRIVER_DISCONNECT=0x040b;
 const int WM_CAP_GRAB_FRAME=0x043c;
 const int WM_CAP_FILE_SAVEDIB=0x0419;
 [DllImport("avicap32.dll",CharSet=CharSet.Ansi)]
 static extern IntPtr capCreateCaptureWindowA(string lpszWindowName,int dwStyle,int x,int y,int nWidth,int nHeight,IntPtr hWndParent,int nID);
 [DllImport("user32.dll")]
 static extern IntPtr SendMessage(IntPtr hWnd,int Msg,IntPtr wParam,IntPtr lParam);
 [DllImport("user32.dll",CharSet=CharSet.Ansi)]
 static extern IntPtr SendMessage(IntPtr hWnd,int Msg,IntPtr wParam,string lParam);
 [DllImport("user32.dll")]
 static extern bool DestroyWindow(IntPtr hWnd);

 void CaptureCameraSnapshot(){
  if(!ready)return;
  string bmpTemp=Path.Combine(storage,"camera-"+Guid.NewGuid().ToString("N")+".bmp");
  IntPtr hwnd=IntPtr.Zero;
  bool connected=false;
  try{
   hwnd=capCreateCaptureWindowA("FormasCapture",0,0,0,640,480,Handle,0);
   if(hwnd==IntPtr.Zero||SendMessage(hwnd,WM_CAP_DRIVER_CONNECT,IntPtr.Zero,IntPtr.Zero)==IntPtr.Zero){
    Say("No se detectó una cámara web disponible en este equipo. Puedes seguir importando imágenes o usando los ejemplos incluidos.");
    return;
   }
   connected=true;
   SendMessage(hwnd,WM_CAP_GRAB_FRAME,IntPtr.Zero,IntPtr.Zero);
   SendMessage(hwnd,WM_CAP_FILE_SAVEDIB,IntPtr.Zero,bmpTemp);
  }catch{
   Say("No se detectó una cámara web disponible en este equipo. Puedes seguir importando imágenes o usando los ejemplos incluidos.");
   return;
  }finally{
   if(connected&&hwnd!=IntPtr.Zero){try{SendMessage(hwnd,WM_CAP_DRIVER_DISCONNECT,IntPtr.Zero,IntPtr.Zero);}catch{}}
   if(hwnd!=IntPtr.Zero){try{DestroyWindow(hwnd);}catch{}}
  }
  if(!File.Exists(bmpTemp)){
   Say("No se pudo capturar el fotograma de la cámara web.");
   return;
  }
  try{
   ResetGuidance();
   recordTrace.Checked=false;
   layerSelection.SelectedIndex=0;
   heightDeclared.Checked=false;
   Stop();
   string pngTemp=Path.Combine(storage,"camera-"+Guid.NewGuid().ToString("N")+".png");
   using(Image original=Image.FromFile(bmpTemp)){
    double scale=Math.Min(1,768.0/Math.Max(original.Width,original.Height));
    using(Bitmap small=new Bitmap(Math.Max(2,(int)(original.Width*scale)),Math.Max(2,(int)(original.Height*scale)))){
     using(Graphics g=Graphics.FromImage(small)){g.Clear(Color.White);g.DrawImage(original,0,0,small.Width,small.Height);}
     small.Save(pngTemp,ImageFormat.Png);
     canvas.SetBackground(small);
    }
   }
   temporary.Add(pngTemp);
   imageScene=true;
   sourceId=Guid.NewGuid().ToString("N");
   Send("IMAGE|"+B64(pngTemp)+"|0|192|0");
   Log("camera_static");
   ResetVisionForImage();
   RunLocalVision();
  }catch(Exception e){
   Say("No se pudo procesar la captura de cámara: "+e.Message);
  }finally{
   try{if(File.Exists(bmpTemp))File.Delete(bmpTemp);}catch{}
  }
 }
}
