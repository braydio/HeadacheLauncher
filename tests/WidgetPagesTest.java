package com.custodian.field;
import java.util.*;
public final class WidgetPagesTest {
    static int count;
    static void eq(Object actual,Object expected){count++;if(!Objects.equals(actual,expected))throw new AssertionError(actual+" != "+expected);}
    public static void main(String[] args){
        eq(WidgetPages.enabled(15),Arrays.asList(0,1,2,3));
        eq(WidgetPages.enabled(0),Arrays.asList(0));
        eq(WidgetPages.cleanMask(512),1);
        eq(WidgetPages.cleanMask(-1),511);
        eq(WidgetPages.select(10,2),1);
        eq(WidgetPages.select(10,3),3);
        eq(WidgetPages.move(10,1,1),3);
        eq(WidgetPages.move(10,3,1),1);
        eq(WidgetPages.move(10,1,-1),3);
        eq(WidgetPages.move(16,4,1),4);
        eq(WidgetPages.move(0,4,-1),0);
        eq(WidgetPages.select(16,4),4);
        for(int mask=0;mask<512;mask++)for(int page=0;page<9;page++){
            int current=WidgetPages.select(mask,page);
            eq(WidgetPages.move(mask,WidgetPages.move(mask,current,1),-1),current);
            eq(WidgetPages.enabled(mask).contains(current),true);
        }
        for(int mask=0;mask<512;mask++){
            List<Integer> enabled=WidgetPages.enabled(mask);int first=enabled.get(0),last=enabled.get(enabled.size()-1);
            eq(WidgetPages.move(mask,last,1),first);eq(WidgetPages.move(mask,first,-1),last);
            int p=first;for(int i=0;i<enabled.size()*3;i++)p=WidgetPages.move(mask,p,1);eq(p,first);
        }
        System.out.println(count+" widget-page assertions passed");
    }
}
