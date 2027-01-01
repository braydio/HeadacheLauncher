package com.custodian.field;

import android.app.*;
import android.animation.ValueAnimator;
import android.content.*;
import android.graphics.*;
import android.media.*;
import android.media.session.MediaController;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import java.io.InputStream;
import java.util.*;

/** Local controls, companion, SSH and Spotify session integration. */
final class Reactive {
    static final int AVATAR=8101, SSH_PERMISSION=8102;
    final FieldActivity a;
    final AudioManager audio;
    private String cachedAvatarUri="";
    private Bitmap originalAvatar, tintedAvatar;
    private int cachedAvatarAccent;
    private void invalidateAvatar(){cachedAvatarUri="";originalAvatar=null;tintedAvatar=null;}
    TextView edge; int edgeSide, edgeStart; float edgeY,edgeX; boolean edgeActive;
    Reactive(FieldActivity a){this.a=a;audio=(AudioManager)a.getSystemService(Context.AUDIO_SERVICE);}
    boolean motion(){return a.prefs.getBoolean("reactiveMotion",true)&&ValueAnimator.areAnimatorsEnabled();}
    int mode(){return a.prefs.getInt("controlMode",2);}
    int brightness(){try{return ReactiveLogic.percent(Math.round(Settings.System.getInt(a.getContentResolver(),Settings.System.SCREEN_BRIGHTNESS,128)*100f/255));}catch(RuntimeException e){return 50;}}
    int volume(){return audio==null?0:Math.round(100f*audio.getStreamVolume(AudioManager.STREAM_MUSIC)/Math.max(1,audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)));}
    void setBrightness(int v){if(!Settings.System.canWrite(a))return;try{if(Settings.System.getInt(a.getContentResolver(),Settings.System.SCREEN_BRIGHTNESS_MODE,0)!=Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL)Settings.System.putInt(a.getContentResolver(),Settings.System.SCREEN_BRIGHTNESS_MODE,Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL);int next=Math.max(1,Math.round(ReactiveLogic.percent(v)*255f/100));if(Settings.System.getInt(a.getContentResolver(),Settings.System.SCREEN_BRIGHTNESS,-1)!=next)Settings.System.putInt(a.getContentResolver(),Settings.System.SCREEN_BRIGHTNESS,next);}catch(RuntimeException e){toast("Brightness unavailable");}}
    void brightnessPermission(){a.openSystem(new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS,Uri.parse("package:"+a.getPackageName())));}
    void setVolume(int v){if(audio!=null)try{audio.setStreamVolume(AudioManager.STREAM_MUSIC,Math.round(ReactiveLogic.percent(v)*audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)/100f),0);}catch(RuntimeException e){toast("Volume unavailable");}}
    void toast(String s){Toast.makeText(a,s,Toast.LENGTH_SHORT).show();}
    void hideEdge(){edgeSide=0;edgeActive=false;if(edge!=null){edge.animate().cancel();edge.setVisibility(View.GONE);}}
    boolean edgeTouch(MotionEvent e){if(a.drawer||mode()==1||mode()==3||a.root==null||edge==null){hideEdge();return false;}int action=e.getActionMasked();float x=e.getX(),y=e.getY();if(action==MotionEvent.ACTION_DOWN){hideEdge();int w=a.root.getWidth();if(w<=0||y<a.dp(90)||y>a.root.getHeight()-a.dp(84))return false;float inset=a.dp(22),outer=a.dp(48);edgeSide=x>=inset&&x<=outer?1:x<=w-inset&&x>=w-outer?2:0;edgeY=y;edgeX=x;edgeStart=edgeSide==1?brightness():volume();return false;}
        if(edgeSide==0)return false;if(action==MotionEvent.ACTION_MOVE){float d=edgeY-y;if(!edgeActive&&Math.abs(x-edgeX)>a.dp(18)&&Math.abs(x-edgeX)>Math.abs(d)){hideEdge();return false;}if(!edgeActive&&(Math.abs(d)<a.dp(18)||Math.abs(d)<Math.abs(x-edgeX)*1.4f))return false;if(!edgeActive){MotionEvent cancel=MotionEvent.obtain(e);cancel.setAction(MotionEvent.ACTION_CANCEL);a.cancelChildTouch(cancel);cancel.recycle();edgeActive=true;if(edgeSide==1&&!Settings.System.canWrite(a)){hideEdge();brightnessPermission();return true;}}int n=ReactiveLogic.drag(edgeStart,d,a.dp(240));if(edgeSide==1)setBrightness(n);else setVolume(n);FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(a.dp(90),a.dp(50),Gravity.CENTER_VERTICAL|(edgeSide==1?Gravity.LEFT:Gravity.RIGHT));lp.leftMargin=lp.rightMargin=a.dp(8);edge.setLayoutParams(lp);edge.setText((edgeSide==1?"☀ ":"◖ ")+(edgeSide==1?brightness():volume())+"%");edge.setAlpha(1);edge.setVisibility(View.VISIBLE);return true;}
        if(action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_CANCEL||action==MotionEvent.ACTION_POINTER_DOWN){boolean consumed=edgeActive;hideEdge();return consumed;}return edgeActive;}
    void attach(FrameLayout frame){edge=a.text("",16,FieldActivity.AMBER,true);edge.setGravity(Gravity.CENTER);edge.setBackground(a.shape(FieldActivity.PANEL,12,FieldActivity.AMBER));edge.setVisibility(View.GONE);edge.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);frame.addView(edge,new FrameLayout.LayoutParams(a.dp(90),a.dp(50)));}
    void openControls(){LinearLayout p=controls();p.setPadding(a.dp(18),a.dp(8),a.dp(18),a.dp(8));a.dialogBuilder().setTitle("Controls").setView(p).setPositiveButton("Done",null).show();}
    LinearLayout controls(){LinearLayout p=a.vertical();slider(p,"Brightness",true);slider(p,"Media volume",false);a.space(p,8);a.fill(p,a.action("Display / adaptive brightness",()->a.openSystem(new Intent(Settings.ACTION_DISPLAY_SETTINGS))));a.space(p,8);a.fill(p,a.action("Bluetooth devices",()->a.openSystem(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS))));return p;}
    void slider(LinearLayout p,String name,boolean light){LinearLayout row=a.horizontal();TextView title=a.text(name,14,FieldActivity.INK,false);row.addView(title,new LinearLayout.LayoutParams(0,-2,1));TextView value=a.text((light?brightness():volume())+"%",12,FieldActivity.AMBER,true);row.addView(value);a.fill(p,row);SeekBar bar=new SeekBar(a);bar.setMax(100);bar.setMinHeight(a.dp(48));bar.setProgress(light?brightness():volume());bar.setContentDescription(name);a.fill(p,bar);if(light&&!Settings.System.canWrite(a)){bar.setEnabled(false);a.fill(p,a.action("Allow brightness control",this::brightnessPermission));}bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onStartTrackingTouch(SeekBar b){b.getParent().requestDisallowInterceptTouchEvent(true);}public void onStopTrackingTouch(SeekBar b){b.getParent().requestDisallowInterceptTouchEvent(false);}public void onProgressChanged(SeekBar b,int n,boolean user){if(user){if(light)setBrightness(n);else setVolume(n);value.setText((light?brightness():volume())+"%");}}});}
    MediaController spotify(){try{MediaSessionManager m=(MediaSessionManager)a.getSystemService(Context.MEDIA_SESSION_SERVICE);for(MediaController c:m.getActiveSessions(new ComponentName(a,MediaAccess.class)))if("com.spotify.music".equals(c.getPackageName()))return c;}catch(RuntimeException e){}return null;}
    boolean mediaAllowed(){try{return ((android.app.NotificationManager)a.getSystemService(Context.NOTIFICATION_SERVICE)).isNotificationListenerAccessGranted(new ComponentName(a,MediaAccess.class));}catch(RuntimeException e){return false;}}
    void mediaPermission(){a.openSystem(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));}
    void mediaAction(String command){MediaController c=spotify();if(c==null){toast("No active Spotify session");return;}try{MediaController.TransportControls t=c.getTransportControls();switch(command){case "next":t.skipToNext();break;case "previous":t.skipToPrevious();break;case "pause":t.pause();break;case "play":t.play();break;case "toggle":PlaybackState s=c.getPlaybackState();if(s!=null&&s.getState()==PlaybackState.STATE_PLAYING)t.pause();else t.play();break;}}catch(RuntimeException e){toast("Playback control unavailable");}}
    String outputs(){if(audio==null)return "";ArrayList<String> names=new ArrayList<>();for(AudioDeviceInfo d:audio.getDevices(AudioManager.GET_DEVICES_OUTPUTS)){int t=d.getType();if(t==AudioDeviceInfo.TYPE_BLUETOOTH_A2DP||t==AudioDeviceInfo.TYPE_BLUETOOTH_SCO||t==26||t==27||t==30||t==AudioDeviceInfo.TYPE_WIRED_HEADPHONES||t==AudioDeviceInfo.TYPE_WIRED_HEADSET){String n=String.valueOf(d.getProductName());if(!names.contains(n))names.add(n);}}return names.isEmpty()?"":android.text.TextUtils.join(" · ",names);}
    void openPackage(String pkg){for(FieldActivity.AppEntry e:a.apps)if(pkg.equals(e.component.getPackageName())){a.launch(e);return;}toast("App not installed");}
    String companionDisplayName(){String app=a.prefs.getString("companionName","Muse");String name=a.prefs.getString("companionDisplayName","").trim();return name.isEmpty()?(app.equalsIgnoreCase("Muse")?"Plate-Boy":app):name;}
    void chooseCompanion(){ArrayList<FieldActivity.AppEntry> apps=new ArrayList<>(a.apps);String[] names=new String[apps.size()];for(int i=0;i<names.length;i++)names[i]=apps.get(i).name;a.dialogBuilder().setTitle("Companion app").setItems(names,(d,i)->{FieldActivity.AppEntry app=apps.get(i);a.prefs.edit().putString("companionComponent",app.key).putString("companionName",app.name).apply();a.refreshWidgetDeck();}).setNegativeButton("Cancel",null).show();}
    void companion(){FieldActivity.AppEntry app=a.find(a.prefs.getString("companionComponent",""));if(app!=null){a.launch(app);return;}for(FieldActivity.AppEntry e:a.apps)if(e.name.equalsIgnoreCase("Muse")){a.launch(e);return;}chooseCompanion();}
    void pickAvatar(){Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("image/*").addCategory(Intent.CATEGORY_OPENABLE).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);try{a.startActivityForResult(i,AVATAR);}catch(RuntimeException e){toast("Image picker unavailable");}}
    void avatarResult(Intent i){if(i==null||i.getData()==null)return;Uri u=i.getData();try{a.getContentResolver().takePersistableUriPermission(u,Intent.FLAG_GRANT_READ_URI_PERMISSION);a.prefs.edit().putString("companionAvatar",u.toString()).apply();invalidateAvatar();a.refreshWidgetDeck();}catch(RuntimeException e){toast("Could not retain image access");}}
    Bitmap avatar(){
        String uri=a.prefs.getString("companionAvatar","");if(uri.isEmpty())return null;
        if(!uri.equals(cachedAvatarUri)){invalidateAvatar();cachedAvatarUri=uri;}
        if(originalAvatar==null){
            try{Uri u=Uri.parse(uri);BitmapFactory.Options o=new BitmapFactory.Options();o.inJustDecodeBounds=true;
                try(InputStream in=a.getContentResolver().openInputStream(u)){BitmapFactory.decodeStream(in,null,o);}
                o.inSampleSize=1;while(Math.max(o.outWidth,o.outHeight)/o.inSampleSize>384)o.inSampleSize*=2;
                o.inJustDecodeBounds=false;o.inPreferredConfig=Bitmap.Config.ARGB_8888;
                try(InputStream in=a.getContentResolver().openInputStream(u)){originalAvatar=BitmapFactory.decodeStream(in,null,o);}
            }catch(Exception e){return null;}
        }
        if(originalAvatar==null||!a.prefs.getBoolean("companionAccent",true))return originalAvatar;
        int accent=HomeState.COLORS[HomeState.validAccent(a.accentIndex)];
        if(tintedAvatar==null||cachedAvatarAccent!=accent){
            try{int w=originalAvatar.getWidth(),h=originalAvatar.getHeight();int[] pixels=new int[w*h];
                originalAvatar.getPixels(pixels,0,w,0,0,w,h);new AvatarAccent(accent).apply(pixels);
                tintedAvatar=Bitmap.createBitmap(pixels,w,h,Bitmap.Config.ARGB_8888);tintedAvatar.setDensity(originalAvatar.getDensity());cachedAvatarAccent=accent;
            }catch(RuntimeException e){return originalAvatar;}
        }
        return tintedAvatar;
    }
    void sshConfig(){EditText t=new EditText(a);t.setSingleLine();t.setText(a.prefs.getString("sshTarget",""));t.setHint("user@host");a.dialogBuilder().setTitle("SSH destination").setView(t).setPositiveButton("Save",(d,w)->{String s=t.getText().toString().trim();if(!ReactiveLogic.target(s)){toast("Use user@host (DNS name or IPv4)");return;}a.prefs.edit().putString("sshTarget",s).apply();a.refreshWidgetDeck();}).setNegativeButton("Cancel",null).show();}
    void ssh(){String target=a.prefs.getString("sshTarget","");if(!ReactiveLogic.target(target)){sshConfig();return;}if(a.checkSelfPermission("com.termux.permission.RUN_COMMAND")!=android.content.pm.PackageManager.PERMISSION_GRANTED){try{a.requestPermissions(new String[]{"com.termux.permission.RUN_COMMAND"},SSH_PERMISSION);}catch(RuntimeException e){toast("Grant Termux command permission");}return;}try{Intent i=new Intent("com.termux.RUN_COMMAND").setClassName("com.termux","com.termux.app.RunCommandService");i.putExtra("com.termux.RUN_COMMAND_PATH","/data/data/com.termux/files/usr/bin/ssh");i.putExtra("com.termux.RUN_COMMAND_ARGUMENTS",new String[]{target});i.putExtra("com.termux.RUN_COMMAND_WORKDIR","/data/data/com.termux/files/home");i.putExtra("com.termux.RUN_COMMAND_BACKGROUND",false);a.startService(i);toast("Opening SSH in Termux");}catch(RuntimeException e){toast("Check Termux setup and permissions");}}
    void command(String cmd){switch(cmd){case "ephemera":a.ephemera.review();break;case "scratch":a.ephemera.camera();break;case "updateLauncher":a.ephemera.updateLauncher();break;case "voice":case "capture":case "homeward":case "quiet":a.utilities.run(cmd);break;case "ssh":ssh();break;case "muse":companion();break;case "dim":if(!Settings.System.canWrite(a))brightnessPermission();else setBrightness(20);break;case "mute":setVolume(0);break;case "next":case "pause":case "play":mediaAction(cmd);break;case "bluetooth":a.openSystem(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS));break;case "controls":openControls();break;}}
    void options(){String[] choices={"Edge gestures","Slider widget only","Both","Off (no edge gestures)"};a.dialogBuilder().setTitle("Control mode").setSingleChoiceItems(choices,mode(),(d,i)->{a.prefs.edit().putInt("controlMode",i).apply();d.dismiss();a.refreshWidgetDeck();}).setNegativeButton("Cancel",null).show();}
    void settings(){a.settings();}
}
