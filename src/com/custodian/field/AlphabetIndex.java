package com.custodian.field;

import java.text.Normalizer;
import java.util.Locale;

/** Shared, platform-independent alphabet and scrub math. */
final class AlphabetIndex {
    static final String LETTERS="ABCDEFGHIJKLMNOPQRSTUVWXYZ#";
    static int section(String name) {
        String s=Normalizer.normalize(name.trim(),Normalizer.Form.NFD).replaceAll("\\p{M}+", "").toUpperCase(Locale.ROOT);
        if(s.isEmpty())return 26;
        char c=s.charAt(0);return c>='A'&&c<='Z'?c-'A':26;
    }
    static int clamp(int i){return Math.max(0,Math.min(26,i));}
    static int coarse(float y,float top,float step){return clamp((int)Math.floor((y-top)/Math.max(1f,step)));}
    static int fine(int anchor,float delta,float step){return clamp(anchor+Math.round(delta/Math.max(1f,step)));}
    static int nearest(boolean[] available,int requested){
        for(int i=clamp(requested);i<27;i++)if(available[i])return i;
        for(int i=clamp(requested)-1;i>=0;i--)if(available[i])return i;
        return -1;
    }
}
