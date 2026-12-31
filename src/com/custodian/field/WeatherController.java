package com.custodian.field;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.os.Build;
import android.os.CancellationSignal;
import android.os.SystemClock;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.net.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;

/** Optional foreground weather: fixed city by default, approximate device location on request. */
final class WeatherController {
    static final int PERMISSION=904;
    final FieldActivity a;
    final ExecutorService worker=Executors.newSingleThreadExecutor();
    TextView line;
    JSONObject data;
    long fetched, nextFetch, nextLocation;
    int generation, mode, lookupGeneration;
    boolean busy, destroyed;
    Double latitude,longitude;
    CancellationSignal locationRequest;
    String locationName="";
    WeatherController(FieldActivity a){
        this.a=a;mode=WeatherLogic.mode(a.prefs.getInt("weatherMode",0));
        readPlace();
        try{data=new JSONObject(a.prefs.getString("weatherCache",""));fetched=a.prefs.getLong("weatherFetched",0);if(!WeatherLogic.fresh(System.currentTimeMillis(),fetched)||data.optJSONObject("current")==null||data.optJSONObject("hourly")==null||data.optJSONObject("daily")==null)data=null;}catch(Exception ignored){}
    }
    boolean enabled(){return a.prefs.getBoolean("weatherEnabled",false);}
    boolean follow(){return a.prefs.getBoolean("weatherFollow",false);}
    boolean metric(){return a.prefs.getBoolean("weatherMetric",false);}
    String status(){return !enabled()?"Off":follow()?"Approximate device location":locationName.isEmpty()?"Choose a city":locationName;}
    void readPlace(){try{double lat=Double.parseDouble(a.prefs.getString("weatherLat","")),lon=Double.parseDouble(a.prefs.getString("weatherLon",""));if(WeatherLogic.valid(lat,lon)){latitude=lat;longitude=lon;}}catch(Exception ignored){}locationName=a.prefs.getString("weatherName","");}
    void attach(LinearLayout parent){
        line=a.text("",13,FieldActivity.MUTED,false);
        line.setSingleLine(true);line.setEllipsize(android.text.TextUtils.TruncateAt.END);line.setGravity(Gravity.CENTER_VERTICAL);line.setMinHeight(a.dp(40));
        line.setVisibility(View.GONE);line.setOnClickListener(v->forecast());line.setOnLongClickListener(v->{configure();return true;});
        final GestureDetector detector=new GestureDetector(a,new GestureDetector.SimpleOnGestureListener(){
            @Override public boolean onDown(MotionEvent e){return true;}
            @Override public boolean onSingleTapUp(MotionEvent e){if(line!=null)line.performClick();return true;}
            @Override public void onLongPress(MotionEvent e){if(line!=null)line.performLongClick();}
            @Override public boolean onFling(MotionEvent start,MotionEvent end,float vx,float vy){
                if(start!=null&&end!=null&&Math.abs(end.getX()-start.getX())>a.dp(35)&&Math.abs(end.getX()-start.getX())>Math.abs(end.getY()-start.getY())){mode=WeatherLogic.mode(mode+(end.getX()<start.getX()?1:-1));a.prefs.edit().putInt("weatherMode",mode).apply();render();if(line!=null&&a.reactive.motion()){line.setAlpha(.5f);line.animate().alpha(1).setDuration(220).start();}return true;}return false;
            }
        });
        line.setOnTouchListener((v,e)->{if(e.getActionMasked()==MotionEvent.ACTION_DOWN)v.getParent().requestDisallowInterceptTouchEvent(true);if(e.getActionMasked()==MotionEvent.ACTION_UP||e.getActionMasked()==MotionEvent.ACTION_CANCEL)v.getParent().requestDisallowInterceptTouchEvent(false);return detector.onTouchEvent(e);});
        a.fill(parent,line);render();
    }
    void detach(){line=null;}
    void pause(){if(locationRequest!=null){locationRequest.cancel();locationRequest=null;}nextLocation=0;}
    void destroy(){destroyed=true;generation++;lookupGeneration++;pause();worker.shutdownNow();}
    void reset(){generation++;busy=false;data=null;fetched=0;nextFetch=0;nextLocation=0;a.prefs.edit().remove("weatherCache").remove("weatherFetched").apply();render();}
    void place(double lat,double lon,String name){latitude=lat;longitude=lon;locationName=name;a.prefs.edit().putString("weatherLat",Double.toString(lat)).putString("weatherLon",Double.toString(lon)).putString("weatherName",name).apply();reset();}
    void permissionResult(){if(a.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)==PackageManager.PERMISSION_GRANTED){nextLocation=0;update();}else{a.prefs.edit().putBoolean("weatherFollow",false).apply();reset();}}
    void locate(long now){
        if(!follow()||a.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)!=PackageManager.PERMISSION_GRANTED||now<nextLocation)return;
        nextLocation=now+WeatherLogic.REFRESH;
        LocationManager lm=(LocationManager)a.getSystemService(Context.LOCATION_SERVICE);
        if(lm==null)return;
        try{
            Location last=lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
            if(last!=null&&System.currentTimeMillis()-last.getTime()<WeatherLogic.MAX_AGE)acceptLocation(last);
            if(Build.VERSION.SDK_INT>=30&&lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)){
                if(locationRequest!=null)locationRequest.cancel();
                locationRequest=new CancellationSignal();final CancellationSignal request=locationRequest;
                lm.getCurrentLocation(LocationManager.NETWORK_PROVIDER,request,a.getMainExecutor(),l->{if(!destroyed&&a.foreground&&follow()&&request==locationRequest&&l!=null)acceptLocation(l);if(request==locationRequest)locationRequest=null;});
            }
        }catch(RuntimeException ignored){}
    }
    void acceptLocation(Location l){
        // Round before persisting or sending; weather needs city-scale, not precise coordinates.
        double lat=Math.round(l.getLatitude()*20)/20d,lon=Math.round(l.getLongitude()*20)/20d;
        if(WeatherLogic.valid(lat,lon)&&(latitude==null||longitude==null||Math.abs(latitude-lat)>=.049||Math.abs(longitude-lon)>=.049))place(lat,lon,"Current area");
    }
    void update(){
        render();if(destroyed||!enabled()||!a.foreground||a.drawer||!a.hasWindowFocus())return;
        long now=SystemClock.elapsedRealtime();locate(now);
        if(follow()&&a.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)!=PackageManager.PERMISSION_GRANTED)return;
        if(latitude==null||longitude==null||busy||now<nextFetch)return;
        if(WeatherLogic.fresh(System.currentTimeMillis(),fetched)&&System.currentTimeMillis()-fetched<WeatherLogic.REFRESH){nextFetch=now+WeatherLogic.REFRESH-(System.currentTimeMillis()-fetched);return;}
        busy=true;nextFetch=now+WeatherLogic.RETRY;int token=generation;double lat=latitude,lon=longitude;
        worker.execute(()->{
            JSONObject result=null;
            try{result=get("https://api.open-meteo.com/v1/forecast?latitude="+lat+"&longitude="+lon+"&current=temperature_2m,weather_code,is_day&hourly=temperature_2m,precipitation_probability,weather_code&daily=temperature_2m_max,temperature_2m_min&timezone=auto&forecast_days=2&temperature_unit=fahrenheit");if(result.optJSONObject("current")==null||result.optJSONObject("hourly")==null||result.optJSONObject("daily")==null)result=null;}catch(Exception ignored){}
            final JSONObject response=result;
            a.handler.post(()->{if(destroyed||token!=generation)return;busy=false;if(response!=null){data=response;fetched=System.currentTimeMillis();nextFetch=SystemClock.elapsedRealtime()+WeatherLogic.REFRESH;a.prefs.edit().putString("weatherCache",response.toString()).putLong("weatherFetched",fetched).apply();}render();});
        });
    }
    static JSONObject get(String url)throws Exception{
        HttpURLConnection c=(HttpURLConnection)new URL(url).openConnection();c.setConnectTimeout(8000);c.setReadTimeout(8000);c.setInstanceFollowRedirects(false);c.setRequestProperty("Accept","application/json");
        try{if(c.getResponseCode()!=200)throw new IOException("Weather HTTP "+c.getResponseCode());try(InputStream in=c.getInputStream();ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] b=new byte[4096];int n;while((n=in.read(b))!=-1){if(out.size()+n>512*1024)throw new IOException("Weather response too large");out.write(b,0,n);}return new JSONObject(new String(out.toByteArray(),StandardCharsets.UTF_8));}}finally{c.disconnect();}
    }
    boolean available(){return enabled()&&(!follow()||a.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)==PackageManager.PERMISSION_GRANTED)&&data!=null&&WeatherLogic.fresh(System.currentTimeMillis(),fetched);}
    int code(){JSONObject c=available()?data.optJSONObject("current"):null;return c==null?-1:c.optInt("weather_code",-1);}
    int effect(){return a.prefs.getBoolean("weatherEffects",false)?WeatherLogic.effect(code()):0;}
    String temp(double f){if(!Double.isFinite(f))return "";int value=metric()?WeatherLogic.celsius((int)Math.round(f)):(int)Math.round(f);return value+"°";}
    String daily(){JSONObject d=data.optJSONObject("daily");if(d==null)return "";JSONArray hi=d.optJSONArray("temperature_2m_max"),lo=d.optJSONArray("temperature_2m_min");if(hi==null||lo==null)return "";String h=temp(hi.optDouble(0)),l=temp(lo.optDouble(0));return h.isEmpty()||l.isEmpty()?"":"H "+h+"  ·  L "+l;}
    int firstHour(JSONObject hours){JSONArray times=hours.optJSONArray("time");if(times==null)return 0;String[] values=new String[times.length()];for(int i=0;i<values.length;i++)values[i]=times.optString(i);JSONObject current=data.optJSONObject("current");return WeatherLogic.firstHour(values,current==null?"":current.optString("time"));}
    String rain(){JSONObject h=data.optJSONObject("hourly");if(h==null)return "";JSONArray chance=h.optJSONArray("precipitation_probability"),times=h.optJSONArray("time");if(chance==null||times==null)return "";int start=firstHour(h);int max=-1;for(int i=start;i<Math.min(chance.length(),start+6);i++)max=Math.max(max,chance.optInt(i,-1));if(max<=0)return "";return max>=50?"Rain likely · "+max+"% next 6h":"Precipitation · "+max+"% next 6h";}
    String current(){JSONObject c=data.optJSONObject("current");if(c==null)return "";String t=temp(c.optDouble("temperature_2m")),condition=WeatherLogic.condition(c.optInt("weather_code",-1));return t.isEmpty()?"":t+(condition.isEmpty()?"":"  ·  "+condition);}
    void render(){if(line==null)return;String value="";if(available()){value=mode==1?rain():mode==2?daily():current();if(value.isEmpty())value=current();if(mode==0&&!value.isEmpty()&&rain().startsWith("Rain likely"))value+="  ·  Rain likely";}line.setVisibility(value.isEmpty()?View.GONE:View.VISIBLE);if(!value.contentEquals(line.getText())){android.text.SpannableString styled=new android.text.SpannableString(value);int split=value.indexOf("  ·");if(split<0)split=value.indexOf(" ·");if(split>0)styled.setSpan(new android.text.style.ForegroundColorSpan(FieldActivity.AMBER),0,split,0);line.setText(styled);}line.setContentDescription(value+", tap for forecast, swipe for weather detail, hold for settings");}
    void forecast(){
        if(!available()){configure();return;}
        LinearLayout body=a.vertical();body.setPadding(a.dp(24),a.dp(12),a.dp(24),a.dp(16));a.fill(body,a.text(current(),32,FieldActivity.INK,false));a.space(body,8);a.fill(body,a.text(daily(),14,FieldActivity.MUTED,false));a.space(body,12);
        JSONObject hour=data.optJSONObject("hourly");JSONArray times=hour.optJSONArray("time"),temps=hour.optJSONArray("temperature_2m"),rain=hour.optJSONArray("precipitation_probability"),codes=hour.optJSONArray("weather_code");
        if(times!=null&&temps!=null){int start=firstHour(hour);for(int i=start;i<Math.min(times.length(),start+12);i++){String time=times.optString(i);if(time.length()>16)time=time.substring(0,16);if(time.length()>=16)time=time.substring(11,16);String chance=rain==null||rain.isNull(i)?"":rain.optInt(i)+"%";String condition=codes==null?"":WeatherLogic.condition(codes.optInt(i,-1));LinearLayout row=a.horizontal();row.setMinimumHeight(a.dp(42));TextView label=a.text(time,13,FieldActivity.MUTED,true);row.addView(label,new LinearLayout.LayoutParams(a.dp(65),-2));row.addView(a.text(temp(temps.optDouble(i))+"  "+condition,14,FieldActivity.INK,false),new LinearLayout.LayoutParams(0,-2,1));row.addView(a.text(chance,13,FieldActivity.AMBER,true));a.fill(body,row);a.line(body);}}
        a.space(body,10);a.fill(body,a.text("Open-Meteo · "+(metric()?"°C":"°F")+" · updated "+Math.max(0,(System.currentTimeMillis()-fetched)/60000)+" min ago",11,FieldActivity.MUTED,false));ScrollView scroll=new ScrollView(a);scroll.addView(body);a.dialogBuilder().setTitle(locationName.isEmpty()?"Weather":locationName).setView(scroll).setPositiveButton("Done",null).setNeutralButton("Settings",(d,w)->configure()).show();
    }
    void configure(){
        String[] options={"Choose fixed city", "Follow approximate location",metric()?"Use Fahrenheit":"Use Celsius",a.prefs.getBoolean("weatherEffects",false)?"Disable weather ambience":"Enable weather ambience",enabled()?"Turn weather off":"Turn weather on"};
        a.dialogBuilder().setTitle("Weather · "+status()).setItems(options,(d,i)->{
            if(i==0)searchCity();else if(i==1){a.prefs.edit().putBoolean("weatherEnabled",true).putBoolean("weatherFollow",true).remove("weatherLat").remove("weatherLon").remove("weatherName").apply();latitude=longitude=null;locationName="Current area";reset();if(a.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)!=PackageManager.PERMISSION_GRANTED)a.requestPermissions(new String[]{Manifest.permission.ACCESS_COARSE_LOCATION},PERMISSION);else update();}
            else if(i==2){a.prefs.edit().putBoolean("weatherMetric",!metric()).apply();render();configure();}
            else if(i==3){a.prefs.edit().putBoolean("weatherEffects",!a.prefs.getBoolean("weatherEffects",false)).apply();configure();}
            else{boolean on=!enabled();a.prefs.edit().putBoolean("weatherEnabled",on).apply();if(on&&latitude==null&&!follow())searchCity();else{if(!on){pause();generation++;busy=false;}nextFetch=0;update();}}
        }).setNegativeButton("Done",null).show();
    }
    void searchCity(){
        EditText city=new EditText(a);city.setSingleLine(true);city.setHint("City name");city.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        a.dialogBuilder().setTitle("Weather location").setMessage("Search for a city. Only its coordinates are used for forecasts.").setView(city).setNegativeButton("Cancel",null).setPositiveButton("Search",(d,w)->lookup(city.getText().toString().trim())).show();
    }
    void lookup(String city){
        if(city.length()<2){searchCity();return;}int token=++lookupGeneration;AlertDialog loading=a.dialogBuilder().setMessage("Finding cities…").setNegativeButton("Cancel",(d,w)->lookupGeneration++).create();loading.setOnCancelListener(d->lookupGeneration++);loading.show();
        worker.execute(()->{JSONArray results=null;try{results=get("https://geocoding-api.open-meteo.com/v1/search?name="+URLEncoder.encode(city,"UTF-8")+"&count=8&language=en&format=json").optJSONArray("results");}catch(Exception ignored){}final JSONArray found=results;a.handler.post(()->{
            if(destroyed||token!=lookupGeneration||!loading.isShowing())return;loading.dismiss();if(found==null||found.length()==0){a.dialogBuilder().setMessage("No cities found. Try another name or check your connection.").setPositiveButton("Try again",(d,w)->searchCity()).setNegativeButton("Cancel",null).show();return;}
            ArrayList<String> names=new ArrayList<>();ArrayList<JSONObject> places=new ArrayList<>();for(int i=0;i<found.length();i++){JSONObject p=found.optJSONObject(i);if(p==null||!WeatherLogic.valid(p.optDouble("latitude"),p.optDouble("longitude")))continue;String name=p.optString("name");String admin=p.optString("admin1"),country=p.optString("country");names.add(name+(admin.isEmpty()?"":", "+admin)+(country.isEmpty()?"":", "+country));places.add(p);}
            a.dialogBuilder().setTitle("Select city").setItems(names.toArray(new String[0]),(d,i)->{JSONObject p=places.get(i);pause();a.prefs.edit().putBoolean("weatherEnabled",true).putBoolean("weatherFollow",false).apply();place(p.optDouble("latitude"),p.optDouble("longitude"),names.get(i));update();}).setNegativeButton("Cancel",null).show();
        });});
    }
}
