package com.custodian.field;

/** Pure geometry/state helpers used by the native kinetic surface. */
final class KineticMath {
    static final int SLOT_COUNT=5;
    static float clamp(float n,float lo,float hi){return Math.max(lo,Math.min(hi,n));}
    // Fan fits inside the viewport even on narrow screens; origin is the command button.
    static float[][] fan(float width,float height,float originX,float originY,float unit){
        float margin=Math.min(35*unit,width/2);float cx=clamp(originX,margin,width-margin);
        float rx=Math.max(0,Math.min(145*unit,Math.min(cx-margin,width-cx-margin)));
        float ry=Math.max(0,Math.min(174*unit,originY-52*unit));
        float[][] out=new float[SLOT_COUNT][2];
        for(int i=0;i<SLOT_COUNT;i++){
            double angle=Math.toRadians(158-i*34);
            out[i][0]=cx+(float)Math.cos(angle)*rx;
            out[i][1]=clamp(originY-(float)Math.sin(angle)*ry,Math.min(35*unit,height/2),Math.max(height-35*unit,height/2));
        }
        return out;
    }
    // Expanded fan: five upper positions, two or four lower positions.
    // The outer row retains the wide arc and the inner row leaves the command origin clear.
    static float[][] fan(float width,float height,float originX,float originY,float unit,int count){
        count=ApertureIcons.count(count);
        if(count==5)return fan(width,height,originX,originY,unit);
        float[][] out=new float[count][2];
        float margin=Math.min(36*unit,width/2), span=Math.max(0,width-2*margin);
        float center=clamp(originX,margin,width-margin);
        float bottom=clamp(originY,0,height),top=Math.min(35*unit,height/2);
        float space=Math.max(0,bottom-top);
        float outer=Math.min(218*unit,space*.86f),inner=Math.min(112*unit,space*.43f);
        for(int i=0;i<5;i++){
            float t=(i-2)/2f;
            out[i][0]=margin+i*span/4;
            out[i][1]=clamp(bottom-outer+Math.abs(t)*Math.min(38*unit,outer*.16f),top,Math.max(top,height-45*unit));
        }
        int n=count-5;
        for(int i=0;i<n;i++){
            float t=(i+.5f)/n;
            out[5+i][0]=margin+t*span;
            out[5+i][1]=clamp(bottom-inner+Math.abs(t-.5f)*Math.min(24*unit,inner*.20f),top,Math.max(top,height-45*unit));
        }
        return out;
    }
    static float slotWidth(float width,float unit,int count){return count==5?Math.min(64*unit,width/5):Math.min(64*unit,Math.max(32*unit,(width-72*unit)/4-3*unit));}
    static int hit(float[][] points,float x,float y,float radius){int best=-1;float dist=radius*radius;for(int i=0;i<points.length;i++){float dx=x-points[i][0],dy=y-points[i][1],d=dx*dx+dy*dy;if(d<=dist){best=i;dist=d;}}return best;}
    static int scrub(float delta,float step,int count){return count<=0?0:Math.max(0,Math.min(count-1,(int)(Math.abs(delta)/Math.max(1,step))));}
    static float timelineStep(float travel,float deadZone,float min,float max,int count){return Math.max(min,Math.min(max,(travel-deadZone)/Math.max(1,count)));}
    static int timelineIndex(float delta,float deadZone,float step,int count){float d=Math.abs(delta);if(count<=0||d<deadZone||!Float.isFinite(d))return -1;return Math.min(count-1,(int)((d-deadZone)/Math.max(1,step)));}
    static int zoom(float scale){return scale>1.18f?1:scale<.83f?-1:0;}
    static boolean animate(boolean enabled,boolean foreground,boolean saving,int battery){return enabled&&foreground&&!saving&&(battery<0||battery>15);}
    static float audioEnergy(byte[] wave){if(wave==null||wave.length==0)return 0;double sum=0;for(byte b:wave){double n=((b&255)-128)/128.0;sum+=n*n;}return clamp((float)Math.sqrt(sum/wave.length)*3,0,1);}
    // Android Visualizer FFT is packed signed real/imaginary pairs; rate is millihertz.
    static float bassEnergy(byte[] fft,int rate){if(fft==null||fft.length<4||rate<=0)return 0;float hz=rate/1000f/fft.length;int n=Math.min(fft.length/2-1,Math.max(1,(int)(200/hz)));double sum=0;for(int k=1;k<=n;k++){double re=fft[2*k]/128.0,im=fft[2*k+1]/128.0;sum+=re*re+im*im;}return clamp((float)Math.sqrt(sum/n)*2,0,1);}
    private KineticMath(){}
}
