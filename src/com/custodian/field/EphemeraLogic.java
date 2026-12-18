package com.custodian.field;
import java.util.Locale;
final class EphemeraLogic {
    static final long DAY=86400000L;
    static int days(int value){return value==0||value==1||value==3||value==7||value==14||value==30?value:0;}
    static boolean expired(long now,long time,int days){return days>0&&time>0&&now>=time&&now-time>=days*DAY;}
    // Only recognized system capture directories, not DCIM/Camera, arbitrary files or albums.
    static String category(String path,boolean video){
        if(path==null)return "";String p=path.toLowerCase(Locale.ROOT).replaceAll("/+$","");
        if(!video&&(p.equals("pictures/screenshots")||p.equals("dcim/screenshots")))return "Screenshots";
        if(video&&(p.equals("movies/screen recordings")||p.equals("movies/screenrecords")||p.equals("dcim/screen recordings")||p.equals("movies/screenshots")||p.equals("pictures/screenshots")))return "Screen recordings";
        return "";
    }
    static boolean mediaUri(String s){return s!=null&&s.matches("content://media/[A-Za-z0-9_-]+/(images|video)/media/[0-9]+");}
    static boolean verified(int exit,int error,String stdout,String token){return exit==0&&error==0&&token!=null&&stdout!=null&&stdout.trim().equals("HEADACHE_OK "+token);}
    static boolean ownedName(String s){return s!=null&&s.matches("[a-f0-9-]{36}\\.(jpg|png|webp|gif|heic|mp4|webm|mov|bin)");}
    static String ext(String mime){if(mime==null)return "bin";switch(mime){case "image/jpeg":return "jpg";case "image/png":return "png";case "image/webp":return "webp";case "image/gif":return "gif";case "image/heic":case "image/heif":return "heic";case "video/mp4":return "mp4";case "video/webm":return "webm";case "video/quicktime":return "mov";default:return "bin";}}
}
