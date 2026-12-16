package com.custodian.field;
import java.util.*;
/** Local preferences and deterministic home-slot selection. */
final class HomeState {
    static final String[] NAMES={"Amber","Ice","Sage","Rose","Violet","Monochrome"};
    static final int[] COLORS={0xffc5a36b,0xff83b6d8,0xff92ba9b,0xffd99b9d,0xffb8a3dc,0xffc9cac7};
    static int validAccent(int n){return n>=0&&n<COLORS.length?n:0;}
    static void record(List<String> recent,String key){if(key==null||key.isEmpty())return;recent.removeIf(key::equals);recent.add(0,key);while(recent.size()>12)recent.remove(recent.size()-1);}
    static List<String> parseRecents(String raw){List<String> out=new ArrayList<>();for(String key:raw.split("\n")){if(!key.isEmpty()&&!out.contains(key)&&out.size()<12)out.add(key);}return out;}
    static List<String> homeSlots(Collection<String> pinned,Collection<String> recent,Collection<String> installed){LinkedHashSet<String> slots=new LinkedHashSet<>();for(Collection<String> source:Arrays.asList(pinned,recent)){for(String key:source){if(installed.contains(key))slots.add(key);if(slots.size()==4)return new ArrayList<>(slots);}}return new ArrayList<>(slots);}
    /** Stable, bounded group of installed entries, excluding entries already in another group. */
    static List<String> shortcutGroup(Collection<String> source,Collection<String> exclude,Collection<String> installed,int limit){
        LinkedHashSet<String> out=new LinkedHashSet<>();if(limit<=0)return new ArrayList<>(out);
        for(String key:source){if(installed.contains(key)&&!exclude.contains(key))out.add(key);if(out.size()>=limit)break;}
        return new ArrayList<>(out);
    }
}
