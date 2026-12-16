package com.custodian.field;
public final class HomeInfoSizeTest {
    static int count;
    static void check(boolean ok){count++;if(!ok)throw new AssertionError("Home size assertion "+count);}
    public static void main(String[] args){
        check(HomeInfoSize.valid(-1)==HomeInfoSize.DEFAULT);check(HomeInfoSize.valid(3)==HomeInfoSize.DEFAULT);
        for(int i=0;i<3;i++){
            check(HomeInfoSize.valid(i)==i);
            if(i>0){check(HomeInfoSize.CLOCK[i]>HomeInfoSize.CLOCK[i-1]);check(HomeInfoSize.DATE[i]>HomeInfoSize.DATE[i-1]);check(HomeInfoSize.BATTERY[i]>HomeInfoSize.BATTERY[i-1]);check(HomeInfoSize.TRACK[i]>HomeInfoSize.TRACK[i-1]);}
            for(int density=1;density<=4;density++){
                int track=HomeInfoSize.TRACK[i]*density,prev=0;
                for(int percent=-1;percent<=101;percent++){
                    int fill=HomeInfoSize.fillWidth(track,percent);check(fill>=0&&fill<=track);check(fill>=prev);prev=fill;
                    if(percent==0||percent==-1)check(fill==0);if(percent==100||percent==101)check(fill==track);
                }
            }
        }
        System.out.println(count+" home-size assertions passed");
    }
}
