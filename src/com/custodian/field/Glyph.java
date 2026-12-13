package com.custodian.field;

import android.content.Context;
import android.graphics.*;
import android.view.View;
import android.graphics.drawable.RippleDrawable;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;

/** Resolution-independent line icon; no font glyph dependencies. */
final class Glyph extends View {
    final String kind; final int color; final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG); final float size;
    Glyph(Context c,String kind,int color,float size){super(c);this.kind=kind;this.color=color;this.size=size;setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
    void button(String label,Runnable action){setContentDescription(label);setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);setFocusable(true);setClickable(true);setOnClickListener(v->action.run());GradientDrawable mask=new GradientDrawable();mask.setColor(Color.WHITE);mask.setCornerRadius(12*getResources().getDisplayMetrics().density);setBackground(new RippleDrawable(ColorStateList.valueOf(0x33c5a36b),null,mask));}
    @Override public CharSequence getAccessibilityClassName(){return isClickable()?"android.widget.Button":super.getAccessibilityClassName();}
    @Override protected void onDraw(Canvas c){super.onDraw(c);float d=Math.min(Math.min(getWidth(),getHeight()),size*getResources().getDisplayMetrics().density);c.save();c.translate((getWidth()-d)/2,(getHeight()-d)/2);c.scale(d/24,d/24);p.setColor(color);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.65f);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);
        switch(kind){
            case "search":c.drawCircle(10.5f,10.5f,6.2f,p);c.drawLine(15,15,21,21,p);break;
            case "back":c.drawLine(20,12,4,12,p);c.drawLine(4,12,11,5,p);c.drawLine(4,12,11,19,p);break;
            case "clear":c.drawLine(6,6,18,18,p);c.drawLine(18,6,6,18,p);break;
            case "diamond":Path a=new Path();a.moveTo(12,3);a.lineTo(21,12);a.lineTo(12,21);a.lineTo(3,12);a.close();c.drawPath(a,p);break;
            case "battery":c.drawRoundRect(2,6,20,18,2,2,p);c.drawLine(22,10,22,14,p);c.drawLine(6,12,15,12,p);break;
            case "settings":c.drawCircle(12,12,3.3f,p);Path gear=new Path();for(int i=0;i<32;i++){double a2=(i*2*Math.PI/32)-Math.PI/2;float r=(i%4==0||i%4==3)?8:10;float x=12+r*(float)Math.cos(a2),y=12+r*(float)Math.sin(a2);if(i==0)gear.moveTo(x,y);else gear.lineTo(x,y);}gear.close();c.drawPath(gear,p);break;
        }c.restore();}
}
