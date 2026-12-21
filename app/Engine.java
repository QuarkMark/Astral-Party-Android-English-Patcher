package party.en.local;
import java.io.*;
import java.util.*;
import java.util.regex.*;
import java.nio.*;
import java.security.*;
import static java.nio.charset.StandardCharsets.*;
import net.jpountz.lz4.*;
import org.json.JSONObject;

class Engine {
 static final String[] N={"9c2c156995397d00b52292463263f219","f19f4b57e00618a092c8dfc8aeb8d2fa","f138d1971657be74d0155ab4d3cae489"};
 static final String[] legacy={"2b8eec3a4238836b26dbc37f8f5f7ff07069718c9dda11fcb6a4a9c37cbdc204","226a76392447e882e12dbb92e15ebf524909a73fb03621fa8df7b5b0de71ad48"};
 static final String[] stock={"254a1079ce2236053045d8e3f1717e6b678957f469efd5c4ed28ad572be99906","5654273d0389b5adda8c5eb9e19a299f051a32bcc426e4fcce5240827315b4ed"};
 static void check(boolean b,String s)throws IOException{if(!b)throw new IOException(s);}
 static String sha(byte[] a)throws Exception{StringBuilder s=new StringBuilder();for(byte x:MessageDigest.getInstance("SHA-256").digest(a))s.append(String.format(Locale.US,"%02x",x&255));return s.toString();}
 static byte[] read(InputStream in,int limit)throws IOException{
  try(InputStream is=in){ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] a=new byte[32768];int n;
   while((n=is.read(a))!=-1){check(out.size()+n<=limit,"File too large");out.write(a,0,n);}return out.toByteArray();}
 }
 static String hash(byte[] cat,int id)throws Exception{
  byte[] raw=Base64.getMimeDecoder().decode(new JSONObject(new String(cat,UTF_8)).getString("m_ExtraDataString"));
  Pattern p=Pattern.compile("\"m_Hash\":\"([0-9a-f]{32})\"[^{}]{1,512}\"m_BundleName\":\""+N[id]+"\"");
  Set<String> hits=new HashSet<>();
  for(int j=0;j<2;j++){Matcher m=p.matcher(new String(raw,j,raw.length-j,UTF_16LE));while(m.find())hits.add(m.group(1));}
  check(hits.size()==1,"Unsupported catalog for resource "+id);return hits.iterator().next();
 }
 static final LZ4Factory factory=LZ4Factory.safeInstance();
 static byte[] dec(ByteBuffer b,int n,int size,int type)throws Exception{
  check(n>0&&n<=b.remaining()&&size>0&&size<32000000,"Invalid block");byte[] a=new byte[n];b.get(a);
  if(type==0&&size==n)return a;
  check(type==2||type==3,"Unsupported compression");byte[] x=new byte[size];
  check(factory.safeDecompressor().decompress(a,0,n,x,0,size)==size,"Short block");return x;
 }
 byte[] raw,tail,head;
 Engine(byte[] d)throws Exception{
  ByteBuffer b=ByteBuffer.wrap(d);check(new String(d,0,7,UTF_8).equals("UnityFS")&&b.getLong(30)==d.length&&b.getInt(46)==0x243,"Unsupported Unity version");
  head=Arrays.copyOf(d,64);b.position(64);ByteBuffer m=ByteBuffer.wrap(dec(b,b.getInt(38),b.getInt(42),3));
  b.position((b.position()+15)&~15);m.position(16);int count=m.getInt();check(count>0&&count<512,"Block count");
  ByteArrayOutputStream out=new ByteArrayOutputStream();
  for(int i=0;i<count;i++){int u=m.getInt(),z=m.getInt();check(u>0&&u<32000000-out.size(),"Large bundle");out.write(dec(b,z,u,m.getShort()&63));}
  tail=new byte[m.remaining()];m.get(tail);raw=out.toByteArray();
  check(!b.hasRemaining()&&ByteBuffer.wrap(tail).getInt()==1&&ByteBuffer.wrap(tail).getLong(12)==raw.length,"Bundle layout changed");
 }
 byte[] pack(byte[] r)throws Exception{
  ByteArrayOutputStream body=new ByteArrayOutputStream(),meta=new ByteArrayOutputStream();DataOutputStream m=new DataOutputStream(meta);
  m.write(new byte[16]);m.writeInt((r.length+131071)/131072);
  for(int j=0;j<r.length;j+=131072){byte[] x=Arrays.copyOfRange(r,j,Math.min(j+131072,r.length)),z=factory.fastCompressor().compress(x);
   boolean small=z.length<x.length;m.writeInt(x.length);m.writeInt(small?z.length:x.length);m.writeShort(small?3:0);body.write(small?z:x);}
  ByteBuffer.wrap(tail).putLong(12,r.length);m.write(tail);
  byte[] z=factory.fastCompressor().compress(meta.toByteArray());int off=(64+z.length+15)&~15;
  ByteBuffer o=ByteBuffer.allocate(off+body.size());o.put(head);o.put(z);o.position(off);o.put(body.toByteArray());
  o.putLong(30,o.capacity());o.putInt(38,z.length);o.putInt(42,meta.size());
  check(Arrays.equals(new Engine(o.array()).raw,r),"Repack verification failed");return o.array();
 }
 interface Edit{byte[] edit(String key,byte[] v)throws Exception;}
 byte[] transform(Edit edit)throws Exception{
  int base=ByteBuffer.wrap(raw).getInt(36);ByteBuffer le=ByteBuffer.wrap(raw).order(ByteOrder.LITTLE_ENDIAN);
  int count=le.getInt(2525);check(count>=2&&count<5000&&2532+24*count<=base,"Unsupported object table");
  byte[] tab=Arrays.copyOf(raw,base);ByteBuffer t=ByteBuffer.wrap(tab).order(ByteOrder.LITTLE_ENDIAN);
  ByteArrayOutputStream out=new ByteArrayOutputStream();int last=base;
  for(int i=2532;i<2532+24*count;i+=24){
   int start=base+(int)le.getLong(i+8),size=le.getInt(i+16);
   check(start==((last+7)&~7)&&size>=8&&size<=raw.length-start,"Object layout");last=start+size;
   int len=le.getInt(start);check(len>0&&len<512,"Object name");String key=new String(raw,start+4,len,UTF_8);
   int p=start+((len+7)&~3);while(out.size()%8!=0)out.write(0);int before=out.size();
   if(key.endsWith(".bundle"))out.write(raw,start,size);
   else{
    int l=le.getInt(p);check(l>=0&&p+4+((l+3)&~3)==last,"Text asset layout");
    byte[] v=edit.edit(key,Arrays.copyOfRange(raw,p+4,p+4+l));out.write(raw,start,p-start);
    for(int j=0;j<32;j+=8)out.write(v.length>>>j);out.write(v);while(out.size()%4!=0)out.write(0);
   }
   t.putLong(i+8,before);t.putInt(i+16,out.size()-before);
  }
  check(last==raw.length,"Trailing data");ByteBuffer.wrap(tab).putLong(24,base+out.size());
  ByteArrayOutputStream res=new ByteArrayOutputStream();res.write(tab);out.writeTo(res);return res.toByteArray();
 }
 static final Pattern text=Pattern.compile("(<string\\s+name=\"([^\"]+)\"[^>]*>)(.*?)</string>",Pattern.DOTALL);
 static String xml(byte[] v){return new String(v,UTF_8).replace("\r\n","\n");}
 static Map<String,String> english(byte[] data)throws Exception{
  Map<String,String> map=new HashMap<>();new Engine(data).transform((k,v)->{
   if(k.equals("English")){Matcher m=text.matcher(xml(v));while(m.find())check(map.put(m.group(2),m.group(3))==null,"Duplicate text");}return v;});
  check(map.size()>1000,"English text missing");return map;
 }
 static int var(ByteArrayInputStream s)throws Exception{
  int v=0;for(int i=0;i<28;i+=7){int x=s.read();check(x>=0,"Truncated field");v|=(x&127)<<i;if(x<128)return v;}throw new IOException("Invalid length");
 }
 static void put(ByteArrayOutputStream b,int tag,byte[] v)throws Exception{
  b.write(tag);int n=v.length;while(n>=128){b.write(128|(n&127));n>>>=7;}b.write(n);b.write(v);
 }
 static byte[] take(ByteArrayInputStream s,int l)throws Exception{check(l<=s.available(),"Invalid record");byte[] d=new byte[l];if(l>0)s.read(d);return d;}
 int ui,game,missing;
 byte[] records(byte[] d,int level)throws Exception{
  ByteArrayInputStream s=new ByteArrayInputStream(d);ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] en=null;
  while(s.available()>0){
   int tag=s.read();if(tag==13&&level!=0){out.write(tag);out.write(take(s,4));continue;}
   check((tag&7)==2,"Unknown STR field");byte[] v=take(s,var(s));
   if(level==0){check(tag==10||tag==18,"STR wrapper");if(tag==10)game++;v=records(v,tag==10?1:2);}
   else if(level==2){check(tag==18,"STR mirror");v=records(v,3);}
   else if(tag==26)en=v;
   else if(tag==34){check(en!=null,"Missing English field");if(en.length>0)v=en;else if(v.length>0&&level==1)missing++;}
   put(out,tag,v);
  }return out.toByteArray();
 }
 byte[] patch(int index,Map<String,String> map)throws Exception{
  byte[] r=transform((k,v)->{
   if(index==0&&k.equals("Japanese")){
    String x=xml(v);Matcher m=text.matcher(x);StringBuffer sb=new StringBuffer();
    while(m.find()){ui++;String z=map.get(m.group(2));if(z==null||z.trim().isEmpty()){z=m.group(3);if(z.equals("一覧"))z="List";else if(!z.trim().isEmpty())missing++;}
     m.appendReplacement(sb,Matcher.quoteReplacement(m.group(1)+z+"</string>"));}
    m.appendTail(sb);return sb.toString().getBytes(UTF_8);
   }
   return index==1&&k.startsWith("STR")&&v.length>0?records(v,0):v;
  });
  check((index==0?ui>1000&&missing<=ui/50:game>5000&&missing<=game/20),"Insufficient compatible English entries");
  return pack(r);
 }
}
