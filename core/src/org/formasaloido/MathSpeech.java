package org.formasaloido;

import java.util.*;
import java.util.regex.*;

/** Plain Spanish for any TTS backend; display text and authored notes stay intact. */
public final class MathSpeech {
 private static final Map<String,String> ABBR=new LinkedHashMap<>();
 private static final Map<String,String[]> UNITS=new LinkedHashMap<>();
 static {
  ABBR.put("aprox","aproximadamente");ABBR.put("págs","páginas");ABBR.put("pags","páginas");
  ABBR.put("pág","página");ABBR.put("pag","página");ABBR.put("núm","número");ABBR.put("num","número");
  ABBR.put("etc","etcétera");ABBR.put("sra","señora");ABBR.put("dra","doctora");ABBR.put("uds","ustedes");
  ABBR.put("art","artículo");ABBR.put("cap","capítulo");ABBR.put("tel","teléfono");
  ABBR.put("sr","señor");ABBR.put("dr","doctor");ABBR.put("ud","usted");ABBR.put("ej","ejemplo");
  UNITS.put("khz",new String[]{"kilohercio","kilohercios"});UNITS.put("mhz",new String[]{"megahercio","megahercios"});
  UNITS.put("ghz",new String[]{"gigahercio","gigahercios"});UNITS.put("hz",new String[]{"hercio","hercios"});
  UNITS.put("km",new String[]{"kilómetro","kilómetros"});UNITS.put("cm",new String[]{"centímetro","centímetros"});
  UNITS.put("mm",new String[]{"milímetro","milímetros"});UNITS.put("kg",new String[]{"kilogramo","kilogramos"});
  UNITS.put("mg",new String[]{"miligramo","miligramos"});UNITS.put("ml",new String[]{"mililitro","mililitros"});
  UNITS.put("kb",new String[]{"kilobyte","kilobytes"});UNITS.put("mb",new String[]{"megabyte","megabytes"});
  UNITS.put("gb",new String[]{"gigabyte","gigabytes"});UNITS.put("tb",new String[]{"terabyte","terabytes"});
 }
 private static final Pattern ABBR_RE=Pattern.compile("(?iu)(?<![\\p{L}0-9])(aprox|págs|pags|pág|pag|núm|num|etc|sra|dra|uds|art|cap|tel|sr|dr|ud|ej)\\.(?![\\p{L}0-9])");
 private static final Pattern UNIT_RE=Pattern.compile("(?iu)(?<![\\p{L}0-9])([0-9]+(?:[.,][0-9]+)?|uno|un)\\s*(khz|mhz|ghz|hz|km|cm|mm|kg|mg|ml|kb|mb|gb|tb)(?![\\p{L}0-9])");
 private static final Pattern EURO_RE=Pattern.compile("(?iu)(?<![\\p{L}0-9])([0-9]+(?:[.,][0-9]+)?|uno|un)\\s*€");
 private static final Pattern DOLLAR_PRE_RE=Pattern.compile("(?<![\\p{L}0-9])\\$\\s*([0-9]+(?:[.,][0-9]+)?)");
 private static final Pattern DOLLAR_POST_RE=Pattern.compile("(?iu)(?<![\\p{L}0-9])([0-9]+(?:[.,][0-9]+)?|uno|un)\\s*\\$(?![\\p{L}0-9])");
 private static final Pattern TOKENS=Pattern.compile("[0-9]+(?:[.,][0-9]+)?|(?<![\\p{L}])(?:sqrt|sin|sen|cos|tan|csc|cosec|sec|cot)(?=\\s*\\()|(?<![\\p{L}])[xXαβθ](?![\\p{L}])|[+\\-−*/×÷^=≈≤≥<>%°π√²³()€@#]");
 private static boolean isOne(String s){String t=s.toLowerCase(Locale.ROOT);return t.equals("1")||t.equals("uno")||t.equals("un");}
 private static String expandContextual(String s){
  Matcher m=ABBR_RE.matcher(s);StringBuffer sb=new StringBuffer();
  while(m.find())m.appendReplacement(sb,Matcher.quoteReplacement(ABBR.get(m.group(1).toLowerCase(Locale.ROOT))));
  m.appendTail(sb);s=sb.toString();
  m=UNIT_RE.matcher(s);sb.setLength(0);
  while(m.find()){String num=m.group(1),u=m.group(2).toLowerCase(Locale.ROOT);String[] forms=UNITS.get(u);m.appendReplacement(sb,Matcher.quoteReplacement(isOne(num)?"un "+forms[0]:num+" "+forms[1]));}
  m.appendTail(sb);s=sb.toString();
  m=EURO_RE.matcher(s);sb.setLength(0);
  while(m.find()){String num=m.group(1);m.appendReplacement(sb,Matcher.quoteReplacement(isOne(num)?"un euro":num+" euros"));}
  m.appendTail(sb);s=sb.toString();
  m=DOLLAR_PRE_RE.matcher(s);sb.setLength(0);
  while(m.find()){String num=m.group(1);m.appendReplacement(sb,Matcher.quoteReplacement(isOne(num)?"un dólar":num+" dólares"));}
  m.appendTail(sb);s=sb.toString();
  m=DOLLAR_POST_RE.matcher(s);sb.setLength(0);
  while(m.find()){String num=m.group(1);m.appendReplacement(sb,Matcher.quoteReplacement(isOne(num)?"un dólar":num+" dólares"));}
  m.appendTail(sb);return sb.toString();
 }
 public static String normalize(String text){
  if(text==null)return "";
  String expanded=expandContextual(text);
  Matcher matcher=TOKENS.matcher(expanded);StringBuffer out=new StringBuffer();
  while(matcher.find()){
   String token=matcher.group(),word;
   switch(token){
    case "x":case "X":word="equis";break;
    case "α":word="alfa";break;
    case "β":word="beta";break;
    case "θ":word="theta";break;
    case "+":word="más";break;
    case "-":case "−":word="menos";break;
    case "*":case "×":word="por";break;
    case "/":word="sobre";break;
    case "÷":word="dividido entre";break;
    case "^":word="elevado a";break;
    case "²":word="al cuadrado";break;
    case "³":word="al cubo";break;
    case "=":word="igual a";break;
    case "≈":word="aproximadamente";break;
    case "≤":word="menor o igual que";break;
    case "≥":word="mayor o igual que";break;
    case "<":word="menor que";break;
    case ">":word="mayor que";break;
    case "%":word="por ciento";break;
    case "°":word="grados";break;
    case "π":word="pi";break;
    case "€":word="euros";break;
    case "@":word="arroba";break;
    case "#":word="numeral";break;
    case "√":case "sqrt":word="raíz cuadrada de";break;
    case "sin":case "sen":word="seno de";break;
    case "cos":word="coseno de";break;
    case "tan":word="tangente de";break;
    case "csc":case "cosec":word="cosecante de";break;
    case "sec":word="secante de";break;
    case "cot":word="cotangente de";break;
    case "(":word="abre paréntesis";break;
    case ")":word="cierra paréntesis";break;
    default:word=MathLesson.number(token);
   }
   matcher.appendReplacement(out,Matcher.quoteReplacement(" "+word+" "));
  }
  matcher.appendTail(out);return out.toString().replaceAll("\\s+"," ").replaceAll(" +([.,;:])","$1").trim();
 }
 private MathSpeech(){}
}
