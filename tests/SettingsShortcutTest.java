package com.custodian.field;
public final class SettingsShortcutTest {
    static int count;
    static void check(boolean value){count++;if(!value)throw new AssertionError("check "+count);}
    static void first(String query,String action){check(!SettingsIndex.search(query).isEmpty());check(SettingsIndex.search(query).get(0).action.equals("android.settings."+action));}
    public static void main(String[] args){
        first("brightness","DISPLAY_SETTINGS");first("volume","SOUND_SETTINGS");first("bluetooth","BLUETOOTH_SETTINGS");first("headphones","BLUETOOTH_SETTINGS");first("tailscale","VPN_SETTINGS");first("wireless debugging","APPLICATION_DEVELOPMENT_SETTINGS");first("eSIM","DATA_ROAMING_SETTINGS");first("fingerprint","SECURITY_SETTINGS");first("font size","ACCESSIBILITY_SETTINGS");
        check(SettingsIndex.search("").size()==SettingsIndex.ALL.length);check(SettingsIndex.search("zzzzzzzzz").isEmpty());
        check(ShortcutLinks.valid("https://chatgpt.com/g/g-p-example/project"));check(ShortcutLinks.valid("http://example.org"));check(!ShortcutLinks.valid("javascript:alert(1)"));check(!ShortcutLinks.valid("intent://x"));check(!ShortcutLinks.valid("file:///tmp/x"));check(!ShortcutLinks.valid("https://user:pass@example.com"));check(!ShortcutLinks.valid("https://"));check(!ShortcutLinks.valid(null));check(ShortcutLinks.extract("A project\nhttps://chatgpt.com/g/g-p-example/project").equals("https://chatgpt.com/g/g-p-example/project"));check(ShortcutLinks.extract("no link").isEmpty());check(ShortcutLinks.title("  CUSTODIAN ").equals("CUSTODIAN"));
        System.out.println(count+" settings and shortcut assertions passed");
    }
}
