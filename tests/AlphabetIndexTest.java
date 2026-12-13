package com.custodian.field;
public final class AlphabetIndexTest {
    static int count=0;
    static void eq(int actual,int expected){count++;if(actual!=expected)throw new AssertionError(actual+" != "+expected);}
    public static void main(String[] args){
        eq(AlphabetIndex.section("Chrome"),2);eq(AlphabetIndex.section("éclair"),4);eq(AlphabetIndex.section("  Spotify"),18);eq(AlphabetIndex.section("1Password"),26);eq(AlphabetIndex.section("設定"),26);eq(AlphabetIndex.section(""),26);
        eq(AlphabetIndex.coarse(-100,8,20),0);eq(AlphabetIndex.coarse(8,8,20),0);eq(AlphabetIndex.coarse(28,8,20),1);eq(AlphabetIndex.coarse(1000,8,20),26);
        eq(AlphabetIndex.fine(12,0,48),12);eq(AlphabetIndex.fine(12,23,48),12);eq(AlphabetIndex.fine(12,25,48),13);eq(AlphabetIndex.fine(12,-25,48),11);eq(AlphabetIndex.fine(0,-100,48),0);eq(AlphabetIndex.fine(26,100,48),26);
        boolean[] available=new boolean[27];eq(AlphabetIndex.nearest(available,0),-1);available[2]=true;available[12]=true;available[18]=true;eq(AlphabetIndex.nearest(available,0),2);eq(AlphabetIndex.nearest(available,2),2);eq(AlphabetIndex.nearest(available,3),12);eq(AlphabetIndex.nearest(available,26),18);available[26]=true;eq(AlphabetIndex.nearest(available,26),26);
        for(int i=0;i<27;i++)eq(AlphabetIndex.coarse(8+(i+.5f)*17,8,17),i);
        System.out.println(count+" alphabet assertions passed");
    }
}
