package com.custodian.field;
public final class ContextActionPolicyTest {
    static int n;
    static void check(boolean b){n++;if(!b)throw new AssertionError("check "+n);}
    public static void main(String[] args){
        ContextActionPolicy p=new ContextActionPolicy();
        check(!p.update("", "car",true,true));
        check(!p.update("home","",true,true));
        check(!p.update("home","car",false,true));
        check(!p.update("home","car",true,false));
        check(p.update("home","car",true,true));
        // Returning home after launching navigation must not hide the action.
        for(int i=0;i<10;i++)check(p.update("home","car",true,true));
        check(!p.update("home","car",false,true));
        check(p.update("home","car",true,true));
        check(p.update("home","other",true,true));
        check(p.update("home","other",true,true));check(!p.update("home","other",true,false));
        check(p.update("home","other",true,true));
        check(ContextActionPolicy.canResumeNavigation("com.google.android.apps.maps","navigation",true,true));
        check(!ContextActionPolicy.canResumeNavigation("com.example.other","navigation",true,true));
        check(!ContextActionPolicy.canResumeNavigation("com.google.android.apps.maps","location_sharing",true,true));
        check(!ContextActionPolicy.canResumeNavigation("com.google.android.apps.maps",null,true,true));
        check(!ContextActionPolicy.canResumeNavigation("com.google.android.apps.maps","navigation",false,true));
        check(!ContextActionPolicy.canResumeNavigation("com.google.android.apps.maps","navigation",true,false));
        check(!ContextActionPolicy.validDestination("  "));
        check(!ContextActionPolicy.validDestination("bad\naddress"));
        check(!ContextActionPolicy.validDestination(new String(new char[241]).replace((char)0, 'x')));
        check(ContextActionPolicy.validDestination("123 Main St, Chapel Hill"));
        for(String[] pair:new String[][]{{"voice access","voice"},{"VOICE","voice"},{"capture","capture"},{"screenshot","capture"},{"take a screenshot","capture"},{"directions home","homeward"},{"navigate home","homeward"},{"homeward","homeward"},{"quiet","quiet"},{"do not disturb","quiet"}})
            check(ReactiveLogic.command(pair[0]).equals(pair[1]));
        check(ReactiveLogic.command("directions").isEmpty());check(ReactiveLogic.command("voice assistant").isEmpty());
        System.out.println(n+" utility and context assertions passed");
    }
}
