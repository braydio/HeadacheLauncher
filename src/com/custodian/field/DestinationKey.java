package com.custodian.field;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/** Stable per-publisher, per-profile identity; cannot collide with flattened app components. */
final class DestinationKey {
    static String key(String pkg,String id,long serial){
        return "dest:"+serial+":"+encode(pkg)+":"+encode(id);
    }
    private static String encode(String s){return Base64.getUrlEncoder().withoutPadding().encodeToString(s.getBytes(StandardCharsets.UTF_8));}
    static boolean isDestination(String key){return key!=null&&key.startsWith("dest:");}
    // A generic fuzzy prefix must not auto-open an in-app destination. Explicit aliases,
    // a learned selection, or a decisive exact label can use the normal launch policy.
    static boolean auto(boolean destination,boolean alias,boolean learned,int best,int runner){
        return !destination||alias||learned||(best==120&&(runner<0||best-runner>=14));
    }
}
