package com.custodian.field;

/** Small synchronized envelope follower; captures only scalar energy, never audio buffers. */
final class ResonanceSignal {
    private float wave, bass, wavePeak=.055f,bassPeak=.055f;
    private long waveAt=-1,bassAt=-1;
    synchronized void reset(){wave=bass=0;wavePeak=bassPeak=.055f;waveAt=bassAt=-1;}
    synchronized void wave(float raw,long now){float v=clean(raw);wavePeak=peak(wavePeak,v,now,waveAt);wave=adapt(v,wavePeak);waveAt=now;}
    synchronized void bass(float raw,long now){float v=clean(raw);bassPeak=peak(bassPeak,v,now,bassAt);bass=adapt(v,bassPeak);bassAt=now;}
    synchronized boolean fresh(long now){return freshAt(waveAt,now)||freshAt(bassAt,now);}
    synchronized float level(long now){float w=decay(wave,waveAt,now),b=decay(bass,bassAt,now);return Math.min(1,Math.max(w*.80f,b)+w*.15f);}
    static boolean freshAt(long last,long now){return last>=0&&now>=last&&now-last<=900;}
    static float clean(float value){return Float.isFinite(value)?Math.max(0,Math.min(1,value)):0;}
    static float peak(float old,float raw,long now,long last){float elapsed=last<0?0:Math.max(0,now-last);return Math.max(.055f,Math.max(raw,old*(float)Math.exp(-elapsed/2500f)));}
    static float adapt(float raw,float peak){return raw<=.012f?0:clean((raw-.012f)/Math.max(.043f,peak-.012f));}
    static float decay(float value,long last,long now){if(!freshAt(last,now))return 0;return value*(float)Math.exp(-Math.max(0,now-last-55)/180f);}
    static float scaled(float value,int intensity){return clean(value)*(Math.max(0,Math.min(100,intensity))/100f);}
    static float procedural(long now){double t=now/1000.0;return (float)(.16+.52*Math.pow(Math.max(0,Math.sin(t*8.8)),4)+.18*Math.pow(Math.max(0,Math.sin(t*3.9+.5)),2));}
    ResonanceSignal(){}
}
