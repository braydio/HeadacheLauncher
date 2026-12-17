package com.custodian.field;

public final class DestinationKeyTest {
    static int n;
    static void check(boolean b){n++;if(!b)throw new AssertionError(n);}
    public static void main(String[] args){
        String a=DestinationKey.key("com.example","project/one",0);
        check(DestinationKey.isDestination(a));check(!DestinationKey.isDestination("com.example/.Main"));
        check(a.equals(DestinationKey.key("com.example","project/one",0)));
        check(!a.equals(DestinationKey.key("com.example","project/two",0)));
        check(!a.equals(DestinationKey.key("com.example","project/one",10)));
        check(!a.equals(DestinationKey.key("com.other","project/one",0)));
        check(!DestinationKey.key("a:b","c",0).equals(DestinationKey.key("a","b:c",0)));
        check(!DestinationKey.key("app","id\t\n",0).contains("\n"));
        check(!DestinationKey.auto(true,false,false,108,-1));
        check(DestinationKey.auto(true,true,false,-1,120));
        check(DestinationKey.auto(true,false,true,98,120));
        check(DestinationKey.auto(true,false,false,120,100));
        check(!DestinationKey.auto(true,false,false,120,120));
        check(DestinationKey.auto(false,false,false,65,120));
        AdaptiveSearch adaptive=new AdaptiveSearch();String b=DestinationKey.key("com.example","project/two",0);
        for(int i=0;i<3;i++)adaptive.record("cu",a);
        check(adaptive.learned("cu",a,java.util.Arrays.asList(a,b)));
        check(!adaptive.learned("cu",b,java.util.Arrays.asList(a,b)));
        check(adaptive.setAlias("cu",a));check(adaptive.rank("cu",a,-1,AdaptiveSearch.ADAPTIVE)==1000);
        AdaptiveSearch copy=new AdaptiveSearch();copy.load(adaptive.encodeHistory(),adaptive.encodeAliases());
        check(a.equals(copy.aliases.get("cu")));check(copy.count("cu",a)==3);check(copy.count("cu",b)==0);
        System.out.println(n+" destination identity, alias and launch-policy assertions passed");
    }
}
