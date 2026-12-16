package com.custodian.field;
public final class ApertureExpansionTest {
    static int checks;
    static void check(boolean b){checks++;if(!b)throw new AssertionError("Aperture check "+checks);}
    public static void main(String[] args){
        check(ApertureIcons.count(5)==5);check(ApertureIcons.count(7)==7);check(ApertureIcons.count(9)==9);check(ApertureIcons.count(0)==7);
        check(ApertureIcons.IDS.length==ApertureIcons.NAMES.length);
        String[][] sample={{"Termux","com.termux","terminal"},{"Spotify","com.spotify.music","music"},{"Chrome","com.android.chrome","browser"},{"Gmail","com.google.android.gm","mail"},{"Messages","com.google.android.apps.messaging","chat"},{"Muse","example.muse","companion"},{"Maps","com.google.android.apps.maps","map"},{"Camera","com.google.android.GoogleCamera","camera"},{"Photos","com.google.android.apps.photos","gallery"},{"Tailscale","com.tailscale.ipn","network"},{"Unknown","example.custom","native"},{"YouTube","com.google.android.youtube","video"},{"Calendar","com.google.android.calendar","calendar"}};
        for(String[] row:sample)check(ApertureIcons.category(row[0],row[1]).equals(row[2]));
        for(int count:new int[]{7,9})for(int w=260;w<=600;w+=10)for(int h=300;h<=1000;h+=25){
            float[][] p=KineticMath.fan(w,h,w/2f,h-40,1,count);float width=KineticMath.slotWidth(w,1,count);float hit=Math.min(34,width*.53f);float icon=Math.min(48,Math.max(32,Math.round(width)-10));
            check(p.length==count);check(KineticMath.hit(p,w/2f,h-40,hit)==-1);
            for(int i=0;i<count;i++){
                check(p[i][0]-width/2>=0&&p[i][0]+width/2<=w);check(p[i][1]-icon/2>=0&&p[i][1]+icon/2+20<=h);check(KineticMath.hit(p,p[i][0],p[i][1],hit)==i);
                for(int j=0;j<i;j++)check(Math.abs(p[i][0]-p[j][0])>=width-1||Math.abs(p[i][1]-p[j][1])>=icon+19);
            }
        }
        System.out.println(checks+" expanded Aperture layout and icon assertions passed");
    }
}
