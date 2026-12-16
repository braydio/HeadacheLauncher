package com.custodian.field;
import java.util.*;
public final class AdaptiveSearchTest {
    static int count;
    static void check(boolean b){count++;if(!b)throw new AssertionError("Assertion "+count);}
    public static void main(String[] args){
        AdaptiveSearch a=new AdaptiveSearch();List<String> choices=Arrays.asList("spotify","settings");
        check(!a.learned("s","spotify",choices));
        a.record("s","spotify");a.record("s","spotify");check(!a.learned("s","spotify",choices));
        a.record("S","spotify");check(a.learned("s","spotify",choices));
        a.record("s","settings");a.record("s","settings");check(!a.learned("s","spotify",choices));
        a.record("s","spotify");check(a.learned("s","spotify",choices));
        check(a.rank("s","spotify",108,2)>a.rank("s","settings",108,2));
        check(a.rank("s","spotify",108,1)==108);
        check(a.setAlias("Tunes","spotify"));check(a.rank("tunes","spotify",-1,2)==1000);check(!a.setAlias("ssh","spotify"));check(!a.setAlias("","spotify"));
        AdaptiveSearch b=new AdaptiveSearch();b.load(a.encodeHistory(),a.encodeAliases());check(b.count("s","spotify")==4);check(b.count("s","settings")==2);check("spotify".equals(b.aliases.get("tunes")));
        for(int mode=0;mode<4;mode++)for(int limit=1;limit<=10;limit++)for(int matches=0;matches<=12;matches++){
            check(b.allow("ch",mode,limit,matches,108,108,false,false)==(mode==3&&matches>0&&matches<=limit));
            check(b.allow("s",mode,limit,matches,108,108,false,true)==(mode==2&&matches>0));
            check(b.allow("tunes",mode,limit,matches,-1,120,true,false)==(mode!=0&&matches>0));
            check(!b.allow("",mode,limit,matches,120,-1,false,false));
        }
        check(b.allow("chr",2,5,2,108,100,false,false));check(!b.allow("chr",1,5,2,108,100,false,false));check(!b.allow("ch",2,5,6,120,0,false,false));
        for(int i=0;i<300;i++)b.record("query"+i,"app");check(b.history.size()==256);check(!b.history.containsKey("s"));
        b.load("bad\nhello\tx\t-5\nhello\ty\t2\n","ssh\tx\nvalid\ty\n");check(b.count("hello","x")==0);check(b.count("hello","y")==2);check(b.aliases.size()==1);
        check(AdaptiveSearch.delay(1)==100);check(AdaptiveSearch.delay(1200)==1000);check(AdaptiveSearch.limit(0)==1);check(AdaptiveSearch.limit(100)==10);
        System.out.println(count+" adaptive search assertions passed");
    }
}
