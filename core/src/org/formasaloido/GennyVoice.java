package org.formasaloido;

import java.io.*;
import java.util.*;
import java.util.regex.*;

/** Offline Genny-generated Spanish word & continuous-phrase bank. No OS TTS, Python or network at runtime. */
public final class GennyVoice {
 public final int sampleRate;
 private final Map<String,byte[]> words=new HashMap<>();
 private final Map<String,byte[]> plainWords=new HashMap<>();
 private final Map<String,byte[]> phrases=new HashMap<>();
 private final Map<String,byte[]> plainPhrases=new HashMap<>();
 private final int maxPhraseWords;
 private final byte[] gap, pause;
 public GennyVoice(InputStream input)throws IOException{
  DataInputStream in=new DataInputStream(new BufferedInputStream(input));
  if(in.readInt()!=0x474e5631)throw new IOException("Banco de voz no compatible");
  sampleRate=in.readInt();int count=in.readInt();
  if(sampleRate!=16000||count<27||count>12000)throw new IOException("Cabecera de voz no válida");
  long total=0;int longestPhrase=1;
  for(int i=0;i<count;i++){
   String key=in.readUTF();int length=in.readInt();total+=length;
   if(key.length()>80||length<0||length>sampleRate*20||length%2!=0||total>100000000)throw new IOException("Banco de voz fuera de límites");
   byte[] pcm=new byte[length];in.readFully(pcm);
   if(key.startsWith("#")){
    String phrase=key.substring(1).trim();
    if(phrase.isEmpty()||phrases.put(phrase,pcm)!=null)throw new IOException("Frase duplicada en banco de voz");
    String plain=stripAccents(phrase);
    if(!plainPhrases.containsKey(plain)||phrase.equals(plain))plainPhrases.put(plain,pcm);
    int wc=phrase.split("\\s+").length;if(wc>longestPhrase)longestPhrase=wc;
   }else{
    if(words.put(key,pcm)!=null)throw new IOException("Entrada duplicada");
    String plain=stripAccents(key);
    if(!plainWords.containsKey(plain)||key.equals(plain))plainWords.put(plain,pcm);
   }
  }
  for(char c:"abcdefghijklmnñopqrstuvwxyz".toCharArray())if(!words.containsKey("@"+c))throw new IOException("Falta el alfabeto de respaldo");
  maxPhraseWords=Math.min(10,longestPhrase);
  gap=new byte[sampleRate*2/25];pause=new byte[sampleRate*2/5];
 }
 public static String stripAccents(String s){return s.replace('á','a').replace('é','e').replace('í','i').replace('ó','o').replace('ú','u').replace('ü','u');}
 public boolean contains(String word){String k=word.toLowerCase(Locale.ROOT);return words.containsKey(k)||phrases.containsKey(k);}
 public boolean containsPhrase(String phrase){if(phrase==null)return false;String k=phrase.toLowerCase(Locale.ROOT).trim().replaceAll("\\s+"," ");return phrases.containsKey(k)||plainPhrases.containsKey(stripAccents(k));}
 public int phraseCount(){return phrases.size();}
 public boolean canPronounceWord(String word){if(word==null)return false;String token=word.toLowerCase(Locale.ROOT).trim();return !token.isEmpty()&&(containsPhrase(token)||resolveToken(token)!=null);}
 private byte[] resolvePhrase(List<String> tokens,int start,int end){
  StringBuilder exactKey=new StringBuilder();
  for(int i=start;i<end;i++){if(i>start)exactKey.append(' ');exactKey.append(tokens.get(i));}
  String k=exactKey.toString();
  byte[] exact=phrases.get(k);if(exact!=null)return exact;
  return plainPhrases.get(stripAccents(k));
 }
 private List<byte[]> resolveToken(String token){
  byte[] singlePhrase=phrases.get(token);if(singlePhrase!=null)return Collections.singletonList(singlePhrase);
  byte[] exact=words.get(token);if(exact!=null)return Collections.singletonList(exact);
  String plain=stripAccents(token);
  byte[] unaccented=plainWords.get(plain);if(unaccented!=null)return Collections.singletonList(unaccented);
  if(plain.endsWith("mente")&&plain.length()>7){
   String stem=plain.substring(0,plain.length()-5);
   byte[] stemPcm=words.get(stem);if(stemPcm==null)stemPcm=plainWords.get(stem);
   byte[] mentePcm=words.get("mente");if(mentePcm==null)mentePcm=plainWords.get("mente");
   if(stemPcm!=null&&mentePcm!=null)return Arrays.asList(stemPcm,gap,mentePcm);
  }
  if(plain.endsWith("ces")&&plain.length()>4){
   byte[] singular=plainWords.get(plain.substring(0,plain.length()-3)+"z");
   if(singular!=null)return Collections.singletonList(singular);
  }
  if(plain.endsWith("es")&&plain.length()>4){
   byte[] singular=plainWords.get(plain.substring(0,plain.length()-2));
   if(singular!=null)return Collections.singletonList(singular);
  }
  if(plain.endsWith("s")&&plain.length()>3){
   byte[] singular=plainWords.get(plain.substring(0,plain.length()-1));
   if(singular!=null)return Collections.singletonList(singular);
  }
  for(int split=3;split<=plain.length()-3;split++){
   byte[] left=plainWords.get(plain.substring(0,split));
   byte[] right=plainWords.get(plain.substring(split));
   if(left!=null&&right!=null)return Arrays.asList(left,gap,right);
  }
  return null;
 }
 public List<byte[]> chunks(String text){
  if(text==null||text.length()>65536)throw new IllegalArgumentException("Texto de voz fuera de límites");
  List<String> items=new ArrayList<>();Matcher tokens=Pattern.compile("[\\p{L}]+|[.,;:!?]").matcher(MathSpeech.normalize(text));
  while(tokens.find())items.add(tokens.group().toLowerCase(Locale.ROOT));
  List<byte[]> result=new ArrayList<>();
  for(int i=0;i<items.size();){
   String token=items.get(i);
   if(token.length()==1&&".,;:!?".contains(token)){result.add(pause);i++;continue;}
   int runEnd=i;
   while(runEnd<items.size()&&!(items.get(runEnd).length()==1&&".,;:!?".contains(items.get(runEnd))))runEnd++;
   int maxSpan=Math.min(runEnd-i,maxPhraseWords);
   byte[] matchedPhrase=null;int matchedSpan=0;
   for(int span=maxSpan;span>=2;span--){
    byte[] candidate=resolvePhrase(items,i,i+span);
    if(candidate!=null){matchedPhrase=candidate;matchedSpan=span;break;}
   }
   if(matchedPhrase!=null){
    result.add(matchedPhrase);result.add(gap);i+=matchedSpan;continue;
   }
   List<byte[]> resolved=resolveToken(token);
   if(resolved!=null)result.addAll(resolved);
   else{
    byte[] cue=words.get("deletreo");if(cue!=null){result.add(cue);result.add(gap);}
    String plain=stripAccents(token);
    for(char letter:plain.toCharArray()){byte[] name=words.get("@"+letter);if(name!=null){result.add(name);result.add(gap);}}
   }
   result.add(gap);i++;
  }
  return result;
 }
}
