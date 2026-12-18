package com.custodian.field;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.os.Build;
import android.graphics.Rect;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.ScrollView;
import java.util.*;

/** Collapsed-by-default home shortcuts; no changes to the persistent app history. */
final class ShortcutShelf extends LinearLayout {
    final FieldActivity a;
    final LinearLayout header, body; final ScrollView viewport;
    final Glyph arrow;
    boolean expanded;
    private ValueAnimator motion;

    ShortcutShelf(FieldActivity a) {
        super(a); this.a=a;
        setOrientation(VERTICAL);
        setBackground(a.shape(FieldActivity.PANEL,20,FieldActivity.LINE));
        setClipChildren(true);
        header=a.horizontal();
        header.setMinimumHeight(a.dp(48));
        header.setPadding(a.dp(14),0,a.dp(10),0);
        a.iconIn(header,a.icon("shortcuts",FieldActivity.AMBER,19,null,null),28,48);
        TextView label=a.text("Shortcuts",14,FieldActivity.INK,false);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);
        lp.leftMargin=a.dp(8); header.addView(label,lp);
        arrow=a.icon("down",FieldActivity.AMBER,20,null,null);
        a.iconIn(header,arrow,40,48);
        header.setFocusable(true); header.setClickable(true);
        header.setOnClickListener(v->setExpanded(!expanded,true));
        header.setAccessibilityDelegate(new View.AccessibilityDelegate(){
            @Override public void onInitializeAccessibilityNodeInfo(View host,android.view.accessibility.AccessibilityNodeInfo info){
                super.onInitializeAccessibilityNodeInfo(host,info);
                info.setClassName("android.widget.Button");
                info.addAction(expanded?android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction.ACTION_COLLAPSE:android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction.ACTION_EXPAND);
            }
            @Override public boolean performAccessibilityAction(View host,int action,android.os.Bundle args){
                if(action==android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction.ACTION_EXPAND.getId()){setExpanded(true,true);return true;}
                if(action==android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction.ACTION_COLLAPSE.getId()){setExpanded(false,true);return true;}
                return super.performAccessibilityAction(host,action,args);
            }
        });
        a.ripple(header); a.fill(this,header);
        body=a.vertical(); body.setPadding(a.dp(12),0,a.dp(12),a.dp(8));
        body.setClipChildren(true);
        viewport=new ScrollView(a){@Override protected void onMeasure(int w,int h){int cap=Math.min(a.dp(240),Math.round(getResources().getDisplayMetrics().heightPixels*.30f));int mode=MeasureSpec.getMode(h);int size=MeasureSpec.getSize(h);super.onMeasure(w,mode==MeasureSpec.EXACTLY?h:MeasureSpec.makeMeasureSpec(mode==MeasureSpec.AT_MOST?Math.min(size,cap):cap,MeasureSpec.AT_MOST));}};
        viewport.setVerticalScrollBarEnabled(false);viewport.addView(body,new ScrollView.LayoutParams(-1,-2));a.fill(this,viewport);
        snap();
    }

    void refresh() {
        cancelMotion(); body.removeAllViews();
        ArrayList<String> installed=new ArrayList<>();
        for(FieldActivity.AppEntry app:a.apps)installed.add(app.key);
        List<String> pins=HomeState.shortcutGroup(a.favorites,Collections.emptyList(),installed,4);
        List<String> recents=HomeState.shortcutGroup(a.showRecents?a.recent:Collections.emptyList(),pins,installed,4);
        setVisibility(VISIBLE);
        if(!pins.isEmpty())group("Pinned",pins,true);
        if(!recents.isEmpty())group("Recent",recents,false);
        a.space(body,6);a.fill(body,a.action("Ephemera",a.ephemera::review));
        personalGroup(true);personalGroup(false);
        a.space(body,6);a.fill(body,a.action("Add web link  +",()->a.personal.editor(null,null)));
        snap();
    }

    private void personalGroup(boolean nativePins){
        boolean first=true;
        for(PersonalShortcuts.Item item:a.personal.items){
            if(item.nativePin()!=nativePins)continue;
            if(first){first=false;if(body.getChildCount()>0)a.line(body);TextView title=a.text(nativePins?"Destinations":"Web links",12,FieldActivity.MUTED,false);title.setPadding(a.dp(8),a.dp(10),0,a.dp(3));a.fill(body,title);}
            LinearLayout row=a.horizontal();row.setMinimumHeight(a.dp(48));
            a.iconIn(row,a.icon(nativePins?"destination":"link",FieldActivity.AMBER,20,null,null),36,48);
            TextView label=a.text(item.name,17,FieldActivity.INK,false);label.setSingleLine();label.setEllipsize(android.text.TextUtils.TruncateAt.END);row.addView(label,new LinearLayout.LayoutParams(0,-2,1));
            if(nativePins){row.setContentDescription(item.name+", destination, "+a.personal.publisher(item));if(a.personal.entry(item)==null)label.setTextColor(FieldActivity.MUTED);}
            row.setOnClickListener(v->a.personal.open(item));row.setOnLongClickListener(v->{a.personal.menu(item);return true;});row.setFocusable(true);a.ripple(row);a.fill(body,row);
        }
    }

    private void group(String title,List<String> keys,boolean pinned) {
        if(body.getChildCount()>0)a.line(body);
        TextView section=a.text(title,12,FieldActivity.MUTED,false);
        section.setPadding(a.dp(8),a.dp(10),0,a.dp(3));
        if(Build.VERSION.SDK_INT>=28)section.setAccessibilityHeading(true);
        a.fill(body,section);
        for(String key:keys){
            FieldActivity.AppEntry app=a.find(key); if(app==null)continue;
            LinearLayout row=a.horizontal(); row.setMinimumHeight(a.dp(48));
            row.setPadding(a.dp(8),a.dp(4),a.dp(8),a.dp(4));
            row.addView(a.appIcon(app,26));
            TextView name=a.text(app.name,17,FieldActivity.INK,false);
            name.setSingleLine(); name.setEllipsize(android.text.TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);
            lp.leftMargin=a.dp(12);row.addView(name,lp);
            row.setContentDescription(app.name+(pinned?", pinned":", recent"));
            row.setOnClickListener(v->a.launch(app));
            row.setOnLongClickListener(v->{a.appMenu(app);return true;});
            row.setFocusable(true); a.ripple(row);a.fill(body,row);
        }
    }

    private void updateHeader(){
        header.setContentDescription(expanded?"Collapse shortcuts":"Expand shortcuts");
        if(Build.VERSION.SDK_INT>=30)header.setStateDescription(expanded?"Expanded":"Collapsed");
        viewport.setImportantForAccessibility(expanded?IMPORTANT_FOR_ACCESSIBILITY_AUTO:IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
    }
    private void cancelMotion(){
        if(motion!=null){motion.removeAllListeners();motion.cancel();motion=null;}
        arrow.animate().cancel();
    }
    private void height(int h){ViewGroup.LayoutParams lp=viewport.getLayoutParams();lp.height=h;viewport.setLayoutParams(lp);}
    private void snap(){
        viewport.setVisibility(expanded?VISIBLE:GONE);height(ViewGroup.LayoutParams.WRAP_CONTENT);
        viewport.setAlpha(1);arrow.setRotation(expanded?180:0);updateHeader();
    }
    void setExpanded(boolean value,boolean animate){
        if(value==expanded)return;
        int from=viewport.getVisibility()==VISIBLE?viewport.getHeight():0;
        float alpha=viewport.getVisibility()==VISIBLE?viewport.getAlpha():0;
        cancelMotion();expanded=value;updateHeader();
        if(!animate||!a.reactive.motion()||getWidth()<=0){snap();if(value&&animate)reveal();return;}
        viewport.setVisibility(VISIBLE);
        viewport.measure(MeasureSpec.makeMeasureSpec(getWidth(),MeasureSpec.EXACTLY),MeasureSpec.makeMeasureSpec(0,MeasureSpec.UNSPECIFIED));
        int to=value?viewport.getMeasuredHeight():0;
        height(from);viewport.setAlpha(alpha);
        arrow.animate().rotation(value?180:0).setDuration(200).setInterpolator(new DecelerateInterpolator()).start();
        motion=ValueAnimator.ofFloat(0,1);motion.setDuration(value?240:190);motion.setInterpolator(new DecelerateInterpolator());
        motion.addUpdateListener(v->{float t=(Float)v.getAnimatedValue();height(Math.round(from+(to-from)*t));viewport.setAlpha(alpha+((value?1f:0f)-alpha)*t);});
        motion.addListener(new AnimatorListenerAdapter(){@Override public void onAnimationEnd(Animator anim){motion=null;snap();if(expanded)reveal();}});
        motion.start();
    }
    private void reveal(){post(()->{if(expanded&&isShown())requestRectangleOnScreen(new Rect(0,0,getWidth(),getHeight()),false);});}
    @Override protected void onDetachedFromWindow(){cancelMotion();super.onDetachedFromWindow();}
}
