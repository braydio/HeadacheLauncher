package com.custodian.field;
/** Persistent home information sizing, with the previous layout as the default. */
final class HomeInfoSize {
    static final String[] NAMES={"Compact", "Medium", "Large"};
    static final int DEFAULT=2;
    static final int[] CLOCK={52,64,76}, DATE={12,14,15}, BATTERY={11,12,13}, TRACK={96,116,132}, GAP={4,6,8}, ICON={17,20,22};
    static int valid(int i){return i>=0&&i<NAMES.length?i:DEFAULT;}
    static int fillWidth(int track,int percent){return Math.round(Math.max(0,track)*Math.max(0,Math.min(100,percent))/100f);}
}
