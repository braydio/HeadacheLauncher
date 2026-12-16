package com.custodian.field;
public final class SettingsFilterTest {
    static int n;
    static void check(boolean v){n++;if(!v)throw new AssertionError("assertion "+n);}
    public static void main(String[] args){
        check(SettingsFilter.matches("", "Brightness permission"));
        check(SettingsFilter.matches("BRIGHT", "Brightness permission"));
        check(SettingsFilter.matches("delay auto", "Auto-launch delay 250 ms"));
        check(!SettingsFilter.matches("delay widgets", "Auto-launch delay 250 ms"));
        check(SettingsFilter.matches("  launch   delay  ", "Auto-launch delay"));
        check(SettingsFilter.matches("café", "Cafe theme"));
        check(!SettingsFilter.matches("spotify", "SSH destination"));
        check(SettingsFilter.matches("", ""));
        check(!SettingsFilter.matches("x", ""));
        check(SettingsFilter.matches("reactive effects", "Reactive effects Playback charging"));
        check(SettingsFilter.matches("250", "Auto-launch delay 250 ms"));
        check(SettingsFilter.matches("color mono", "Accent color theme monochrome"));
        System.out.println(n+" launcher settings filter assertions passed");
    }
}
