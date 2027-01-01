package com.custodian.field;

import android.Manifest;
import android.animation.ValueAnimator;
import android.app.AlarmManager;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.*;
import android.hardware.*;
import android.media.audiofx.Visualizer;
import android.media.session.MediaController;
import android.media.session.PlaybackState;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;

/** Home-only effects and gestures. No network, recording, or persistent sensor data. */
final class Kinetic implements SensorEventListener {
    static final int AUDIO_PERMISSION=8201;
    static final String[] DEFAULTS={"ssh","spotify","companion","settings","messages"};
    final FieldActivity a; final Handler handler; Atmosphere atmosphere; FrameLayout aperture;
    View command; View[] slots; String[] activeSlots; float[][] points; float slotHit; float originX,originY,downX,downY; boolean tracking,held,moved,temporal,playing; int selected=-1;
    long touchedAt; float touchX,touchY,tiltX,tiltY; long audioRetryAt,audioStartedAt; final FrequencyResponse signal=new FrequencyResponse(); volatile Visualizer visualizer; int glow=80, particles=80, spectrum=80; long pulseFrame=-1; boolean liveAudio; float response=1f; ClockGesture clockGesture; final int[] touchLocation=new int[2];
    SensorManager sensors; Sensor tilt; boolean listening, saving, quietState;
    final Runnable hold;
    Kinetic(FieldActivity a){this.a=a;handler=a.handler;hold=()->{if(tracking&&!a.drawer&&a.foreground&&!moved){held=true;showAperture();}};sensors=(SensorManager)a.getSystemService(Context.SENSOR_SERVICE);if(sensors!=null)tilt=sensors.getDefaultSensor(Sensor.TYPE_GRAVITY);}
    boolean enabled(String k){return a.prefs.getBoolean(k,true);}
    boolean motion(){return KineticMath.animate(a.reactive.motion()&&!quietState,a.foreground&&!a.drawer&&!a.hasLauncherDialog()&&a.hasWindowFocus(),saving,a.batteryPercent);}
    boolean quiet(){try{android.app.NotificationManager n=(android.app.NotificationManager)a.getSystemService(Context.NOTIFICATION_SERVICE);return n!=null&&n.getCurrentInterruptionFilter()==android.app.NotificationManager.INTERRUPTION_FILTER_NONE;}catch(RuntimeException e){return false;}}
    void attach(){atmosphere=new Atmosphere();a.root.setBackgroundColor(Color.TRANSPARENT);a.surface.setBackgroundColor(FieldActivity.BG);a.surface.addView(atmosphere,0,new FrameLayout.LayoutParams(-1,-1));}
    void detach(){cancelAperture();cancelClock();stopSensors();stopAudio();signal.reset();atmosphere=null;command=null;}
    void suspend(){cancelAperture();cancelClock();playing=false;stopSensors();stopAudio();signal.reset();if(atmosphere!=null)atmosphere.invalidate();}
    void update(){
        if(a.drawer||!a.foreground||!a.hasWindowFocus()||a.hasLauncherDialog()){stopAudio();stopSensors();playing=false;return;}
        glow=intensity("resonanceGlow");particles=intensity("resonanceParticles");spectrum=intensity("resonanceSpectrum");liveAudio=a.prefs.getBoolean("kineticAudio",false);response=Math.max(35,Math.min(200,a.prefs.getInt("resonanceSmoothing",85)))/100f;
        PowerManager pm=(PowerManager)a.getSystemService(Context.POWER_SERVICE);saving=pm!=null&&pm.isPowerSaveMode();quietState=quiet();
        MediaController c=a.reactive.spotify();PlaybackState s=c==null?null:c.getPlaybackState();playing=s!=null&&s.getState()==PlaybackState.STATE_PLAYING;
        boolean portrait=a.homeCompanion!=null&&a.homeCompanion.isShown()||a.deck!=null&&a.deck.page==WidgetPages.COMPANION&&a.deck.isShown();boolean needTilt=motion()&&enabled("kineticCompanion")&&portrait&&tilt!=null; if(needTilt&&!listening)listening=sensors.registerListener(this,tilt,SensorManager.SENSOR_DELAY_UI);else if(!needTilt)stopSensors();
        if(playing&&motion()&&enabled("kineticResonance")&&a.prefs.getBoolean("kineticAudio",false)&&a.checkSelfPermission(Manifest.permission.RECORD_AUDIO)==PackageManager.PERMISSION_GRANTED){startAudio();}else stopAudio();
        if(atmosphere!=null)atmosphere.invalidate();if(command!=null)command.invalidate();if(a.deck!=null)a.deck.invalidate();
    }
    int intensity(String key){return Math.max(0,Math.min(100,a.prefs.getInt(key,80)));}
    String audioStatus(){if(!a.prefs.getBoolean("kineticAudio",false))return "Playback animation";if(a.checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED)return "Audio permission required";return visualizer!=null&&signal.fresh(SystemClock.elapsedRealtime())?"Live FFT frequency analysis":"Audio access granted · FFT runs during playback";}
    void requestAudio(){if(a.checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED)a.requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO},AUDIO_PERMISSION);else update();}
    void startAudio(){
        long now=SystemClock.elapsedRealtime();
        if(visualizer!=null){if(now-audioStartedAt>6000&&!signal.fresh(now)){stopAudio();audioRetryAt=now+30000;}return;}
        if(now<audioRetryAt)return;
        Visualizer v=null;try{
            v=new Visualizer(0);int[] sizes=Visualizer.getCaptureSizeRange();v.setCaptureSize(Math.min(sizes[1],Math.max(sizes[0],2048)));
            v.setScalingMode(Visualizer.SCALING_MODE_NORMALIZED);signal.loseInput();
            int rate=Math.min(24000,Visualizer.getMaxCaptureRate());
            int result=v.setDataCaptureListener(new Visualizer.OnDataCaptureListener(){
                public void onWaveFormDataCapture(Visualizer source,byte[] waveform,int rate){}
                public void onFftDataCapture(Visualizer source,byte[] fft,int rate){if(source==visualizer){long now=SystemClock.elapsedRealtime();boolean wake=!signal.hasSignal(now);signal.capture(fft,rate,now);if(wake&&signal.hasSignal(now))handler.post(()->{if(source==visualizer&&motion()){if(atmosphere!=null)atmosphere.invalidate();if(command!=null)command.invalidate();if(a.deck!=null){a.deck.invalidate();if(a.deck.reactivePage!=null&&a.deck.reactivePage.spectrum!=null)a.deck.reactivePage.spectrum.invalidate();}if(a.chargePulse!=null)a.chargePulse.invalidate();if(a.homeCompanion!=null)a.homeCompanion.invalidate();}});}}
            },rate,false,true);
            if(result!=Visualizer.SUCCESS)throw new IllegalStateException();visualizer=v;audioStartedAt=now;
            if(v.setEnabled(true)!=Visualizer.SUCCESS)throw new IllegalStateException();
        }catch(RuntimeException e){visualizer=null;signal.loseInput();if(v!=null)try{v.release();}catch(RuntimeException ignored){}audioRetryAt=SystemClock.elapsedRealtime()+30000;}
    }
    void stopAudio(){Visualizer v=visualizer;visualizer=null;if(v!=null){try{v.setEnabled(false);}catch(RuntimeException ignored){}try{v.release();}catch(RuntimeException ignored){}signal.loseInput();}pulseFrame=-1;}
    void stopSensors(){if(listening&&sensors!=null)sensors.unregisterListener(this);listening=false;tiltX=tiltY=0;}
    @Override public void onSensorChanged(SensorEvent e){tiltX=tiltX*.8f+KineticMath.clamp(e.values[0]/9.81f,-1,1)*.2f;tiltY=tiltY*.8f+KineticMath.clamp(e.values[1]/9.81f,-1,1)*.2f;}
    @Override public void onAccuracyChanged(Sensor s,int accuracy){}
    void frame(){
        long now=SystemClock.elapsedRealtime(),frame=now/16;
        if(frame==pulseFrame)return;pulseFrame=frame;
        if(!motion()||!enabled("kineticResonance")){signal.reset();return;}
        signal.advance(now,playing,liveAudio,response);
    }
    float pulse(){frame();return signal.light();}
    float glowPulse(){frame();return ResonanceSignal.scaled(.24f*signal.light()+.76f*signal.impact(),glow);}
    float bassPulse(){frame();return ResonanceSignal.scaled(.38f*signal.bass()+.62f*signal.impact(),glow);}
    float midPulse(){frame();return ResonanceSignal.scaled(.4f*signal.mid(),glow);}
    float motionBass(){frame();return ResonanceSignal.scaled(.35f*signal.bass()+.65f*signal.impact(),particles);}
    float motionMid(){frame();return ResonanceSignal.scaled(signal.mid(),particles);}
    float motionTreble(){frame();return ResonanceSignal.scaled(signal.treble(),particles);}
    float particlePulse(){frame();return ResonanceSignal.scaled(.28f*signal.bass()+.20f*signal.mid()+.20f*signal.treble()+.32f*signal.impact(),particles);}
    float spectrumBand(int i){frame();return ResonanceSignal.scaled(signal.band(i),spectrum);}
    boolean resonanceVisible(){frame();return signal.visible();}
    boolean resonanceAnimating(){return motion()&&enabled("kineticResonance")&&((playing&&!liveAudio)||resonanceVisible()||(playing&&signal.hasSignal(SystemClock.elapsedRealtime())));}
    void touch(MotionEvent e){if(atmosphere==null||a.drawer||!motion()||!enabled("kineticParticles"))return;if(e.getActionMasked()==MotionEvent.ACTION_DOWN||e.getActionMasked()==MotionEvent.ACTION_MOVE){atmosphere.getLocationOnScreen(touchLocation);touchX=e.getRawX()-touchLocation[0];touchY=e.getRawY()-touchLocation[1];touchedAt=SystemClock.elapsedRealtime();atmosphere.invalidate();}}
    void bindCommand(View v){command=v;v.setOnLongClickListener(w->{if(enabled("kineticAperture")){showAperture();return true;}return false;});v.setOnTouchListener((w,e)->{
        if(!enabled("kineticAperture"))return false;
        switch(e.getActionMasked()){
            case MotionEvent.ACTION_DOWN:tracking=true;held=moved=false;downX=e.getRawX();downY=e.getRawY();w.setPressed(true);handler.postDelayed(hold,320);return true;
            case MotionEvent.ACTION_MOVE:if(!held&&Math.hypot(e.getRawX()-downX,e.getRawY()-downY)>a.dp(18)){moved=true;handler.removeCallbacks(hold);}return true;
            case MotionEvent.ACTION_UP:handler.removeCallbacks(hold);w.setPressed(false);tracking=false;if(!held&&!moved)w.performClick();return true;
            case MotionEvent.ACTION_CANCEL:handler.removeCallbacks(hold);w.setPressed(false);tracking=false;if(held)cancelAperture();return true;
            default:return true;
        }
    });}
    int slotCount(){return ApertureIcons.count(a.prefs.getInt("apertureCount",7));}
    String slot(int i){return a.prefs.getString("apertureSlot"+i,"auto");}
    String label(String key){if(key.startsWith("app:")){FieldActivity.AppEntry e=a.find(key.substring(4));return e==null?"App":e.name;}switch(key){case "ephemera":return "Ephemera";case "scratch":return "Scratch camera";case "updateLauncher":return "Update launcher";case "voice":return "Voice Access";case "capture":return "Screenshot via Voice Access";case "homeward":return "Navigate home";case "quiet":return "Do Not Disturb";case "bluetooth":return "Bluetooth";case "dim":return "Dim display";case "mute":return "Mute media";case "next":return "Next track";case "pause":return "Pause";case "play":return "Play";case "muse":return a.reactive.companionDisplayName();case "auto":return "Automatic";case "ssh":return "SSH";case "spotify":return "Spotify";case "companion":return a.reactive.companionDisplayName();case "settings":return "Settings";case "messages":return "Messages";case "controls":return "Controls";case "system":return "System";default:return "Search";}}
    String glyph(String key){if(key.startsWith("app:")){FieldActivity.AppEntry e=a.find(key.substring(4));return e==null?"shortcuts":e.destination!=null?"destination":ApertureIcons.category(e.name,e.component.getPackageName());}switch(key){case "ephemera":return "gallery";case "scratch":return "camera";case "updateLauncher":return "terminal";case "voice":return "mic";case "capture":return "capture";case "homeward":return "navigation";case "quiet":return "quiet";case "bluetooth":return "bluetooth";case "spotify":return "music";case "companion":return "companion";case "settings":return "settings";case "messages":return "chat";case "controls":return "sliders";case "system":return "settingsSearch";case "ssh":return "terminal";case "search":return "search";default:return "shortcuts";}}
    String identity(String key){if(key.startsWith("app:")){FieldActivity.AppEntry e=a.find(key.substring(4));if(e!=null){if(e.destination!=null)return e.key;String pkg=e.component.getPackageName();if(pkg.equals("com.spotify.music"))return "spotify";if(e.key.equals(a.prefs.getString("companionComponent",""))||e.name.equalsIgnoreCase("Muse"))return "companion";if(pkg.equals("com.google.android.apps.messaging")||pkg.equals("com.android.messaging"))return "messages";return "pkg:"+pkg;}}return key;}
    void recordInstinct(String key){
        String id=identity(key);String p="instinct."+id+".";
        int bucket=java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)/6;
        a.prefs.edit().putInt(p+"count",Math.min(100,a.prefs.getInt(p+"count",0)+1)).putLong(p+"last",System.currentTimeMillis()).putInt(p+"bucket"+bucket,Math.min(20,a.prefs.getInt(p+"bucket"+bucket,0)+1)).apply();
    }
    long instinctScore(String key){
        String p="instinct."+identity(key)+".";
        int bucket=java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)/6;
        return InstinctRank.score(a.prefs.getInt(p+"count",0),a.prefs.getLong(p+"last",0),a.prefs.getInt(p+"bucket"+bucket,0),System.currentTimeMillis());
    }
    String[] resolvedSlots(){int count=slotCount();String[] out=new String[count];Set<String> used=new HashSet<>();for(int i=0;i<count;i++){String k=slot(i);if(!k.equals("auto")&&(!k.startsWith("app:")||a.find(k.substring(4))!=null)){out[i]=k;used.add(identity(k));}}
        LinkedHashSet<String> candidates=new LinkedHashSet<>();for(String k:DEFAULTS)candidates.add(k);for(String k:a.favorites)candidates.add("app:"+k);if(a.showRecents)for(String k:a.recent)candidates.add("app:"+k);
        for(FieldActivity.AppEntry e:a.personal.destinations)candidates.add("app:"+e.key);
        for(String category:new String[]{"browser","camera","mail","terminal","map","calendar","folder","phone"})for(FieldActivity.AppEntry e:a.apps)if(ApertureIcons.category(e.name,e.component.getPackageName()).equals(category))candidates.add("app:"+e.key);
        candidates.add("homeward");candidates.add("bluetooth");candidates.add("controls");candidates.add("system");candidates.add("search");for(FieldActivity.AppEntry e:a.apps)candidates.add("app:"+e.key);
        for(int i=0;i<count;i++)if(out[i]==null){
            ArrayList<String> eligible=new ArrayList<>();Map<String,Long> scores=new HashMap<>();
            for(String k:candidates){if(k.startsWith("app:")&&(a.find(k.substring(4))==null||a.hiddenApps.contains(k.substring(4))))continue;if(used.contains(identity(k)))continue;eligible.add(k);scores.put(k,instinctScore(k));}
            String k=InstinctRank.choose(eligible,scores,a.prefs.getString("instinct.slot."+i,null));
            out[i]=k==null?"search":k;used.add(identity(out[i]));a.prefs.edit().putString("instinct.slot."+i,out[i]).apply();
        }return out;
    }
    void configure(){String[] resolved=resolvedSlots();String[] labels=new String[resolved.length+1];labels[0]="Layout · "+resolved.length+" shortcuts";for(int i=0;i<resolved.length;i++)labels[i+1]=(i+1)+" · "+label(resolved[i])+(slot(i).equals("auto")?" (auto · "+instinctScore(resolved[i])+")":"");a.dialogBuilder().setTitle("Aperture shortcuts").setItems(labels,(d,i)->{if(i==0){int[] counts={5,7,9};a.dialogBuilder().setTitle("Number of shortcuts").setSingleChoiceItems(new String[]{"5 · classic","7 · expanded","9 · extended"},slotCount()==5?0:slotCount()==7?1:2,(dd,j)->{a.prefs.edit().putInt("apertureCount",counts[j]).apply();dd.dismiss();configure();}).setNegativeButton("Cancel",null).show();}else editSlot(i-1);}).setNegativeButton("Done",null).show();}
    void editSlot(int i){a.dialogBuilder().setTitle("Shortcut "+(i+1)).setItems(new String[]{"Choose action, app or destination","Choose icon","Reset to automatic"},(d,j)->{if(j==0)chooseSlot(i);else if(j==1)chooseIcon(i);else{a.prefs.edit().putString("apertureSlot"+i,"auto").remove("apertureIcon"+i).apply();configure();}}).setNegativeButton("Back",(d,w)->configure()).show();}
    void chooseSlot(int i){String[] keys={"auto","ssh","spotify","companion","settings","messages","controls","system","search","voice","capture","homeward","quiet","bluetooth","ephemera","scratch","updateLauncher"};ArrayList<String> options=new ArrayList<>(Arrays.asList(keys));ArrayList<String> names=new ArrayList<>();for(String k:keys)names.add(label(k)+(k.equals("auto")?"":" · Action"));for(FieldActivity.AppEntry app:a.apps){options.add("app:"+app.key);names.add(app.name+" · App");}for(FieldActivity.AppEntry dest:a.personal.destinations){options.add("app:"+dest.key);names.add(dest.name+" · Destination");}LinearLayout panel=a.vertical();panel.setPadding(a.dp(16),a.dp(4),a.dp(16),0);EditText query=new EditText(a);query.setSingleLine();query.setHint("Find app, destination or action");a.styleInput(query);a.fill(panel,query);ListView list=new ListView(a);panel.addView(list,new LinearLayout.LayoutParams(-1,a.dp(300)));ArrayList<Integer> visible=new ArrayList<>();ArrayAdapter<String> adapter=new ArrayAdapter<>(a,android.R.layout.simple_list_item_1,new ArrayList<String>());list.setAdapter(adapter);
        Runnable filter=()->{String q=SearchRank.normalize(query.getText().toString());visible.clear();adapter.clear();for(int j=0;j<names.size();j++)if(q.isEmpty()||SearchRank.score(q,names.get(j),"")>=0){visible.add(j);adapter.add(names.get(j));}adapter.notifyDataSetChanged();};query.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence t,int st,int c,int x){}public void onTextChanged(CharSequence t,int st,int b,int c){filter.run();}public void afterTextChanged(android.text.Editable e){}});filter.run();android.app.AlertDialog dialog=a.dialogBuilder().setTitle("Choose shortcut "+(i+1)).setView(panel).setNegativeButton("Back",(d,w)->editSlot(i)).create();list.setOnItemClickListener((parent,v,pos,id)->{if(pos<visible.size()){a.prefs.edit().putString("apertureSlot"+i,options.get(visible.get(pos))).apply();dialog.dismiss();configure();}});dialog.show();}
    void chooseIcon(int i){String current=a.prefs.getString("apertureIcon"+i,"auto");int selected=Arrays.asList(ApertureIcons.IDS).indexOf(current);a.dialogBuilder().setTitle("Shortcut icon").setSingleChoiceItems(ApertureIcons.NAMES,Math.max(0,selected),(d,j)->{a.prefs.edit().putString("apertureIcon"+i,ApertureIcons.IDS[j]).apply();d.dismiss();configure();}).setNegativeButton("Back",(d,w)->editSlot(i)).show();}
    void assignApp(FieldActivity.AppEntry app){String[] resolved=resolvedSlots();String[] labels=new String[resolved.length];for(int i=0;i<resolved.length;i++)labels[i]=(i+1)+" · "+label(resolved[i]);a.dialogBuilder().setTitle("Add "+app.name+" to Aperture").setItems(labels,(d,i)->a.prefs.edit().putString("apertureSlot"+i,"app:"+app.key).apply()).setNegativeButton("Cancel",null).show();}
    View slotIcon(String key,int index,int size){String style=a.prefs.getString("apertureIcon"+index,"auto");String kind=style.equals("auto")?glyph(key):style;if(kind.equals("native")&&key.startsWith("app:")){FieldActivity.AppEntry e=a.find(key.substring(4));if(e!=null&&e.icon!=null){ImageView icon=a.appIcon(e,Math.max(18,size-12));icon.setScaleType(ImageView.ScaleType.FIT_CENTER);return icon;}}if(kind.equals("native"))kind=glyph(key);if(kind.equals("native"))kind="shortcuts";return a.icon(kind,FieldActivity.AMBER,Math.max(18,size/2),null,null);}
    void run(String key){cancelAperture();if(!key.startsWith("app:")&&!key.equals("settings")&&!key.equals("system"))recordInstinct(key);if(key.startsWith("app:")){FieldActivity.AppEntry e=a.find(key.substring(4));if(e!=null)a.launch(e);return;}switch(key){case "ephemera":case "scratch":case "updateLauncher":a.reactive.command(key);break;case "voice":case "capture":case "homeward":case "quiet":case "bluetooth":a.utilities.run(key);break;case "ssh":a.reactive.ssh();break;case "spotify":a.reactive.openPackage("com.spotify.music");break;case "companion":a.reactive.companion();break;case "settings":a.settings();break;case "system":a.systemSearch();break;case "controls":a.reactive.openControls();break;case "messages":a.openSystem(new android.content.Intent(android.content.Intent.ACTION_MAIN).addCategory(android.content.Intent.CATEGORY_APP_MESSAGING));break;default:a.openDrawer();}}
    void showAperture(){if(aperture!=null||command==null||a.drawer||a.surface.getWidth()==0)return;int[] surfaceLoc=new int[2],buttonLoc=new int[2];a.surface.getLocationOnScreen(surfaceLoc);command.getLocationOnScreen(buttonLoc);originX=buttonLoc[0]-surfaceLoc[0]+command.getWidth()/2f;originY=buttonLoc[1]-surfaceLoc[1]+command.getHeight()/2f;activeSlots=resolvedSlots();float unit=a.getResources().getDisplayMetrics().density;points=KineticMath.fan(a.surface.getWidth(),a.surface.getHeight(),originX,originY,unit,activeSlots.length);float itemWidth=KineticMath.slotWidth(a.surface.getWidth(),unit,activeSlots.length);int iconSize=Math.min(48,Math.max(32,Math.round(itemWidth/unit)-10));slotHit=Math.min(a.dp(34),itemWidth*.53f);selected=-1;
        aperture=new FrameLayout(a);aperture.setBackgroundColor(0xc9090b0c);aperture.setOnClickListener(v->cancelAperture());aperture.setContentDescription("Aperture shortcuts. Tap outside to close.");a.root.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);a.surface.addView(aperture,new FrameLayout.LayoutParams(-1,-1));aperture.addView(new Orbit(),new FrameLayout.LayoutParams(-1,-1));slots=new View[activeSlots.length];
        for(int i=0;i<activeSlots.length;i++){final String key=activeSlots[i];LinearLayout item=a.vertical();item.setGravity(Gravity.TOP|Gravity.CENTER_HORIZONTAL);FrameLayout iconFrame=new FrameLayout(a);boolean dest=key.startsWith("app:")&&DestinationKey.isDestination(key.substring(4));boolean action=!key.startsWith("app:")&&!key.equals("spotify")&&!key.equals("companion")&&!key.equals("messages");iconFrame.setBackground(a.shape(action?0xff293431:0xff202326,dest?iconSize/4:iconSize/2,FieldActivity.AMBER));View icon=slotIcon(key,i,iconSize);int inner=icon instanceof ImageView?a.dp(iconSize-12):a.dp(iconSize);iconFrame.addView(icon,new FrameLayout.LayoutParams(inner,inner,Gravity.CENTER));item.addView(iconFrame,new LinearLayout.LayoutParams(a.dp(iconSize),a.dp(iconSize)));TextView name=a.text(label(key),11,FieldActivity.INK,false);name.setGravity(Gravity.CENTER);name.setSingleLine();name.setEllipsize(android.text.TextUtils.TruncateAt.END);a.fill(item,name);item.setContentDescription(label(key)+(dest?", destination":action?", action":", app"));item.setFocusable(true);item.setOnClickListener(v->run(key));slots[i]=item;FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(Math.round(itemWidth),a.dp(iconSize+20));lp.leftMargin=Math.round(points[i][0]-itemWidth/2);lp.topMargin=Math.round(points[i][1]-a.dp(iconSize)/2f);aperture.addView(item,lp);if(motion()){item.setAlpha(0);item.setTranslationX(originX-points[i][0]);item.setTranslationY(originY-points[i][1]);item.setScaleX(.55f);item.setScaleY(.55f);item.animate().alpha(1).translationX(0).translationY(0).scaleX(1).scaleY(1).setStartDelay(i*22).setDuration(260).setInterpolator(new android.view.animation.OvershootInterpolator(.8f)).start();}}
        Glyph close=a.icon("clear",FieldActivity.AMBER,26,"Close Aperture",this::cancelAperture);close.setBackground(a.shape(0xff202326,30,FieldActivity.AMBER));FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(a.dp(60),a.dp(60));lp.leftMargin=Math.round(originX-a.dp(30));lp.topMargin=Math.round(originY-a.dp(30));aperture.addView(close,lp);command.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);}
    boolean intercept(MotionEvent e){if(aperture==null||!tracking)return false;int[] pos=new int[2];a.surface.getLocationOnScreen(pos);int action=e.getActionMasked();if(action==MotionEvent.ACTION_MOVE||action==MotionEvent.ACTION_UP){int hit=KineticMath.hit(points,e.getRawX()-pos[0],e.getRawY()-pos[1],slotHit);if(hit!=selected){if(selected>=0)slots[selected].setScaleX(1);if(selected>=0)slots[selected].setScaleY(1);selected=hit;if(hit>=0){slots[hit].setScaleX(1.15f);slots[hit].setScaleY(1.15f);command.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);}}if(action==MotionEvent.ACTION_UP){tracking=false;held=false;command.setPressed(false);if(selected>=0)run(activeSlots[selected]);else if(Math.hypot(e.getRawX()-downX,e.getRawY()-downY)>a.dp(30))cancelAperture();}return true;}if(action==MotionEvent.ACTION_CANCEL||action==MotionEvent.ACTION_POINTER_DOWN){cancelAperture();return true;}return true;}
    boolean cancelAperture(){handler.removeCallbacks(hold);tracking=false;held=false;if(command!=null)command.setPressed(false);if(aperture==null)return false;if(aperture.getParent() instanceof FrameLayout)((FrameLayout)aperture.getParent()).removeView(aperture);aperture=null;slots=null;activeSlots=null;selected=-1;if(a.root!=null)a.root.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_AUTO);return true;}
    static final class TimelineItem {
        final String title,detail,key;final android.app.PendingIntent alarm;
        TimelineItem(String title,String detail,String key,android.app.PendingIntent alarm){this.title=title;this.detail=detail;this.key=key;this.alarm=alarm;}
    }
    void bindClock(View v){v.setOnTouchListener(new ClockGesture());}
    void cancelClock(){if(clockGesture!=null)clockGesture.finish(false);temporal=false;}
    final class ClockGesture implements View.OnTouchListener {
        float x,y,leftStep,rightStep;boolean dragging,down;int last=-2;View target;ArrayList<TimelineItem> items;
        String originalTime,originalDate;int oldDateColor;
        public boolean onTouch(View w,MotionEvent e){
            int action=e.getActionMasked();if(!enabled("kineticTimeline")){if(down)finish(false);return false;}
            if(action==MotionEvent.ACTION_DOWN){if(clockGesture!=null&&clockGesture!=this)clockGesture.finish(false);clockGesture=this;target=w;x=e.getRawX();y=e.getRawY();down=true;dragging=false;last=-2;return true;}
            if(!down)return true;
            if(action==MotionEvent.ACTION_POINTER_DOWN||action==MotionEvent.ACTION_CANCEL){finish(false);return true;}
            float dx=e.getRawX()-x,dy=e.getRawY()-y;
            if(action==MotionEvent.ACTION_MOVE){
                if(!dragging&&Math.abs(dx)>a.dp(18)&&Math.abs(dx)>Math.abs(dy)*1.5f){
                    items=timeline();if(items.isEmpty()){finish(false);return true;}
                    dragging=true;temporal=true;originalTime=a.clock.getText().toString();originalDate=a.date.getText().toString();oldDateColor=a.date.getCurrentTextColor();
                    int[] loc=new int[2];a.surface.getLocationOnScreen(loc);float local=x-loc[0];leftStep=KineticMath.timelineStep(local,a.dp(18),a.dp(24),a.dp(62),items.size());rightStep=KineticMath.timelineStep(a.surface.getWidth()-local,a.dp(18),a.dp(24),a.dp(62),items.size());w.getParent().requestDisallowInterceptTouchEvent(true);
                }
                if(dragging)select(dx);
                return true;
            }
            if(action==MotionEvent.ACTION_UP){if(dragging){select(dx);finish(true);}else{boolean tap=Math.hypot(dx,dy)<a.dp(18);finish(false);if(tap)w.performClick();}return true;}
            return true;
        }
        void select(float dx){int i=KineticMath.timelineIndex(dx,a.dp(18),dx<0?leftStep:rightStep,items.size());if(i==last)return;last=i;target.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);if(i<0){a.clock.setText(originalTime);a.date.setText(originalDate);a.date.setTextColor(oldDateColor);}else{TimelineItem item=items.get(i);a.clock.setText(item.title);a.date.setText(item.detail.isEmpty()?"↵":item.detail+"  ↵");a.date.setTextColor(FieldActivity.AMBER);}}
        void finish(boolean launch){
            TimelineItem chosen=launch&&dragging&&items!=null&&last>=0&&last<items.size()?items.get(last):null;
            if(dragging&&a.clock!=null&&a.date!=null){a.clock.setText(originalTime);a.date.setText(originalDate);a.date.setTextColor(oldDateColor);}
            if(target!=null&&target.getParent()!=null)target.getParent().requestDisallowInterceptTouchEvent(false);
            down=false;dragging=false;temporal=false;last=-2;items=null;if(clockGesture==this)clockGesture=null;
            if(chosen!=null&&a.foreground&&!a.drawer&&a.hasWindowFocus())openTimeline(chosen);
        }
    }
    ArrayList<TimelineItem> timeline(){
        ArrayList<TimelineItem> list=new ArrayList<>();
        for(String key:a.recent){FieldActivity.AppEntry app=a.find(key);if(app!=null&&!a.hiddenApps.contains(key))list.add(new TimelineItem(app.name,"",key,null));if(list.size()>=5)break;}
        AlarmManager am=(AlarmManager)a.getSystemService(Context.ALARM_SERVICE);AlarmManager.AlarmClockInfo alarm=am==null?null:am.getNextAlarmClock();if(alarm!=null){Date d=new Date(alarm.getTriggerTime());list.add(new TimelineItem(new SimpleDateFormat(android.text.format.DateFormat.is24HourFormat(a)?"HH:mm":"h:mm",Locale.getDefault()).format(d),"Alarm · "+new SimpleDateFormat("EEE, MMM d",Locale.getDefault()).format(d),null,alarm.getShowIntent()));}
        return list;
    }
    void openTimeline(TimelineItem item){if(item.key!=null){FieldActivity.AppEntry app=a.find(item.key);if(app!=null&&!a.hiddenApps.contains(item.key))a.launch(app);return;}if(item.alarm!=null)try{item.alarm.send();return;}catch(android.app.PendingIntent.CanceledException|RuntimeException ignored){}a.openSystem(new android.content.Intent(android.provider.AlarmClock.ACTION_SHOW_ALARMS));}
    final class Orbit extends View {final Paint p=new Paint(3);Orbit(){super(a);setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}@Override protected void onDraw(Canvas c){p.setColor(FieldActivity.AMBER);p.setAlpha(65);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(a.dp(1));for(float[] q:points)c.drawLine(originX,originY,q[0],q[1],p);for(int i=1;i<3;i++)c.drawCircle(originX,originY,a.dp(i*45),p);}}
    final class Atmosphere extends View {
        final Paint p=new Paint(3); RadialGradient gradient,upperGlow; int gradientColor; final int step=a.dp(24); final float falloff=2f*a.dp(75)*a.dp(75);
        Atmosphere(){super(a);setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
        @Override protected void onSizeChanged(int w,int h,int ow,int oh){gradient=upperGlow=null;}
        @Override protected void onDraw(Canvas c){
            if(a.drawer||!motion()||!isShown())return;
            long now=SystemClock.elapsedRealtime(),age=now-touchedAt;float fade=age>=0&&age<650?1-age/650f:0;fade=fade*fade*(3-2*fade);
            float beat=glowPulse(),bass=bassPulse(),mid=midPulse(),particle=particlePulse();
            boolean ambient=enabled("kineticAtmosphere")&&(playing||a.charging||resonanceVisible());boolean dots=enabled("kineticParticles")&&(fade>0||ambient);
            if(ambient&&(a.charging||beat>0||bass>0||mid>0)){
                if(gradient==null||gradientColor!=FieldActivity.AMBER){gradientColor=FieldActivity.AMBER;int[] colors={a.accentTint(255),a.accentTint(85),a.accentTint(0)};float[] stops={0,.42f,1};gradient=new RadialGradient(getWidth()*.04f,getHeight()*.78f,Math.max(1,getWidth()*.68f),colors,stops,Shader.TileMode.CLAMP);upperGlow=new RadialGradient(getWidth()*.96f,getHeight()*.25f,Math.max(1,getWidth()*.58f),colors,stops,Shader.TileMode.CLAMP);}
                p.setStyle(Paint.Style.FILL);p.setColor(Color.WHITE);p.setAlpha((int)Math.min(78,(a.charging?12:0)+bass*24+beat*63));p.setShader(gradient);c.drawRect(0,0,getWidth(),getHeight(),p);
                p.setAlpha((int)Math.min(38,mid*65));p.setShader(upperGlow);c.drawRect(0,0,getWidth(),getHeight(),p);p.setShader(null);
            }
            if(dots){
                float wave=(now%600_000L)/410f,mb=motionBass(),mm=motionMid(),mt=motionTreble();
                float w=Math.max(1,getWidth()),h=Math.max(1,getHeight());
                for(int y=step;y<getHeight();y+=step)for(int x=step;x<getWidth();x+=step){
                    float dx=x-touchX,dy=y-touchY;float f=fade>0?fade*(float)Math.exp(-(dx*dx+dy*dy)/falloff):0;
                    float edge=1-Math.min(1,Math.abs(x-w*.5f)/(w*.5f));float contrast=.38f+.62f*(1-edge);
                    float phase=wave-y*.024f+x*.015f;
                    float ripple=(float)Math.sin(phase)*mm,radial=mb*(float)Math.sin(phase*.65f);
                    float sx=x+dx*f*.23f+ripple*a.dp(12)+radial*(x/w-.5f)*a.dp(26);
                    float sy=y+dy*f*.23f+(float)Math.cos(phase)*mm*a.dp(16)-radial*a.dp(11);
                    float shimmer=.5f+.5f*(float)Math.sin(phase*2.3f+x*.11f);
                    int alpha=(int)Math.min(160,f*85+contrast*(particle*64+mb*60+mt*shimmer*95));if(alpha<1)continue;
                    p.setColor(a.accentTint(alpha/5));c.drawCircle(sx,sy,Math.max(1,a.dp(2)*(1+f+mb)),p);
                    p.setColor(a.accentTint(alpha));c.drawCircle(sx,sy,Math.max(1,a.dp(1)*(1+f+mt*shimmer)),p);
                }
            }
            int weather=a.weather==null?0:a.weather.effect();
            if(weather!=0){
                p.setShader(null);p.setStyle(Paint.Style.FILL);
                float w=getWidth(),h=getHeight();if(w>0&&h>0){
                    // Sparse, slow particles with a soft edge fade; never a strobe or full-screen flash.
                    for(int i=0;i<(weather==3?7:20);i++){
                        float speed=weather==1?.065f:weather==2?.018f:.008f;
                        float y=(now*speed+i*97f)%h,x=(i*127f+now*(weather==1?.012f:.006f))%w;
                        float envelope=Math.min(1,Math.min(y/h,(h-y)/h)*6);
                        p.setColor(a.accentTint((int)(envelope*(weather==3?8:25))));
                        if(weather==1){p.setStrokeWidth(a.dp(1));c.drawLine(x,y,x+a.dp(3),y+a.dp(13),p);}
                        else if(weather==2)c.drawCircle(x,y,a.dp(1.5f),p);
                        else {p.setShader(new RadialGradient(x,y,Math.max(1,w*.32f),new int[]{a.accentTint((int)(envelope*10)),a.accentTint(0)},null,Shader.TileMode.CLAMP));c.drawCircle(x,y,w*.32f,p);p.setShader(null);}
                    }
                    postInvalidateDelayed(50);
                }
            }
            if(fade>0||ambient&&resonanceAnimating()&&(glow>0||particles>0&&dots))postInvalidateOnAnimation();
        }
    }
}
