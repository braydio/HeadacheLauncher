package com.custodian.field;

/** FFT output-mix analysis. Only reduced band magnitudes survive each callback. */
final class FrequencyResponse {
    static final int BANDS=24;
    static final float LOW=55f,HIGH=16000f;
    private final float[] raw=new float[BANDS], target=new float[BANDS], display=new float[BANDS];
    private final int[] start=new int[BANDS],end=new int[BANDS];
    private int mappedLength,mappedRate;
    private long received=-1, rendered=-1;
    private float peak=.08f,bass,mid,treble,light,baseline,impact;
    private boolean valid;
    static float clamp(float x){return Float.isFinite(x)?Math.max(0,Math.min(1,x)):0;}
    static double edge(int i){return LOW*Math.pow(HIGH/LOW,i/(double)BANDS);}
    static float ease(float from,float to,float ms,float attack,float release){return from+(to-from)*(float)-Math.expm1(-Math.max(0,ms)/(to>from?attack:release));}
    synchronized void capture(byte[] fft,int rate,long now){
        if(fft==null||fft.length<4||(fft.length&1)!=0||rate<=0||now<received)return;
        if(mappedLength!=fft.length||mappedRate!=rate){
            mappedLength=fft.length;mappedRate=rate;double binHz=rate/1000.0/fft.length;
            for(int i=0;i<BANDS;i++){
                int lo=Math.max(1,(int)Math.ceil(edge(i)/binHz)),hi=Math.min(fft.length/2-1,(int)Math.ceil(edge(i+1)/binHz)-1);
                // Narrow low bands share the nearest resolvable bin; do not invent sub-bin detail.
                if(hi<lo&&edge(i)<rate/2000.0){lo=Math.max(1,Math.min(fft.length/2-1,(int)Math.round(Math.sqrt(edge(i)*edge(i+1))/binHz)));hi=lo;}
                start[i]=lo;end[i]=hi;
            }
        }
        float max=0;
        for(int i=0;i<BANDS;i++){
            float m=0,sum=0;int n=0;
            for(int k=start[i];k<=end[i];k++){float re=fft[2*k]/128f,im=fft[2*k+1]/128f;float mag=re*re+im*im;m=Math.max(m,mag);sum+=mag;n++;}
            // Peak-weighted RMS retains narrow tones without making high bands inherently brighter.
            raw[i]=n==0?0:clamp((float)(.68*Math.sqrt(m)+.32*Math.sqrt(sum/n))/1.414214f);max=Math.max(max,raw[i]);
        }
        float dt=received<0?50:Math.min(1000,now-received);
        peak=Math.max(.08f,Math.max(max,peak*(float)Math.exp(-dt/4200f)));
        for(int i=0;i<BANDS;i++){
            float n=clamp((raw[i]-.009f)/Math.max(.071f,peak-.009f));
            target[i]=(float)Math.log1p(5*n)/(float)Math.log(6); // soft knee, not a binary flash
        }
        received=now;valid=true;
    }
    synchronized boolean hasSignal(long now){if(!fresh(now))return false;for(float v:target)if(v>.001f)return true;return false;}
    synchronized boolean fresh(long now){return valid&&now>=received&&now-received<=1000;}
    synchronized void loseInput(){valid=false;received=-1;peak=.08f;java.util.Arrays.fill(target,0);}
    synchronized void reset(){loseInput();java.util.Arrays.fill(display,0);rendered=-1;bass=mid=treble=light=baseline=impact=0;}
    /** Called once per render frame. Captures can stop without snapping any visual value. */
    synchronized void advance(long now,boolean active,boolean liveRequested,float responsiveness){
        if(rendered>=0&&now<=rendered)return;
        float dt=rendered<0?16:Math.min(1000,now-rendered);rendered=now;
        float smooth= Math.max(.35f,Math.min(2f,responsiveness));
        double age=received<0?Double.POSITIVE_INFINITY:Math.max(0,now-received);
        float weight=active&&valid?(float)Math.exp(-Math.max(0,age-150)/300):0;
        float b=0,m=0,t=0,mp=0,tp=0;int mn=0,tn=0;
        for(int i=0;i<BANDS;i++){
            float value=0;
            if(active){if(liveRequested)value=target[i]*weight;else value=idleBand(i,now);}
            display[i]=clamp(ease(display[i],value,dt,60*smooth,230*smooth));
            if(display[i]<.0005f)display[i]=0;
            double hz=Math.sqrt(edge(i)*edge(i+1));float v=display[i];
            if(hz<250){b=Math.max(b,v);}else if(hz<2500){m+=v*v;mp=Math.max(mp,v);mn++;}else{t+=v*v;tp=Math.max(tp,v);tn++;}
        }
        float bassTarget=b,midTarget=mn==0?0:.55f*mp+.45f*(float)Math.sqrt(m/mn),trebleTarget=tn==0?0:.55f*tp+.45f*(float)Math.sqrt(t/tn);
        bass=ease(bass,bassTarget,dt,65*smooth,210*smooth);
        mid=ease(mid,midTarget,dt,75*smooth,235*smooth);
        treble=ease(treble,trebleTarget,dt,50*smooth,155*smooth);
        light=ease(light,clamp(.58f*bass+.30f*mid+.12f*treble),dt,100*smooth,280*smooth);
        // Fast positive transients against a slower local baseline; sustained tones are not permanent flashes.
        float energy=clamp(.68f*bass+.22f*mid+.10f*treble);
        float hit=active?clamp((energy-baseline)*3.5f):0;
        baseline=ease(baseline,energy,dt,510,640);
        impact=clamp(ease(impact,hit,dt,36*smooth,155*smooth));
        if(impact<.0005f)impact=0;
        if(!active&&maxDisplay()<.001f&&light<.001f){bass=mid=treble=light=0;}
    }
    // No simulated beats in live mode; an explicit non-audio mode uses a slow breathing texture.
    static float idleBand(int i,long now){return .07f+.055f*(float)(1+Math.sin(now/1800.0-i*.19));}
    private float maxDisplay(){float m=0;for(float v:display)m=Math.max(m,v);return m;}
    synchronized boolean visible(){return light>.001f||maxDisplay()>.001f||bass>.001f||mid>.001f||treble>.001f||impact>.001f;}
    synchronized float band(int i){return display[Math.max(0,Math.min(BANDS-1,i))];}
    synchronized float bass(){return bass;}
    synchronized float mid(){return mid;}
    synchronized float treble(){return treble;}
    synchronized float light(){return light;}
    synchronized float impact(){return impact;}
}
