package com.custodian.field;
import android.app.Activity;
import android.content.*;
import android.net.Uri;
import android.widget.Toast;
import org.json.*;
import java.io.*;
import java.util.*;
final class IdentityBackup {
 static final int EXPORT=8391,IMPORT=8392;
 static void choose(FieldActivity a,boolean export){
  Intent i=new Intent(export?Intent.ACTION_CREATE_DOCUMENT:Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("application/json");
  if(export)i.putExtra(Intent.EXTRA_TITLE,"Headache-Identity.json");
  try{a.startActivityForResult(i,export?EXPORT:IMPORT);}catch(RuntimeException e){Toast.makeText(a,"No document provider",Toast.LENGTH_SHORT).show();}
 }
 static void migrate(SharedPreferences p){if(!p.contains("identitySchema"))p.edit().putInt("identitySchema",IdentityPolicy.SCHEMA).apply();}
 static JSONObject encode(SharedPreferences p)throws JSONException{
  JSONObject root=new JSONObject(),values=new JSONObject();root.put("schema",IdentityPolicy.SCHEMA);root.put("format","headache-identity");root.put("preferences",values);
  for(Map.Entry<String,?> e:p.getAll().entrySet()){if(!IdentityPolicy.allowed(e.getKey()))continue;Object v=e.getValue();JSONObject item=new JSONObject();String t;
   if(v instanceof Boolean)t="boolean";else if(v instanceof Integer)t="int";else if(v instanceof Long)t="long";else if(v instanceof Float)t="float";else if(v instanceof String)t="string";else if(v instanceof Set){t="set";v=new JSONArray((Set<?>)v);}else continue;
   if(!IdentityPolicy.type(e.getKey()).equals(t))continue;item.put("type",t);item.put("value",v);values.put(e.getKey(),item);
  }return root;
 }
 static void restore(SharedPreferences p,JSONObject root)throws JSONException{
  if(!"headache-identity".equals(root.getString("format"))||root.getInt("schema")!=IdentityPolicy.SCHEMA)throw new JSONException("Unsupported backup");
  JSONObject values=root.getJSONObject("preferences");SharedPreferences.Editor edit=p.edit();Map<String,?> existing=p.getAll();
  for(Iterator<String> it=values.keys();it.hasNext();){String k=it.next();if(!IdentityPolicy.allowed(k))continue;JSONObject item=values.getJSONObject(k);String t=item.getString("type");if(!IdentityPolicy.type(k).equals(t))throw new JSONException(k);Object old=existing.get(k);
   switch(t){case "boolean":if(old!=null&&!(old instanceof Boolean))throw new JSONException(k);edit.putBoolean(k,item.getBoolean("value"));break;case "int":if(old!=null&&!(old instanceof Integer))throw new JSONException(k);edit.putInt(k,item.getInt("value"));break;case "long":if(old!=null&&!(old instanceof Long))throw new JSONException(k);edit.putLong(k,item.getLong("value"));break;case "float":if(old!=null&&!(old instanceof Float))throw new JSONException(k);edit.putFloat(k,(float)item.getDouble("value"));break;case "string":if(old!=null&&!(old instanceof String))throw new JSONException(k);edit.putString(k,item.getString("value"));break;case "set":if(old!=null&&!(old instanceof Set))throw new JSONException(k);JSONArray arr=item.getJSONArray("value");Set<String> set=new HashSet<>();for(int j=0;j<arr.length();j++)set.add(arr.getString(j));edit.putStringSet(k,set);break;default:throw new JSONException("Unknown type");}
  }edit.putInt("identitySchema",IdentityPolicy.SCHEMA);if(!edit.commit())throw new JSONException("Save failed");
 }
 static void result(FieldActivity a,int request,int result,Intent data){
  if(result!=Activity.RESULT_OK||data==null||data.getData()==null)return;Uri uri=data.getData();
  try{if(request==EXPORT){try(OutputStream out=a.getContentResolver().openOutputStream(uri)){if(out==null)throw new IOException();out.write(encode(a.prefs).toString(2).getBytes("UTF-8"));}Toast.makeText(a,"Configuration exported",Toast.LENGTH_SHORT).show();}
  else{JSONObject root;try(InputStream in=a.getContentResolver().openInputStream(uri)){if(in==null)throw new IOException();ByteArrayOutputStream buf=new ByteArrayOutputStream();byte[] chunk=new byte[4096];int n;while((n=in.read(chunk))!=-1){if(buf.size()+n>2000000)throw new IOException("Backup too large");buf.write(chunk,0,n);}root=new JSONObject(buf.toString("UTF-8"));}
  a.dialogBuilder().setTitle("Restore configuration?").setMessage("Imported settings replace matching preferences. Device bindings and permissions remain unchanged.").setPositiveButton("Restore",(d,w)->{try{restore(a.prefs,root);a.recreate();}catch(Exception e){Toast.makeText(a,"Invalid configuration",Toast.LENGTH_LONG).show();}}).setNegativeButton("Cancel",null).show();}
  }catch(Exception e){Toast.makeText(a,"Configuration transfer failed",Toast.LENGTH_LONG).show();}
 }
}
