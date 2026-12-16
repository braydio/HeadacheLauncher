package com.custodian.field;
/** Local, normalized, order-independent search for launcher preferences. */
final class SettingsFilter {
    static boolean matches(String query,String value){
        String q=SearchRank.normalize(query),text=SearchRank.normalize(value);
        if(q.isEmpty())return true;
        for(String word:q.split(" "))if(!text.contains(word))return false;
        return true;
    }
}
