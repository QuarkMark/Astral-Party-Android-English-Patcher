package party.en.local;
import java.net.*;
import static party.en.local.Engine.*;
import org.json.JSONObject;
import java.util.regex.*;
class Net {
 static byte[] download(String url)throws Exception{
  HttpURLConnection c=(HttpURLConnection)new URL(url).openConnection();
  c.setConnectTimeout(15000);c.setReadTimeout(35000);c.setInstanceFollowRedirects(false);c.setUseCaches(false);
  try{check(c.getResponseCode()==200,"Game server returned "+c.getResponseCode());return read(c.getInputStream(),24000000);}finally{c.disconnect();}
 }
 static String server(String route,String version)throws Exception{
  check(version.matches("[0-9.]+"),"Invalid version");
  String response=new String(download("https://selist.feimogames.com:7878/api/hotaddressExtend/get?route="+route+"&version="+version),"UTF-8");
  URL u=new URL(new JSONObject(response).getString("sourceUrl"));
  check(u.getHost().equals("seresjp.feimogames.com")&&u.getPath().matches("/"+route+"/"+Pattern.quote(version)+"/[0-9]+/?"),"Unsupported resource server or revision");
  return "https://seresjp.feimogames.com"+u.getPath().replaceAll("/$","")+"/";
 }
}
