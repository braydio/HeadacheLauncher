package com.custodian.field;

/** Pure geometry shared by the alphabet rail and its floating preview. */
final class PresentationMath {
    static float bubbleOffset(float height,float half,float center){
        if(height<=2*half)return 0;
        return Math.max(half,Math.min(height-half,center))-height/2f;
    }
    static float letterCenter(int i,float selected,float strength,float step){
        float d=i-selected;
        float spread=d*.45f*(float)Math.exp(-d*d/7.0)*Math.max(0,Math.min(1,strength));
        return Math.max(.5f,Math.min(26.5f,i+.5f+spread))*step;
    }
    static float letterSize(float base,float step,float distance,float strength){
        float emphasis=(float)Math.exp(-distance*distance/5.0)*Math.max(0,Math.min(1,strength));
        return Math.min(step*.98f,base*(1+.42f*emphasis));
    }
    static float magnification(float distance,float strength){
        return (float)Math.exp(-distance*distance/2.0)*Math.max(0,Math.min(1,strength));
    }
}
