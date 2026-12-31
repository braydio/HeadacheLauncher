package com.custodian.field;

import android.content.Context;
import android.graphics.*;
import android.view.View;
import android.graphics.drawable.RippleDrawable;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;

/** Resolution-independent line icon; no font glyph dependencies. */
class Glyph extends View {
    String kind; final int color; final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG); final float size;
    Glyph(Context c,String kind,int color,float size){super(c);this.kind=kind;this.color=color;this.size=size;setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
    void button(String label,Runnable action){setContentDescription(label);setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);setFocusable(true);setClickable(true);setOnClickListener(v->action.run());GradientDrawable mask=new GradientDrawable();mask.setColor(Color.WHITE);mask.setCornerRadius(12*getResources().getDisplayMetrics().density);setBackground(new RippleDrawable(ColorStateList.valueOf((FieldActivity.AMBER & 0x00ffffff)|0x33000000),null,mask));}
    @Override public CharSequence getAccessibilityClassName(){return isClickable()?"android.widget.Button":super.getAccessibilityClassName();}
    @Override protected void onDraw(Canvas c){super.onDraw(c);float d=Math.min(Math.min(getWidth(),getHeight()),size*getResources().getDisplayMetrics().density);c.save();c.translate((getWidth()-d)/2,(getHeight()-d)/2);c.scale(d/24,d/24);p.setColor(color);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.65f);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);
        switch(kind){
            case "destination":c.drawRoundRect(3,5,17,21,3,3,p);c.drawLine(12,12,21,3,p);c.drawLine(15,3,21,3,p);c.drawLine(21,3,21,9,p);break;
            case "mic":c.drawRoundRect(9,2,15,15,3,3,p);c.drawArc(5,5,19,19,0,180,false,p);c.drawLine(12,19,12,22,p);c.drawLine(8,22,16,22,p);break;
            case "navigation":Path nav=new Path();nav.moveTo(3,10);nav.lineTo(21,3);nav.lineTo(14,21);nav.lineTo(11,13);nav.close();c.drawPath(nav,p);break;
            case "capture":for(int i=0;i<4;i++){c.save();c.rotate(i*90,12,12);c.drawLine(3,8,3,3,p);c.drawLine(3,3,8,3,p);c.restore();}c.drawCircle(12,12,3,p);break;
            case "quiet":c.drawCircle(12,12,9,p);c.drawLine(7,12,17,12,p);break;
            case "bluetooth":c.drawLine(12,2,12,22,p);c.drawLine(12,2,18,8,p);c.drawLine(18,8,6,18,p);c.drawLine(6,6,18,16,p);c.drawLine(18,16,12,22,p);break;
            case "terminal":c.drawRoundRect(2,4,22,20,3,3,p);c.drawLine(6,8,10,12,p);c.drawLine(10,12,6,16,p);c.drawLine(13,16,18,16,p);break;
            case "browser":c.drawCircle(12,12,9,p);c.drawOval(8,3,16,21,p);c.drawLine(3,12,21,12,p);break;
            case "chat":c.drawRoundRect(3,4,21,17,4,4,p);c.drawLine(8,17,6,21,p);c.drawLine(6,21,13,17,p);c.drawLine(7,9,17,9,p);c.drawLine(7,12,14,12,p);break;
            case "mail":c.drawRoundRect(3,5,21,19,3,3,p);c.drawLine(4,7,12,13,p);c.drawLine(12,13,20,7,p);break;
            case "gallery":c.drawRoundRect(3,3,21,21,3,3,p);c.drawCircle(15,8,2,p);c.drawLine(4,17,10,11,p);c.drawLine(10,11,18,19,p);break;
            case "video":c.drawRoundRect(2,5,22,19,4,4,p);Path play=new Path();play.moveTo(10,8);play.lineTo(16,12);play.lineTo(10,16);play.close();c.drawPath(play,p);break;
            case "folder":Path folder=new Path();folder.moveTo(3,19);folder.lineTo(3,6);folder.lineTo(10,6);folder.lineTo(12,9);folder.lineTo(21,9);folder.lineTo(21,19);folder.close();c.drawPath(folder,p);break;
            case "map":Path pin=new Path();pin.moveTo(12,22);pin.cubicTo(8,16,4,13,4,9);pin.cubicTo(4,-1,20,-1,20,9);pin.cubicTo(20,13,16,17,12,22);c.drawPath(pin,p);c.drawCircle(12,9,3,p);break;
            case "calendar":c.drawRoundRect(3,5,21,21,3,3,p);c.drawLine(8,2,8,8,p);c.drawLine(16,2,16,8,p);c.drawLine(3,11,21,11,p);c.drawCircle(12,16,1.5f,p);break;
            case "game":c.drawRoundRect(2,6,22,18,5,5,p);c.drawLine(5,12,11,12,p);c.drawLine(8,9,8,15,p);c.drawCircle(16,10,1,p);c.drawCircle(19,14,1,p);break;
            case "book":c.drawRoundRect(4,3,20,21,2,2,p);c.drawLine(8,3,8,21,p);c.drawLine(11,8,17,8,p);c.drawLine(11,12,17,12,p);break;
            case "wallet":c.drawRoundRect(3,5,21,20,3,3,p);c.drawRoundRect(15,10,22,15,1.5f,1.5f,p);c.drawCircle(18,12.5f,.7f,p);break;
            case "fitness":c.drawLine(3,12,21,12,p);c.drawLine(5,7,5,17,p);c.drawLine(8,5,8,19,p);c.drawLine(16,5,16,19,p);c.drawLine(19,7,19,17,p);break;
            case "network":c.drawArc(2,4,22,22,225,90,false,p);c.drawArc(6,9,18,21,225,90,false,p);c.drawArc(10,14,14,18,225,90,false,p);c.drawCircle(12,19,0.8f,p);break;
            case "note":c.drawRoundRect(5,3,19,21,3,3,p);c.drawLine(8,8,16,8,p);c.drawLine(8,12,16,12,p);c.drawLine(8,16,13,16,p);break;
            case "music":c.drawLine(10,5,10,17,p);c.drawLine(10,5,19,3,p);c.drawLine(19,3,19,15,p);c.drawOval(4,15,10,20,p);c.drawOval(13,13,19,18,p);break;
            case "sliders":c.drawLine(4,7,20,7,p);c.drawLine(4,17,20,17,p);c.drawCircle(9,7,2.5f,p);c.drawCircle(15,17,2.5f,p);break;
            case "companion":c.drawRoundRect(3,5,21,19,6,6,p);c.drawCircle(8,11,1,p);c.drawCircle(16,11,1,p);c.drawArc(9,11,15,16,15,150,false,p);break;
            case "settingsSearch":c.drawLine(3,5,15,5,p);c.drawLine(3,10,12,10,p);c.drawLine(3,15,9,15,p);c.drawCircle(16,15,4,p);c.drawLine(19,18,22,21,p);break;
            case "link":c.drawRoundRect(3,8,13,16,3,3,p);c.drawRoundRect(11,8,21,16,3,3,p);c.drawLine(9,12,15,12,p);break;
            case "search":c.drawLine(4,6,10,12,p);c.drawLine(10,12,4,18,p);c.drawLine(13,18,21,18,p);break;
            case "play":c.drawLine(8,4,19,12,p);c.drawLine(19,12,8,20,p);c.drawLine(8,20,8,4,p);break;
            case "pause":c.drawLine(9,5,9,19,p);c.drawLine(15,5,15,19,p);break;
            case "previous":c.drawLine(5,5,5,19,p);c.drawLine(18,5,7,12,p);c.drawLine(7,12,18,19,p);c.drawLine(18,19,18,5,p);break;
            case "next":c.drawLine(19,5,19,19,p);c.drawLine(6,5,17,12,p);c.drawLine(17,12,6,19,p);c.drawLine(6,19,6,5,p);break;
            case "down":c.drawLine(5,9,12,16,p);c.drawLine(12,16,19,9,p);break;
            case "shortcuts":for(int x=4;x<=14;x+=10)for(int y=4;y<=14;y+=10)c.drawRoundRect(x,y,x+6,y+6,1,1,p);break;
            case "left":c.drawLine(15,5,8,12,p);c.drawLine(8,12,15,19,p);break;
            case "right":c.drawLine(9,5,16,12,p);c.drawLine(16,12,9,19,p);break;
            case "more":p.setStyle(Paint.Style.FILL);c.drawCircle(5,12,1.5f,p);c.drawCircle(12,12,1.5f,p);c.drawCircle(19,12,1.5f,p);break;
            case "back":c.drawLine(20,12,4,12,p);c.drawLine(4,12,11,5,p);c.drawLine(4,12,11,19,p);break;
            case "read":c.drawLine(3,12,8,17,p);c.drawLine(8,17,19,6,p);break;
            case "clear":c.drawLine(6,6,18,18,p);c.drawLine(18,6,6,18,p);break;
            case "diamond":Path a=new Path();a.moveTo(12,3);a.lineTo(21,12);a.lineTo(12,21);a.lineTo(3,12);a.close();c.drawPath(a,p);break;
            case "battery":c.drawRoundRect(2,6,20,18,2,2,p);c.drawLine(22,10,22,14,p);c.drawLine(6,12,15,12,p);break;
            case "phone":Path phone=new Path();phone.moveTo(5,3);phone.lineTo(9,3);phone.lineTo(11,8);phone.lineTo(8,10);phone.quadTo(10,14,14,16);phone.lineTo(16,13);phone.lineTo(21,15);phone.lineTo(21,19);phone.quadTo(21,22,17,21);phone.quadTo(5,18,3,7);phone.quadTo(2,3,5,3);c.drawPath(phone,p);break;
            case "camera":c.drawRoundRect(3,6,21,20,3,3,p);c.drawCircle(12,13,4,p);c.drawLine(8,6,10,3,p);c.drawLine(10,3,15,3,p);c.drawLine(15,3,17,6,p);break;
            case "alarm":c.drawCircle(12,13,8,p);c.drawLine(12,8,12,13,p);c.drawLine(12,13,15,15,p);c.drawLine(3,5,7,2,p);c.drawLine(17,2,21,5,p);break;
            case "history":c.drawArc(4,4,20,20,-90,285,false,p);c.drawLine(4,5,4,11,p);c.drawLine(4,11,10,11,p);c.drawLine(12,7,12,12,p);c.drawLine(12,12,15,14,p);break;
            case "settings":c.drawCircle(12,12,3.3f,p);Path gear=new Path();for(int i=0;i<32;i++){double a2=(i*2*Math.PI/32)-Math.PI/2;float r=(i%4==0||i%4==3)?8:10;float x=12+r*(float)Math.cos(a2),y=12+r*(float)Math.sin(a2);if(i==0)gear.moveTo(x,y);else gear.lineTo(x,y);}gear.close();c.drawPath(gear,p);break;
        }c.restore();}
}
