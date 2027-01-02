package com.custodian.field;
import java.util.*;
final class IdentityPolicy {
 static final int SCHEMA=1;
 static boolean allowed(String k){
  return Arrays.asList("accent","homeInfoSize","reactiveMotion","showSystemStatusBar","communicationPreviews","searchMode","auto","adaptiveDelay","matchLimit","searchHistory","searchAliases","keyboardHome","showRecents","recent","favorites","hiddenApps","widgetMask","widgetTall","reactiveMigrated","apertureCount","companionAccent","accentProfile").contains(k)||k.matches("aperture(?:Slot|Icon)[0-8]")||k.matches("kinetic[A-Za-z]+")||k.matches("resonance[A-Za-z]+")||k.startsWith("instinct.");
 }
 static int accent(int manual,String profile,int hour){return "day-night".equals(profile)?(hour>=7&&hour<19?1:0):manual;}
 static int compare(String a,String b){String[] x=a.replaceFirst("^v","").split("\\."),y=b.replaceFirst("^v","").split("\\.");if(x.length!=3||y.length!=3)throw new IllegalArgumentException("Version");for(int i=0;i<3;i++){int c=Integer.compare(Integer.parseInt(x[i]),Integer.parseInt(y[i]));if(c!=0)return c;}return 0;}
}
