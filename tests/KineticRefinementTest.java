package com.custodian.field;
public final class KineticRefinementTest {
    static int count;
    static void check(boolean ok){count++;if(!ok)throw new AssertionError("refinement assertion "+count);}
    public static void main(String[] args){
        for(int n=0;n<=6;n++)for(int travel=40;travel<=360;travel+=5){float step=KineticMath.timelineStep(travel,18,24,62,n);check(step>=24&&step<=62);check(KineticMath.timelineIndex(0,18,step,n)==-1);check(KineticMath.timelineIndex(17,18,step,n)==-1);for(int i=0;i<n;i++){float d=18+(i+.5f)*step;check(KineticMath.timelineIndex(d,18,step,n)==i);check(KineticMath.timelineIndex(-d,18,step,n)==i);}check(KineticMath.timelineIndex(9999,18,step,n)==n-1);}
        ResonanceSignal r=new ResonanceSignal();check(!r.fresh(0));r.wave(0,100);r.bass(0,100);check(r.fresh(100));check(r.level(100)==0);r.wave(.03f,150);check(r.level(150)>.2f);r.bass(.05f,150);check(r.level(150)>.7f);check(r.level(400)<r.level(150));check(!r.fresh(1100));check(r.level(1100)==0);r.reset();check(!r.fresh(200));r.wave(Float.NaN,200);check(r.level(200)==0);r.wave(.8f,250);check(r.level(250)>.8f);r.wave(0,300);check(r.level(300)==0);
        for(int i=0;i<=100;i++){check(ResonanceSignal.scaled(1,i)==i/100f);check(ResonanceSignal.scaled(0,i)==0);for(int t=0;t<1000;t+=37){float v=ResonanceSignal.procedural(t);check(v>=0&&v<=1);check(ResonanceSignal.scaled(v,i)>=0&&ResonanceSignal.scaled(v,i)<=v);}}
        System.out.println(count+" clock-selection and resonance assertions passed");
    }
}
