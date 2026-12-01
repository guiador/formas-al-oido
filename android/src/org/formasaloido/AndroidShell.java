package org.formasaloido;

import android.app.AlertDialog;
import android.content.*;
import android.graphics.*;
import android.os.*;
import java.io.*;
import java.util.*;

/** Shared Android helpers for sound preferences, haptics, viewport geometry, gallery assets and catalog dialogs. */
final class AndroidShell {
 private AndroidShell(){}

 static void loadSoundSettings(Context ctx,Sound.Settings sound){
  SharedPreferences p=ctx.getSharedPreferences("preferences",Context.MODE_PRIVATE);
  sound.lowHz=p.getFloat("lowHz",180);
  sound.highHz=p.getFloat("highHz",720);
  sound.pitch=p.getFloat("pitch",0.65f);
  sound.pause=p.getFloat("pause",0.18f);
  sound.markers=p.getBoolean("markers",true);
  sound.monoLateral=p.getBoolean("monoLateral",true);
  sound.profile=p.getInt("profile",0);
  sound.spatial=p.getInt("spatial",1);
  sound.volume=p.getFloat("volume",0.28f);
  sound.width=p.getFloat("width",65);
  sound.elevation=p.getFloat("elevation",35);
  sound.speed=p.getFloat("speed",1);
  sound.brightness=p.getFloat("brightness",0.6f);
  sound.swap=p.getBoolean("swap",false);
  sound.monoAmount=p.getFloat("monoAmount",0.7f);
 }

 static void vibrate(Context ctx,int ms){
  Vibrator v=(Vibrator)ctx.getSystemService(Context.VIBRATOR_SERVICE);
  if(v==null||!v.hasVibrator())return;
  if(Build.VERSION.SDK_INT>=26)v.vibrate(VibrationEffect.createOneShot(ms,VibrationEffect.DEFAULT_AMPLITUDE));
  else v.vibrate(ms);
 }

 static RectF viewport(int width,int height,int padPx){
  float w=Math.max(1,width-padPx*2f),h=Math.max(1,height-padPx*2f);
  float scale=Math.min(w/600f,h/450f);
  float vw=600f*scale,vh=450f*scale;
  float left=(width-vw)/2f,top=(height-vh)/2f;
  return new RectF(left,top,left+vw,top+vh);
 }

 static File activeImageFile(Context ctx){
  return new File(ctx.getFilesDir(),"image-current.png");
 }

 static Bitmap decodeGalleryAsset(Context ctx,int index)throws IOException{
  int idx=Math.floorMod(index,ObservationCatalog.GALLERY_FILES.length);
  String assetPath="gallery/"+ObservationCatalog.GALLERY_FILES[idx];
  Bitmap raw;
  try(InputStream in=ctx.getAssets().open(assetPath)){
   BitmapFactory.Options opts=new BitmapFactory.Options();
   opts.inPreferredConfig=Bitmap.Config.ARGB_8888;
   raw=BitmapFactory.decodeStream(in,null,opts);
  }
  if(raw==null)throw new IOException("No se pudo abrir la imagen de galería "+assetPath);
  Bitmap opaque=Bitmap.createBitmap(raw.getWidth(),raw.getHeight(),Bitmap.Config.ARGB_8888);
  Canvas c=new Canvas(opaque);
  c.drawColor(Color.WHITE);
  c.drawBitmap(raw,0,0,null);
  raw.recycle();
  return opaque;
 }

 static void showObservationDialog(final Context ctx,final java.util.function.Consumer<ObservationCatalog.Scene> onPick){
  String[] cats=Arrays.copyOf(ObservationCatalog.CATEGORIES,4);
  new AlertDialog.Builder(ctx)
   .setTitle("Catálogo de observación · Categoría")
   .setItems(cats,(d1,cat)->{
    String[] scenes=ObservationCatalog.itemsForCategory(cat);
    new AlertDialog.Builder(ctx)
     .setTitle(cats[cat])
     .setItems(scenes,(d2,idx)->onPick.accept(ObservationCatalog.scene(cat,idx)))
     .setNegativeButton("Volver",null)
     .show();
   })
   .setNegativeButton("Cancelar",null)
   .show();
 }

 static void showGalleryDialog(Context ctx,final java.util.function.IntConsumer onPick){
  new AlertDialog.Builder(ctx)
   .setTitle("Galería incluida (CC0 y Dominio público, sin conexión)")
   .setItems(ObservationCatalog.GALLERY_TITLES,(d,n)->onPick.accept(n))
   .setNegativeButton("Cancelar",null)
   .show();
 }
}
