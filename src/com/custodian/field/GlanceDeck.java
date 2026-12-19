package com.custodian.field;

import android.animation.ValueAnimator;
import android.app.*;
import android.content.*;
import android.net.*;
import android.os.*;
import android.view.*;
import android.view.animation.DecelerateInterpolator;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;

/** Compact, theme-aware pages. Native widget touch input is never intercepted here. */
final class GlanceDeck extends LinearLayout {
    final FieldActivity a;
    int mask,page;
    FrameLayout content;
    TextView primary,secondary,tertiary; ReactivePage reactivePage;
    LinearLayout dots;
    float x,y;
    boolean swiping, zoomGesture; float zoomScale=1; ScaleGestureDetector zoomDetector;
    long lastDeviceRefresh=-10000;
    GlanceDeck(FieldActivity a){super(a);this.a=a;setOrientation(VERTICAL);setPadding(a.dp(18),a.dp(4),a.dp(18),a.dp(4));setBackground(a.cardSurface());mask=WidgetPages.cleanMask(a.prefs.getInt("widgetMask",WidgetPages.DEFAULT_MASK));page=WidgetPages.select(mask,a.prefs.getInt("widgetPage",0));zoomDetector=new ScaleGestureDetector(a,new ScaleGestureDetector.SimpleOnScaleGestureListener(){@Override public boolean onScaleBegin(ScaleGestureDetector d){zoomScale=1;return true;}@Override public boolean onScale(ScaleGestureDetector d){zoomScale*=d.getScaleFactor();return true;}});render(0);}
    boolean compact(){return a.prefs.getBoolean("compactWidget"+page,false);}
    void resize(boolean compact){if(page==WidgetPages.NATIVE||compact()==compact)return;a.prefs.edit().putBoolean("compactWidget"+page,compact).apply();performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);render(0);if(a.kinetic.motion())a.animateIn(content,6,200);}
    @Override public boolean dispatchTouchEvent(MotionEvent e){int action=e.getActionMasked();if(page!=WidgetPages.NATIVE&&a.kinetic.enabled("kineticZoom")){
        if(action==MotionEvent.ACTION_DOWN){zoomGesture=false;zoomScale=1;zoomDetector.onTouchEvent(e);}
        else if(action==MotionEvent.ACTION_MOVE&&!zoomGesture){zoomDetector.onTouchEvent(e);}
        else if(action==MotionEvent.ACTION_POINTER_DOWN&&!zoomGesture){zoomGesture=true;zoomScale=1;getParent().requestDisallowInterceptTouchEvent(true);MotionEvent cancel=MotionEvent.obtain(e);cancel.setAction(MotionEvent.ACTION_CANCEL);super.dispatchTouchEvent(cancel);cancel.recycle();zoomDetector.onTouchEvent(e);return true;}
        else if(zoomGesture){zoomDetector.onTouchEvent(e);if(action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_CANCEL){zoomGesture=false;getParent().requestDisallowInterceptTouchEvent(false);if(action==MotionEvent.ACTION_UP){int z=KineticMath.zoom(zoomScale);if(z!=0)resize(z<0);}}return true;}
    }return super.dispatchTouchEvent(e);}
    final android.graphics.Paint resonancePaint=new android.graphics.Paint(3);
    @Override protected void dispatchDraw(android.graphics.Canvas canvas){super.dispatchDraw(canvas);if(!a.kinetic.motion())return;float beat=a.kinetic.glowPulse(),mid=a.kinetic.midPulse();float energy=Math.min(1,beat*.85f+mid*.28f);if(energy>.001f){resonancePaint.setStyle(android.graphics.Paint.Style.STROKE);for(int layer=3;layer>=1;layer--){float inset=a.dp(layer*2);if(getWidth()<=2*inset||getHeight()<=2*inset)continue;resonancePaint.setColor(a.accentTint((int)(energy*(layer==1?84:layer==2?16:5))));resonancePaint.setStrokeWidth(Math.max(1,a.dp(layer==1?1:layer*2)));canvas.drawRoundRect(inset,inset,getWidth()-inset,getHeight()-inset,a.dp(24),a.dp(24),resonancePaint);}}if(a.kinetic.glow>0&&a.kinetic.resonanceAnimating())postInvalidateOnAnimation();}
    void render(int direction){
        removeAllViews();primary=secondary=tertiary=null;reactivePage=null;lastDeviceRefresh=-10000;
        LinearLayout head=a.horizontal();
        Glyph mark=a.icon(pageIcon(),FieldActivity.AMBER,18,null,null);LayoutParams markLp=new LayoutParams(a.dp(24),a.dp(44));markLp.rightMargin=a.dp(8);head.addView(mark,markLp);
        TextView title=a.text(WidgetPages.NAMES[page],14,FieldActivity.INK,false);title.setTypeface(android.graphics.Typeface.create("sans-serif-medium",0));title.setSingleLine();head.addView(title,new LayoutParams(0,-2,1));if(page==WidgetPages.MEDIA){title.setOnClickListener(v->a.reactive.openPackage("com.spotify.music"));title.setContentDescription("Open Spotify");title.setFocusable(true);}
        a.iconIn(head,a.icon("more",FieldActivity.MUTED,22,"Widget options",this::options),48,48);
        a.fill(this,head);a.space(this,4);
        content=new FrameLayout(a);a.fill(this,content);content.setMinimumHeight(a.dp(compact()&&page!=WidgetPages.NATIVE?52:80));
        if(page==WidgetPages.NATIVE){View widget=a.nativeWidgets.view();if(widget!=null)content.addView(widget,new FrameLayout.LayoutParams(-1,a.dp(a.prefs.getBoolean("widgetTall",false)?240:160)));else{TextView add=a.action("Add Android widget",()->a.nativeWidgets.choose());content.addView(add,new FrameLayout.LayoutParams(-1,-2,Gravity.CENTER_VERTICAL));}}
        else if(page>=WidgetPages.MEDIA){reactivePage=new ReactivePage(a,page,compact());content.addView(reactivePage,new FrameLayout.LayoutParams(-1,-2));}
        else{
            LinearLayout body=a.vertical();body.setPadding(a.dp(2),a.dp(6),a.dp(2),a.dp(8));
            primary=a.text("",26,FieldActivity.INK,false);primary.setTypeface(android.graphics.Typeface.create("sans-serif-light",0));primary.setEllipsize(android.text.TextUtils.TruncateAt.END);primary.setMaxLines(page==WidgetPages.NOTE?2:1);a.fill(body,primary);
            secondary=a.text("",13,FieldActivity.MUTED,false);secondary.setMaxLines(2);secondary.setPadding(0,a.dp(5),0,0);a.fill(body,secondary);
            tertiary=a.text("",12,FieldActivity.AMBER,false);tertiary.setMaxLines(1);tertiary.setPadding(0,a.dp(3),0,0);a.fill(body,tertiary);
            content.addView(body,new FrameLayout.LayoutParams(-1,-2,Gravity.CENTER_VERTICAL));
            if(page==WidgetPages.NOTE){body.setOnClickListener(v->editNote());body.setContentDescription("Edit quick note");body.setFocusable(true);}
            else if(page==WidgetPages.GLANCE){body.setOnClickListener(v->a.openSystem(new Intent(android.provider.AlarmClock.ACTION_SHOW_ALARMS)));body.setContentDescription("Open alarms");body.setFocusable(true);}
            else if(page==WidgetPages.DEVICE){body.setOnClickListener(v->a.openSystem(new Intent(android.provider.Settings.ACTION_BATTERY_SAVER_SETTINGS)));body.setFocusable(true);}
            else if(page==WidgetPages.CONNECTION){body.setOnClickListener(v->a.openSystem(new Intent(android.provider.Settings.ACTION_WIRELESS_SETTINGS)));body.setFocusable(true);}
            LinearLayout affordance=a.horizontal();TextView hint=a.text(page==WidgetPages.NOTE?"Edit note":page==WidgetPages.GLANCE?"Alarms":page==WidgetPages.DEVICE?"Battery settings":"Network settings",12,FieldActivity.AMBER,false);affordance.addView(hint,new LayoutParams(0,-2,1));a.iconIn(affordance,a.icon("right",FieldActivity.AMBER,17,null,null),28,28);a.space(body,7);a.fill(body,affordance);a.ripple(body);body.setOnLongClickListener(v->{options();return true;});
        }
        a.space(this,8);LinearLayout footer=a.horizontal();footer.setBackground(a.shape(0xff101214,18,0));
        a.iconIn(footer,a.icon("left",FieldActivity.AMBER,25,"Previous widget",()->move(-1)),52,48);
        dots=a.horizontal();dots.setGravity(Gravity.CENTER);for(int id:WidgetPages.enabled(mask)){View dot=new View(a);dot.setBackground(a.shape(id==page?FieldActivity.AMBER:0xff494d50,3,0));LayoutParams lp=new LayoutParams(a.dp(id==page?18:5),a.dp(4));lp.setMargins(a.dp(3),0,a.dp(3),0);dots.addView(dot,lp);}footer.addView(dots,new LayoutParams(0,a.dp(48),1));dots.setContentDescription("Widget "+(WidgetPages.enabled(mask).indexOf(page)+1)+" of "+WidgetPages.enabled(mask).size());
        a.iconIn(footer,a.icon("right",FieldActivity.AMBER,25,"Next widget",()->move(1)),52,48);a.fill(this,footer);
        update();
        if(direction!=0&&a.reactive.motion()){content.setAlpha(.2f);content.setTranslationX(a.dp(24*direction));content.animate().alpha(1).translationX(0).setDuration(220).setInterpolator(new android.view.animation.PathInterpolator(.2f,.8f,.2f,1f)).start();dots.setAlpha(.5f);dots.animate().alpha(1).setDuration(180).start();}
    }
    String pageIcon(){switch(page){case WidgetPages.GLANCE:return "alarm";case WidgetPages.DEVICE:return "battery";case WidgetPages.CONNECTION:return "network";case WidgetPages.NOTE:return "note";case WidgetPages.MEDIA:return "music";case WidgetPages.CONTROLS:return "sliders";case WidgetPages.COMPANION:return "companion";case WidgetPages.SSH:return "search";default:return "shortcuts";}}
    void focusPage(int target){if(page==target||WidgetPages.select(mask,target)!=target)return;page=target;a.prefs.edit().putInt("widgetPage",page).apply();render(1);}
    void move(int direction){int next=WidgetPages.move(mask,page,direction);if(next==page)return;page=next;a.prefs.edit().putInt("widgetPage",page).apply();performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);render(direction);}
    void update(){
        invalidate();
        if(reactivePage!=null){reactivePage.update();return;}if(primary==null)return;
        switch(page){
            case WidgetPages.GLANCE:
                AlarmManager am=(AlarmManager)a.getSystemService(Context.ALARM_SERVICE);AlarmManager.AlarmClockInfo alarm=am==null?null:am.getNextAlarmClock();
                set(primary,alarm==null?"":new SimpleDateFormat(android.text.format.DateFormat.is24HourFormat(a)?"EEE HH:mm":"EEE h:mm a",Locale.getDefault()).format(new Date(alarm.getTriggerTime())));
                set(secondary,alarm==null?"":"Next alarm");
                set(tertiary,a.charging?"Charging":"");break;
            case WidgetPages.DEVICE:
                if(SystemClock.elapsedRealtime()-lastDeviceRefresh<10000)return;lastDeviceRefresh=SystemClock.elapsedRealtime();
                StatFs fs=new StatFs(Environment.getDataDirectory().getAbsolutePath());long free=fs.getAvailableBytes();long total=fs.getTotalBytes();
                set(primary,android.text.format.Formatter.formatFileSize(a,free)+" free");
                set(secondary,"Storage · "+android.text.format.Formatter.formatFileSize(a,total)+" total");
                set(tertiary,a.batteryTemperature==Integer.MIN_VALUE?"":String.format(Locale.getDefault(),"Battery · %.1f°C",a.batteryTemperature/10f));break;
            case WidgetPages.CONNECTION:
                String connection="", detail="";
                try{ConnectivityManager cm=(ConnectivityManager)a.getSystemService(Context.CONNECTIVITY_SERVICE);Network n=cm==null?null:cm.getActiveNetwork();NetworkCapabilities cap=n==null?null:cm.getNetworkCapabilities(n);if(cap!=null){connection=cap.hasTransport(NetworkCapabilities.TRANSPORT_VPN)?"VPN":cap.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)?"Wi-Fi":cap.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)?"Mobile data":cap.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)?"Ethernet":"Connected";detail=cap.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)?"Internet available":"";}}catch(RuntimeException ignored){connection="";detail="";}
                set(primary,connection);set(secondary,detail);set(tertiary,"");break;
            case WidgetPages.NOTE:
                String note=a.prefs.getString("widgetNote","");set(primary,note.trim().isEmpty()?"":note);set(secondary,"");set(tertiary,"");break;
        }
    }
    void set(TextView v,String s){if(!s.contentEquals(v.getText()))v.setText(s);v.setVisibility(s.isEmpty()||(compact()&&v==tertiary)?GONE:VISIBLE);}
    void editNote(){EditText input=new EditText(a);input.setMinLines(3);input.setMaxLines(6);input.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE);input.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(1000)});input.setText(a.prefs.getString("widgetNote",""));AlertDialog dialog=a.dialogBuilder().setTitle("Quick note").setView(input).setPositiveButton("Save",(d,w)->{a.prefs.edit().putString("widgetNote",input.getText().toString()).apply();update();}).setNegativeButton("Cancel",null).create();input.requestFocus();dialog.show();if(dialog.getWindow()!=null)dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);}
    void options(){String[] options={"Choose pages","Add or replace Android widget","Remove Android widget","Widget height","Launcher settings","Import companion avatar","Choose companion app",page==WidgetPages.NATIVE?"Native widget uses height setting":compact()?"Expand widget":"Compact widget"};a.dialogBuilder().setTitle("Widgets").setItems(options,(d,i)->{if(i==0)choosePages();else if(i==1)a.nativeWidgets.choose();else if(i==2)a.dialogBuilder().setMessage("Remove the bound Android widget?").setPositiveButton("Remove",(dd,w)->a.nativeWidgets.remove()).setNegativeButton("Cancel",null).show();else if(i==4)a.settings();else if(i==5)a.reactive.pickAvatar();else if(i==6)a.reactive.chooseCompanion();else if(i==7)resize(!compact());else a.dialogBuilder().setTitle("Android widget height").setSingleChoiceItems(new String[]{"Compact · 160 dp","Tall · 240 dp"},a.prefs.getBoolean("widgetTall",false)?1:0,(dd,w)->{a.prefs.edit().putBoolean("widgetTall",w==1).apply();dd.dismiss();a.refreshWidgetDeck();}).setNegativeButton("Cancel",null).show();}).setNegativeButton("Cancel",null).show();}
    void choosePages(){boolean[] checked=new boolean[WidgetPages.NAMES.length];for(int i=0;i<checked.length;i++)checked[i]=(mask&(1<<i))!=0;a.dialogBuilder().setTitle("Visible pages").setMultiChoiceItems(WidgetPages.NAMES,checked,(d,i,v)->checked[i]=v).setPositiveButton("Save",(d,w)->{int bits=0;for(int i=0;i<checked.length;i++)if(checked[i])bits|=1<<i;mask=WidgetPages.cleanMask(bits);page=WidgetPages.select(mask,page);a.prefs.edit().putInt("widgetMask",mask).putInt("widgetPage",page).apply();render(0);}).setNegativeButton("Cancel",null).show();}
    boolean protectedTouch;
    boolean interactiveArea(MotionEvent e){
        if(content==null||e.getY()<content.getTop()||e.getY()>content.getBottom())return false;
        if(page==WidgetPages.NATIVE||page==WidgetPages.CONTROLS)return true;
        if(page==WidgetPages.MEDIA&&reactivePage!=null&&reactivePage.seek!=null&&reactivePage.seek.isShown()){
            android.graphics.Rect r=new android.graphics.Rect();reactivePage.seek.getGlobalVisibleRect(r);
            return r.contains((int)e.getRawX(),(int)e.getRawY());
        }
        return false;
    }
    void beginSwipe(MotionEvent e){x=e.getX();y=e.getY();swiping=false;protectedTouch=interactiveArea(e);if(protectedTouch)getParent().requestDisallowInterceptTouchEvent(true);}
    boolean horizontalSwipe(MotionEvent e){return Math.abs(e.getX()-x)>a.dp(18)&&Math.abs(e.getX()-x)>Math.abs(e.getY()-y)*1.5f;}
    @Override public boolean onInterceptTouchEvent(MotionEvent e){
        int action=e.getActionMasked();if(action==MotionEvent.ACTION_DOWN){beginSwipe(e);return false;}
        if(protectedTouch)return false;
        if(action==MotionEvent.ACTION_MOVE&&horizontalSwipe(e)){swiping=true;getParent().requestDisallowInterceptTouchEvent(true);return true;}
        return false;
    }
    @Override public boolean onTouchEvent(MotionEvent e){
        switch(e.getActionMasked()){
            case MotionEvent.ACTION_DOWN:beginSwipe(e);return true;
            case MotionEvent.ACTION_MOVE:if(!protectedTouch&&horizontalSwipe(e)){swiping=true;getParent().requestDisallowInterceptTouchEvent(true);}return true;
            case MotionEvent.ACTION_UP:if(!protectedTouch&&swiping&&Math.abs(e.getX()-x)>a.dp(36))move(e.getX()<x?1:-1);else if(!swiping&&!protectedTouch)performClick();swiping=false;protectedTouch=false;return true;
            case MotionEvent.ACTION_CANCEL:swiping=false;protectedTouch=false;return true;
            default:return true;
        }
    }
    @Override public boolean performClick(){super.performClick();return true;}
}
