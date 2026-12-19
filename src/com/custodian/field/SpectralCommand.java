package com.custodian.field;

import android.graphics.*;

/** Feathered accent light and band-specific motion around the existing search control. */
final class SpectralCommand extends Glyph {
    private final FieldActivity a;
    private final Paint ring=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF arc=new RectF();
    private RadialGradient halo;
    private float cx,cy,r;
    SpectralCommand(FieldActivity activity){super(activity,"search",FieldActivity.AMBER,24);a=activity;}
    @Override protected void onSizeChanged(int w,int h,int oldw,int oldh){
        cx=w*.5f;cy=h*.5f;r=Math.min(w,h)*.43f;
        halo=new RadialGradient(cx,cy,Math.max(1,r*1.4f),new int[]{a.accentTint(0),a.accentTint(65),a.accentTint(0)},new float[]{0,.66f,1},Shader.TileMode.CLAMP);
    }
    @Override protected void onDraw(Canvas c){
        if(r>0){
            Kinetic k=a.kinetic;
            boolean animate=k.motion()&&k.enabled("kineticResonance");
            float bass=animate?k.motionBass():0,mid=animate?k.midPulse():0,light=animate?k.glowPulse():0;
            if(light>.002f&&halo!=null){
                ring.setShader(halo);ring.setStyle(Paint.Style.FILL);ring.setAlpha(Math.min(185,(int)(185*light)));
                c.drawCircle(cx,cy,r*1.4f,ring);ring.setShader(null);
            }
            ring.setStyle(Paint.Style.STROKE);ring.setStrokeCap(Paint.Cap.ROUND);ring.setStrokeWidth(Math.max(1,a.dp(1)));
            ring.setColor(a.accentTint((int)(36+mid*85)));
            c.drawCircle(cx,cy,r*.84f,ring);
            for(int i=0;i<24;i++){
                float amp=animate?k.spectrumBand(i):0;
                float radius=r*(.82f+.18f*amp+.12f*bass);
                arc.set(cx-radius,cy-radius,cx+radius,cy+radius);
                ring.setColor(a.accentTint((int)(28+Math.min(1,amp)*183)));
                ring.setStrokeWidth(Math.max(1,a.dp(1))*(.8f+amp*.65f));
                c.drawArc(arc,i*15f-90,8f+amp*5,false,ring);
            }
            if(animate&&k.resonanceAnimating()&&(k.glow>0||k.spectrum>0||k.particles>0))postInvalidateOnAnimation();
        }
        super.onDraw(c);
    }
}
