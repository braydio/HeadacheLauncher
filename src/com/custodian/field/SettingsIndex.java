package com.custodian.field;
import java.util.*;
/** Public Android settings destinations, independent of app auto-launch. */
final class SettingsIndex {
    static final class Entry {
        final String title, action, aliases;
        Entry(String title,String action,String aliases){this.title=title;this.action=action;this.aliases=aliases;}
    }
    static Entry e(String title,String action,String aliases){return new Entry(title,"android.settings."+action,aliases);}
    static final Entry[] ALL={
        e("Display","DISPLAY_SETTINGS","brightness screen refresh rate resolution dark theme timeout adaptive color"),
        e("Sound & vibration","SOUND_SETTINGS","volume ringtone silent media haptics vibrate"),
        e("Bluetooth","BLUETOOTH_SETTINGS","headphones car stereo pair audio devices"),
        e("Internet & Wi-Fi","WIFI_SETTINGS","network wireless wifi hotspot internet"),
        e("Battery","BATTERY_SAVER_SETTINGS","power charge saver battery usage"),
        e("Apps","APPLICATION_SETTINGS","applications manage uninstall permissions defaults"),
        e("Notifications","NOTIFICATION_SETTINGS","notification alerts badges"),
        e("Storage","INTERNAL_STORAGE_SETTINGS","space disk files capacity"),
        e("Accessibility","ACCESSIBILITY_SETTINGS","font text size magnification talkback"),
        e("Security","SECURITY_SETTINGS","fingerprint lock screen pin password biometrics"),
        e("Privacy","PRIVACY_SETTINGS","permissions camera microphone privacy dashboard"),
        e("Location","LOCATION_SOURCE_SETTINGS","gps location access"),
        e("Mobile network","DATA_ROAMING_SETTINGS","sim esim cellular mobile data roaming verizon"),
        e("VPN","VPN_SETTINGS","tailscale vpn tunnel"),
        e("Date & time","DATE_SETTINGS","timezone clock time date"),
        e("Keyboard & input","INPUT_METHOD_SETTINGS","keyboard gboard language typing"),
        e("Developer options","APPLICATION_DEVELOPMENT_SETTINGS","adb usb debugging wireless debugging developer"),
        e("Default apps","MANAGE_DEFAULT_APPS_SETTINGS","default browser home launcher sms phone"),
        e("Home app","HOME_SETTINGS","launcher default home"),
        e("Do Not Disturb","ZEN_MODE_SETTINGS","dnd focus silence bedtime"),
        e("Network & internet","WIRELESS_SETTINGS","connections network airplane tethering"),
        e("Accounts","SYNC_SETTINGS","account sync google"),
        e("About phone","DEVICE_INFO_SETTINGS","android version model imei build number"),
        e("System updates","SYSTEM_UPDATE_SETTINGS","update software security patch"),
        e("NFC","NFC_SETTINGS","contactless payments tap pay"),
        e("All settings","SETTINGS","system settings preferences")
    };
    static int rank(Entry e,String q){String n=SearchRank.normalize(q);if(n.isEmpty())return 0;int s=SearchRank.score(n,e.title,"");String all=SearchRank.normalize(e.title+" "+e.aliases);if(all.contains(n))s=Math.max(s,all.startsWith(n)?100:94);for(String word:n.split(" "))if(!all.contains(word))return s;return Math.max(s,80);}
    static List<Entry> search(String q){ArrayList<Entry> out=new ArrayList<>();for(Entry e:ALL)if(rank(e,q)>=0)out.add(e);if(!SearchRank.normalize(q).isEmpty())out.sort(Comparator.comparingInt((Entry e)->rank(e,q)).reversed());return out;}
}
