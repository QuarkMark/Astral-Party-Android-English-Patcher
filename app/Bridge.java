package party.en.local;
import android.os.*;
import java.io.*;
public class Bridge extends Binder {
 private final Store store=new Store(new File("/storage/emulated/0/Android/data/com.feimo.astralpartyjpn/files/com.unity.addressables"));
 public Bridge(){}
 @Override protected synchronized boolean onTransact(int code,Parcel data,Parcel reply,int flags)throws RemoteException{
  if(code==16777114){System.exit(0);return true;}
  if(code<1||code>3)return super.onTransact(code,data,reply,flags);
  String stage="list catalogs";
  try{
   data.enforceInterface("party.en.local");
   if(code==1){String v=store.latest();reply.writeNoException();reply.writeString(v);}
   if(code==2){String path=data.readString();stage="read "+path;try(ParcelFileDescriptor fd=ParcelFileDescriptor.open(store.file(path),ParcelFileDescriptor.MODE_READ_ONLY)){
    reply.writeNoException();fd.writeToParcel(reply,0);}}
   if(code==3){
    stage="read staged files";String v=data.readString();String[] paths=data.createStringArray(),old=data.createStringArray();byte[][] next=new byte[2][];
    for(int i=0;i<2;i++)next[i]=Engine.read(new ParcelFileDescriptor.AutoCloseInputStream(ParcelFileDescriptor.CREATOR.createFromParcel(data)),16000000);
    stage="close game";ProcessBuilder stop=new ProcessBuilder("/system/bin/am","force-stop","--user","0","com.feimo.astralpartyjpn");
    Engine.check(stop.start().waitFor()==0,"Force stop failed. Close the game first.");
    stage="write game cache";store.commit(v,paths,old,next);reply.writeNoException();
   }
  }catch(Exception e){reply.writeException(new IllegalStateException(stage+" / UID "+android.os.Process.myUid()+" / "+e+" / "+java.util.Arrays.toString(e.getStackTrace()).substring(0,Math.min(280,java.util.Arrays.toString(e.getStackTrace()).length()))));}
  return true;
 }
}
