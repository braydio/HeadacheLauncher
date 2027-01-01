package com.custodian.field;

import android.app.Notification;
import android.app.Notification;
import android.app.PendingIntent;
import android.os.UserHandle;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;

/** Media permission bridge and live message-notification metadata. No message text or history is retained. */
public final class MediaAccess extends NotificationListenerService {
    private static volatile MediaAccess connected;
    @Override public void onListenerConnected(){super.onListenerConnected();connected=this;}
    @Override public void onListenerDisconnected(){if(connected==this)connected=null;super.onListenerDisconnected();}
    @Override public void onDestroy(){if(connected==this)connected=null;super.onDestroy();}
    private static volatile long lastMessageElapsed=-1;
    static long lastMessageElapsed(){return lastMessageElapsed;}
    static boolean messageNotification(StatusBarNotification item){
        if(item==null||item.isOngoing())return false;
        Notification n=item.getNotification();
        return n!=null&&Notification.CATEGORY_MESSAGE.equals(n.category)
            &&(n.flags&Notification.FLAG_GROUP_SUMMARY)==0;
    }
    @Override public void onNotificationPosted(StatusBarNotification item){
        if(messageNotification(item))lastMessageElapsed=android.os.SystemClock.elapsedRealtime();
    }
    static int activeMessageCount(){
        MediaAccess service=connected;if(service==null)return -1;
        try{
            StatusBarNotification[] active=service.getActiveNotifications();
            if(active==null)return -1;
            int count=0;
            for(StatusBarNotification item:active)if(messageNotification(item))count++;
            return count;
        }catch(RuntimeException ignored){return -1;}
    }
    // Snapshot only: never persist message content or notification history.
    static java.util.List<StatusBarNotification> recentConversations(){
        MediaAccess service=connected;if(service==null)return null;
        try{
            StatusBarNotification[] active=service.getActiveNotifications();
            if(active==null)return null;
            java.util.ArrayList<StatusBarNotification> sorted=new java.util.ArrayList<>();
            for(StatusBarNotification item:active)if(messageNotification(item))sorted.add(item);
            sorted.sort((a,b)->Long.compare(b.getPostTime(),a.getPostTime()));
            java.util.LinkedHashMap<String,StatusBarNotification> grouped=new java.util.LinkedHashMap<>();
            for(StatusBarNotification item:sorted){
                Notification n=item.getNotification();
                String id=n.getShortcutId();
                if(id==null||id.isEmpty()){
                    CharSequence title=n.extras.getCharSequence(Notification.EXTRA_CONVERSATION_TITLE);
                    if(title==null)title=n.extras.getCharSequence(Notification.EXTRA_TITLE);
                    id=title==null?item.getKey():title.toString();
                }
                grouped.putIfAbsent(item.getUser().hashCode()+":"+item.getPackageName()+":"+id,item);
            }
            return new java.util.ArrayList<>(grouped.values());
        }catch(RuntimeException ignored){return null;}
    }
    static boolean dismissMessage(StatusBarNotification item){
        MediaAccess service=connected;if(service==null||!messageNotification(item))return false;
        try{service.cancelNotification(item.getKey());return true;}catch(RuntimeException ignored){return false;}
    }
    static boolean sendMessageAction(StatusBarNotification item,PendingIntent action){
        if(!messageNotification(item)||action==null||!item.getPackageName().equals(action.getCreatorPackage()))return false;
        try{action.send();return true;}catch(PendingIntent.CanceledException|RuntimeException ignored){return false;}
    }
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
