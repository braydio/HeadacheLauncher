package com.custodian.field;

import java.util.Locale;

/** On-device classification. Unknown apps keep their own recognizable icon. */
final class ApertureIcons {
    static final String[] IDS={"auto","native","browser","chat","mail","camera","gallery","music","video","terminal","folder","map","calendar","alarm","phone","game","book","wallet","fitness","settings","network","companion","link","sliders","shortcuts","mic","capture","navigation","quiet","bluetooth","destination"};
    static final String[] NAMES={"Automatic · themed","Original app icon","Browser","Messaging","Mail","Camera","Photos","Music","Video","Terminal","Files","Maps","Calendar","Alarm","Phone","Gaming","Reading","Wallet","Fitness","Settings","Network","Companion","Link","Controls","Grid","Microphone","Capture","Navigation","Quiet","Bluetooth","Destination"};
    static int count(int n){return n==5||n==7||n==9?n:7;}
    static boolean has(String s,String... words){for(String w:words)if(s.contains(w))return true;return false;}
    static String category(String label,String pkg){
        String p=(pkg==null?"":pkg).toLowerCase(Locale.ROOT), s=(label==null?"":label).toLowerCase(Locale.ROOT), v=p+" "+s;
        if(has(v,"termux","terminal","connectbot","juicessh","termius"))return "terminal";
        if(has(v,"chatgpt","openai","claude","gemini","muse","perplexity"))return "companion";
        if(has(v,"spotify","music","podcast","soundcloud","tidal","audible"))return "music";
        if(has(v,"youtube","netflix","plex","hulu","video","primevideo","twitch"))return "video";
        if(has(v,"gmail","com.google.android.gm","outlook","protonmail","email","mail"))return "mail";
        if(has(v,"messag","whatsapp","telegram","signal","discord","slack","messenger"))return "chat";
        if(has(v,"chrome","firefox","brave","browser","vivaldi","duckduckgo","opera"))return "browser";
        if(has(v,"camera"))return "camera";
        if(has(v,"photos","gallery","lightroom"))return "gallery";
        if(has(v,"maps","waze","navigation"))return "map";
        if(has(v,"calendar","agenda"))return "calendar";
        if(has(v,"clock","alarm","timer"))return "alarm";
        if(has(v,"dialer","phone","contacts"))return "phone";
        if(has(v,"files","filemanager","explorer","dropbox","drive"))return "folder";
        if(has(v,"tailscale","wireguard","vpn","network"))return "network";
        if(has(v,"wallet","bank","finance","robinhood","payment"))return "wallet";
        if(has(v,"fitness","strava","workout","health"))return "fitness";
        if(has(v,"game","steam","moonlight","retroarch","emulator"))return "game";
        if(has(v,"kindle","reader","books"))return "book";
        if(has(v,"settings"))return "settings";
        return "native";
    }
    private ApertureIcons(){}
}
