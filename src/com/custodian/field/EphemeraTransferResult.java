package com.custodian.field;
import android.content.*;
import android.os.Bundle;
import android.net.Uri;
import android.widget.Toast;
import org.json.JSONObject;

/** Nonexported, one-shot Termux callback. Only a matching successful SHA verification queues the original. */
public final class EphemeraTransferResult extends BroadcastReceiver {
    @Override public void onReceive(Context c,Intent intent){
        if(intent.getData()==null)return;String token=intent.getData().getSchemeSpecificPart();if(token==null||!token.matches("[0-9a-f-]{36}"))return;
        android.content.SharedPreferences p=Ephemera.prefs(c);String raw=p.getString("transfer_"+token,"");if(raw.isEmpty())return;
        p.edit().remove("transfer_"+token).commit();
        boolean ok=false,queued=false;
        try{JSONObject job=new JSONObject(raw);Bundle result=intent.getBundleExtra("result");ok=result!=null&&EphemeraLogic.verified(result.getInt("exitCode",-1),result.getInt("err",0),result.getString("stdout"),token);
            if(ok){String key=job.optString("key");int cut=key.indexOf('|');if(cut>0){Ephemera.Item item=Ephemera.read(c,Uri.parse(key.substring(0,cut)));if(item!=null&&key.equals(item.key)){Ephemera.mark(c,item,Math.max(System.currentTimeMillis(),job.optLong("due")));queued=true;}}}
            try{c.getContentResolver().delete(Uri.parse(job.getString("stage")),null,null);}catch(RuntimeException ignored){}
        }catch(Exception ignored){ok=false;}
        p.edit().putString("lastTransfer",ok?"Verified transfer completed":"Transfer not verified; original kept").apply();
        Toast.makeText(c,ok?(queued?"Transfer verified · cleanup queued":"Transfer verified · original left untouched"):"Transfer not verified; original kept",Toast.LENGTH_LONG).show();
    }
}
