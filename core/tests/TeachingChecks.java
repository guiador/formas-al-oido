import org.formasaloido.*;
import java.util.*;import java.nio.charset.StandardCharsets;import java.nio.file.*;

public final class TeachingChecks {
 static int checks;
 static void check(boolean value,String message){checks++;if(!value)throw new AssertionError(message);}
 static void rejected(Map<String,Object> document,String message){try{MathTeaching.load(Json.write(document));throw new AssertionError(message);}catch(IllegalArgumentException expected){checks++;}}
 static MathTeaching sample(){MathTeaching book=new MathTeaching(new MathLesson("2x+3=11"));book.title="Igualdad: conservar el equilibrio";book.feedback="Profesor: anota aquí qué explicación cambiarías o qué paso falta.";book.mode=5;book.position=0;book.plane=4;book.x=0;book.y=-2;book.put(book.fragment(5,0),"La igualdad como equilibrio","Los dos miembros deben representar el mismo valor. Antes de avanzar, identifica el signo igual y los dos miembros.","Pregunta qué ocurriría si sólo modificáramos un lado.","");book.put(book.fragment(5,book.readings.get("development").size()-2),"Comprobar antes de terminar","Sustituye el valor encontrado en los dos miembros de la ecuación original y compara los resultados.","Dos por cuatro más tres da once.","");book.put("plane:4","Una parábola de ejemplo","Esta gráfica es una exploración independiente de la ecuación lineal. Tiene un mínimo en equis cero, ye menos dos.","Recorre sus puntos desde el extremo izquierdo.","");book.put(MathTeaching.pointTarget(4,0,-2),"Punto mínimo","Desde este punto la curva sube hacia ambos lados.","Compara un punto a la izquierda con otro a la derecha.","");return book;}
 public static void main(String[] args)throws Exception {
  MathTeaching original=sample();MathTeaching restored=MathTeaching.load(original.json());check(restored.json().equals(original.json()),"Deterministic roundtrip");check(restored.note("plane:4",1).contains("independiente"),"Plane annotations");check(restored.note(MathTeaching.pointTarget(4,0,-2),0).equals("Punto mínimo"),"Coordinate anchor");check(restored.describeTarget("fragment:5:0").equals("Pizarra progresiva, fragmento 1"),"Human-readable fragment anchor");check(restored.describeTarget("point:4:0:-20").contains("menos dos"),"Human-readable coordinate anchor");check(MathTeaching.pointTarget(4,-.05,0).equals("point:4:0:0"),"Portable half-step rounding");check(restored.mode==5&&restored.position==0&&restored.y==-2,"Restored cursor");restored.put(restored.fragment(5,0),"Nombre","Texto <script>sin ejecutar</script>","Pista","No entiendo este cambio. Ñ á π");check(MathTeaching.load(restored.json()).note(restored.fragment(5,0),3).contains("Ñ á π"),"Unicode feedback roundtrip");check(restored.note("plane:0",0).contains("No hay"),"Missing note explicit");check(!restored.json().contains("mathVoice")&&!restored.json().contains("volume"),"No forced voice preferences");
  restored.readings.get("development").set(1,"Etapa elegida por el profesor: restamos tres en ambos miembros.");check(MathTeaching.load(restored.json()).readings.get("development").get(1).equals(restored.readings.get("development").get(1)),"Authored progression preserved, not regenerated");check(((Map<?,?>)restored.data().get("exercise")).get("development").equals(restored.readings.get("development")),"Desktop receives frozen progression");
  Map<String,Object> invalid=original.document();invalid.put("schema","formas-lesson-v99");rejected(invalid,"Unknown version");invalid=original.document();invalid.put("title",null);rejected(invalid,"Missing title");invalid=original.document();invalid.put("cursor",Json.object("mode",5,"position",999,"plane",4,"x",0,"y",0));rejected(invalid,"Cursor outside stages");invalid=original.document();invalid.put("cursor",Json.object("mode",0.5,"position",0,"plane",4,"x",0,"y",0));rejected(invalid,"Fractional mode");invalid=original.document();invalid.put("cursor",Json.object("mode",5,"position",0,"plane",99,"x",0,"y",0));rejected(invalid,"Unknown scene");invalid=original.document();invalid.put("notes",Json.object("fragment:5:999",Json.object("name","a","description","b","hint","c","comment","d")));rejected(invalid,"Bad anchor");invalid=original.document();invalid.put("notes",Json.object("point:4:60:0",Json.object("name","a","description","b","hint","c","comment","d")));rejected(invalid,"Point outside canvas");invalid=original.document();invalid.put("feedback","control\u0001");rejected(invalid,"Control character");invalid=original.document();invalid.put("expression","1/0");rejected(invalid,"Invalid operation");
  try{original.put("fragment:5:0","",String.join("",Collections.nCopies(3001,"a")),"","");throw new AssertionError("Oversized annotation");}catch(IllegalArgumentException expected){checks++;}
  String oversized=String.join("",Collections.nCopies(MathTeaching.MAX_BYTES+1," "));try{MathTeaching.load(oversized);throw new AssertionError("Oversized input");}catch(IllegalArgumentException expected){checks++;}
  if(args.length>=1){
   boolean write=args.length==1||"--write".equals(args[0]);
   Path directory=Paths.get(args[args.length-1]);
   MathTeaching powers=new MathTeaching(new MathLesson("(3+2)^2+7"));
   powers.title="Jerarquía: paréntesis y potencias antes de sumar";powers.mode=5;powers.position=0;powers.plane=4;powers.x=0;powers.y=-2;
   powers.put(powers.fragment(5,0),"Reconocer el grupo","Observa el paréntesis tres más dos antes de elevar al cuadrado y antes de sumar siete.","Identifica primero qué operación está dentro del paréntesis.","");
   powers.put(powers.fragment(5,2),"La potencia actúa sobre el resultado del paréntesis","Una vez resuelto cinco, el exponente dos se aplica sólo al cinco para obtener veinticinco; el siete espera.","Compara elevar cinco antes que sumar siete.","");
   powers.put("plane:4","Crecimiento cuadrático en la parábola","Esta gráfica independiente muestra una curva cuadrática abierta hacia arriba.","Explora desde el centro hacia ambos lados.","");
   powers.put(MathTeaching.pointTarget(4,0,-2),"Vértice de la parábola","Punto más bajo del dibujo en el plano: equis cero, ye menos dos.","Sube simétricamente hacia la izquierda y hacia la derecha.","");
   MathTeaching trig=new MathTeaching(new MathLesson("sin(30)^2+cos(30)^2"));
   trig.title="Trigonometría: relación entre seno, coseno y circunferencia";trig.mode=5;trig.position=0;trig.plane=3;trig.x=3;trig.y=0;
   trig.put(trig.fragment(5,0),"Grados por defecto","Sin el prefijo rad, seno y coseno interpretan treinta en grados sexagesimales.","Comprueba primero el valor de seno de treinta.","");
   trig.put(trig.fragment(5,3),"Coincidencia numérica frente a identidad","Al sumar los cuadrados de seno y coseno de treinta el resultado numérico es uno.","Recuerda que un ejemplo numérico ilustra la identidad, no la demuestra para todo ángulo.","");
   trig.put("plane:3","Circunferencia centrada en el origen","La circunferencia unitaria escalada en el plano permite explorar simetrías en los cuatro cuadrantes.","Busca sus intersecciones con los ejes.","");
   MathTeaching fractions=new MathTeaching(new MathLesson("1/2+1/3"));fractions.title="Fracciones: hacer comparables las partes";fractions.put(fractions.fragment(5,0),"Primero, entender las partes","Una mitad y un tercio no tienen el mismo tamaño de parte. Por eso buscamos una unidad común.","Imagina dividir ambas unidades en seis partes iguales.","");fractions.put(fractions.fragment(5,3),"Mismo denominador","Tres sextos más dos sextos son cinco sextos. Conservamos el tamaño de las partes y sumamos sus cantidades.","El denominador no se suma.","");
   MathTeaching poly=new MathTeaching(new MathLesson("(x+2)*(x-3)"));
   poly.title="Producto de binomios y esquina viva del valor absoluto";poly.mode=5;poly.position=0;poly.plane=8;poly.x=0;poly.y=-2;
   poly.put(poly.fragment(5,0),"Distribuir cada término","Cada término del primer paréntesis multiplica a cada término del segundo paréntesis.","No olvides el signo negativo de menos tres.","");
   poly.put("plane:8","Esquina en pico frente a curva suave","El valor absoluto cambia bruscamente de pendiente en su vértice cero, menos dos, a diferencia del valle suave de la parábola.","Compara cómo suena pasar por cero, menos dos aquí frente a la parábola.","");
   poly.put(MathTeaching.pointTarget(8,0,-2),"Vértice en pico","Aquí termina la recta descendente izquierda y arranca la ascendente derecha.","Escucha el cambio abrupto de dirección.","");
   MathTeaching sys=new MathTeaching(new MathLesson("125/4"));
   sys.title="División con resto exacto e intersección de dos rectas";sys.mode=5;sys.position=0;sys.plane=12;sys.x=1;sys.y=2;
   sys.put(sys.fragment(5,0),"Bajar cifras por orden posicional","Dividimos de izquierda a derecha conservando el resto como fracción exacta ciento veinticinco cuartos.","Treinta y uno por cuatro da ciento veinticuatro y sobra uno.","");
   sys.put("plane:12","Sistema de dos rectas secantes","Dos rectas de distinta pendiente se cortan en un único punto común que satisface ambas ecuaciones.","Sigue una recta y luego la otra hasta hallar dónde coinciden.","");
   sys.put(MathTeaching.pointTarget(12,1,2),"Punto de intersección (1, 2)","En equis uno, ye dos se cruzan ye igual a equis más uno y ye igual a menos equis más tres.","Uno más uno es dos, y menos uno más tres también es dos.","");
   if(write){
    Files.createDirectories(directory);
    Files.write(directory.resolve("ecuacion-con-anotaciones.fao"),sample().json().getBytes(StandardCharsets.UTF_8));
    Files.write(directory.resolve("fracciones-con-anotaciones.fao"),fractions.json().getBytes(StandardCharsets.UTF_8));
    Files.write(directory.resolve("potencias-y-jerarquia.fao"),powers.json().getBytes(StandardCharsets.UTF_8));
    Files.write(directory.resolve("trigonometria-y-circunferencia.fao"),trig.json().getBytes(StandardCharsets.UTF_8));
    Files.write(directory.resolve("binomios-y-valor-absoluto.fao"),poly.json().getBytes(StandardCharsets.UTF_8));
    Files.write(directory.resolve("division-y-sistema-de-rectas.fao"),sys.json().getBytes(StandardCharsets.UTF_8));
   }
   for(String name:Arrays.asList("ecuacion-con-anotaciones.fao","fracciones-con-anotaciones.fao","potencias-y-jerarquia.fao","trigonometria-y-circunferencia.fao","binomios-y-valor-absoluto.fao","division-y-sistema-de-rectas.fao")){
    Path fao=directory.resolve(name);check(Files.isRegularFile(fao),"missing asset FAO: "+name);
    String raw=new String(Files.readAllBytes(fao),StandardCharsets.UTF_8);
    check(MathTeaching.load(raw).json().equals(raw),"asset FAO roundtrip: "+name);
   }
  }
  System.out.println("PASS "+checks+" teaching checks: authored stages, coordinate/fragment anchors, feedback, inert text, cursor, bounds and portable FAO roundtrip.");
 }
}
