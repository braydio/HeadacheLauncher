package com.custodian.field;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.*;
import android.os.Bundle;
import android.view.*;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.animation.DecelerateInterpolator;

/** Fast scrub at the edge; drag inward for slower, magnified selection. */
final class AlphabetRail extends View {
    interface Listener { void selected(int index,boolean start); void finished(); }
    final Listener listener; final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG); final boolean[] available=new boolean[27];
    int selected=0, anchor=0, pointer=-1; boolean dragging=false,fine=false; float anchorY, visual=0, strength=0; ValueAnimator motion;
    AlphabetRail(Context c,Listener l){super(c);listener=l;setFocusable(true);setClickable(true);setContentDescription("Alphabet index. Swipe vertically, or drag toward the apps for finer selection.");setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);}
    float dp(float n){return n*getResources().getDisplayMetrics().density;}
    float step(){return Math.max(1,(getHeight()-2*dp(8))/27f);}
    float letterCenter(int i){return dp(8)+PresentationMath.letterCenter(i,visual,strength,step());}
    void setAvailable(boolean[] a){System.arraycopy(a,0,available,0,27);invalidate();}
    void animateTo(float target,float magnify){if(motion!=null)motion.cancel();if(!ValueAnimator.areAnimatorsEnabled()||!((FieldActivity)getContext()).reactive.motion()){visual=target;strength=magnify;invalidate();return;}float old=visual,oldS=strength;motion=ValueAnimator.ofFloat(0,1);motion.setDuration(155);motion.setInterpolator(new DecelerateInterpolator());motion.addUpdateListener(v->{float t=(Float)v.getAnimatedValue();visual=old+(target-old)*t;strength=oldS+(magnify-oldS)*t;invalidate();});motion.start();}
    @Override protected void onDraw(Canvas c){super.onDraw(c);float s=step(),x=getWidth()/2f;p.setTypeface(Typeface.create("sans-serif-medium",0));p.setTextAlign(Paint.Align.CENTER);for(int pass=0;pass<27;pass++){int i=pass==26?selected:pass>=selected?pass+1:pass;float dist=i-visual;float influence=(float)Math.exp(-dist*dist/5.0)*strength;float y=letterCenter(i);float size=PresentationMath.letterSize(Math.min(dp(13),s*.72f),s,dist,strength);boolean active=i==selected&&dragging;float tx=x+dp(9)-dp(25)*influence;if(active){p.setColor((FieldActivity.AMBER&0xffffff)|0x26000000);float half=Math.min(dp(12),s*.57f);c.drawRoundRect(tx-dp(12),y-half,tx+dp(12),y+half,dp(6),dp(6),p);}p.setTextSize(size);p.setColor(active?FieldActivity.AMBER:available[i]?FieldActivity.MUTED:0xff565a5c);c.drawText(AlphabetIndex.LETTERS.substring(i,i+1),tx,y-(p.ascent()+p.descent())/2,p);}}
    void select(int i,boolean start){i=AlphabetIndex.clamp(i);if(start||i!=selected){selected=i;animateTo(i,1);if(!start)performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);listener.selected(i,start);}}
    @Override public boolean onTouchEvent(MotionEvent e){int a=e.getActionMasked();if(a==MotionEvent.ACTION_DOWN){pointer=e.getPointerId(0);getParent().requestDisallowInterceptTouchEvent(true);dragging=true;fine=false;selected=AlphabetIndex.coarse(e.getY(),dp(8),step());visual=selected;select(selected,true);performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);return true;}if(!dragging)return false;int pos=e.findPointerIndex(pointer);if(a==MotionEvent.ACTION_CANCEL||a==MotionEvent.ACTION_UP||(a==MotionEvent.ACTION_POINTER_UP&&e.getPointerId(e.getActionIndex())==pointer)||pos<0){dragging=false;fine=false;pointer=-1;animateTo(selected,0);listener.finished();if(a==MotionEvent.ACTION_UP)performClick();return true;}if(a==MotionEvent.ACTION_MOVE){float x=e.getX(pos),y=e.getY(pos);if(!fine&&x<-dp(14)){fine=true;anchor=selected;anchorY=y;}if(fine&&x>dp(6)){fine=false;}select(fine?AlphabetIndex.fine(anchor,y-anchorY,Math.max(dp(25),step()*2.6f)):AlphabetIndex.coarse(y,dp(8),step()),false);return true;}return true;}
    @Override public boolean performClick(){super.performClick();return true;}
    @Override public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo n){super.onInitializeAccessibilityNodeInfo(n);n.setClassName("android.widget.SeekBar");n.setRangeInfo(AccessibilityNodeInfo.RangeInfo.obtain(AccessibilityNodeInfo.RangeInfo.RANGE_TYPE_INT,0,26,selected));n.setScrollable(true);n.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_FORWARD);n.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_BACKWARD);n.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SET_PROGRESS);}
    void accessibleSelect(int i){selected=AlphabetIndex.clamp(i);listener.selected(selected,true);listener.finished();announceForAccessibility(AlphabetIndex.LETTERS.substring(selected,selected+1));invalidate();}
    @Override public boolean performAccessibilityAction(int action,Bundle args){if(action==AccessibilityNodeInfo.ACTION_SCROLL_FORWARD){accessibleSelect(selected+1);return true;}if(action==AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD){accessibleSelect(selected-1);return true;}if(action==AccessibilityNodeInfo.AccessibilityAction.ACTION_SET_PROGRESS.getId()&&args!=null){accessibleSelect(Math.round(args.getFloat(AccessibilityNodeInfo.ACTION_ARGUMENT_PROGRESS_VALUE)));return true;}return super.performAccessibilityAction(action,args);}
    @Override public boolean onKeyDown(int key,KeyEvent e){if(key==KeyEvent.KEYCODE_DPAD_DOWN||key==KeyEvent.KEYCODE_DPAD_UP){accessibleSelect(selected+(key==KeyEvent.KEYCODE_DPAD_DOWN?1:-1));return true;}return super.onKeyDown(key,e);}
    @Override protected void onDetachedFromWindow(){if(motion!=null)motion.cancel();super.onDetachedFromWindow();}
}
