package party.en.local;
import java.nio.file.*;
class Test{public static void main(String[] args)throws Exception{
 byte[] c=Files.readAllBytes(Paths.get("upload/catalog_3.3.0.json"));System.out.println(Engine.hash(Files.readAllBytes(Paths.get("/tmp/livecat")),2));
 var map=Engine.english(Files.readAllBytes(Paths.get("upload/__data")));
 for(int i=0;i<2;i++){System.out.println(Engine.hash(c,i));Engine e=new Engine(Files.readAllBytes(Paths.get(i==0?"upload/01-__data":"upload/03-__data")));byte[] a=e.patch(i,map);System.out.println(e.ui+" "+e.game+" "+e.missing);Files.write(Paths.get("out/"+i),a);}
}}
