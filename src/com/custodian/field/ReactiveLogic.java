package com.custodian.field;

import java.util.Locale;

final class ReactiveLogic {
    static int percent(int n){return Math.max(0,Math.min(100,n));}
    static int drag(int initial,float delta,float travel){return percent(initial+Math.round(delta*100/Math.max(1,travel)));}
    static boolean target(String s){return s!=null && s.length()<=254 && s.matches("[A-Za-z0-9_][A-Za-z0-9_.-]*@[A-Za-z0-9][A-Za-z0-9.-]*");}
    static String command(String s){switch(s.trim().toLowerCase(Locale.ROOT)){case "cleanup":case "screenshots":case "ephemera":return "ephemera";case "scratch camera":return "scratch";case "update launcher":case "update headache":return "updateLauncher";case "voice access":case "voice":return "voice";case "screenshot":case "take a screenshot":case "capture":return "capture";case "homeward":case "navigate home":case "directions home":return "homeward";case "quiet":case "do not disturb":return "quiet";case "ssh":case "muse":case "dim":case "mute":case "next":case "pause":case "play":case "bluetooth":case "controls":return s.trim().toLowerCase(Locale.ROOT);default:return "";}}
}
