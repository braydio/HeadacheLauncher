package com.custodian.field;

import android.app.Notification;
import android.app.PendingIntent;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;

/** Existing media permission bridge; on explicit Homeward taps, inspect only navigation metadata.
 * No message text, route details, notification history or copies are retained or transmitted. */
public final class MediaAccess extends NotificationListenerService {
    private static volatile MediaAccess connected;
    @Override public void onListenerConnected(){super.onListenerConnected();connected=this;}
    @Override public void onListenerDisconnected(){if(connected==this)connected=null;super.onListenerDisconnected();}
    @Override public void onDestroy(){if(connected==this)connected=null;super.onDestroy();}
    static boolean resumeMapsNavigation(){
        MediaAccess service=connected;if(service==null)return false;
        try{
            StatusBarNotification[] active=service.getActiveNotifications();
            if(active==null)return false;
            for(StatusBarNotification item:active){
                if(item==null||!"com.google.android.apps.maps".equals(item.getPackageName()))continue;
                Notification n=item.getNotification();if(n==null)continue;
                PendingIntent action=n.contentIntent;
                if(!ContextActionPolicy.canResumeNavigation(item.getPackageName(),n.category,item.isOngoing(),action!=null))continue;
                if(!item.getPackageName().equals(action.getCreatorPackage()))continue;
                if(android.os.Build.VERSION.SDK_INT>=31&&!action.isActivity())continue;
                try{action.send();return true;}catch(PendingIntent.CanceledException|RuntimeException ignored){}
            }
        }catch(RuntimeException ignored){}
        return false;
    }
}
