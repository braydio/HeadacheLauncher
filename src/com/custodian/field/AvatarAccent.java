package com.custodian.field;

/** Selective, alpha-preserving recoloring of cool blue/cyan details in a companion image. */
final class AvatarAccent {
    private final double hue, saturation;
    AvatarAccent(int accent) {
        int r=(accent>>>16)&255,g=(accent>>>8)&255,b=accent&255;
        int max=Math.max(r,Math.max(g,b)), min=Math.min(r,Math.min(g,b));
        hue=hue(r,g,b,max,max-min);
        saturation=max==0?0:(max-min)/(double)max;
    }
    private static double hue(int r,int g,int b,int max,int delta){
        if(delta==0)return 0;
        double h=max==r?(g-b)/(double)delta:max==g?2+(b-r)/(double)delta:4+(r-g)/(double)delta;
        h*=60;return h<0?h+360:h;
    }
    private static double smooth(double x){x=Math.max(0,Math.min(1,x));return x*x*(3-2*x);}
    private static int mix(int original,double target,double weight){return (int)Math.round(original+(target-original)*weight);}
    int tint(int pixel){
        if((pixel>>>24)==0)return pixel;
        int r=(pixel>>>16)&255,g=(pixel>>>8)&255,b=pixel&255;
        int max=Math.max(r,Math.max(g,b)),min=Math.min(r,Math.min(g,b)),d=max-min;
        if(max==0||d==0)return pixel;
        double s=d/(double)max,h=hue(r,g,b,max,d);
        // Feather both ends of the blue band and near-neutral colors. Warm fur and skin are excluded.
        double weight=smooth((h-165)/15)*smooth((275-h)/20)*smooth((s-.10)/.20);
        if(weight==0)return pixel;
        // Retain the original value (shadows/highlights); vivid details retain more chroma than fabric.
        double newS=s*Math.min(1.20,saturation/.60);
        if(saturation<.05)newS=0;
        newS=Math.min(1,newS);
        double c=max*newS,x=c*(1-Math.abs((hue/60)%2-1)),m=max-c;
        double nr=0,ng=0,nb=0;
        if(hue<60){nr=c;ng=x;}else if(hue<120){nr=x;ng=c;}else if(hue<180){ng=c;nb=x;}else if(hue<240){ng=x;nb=c;}else if(hue<300){nr=x;nb=c;}else{nr=c;nb=x;}
        return (pixel&0xff000000)|(mix(r,nr+m,weight)<<16)|(mix(g,ng+m,weight)<<8)|mix(b,nb+m,weight);
    }
    void apply(int[] pixels){for(int i=0;i<pixels.length;i++)pixels[i]=tint(pixels[i]);}
}
