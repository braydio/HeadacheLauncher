package com.custodian.field;

import android.app.Activity;
import android.app.AlertDialog;
import android.appwidget.*;
import android.content.*;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import java.util.*;

/** One locally bound widget. Old binding survives replacement until new binding succeeds. */
final class NativeWidgets {
    static final int BIND=4201, CONFIGURE=4202;
    private final FieldActivity activity;
    private final SharedPreferences prefs;
    private final AppWidgetManager manager;
    private final AppWidgetHost host;
    private int pending, active;
    private boolean listening;
    NativeWidgets(FieldActivity a){activity=a;prefs=a.prefs;manager=AppWidgetManager.getInstance(a);host=new AppWidgetHost(a,20401);active=prefs.getInt("widgetId",-1);pending=prefs.getInt("widgetPending",-1);}
    void start(){if(!listening){try{host.startListening();listening=true;}catch(RuntimeException e){notice("Android widget service unavailable");}}}
    void stop(){if(listening){try{host.stopListening();}catch(RuntimeException ignored){}listening=false;}}
    boolean hasWidget(){return active>=0&&manager.getAppWidgetInfo(active)!=null;}
    private void notice(String text){Toast.makeText(activity,text,Toast.LENGTH_SHORT).show();}
    private void delete(int id){if(id>=0)try{host.deleteAppWidgetId(id);}catch(RuntimeException ignored){}}
    void remove(){delete(active);active=-1;prefs.edit().remove("widgetId").apply();activity.refreshWidgetDeck();}
    void choose(){
        if(pending>=0){delete(pending);pending=-1;prefs.edit().remove("widgetPending").apply();}
        List<AppWidgetProviderInfo> providers=new ArrayList<>(manager.getInstalledProviders());
        providers.sort(Comparator.comparing(p->p.loadLabel(activity.getPackageManager()),String.CASE_INSENSITIVE_ORDER));
        if(providers.isEmpty()){notice("No Android widgets available");return;}
        String[] labels=new String[providers.size()];
        for(int i=0;i<labels.length;i++){AppWidgetProviderInfo p=providers.get(i);labels[i]=p.loadLabel(activity.getPackageManager())+" · "+p.provider.getPackageName();}
        activity.dialogBuilder().setTitle("Choose a widget").setItems(labels,(d,index)->bind(providers.get(index))).setNegativeButton("Cancel",null).show();
    }
    private void bind(AppWidgetProviderInfo p){
        try{pending=host.allocateAppWidgetId();prefs.edit().putInt("widgetPending",pending).apply();
            if(manager.bindAppWidgetIdIfAllowed(pending,p.provider))configure();
            else{Intent intent=new Intent(AppWidgetManager.ACTION_APPWIDGET_BIND);intent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,pending);intent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER,p.provider);activity.startActivityForResult(intent,BIND);}
        }catch(RuntimeException e){abort("Could not bind widget");}
    }
    private void configure(){
        AppWidgetProviderInfo info=manager.getAppWidgetInfo(pending);
        if(info==null){abort("Widget not available");return;}
        if(info.configure==null){commit();return;}
        try{host.startAppWidgetConfigureActivityForResult(activity,pending,0,CONFIGURE,null);}catch(RuntimeException e){abort("Widget configuration unavailable");}
    }
    boolean result(int request,int result,Intent data){
        if(request!=BIND&&request!=CONFIGURE)return false;
        if(pending<0)return true;
        if(result!=Activity.RESULT_OK){abort(null);return true;}
        if(request==BIND)configure();else commit();return true;
    }
    private void commit(){if(pending<0||manager.getAppWidgetInfo(pending)==null){abort("Widget not available");return;}int old=active;active=pending;pending=-1;prefs.edit().putInt("widgetId",active).remove("widgetPending").apply();if(old!=active)delete(old);activity.selectNativeWidget();}
    private void abort(String msg){delete(pending);pending=-1;prefs.edit().remove("widgetPending").apply();if(msg!=null)notice(msg);}
    View view(){
        if(!hasWidget())return null;
        try{AppWidgetHostView view=host.createView(activity,active,manager.getAppWidgetInfo(active));
            view.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->{if(r-l<=0||b-t<=0||(r-l==or-ol&&b-t==ob-ot))return;float density=activity.getResources().getDisplayMetrics().density;int w=(int)((r-l)/density),h=(int)((b-t)/density);try{view.updateAppWidgetSize(new Bundle(),w,h,w,h);}catch(RuntimeException ignored){}});
            return view;
        }catch(RuntimeException e){return null;}
    }
}
