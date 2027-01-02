package com.custodian.field;
import java.net.*;
import java.io.*;
import org.json.*;
final class IdentityRelease {
 static void check(FieldActivity a){
  new Thread(()->{String message;HttpURLConnection c=null;
   try{c=(HttpURLConnection)new URL("https://api.github.com/repos/braydio/HeadacheLauncher/releases/latest").openConnection();c.setConnectTimeout(8000);c.setReadTimeout(8000);c.setRequestProperty("Accept","application/vnd.github+json");c.setRequestProperty("User-Agent","HeadacheLauncher");if(c.getResponseCode()==404)message="No published stable release found.";else{try(InputStream in=c.getInputStream()){ByteArrayOutputStream b=new ByteArrayOutputStream();byte[] buf=new byte[4096];int n;while((n=in.read(buf))!=-1){if(b.size()+n>1000000)throw new IOException();b.write(buf,0,n);}String tag=new JSONObject(b.toString("UTF-8")).getString("tag_name");message=IdentityPolicy.compare(tag,"2.3.8")>0?"New stable release: "+tag:"No newer stable release ("+tag+").";}}}catch(Exception e){message="Release check unavailable.";}finally{if(c!=null)c.disconnect();}
   final String result=message;a.runOnUiThread(()->{if(!a.isFinishing()&&!a.isDestroyed())a.dialogBuilder().setTitle("Release check").setMessage(result).setPositiveButton("Done",null).show();});
  },"identity-release").start();
 }
}
