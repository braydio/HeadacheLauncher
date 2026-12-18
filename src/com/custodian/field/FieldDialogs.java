package com.custodian.field;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.view.*;
import android.widget.*;

/** Common surface for launcher-owned dialogs, including native choice lists and input fields. */
final class FieldDialogs extends AlertDialog.Builder {
    final FieldActivity a;
    FieldDialogs(FieldActivity a){super(a,new int[]{R.style.FieldDialog,R.style.FieldDialogIce,R.style.FieldDialogSage,R.style.FieldDialogRose,R.style.FieldDialogViolet,R.style.FieldDialogMono}[a.accentIndex]);this.a=a;}
    @Override public AlertDialog create(){
        AlertDialog d=super.create();a.trackDialog(d);
        d.setOnShowListener(ignored->{Window w=d.getWindow();if(w!=null){android.graphics.drawable.InsetDrawable bg=new android.graphics.drawable.InsetDrawable(a.shape(FieldActivity.PANEL,24,FieldActivity.LINE),a.dp(10));w.setBackgroundDrawable(bg);w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE|WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);}
            for(int which:new int[]{DialogInterface.BUTTON_POSITIVE,DialogInterface.BUTTON_NEGATIVE,DialogInterface.BUTTON_NEUTRAL}){Button b=d.getButton(which);if(b!=null){b.setTextColor(which==DialogInterface.BUTTON_NEGATIVE?FieldActivity.MUTED:FieldActivity.AMBER);b.setAllCaps(false);b.setTypeface(Typeface.create("sans-serif-medium",0));b.setMinHeight(a.dp(48));}}
            ListView list=d.getListView();if(list!=null){list.setDivider(new ColorDrawable(FieldActivity.LINE));list.setDividerHeight(a.dp(1));list.setPadding(a.dp(8),a.dp(4),a.dp(8),a.dp(4));list.setSelector(a.shape(a.accentTint(36),12,0));list.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->styleRows(list));styleRows(list);}
            if(w!=null)styleInputs(w.getDecorView());
        });return d;
    }
    void styleRows(ListView list){for(int i=0;i<list.getChildCount();i++){View row=list.getChildAt(i);if(row instanceof TextView){TextView text=(TextView)row;text.setTextColor(FieldActivity.INK);text.setTextSize(15);text.setMinHeight(a.dp(52));text.setPadding(a.dp(16),a.dp(8),a.dp(16),a.dp(8));text.setTypeface(Typeface.create("sans-serif",0));if(text instanceof CheckedTextView){CheckedTextView check=(CheckedTextView)text;check.setCheckMarkTintList(new ColorStateList(new int[][]{{android.R.attr.state_checked},{}},new int[]{FieldActivity.AMBER,FieldActivity.MUTED}));check.setTextColor(new ColorStateList(new int[][]{{android.R.attr.state_checked},{}},new int[]{FieldActivity.AMBER,FieldActivity.INK}));}}}}
    void styleInputs(View v){if(v instanceof EditText){EditText e=(EditText)v;e.setTextColor(FieldActivity.INK);e.setHintTextColor(FieldActivity.MUTED);e.setBackgroundTintList(ColorStateList.valueOf(FieldActivity.AMBER));}else if(v instanceof SeekBar){SeekBar b=(SeekBar)v;b.setProgressTintList(ColorStateList.valueOf(FieldActivity.AMBER));b.setThumbTintList(ColorStateList.valueOf(FieldActivity.AMBER));}if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++)styleInputs(g.getChildAt(i));}}
}
