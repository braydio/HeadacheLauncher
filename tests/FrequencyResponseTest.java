package com.custodian.field;
public final class FrequencyResponseTest {
    static int count;
    static void check(boolean ok,String message){count++;if(!ok)throw new AssertionError(message+" (#"+count+")");}
    static byte[] tone(int size,int rate,int hz,int mag){byte[] data=new byte[size];int k=Math.round(hz*size/(rate/1000f));if(k>0&&k<size/2)data[2*k]=(byte)mag;return data;}
    static void feed(FrequencyResponse r,byte[] fft,int rate,long start,long end){for(long n=start;n<=end;n+=16){if((n-start)%48==0)r.capture(fft,rate,n);r.advance(n,true,true,1);}}
    static int maxBand(FrequencyResponse r){int k=0;for(int i=1;i<FrequencyResponse.BANDS;i++)if(r.band(i)>r.band(k))k=i;return k;}
    public static void main(String[] args){
        for(int rate:new int[]{44100000,48000000})for(int size:new int[]{512,1024,2048})for(int hz:new int[]{120,1000,8000}){
            FrequencyResponse r=new FrequencyResponse();feed(r,tone(size,rate,hz,80),rate,0,1200);int band=maxBand(r);double center=Math.sqrt(FrequencyResponse.edge(band)*FrequencyResponse.edge(band+1));check(Math.abs(Math.log(center/hz))<.8,"tone band "+center+" vs "+hz);check(r.band(band)>.8,"dominant band");if(hz<250)check(r.bass()>r.mid()*4&&r.bass()>r.treble()*4,"bass isolation");else if(hz<2500)check(r.mid()>r.bass()*4&&r.mid()>r.treble()*4,"mid isolation");else check(r.treble()>r.bass()*4&&r.treble()>r.mid()*4,"treble isolation");
            float prev=r.band(band),light=r.light();r.loseInput();r.advance(1216,true,true,1);check(r.band(band)<prev&&r.band(band)>prev*.9f,"loss fade begins gradually");check(Math.abs(r.light()-light)<.05,"light continuous");for(int n=1232;n<=9000;n+=16){float before=r.band(band);r.advance(n,true,true,1);check(r.band(band)<=before,"monotone fade");check(r.band(band)>=0,"nonnegative");}check(!r.visible(),"settled silence");
        }
        FrequencyResponse r=new FrequencyResponse();byte[] zero=new byte[1024];feed(r,zero,48000000,0,800);check(r.fresh(800),"silence is valid input");check(!r.visible(),"silent audio stays silent");r.reset();r.advance(10,true,true,1);check(!r.visible(),"waiting for capture stays dark");r.advance(26,true,false,1);check(r.visible(),"explicit non-audio mode breathes");r.reset();r.capture(null,0,0);check(!r.fresh(0),"invalid sample ignored");
        for(int rate:new int[]{8000000,16000000,44100000,48000000,96000000})for(int size:new int[]{128,256,512,1024,2048}){r.reset();byte[] noisy=new byte[size];new java.util.Random(size).nextBytes(noisy);feed(r,noisy,rate,0,1000);for(int i=0;i<FrequencyResponse.BANDS;i++)check(r.band(i)>=0&&r.band(i)<=1,"bounded band");check(r.light()>=0&&r.light()<=1,"bounded glow");}
        r.reset();feed(r,tone(1024,48000000,120,90),48000000,0,1200);float prior=r.light();for(int n=1216;n<=8500;n+=16)r.advance(n,true,true,1);check(!r.fresh(8500)&&!r.visible(),"stale FFT fades without procedural fallback");check(prior>.3f,"bass produces meaningful glow");
        r.reset();feed(r,tone(1024,48000000,1000,80),48000000,0,1200);float strong=r.mid();feed(r,tone(1024,48000000,1000,20),48000000,1216,1600);check(r.mid()<strong,"amplitude still modulates band level");
        FrequencyResponse slow=new FrequencyResponse(),fast=new FrequencyResponse();byte[] input=tone(1024,48000000,120,80);slow.capture(input,48000000,0);fast.capture(input,48000000,0);slow.advance(0,true,true,2);fast.advance(0,true,true,.65f);check(fast.band(maxBand(fast))>slow.band(maxBand(slow)),"smoothing affects attack");
        for(int i=0;i<1000;i++){float a=i/1000f;float up=FrequencyResponse.ease(a,1,16,90,390),down=FrequencyResponse.ease(a,0,16,90,390);check(up>=a&&up<=1&&down<=a&&down>=0,"envelope bounds");check(up-a<=.164f&&a-down<=.041f,"bounded frame step");}
        FrequencyResponse beat=new FrequencyResponse();byte[] bassTone=tone(1024,48000000,120,90);
        float transientPeak=0;for(int t=0;t<=2000;t+=16){if(t%48==0)beat.capture(bassTone,48000000,t);beat.advance(t,true,true,.85f);if(t<700)transientPeak=Math.max(transientPeak,beat.impact());}
        check(transientPeak>.25f,"audible onset creates motion");check(beat.impact()<transientPeak*.20f,"steady tone loses onset glow");
        for(int t=2016;t<=3000;t+=16){if(t%48==0)beat.capture(zero,48000000,t);beat.advance(t,true,true,.65f);}
        check(beat.impact()<.05f,"quiet returns to rest");
        float retrigger=0;for(int t=3008;t<=3500;t+=16){if(t%48==0)beat.capture(bassTone,48000000,t);beat.advance(t,true,true,.65f);retrigger=Math.max(retrigger,beat.impact());}check(retrigger>.10f,"new hit retriggers motion");
        System.out.println(count+" frequency isolation, gain and fade assertions passed");
    }
}
