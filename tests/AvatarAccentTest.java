package com.custodian.field;
public final class AvatarAccentTest {
    static int n;
    static void check(boolean pass,String msg){n++;if(!pass)throw new AssertionError(msg);}
    static int max(int p){return Math.max((p>>>16)&255,Math.max((p>>>8)&255,p&255));}
    public static void main(String[] args){
        int[] untouched={0xffe6b47e,0xfff7d5a1,0xffd88b78,0xff151515,0xffffffff,0x004080ff,0xff8c8986};
        for(int accent:HomeState.COLORS){AvatarAccent a=new AvatarAccent(accent);
            for(int p:untouched)check(a.tint(p)==p,"warm/neutral/transparent invariant");
            for(int alpha=0;alpha<=255;alpha++)for(int value=20;value<=255;value+=5){int p=(alpha<<24)|((value/5)<<16)|((value/2)<<8)|value;int q=a.tint(p);check((q>>>24)==alpha,"alpha unchanged");check(max(q)<=max(p),"value bounded");}
        }
        int p=0xff2040a0;int amber=new AvatarAccent(HomeState.COLORS[0]).tint(p);check(((amber>>>16)&255)>((amber>>>8)&255)&&((amber>>>8)&255)>(amber&255),"amber hue");
        int mono=new AvatarAccent(HomeState.COLORS[5]).tint(p);check(((mono>>>16)&255)==((mono>>>8)&255)&&((mono>>>8)&255)==(mono&255),"monochrome");
        int[] pixels={p,untouched[0]};new AvatarAccent(HomeState.COLORS[0]).apply(pixels);check(pixels[0]==amber&&pixels[1]==untouched[0],"array mapping");
        System.out.println(n+" companion accent assertions passed");
    }
}
