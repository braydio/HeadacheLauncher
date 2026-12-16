package com.custodian.field;
import java.net.URI;
/** URL validation without Android dependencies. Only explicit web links. */
final class ShortcutLinks {
    static boolean valid(String raw){if(raw==null||raw.length()>8192)return false;try{URI u=new URI(raw.trim());return ("https".equalsIgnoreCase(u.getScheme())||"http".equalsIgnoreCase(u.getScheme()))&&u.getHost()!=null&&u.getUserInfo()==null;}catch(Exception ex){return false;}}
    static String extract(CharSequence raw){if(raw==null)return "";String s=raw.toString().trim();if(valid(s))return s;java.util.regex.Matcher m=java.util.regex.Pattern.compile("https?://[^\\s<>\"\u0000-\u001f]+").matcher(s);while(m.find()){String url=m.group();if(valid(url))return url;}return "";}
    static String title(String value){String t=value==null?"":value.trim();return t.length()>80?t.substring(0,80):t;}
}
