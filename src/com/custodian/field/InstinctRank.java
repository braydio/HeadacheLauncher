package com.custodian.field;
import java.util.*;
final class InstinctRank {
    static long score(int count,long last,int contextual,long now){
        long age=Math.max(0,now-last)/3600000L;
        return Math.min(100,count)*8L+(last>0?Math.max(0,48-age):0)+Math.min(20,contextual)*3L;
    }
    static String choose(List<String> candidates,Map<String,Long> scores,String previous){
        String best=null;long top=Long.MIN_VALUE;
        for(String k:candidates){long s=scores.getOrDefault(k,0L);if(s>top){best=k;top=s;}}
        if(previous!=null&&candidates.contains(previous)&&scores.getOrDefault(previous,0L)+24>=top)return previous;
        return best;
    }
}
