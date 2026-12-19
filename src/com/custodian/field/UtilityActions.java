package com.custodian.field;

import android.content.Intent;
import android.media.AudioDeviceInfo;
import android.media.AudioManager;
import android.media.AudioDeviceCallback;
import android.net.Uri;
import android.provider.Settings;
import android.text.InputFilter;
import android.view.View;
import android.widget.*;
import java.util.LinkedHashSet;

/** Explicit Android actions; one opt-in, foreground-only car-connection suggestion. */
final class UtilityActions {
    private static final String VOICE="com.google.android.apps.accessibility.voiceaccess";
    private final FieldActivity a;
    private final ContextActionPolicy policy=new ContextActionPolicy();
    private View suggestion;
    private final CarFocusPolicy carFocus=new CarFocusPolicy();
    private AudioManager observedAudio;
    private final AudioDeviceCallback audioCallback=new AudioDeviceCallback(){
        @Override public void onAudioDevicesAdded(AudioDeviceInfo[] devices){update();}
        @Override public void onAudioDevicesRemoved(AudioDeviceInfo[] devices){update();}
    };
    UtilityActions(FieldActivity owner){a=owner;}
    void start(){try{observedAudio=(AudioManager)a.getSystemService(android.content.Context.AUDIO_SERVICE);if(observedAudio!=null)observedAudio.registerAudioDeviceCallback(audioCallback,a.handler);}catch(RuntimeException ignored){}}
    void stop(){if(observedAudio!=null)try{observedAudio.unregisterAudioDeviceCallback(audioCallback);}catch(RuntimeException ignored){}observedAudio=null;}
    boolean spotifyFocus(){return a.prefs.getBoolean("carSpotifyFocus",true);}
    String destination(){return a.prefs.getString("homewardDestination","");}
    String car(){return a.prefs.getString("homewardCar","");}
    boolean enabled(){return a.prefs.getBoolean("homewardEnabled",false);}
    String[] connected(){
        LinkedHashSet<String> names=new LinkedHashSet<>();
        try{
            AudioManager audio=(AudioManager)a.getSystemService(android.content.Context.AUDIO_SERVICE);
            if(audio!=null)for(AudioDeviceInfo d:audio.getDevices(AudioManager.GET_DEVICES_OUTPUTS)){
                int type=d.getType();
                if(type==AudioDeviceInfo.TYPE_BLUETOOTH_A2DP||type==AudioDeviceInfo.TYPE_BLUETOOTH_SCO||type==AudioDeviceInfo.TYPE_BLE_HEADSET||type==AudioDeviceInfo.TYPE_BLE_SPEAKER){
                    String name=String.valueOf(d.getProductName()).trim();
                    if(!name.isEmpty())names.add(name);
                }
            }
        }catch(RuntimeException ignored){}
        return names.toArray(new String[0]);
    }
    void attach(LinearLayout parent){
        LinearLayout row=a.horizontal();
        row.setPadding(a.dp(6),a.dp(3),a.dp(3),a.dp(3));
        row.setBackground(a.shape(0xff1a2021,20,a.accentTint(85)));
        LinearLayout button=a.horizontal();
        a.iconIn(button,a.icon("navigation",FieldActivity.AMBER,23,null,null),48,48);
        TextView title=a.text("Navigate home",15,FieldActivity.INK,false);
        title.setTypeface(android.graphics.Typeface.create("sans-serif-medium",0));
        button.addView(title,new LinearLayout.LayoutParams(0,-2,1));
        button.setMinimumHeight(a.dp(48));
        button.setOnClickListener(v->navigate());
        button.setOnLongClickListener(v->{navigate(true);return true;});
        button.setContentDescription("Navigate home; hold to start a new route");
        button.setFocusable(true);a.ripple(button);
        row.addView(button,new LinearLayout.LayoutParams(0,-2,1));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
        lp.topMargin=a.dp(10);
        parent.addView(row,lp);
        suggestion=row;row.setVisibility(View.GONE);update();
    }
    void detach(){suggestion=null;}
    void update(){
        String selected=car();
        boolean present=!selected.isEmpty()&&java.util.Arrays.asList(connected()).contains(selected);
        carFocus.observe(selected,present,spotifyFocus());
        boolean ready=a.foreground&&!a.drawer&&a.deck!=null&&suggestion!=null&&!a.hasLauncherDialog()&&a.hasWindowFocus();
        if(carFocus.consume(ready,a.deck!=null&&(a.deck.mask&(1<<WidgetPages.MEDIA))!=0))a.deck.focusPage(WidgetPages.MEDIA);
        if(!a.foreground||a.drawer||suggestion==null)return;
        boolean show=policy.update(destination(),selected,present,enabled());
        View row=suggestion;
        if(show&&row.getVisibility()!=View.VISIBLE){row.setVisibility(View.VISIBLE);a.animateIn(row,5,220);}
        else if(!show&&row.getVisibility()!=View.GONE){row.animate().cancel();row.setAlpha(1);row.setTranslationY(0);row.setVisibility(View.GONE);}
    }
    void configureDestination(){
        EditText input=new EditText(a);input.setSingleLine(true);input.setText(destination());
        input.setHint("Home address or place");
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(240)});
        a.dialogBuilder().setTitle("Homeward destination").setView(input)
            .setPositiveButton("Save",(d,w)->{
                String entered=input.getText().toString().trim();
                if(!ContextActionPolicy.validDestination(entered)){toast("Enter a home address or place");return;}
                a.prefs.edit().putString("homewardDestination",entered).apply();update();
            }).setNeutralButton("Clear",(d,w)->{a.prefs.edit().remove("homewardDestination").apply();update();})
            .setNegativeButton("Cancel",null).show();
    }
    void chooseCar(){
        String[] names=connected();
        if(names.length==0){a.dialogBuilder().setTitle("Car audio").setMessage("Connect your car stereo using Bluetooth, then choose it here.").setPositiveButton("Bluetooth settings",(d,w)->a.openSystem(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS))).setNegativeButton("Cancel",null).show();return;}
        a.dialogBuilder().setTitle("Choose your car audio").setSingleChoiceItems(names,java.util.Arrays.asList(names).indexOf(car()),(d,i)->{
            a.prefs.edit().putString("homewardCar",names[i]).putBoolean("homewardEnabled",true).apply();d.dismiss();update();
        }).setNeutralButton("Clear",(d,w)->{a.prefs.edit().remove("homewardCar").putBoolean("homewardEnabled",false).apply();update();}).setNegativeButton("Cancel",null).show();
    }
    void navigate(){navigate(false);}
    void navigate(boolean forceNew){
        if(!ContextActionPolicy.validDestination(destination())){configureDestination();return;}
        a.cancelPending();a.hideKeyboard();
        // Reuse Maps’ own active navigation action when the existing media permission exposes it.
        if(!forceNew&&a.reactive.mediaAllowed()&&MediaAccess.resumeMapsNavigation())return;
        String encoded=Uri.encode(destination().trim());
        // Google Maps navigation first; standard web directions are the fallback.
        Intent maps=new Intent(Intent.ACTION_VIEW,Uri.parse("google.navigation:q="+encoded+"&mode=d")).setPackage("com.google.android.apps.maps");
        try{a.startActivity(maps);return;}catch(RuntimeException ignored){}
        try{a.startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://www.google.com/maps/dir/?api=1&destination="+encoded+"&travelmode=driving&dir_action=navigate")));}catch(RuntimeException e){toast("No navigation app available");}
    }
    void voice(boolean capture){
        a.cancelPending();a.hideKeyboard();
        Intent launch=a.getPackageManager().getLaunchIntentForPackage(VOICE);
        if(launch!=null)try{a.startActivity(launch);if(capture)toast("When Voice Access is listening, say: Take a screenshot");return;}catch(RuntimeException ignored){}
        a.dialogBuilder().setTitle("Voice Access").setMessage("Install or enable Google's Voice Access, then use its Android accessibility shortcut. For screenshots, say “Take a screenshot.”")
            .setPositiveButton("Accessibility settings",(d,w)->a.openSystem(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))).setNegativeButton("Cancel",null).show();
    }
    void toast(String s){Toast.makeText(a,s,Toast.LENGTH_SHORT).show();}
    void run(String action){
        switch(action){
            case "homeward":navigate();break;
            case "voice":voice(false);break;
            case "capture":voice(true);break;
            case "quiet":a.openSystem(new Intent("android.settings.ZEN_MODE_SETTINGS"));break;
            case "bluetooth":a.openSystem(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS));break;
        }
    }
}
