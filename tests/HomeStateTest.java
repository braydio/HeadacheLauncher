package com.custodian.field;
import java.util.*;
public final class HomeStateTest {
 static int count; static void check(boolean ok){count++;if(!ok)throw new AssertionError("assertion "+count);}
 public static void main(String[] args){
  check(HomeState.validAccent(-1)==0);check(HomeState.validAccent(6)==0);check(HomeState.validAccent(5)==5);check(HomeState.NAMES.length==HomeState.COLORS.length);
  check(HomeState.parseRecents("a\na\n\nb").equals(Arrays.asList("a","b")));
  List<String> r=new ArrayList<>(Arrays.asList("a","b","c"));HomeState.record(r,"b");check(r.equals(Arrays.asList("b","a","c")));
  for(int i=0;i<20;i++)HomeState.record(r,"x"+i);check(r.size()==12);check(r.get(0).equals("x19"));
  List<String> p=Arrays.asList("p","missing","q"), recent=Arrays.asList("q","r","s","t"), installed=Arrays.asList("p","q","r","s","t");
  check(HomeState.homeSlots(p,recent,installed).equals(Arrays.asList("p","q","r","s")));
  check(HomeState.homeSlots(p,Collections.emptyList(),installed).equals(Arrays.asList("p","q")));
  check(HomeState.homeSlots(p,recent,Collections.emptyList()).isEmpty());
  check(HomeState.homeSlots(Arrays.asList("p","q","r","s"),recent,installed).equals(Arrays.asList("p","q","r","s")));
  List<String> all=Arrays.asList("a","b","c","d","e","f","g","h","i");
  List<String> pins=HomeState.shortcutGroup(Arrays.asList("a","b","a","c","d","missing"),Collections.emptyList(),all,4);
  check(pins.equals(Arrays.asList("a","b","c","d")));
  check(HomeState.shortcutGroup(Arrays.asList("a","e","e","f","g","h","i"),pins,all,4).equals(Arrays.asList("e","f","g","h")));
  check(HomeState.shortcutGroup(Arrays.asList("missing","a"),pins,all,4).isEmpty());
  check(HomeState.shortcutGroup(all,Collections.emptyList(),all,0).isEmpty());
  check(HomeState.shortcutGroup(all,Collections.emptyList(),all,1).equals(Arrays.asList("a")));
  check(HomeState.shortcutGroup(Collections.emptyList(),pins,all,4).isEmpty());
  check(HomeState.shortcutGroup(all,pins,Collections.emptyList(),4).isEmpty());
  System.out.println(count+" home state assertions passed");
 }
}
