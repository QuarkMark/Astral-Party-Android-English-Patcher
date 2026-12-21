package party.en.local;
import java.nio.file.*;
import java.io.*;
import java.util.*;
class Round{
 public static void main(String[] args)throws Exception{
 File dir=Files.createTempDirectory("en").toFile();
 Store store=new Store(dir);
 for(String n:new String[]{"2.9.3","3.1.0","3.3.0"})new File(dir,"catalog_"+n+".json").createNewFile();
 if(!store.latest().equals("3.3.0"))throw new Error();
 String[] paths=new String[2],ids=new String[2];byte[][] orig=new byte[2][],en=new byte[2][];
 for(int i=0;i<2;i++){
 paths[i]="AssetBundles/"+Engine.N[i]+"/"+Engine.hash(Files.readAllBytes(Paths.get("upload/catalog_3.3.0.json")),i)+"/__data";
 File f=new File(dir,paths[i]);f.getParentFile().mkdirs();
 orig[i]=Files.readAllBytes(Paths.get(i==0?"upload/01-__data":"upload/03-__data"));
 en[i]=Files.readAllBytes(Paths.get("out/"+i));Store.save(f,orig[i]);ids[i]=Engine.sha(orig[i]);}
 store.commit("3.3.0",paths,ids,en);
 try{store.commit("3.3.0",paths,ids,orig);throw new Error();}catch(IOException e){System.out.println(e);}
 for(int i=0;i<2;i++)ids[i]=Engine.sha(en[i]);
 store.commit("3.3.0",paths,ids,orig);
 for(int i=0;i<2;i++)if(!Arrays.equals(Store.bytes(store.file(paths[i])),orig[i]))throw new Error();
 System.out.println("Restored both originals");
 }
}
