package com.custodian.field;

import java.util.*;

/** Local, bounded explicit-selection history and aliases. No Android dependencies. */
final class AdaptiveSearch {
    static final int OFF=0, STRICT=1, ADAPTIVE=2, AGGRESSIVE=3;
    static final String[] MODES={"Disabled","Strict","Adaptive","Aggressive"};
    static final int DEFAULT_DELAY=250, DEFAULT_LIMIT=5;
    final LinkedHashMap<String,LinkedHashMap<String,Integer>> history=new LinkedHashMap<>();
    final LinkedHashMap<String,String> aliases=new LinkedHashMap<>();
    static String key(String q){return SearchRank.normalize(q);}
    static int mode(int v){return v>=0&&v<MODES.length?v:ADAPTIVE;}
    static int delay(int v){return Math.max(100,Math.min(1000,v));}
    static int limit(int v){return Math.max(1,Math.min(10,v));}
    static boolean valid(String s){return s!=null&&!s.isEmpty()&&s.length()<=64;}
    void record(String raw,String app){String q=key(raw);if(!valid(q)||app==null||app.isEmpty())return;LinkedHashMap<String,Integer> counts=history.remove(q);if(counts==null)counts=new LinkedHashMap<>();int n=counts.getOrDefault(app,0);counts.remove(app);counts.put(app,Math.min(1000,n+1));while(counts.size()>12)counts.remove(counts.keySet().iterator().next());history.put(q,counts);while(history.size()>256)history.remove(history.keySet().iterator().next());}
    int count(String q,String app){Map<String,Integer> m=history.get(key(q));return m==null?0:m.getOrDefault(app,0);}
    boolean learned(String q,String app,Collection<String> eligible){int n=count(q,app),second=0;if(n<3)return false;for(String other:eligible)if(!other.equals(app))second=Math.max(second,count(q,other));return n-second>=2;}
    int rank(String q,String app,int base,int mode){if(app.equals(aliases.get(key(q))))return 1000;if(base<0)return -1;if(mode==ADAPTIVE)return base+Math.min(30,count(q,app)*8);return base;}
    boolean allow(String q,int mode,int limit,int count,int best,int runner,boolean alias,boolean learned){if(mode==OFF||!valid(key(q))||count==0)return false;if(alias)return true;if(mode==ADAPTIVE&&learned)return true;if(count>limit||SearchRank.compact(key(q)).length()<2)return false;if(mode==STRICT)return SearchRank.finalist(q,best,runner);if(mode==AGGRESSIVE)return best>=65;return SearchRank.finalist(q,best,runner)||(best>=98&&(runner<0||best-runner>=6));}
    boolean setAlias(String raw,String app){String q=key(raw);if(!valid(q)||!ReactiveLogic.command(q).isEmpty()||app==null||app.isEmpty())return false;if(!aliases.containsKey(q)&&aliases.size()>=128)return false;aliases.put(q,app);return true;}
    String encodeHistory(){StringBuilder b=new StringBuilder();for(Map.Entry<String,LinkedHashMap<String,Integer>> e:history.entrySet())for(Map.Entry<String,Integer> n:e.getValue().entrySet())b.append(e.getKey()).append('\t').append(n.getKey()).append('\t').append(n.getValue()).append('\n');return b.toString();}
    String encodeAliases(){StringBuilder b=new StringBuilder();for(Map.Entry<String,String> e:aliases.entrySet())b.append(e.getKey()).append('\t').append(e.getValue()).append('\n');return b.toString();}
    void load(String hist,String alias){history.clear();aliases.clear();for(String line:hist.split("\n")){String[] p=line.split("\t",-1);if(p.length!=3||!valid(key(p[0]))||p[1].isEmpty())continue;try{int n=Integer.parseInt(p[2]);if(n<1||n>1000)continue;LinkedHashMap<String,Integer> m=history.computeIfAbsent(key(p[0]),k->new LinkedHashMap<>());if(m.size()<12)m.put(p[1],n);if(history.size()>256)history.remove(history.keySet().iterator().next());}catch(NumberFormatException ignored){}}for(String line:alias.split("\n")){String[] p=line.split("\t",-1);if(p.length==2)setAlias(p[0],p[1]);}}
}
