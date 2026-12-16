package com.custodian.field;

import java.util.ArrayList;
import java.util.List;

/** Stable page IDs and selection rules; independent of Android. */
final class WidgetPages {
    static final int GLANCE=0, DEVICE=1, CONNECTION=2, NOTE=3, NATIVE=4, MEDIA=5, CONTROLS=6, COMPANION=7, SSH=8;
    static final int DEFAULT_MASK=15|32|64|128|256;
    static final String[] NAMES={"Glance", "Device", "Connection", "Note", "Android widget", "Spotify", "Controls", "Companion", "SSH"};
    static int cleanMask(int mask){mask &= (1<<NAMES.length)-1; return mask==0?1:mask;}
    static List<Integer> enabled(int mask){List<Integer> out=new ArrayList<>();mask=cleanMask(mask);for(int i=0;i<NAMES.length;i++)if((mask&(1<<i))!=0)out.add(i);return out;}
    static int select(int mask,int preferred){List<Integer> ids=enabled(mask);return ids.contains(preferred)?preferred:ids.get(0);}
    static int move(int mask,int current,int direction){List<Integer> ids=enabled(mask);int index=ids.indexOf(select(mask,current));return ids.get(Math.floorMod(index+direction,ids.size()));}
}
