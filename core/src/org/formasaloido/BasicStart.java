package org.formasaloido;

/** Brief four-step onboarding calibration before exposing full laboratory controls. */
public final class BasicStart {
 public static final int STEP_COUNT=4;
 private BasicStart(){}
 public static String title(int step){
  switch(step){
   case 0:return "Paso 1 de 4: Izquierda, centro y derecha";
   case 1:return "Paso 2 de 4: Arriba, centro y abajo";
   case 2:return "Paso 3 de 4: Encuentra el punto central";
   case 3:return "Paso 4 de 4: Recorre un círculo y responde";
   default:throw new IllegalArgumentException("Paso de inicio básico no válido.");
  }
 }
 public static String instruction(int step){
  switch(step){
   case 0:return "Escucharás tres señales seguidas: izquierda, centro y derecha, a media altura. Ajusta el volumen hasta que te resulte cómodo.";
   case 1:return "Escucharás tres señales verticales: arriba con tono agudo, centro y abajo con tono grave.";
   case 2:return "Hay un punto en el centro del lienzo. Escucha la referencia y búscalo en el área de trabajo.";
   case 3:return "Escucha el recorrido completo de un círculo. Presta atención a la señal final para responder si el contorno es cerrado o abierto.";
   default:throw new IllegalArgumentException("Paso de inicio básico no válido.");
  }
 }
 public static Geometry geometry(int step){
  if(step<0||step>=STEP_COUNT)throw new IllegalArgumentException("Paso de inicio básico no válido.");
  return Curriculum.scene(step==3?14:1,0,70);
 }
 public static Sound.Program program(int step,Sound.Settings settings){
  if(settings==null)throw new IllegalArgumentException("Faltan ajustes de sonido.");
  switch(step){
   case 0:return new Sound.Program(settings).pulse(new Geometry.Point(60,225),0,.55,"vertex").silence(.35).pulse(new Geometry.Point(300,225),0,.55,"vertex").silence(.35).pulse(new Geometry.Point(540,225),0,.55,"vertex");
   case 1:return new Sound.Program(settings).pulse(new Geometry.Point(300,60),0,.55,"vertex").silence(.35).pulse(new Geometry.Point(300,225),0,.55,"vertex").silence(.35).pulse(new Geometry.Point(300,390),0,.55,"vertex");
   case 2:
   case 3:return Sound.Program.contour(geometry(step),settings);
   default:throw new IllegalArgumentException("Paso de inicio básico no válido.");
  }
 }
 public static String evaluateStep4(boolean answeredClosed){
  return answeredClosed?"Correcto. Las tres notas finales indican que el círculo es una figura cerrada. Ya puedes usar Guía o activar todas las pestañas.":"El círculo es una figura cerrada: al terminar el recorrido suenan tres notas de cierre. Escúchalo otra vez para distinguir esa señal.";
 }
}
