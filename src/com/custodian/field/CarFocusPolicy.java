package com.custodian.field;
/** One focus request per observed selected-stereo connection, deferred until home is ready. */
final class CarFocusPolicy {
    private String connected="";
    private boolean pending;
    void observe(String selected,boolean present,boolean enabled){
        String next=enabled&&present&&selected!=null?selected:"";
        if(!next.equals(connected)){connected=next;pending=!next.isEmpty();}
    }
    boolean consume(boolean homeReady,boolean spotifyVisible){
        if(!homeReady||!pending)return false;
        pending=false;return spotifyVisible;
    }
}
