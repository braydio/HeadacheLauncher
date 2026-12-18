package com.custodian.field;

import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.*;
import android.provider.*;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;
import java.security.MessageDigest;

/** Optional local cleanup queue. Never permanently deletes gallery originals. */
final class Ephemera {
    static final int MEDIA=941,CAMERA=942,TRASH=943,TERMUX=944,AUTO_TRASH=945;
    static final ExecutorService WORK=Executors.newSingleThreadExecutor();
    final FieldActivity a;
    static final String[] COL={"_id","_display_name","_size","date_added","date_modified","relative_path","is_favorite","volume_name","is_trashed","is_pending"};
    Ephemera(FieldActivity a){this.a=a;}
    static android.content.SharedPreferences prefs(Context c){return c.getSharedPreferences("ephemera",0);}
    static class Item {
        final Uri uri;final String name,category,key;final long bytes,added,modified;
        Item(Uri u,String n,long b,long d,long m,String category){uri=u;name=n;bytes=b;added=d;modified=m;this.category=category;key=u+"|"+d+"|"+m+"|"+b;}
    }
    static JSONObject queue(Context c){try{return new JSONObject(prefs(c).getString("queue","{}"));}catch(Exception e){return new JSONObject();}}
    static synchronized void mark(Context c,Item item,long due){
        if(item==null)return;JSONObject q=queue(c);try{q.put(item.key,due);prefs(c).edit().putString("queue",q.toString()).apply();}catch(JSONException ignored){}
    }
    static synchronized void keep(Context c,Item item){JSONObject q=queue(c);q.remove(item.key);Set<String> saved=new HashSet<>(prefs(c).getStringSet("keep",Collections.emptySet()));saved.add(item.key);prefs(c).edit().putString("queue",q.toString()).putStringSet("keep",saved).apply();}
    static Item read(Context c,Uri uri){
        if(Build.VERSION.SDK_INT<30||!EphemeraLogic.mediaUri(uri.toString()))return null;
        try(Cursor x=c.getContentResolver().query(uri,COL,null,null,null)){if(x==null||!x.moveToFirst()||x.getInt(6)!=0||x.getInt(8)!=0||x.getInt(9)!=0)return null;return item(uri,x,uri.toString().contains("/video/"));}catch(RuntimeException e){return null;}
    }
    static Item item(Uri uri,Cursor x,boolean video){String volume=x.getString(7);if(volume!=null&&!volume.isEmpty())uri=ContentUris.withAppendedId(video?MediaStore.Video.Media.getContentUri(volume):MediaStore.Images.Media.getContentUri(volume),x.getLong(0));return new Item(uri,x.getString(1),x.getLong(2),x.getLong(3)*1000L,x.getLong(4)*1000L,EphemeraLogic.category(x.getString(5),video));}
    int days(boolean video){return EphemeraLogic.days(prefs(a).getInt(video?"videoDays":"screenDays",0));}
    int shareDays(){return Math.max(1,EphemeraLogic.days(prefs(a).getInt("shareDays",1)));}
    boolean mediaAllowed(){if(Build.VERSION.SDK_INT>=33)return a.checkSelfPermission(Manifest.permission.READ_MEDIA_IMAGES)==PackageManager.PERMISSION_GRANTED&&a.checkSelfPermission(Manifest.permission.READ_MEDIA_VIDEO)==PackageManager.PERMISSION_GRANTED;return a.checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE)==PackageManager.PERMISSION_GRANTED;}
    void permission(){if(Build.VERSION.SDK_INT>=33){if(Build.VERSION.SDK_INT>=34)a.requestPermissions(new String[]{Manifest.permission.READ_MEDIA_IMAGES,Manifest.permission.READ_MEDIA_VIDEO,Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED},MEDIA);else a.requestPermissions(new String[]{Manifest.permission.READ_MEDIA_IMAGES,Manifest.permission.READ_MEDIA_VIDEO},MEDIA);}else a.requestPermissions(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},MEDIA);}
    void settings(){
        String[] options={"Screenshot retention · "+duration(days(false)),"Screen recording retention · "+duration(days(true)),"Shared captures · "+duration(shareDays()),"Photo & video access"+(mediaAllowed()?" · Allowed":""),"Scratch camera","Review cleanup","Automatic trash · "+(prefs(a).getBoolean("autoTrash",false)?"On":"Off"),"Media management permission"};
        a.dialogBuilder().setTitle("Ephemera settings").setItems(options,(d,i)->{if(i<3)retention(i);else if(i==3)permission();else if(i==4)camera();else if(i==5)review();else if(i==6)automaticSettings();else if(Build.VERSION.SDK_INT>=31)a.openSystem(new Intent(Settings.ACTION_REQUEST_MANAGE_MEDIA,Uri.parse("package:"+a.getPackageName())));}).setNegativeButton("Done",null).show();
    }
    void automaticSettings(){
        if(prefs(a).getBoolean("autoTrash",false)){prefs(a).edit().putBoolean("autoTrash",false).apply();settings();return;}
        if(Build.VERSION.SDK_INT<31){toast("Automatic trash requires Android 12+");return;}
        a.dialogBuilder().setTitle("Automatic trash").setMessage("Move expired screenshots, recordings and explicitly marked originals to Android trash, including existing captures older than your selected retention. Regular photos are not included unless explicitly marked. Kept and device-favorited items are excluded.").setPositiveButton("Enable",(d,w)->{prefs(a).edit().putBoolean("autoTrash",true).putLong("lastAuto",0).apply();if(!mediaAllowed())permission();else if(!MediaStore.canManageMedia(a))a.openSystem(new Intent(Settings.ACTION_REQUEST_MANAGE_MEDIA,Uri.parse("package:"+a.getPackageName())));else toast("Automatic trash enabled");}).setNegativeButton("Cancel",null).show();
    }
    void autoCleanup(){
        if(Build.VERSION.SDK_INT<31||!prefs(a).getBoolean("autoTrash",false)||!mediaAllowed()||!MediaStore.canManageMedia(a)||!a.foreground||a.drawer||a.hasLauncherDialog()||!a.hasWindowFocus())return;
        long now=System.currentTimeMillis();if(now-prefs(a).getLong("lastAuto",0)<6*60*60*1000L)return;
        prefs(a).edit().putLong("lastAuto",now).apply();
        WORK.execute(()->{ArrayList<Uri> uris=validated(scan());a.runOnUiThread(()->{if(!a.isDestroyed()&&a.foreground&&!a.drawer&&!a.hasLauncherDialog()&&a.hasWindowFocus()&&prefs(a).getBoolean("autoTrash",false)&&mediaAllowed()&&MediaStore.canManageMedia(a))requestTrash(uris,AUTO_TRASH);});});
    }
    static String duration(int d){return d==0?"Off":d==1?"24 hours":d+" days";}
    void retention(int type){String key=type==0?"screenDays":type==1?"videoDays":"shareDays";int[] choices=type==2?new int[]{1,3,7,14,30}:new int[]{0,1,3,7,14,30};String[] names=new String[choices.length];int index=0;for(int i=0;i<choices.length;i++){names[i]=duration(choices[i]);if(choices[i]==prefs(a).getInt(key,type==2?1:0))index=i;}
        a.dialogBuilder().setTitle("Expiration").setSingleChoiceItems(names,index,(d,i)->{prefs(a).edit().putInt(key,choices[i]).apply();d.dismiss();if(type<2&&choices[i]>0&&!mediaAllowed())permission();else settings();}).setNegativeButton("Cancel",null).show();
    }
    void camera(){
        String name=UUID.randomUUID()+".jpg";File file=new File(EphemeraProvider.dir(a),name);
        try{if(!file.createNewFile())return;Uri uri=EphemeraProvider.uri(name);prefs(a).edit().putString("camera",name).apply();Intent i=new Intent(MediaStore.ACTION_IMAGE_CAPTURE).putExtra(MediaStore.EXTRA_OUTPUT,uri).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_WRITE_URI_PERMISSION);i.setClipData(ClipData.newRawUri("Scratch camera",uri));a.startActivityForResult(i,CAMERA);}catch(Exception e){file.delete();toast("No camera available");}
    }
    void result(int req,int result){
        if(req==CAMERA){String name=prefs(a).getString("camera","");prefs(a).edit().remove("camera").apply();if(!EphemeraLogic.ownedName(name))return;File f=new File(EphemeraProvider.dir(a),name);Uri uri=EphemeraProvider.uri(name);a.revokeUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_WRITE_URI_PERMISSION);if(result==Activity.RESULT_OK&&f.length()>0)actions(uri,"image/jpeg",true);else f.delete();}
        if(req==TRASH&&result==Activity.RESULT_OK){toast("Moved to Android trash");review();}
    }
    static boolean mediaShare(Intent i){String t=i==null?null:i.getType();return t!=null&&(t.startsWith("image/")||t.startsWith("video/"))&&Intent.ACTION_SEND.equals(i.getAction());}
    void incoming(Intent i){Uri u=i.getParcelableExtra(Intent.EXTRA_STREAM);if(u==null&&i.getClipData()!=null&&i.getClipData().getItemCount()>0)u=i.getClipData().getItemAt(0).getUri();if(u==null||!"content".equals(u.getScheme())){toast("No shared media");return;}actions(u,i.getType(),false);}
    void actions(Uri uri,String type,boolean scratch){
        String[] labels={"Send to workstation & forget", "Share & forget", "Copy & forget",scratch?"Keep in Photos":"Mark for cleanup","Cancel"};
        a.dialogBuilder().setTitle(scratch?"Scratch capture":"Ephemera").setItems(labels,(d,i)->{if(i==0)transfer(uri,type,scratch);else if(i==1)forward(uri,type,scratch,false);else if(i==2)forward(uri,type,scratch,true);else if(i==3){if(scratch)savePhoto(uri,type);else markOriginal(uri);}}).show();
    }
    void markOriginal(Uri uri){Item item=read(a,uri);if(item!=null){mark(a,item,System.currentTimeMillis()+shareDays()*EphemeraLogic.DAY);toast("Marked for cleanup");}else toast("Original not accessible for cleanup; kept untouched");}
    File stage(Uri source,String type)throws Exception{
        File out=new File(EphemeraProvider.dir(a),UUID.randomUUID()+"."+EphemeraLogic.ext(type));
        try(InputStream in=a.getContentResolver().openInputStream(source);OutputStream os=new FileOutputStream(out)){if(in==null)throw new IOException();byte[] b=new byte[65536];int n;long total=0;while((n=in.read(b))!=-1){total+=n;if(total>2L*1024*1024*1024)throw new IOException("File exceeds staging limit");os.write(b,0,n);}if(total==0)throw new IOException("Empty file");return out;}catch(Exception e){out.delete();throw e;}
    }
    void forward(Uri source,String type,boolean scratch,boolean copy){
        if(copy&&!type.startsWith("image/")){toast("Clipboard copying supports images");return;}
        if(scratch){shareStaged(source,type,copy);return;}
        Item original=read(a,source);
        WORK.execute(()->{try{File staged=stage(source,type);a.runOnUiThread(()->{if(a.isDestroyed())return;if(shareStaged(EphemeraProvider.uri(staged.getName()),type,copy)){if(original!=null){mark(a,original,System.currentTimeMillis()+shareDays()*EphemeraLogic.DAY);toast("Original queued for cleanup");}else toast("Temporary copy created; original kept");}});}catch(Exception e){a.runOnUiThread(()->toast("Could not prepare media; original kept"));}});
    }
    boolean shareStaged(Uri uri,String type,boolean copy){try{
        if(copy){android.content.ClipboardManager cb=(android.content.ClipboardManager)a.getSystemService(Context.CLIPBOARD_SERVICE);cb.setPrimaryClip(ClipData.newUri(a.getContentResolver(),"Temporary image",uri));toast("Copied");}
        else {Intent share=new Intent(Intent.ACTION_SEND).setType(type).putExtra(Intent.EXTRA_STREAM,uri).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);share.setClipData(ClipData.newUri(a.getContentResolver(),"Temporary media",uri));a.startActivity(Intent.createChooser(share,"Share temporary capture"));}return true;
        }catch(RuntimeException e){toast("Unable to share media");return false;}}
    void savePhoto(Uri source,String type){
        if(Build.VERSION.SDK_INT<29){toast("Use Share to save this picture");return;}
        WORK.execute(()->{Uri out=null;try{ContentValues v=new ContentValues();v.put("_display_name","Headache-"+System.currentTimeMillis()+"."+EphemeraLogic.ext(type));v.put("mime_type",type);v.put("relative_path","Pictures/Headache");v.put("is_pending",1);out=a.getContentResolver().insert(MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY),v);try(InputStream in=a.getContentResolver().openInputStream(source);OutputStream os=a.getContentResolver().openOutputStream(out)){byte[] b=new byte[65536];int n;while((n=in.read(b))!=-1)os.write(b,0,n);}v.clear();v.put("is_pending",0);a.getContentResolver().update(out,v,null,null);a.runOnUiThread(()->toast("Saved to Photos"));}catch(Exception e){if(out!=null)try{a.getContentResolver().delete(out,null,null);}catch(Exception ignored){}a.runOnUiThread(()->toast("Unable to save; scratch copy retained"));}});
    }
    ArrayList<Item> scan(){
        ArrayList<Item> list=new ArrayList<>();if(Build.VERSION.SDK_INT<30)return list;JSONObject q=queue(a);Set<String> kept=prefs(a).getStringSet("keep",Collections.emptySet());long now=System.currentTimeMillis();
        for(boolean video:new boolean[]{false,true}){
            Uri base=video?MediaStore.Video.Media.EXTERNAL_CONTENT_URI:MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
            try(Cursor c=a.getContentResolver().query(base,COL,"is_trashed=0 AND is_pending=0",null,"date_added DESC")){
                if(c==null)continue;while(c.moveToNext()){if(c.getInt(6)!=0)continue;Item i=item(ContentUris.withAppendedId(base,c.getLong(0)),c,video);if(kept.contains(i.key))continue;long due=q.optLong(i.key,Long.MAX_VALUE);if(due<=now||(!i.category.isEmpty()&&EphemeraLogic.expired(now,Math.max(i.added,i.modified),days(video))))list.add(i);}
            }catch(RuntimeException ignored){}
        }
        // Explicitly shared items may use a volume-specific URI; revalidate identity before inclusion.
        Iterator<String> keys=q.keys();while(keys.hasNext()){String key=keys.next();if(q.optLong(key,Long.MAX_VALUE)>now||kept.contains(key))continue;int cut=key.indexOf('|');if(cut<0)continue;Item i=read(a,Uri.parse(key.substring(0,cut)));if(i!=null&&i.key.equals(key)&&list.stream().noneMatch(x->x.key.equals(key)))list.add(i);}
        return list;
    }
    void sweep(){WORK.execute(()->{File[] files=EphemeraProvider.dir(a).listFiles();long now=System.currentTimeMillis();for(Map.Entry<String,?> entry:prefs(a).getAll().entrySet()){if(!entry.getKey().startsWith("transfer_")||!(entry.getValue() instanceof String))continue;try{JSONObject job=new JSONObject((String)entry.getValue());if(EphemeraLogic.expired(now,job.optLong("created"),2)){a.getContentResolver().delete(Uri.parse(job.getString("stage")),null,null);prefs(a).edit().remove(entry.getKey()).apply();}}catch(Exception ignored){}}if(files==null)return;String camera=prefs(a).getString("camera","");for(File f:files)if(EphemeraLogic.ownedName(f.getName())&&!f.getName().equals(camera)&&EphemeraLogic.expired(now,f.lastModified(),1))f.delete();});}
    void review(){
        if(Build.VERSION.SDK_INT<30){a.dialogBuilder().setTitle("Ephemera").setMessage("Gallery trash requires Android 11 or newer. Scratch camera and temporary sharing are available.").setPositiveButton("Scratch camera",(d,w)->camera()).setNegativeButton("Done",null).show();return;}
        WORK.execute(()->{ArrayList<Item> items=scan();ArrayList<Item> batch=new ArrayList<>(items.subList(0,Math.min(500,items.size())));HashMap<String,Bitmap> thumbs=new HashMap<>();for(int i=0;i<Math.min(50,batch.size());i++){Item item=batch.get(i);try{thumbs.put(item.key,a.getContentResolver().loadThumbnail(item.uri,new android.util.Size(96,96),null));}catch(Exception ignored){}}a.runOnUiThread(()->{if(!a.isDestroyed()&&a.foreground)showReview(batch,thumbs,items.size());});});
    }
    void showReview(ArrayList<Item> items,HashMap<String,Bitmap> thumbs,int totalCount){
        LinearLayout panel=a.vertical();panel.setPadding(a.dp(16),0,a.dp(16),a.dp(12));
        long total=0;for(Item i:items)total+=Math.max(0,i.bytes);
        a.fill(panel,a.text(totalCount+" ready · "+android.text.format.Formatter.formatFileSize(a,total)+(totalCount>items.size()?" in this batch":""),18,FieldActivity.INK,false));a.space(panel,8);
        a.fill(panel,a.action("Scratch camera",this::camera));a.space(panel,6);a.fill(panel,a.action("Retention settings",this::settings));
        if(!mediaAllowed()){a.space(panel,6);a.fill(panel,a.action("Grant photo & video access",this::permission));}
        if(!items.isEmpty()){a.space(panel,12);a.fill(panel,a.text("Tap an item to keep it. Everything else is ready for trash.",12,FieldActivity.MUTED,false));}
        LinearLayout rows=a.vertical();ScrollView scroll=new ScrollView(a);scroll.addView(rows);panel.addView(scroll,new LinearLayout.LayoutParams(-1,a.dp(Math.min(320,items.size()*60))));
        ArrayList<Item> selected=new ArrayList<>(items);
        for(Item i:items){TextView t=a.action(i.name+" · "+(i.category.isEmpty()?"Shared":i.category),()->{});t.setOnClickListener(v->{keep(a,i);selected.remove(i);t.setText("Kept · "+i.name);t.setEnabled(false);t.setAlpha(.5f);});t.setOnLongClickListener(v->{Intent view=new Intent(Intent.ACTION_VIEW).setDataAndType(i.uri,i.uri.toString().contains("/video/")?"video/*":"image/*").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);a.openSystem(view);return true;});LinearLayout row=a.horizontal();Bitmap thumb=thumbs.get(i.key);if(thumb!=null){ImageView preview=new ImageView(a);preview.setImageBitmap(thumb);preview.setScaleType(ImageView.ScaleType.CENTER_CROP);row.addView(preview,new LinearLayout.LayoutParams(a.dp(48),a.dp(48)));}row.addView(t,new LinearLayout.LayoutParams(0,-2,1));a.fill(rows,row);a.space(rows,3);}
        a.dialogBuilder().setTitle("Ephemera").setView(panel).setPositiveButton(items.isEmpty()?"Done":"Move to trash",(d,w)->{if(!selected.isEmpty())trash(selected);}).setNegativeButton("Close",null).show();
    }
    ArrayList<Uri> validated(ArrayList<Item> items){
        ArrayList<Uri> uris=new ArrayList<>();for(Item item:items){Item fresh=read(a,item.uri);if(fresh!=null&&fresh.key.equals(item.key)&&!prefs(a).getStringSet("keep",Collections.emptySet()).contains(item.key)&&!uris.contains(fresh.uri))uris.add(fresh.uri);if(uris.size()>=500)break;}return uris;
    }
    void trash(ArrayList<Item> items){WORK.execute(()->{ArrayList<Uri> uris=validated(items);a.runOnUiThread(()->{if(!a.isDestroyed()&&a.foreground){if(uris.isEmpty())toast("No accessible items to trash");else requestTrash(uris,TRASH);}});});}
    void requestTrash(ArrayList<Uri> uris,int code){
        if(uris.isEmpty())return;try{PendingIntent p=MediaStore.createTrashRequest(a.getContentResolver(),uris,true);a.startIntentSenderForResult(p.getIntentSender(),code,null,0,0,0);}catch(Exception e){if(code==TRASH)toast("Android could not trash these files; kept untouched");}
    }
    void transfer(Uri uri,String type,boolean scratch){
        String host=a.prefs.getString("sshTarget","");if(!ReactiveLogic.target(host)){a.reactive.sshConfig();return;}
        if(Build.VERSION.SDK_INT<29){toast("Workstation transfer requires Android 10+");return;}
        if(a.checkSelfPermission("com.termux.permission.RUN_COMMAND")!=PackageManager.PERMISSION_GRANTED){a.requestPermissions(new String[]{"com.termux.permission.RUN_COMMAND"},TERMUX);toast("Grant permission, then share again");return;}
        Item original=scratch?null:read(a,uri);toast("Preparing verified transfer…");
        WORK.execute(()->{Uri staging=null;try{
            String token=UUID.randomUUID().toString(),name="headache-"+token+"."+EphemeraLogic.ext(type);
            ContentValues v=new ContentValues();v.put("_display_name",name);v.put("mime_type","application/octet-stream");v.put("relative_path","Download/HeadacheTransfer");v.put("is_pending",1);
            staging=a.getContentResolver().insert(MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY),v);if(staging==null)throw new IOException();
            MessageDigest sha=MessageDigest.getInstance("SHA-256");
            try(InputStream in=a.getContentResolver().openInputStream(uri);OutputStream out=a.getContentResolver().openOutputStream(staging)){byte[] b=new byte[65536];int n;long total=0;while((n=in.read(b))!=-1){total+=n;if(total>2L*1024*1024*1024)throw new IOException();out.write(b,0,n);sha.update(b,0,n);}if(total==0)throw new IOException();}
            StringBuilder hash=new StringBuilder();for(byte b:sha.digest())hash.append(String.format(Locale.ROOT,"%02x",b&255));v.clear();v.put("is_pending",0);a.getContentResolver().update(staging,v,null,null);
            String path=new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),"HeadacheTransfer/"+name).getAbsolutePath();
            JSONObject job=new JSONObject();job.put("stage",staging.toString());job.put("created",System.currentTimeMillis());job.put("key",original==null?"":original.key);job.put("scratch",scratch?uri.toString():"");job.put("due",System.currentTimeMillis()+shareDays()*EphemeraLogic.DAY);
            prefs(a).edit().putString("transfer_"+token,job.toString()).commit();
            final Uri ready=staging;final String digest=hash.toString();a.runOnUiThread(()->{try{
                if(a.isDestroyed())throw new IllegalStateException();Intent callback=new Intent(a,EphemeraTransferResult.class).setData(Uri.parse("headache-transfer:"+token));
                PendingIntent pi=PendingIntent.getBroadcast(a,0,callback,PendingIntent.FLAG_ONE_SHOT|(Build.VERSION.SDK_INT>=31?PendingIntent.FLAG_MUTABLE:0));
                Intent cmd=termux("bash",new String[]{"-c","set -e; scp -q -o BatchMode=yes -- \"$1\" \"$2:$3\"; remote=$(ssh -o BatchMode=yes \"$2\" sha256sum -- \"$3\"); [ \"${remote%% *}\" = \"$4\" ]; printf 'HEADACHE_OK %s\\n' \"$5\"","headache",path,host,name,digest,token},true);
                cmd.putExtra("com.termux.RUN_COMMAND_PENDING_INTENT",pi);a.startService(cmd);toast("Transferring to workstation home folder");
            }catch(Exception e){prefs(a).edit().remove("transfer_"+token).apply();try{a.getContentResolver().delete(ready,null,null);}catch(Exception ignored){}toast("Termux unavailable; original kept");}});
        }catch(Exception e){if(staging!=null)try{a.getContentResolver().delete(staging,null,null);}catch(Exception ignored){}a.runOnUiThread(()->toast("Transfer preparation failed; original kept"));}});
    }
    static Intent termux(String executable,String[] args,boolean background){return new Intent("com.termux.RUN_COMMAND").setClassName("com.termux","com.termux.app.RunCommandService").putExtra("com.termux.RUN_COMMAND_PATH","/data/data/com.termux/files/usr/bin/"+executable).putExtra("com.termux.RUN_COMMAND_ARGUMENTS",args).putExtra("com.termux.RUN_COMMAND_WORKDIR","/data/data/com.termux/files/home").putExtra("com.termux.RUN_COMMAND_BACKGROUND",background);}
    void updateLauncher(){String target=a.prefs.getString("sshTarget","");if(!ReactiveLogic.target(target)){a.reactive.sshConfig();return;}if(a.checkSelfPermission("com.termux.permission.RUN_COMMAND")!=PackageManager.PERMISSION_GRANTED){a.requestPermissions(new String[]{"com.termux.permission.RUN_COMMAND"},TERMUX);return;}
        a.dialogBuilder().setTitle("Update Headache Launcher").setMessage("Build the latest GitHub main on your workstation and install using its paired Pixel ADB connection.").setPositiveButton("Update",(d,w)->{try{a.startService(termux("ssh",new String[]{"-t",target,"~/.local/bin/headache-update"},false));}catch(Exception e){toast("Check Termux setup and permissions");}}).setNegativeButton("Cancel",null).show();
    }
    void toast(String s){Toast.makeText(a,s,Toast.LENGTH_SHORT).show();}
}
