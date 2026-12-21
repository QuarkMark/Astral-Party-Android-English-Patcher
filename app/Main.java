package party.en.local;
import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.widget.*;
import android.view.*;
import java.io.*;
import java.util.*;
import rikka.shizuku.Shizuku;
import static party.en.local.Engine.*;
public class Main extends Activity {
 TextView status,details;LinearLayout col;Button scan,apply,restore,launch;ProgressBar bar;
 volatile IBinder bridge;boolean busy,binding,closed;
 final Shizuku.OnRequestPermissionResultListener permission=(r,g)->runOnUiThread(()->{if(g==0)connect();else message("Access denied. Allow this app in Shizuku.");});
 final ServiceConnection connection=new ServiceConnection(){
  public void onServiceConnected(ComponentName n,IBinder b){bridge=b;binding=false;run(0);}
  public void onServiceDisconnected(ComponentName n){bridge=null;binding=false;message("Disconnected. Start Shizuku and scan again.");}
 };
 Shizuku.UserServiceArgs args;
 int dp(int i){return Math.round(i*getResources().getDisplayMetrics().density);}
 TextView label(String t,int size,int color,int top){
  TextView v=new TextView(this);v.setText(t);v.setTextColor(color);v.setTextSize(size);v.setPadding(0,dp(top),0,0);v.setLineSpacing(dp(2),1);col.addView(v);return v;
 }
 Button action(String t,int color,Runnable click){
  Button b=new Button(this);b.setAllCaps(false);b.setText(t);b.setTextSize(16);b.setTextColor(color==0xff93eddb?0xff101b2b:Color.WHITE);
  GradientDrawable shape=new GradientDrawable();shape.setColor(color);shape.setCornerRadius(dp(16));b.setBackground(shape);
  b.setOnClickListener(v->click.run());LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(54));lp.topMargin=dp(12);col.addView(b,lp);return b;
 }
 public void onCreate(Bundle state){
  super.onCreate(state);ScrollView sv=new ScrollView(this);sv.setBackgroundColor(0xff101529);
  col=new LinearLayout(this);col.setOrientation(LinearLayout.VERTICAL);col.setPadding(dp(24),dp(52),dp(24),dp(56));sv.addView(col);setContentView(sv);
  label("✦    ASTRAL PARTY    /    JP",14,0xff93eddb,0).setTypeface(Typeface.DEFAULT_BOLD);
  label("English patch",32,Color.WHITE,10).setTypeface(Typeface.DEFAULT_BOLD);
  status=label("Ready to connect",20,0xffc1b9ff,30);
  details=label("Start Shizuku, then scan the Japanese game. Scanning only reads the local files.",15,0xffc8cee4,8);details.setTextIsSelectable(true);
  bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);bar.setIndeterminate(false);bar.setMax(100);col.addView(bar);bar.setVisibility(View.INVISIBLE);
  scan=action("Connect & scan",0xff353f64,this::connect);
  apply=action("Apply English",0xff93eddb,()->confirm(1));
  restore=action("Restore Japanese",0xff353f64,()->confirm(2));
  launch=action("Launch Game",0xff353f64,()->{
   Intent intent=getPackageManager().getLaunchIntentForPackage("com.feimo.astralpartyjpn");
   if(intent==null){message("Japanese Astral Party installation not found.");return;}
   try{startActivity(intent);}catch(Exception e){message("Unable to launch Astral Party.");}
  });
  enabled(false);
  label("Backups stay on this device. Restore before clearing app data or uninstalling. Keep the game closed while applying or restoring.",14,0xffadb6d2,20);
  TextView about=label("Unofficial  •  0.1.4     /     Credits & licenses",13,0xff93eddb,18);
  about.setOnClickListener(v->{try{new AlertDialog.Builder(this).setMessage(new String(read(getAssets().open("credits.txt"),100000),"UTF-8")).setPositiveButton("Close",null).show();}catch(Exception e){message(e.toString());}});
  args=new Shizuku.UserServiceArgs(new ComponentName(this,Bridge.class)).daemon(false).tag("party.en.local.bridge").version(5).processNameSuffix("patch");
  Shizuku.addRequestPermissionResultListener(permission);
 }
 void enabled(boolean ok){for(Button b:new Button[]{apply,restore}){b.setEnabled(ok);b.setAlpha(ok?1f:.45f);}}
 void stage(int pct,String m){runOnUiThread(()->{bar.setProgress(pct);details.setText(m);});}
 void message(String m){runOnUiThread(()->details.setText(m));}
 void connect(){
  try{
   if(!Shizuku.pingBinder()){message("Start Shizuku, then tap Connect & scan.");return;}
   if(Shizuku.checkSelfPermission()!=0){Shizuku.requestPermission(12);return;}
   if(bridge!=null&&bridge.pingBinder()){run(0);return;}
   if(!binding){binding=true;message("Connecting to Shizuku…");Shizuku.bindUserService(args,connection);
    details.postDelayed(()->{if(binding){binding=false;message("Connection timed out. Check Shizuku access and retry.");}},15000);}
  }catch(Exception e){binding=false;message(e.toString());}
 }
 void confirm(int op){
  new AlertDialog.Builder(this).setTitle(op==1?"Apply English?":"Restore Japanese?")
   .setMessage("This closes Astral Party and replaces two cached resources. Finish any active match first. "+(op==1?"Originals are backed up locally. The game publisher has not confirmed permission for mods.":"A first restore of the manual 3.3.0 patch needs internet access."))
   .setNegativeButton("Cancel",null).setPositiveButton("Continue",(d,w)->run(op)).show();
 }
 protected void onDestroy(){closed=true;Shizuku.removeRequestPermissionResultListener(permission);if(!busy)disconnect();super.onDestroy();}
 void disconnect(){try{if(bridge!=null)Shizuku.unbindUserService(args,connection,true);}catch(Exception ignored){}}
 Parcel tx(int code,Parcel data)throws Exception{
  Parcel reply=Parcel.obtain();try{check(bridge!=null&&bridge.transact(code,data,reply,0),"Reconnect Shizuku");reply.readException();return reply;}
  catch(Exception e){reply.recycle();throw e;}finally{data.recycle();}
 }
 Parcel request(){Parcel d=Parcel.obtain();d.writeInterfaceToken("party.en.local");return d;}
 byte[] local(String path)throws Exception{
  Parcel d=request();d.writeString(path);Parcel r=tx(2,d);
  try{return read(new ParcelFileDescriptor.AutoCloseInputStream(ParcelFileDescriptor.CREATOR.createFromParcel(r)),24000000);}finally{r.recycle();}
 }
 void commit(String v,String[] path,String[] old,File[] files)throws Exception{
  Parcel d=request();d.writeString(v);d.writeStringArray(path);d.writeStringArray(old);
  try(ParcelFileDescriptor a=ParcelFileDescriptor.open(files[0],ParcelFileDescriptor.MODE_READ_ONLY);ParcelFileDescriptor b=ParcelFileDescriptor.open(files[1],ParcelFileDescriptor.MODE_READ_ONLY)){
   a.writeToParcel(d,0);b.writeToParcel(d,0);tx(3,d).recycle();}
 }
 void run(int op){
  if(busy)return;busy=true;launch.setEnabled(false);bar.setProgress(3);enabled(false);scan.setEnabled(false);bar.setVisibility(View.VISIBLE);status.setText("Checking game files…");message("Reading the local catalog.");
  getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
  new Thread(()->{
   try{String result=work(op);runOnUiThread(()->{bar.setProgress(100);status.setText(result);launch.setEnabled(true);enabled(true);});}
   catch(Throwable e){runOnUiThread(()->{status.setText("Stopped");message(e.toString()+"\n\nScan again before retrying.");});}
   finally{runOnUiThread(()->{busy=false;bar.setVisibility(View.INVISIBLE);scan.setEnabled(true);getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);if(closed)disconnect();});}
  }).start();
 }
 String work(int op)throws Exception{
  Parcel r=tx(1,request());String version=r.readString();r.recycle();String catName="catalog_"+version+".json";
  stage(10,"Reading catalog "+version+"…");byte[] catalog=local(catName);String[] paths=new String[2],old=new String[2],h=new String[2];
  File[] backup=new File[2],patch=new File[2];boolean[] manual=new boolean[2],active=new boolean[2];
  int count=0;SharedPreferences pref=getSharedPreferences("history",0);
  for(int i=0;i<2;i++){
   stage((op==0?35:15)+i*(op==0?40:10),i==0?"Checking interface…":"Checking game data…");
   h[i]=hash(catalog,i);paths[i]="AssetBundles/"+N[i]+"/"+h[i]+"/__data";old[i]=sha(local(paths[i]));
   backup[i]=new File(getFilesDir(),h[i]+".jp");patch[i]=new File(getFilesDir(),h[i]+".en");
   manual[i]=version.equals("3.3.0")&&legacy[i].equals(old[i]);
   active[i]=manual[i]||old[i].equals(pref.getString(h[i]+"en",""));
   if(active[i])count++;
  }
  String state=count==2?"English detected":count==1?"Mixed resources":"No recognized English patch";
  long installed=0;
  try{installed=getPackageManager().getPackageInfo("com.feimo.astralpartyjpn",0).lastUpdateTime;}catch(android.content.pm.PackageManager.NameNotFoundException ignored){}
  String now=version+"/"+installed+"/"+h[0]+"/"+h[1];
  String previous=pref.getString("seen","");
  SharedPreferences.Editor history=pref.edit().putString("seen",now);
  if(count==2)history.putString("lastEnglish",now);
  history.apply();
  if(op==0){
   message(Changes.describe(previous,now,pref.getString("lastEnglish",""),count));
   return "Version "+version;
  }
  if((op==2&&count==0)||(op==1&&count==2&&!manual[0]&&!manual[1])){message("No changes needed.");return state;}
  String android=null;
  for(int i=0;i<2;i++){
   if(backup[i].exists()&&sha(Store.bytes(backup[i])).equals(pref.getString(h[i]+"jp",""))){
    check(active[i]||old[i].equals(sha(Store.bytes(backup[i]))),"Unrecognized local modification. Nothing overwritten.");continue;}
   stage(32+10*i,"Verifying original resources for "+version+"…");
   if(android==null)android=Net.server("INT_ANDROID",version);
   byte[] orig=Net.download(android+h[i]+".bundle");String id=sha(orig);
   check(id.equals(old[i])||(manual[i]&&stock[i].equals(id))||id.equals(pref.getString(h[i]+"jp","")),"Local resource differs from verified original. Check game updates.");
   new Engine(orig);Store.save(backup[i],orig);check(pref.edit().putString(h[i]+"jp",id).commit(),"Could not save backup record");
  }
  String summary="Both files verified. You can open Astral Party.";
  if(op==1&&count==2){message("Original resources saved for offline restoration.");return state;}
  if(op==1){
   stage(52,"Fetching English interface for "+version+"…");String steam=Net.server("INT_STEAM",version);
   String enHash=hash(Net.download(steam+catName),2);Map<String,String> en=english(Net.download(steam+enHash+".bundle"));
   int total=0,missing=0;SharedPreferences.Editor edit=pref.edit();
   for(int i=0;i<2;i++){
    stage(65+13*i,i==0?"Converting interface text…":"Converting game text…");
    Engine e=new Engine(Store.bytes(backup[i]));byte[] next=e.patch(i,en);total+=e.ui+e.game;missing+=e.missing;
    Store.save(patch[i],next);edit.putString(h[i]+"en",sha(next));
   }
   check(edit.commit(),"Could not save patch record");summary=total+" entries processed. "+missing+" nonempty Japanese fallbacks. Both files verified.";
  }
  stage(90,"Closing the game and verifying both writes…");try{commit(version,paths,old,op==1?patch:backup);}
  catch(Exception err){
   File[] selected=op==1?patch:backup;
   runOnUiThread(()->{if(!isFinishing()&&!isDestroyed())new AlertDialog.Builder(this)
    .setTitle("Direct installation failed")
    .setMessage("Save a ZIP of the "+(op==1?"English":"original Japanese")+" files in Downloads for manual installation? Keep the game closed until both files are installed.")
    .setNegativeButton("Cancel",null).setPositiveButton("Save ZIP",(d,w)->exportZip(version,paths,selected,op)).show();});
   throw err;
  }
  pref.edit().putString("lastEnglish",op==1?now:"").apply();
  message(summary);return op==1?"English applied":"Japanese restored";
 }

 void exportZip(String v,String[] paths,File[] selected,int op){
  scan.setEnabled(false);status.setText("Saving ZIP…");
  new Thread(()->{
   ContentResolver cr=getContentResolver();android.net.Uri uri=null;
   try{
    String name="Astral-"+(op==1?"English":"Japanese")+"-"+v+"-"+System.currentTimeMillis()+".zip";
    ContentValues cv=new ContentValues();cv.put("_display_name",name);cv.put("mime_type","application/zip");cv.put("is_pending",1);
    uri=cr.insert(android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI,cv);
    check(uri!=null,"Unable to create download");
    try(java.util.zip.ZipOutputStream z=new java.util.zip.ZipOutputStream(cr.openOutputStream(uri))){
     for(int i=0;i<2;i++){z.putNextEntry(new java.util.zip.ZipEntry(paths[i]));z.write(Store.bytes(selected[i]));z.closeEntry();}
    }
    cv.clear();cv.put("is_pending",0);check(cr.update(uri,cv,null,null)>0,"Download not published");
    runOnUiThread(()->status.setText("Saved to Downloads"));
    message(name+"\nExtract and merge AssetBundles into com.unity.addressables. Only overwrite the two existing __data files.");
   }catch(Exception e){if(uri!=null)try{cr.delete(uri,null,null);}catch(Exception ignored){}message(e.toString());runOnUiThread(()->status.setText("Export failed"));}
   finally{runOnUiThread(()->scan.setEnabled(true));}
  }).start();
 }
}
