package com.custodian.field;
import android.graphics.*;
import android.os.SystemClock;
import android.view.View;
/** A moving highlight only while charging, visible and motion enabled. */
final class ChargePulse extends View {
 final FieldActivity a; final Paint paint=new Paint(3); final LinearGradient sweep=new LinearGradient(-1,0,1,0,new int[]{0x00ffffff,0xffffffff,0x00ffffff},null,Shader.TileMode.CLAMP); final Matrix transform=new Matrix();
 ChargePulse(FieldActivity a){super(a);this.a=a;setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
 @Override protected void onDraw(Canvas c){super.onDraw(c);if(!a.kinetic.motion()||!isShown())return;float beat=a.kinetic.bassPulse();if(!a.charging&&beat<=0){if(a.kinetic.glow>0&&a.kinetic.resonanceAnimating())postInvalidateOnAnimation();return;}float end=getWidth()*Math.max(0,a.batteryPercent)/100f;if(end<1)return;float x=(SystemClock.elapsedRealtime()%1600)/1600f*(end+getWidth()*.4f)-getWidth()*.2f;float width=Math.max(3,getWidth()*.17f);c.save();c.clipRect(0,0,end,getHeight());if(!a.charging){paint.setShader(null);paint.setColor(Color.argb((int)(beat*100),255,255,255));c.drawRect(0,0,end,getHeight(),paint);c.restore();postInvalidateOnAnimation();return;}paint.setColor(Color.WHITE);transform.setScale(width,1);transform.postTranslate(x,0);sweep.setLocalMatrix(transform);paint.setAlpha((int)(145+beat*110));paint.setShader(sweep);c.drawRect(0,0,end,getHeight(),paint);paint.setShader(null);c.restore();postInvalidateOnAnimation();}
}
