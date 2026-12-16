package com.custodian.field;
public final class PresentationMathTest {
    static int count;
    static void check(boolean ok){count++;if(!ok)throw new AssertionError("Presentation assertion "+count);}
    public static void main(String[] args){
        for(int h:new int[]{0,80,108,109,240,480,900})for(int y=-100;y<=h+100;y+=10){
            float offset=PresentationMath.bubbleOffset(h,54,y),center=h/2f+offset;
            if(h<=108)check(offset==0);else check(center>=54&&center<=h-54);
        }
        check(PresentationMath.bubbleOffset(600,54,300)==0);
        check(PresentationMath.bubbleOffset(600,54,-1)==-246);
        check(PresentationMath.bubbleOffset(600,54,800)==246);
        check(PresentationMath.magnification(0,1)==1);
        check(PresentationMath.magnification(1,1)<1);
        check(PresentationMath.magnification(2,1)<PresentationMath.magnification(1,1));
        check(PresentationMath.magnification(-1,1)==PresentationMath.magnification(1,1));
        check(PresentationMath.magnification(0,0)==0);
        check(PresentationMath.magnification(0,2)==1);
        check(PresentationMath.magnification(0,-1)==0);
        for(float step:new float[]{1,5,10,20,40})for(float center=0;center<=26;center+=.25f)for(float strength:new float[]{0,.5f,1}){
            float prev=-step;
            for(int i=0;i<27;i++){
                float y=PresentationMath.letterCenter(i,center,strength,step);
                check(y>=.5f*step&&y<=26.5f*step);check(y>prev);prev=y;
                float size=PresentationMath.letterSize(step*.72f,step,i-center,strength);check(size>0&&size<=step);
            }
        }
        check(PresentationMath.letterCenter(11,12,1,20)<11.5f*20);
        check(PresentationMath.letterCenter(13,12,1,20)>13.5f*20);
        check(PresentationMath.letterSize(10,14,1,1)>PresentationMath.letterSize(10,14,1,0));
        System.out.println(count+" presentation geometry assertions passed");
    }
}
