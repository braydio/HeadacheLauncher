package com.custodian.field;
import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.net.Uri;
import android.os.*;
import android.text.InputFilter;
import android.widget.*;
import org.json.*;
import java.util.*;
/** Private web links and Android publisher-pinned shortcuts. No intent URI execution. */
final class PersonalShortcuts {
    static final String PREF="personalShortcuts";
    final FieldActivity a;
    final ArrayList<Item> items=new ArrayList<>();
    final ArrayList<FieldActivity.AppEntry> destinations=new ArrayList<>();
    static final class Item {String name,url,pkg,id;long serial;Item(String n,String u,String p,String i,long s){name=n;url=u;pkg=p;id=i;serial=s;}boolean nativePin(){return !pkg.isEmpty();}String key(){return DestinationKey.key(pkg,id,serial);}}
    PersonalShortcuts(FieldActivity a){this.a=a;try{JSONArray data=new JSONArray(a.prefs.getString(PREF,"[]"));for(int i=0;i<data.length();i++){JSONObject j=data.getJSONObject(i);Item item=new Item(j.optString("name"),j.optString("url"),j.optString("pkg"),j.optString("id"),j.optLong("serial",-1));if(item.nativePin()?!item.id.isEmpty()&&item.serial>=0:ShortcutLinks.valid(item.url))items.add(item);}}catch(JSONException ignored){}}
    void save(){JSONArray data=new JSONArray();for(Item item:items){try{JSONObject j=new JSONObject();j.put("name",item.name);j.put("url",item.url);j.put("pkg",item.pkg);j.put("id",item.id);j.put("serial",item.serial);data.put(j);}catch(JSONException ignored){}}a.prefs.edit().putString(PREF,data.toString()).apply();refreshDestinations();if(a.drawer)a.renderResults(false);else a.updateFavorites();}
    void addLink(String name,String raw){String url=raw==null?"":raw.trim();if(!ShortcutLinks.valid(url)){toast("Enter an http or https link");return;}String label=ShortcutLinks.title(name);if(label.isEmpty())label=Uri.parse(url).getHost();for(Item i:items)if(!i.nativePin()&&i.url.equals(url)){i.name=label;save();return;}items.add(new Item(label,url,"","",-1));save();}
    void editor(Item existing,String initial){LinearLayout panel=a.vertical();panel.setPadding(a.dp(20),a.dp(8),a.dp(20),0);EditText name=new EditText(a),url=new EditText(a);name.setHint("Name (e.g. CUSTODIAN)");name.setSingleLine(true);name.setFilters(new InputFilter[]{new InputFilter.LengthFilter(80)});url.setHint("https://…");url.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_URI);url.setSingleLine(true);if(existing!=null){name.setText(existing.name);url.setText(existing.url);}else url.setText(initial==null?"":initial);a.fill(panel,name);a.fill(panel,url);AlertDialog d=a.dialogBuilder().setTitle(existing==null?"Add link":"Edit link").setView(panel).setPositiveButton("Save",null).setNegativeButton("Cancel",null).create();a.trackDialog(d);d.show();d.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{String raw=url.getText().toString().trim();if(!ShortcutLinks.valid(raw)){url.setError("Enter an http or https link");return;}if(existing!=null){existing.url=raw;String label=ShortcutLinks.title(name.getText().toString());existing.name=label.isEmpty()?Uri.parse(raw).getHost():label;save();}else addLink(name.getText().toString(),raw);d.dismiss();});}
    FieldActivity.AppEntry entry(Item item){for(FieldActivity.AppEntry e:destinations)if(e.key.equals(item.key()))return e;return null;}
    Item findItem(String key){for(Item i:items)if(i.nativePin()&&i.key().equals(key))return i;return null;}
    UserHandle user(long serial){return a.getSystemService(UserManager.class).getUserForSerialNumber(serial);}
    LauncherApps launcher(){return a.getSystemService(LauncherApps.class);}
    List<ShortcutInfo> queryStrict(String pkg,UserHandle user,int flags){
        if(user==null||launcher()==null||!launcher().hasShortcutHostPermission())throw new IllegalStateException("Default launcher permission required");
        List<ShortcutInfo> list=launcher().getShortcuts(new LauncherApps.ShortcutQuery().setPackage(pkg).setQueryFlags(flags),user);
        if(list==null)throw new IllegalStateException("Shortcut query unavailable");return list;
    }
    List<ShortcutInfo> query(String pkg,UserHandle user,int flags){
        try{return queryStrict(pkg,user,flags);}catch(RuntimeException e){return Collections.emptyList();}
    }
    void refreshDestinations(){
        destinations.clear();
        Map<String,List<ShortcutInfo>> cached=new HashMap<>();
        for(Item item:items)if(item.nativePin()){
            String group=item.serial+":"+item.pkg;
            List<ShortcutInfo> records=cached.computeIfAbsent(group,k->query(item.pkg,user(item.serial),LauncherApps.ShortcutQuery.FLAG_MATCH_PINNED));
            for(ShortcutInfo info:records)if(info.getId().equals(item.id)&&info.isEnabled()){
                FieldActivity.AppEntry e=new FieldActivity.AppEntry(item.name,new ComponentName(item.pkg,item.pkg));
                e.key=item.key();e.destination=item;
                try{e.icon=launcher().getShortcutIconDrawable(info,a.getResources().getDisplayMetrics().densityDpi);}catch(RuntimeException ignored){}
                destinations.add(e);break;
            }
        }
    }
    String publisher(Item item){try{return launcher().getApplicationInfo(item.pkg,0,user(item.serial)).loadLabel(a.getPackageManager()).toString();}catch(Exception e){return item.pkg;}}
    void startNative(Item item){UserHandle u=user(item.serial);if(u==null)throw new IllegalStateException();launcher().startShortcut(item.pkg,item.id,null,null,u);}
    void open(Item item){
        if(item.nativePin()){FieldActivity.AppEntry e=entry(item);if(e!=null)a.launch(e);else{a.cancelPending();a.hideKeyboard();try{startNative(item);}catch(RuntimeException ex){toast("Destination unavailable · re-add from the app");}}return;}
        a.cancelPending();a.hideKeyboard();try{a.startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(item.url)));}catch(RuntimeException ex){toast("Link unavailable");}
    }
    void menu(Item item){
        if(!item.nativePin()){a.dialogBuilder().setTitle(item.name).setItems(new String[]{"Edit link","Remove link"},(d,i)->{if(i==0)editor(item,null);else remove(item);}).setNegativeButton("Cancel",null).show();return;}
        FieldActivity.AppEntry e=entry(item);
        String[] choices=e==null?new String[]{"Remove destination"}:new String[]{"Add search alias","Add to Aperture","Remove destination"};
        a.dialogBuilder().setTitle(item.name).setItems(choices,(d,i)->{if(e==null||i==2)remove(item);else if(i==0)a.aliasDialog(e);else a.kinetic.assignApp(e);}).setNegativeButton("Cancel",null).show();
    }
    void remove(Item item){
        if(item.nativePin()){
            try{
                UserHandle u=user(item.serial);
                if(u!=null&&launcher().hasShortcutHostPermission()){
                    LinkedHashSet<String> ids=new LinkedHashSet<>();
                    for(ShortcutInfo info:queryStrict(item.pkg,u,LauncherApps.ShortcutQuery.FLAG_MATCH_PINNED))if(!info.getId().equals(item.id))ids.add(info.getId());
                    for(Item i:items)if(i!=item&&i.nativePin()&&i.serial==item.serial&&i.pkg.equals(item.pkg))ids.add(i.id);
                    launcher().pinShortcuts(item.pkg,new ArrayList<>(ids),u);
                }
            }catch(RuntimeException ex){toast("Android could not unpin the destination");return;}
            String key=item.key();a.recent.remove(key);a.favorites.remove(key);
            android.content.SharedPreferences.Editor edit=a.prefs.edit().putString("recent",String.join("\n",a.recent)).putString("favorites",String.join("\n",a.favorites));
            for(int i=0;i<9;i++)if(("app:"+key).equals(a.prefs.getString("apertureSlot"+i,"")))edit.putString("apertureSlot"+i,"auto").remove("apertureIcon"+i);
            edit.apply();a.adaptive.aliases.values().removeIf(key::equals);for(Map<String,Integer> counts:a.adaptive.history.values())counts.remove(key);a.saveSearch();
        }
        items.remove(item);save();
    }
    void discover(FieldActivity.AppEntry app){
        String pkg=app.component.getPackageName();UserHandle u=android.os.Process.myUserHandle();
        List<ShortcutInfo> found=query(pkg,u,LauncherApps.ShortcutQuery.FLAG_MATCH_DYNAMIC|LauncherApps.ShortcutQuery.FLAG_MATCH_MANIFEST|LauncherApps.ShortcutQuery.FLAG_MATCH_PINNED);
        ArrayList<ShortcutInfo> options=new ArrayList<>();ArrayList<String> labels=new ArrayList<>();
        for(ShortcutInfo info:found)if(info.isEnabled()){
            options.add(info);String label=info.getShortLabel()==null?info.getId():info.getShortLabel().toString();
            labels.add(label+(info.isPinned()?" · pinned":""));
        }
        if(options.isEmpty()){a.dialogBuilder().setTitle("Destinations · "+app.name).setMessage("No shortcuts available from this app. If it offers Add to home screen internally, use that option instead.").setPositiveButton("OK",null).show();return;}
        a.dialogBuilder().setTitle("Pin a destination · "+app.name).setItems(labels.toArray(new String[0]),(d,i)->pinDiscovered(options.get(i),u)).setNegativeButton("Cancel",null).show();
    }
    void pinDiscovered(ShortcutInfo info,UserHandle u){
        try{
            long serial=a.getSystemService(UserManager.class).getSerialNumberForUser(u);if(serial<0)return;
            LinkedHashSet<String> ids=new LinkedHashSet<>();
            for(ShortcutInfo current:queryStrict(info.getPackage(),u,LauncherApps.ShortcutQuery.FLAG_MATCH_PINNED))ids.add(current.getId());
            for(Item i:items)if(i.nativePin()&&i.pkg.equals(info.getPackage())&&i.serial==serial)ids.add(i.id);
            ids.add(info.getId());launcher().pinShortcuts(info.getPackage(),new ArrayList<>(ids),u);
            remember(info,serial);toast("Destination pinned");
        }catch(RuntimeException e){toast("Could not pin destination");}
    }
    void remember(ShortcutInfo info,long serial){
        String name=ShortcutLinks.title(info.getShortLabel()==null?info.getPackage():info.getShortLabel().toString());
        String key=DestinationKey.key(info.getPackage(),info.getId(),serial);
        Item existing=findItem(key);if(existing!=null)existing.name=name;else items.add(new Item(name,"",info.getPackage(),info.getId(),serial));save();
    }
    void pin(Intent intent){try{LauncherApps la=a.getSystemService(LauncherApps.class);LauncherApps.PinItemRequest request=la.getPinItemRequest(intent);if(request==null||!request.isValid()||request.getRequestType()!=LauncherApps.PinItemRequest.REQUEST_TYPE_SHORTCUT)return;ShortcutInfo info=request.getShortcutInfo();if(info==null)return;long serial=a.getSystemService(UserManager.class).getSerialNumberForUser(info.getUserHandle());if(serial<0)return;String name=ShortcutLinks.title(info.getShortLabel()==null?info.getPackage():info.getShortLabel().toString());a.dialogBuilder().setTitle("Pin shortcut?").setMessage(name).setPositiveButton("Pin",(d,w)->{try{if(!request.isValid()||!request.accept()){toast("Shortcut request expired");return;}remember(info,serial);toast("Destination pinned · find it in Shortcuts");}catch(RuntimeException ex){toast("Could not pin shortcut");}}).setNegativeButton("Cancel",null).show();}catch(RuntimeException ex){toast("Shortcut request unavailable");}}
    void toast(String s){Toast.makeText(a,s,Toast.LENGTH_SHORT).show();}
}
