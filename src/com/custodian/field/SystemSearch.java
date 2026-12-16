package com.custodian.field;
import android.app.Dialog;
import android.content.Intent;
import android.text.*;
import android.view.*;
import android.view.inputmethod.*;
import android.widget.*;
import java.util.*;
/** Dedicated keyboard-first settings palette; never auto-launches a match. */
final class SystemSearch {
    final FieldActivity a; Dialog dialog; EditText input; LinearLayout rows;
    SystemSearch(FieldActivity a){this.a=a;}
    void show(){
        a.cancelPending();a.hideKeyboard();dialog=new Dialog(a,android.R.style.Theme_Material_NoActionBar);a.trackDialog(dialog);
        LinearLayout root=a.vertical();root.setBackgroundColor(FieldActivity.BG);root.setPadding(a.dp(22),a.dp(8),a.dp(22),a.dp(12));
        LinearLayout top=a.horizontal();a.iconIn(top,a.icon("back",FieldActivity.AMBER,22,"Back",()->dialog.dismiss()),48,48);TextView title=a.text("System settings",24,FieldActivity.INK,false);top.addView(title,new LinearLayout.LayoutParams(0,-2,1));a.fill(root,top);a.space(root,8);
        LinearLayout search=a.horizontal();search.setBackground(a.shape(0xff1b1e20,20,FieldActivity.LINE));a.iconIn(search,a.icon("settingsSearch",FieldActivity.AMBER,21,null,null),44,52);
        input=new EditText(a);a.styleInput(input);input.setSingleLine(true);input.setTextColor(FieldActivity.INK);input.setHintTextColor(FieldActivity.MUTED);input.setHint("Find a setting");input.setBackgroundColor(android.graphics.Color.TRANSPARENT);input.setImeOptions(EditorInfo.IME_ACTION_GO);input.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);search.addView(input,new LinearLayout.LayoutParams(0,a.dp(52),1));a.iconIn(search,a.icon("clear",FieldActivity.MUTED,18,"Clear search",()->input.setText("")),44,52);a.fill(root,search);a.space(root,8);
        ScrollView sc=new ScrollView(a);rows=a.vertical();sc.addView(rows);root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
        a.fill(root,a.action("Open Android Settings",()->open("android.settings.SETTINGS")));
        input.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int af){}public void onTextChanged(CharSequence s,int st,int b,int c){render();}public void afterTextChanged(Editable e){}});
        input.setOnEditorActionListener((v,id,event)->{if(id!=EditorInfo.IME_ACTION_GO&&(event==null||event.getKeyCode()!=KeyEvent.KEYCODE_ENTER||event.getAction()!=KeyEvent.ACTION_DOWN))return false;List<SettingsIndex.Entry> result=SettingsIndex.search(input.getText().toString());if(input.length()>0&&!result.isEmpty())open(result.get(0).action);return true;});
        dialog.setContentView(root);dialog.show();Window w=dialog.getWindow();if(w!=null){w.setLayout(-1,-1);w.setStatusBarColor(FieldActivity.BG);w.setNavigationBarColor(FieldActivity.BG);w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE|WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);}render();input.requestFocus();input.postDelayed(()->{if(dialog.isShowing())((InputMethodManager)a.getSystemService(android.content.Context.INPUT_METHOD_SERVICE)).showSoftInput(input,InputMethodManager.SHOW_IMPLICIT);},120);
    }
    void render(){rows.removeAllViews();for(SettingsIndex.Entry entry:SettingsIndex.search(input.getText().toString())){LinearLayout row=a.horizontal();row.setMinimumHeight(a.dp(52));row.setPadding(a.dp(12),0,a.dp(8),0);TextView label=a.text(entry.title,17,FieldActivity.INK,false);row.addView(label,new LinearLayout.LayoutParams(0,-2,1));a.iconIn(row,a.icon("right",FieldActivity.MUTED,18,null,null),32,44);row.setOnClickListener(v->open(entry.action));row.setFocusable(true);a.ripple(row);a.fill(rows,row);}}
    void open(String action){dialog.dismiss();try{a.startActivity(new Intent(action));}catch(RuntimeException ex){a.openSystem(new Intent(android.provider.Settings.ACTION_SETTINGS));}}
}
