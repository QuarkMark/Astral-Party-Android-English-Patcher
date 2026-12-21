package party.en.local;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import static party.en.local.Engine.*;
class Store {
 final File dir;
 Store(File d){dir=d;}
 static int compare(String a,String b){
  String[] x=a.split("\\."),y=b.split("\\.");
  for(int i=0;i<Math.min(x.length,y.length);i++){int c=Integer.compare(Integer.parseInt(x[i]),Integer.parseInt(y[i]));if(c!=0)return c;}
  return Integer.compare(x.length,y.length);
 }
 String latest()throws Exception{
  String best=null;String[] list=dir.list();check(list!=null,"Can't read the game folder. Check Shizuku and open the Japanese game once.");
  for(String n:list)if(n.matches("catalog_[0-9]{1,6}(\\.[0-9]{1,6}){1,5}\\.json")){
   String v=n.substring(8,n.length()-5);if(best==null||compare(v,best)>0)best=v;}
  check(best!=null,"No downloaded catalog. Finish the game update first.");return best;
 }
 File file(String rel)throws Exception{
  check(rel.matches("catalog_[0-9.]+\\.json|AssetBundles/("+N[0]+"|"+N[1]+")/[0-9a-f]{32}/__data"),"Unexpected target");
  File f=dir;
  for(String part:rel.split("/")){
   f=new File(f,part);
   check(!Files.isSymbolicLink(f.toPath()),"Unexpected symbolic link");
  }
  check(f.isFile(),"Resource missing. Finish downloading game data.");return f;
 }
 static byte[] bytes(File f)throws Exception{return read(new FileInputStream(f),24000000);}
 static void save(File f,byte[] a)throws Exception{
  File tmp=new File(f.getParentFile(),"ap_en_"+UUID.randomUUID()+".tmp");
  check(tmp.createNewFile(),"Could not stage backup");
  try{
   try(FileOutputStream o=new FileOutputStream(tmp)){o.write(a);o.getFD().sync();}
   check(Arrays.equals(a,bytes(tmp)),"Write validation failed");
   Files.move(tmp.toPath(),f.toPath(),StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
  }finally{tmp.delete();}
 }
 void commit(String version,String[] path,String[] before,byte[][] after)throws Exception{
  check(latest().equals(version),"Version changed during operation");File[] files=new File[2];byte[][] old=new byte[2][];
  for(int i=0;i<2;i++){
   check(path[i].startsWith("AssetBundles/"+N[i]+"/"),"Unexpected resource");
   files[i]=file(path[i]);old[i]=bytes(files[i]);check(sha(old[i]).equals(before[i]),"Game files changed. Scan again.");
  }
  try(java.nio.channels.FileChannel a=open(files[0]);java.nio.channels.FileChannel b=open(files[1])){
   java.nio.channels.FileChannel[] handles={a,b};
   for(int i=0;i<2;i++)check(Arrays.equals(old[i],bytes(files[i])),"Changed before write");
   int done=0;
   try{
    for(int i=0;i<2;i++){
     if(Arrays.equals(old[i],after[i]))continue;
     done=i+1;write(handles[i],after[i]);
     check(Arrays.equals(bytes(files[i]),after[i]),"Readback failed");
    }
   }catch(Exception e){
    boolean failed=false;
    for(int i=done-1;i>=0;i--)try{write(handles[i],old[i]);check(Arrays.equals(bytes(files[i]),old[i]),"Rollback failed");}catch(Exception err){failed=true;}
    if(failed)throw new IOException("Rollback incomplete. Restore from backup before playing.",e);
    throw e;
   }
  }
 }
 static java.nio.channels.FileChannel open(File f)throws IOException{
  try{return java.nio.channels.FileChannel.open(f.toPath(),StandardOpenOption.READ,StandardOpenOption.WRITE,LinkOption.NOFOLLOW_LINKS);}
  catch(IOException e){throw new IOException("Cannot open existing cache for writing. Neither file was changed. "+e);}
 }
 static void write(java.nio.channels.FileChannel c,byte[] data)throws IOException{
  c.position(0);java.nio.ByteBuffer b=java.nio.ByteBuffer.wrap(data);
  while(b.hasRemaining())check(c.write(b)>0,"Short write");
  c.truncate(data.length);c.force(true);
 }
}
