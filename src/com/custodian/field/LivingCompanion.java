package com.custodian.field;
import android.graphics.*;
import android.os.SystemClock;
import android.view.View;

/** A fitted portrait with bounded parallax and an independent functional charge ring. */
final class LivingCompanion extends View {
    final FieldActivity a; final Paint p=new Paint(3); Bitmap image; final RectF dst=new RectF();
    LivingCompanion(FieldActivity a){super(a);this.a=a;setContentDescription(a.reactive.companionDisplayName()+", open companion");setFocusable(true);setOnClickListener(v->a.reactive.companion());setBackground(a.shape(0xff101213,18,FieldActivity.LINE));refresh();}
    void refresh(){image=a.reactive.avatar();setContentDescription(a.reactive.companionDisplayName()+", open companion");invalidate();}
    @Override protected void onDraw(Canvas c){super.onDraw(c);float w=getWidth(),h=getHeight(),cx=w/2,cy=h/2,r=Math.max(1,Math.min(w,h)/2-a.dp(7));boolean motion=a.kinetic.motion()&&a.kinetic.enabled("kineticCompanion");float phase=SystemClock.elapsedRealtime()/1300f;float tx=motion?a.kinetic.tiltX*a.dp(3):0,ty=motion?-a.kinetic.tiltY*a.dp(3)+(float)Math.sin(phase)*a.dp(1.5f):0;
        if(image!=null){float available=Math.max(1,2*r-a.dp(10));float scale=Math.min(available/image.getWidth(),available/image.getHeight());float iw=image.getWidth()*scale,ih=image.getHeight()*scale;dst.set(cx-iw/2+tx,cy-ih/2+ty,cx+iw/2+tx,cy+ih/2+ty);p.setColor(Color.WHITE);p.setStyle(Paint.Style.FILL);c.drawBitmap(image,null,dst,p);}
        p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1,a.dp(1.4f)));p.setColor(a.accentTint(36));c.drawCircle(cx,cy,r,p);float beat=motion?a.kinetic.bassPulse():0;if(beat>.001f){p.setColor(a.accentTint((int)(beat*45)));p.setStrokeWidth(a.dp(5));c.drawCircle(cx,cy,r,p);}p.setColor(a.accentTint((int)(160+beat*95)));p.setStrokeWidth(Math.max(1,a.dp(1.4f)+beat*a.dp(1.2f)));p.setStrokeCap(Paint.Cap.ROUND);if(a.batteryPercent>=0)c.drawArc(cx-r,cy-r,cx+r,cy+r,-90,360*Math.max(0,Math.min(100,a.batteryPercent))/100f,false,p);
        if(motion){float ang=phase*(a.charging?100:32);p.setStyle(Paint.Style.FILL);p.setColor(a.accentTint(170));c.drawCircle(cx+(float)Math.cos(Math.toRadians(ang))*r,cy+(float)Math.sin(Math.toRadians(ang))*r,a.dp(2)+beat*a.dp(2),p);postInvalidateOnAnimation();}else p.setStyle(Paint.Style.FILL);
    }
    @Override public boolean performClick(){if(a.kinetic.motion()&&a.kinetic.enabled("kineticCompanion")){animate().cancel();setScaleX(.92f);setScaleY(.92f);animate().scaleX(1).scaleY(1).setDuration(140).start();}return super.performClick();}
}
