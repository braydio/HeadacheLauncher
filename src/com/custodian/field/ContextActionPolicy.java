package com.custodian.field;

/** Homeward remains available throughout a selected car connection. */
final class ContextActionPolicy {
    boolean update(String destination,String selected,boolean present,boolean enabled){
        return enabled&&present&&selected!=null&&!selected.isEmpty()&&validDestination(destination);
    }
    static boolean canResumeNavigation(String publisher,String category,boolean ongoing,boolean hasAction){
        return "com.google.android.apps.maps".equals(publisher)&&"navigation".equals(category)&&ongoing&&hasAction;
    }
    static boolean validDestination(String value){
        return value!=null&&!value.trim().isEmpty()&&value.trim().length()<=240&&!value.matches("(?s).*[\\p{Cntrl}].*");
    }
}
