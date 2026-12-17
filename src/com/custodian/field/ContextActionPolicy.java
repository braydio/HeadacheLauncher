package com.custodian.field;

/** A single optional suggestion. Suppression lasts until an observed disconnect. */
final class ContextActionPolicy {
    private String connection="";
    private boolean dismissed;
    boolean update(String destination,String selected,boolean present,boolean enabled){
        String next=present&&selected!=null?selected:"";
        if(!next.equals(connection)){connection=next;dismissed=false;}
        return enabled&&!dismissed&&!connection.isEmpty()&&validDestination(destination);
    }
    void dismiss(){dismissed=true;}
    static boolean validDestination(String value){
        return value!=null&&!value.trim().isEmpty()&&value.trim().length()<=240&&!value.matches("(?s).*[\\p{Cntrl}].*");
    }
}
