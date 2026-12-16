package com.custodian.field;
public final class KineticMathTest {
    static int checks;
    static void check(boolean b){checks++;if(!b)throw new AssertionError("kinetic check "+checks);}
    public static void main(String[] args){
        for(int w=260;w<=600;w+=10)for(int h=300;h<=1000;h+=25){float[][] p=KineticMath.fan(w,h,w/2f,h-40,1);for(int i=0;i<5;i++){check(p[i][0]>=34&&p[i][0]<=w-34);check(p[i][1]>=34&&p[i][1]<=h-34);check(KineticMath.hit(p,p[i][0],p[i][1],30)==i);if(i>0)check(p[i][0]>p[i-1][0]);}check(KineticMath.hit(p,w/2f,h-40,25)==-1);}
        for(int i=-500;i<=500;i++){int n=KineticMath.scrub(i,62,6);check(n>=0&&n<6);check(n==KineticMath.scrub(-i,62,6));}
        check(KineticMath.zoom(.7f)==-1);check(KineticMath.zoom(1)==0);check(KineticMath.zoom(1.3f)==1);
        for(int i=-1;i<=100;i++){check(KineticMath.animate(true,true,false,i)==(i<0||i>15));check(!KineticMath.animate(false,true,false,i));check(!KineticMath.animate(true,false,false,i));check(!KineticMath.animate(true,true,true,i));}
        check(KineticMath.audioEnergy(new byte[]{(byte)128,(byte)128})==0);check(KineticMath.audioEnergy(new byte[]{0,(byte)255})==1);check(KineticMath.audioEnergy(null)==0);
        check(KineticMath.bassEnergy(new byte[128],44100000)==0);byte[] fft=new byte[1024];fft[2]=127;fft[3]=127;check(KineticMath.bassEnergy(fft,44100000)>0);check(KineticMath.bassEnergy(null,0)==0);
        System.out.println(checks+" kinetic geometry, gesture, energy and lifecycle assertions passed");
    }
}
